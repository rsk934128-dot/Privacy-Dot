package com.example.service

import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.R
import com.example.data.BootStateMirror
import com.example.data.SettingsRepository
import com.example.data.formatRemainingPause
import com.example.monitor.PrivacyMonitorManager
import com.example.widget.PrivacyStatusWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrivacyDotTileService : TileService() {

  private val tileScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onStartListening() {
    super.onStartListening()
    refreshTile()
  }

  override fun onClick() {
    super.onClick()
    val repo = SettingsRepository(applicationContext)
    tileScope.launch {
      val current = repo.settingsFlow.first()
      val now = System.currentTimeMillis()
      val isPaused = current.pausedUntilMillis > now
      if (isPaused) {
        repo.setPausedUntilMillis(0L)
        if (!current.masterEnabled) {
          repo.setMasterEnabled(true)
        }
        PrivacyKeepAliveService.start(applicationContext)
        PrivacyStatusWidgetProvider.updateAll(applicationContext)
        launch(Dispatchers.Main) { updateTileState(enabled = true, pausedUntilMillis = 0L) }
      } else {
        val next = !current.masterEnabled
        repo.setMasterEnabled(next)
        if (next) {
          PrivacyKeepAliveService.start(applicationContext)
        } else {
          PrivacyKeepAliveService.stop(applicationContext)
        }
        PrivacyStatusWidgetProvider.updateAll(applicationContext)
        launch(Dispatchers.Main) { updateTileState(enabled = next, pausedUntilMillis = 0L) }
      }
    }
  }

  private fun refreshTile() {
    val fastEnabled = BootStateMirror.isMasterEnabled(applicationContext)
    val fastPausedUntil = BootStateMirror.getPausedUntilMillis(applicationContext)
    updateTileState(enabled = fastEnabled, pausedUntilMillis = fastPausedUntil)

    val repo = SettingsRepository(applicationContext)
    tileScope.launch {
      val (enabled, pausedUntil) =
        try {
          val s = repo.settingsFlow.first()
          s.masterEnabled to s.pausedUntilMillis
        } catch (_: Throwable) {
          fastEnabled to fastPausedUntil
        }
      launch(Dispatchers.Main) {
        updateTileState(enabled = enabled, pausedUntilMillis = pausedUntil)
      }
    }
  }

  private fun updateTileState(enabled: Boolean, pausedUntilMillis: Long) {
    val tile = qsTile ?: return
    val now = System.currentTimeMillis()
    val paused = enabled && pausedUntilMillis > now
    val liveState = PrivacyMonitorManager.state.value
    val camActive = liveState.isCameraActive || liveState.isTestCameraActive
    val micActive = liveState.isMicActive || liveState.isTestMicActive

    tile.state = if (enabled && !paused) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
    tile.label = getString(R.string.app_name)
    tile.icon = Icon.createWithResource(this, R.mipmap.ic_launcher_round)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      tile.subtitle =
        when {
          !enabled -> "Off"
          paused -> "Paused • ${formatRemainingPause(pausedUntilMillis - now)}"
          camActive && micActive -> "Cam & Mic Active"
          camActive -> "Camera Active"
          micActive -> "Mic Active"
          else -> "Safe (Monitoring)"
        }
    }
    tile.updateTile()
  }

  override fun onDestroy() {
    tileScope.cancel()
    super.onDestroy()
  }

  companion object {
    fun requestRefresh(context: Context) {
      try {
        requestListeningState(
          context.applicationContext,
          ComponentName(context.applicationContext, PrivacyDotTileService::class.java),
        )
      } catch (_: Throwable) {}
    }
  }
}

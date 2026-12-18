package com.example.service

import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.R
import com.example.data.SettingsRepository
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
      val next = !current.masterEnabled
      repo.setMasterEnabled(next)
      if (next) {
        PrivacyKeepAliveService.start(applicationContext)
      } else {
        PrivacyKeepAliveService.stop(applicationContext)
      }
      launch(Dispatchers.Main) { updateTileState(next) }
    }
  }

  private fun refreshTile() {
    val repo = SettingsRepository(applicationContext)
    tileScope.launch {
      val enabled =
        try {
          repo.settingsFlow.first().masterEnabled
        } catch (_: Throwable) {
          true
        }
      launch(Dispatchers.Main) { updateTileState(enabled) }
    }
  }

  private fun updateTileState(enabled: Boolean) {
    val tile = qsTile ?: return
    tile.state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
    tile.label = getString(R.string.app_name)
    tile.icon = Icon.createWithResource(this, R.mipmap.ic_launcher_round)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      tile.subtitle = if (enabled) "Monitoring" else "Paused"
    }
    tile.updateTile()
  }

  override fun onDestroy() {
    tileScope.cancel()
    super.onDestroy()
  }
}

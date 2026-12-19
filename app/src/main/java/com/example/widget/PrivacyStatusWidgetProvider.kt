package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.BootStateMirror
import com.example.data.SettingsRepository
import com.example.data.formatRemainingPause
import com.example.monitor.PrivacyMonitorManager
import com.example.service.PrivacyDotTileService
import com.example.service.PrivacyKeepAliveService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PrivacyStatusWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val views = buildRemoteViews(context)
    appWidgetIds.forEach { appWidgetId ->
      appWidgetManager.updateAppWidget(appWidgetId, views)
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    if (intent.action == ACTION_TOGGLE_PAUSE) {
      val pendingResult = goAsync()
      val appContext = context.applicationContext
      val now = System.currentTimeMillis()
      val isPaused = BootStateMirror.getPausedUntilMillis(appContext) > now
      val masterEnabled = BootStateMirror.isMasterEnabled(appContext)
      val nextPausedUntil = if (isPaused || !masterEnabled) 0L else now + ONE_HOUR_MS

      // Optimistic mirror update so widget/tile respond immediately
      BootStateMirror.setPausedUntilMillis(appContext, nextPausedUntil)
      if (!masterEnabled && nextPausedUntil == 0L) {
        BootStateMirror.setMasterEnabled(appContext, true)
      }
      updateAll(appContext)
      PrivacyDotTileService.requestRefresh(appContext)

      CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        try {
          val repo = SettingsRepository(appContext)
          if (!masterEnabled && nextPausedUntil == 0L) {
            repo.setMasterEnabled(true)
            PrivacyKeepAliveService.start(appContext)
          }
          repo.setPausedUntilMillis(nextPausedUntil)
        } catch (_: Throwable) {
        } finally {
          updateAll(appContext)
          PrivacyDotTileService.requestRefresh(appContext)
          pendingResult.finish()
        }
      }
    }
  }

  companion object {
    const val ACTION_TOGGLE_PAUSE = "com.example.action.WIDGET_TOGGLE_PAUSE"
    private const val ONE_HOUR_MS = 60L * 60L * 1000L

    fun updateAll(context: Context) {
      try {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext)
        val ids =
          manager.getAppWidgetIds(
            ComponentName(appContext, PrivacyStatusWidgetProvider::class.java)
          )
        if (ids.isEmpty()) return
        val views = buildRemoteViews(appContext)
        ids.forEach { manager.updateAppWidget(it, views) }
      } catch (_: Throwable) {}
    }

    private fun buildRemoteViews(context: Context): RemoteViews {
      val views = RemoteViews(context.packageName, R.layout.widget_privacy_status)
      val now = System.currentTimeMillis()
      val masterEnabled = BootStateMirror.isMasterEnabled(context)
      val pausedUntil = BootStateMirror.getPausedUntilMillis(context)
      val paused = masterEnabled && pausedUntil > now
      val (camCount, micCount) = BootStateMirror.getTodaySensorCounts(context)

      val live = PrivacyMonitorManager.state.value
      val camActive = live.isCameraActive || live.isTestCameraActive
      val micActive = live.isMicActive || live.isTestMicActive

      val (statusText, statusColor) =
        when {
          !masterEnabled -> "Off" to Color.parseColor("#FF94A3B8")
          paused ->
            "Paused • ${formatRemainingPause(pausedUntil - now)}" to Color.parseColor("#FFFFB74D")
          camActive && micActive -> "Cam & Mic Active" to Color.parseColor("#FFFF5252")
          camActive -> "Camera Active" to Color.parseColor("#FF00E676")
          micActive -> "Mic Active" to Color.parseColor("#FFFF9100")
          else -> "Safe • Monitoring" to Color.parseColor("#FF00E676")
        }

      views.setTextViewText(R.id.widget_status_text, statusText)
      views.setTextColor(R.id.widget_status_text, statusColor)
      views.setTextViewText(R.id.widget_cam_count, camCount.toString())
      views.setTextViewText(R.id.widget_mic_count, micCount.toString())

      if (paused || !masterEnabled) {
        views.setTextViewText(R.id.widget_pause_btn, "Resume")
        views.setTextColor(R.id.widget_pause_btn, Color.parseColor("#FF061018"))
        views.setInt(R.id.widget_pause_btn, "setBackgroundResource", R.drawable.widget_btn_resume_bg)
      } else {
        views.setTextViewText(R.id.widget_pause_btn, "Pause 1h")
        views.setTextColor(R.id.widget_pause_btn, Color.WHITE)
        views.setInt(R.id.widget_pause_btn, "setBackgroundResource", R.drawable.widget_btn_bg)
      }

      val openAppIntent =
        Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
      val openPending =
        PendingIntent.getActivity(
          context,
          301,
          openAppIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      views.setOnClickPendingIntent(R.id.widget_root, openPending)

      val togglePauseIntent =
        Intent(context, PrivacyStatusWidgetProvider::class.java).apply {
          action = ACTION_TOGGLE_PAUSE
        }
      val togglePending =
        PendingIntent.getBroadcast(
          context,
          302,
          togglePauseIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      views.setOnClickPendingIntent(R.id.widget_pause_btn, togglePending)

      return views
    }
  }
}

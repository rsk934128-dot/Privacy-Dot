package com.example.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.BootStateMirror
import com.example.data.IndicatorPosition
import com.example.data.IndicatorSettings
import com.example.data.SettingsRepository
import com.example.data.isPaused
import com.example.data.shouldShowForPackage
import com.example.monitor.PrivacyMonitorManager
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrivacyKeepAliveService : Service() {

  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var windowManager: WindowManager? = null
  private var overlayView: IndicatorOverlayView? = null
  private var layoutParams: WindowManager.LayoutParams? = null

  @Volatile private var currentSettings = IndicatorSettings()

  override fun onCreate() {
    super.onCreate()
    explicitlyStopped = false
    createNotificationChannel()
    if (!startInForeground()) {
      PrivacyMonitorManager.setKeepAliveRunning(false)
      PrivacyWatchdogJobService.schedule(applicationContext)
      stopSelf()
      return
    }

    PrivacyMonitorManager.ensureStarted(applicationContext)
    PrivacyMonitorManager.setKeepAliveRunning(true)
    PrivacyWatchdogJobService.schedule(applicationContext)

    val settingsRepo = SettingsRepository(applicationContext)

    serviceScope.launch {
      combine(PrivacyMonitorManager.state, settingsRepo.settingsFlow) { monitorState, settings ->
          monitorState to settings
        }
        .collect { (monitorState, settings) ->
          currentSettings = settings
          BootStateMirror.setMasterEnabled(applicationContext, settings.masterEnabled)
          BootStateMirror.setAutoApplyShizukuEnabled(applicationContext, settings.autoApplyShizukuOnBoot)
          if (!settings.masterEnabled) {
            explicitlyStopped = true
            PrivacyWatchdogJobService.cancel(applicationContext)
            removeOverlay()
            stopSelf()
            return@collect
          }

          val canDraw = Settings.canDrawOverlays(this@PrivacyKeepAliveService)
          PrivacyMonitorManager.setOverlayPermissionGranted(canDraw)

          if (canDraw) {
            ensureOverlayAttached()
            val suppressForModernOs =
              settings.autoHideOnModernAndroid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            val isPausedNow = settings.isPaused()
            val allowedForApp =
              settings.shouldShowForPackage(monitorState.currentForegroundPackage)
            val showCamera =
              !isPausedNow &&
                settings.cameraEnabled &&
                (monitorState.isTestCameraActive ||
                  (!suppressForModernOs && allowedForApp && monitorState.isCameraActive))
            val showMic =
              !isPausedNow &&
                settings.micEnabled &&
                (monitorState.isTestMicActive ||
                  (!suppressForModernOs && allowedForApp && monitorState.isMicActive))
            updateOverlay(settings, showCamera, showMic)
          } else {
            removeOverlay()
          }
        }
    }

    // Periodically sync overlay permission and pause-timer expiration while service runs
    serviceScope.launch {
      var wasPaused = currentSettings.isPaused()
      while (true) {
        delay(2500L)
        val canDraw = Settings.canDrawOverlays(this@PrivacyKeepAliveService)
        val nowPaused = currentSettings.isPaused()
        val pauseExpired = wasPaused && !nowPaused
        wasPaused = nowPaused
        if (canDraw != PrivacyMonitorManager.state.value.hasOverlayPermission || pauseExpired) {
          PrivacyMonitorManager.setOverlayPermissionGranted(canDraw)
          if (canDraw && currentSettings.masterEnabled) {
            ensureOverlayAttached()
            val state = PrivacyMonitorManager.state.value
            val suppressForModernOs =
              currentSettings.autoHideOnModernAndroid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            val allowedForApp =
              currentSettings.shouldShowForPackage(state.currentForegroundPackage)
            updateOverlay(
              currentSettings,
              !nowPaused &&
                currentSettings.cameraEnabled &&
                (state.isTestCameraActive ||
                  (!suppressForModernOs && allowedForApp && state.isCameraActive)),
              !nowPaused &&
                currentSettings.micEnabled &&
                (state.isTestMicActive ||
                  (!suppressForModernOs && allowedForApp && state.isMicActive)),
            )
          } else if (!canDraw) {
            removeOverlay()
          }
        }
      }
    }
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (!startInForeground()) {
      PrivacyMonitorManager.setKeepAliveRunning(false)
      PrivacyWatchdogJobService.schedule(applicationContext)
      stopSelf()
      return START_NOT_STICKY
    }
    PrivacyMonitorManager.ensureStarted(applicationContext)
    PrivacyMonitorManager.setKeepAliveRunning(true)
    return START_STICKY
  }

  override fun onTaskRemoved(rootIntent: Intent?) {
    super.onTaskRemoved(rootIntent)
    serviceScope.launch(Dispatchers.IO) {
      val enabled =
        try {
          SettingsRepository(applicationContext).settingsFlow.first().masterEnabled
        } catch (_: Throwable) {
          currentSettings.masterEnabled
        }
      if (enabled) {
        scheduleSelfRestart()
      }
    }
  }

  override fun onDestroy() {
    PrivacyMonitorManager.setKeepAliveRunning(false)
    removeOverlay()
    if (!explicitlyStopped && BootStateMirror.isMasterEnabled(applicationContext)) {
      PrivacyWatchdogJobService.schedule(applicationContext)
      scheduleSelfRestart()
    }
    serviceScope.cancel()
    super.onDestroy()
  }

  override fun onBind(intent: Intent?): IBinder? = null

  private fun scheduleSelfRestart() {
    try {
      val restartIntent =
        Intent(applicationContext, BootAndRestartReceiver::class.java).apply {
          action = BootAndRestartReceiver.ACTION_RESTART_KEEPALIVE
        }
      val pendingIntent =
        PendingIntent.getBroadcast(
          applicationContext,
          RESTART_REQUEST_CODE,
          restartIntent,
          PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE,
        )
      val alarmManager = getSystemService(ALARM_SERVICE) as? AlarmManager ?: return
      alarmManager.set(
        AlarmManager.ELAPSED_REALTIME,
        SystemClock.elapsedRealtime() + 800L,
        pendingIntent,
      )
    } catch (_: Throwable) {}
  }

  private fun startInForeground(): Boolean {
    return try {
      val notification = buildNotification()
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        startForeground(
          NOTIFICATION_ID,
          notification,
          ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
      } else {
        startForeground(NOTIFICATION_ID, notification)
      }
      true
    } catch (_: Throwable) {
      // Android 14–16 may throw ForegroundServiceStartNotAllowedException or SecurityException
      // when started from restricted background contexts. Fail softly without crashing.
      false
    }
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = getSystemService(NOTIFICATION_SERVICE) as? NotificationManager ?: return
      val channel =
        NotificationChannel(
            CHANNEL_ID,
            "Privacy Dot Background Protection",
            NotificationManager.IMPORTANCE_MIN,
          )
          .apply {
            description =
              "Keeps camera and microphone LED indicators active even when the app is closed."
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
          }
      manager.createNotificationChannel(channel)
    }
  }

  private fun buildNotification(): Notification {
    val openIntent =
      Intent(this, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val pendingOpen =
      PendingIntent.getActivity(
        this,
        0,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher_round)
      .setContentTitle(getString(R.string.app_name))
      .setContentText("Camera & Mic indicator protection is active")
      .setOngoing(true)
      .setSilent(true)
      .setPriority(NotificationCompat.PRIORITY_MIN)
      .setCategory(NotificationCompat.CATEGORY_SERVICE)
      .setContentIntent(pendingOpen)
      .build()
  }

  @Suppress("DEPRECATION")
  private fun ensureOverlayAttached() {
    if (overlayView != null) return
    val wm = getSystemService(WINDOW_SERVICE) as? WindowManager ?: return
    windowManager = wm

    val overlayType =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
      } else {
        WindowManager.LayoutParams.TYPE_PHONE
      }

    val params =
      WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        overlayType,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
          WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
          WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
          WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
      ).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
          layoutInDisplayCutoutMode =
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
          fitInsetsTypes = 0
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
          layoutInDisplayCutoutMode =
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
      }

    val view =
      IndicatorOverlayView(this).apply {
        contentDescription = "Privacy indicator. Tap to open Privacy Controls"
        isClickable = true
        setOnClickListener {
          if (currentSettings.tapOverlayOpensPrivacy) {
            IndicatorOverlayView.openPrivacyControls(this@PrivacyKeepAliveService)
          }
        }
      }
    try {
      wm.addView(view, params)
      overlayView = view
      layoutParams = params
    } catch (_: Throwable) {
      overlayView = null
      layoutParams = null
    }
  }

  private fun updateOverlay(settings: IndicatorSettings, showCamera: Boolean, showMic: Boolean) {
    val view = overlayView ?: return
    val params = layoutParams ?: return
    val wm = windowManager ?: return

    params.gravity =
      when (settings.position) {
        IndicatorPosition.TOP_RIGHT -> Gravity.TOP or Gravity.END
        IndicatorPosition.TOP_LEFT -> Gravity.TOP or Gravity.START
        IndicatorPosition.TOP_CENTER -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
        IndicatorPosition.BOTTOM_RIGHT -> Gravity.BOTTOM or Gravity.END
        IndicatorPosition.BOTTOM_LEFT -> Gravity.BOTTOM or Gravity.START
      }

    params.x =
      if (settings.position == IndicatorPosition.TOP_CENTER) 0 else dpToPx(settings.horizontalOffsetDp)
    params.y = dpToPx(settings.verticalOffsetDp + 24f)

    val makeTouchable = settings.tapOverlayOpensPrivacy && (showCamera || showMic)
    params.flags =
      if (makeTouchable) {
        params.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
      } else {
        params.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
      }
    view.isClickable = makeTouchable

    val isLandscape =
      resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val compactFullscreen = settings.autoDimInFullscreen && isLandscape

    view.update(settings, showCamera, showMic, compactFullscreen)
    try {
      if (view.isAttachedToWindow) {
        wm.updateViewLayout(view, params)
      }
    } catch (_: Throwable) {}
  }

  private fun removeOverlay() {
    val view = overlayView
    val wm = windowManager
    if (view != null && wm != null) {
      try {
        wm.removeViewImmediate(view)
      } catch (_: Throwable) {}
    }
    overlayView = null
    layoutParams = null
  }

  private fun dpToPx(dp: Float): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, resources.displayMetrics)
      .roundToInt()

  companion object {
    private const val CHANNEL_ID = "privacy_dot_monitor_channel"
    private const val NOTIFICATION_ID = 1042
    private const val RESTART_REQUEST_CODE = 1043

    @Volatile private var explicitlyStopped = false

    fun start(context: Context) {
      val ctx = context.applicationContext
      explicitlyStopped = false
      BootStateMirror.setMasterEnabled(ctx, true)
      PrivacyWatchdogJobService.schedule(ctx)
      val intent = Intent(ctx, PrivacyKeepAliveService::class.java)
      try {
        ContextCompat.startForegroundService(ctx, intent)
      } catch (_: Throwable) {
        // Android 12+ background start restrictions: watchdog JobService will bring it up
        PrivacyWatchdogJobService.schedule(ctx)
      }
    }

    fun stop(context: Context) {
      val ctx = context.applicationContext
      explicitlyStopped = true
      BootStateMirror.setMasterEnabled(ctx, false)
      PrivacyWatchdogJobService.cancel(ctx)
      val intent = Intent(ctx, PrivacyKeepAliveService::class.java)
      try {
        ctx.stopService(intent)
      } catch (_: Throwable) {}
    }
  }
}

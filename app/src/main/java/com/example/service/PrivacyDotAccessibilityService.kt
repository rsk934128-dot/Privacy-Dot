package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrivacyDotAccessibilityService : AccessibilityService() {

  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var windowManager: WindowManager? = null
  private var overlayView: IndicatorOverlayView? = null
  private var layoutParams: WindowManager.LayoutParams? = null
  private val appLabelCache = mutableMapOf<String, String>()
  @Volatile private var currentSettings = IndicatorSettings()

  override fun onServiceConnected() {
    super.onServiceConnected()
    PrivacyMonitorManager.ensureStarted(applicationContext)
    PrivacyMonitorManager.setAccessibilityConnected(true)

    val wm = getSystemService(WINDOW_SERVICE) as? WindowManager ?: return
    windowManager = wm

    val view =
      IndicatorOverlayView(this).apply {
        contentDescription = "Privacy indicator. Tap to open Privacy Controls"
        isClickable = true
        setOnClickListener {
          if (currentSettings.tapOverlayOpensPrivacy) {
            IndicatorOverlayView.openPrivacyControls(this@PrivacyDotAccessibilityService)
          }
        }
      }
    val params =
      WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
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
    layoutParams = params
    overlayView = view

    try {
      wm.addView(view, params)
    } catch (_: Throwable) {
      overlayView = null
    }

    val settingsRepo = SettingsRepository(applicationContext)
    serviceScope.launch {
      val initialSettings = settingsRepo.settingsFlow.first()
      if (initialSettings.masterEnabled) {
        PrivacyKeepAliveService.start(applicationContext)
      }

      combine(PrivacyMonitorManager.state, settingsRepo.settingsFlow) { monitorState, settings ->
          monitorState to settings
        }
        .collect { (monitorState, settings) ->
          currentSettings = settings
          // If PrivacyKeepAliveService is actively drawing via SYSTEM_ALERT_WINDOW, hide this
          // secondary overlay to avoid duplicate dots while keeping app-name tracking active.
          val keepAliveDrawsOverlay =
            monitorState.isKeepAliveRunning && Settings.canDrawOverlays(this@PrivacyDotAccessibilityService)
          val suppressForModernOs =
            settings.autoHideOnModernAndroid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
          val isPausedNow = settings.isPaused()
          val allowedForApp =
            settings.shouldShowForPackage(monitorState.currentForegroundPackage)

          val showCamera =
            !keepAliveDrawsOverlay &&
              settings.masterEnabled &&
              !isPausedNow &&
              settings.cameraEnabled &&
              (monitorState.isTestCameraActive ||
                (!suppressForModernOs && allowedForApp && monitorState.isCameraActive))
          val showMic =
            !keepAliveDrawsOverlay &&
              settings.masterEnabled &&
              !isPausedNow &&
              settings.micEnabled &&
              (monitorState.isTestMicActive ||
                (!suppressForModernOs && allowedForApp && monitorState.isMicActive))

          updateOverlay(settings, showCamera, showMic)
        }
    }
  }

  override fun onTaskRemoved(rootIntent: Intent?) {
    super.onTaskRemoved(rootIntent)
    serviceScope.launch(Dispatchers.IO) {
      val enabled =
        try {
          SettingsRepository(applicationContext).settingsFlow.first().masterEnabled
        } catch (_: Throwable) {
          true
        }
      if (enabled) {
        PrivacyKeepAliveService.start(applicationContext)
      }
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

  private fun dpToPx(dp: Float): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, resources.displayMetrics)
      .roundToInt()

  override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
    val pkg = event.packageName?.toString()?.takeIf { it.isNotBlank() } ?: return
    if (pkg == "com.android.systemui") return

    val label =
      appLabelCache.getOrPut(pkg) {
        try {
          val info = packageManager.getApplicationInfo(pkg, 0)
          packageManager.getApplicationLabel(info).toString()
        } catch (_: PackageManager.NameNotFoundException) {
          pkg
        } catch (_: Throwable) {
          pkg
        }
      }
    PrivacyMonitorManager.updateForegroundApp(pkg, label)
  }

  override fun onInterrupt() {}

  override fun onUnbind(intent: Intent?): Boolean {
    cleanupOverlay()
    return super.onUnbind(intent)
  }

  override fun onDestroy() {
    cleanupOverlay()
    serviceScope.cancel()
    super.onDestroy()
  }

  private fun cleanupOverlay() {
    PrivacyMonitorManager.setAccessibilityConnected(false)
    val view = overlayView
    val wm = windowManager
    if (view != null && wm != null) {
      try {
        wm.removeViewImmediate(view)
      } catch (_: Throwable) {}
    }
    overlayView = null
  }
}

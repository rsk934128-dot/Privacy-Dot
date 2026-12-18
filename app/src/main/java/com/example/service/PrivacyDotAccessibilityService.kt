package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.PixelFormat
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import com.example.data.IndicatorPosition
import com.example.data.IndicatorSettings
import com.example.data.SettingsRepository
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

  override fun onServiceConnected() {
    super.onServiceConnected()
    PrivacyMonitorManager.ensureStarted(applicationContext)
    PrivacyMonitorManager.setAccessibilityConnected(true)

    val wm = getSystemService(WINDOW_SERVICE) as? WindowManager ?: return
    windowManager = wm

    val view = IndicatorOverlayView(this)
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
      )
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
          // If PrivacyKeepAliveService is actively drawing via SYSTEM_ALERT_WINDOW, hide this
          // secondary overlay to avoid duplicate dots while keeping app-name tracking active.
          val keepAliveDrawsOverlay =
            monitorState.isKeepAliveRunning && Settings.canDrawOverlays(this@PrivacyDotAccessibilityService)
          val suppressForModernOs =
            settings.autoHideOnModernAndroid &&
              android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S

          val showCamera =
            !keepAliveDrawsOverlay &&
              settings.masterEnabled &&
              settings.cameraEnabled &&
              (monitorState.isTestCameraActive ||
                (!suppressForModernOs && monitorState.isCameraActive))
          val showMic =
            !keepAliveDrawsOverlay &&
              settings.masterEnabled &&
              settings.micEnabled &&
              (monitorState.isTestMicActive ||
                (!suppressForModernOs && monitorState.isMicActive))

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

    view.update(settings, showCamera, showMic)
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

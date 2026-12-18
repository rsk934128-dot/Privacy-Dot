package com.example.monitor

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.AudioRecordingConfiguration
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AccessLogEntity
import com.example.data.AccessLogRepository
import com.example.data.AppDatabase
import com.example.data.IndicatorSettings
import com.example.data.SettingsRepository
import com.example.service.PrivacyDotAccessibilityService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PrivacyMonitorState(
  val isCameraActive: Boolean = false,
  val isMicActive: Boolean = false,
  val isTestCameraActive: Boolean = false,
  val isTestMicActive: Boolean = false,
  val isAccessibilityConnected: Boolean = false,
  val isKeepAliveRunning: Boolean = false,
  val hasOverlayPermission: Boolean = false,
  val currentForegroundPackage: String = "",
  val currentForegroundAppName: String = "",
  val activeCameraCount: Int = 0,
  val activeMicCount: Int = 0,
)

object PrivacyMonitorManager {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private val _state = MutableStateFlow(PrivacyMonitorState())
  val state: StateFlow<PrivacyMonitorState> = _state.asStateFlow()

  @Volatile private var initialized = false
  @Volatile private var monitorThread: HandlerThread? = null
  @Volatile private var monitorHandler: Handler? = null
  @Volatile private var appContext: Context? = null

  @Volatile private var latestSettings = IndicatorSettings()
  @Volatile private var logRepository: AccessLogRepository? = null

  private val unavailableCameras = mutableSetOf<String>()
  private var cameraSessionStartMillis: Long = 0L
  private var cameraSessionPkg: String = ""
  private var cameraSessionApp: String = ""
  private var cameraSessionIsTest: Boolean = false

  private var micSessionStartMillis: Long = 0L
  private var micSessionPkg: String = ""
  private var micSessionApp: String = ""
  private var micSessionIsTest: Boolean = false

  private var testCameraJob: Job? = null
  private var testMicJob: Job? = null

  private var cameraCallback: CameraManager.AvailabilityCallback? = null
  private var audioCallback: AudioManager.AudioRecordingCallback? = null

  @Synchronized
  fun ensureStarted(context: Context) {
    val ctx = context.applicationContext
    appContext = ctx
    if (logRepository == null) {
      val db = AppDatabase.getInstance(ctx)
      logRepository = AccessLogRepository(db.accessLogDao())
    }

    if (initialized) return
    initialized = true

    scope.launch {
      SettingsRepository(ctx).settingsFlow.collect { settings ->
        latestSettings = settings
      }
    }

    val thread = HandlerThread("PrivacyDotHardwareMonitor").apply { start() }
    monitorThread = thread
    val handler = Handler(thread.looper)
    monitorHandler = handler

    registerCameraMonitor(ctx, handler)
    registerAudioMonitor(ctx, handler)
  }

  private fun registerCameraMonitor(context: Context, handler: Handler) {
    val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
    val callback =
      object : CameraManager.AvailabilityCallback() {
        override fun onCameraAvailable(cameraId: String) {
          val becameIdle = synchronized(unavailableCameras) {
            unavailableCameras.remove(cameraId)
            unavailableCameras.isEmpty()
          }
          val count = synchronized(unavailableCameras) { unavailableCameras.size }
          if (becameIdle) {
            onHardwareCameraChanged(active = false, activeCount = 0)
          } else {
            _state.update { it.copy(activeCameraCount = count) }
          }
        }

        override fun onCameraUnavailable(cameraId: String) {
          val becameActive = synchronized(unavailableCameras) {
            val wasEmpty = unavailableCameras.isEmpty()
            unavailableCameras.add(cameraId)
            wasEmpty
          }
          val count = synchronized(unavailableCameras) { unavailableCameras.size }
          if (becameActive) {
            onHardwareCameraChanged(active = true, activeCount = count)
          } else {
            _state.update { it.copy(activeCameraCount = count) }
          }
        }
      }
    cameraCallback = callback
    try {
      cameraManager.registerAvailabilityCallback(callback, handler)
    } catch (_: Throwable) {
      // Ignore on devices without camera service
    }
  }

  private fun registerAudioMonitor(context: Context, handler: Handler) {
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
    val callback =
      object : AudioManager.AudioRecordingCallback() {
        override fun onRecordingConfigChanged(configs: MutableList<AudioRecordingConfiguration>?) {
          val count = configs?.size ?: 0
          onHardwareMicChanged(active = count > 0, activeCount = count)
        }
      }
    audioCallback = callback
    try {
      audioManager.registerAudioRecordingCallback(callback, handler)
      val initialCount = audioManager.activeRecordingConfigurations.size
      if (initialCount > 0) {
        onHardwareMicChanged(active = true, activeCount = initialCount)
      }
    } catch (_: Throwable) {
      // Ignore on unsupported devices
    }
  }

  private fun onHardwareCameraChanged(active: Boolean, activeCount: Int) {
    val prev = _state.value.isCameraActive
    _state.update { it.copy(isCameraActive = active, activeCameraCount = activeCount) }
    if (!prev && active) {
      val current = _state.value
      cameraSessionStartMillis = System.currentTimeMillis()
      cameraSessionPkg = current.currentForegroundPackage
      cameraSessionApp = current.currentForegroundAppName
      cameraSessionIsTest = current.currentForegroundPackage == appContext?.packageName
      if (latestSettings.masterEnabled && latestSettings.cameraEnabled) {
        if (latestSettings.vibrateOnAccess) {
          triggerHapticPulse()
        }
        if (latestSettings.backgroundAlertEnabled && !cameraSessionIsTest) {
          postSensorAlertNotification(isCamera = true, appName = cameraSessionApp)
        }
      }
    } else if (prev && !active && cameraSessionStartMillis > 0L) {
      val startedAt = cameraSessionStartMillis
      val duration = (System.currentTimeMillis() - startedAt).coerceAtLeast(400L)
      val pkg = cameraSessionPkg
      val app = cameraSessionApp
      val selfTest = cameraSessionIsTest
      cameraSessionStartMillis = 0L
      persistLog(
        sensorType = "CAMERA",
        packageName = pkg,
        appName = app,
        startedAtMillis = startedAt,
        durationMillis = duration,
        isSelfTest = selfTest,
      )
    }
  }

  private fun onHardwareMicChanged(active: Boolean, activeCount: Int) {
    val prev = _state.value.isMicActive
    _state.update { it.copy(isMicActive = active, activeMicCount = activeCount) }
    if (!prev && active) {
      val current = _state.value
      micSessionStartMillis = System.currentTimeMillis()
      micSessionPkg = current.currentForegroundPackage
      micSessionApp = current.currentForegroundAppName
      micSessionIsTest = current.currentForegroundPackage == appContext?.packageName
      if (latestSettings.masterEnabled && latestSettings.micEnabled) {
        if (latestSettings.vibrateOnAccess) {
          triggerHapticPulse()
        }
        if (latestSettings.backgroundAlertEnabled && !micSessionIsTest) {
          postSensorAlertNotification(isCamera = false, appName = micSessionApp)
        }
      }
    } else if (prev && !active && micSessionStartMillis > 0L) {
      val startedAt = micSessionStartMillis
      val duration = (System.currentTimeMillis() - startedAt).coerceAtLeast(400L)
      val pkg = micSessionPkg
      val app = micSessionApp
      val selfTest = micSessionIsTest
      micSessionStartMillis = 0L
      persistLog(
        sensorType = "MICROPHONE",
        packageName = pkg,
        appName = app,
        startedAtMillis = startedAt,
        durationMillis = duration,
        isSelfTest = selfTest,
      )
    }
  }

  private fun persistLog(
    sensorType: String,
    packageName: String,
    appName: String,
    startedAtMillis: Long,
    durationMillis: Long,
    isSelfTest: Boolean,
  ) {
    if (!latestSettings.logHistoryEnabled) return
    val repo = logRepository ?: return
    val resolvedPkg = packageName.ifBlank { "system" }
    val resolvedName = appName.ifBlank { "System / Background App" }
    scope.launch {
      repo.insert(
        AccessLogEntity(
          sensorType = sensorType,
          packageName = resolvedPkg,
          appName = resolvedName,
          startedAtMillis = startedAtMillis,
          durationMillis = durationMillis,
          isSelfTest = isSelfTest,
        )
      )
    }
  }

  fun updateForegroundApp(packageName: String, appName: String) {
    _state.update {
      it.copy(
        currentForegroundPackage = packageName,
        currentForegroundAppName = appName,
      )
    }
  }

  fun setAccessibilityConnected(connected: Boolean) {
    _state.update { it.copy(isAccessibilityConnected = connected) }
  }

  fun setKeepAliveRunning(running: Boolean) {
    _state.update { it.copy(isKeepAliveRunning = running) }
  }

  fun setOverlayPermissionGranted(granted: Boolean) {
    _state.update { it.copy(hasOverlayPermission = granted) }
  }

  fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
    return pm.isIgnoringBatteryOptimizations(context.packageName)
  }

  fun triggerPreviewIndicator(camera: Boolean, mic: Boolean, durationMs: Long = 3500L) {
    val ctx = appContext
    val pkg = ctx?.packageName ?: "com.example"
    if (camera) {
      testCameraJob?.cancel()
      _state.update { it.copy(isTestCameraActive = true) }
      if (latestSettings.vibrateOnAccess && latestSettings.masterEnabled) {
        triggerHapticPulse()
      }
      val start = System.currentTimeMillis()
      testCameraJob =
        scope.launch {
          delay(durationMs)
          _state.update { it.copy(isTestCameraActive = false) }
          persistLog(
            sensorType = "CAMERA",
            packageName = pkg,
            appName = "Privacy Dot (LED Test)",
            startedAtMillis = start,
            durationMillis = durationMs,
            isSelfTest = true,
          )
        }
    }
    if (mic) {
      testMicJob?.cancel()
      _state.update { it.copy(isTestMicActive = true) }
      if (!camera && latestSettings.vibrateOnAccess && latestSettings.masterEnabled) {
        triggerHapticPulse()
      }
      val start = System.currentTimeMillis()
      testMicJob =
        scope.launch {
          delay(durationMs)
          _state.update { it.copy(isTestMicActive = false) }
          persistLog(
            sensorType = "MICROPHONE",
            packageName = pkg,
            appName = "Privacy Dot (LED Test)",
            startedAtMillis = start,
            durationMillis = durationMs,
            isSelfTest = true,
          )
        }
    }
  }

  fun stopPreviewIndicators() {
    testCameraJob?.cancel()
    testMicJob?.cancel()
    _state.update { it.copy(isTestCameraActive = false, isTestMicActive = false) }
  }

  fun isAccessibilityServiceEnabled(context: Context): Boolean {
    if (_state.value.isAccessibilityConnected) return true
    val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
    val enabledList = am?.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
    val expectedId = ComponentName(context, PrivacyDotAccessibilityService::class.java).flattenToShortString()
    val expectedFullId = ComponentName(context, PrivacyDotAccessibilityService::class.java).flattenToString()
    if (enabledList?.any {
        val id = it.id ?: ""
        id.equals(expectedId, ignoreCase = true) || id.equals(expectedFullId, ignoreCase = true)
      } == true
    ) {
      return true
    }
    val enabledSetting =
      Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
      ) ?: return false
    return enabledSetting.contains(expectedId, ignoreCase = true) ||
      enabledSetting.contains(expectedFullId, ignoreCase = true)
  }

  private const val ALERT_CHANNEL_ID = "privacy_dot_alert_channel"
  private const val ALERT_NOTIFICATION_ID_CAM = 2041
  private const val ALERT_NOTIFICATION_ID_MIC = 2042

  private fun postSensorAlertNotification(isCamera: Boolean, appName: String) {
    val ctx = appContext ?: return
    try {
      val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel =
          NotificationChannel(
              ALERT_CHANNEL_ID,
              "Sensor Access Alerts",
              NotificationManager.IMPORTANCE_DEFAULT,
            )
            .apply {
              description = "Notifies which app just activated your Camera or Microphone."
              enableVibration(false)
            }
        manager.createNotificationChannel(channel)
      }

      val openIntent =
        Intent(ctx, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
      val pendingOpen =
        PendingIntent.getActivity(
          ctx,
          if (isCamera) 10 else 11,
          openIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

      val sensorLabel = if (isCamera) "Camera" else "Microphone"
      val resolvedApp = appName.ifBlank { "System / Background App" }
      val notification =
        NotificationCompat.Builder(ctx, ALERT_CHANNEL_ID)
          .setSmallIcon(R.mipmap.ic_launcher_round)
          .setContentTitle("$sensorLabel Accessed")
          .setContentText("$resolvedApp is using your $sensorLabel")
          .setAutoCancel(true)
          .setPriority(NotificationCompat.PRIORITY_DEFAULT)
          .setContentIntent(pendingOpen)
          .build()

      manager.notify(
        if (isCamera) ALERT_NOTIFICATION_ID_CAM else ALERT_NOTIFICATION_ID_MIC,
        notification,
      )
    } catch (_: Throwable) {}
  }

  @Suppress("DEPRECATION")
  private fun triggerHapticPulse() {
    val ctx = appContext ?: return
    try {
      val vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          val manager = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
          manager?.defaultVibrator
        } else {
          ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
      if (!vibrator.hasVibrator()) return
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE))
      } else {
        vibrator.vibrate(45L)
      }
    } catch (_: Throwable) {
      // Safe fallback
    }
  }
}

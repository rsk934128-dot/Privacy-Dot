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
import com.example.data.BootStateMirror
import com.example.data.DetectionSource
import com.example.data.IndicatorSettings
import com.example.data.SensorType
import com.example.data.SettingsRepository
import com.example.data.hapticPatternFor
import com.example.data.isEffectivelyActive
import com.example.data.isSuspiciousAccess
import com.example.data.shouldShowForPackage
import com.example.service.PrivacyDotAccessibilityService
import com.example.service.PrivacyDotTileService
import com.example.shizuku.PrivilegedSensorSnapshot
import com.example.shizuku.ShizukuManager
import com.example.shizuku.ShizukuSensorProbe
import com.example.widget.PrivacyStatusWidgetProvider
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
  val cameraSource: DetectionSource = DetectionSource.NONE,
  val micSource: DetectionSource = DetectionSource.NONE,
  val detectedCameraClientPkg: String = "",
  val detectedMicClientPkg: String = "",
  val fallbackPollActive: Boolean = false,
  val lastHealthCheckMillis: Long = 0L,
  val lastShizukuProbeSummary: String = "",
  val callbackReRegisterCount: Int = 0,
  val isFullscreenActive: Boolean = false,
  val reflectionCapabilities: ReflectionCapabilityReport = ReflectionCapabilityReport(),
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
  private var fallbackPollJob: Job? = null
  private var lastCallbackHealthMillis: Long = 0L
  private var lastShizukuAutoPollMillis: Long = 0L
  private var knownCameraIds: Set<String> = emptySet()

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

    val caps = SensorReflectionFallback.probeCapabilities(ctx)
    _state.update { it.copy(reflectionCapabilities = caps, lastHealthCheckMillis = System.currentTimeMillis()) }
    lastCallbackHealthMillis = System.currentTimeMillis()
    startFallbackPollingLoop(ctx)
  }

  /**
   * Safely unregisters and re-registers hardware callbacks (useful after OS privacy toggle changes,
   * aggressive OEM process freezes, or Android 16 camera priority shifts).
   */
  @Synchronized
  fun reRegisterCallbacks(context: Context? = appContext) {
    val ctx = context?.applicationContext ?: return
    val handler = monitorHandler ?: return
    val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    try {
      cameraCallback?.let { cm?.unregisterAvailabilityCallback(it) }
    } catch (_: Throwable) {}
    try {
      audioCallback?.let { am?.unregisterAudioRecordingCallback(it) }
    } catch (_: Throwable) {}
    registerCameraMonitor(ctx, handler)
    registerAudioMonitor(ctx, handler)
    lastCallbackHealthMillis = System.currentTimeMillis()
    _state.update {
      it.copy(
        callbackReRegisterCount = it.callbackReRegisterCount + 1,
        lastHealthCheckMillis = lastCallbackHealthMillis,
      )
    }
  }

  /**
   * Manual or scheduled privileged sensor probe via Shizuku (`dumpsys media.camera` & `audio`).
   * Reconciles active camera/mic states and resolves real client package names when available.
   */
  fun runPrivilegedSensorSync(onDone: ((PrivilegedSensorSnapshot) -> Unit)? = null) {
    scope.launch {
      val snapshot = ShizukuSensorProbe.probeActiveSensors()
      if (snapshot.success) {
        applyShizukuSnapshot(snapshot)
      } else {
        _state.update { it.copy(lastShizukuProbeSummary = snapshot.summary) }
      }
      onDone?.invoke(snapshot)
    }
  }

  private fun applyShizukuSnapshot(snapshot: PrivilegedSensorSnapshot) {
    val ctx = appContext
    val camLabel =
      if (snapshot.cameraClientPackage.isNotBlank() && ctx != null) {
        resolveAppLabel(ctx, snapshot.cameraClientPackage)
      } else ""
    val micLabel =
      if (snapshot.micClientPackage.isNotBlank() && ctx != null) {
        resolveAppLabel(ctx, snapshot.micClientPackage)
      } else ""

    _state.update {
      it.copy(
        detectedCameraClientPkg =
          if (snapshot.cameraActive) snapshot.cameraClientPackage else "",
        detectedMicClientPkg =
          if (snapshot.micActive) snapshot.micClientPackage else "",
        lastShizukuProbeSummary = snapshot.summary,
        lastHealthCheckMillis = snapshot.timestampMillis,
      )
    }

    // Reconcile camera state only if Shizuku clearly detects an active or idle mismatch
    if (snapshot.cameraActive != _state.value.isCameraActive) {
      onHardwareCameraChanged(
        active = snapshot.cameraActive,
        activeCount = if (snapshot.cameraActive) 1 else 0,
        source = DetectionSource.SHIZUKU_DUMPSYS,
        explicitPkg = snapshot.cameraClientPackage,
        explicitLabel = camLabel,
      )
    } else if (snapshot.cameraActive) {
      _state.update { it.copy(cameraSource = DetectionSource.SHIZUKU_DUMPSYS) }
    }

    if (snapshot.micActive != _state.value.isMicActive) {
      onHardwareMicChanged(
        active = snapshot.micActive,
        activeCount = if (snapshot.micActive) 1 else 0,
        source = DetectionSource.SHIZUKU_DUMPSYS,
        explicitPkg = snapshot.micClientPackage,
        explicitLabel = micLabel,
      )
    } else if (snapshot.micActive) {
      _state.update { it.copy(micSource = DetectionSource.SHIZUKU_DUMPSYS) }
    }
  }

  private fun startFallbackPollingLoop(ctx: Context) {
    fallbackPollJob?.cancel()
    fallbackPollJob =
      scope.launch {
        while (true) {
          delay(2_500L)
          val settings = latestSettings
          if (!settings.isEffectivelyActive() || !settings.fallbackPollingEnabled) {
            if (_state.value.fallbackPollActive) {
              _state.update { it.copy(fallbackPollActive = false) }
            }
            continue
          }

          val pm = ctx.getSystemService(Context.POWER_SERVICE) as? PowerManager
          val isInteractive = pm?.isInteractive ?: true
          if (!isInteractive) {
            if (_state.value.fallbackPollActive) {
              _state.update { it.copy(fallbackPollActive = false) }
            }
            continue
          }

          _state.update {
            it.copy(
              fallbackPollActive = true,
              lastHealthCheckMillis = System.currentTimeMillis(),
            )
          }

          // 1. Poll AudioManager.activeRecordingConfigurations + defensive package reflection
          val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
          if (am != null) {
            try {
              val configs = am.activeRecordingConfigurations
              val count = configs.size
              if (count > 0) {
                val reflectedPkg =
                  configs.firstNotNullOfOrNull { cfg ->
                    SensorReflectionFallback.extractAudioClientPackage(cfg)
                  }.orEmpty()
                val reflectedLabel =
                  if (reflectedPkg.isNotBlank()) resolveAppLabel(ctx, reflectedPkg) else ""
                if (reflectedPkg.isNotBlank()) {
                  _state.update { it.copy(detectedMicClientPkg = reflectedPkg) }
                }
                if (!_state.value.isMicActive || _state.value.activeMicCount != count) {
                  onHardwareMicChanged(
                    active = true,
                    activeCount = count,
                    source = DetectionSource.AUDIO_POLL,
                    explicitPkg = reflectedPkg,
                    explicitLabel = reflectedLabel,
                  )
                }
              } else {
                // 2. VoIP / Telephony call-mode fallback (catches Android 14–16 OEM calls where
                // activeRecordingConfigurations stays empty during calls)
                val mode = am.mode
                val inCallOrVoip =
                  mode == AudioManager.MODE_IN_CALL || mode == AudioManager.MODE_IN_COMMUNICATION
                if (inCallOrVoip) {
                  if (!_state.value.isMicActive) {
                    onHardwareMicChanged(
                      active = true,
                      activeCount = 1,
                      source = DetectionSource.VOIP_CALL_MODE,
                    )
                  }
                } else if (
                  _state.value.isMicActive &&
                    _state.value.micSource != DetectionSource.SHIZUKU_DUMPSYS
                ) {
                  onHardwareMicChanged(
                    active = false,
                    activeCount = 0,
                    source = DetectionSource.AUDIO_POLL,
                  )
                }
              }
            } catch (_: Throwable) {}
          }

          // 3. Camera ID list health check every 60s to catch dropped callbacks on Android 16 / OEMs
          val now = System.currentTimeMillis()
          if (now - lastCallbackHealthMillis >= 60_000L) {
            lastCallbackHealthMillis = now
            try {
              val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
              val ids = cm?.cameraIdList?.toSet().orEmpty()
              if (ids.isNotEmpty() && ids != knownCameraIds) {
                reRegisterCallbacks(ctx)
              }
            } catch (_: Throwable) {}
          }

          // 4. Optional privileged Shizuku dumpsys sync every 10s (opt-in toggle)
          if (settings.shizukuSensorSyncEnabled && now - lastShizukuAutoPollMillis >= 10_000L) {
            val shizuku = ShizukuManager.state.value
            if (shizuku.isRunning && shizuku.isPermissionGranted && !shizuku.isExecuting) {
              lastShizukuAutoPollMillis = now
              val snapshot = ShizukuSensorProbe.probeActiveSensors()
              if (snapshot.success) {
                applyShizukuSnapshot(snapshot)
              }
            }
          }
        }
      }
  }

  private fun resolveAppLabel(context: Context, packageName: String): String {
    return try {
      val info = context.packageManager.getApplicationInfo(packageName, 0)
      context.packageManager.getApplicationLabel(info).toString()
    } catch (_: Throwable) {
      packageName
    }
  }

  private fun registerCameraMonitor(context: Context, handler: Handler) {
    val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
    knownCameraIds =
      try {
        cameraManager.cameraIdList.toSet()
      } catch (_: Throwable) {
        emptySet()
      }
    val callback =
      SensorReflectionFallback.createAvailabilityCallback(
        onAvailable = { cameraId ->
          val becameIdle = synchronized(unavailableCameras) {
            unavailableCameras.remove(cameraId)
            unavailableCameras.isEmpty()
          }
          val count = synchronized(unavailableCameras) { unavailableCameras.size }
          if (becameIdle) {
            onHardwareCameraChanged(
              active = false,
              activeCount = 0,
              source = DetectionSource.CAMERA_CALLBACK,
            )
          } else {
            _state.update { it.copy(activeCameraCount = count) }
          }
        },
        onUnavailable = { cameraId ->
          val becameActive = synchronized(unavailableCameras) {
            val wasEmpty = unavailableCameras.isEmpty()
            unavailableCameras.add(cameraId)
            wasEmpty
          }
          val count = synchronized(unavailableCameras) { unavailableCameras.size }
          if (becameActive) {
            onHardwareCameraChanged(
              active = true,
              activeCount = count,
              source = DetectionSource.CAMERA_CALLBACK,
            )
          } else {
            _state.update { it.copy(activeCameraCount = count) }
          }
        },
        onAccessPrioritiesChanged = {
          // Android 10–16 signal that camera ownership shifted (e.g. popup/multi-window/privacy toggle)
          if (latestSettings.shizukuSensorSyncEnabled) {
            val shizuku = ShizukuManager.state.value
            if (shizuku.isRunning && shizuku.isPermissionGranted) {
              runPrivilegedSensorSync()
            }
          }
        },
      )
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
          val list = configs.orEmpty()
          val count = list.size
          val reflectedPkg =
            list.firstNotNullOfOrNull { cfg ->
              SensorReflectionFallback.extractAudioClientPackage(cfg)
            }.orEmpty()
          val reflectedLabel =
            if (reflectedPkg.isNotBlank()) resolveAppLabel(context, reflectedPkg) else ""
          if (reflectedPkg.isNotBlank()) {
            _state.update { it.copy(detectedMicClientPkg = reflectedPkg) }
          } else if (count == 0) {
            _state.update { it.copy(detectedMicClientPkg = "") }
          }
          onHardwareMicChanged(
            active = count > 0,
            activeCount = count,
            source = DetectionSource.AUDIO_CALLBACK,
            explicitPkg = reflectedPkg,
            explicitLabel = reflectedLabel,
          )
        }
      }
    audioCallback = callback
    try {
      audioManager.registerAudioRecordingCallback(callback, handler)
      val initialConfigs = audioManager.activeRecordingConfigurations
      if (initialConfigs.isNotEmpty()) {
        val reflectedPkg =
          initialConfigs.firstNotNullOfOrNull { cfg ->
            SensorReflectionFallback.extractAudioClientPackage(cfg)
          }.orEmpty()
        onHardwareMicChanged(
          active = true,
          activeCount = initialConfigs.size,
          source = DetectionSource.AUDIO_CALLBACK,
          explicitPkg = reflectedPkg,
          explicitLabel = if (reflectedPkg.isNotBlank()) resolveAppLabel(context, reflectedPkg) else "",
        )
      }
    } catch (_: Throwable) {
      // Ignore on unsupported devices
    }
  }

  private fun onHardwareCameraChanged(
    active: Boolean,
    activeCount: Int,
    source: DetectionSource = DetectionSource.CAMERA_CALLBACK,
    explicitPkg: String = "",
    explicitLabel: String = "",
  ) {
    val prev = _state.value.isCameraActive
    _state.update {
      it.copy(
        isCameraActive = active,
        activeCameraCount = activeCount,
        cameraSource = if (active) source else DetectionSource.NONE,
        detectedCameraClientPkg =
          if (active) explicitPkg.ifBlank { it.detectedCameraClientPkg } else "",
      )
    }
    if (!prev && active) {
      val current = _state.value
      cameraSessionStartMillis = System.currentTimeMillis()
      cameraSessionPkg = explicitPkg.ifBlank { current.currentForegroundPackage }
      cameraSessionApp = explicitLabel.ifBlank { current.currentForegroundAppName }
      cameraSessionIsTest = cameraSessionPkg == appContext?.packageName
      val allowedForApp = latestSettings.shouldShowForPackage(cameraSessionPkg)
      val ctx = appContext
      val isScreenOff =
        (ctx?.getSystemService(Context.POWER_SERVICE) as? PowerManager)?.isInteractive == false
      val suspicious =
        !cameraSessionIsTest && latestSettings.isSuspiciousAccess(cameraSessionPkg, isScreenOff)
      val suspiciousReason =
        when {
          !suspicious -> ""
          latestSettings.screenOffAlertEnabled && isScreenOff -> "Screen Off"
          cameraSessionPkg.isNotBlank() &&
            latestSettings.watchlistPackages.contains(cameraSessionPkg) -> "Watchlist App"
          else -> "Suspicious"
        }
      if (latestSettings.isEffectivelyActive() && latestSettings.cameraEnabled && allowedForApp) {
        if (ctx != null && !cameraSessionIsTest) {
          BootStateMirror.recordTodaySensorEvent(ctx, isCamera = true)
        }
        if (latestSettings.vibrateOnAccess || suspicious) {
          triggerHapticPulse(SensorType.CAMERA, suspicious)
        }
        if (suspicious || (latestSettings.backgroundAlertEnabled && !cameraSessionIsTest)) {
          postSensorAlertNotification(
            isCamera = true,
            appName = cameraSessionApp,
            suspicious = suspicious,
            reason = suspiciousReason,
          )
        }
      }
      if (ctx != null) {
        PrivacyDotTileService.requestRefresh(ctx)
        PrivacyStatusWidgetProvider.updateAll(ctx)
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
      appContext?.let { ctx ->
        PrivacyDotTileService.requestRefresh(ctx)
        PrivacyStatusWidgetProvider.updateAll(ctx)
      }
    }
  }

  private fun onHardwareMicChanged(
    active: Boolean,
    activeCount: Int,
    source: DetectionSource = DetectionSource.AUDIO_CALLBACK,
    explicitPkg: String = "",
    explicitLabel: String = "",
  ) {
    val prev = _state.value.isMicActive
    _state.update {
      it.copy(
        isMicActive = active,
        activeMicCount = activeCount,
        micSource = if (active) source else DetectionSource.NONE,
        detectedMicClientPkg = if (active) explicitPkg.ifBlank { it.detectedMicClientPkg } else "",
      )
    }
    if (!prev && active) {
      val current = _state.value
      micSessionStartMillis = System.currentTimeMillis()
      micSessionPkg = explicitPkg.ifBlank { current.currentForegroundPackage }
      micSessionApp = explicitLabel.ifBlank { current.currentForegroundAppName }
      micSessionIsTest = micSessionPkg == appContext?.packageName
      val allowedForApp = latestSettings.shouldShowForPackage(micSessionPkg)
      val ctx = appContext
      val isScreenOff =
        (ctx?.getSystemService(Context.POWER_SERVICE) as? PowerManager)?.isInteractive == false
      val suspicious =
        !micSessionIsTest && latestSettings.isSuspiciousAccess(micSessionPkg, isScreenOff)
      val suspiciousReason =
        when {
          !suspicious -> ""
          latestSettings.screenOffAlertEnabled && isScreenOff -> "Screen Off"
          micSessionPkg.isNotBlank() &&
            latestSettings.watchlistPackages.contains(micSessionPkg) -> "Watchlist App"
          else -> "Suspicious"
        }
      if (latestSettings.isEffectivelyActive() && latestSettings.micEnabled && allowedForApp) {
        if (ctx != null && !micSessionIsTest) {
          BootStateMirror.recordTodaySensorEvent(ctx, isCamera = false)
        }
        if (latestSettings.vibrateOnAccess || suspicious) {
          triggerHapticPulse(SensorType.MICROPHONE, suspicious)
        }
        if (suspicious || (latestSettings.backgroundAlertEnabled && !micSessionIsTest)) {
          postSensorAlertNotification(
            isCamera = false,
            appName = micSessionApp,
            suspicious = suspicious,
            reason = suspiciousReason,
          )
        }
      }
      if (ctx != null) {
        PrivacyDotTileService.requestRefresh(ctx)
        PrivacyStatusWidgetProvider.updateAll(ctx)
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
      appContext?.let { ctx ->
        PrivacyDotTileService.requestRefresh(ctx)
        PrivacyStatusWidgetProvider.updateAll(ctx)
      }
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
      if (latestSettings.vibrateOnAccess && latestSettings.isEffectivelyActive()) {
        triggerHapticPulse(SensorType.CAMERA, suspicious = false)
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
      if (!camera && latestSettings.vibrateOnAccess && latestSettings.isEffectivelyActive()) {
        triggerHapticPulse(SensorType.MICROPHONE, suspicious = false)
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
  private const val SUSPICIOUS_CHANNEL_ID = "privacy_dot_suspicious_channel"
  private const val ALERT_NOTIFICATION_ID_CAM = 2041
  private const val ALERT_NOTIFICATION_ID_MIC = 2042
  private const val ALERT_NOTIFICATION_ID_SUSPICIOUS_CAM = 2051
  private const val ALERT_NOTIFICATION_ID_SUSPICIOUS_MIC = 2052

  private fun postSensorAlertNotification(
    isCamera: Boolean,
    appName: String,
    suspicious: Boolean = false,
    reason: String = "",
  ) {
    val ctx = appContext ?: return
    try {
      val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
      val channelId = if (suspicious) SUSPICIOUS_CHANNEL_ID else ALERT_CHANNEL_ID
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel =
          if (suspicious) {
            NotificationChannel(
                SUSPICIOUS_CHANNEL_ID,
                "Suspicious Sensor Alerts",
                NotificationManager.IMPORTANCE_HIGH,
              )
              .apply {
                description = "High-priority alerts for screen-off or watchlist app camera/mic access."
                enableVibration(false)
              }
          } else {
            NotificationChannel(
                ALERT_CHANNEL_ID,
                "Sensor Access Alerts",
                NotificationManager.IMPORTANCE_DEFAULT,
              )
              .apply {
                description = "Notifies which app just activated your Camera or Microphone."
                enableVibration(false)
              }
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
          if (suspicious) (if (isCamera) 20 else 21) else (if (isCamera) 10 else 11),
          openIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

      val sensorLabel = if (isCamera) "Camera" else "Microphone"
      val resolvedApp = appName.ifBlank { "System / Background App" }
      val title =
        if (suspicious) {
          val suffix = if (reason.isNotBlank()) " ($reason)" else ""
          "Suspicious $sensorLabel Alert$suffix"
        } else {
          "$sensorLabel Accessed"
        }
      val body =
        if (suspicious) {
          "$resolvedApp accessed your $sensorLabel while flagged. Tap to review."
        } else {
          "$resolvedApp is using your $sensorLabel"
        }

      val notification =
        NotificationCompat.Builder(ctx, channelId)
          .setSmallIcon(R.mipmap.ic_launcher_round)
          .setContentTitle(title)
          .setContentText(body)
          .setAutoCancel(true)
          .setPriority(
            if (suspicious) NotificationCompat.PRIORITY_HIGH
            else NotificationCompat.PRIORITY_DEFAULT
          )
          .setCategory(
            if (suspicious) NotificationCompat.CATEGORY_ALARM
            else NotificationCompat.CATEGORY_STATUS
          )
          .setContentIntent(pendingOpen)
          .build()

      val notificationId =
        when {
          suspicious && isCamera -> ALERT_NOTIFICATION_ID_SUSPICIOUS_CAM
          suspicious && !isCamera -> ALERT_NOTIFICATION_ID_SUSPICIOUS_MIC
          isCamera -> ALERT_NOTIFICATION_ID_CAM
          else -> ALERT_NOTIFICATION_ID_MIC
        }
      manager.notify(notificationId, notification)
    } catch (_: Throwable) {}
  }

  @Suppress("DEPRECATION")
  private fun triggerHapticPulse(sensorType: SensorType, suspicious: Boolean) {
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
      val pattern = hapticPatternFor(sensorType, suspicious)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
      } else {
        vibrator.vibrate(pattern, -1)
      }
    } catch (_: Throwable) {
      // Safe fallback
    }
  }
}

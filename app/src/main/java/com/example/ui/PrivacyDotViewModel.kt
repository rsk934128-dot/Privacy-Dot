package com.example.ui

import android.app.Application
import android.content.Context
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccessLogEntity
import com.example.data.AccessLogRepository
import com.example.data.AppDatabase
import com.example.data.AppFilterMode
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.IndicatorPosition
import com.example.data.IndicatorSettings
import com.example.data.IndicatorStyle
import com.example.data.LogRetentionPeriod
import com.example.data.SettingsRepository
import com.example.data.computeNextMidnightMillis
import com.example.data.cutoffMillis
import com.example.monitor.HardwareSelfTester
import com.example.monitor.InstalledAppItem
import com.example.monitor.InstalledAppsHelper
import com.example.monitor.PrivacyMonitorManager
import com.example.monitor.PrivacyMonitorState
import com.example.service.PrivacyDotTileService
import com.example.service.PrivacyKeepAliveService
import com.example.service.PrivacyWatchdogJobService
import com.example.shizuku.ShizukuManager
import com.example.shizuku.ShizukuUiState
import com.example.widget.PrivacyStatusWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PrivacyDotViewModel(application: Application) : AndroidViewModel(application) {

  private val settingsRepo = SettingsRepository(application)
  private val logRepo = AccessLogRepository(AppDatabase.getInstance(application).accessLogDao())

  val settings: StateFlow<IndicatorSettings> =
    settingsRepo.settingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = IndicatorSettings(),
    )

  val monitorState: StateFlow<PrivacyMonitorState> = PrivacyMonitorManager.state

  val shizukuState: StateFlow<ShizukuUiState> = ShizukuManager.state

  val accessLogs: StateFlow<List<AccessLogEntity>> =
    logRepo.allLogs.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _isAccessibilityEnabled = MutableStateFlow(false)
  val isAccessibilityEnabled: StateFlow<Boolean> = _isAccessibilityEnabled.asStateFlow()

  private val _hasOverlayPermission = MutableStateFlow(false)
  val hasOverlayPermission: StateFlow<Boolean> = _hasOverlayPermission.asStateFlow()

  private val _isBatteryUnrestricted = MutableStateFlow(true)
  val isBatteryUnrestricted: StateFlow<Boolean> = _isBatteryUnrestricted.asStateFlow()

  private val _isWatchdogScheduled = MutableStateFlow(false)
  val isWatchdogScheduled: StateFlow<Boolean> = _isWatchdogScheduled.asStateFlow()

  private val _isProbingHardware = MutableStateFlow(false)
  val isProbingHardware: StateFlow<Boolean> = _isProbingHardware.asStateFlow()

  private val _installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
  val installedApps: StateFlow<List<InstalledAppItem>> = _installedApps.asStateFlow()

  private val _isLoadingApps = MutableStateFlow(false)
  val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

  private val _settingsLoaded = MutableStateFlow(false)
  val settingsLoaded: StateFlow<Boolean> = _settingsLoaded.asStateFlow()

  private val _statusToast = MutableStateFlow<String?>(null)
  val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

  init {
    PrivacyMonitorManager.ensureStarted(application)
    ShizukuManager.init(application)
    refreshSystemPermissions(application)
    viewModelScope.launch {
      val current = settingsRepo.settingsFlow.first()
      _settingsLoaded.value = true
      pruneOldLogs(current.logRetentionPeriod)
      if (current.masterEnabled) {
        PrivacyKeepAliveService.start(application)
      }
      PrivacyDotTileService.requestRefresh(application)
      PrivacyStatusWidgetProvider.updateAll(application)
    }
  }

  fun refreshSystemPermissions(context: Context = getApplication()) {
    _isAccessibilityEnabled.value = PrivacyMonitorManager.isAccessibilityServiceEnabled(context)
    val canDraw = Settings.canDrawOverlays(context)
    _hasOverlayPermission.value = canDraw
    PrivacyMonitorManager.setOverlayPermissionGranted(canDraw)
    _isBatteryUnrestricted.value = PrivacyMonitorManager.isIgnoringBatteryOptimizations(context)
    ShizukuManager.refreshStatus(context)

    viewModelScope.launch {
      val masterEnabled = settingsRepo.settingsFlow.first().masterEnabled
      if (masterEnabled) {
        PrivacyWatchdogJobService.schedule(context)
        PrivacyKeepAliveService.start(context)
      }
      _isWatchdogScheduled.value = PrivacyWatchdogJobService.isScheduled(context)
    }
  }

  fun requestShizukuPermission() {
    ShizukuManager.requestPermission()
  }

  fun runShizukuCommand(command: String, successMsg: String, failedMsg: String) {
    ShizukuManager.executeShellCommand(command) { ok ->
      _statusToast.value = if (ok) successMsg else failedMsg
    }
  }

  fun clearShizukuOutput() {
    ShizukuManager.clearOutput()
  }

  fun toggleLanguage() {
    val next =
      if (settings.value.language == AppLanguage.BENGALI) AppLanguage.ENGLISH else AppLanguage.BENGALI
    viewModelScope.launch { settingsRepo.setLanguage(next) }
  }

  fun setMasterEnabled(enabled: Boolean) {
    val app = getApplication<Application>()
    viewModelScope.launch {
      settingsRepo.setMasterEnabled(enabled)
      if (enabled) {
        PrivacyKeepAliveService.start(app)
      } else {
        PrivacyKeepAliveService.stop(app)
      }
      PrivacyDotTileService.requestRefresh(app)
      PrivacyStatusWidgetProvider.updateAll(app)
    }
  }

  fun setCameraEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setCameraEnabled(enabled) }
  }

  fun setMicEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setMicEnabled(enabled) }
  }

  fun setVibrateOnAccess(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setVibrateOnAccess(enabled) }
  }

  fun setLogHistoryEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setLogHistoryEnabled(enabled) }
  }

  fun setAutoHideOnModernAndroid(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setAutoHideOnModernAndroid(enabled) }
  }

  fun setBackgroundAlertEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setBackgroundAlertEnabled(enabled) }
  }

  fun setScreenOffAlertEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setScreenOffAlertEnabled(enabled) }
  }

  fun toggleWatchlistPackage(packageName: String) {
    viewModelScope.launch { settingsRepo.toggleWatchlistPackage(packageName) }
  }

  fun clearWatchlistPackages() {
    viewModelScope.launch { settingsRepo.clearWatchlistPackages() }
  }

  fun setLogRetentionPeriod(
    period: LogRetentionPeriod,
    prunedMsgFormatter: ((Int) -> String)? = null,
  ) {
    viewModelScope.launch {
      settingsRepo.setLogRetentionPeriod(period)
      val deleted = pruneOldLogs(period)
      if (deleted > 0 && prunedMsgFormatter != null) {
        _statusToast.value = prunedMsgFormatter(deleted)
      }
    }
  }

  private suspend fun pruneOldLogs(period: LogRetentionPeriod): Int {
    val cutoff = period.cutoffMillis() ?: return 0
    return try {
      logRepo.deleteOlderThan(cutoff)
    } catch (_: Throwable) {
      0
    }
  }

  fun setAutoApplyShizukuOnBoot(enabled: Boolean) {
    viewModelScope.launch {
      settingsRepo.setAutoApplyShizukuOnBoot(enabled)
      if (enabled) {
        ShizukuManager.refreshStatus(getApplication())
      }
    }
  }

  fun setFallbackPollingEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setFallbackPollingEnabled(enabled) }
  }

  fun setShizukuSensorSyncEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setShizukuSensorSyncEnabled(enabled) }
  }

  fun setTapOverlayOpensPrivacy(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setTapOverlayOpensPrivacy(enabled) }
  }

  fun setAutoDimInFullscreen(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setAutoDimInFullscreen(enabled) }
  }

  fun setThemeMode(mode: AppThemeMode) {
    viewModelScope.launch { settingsRepo.setThemeMode(mode) }
  }

  fun setHideSelfTests(hide: Boolean) {
    viewModelScope.launch { settingsRepo.setHideSelfTests(hide) }
  }

  fun setOnboardingCompleted(completed: Boolean) {
    viewModelScope.launch { settingsRepo.setOnboardingCompleted(completed) }
  }

  fun pauseForDuration(durationMillis: Long) {
    val app = getApplication<Application>()
    val until = System.currentTimeMillis() + durationMillis.coerceAtLeast(60_000L)
    viewModelScope.launch {
      settingsRepo.setPausedUntilMillis(until)
      PrivacyDotTileService.requestRefresh(app)
      PrivacyStatusWidgetProvider.updateAll(app)
    }
  }

  fun pauseUntilTomorrow() {
    val app = getApplication<Application>()
    val until = computeNextMidnightMillis(System.currentTimeMillis())
    viewModelScope.launch {
      settingsRepo.setPausedUntilMillis(until)
      PrivacyDotTileService.requestRefresh(app)
      PrivacyStatusWidgetProvider.updateAll(app)
    }
  }

  fun resumeFromPause() {
    val app = getApplication<Application>()
    viewModelScope.launch {
      settingsRepo.setPausedUntilMillis(0L)
      PrivacyDotTileService.requestRefresh(app)
      PrivacyStatusWidgetProvider.updateAll(app)
    }
  }

  fun reRegisterHardwareCallbacks(message: String) {
    PrivacyMonitorManager.reRegisterCallbacks(getApplication())
    _statusToast.value = message
  }

  fun runShizukuSensorSync() {
    PrivacyMonitorManager.runPrivilegedSensorSync { snapshot ->
      _statusToast.value = snapshot.summary
    }
  }

  fun loadInstalledApps(forceReload: Boolean = false) {
    if (_isLoadingApps.value) return
    if (!forceReload && _installedApps.value.isNotEmpty()) return
    viewModelScope.launch {
      _isLoadingApps.value = true
      _installedApps.value = InstalledAppsHelper.loadLaunchableApps(getApplication())
      _isLoadingApps.value = false
    }
  }

  fun setAppFilterMode(mode: AppFilterMode) {
    viewModelScope.launch { settingsRepo.setAppFilterMode(mode) }
  }

  fun toggleFilteredPackage(packageName: String) {
    viewModelScope.launch { settingsRepo.toggleFilteredPackage(packageName) }
  }

  fun clearFilteredPackages() {
    viewModelScope.launch { settingsRepo.clearFilteredPackages() }
  }

  fun buildExportLogsJson(): String {
    val logs = accessLogs.value
    val sb = StringBuilder()
    sb.append("[\n")
    logs.forEachIndexed { index, log ->
      val safeApp = log.appName.replace("\\", "\\\\").replace("\"", "\\\"")
      val safePkg = log.packageName.replace("\\", "\\\\").replace("\"", "\\\"")
      sb.append("  {\n")
      sb.append("    \"id\": ${log.id},\n")
      sb.append("    \"sensor\": \"${log.sensorType}\",\n")
      sb.append("    \"appName\": \"$safeApp\",\n")
      sb.append("    \"packageName\": \"$safePkg\",\n")
      sb.append("    \"startedAtMillis\": ${log.startedAtMillis},\n")
      sb.append("    \"durationMillis\": ${log.durationMillis},\n")
      sb.append("    \"isSelfTest\": ${log.isSelfTest}\n")
      sb.append("  }")
      if (index < logs.lastIndex) sb.append(",")
      sb.append("\n")
    }
    sb.append("]")
    return sb.toString()
  }

  fun setStyle(style: IndicatorStyle) {
    viewModelScope.launch { settingsRepo.setStyle(style) }
  }

  fun setPosition(position: IndicatorPosition) {
    viewModelScope.launch { settingsRepo.setPosition(position) }
  }

  fun setDotSize(sizeDp: Float) {
    viewModelScope.launch { settingsRepo.setDotSize(sizeDp) }
  }

  fun setHorizontalOffset(offsetDp: Float) {
    viewModelScope.launch { settingsRepo.setHorizontalOffset(offsetDp) }
  }

  fun setVerticalOffset(offsetDp: Float) {
    viewModelScope.launch { settingsRepo.setVerticalOffset(offsetDp) }
  }

  fun setOpacity(opacity: Float) {
    viewModelScope.launch { settingsRepo.setOpacity(opacity) }
  }

  fun setPulseEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsRepo.setPulseEnabled(enabled) }
  }

  fun setCameraColor(colorHex: Long) {
    viewModelScope.launch { settingsRepo.setCameraColor(colorHex) }
  }

  fun setMicColor(colorHex: Long) {
    viewModelScope.launch { settingsRepo.setMicColor(colorHex) }
  }

  fun resetDefaults() {
    viewModelScope.launch { settingsRepo.resetDefaults() }
  }

  fun previewLed(camera: Boolean, mic: Boolean) {
    PrivacyMonitorManager.triggerPreviewIndicator(camera = camera, mic = mic, durationMs = 3500L)
  }

  fun runRealCameraProbe(fallbackMessage: String) {
    if (_isProbingHardware.value) return
    viewModelScope.launch {
      _isProbingHardware.value = true
      val ok = HardwareSelfTester.runRealCameraProbe(getApplication(), durationMs = 2200L)
      _isProbingHardware.value = false
      if (!ok) {
        _statusToast.value = fallbackMessage
        PrivacyMonitorManager.triggerPreviewIndicator(camera = true, mic = false, durationMs = 3000L)
      }
    }
  }

  fun runRealMicProbe(fallbackMessage: String) {
    if (_isProbingHardware.value) return
    viewModelScope.launch {
      _isProbingHardware.value = true
      val ok = HardwareSelfTester.runRealMicProbe(getApplication(), durationMs = 2200L)
      _isProbingHardware.value = false
      if (!ok) {
        _statusToast.value = fallbackMessage
        PrivacyMonitorManager.triggerPreviewIndicator(camera = false, mic = true, durationMs = 3000L)
      }
    }
  }

  fun showMessage(message: String) {
    _statusToast.value = message
  }

  fun consumeMessage() {
    _statusToast.value = null
  }

  fun deleteLog(id: Long) {
    viewModelScope.launch { logRepo.deleteById(id) }
  }

  fun clearAllLogs() {
    viewModelScope.launch { logRepo.clearAll() }
  }
}

package com.example.data

import java.util.Calendar

enum class SensorType {
  CAMERA,
  MICROPHONE,
}

enum class IndicatorStyle {
  DOT,
  PILL,
  RING,
}

enum class IndicatorPosition {
  TOP_RIGHT,
  TOP_LEFT,
  TOP_CENTER,
  BOTTOM_RIGHT,
  BOTTOM_LEFT,
}

enum class AppLanguage {
  BENGALI,
  ENGLISH,
}

enum class AppThemeMode {
  DARK,
  LIGHT,
  SYSTEM,
}

enum class AppFilterMode {
  EXCLUDE_SELECTED,
  ONLY_SELECTED,
}

enum class LogRetentionPeriod(val days: Int) {
  KEEP_ALL(0),
  DAYS_7(7),
  DAYS_30(30),
  DAYS_90(90),
}

enum class DetectionSource {
  NONE,
  CAMERA_CALLBACK,
  AUDIO_CALLBACK,
  AUDIO_POLL,
  VOIP_CALL_MODE,
  SHIZUKU_DUMPSYS,
}

data class IndicatorSettings(
  val masterEnabled: Boolean = true,
  val cameraEnabled: Boolean = true,
  val micEnabled: Boolean = true,
  val style: IndicatorStyle = IndicatorStyle.PILL,
  val position: IndicatorPosition = IndicatorPosition.TOP_RIGHT,
  val dotSizeDp: Float = 14f,
  val horizontalOffsetDp: Float = 14f,
  val verticalOffsetDp: Float = 10f,
  val opacity: Float = 0.96f,
  val pulseEnabled: Boolean = true,
  val vibrateOnAccess: Boolean = false,
  val logHistoryEnabled: Boolean = true,
  val autoHideOnModernAndroid: Boolean = false,
  val backgroundAlertEnabled: Boolean = true,
  val screenOffAlertEnabled: Boolean = true,
  val watchlistPackages: Set<String> = emptySet(),
  val logRetentionPeriod: LogRetentionPeriod = LogRetentionPeriod.KEEP_ALL,
  val autoApplyShizukuOnBoot: Boolean = true,
  val fallbackPollingEnabled: Boolean = true,
  val shizukuSensorSyncEnabled: Boolean = false,
  val tapOverlayOpensPrivacy: Boolean = true,
  val autoDimInFullscreen: Boolean = true,
  val pausedUntilMillis: Long = 0L,
  val onboardingCompleted: Boolean = false,
  val hideSelfTests: Boolean = false,
  val themeMode: AppThemeMode = AppThemeMode.DARK,
  val appFilterMode: AppFilterMode = AppFilterMode.EXCLUDE_SELECTED,
  val filteredPackages: Set<String> = emptySet(),
  val cameraColorHex: Long = 0xFF00E676,
  val micColorHex: Long = 0xFFFF9100,
  val language: AppLanguage = AppLanguage.BENGALI,
)

fun IndicatorSettings.shouldShowForPackage(packageName: String): Boolean {
  if (packageName.isBlank()) {
    return appFilterMode == AppFilterMode.EXCLUDE_SELECTED || filteredPackages.isEmpty()
  }
  return when (appFilterMode) {
    AppFilterMode.EXCLUDE_SELECTED -> !filteredPackages.contains(packageName)
    AppFilterMode.ONLY_SELECTED -> filteredPackages.contains(packageName)
  }
}

fun IndicatorSettings.isPaused(nowMillis: Long = System.currentTimeMillis()): Boolean =
  pausedUntilMillis > nowMillis

fun IndicatorSettings.isEffectivelyActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
  masterEnabled && !isPaused(nowMillis)

fun IndicatorSettings.isSuspiciousAccess(
  packageName: String,
  isScreenOff: Boolean,
): Boolean {
  if (screenOffAlertEnabled && isScreenOff) return true
  if (packageName.isNotBlank() && watchlistPackages.contains(packageName)) return true
  return false
}

fun hapticPatternFor(sensorType: SensorType, suspicious: Boolean): LongArray =
  when {
    suspicious -> longArrayOf(0L, 90L, 60L, 90L, 60L, 120L)
    sensorType == SensorType.CAMERA -> longArrayOf(0L, 65L)
    else -> longArrayOf(0L, 45L, 75L, 45L)
  }

fun LogRetentionPeriod.cutoffMillis(nowMillis: Long = System.currentTimeMillis()): Long? =
  if (days <= 0) null else nowMillis - days * 24L * 60L * 60L * 1000L

fun computeNextMidnightMillis(nowMillis: Long): Long {
  return Calendar.getInstance()
    .apply {
      timeInMillis = nowMillis
      add(Calendar.DAY_OF_YEAR, 1)
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    .timeInMillis
}

fun formatRemainingPause(remainingMillis: Long): String {
  if (remainingMillis <= 0L) return "0m"
  val totalMinutes = ((remainingMillis + 59_999L) / 60_000L).toInt()
  val hours = totalMinutes / 60
  val mins = totalMinutes % 60
  return when {
    hours > 0 && mins > 0 -> "${hours}h ${mins}m"
    hours > 0 -> "${hours}h"
    else -> "${mins}m"
  }
}

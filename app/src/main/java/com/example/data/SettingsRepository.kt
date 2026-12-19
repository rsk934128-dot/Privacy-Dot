package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "privacy_dot_prefs")

class SettingsRepository(private val context: Context) {

  private object Keys {
    val MASTER_ENABLED = booleanPreferencesKey("master_enabled")
    val CAMERA_ENABLED = booleanPreferencesKey("camera_enabled")
    val MIC_ENABLED = booleanPreferencesKey("mic_enabled")
    val STYLE = stringPreferencesKey("indicator_style")
    val POSITION = stringPreferencesKey("indicator_position")
    val DOT_SIZE = floatPreferencesKey("dot_size_dp")
    val HORIZONTAL_OFFSET = floatPreferencesKey("horizontal_offset_dp")
    val VERTICAL_OFFSET = floatPreferencesKey("vertical_offset_dp")
    val OPACITY = floatPreferencesKey("opacity")
    val PULSE_ENABLED = booleanPreferencesKey("pulse_enabled")
    val VIBRATE_ON_ACCESS = booleanPreferencesKey("vibrate_on_access")
    val LOG_HISTORY_ENABLED = booleanPreferencesKey("log_history_enabled")
    val AUTO_HIDE_MODERN_ANDROID = booleanPreferencesKey("auto_hide_modern_android")
    val BACKGROUND_ALERT_ENABLED = booleanPreferencesKey("background_alert_enabled")
    val SCREEN_OFF_ALERT_ENABLED = booleanPreferencesKey("screen_off_alert_enabled")
    val WATCHLIST_PACKAGES = stringSetPreferencesKey("watchlist_packages")
    val LOG_RETENTION_PERIOD = stringPreferencesKey("log_retention_period")
    val AUTO_APPLY_SHIZUKU_ON_BOOT = booleanPreferencesKey("auto_apply_shizuku_on_boot")
    val FALLBACK_POLLING_ENABLED = booleanPreferencesKey("fallback_polling_enabled")
    val SHIZUKU_SENSOR_SYNC_ENABLED = booleanPreferencesKey("shizuku_sensor_sync_enabled")
    val TAP_OVERLAY_OPENS_PRIVACY = booleanPreferencesKey("tap_overlay_opens_privacy")
    val AUTO_DIM_FULLSCREEN = booleanPreferencesKey("auto_dim_fullscreen")
    val PAUSED_UNTIL_MILLIS = longPreferencesKey("paused_until_millis")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val HIDE_SELF_TESTS = booleanPreferencesKey("hide_self_tests")
    val THEME_MODE = stringPreferencesKey("app_theme_mode")
    val APP_FILTER_MODE = stringPreferencesKey("app_filter_mode")
    val FILTERED_PACKAGES = stringSetPreferencesKey("filtered_packages")
    val CAMERA_COLOR = longPreferencesKey("camera_color_hex")
    val MIC_COLOR = longPreferencesKey("mic_color_hex")
    val LANGUAGE = stringPreferencesKey("app_language")
  }

  val settingsFlow: Flow<IndicatorSettings> =
    context.dataStore.data.map { prefs ->
      IndicatorSettings(
        masterEnabled = prefs[Keys.MASTER_ENABLED] ?: true,
        cameraEnabled = prefs[Keys.CAMERA_ENABLED] ?: true,
        micEnabled = prefs[Keys.MIC_ENABLED] ?: true,
        style =
          prefs[Keys.STYLE]?.let { name -> IndicatorStyle.entries.find { it.name == name } }
            ?: IndicatorStyle.PILL,
        position =
          prefs[Keys.POSITION]?.let { name -> IndicatorPosition.entries.find { it.name == name } }
            ?: IndicatorPosition.TOP_RIGHT,
        dotSizeDp = prefs[Keys.DOT_SIZE] ?: 14f,
        horizontalOffsetDp = prefs[Keys.HORIZONTAL_OFFSET] ?: 14f,
        verticalOffsetDp = prefs[Keys.VERTICAL_OFFSET] ?: 10f,
        opacity = prefs[Keys.OPACITY] ?: 0.96f,
        pulseEnabled = prefs[Keys.PULSE_ENABLED] ?: true,
        vibrateOnAccess = prefs[Keys.VIBRATE_ON_ACCESS] ?: false,
        logHistoryEnabled = prefs[Keys.LOG_HISTORY_ENABLED] ?: true,
        autoHideOnModernAndroid = prefs[Keys.AUTO_HIDE_MODERN_ANDROID] ?: false,
        backgroundAlertEnabled = prefs[Keys.BACKGROUND_ALERT_ENABLED] ?: true,
        screenOffAlertEnabled = prefs[Keys.SCREEN_OFF_ALERT_ENABLED] ?: true,
        watchlistPackages = prefs[Keys.WATCHLIST_PACKAGES] ?: emptySet(),
        logRetentionPeriod =
          prefs[Keys.LOG_RETENTION_PERIOD]?.let { name ->
            LogRetentionPeriod.entries.find { it.name == name }
          } ?: LogRetentionPeriod.KEEP_ALL,
        autoApplyShizukuOnBoot = prefs[Keys.AUTO_APPLY_SHIZUKU_ON_BOOT] ?: true,
        fallbackPollingEnabled = prefs[Keys.FALLBACK_POLLING_ENABLED] ?: true,
        shizukuSensorSyncEnabled = prefs[Keys.SHIZUKU_SENSOR_SYNC_ENABLED] ?: false,
        tapOverlayOpensPrivacy = prefs[Keys.TAP_OVERLAY_OPENS_PRIVACY] ?: true,
        autoDimInFullscreen = prefs[Keys.AUTO_DIM_FULLSCREEN] ?: true,
        pausedUntilMillis = prefs[Keys.PAUSED_UNTIL_MILLIS] ?: 0L,
        onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
        hideSelfTests = prefs[Keys.HIDE_SELF_TESTS] ?: false,
        themeMode =
          prefs[Keys.THEME_MODE]?.let { name -> AppThemeMode.entries.find { it.name == name } }
            ?: AppThemeMode.DARK,
        appFilterMode =
          prefs[Keys.APP_FILTER_MODE]?.let { name -> AppFilterMode.entries.find { it.name == name } }
            ?: AppFilterMode.EXCLUDE_SELECTED,
        filteredPackages = prefs[Keys.FILTERED_PACKAGES] ?: emptySet(),
        cameraColorHex = prefs[Keys.CAMERA_COLOR] ?: 0xFF00E676,
        micColorHex = prefs[Keys.MIC_COLOR] ?: 0xFFFF9100,
        language =
          prefs[Keys.LANGUAGE]?.let { name -> AppLanguage.entries.find { it.name == name } }
            ?: AppLanguage.BENGALI,
      )
    }

  suspend fun setMasterEnabled(enabled: Boolean) {
    BootStateMirror.setMasterEnabled(context, enabled)
    context.dataStore.edit { it[Keys.MASTER_ENABLED] = enabled }
  }

  suspend fun setCameraEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.CAMERA_ENABLED] = enabled }
  }

  suspend fun setMicEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.MIC_ENABLED] = enabled }
  }

  suspend fun setStyle(style: IndicatorStyle) {
    context.dataStore.edit { it[Keys.STYLE] = style.name }
  }

  suspend fun setPosition(position: IndicatorPosition) {
    context.dataStore.edit { it[Keys.POSITION] = position.name }
  }

  suspend fun setDotSize(sizeDp: Float) {
    context.dataStore.edit { it[Keys.DOT_SIZE] = sizeDp.coerceIn(8f, 28f) }
  }

  suspend fun setHorizontalOffset(offsetDp: Float) {
    context.dataStore.edit { it[Keys.HORIZONTAL_OFFSET] = offsetDp.coerceIn(0f, 80f) }
  }

  suspend fun setVerticalOffset(offsetDp: Float) {
    context.dataStore.edit { it[Keys.VERTICAL_OFFSET] = offsetDp.coerceIn(0f, 80f) }
  }

  suspend fun setOpacity(opacity: Float) {
    context.dataStore.edit { it[Keys.OPACITY] = opacity.coerceIn(0.4f, 1.0f) }
  }

  suspend fun setPulseEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.PULSE_ENABLED] = enabled }
  }

  suspend fun setVibrateOnAccess(enabled: Boolean) {
    context.dataStore.edit { it[Keys.VIBRATE_ON_ACCESS] = enabled }
  }

  suspend fun setLogHistoryEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.LOG_HISTORY_ENABLED] = enabled }
  }

  suspend fun setAutoHideOnModernAndroid(enabled: Boolean) {
    context.dataStore.edit { it[Keys.AUTO_HIDE_MODERN_ANDROID] = enabled }
  }

  suspend fun setBackgroundAlertEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.BACKGROUND_ALERT_ENABLED] = enabled }
  }

  suspend fun setScreenOffAlertEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SCREEN_OFF_ALERT_ENABLED] = enabled }
  }

  suspend fun toggleWatchlistPackage(packageName: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.WATCHLIST_PACKAGES] ?: emptySet()
      prefs[Keys.WATCHLIST_PACKAGES] =
        if (current.contains(packageName)) current - packageName else current + packageName
    }
  }

  suspend fun clearWatchlistPackages() {
    context.dataStore.edit { it[Keys.WATCHLIST_PACKAGES] = emptySet() }
  }

  suspend fun setLogRetentionPeriod(period: LogRetentionPeriod) {
    context.dataStore.edit { it[Keys.LOG_RETENTION_PERIOD] = period.name }
  }

  suspend fun setAutoApplyShizukuOnBoot(enabled: Boolean) {
    BootStateMirror.setAutoApplyShizukuEnabled(context, enabled)
    context.dataStore.edit { it[Keys.AUTO_APPLY_SHIZUKU_ON_BOOT] = enabled }
  }

  suspend fun setFallbackPollingEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.FALLBACK_POLLING_ENABLED] = enabled }
  }

  suspend fun setShizukuSensorSyncEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SHIZUKU_SENSOR_SYNC_ENABLED] = enabled }
  }

  suspend fun setTapOverlayOpensPrivacy(enabled: Boolean) {
    context.dataStore.edit { it[Keys.TAP_OVERLAY_OPENS_PRIVACY] = enabled }
  }

  suspend fun setAutoDimInFullscreen(enabled: Boolean) {
    context.dataStore.edit { it[Keys.AUTO_DIM_FULLSCREEN] = enabled }
  }

  suspend fun setPausedUntilMillis(timestampMillis: Long) {
    val safe = timestampMillis.coerceAtLeast(0L)
    BootStateMirror.setPausedUntilMillis(context, safe)
    context.dataStore.edit { it[Keys.PAUSED_UNTIL_MILLIS] = safe }
  }

  suspend fun setOnboardingCompleted(completed: Boolean) {
    context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
  }

  suspend fun setHideSelfTests(hide: Boolean) {
    context.dataStore.edit { it[Keys.HIDE_SELF_TESTS] = hide }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setAppFilterMode(mode: AppFilterMode) {
    context.dataStore.edit { it[Keys.APP_FILTER_MODE] = mode.name }
  }

  suspend fun toggleFilteredPackage(packageName: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.FILTERED_PACKAGES] ?: emptySet()
      prefs[Keys.FILTERED_PACKAGES] =
        if (current.contains(packageName)) current - packageName else current + packageName
    }
  }

  suspend fun clearFilteredPackages() {
    context.dataStore.edit { it[Keys.FILTERED_PACKAGES] = emptySet() }
  }

  suspend fun setCameraColor(colorHex: Long) {
    context.dataStore.edit { it[Keys.CAMERA_COLOR] = colorHex }
  }

  suspend fun setMicColor(colorHex: Long) {
    context.dataStore.edit { it[Keys.MIC_COLOR] = colorHex }
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun resetDefaults() {
    context.dataStore.edit { prefs ->
      val currentLanguage = prefs[Keys.LANGUAGE]
      val onboardingDone = prefs[Keys.ONBOARDING_COMPLETED]
      prefs.clear()
      if (currentLanguage != null) {
        prefs[Keys.LANGUAGE] = currentLanguage
      }
      if (onboardingDone != null) {
        prefs[Keys.ONBOARDING_COMPLETED] = onboardingDone
      }
    }
  }
}

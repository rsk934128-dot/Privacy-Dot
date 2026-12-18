package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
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
    val AUTO_APPLY_SHIZUKU_ON_BOOT = booleanPreferencesKey("auto_apply_shizuku_on_boot")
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
        autoApplyShizukuOnBoot = prefs[Keys.AUTO_APPLY_SHIZUKU_ON_BOOT] ?: true,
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

  suspend fun setAutoApplyShizukuOnBoot(enabled: Boolean) {
    BootStateMirror.setAutoApplyShizukuEnabled(context, enabled)
    context.dataStore.edit { it[Keys.AUTO_APPLY_SHIZUKU_ON_BOOT] = enabled }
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
      prefs.clear()
      if (currentLanguage != null) {
        prefs[Keys.LANGUAGE] = currentLanguage
      }
    }
  }
}

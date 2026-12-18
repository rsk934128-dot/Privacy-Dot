package com.example.data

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
  val autoApplyShizukuOnBoot: Boolean = true,
  val cameraColorHex: Long = 0xFF00E676,
  val micColorHex: Long = 0xFFFF9100,
  val language: AppLanguage = AppLanguage.BENGALI,
)

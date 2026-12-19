package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.mutableLongStateOf
import kotlinx.coroutines.delay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.IndicatorSettings
import com.example.data.formatRemainingPause
import com.example.data.isPaused
import com.example.monitor.PrivacyMonitorState
import com.example.ui.strings.AppStrings

@Composable
fun MonitorScreen(
  strings: AppStrings,
  settings: IndicatorSettings,
  monitorState: PrivacyMonitorState,
  isAccessibilityEnabled: Boolean,
  hasOverlayPermission: Boolean,
  isBatteryUnrestricted: Boolean,
  isProbingHardware: Boolean,
  onToggleMaster: (Boolean) -> Unit,
  onToggleCamera: (Boolean) -> Unit,
  onToggleMic: (Boolean) -> Unit,
  onToggleVibrate: (Boolean) -> Unit,
  onToggleLogHistory: (Boolean) -> Unit,
  onPauseForDuration: (Long) -> Unit,
  onPauseUntilTomorrow: () -> Unit,
  onResumeFromPause: () -> Unit,
  onPreviewLed: (camera: Boolean, mic: Boolean) -> Unit,
  onRunRealCameraProbe: () -> Unit,
  onRunRealMicProbe: () -> Unit,
  onPermissionDeniedFallback: (camera: Boolean, mic: Boolean) -> Unit,
  onOpenAppFilter: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var showGuideDialog by remember { mutableStateOf(false) }
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(settings.pausedUntilMillis) {
    nowMillis = System.currentTimeMillis()
    while (settings.pausedUntilMillis > System.currentTimeMillis()) {
      delay(15_000L)
      nowMillis = System.currentTimeMillis()
    }
  }
  val isCurrentlyPaused = settings.isPaused(nowMillis)

  val notifPermLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

  LaunchedEffect(settings.masterEnabled) {
    if (
      settings.masterEnabled &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
          PackageManager.PERMISSION_GRANTED
    ) {
      notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  val cameraPermLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        onRunRealCameraProbe()
      } else {
        onPermissionDeniedFallback(true, false)
      }
    }

  val micPermLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        onRunRealMicProbe()
      } else {
        onPermissionDeniedFallback(false, true)
      }
    }

  val cameraActive = monitorState.isCameraActive || monitorState.isTestCameraActive
  val micActive = monitorState.isMicActive || monitorState.isTestMicActive
  val systemOverlayReady = hasOverlayPermission || isAccessibilityEnabled

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // 1. Always-On Protection & Survival Hero Card
      item {
        ServiceHeroCard(
          strings = strings,
          systemOverlayReady = systemOverlayReady,
          isKeepAliveRunning = monitorState.isKeepAliveRunning,
          hasOverlayPermission = hasOverlayPermission,
          isAccessibilityEnabled = isAccessibilityEnabled,
          isBatteryUnrestricted = isBatteryUnrestricted,
          masterEnabled = settings.masterEnabled,
          onRequestOverlayPermission = {
            val intent =
              Intent(
                  Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                  Uri.parse("package:${context.packageName}"),
                )
                .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            try {
              context.startActivity(intent)
            } catch (_: Throwable) {
              context.startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                  addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
              )
            }
          },
          onOpenAccessibilitySettings = {
            context.startActivity(
              Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
              }
            )
          },
          onOpenBatterySettings = {
            try {
              val intent =
                if (!isBatteryUnrestricted) {
                  Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:${context.packageName}"),
                  )
                } else {
                  Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
              context.startActivity(intent)
            } catch (_: Throwable) {
              try {
                context.startActivity(
                  Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                  }
                )
              } catch (_: Throwable) {
                context.startActivity(
                  Intent(
                      Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                      Uri.parse("package:${context.packageName}"),
                    )
                    .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                )
              }
            }
          },
          onShowGuide = { showGuideDialog = true },
        )
      }

      // 2. Live Camera & Microphone Hardware Status Tiles
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SensorStatusTile(
            title = strings.cameraLabel,
            active = cameraActive && !isCurrentlyPaused,
            paused = !settings.masterEnabled || isCurrentlyPaused || !settings.cameraEnabled,
            activeText = strings.activeNow,
            idleText = strings.idleNow,
            pausedText = strings.pausedLabel,
            ledColor = Color(settings.cameraColorHex),
            icon = Icons.Filled.CameraAlt,
            modifier = Modifier.weight(1f).testTag("camera_status_tile"),
          )
          SensorStatusTile(
            title = strings.micLabel,
            active = micActive && !isCurrentlyPaused,
            paused = !settings.masterEnabled || isCurrentlyPaused || !settings.micEnabled,
            activeText = strings.activeNow,
            idleText = strings.idleNow,
            pausedText = strings.pausedLabel,
            ledColor = Color(settings.micColorHex),
            icon = Icons.Filled.Mic,
            modifier = Modifier.weight(1f).testTag("mic_status_tile"),
          )
        }
      }

      // 3. Live LED Test Lab
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.tertiaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.Sensors,
                  contentDescription = strings.testLabTitle,
                  tint = MaterialTheme.colorScheme.tertiary,
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.testLabTitle,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = strings.testLabSubtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            if (isProbingHardware) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                  text = strings.testingHardware,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                LinearProgressIndicator(
                  modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50))
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilledTonalButton(
                onClick = { onPreviewLed(true, false) },
                modifier =
                  Modifier.weight(1f).minimumInteractiveComponentSize().testTag("test_cam_led_btn"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                colors =
                  ButtonDefaults.filledTonalButtonColors(
                    containerColor = Color(settings.cameraColorHex).copy(alpha = 0.16f),
                    contentColor = Color(settings.cameraColorHex),
                  ),
              ) {
                Icon(
                  imageVector = Icons.Filled.PlayArrow,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(strings.previewCamLed, maxLines = 1, style = MaterialTheme.typography.labelMedium)
              }

              FilledTonalButton(
                onClick = { onPreviewLed(false, true) },
                modifier =
                  Modifier.weight(1f).minimumInteractiveComponentSize().testTag("test_mic_led_btn"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                colors =
                  ButtonDefaults.filledTonalButtonColors(
                    containerColor = Color(settings.micColorHex).copy(alpha = 0.16f),
                    contentColor = Color(settings.micColorHex),
                  ),
              ) {
                Icon(
                  imageVector = Icons.Filled.PlayArrow,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(strings.previewMicLed, maxLines = 1, style = MaterialTheme.typography.labelMedium)
              }

              FilledTonalButton(
                onClick = { onPreviewLed(true, true) },
                modifier =
                  Modifier.weight(1f).minimumInteractiveComponentSize().testTag("test_both_led_btn"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
              ) {
                Text(strings.previewBothLed, maxLines = 1, style = MaterialTheme.typography.labelMedium)
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = {
                  val granted =
                    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                      PackageManager.PERMISSION_GRANTED
                  if (granted) onRunRealCameraProbe()
                  else cameraPermLauncher.launch(Manifest.permission.CAMERA)
                },
                enabled = !isProbingHardware,
                modifier =
                  Modifier.weight(1f).minimumInteractiveComponentSize().testTag("probe_real_cam_btn"),
              ) {
                Icon(
                  imageVector = Icons.Filled.CameraAlt,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(strings.realCameraTest, maxLines = 1, style = MaterialTheme.typography.labelMedium)
              }

              OutlinedButton(
                onClick = {
                  val granted =
                    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                      PackageManager.PERMISSION_GRANTED
                  if (granted) onRunRealMicProbe()
                  else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                enabled = !isProbingHardware,
                modifier =
                  Modifier.weight(1f).minimumInteractiveComponentSize().testTag("probe_real_mic_btn"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Mic,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(strings.realMicTest, maxLines = 1, style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }

      // 4. Core Switches & Preferences
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            SettingToggleRow(
              icon = Icons.Filled.PowerSettingsNew,
              iconTint = MaterialTheme.colorScheme.primary,
              title = strings.masterSwitchTitle,
              subtitle = strings.masterSwitchDesc,
              checked = settings.masterEnabled,
              onCheckedChange = onToggleMaster,
              testTag = "master_switch",
            )
            SettingToggleRow(
              icon = Icons.Filled.CameraAlt,
              iconTint = Color(settings.cameraColorHex),
              title = strings.cameraLightTitle,
              subtitle = strings.cameraLightDesc,
              checked = settings.cameraEnabled,
              enabled = settings.masterEnabled,
              onCheckedChange = onToggleCamera,
              testTag = "camera_switch",
            )
            SettingToggleRow(
              icon = Icons.Filled.Mic,
              iconTint = Color(settings.micColorHex),
              title = strings.micLightTitle,
              subtitle = strings.micLightDesc,
              checked = settings.micEnabled,
              enabled = settings.masterEnabled,
              onCheckedChange = onToggleMic,
              testTag = "mic_switch",
            )
            SettingToggleRow(
              icon = Icons.Filled.Vibration,
              iconTint = MaterialTheme.colorScheme.tertiary,
              title = strings.vibrateTitle,
              subtitle = strings.vibrateDesc,
              checked = settings.vibrateOnAccess,
              enabled = settings.masterEnabled,
              onCheckedChange = onToggleVibrate,
              testTag = "vibrate_switch",
            )
            SettingToggleRow(
              icon = Icons.Filled.History,
              iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
              title = strings.saveLogTitle,
              subtitle = strings.saveLogDesc,
              checked = settings.logHistoryEnabled,
              onCheckedChange = onToggleLogHistory,
              testTag = "save_log_switch",
            )
            if (settings.masterEnabled) {
              HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
              )
              Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = strings.pauseTimerTitle,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(strings.pauseTimerTitle, style = MaterialTheme.typography.titleSmall)
                }

                if (isCurrentlyPaused) {
                  val remaining = formatRemainingPause(settings.pausedUntilMillis - nowMillis)
                  Row(
                    modifier =
                      Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.PauseCircle,
                      contentDescription = strings.pausedBannerTitle,
                      tint = MaterialTheme.colorScheme.secondary,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = strings.pausedBannerTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text = remaining,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    FilledTonalButton(
                      onClick = onResumeFromPause,
                      modifier = Modifier.minimumInteractiveComponentSize().testTag("resume_pause_btn"),
                      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                      Text(strings.resumeNowBtn, style = MaterialTheme.typography.labelMedium)
                    }
                  }
                } else {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    FilterChip(
                      selected = false,
                      onClick = { onPauseForDuration(15L * 60L * 1000L) },
                      label = { Text(strings.pause15mLabel) },
                      modifier = Modifier.minimumInteractiveComponentSize().testTag("pause_15m_chip"),
                    )
                    FilterChip(
                      selected = false,
                      onClick = { onPauseForDuration(60L * 60L * 1000L) },
                      label = { Text(strings.pause1hLabel) },
                      modifier = Modifier.minimumInteractiveComponentSize().testTag("pause_1h_chip"),
                    )
                    FilterChip(
                      selected = false,
                      onClick = onPauseUntilTomorrow,
                      label = { Text(strings.pauseTomorrowLabel) },
                      modifier = Modifier.minimumInteractiveComponentSize().testTag("pause_tomorrow_chip"),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 5. Per-App Indicator Rules Card
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Apps,
                contentDescription = strings.appFilterCardTitle,
                tint = MaterialTheme.colorScheme.primary,
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(strings.appFilterCardTitle, style = MaterialTheme.typography.titleMedium)
              Text(
                text =
                  if (settings.filteredPackages.isNotEmpty())
                    strings.appFilterSelectedFormat(settings.filteredPackages.size)
                  else strings.appFilterCardSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            FilledTonalButton(
              onClick = onOpenAppFilter,
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("open_app_filter_monitor_btn"),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
              Text(strings.appFilterOpenBtn, style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }

  if (showGuideDialog) {
    AlertDialog(
      onDismissRequest = { showGuideDialog = false },
      icon = {
        Icon(
          imageVector = Icons.Filled.Security,
          contentDescription = strings.setupGuideTitle,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      title = { Text(strings.setupGuideTitle, style = MaterialTheme.typography.titleLarge) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(strings.setupStep1, style = MaterialTheme.typography.bodyMedium)
          Text(strings.setupStep2, style = MaterialTheme.typography.bodyMedium)
          Text(strings.setupStep3, style = MaterialTheme.typography.bodyMedium)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showGuideDialog = false
            context.startActivity(
              Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
              }
            )
          },
          modifier = Modifier.testTag("dialog_open_accessibility_btn"),
        ) {
          Text(strings.openAccessibilitySettings)
        }
      },
      dismissButton = {
        TextButton(onClick = { showGuideDialog = false }) { Text(strings.closeLabel) }
      },
    )
  }
}

@Composable
private fun ServiceHeroCard(
  strings: AppStrings,
  systemOverlayReady: Boolean,
  isKeepAliveRunning: Boolean,
  hasOverlayPermission: Boolean,
  isAccessibilityEnabled: Boolean,
  isBatteryUnrestricted: Boolean,
  masterEnabled: Boolean,
  onRequestOverlayPermission: () -> Unit,
  onOpenAccessibilitySettings: () -> Unit,
  onOpenBatterySettings: () -> Unit,
  onShowGuide: () -> Unit,
) {
  val isFullyProtected = masterEnabled && systemOverlayReady && isKeepAliveRunning
  val accentColor by
    animateColorAsState(
      targetValue =
        when {
          !masterEnabled -> MaterialTheme.colorScheme.onSurfaceVariant
          isFullyProtected -> MaterialTheme.colorScheme.primary
          else -> MaterialTheme.colorScheme.secondary
        },
      label = "hero_accent",
    )

  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .drawBehind {
            drawRect(
              brush =
                Brush.radialGradient(
                  colors = listOf(accentColor.copy(alpha = 0.18f), Color.Transparent),
                  center = androidx.compose.ui.geometry.Offset(size.width * 0.85f, 20f),
                  radius = size.width * 0.7f,
                )
            )
          }
          .padding(18.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(46.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.16f))
                .border(1.5.dp, accentColor.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector =
                if (isFullyProtected) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(25.dp),
            )
          }

          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text =
                  if (isFullyProtected) strings.serviceActiveTitle
                  else strings.serviceInactiveTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f, fill = false),
              )
              if (isKeepAliveRunning && masterEnabled) {
                Text(
                  text = strings.alwaysOnBadge,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  modifier =
                    Modifier.clip(RoundedCornerShape(6.dp))
                      .background(MaterialTheme.colorScheme.primaryContainer)
                      .padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            Spacer(Modifier.height(2.dp))
            Text(
              text =
                if (isFullyProtected) strings.serviceActiveDesc else strings.serviceInactiveDesc,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

        // 1. Display Over Other Apps (crucial for surviving app close on old phones)
        PermissionActionRow(
          icon = Icons.Filled.Layers,
          title = strings.overlayPermTitle,
          description = strings.overlayPermDesc,
          granted = hasOverlayPermission,
          grantedLabel = strings.grantedLabel,
          actionLabel = strings.grantActionLabel,
          onClick = onRequestOverlayPermission,
          testTag = "grant_overlay_btn",
        )

        // 2. Accessibility Service (App Name detection + backup overlay)
        PermissionActionRow(
          icon = Icons.Filled.AccessibilityNew,
          title = strings.accessibilityPermTitle,
          description = strings.accessibilityPermDesc,
          granted = isAccessibilityEnabled,
          grantedLabel = strings.grantedLabel,
          actionLabel = strings.grantActionLabel,
          onClick = onOpenAccessibilitySettings,
          testTag = "enable_service_btn",
        )

        // 3. Battery Optimization Exclusion (prevents old OEM phones from killing service)
        PermissionActionRow(
          icon = Icons.Filled.BatteryChargingFull,
          title = strings.batteryOptTitle,
          description = strings.batteryOptDesc,
          granted = isBatteryUnrestricted,
          grantedLabel = strings.grantedLabel,
          actionLabel = strings.grantActionLabel,
          onClick = onOpenBatterySettings,
          testTag = "battery_opt_btn",
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isAccessibilityEnabled) {
          val context = LocalContext.current
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f))
                .border(
                  1.dp,
                  MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
                  RoundedCornerShape(14.dp),
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = strings.restrictedSettingsTitle,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp),
              )
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = strings.restrictedSettingsTitle,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = strings.restrictedSettingsDesc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            OutlinedButton(
              onClick = {
                try {
                  context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${context.packageName}"),
                      )
                      .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                  )
                } catch (_: Throwable) {}
              },
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .testTag("open_app_info_restricted_btn"),
            ) {
              Text(strings.openAppInfoBtn)
            }
          }
        }

        OutlinedButton(
          onClick = onShowGuide,
          modifier =
            Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("setup_guide_btn"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
            contentDescription = strings.setupGuideBtn,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(strings.setupGuideBtn)
        }
      }
    }
  }
}

@Composable
private fun PermissionActionRow(
  icon: ImageVector,
  title: String,
  description: String,
  granted: Boolean,
  grantedLabel: String,
  actionLabel: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier =
        Modifier.size(36.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(
            if (granted) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
          ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint =
          if (granted) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(19.dp),
      )
    }

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    FilledTonalButton(
      onClick = onClick,
      modifier = Modifier.minimumInteractiveComponentSize().testTag(testTag),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
      colors =
        ButtonDefaults.filledTonalButtonColors(
          containerColor =
            if (granted) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.secondaryContainer,
          contentColor =
            if (granted) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.secondary,
        ),
    ) {
      Text(
        text = if (granted) grantedLabel else actionLabel,
        style = MaterialTheme.typography.labelMedium,
      )
    }
  }
}

@Composable
private fun SensorStatusTile(
  title: String,
  active: Boolean,
  paused: Boolean,
  activeText: String,
  idleText: String,
  pausedText: String,
  ledColor: Color,
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  val statusText =
    when {
      paused -> pausedText
      active -> activeText
      else -> idleText
    }
  val pillColor =
    when {
      paused -> MaterialTheme.colorScheme.onSurfaceVariant
      active -> ledColor
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  Card(
    modifier = modifier,
    shape = RoundedCornerShape(20.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (active && !paused) ledColor.copy(alpha = 0.14f)
          else MaterialTheme.colorScheme.surface
      ),
    border =
      BorderStroke(
        width = if (active && !paused) 1.5.dp else 1.dp,
        color = if (active && !paused) ledColor else MaterialTheme.colorScheme.outline,
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(imageVector = icon, contentDescription = title, tint = pillColor)
        Box(
          modifier =
            Modifier.size(12.dp)
              .clip(CircleShape)
              .background(if (active && !paused) ledColor else ledColor.copy(alpha = 0.28f))
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = statusText,
        style = MaterialTheme.typography.labelSmall,
        color = pillColor,
      )
    }
  }
}

@Composable
private fun SettingToggleRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
  enabled: Boolean = true,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Box(
      modifier =
        Modifier.size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(iconTint.copy(alpha = if (enabled) 0.14f else 0.06f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = if (enabled) iconTint else iconTint.copy(alpha = 0.4f),
      )
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.SemiBold,
        color =
          if (enabled) MaterialTheme.colorScheme.onSurface
          else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      enabled = enabled,
      modifier = Modifier.testTag(testTag),
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = Color(0xFF061018),
          checkedTrackColor = MaterialTheme.colorScheme.primary,
        ),
    )
  }
}

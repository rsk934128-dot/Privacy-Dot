package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.AppLanguage
import com.example.data.IndicatorSettings
import com.example.monitor.OemBrand
import com.example.monitor.OemHelper
import com.example.monitor.PrivacyMonitorState
import com.example.shizuku.ShizukuUiState
import com.example.ui.strings.AppStrings

@Composable
fun AdvancedScreen(
  strings: AppStrings,
  settings: IndicatorSettings,
  monitorState: PrivacyMonitorState,
  shizukuState: ShizukuUiState,
  isWatchdogScheduled: Boolean,
  logCount: Int,
  onToggleAutoHideModern: (Boolean) -> Unit,
  onToggleBackgroundAlert: (Boolean) -> Unit,
  onToggleScreenOffAlert: (Boolean) -> Unit,
  onToggleFallbackPolling: (Boolean) -> Unit,
  onReRegisterCallbacks: () -> Unit,
  onOpenShizukuScreen: () -> Unit,
  onOpenAdbLabScreen: () -> Unit,
  onOpenSetupWizard: () -> Unit,
  onOpenWatchlist: () -> Unit,
  onBuildExportJson: () -> String,
  onOpenAppFilter: () -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val hasBuiltInSystemDot = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
  val androidReleaseLabel = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
  val deviceModel = remember {
    "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}"
  }

  val shizukuReady = shizukuState.isRunning && shizukuState.isPermissionGranted
  val shizukuStatusText =
    when {
      shizukuReady -> strings.shizukuConnected
      shizukuState.isRunning -> strings.shizukuNeedPermission
      shizukuState.isInstalled -> strings.shizukuStopped
      else -> strings.shizukuNotInstalled
    }
  val shizukuAccent =
    when {
      shizukuReady -> MaterialTheme.colorScheme.primary
      shizukuState.isRunning -> MaterialTheme.colorScheme.secondary
      else -> MaterialTheme.colorScheme.tertiary
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header Banner Card
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier =
                Modifier.size(46.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(MaterialTheme.colorScheme.tertiaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Terminal,
                contentDescription = strings.advancedHeaderTitle,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(26.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.advancedHeaderTitle,
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = strings.advancedHeaderSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Dedicated Power-User Tool Navigation Cards (Shizuku & ADB Lab)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HubNavigationCard(
            icon = Icons.Filled.Bolt,
            accent = shizukuAccent,
            title = strings.shizukuTitle,
            subtitle = strings.shizukuHubSubtitle,
            badgeText = shizukuStatusText,
            testTag = "open_shizuku_screen_btn",
            onClick = onOpenShizukuScreen,
          )
          HubNavigationCard(
            icon = Icons.Filled.Terminal,
            accent = MaterialTheme.colorScheme.secondary,
            title = strings.adbLabTitle,
            subtitle = strings.adbLabHubSubtitle,
            badgeText = strings.openToolLabel,
            testTag = "open_adb_lab_screen_btn",
            onClick = onOpenAdbLabScreen,
          )
        }
      }

      // Device Diagnostics Card
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Memory,
                contentDescription = strings.diagnosticsTitle,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Text(strings.diagnosticsTitle, style = MaterialTheme.typography.titleMedium)
            }

            DiagnosticRow(label = strings.androidVersionLabel, value = androidReleaseLabel)
            DiagnosticRow(label = strings.deviceModelLabel, value = deviceModel)
            DiagnosticRow(
              label = strings.systemDotLabel,
              value = if (hasBuiltInSystemDot) strings.systemDotPresent else strings.systemDotMissing,
              valueColor =
                if (hasBuiltInSystemDot) MaterialTheme.colorScheme.tertiary
                else MaterialTheme.colorScheme.secondary,
            )
            DiagnosticRow(
              label = strings.keepAliveLabel,
              value =
                if (monitorState.isKeepAliveRunning) strings.runningLabel else strings.stoppedLabel,
              valueColor =
                if (monitorState.isKeepAliveRunning) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            DiagnosticRow(
              label = strings.directBootLabel,
              value = strings.activeReadyLabel,
              valueColor = MaterialTheme.colorScheme.primary,
            )
            DiagnosticRow(
              label = strings.watchdogLabel,
              value = if (isWatchdogScheduled) strings.activeReadyLabel else strings.stoppedLabel,
              valueColor =
                if (isWatchdogScheduled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.secondary,
            )
          }
        }
      }

      // Android 16 Multi-Layer Detection Engine Health Card
      item {
        DetectionEngineCard(
          strings = strings,
          monitorState = monitorState,
          onReRegisterCallbacks = onReRegisterCallbacks,
        )
      }

      // OEM Survival Guide Card
      item {
        OemSurvivalCard(
          strings = strings,
          language = settings.language,
        )
      }

      // Core Smart Behavior Toggles
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            Text(
              text = strings.smartControlsTitle,
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
            )
            AdvancedToggleRow(
              icon = Icons.Filled.VisibilityOff,
              iconTint = MaterialTheme.colorScheme.tertiary,
              title = strings.autoHideTitle,
              subtitle = strings.autoHideDesc,
              checked = settings.autoHideOnModernAndroid,
              onCheckedChange = onToggleAutoHideModern,
              testTag = "auto_hide_modern_switch",
            )
            AdvancedToggleRow(
              icon = Icons.Filled.NotificationsActive,
              iconTint = MaterialTheme.colorScheme.secondary,
              title = strings.backgroundAlertTitle,
              subtitle = strings.backgroundAlertDesc,
              checked = settings.backgroundAlertEnabled,
              onCheckedChange = onToggleBackgroundAlert,
              testTag = "background_alert_switch",
            )
            AdvancedToggleRow(
              icon = Icons.Filled.Security,
              iconTint = MaterialTheme.colorScheme.error,
              title = strings.screenOffAlertTitle,
              subtitle = strings.screenOffAlertDesc,
              checked = settings.screenOffAlertEnabled,
              onCheckedChange = onToggleScreenOffAlert,
              testTag = "screen_off_alert_switch",
            )
            AdvancedToggleRow(
              icon = Icons.Filled.Sensors,
              iconTint = MaterialTheme.colorScheme.primary,
              title = strings.fallbackPollToggleTitle,
              subtitle = strings.fallbackPollToggleDesc,
              checked = settings.fallbackPollingEnabled,
              onCheckedChange = onToggleFallbackPolling,
              testTag = "fallback_polling_switch",
            )
          }
        }
      }

      // System Shortcuts, Per-App Rules, Quick Settings Tile Tip & JSON Export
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
            Text(strings.systemShortcutsTitle, style = MaterialTheme.typography.titleMedium)

            ShortcutActionButton(
              icon = Icons.Filled.RocketLaunch,
              title = strings.setupWizardOpenBtn,
              subtitle = strings.setupWizardOpenDesc,
              accent = MaterialTheme.colorScheme.secondary,
              testTag = "open_setup_wizard_btn",
              onClick = onOpenSetupWizard,
            )

            ShortcutActionButton(
              icon = Icons.Filled.Security,
              title = strings.watchlistCardTitle,
              subtitle =
                if (settings.watchlistPackages.isNotEmpty())
                  strings.watchlistSelectedFormat(settings.watchlistPackages.size)
                else strings.watchlistCardSubtitle,
              accent = MaterialTheme.colorScheme.error,
              testTag = "open_watchlist_btn",
              onClick = onOpenWatchlist,
            )

            ShortcutActionButton(
              icon = Icons.Filled.Apps,
              title = strings.appFilterCardTitle,
              subtitle =
                if (settings.filteredPackages.isNotEmpty())
                  strings.appFilterSelectedFormat(settings.filteredPackages.size)
                else strings.appFilterCardSubtitle,
              accent = MaterialTheme.colorScheme.primary,
              testTag = "open_app_filter_advanced_btn",
              onClick = onOpenAppFilter,
            )

            ShortcutActionButton(
              icon = Icons.Filled.AdminPanelSettings,
              title = strings.privacyControlsBtn,
              subtitle = strings.privacyControlsDesc,
              accent = MaterialTheme.colorScheme.primary,
              testTag = "open_privacy_controls_btn",
              onClick = {
                openSystemSettingsSafe(
                  context = context,
                  primaryAction = Settings.ACTION_PRIVACY_SETTINGS,
                  fallbackAction = Settings.ACTION_SETTINGS,
                )
              },
            )

            ShortcutActionButton(
              icon = Icons.Filled.DeveloperMode,
              title = strings.developerOptionsBtn,
              subtitle = strings.developerOptionsDesc,
              accent = MaterialTheme.colorScheme.tertiary,
              testTag = "open_dev_options_btn",
              onClick = {
                openSystemSettingsSafe(
                  context = context,
                  primaryAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
                  fallbackAction = Settings.ACTION_SETTINGS,
                )
              },
            )

            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                  .padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.ToggleOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(strings.quickTileTipTitle, style = MaterialTheme.typography.labelLarge)
                Text(
                  text = strings.quickTileTipDesc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Button(
              onClick = {
                if (logCount == 0) {
                  onShowMessage(strings.exportEmptyMsg)
                } else {
                  val json = onBuildExportJson()
                  val shareIntent =
                    Intent(Intent.ACTION_SEND).apply {
                      type = "application/json"
                      putExtra(Intent.EXTRA_SUBJECT, "PrivacyDot-AccessLogs.json")
                      putExtra(Intent.EXTRA_TEXT, json)
                    }
                  context.startActivity(Intent.createChooser(shareIntent, strings.exportLogsBtn))
                }
              },
              modifier =
                Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("export_logs_btn"),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primaryContainer,
                  contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
              Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text("${strings.exportLogsBtn} ($logCount)")
            }
          }
        }
      }

      // GitHub Build & Release Info
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.BugReport,
                contentDescription = strings.githubBuildTitle,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Text(strings.githubBuildTitle, style = MaterialTheme.typography.titleMedium)
            }
            Text(
              text = strings.githubBuildDesc,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            DiagnosticRow(
              label = strings.versionLabel,
              value = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            )
            DiagnosticRow(
              label = strings.packageLabel,
              value = BuildConfig.APPLICATION_ID,
            )
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun HubNavigationCard(
  icon: ImageVector,
  accent: Color,
  title: String,
  subtitle: String,
  badgeText: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(imageVector = icon, contentDescription = title, tint = accent, modifier = Modifier.size(24.dp))
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f, fill = false))
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            modifier =
              Modifier.clip(RoundedCornerShape(6.dp))
                .background(accent.copy(alpha = 0.14f))
                .padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun DiagnosticRow(
  label: String,
  value: String,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelSmall,
      color = valueColor,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun AdvancedToggleRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(iconTint.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(imageVector = icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(20.dp))
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
      Text(
        subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = Color(0xFF061018),
          checkedTrackColor = MaterialTheme.colorScheme.primary,
        ),
    )
  }
}

@Composable
private fun ShortcutActionButton(
  icon: ImageVector,
  title: String,
  subtitle: String,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  OutlinedButton(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag(testTag),
    shape = RoundedCornerShape(14.dp),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier.size(34.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@Composable
private fun DetectionEngineCard(
  strings: AppStrings,
  monitorState: PrivacyMonitorState,
  onReRegisterCallbacks: () -> Unit,
) {
  val caps = monitorState.reflectionCapabilities
  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.tertiaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Sensors,
            contentDescription = strings.detectionEngineTitle,
            tint = MaterialTheme.colorScheme.tertiary,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(strings.detectionEngineTitle, style = MaterialTheme.typography.titleMedium)
          Text(
            text = strings.detectionEngineSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

      DiagnosticRow(
        label = strings.cameraSourceLabel,
        value =
          if (monitorState.detectedCameraClientPkg.isNotBlank())
            "${monitorState.cameraSource.name} (${monitorState.detectedCameraClientPkg})"
          else monitorState.cameraSource.name,
        valueColor =
          if (monitorState.isCameraActive) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      DiagnosticRow(
        label = strings.micSourceLabel,
        value =
          if (monitorState.detectedMicClientPkg.isNotBlank())
            "${monitorState.micSource.name} (${monitorState.detectedMicClientPkg})"
          else monitorState.micSource.name,
        valueColor =
          if (monitorState.isMicActive) MaterialTheme.colorScheme.secondary
          else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      DiagnosticRow(
        label = strings.audioReflectionLabel,
        value =
          if (caps.audioPkgReflectionAvailable) strings.supportedLabel
          else strings.restrictedLabel,
        valueColor =
          if (caps.audioPkgReflectionAvailable) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.secondary,
      )
      DiagnosticRow(
        label = strings.cameraPriorityHookLabel,
        value =
          if (caps.cameraPriorityHookAvailable) strings.supportedLabel
          else strings.restrictedLabel,
        valueColor =
          if (caps.cameraPriorityHookAvailable) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      DiagnosticRow(
        label = strings.callModeFallbackLabel,
        value = if (monitorState.fallbackPollActive) strings.runningLabel else strings.supportedLabel,
        valueColor =
          if (monitorState.fallbackPollActive) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
      )

      OutlinedButton(
        onClick = onReRegisterCallbacks,
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("reregister_callbacks_btn"),
      ) {
        Icon(
          imageVector = Icons.Filled.Refresh,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(strings.reRegisterBtn)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OemSurvivalCard(
  strings: AppStrings,
  language: AppLanguage,
) {
  val context = LocalContext.current
  val detectedBrand = remember { OemHelper.detectCurrentBrand() }
  val detectedInfo = remember(detectedBrand) { OemHelper.guideFor(detectedBrand) }
  var selectedBrand by remember {
    mutableStateOf(if (detectedBrand == OemBrand.OTHER) OemBrand.TRANSSION else detectedBrand)
  }
  val info = remember(selectedBrand) { OemHelper.guideFor(selectedBrand) }
  val steps = remember(selectedBrand, language) { OemHelper.stepsFor(selectedBrand, language) }

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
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
            Modifier.size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.PhoneAndroid,
            contentDescription = strings.oemCardTitle,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(strings.oemCardTitle, style = MaterialTheme.typography.titleMedium)
          Text(
            text = "${strings.oemDetectedPrefix} ${detectedBrand.displayName} (${detectedInfo.osSkin})",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        listOf(
            OemBrand.TRANSSION,
            OemBrand.XIAOMI,
            OemBrand.OPPO_REALME,
            OemBrand.VIVO,
            OemBrand.SAMSUNG,
            OemBrand.HUAWEI,
          )
          .forEach { brand ->
            val selected = selectedBrand == brand
            FilterChip(
              selected = selected,
              onClick = { selectedBrand = brand },
              label = { Text(brand.displayName.substringBefore(" /"), style = MaterialTheme.typography.labelMedium) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("oem_chip_${brand.name.lowercase()}"),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.primary,
                ),
            )
          }
      }

      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = "${selectedBrand.displayName} • ${info.osSkin}",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        steps.forEach { step ->
          Text(
            text = step,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Button(
        onClick = { OemHelper.openOemAutoStartSettings(context, selectedBrand) },
        modifier =
          Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("open_oem_manager_btn"),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color(0xFF061018),
          ),
      ) {
        Icon(
          imageVector = Icons.Filled.PhoneAndroid,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(strings.oemOpenManagerBtn, fontWeight = FontWeight.Bold)
      }
    }
  }
}

private fun openSystemSettingsSafe(context: Context, primaryAction: String, fallbackAction: String) {
  try {
    context.startActivity(Intent(primaryAction).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
  } catch (_: Throwable) {
    try {
      context.startActivity(Intent(fallbackAction).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
    } catch (_: Throwable) {}
  }
}

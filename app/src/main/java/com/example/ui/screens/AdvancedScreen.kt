package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.BuildConfig
import com.example.data.IndicatorSettings
import com.example.monitor.OemBrand
import com.example.monitor.OemHelper
import com.example.monitor.PrivacyMonitorState
import com.example.shizuku.ShizukuManager
import com.example.shizuku.ShizukuUiState
import com.example.ui.strings.AppStrings

private data class AdbCommandItem(
  val title: String,
  val description: String,
  val command: String,
  val badgeText: String,
  val isWarning: Boolean = false,
  val testTag: String,
)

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
  onToggleAutoApplyShizuku: (Boolean) -> Unit,
  onRequestShizukuPermission: () -> Unit,
  onRefreshShizuku: () -> Unit,
  onRunShizukuCommand: (String) -> Unit,
  onClearShizukuOutput: () -> Unit,
  onBuildExportJson: () -> String,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val pkg = context.packageName
  val hasBuiltInSystemDot = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
  val androidReleaseLabel = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
  val deviceModel = remember { "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}" }

  val adbCommands =
    remember(strings, pkg) {
      listOf(
        AdbCommandItem(
          title = strings.adbWhitelistTitle,
          description = strings.adbWhitelistDesc,
          command = "adb shell dumpsys deviceidle whitelist +$pkg",
          badgeText = "ALL OS",
          testTag = "copy_adb_whitelist",
        ),
        AdbCommandItem(
          title = strings.adbAppOpsTitle,
          description = strings.adbAppOpsDesc,
          command =
            "adb shell cmd appops set $pkg RUN_ANY_IN_BACKGROUND allow && cmd appops set $pkg SYSTEM_ALERT_WINDOW allow",
          badgeText = "OEM FIX",
          testTag = "copy_adb_appops",
        ),
        AdbCommandItem(
          title = strings.adbStandbyTitle,
          description = strings.adbStandbyDesc,
          command = "adb shell am set-standby-bucket $pkg active",
          badgeText = "ALL OS",
          testTag = "copy_adb_standby",
        ),
        AdbCommandItem(
          title = strings.adbAccessibilityTitle,
          description = strings.adbAccessibilityDesc,
          command =
            "adb shell settings put secure enabled_accessibility_services $pkg/com.example.service.PrivacyDotAccessibilityService",
          badgeText = "OLD OS",
          testTag = "copy_adb_accessibility",
        ),
        AdbCommandItem(
          title = strings.adbInspectTitle,
          description = strings.adbInspectDesc,
          command = "adb shell device_config get privacy camera_mic_icons_enabled",
          badgeText = "API 31+",
          testTag = "copy_adb_inspect",
        ),
        AdbCommandItem(
          title = strings.adbHideDotTitle,
          description = strings.adbHideDotDesc,
          command = "adb shell device_config put privacy camera_mic_icons_enabled false default",
          badgeText = "12 / 13",
          isWarning = true,
          testTag = "copy_adb_hide",
        ),
        AdbCommandItem(
          title = strings.adbRestoreDotTitle,
          description = strings.adbRestoreDotDesc,
          command = "adb shell device_config put privacy camera_mic_icons_enabled true default",
          badgeText = "RESTORE",
          testTag = "copy_adb_restore",
        ),
      )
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
                color = MaterialTheme.colorScheme.onSurface,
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

      // 0. Shizuku Privileged Bridge Card
      item {
        ShizukuStatusCard(
          strings = strings,
          shizukuState = shizukuState,
          onOpenOrInstall = { ShizukuManager.openShizukuOrDownload(context) },
          onRequestPermission = onRequestShizukuPermission,
          onRefresh = onRefreshShizuku,
        )
      }

      // 1. Device Diagnostics Card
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

      // 1b. OEM Survival Guide (Tecno/Infinix/itel, Xiaomi, Oppo/Realme, Vivo, Samsung, Huawei)
      item {
        OemSurvivalCard(
          strings = strings,
          language = settings.language,
        )
      }

      // 2. Smart Behavior Toggles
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
              icon = Icons.Filled.Bolt,
              iconTint = MaterialTheme.colorScheme.primary,
              title = strings.autoApplyShizukuTitle,
              subtitle = strings.autoApplyShizukuDesc,
              checked = settings.autoApplyShizukuOnBoot,
              onCheckedChange = onToggleAutoApplyShizuku,
              testTag = "auto_apply_shizuku_switch",
            )
            Text(
              text = strings.rebootShizukuNote,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
            )
          }
        }
      }

      // 3. System Shortcuts, Quick Settings Tile Tip & JSON Log Export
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
                Text(
                  text = strings.quickTileTipTitle,
                  style = MaterialTheme.typography.labelLarge,
                )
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

      // 4. ADB Power-User Command Lab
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Terminal,
                  contentDescription = strings.adbLabTitle,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(20.dp),
                )
                Text(strings.adbLabTitle, style = MaterialTheme.typography.titleMedium)
              }
              Text(
                text = strings.adbLabSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            // Honest Android 14/15 limitation banner
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f))
                  .border(
                    1.dp,
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
                    RoundedCornerShape(14.dp),
                  )
                  .padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = strings.adbModernWarning,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            if (shizukuState.isExecuting) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                  text = strings.shizukuRunningCmd,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)))
              }
            }

            if (shizukuState.lastOutput.isNotBlank()) {
              ShizukuConsoleCard(
                title = strings.shizukuConsoleTitle,
                command = shizukuState.lastCommand,
                output = shizukuState.lastOutput,
                exitCode = shizukuState.lastExitCode,
                clearDesc = strings.shizukuClearConsole,
                onClear = onClearShizukuOutput,
              )
            }

            val canRunViaShizuku =
              shizukuState.isRunning && shizukuState.isPermissionGranted && !shizukuState.isExecuting

            adbCommands.forEach { item ->
              AdbCommandCard(
                item = item,
                copyLabel = strings.copyBtn,
                runLabel = strings.shizukuRunBtn,
                canRunViaShizuku = canRunViaShizuku,
                onRun = { onRunShizukuCommand(item.command) },
                onCopy = {
                  copyToClipboard(context, item.title, item.command)
                  onShowMessage(strings.copiedMsg)
                },
              )
            }
          }
        }
      }

      // 5. GitHub Build & Release Info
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
        Modifier.size(38.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(iconTint.copy(alpha = 0.14f)),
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
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun ShizukuStatusCard(
  strings: AppStrings,
  shizukuState: ShizukuUiState,
  onOpenOrInstall: () -> Unit,
  onRequestPermission: () -> Unit,
  onRefresh: () -> Unit,
) {
  val isReady = shizukuState.isRunning && shizukuState.isPermissionGranted
  val accentColor =
    when {
      isReady -> MaterialTheme.colorScheme.primary
      shizukuState.isRunning -> MaterialTheme.colorScheme.secondary
      else -> MaterialTheme.colorScheme.tertiary
    }
  val statusLabel =
    when {
      isReady -> {
        val uidSuffix = if (shizukuState.uid >= 0) " (UID ${shizukuState.uid})" else ""
        "${strings.shizukuConnected}$uidSuffix"
      }
      shizukuState.isRunning -> strings.shizukuNeedPermission
      shizukuState.isInstalled -> strings.shizukuStopped
      else -> strings.shizukuNotInstalled
    }

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(13.dp))
              .background(accentColor.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Bolt,
            contentDescription = strings.shizukuTitle,
            tint = accentColor,
            modifier = Modifier.size(24.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.shizukuTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = strings.shizukuSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onRefresh,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("shizuku_refresh_btn"),
        ) {
          Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = strings.shizukuRefreshBtn,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier =
            Modifier.clip(RoundedCornerShape(50))
              .background(accentColor.copy(alpha = 0.14f))
              .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
          Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accentColor))
          Text(
            text = statusLabel,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
          )
        }

        if (isReady) {
          OutlinedButton(
            onClick = onOpenOrInstall,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("shizuku_open_btn"),
          ) {
            Text(strings.shizukuOpenBtn, style = MaterialTheme.typography.labelMedium)
          }
        } else if (shizukuState.isRunning) {
          Button(
            onClick = onRequestPermission,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("shizuku_grant_btn"),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = Color(0xFF061018),
              ),
          ) {
            Text(strings.shizukuGrantBtn, fontWeight = FontWeight.Bold)
          }
        } else {
          Button(
            onClick = onOpenOrInstall,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("shizuku_action_btn"),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = Color(0xFF061018),
              ),
          ) {
            Text(
              text =
                if (shizukuState.isInstalled) strings.shizukuOpenBtn
                else strings.shizukuInstallBtn,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ShizukuConsoleCard(
  title: String,
  command: String,
  output: String,
  exitCode: Int?,
  clearDesc: String,
  onClear: () -> Unit,
) {
  val ok = exitCode == 0
  val statusColor = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(Color(0xFF04080E))
        .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
        .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = statusColor)
        if (exitCode != null) {
          Text(
            text = "exit $exitCode",
            style = MaterialTheme.typography.labelSmall,
            color = statusColor,
            modifier =
              Modifier.clip(RoundedCornerShape(6.dp))
                .background(statusColor.copy(alpha = 0.14f))
                .padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }
      IconButton(
        onClick = onClear,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("shizuku_clear_console_btn"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = clearDesc,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }
    }
    if (command.isNotBlank()) {
      Text(
        text = "$ $command",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Text(
      text = output,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun AdbCommandCard(
  item: AdbCommandItem,
  copyLabel: String,
  runLabel: String,
  canRunViaShizuku: Boolean,
  onRun: () -> Unit,
  onCopy: () -> Unit,
) {
  val badgeColor =
    if (item.isWarning) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(Color(0xFF060B12))
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
        .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = item.title,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f, fill = false),
        )
        Text(
          text = item.badgeText,
          style = MaterialTheme.typography.labelSmall,
          color = badgeColor,
          modifier =
            Modifier.clip(RoundedCornerShape(6.dp))
              .background(badgeColor.copy(alpha = 0.16f))
              .padding(horizontal = 6.dp, vertical = 2.dp),
        )
      }
      Text(
        text = item.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(8.dp))
          .background(MaterialTheme.colorScheme.surface)
          .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
      Text(
        text = item.command,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilledTonalButton(
        onClick = onRun,
        enabled = canRunViaShizuku,
        modifier =
          Modifier.weight(1f).minimumInteractiveComponentSize().testTag("run_${item.testTag}"),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        colors =
          ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary,
          ),
      ) {
        Icon(
          imageVector = Icons.Filled.PlayArrow,
          contentDescription = runLabel,
          modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(runLabel, style = MaterialTheme.typography.labelMedium)
      }

      OutlinedButton(
        onClick = onCopy,
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag(item.testTag),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.ContentCopy,
          contentDescription = copyLabel,
          modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(copyLabel, style = MaterialTheme.typography.labelMedium)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OemSurvivalCard(
  strings: AppStrings,
  language: com.example.data.AppLanguage,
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

private fun copyToClipboard(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
  clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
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

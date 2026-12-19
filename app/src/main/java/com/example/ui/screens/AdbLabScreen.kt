package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.shizuku.ShizukuUiState
import com.example.ui.strings.AppStrings

private data class AdbLabCommand(
  val title: String,
  val description: String,
  val command: String,
  val badgeText: String,
  val isWarning: Boolean = false,
  val testTag: String,
)

@Composable
fun AdbLabScreen(
  strings: AppStrings,
  shizukuState: ShizukuUiState,
  onRunShizukuCommand: (String) -> Unit,
  onClearShizukuOutput: () -> Unit,
  onShowMessage: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val pkg = context.packageName
  val canRunViaShizuku =
    shizukuState.isRunning && shizukuState.isPermissionGranted && !shizukuState.isExecuting

  val adbCommands =
    remember(strings, pkg) {
      listOf(
        AdbLabCommand(
          title = strings.adbWhitelistTitle,
          description = strings.adbWhitelistDesc,
          command = "adb shell dumpsys deviceidle whitelist +$pkg",
          badgeText = "ALL OS",
          testTag = "copy_adb_whitelist",
        ),
        AdbLabCommand(
          title = strings.adbAppOpsTitle,
          description = strings.adbAppOpsDesc,
          command =
            "adb shell cmd appops set $pkg RUN_ANY_IN_BACKGROUND allow && cmd appops set $pkg SYSTEM_ALERT_WINDOW allow",
          badgeText = "OEM FIX",
          testTag = "copy_adb_appops",
        ),
        AdbLabCommand(
          title = strings.adbStandbyTitle,
          description = strings.adbStandbyDesc,
          command = "adb shell am set-standby-bucket $pkg active",
          badgeText = "ALL OS",
          testTag = "copy_adb_standby",
        ),
        AdbLabCommand(
          title = strings.adbAccessibilityTitle,
          description = strings.adbAccessibilityDesc,
          command =
            "adb shell settings put secure enabled_accessibility_services $pkg/com.example.service.PrivacyDotAccessibilityService",
          badgeText = "OLD OS",
          testTag = "copy_adb_accessibility",
        ),
        AdbLabCommand(
          title = strings.adbInspectTitle,
          description = strings.adbInspectDesc,
          command = "adb shell device_config get privacy camera_mic_icons_enabled",
          badgeText = "API 31+",
          testTag = "copy_adb_inspect",
        ),
        AdbLabCommand(
          title = strings.adbHideDotTitle,
          description = strings.adbHideDotDesc,
          command = "adb shell device_config put privacy camera_mic_icons_enabled false default",
          badgeText = if (Build.VERSION.SDK_INT >= 36) "LOCKED 16+" else "12 / 13",
          isWarning = true,
          testTag = "copy_adb_hide",
        ),
        AdbLabCommand(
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("adb_lab_back_btn"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = strings.appFilterBackDesc,
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(strings.adbLabTitle, style = MaterialTheme.typography.titleLarge)
            Text(
              strings.adbLabSubtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      item {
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
      }

      if (shizukuState.isExecuting) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = strings.shizukuRunningCmd,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)))
          }
        }
      }

      if (shizukuState.lastOutput.isNotBlank()) {
        item {
          AdbConsoleBox(
            title = strings.shizukuConsoleTitle,
            command = shizukuState.lastCommand,
            output = shizukuState.lastOutput,
            exitCode = shizukuState.lastExitCode,
            clearDesc = strings.shizukuClearConsole,
            onClear = onClearShizukuOutput,
          )
        }
      }

      items(adbCommands, key = { it.testTag }) { item ->
        AdbLabCommandCard(
          item = item,
          copyLabel = strings.copyBtn,
          runLabel = strings.shizukuRunBtn,
          canRunViaShizuku = canRunViaShizuku,
          onRun = { onRunShizukuCommand(item.command) },
          onCopy = {
            val clipboard =
              context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText(item.title, item.command))
            onShowMessage(strings.copiedMsg)
          },
        )
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun AdbConsoleBox(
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
private fun AdbLabCommandCard(
  item: AdbLabCommand,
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
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.surface)
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
        .padding(14.dp),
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
          .background(Color(0xFF060B12))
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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

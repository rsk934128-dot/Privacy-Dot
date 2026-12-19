package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.IndicatorSettings
import com.example.monitor.PrivacyMonitorState
import com.example.shizuku.ShizukuManager
import com.example.shizuku.ShizukuUiState
import com.example.ui.strings.AppStrings

@Composable
fun ShizukuScreen(
  strings: AppStrings,
  settings: IndicatorSettings,
  monitorState: PrivacyMonitorState,
  shizukuState: ShizukuUiState,
  onRequestShizukuPermission: () -> Unit,
  onRefreshShizuku: () -> Unit,
  onToggleAutoApplyShizuku: (Boolean) -> Unit,
  onToggleShizukuSensorSync: (Boolean) -> Unit,
  onRunShizukuSensorSync: () -> Unit,
  onOpenAdbLab: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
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

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("shizuku_back_btn"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = strings.appFilterBackDesc,
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(strings.shizukuTitle, style = MaterialTheme.typography.titleLarge)
            Text(
              strings.shizukuSubtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Status & Action Card
      item {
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

              IconButton(
                onClick = onRefreshShizuku,
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("shizuku_refresh_btn"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Refresh,
                  contentDescription = strings.shizukuRefreshBtn,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            if (isReady) {
              OutlinedButton(
                onClick = { ShizukuManager.openShizukuOrDownload(context) },
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("shizuku_open_btn"),
              ) {
                Text(strings.shizukuOpenBtn, style = MaterialTheme.typography.labelLarge)
              }
            } else if (shizukuState.isRunning) {
              Button(
                onClick = onRequestShizukuPermission,
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("shizuku_grant_btn"),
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
                onClick = { ShizukuManager.openShizukuOrDownload(context) },
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("shizuku_action_btn"),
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

            if (Build.VERSION.SDK_INT >= 36) {
              Text(
                text = strings.android16ShizukuNote,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
                    .padding(10.dp),
              )
            }
          }
        }
      }

      // Automation & Sensor Sync Toggles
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
            ShizukuSwitchRow(
              icon = Icons.Filled.Bolt,
              tint = MaterialTheme.colorScheme.primary,
              title = strings.autoApplyShizukuTitle,
              subtitle = strings.autoApplyShizukuDesc,
              checked = settings.autoApplyShizukuOnBoot,
              onCheckedChange = onToggleAutoApplyShizuku,
              testTag = "auto_apply_shizuku_switch",
            )
            ShizukuSwitchRow(
              icon = Icons.Filled.Memory,
              tint = MaterialTheme.colorScheme.tertiary,
              title = strings.shizukuSyncToggleTitle,
              subtitle = strings.shizukuSyncToggleDesc,
              checked = settings.shizukuSensorSyncEnabled,
              onCheckedChange = onToggleShizukuSensorSync,
              testTag = "shizuku_sensor_sync_switch",
            )

            if (monitorState.lastShizukuProbeSummary.isNotBlank()) {
              Text(
                text = monitorState.lastShizukuProbeSummary,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF060B12))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
              )
            }

            FilledTonalButton(
              onClick = onRunShizukuSensorSync,
              enabled = isReady,
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .testTag("shizuku_sensor_probe_btn"),
            ) {
              Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(strings.shizukuProbeBtn)
            }

            Text(
              text = strings.rebootShizukuNote,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Quick link to ADB Command Lab
      item {
        OutlinedButton(
          onClick = onOpenAdbLab,
          modifier =
            Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("shizuku_to_adb_btn"),
        ) {
          Icon(
            imageVector = Icons.Filled.Terminal,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(strings.adbLabTitle)
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun ShizukuSwitchRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(tint.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(imageVector = icon, contentDescription = title, tint = tint, modifier = Modifier.size(20.dp))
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

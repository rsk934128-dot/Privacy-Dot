package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.HistoryToggleOff
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AccessLogEntity
import com.example.data.IndicatorSettings
import com.example.ui.strings.AppStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class LogFilter {
  ALL,
  CAMERA,
  MICROPHONE,
}

@Composable
fun HistoryScreen(
  strings: AppStrings,
  settings: IndicatorSettings,
  logs: List<AccessLogEntity>,
  onDeleteLog: (Long) -> Unit,
  onClearAllLogs: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedFilter by remember { mutableStateOf(LogFilter.ALL) }
  var showClearDialog by remember { mutableStateOf(false) }

  val startOfToday = remember {
    Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
  }

  val todayCameraCount =
    remember(logs, startOfToday) {
      logs.count { it.sensorType == "CAMERA" && it.startedAtMillis >= startOfToday }
    }
  val todayMicCount =
    remember(logs, startOfToday) {
      logs.count { it.sensorType == "MICROPHONE" && it.startedAtMillis >= startOfToday }
    }

  val filteredLogs =
    remember(logs, selectedFilter) {
      when (selectedFilter) {
        LogFilter.ALL -> logs
        LogFilter.CAMERA -> logs.filter { it.sensorType == "CAMERA" }
        LogFilter.MICROPHONE -> logs.filter { it.sensorType == "MICROPHONE" }
      }
    }

  val timeFormatter = remember { SimpleDateFormat("hh:mm:ss a • dd MMM", Locale.getDefault()) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Summary counters
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          MetricCard(
            label = strings.todayCameraCount,
            value = todayCameraCount.toString(),
            accent = Color(settings.cameraColorHex),
            modifier = Modifier.weight(1f),
          )
          MetricCard(
            label = strings.todayMicCount,
            value = todayMicCount.toString(),
            accent = Color(settings.micColorHex),
            modifier = Modifier.weight(1f),
          )
          MetricCard(
            label = strings.totalEventsCount,
            value = logs.size.toString(),
            accent = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Filter chips & Clear button
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = selectedFilter == LogFilter.ALL,
              onClick = { selectedFilter = LogFilter.ALL },
              label = { Text(strings.filterAll) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("filter_all"),
            )
            FilterChip(
              selected = selectedFilter == LogFilter.CAMERA,
              onClick = { selectedFilter = LogFilter.CAMERA },
              label = { Text(strings.filterCamera) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("filter_camera"),
            )
            FilterChip(
              selected = selectedFilter == LogFilter.MICROPHONE,
              onClick = { selectedFilter = LogFilter.MICROPHONE },
              label = { Text(strings.filterMic) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("filter_mic"),
            )
          }

          if (logs.isNotEmpty()) {
            IconButton(
              onClick = { showClearDialog = true },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_logs_btn"),
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteSweep,
                contentDescription = strings.clearAllBtn,
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
      }

      if (filteredLogs.isEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.HistoryToggleOff,
                  contentDescription = strings.emptyHistoryTitle,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(28.dp),
                )
              }
              Text(
                text = strings.emptyHistoryTitle,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
              )
              Text(
                text = strings.emptyHistoryDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(items = filteredLogs, key = { it.id }) { log ->
          val isCam = log.sensorType == "CAMERA"
          val accent = Color(if (isCam) settings.cameraColorHex else settings.micColorHex)
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.testTag("log_item_${log.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(42.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = if (isCam) Icons.Filled.CameraAlt else Icons.Filled.Mic,
                  contentDescription = log.sensorType,
                  tint = accent,
                )
              }

              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = log.appName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  if (log.isSelfTest) {
                    Text(
                      text = strings.selfTestBadge,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.tertiary,
                      modifier =
                        Modifier.clip(RoundedCornerShape(6.dp))
                          .background(MaterialTheme.colorScheme.tertiaryContainer)
                          .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                }
                Text(
                  text = timeFormatter.format(Date(log.startedAtMillis)),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text =
                    "${if (isCam) strings.cameraLabel else strings.micLabel} • ${
                      strings.durationSecondsFormat(log.durationMillis)
                    }",
                  style = MaterialTheme.typography.bodyMedium,
                  color = accent,
                )
              }

              IconButton(
                onClick = { onDeleteLog(log.id) },
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("delete_log_${log.id}"),
              ) {
                Icon(
                  imageVector = Icons.Filled.DeleteOutline,
                  contentDescription = "Delete log",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }

  if (showClearDialog) {
    AlertDialog(
      onDismissRequest = { showClearDialog = false },
      title = { Text(strings.clearConfirmTitle) },
      text = { Text(strings.clearConfirmBody) },
      confirmButton = {
        Button(
          onClick = {
            showClearDialog = false
            onClearAllLogs()
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = Color.White,
            ),
          modifier = Modifier.testTag("confirm_clear_logs_btn"),
        ) {
          Text(strings.confirmYes)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearDialog = false }) { Text(strings.cancelLabel) }
      },
    )
  }
}

@Composable
private fun MetricCard(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = accent,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

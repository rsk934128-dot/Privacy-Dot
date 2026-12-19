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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.HistoryToggleOff
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Leaderboard
import com.example.data.AccessLogEntity
import com.example.data.HistoryAnalytics
import com.example.data.IndicatorSettings
import com.example.data.LogRetentionPeriod
import com.example.data.TopAppStat
import com.example.ui.components.HistoricalAnalyticsChartCard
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
  strings: AppStrings,
  settings: IndicatorSettings,
  logs: List<AccessLogEntity>,
  onToggleHideSelfTests: (Boolean) -> Unit,
  onSelectRetentionPeriod: (LogRetentionPeriod) -> Unit,
  onDeleteLog: (Long) -> Unit,
  onClearAllLogs: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedFilter by remember { mutableStateOf(LogFilter.ALL) }
  var selectedAppFilter by remember { mutableStateOf<Pair<String, String>?>(null) }
  var showClearDialog by remember { mutableStateOf(false) }

  val visibleBaseLogs =
    remember(logs, settings.hideSelfTests) {
      if (settings.hideSelfTests) logs.filter { !it.isSelfTest } else logs
    }

  val startOfToday = remember {
    Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
  }

  val todayCameraCount =
    remember(visibleBaseLogs, startOfToday) {
      visibleBaseLogs.count { it.sensorType == "CAMERA" && it.startedAtMillis >= startOfToday }
    }
  val todayMicCount =
    remember(visibleBaseLogs, startOfToday) {
      visibleBaseLogs.count { it.sensorType == "MICROPHONE" && it.startedAtMillis >= startOfToday }
    }

  val analytics =
    remember(logs, settings.hideSelfTests) {
      HistoryAnalytics.compute(
        logs = logs,
        days = 7,
        weeks = 6,
        includeSelfTests = !settings.hideSelfTests,
      )
    }

  val filteredLogs =
    remember(visibleBaseLogs, selectedFilter, selectedAppFilter) {
      val bySensor =
        when (selectedFilter) {
          LogFilter.ALL -> visibleBaseLogs
          LogFilter.CAMERA -> visibleBaseLogs.filter { it.sensorType == "CAMERA" }
          LogFilter.MICROPHONE -> visibleBaseLogs.filter { it.sensorType == "MICROPHONE" }
        }
      val appPkg = selectedAppFilter?.first
      if (appPkg.isNullOrBlank()) {
        bySensor
      } else {
        bySensor.filter { log ->
          val key = log.packageName.ifBlank { log.appName.ifBlank { "system" } }
          key == appPkg
        }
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
            value = visibleBaseLogs.size.toString(),
            accent = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Interactive daily & weekly trend analytics chart (always visible)
      item {
        HistoricalAnalyticsChartCard(
          strings = strings,
          dailyBuckets = analytics.dailyTrendBuckets,
          weeklyBuckets = analytics.weeklyBuckets,
          cameraColor = Color(settings.cameraColorHex),
          micColor = Color(settings.micColorHex),
        )
      }

      if (logs.isNotEmpty()) {
        item {
          TopAppsBreakdownCard(
            title = strings.topAppsTitle,
            hintText = strings.tapTopAppHint,
            emptyText = strings.topAppsEmpty,
            topApps = analytics.topApps,
            selectedPackage = selectedAppFilter?.first,
            cameraColor = Color(settings.cameraColorHex),
            micColor = Color(settings.micColorHex),
            formatDuration = strings.durationSecondsFormat,
            onSelectApp = { stat ->
              selectedAppFilter =
                if (selectedAppFilter?.first == stat.packageName) null
                else stat.packageName to stat.appName
            },
          )
        }
      }

      // Filter chips, Hide Self-Tests toggle & Clear button
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FlowRow(
              modifier = Modifier.weight(1f),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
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
              FilterChip(
                selected = settings.hideSelfTests,
                onClick = { onToggleHideSelfTests(!settings.hideSelfTests) },
                label = { Text(strings.hideSelfTestsLabel) },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Filled.VisibilityOff,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("filter_hide_self_tests"),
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

          selectedAppFilter?.let { (_, appName) ->
            FilterChip(
              selected = true,
              onClick = { selectedAppFilter = null },
              label = { Text("${strings.filteredAppPrefix}: $appName") },
              trailingIcon = {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = strings.cancelLabel,
                  modifier = Modifier.size(16.dp),
                )
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_app_filter_chip"),
            )
          }

          // Auto-delete log retention row
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = strings.retentionLabel,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              val options =
                listOf(
                  LogRetentionPeriod.KEEP_ALL to strings.retentionKeepAll,
                  LogRetentionPeriod.DAYS_7 to strings.retention7d,
                  LogRetentionPeriod.DAYS_30 to strings.retention30d,
                  LogRetentionPeriod.DAYS_90 to strings.retention90d,
                )
              options.forEach { (period, label) ->
                FilterChip(
                  selected = settings.logRetentionPeriod == period,
                  onClick = { onSelectRetentionPeriod(period) },
                  label = { Text(label) },
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .testTag("retention_${period.name.lowercase()}"),
                )
              }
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

@Composable
private fun TopAppsBreakdownCard(
  title: String,
  hintText: String,
  emptyText: String,
  topApps: List<TopAppStat>,
  selectedPackage: String?,
  cameraColor: Color,
  micColor: Color,
  formatDuration: (Long) -> String,
  onSelectApp: (TopAppStat) -> Unit,
) {
  val peak = remember(topApps) { topApps.maxOfOrNull { it.totalCount }?.coerceAtLeast(1) ?: 1 }

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.testTag("history_top_apps_card"),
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
          imageVector = Icons.Filled.Leaderboard,
          contentDescription = title,
          tint = MaterialTheme.colorScheme.tertiary,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(title, style = MaterialTheme.typography.titleMedium)
          Text(
            text = hintText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (topApps.isEmpty()) {
        Text(
          text = emptyText,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        topApps.forEach { stat ->
          val camFraction = stat.cameraCount.toFloat() / peak
          val micFraction = stat.micCount.toFloat() / peak
          val isSelected = selectedPackage == stat.packageName
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(
                  if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                  else Color.Transparent
                )
                .clickable { onSelectApp(stat) }
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .testTag("top_app_item_${stat.packageName}"),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stat.appName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color =
                  if (isSelected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = "${stat.totalCount}x • ${formatDuration(stat.totalDurationMillis)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(50))
                  .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
            ) {
              if (camFraction > 0f) {
                Box(
                  modifier =
                    Modifier.weight(camFraction.coerceAtLeast(0.02f))
                      .height(8.dp)
                      .background(cameraColor)
                )
              }
              if (micFraction > 0f) {
                Box(
                  modifier =
                    Modifier.weight(micFraction.coerceAtLeast(0.02f))
                      .height(8.dp)
                      .background(micColor)
                )
              }
              val remaining = (1f - camFraction - micFraction).coerceAtLeast(0f)
              if (remaining > 0f) {
                Spacer(Modifier.weight(remaining))
              }
            }
          }
        }
      }
    }
  }
}

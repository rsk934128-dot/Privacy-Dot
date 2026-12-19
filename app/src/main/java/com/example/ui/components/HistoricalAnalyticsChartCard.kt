package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HistoryAnalytics
import com.example.data.TrendBucket
import com.example.data.TrendGranularity
import com.example.ui.strings.AppStrings
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

private enum class TrendChartMode {
  AREA,
  BAR,
}

@Composable
fun HistoricalAnalyticsChartCard(
  strings: AppStrings,
  dailyBuckets: List<TrendBucket>,
  weeklyBuckets: List<TrendBucket>,
  cameraColor: Color,
  micColor: Color,
  modifier: Modifier = Modifier,
) {
  var granularity by remember { mutableStateOf(TrendGranularity.DAILY) }
  var chartMode by remember { mutableStateOf(TrendChartMode.AREA) }
  var showCameraSeries by remember { mutableStateOf(true) }
  var showMicSeries by remember { mutableStateOf(true) }
  var selectedIndex by remember { mutableStateOf<Int?>(null) }

  val activeBuckets =
    remember(granularity, dailyBuckets, weeklyBuckets) {
      when (granularity) {
        TrendGranularity.DAILY -> dailyBuckets
        TrendGranularity.WEEKLY -> weeklyBuckets
      }
    }

  val stats =
    remember(activeBuckets, showCameraSeries, showMicSeries) {
      HistoryAnalytics.computeTrendStats(
        buckets = activeBuckets,
        showCamera = showCameraSeries,
        showMic = showMicSeries,
      )
    }

  val hasAnyData = remember(activeBuckets) { activeBuckets.any { it.total > 0 } }
  val rawPeak =
    remember(activeBuckets, showCameraSeries, showMicSeries) {
      activeBuckets.maxOfOrNull { bucket ->
        maxOf(
          if (showCameraSeries) bucket.cameraCount else 0,
          if (showMicSeries) bucket.micCount else 0,
        )
      } ?: 0
    }
  val yMax = remember(rawPeak) { niceAxisMax(rawPeak) }
  val yTicks = remember(yMax) { listOf(yMax, yMax / 2, 0) }

  val revealAnim = remember { Animatable(0f) }
  LaunchedEffect(granularity, chartMode) {
    revealAnim.snapTo(0f)
    revealAnim.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
    )
  }
  val revealProgress = revealAnim.value

  val selectedBucket =
    selectedIndex?.takeIf { it in activeBuckets.indices }?.let { activeBuckets[it] }

  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
  val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
  val surfaceBg = MaterialTheme.colorScheme.surface
  val crosshairColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.fillMaxWidth().testTag("history_analytics_chart_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header + Chart Type Switch (Area / Bar)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector =
              if (chartMode == TrendChartMode.AREA) Icons.AutoMirrored.Filled.ShowChart
              else Icons.Filled.BarChart,
            contentDescription = strings.analyticsChartTitle,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.analyticsChartTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = strings.analyticsChartSubtitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
          )
        }
      }

      // Daily / Weekly selector + Area / Bar toggle
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = granularity == TrendGranularity.DAILY,
            onClick = {
              granularity = TrendGranularity.DAILY
              selectedIndex = null
            },
            label = { Text(strings.granularityDaily) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                selectedLabelColor = MaterialTheme.colorScheme.primary,
              ),
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("analytics_granularity_daily"),
          )
          FilterChip(
            selected = granularity == TrendGranularity.WEEKLY,
            onClick = {
              granularity = TrendGranularity.WEEKLY
              selectedIndex = null
            },
            label = { Text(strings.granularityWeekly) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                selectedLabelColor = MaterialTheme.colorScheme.primary,
              ),
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("analytics_granularity_weekly"),
          )
        }

        // Compact chart mode toggle (Area vs Bars)
        Row(
          modifier =
            Modifier.clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ModeToggleButton(
            selected = chartMode == TrendChartMode.AREA,
            icon = Icons.AutoMirrored.Filled.ShowChart,
            contentDescription = strings.chartModeArea,
            testTag = "analytics_mode_area",
            onClick = { chartMode = TrendChartMode.AREA },
          )
          ModeToggleButton(
            selected = chartMode == TrendChartMode.BAR,
            icon = Icons.Filled.BarChart,
            contentDescription = strings.chartModeBar,
            testTag = "analytics_mode_bar",
            onClick = { chartMode = TrendChartMode.BAR },
          )
        }
      }

      // Summary KPI strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TrendKpiPill(
          label = strings.periodTotalLabel,
          value = stats.totalEvents.toString(),
          subValue = strings.durationSecondsFormat(stats.totalDurationMillis),
          accent = MaterialTheme.colorScheme.tertiary,
          modifier = Modifier.weight(1f),
        )
        TrendKpiPill(
          label = strings.peakPeriodLabel,
          value = stats.peakCount.toString(),
          subValue = stats.peakLabel,
          accent = cameraColor,
          modifier = Modifier.weight(1f),
        )
        TrendKpiPill(
          label = strings.avgPerPeriodLabel,
          value = String.format(Locale.US, "%.1f", stats.averagePerPeriod),
          subValue = strings.eventsUnit,
          accent = micColor,
          modifier = Modifier.weight(1f),
        )
      }

      // Interactive Tooltip Banner (Recharts-style hover/tap readout)
      AnimatedContent(
        targetState = selectedBucket,
        transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
        label = "tooltip_transition",
      ) { bucket ->
        if (bucket != null) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth().testTag("analytics_tooltip_banner"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = bucket.rangeLabel,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text =
                    "${strings.totalDurationLabel}: ${
                      strings.durationSecondsFormat(bucket.totalDurationMillis)
                    }",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (showCameraSeries) {
                  TooltipMetricChip(
                    color = cameraColor,
                    label = strings.cameraLabel,
                    count = bucket.cameraCount,
                  )
                }
                if (showMicSeries) {
                  TooltipMetricChip(
                    color = micColor,
                    label = strings.micLabel,
                    count = bucket.micCount,
                  )
                }
              }
            }
          }
        } else {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.TouchApp,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = if (hasAnyData) strings.tapChartHint else strings.emptyChartHint,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
            )
          }
        }
      }

      // Main Interactive Plot Area with Y-axis ticks + Canvas + X-axis labels
      Row(
        modifier = Modifier.fillMaxWidth().height(186.dp),
        verticalAlignment = Alignment.Top,
      ) {
        // Y-axis tick labels
        Column(
          modifier = Modifier.width(30.dp).fillMaxHeight().padding(top = 4.dp, bottom = 24.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.End,
        ) {
          yTicks.forEach { tick ->
            Text(
              text = tick.toString(),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }

        Spacer(Modifier.width(6.dp))

        // Canvas + aligned X-axis labels
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
          val canvasDescription =
            "${strings.analyticsChartTitle} ${granularity.name} ${chartMode.name}"
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .weight(1f)
                .semantics { contentDescription = canvasDescription }
                .testTag("analytics_chart_canvas")
                .pointerInput(activeBuckets) {
                  detectTapGestures { offset ->
                    val idx = mapXToIndex(offset.x, size.width.toFloat(), activeBuckets.size)
                    selectedIndex = if (selectedIndex == idx) null else idx
                  }
                }
                .pointerInput(activeBuckets) {
                  detectHorizontalDragGestures(
                    onDragStart = { offset ->
                      selectedIndex =
                        mapXToIndex(offset.x, size.width.toFloat(), activeBuckets.size)
                    },
                    onHorizontalDrag = { change, _ ->
                      selectedIndex =
                        mapXToIndex(change.position.x, size.width.toFloat(), activeBuckets.size)
                    },
                  )
                }
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val plotTop = 8.dp.toPx()
              val plotBottom = size.height - 6.dp.toPx()
              val plotHeight = (plotBottom - plotTop).coerceAtLeast(1f)
              val count = activeBuckets.size.coerceAtLeast(1)
              val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

              // Horizontal dashed gridlines (matching Y ticks: max, mid, 0)
              listOf(0f, 0.5f, 1f).forEach { fraction ->
                val y = plotTop + plotHeight * fraction
                drawLine(
                  color = gridColor,
                  start = Offset(0f, y),
                  end = Offset(size.width, y),
                  strokeWidth = if (fraction == 1f) 1.4.dp.toPx() else 1.dp.toPx(),
                  pathEffect = if (fraction == 1f) null else dashEffect,
                )
              }

              val xForIndex: (Int) -> Float = { idx ->
                val slotWidth = size.width / count
                slotWidth * idx + slotWidth / 2f
              }
              val yForValue: (Int) -> Float = { value ->
                val ratio = (value.toFloat() / yMax).coerceIn(0f, 1f) * revealProgress
                plotBottom - ratio * plotHeight
              }

              // Vertical crosshair highlight for selected bucket
              val sel = selectedIndex?.takeIf { it in activeBuckets.indices }
              if (sel != null) {
                val selX = xForIndex(sel)
                drawLine(
                  color = crosshairColor,
                  start = Offset(selX, plotTop),
                  end = Offset(selX, plotBottom),
                  strokeWidth = 1.2.dp.toPx(),
                  pathEffect = dashEffect,
                )
              }

              if (chartMode == TrendChartMode.AREA) {
                if (showCameraSeries) {
                  val camPoints =
                    activeBuckets.mapIndexed { i, b -> Offset(xForIndex(i), yForValue(b.cameraCount)) }
                  drawSmoothAreaSeries(
                    points = camPoints,
                    baselineY = plotBottom,
                    color = cameraColor,
                    surfaceBg = surfaceBg,
                    selectedIndex = sel,
                  )
                }
                if (showMicSeries) {
                  val micPoints =
                    activeBuckets.mapIndexed { i, b -> Offset(xForIndex(i), yForValue(b.micCount)) }
                  drawSmoothAreaSeries(
                    points = micPoints,
                    baselineY = plotBottom,
                    color = micColor,
                    surfaceBg = surfaceBg,
                    selectedIndex = sel,
                  )
                }
              } else {
                val slotWidth = size.width / count
                val activeSeriesCount =
                  (if (showCameraSeries) 1 else 0) + (if (showMicSeries) 1 else 0)
                val barGap = 4.dp.toPx()
                val maxBarW = if (activeSeriesCount == 1) 26.dp.toPx() else 18.dp.toPx()
                val barWidth =
                  if (activeSeriesCount == 0) 0f
                  else ((slotWidth * 0.62f - barGap) / activeSeriesCount).coerceAtMost(maxBarW)
                val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                activeBuckets.forEachIndexed { idx, bucket ->
                  val center = xForIndex(idx)
                  val isDimmed = sel != null && sel != idx
                  val alphaScale = if (isDimmed) 0.42f else 1f

                  val drawBarSeries: (Float, Int, Color) -> Unit = { x, value, color ->
                    drawRoundRect(
                      color = trackColor,
                      topLeft = Offset(x, plotTop),
                      size = Size(barWidth, plotHeight),
                      cornerRadius = corner,
                    )
                    if (value > 0) {
                      val topY = yForValue(value)
                      val h = (plotBottom - topY).coerceAtLeast(6.dp.toPx())
                      drawRoundRect(
                        brush =
                          Brush.verticalGradient(
                            colors =
                              listOf(
                                color.copy(alpha = alphaScale),
                                color.copy(alpha = alphaScale * 0.62f),
                              ),
                            startY = plotBottom - h,
                            endY = plotBottom,
                          ),
                        topLeft = Offset(x, plotBottom - h),
                        size = Size(barWidth, h),
                        cornerRadius = corner,
                      )
                    }
                  }

                  when {
                    showCameraSeries && showMicSeries -> {
                      drawBarSeries(center - barWidth - barGap / 2f, bucket.cameraCount, cameraColor)
                      drawBarSeries(center + barGap / 2f, bucket.micCount, micColor)
                    }
                    showCameraSeries -> {
                      drawBarSeries(center - barWidth / 2f, bucket.cameraCount, cameraColor)
                    }
                    showMicSeries -> {
                      drawBarSeries(center - barWidth / 2f, bucket.micCount, micColor)
                    }
                  }
                }
              }
            }
          }

          // Aligned X-axis labels
          Row(
            modifier = Modifier.fillMaxWidth().height(20.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            activeBuckets.forEachIndexed { idx, bucket ->
              val isSelected = selectedIndex == idx
              Text(
                text = bucket.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color =
                  if (isSelected) MaterialTheme.colorScheme.onSurface
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Interactive Series Legend Toggles + Camera/Mic Share Ratio
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SeriesToggleChip(
          label = "${strings.cameraLabel} (${stats.totalCamera})",
          color = cameraColor,
          selected = showCameraSeries,
          testTag = "analytics_toggle_camera",
          onClick = {
            if (!showCameraSeries || showMicSeries) {
              showCameraSeries = !showCameraSeries
            }
          },
          modifier = Modifier.weight(1f),
        )
        SeriesToggleChip(
          label = "${strings.micLabel} (${stats.totalMic})",
          color = micColor,
          selected = showMicSeries,
          testTag = "analytics_toggle_mic",
          onClick = {
            if (!showMicSeries || showCameraSeries) {
              showMicSeries = !showMicSeries
            }
          },
          modifier = Modifier.weight(1f),
        )
      }

      // Subtle Camera vs Mic share bar
      AnimatedVisibility(visible = stats.totalEvents > 0) {
        val camRatio = stats.totalCamera.toFloat() / stats.totalEvents.coerceAtLeast(1)
        val micRatio = stats.totalMic.toFloat() / stats.totalEvents.coerceAtLeast(1)
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(50))
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        ) {
          if (camRatio > 0f) {
            Box(
              modifier =
                Modifier.weight(camRatio.coerceAtLeast(0.02f))
                  .height(6.dp)
                  .background(cameraColor)
            )
          }
          if (micRatio > 0f) {
            Box(
              modifier =
                Modifier.weight(micRatio.coerceAtLeast(0.02f))
                  .height(6.dp)
                  .background(micColor)
            )
          }
        }
      }
    }
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmoothAreaSeries(
  points: List<Offset>,
  baselineY: Float,
  color: Color,
  surfaceBg: Color,
  selectedIndex: Int?,
) {
  if (points.isEmpty()) return

  val linePath = Path().apply {
    moveTo(points.first().x, points.first().y)
    for (i in 0 until points.lastIndex) {
      val curr = points[i]
      val next = points[i + 1]
      val controlX = (curr.x + next.x) / 2f
      cubicTo(controlX, curr.y, controlX, next.y, next.x, next.y)
    }
  }

  val areaPath = Path().apply {
    addPath(linePath)
    lineTo(points.last().x, baselineY)
    lineTo(points.first().x, baselineY)
    close()
  }

  drawPath(
    path = areaPath,
    brush =
      Brush.verticalGradient(
        colors = listOf(color.copy(alpha = 0.30f), color.copy(alpha = 0.02f)),
        startY = points.minOf { it.y },
        endY = baselineY,
      ),
  )

  drawPath(
    path = linePath,
    color = color,
    style =
      Stroke(
        width = 2.6.dp.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
      ),
  )

  points.forEachIndexed { idx, pt ->
    val isSelected = selectedIndex == idx
    val outerRadius = if (isSelected) 7.dp.toPx() else 4.dp.toPx()
    val innerRadius = if (isSelected) 3.4.dp.toPx() else 2.dp.toPx()
    if (isSelected) {
      drawCircle(color = color.copy(alpha = 0.28f), radius = 11.dp.toPx(), center = pt)
    }
    drawCircle(color = color, radius = outerRadius, center = pt)
    drawCircle(color = surfaceBg, radius = innerRadius, center = pt)
  }
}

private fun mapXToIndex(x: Float, width: Float, count: Int): Int? {
  if (count <= 0 || width <= 0f) return null
  val raw = (x / width * count).toInt()
  return raw.coerceIn(0, count - 1)
}

private fun niceAxisMax(rawMax: Int): Int {
  if (rawMax <= 2) return 2
  if (rawMax <= 4) return 4
  val roundedUp = ceil(rawMax / 2.0).roundToInt() * 2
  return roundedUp.coerceAtLeast(4)
}

@Composable
private fun ModeToggleButton(
  selected: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(10.dp))
        .background(
          if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
          else Color.Transparent
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 8.dp)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(18.dp),
    )
  }
}

@Composable
private fun TrendKpiPill(
  label: String,
  value: String,
  subValue: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f))
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
        .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = accent,
      maxLines = 1,
    )
    Text(
      text = subValue,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun TooltipMetricChip(color: Color, label: String, count: Int) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    modifier =
      Modifier.clip(RoundedCornerShape(50))
        .background(color.copy(alpha = 0.14f))
        .padding(horizontal = 8.dp, vertical = 4.dp),
  ) {
    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
    Text(
      text = "$label $count",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
    )
  }
}

@Composable
private fun SeriesToggleChip(
  label: String,
  color: Color,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(12.dp))
        .background(
          if (selected) color.copy(alpha = 0.14f)
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        )
        .border(
          width = 1.dp,
          color = if (selected) color.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline,
          shape = RoundedCornerShape(12.dp),
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 10.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier =
        Modifier.size(9.dp)
          .clip(CircleShape)
          .background(if (selected) color else MaterialTheme.colorScheme.outline)
    )
    Spacer(Modifier.width(7.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
      color =
        if (selected) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

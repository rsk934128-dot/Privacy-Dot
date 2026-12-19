package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class TrendGranularity {
  DAILY,
  WEEKLY,
}

data class DailyUsageBucket(
  val dayStartMillis: Long,
  val dayLabel: String,
  val cameraCount: Int,
  val micCount: Int,
) {
  val total: Int get() = cameraCount + micCount
}

data class TrendBucket(
  val periodStartMillis: Long,
  val periodEndMillis: Long,
  val label: String,
  val rangeLabel: String,
  val cameraCount: Int,
  val micCount: Int,
  val totalDurationMillis: Long,
) {
  val total: Int get() = cameraCount + micCount
}

data class TrendStats(
  val totalCamera: Int,
  val totalMic: Int,
  val totalDurationMillis: Long,
  val peakLabel: String,
  val peakCount: Int,
  val averagePerPeriod: Float,
) {
  val totalEvents: Int get() = totalCamera + totalMic
}

data class TopAppStat(
  val packageName: String,
  val appName: String,
  val cameraCount: Int,
  val micCount: Int,
  val totalDurationMillis: Long,
) {
  val totalCount: Int get() = cameraCount + micCount
}

data class HistoryAnalyticsSummary(
  val dailyBuckets: List<DailyUsageBucket>,
  val dailyTrendBuckets: List<TrendBucket>,
  val weeklyBuckets: List<TrendBucket>,
  val topApps: List<TopAppStat>,
  val totalCameraEvents: Int,
  val totalMicEvents: Int,
  val totalDurationMillis: Long,
)

object HistoryAnalytics {

  private const val ONE_DAY_MS = 24L * 60L * 60L * 1000L
  private const val ONE_WEEK_MS = 7L * ONE_DAY_MS

  fun compute(
    logs: List<AccessLogEntity>,
    nowMillis: Long = System.currentTimeMillis(),
    days: Int = 7,
    weeks: Int = 6,
    includeSelfTests: Boolean = true,
    locale: Locale = Locale.getDefault(),
  ): HistoryAnalyticsSummary {
    val relevant = if (includeSelfTests) logs else logs.filter { !it.isSelfTest }
    val dailyTrend =
      computeDailyBuckets(
        logs = relevant,
        nowMillis = nowMillis,
        days = days,
        includeSelfTests = true,
        locale = locale,
      )
    val weeklyTrend =
      computeWeeklyBuckets(
        logs = relevant,
        nowMillis = nowMillis,
        weeks = weeks,
        includeSelfTests = true,
        locale = locale,
      )
    val legacyDaily =
      dailyTrend.map {
        DailyUsageBucket(
          dayStartMillis = it.periodStartMillis,
          dayLabel = it.label,
          cameraCount = it.cameraCount,
          micCount = it.micCount,
        )
      }

    val groupedByApp =
      relevant.groupBy { log ->
        log.packageName.ifBlank { log.appName.ifBlank { "system" } }
      }

    val topApps =
      groupedByApp
        .map { (pkg, entries) ->
          val cam = entries.count { it.sensorType == "CAMERA" }
          val mic = entries.count { it.sensorType == "MICROPHONE" }
          val duration = entries.sumOf { it.durationMillis }
          val displayName =
            entries.firstOrNull { it.appName.isNotBlank() }?.appName ?: pkg
          TopAppStat(
            packageName = pkg,
            appName = displayName,
            cameraCount = cam,
            micCount = mic,
            totalDurationMillis = duration,
          )
        }
        .sortedWith(
          compareByDescending<TopAppStat> { it.totalCount }
            .thenByDescending { it.totalDurationMillis }
            .thenBy { it.appName.lowercase() }
        )
        .take(5)

    return HistoryAnalyticsSummary(
      dailyBuckets = legacyDaily,
      dailyTrendBuckets = dailyTrend,
      weeklyBuckets = weeklyTrend,
      topApps = topApps,
      totalCameraEvents = relevant.count { it.sensorType == "CAMERA" },
      totalMicEvents = relevant.count { it.sensorType == "MICROPHONE" },
      totalDurationMillis = relevant.sumOf { it.durationMillis },
    )
  }

  fun computeDailyBuckets(
    logs: List<AccessLogEntity>,
    nowMillis: Long = System.currentTimeMillis(),
    days: Int = 7,
    includeSelfTests: Boolean = true,
    locale: Locale = Locale.getDefault(),
  ): List<TrendBucket> {
    val relevant = if (includeSelfTests) logs else logs.filter { !it.isSelfTest }
    val dayCount = days.coerceAtLeast(1)
    val startOfToday = startOfDayMillis(nowMillis)
    val labelFormat = SimpleDateFormat("EEE", locale)
    val dateFormat = SimpleDateFormat("MMM d", locale)

    return (dayCount - 1 downTo 0).map { offset ->
      val start = startOfToday - offset * ONE_DAY_MS
      val end = start + ONE_DAY_MS
      var cam = 0
      var mic = 0
      var duration = 0L
      for (log in relevant) {
        if (log.startedAtMillis in start until end) {
          when (log.sensorType) {
            "CAMERA" -> cam++
            "MICROPHONE" -> mic++
          }
          duration += log.durationMillis
        }
      }
      val dateObj = Date(start)
      TrendBucket(
        periodStartMillis = start,
        periodEndMillis = end,
        label = labelFormat.format(dateObj),
        rangeLabel = dateFormat.format(dateObj),
        cameraCount = cam,
        micCount = mic,
        totalDurationMillis = duration,
      )
    }
  }

  fun computeWeeklyBuckets(
    logs: List<AccessLogEntity>,
    nowMillis: Long = System.currentTimeMillis(),
    weeks: Int = 6,
    includeSelfTests: Boolean = true,
    locale: Locale = Locale.getDefault(),
  ): List<TrendBucket> {
    val relevant = if (includeSelfTests) logs else logs.filter { !it.isSelfTest }
    val weekCount = weeks.coerceAtLeast(1)
    val endOfCurrentWindow = startOfDayMillis(nowMillis) + ONE_DAY_MS
    val shortDateFormat = SimpleDateFormat("d MMM", locale)
    val compactFormat = SimpleDateFormat("M/d", locale)

    return (weekCount - 1 downTo 0).map { offset ->
      val end = endOfCurrentWindow - offset * ONE_WEEK_MS
      val start = end - ONE_WEEK_MS
      val inclusiveEnd = end - 1L
      var cam = 0
      var mic = 0
      var duration = 0L
      for (log in relevant) {
        if (log.startedAtMillis in start until end) {
          when (log.sensorType) {
            "CAMERA" -> cam++
            "MICROPHONE" -> mic++
          }
          duration += log.durationMillis
        }
      }
      TrendBucket(
        periodStartMillis = start,
        periodEndMillis = end,
        label = compactFormat.format(Date(start)),
        rangeLabel =
          "${shortDateFormat.format(Date(start))} – ${shortDateFormat.format(Date(inclusiveEnd))}",
        cameraCount = cam,
        micCount = mic,
        totalDurationMillis = duration,
      )
    }
  }

  fun computeTrendStats(
    buckets: List<TrendBucket>,
    showCamera: Boolean = true,
    showMic: Boolean = true,
  ): TrendStats {
    if (buckets.isEmpty()) {
      return TrendStats(0, 0, 0L, "-", 0, 0f)
    }
    var totalCam = 0
    var totalMic = 0
    var totalDuration = 0L
    var peakLabel = "-"
    var peakCount = 0

    for (bucket in buckets) {
      val cam = if (showCamera) bucket.cameraCount else 0
      val mic = if (showMic) bucket.micCount else 0
      totalCam += cam
      totalMic += mic
      totalDuration += bucket.totalDurationMillis
      val combined = cam + mic
      if (combined > peakCount) {
        peakCount = combined
        peakLabel = bucket.rangeLabel
      }
    }

    val total = totalCam + totalMic
    return TrendStats(
      totalCamera = totalCam,
      totalMic = totalMic,
      totalDurationMillis = totalDuration,
      peakLabel = peakLabel,
      peakCount = peakCount,
      averagePerPeriod = total.toFloat() / buckets.size,
    )
  }

  private fun startOfDayMillis(timestamp: Long): Long {
    return Calendar.getInstance()
      .apply {
        timeInMillis = timestamp
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      .timeInMillis
  }
}

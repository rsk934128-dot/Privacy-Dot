package com.example

import com.example.data.AccessLogEntity
import com.example.data.AppFilterMode
import com.example.data.HistoryAnalytics
import com.example.data.IndicatorSettings
import com.example.data.LogRetentionPeriod
import com.example.data.SensorType
import com.example.data.computeNextMidnightMillis
import com.example.data.cutoffMillis
import com.example.data.formatRemainingPause
import com.example.data.hapticPatternFor
import com.example.data.isEffectivelyActive
import com.example.data.isPaused
import com.example.data.isSuspiciousAccess
import com.example.data.shouldShowForPackage
import com.example.service.IndicatorOverlayView
import com.example.shizuku.ShizukuSensorProbe
import java.util.Calendar
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivacyDotLogicTest {

  @Test
  fun filter_excludeSelected_blocksOnlyListedPackages() {
    val settings =
      IndicatorSettings(
        appFilterMode = AppFilterMode.EXCLUDE_SELECTED,
        filteredPackages = setOf("com.whatsapp", "org.telegram.messenger"),
      )

    assertFalse(settings.shouldShowForPackage("com.whatsapp"))
    assertFalse(settings.shouldShowForPackage("org.telegram.messenger"))
    assertTrue(settings.shouldShowForPackage("com.google.android.apps.cam"))
    assertTrue(settings.shouldShowForPackage(""))
  }

  @Test
  fun filter_onlySelected_allowsOnlyListedPackages() {
    val settings =
      IndicatorSettings(
        appFilterMode = AppFilterMode.ONLY_SELECTED,
        filteredPackages = setOf("com.whatsapp"),
      )

    assertTrue(settings.shouldShowForPackage("com.whatsapp"))
    assertFalse(settings.shouldShowForPackage("com.instagram.android"))
    assertFalse(settings.shouldShowForPackage(""))
  }

  @Test
  fun filter_onlySelected_emptySetAllowsBlankPackage() {
    val settings =
      IndicatorSettings(
        appFilterMode = AppFilterMode.ONLY_SELECTED,
        filteredPackages = emptySet(),
      )

    assertTrue(settings.shouldShowForPackage(""))
    assertFalse(settings.shouldShowForPackage("com.whatsapp"))
  }

  @Test
  fun analytics_bucketsSevenDaysAndExcludesSelfTests() {
    val cal =
      Calendar.getInstance().apply {
        set(2026, Calendar.MAY, 15, 12, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val todayNoon = cal.timeInMillis
    val oneDayMs = 24L * 60L * 60L * 1000L

    val logs =
      listOf(
        AccessLogEntity(
          sensorType = "CAMERA",
          packageName = "com.alpha.cam",
          appName = "Alpha Camera",
          startedAtMillis = todayNoon,
          durationMillis = 12_000L,
        ),
        AccessLogEntity(
          sensorType = "MICROPHONE",
          packageName = "com.alpha.cam",
          appName = "Alpha Camera",
          startedAtMillis = todayNoon - oneDayMs,
          durationMillis = 8_000L,
        ),
        AccessLogEntity(
          sensorType = "MICROPHONE",
          packageName = "com.beta.voice",
          appName = "Beta Voice",
          startedAtMillis = todayNoon - 2 * oneDayMs,
          durationMillis = 25_000L,
        ),
        // Self-test should be excluded when includeSelfTests = false
        AccessLogEntity(
          sensorType = "CAMERA",
          packageName = "com.example",
          appName = "Self Test",
          startedAtMillis = todayNoon,
          durationMillis = 5_000L,
          isSelfTest = true,
        ),
        // Older than 7 days: still counts in top apps, not in 7-day buckets
        AccessLogEntity(
          sensorType = "CAMERA",
          packageName = "com.gamma.old",
          appName = "Gamma Old",
          startedAtMillis = todayNoon - 10 * oneDayMs,
          durationMillis = 4_000L,
        ),
      )

    val summary =
      HistoryAnalytics.compute(
        logs = logs,
        nowMillis = todayNoon,
        days = 7,
        includeSelfTests = false,
        locale = Locale.US,
      )

    assertEquals(7, summary.dailyBuckets.size)
    assertEquals(2, summary.totalCameraEvents)
    assertEquals(2, summary.totalMicEvents)
    assertEquals(49_000L, summary.totalDurationMillis)

    // Today bucket has 1 camera, 0 mic (self-test excluded)
    val todayBucket = summary.dailyBuckets.last()
    assertEquals(1, todayBucket.cameraCount)
    assertEquals(0, todayBucket.micCount)

    // Yesterday bucket has 0 camera, 1 mic
    val yesterdayBucket = summary.dailyBuckets[summary.dailyBuckets.size - 2]
    assertEquals(0, yesterdayBucket.cameraCount)
    assertEquals(1, yesterdayBucket.micCount)

    // Top app ordering: Alpha Camera (2 events) > Beta Voice (1 event, 25s) > Gamma Old (1 event, 4s)
    assertEquals(3, summary.topApps.size)
    assertEquals("com.alpha.cam", summary.topApps[0].packageName)
    assertEquals(2, summary.topApps[0].totalCount)
    assertEquals(20_000L, summary.topApps[0].totalDurationMillis)
    assertEquals("com.beta.voice", summary.topApps[1].packageName)
    assertEquals("com.gamma.old", summary.topApps[2].packageName)
  }

  @Test
  fun analytics_capsTopAppsAtFiveAndHandlesBlankPackage() {
    val now = 1_700_000_000_000L
    val logs =
      (1..7).map { idx ->
        AccessLogEntity(
          sensorType = "MICROPHONE",
          packageName = if (idx == 7) "" else "com.app.num$idx",
          appName = if (idx == 7) "" else "App $idx",
          startedAtMillis = now,
          durationMillis = idx * 1_000L,
        )
      }

    val summary = HistoryAnalytics.compute(logs = logs, nowMillis = now, locale = Locale.US)

    assertEquals(5, summary.topApps.size)
    assertEquals("system", summary.topApps.first().packageName)
    assertEquals(7_000L, summary.topApps.first().totalDurationMillis)
  }

  @Test
  fun sensorParser_detectsActiveCameraAndMicPackages() {
    val raw =
      """
      ===CAM===
      Active Camera Clients:
      [
      Client package: com.google.android.GoogleCamera (PID 4120, score 0)
      ]
      Allowed user IDs: 0
      ===AUD===
      mMode=MODE_NORMAL
      05-15 12:00:01:100 rec update riid:42 uid:10234 session:99 src:MIC pack:org.telegram.messenger event:1
      """.trimIndent()

    val snap = ShizukuSensorProbe.parseCombinedOutput(raw, timestampMillis = 12345L)

    assertTrue(snap.success)
    assertTrue(snap.cameraActive)
    assertEquals("com.google.android.GoogleCamera", snap.cameraClientPackage)
    assertTrue(snap.micActive)
    assertEquals("org.telegram.messenger", snap.micClientPackage)
    assertEquals("MODE_NORMAL", snap.audioModeLabel)
    assertEquals(12345L, snap.timestampMillis)
    assertTrue(snap.summary.contains("Camera: ACTIVE"))
    assertTrue(snap.summary.contains("Mic: ACTIVE"))
  }

  @Test
  fun sensorParser_reportsIdleCameraAndIgnoresReleasedMic() {
    val raw =
      """
      ===CAM===
      Active Camera Clients:
      []
      Allowed user IDs: 0
      ===AUD===
      mMode=MODE_NORMAL
      05-15 12:00:02:100 rec update riid:42 uid:10234 session:99 src:MIC pack:org.telegram.messenger release event:0
      """.trimIndent()

    val snap = ShizukuSensorProbe.parseCombinedOutput(raw)

    assertTrue(snap.success)
    assertFalse(snap.cameraActive)
    assertEquals("", snap.cameraClientPackage)
    assertFalse(snap.micActive)
    assertEquals("", snap.micClientPackage)
    assertTrue(snap.summary.contains("Camera: IDLE"))
    assertTrue(snap.summary.contains("Mic: IDLE"))
  }

  @Test
  fun sensorParser_detectsCameraDeviceClientAndVoipCallMode() {
    val raw =
      """
      ===CAM===
      CameraDeviceClient[0] opened by com.whatsapp
      ===AUD===
      mMode=MODE_IN_COMMUNICATION
      """.trimIndent()

    val snap = ShizukuSensorProbe.parseCombinedOutput(raw)

    assertTrue(snap.success)
    assertTrue(snap.cameraActive)
    assertEquals("com.whatsapp", snap.cameraClientPackage)
    assertTrue(snap.micActive)
    assertEquals("MODE_IN_COMMUNICATION", snap.audioModeLabel)
  }

  @Test
  fun analytics_computesWeeklyBucketsAndPeakStats() {
    val cal =
      Calendar.getInstance().apply {
        set(2026, Calendar.MAY, 15, 12, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val todayNoon = cal.timeInMillis
    val oneDayMs = 24L * 60L * 60L * 1000L

    val logs =
      listOf(
        // Current week (last 7 days): 2 camera, 1 mic
        AccessLogEntity(
          sensorType = "CAMERA",
          packageName = "com.a",
          appName = "App A",
          startedAtMillis = todayNoon,
          durationMillis = 5_000L,
        ),
        AccessLogEntity(
          sensorType = "CAMERA",
          packageName = "com.a",
          appName = "App A",
          startedAtMillis = todayNoon - 2 * oneDayMs,
          durationMillis = 7_000L,
        ),
        AccessLogEntity(
          sensorType = "MICROPHONE",
          packageName = "com.b",
          appName = "App B",
          startedAtMillis = todayNoon - 3 * oneDayMs,
          durationMillis = 9_000L,
        ),
        // Previous week (8–14 days ago): 1 mic
        AccessLogEntity(
          sensorType = "MICROPHONE",
          packageName = "com.b",
          appName = "App B",
          startedAtMillis = todayNoon - 10 * oneDayMs,
          durationMillis = 4_000L,
        ),
        // Self-test should be ignored when includeSelfTests = false
        AccessLogEntity(
          sensorType = "CAMERA",
          packageName = "com.example",
          appName = "Self Test",
          startedAtMillis = todayNoon - 10 * oneDayMs,
          durationMillis = 1_000L,
          isSelfTest = true,
        ),
      )

    val weekly =
      HistoryAnalytics.computeWeeklyBuckets(
        logs = logs,
        nowMillis = todayNoon,
        weeks = 6,
        includeSelfTests = false,
        locale = Locale.US,
      )

    assertEquals(6, weekly.size)
    assertEquals(2, weekly.last().cameraCount)
    assertEquals(1, weekly.last().micCount)
    assertEquals(21_000L, weekly.last().totalDurationMillis)
    assertEquals(0, weekly[4].cameraCount)
    assertEquals(1, weekly[4].micCount)
    assertEquals(4_000L, weekly[4].totalDurationMillis)

    val statsAll = HistoryAnalytics.computeTrendStats(weekly, showCamera = true, showMic = true)
    assertEquals(2, statsAll.totalCamera)
    assertEquals(2, statsAll.totalMic)
    assertEquals(4, statsAll.totalEvents)
    assertEquals(3, statsAll.peakCount)
    assertEquals(weekly.last().rangeLabel, statsAll.peakLabel)

    val statsMicOnly = HistoryAnalytics.computeTrendStats(weekly, showCamera = false, showMic = true)
    assertEquals(0, statsMicOnly.totalCamera)
    assertEquals(2, statsMicOnly.totalMic)
    assertEquals(2, statsMicOnly.totalEvents)
    assertEquals(1, statsMicOnly.peakCount)
  }

  @Test
  fun analytics_trendStats_handlesEmptyList() {
    val stats = HistoryAnalytics.computeTrendStats(emptyList())
    assertEquals(0, stats.totalEvents)
    assertEquals(0, stats.peakCount)
    assertEquals("-", stats.peakLabel)
    assertEquals(0f, stats.averagePerPeriod, 0.001f)
  }

  @Test
  fun pauseTimer_detectsPausedAndEffectivelyActiveStates() {
    val now = 1_700_000_000_000L
    val active = IndicatorSettings(masterEnabled = true, pausedUntilMillis = 0L)
    assertFalse(active.isPaused(now))
    assertTrue(active.isEffectivelyActive(now))

    val paused = IndicatorSettings(masterEnabled = true, pausedUntilMillis = now + 60_000L)
    assertTrue(paused.isPaused(now))
    assertFalse(paused.isEffectivelyActive(now))

    val expired = IndicatorSettings(masterEnabled = true, pausedUntilMillis = now - 1L)
    assertFalse(expired.isPaused(now))
    assertTrue(expired.isEffectivelyActive(now))

    val disabled = IndicatorSettings(masterEnabled = false, pausedUntilMillis = now + 60_000L)
    assertTrue(disabled.isPaused(now))
    assertFalse(disabled.isEffectivelyActive(now))
  }

  @Test
  fun pauseTimer_computesNextMidnightAndFormatsRemaining() {
    val cal =
      Calendar.getInstance().apply {
        set(2026, Calendar.MAY, 15, 22, 30, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val nextMidnight = computeNextMidnightMillis(cal.timeInMillis)
    val expectedCal =
      Calendar.getInstance().apply {
        timeInMillis = nextMidnight
      }
    assertEquals(2026, expectedCal.get(Calendar.YEAR))
    assertEquals(Calendar.MAY, expectedCal.get(Calendar.MONTH))
    assertEquals(16, expectedCal.get(Calendar.DAY_OF_MONTH))
    assertEquals(0, expectedCal.get(Calendar.HOUR_OF_DAY))
    assertEquals(0, expectedCal.get(Calendar.MINUTE))

    assertEquals("0m", formatRemainingPause(0L))
    assertEquals("15m", formatRemainingPause(15L * 60_000L))
    assertEquals("1h", formatRemainingPause(60L * 60_000L))
    assertEquals("1h 30m", formatRemainingPause(90L * 60_000L))
  }

  @Test
  fun overlayScaling_compactsAndDimsInFullscreen() {
    val normalSize = IndicatorOverlayView.computeEffectiveDotSize(14f, compact = false)
    val compactSize = IndicatorOverlayView.computeEffectiveDotSize(14f, compact = true)
    assertEquals(14f, normalSize, 0.01f)
    assertTrue(compactSize < normalSize)
    assertTrue(compactSize >= 6f)

    val normalOpacity = IndicatorOverlayView.computeEffectiveOpacity(0.96f, compact = false)
    val dimmedOpacity = IndicatorOverlayView.computeEffectiveOpacity(0.96f, compact = true)
    assertEquals(0.96f, normalOpacity, 0.01f)
    assertTrue(dimmedOpacity < normalOpacity)
    assertTrue(dimmedOpacity >= 0.28f)
  }

  @Test
  fun suspiciousAccess_flagsScreenOffAndWatchlistApps() {
    val settings =
      IndicatorSettings(
        screenOffAlertEnabled = true,
        watchlistPackages = setOf("com.suspicious.app"),
      )

    assertTrue(settings.isSuspiciousAccess("com.normal.app", isScreenOff = true))
    assertTrue(settings.isSuspiciousAccess("com.suspicious.app", isScreenOff = false))
    assertFalse(settings.isSuspiciousAccess("com.normal.app", isScreenOff = false))
    assertFalse(settings.isSuspiciousAccess("", isScreenOff = false))

    val screenOffDisabled = settings.copy(screenOffAlertEnabled = false)
    assertFalse(screenOffDisabled.isSuspiciousAccess("com.normal.app", isScreenOff = true))
    assertTrue(screenOffDisabled.isSuspiciousAccess("com.suspicious.app", isScreenOff = true))
  }

  @Test
  fun hapticPatterns_distinguishCameraMicAndSuspicious() {
    val cam = hapticPatternFor(SensorType.CAMERA, suspicious = false)
    val mic = hapticPatternFor(SensorType.MICROPHONE, suspicious = false)
    val suspiciousCam = hapticPatternFor(SensorType.CAMERA, suspicious = true)
    val suspiciousMic = hapticPatternFor(SensorType.MICROPHONE, suspicious = true)

    assertEquals(2, cam.size)
    assertEquals(4, mic.size)
    assertEquals(6, suspiciousCam.size)
    assertNotEquals(cam.toList(), mic.toList())
    assertEquals(suspiciousCam.toList(), suspiciousMic.toList())
  }

  @Test
  fun logRetention_computesExpectedCutoffMillis() {
    val now = 1_800_000_000_000L
    val dayMs = 24L * 60L * 60L * 1000L

    assertNull(LogRetentionPeriod.KEEP_ALL.cutoffMillis(now))
    assertEquals(now - 7L * dayMs, LogRetentionPeriod.DAYS_7.cutoffMillis(now))
    assertEquals(now - 30L * dayMs, LogRetentionPeriod.DAYS_30.cutoffMillis(now))
    assertEquals(now - 90L * dayMs, LogRetentionPeriod.DAYS_90.cutoffMillis(now))
  }
}

package com.example.data

import android.content.Context
import android.os.Build
import java.util.Calendar

/**
 * Mirrors critical flags and today's lightweight counters into Device Protected Storage so Direct
 * Boot receivers, Quick Settings tiles, and Home Screen widgets can read instant state cleanly.
 */
object BootStateMirror {
  private const val PREFS_NAME = "privacy_dot_direct_boot"
  private const val KEY_MASTER_ENABLED = "master_enabled"
  private const val KEY_AUTO_APPLY_SHIZUKU = "auto_apply_shizuku"
  private const val KEY_LAST_SHIZUKU_REAPPLY_MS = "last_shizuku_reapply_ms"
  private const val KEY_PAUSED_UNTIL_MS = "paused_until_ms"
  private const val KEY_COUNTS_DAY_START_MS = "counts_day_start_ms"
  private const val KEY_TODAY_CAMERA_COUNT = "today_camera_count"
  private const val KEY_TODAY_MIC_COUNT = "today_mic_count"

  private fun prefs(context: Context) =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      context.createDeviceProtectedStorageContext()
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    } else {
      context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

  private fun startOfTodayMillis(): Long =
    Calendar.getInstance()
      .apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      .timeInMillis

  fun isMasterEnabled(context: Context): Boolean =
    prefs(context).getBoolean(KEY_MASTER_ENABLED, true)

  fun setMasterEnabled(context: Context, enabled: Boolean) {
    prefs(context).edit().putBoolean(KEY_MASTER_ENABLED, enabled).apply()
  }

  fun getPausedUntilMillis(context: Context): Long =
    prefs(context).getLong(KEY_PAUSED_UNTIL_MS, 0L)

  fun setPausedUntilMillis(context: Context, millis: Long) {
    prefs(context).edit().putLong(KEY_PAUSED_UNTIL_MS, millis.coerceAtLeast(0L)).apply()
  }

  fun recordTodaySensorEvent(context: Context, isCamera: Boolean) {
    val sp = prefs(context)
    val todayStart = startOfTodayMillis()
    val storedStart = sp.getLong(KEY_COUNTS_DAY_START_MS, 0L)
    val camCount = if (storedStart == todayStart) sp.getInt(KEY_TODAY_CAMERA_COUNT, 0) else 0
    val micCount = if (storedStart == todayStart) sp.getInt(KEY_TODAY_MIC_COUNT, 0) else 0
    sp.edit()
      .putLong(KEY_COUNTS_DAY_START_MS, todayStart)
      .putInt(KEY_TODAY_CAMERA_COUNT, if (isCamera) camCount + 1 else camCount)
      .putInt(KEY_TODAY_MIC_COUNT, if (!isCamera) micCount + 1 else micCount)
      .apply()
  }

  fun getTodaySensorCounts(context: Context): Pair<Int, Int> {
    val sp = prefs(context)
    val todayStart = startOfTodayMillis()
    if (sp.getLong(KEY_COUNTS_DAY_START_MS, 0L) != todayStart) {
      return 0 to 0
    }
    return sp.getInt(KEY_TODAY_CAMERA_COUNT, 0) to sp.getInt(KEY_TODAY_MIC_COUNT, 0)
  }

  fun isAutoApplyShizukuEnabled(context: Context): Boolean =
    prefs(context).getBoolean(KEY_AUTO_APPLY_SHIZUKU, true)

  fun setAutoApplyShizukuEnabled(context: Context, enabled: Boolean) {
    prefs(context).edit().putBoolean(KEY_AUTO_APPLY_SHIZUKU, enabled).apply()
  }

  fun getLastShizukuReapplyMillis(context: Context): Long =
    prefs(context).getLong(KEY_LAST_SHIZUKU_REAPPLY_MS, 0L)

  fun setLastShizukuReapplyMillis(context: Context, millis: Long) {
    prefs(context).edit().putLong(KEY_LAST_SHIZUKU_REAPPLY_MS, millis).apply()
  }
}

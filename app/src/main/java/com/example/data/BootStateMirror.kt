package com.example.data

import android.content.Context
import android.os.Build

/**
 * Mirrors critical boolean flags into Device Protected Storage so Direct Boot receivers
 * (`LOCKED_BOOT_COMPLETED`) can safely read settings before the user unlocks the phone.
 */
object BootStateMirror {
  private const val PREFS_NAME = "privacy_dot_direct_boot"
  private const val KEY_MASTER_ENABLED = "master_enabled"
  private const val KEY_AUTO_APPLY_SHIZUKU = "auto_apply_shizuku"
  private const val KEY_LAST_SHIZUKU_REAPPLY_MS = "last_shizuku_reapply_ms"

  private fun prefs(context: Context) =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      context.createDeviceProtectedStorageContext()
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    } else {
      context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

  fun isMasterEnabled(context: Context): Boolean =
    prefs(context).getBoolean(KEY_MASTER_ENABLED, true)

  fun setMasterEnabled(context: Context, enabled: Boolean) {
    prefs(context).edit().putBoolean(KEY_MASTER_ENABLED, enabled).apply()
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

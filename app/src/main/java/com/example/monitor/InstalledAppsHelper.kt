package com.example.monitor

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class InstalledAppItem(
  val packageName: String,
  val label: String,
  val iconBitmap: Bitmap?,
)

object InstalledAppsHelper {

  suspend fun loadLaunchableApps(context: Context): List<InstalledAppItem> =
    withContext(Dispatchers.IO) {
      val pm = context.packageManager
      val selfPkg = context.packageName
      val mainIntent =
        Intent(Intent.ACTION_MAIN, null).apply {
          addCategory(Intent.CATEGORY_LAUNCHER)
        }

      val resolved =
        try {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
              mainIntent,
              PackageManager.ResolveInfoFlags.of(0L),
            )
          } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
          }
        } catch (_: Throwable) {
          emptyList()
        }

      val seen = mutableSetOf<String>()
      val items = mutableListOf<InstalledAppItem>()

      for (info in resolved) {
        val pkg = info.activityInfo?.packageName ?: continue
        if (pkg == selfPkg || !seen.add(pkg)) continue
        val label =
          try {
            info.loadLabel(pm).toString().ifBlank { pkg }
          } catch (_: Throwable) {
            pkg
          }
        val iconBitmap =
          try {
            info.loadIcon(pm).toBitmap(width = 96, height = 96)
          } catch (_: Throwable) {
            null
          }
        items.add(
          InstalledAppItem(
            packageName = pkg,
            label = label,
            iconBitmap = iconBitmap,
          )
        )
      }

      items.sortBy { it.label.lowercase() }
      items
    }
}

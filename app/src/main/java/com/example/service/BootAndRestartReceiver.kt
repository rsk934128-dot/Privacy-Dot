package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.UserManager
import com.example.data.BootStateMirror
import com.example.data.SettingsRepository
import com.example.monitor.PrivacyMonitorManager
import com.example.shizuku.ShizukuManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootAndRestartReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent?) {
    val action = intent?.action ?: return
    val supported =
      action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
        action == Intent.ACTION_BOOT_COMPLETED ||
        action == Intent.ACTION_USER_UNLOCKED ||
        action == Intent.ACTION_MY_PACKAGE_REPLACED ||
        action == Intent.ACTION_REBOOT ||
        action == "android.intent.action.QUICKBOOT_POWERON" ||
        action == "com.htc.intent.action.QUICKBOOT_POWERON" ||
        action == ACTION_RESTART_KEEPALIVE
    if (!supported) return

    val ctx = context.applicationContext
    val userUnlocked =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        val um = ctx.getSystemService(Context.USER_SERVICE) as? UserManager
        um?.isUserUnlocked ?: true
      } else {
        true
      }

    // Before first unlock (Direct Boot), only touch Device Protected Storage mirror
    if (!userUnlocked || action == Intent.ACTION_LOCKED_BOOT_COMPLETED) {
      if (BootStateMirror.isMasterEnabled(ctx)) {
        PrivacyWatchdogJobService.schedule(ctx)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
          PrivacyWatchdogJobService.scheduleImmediateCheck(ctx)
        } else {
          PrivacyKeepAliveService.start(ctx)
        }
      }
      return
    }

    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val enabled =
          try {
            val settings = SettingsRepository(ctx).settingsFlow.first()
            BootStateMirror.setMasterEnabled(ctx, settings.masterEnabled)
            BootStateMirror.setAutoApplyShizukuEnabled(ctx, settings.autoApplyShizukuOnBoot)
            settings.masterEnabled
          } catch (_: Throwable) {
            BootStateMirror.isMasterEnabled(ctx)
          }

        if (enabled) {
          PrivacyWatchdogJobService.schedule(ctx)
          PrivacyMonitorManager.ensureStarted(ctx)
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            // Android 15/16 blocks direct specialUse FGS launch from boot receivers
            PrivacyWatchdogJobService.scheduleImmediateCheck(ctx)
          } else {
            PrivacyKeepAliveService.start(ctx)
          }
          ShizukuManager.init(ctx)
          ShizukuManager.refreshStatus(ctx)
        } else {
          PrivacyWatchdogJobService.cancel(ctx)
        }
      } catch (_: Throwable) {
      } finally {
        pendingResult.finish()
      }
    }
  }

  companion object {
    const val ACTION_RESTART_KEEPALIVE = "com.example.action.RESTART_KEEPALIVE"
  }
}

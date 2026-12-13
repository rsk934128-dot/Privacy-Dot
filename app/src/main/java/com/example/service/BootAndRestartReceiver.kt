package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootAndRestartReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent?) {
    val action = intent?.action ?: return
    if (
      action == Intent.ACTION_BOOT_COMPLETED ||
        action == Intent.ACTION_MY_PACKAGE_REPLACED ||
        action == "android.intent.action.QUICKBOOT_POWERON" ||
        action == ACTION_RESTART_KEEPALIVE
    ) {
      val pendingResult = goAsync()
      CoroutineScope(Dispatchers.IO).launch {
        try {
          val settings = SettingsRepository(context.applicationContext).settingsFlow.first()
          if (settings.masterEnabled) {
            PrivacyKeepAliveService.start(context.applicationContext)
          }
        } catch (_: Throwable) {
        } finally {
          pendingResult.finish()
        }
      }
    }
  }

  companion object {
    const val ACTION_RESTART_KEEPALIVE = "com.example.action.RESTART_KEEPALIVE"
  }
}

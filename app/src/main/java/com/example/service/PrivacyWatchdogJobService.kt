package com.example.service

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.os.Build
import com.example.data.BootStateMirror
import com.example.monitor.PrivacyMonitorManager
import com.example.shizuku.ShizukuManager

class PrivacyWatchdogJobService : JobService() {

  override fun onStartJob(params: JobParameters?): Boolean {
    val ctx = applicationContext
    try {
      if (BootStateMirror.isMasterEnabled(ctx)) {
        PrivacyMonitorManager.ensureStarted(ctx)
        if (!PrivacyMonitorManager.state.value.isKeepAliveRunning) {
          PrivacyKeepAliveService.start(ctx)
        }
        ShizukuManager.init(ctx)
        ShizukuManager.refreshStatus(ctx)
      }
    } catch (_: Throwable) {}
    return false
  }

  override fun onStopJob(params: JobParameters?): Boolean = false

  companion object {
    private const val WATCHDOG_JOB_ID = 7301
    private const val PERIODIC_INTERVAL_MS = 15L * 60L * 1000L

    fun schedule(context: Context) {
      val ctx = context.applicationContext
      val scheduler = ctx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
      try {
        val component = ComponentName(ctx, PrivacyWatchdogJobService::class.java)
        val builder =
          JobInfo.Builder(WATCHDOG_JOB_ID, component)
            .setPersisted(true)
            .setRequiresCharging(false)
            .setRequiresDeviceIdle(false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
          builder.setPeriodic(PERIODIC_INTERVAL_MS, 5L * 60L * 1000L)
        } else {
          builder.setPeriodic(PERIODIC_INTERVAL_MS)
        }

        scheduler.schedule(builder.build())
      } catch (_: Throwable) {}
    }

    fun cancel(context: Context) {
      val ctx = context.applicationContext
      val scheduler = ctx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
      try {
        scheduler.cancel(WATCHDOG_JOB_ID)
      } catch (_: Throwable) {}
    }

    fun isScheduled(context: Context): Boolean {
      val ctx = context.applicationContext
      val scheduler = ctx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return false
      return try {
        scheduler.allPendingJobs.any { it.id == WATCHDOG_JOB_ID }
      } catch (_: Throwable) {
        false
      }
    }
  }
}

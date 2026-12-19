package com.example.shizuku

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import com.example.data.BootStateMirror
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

data class ShizukuUiState(
  val isInstalled: Boolean = false,
  val isRunning: Boolean = false,
  val isPermissionGranted: Boolean = false,
  val isPreV11: Boolean = false,
  val uid: Int = -1,
  val isExecuting: Boolean = false,
  val lastCommand: String = "",
  val lastOutput: String = "",
  val lastExitCode: Int? = null,
  val lastAutoApplyMillis: Long = 0L,
)

object ShizukuManager {

  const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
  private const val SHIZUKU_GITHUB_URL = "https://github.com/RikkaApps/Shizuku/releases/latest"
  private const val REQUEST_CODE_PERMISSION = 4091

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private val _state = MutableStateFlow(ShizukuUiState())
  val state: StateFlow<ShizukuUiState> = _state.asStateFlow()

  @Volatile private var listenersRegistered = false
  @Volatile private var appContext: Context? = null

  private val binderReceivedListener =
    Shizuku.OnBinderReceivedListener {
      appContext?.let { refreshStatus(it) }
    }

  private val binderDeadListener =
    Shizuku.OnBinderDeadListener {
      _state.update {
        it.copy(isRunning = false, isPermissionGranted = false, uid = -1)
      }
    }

  private val permissionResultListener =
    Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
      if (requestCode == REQUEST_CODE_PERMISSION) {
        val granted = grantResult == PackageManager.PERMISSION_GRANTED
        _state.update {
          it.copy(isPermissionGranted = granted)
        }
        appContext?.let { refreshStatus(it) }
      }
    }

  @Synchronized
  fun init(context: Context) {
    val ctx = context.applicationContext
    appContext = ctx
    if (!listenersRegistered) {
      try {
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permissionResultListener)
        listenersRegistered = true
      } catch (_: Throwable) {
        listenersRegistered = false
      }
    }
    refreshStatus(ctx)
  }

  fun refreshStatus(context: Context) {
    val installed = isShizukuInstalled(context)
    var running = false
    var preV11 = false
    var granted = false
    var uid = -1

    try {
      running = Shizuku.pingBinder()
      if (running) {
        preV11 = Shizuku.isPreV11()
        if (!preV11) {
          granted = Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }
        uid =
          try {
            Shizuku.getUid()
          } catch (_: Throwable) {
            -1
          }
      }
    } catch (_: Throwable) {
      running = false
      granted = false
      uid = -1
    }

    val lastReapply = BootStateMirror.getLastShizukuReapplyMillis(context)
    _state.update {
      it.copy(
        isInstalled = installed,
        isRunning = running,
        isPermissionGranted = granted,
        isPreV11 = preV11,
        uid = uid,
        lastAutoApplyMillis = lastReapply,
      )
    }

    if (running && granted && BootStateMirror.isAutoApplyShizukuEnabled(context)) {
      maybeAutoApplySurvivalRules(context)
    }
  }

  private fun maybeAutoApplySurvivalRules(context: Context) {
    val now = System.currentTimeMillis()
    val last = BootStateMirror.getLastShizukuReapplyMillis(context)
    // Cooldown of 60s avoids redundant re-execution across rapid resume events
    if (now - last < 60_000L || _state.value.isExecuting) return

    val pkg = context.packageName
    val survivalCmd =
      "dumpsys deviceidle whitelist +$pkg && am set-standby-bucket $pkg active && " +
        "cmd appops set $pkg RUN_ANY_IN_BACKGROUND allow && " +
        "cmd appops set $pkg SYSTEM_ALERT_WINDOW allow"
    BootStateMirror.setLastShizukuReapplyMillis(context, now)
    executeShellCommand(survivalCmd) { ok ->
      if (ok) {
        _state.update { it.copy(lastAutoApplyMillis = now) }
      }
    }
  }

  fun requestPermission(): Boolean {
    return try {
      if (!Shizuku.pingBinder() || Shizuku.isPreV11()) return false
      if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
        _state.update { it.copy(isPermissionGranted = true) }
        return true
      }
      Shizuku.requestPermission(REQUEST_CODE_PERMISSION)
      true
    } catch (_: Throwable) {
      false
    }
  }

  fun openShizukuOrDownload(context: Context) {
    val launchIntent = context.packageManager.getLaunchIntentForPackage(SHIZUKU_PACKAGE)
    if (launchIntent != null) {
      launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      try {
        context.startActivity(launchIntent)
        return
      } catch (_: Throwable) {}
    }
    try {
      val webIntent =
        Intent(Intent.ACTION_VIEW, Uri.parse(SHIZUKU_GITHUB_URL)).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(webIntent)
    } catch (_: Throwable) {}
  }

  /**
   * Executes a shell command through Shizuku's privileged bridge (ADB UID 2000 or Root UID 0).
   * Strips leading "adb shell " if present so the same commands shown in ADB Lab work directly.
   */
  fun executeShellCommand(rawCommand: String, onFinished: ((success: Boolean) -> Unit)? = null) {
    val shellCmd = rawCommand.trim().removePrefix("adb shell ").trim()
    if (shellCmd.isEmpty()) return

    val current = _state.value
    if (!current.isRunning || !current.isPermissionGranted) {
      _state.update {
        it.copy(
          lastCommand = shellCmd,
          lastOutput = "Shizuku service is not ready or permission is not granted.",
          lastExitCode = -1,
        )
      }
      onFinished?.invoke(false)
      return
    }

    _state.update { it.copy(isExecuting = true, lastCommand = shellCmd) }

    scope.launch {
      var exitCode = -1
      val output = StringBuilder()
      try {
        // Shizuku.newProcess is private in API 13.1.5; invoke via reflection for shell bridge
        val method =
          Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java,
          )
        method.isAccessible = true
        val process =
          method.invoke(null, arrayOf("sh", "-c", shellCmd), null, null) as? Process
            ?: throw IllegalStateException("Failed to create Shizuku process")

        val stdOut = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
        val stdErr = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
        exitCode = process.waitFor()

        if (stdOut.isNotBlank()) output.append(stdOut.trim())
        if (stdErr.isNotBlank()) {
          if (output.isNotEmpty()) output.append("\n")
          output.append(stdErr.trim())
        }
        if (output.isEmpty()) {
          output.append(if (exitCode == 0) "OK (no output)" else "Exited with code $exitCode")
        }
        val combinedText = output.toString()
        if (
          exitCode != 0 &&
            shellCmd.contains("camera_mic_icons_enabled") &&
            (combinedText.contains("SecurityException", ignoreCase = true) ||
              combinedText.contains("allowlist", ignoreCase = true))
        ) {
          output.append(
            "\n\n[Android ${Build.VERSION.RELEASE}] Google blocks modifying privacy/camera_mic_icons_enabled on stock Android 16+ without root. Our app's keep-alive, AppOps, and Doze commands still work normally."
          )
        }
      } catch (t: Throwable) {
        val causeMsg = t.cause?.message ?: t.message ?: t.javaClass.simpleName
        output.append("Error: $causeMsg")
        if (Build.VERSION.SDK_INT >= 36) {
          output.append(
            "\n[Android 16 Tip] Ensure Shizuku Manager v13.6.0+ (from GitHub, not Play Store) is installed and re-paired via Wireless Debugging."
          )
        }
        exitCode = -1
      }

      _state.update {
        it.copy(
          isExecuting = false,
          lastCommand = shellCmd,
          lastOutput = output.toString(),
          lastExitCode = exitCode,
        )
      }
      onFinished?.invoke(exitCode == 0)
    }
  }

  /**
   * Executes a privileged command silently on a background thread without overwriting the user's
   * interactive terminal console output (used by optional sensor fallback probes).
   */
  fun runSilentShellCommand(rawCommand: String, onResult: (success: Boolean, output: String) -> Unit) {
    val shellCmd = rawCommand.trim().removePrefix("adb shell ").trim()
    if (shellCmd.isEmpty()) {
      onResult(false, "Empty command")
      return
    }
    val current = _state.value
    if (!current.isRunning || !current.isPermissionGranted) {
      onResult(false, "Shizuku not ready")
      return
    }

    scope.launch {
      try {
        val method =
          Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java,
          )
        method.isAccessible = true
        val process =
          method.invoke(null, arrayOf("sh", "-c", shellCmd), null, null) as? Process
            ?: throw IllegalStateException("Failed to create Shizuku process")

        val stdOut = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
        val stdErr = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
        val exitCode = process.waitFor()
        val combined =
          buildString {
            if (stdOut.isNotBlank()) append(stdOut.trim())
            if (stdErr.isNotBlank()) {
              if (isNotEmpty()) append("\n")
              append(stdErr.trim())
            }
          }
        onResult(exitCode == 0, combined)
      } catch (t: Throwable) {
        onResult(false, t.cause?.message ?: t.message ?: t.javaClass.simpleName)
      }
    }
  }

  fun clearOutput() {
    _state.update {
      it.copy(lastCommand = "", lastOutput = "", lastExitCode = null)
    }
  }

  private fun isShizukuInstalled(context: Context): Boolean {
    return try {
      context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
      true
    } catch (_: PackageManager.NameNotFoundException) {
      false
    } catch (_: Throwable) {
      false
    }
  }
}

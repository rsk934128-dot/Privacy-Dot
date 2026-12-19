package com.example.monitor

import android.app.AppOpsManager
import android.content.Context
import android.hardware.camera2.CameraManager
import android.media.AudioRecordingConfiguration
import android.os.Build
import android.os.Process
import java.lang.reflect.Method

data class ReflectionCapabilityReport(
  val audioPkgReflectionAvailable: Boolean = false,
  val cameraPriorityHookAvailable: Boolean = false,
  val appOpsCheckAvailable: Boolean = false,
  val sensorPrivacyApiPresent: Boolean = false,
  val callModeFallbackAvailable: Boolean = true,
)

/**
 * Defensive, read-only reflection helper for optional framework introspection APIs.
 *
 * Intentionally does NOT bypass ART non-SDK enforcement (no VMRuntime/Unsafe hacks), ensuring
 * stability and security compliance on Android 16 (API 36+) while gracefully extracting extra
 * metadata whenever the platform or OEM permits it.
 */
object SensorReflectionFallback {

  @Volatile private var cachedAudioPkgMethod: Method? = null
  @Volatile private var audioPkgMethodLookedUp = false

  @Volatile private var cachedAudioSourceMethod: Method? = null
  @Volatile private var audioSourceMethodLookedUp = false

  fun probeCapabilities(context: Context): ReflectionCapabilityReport {
    val audioPkgMethod = resolveAudioPackageMethod()
    val appOpsOk = checkAppOpsMethodAvailable(context)
    return ReflectionCapabilityReport(
      audioPkgReflectionAvailable = audioPkgMethod != null,
      cameraPriorityHookAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q,
      appOpsCheckAvailable = appOpsOk,
      sensorPrivacyApiPresent = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
      callModeFallbackAvailable = true,
    )
  }

  /**
   * Attempts to read the recording client's package name from [AudioRecordingConfiguration] via
   * defensive reflection. On stock Android 16 third-party apps this is typically restricted or
   * returns null, so callers must fall back to Accessibility foreground tracking or Shizuku.
   */
  fun extractAudioClientPackage(config: AudioRecordingConfiguration): String? {
    return try {
      val method = resolveAudioPackageMethod() ?: return null
      val result = method.invoke(config) as? String
      result?.takeIf { it.isNotBlank() }
    } catch (_: Throwable) {
      null
    }
  }

  /**
   * Reads the audio source integer from [AudioRecordingConfiguration] cleanly across API levels.
   */
  fun extractAudioClientSource(config: AudioRecordingConfiguration): Int? {
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        config.clientAudioSource
      } else {
        val method = resolveAudioSourceMethod() ?: return null
        method.invoke(config) as? Int
      }
    } catch (_: Throwable) {
      null
    }
  }

  /**
   * Creates a [CameraManager.AvailabilityCallback] that also hooks API 29+
   * `onCameraAccessPrioritiesChanged` to nudge a fallback state reconciliation when multi-window,
   * system popups, or Android 16 privacy toggles shift camera ownership.
   */
  fun createAvailabilityCallback(
    onAvailable: (String) -> Unit,
    onUnavailable: (String) -> Unit,
    onAccessPrioritiesChanged: () -> Unit,
  ): CameraManager.AvailabilityCallback {
    return object : CameraManager.AvailabilityCallback() {
      override fun onCameraAvailable(cameraId: String) {
        onAvailable(cameraId)
      }

      override fun onCameraUnavailable(cameraId: String) {
        onUnavailable(cameraId)
      }

      override fun onCameraAccessPrioritiesChanged() {
        onAccessPrioritiesChanged()
      }
    }
  }

  /**
   * Attempts to inspect a standard AppOps op mode safely without throwing SecurityException.
   * Returns null if restricted by the OS.
   */
  fun checkAppOpActiveSafe(context: Context, opName: String): Boolean? {
    return try {
      val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return null
      val method =
        AppOpsManager::class.java.getMethod(
          "unsafeCheckOpNoThrow",
          String::class.java,
          Int::class.javaPrimitiveType,
          String::class.java,
        )
      val mode = method.invoke(appOps, opName, Process.myUid(), context.packageName) as? Int
      when (mode) {
        AppOpsManager.MODE_ALLOWED -> false
        AppOpsManager.MODE_IGNORED,
        AppOpsManager.MODE_ERRORED -> true
        else -> null
      }
    } catch (_: Throwable) {
      null
    }
  }

  private fun resolveAudioPackageMethod(): Method? {
    if (audioPkgMethodLookedUp) return cachedAudioPkgMethod
    synchronized(this) {
      if (audioPkgMethodLookedUp) return cachedAudioPkgMethod
      cachedAudioPkgMethod =
        try {
          AudioRecordingConfiguration::class.java.getMethod("getClientPackageName").apply {
            isAccessible = true
          }
        } catch (_: Throwable) {
          try {
            AudioRecordingConfiguration::class.java
              .getDeclaredMethod("getClientPackageName")
              .apply { isAccessible = true }
          } catch (_: Throwable) {
            null
          }
        }
      audioPkgMethodLookedUp = true
      return cachedAudioPkgMethod
    }
  }

  private fun resolveAudioSourceMethod(): Method? {
    if (audioSourceMethodLookedUp) return cachedAudioSourceMethod
    synchronized(this) {
      if (audioSourceMethodLookedUp) return cachedAudioSourceMethod
      cachedAudioSourceMethod =
        try {
          AudioRecordingConfiguration::class.java.getMethod("getClientAudioSource")
        } catch (_: Throwable) {
          null
        }
      audioSourceMethodLookedUp = true
      return cachedAudioSourceMethod
    }
  }

  private fun checkAppOpsMethodAvailable(context: Context): Boolean {
    return try {
      val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
      appOps != null &&
        AppOpsManager::class.java.getMethod(
          "unsafeCheckOpNoThrow",
          String::class.java,
          Int::class.javaPrimitiveType,
          String::class.java,
        ) != null
    } catch (_: Throwable) {
      false
    }
  }
}

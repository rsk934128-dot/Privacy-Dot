package com.example.shizuku

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class PrivilegedSensorSnapshot(
  val success: Boolean = false,
  val cameraActive: Boolean = false,
  val cameraClientPackage: String = "",
  val micActive: Boolean = false,
  val micClientPackage: String = "",
  val audioModeLabel: String = "",
  val summary: String = "",
  val timestampMillis: Long = 0L,
)

/**
 * Queries real active camera and microphone clients via Shizuku privileged shell (`dumpsys`)
 * when Shizuku is running and granted. Used strictly as an optional fallback / diagnostic layer
 * on Android 16+ where standard unprivileged APIs withhold client package names.
 */
object ShizukuSensorProbe {

  private const val COMBINED_PROBE_CMD =
    "echo '===CAM==='; dumpsys media.camera 2>/dev/null | head -n 120; " +
      "echo '===AUD==='; dumpsys audio 2>/dev/null | grep -iE 'rec update|AudioRecordingConfiguration|mMode|pack:' | head -n 40"

  private val packageRegex = Regex("""([a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z0-9_]+){1,})""")
  private val camClientRegex =
    Regex("""(?i)(?:client\s+package|package\s*name|package)\s*[:=]\s*([a-zA-Z0-9_.]+)""")
  private val audPackRegex = Regex("""(?i)(?:pack|package)\s*[:=]\s*([a-zA-Z0-9_.]+)""")
  private val audioModeRegex = Regex("""(?i)mMode\s*=\s*([A-Z0-9_]+)""")

  suspend fun probeActiveSensors(): PrivilegedSensorSnapshot {
    val result = runShizukuCommandAwait(COMBINED_PROBE_CMD)
    if (!result.first) {
      return PrivilegedSensorSnapshot(
        success = false,
        summary = result.second.ifBlank { "Shizuku unavailable" },
        timestampMillis = System.currentTimeMillis(),
      )
    }

    return parseCombinedOutput(result.second, System.currentTimeMillis())
  }

  internal fun parseCombinedOutput(
    raw: String,
    timestampMillis: Long = System.currentTimeMillis(),
  ): PrivilegedSensorSnapshot {
    val camSection = raw.substringAfter("===CAM===", "").substringBefore("===AUD===")
    val audSection = raw.substringAfter("===AUD===", "")

    val camActive = parseCameraActive(camSection)
    val camPkg = if (camActive) parseCameraPackage(camSection) else ""

    val audioMode = audioModeRegex.find(audSection)?.groupValues?.getOrNull(1).orEmpty()
    val micActive = parseMicActive(audSection, audioMode)
    val micPkg = if (micActive) parseMicPackage(audSection) else ""

    val summary =
      buildString {
        append("Camera: ")
        append(if (camActive) "ACTIVE" else "IDLE")
        if (camPkg.isNotBlank()) append(" ($camPkg)")
        append(" | Mic: ")
        append(if (micActive) "ACTIVE" else "IDLE")
        if (micPkg.isNotBlank()) append(" ($micPkg)")
        if (audioMode.isNotBlank()) append(" | Mode: $audioMode")
      }

    return PrivilegedSensorSnapshot(
      success = true,
      cameraActive = camActive,
      cameraClientPackage = camPkg,
      micActive = micActive,
      micClientPackage = micPkg,
      audioModeLabel = audioMode,
      summary = summary,
      timestampMillis = timestampMillis,
    )
  }

  private fun parseCameraActive(section: String): Boolean {
    if (section.isBlank()) return false
    val activeBlock =
      section
        .substringAfter("Active Camera Clients:", "")
        .substringBefore("Allowed user IDs", "")
        .trim()
    if (activeBlock.isNotEmpty() && !activeBlock.equals("[]", ignoreCase = true) && !activeBlock.contains("none", ignoreCase = true)) {
      if (activeBlock.contains("PID", ignoreCase = true) || activeBlock.contains("package", ignoreCase = true)) {
        return true
      }
    }
    return section.contains("CameraDeviceClient", ignoreCase = true) ||
      section.contains("is actively using camera", ignoreCase = true)
  }

  private fun parseCameraPackage(section: String): String {
    val activeBlock =
      section.substringAfter("Active Camera Clients:", section).substringBefore("Allowed user IDs")
    camClientRegex.find(activeBlock)?.groupValues?.getOrNull(1)?.let { return it }
    return packageRegex
      .findAll(activeBlock)
      .map { it.value }
      .firstOrNull { !it.startsWith("android.hardware") && !it.startsWith("com.android.server") }
      .orEmpty()
  }

  private fun parseMicActive(section: String, audioMode: String): Boolean {
    if (
      audioMode.contains("IN_CALL", ignoreCase = true) ||
        audioMode.contains("IN_COMMUNICATION", ignoreCase = true)
    ) {
      return true
    }
    if (section.isBlank()) return false
    return section.lines().any { line ->
      val lower = line.lowercase()
      (lower.contains("rec update") || lower.contains("audiorecordingconfiguration")) &&
        !lower.contains("release") &&
        !lower.contains("stop") &&
        !lower.contains("event:0")
    }
  }

  private fun parseMicPackage(section: String): String {
    val lines = section.lines().filter {
      val lower = it.lowercase()
      (lower.contains("pack:") || lower.contains("package")) &&
        !lower.contains("release") &&
        !lower.contains("stop")
    }
    for (line in lines.asReversed()) {
      audPackRegex.find(line)?.groupValues?.getOrNull(1)?.let { pkg ->
        if (pkg != "unknown" && pkg != "null") return pkg
      }
    }
    return ""
  }

  private suspend fun runShizukuCommandAwait(cmd: String): Pair<Boolean, String> =
    suspendCancellableCoroutine { cont ->
      ShizukuManager.runSilentShellCommand(cmd) { ok, output ->
        if (cont.isActive) {
          cont.resume(ok to output)
        }
      }
    }
}

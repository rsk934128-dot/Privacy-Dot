package com.example.monitor

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.HandlerThread
import android.view.Surface
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

object HardwareSelfTester {

  @SuppressLint("MissingPermission")
  suspend fun runRealCameraProbe(context: Context, durationMs: Long = 2200L): Boolean {
    if (
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) !=
        PackageManager.PERMISSION_GRANTED
    ) {
      return false
    }
    val cameraManager =
      context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
    val cameraId =
      try {
        cameraManager.cameraIdList.firstOrNull()
      } catch (_: Throwable) {
        null
      } ?: return false

    val thread = HandlerThread("CameraProbeThread").apply { start() }
    val handler = Handler(thread.looper)
    var openedDevice: CameraDevice? = null
    var dummySurfaceTexture: SurfaceTexture? = null
    var dummySurface: Surface? = null
    var session: CameraCaptureSession? = null

    return try {
      withContext(Dispatchers.IO) {
        var didOpen = false
        val lock = Object()
        cameraManager.openCamera(
          cameraId,
          object : CameraDevice.StateCallback() {
            override fun onOpened(camera: CameraDevice) {
              openedDevice = camera
              didOpen = true
              try {
                dummySurfaceTexture = SurfaceTexture(10).apply { setDefaultBufferSize(64, 64) }
                dummySurface = Surface(dummySurfaceTexture)
                @Suppress("DEPRECATION")
                camera.createCaptureSession(
                  listOf(dummySurface!!),
                  object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(captureSession: CameraCaptureSession) {
                      session = captureSession
                    }

                    override fun onConfigureFailed(captureSession: CameraCaptureSession) {}
                  },
                  handler,
                )
              } catch (_: Throwable) {
                // Opening camera alone already triggers AvailabilityCallback
              }
              synchronized(lock) { lock.notifyAll() }
            }

            override fun onDisconnected(camera: CameraDevice) {
              camera.close()
              synchronized(lock) { lock.notifyAll() }
            }

            override fun onError(camera: CameraDevice, error: Int) {
              camera.close()
              synchronized(lock) { lock.notifyAll() }
            }
          },
          handler,
        )

        synchronized(lock) { lock.wait(1200L) }
        if (didOpen) {
          delay(durationMs)
        }
        didOpen
      }
    } catch (_: Throwable) {
      false
    } finally {
      try {
        session?.close()
        openedDevice?.close()
        dummySurface?.release()
        dummySurfaceTexture?.release()
        thread.quitSafely()
      } catch (_: Throwable) {}
    }
  }

  @SuppressLint("MissingPermission")
  suspend fun runRealMicProbe(context: Context, durationMs: Long = 2200L): Boolean {
    if (
      ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) !=
        PackageManager.PERMISSION_GRANTED
    ) {
      return false
    }
    return withContext(Dispatchers.IO) {
      val sampleRate = 16000
      val bufferSize =
        AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
          )
          .coerceAtLeast(2048)

      var recorder: AudioRecord? = null
      try {
        recorder =
          AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize,
          )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
          return@withContext false
        }
        recorder.startRecording()
        val scratch = ByteArray(bufferSize)
        val end = System.currentTimeMillis() + durationMs
        while (System.currentTimeMillis() < end) {
          recorder.read(scratch, 0, scratch.size)
          delay(120L)
        }
        true
      } catch (_: Throwable) {
        false
      } finally {
        try {
          recorder?.stop()
        } catch (_: Throwable) {}
        try {
          recorder?.release()
        } catch (_: Throwable) {}
      }
    }
  }
}

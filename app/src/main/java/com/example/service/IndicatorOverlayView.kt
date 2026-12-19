package com.example.service

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.util.TypedValue
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import com.example.data.IndicatorSettings
import com.example.data.IndicatorStyle
import kotlin.math.max
import kotlin.math.roundToInt

class IndicatorOverlayView(context: Context) : View(context) {

  private var settings = IndicatorSettings()
  private var cameraActive = false
  private var micActive = false
  private var compactFullscreen = false
  private var pulseFraction = 0.5f

  private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
  private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
  private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
  private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG)
  private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
  private val iconPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.WHITE
    }
  private val iconStrokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
      color = Color.WHITE
    }

  private val pillRect = RectF()
  private val bodyRect = RectF()

  private val pulseAnimator =
    ValueAnimator.ofFloat(0f, 1f).apply {
      duration = 1200L
      repeatCount = ValueAnimator.INFINITE
      repeatMode = ValueAnimator.REVERSE
      interpolator = AccelerateDecelerateInterpolator()
      addUpdateListener {
        pulseFraction = it.animatedValue as Float
        invalidate()
      }
    }

  fun update(
    settings: IndicatorSettings,
    cameraActive: Boolean,
    micActive: Boolean,
    compactFullscreen: Boolean = false,
  ) {
    this.settings = settings
    this.cameraActive = cameraActive
    this.micActive = micActive
    this.compactFullscreen = compactFullscreen

    val anyActive = cameraActive || micActive
    visibility = if (anyActive) VISIBLE else GONE

    if (anyActive && settings.pulseEnabled) {
      if (!pulseAnimator.isStarted) pulseAnimator.start()
    } else {
      pulseAnimator.cancel()
      pulseFraction = 0.5f
    }

    requestLayout()
    invalidate()
  }

  override fun onDetachedFromWindow() {
    pulseAnimator.cancel()
    super.onDetachedFromWindow()
  }

  private fun dp(value: Float): Float =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

  override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
    val activeCount = (if (cameraActive) 1 else 0) + (if (micActive) 1 else 0)
    if (activeCount == 0) {
      setMeasuredDimension(1, 1)
      return
    }
    val base = dp(computeEffectiveDotSize(settings.dotSizeDp, compactFullscreen))
    val glowPad = dp(if (compactFullscreen) 5f else 8f)
    when (settings.style) {
      IndicatorStyle.DOT,
      IndicatorStyle.RING -> {
        val itemSize = base + glowPad
        val gap = if (activeCount > 1) dp(if (compactFullscreen) 4f else 6f) else 0f
        val width = (itemSize * activeCount + gap).roundToInt()
        val height = itemSize.roundToInt()
        setMeasuredDimension(width, height)
      }
      IndicatorStyle.PILL -> {
        val pillHeight = max(base + dp(if (compactFullscreen) 7f else 10f), dp(if (compactFullscreen) 17f else 22f))
        val slotWidth = pillHeight
        val gap = if (activeCount > 1) dp(4f) else 0f
        val hPad = dp(10f)
        val width = (hPad + slotWidth * activeCount + gap + glowPad).roundToInt()
        val height = (pillHeight + glowPad).roundToInt()
        setMeasuredDimension(width, height)
      }
    }
  }

  override fun onDraw(canvas: Canvas) {
    super.onDraw(canvas)
    val activeColors = buildList {
      if (cameraActive) add(Pair(true, settings.cameraColorHex.toInt()))
      if (micActive) add(Pair(false, settings.micColorHex.toInt()))
    }
    if (activeColors.isEmpty()) return

    val alphaFactor = computeEffectiveOpacity(settings.opacity, compactFullscreen)
    val base = dp(computeEffectiveDotSize(settings.dotSizeDp, compactFullscreen))
    val glowPad = dp(if (compactFullscreen) 5f else 8f)

    when (settings.style) {
      IndicatorStyle.DOT -> {
        val itemSize = base + glowPad
        val gap = dp(if (compactFullscreen) 4f else 6f)
        activeColors.forEachIndexed { idx, (_, color) ->
          val cx = idx * (itemSize + gap) + itemSize / 2f
          val cy = height / 2f
          drawGlowingDot(canvas, cx, cy, base / 2f, color, alphaFactor)
        }
      }
      IndicatorStyle.RING -> {
        val itemSize = base + glowPad
        val gap = dp(if (compactFullscreen) 4f else 6f)
        activeColors.forEachIndexed { idx, (_, color) ->
          val cx = idx * (itemSize + gap) + itemSize / 2f
          val cy = height / 2f
          drawRingDot(canvas, cx, cy, base / 2f, color, alphaFactor)
        }
      }
      IndicatorStyle.PILL -> {
        val pillHeight = max(base + dp(if (compactFullscreen) 7f else 10f), dp(if (compactFullscreen) 17f else 22f))
        val margin = glowPad / 2f
        pillRect.set(margin, margin, width - margin, margin + pillHeight)
        val corner = pillHeight / 2f

        bgPaint.color = applyAlpha(0xE80A111B.toInt(), alphaFactor)
        canvas.drawRoundRect(pillRect, corner, corner, bgPaint)

        borderPaint.strokeWidth = dp(1f)
        borderPaint.color = applyAlpha(0x4DFFFFFF, alphaFactor)
        canvas.drawRoundRect(pillRect, corner, corner, borderPaint)

        val count = activeColors.size
        val innerWidth = pillRect.width() - dp(8f)
        val slotWidth = innerWidth / count
        activeColors.forEachIndexed { idx, (isCamera, color) ->
          val cx = pillRect.left + dp(4f) + slotWidth * idx + slotWidth / 2f
          val cy = pillRect.centerY()
          val radius = (pillHeight * 0.36f)
          drawGlowingDot(canvas, cx, cy, radius, color, alphaFactor)
          if (isCamera) {
            drawMiniCameraGlyph(canvas, cx, cy, radius * 0.58f, alphaFactor)
          } else {
            drawMiniMicGlyph(canvas, cx, cy, radius * 0.58f, alphaFactor)
          }
        }
      }
    }
  }

  private fun drawGlowingDot(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    color: Int,
    alphaFactor: Float,
  ) {
    val pulseRadius = radius * (1.25f + 0.35f * pulseFraction)
    glowPaint.shader =
      RadialGradient(
        cx,
        cy,
        pulseRadius,
        intArrayOf(applyAlpha(color, alphaFactor * 0.72f), applyAlpha(color, 0f)),
        floatArrayOf(0.25f, 1f),
        Shader.TileMode.CLAMP,
      )
    canvas.drawCircle(cx, cy, pulseRadius, glowPaint)

    corePaint.color = applyAlpha(color, alphaFactor)
    canvas.drawCircle(cx, cy, radius, corePaint)
  }

  private fun drawRingDot(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    color: Int,
    alphaFactor: Float,
  ) {
    val outerRadius = radius * (1.05f + 0.4f * pulseFraction)
    ringPaint.strokeWidth = dp(1.8f)
    ringPaint.color = applyAlpha(color, alphaFactor * (0.9f - 0.45f * pulseFraction))
    canvas.drawCircle(cx, cy, outerRadius, ringPaint)

    corePaint.color = applyAlpha(color, alphaFactor)
    canvas.drawCircle(cx, cy, radius * 0.68f, corePaint)
  }

  private fun drawMiniCameraGlyph(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    size: Float,
    alphaFactor: Float,
  ) {
    iconPaint.color = applyAlpha(0xFF061018.toInt(), alphaFactor)
    bodyRect.set(cx - size * 0.85f, cy - size * 0.55f, cx + size * 0.45f, cy + size * 0.55f)
    canvas.drawRoundRect(bodyRect, size * 0.22f, size * 0.22f, iconPaint)
    val lensPath =
      android.graphics.Path().apply {
        moveTo(cx + size * 0.48f, cy - size * 0.18f)
        lineTo(cx + size * 0.95f, cy - size * 0.48f)
        lineTo(cx + size * 0.95f, cy + size * 0.48f)
        lineTo(cx + size * 0.48f, cy + size * 0.18f)
        close()
      }
    canvas.drawPath(lensPath, iconPaint)
  }

  private fun drawMiniMicGlyph(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    size: Float,
    alphaFactor: Float,
  ) {
    val dark = applyAlpha(0xFF061018.toInt(), alphaFactor)
    iconPaint.color = dark
    iconStrokePaint.color = dark
    iconStrokePaint.strokeWidth = max(1.5f, size * 0.2f)

    bodyRect.set(cx - size * 0.35f, cy - size * 0.8f, cx + size * 0.35f, cy + size * 0.2f)
    canvas.drawRoundRect(bodyRect, size * 0.35f, size * 0.35f, iconPaint)

    bodyRect.set(cx - size * 0.62f, cy - size * 0.25f, cx + size * 0.62f, cy + size * 0.52f)
    canvas.drawArc(bodyRect, 0f, 180f, false, iconStrokePaint)
    canvas.drawLine(cx, cy + size * 0.52f, cx, cy + size * 0.88f, iconStrokePaint)
  }

  private fun applyAlpha(color: Int, factor: Float): Int {
    val origA = Color.alpha(color)
    val newA = (origA * factor).roundToInt().coerceIn(0, 255)
    return Color.argb(newA, Color.red(color), Color.green(color), Color.blue(color))
  }

  companion object {
    internal fun computeEffectiveDotSize(baseDp: Float, compact: Boolean): Float =
      if (compact) (baseDp * 0.72f).coerceAtLeast(6f) else baseDp

    internal fun computeEffectiveOpacity(baseOpacity: Float, compact: Boolean): Float =
      if (compact) (baseOpacity * 0.55f).coerceIn(0.28f, 1.0f) else baseOpacity.coerceIn(0.4f, 1.0f)

    fun openPrivacyControls(context: Context) {
      val candidates =
        listOf(
          android.content.Intent(android.provider.Settings.ACTION_PRIVACY_SETTINGS),
          android.content.Intent(android.provider.Settings.ACTION_SETTINGS),
          android.content.Intent(context, com.example.MainActivity::class.java),
        )
      for (intent in candidates) {
        intent.addFlags(
          android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
            android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
        )
        try {
          context.startActivity(intent)
          return
        } catch (_: Throwable) {}
      }
    }
  }
}

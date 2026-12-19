package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.IndicatorPosition
import com.example.data.IndicatorSettings
import com.example.data.IndicatorStyle

@Composable
fun IndicatorLedBadge(
  settings: IndicatorSettings,
  showCamera: Boolean,
  showMic: Boolean,
  modifier: Modifier = Modifier,
) {
  if (!showCamera && !showMic) return

  val infiniteTransition = rememberInfiniteTransition(label = "led_pulse")
  val pulse by
    infiniteTransition.animateFloat(
      initialValue = 0.72f,
      targetValue = 1.0f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_alpha",
    )

  val effectiveAlpha = settings.opacity.coerceIn(0.4f, 1f) * if (settings.pulseEnabled) pulse else 1f
  val camColor = Color(settings.cameraColorHex)
  val micColor = Color(settings.micColorHex)
  val dotSize = settings.dotSizeDp.dp

  when (settings.style) {
    IndicatorStyle.DOT -> {
      Row(
        modifier = modifier.alpha(effectiveAlpha),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (showCamera) {
          GlowingCircleLed(color = camColor, size = dotSize)
        }
        if (showMic) {
          GlowingCircleLed(color = micColor, size = dotSize)
        }
      }
    }
    IndicatorStyle.RING -> {
      Row(
        modifier = modifier.alpha(effectiveAlpha),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (showCamera) {
          RingCircleLed(color = camColor, size = dotSize)
        }
        if (showMic) {
          RingCircleLed(color = micColor, size = dotSize)
        }
      }
    }
    IndicatorStyle.PILL -> {
      val pillHeight = (dotSize + 10.dp).coerceAtLeast(24.dp)
      Row(
        modifier =
          modifier
            .alpha(effectiveAlpha)
            .clip(RoundedCornerShape(50))
            .background(Color(0xE80A111B))
            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (showCamera) {
          Box(
            modifier =
              Modifier.size((pillHeight - 6.dp).coerceAtLeast(16.dp))
                .clip(CircleShape)
                .background(camColor),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.Videocam,
              contentDescription = "Camera active",
              tint = Color(0xFF061018),
              modifier = Modifier.size((pillHeight * 0.5f).coerceAtLeast(11.dp)),
            )
          }
        }
        if (showMic) {
          Box(
            modifier =
              Modifier.size((pillHeight - 6.dp).coerceAtLeast(16.dp))
                .clip(CircleShape)
                .background(micColor),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.Mic,
              contentDescription = "Microphone active",
              tint = Color(0xFF061018),
              modifier = Modifier.size((pillHeight * 0.5f).coerceAtLeast(11.dp)),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GlowingCircleLed(color: Color, size: Dp) {
  Box(
    modifier =
      Modifier.size(size + 8.dp)
        .drawBehind {
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(color.copy(alpha = 0.65f), Color.Transparent),
                radius = this.size.minDimension / 2f,
              )
          )
        },
    contentAlignment = Alignment.Center,
  ) {
    Box(modifier = Modifier.size(size).clip(CircleShape).background(color))
  }
}

@Composable
private fun RingCircleLed(color: Color, size: Dp) {
  Box(
    modifier =
      Modifier.size(size + 6.dp)
        .border(width = 2.dp, color = color.copy(alpha = 0.85f), shape = CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Box(modifier = Modifier.size(size * 0.65f).clip(CircleShape).background(color))
  }
}

@Composable
fun InAppScreenOverlay(
  settings: IndicatorSettings,
  showCamera: Boolean,
  showMic: Boolean,
  onTap: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val alignment = positionToAlignment(settings.position)
  val hPad = if (settings.position == IndicatorPosition.TOP_CENTER) 0.dp else settings.horizontalOffsetDp.dp
  val vPad = settings.verticalOffsetDp.dp

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .padding(
          top = statusTop + if (isTopPosition(settings.position)) vPad else 0.dp,
          bottom = if (!isTopPosition(settings.position)) vPad + 76.dp else 0.dp,
          start = if (isStartPosition(settings.position)) hPad else 0.dp,
          end = if (isEndPosition(settings.position)) hPad else 0.dp,
        ),
    contentAlignment = alignment,
  ) {
    AnimatedVisibility(
      visible = showCamera || showMic,
      enter = fadeIn() + scaleIn(initialScale = 0.7f),
      exit = fadeOut() + scaleOut(targetScale = 0.7f),
    ) {
      val badgeModifier =
        if (settings.tapOverlayOpensPrivacy && onTap != null) {
          Modifier.minimumInteractiveComponentSize().clickable(onClick = onTap)
        } else {
          Modifier
        }
      Box(modifier = badgeModifier, contentAlignment = Alignment.Center) {
        IndicatorLedBadge(settings = settings, showCamera = showCamera, showMic = showMic)
      }
    }
  }
}

@Composable
fun PhonePreviewMockup(
  settings: IndicatorSettings,
  previewLabel: String,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
    val alignment = positionToAlignment(settings.position)
    val scale = 0.55f
    val hPad =
      if (settings.position == IndicatorPosition.TOP_CENTER) 0.dp
      else (settings.horizontalOffsetDp * scale + 10f).dp
    val vPad = (settings.verticalOffsetDp * scale + 12f).dp

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(176.dp)
          .clip(RoundedCornerShape(24.dp))
          .background(
            Brush.verticalGradient(
              colors = listOf(Color(0xFF0A121D), Color(0xFF132032))
            )
          )
          .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
    ) {
      // Simulated phone status bar & front camera cutout
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "12:45",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
          modifier =
            Modifier.size(12.dp)
              .clip(CircleShape)
              .background(Color(0xFF03070D))
              .border(1.dp, Color(0xFF283A52), CircleShape)
        )
        Text(
          text = "4G  88%",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // Mock app content lines inside preview phone
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier.width(44.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
          )
          Text(
            text = previewLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Box(
            modifier =
              Modifier.width(44.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
          )
        }
      }

      // Live positioned indicator inside mockup
      Box(
        modifier =
          Modifier.fillMaxSize()
            .padding(
              top = if (isTopPosition(settings.position)) vPad else 0.dp,
              bottom = if (!isTopPosition(settings.position)) vPad else 0.dp,
              start = if (isStartPosition(settings.position)) hPad else 0.dp,
              end = if (isEndPosition(settings.position)) hPad else 0.dp,
            ),
        contentAlignment = alignment,
      ) {
        IndicatorLedBadge(settings = settings, showCamera = true, showMic = true)
      }
    }
  }
}

private fun positionToAlignment(position: IndicatorPosition): Alignment =
  when (position) {
    IndicatorPosition.TOP_RIGHT -> Alignment.TopEnd
    IndicatorPosition.TOP_LEFT -> Alignment.TopStart
    IndicatorPosition.TOP_CENTER -> Alignment.TopCenter
    IndicatorPosition.BOTTOM_RIGHT -> Alignment.BottomEnd
    IndicatorPosition.BOTTOM_LEFT -> Alignment.BottomStart
  }

private fun isTopPosition(position: IndicatorPosition): Boolean =
  position == IndicatorPosition.TOP_RIGHT ||
    position == IndicatorPosition.TOP_LEFT ||
    position == IndicatorPosition.TOP_CENTER

private fun isStartPosition(position: IndicatorPosition): Boolean =
  position == IndicatorPosition.TOP_LEFT || position == IndicatorPosition.BOTTOM_LEFT

private fun isEndPosition(position: IndicatorPosition): Boolean =
  position == IndicatorPosition.TOP_RIGHT || position == IndicatorPosition.BOTTOM_RIGHT

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppThemeMode
import com.example.data.IndicatorPosition
import com.example.data.IndicatorSettings
import com.example.data.IndicatorStyle
import com.example.ui.components.PhonePreviewMockup
import com.example.ui.strings.AppStrings
import kotlin.math.roundToInt

private val CameraSwatches =
  listOf(0xFF00E676, 0xFF1DE9B6, 0xFF38BDF8, 0xFFF8FAFC, 0xFFFF5252)

private val MicSwatches =
  listOf(0xFFFF9100, 0xFFFF6D00, 0xFFFACC15, 0xFFE879F9, 0xFF22D3EE)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeScreen(
  strings: AppStrings,
  settings: IndicatorSettings,
  onSelectStyle: (IndicatorStyle) -> Unit,
  onSelectPosition: (IndicatorPosition) -> Unit,
  onChangeDotSize: (Float) -> Unit,
  onChangeHorizontalOffset: (Float) -> Unit,
  onChangeVerticalOffset: (Float) -> Unit,
  onChangeOpacity: (Float) -> Unit,
  onTogglePulse: (Boolean) -> Unit,
  onToggleTapOverlayOpensPrivacy: (Boolean) -> Unit,
  onToggleAutoDimInFullscreen: (Boolean) -> Unit,
  onSelectThemeMode: (AppThemeMode) -> Unit,
  onSelectCameraColor: (Long) -> Unit,
  onSelectMicColor: (Long) -> Unit,
  onResetDefaults: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        PhonePreviewMockup(
          settings = settings,
          previewLabel = strings.livePreviewLabel,
          modifier = Modifier.testTag("phone_preview_mockup"),
        )
      }

      // App Theme Mode (Dark LED / Light / System)
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(strings.themeModeTitle, style = MaterialTheme.typography.titleMedium)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(
                AppThemeMode.DARK to strings.themeDarkLabel,
                AppThemeMode.LIGHT to strings.themeLightLabel,
                AppThemeMode.SYSTEM to strings.themeSystemLabel,
              ).forEach { (mode, label) ->
                FilterChip(
                  selected = settings.themeMode == mode,
                  onClick = { onSelectThemeMode(mode) },
                  label = { Text(label) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                      selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .testTag("theme_mode_${mode.name.lowercase()}"),
                )
              }
            }
          }
        }
      }

      // Style & Position
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(strings.styleSectionTitle, style = MaterialTheme.typography.titleMedium)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              IndicatorStyle.entries.forEach { style ->
                val selected = settings.style == style
                FilterChip(
                  selected = selected,
                  onClick = { onSelectStyle(style) },
                  label = { Text(strings.styleName(style)) },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("style_chip_${style.name.lowercase()}"),
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                )
              }
            }

            Spacer(Modifier.height(4.dp))
            Text(strings.positionSectionTitle, style = MaterialTheme.typography.titleMedium)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              IndicatorPosition.entries.forEach { pos ->
                val selected = settings.position == pos
                FilterChip(
                  selected = selected,
                  onClick = { onSelectPosition(pos) },
                  label = { Text(strings.positionName(pos)) },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("pos_chip_${pos.name.lowercase()}"),
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                )
              }
            }
          }
        }
      }

      // Sliders for Size, Offsets, Opacity, Pulse
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            LabeledSlider(
              label = strings.sizeLabel,
              valueLabel = "${settings.dotSizeDp.roundToInt()} dp",
              value = settings.dotSizeDp,
              range = 8f..28f,
              onValueChange = onChangeDotSize,
              testTag = "size_slider",
            )
            LabeledSlider(
              label = strings.horizontalOffsetLabel,
              valueLabel = "${settings.horizontalOffsetDp.roundToInt()} dp",
              value = settings.horizontalOffsetDp,
              range = 0f..64f,
              onValueChange = onChangeHorizontalOffset,
              testTag = "horizontal_offset_slider",
            )
            LabeledSlider(
              label = strings.verticalOffsetLabel,
              valueLabel = "${settings.verticalOffsetDp.roundToInt()} dp",
              value = settings.verticalOffsetDp,
              range = 0f..64f,
              onValueChange = onChangeVerticalOffset,
              testTag = "vertical_offset_slider",
            )
            LabeledSlider(
              label = strings.opacityLabel,
              valueLabel = "${(settings.opacity * 100).roundToInt()}%",
              value = settings.opacity,
              range = 0.4f..1.0f,
              onValueChange = onChangeOpacity,
              testTag = "opacity_slider",
            )

            Row(
              modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(strings.pulseAnimTitle, style = MaterialTheme.typography.bodyLarge)
                Text(
                  strings.pulseAnimDesc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = settings.pulseEnabled,
                onCheckedChange = onTogglePulse,
                modifier = Modifier.testTag("pulse_switch"),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(strings.tapOverlayTitle, style = MaterialTheme.typography.bodyLarge)
                Text(
                  strings.tapOverlayDesc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = settings.tapOverlayOpensPrivacy,
                onCheckedChange = onToggleTapOverlayOpensPrivacy,
                modifier = Modifier.testTag("tap_overlay_privacy_switch"),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(strings.autoDimFullscreenTitle, style = MaterialTheme.typography.bodyLarge)
                Text(
                  strings.autoDimFullscreenDesc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = settings.autoDimInFullscreen,
                onCheckedChange = onToggleAutoDimInFullscreen,
                modifier = Modifier.testTag("auto_dim_fullscreen_switch"),
              )
            }
          }
        }
      }

      // Color Swatches
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            ColorSwatchRow(
              title = strings.cameraColorTitle,
              swatches = CameraSwatches,
              selectedHex = settings.cameraColorHex,
              onSelect = onSelectCameraColor,
              tagPrefix = "cam_color",
            )
            ColorSwatchRow(
              title = strings.micColorTitle,
              swatches = MicSwatches,
              selectedHex = settings.micColorHex,
              onSelect = onSelectMicColor,
              tagPrefix = "mic_color",
            )
          }
        }
      }

      // Reset Button
      item {
        OutlinedButton(
          onClick = onResetDefaults,
          modifier =
            Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("reset_defaults_btn"),
        ) {
          Icon(
            imageVector = Icons.Filled.RestartAlt,
            contentDescription = strings.resetDefaultsBtn,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.size(8.dp))
          Text(strings.resetDefaultsBtn)
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun LabeledSlider(
  label: String,
  valueLabel: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
  testTag: String,
) {
  Column {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(label, style = MaterialTheme.typography.bodyMedium)
      Text(
        valueLabel,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = range,
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun ColorSwatchRow(
  title: String,
  swatches: List<Long>,
  selectedHex: Long,
  onSelect: (Long) -> Unit,
  tagPrefix: String,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      swatches.forEachIndexed { idx, hex ->
        val selected = selectedHex == hex
        Box(
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .background(Color(hex))
              .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) Color.White else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
              )
              .clickable { onSelect(hex) }
              .testTag("${tagPrefix}_$idx"),
          contentAlignment = Alignment.Center,
        ) {
          if (selected) {
            Icon(
              imageVector = Icons.Filled.Check,
              contentDescription = "Selected",
              tint = Color(0xFF061018),
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

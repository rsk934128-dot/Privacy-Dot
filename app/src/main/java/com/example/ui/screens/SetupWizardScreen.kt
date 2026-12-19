package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.IndicatorSettings
import com.example.monitor.OemHelper
import com.example.ui.strings.AppStrings

@Composable
fun SetupWizardScreen(
  strings: AppStrings,
  settings: IndicatorSettings,
  hasOverlayPermission: Boolean,
  isAccessibilityEnabled: Boolean,
  isBatteryUnrestricted: Boolean,
  onTestLed: () -> Unit,
  onComplete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var step by remember { mutableIntStateOf(0) }
  val totalSteps = 4
  val detectedBrand = remember { OemHelper.detectCurrentBrand() }
  val oemGuide = remember(detectedBrand) { OemHelper.guideFor(detectedBrand) }
  val oemSteps = remember(detectedBrand, settings.language) {
    OemHelper.stepsFor(detectedBrand, settings.language)
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().padding(horizontal = 20.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top progress dots + Skip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          repeat(totalSteps) { index ->
            val active = index == step
            val done = index < step
            Box(
              modifier =
                Modifier.height(8.dp)
                  .width(if (active) 28.dp else 8.dp)
                  .clip(RoundedCornerShape(50))
                  .background(
                    when {
                      active -> MaterialTheme.colorScheme.primary
                      done -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                      else -> MaterialTheme.colorScheme.outline
                    }
                  )
            )
          }
        }

        if (step < totalSteps - 1) {
          TextButton(
            onClick = onComplete,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("wizard_skip_btn"),
          ) {
            Text(strings.wizardSkipBtn)
          }
        } else {
          Spacer(Modifier.height(48.dp))
        }
      }

      // Main animated step body
      AnimatedContent(
        targetState = step,
        transitionSpec = {
          val forward = targetState > initialState
          (slideInHorizontally { if (forward) it / 3 else -it / 3 } + fadeIn()) togetherWith
            (slideOutHorizontally { if (forward) -it / 3 else it / 3 } + fadeOut())
        },
        modifier = Modifier.weight(1f).fillMaxWidth(),
        label = "setup_wizard_step",
      ) { currentStep ->
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(vertical = 18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          when (currentStep) {
            0 -> {
              item {
                Column(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(84.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                      Box(
                        modifier =
                          Modifier.size(18.dp)
                            .clip(CircleShape)
                            .background(Color(settings.cameraColorHex))
                      )
                      Box(
                        modifier =
                          Modifier.size(18.dp)
                            .clip(CircleShape)
                            .background(Color(settings.micColorHex))
                      )
                    }
                  }
                  Text(
                    text = strings.wizardWelcomeTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                  )
                  Text(
                    text = strings.wizardWelcomeDesc,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )
                }
              }
              item {
                WizardFeatureCard(
                  icon = Icons.Filled.Shield,
                  tint = MaterialTheme.colorScheme.primary,
                  text = strings.wizardFeature1,
                )
              }
              item {
                WizardFeatureCard(
                  icon = Icons.Filled.History,
                  tint = MaterialTheme.colorScheme.secondary,
                  text = strings.wizardFeature2,
                )
              }
              item {
                WizardFeatureCard(
                  icon = Icons.Filled.Lock,
                  tint = MaterialTheme.colorScheme.tertiary,
                  text = strings.wizardFeature3,
                )
              }
            }

            1 -> {
              item {
                WizardStepHeader(
                  icon = Icons.Filled.Layers,
                  title = strings.wizardPermsTitle,
                  subtitle = strings.wizardPermsDesc,
                )
              }
              item {
                WizardPermissionCard(
                  icon = Icons.Filled.Layers,
                  title = strings.overlayPermTitle,
                  subtitle = strings.overlayPermDesc,
                  granted = hasOverlayPermission,
                  grantedText = strings.grantedLabel,
                  actionText = strings.grantActionLabel,
                  testTag = "wizard_overlay_btn",
                  onClick = {
                    val intent =
                      Intent(
                          Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                          Uri.parse("package:${context.packageName}"),
                        )
                        .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    try {
                      context.startActivity(intent)
                    } catch (_: Throwable) {
                      context.startActivity(
                        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                      )
                    }
                  },
                )
              }
              item {
                WizardPermissionCard(
                  icon = Icons.Filled.AccessibilityNew,
                  title = strings.accessibilityPermTitle,
                  subtitle = strings.accessibilityPermDesc,
                  granted = isAccessibilityEnabled,
                  grantedText = strings.grantedLabel,
                  actionText = strings.grantActionLabel,
                  testTag = "wizard_accessibility_btn",
                  onClick = {
                    try {
                      context.startActivity(
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                      )
                    } catch (_: Throwable) {}
                  },
                )
              }
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isAccessibilityEnabled) {
                item {
                  Card(
                    shape = RoundedCornerShape(16.dp),
                    colors =
                      CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                      ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                  ) {
                    Column(
                      modifier = Modifier.fillMaxWidth().padding(14.dp),
                      verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.WarningAmber,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.secondary,
                          modifier = Modifier.size(18.dp),
                        )
                        Text(
                          text = strings.restrictedSettingsTitle,
                          style = MaterialTheme.typography.labelLarge,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                      }
                      Text(
                        text = strings.restrictedSettingsDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                      FilledTonalButton(
                        onClick = {
                          try {
                            context.startActivity(
                              Intent(
                                  Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                  Uri.parse("package:${context.packageName}"),
                                )
                                .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                            )
                          } catch (_: Throwable) {}
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("wizard_app_info_btn"),
                      ) {
                        Text(strings.openAppInfoBtn)
                      }
                    }
                  }
                }
              }
              item {
                WizardPermissionCard(
                  icon = Icons.Filled.BatteryChargingFull,
                  title = strings.batteryOptTitle,
                  subtitle = strings.batteryOptDesc,
                  granted = isBatteryUnrestricted,
                  grantedText = strings.grantedLabel,
                  actionText = strings.grantActionLabel,
                  testTag = "wizard_battery_btn",
                  onClick = {
                    try {
                      val intent =
                        if (!isBatteryUnrestricted) {
                          Intent(
                            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:${context.packageName}"),
                          )
                        } else {
                          Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                      context.startActivity(intent)
                    } catch (_: Throwable) {
                      try {
                        context.startActivity(
                          Intent(
                              Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                              Uri.parse("package:${context.packageName}"),
                            )
                            .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                        )
                      } catch (_: Throwable) {}
                    }
                  },
                )
              }
            }

            2 -> {
              item {
                WizardStepHeader(
                  icon = Icons.Filled.PhoneAndroid,
                  title = strings.wizardOemTitle,
                  subtitle = strings.wizardOemDesc,
                )
              }
              item {
                Card(
                  shape = RoundedCornerShape(20.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Text(
                      text = "${strings.oemDetectedPrefix} ${detectedBrand.displayName} (${oemGuide.osSkin})",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.SemiBold,
                    )
                    oemSteps.forEach { line ->
                      Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                    Spacer(Modifier.height(4.dp))
                    Button(
                      onClick = { OemHelper.openOemAutoStartSettings(context, detectedBrand) },
                      modifier =
                        Modifier.fillMaxWidth()
                          .minimumInteractiveComponentSize()
                          .testTag("wizard_open_oem_btn"),
                    ) {
                      Text(strings.oemOpenManagerBtn)
                    }
                  }
                }
              }
            }

            else -> {
              item {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(84.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.CheckCircle,
                      contentDescription = strings.wizardReadyTitle,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(46.dp),
                    )
                  }
                  Text(
                    text = strings.wizardReadyTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                  )
                  Text(
                    text = strings.wizardReadyDesc,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )
                  FilledTonalButton(
                    onClick = onTestLed,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("wizard_test_led_btn"),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.PlayArrow,
                      contentDescription = null,
                      modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(strings.wizardTestLedBtn)
                  }
                }
              }
            }
          }
        }
      }

      // Bottom Navigation Row
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (step > 0) {
          OutlinedButton(
            onClick = { step-- },
            modifier =
              Modifier.weight(1f).minimumInteractiveComponentSize().testTag("wizard_back_btn"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(strings.wizardBackBtn)
          }
        }
        Button(
          onClick = {
            if (step < totalSteps - 1) step++ else onComplete()
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .testTag(if (step < totalSteps - 1) "wizard_next_btn" else "wizard_finish_btn"),
        ) {
          Text(if (step < totalSteps - 1) strings.wizardNextBtn else strings.wizardFinishBtn)
          if (step < totalSteps - 1) {
            Spacer(Modifier.width(6.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WizardStepHeader(icon: ImageVector, title: String, subtitle: String) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Box(
      modifier =
        Modifier.size(48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.primary,
      )
    }
    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun WizardFeatureCard(icon: ImageVector, tint: Color, text: String) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier.size(40.dp).clip(CircleShape).background(tint.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint)
      }
      Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun WizardPermissionCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  granted: Boolean,
  grantedText: String,
  actionText: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        width = 1.dp,
        color = if (granted) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline,
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(42.dp)
            .clip(CircleShape)
            .background(
              if (granted) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceVariant
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (granted) Icons.Filled.CheckCircle else icon,
          contentDescription = title,
          tint =
            if (granted) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (granted) {
        Text(
          text = grantedText,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold,
        )
      } else {
        FilledTonalButton(
          onClick = onClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag(testTag),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        ) {
          Text(actionText, style = MaterialTheme.typography.labelMedium)
        }
      }
    }
  }
}

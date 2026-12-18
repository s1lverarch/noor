package com.s1lverarch.noor.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.s1lverarch.noor.R
import com.s1lverarch.noor.data.local.QuranSeedData
import com.s1lverarch.noor.data.local.UserPreferencesState
import com.s1lverarch.noor.ui.components.LiquidGlassCard
import com.s1lverarch.noor.ui.components.LiquidGlassPill
import com.s1lverarch.noor.ui.theme.AmiriFontFamily
import com.s1lverarch.noor.ui.theme.LocalNoorGlass

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasbihScreen(
  prefs: UserPreferencesState,
  onIncrement: (onCycleComplete: () -> Unit) -> Unit,
  onReset: () -> Unit,
  onSetTarget: (Int) -> Unit,
  onSelectDhikr: (String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalNoorGlass.current
  val haptic = LocalHapticFeedback.current
  var isPressed by remember { mutableStateOf(false) }
  var showCustomDialog by remember { mutableStateOf(false) }
  var customInput by remember { mutableStateOf(prefs.customDhikrText) }

  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.95f else 1.0f,
      animationSpec = spring(stiffness = 500f),
      label = "tasbihScale",
    )

  val activePreset =
    QuranSeedData.dhikrPresets.find { it.id == prefs.selectedDhikrId }
      ?: QuranSeedData.dhikrPresets.first()
  val dhikrArabic =
    if (prefs.selectedDhikrId == "custom" && prefs.customDhikrText.isNotBlank()) {
      prefs.customDhikrText
    } else {
      activePreset.arabic
    }
  val dhikrTranslit =
    if (prefs.selectedDhikrId == "custom") "Custom Dhikr" else activePreset.transliteration

  val progress =
    if (prefs.tasbihTarget > 0) {
      (prefs.tasbihCount.toFloat() / prefs.tasbihTarget.toFloat()).coerceIn(0f, 1f)
    } else {
      (prefs.tasbihCount % 33) / 33f
    }
  val animatedProgress by
    animateFloatAsState(targetValue = progress, animationSpec = spring(), label = "tasbihArc")

  val primaryColor = MaterialTheme.colorScheme.primary

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 580.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.tasbih_title),
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
        )
        LiquidGlassPill(
          text = stringResource(R.string.total_dhikr, prefs.tasbihDailyTotal),
          accentColor = glass.goldAccent,
        )
      }

      // Dhikr Presets
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        QuranSeedData.dhikrPresets.forEach { preset ->
          FilterChip(
            selected = prefs.selectedDhikrId == preset.id,
            onClick = { onSelectDhikr(preset.id, "") },
            label = { Text(preset.transliteration) },
          )
        }
        FilterChip(
          selected = prefs.selectedDhikrId == "custom",
          onClick = { showCustomDialog = true },
          label = { Text("Custom") },
          leadingIcon = {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          },
        )
      }

      // Main Interactive Tasbih Ring Card
      LiquidGlassCard(
        modifier = Modifier.fillMaxWidth().testTag("tasbih_counter_card"),
        cornerRadius = 32.dp,
        elevated = true,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = dhikrArabic,
            fontFamily = AmiriFontFamily,
            fontSize = 32.sp,
            color = glass.goldAccent,
            textAlign = TextAlign.Center,
          )
          Text(
            text = dhikrTranslit,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Spacer(modifier = Modifier.height(22.dp))

          Box(
            modifier =
              Modifier.size(230.dp)
                .scale(scale)
                .clip(CircleShape)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                ) {
                  isPressed = true
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onIncrement {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  }
                  isPressed = false
                }
                .testTag("tasbih_tap_button"),
            contentAlignment = Alignment.Center,
          ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
              drawCircle(
                color = primaryColor.copy(alpha = 0.14f),
                style = Stroke(width = 16.dp.toPx()),
              )
              drawArc(
                color = glass.goldAccent,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round),
              )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = prefs.tasbihCount.toString(),
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text =
                  if (prefs.tasbihTarget > 0) "/ ${prefs.tasbihTarget}"
                  else "∞",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.tap_to_count),
                style = MaterialTheme.typography.labelMedium,
                color = primaryColor,
              )
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(33, 99, 100, 0).forEach { target ->
                FilterChip(
                  selected = prefs.tasbihTarget == target,
                  onClick = { onSetTarget(target) },
                  label = { Text(if (target == 0) "∞" else "$target") },
                )
              }
            }
            IconButton(
              onClick = onReset,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("tasbih_reset_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = stringResource(R.string.reset_counter),
              )
            }
          }
        }
      }
    }
  }

  if (showCustomDialog) {
    AlertDialog(
      onDismissRequest = { showCustomDialog = false },
      title = { Text("Custom Dhikr") },
      text = {
        OutlinedTextField(
          value = customInput,
          onValueChange = { customInput = it },
          label = { Text("Arabic or transliteration") },
          singleLine = true,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (customInput.isNotBlank()) {
              onSelectDhikr("custom", customInput.trim())
            }
            showCustomDialog = false
          }
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showCustomDialog = false }) { Text("Cancel") }
      },
    )
  }
}

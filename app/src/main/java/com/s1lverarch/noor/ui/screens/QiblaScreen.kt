package com.s1lverarch.noor.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.s1lverarch.noor.R
import com.s1lverarch.noor.data.local.UserPreferencesState
import com.s1lverarch.noor.domain.prayer.PrayerTimeCalculator
import com.s1lverarch.noor.domain.qibla.CompassReading
import com.s1lverarch.noor.ui.components.LiquidGlassCard
import com.s1lverarch.noor.ui.components.LiquidGlassPill
import com.s1lverarch.noor.ui.theme.LocalNoorGlass
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
  prefs: UserPreferencesState,
  compassReading: CompassReading,
  modifier: Modifier = Modifier,
) {
  val glass = LocalNoorGlass.current
  val haptic = LocalHapticFeedback.current

  val qiblaBearing =
    remember(prefs.latitude, prefs.longitude) {
      PrayerTimeCalculator.calculateQiblaBearing(prefs.latitude, prefs.longitude).toFloat()
    }
  val distanceKm =
    remember(prefs.latitude, prefs.longitude) {
      PrayerTimeCalculator.distanceToKaabaKm(prefs.latitude, prefs.longitude).roundToInt()
    }

  val relativeAngle =
    if (compassReading.isAvailable) {
      ((qiblaBearing - compassReading.azimuthDegrees + 540f) % 360f) - 180f
    } else {
      qiblaBearing
    }
  val isAligned = compassReading.isAvailable && abs(relativeAngle) <= 2.5f

  var wasAligned by remember { mutableStateOf(false) }
  LaunchedEffect(isAligned) {
    if (isAligned && !wasAligned) {
      haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    wasAligned = isAligned
  }

  val animatedDialRotation by
    animateFloatAsState(
      targetValue = if (compassReading.isAvailable) -compassReading.azimuthDegrees else 0f,
      animationSpec = spring(stiffness = 180f, dampingRatio = 0.85f),
      label = "compassDialRotation",
    )

  val primaryColor = MaterialTheme.colorScheme.primary
  val onSurfaceColor = MaterialTheme.colorScheme.onSurface
  val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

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
      Text(
        text = stringResource(R.string.qibla_title),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth(),
      )

      LiquidGlassCard(
        modifier = Modifier.fillMaxWidth().testTag("qibla_compass_card"),
        cornerRadius = 32.dp,
        elevated = true,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          if (isAligned) {
            LiquidGlassPill(
              text = stringResource(R.string.qibla_aligned),
              accentColor = glass.goldAccent,
            )
          } else {
            LiquidGlassPill(
              text =
                "${qiblaBearing.roundToInt()}° ${PrayerTimeCalculator.cardinalDirection(qiblaBearing.toDouble())}",
              accentColor = primaryColor,
            )
          }

          Spacer(modifier = Modifier.height(20.dp))

          Box(
            modifier = Modifier.fillMaxWidth(0.84f).aspectRatio(1f),
            contentAlignment = Alignment.Center,
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val center = Offset(size.width / 2f, size.height / 2f)
              val radius = size.minDimension / 2f - 12.dp.toPx()

              // Outer Liquid Glass glow ring
              drawCircle(
                color =
                  if (isAligned) glass.goldAccent.copy(alpha = 0.65f)
                  else primaryColor.copy(alpha = 0.28f),
                radius = radius,
                center = center,
                style = Stroke(width = if (isAligned) 5.dp.toPx() else 2.5.dp.toPx()),
              )

              // Rotating Compass Rose + Qibla Needle
              rotate(degrees = animatedDialRotation, pivot = center) {
                for (deg in 0 until 360 step 15) {
                  val rad = Math.toRadians(deg.toDouble() - 90.0)
                  val isCardinal = deg % 90 == 0
                  val innerR = radius - if (isCardinal) 18.dp.toPx() else 10.dp.toPx()
                  val start =
                    Offset(
                      center.x + (innerR * cos(rad)).toFloat(),
                      center.y + (innerR * sin(rad)).toFloat(),
                    )
                  val end =
                    Offset(
                      center.x + (radius * cos(rad)).toFloat(),
                      center.y + (radius * sin(rad)).toFloat(),
                    )
                  drawLine(
                    color =
                      if (deg == 0) glass.goldAccent
                      else mutedColor.copy(alpha = if (isCardinal) 0.7f else 0.35f),
                    start = start,
                    end = end,
                    strokeWidth = if (isCardinal) 3.dp.toPx() else 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                  )
                }

                // Qibla Kaaba Pointer Arrow at qiblaBearing
                rotate(degrees = qiblaBearing, pivot = center) {
                  val tipY = center.y - radius + 22.dp.toPx()
                  val baseY = center.y + radius * 0.35f
                  val arrowPath =
                    Path().apply {
                      moveTo(center.x, tipY)
                      lineTo(center.x - 14.dp.toPx(), center.y - 10.dp.toPx())
                      lineTo(center.x, center.y - 22.dp.toPx())
                      lineTo(center.x + 14.dp.toPx(), center.y - 10.dp.toPx())
                      close()
                    }
                  drawPath(path = arrowPath, color = glass.goldAccent)

                  drawLine(
                    color = glass.goldAccent.copy(alpha = 0.7f),
                    start = Offset(center.x, center.y - 20.dp.toPx()),
                    end = Offset(center.x, baseY),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                  )

                  // Stylized Kaaba cube marker near tip
                  val cubeSize = 18.dp.toPx()
                  drawRect(
                    color = Color(0xFF141414),
                    topLeft = Offset(center.x - cubeSize / 2f, tipY - cubeSize - 6.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(cubeSize, cubeSize),
                  )
                  drawRect(
                    color = glass.goldAccent,
                    topLeft = Offset(center.x - cubeSize / 2f, tipY - cubeSize - 2.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(cubeSize, 3.dp.toPx()),
                  )
                }
              }

              // Fixed device top reference tick
              drawLine(
                color = onSurfaceColor.copy(alpha = 0.8f),
                start = Offset(center.x, center.y - radius - 10.dp.toPx()),
                end = Offset(center.x, center.y - radius + 6.dp.toPx()),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
              )

              // Center hub
              drawCircle(color = primaryColor, radius = 8.dp.toPx(), center = center)
              drawCircle(color = glass.goldAccent, radius = 4.dp.toPx(), center = center)
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          Text(
            text = stringResource(R.string.qibla_bearing, qiblaBearing.roundToInt()),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = stringResource(R.string.distance_to_makkah, distanceKm),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (!compassReading.isAvailable) {
        LiquidGlassCard(cornerRadius = 18.dp) {
          Text(
            text = stringResource(R.string.sensor_unavailable),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(14.dp),
          )
        }
      } else if (compassReading.needsCalibration) {
        LiquidGlassCard(cornerRadius = 18.dp) {
          Text(
            text = stringResource(R.string.calibrate_compass),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = glass.goldAccent,
            modifier = Modifier.fillMaxWidth().padding(14.dp),
          )
        }
      }
    }
  }
}

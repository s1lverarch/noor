package com.s1lverarch.noor.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.s1lverarch.noor.domain.model.ThemeMode

@Immutable
data class NoorGlassColors(
  val isDark: Boolean,
  val backdropStart: Color,
  val backdropMid: Color,
  val backdropEnd: Color,
  val glassFill: Color,
  val glassFillElevated: Color,
  val glassStrokeStart: Color,
  val glassStrokeEnd: Color,
  val accent: Color,
  val accentSecondary: Color,
  val textMuted: Color,
)

val LocalNoorGlass = staticCompositionLocalOf { darkGlassColors() }

val NoorShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

private val NoorDarkColorScheme =
  darkColorScheme(
    primary = LilacSoft,
    onPrimary = MarineAbyss,
    primaryContainer = MarineElevated,
    onPrimaryContainer = GoldSoft,
    secondary = LilacBright,
    onSecondary = MarineAbyss,
    secondaryContainer = MarineDeep,
    onSecondaryContainer = GoldSoft,
    tertiary = GoldWarm,
    background = MarineAbyss,
    onBackground = GoldSoft,
    surface = MarineDeep,
    onSurface = GoldSoft,
    surfaceVariant = MarineElevated,
    onSurfaceVariant = GoldWarm,
    error = CoralAlert,
    onError = MarineAbyss,
  )

private val NoorLightColorScheme =
  lightColorScheme(
    primary = PurpleRich,
    onPrimary = Color.White,
    primaryContainer = LilacSoft.copy(alpha = 0.18f),
    onPrimaryContainer = PurpleDeep,
    secondary = PurpleDeep,
    onSecondary = Color.White,
    secondaryContainer = LilacMist,
    onSecondaryContainer = PurpleDeep,
    tertiary = GoldBronze,
    background = LilacMist,
    onBackground = PurpleDeep,
    surface = LilacSurface,
    onSurface = PurpleDeep,
    surfaceVariant = LilacMist,
    onSurfaceVariant = GoldBronze,
    error = CoralAlert,
    onError = Color.White,
  )

private fun darkGlassColors() =
  NoorGlassColors(
    isDark = true,
    backdropStart = MarineAbyss,
    backdropMid = MarineDeep,
    backdropEnd = MarineAbyss,
    glassFill = Color.White.copy(alpha = 0.05f),
    glassFillElevated = Color.White.copy(alpha = 0.10f),
    glassStrokeStart = LilacSoft.copy(alpha = 0.45f),
    glassStrokeEnd = Color.White.copy(alpha = 0.10f),
    accent = LilacSoft,
    accentSecondary = LilacBright,
    textMuted = GoldWarm,
  )

private fun lightGlassColors() =
  NoorGlassColors(
    isDark = false,
    backdropStart = LilacMist,
    backdropMid = LilacSurface,
    backdropEnd = LilacMist,
    glassFill = Color.White.copy(alpha = 0.28f),
    glassFillElevated = Color.White.copy(alpha = 0.55f),
    glassStrokeStart = PurpleRich.copy(alpha = 0.45f),
    glassStrokeEnd = Color(0xFF3C1E5A).copy(alpha = 0.12f),
    accent = PurpleRich,
    accentSecondary = PurpleDeep,
    textMuted = GoldBronze,
  )

@Composable
fun NoorTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  dynamicColor: Boolean = false,
  uiScale: Float = 0.9f,
  textScale: Float = 1f,
  arabicFace: Boolean = false,
  content: @Composable () -> Unit,
) {
  val darkTheme =
    when (themeMode) {
      ThemeMode.DARK -> true
      ThemeMode.LIGHT -> false
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  val context = LocalContext.current
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      darkTheme -> NoorDarkColorScheme
      else -> NoorLightColorScheme
    }

  val glassColors = remember(darkTheme) { if (darkTheme) darkGlassColors() else lightGlassColors() }

  val baseDensity = LocalDensity.current
  val scaledDensity =
    remember(baseDensity, uiScale, textScale) {
      val clampedScale = uiScale.coerceIn(0.75f, 1.15f)
      Density(
        density = baseDensity.density * clampedScale,
        fontScale = (baseDensity.fontScale * textScale).coerceIn(0.8f, 1.4f),
      )
    }

  CompositionLocalProvider(
    LocalNoorGlass provides glassColors,
    LocalDensity provides scaledDensity,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = buildNoorTypography(if (arabicFace) AmiriFontFamily else OutfitFontFamily),
      shapes = NoorShapes,
      content = content,
    )
  }
}

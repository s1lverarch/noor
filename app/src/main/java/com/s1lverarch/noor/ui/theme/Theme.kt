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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.s1lverarch.noor.domain.model.ThemeMode
import androidx.compose.ui.text.font.FontFamily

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
  val goldAccent: Color,
  val lilacAccent: Color,
  val emeraldAccent: Color,
)

val LocalNoorGlass =
  staticCompositionLocalOf {
    NoorGlassColors(
      isDark = true,
      backdropStart = MarineAbyss,
      backdropMid = MarineDeep,
      backdropEnd = PurpleDeep.copy(alpha = 0.60f),
      glassFill = MarineElevated.copy(alpha = 0.55f),
      glassFillElevated = MarineElevated.copy(alpha = 0.78f),
      glassStrokeStart = LilacSoft.copy(alpha = 0.36f),
      glassStrokeEnd = GoldWarm.copy(alpha = 0.20f),
      goldAccent = GoldWarm,
      lilacAccent = LilacSoft,
      emeraldAccent = LilacSoft,
    )
  }

val NoorShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(999.dp),
  )

private val NoorDarkColorScheme =
  darkColorScheme(
    primary = LilacSoft,
    onPrimary = MarineAbyss,
    primaryContainer = PurpleDeep,
    onPrimaryContainer = Color.White,
    secondary = GoldWarm,
    onSecondary = MarineAbyss,
    secondaryContainer = MarineElevated,
    onSecondaryContainer = Color.White,
    tertiary = LilacBright,
    onTertiary = MarineAbyss,
    background = MarineAbyss,
    onBackground = Color.White,
    surface = MarineDeep,
    onSurface = Color.White,
    surfaceVariant = MarineElevated,
    onSurfaceVariant = Color.White,
    error = CoralAlert,
    onError = MarineAbyss,
  )

private val NoorLightColorScheme =
  lightColorScheme(
    primary = PurpleRich,
    onPrimary = Color.White,
    primaryContainer = LilacSoft.copy(alpha = 0.45f),
    onPrimaryContainer = PurpleDeep,
    secondary = GoldBronze,
    onSecondary = Color.White,
    secondaryContainer = GoldSoft.copy(alpha = 0.55f),
    onSecondaryContainer = PurpleDeep,
    tertiary = PurpleDeep,
    onTertiary = Color.White,
    background = LilacMist,
    onBackground = PurpleDeep,
    surface = LilacSurface,
    onSurface = PurpleDeep,
    surfaceVariant = LilacSoft.copy(alpha = 0.25f),
    onSurfaceVariant = PurpleDeep,
    error = CoralAlert,
    onError = Color.White,
  )

@Composable
fun NoorTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  dynamicColor: Boolean = false,
  uiScale: Float = 0.9f,
  textScale: Float = 1f,
  arabicFace: Boolean = false,
  blurLevel: String = "medium",
  glassOpacity: Float = 0.6f,
  accentArgb: Int = 0xFF8839EF.toInt(),
  content: @Composable () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val darkTheme =
    when (themeMode) {
      ThemeMode.DARK -> true
      ThemeMode.LIGHT -> false
      ThemeMode.SYSTEM -> systemDark
    }

  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> NoorDarkColorScheme
      else -> NoorLightColorScheme
    }

  val glassColors =
    if (darkTheme) {
      NoorGlassColors(
        isDark = true,
        backdropStart = MarineAbyss,
        backdropMid = MarineDeep,
        backdropEnd = PurpleDeep.copy(alpha = 0.65f),
        glassFill = MarineElevated.copy(alpha = 0.52f),
        glassFillElevated = MarineElevated.copy(alpha = 0.76f),
        glassStrokeStart = LilacSoft.copy(alpha = 0.36f),
        glassStrokeEnd = GoldWarm.copy(alpha = 0.20f),
        goldAccent = GoldWarm,
        lilacAccent = LilacSoft,
        emeraldAccent = LilacSoft,
      )
    } else {
      NoorGlassColors(
        isDark = false,
        backdropStart = LilacMist,
        backdropMid = LilacSoft.copy(alpha = 0.30f),
        backdropEnd = GoldSoft.copy(alpha = 0.35f),
        glassFill = LilacSurface.copy(alpha = 0.72f),
        glassFillElevated = Color.White.copy(alpha = 0.88f),
        glassStrokeStart = PurpleRich.copy(alpha = 0.25f),
        glassStrokeEnd = GoldBronze.copy(alpha = 0.25f),
        goldAccent = GoldBronze,
        lilacAccent = PurpleRich,
        emeraldAccent = PurpleRich,
      )
    }

  CompositionLocalProvider(
    LocalNoorGlass provides glassColors,
    LocalGlassSettings provides GlassSettings.from(blurLevel, glassOpacity, accentArgb),
  ) {
    val base = LocalDensity.current
    // Smaller UI: scale density so every dp, icon and sp shrinks together.
    CompositionLocalProvider(
      LocalDensity provides Density(base.density * uiScale, base.fontScale * textScale),
    ) {
      MaterialTheme(
        colorScheme = colorScheme,
        typography = buildNoorTypography(if (arabicFace) ArabicFontFamily else OutfitFontFamily),
        shapes = NoorShapes,
      ) {
        androidx.compose.runtime.CompositionLocalProvider(
          androidx.compose.material3.LocalContentColor provides if (darkTheme) Color.White else colorScheme.onBackground,
          content = content,
        )
      }
    }
  }
}

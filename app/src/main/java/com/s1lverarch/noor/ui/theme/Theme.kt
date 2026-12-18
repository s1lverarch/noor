package com.s1lverarch.noor.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.s1lverarch.noor.data.local.ArabicFontFace
import com.s1lverarch.noor.data.local.ThemeMode

private val DarkColorScheme = darkColorScheme(
  primary = LilacSoft,
  onPrimary = MarineAbyss,
  primaryContainer = EmeraldDeep,
  onPrimaryContainer = LilacBright,
  secondary = LilacBright,
  onSecondary = MarineAbyss,
  secondaryContainer = EmeraldMid,
  onSecondaryContainer = LilacMist,
  tertiary = GoldWarm,
  onTertiary = MarineAbyss,
  background = MarineAbyss,
  onBackground = SandLight,
  surface = MarineSurface,
  onSurface = SandLight,
  surfaceVariant = EmeraldDeep,
  onSurfaceVariant = SandMuted,
  outline = GoldBronze,
  outlineVariant = EmeraldMid,
  error = Color(0xFFFF8A80),
  onError = Color(0xFF3E0907),
)

private val LightColorScheme = lightColorScheme(
  primary = PurpleRich,
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = LilacMist,
  onPrimaryContainer = PurpleDeep,
  secondary = PurpleDeep,
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFEDE4FA),
  onSecondaryContainer = PurpleDeep,
  tertiary = GoldBronze,
  onTertiary = Color(0xFFFFFFFF),
  background = LilacMist,
  onBackground = InkDark,
  surface = LightGlassSurface,
  onSurface = InkDark,
  surfaceVariant = Color(0xFFE9E0F6),
  onSurfaceVariant = InkMuted,
  outline = GoldBronze,
  outlineVariant = Color(0xFFD5C8E8),
  error = Color(0xFFB3261E),
  onError = Color(0xFFFFFFFF),
)

private val NoorShapes = Shapes(
  extraSmall = RoundedCornerShape(10.dp),
  small = RoundedCornerShape(14.dp),
  medium = RoundedCornerShape(20.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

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
  val goldAccent: Color,
  val textMuted: Color,
)

val LocalNoorGlass = staticCompositionLocalOf {
  darkGlassColors()
}

fun darkGlassColors(): NoorGlassColors = NoorGlassColors(
  isDark = true,
  backdropStart = MarineAbyss,
  backdropMid = Color(0xFF0B0910),
  backdropEnd = Color(0xFF1A1424),
  glassFill = Color(0x2E1A1424),
  glassFillElevated = Color(0x40261D36),
  glassStrokeStart = Color(0x99F865FF),
  glassStrokeEnd = Color(0x66C26BFF),
  accent = LilacSoft,
  accentSecondary = LilacBright,
  goldAccent = GoldWarm,
  textMuted = GoldWarm,
)

fun lightGlassColors(): NoorGlassColors = NoorGlassColors(
  isDark = false,
  backdropStart = LilacMist,
  backdropMid = Color(0xFFEAE2F6),
  backdropEnd = Color(0xFFDED2F0),
  glassFill = Color(0xB3FCF9FF),
  glassFillElevated = Color(0xD9FFFFFF),
  glassStrokeStart = Color(0x888839EF),
  glassStrokeEnd = Color(0x556A1BD1),
  accent = PurpleRich,
  accentSecondary = PurpleDeep,
  goldAccent = GoldBronze,
  textMuted = GoldBronze,
)

@Composable
fun NoorTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  dynamicColor: Boolean = false,
  uiScale: Float = 1f,
  textScale: Float = 1f,
  arabicFace: ArabicFontFace = ArabicFontFace.BALOO_BHAIJAAN_2,
  content: @Composable () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val darkTheme = when (themeMode) {
    ThemeMode.SYSTEM -> systemDark
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
  }

  val context = LocalContext.current
  val colorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      if (darkTheme) {
        androidx.compose.material3.dynamicDarkColorScheme(context)
      } else {
        androidx.compose.material3.dynamicLightColorScheme(context)
      }
    }
    darkTheme -> DarkColorScheme
    else -> LightColorScheme
  }

  val glassColors = if (darkTheme) darkGlassColors() else lightGlassColors()
  val typography = noorTypography(
    scale = textScale.coerceIn(0.8f, 1.4f),
    arabicFace = arabicFace,
  )

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val barColor = glassColors.backdropStart.toArgb()
      @Suppress("DEPRECATION")
      run {
        window.statusBarColor = barColor
        window.navigationBarColor = barColor
      }
      val controller = WindowCompat.getInsetsController(window, view)
      controller.isAppearanceLightStatusBars = !darkTheme
      controller.isAppearanceLightNavigationBars = !darkTheme
    }
  }

  CompositionLocalProvider(LocalNoorGlass provides glassColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = NoorShapes,
      content = content,
    )
  }
}

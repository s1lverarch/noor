package com.s1lverarch.noor.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.s1lverarch.noor.R

val AmiriFontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal))

/** Arabic UI font: Baloo Bhaijaan 2 (covers Arabic, Persian and Urdu letters). */
val ArabicFontFamily = FontFamily(Font(R.font.baloo_bhaijaan2_regular, FontWeight.Normal))
val OutfitFontFamily = FontFamily(Font(R.font.comfortaa_regular, FontWeight.Normal))
val JakartaFontFamily = FontFamily(Font(R.font.comfortaa_regular, FontWeight.Normal))

fun buildNoorTypography(latin: FontFamily): Typography =
  Typography(
    displayLarge =
      TextStyle(
        fontFamily = latin,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        lineHeight = 54.sp,
        letterSpacing = (-0.5).sp,
      ),
    displayMedium =
      TextStyle(
        fontFamily = latin,
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
      ),
    headlineMedium =
      TextStyle(
        fontFamily = latin,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = latin,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = latin,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = latin,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = latin,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = latin,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
      ),
  )

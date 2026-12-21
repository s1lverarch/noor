/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Glass settings: blur power, panel opacity, and accent colour, chosen in Settings.
 */
package com.s1lverarch.noor.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class GlassSettings(val blurDp: Float, val fillAlpha: Float, val accent: Color) {
    companion object {
        /** Medium blur is the default. */
        fun blurFor(level: String): Float = when (level) {
            "low" -> 8f
            "high" -> 32f
            else -> 18f
        }

        fun from(level: String, opacity: Float, accentArgb: Int) = GlassSettings(
            blurDp = blurFor(level),
            fillAlpha = opacity.coerceIn(0.2f, 1f),
            accent = Color(accentArgb),
        )
    }
}

/** Default: medium blur, 60% opacity, purple accent. */
val LocalGlassSettings = staticCompositionLocalOf {
    GlassSettings(blurDp = 18f, fillAlpha = 0.6f, accent = Color(0xFF8839EF))
}

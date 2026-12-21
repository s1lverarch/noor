/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Shim: the few Square theme symbols the ported glass code still reads.
 * Added for Noor; not part of the Square source.
 */
package com.s1lverarch.noor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Colour override for a surface whose ink is chosen by what is behind it. */
val LocalInkOverride = compositionLocalOf<Color?> { null }

/** True when the page is light. */
val LocalLightTheme = staticCompositionLocalOf { false }

/** Text and icon colour: the override if set, otherwise the scheme's onSurface. */
val Ink: Color
    @Composable get() = LocalInkOverride.current ?: MaterialTheme.colorScheme.onSurface

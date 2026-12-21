/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Motion system translated from the Hyprland animation config the designer supplied.
 * Hyprland bezier curves -> CubicBezierEasing. Hyprland "speed" units -> milliseconds
 * (speed 6 = 600 ms, speed 4 = 400 ms). The "easy" spring -> a Compose spring.
 */
package com.s1lverarch.noor.ui.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically

object NoorMotion {
    // ── Curves (from hl.curve) ──────────────────────────────────────
    val EaseOutExpo: Easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
    val EaseInOutQuart: Easing = CubicBezierEasing(0.76f, 0f, 0.24f, 1f)
    val EaseOutBack: Easing = CubicBezierEasing(0.34f, 1.3f, 0.64f, 1f)
    val SmoothFade: Easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
    val Scratchpad: Easing = CubicBezierEasing(0.4f, 0f, 0.1f, 1f)

    // ── Spring (hl.curve "easy"): stiffness 220, dampening 26, mass 1 ──
    // damping ratio = 26 / (2 * sqrt(220 * 1)) ≈ 0.88
    val Easy: SpringSpec<Float> = spring(dampingRatio = 0.88f, stiffness = 220f)

    // ── Durations (speed 6 = 600 ms, speed 4 = 400 ms) ─────────────
    private const val SLOW = 600
    private const val FAST = 400

    // ── Tab changes (Hyprland "workspaces", style slide) ───────────
    val TabEnter: EnterTransition =
        slideInHorizontally(tween(FAST, easing = EaseOutExpo)) { it / 3 } +
            fadeIn(tween(FAST, easing = SmoothFade))
    val TabExit: ExitTransition =
        slideOutHorizontally(tween(FAST, easing = EaseInOutQuart)) { -it / 4 } +
            fadeOut(tween(FAST, easing = SmoothFade))

    // ── Sheets, dialogs, Settings panels (Hyprland "windows", popin 80%) ──
    val PopIn: EnterTransition =
        scaleIn(tween(FAST, easing = EaseOutBack), initialScale = 0.8f) +
            fadeIn(tween(FAST, easing = SmoothFade))
    val PopOut: ExitTransition =
        scaleOut(tween(FAST, easing = EaseInOutQuart), targetScale = 0.8f) +
            fadeOut(tween(FAST, easing = SmoothFade))

    // ── Layers and overlays (Hyprland "layers", style fade) ────────
    val LayerIn: EnterTransition = fadeIn(tween(SLOW, easing = EaseOutExpo))
    val LayerOut: ExitTransition = fadeOut(tween(FAST, easing = EaseInOutQuart))

    // ── Full-screen overlays such as Mosque TV (Hyprland "specialWorkspace", slidevert) ──
    val OverlayIn: EnterTransition =
        slideInVertically(tween(SLOW, easing = Scratchpad)) { it } +
            fadeIn(tween(FAST, easing = SmoothFade))
    val OverlayOut: ExitTransition =
        slideOutVertically(tween(SLOW, easing = EaseInOutQuart)) { it } +
            fadeOut(tween(FAST, easing = SmoothFade))

    // ── Press feedback: a quick scale-down on touch ────────────────
    const val PressScale = 0.96f
}

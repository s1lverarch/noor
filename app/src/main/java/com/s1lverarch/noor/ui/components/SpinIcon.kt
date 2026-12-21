/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Changed from the Square reference: a spring spin when a dock item is selected.
 */
package com.s1lverarch.noor.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

@Composable
fun SpinIcon(selected: Boolean, content: @Composable () -> Unit) {
  val rotation = remember { Animatable(0f) }
  LaunchedEffect(selected) {
    if (selected) {
      rotation.animateTo(
        targetValue = rotation.value + 360f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
      )
    }
  }
  Box(modifier = Modifier.graphicsLayer { rotationZ = rotation.value }) { content() }
}

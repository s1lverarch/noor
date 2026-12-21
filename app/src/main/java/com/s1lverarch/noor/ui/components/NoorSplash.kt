/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Launch splash: the full splash artwork (pattern and app icon), faded in and out.
 */
package com.s1lverarch.noor.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.s1lverarch.noor.R
import kotlinx.coroutines.delay

@Composable
fun NoorSplash(onFinished: () -> Unit) {
  val fade = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    fade.animateTo(1f, tween(500))
    delay(1600)
    fade.animateTo(0f, tween(350))
    onFinished()
  }

  Image(
    painter = painterResource(id = R.drawable.splash_bg),
    contentDescription = null,
    contentScale = ContentScale.Crop,
    modifier = Modifier.fillMaxSize().graphicsLayer { alpha = fade.value },
  )
}

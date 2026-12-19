package com.s1lverarch.noor.ui.components

import com.s1lverarch.noor.R
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.s1lverarch.noor.media.AudioPlaybackState
import com.s1lverarch.noor.ui.theme.LocalNoorGlass

@Composable
fun NoorAmbientBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalNoorGlass.current
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(glass.backdropStart, glass.backdropMid, glass.backdropEnd)
          )
        )
  ) {
    // Home background: light pattern in light mode, dark pattern in dark mode.
    val isDarkBackdrop = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Image(
      painter =
        painterResource(
          id = if (isDarkBackdrop) R.drawable.bg_home_dark else R.drawable.bg_home_light
        ),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.matchParentSize(),
    )
    // Subtle Islamic Rub el Hizb geometric glow watermark
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width * 0.85f, size.height * 0.16f)
      val radius = size.minDimension * 0.34f
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(glass.goldAccent.copy(alpha = 0.14f), Color.Transparent),
            center = center,
            radius = radius * 1.4f,
          ),
        center = center,
        radius = radius * 1.4f,
      )
      val rectSize = radius * 0.9f
      val topLeft = Offset(center.x - rectSize / 2f, center.y - rectSize / 2f)
      drawRect(
        color = glass.goldAccent.copy(alpha = 0.08f),
        topLeft = topLeft,
        size = androidx.compose.ui.geometry.Size(rectSize, rectSize),
        style = Stroke(width = 1.5.dp.toPx()),
      )
      rotate(degrees = 45f, pivot = center) {
        drawRect(
          color = glass.emeraldAccent.copy(alpha = 0.09f),
          topLeft = topLeft,
          size = androidx.compose.ui.geometry.Size(rectSize, rectSize),
          style = Stroke(width = 1.5.dp.toPx()),
        )
      }
    }
    content()
  }
}

@Composable
fun LiquidGlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 24.dp,
  elevated: Boolean = false,
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalNoorGlass.current
  val shape = RoundedCornerShape(cornerRadius)
  val borderBrush =
    Brush.linearGradient(colors = listOf(glass.glassStrokeStart, glass.glassStrokeEnd))
  val fillColor = if (elevated) glass.glassFillElevated else glass.glassFill

  val clickModifier =
    if (onClick != null) {
      Modifier.clickable(onClick = onClick)
    } else {
      Modifier
    }

  Box(
    modifier =
      modifier
        .clip(shape)
        .background(fillColor)
        .background(
          Brush.verticalGradient(
            colors =
              listOf(
                Color.White.copy(alpha = if (glass.isDark) 0.08f else 0.35f),
                Color.Transparent,
              )
          )
        )
        .border(BorderStroke(1.dp, borderBrush), shape)
        .then(clickModifier),
    content = content,
  )
}

@Composable
fun LiquidGlassPill(
  text: String,
  modifier: Modifier = Modifier,
  accentColor: Color = MaterialTheme.colorScheme.primary,
) {
  val glass = LocalNoorGlass.current
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = accentColor.copy(alpha = if (glass.isDark) 0.22f else 0.14f),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = if (glass.isDark) Color.White else MaterialTheme.colorScheme.onSurface,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    )
  }
}

@Composable
fun FloatingAudioMiniBar(
  audioState: AudioPlaybackState,
  onTogglePlayPause: () -> Unit,
  onCycleSpeed: () -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (!audioState.isVisible) return

  LiquidGlassCard(
    modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    cornerRadius = 20.dp,
    elevated = true,
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = audioState.title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = audioState.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Surface(
          onClick = onCycleSpeed,
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text(
            text = "${audioState.playbackSpeed}x",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }

        IconButton(
          onClick = onTogglePlayPause,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = if (audioState.isPlaying) "Pause" else "Play",
          )
        }

        IconButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(imageVector = Icons.Filled.Close, contentDescription = "Stop audio")
        }
      }

      if (audioState.durationMs > 0L) {
        Spacer(modifier = Modifier.height(6.dp))
        val progress =
          (audioState.currentPositionMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(
            0f,
            1f,
          )
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(50)),
        )
      }
    }
  }
}

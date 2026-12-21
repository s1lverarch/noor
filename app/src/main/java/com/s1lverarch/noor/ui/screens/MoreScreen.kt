/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * "More" hub: frosted liquid-glass Hijri calendar (Google/Proton ICS sync),
 * Qibla & Mosque TV shortcuts, and Sunnah / Makkah Live feeds below.
 */
package com.s1lverarch.noor.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.s1lverarch.noor.ui.components.GlassHijriCalendarCard
import com.s1lverarch.noor.ui.theme.LocalGlassSettings
import com.s1lverarch.noor.ui.theme.LocalNoorGlass

@Composable
fun MoreScreen(
  onOpenQibla: () -> Unit,
  onOpenLive: () -> Unit,
  onOpenMosqueTv: () -> Unit,
) {
  val context = LocalContext.current
  val glass = LocalGlassSettings.current
  val noorGlass = LocalNoorGlass.current

  fun openStream(url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Text(
        text = "More",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }

    item {
      GlassHijriCalendarCard()
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Live Broadcasts",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
        )

        GlassStreamTile(
          title = "Makkah Live",
          subtitle = "Masjid al-Haram — 24/7 Haramain stream",
          badge = "LIVE",
          accent = glass.accent,
          glassFill = noorGlass.glassFillElevated,
          borderStart = noorGlass.glassStrokeStart,
          borderEnd = noorGlass.glassStrokeEnd,
          onClick = { openStream("https://www.youtube.com/watch?v=live_makkah") },
        )

        GlassStreamTile(
          title = "Sunnah Live",
          subtitle = "Al-Masjid an-Nabawi (Madinah) — 24/7 stream",
          badge = "LIVE",
          accent = glass.accent,
          glassFill = noorGlass.glassFillElevated,
          borderStart = noorGlass.glassStrokeStart,
          borderEnd = noorGlass.glassStrokeEnd,
          onClick = { openStream("https://www.youtube.com/watch?v=live_madinah") },
        )
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        GlassActionChip(
          label = "Qibla",
          icon = Icons.Default.Explore,
          onClick = onOpenQibla,
          modifier = Modifier.weight(1f),
        )
        GlassActionChip(
          label = "Live Hub",
          icon = Icons.Default.LiveTv,
          onClick = onOpenLive,
          modifier = Modifier.weight(1f),
        )
        GlassActionChip(
          label = "Mosque TV",
          icon = Icons.Default.Tv,
          onClick = onOpenMosqueTv,
          modifier = Modifier.weight(1f),
        )
      }
    }

    item { Spacer(Modifier.height(84.dp)) }
  }
}

@Composable
private fun GlassStreamTile(
  title: String,
  subtitle: String,
  badge: String,
  accent: Color,
  glassFill: Color,
  borderStart: Color,
  borderEnd: Color,
  onClick: () -> Unit,
) {
  val shape = RoundedCornerShape(22.dp)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(shape)
      .background(
        Brush.horizontalGradient(
          listOf(
            glassFill.copy(alpha = 0.65f),
            accent.copy(alpha = 0.14f),
          ),
        ),
      )
      .border(1.dp, Brush.linearGradient(listOf(borderStart, borderEnd)), shape)
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(accent.copy(alpha = 0.25f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
          Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
      )
    }
    Icon(
      imageVector = Icons.AutoMirrored.Filled.OpenInNew,
      contentDescription = "Open $title",
      tint = accent,
      modifier = Modifier.size(20.dp),
    )
  }
}

@Composable
private fun GlassActionChip(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalGlassSettings.current
  val noorGlass = LocalNoorGlass.current
  val shape = RoundedCornerShape(18.dp)

  Row(
    modifier = modifier
      .clip(shape)
      .background(noorGlass.glassFillElevated.copy(alpha = 0.55f))
      .border(1.dp, glass.accent.copy(alpha = 0.35f), shape)
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = glass.accent, modifier = Modifier.size(18.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
    )
  }
}

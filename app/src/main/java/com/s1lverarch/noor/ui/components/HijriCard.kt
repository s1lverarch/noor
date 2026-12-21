/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Hijri date card with the next Islamic events.
 */
package com.s1lverarch.noor.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.s1lverarch.noor.domain.HijriCalendar
import java.util.Locale

@Composable
fun HijriCard(modifier: Modifier = Modifier) {
  val today = remember { HijriCalendar.todayText() }
  val upcoming = remember { HijriCalendar.upcoming(3) }
  val isArabic = Locale.getDefault().language == "ar"
  Column(modifier = modifier) {
    Text("Hijri calendar", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
    Text(today, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
    Spacer(Modifier.height(8.dp))
    upcoming.forEach { u ->
      val name = if (isArabic) u.event.nameAr else u.event.nameEn
      val when_ = when (u.daysLeft) {
        0L -> "today"
        1L -> "tomorrow"
        else -> "in ${u.daysLeft} days"
      }
      Text("$name — $when_", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
  }
}

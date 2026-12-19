/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Home-screen widget: today's Hijri date and the next Islamic event.
 */
package com.s1lverarch.noor.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.layout.Column
import androidx.glance.appwidget.layout.Text
import androidx.glance.background
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.s1lverarch.noor.domain.HijriCalendar

class HijriWidget : GlanceAppWidget() {
  override suspend fun provideGlance(context: Context, id: GlanceId) {
    provideContent { HijriWidgetContent() }
  }
}

class HijriWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = HijriWidget()
}

@Composable
private fun HijriWidgetContent() {
  val next = HijriCalendar.upcoming(1).firstOrNull()
  Column(
    modifier =
      GlanceModifier.fillMaxSize()
        .background(ColorProvider(Color(0xFF0B0A0F)))
        .padding(12.dp),
  ) {
    Text(
      text = HijriCalendar.todayText(),
      style = TextStyle(color = ColorProvider(Color.White), fontSize = 16.sp),
      maxLines = 1,
    )
    Text(
      text = next?.let { "${it.event.nameEn} · ${it.daysLeft} days" } ?: "",
      style = TextStyle(color = ColorProvider(Color(0xFFD8B4FE)), fontSize = 12.sp),
      maxLines = 2,
    )
  }
}

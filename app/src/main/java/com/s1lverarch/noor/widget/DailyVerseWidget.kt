package com.s1lverarch.noor.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.s1lverarch.noor.MainActivity
import com.s1lverarch.noor.data.local.NoorPreferences
import com.s1lverarch.noor.data.local.QuranSeedData
import com.s1lverarch.noor.domain.model.PrayerType
import com.s1lverarch.noor.domain.prayer.PrayerTimeCalculator
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class DailyVerseWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = DailyVerseWidget()
}

class RefreshDailyVerseAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    NoorPreferences(context.applicationContext).cycleDailyVerse()
    DailyVerseWidget().update(context, glanceId)
  }
}

class DailyVerseWidget : GlanceAppWidget() {

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val prefs = NoorPreferences(context.applicationContext).state.first()
    val verse =
      QuranSeedData.dailyVerses[
        prefs.dailyVerseIndex.coerceIn(0, QuranSeedData.dailyVerses.lastIndex)
      ]
    val zoneId =
      try {
        ZoneId.of(prefs.timeZoneId)
      } catch (_: Throwable) {
        ZoneId.systemDefault()
      }
    val schedule =
      PrayerTimeCalculator.calculateDaySchedule(
        date = LocalDate.now(zoneId),
        latitude = prefs.latitude,
        longitude = prefs.longitude,
        zoneId = zoneId,
        method = prefs.calculationMethod,
        madhab = prefs.madhab,
        locale = Locale.forLanguageTag(prefs.language.code),
      )
    val now = LocalTime.now(zoneId)
    val nextPrayer =
      PrayerType.entries
        .filter { it.isObligatory }
        .firstOrNull { schedule.timeFor(it).isAfter(now) } ?: PrayerType.FAJR
    val nextTimeText =
      schedule.timeFor(nextPrayer).format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
    val nextName = nextPrayer.name.lowercase().replaceFirstChar { it.uppercase() }

    provideContent {
      GlanceTheme {
        WidgetContent(
          arabicVerse = verse.arabicText,
          translatedVerse = verse.translationFor(prefs.language.code),
          reference = "${verse.surahName} ${verse.surahNumber}:${verse.ayahNumber}",
          nextPrayerLabel = "${prefs.cityName} • $nextName $nextTimeText",
        )
      }
    }
  }

  @Composable
  private fun WidgetContent(
    arabicVerse: String,
    translatedVerse: String,
    reference: String,
    nextPrayerLabel: String,
  ) {
    Column(
      modifier =
        GlanceModifier.fillMaxSize()
          .cornerRadius(20.dp)
          .background(ColorProvider(Color(0xFF093327)))
          .clickable(actionStartActivity<MainActivity>())
          .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = nextPrayerLabel,
          style =
            TextStyle(
              color = ColorProvider(Color(0xFFF3DE96)),
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
            ),
          modifier = GlanceModifier.defaultWeight(),
        )
        Text(
          text = "↻",
          style =
            TextStyle(
              color = ColorProvider(Color(0xFFD4AF37)),
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
            ),
          modifier =
            GlanceModifier.clickable(actionRunCallback<RefreshDailyVerseAction>())
              .padding(horizontal = 8.dp, vertical = 2.dp),
        )
      }

      Spacer(modifier = GlanceModifier.height(6.dp))

      Text(
        text = arabicVerse,
        style =
          TextStyle(
            color = ColorProvider(Color.White),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
          ),
        maxLines = 2,
      )

      Spacer(modifier = GlanceModifier.height(4.dp))

      Text(
        text = "$translatedVerse ($reference)",
        style =
          TextStyle(
            color = ColorProvider(Color(0xFFD4E6DF)),
            fontSize = 12.sp,
          ),
        maxLines = 2,
      )
    }
  }
}

package com.s1lverarch.noor.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.s1lverarch.noor.R
import com.s1lverarch.noor.data.local.QuranSeedData
import com.s1lverarch.noor.data.local.UserPreferencesState
import com.s1lverarch.noor.domain.model.PrayerTimeEntry
import com.s1lverarch.noor.domain.model.PrayerType
import com.s1lverarch.noor.domain.prayer.PrayerTimeCalculator
import com.s1lverarch.noor.media.AudioPlaybackState
import com.s1lverarch.noor.ui.PrayerUiState
import com.s1lverarch.noor.ui.components.LiquidGlassCard
import com.s1lverarch.noor.ui.components.LiquidGlassPill
import com.s1lverarch.noor.ui.theme.AmiriFontFamily
import com.s1lverarch.noor.ui.theme.GoldWarm
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun MosqueTvScreen(
  prayerState: PrayerUiState,
  prefs: UserPreferencesState,
  audioState: AudioPlaybackState,
  onToggleAmbientQuran: () -> Unit,
  onExit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onExit() }

  val context = LocalContext.current
  DisposableEffect(Unit) {
    val window = (context as? Activity)?.window
    window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
  }

  val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()) }
  val dailyVerse =
    QuranSeedData.dailyVerses[prefs.dailyVerseIndex.coerceIn(0, QuranSeedData.dailyVerses.lastIndex)]
  val isFriday = LocalDate.now().dayOfWeek == DayOfWeek.FRIDAY

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xFF04140F), Color(0xFF093126), Color(0xFF04140F))
          )
        )
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_mosque_ambiance),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize().alpha(0.22f),
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(24.dp)) {
      val isWide = maxWidth >= 700.dp
      Column(
        modifier =
          Modifier.fillMaxSize()
            .then(if (!isWide) Modifier.verticalScroll(rememberScrollState()) else Modifier),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Mosque Top Bar: Mosque Name + Clock + Date + Controls
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = prefs.mosqueName,
              style = MaterialTheme.typography.headlineMedium,
              color = GoldWarm,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "${prefs.cityName} • ${prayerState.schedule?.hijriDateText.orEmpty()} • ${prayerState.schedule?.gregorianDateText.orEmpty()}",
              style = MaterialTheme.typography.bodyLarge,
              color = Color.White.copy(alpha = 0.85f),
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = prayerState.currentTimeText,
              style = MaterialTheme.typography.displayMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
            TvFocusableButton(
              onClick = onToggleAmbientQuran,
              testTag = "mosque_tv_audio_button",
            ) {
              Icon(
                imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = "Quran Audio",
              )
            }
            TvFocusableButton(
              onClick = onExit,
              testTag = "mosque_tv_exit_button",
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = stringResource(R.string.mosque_mode_exit),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main MAWAQIT-Style Split Board
        if (isWide) {
          Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            MosqueHeroPanel(
              prayerState = prayerState,
              timeFormatter = timeFormatter,
              modifier = Modifier.weight(0.42f).fillMaxSize(),
            )
            MosquePrayerGrid(
              entries = prayerState.entries,
              nextPrayer = prayerState.nextPrayer,
              isFriday = isFriday,
              timeFormatter = timeFormatter,
              modifier = Modifier.weight(0.58f).fillMaxSize(),
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            MosqueHeroPanel(prayerState = prayerState, timeFormatter = timeFormatter)
            MosquePrayerGrid(
              entries = prayerState.entries,
              nextPrayer = prayerState.nextPrayer,
              isFriday = isFriday,
              timeFormatter = timeFormatter,
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bottom Daily Verse Ticker
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth(),
          cornerRadius = 20.dp,
          elevated = true,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = dailyVerse.translationFor(prefs.language.code),
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
              text = dailyVerse.arabicText,
              fontFamily = AmiriFontFamily,
              fontSize = 24.sp,
              color = GoldWarm,
              textAlign = TextAlign.End,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MosqueHeroPanel(
  prayerState: PrayerUiState,
  timeFormatter: DateTimeFormatter,
  modifier: Modifier = Modifier,
) {
  LiquidGlassCard(modifier = modifier, cornerRadius = 28.dp, elevated = true) {
    Column(
      modifier = Modifier.fillMaxSize().padding(24.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      LiquidGlassPill(
        text =
          "Qibla ${prayerState.qiblaBearing.roundToInt()}° ${PrayerTimeCalculator.cardinalDirection(prayerState.qiblaBearing)}",
        accentColor = GoldWarm,
      )
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = stringResource(R.string.next_prayer).uppercase(),
        style = MaterialTheme.typography.titleMedium,
        color = Color.White.copy(alpha = 0.75f),
      )
      Text(
        text = prayerDisplayName(prayerState.nextPrayer),
        style = MaterialTheme.typography.displayLarge,
        color = GoldWarm,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = prayerState.nextPrayerTime.format(timeFormatter),
        style = MaterialTheme.typography.headlineMedium,
        color = Color.White,
      )
      Spacer(modifier = Modifier.height(14.dp))
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF136F58).copy(alpha = 0.55f),
        border = BorderStroke(1.dp, GoldWarm.copy(alpha = 0.45f)),
      ) {
        Text(
          text = prayerState.countdownText,
          style = MaterialTheme.typography.displayMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
      }
    }
  }
}

@Composable
private fun MosquePrayerGrid(
  entries: List<PrayerTimeEntry>,
  nextPrayer: PrayerType,
  isFriday: Boolean,
  timeFormatter: DateTimeFormatter,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    entries.forEach { entry ->
      val isNext = entry.type == nextPrayer
      var focused by remember { mutableStateOf(false) }
      val iqamahTime =
        if (entry.type.isObligatory && entry.iqamahOffsetMinutes > 0) {
          entry.time.plusMinutes(entry.iqamahOffsetMinutes.toLong()).format(timeFormatter)
        } else {
          "—"
        }
      val label =
        if (isFriday && entry.type == PrayerType.DHUHR) {
          stringResource(R.string.prayer_jumuah)
        } else {
          prayerDisplayName(entry.type)
        }

      Surface(
        shape = RoundedCornerShape(18.dp),
        color =
          if (isNext) Color(0xFF136F58).copy(alpha = 0.72f)
          else Color.White.copy(alpha = 0.08f),
        border =
          BorderStroke(
            width = if (focused || isNext) 2.dp else 1.dp,
            color =
              when {
                focused -> Color.White
                isNext -> GoldWarm
                else -> Color.White.copy(alpha = 0.16f)
              },
          ),
        modifier =
          Modifier.fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .focusable(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = if (isNext) GoldWarm else Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
          )
          Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 24.dp)) {
            Text(
              text = stringResource(R.string.adhan_header),
              style = MaterialTheme.typography.labelMedium,
              color = Color.White.copy(alpha = 0.65f),
            )
            Text(
              text = entry.time.format(timeFormatter),
              style = MaterialTheme.typography.titleLarge,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
          }
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = stringResource(R.string.iqamah_header),
              style = MaterialTheme.typography.labelMedium,
              color = Color.White.copy(alpha = 0.65f),
            )
            Text(
              text = iqamahTime,
              style = MaterialTheme.typography.titleLarge,
              color = GoldWarm,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TvFocusableButton(
  onClick: () -> Unit,
  testTag: String,
  content: @Composable () -> Unit,
) {
  var isFocused by remember { mutableStateOf(false) }
  OutlinedButton(
    onClick = onClick,
    border = BorderStroke(if (isFocused) 2.5.dp else 1.dp, if (isFocused) GoldWarm else Color.White.copy(alpha = 0.4f)),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
    modifier =
      Modifier.onFocusChanged { isFocused = it.isFocused }
        .focusable()
        .testTag(testTag),
  ) {
    content()
  }
}

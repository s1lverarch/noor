package com.s1lverarch.noor.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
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
import androidx.core.content.ContextCompat
import com.s1lverarch.noor.R
import com.s1lverarch.noor.data.local.QuranSeedData
import com.s1lverarch.noor.data.local.UserPreferencesState
import com.s1lverarch.noor.domain.model.CityPreset
import com.s1lverarch.noor.domain.model.PrayerTimeEntry
import com.s1lverarch.noor.domain.model.PrayerType
import com.s1lverarch.noor.domain.prayer.PrayerTimeCalculator
import com.s1lverarch.noor.ui.PrayerUiState
import com.s1lverarch.noor.ui.components.LiquidGlassCard
import com.s1lverarch.noor.ui.components.LiquidGlassPill
import com.s1lverarch.noor.ui.theme.AmiriFontFamily
import com.s1lverarch.noor.ui.theme.LocalNoorGlass
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PrayerHomeScreen(
  prayerState: PrayerUiState,
  prefs: UserPreferencesState,
  isDetectingLocation: Boolean,
  onDetectLocation: () -> Unit,
  onSelectCity: (CityPreset) -> Unit,
  onTogglePrayerNotif: (PrayerType, Boolean) -> Unit,
  onCycleDailyVerse: () -> Unit,
  onOpenMosqueTv: () -> Unit,
  onOpenSettings: () -> Unit,
  onNavigateToQibla: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val glass = LocalNoorGlass.current
  var showCityDialog by remember { mutableStateOf(false) }

  val locationPermLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        onDetectLocation()
      } else {
        showCityDialog = true
      }
    }

  val notifPermLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

  val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()) }
  val dailyVerse =
    QuranSeedData.dailyVerses[prefs.dailyVerseIndex.coerceIn(0, QuranSeedData.dailyVerses.lastIndex)]

  // Rotate the daily verse every 10 seconds with a soft crossfade.
  LaunchedEffect(Unit) {
    while (true) {
      kotlinx.coroutines.delay(10_000L)
      onCycleDailyVerse()
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top Header Row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Surface(
                onClick = { showCityDialog = true },
                shape = RoundedCornerShape(50),
                color = glass.glassFillElevated,
                modifier = Modifier.testTag("select_city_button"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = stringResource(R.string.select_city),
                    tint = glass.goldAccent,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "${prefs.cityName}${if (prefs.country.isNotBlank()) ", ${prefs.country}" else ""}",
                    style = MaterialTheme.typography.labelMedium,
                  )
                }
              }

              IconButton(
                onClick = {
                  val hasPerm =
                    ContextCompat.checkSelfPermission(
                      context,
                      Manifest.permission.ACCESS_COARSE_LOCATION,
                    ) == PackageManager.PERMISSION_GRANTED
                  if (hasPerm) {
                    onDetectLocation()
                  } else {
                    locationPermLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                  }
                },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("detect_gps_button"),
              ) {
                if (isDetectingLocation) {
                  CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                  Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = stringResource(R.string.detect_location),
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onOpenMosqueTv,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("open_mosque_tv_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Tv,
                contentDescription = stringResource(R.string.mosque_tv_mode),
                tint = glass.goldAccent,
              )
            }
            IconButton(
              onClick = onOpenSettings,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("open_settings_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = stringResource(R.string.settings_title),
              )
            }
          }
        }
      }

      // Hero Next Prayer Liquid Glass Card
      item {
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth().testTag("hero_next_prayer_card"),
          cornerRadius = 28.dp,
          elevated = true,
        ) {
          Box(modifier = Modifier.fillMaxWidth()) {
            Image(
              painter = painterResource(id = R.drawable.img_mosque_ambiance),
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize().alpha(if (glass.isDark) 0.28f else 0.14f),
            )
            Box(
              modifier =
                Modifier.matchParentSize()
                  .background(
                    Brush.horizontalGradient(
                      colors =
                        listOf(
                          MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
                          Color.Transparent,
                        )
                    )
                  )
            )
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = prayerState.schedule?.hijriDateText.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.goldAccent,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = prayerState.schedule?.gregorianDateText.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Surface(
                  onClick = onNavigateToQibla,
                  shape = RoundedCornerShape(50),
                  color = glass.glassFillElevated,
                  modifier = Modifier.testTag("quick_qibla_pill"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Explore,
                      contentDescription = stringResource(R.string.nav_qibla),
                      tint = glass.goldAccent,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text =
                        "${prayerState.qiblaBearing.roundToInt()}° ${PrayerTimeCalculator.cardinalDirection(prayerState.qiblaBearing)}",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(18.dp))

              Text(
                text = stringResource(R.string.next_prayer).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
              ) {
                Column {
                  Text(
                    text = prayerDisplayName(prayerState.nextPrayer),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = prayerState.nextPrayerTime.format(timeFormatter),
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.goldAccent,
                  )
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = prayerState.countdownText,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = stringResource(R.string.in_countdown, prayerState.countdownText),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      // Daily Prayer Times List
      items(prayerState.entries, key = { it.type.key }) { entry ->
        val isNext = entry.type == prayerState.nextPrayer
        PrayerRowCard(
          entry = entry,
          isNext = isNext,
          timeFormatter = timeFormatter,
          onToggleNotif = { enabled ->
            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
              val granted =
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                  PackageManager.PERMISSION_GRANTED
              if (!granted) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              }
            }
            onTogglePrayerNotif(entry.type, enabled)
          },
        )
      }

      // Daily Inspiration Verse Card
      item {
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth().testTag("daily_verse_card"),
          cornerRadius = 24.dp,
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              LiquidGlassPill(
                text =
                  "${stringResource(R.string.daily_verse_title)} • ${dailyVerse.surahName} ${dailyVerse.surahNumber}:${dailyVerse.ayahNumber}",
                accentColor = MaterialTheme.colorScheme.primary,
              )
              IconButton(
                onClick = onCycleDailyVerse,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("refresh_verse_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Refresh,
                  contentDescription = "Next verse",
                  tint = glass.goldAccent,
                )
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = dailyVerse.arabicText,
              fontFamily = AmiriFontFamily,
              fontSize = 24.sp,
              lineHeight = 40.sp,
              textAlign = TextAlign.End,
              modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = dailyVerse.translationFor(prefs.language.code),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }

  if (showCityDialog) {
    AlertDialog(
      onDismissRequest = { showCityDialog = false },
      title = { Text(stringResource(R.string.select_city)) },
      text = {
        LazyColumn(modifier = Modifier.height(320.dp)) {
          items(QuranSeedData.cityPresets) { city ->
            Surface(
              onClick = {
                onSelectCity(city)
                showCityDialog = false
              },
              color =
                if (city.name == prefs.cityName) {
                  MaterialTheme.colorScheme.primaryContainer
                } else {
                  Color.Transparent
                },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(text = city.name, style = MaterialTheme.typography.titleMedium)
                Text(
                  text = city.country,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showCityDialog = false }) { Text("Close") }
      },
    )
  }
}

@Composable
private fun PrayerRowCard(
  entry: PrayerTimeEntry,
  isNext: Boolean,
  timeFormatter: DateTimeFormatter,
  onToggleNotif: (Boolean) -> Unit,
) {
  val glass = LocalNoorGlass.current
  LiquidGlassCard(
    modifier = Modifier.fillMaxWidth().testTag("prayer_row_${entry.type.key}"),
    cornerRadius = 20.dp,
    elevated = isNext,
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .then(
            if (isNext) {
              Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
            } else {
              Modifier
            }
          )
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(10.dp)
              .clip(CircleShape)
              .background(
                if (isNext) glass.goldAccent else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
              )
        )
        Column {
          Text(
            text = prayerDisplayName(entry.type),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
          )
          if (entry.type.isObligatory && entry.iqamahOffsetMinutes > 0) {
            Text(
              text = stringResource(R.string.iqamah_in, entry.iqamahOffsetMinutes),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = entry.time.format(timeFormatter),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
        IconButton(
          onClick = { onToggleNotif(!entry.notificationEnabled) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_notif_${entry.type.key}"),
        ) {
          Icon(
            imageVector =
              if (entry.notificationEnabled) {
                Icons.Filled.NotificationsActive
              } else {
                Icons.Filled.NotificationsOff
              },
            contentDescription = stringResource(R.string.adhan_notifications),
            tint =
              if (entry.notificationEnabled) {
                glass.goldAccent
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
              },
          )
        }
      }
    }
  }
}

@Composable
fun prayerDisplayName(type: PrayerType): String =
  when (type) {
    PrayerType.FAJR -> stringResource(R.string.prayer_fajr)
    PrayerType.SUNRISE -> stringResource(R.string.prayer_sunrise)
    PrayerType.DHUHR -> stringResource(R.string.prayer_dhuhr)
    PrayerType.ASR -> stringResource(R.string.prayer_asr)
    PrayerType.MAGHRIB -> stringResource(R.string.prayer_maghrib)
    PrayerType.ISHA -> stringResource(R.string.prayer_isha)
  }

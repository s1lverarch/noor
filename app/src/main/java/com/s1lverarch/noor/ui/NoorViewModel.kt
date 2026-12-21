package com.s1lverarch.noor.ui

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.s1lverarch.noor.NoorApplication
import com.s1lverarch.noor.data.local.BookmarkEntity
import com.s1lverarch.noor.data.local.QuranSeedData
import com.s1lverarch.noor.data.local.UserPreferencesState
import com.s1lverarch.noor.domain.model.AdhanSoundOption
import com.s1lverarch.noor.domain.model.AppLanguage
import com.s1lverarch.noor.domain.model.AsrMadhab
import com.s1lverarch.noor.domain.model.AyahItem
import com.s1lverarch.noor.domain.model.CalculationMethod
import com.s1lverarch.noor.domain.model.CityPreset
import com.s1lverarch.noor.domain.model.DayPrayerSchedule
import com.s1lverarch.noor.domain.model.PrayerTimeEntry
import com.s1lverarch.noor.domain.model.PrayerType
import com.s1lverarch.noor.domain.model.QuranReciter
import com.s1lverarch.noor.domain.model.SurahInfo
import com.s1lverarch.noor.domain.model.ThemeMode
import com.s1lverarch.noor.domain.prayer.PrayerTimeCalculator
import com.s1lverarch.noor.domain.qibla.CompassReading
import com.s1lverarch.noor.domain.qibla.LocationHelper
import com.s1lverarch.noor.domain.qibla.QiblaCompassManager
import com.s1lverarch.noor.media.NoorAudioController
import com.s1lverarch.noor.notifications.AdhanAlarmReceiver
import com.s1lverarch.noor.notifications.AdhanScheduler
import com.s1lverarch.noor.widget.DailyVerseWidget
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

sealed interface SurahContentState {
  data object Idle : SurahContentState
  data object Loading : SurahContentState
  data class Loaded(val surah: SurahInfo, val ayahs: List<AyahItem>) : SurahContentState
  data class Error(val message: String) : SurahContentState
}

data class PrayerUiState(
  val schedule: DayPrayerSchedule? = null,
  val entries: List<PrayerTimeEntry> = emptyList(),
  val nextPrayer: PrayerType = PrayerType.FAJR,
  val nextPrayerTime: LocalTime = LocalTime.of(5, 0),
  val countdownText: String = "00:00:00",
  val currentTimeText: String = "12:00:00",
  val qiblaBearing: Double = 0.0,
  val distanceKm: Double = 0.0,
)

class NoorViewModel(application: Application) : AndroidViewModel(application) {

  private val app = application as NoorApplication
  private val repository = app.repository
  private val prefs = repository.preferences
  private val compassManager = QiblaCompassManager(application)

  val userPrefs: StateFlow<UserPreferencesState> =
    prefs.state.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = UserPreferencesState(),
    )

  val bookmarks: StateFlow<List<BookmarkEntity>> =
    repository.bookmarks.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val compassReading: StateFlow<CompassReading> =
    compassManager
      .observeAzimuth()
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CompassReading(),
      )

  private val tickerFlow = flow {
    while (true) {
      emit(System.currentTimeMillis())
      delay(1000L)
    }
  }

  val prayerUiState: StateFlow<PrayerUiState> =
    combine(userPrefs, tickerFlow) { p, _ -> computePrayerUiState(p) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = computePrayerUiState(UserPreferencesState()),
      )

  private val _surahContentState = MutableStateFlow<SurahContentState>(SurahContentState.Idle)
  val surahContentState: StateFlow<SurahContentState> = _surahContentState.asStateFlow()

  private val _surahQuery = MutableStateFlow("")
  val surahQuery: StateFlow<String> = _surahQuery.asStateFlow()

  private val _isDetectingLocation = MutableStateFlow(false)
  val isDetectingLocation: StateFlow<Boolean> = _isDetectingLocation.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  private fun computePrayerUiState(p: UserPreferencesState): PrayerUiState {
    val zoneId =
      try {
        ZoneId.of(p.timeZoneId)
      } catch (_: Throwable) {
        ZoneId.systemDefault()
      }
    val nowDateTime = LocalDateTime.now(zoneId)
    val today = nowDateTime.toLocalDate()
    val schedule = repository.computeSchedule(p, today)

    val entries =
      PrayerType.entries.map { type ->
        PrayerTimeEntry(
          type = type,
          time = schedule.timeFor(type),
          iqamahOffsetMinutes = p.iqamahOffset(type),
          notificationEnabled = p.isNotifEnabled(type),
        )
      }

    val obligatoryEntries = entries.filter { it.type.isObligatory }
    val upcoming =
      obligatoryEntries.firstOrNull { it.time.isAfter(nowDateTime.toLocalTime()) }

    val nextPrayer: PrayerType
    val nextTargetDateTime: LocalDateTime
    if (upcoming != null) {
      nextPrayer = upcoming.type
      nextTargetDateTime = LocalDateTime.of(today, upcoming.time)
    } else {
      val tomorrowSchedule = repository.computeSchedule(p, today.plusDays(1))
      nextPrayer = PrayerType.FAJR
      nextTargetDateTime = LocalDateTime.of(today.plusDays(1), tomorrowSchedule.fajr)
    }

    val remaining = Duration.between(nowDateTime, nextTargetDateTime).coerceAtLeast(Duration.ZERO)
    val hrs = remaining.toHours()
    val mins = (remaining.toMinutes() % 60)
    val secs = (remaining.seconds % 60)
    val countdown = String.format("%02d:%02d:%02d", hrs, mins, secs)
    val clockText = nowDateTime.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"))

    val qiblaBearing = PrayerTimeCalculator.calculateQiblaBearing(p.latitude, p.longitude)
    val distanceKm = PrayerTimeCalculator.distanceToKaabaKm(p.latitude, p.longitude)

    return PrayerUiState(
      schedule = schedule,
      entries = entries,
      nextPrayer = nextPrayer,
      nextPrayerTime = nextTargetDateTime.toLocalTime(),
      countdownText = countdown,
      currentTimeText = clockText,
      qiblaBearing = qiblaBearing,
      distanceKm = distanceKm,
    )
  }

  fun updateSurahQuery(query: String) {
    _surahQuery.value = query
  }

  fun openSurah(surah: SurahInfo) {
    val p = userPrefs.value
    val reciter =
      QuranSeedData.reciters.find { it.id == p.reciterId } ?: QuranSeedData.reciters.first()
    _surahContentState.value = SurahContentState.Loading
    viewModelScope.launch {
      val result = repository.getSurahAyahs(surah.number, p.language.quranEdition, reciter)
      _surahContentState.value =
        result.fold(
          onSuccess = { ayahs -> SurahContentState.Loaded(surah, ayahs) },
          onFailure = { err ->
            SurahContentState.Error(err.localizedMessage ?: "Offline — unable to fetch Surah")
          },
        )
    }
  }

  fun closeSurah() {
    _surahContentState.value = SurahContentState.Idle
  }

  fun playSurahMp3(context: Context, surah: SurahInfo) {
    val reciter = currentReciter()
    NoorAudioController.playSurah(context, surah, reciter)
  }

  fun playAyahMp3(context: Context, surah: SurahInfo, ayahNumber: Int) {
    val reciter = currentReciter()
    NoorAudioController.playAyah(context, surah, ayahNumber, reciter)
  }

  fun currentReciter(): QuranReciter =
    QuranSeedData.reciters.find { it.id == userPrefs.value.reciterId }
      ?: QuranSeedData.reciters.first()

  fun toggleBookmark(surah: SurahInfo, ayah: AyahItem, isBookmarked: Boolean) {
    viewModelScope.launch {
      repository.toggleBookmark(
        surahNumber = surah.number,
        ayahNumber = ayah.ayahNumber,
        surahName = surah.nameTranslit,
        arabicPreview = ayah.arabicText,
        isCurrentlyBookmarked = isBookmarked,
      )
    }
  }

  fun selectCity(city: CityPreset) {
    viewModelScope.launch {
      prefs.setLocation(city)
      rescheduleAndRefreshWidget()
    }
  }

  fun detectLocation(context: Context) {
    if (_isDetectingLocation.value) return
    _isDetectingLocation.value = true
    viewModelScope.launch {
      val detected = LocationHelper.detectCurrentLocation(context)
      if (detected != null) {
        prefs.setGpsLocation(
          city = detected.city,
          country = detected.country,
          lat = detected.latitude,
          lon = detected.longitude,
          tz = detected.timeZoneId,
        )
        rescheduleAndRefreshWidget()
        _statusMessage.value = "Updated location: ${detected.city}"
      } else {
        _statusMessage.value = "Could not detect GPS — please choose a city manually"
      }
      _isDetectingLocation.value = false
    }
  }

  fun setCalculationMethod(method: CalculationMethod) {
    viewModelScope.launch {
      prefs.setCalculationMethod(method)
      rescheduleAndRefreshWidget()
    }
  }

  fun setMadhab(madhab: AsrMadhab) {
    viewModelScope.launch {
      prefs.setMadhab(madhab)
      rescheduleAndRefreshWidget()
    }
  }

  fun setAdhanSound(option: AdhanSoundOption) {
    viewModelScope.launch {
      prefs.setAdhanSound(option)
      rescheduleAndRefreshWidget()
    }
  }

  fun setReminderOffset(minutes: Int) {
    viewModelScope.launch {
      prefs.setReminderOffset(minutes)
      rescheduleAndRefreshWidget()
    }
  }

  fun setPrayerNotification(type: PrayerType, enabled: Boolean) {
    viewModelScope.launch {
      prefs.setPrayerNotif(type, enabled)
      rescheduleAndRefreshWidget()
    }
  }

  fun setIqamahOffset(type: PrayerType, minutes: Int) {
    viewModelScope.launch {
      prefs.setIqamahOffset(type, minutes.coerceIn(0, 60))
    }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch {
      prefs.setLanguage(language)
      AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.code))
      val currentSurah = (surahContentState.value as? SurahContentState.Loaded)?.surah
      if (currentSurah != null) {
        openSurah(currentSurah)
      }
      try {
        DailyVerseWidget().updateAll(app)
      } catch (_: Throwable) {
      }
    }
  }

  fun setReciter(reciterId: String) {
    viewModelScope.launch { prefs.setReciter(reciterId) }
  }

  fun setArabicFontScale(scale: Float) {
    viewModelScope.launch { prefs.setArabicFontScale(scale) }
  }

  fun setShowTranslation(show: Boolean) {
    viewModelScope.launch { prefs.setShowTranslation(show) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefs.setThemeMode(mode) }
  }

  fun setUiScale(scale: Float) { viewModelScope.launch { prefs.setUiScale(scale) } }

  fun setTextScale(scale: Float) { viewModelScope.launch { prefs.setTextScale(scale) } }

  fun setFontChoice(choice: String) { viewModelScope.launch { prefs.setFontChoice(choice) } }

  fun setBlurLevel(level: String) { viewModelScope.launch { prefs.setBlurLevel(level) } }

  fun setGlassOpacity(value: Float) { viewModelScope.launch { prefs.setGlassOpacity(value) } }

  fun setAccentArgb(argb: Int) { viewModelScope.launch { prefs.setAccentArgb(argb) } }

  fun setDynamicColor(enabled: Boolean) {
    viewModelScope.launch { prefs.setDynamicColor(enabled) }
  }

  fun setMosqueName(name: String) {
    viewModelScope.launch { prefs.setMosqueName(name.ifBlank { "Masjid An-Noor" }) }
  }

  fun incrementTasbih(onCycleCompleted: () -> Unit) {
    viewModelScope.launch {
      val after = prefs.incrementTasbih()
      if (after == 0 && userPrefs.value.tasbihTarget > 0) {
        onCycleCompleted()
      }
    }
  }

  fun resetTasbih() {
    viewModelScope.launch { prefs.resetTasbih() }
  }

  fun setTasbihTarget(target: Int) {
    viewModelScope.launch { prefs.setTasbihTarget(target) }
  }

  fun selectDhikr(id: String, customText: String = "") {
    viewModelScope.launch { prefs.setSelectedDhikr(id, customText) }
  }

  fun cycleDailyVerse() {
    viewModelScope.launch {
      prefs.cycleDailyVerse()
      try {
        DailyVerseWidget().updateAll(app)
      } catch (_: Throwable) {
      }
    }
  }

  fun testAdhanNotification(context: Context) {
    val soundId = userPrefs.value.adhanSound.id
    AdhanAlarmReceiver.showNotification(
      context = context,
      prayerLabel = prayerUiState.value.nextPrayer.name.lowercase().replaceFirstChar { it.uppercase() },
      isReminder = false,
      soundId = soundId,
    )
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  private fun rescheduleAndRefreshWidget() {
    viewModelScope.launch {
      val snapshot = userPrefs.value
      AdhanScheduler.scheduleNextDayAlarms(app, snapshot)
      try {
        DailyVerseWidget().updateAll(app)
      } catch (_: Throwable) {
      }
    }
  }
}

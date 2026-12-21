package com.s1lverarch.noor.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.s1lverarch.noor.domain.model.AdhanSoundOption
import com.s1lverarch.noor.domain.model.AppLanguage
import com.s1lverarch.noor.domain.model.AsrMadhab
import com.s1lverarch.noor.domain.model.CalculationMethod
import com.s1lverarch.noor.domain.model.CityPreset
import com.s1lverarch.noor.domain.model.PrayerType
import com.s1lverarch.noor.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.noorDataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_prefs")

data class UserPreferencesState(
  val cityName: String = "Makkah",
  val country: String = "Saudi Arabia",
  val latitude: Double = 21.4225,
  val longitude: Double = 39.8262,
  val timeZoneId: String = "Asia/Riyadh",
  val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
  val madhab: AsrMadhab = AsrMadhab.SHAFI,
  val adhanSound: AdhanSoundOption = AdhanSoundOption.MAKKAH,
  val reminderOffsetMinutes: Int = 10,
  val fajrNotif: Boolean = true,
  val sunriseNotif: Boolean = false,
  val dhuhrNotif: Boolean = true,
  val asrNotif: Boolean = true,
  val maghribNotif: Boolean = true,
  val ishaNotif: Boolean = true,
  val fajrIqamahMin: Int = 20,
  val dhuhrIqamahMin: Int = 15,
  val asrIqamahMin: Int = 15,
  val maghribIqamahMin: Int = 10,
  val ishaIqamahMin: Int = 15,
  val language: AppLanguage = AppLanguage.ENGLISH,
  val reciterId: String = "afasy",
  val arabicFontScale: Float = 1.0f,
  val showTranslation: Boolean = true,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val dynamicColor: Boolean = true,
  val tasbihCount: Int = 0,
  val tasbihTarget: Int = 33,
  val tasbihDailyTotal: Int = 0,
  val selectedDhikrId: String = "subhanallah",
  val customDhikrText: String = "",
  val mosqueName: String = "Masjid An-Noor",
  val dailyVerseIndex: Int = 0,
  val uiScale: Float = 0.9f,
  val textScale: Float = 1f,
  val fontChoice: String = "comfortaa",
  val blurLevel: String = "medium",
  val glassOpacity: Float = 0.6f,
  val accentArgb: Int = 0xFF8839EF.toInt(),
) {
  fun isNotifEnabled(type: PrayerType): Boolean =
    when (type) {
      PrayerType.FAJR -> fajrNotif
      PrayerType.SUNRISE -> sunriseNotif
      PrayerType.DHUHR -> dhuhrNotif
      PrayerType.ASR -> asrNotif
      PrayerType.MAGHRIB -> maghribNotif
      PrayerType.ISHA -> ishaNotif
    }

  fun iqamahOffset(type: PrayerType): Int =
    when (type) {
      PrayerType.FAJR -> fajrIqamahMin
      PrayerType.SUNRISE -> 0
      PrayerType.DHUHR -> dhuhrIqamahMin
      PrayerType.ASR -> asrIqamahMin
      PrayerType.MAGHRIB -> maghribIqamahMin
      PrayerType.ISHA -> ishaIqamahMin
    }
}

class NoorPreferences(private val context: Context) {

  private object Keys {
    val CITY = stringPreferencesKey("city_name")
    val COUNTRY = stringPreferencesKey("country")
    val LAT = doublePreferencesKey("latitude")
    val LON = doublePreferencesKey("longitude")
    val TZ = stringPreferencesKey("timezone_id")
    val METHOD = stringPreferencesKey("calc_method")
    val MADHAB = stringPreferencesKey("asr_madhab")
    val ADHAN_SOUND = stringPreferencesKey("adhan_sound")
    val REMINDER_MIN = intPreferencesKey("reminder_min")
    val NOTIF_FAJR = booleanPreferencesKey("notif_fajr")
    val NOTIF_SUNRISE = booleanPreferencesKey("notif_sunrise")
    val NOTIF_DHUHR = booleanPreferencesKey("notif_dhuhr")
    val NOTIF_ASR = booleanPreferencesKey("notif_asr")
    val NOTIF_MAGHRIB = booleanPreferencesKey("notif_maghrib")
    val NOTIF_ISHA = booleanPreferencesKey("notif_isha")
    val IQAMAH_FAJR = intPreferencesKey("iqamah_fajr")
    val IQAMAH_DHUHR = intPreferencesKey("iqamah_dhuhr")
    val IQAMAH_ASR = intPreferencesKey("iqamah_asr")
    val IQAMAH_MAGHRIB = intPreferencesKey("iqamah_maghrib")
    val IQAMAH_ISHA = intPreferencesKey("iqamah_isha")
    val LANG = stringPreferencesKey("app_language")
    val RECITER = stringPreferencesKey("reciter_id")
    val FONT_SCALE = floatPreferencesKey("arabic_font_scale")
    val SHOW_TRANS = booleanPreferencesKey("show_translation")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    val UI_SCALE = floatPreferencesKey("ui_scale")
    val TEXT_SCALE = floatPreferencesKey("text_scale")
    val FONT_CHOICE = stringPreferencesKey("font_choice")
    val BLUR_LEVEL = stringPreferencesKey("blur_level")
    val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
    val ACCENT_ARGB = intPreferencesKey("accent_argb")
    val TASBIH_COUNT = intPreferencesKey("tasbih_count")
    val TASBIH_TARGET = intPreferencesKey("tasbih_target")
    val TASBIH_DAILY = intPreferencesKey("tasbih_daily")
    val DHIKR_ID = stringPreferencesKey("dhikr_id")
    val CUSTOM_DHIKR = stringPreferencesKey("custom_dhikr")
    val MOSQUE_NAME = stringPreferencesKey("mosque_name")
    val VERSE_INDEX = intPreferencesKey("daily_verse_index")
  }

  val state: Flow<UserPreferencesState> =
    context.noorDataStore.data.map { p ->
      UserPreferencesState(
        cityName = p[Keys.CITY] ?: "Makkah",
        country = p[Keys.COUNTRY] ?: "Saudi Arabia",
        latitude = p[Keys.LAT] ?: 21.4225,
        longitude = p[Keys.LON] ?: 39.8262,
        timeZoneId = p[Keys.TZ] ?: "Asia/Riyadh",
        calculationMethod =
          CalculationMethod.entries.find { it.id == p[Keys.METHOD] }
            ?: CalculationMethod.UMM_AL_QURA,
        madhab = AsrMadhab.entries.find { it.id == p[Keys.MADHAB] } ?: AsrMadhab.SHAFI,
        adhanSound =
          AdhanSoundOption.entries.find { it.id == p[Keys.ADHAN_SOUND] }
            ?: AdhanSoundOption.MAKKAH,
        reminderOffsetMinutes = p[Keys.REMINDER_MIN] ?: 10,
        fajrNotif = p[Keys.NOTIF_FAJR] ?: true,
        sunriseNotif = p[Keys.NOTIF_SUNRISE] ?: false,
        dhuhrNotif = p[Keys.NOTIF_DHUHR] ?: true,
        asrNotif = p[Keys.NOTIF_ASR] ?: true,
        maghribNotif = p[Keys.NOTIF_MAGHRIB] ?: true,
        ishaNotif = p[Keys.NOTIF_ISHA] ?: true,
        fajrIqamahMin = p[Keys.IQAMAH_FAJR] ?: 20,
        dhuhrIqamahMin = p[Keys.IQAMAH_DHUHR] ?: 15,
        asrIqamahMin = p[Keys.IQAMAH_ASR] ?: 15,
        maghribIqamahMin = p[Keys.IQAMAH_MAGHRIB] ?: 10,
        ishaIqamahMin = p[Keys.IQAMAH_ISHA] ?: 15,
        language =
          AppLanguage.entries.find { it.code == p[Keys.LANG] } ?: AppLanguage.ENGLISH,
        reciterId = p[Keys.RECITER] ?: "afasy",
        arabicFontScale = p[Keys.FONT_SCALE] ?: 1.0f,
        showTranslation = p[Keys.SHOW_TRANS] ?: true,
        themeMode =
          ThemeMode.entries.find { it.id == p[Keys.THEME_MODE] } ?: ThemeMode.SYSTEM,
        dynamicColor = p[Keys.DYNAMIC_COLOR] ?: true,
        uiScale = p[Keys.UI_SCALE] ?: 0.9f,
        textScale = p[Keys.TEXT_SCALE] ?: 1f,
        fontChoice = p[Keys.FONT_CHOICE] ?: "comfortaa",
        blurLevel = p[Keys.BLUR_LEVEL] ?: "medium",
        glassOpacity = p[Keys.GLASS_OPACITY] ?: 0.6f,
        accentArgb = p[Keys.ACCENT_ARGB] ?: 0xFF8839EF.toInt(),
        tasbihCount = p[Keys.TASBIH_COUNT] ?: 0,
        tasbihTarget = p[Keys.TASBIH_TARGET] ?: 33,
        tasbihDailyTotal = p[Keys.TASBIH_DAILY] ?: 0,
        selectedDhikrId = p[Keys.DHIKR_ID] ?: "subhanallah",
        customDhikrText = p[Keys.CUSTOM_DHIKR] ?: "",
        mosqueName = p[Keys.MOSQUE_NAME] ?: "Masjid An-Noor",
        dailyVerseIndex = p[Keys.VERSE_INDEX] ?: 0,
      )
    }

  suspend fun setLocation(city: CityPreset) {
    context.noorDataStore.edit { p ->
      p[Keys.CITY] = city.name
      p[Keys.COUNTRY] = city.country
      p[Keys.LAT] = city.latitude
      p[Keys.LON] = city.longitude
      p[Keys.TZ] = city.timeZoneId
    }
  }

  suspend fun setGpsLocation(city: String, country: String, lat: Double, lon: Double, tz: String) {
    context.noorDataStore.edit { p ->
      p[Keys.CITY] = city
      p[Keys.COUNTRY] = country
      p[Keys.LAT] = lat
      p[Keys.LON] = lon
      p[Keys.TZ] = tz
    }
  }

  suspend fun setCalculationMethod(method: CalculationMethod) {
    context.noorDataStore.edit { it[Keys.METHOD] = method.id }
  }

  suspend fun setMadhab(madhab: AsrMadhab) {
    context.noorDataStore.edit { it[Keys.MADHAB] = madhab.id }
  }

  suspend fun setAdhanSound(option: AdhanSoundOption) {
    context.noorDataStore.edit { it[Keys.ADHAN_SOUND] = option.id }
  }

  suspend fun setReminderOffset(minutes: Int) {
    context.noorDataStore.edit { it[Keys.REMINDER_MIN] = minutes }
  }

  suspend fun setPrayerNotif(type: PrayerType, enabled: Boolean) {
    context.noorDataStore.edit { p ->
      when (type) {
        PrayerType.FAJR -> p[Keys.NOTIF_FAJR] = enabled
        PrayerType.SUNRISE -> p[Keys.NOTIF_SUNRISE] = enabled
        PrayerType.DHUHR -> p[Keys.NOTIF_DHUHR] = enabled
        PrayerType.ASR -> p[Keys.NOTIF_ASR] = enabled
        PrayerType.MAGHRIB -> p[Keys.NOTIF_MAGHRIB] = enabled
        PrayerType.ISHA -> p[Keys.NOTIF_ISHA] = enabled
      }
    }
  }

  suspend fun setIqamahOffset(type: PrayerType, minutes: Int) {
    context.noorDataStore.edit { p ->
      when (type) {
        PrayerType.FAJR -> p[Keys.IQAMAH_FAJR] = minutes
        PrayerType.DHUHR -> p[Keys.IQAMAH_DHUHR] = minutes
        PrayerType.ASR -> p[Keys.IQAMAH_ASR] = minutes
        PrayerType.MAGHRIB -> p[Keys.IQAMAH_MAGHRIB] = minutes
        PrayerType.ISHA -> p[Keys.IQAMAH_ISHA] = minutes
        PrayerType.SUNRISE -> Unit
      }
    }
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.noorDataStore.edit { it[Keys.LANG] = language.code }
  }

  suspend fun setReciter(reciterId: String) {
    context.noorDataStore.edit { it[Keys.RECITER] = reciterId }
  }

  suspend fun setArabicFontScale(scale: Float) {
    context.noorDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.8f, 1.8f) }
  }

  suspend fun setShowTranslation(show: Boolean) {
    context.noorDataStore.edit { it[Keys.SHOW_TRANS] = show }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.noorDataStore.edit { it[Keys.THEME_MODE] = mode.id }
  }

  suspend fun setUiScale(scale: Float) {
    context.noorDataStore.edit { it[Keys.UI_SCALE] = scale.coerceIn(0.7f, 1.3f) }
  }

  suspend fun setTextScale(scale: Float) {
    context.noorDataStore.edit { it[Keys.TEXT_SCALE] = scale.coerceIn(0.7f, 1.4f) }
  }

  suspend fun setFontChoice(choice: String) {
    context.noorDataStore.edit { it[Keys.FONT_CHOICE] = choice }
  }

  suspend fun setBlurLevel(level: String) {
    context.noorDataStore.edit { it[Keys.BLUR_LEVEL] = level }
  }

  suspend fun setGlassOpacity(value: Float) {
    context.noorDataStore.edit { it[Keys.GLASS_OPACITY] = value.coerceIn(0.2f, 1f) }
  }

  suspend fun setAccentArgb(argb: Int) {
    context.noorDataStore.edit { it[Keys.ACCENT_ARGB] = argb }
  }

  suspend fun setDynamicColor(enabled: Boolean) {
    context.noorDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
  }

  suspend fun incrementTasbih(): Int {
    var updatedCount = 0
    context.noorDataStore.edit { p ->
      val current = p[Keys.TASBIH_COUNT] ?: 0
      val target = p[Keys.TASBIH_TARGET] ?: 33
      val daily = p[Keys.TASBIH_DAILY] ?: 0
      updatedCount = if (target > 0 && current + 1 >= target) 0 else current + 1
      p[Keys.TASBIH_COUNT] = updatedCount
      p[Keys.TASBIH_DAILY] = daily + 1
    }
    return updatedCount
  }

  suspend fun resetTasbih() {
    context.noorDataStore.edit { it[Keys.TASBIH_COUNT] = 0 }
  }

  suspend fun setTasbihTarget(target: Int) {
    context.noorDataStore.edit {
      it[Keys.TASBIH_TARGET] = target
      it[Keys.TASBIH_COUNT] = 0
    }
  }

  suspend fun setSelectedDhikr(dhikrId: String, customText: String = "") {
    context.noorDataStore.edit {
      it[Keys.DHIKR_ID] = dhikrId
      if (customText.isNotBlank()) it[Keys.CUSTOM_DHIKR] = customText
      it[Keys.TASBIH_COUNT] = 0
    }
  }

  suspend fun setMosqueName(name: String) {
    context.noorDataStore.edit { it[Keys.MOSQUE_NAME] = name }
  }

  suspend fun cycleDailyVerse() {
    context.noorDataStore.edit { p ->
      val current = p[Keys.VERSE_INDEX] ?: 0
      p[Keys.VERSE_INDEX] = (current + 1) % QuranSeedData.dailyVerses.size
    }
  }
}

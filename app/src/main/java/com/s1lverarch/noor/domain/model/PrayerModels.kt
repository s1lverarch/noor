package com.s1lverarch.noor.domain.model

import java.time.LocalTime

enum class PrayerType(val key: String, val isObligatory: Boolean) {
  FAJR("fajr", true),
  SUNRISE("sunrise", false),
  DHUHR("dhuhr", true),
  ASR("asr", true),
  MAGHRIB("maghrib", true),
  ISHA("isha", true),
}

enum class CalculationMethod(
  val id: String,
  val displayName: String,
  val fajrAngle: Double,
  val ishaAngle: Double,
  val ishaIntervalMinutes: Int? = null,
) {
  UMM_AL_QURA("umm_al_qura", "Umm Al-Qura (Makkah)", 18.5, 0.0, 90),
  MWL("mwl", "Muslim World League", 18.0, 17.0),
  ISNA("isna", "ISNA (North America)", 15.0, 15.0),
  EGYPT("egypt", "Egyptian General Authority", 19.5, 17.5),
  KARACHI("karachi", "Univ. of Islamic Sciences, Karachi", 18.0, 18.0),
  TURKEY("turkey", "Diyanet (Türkiye)", 18.0, 17.0),
}

enum class AsrMadhab(val id: String, val displayName: String, val shadowFactor: Int) {
  SHAFI("shafi", "Shafi'i / Maliki / Hanbali", 1),
  HANAFI("hanafi", "Hanafi", 2),
}

enum class AdhanSoundOption(
  val id: String,
  val displayName: String,
  val streamUrl: String?,
) {
  MAKKAH("makkah", "Makkah Al-Haram Adhan", "https://www.islamcan.com/audio/adhan/azan1.mp3"),
  MADINAH("madinah", "Madinah Nabawi Adhan", "https://www.islamcan.com/audio/adhan/azan2.mp3"),
  AQSA("aqsa", "Al-Aqsa Adhan", "https://www.islamcan.com/audio/adhan/azan3.mp3"),
  SOFT_CHIME("chime", "Soft Chime / Takbir Tone", null),
  SILENT("silent", "Silent Notification", null),
}

enum class AppLanguage(
  val code: String,
  val nativeName: String,
  val quranEdition: String,
) {
  ENGLISH("en", "English", "en.sahih"),
  ARABIC("ar", "العربية", "ar.muyassar"),
  FRENCH("fr", "Français", "fr.hamidullah"),
  TURKISH("tr", "Türkçe", "tr.diyanet"),
  URDU("ur", "اردو", "ur.jalandhry"),
  INDONESIAN("in", "Bahasa Indonesia", "id.indonesian"),
  MALAY("ms", "Bahasa Melayu", "ms.basmeih"),
  BENGALI("bn", "বাংলা", "bn.bengali"),
  SPANISH("es", "Español", "es.cortes"),
  GERMAN("de", "Deutsch", "de.bubenheim"),
  PERSIAN("fa", "فارسی", "fa.makarem"),
  RUSSIAN("ru", "Русский", "ru.kuliev"),
}

enum class ThemeMode(val id: String) {
  SYSTEM("system"),
  LIGHT("light"),
  DARK("dark"),
}

data class PrayerTimeEntry(
  val type: PrayerType,
  val time: LocalTime,
  val iqamahOffsetMinutes: Int,
  val notificationEnabled: Boolean,
)

data class DayPrayerSchedule(
  val fajr: LocalTime,
  val sunrise: LocalTime,
  val dhuhr: LocalTime,
  val asr: LocalTime,
  val maghrib: LocalTime,
  val isha: LocalTime,
  val hijriDateText: String,
  val gregorianDateText: String,
) {
  fun timeFor(type: PrayerType): LocalTime =
    when (type) {
      PrayerType.FAJR -> fajr
      PrayerType.SUNRISE -> sunrise
      PrayerType.DHUHR -> dhuhr
      PrayerType.ASR -> asr
      PrayerType.MAGHRIB -> maghrib
      PrayerType.ISHA -> isha
    }
}

data class CityPreset(
  val name: String,
  val country: String,
  val latitude: Double,
  val longitude: Double,
  val timeZoneId: String,
)

data class SurahInfo(
  val number: Int,
  val nameArabic: String,
  val nameTranslit: String,
  val nameEnglish: String,
  val ayahsCount: Int,
  val isMeccan: Boolean,
)

data class AyahItem(
  val surahNumber: Int,
  val ayahNumber: Int,
  val arabicText: String,
  val translatedText: String,
  val juz: Int,
  val audioUrl: String,
)

data class QuranReciter(
  val id: String,
  val name: String,
  val nameArabic: String,
  val mp3QuranBaseUrl: String,
  val everyAyahFolder: String,
) {
  fun surahMp3Url(surahNumber: Int): String {
    val padded = surahNumber.toString().padStart(3, '0')
    return "$mp3QuranBaseUrl$padded.mp3"
  }

  fun ayahMp3Url(surahNumber: Int, ayahNumber: Int): String {
    val s = surahNumber.toString().padStart(3, '0')
    val a = ayahNumber.toString().padStart(3, '0')
    return "https://everyayah.com/data/$everyAyahFolder/$s$a.mp3"
  }
}

data class DailyVerse(
  val surahNumber: Int,
  val ayahNumber: Int,
  val surahName: String,
  val arabicText: String,
  val translations: Map<String, String>,
) {
  fun translationFor(langCode: String): String =
    translations[langCode] ?: translations["en"] ?: ""
}

data class LiveChannel(
  val id: String,
  val title: String,
  val subtitle: String,
  val city: String,
  val hlsStreamUrl: String,
  val youtubeEmbedUrl: String,
  val youtubeWatchUrl: String,
  val isMakkah: Boolean,
)

data class DhikrPreset(
  val id: String,
  val arabic: String,
  val transliteration: String,
  val defaultTarget: Int,
)

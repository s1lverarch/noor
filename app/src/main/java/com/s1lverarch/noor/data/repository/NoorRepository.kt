package com.s1lverarch.noor.data.repository

import com.s1lverarch.noor.data.local.BookmarkEntity
import com.s1lverarch.noor.data.local.CachedAyahEntity
import com.s1lverarch.noor.data.local.NoorPreferences
import com.s1lverarch.noor.data.local.QuranDao
import com.s1lverarch.noor.data.local.QuranSeedData
import com.s1lverarch.noor.data.local.UserPreferencesState
import com.s1lverarch.noor.data.remote.QuranApiService
import com.s1lverarch.noor.domain.model.AyahItem
import com.s1lverarch.noor.domain.model.DayPrayerSchedule
import com.s1lverarch.noor.domain.model.QuranReciter
import com.s1lverarch.noor.domain.prayer.PrayerTimeCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

class NoorRepository(
  val preferences: NoorPreferences,
  private val quranDao: QuranDao,
  private val api: QuranApiService,
) {

  val bookmarks: Flow<List<BookmarkEntity>> = quranDao.getAllBookmarks()

  fun computeSchedule(
    prefs: UserPreferencesState,
    date: LocalDate = LocalDate.now(),
  ): DayPrayerSchedule {
    val zoneId =
      try {
        ZoneId.of(prefs.timeZoneId)
      } catch (_: Throwable) {
        ZoneId.systemDefault()
      }
    return PrayerTimeCalculator.calculateDaySchedule(
      date = date,
      latitude = prefs.latitude,
      longitude = prefs.longitude,
      zoneId = zoneId,
      method = prefs.calculationMethod,
      madhab = prefs.madhab,
      locale = Locale.forLanguageTag(prefs.language.code),
    )
  }

  suspend fun getSurahAyahs(
    surahNumber: Int,
    edition: String,
    reciter: QuranReciter,
  ): Result<List<AyahItem>> =
    withContext(Dispatchers.IO) {
      val cached = quranDao.getSurahAyahs(surahNumber, edition)
      if (cached.isNotEmpty()) {
        return@withContext Result.success(
          cached.map {
            AyahItem(
              surahNumber = it.surahNumber,
              ayahNumber = it.ayahNumber,
              arabicText = it.arabicText,
              translatedText = it.translatedText,
              juz = it.juz,
              audioUrl = reciter.ayahMp3Url(it.surahNumber, it.ayahNumber),
            )
          }
        )
      }

      try {
        val response = api.getSurahWithTranslation(surahNumber, edition)
        if (response.data.size >= 2) {
          val arabicEdition = response.data[0]
          val transEdition = response.data[1]
          val entities =
            arabicEdition.ayahs.mapIndexed { idx, ar ->
              val trText = transEdition.ayahs.getOrNull(idx)?.text.orEmpty()
              CachedAyahEntity(
                id = "${surahNumber}_${ar.numberInSurah}_$edition",
                surahNumber = surahNumber,
                ayahNumber = ar.numberInSurah,
                edition = edition,
                arabicText = ar.text,
                translatedText = trText,
                juz = ar.juz,
              )
            }
          quranDao.insertAyahs(entities)
          return@withContext Result.success(
            entities.map {
              AyahItem(
                surahNumber = it.surahNumber,
                ayahNumber = it.ayahNumber,
                arabicText = it.arabicText,
                translatedText = it.translatedText,
                juz = it.juz,
                audioUrl = reciter.ayahMp3Url(it.surahNumber, it.ayahNumber),
              )
            }
          )
        }
      } catch (e: Throwable) {
        val fallback = QuranSeedData.offlineFallbackAyahs(surahNumber, reciter)
        if (fallback.isNotEmpty()) {
          return@withContext Result.success(fallback)
        }
        return@withContext Result.failure(e)
      }

      val fallback = QuranSeedData.offlineFallbackAyahs(surahNumber, reciter)
      if (fallback.isNotEmpty()) {
        Result.success(fallback)
      } else {
        Result.failure(IllegalStateException("Unable to load Surah $surahNumber"))
      }
    }

  suspend fun toggleBookmark(
    surahNumber: Int,
    ayahNumber: Int,
    surahName: String,
    arabicPreview: String,
    isCurrentlyBookmarked: Boolean,
  ) {
    val id = "${surahNumber}_$ayahNumber"
    if (isCurrentlyBookmarked) {
      quranDao.deleteBookmark(id)
    } else {
      quranDao.insertBookmark(
        BookmarkEntity(
          id = id,
          surahNumber = surahNumber,
          ayahNumber = ayahNumber,
          surahName = surahName,
          arabicPreview = arabicPreview,
        )
      )
    }
  }
}

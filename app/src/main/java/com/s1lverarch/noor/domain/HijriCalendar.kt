/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Hijri calendar computed on the device with java.time (Umm al-Qura). No network.
 */
package com.s1lverarch.noor.domain

import java.time.LocalDate
import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale

data class IslamicEvent(val month: Int, val day: Int, val nameEn: String, val nameAr: String)

data class UpcomingEvent(val event: IslamicEvent, val date: LocalDate, val daysLeft: Long)

object HijriCalendar {
  val events: List<IslamicEvent> = listOf(
    IslamicEvent(1, 1, "Islamic New Year", "رأس السنة الهجرية"),
    IslamicEvent(1, 10, "Day of Ashura", "يوم عاشوراء"),
    IslamicEvent(3, 12, "Mawlid al-Nabi", "المولد النبوي"),
    IslamicEvent(7, 27, "Isra and Mi'raj", "الإسراء والمعراج"),
    IslamicEvent(8, 15, "Mid-Sha'ban (Nisf Sha'ban)", "ليلة النصف من شعبان"),
    IslamicEvent(9, 1, "Start of Ramadan", "بداية رمضان"),
    IslamicEvent(9, 27, "Laylat al-Qadr (approx.)", "ليلة القدر (تقريبًا)"),
    IslamicEvent(10, 1, "Eid al-Fitr", "عيد الفطر"),
    IslamicEvent(12, 9, "Day of Arafah", "يوم عرفة"),
    IslamicEvent(12, 10, "Eid al-Adha", "عيد الأضحى"),
  )

  fun today(): LocalDate = LocalDate.now()

  /** Today's Hijri date, formatted in the device locale, e.g. "19 Jumada II 1448". */
  fun todayText(locale: Locale = Locale.getDefault()): String =
    DateTimeFormatter.ofPattern("d MMMM yyyy", locale)
      .withChronology(HijrahChronology.INSTANCE)
      .format(today())

  /** The next [count] events on or after today, looking ahead two Hijri years. */
  fun upcoming(count: Int = 3): List<UpcomingEvent> {
    val now = today()
    val year = HijrahDate.from(now).get(ChronoField.YEAR_OF_ERA)
    val result = mutableListOf<UpcomingEvent>()
    for (y in year..year + 1) {
      for (e in events) {
        val date = runCatching { LocalDate.from(HijrahDate.of(y, e.month, e.day)) }.getOrNull()
          ?: continue
        if (!date.isBefore(now)) {
          result += UpcomingEvent(e, date, java.time.temporal.ChronoUnit.DAYS.between(now, date))
        }
      }
    }
    return result.sortedBy { it.date }.take(count)
  }
}

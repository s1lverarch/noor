package com.s1lverarch.noor

import com.s1lverarch.noor.domain.model.AsrMadhab
import com.s1lverarch.noor.domain.model.CalculationMethod
import com.s1lverarch.noor.domain.prayer.PrayerTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

class PrayerTimeCalculatorTest {

  @Test
  fun londonQiblaBearingIsEastSoutheast() {
    val bearing = PrayerTimeCalculator.calculateQiblaBearing(51.5074, -0.1278)
    assertTrue("Expected bearing ~119 deg, got $bearing", bearing in 117.0..121.0)
    assertEquals("ESE", PrayerTimeCalculator.cardinalDirection(bearing))
  }

  @Test
  fun ummAlQuraScheduleHasChronologicalOrderAnd90MinIshaOffset() {
    val schedule =
      PrayerTimeCalculator.calculateDaySchedule(
        date = LocalDate.of(2026, 3, 15),
        latitude = 21.4225,
        longitude = 39.8262,
        zoneId = ZoneId.of("Asia/Riyadh"),
        method = CalculationMethod.UMM_AL_QURA,
        madhab = AsrMadhab.SHAFI,
        locale = Locale.ENGLISH,
      )
    assertTrue(schedule.fajr.isBefore(schedule.sunrise))
    assertTrue(schedule.sunrise.isBefore(schedule.dhuhr))
    assertTrue(schedule.dhuhr.isBefore(schedule.asr))
    assertTrue(schedule.asr.isBefore(schedule.maghrib))
    assertTrue(schedule.maghrib.isBefore(schedule.isha))

    val maghribToIsha = Duration.between(schedule.maghrib, schedule.isha).toMinutes()
    assertEquals(90L, maghribToIsha)
    assertTrue(schedule.hijriDateText.contains("AH"))
  }

  @Test
  fun hanafiAsrIsLaterThanShafiAsr() {
    val date = LocalDate.of(2026, 6, 21)
    val zone = ZoneId.of("Europe/London")
    val shafi =
      PrayerTimeCalculator.calculateDaySchedule(
        date,
        51.5074,
        -0.1278,
        zone,
        CalculationMethod.MWL,
        AsrMadhab.SHAFI,
      )
    val hanafi =
      PrayerTimeCalculator.calculateDaySchedule(
        date,
        51.5074,
        -0.1278,
        zone,
        CalculationMethod.MWL,
        AsrMadhab.HANAFI,
      )
    assertTrue(hanafi.asr.isAfter(shafi.asr))
  }
}

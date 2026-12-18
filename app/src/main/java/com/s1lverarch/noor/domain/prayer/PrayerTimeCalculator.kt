package com.s1lverarch.noor.domain.prayer

import com.s1lverarch.noor.domain.model.AsrMadhab
import com.s1lverarch.noor.domain.model.CalculationMethod
import com.s1lverarch.noor.domain.model.DayPrayerSchedule
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object PrayerTimeCalculator {

  private const val KAABA_LAT = 21.422487
  private const val KAABA_LON = 39.826206
  private const val EARTH_RADIUS_KM = 6371.0

  fun calculateDaySchedule(
    date: LocalDate,
    latitude: Double,
    longitude: Double,
    zoneId: ZoneId,
    method: CalculationMethod,
    madhab: AsrMadhab,
    locale: Locale = Locale.getDefault(),
  ): DayPrayerSchedule {
    val instant = date.atTime(12, 0).atZone(zoneId).toInstant()
    val tzOffsetHours = zoneId.rules.getOffset(instant).totalSeconds / 3600.0

    val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - longitude / (15.0 * 24.0)
    val (declination, eqTime) = sunPosition(jd)

    val dhuhrHours = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqTime)
    val sunriseAngle = 0.833
    val sunriseDiff = sunAngleTimeDiff(latitude, declination, sunriseAngle)
    val sunriseHours = dhuhrHours - sunriseDiff
    val sunsetHours = dhuhrHours + sunriseDiff

    val fajrDiff = sunAngleTimeDiff(latitude, declination, method.fajrAngle)
    val fajrHours =
      if (fajrDiff.isNaN()) sunriseHours - 1.5 else dhuhrHours - fajrDiff

    val asrHours = dhuhrHours + asrTimeDiff(latitude, declination, madhab.shadowFactor)

    val ishaHours =
      if (method.ishaIntervalMinutes != null) {
        sunsetHours + (method.ishaIntervalMinutes / 60.0)
      } else {
        val ishaDiff = sunAngleTimeDiff(latitude, declination, method.ishaAngle)
        if (ishaDiff.isNaN()) sunsetHours + 1.5 else dhuhrHours + ishaDiff
      }

    val hijrahDate = HijrahDate.from(date)
    val hijriFormatted = formatHijriDate(hijrahDate, locale)
    val gregorianFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", locale)

    return DayPrayerSchedule(
      fajr = hoursToLocalTime(fajrHours),
      sunrise = hoursToLocalTime(sunriseHours),
      dhuhr = hoursToLocalTime(dhuhrHours),
      asr = hoursToLocalTime(asrHours),
      maghrib = hoursToLocalTime(sunsetHours),
      isha = hoursToLocalTime(ishaHours),
      hijriDateText = hijriFormatted,
      gregorianDateText = date.format(gregorianFormatter),
    )
  }

  fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
    val lat1 = Math.toRadians(latitude)
    val lon1 = Math.toRadians(longitude)
    val lat2 = Math.toRadians(KAABA_LAT)
    val lon2 = Math.toRadians(KAABA_LON)
    val dLon = lon2 - lon1

    val y = sin(dLon) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
    val bearing = Math.toDegrees(atan2(y, x))
    return (bearing + 360.0) % 360.0
  }

  fun distanceToKaabaKm(latitude: Double, longitude: Double): Double {
    val dLat = Math.toRadians(KAABA_LAT - latitude)
    val dLon = Math.toRadians(KAABA_LON - longitude)
    val a =
      sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(latitude)) *
          cos(Math.toRadians(KAABA_LAT)) *
          sin(dLon / 2) *
          sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return EARTH_RADIUS_KM * c
  }

  fun cardinalDirection(degrees: Double): String {
    val dirs = arrayOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")
    val index = (((degrees % 360.0) + 360.0) % 360.0 / 22.5).roundToInt() % 16
    return dirs[index]
  }

  private fun formatHijriDate(hijrahDate: HijrahDate, locale: Locale): String {
    return try {
      val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", locale)
      "${hijrahDate.format(formatter)} AH"
    } catch (_: Throwable) {
      val monthNames =
        listOf(
          "Muharram",
          "Safar",
          "Rabi' al-Awwal",
          "Rabi' al-Thani",
          "Jumada al-Ula",
          "Jumada al-Akhirah",
          "Rajab",
          "Sha'ban",
          "Ramadan",
          "Shawwal",
          "Dhu al-Qi'dah",
          "Dhu al-Hijjah",
        )
      val day = hijrahDate.get(java.time.temporal.ChronoField.DAY_OF_MONTH)
      val month = hijrahDate.get(java.time.temporal.ChronoField.MONTH_OF_YEAR)
      val year = hijrahDate.get(java.time.temporal.ChronoField.YEAR)
      "$day ${monthNames.getOrElse(month - 1) { "" }} $year AH"
    }
  }

  private fun julianDate(year: Int, month: Int, day: Int): Double {
    var y = year
    var m = month
    if (m <= 2) {
      y -= 1
      m += 12
    }
    val a = floor(y / 100.0)
    val b = 2 - a + floor(a / 4.0)
    return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
  }

  private fun sunPosition(jd: Double): Pair<Double, Double> {
    val d = jd - 2451545.0
    val g = fixAngle(357.529 + 0.98560028 * d)
    val q = fixAngle(280.459 + 0.98564736 * d)
    val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
    val e = 23.439 - 0.00000036 * d

    val ra = darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0
    val eqt = q / 15.0 - fixHour(ra)
    val decl = darcsin(dsin(e) * dsin(l))
    return decl to eqt
  }

  private fun sunAngleTimeDiff(latitude: Double, decl: Double, angle: Double): Double {
    val num = -dsin(angle) - dsin(latitude) * dsin(decl)
    val den = dcos(latitude) * dcos(decl)
    val ratio = num / den
    if (ratio < -1.0 || ratio > 1.0) return Double.NaN
    return darccos(ratio) / 15.0
  }

  private fun asrTimeDiff(latitude: Double, decl: Double, factor: Int): Double {
    val altitude = darccot(factor + dtan(abs(latitude - decl)))
    val num = dsin(altitude) - dsin(latitude) * dsin(decl)
    val den = dcos(latitude) * dcos(decl)
    val ratio = (num / den).coerceIn(-1.0, 1.0)
    return darccos(ratio) / 15.0
  }

  private fun hoursToLocalTime(hours: Double): LocalTime {
    val normalized = fixHour(hours)
    val totalMinutes = (normalized * 60.0).roundToInt().coerceIn(0, 23 * 60 + 59)
    return LocalTime.of(totalMinutes / 60, totalMinutes % 60)
  }

  private fun fixAngle(a: Double): Double {
    val res = a - 360.0 * floor(a / 360.0)
    return if (res < 0) res + 360.0 else res
  }

  private fun fixHour(a: Double): Double {
    val res = a - 24.0 * floor(a / 24.0)
    return if (res < 0) res + 24.0 else res
  }

  private fun dsin(d: Double) = sin(d * PI / 180.0)
  private fun dcos(d: Double) = cos(d * PI / 180.0)
  private fun dtan(d: Double) = tan(d * PI / 180.0)
  private fun darcsin(x: Double) = asin(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
  private fun darccos(x: Double) = acos(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
  private fun darctan2(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
  private fun darccot(x: Double) = atan(1.0 / x) * 180.0 / PI
}

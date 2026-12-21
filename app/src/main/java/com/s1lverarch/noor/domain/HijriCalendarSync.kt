/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Hijri calendar engine: local Umm al-Qura (java.time) + optional ICS feed sync
 * (Google Calendar secret ICS, Proton Calendar share link, or custom CalDAV/ICS URL).
 */
package com.s1lverarch.noor.domain

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class CalendarFeedEvent(
    val title: String,
    val date: LocalDate,
    val source: String,
)

object HijriCalendarSync {

    /**
     * Fetches and parses an iCalendar (.ics) feed (e.g. Google Calendar private ICS URL,
     * Proton Calendar public/shared ICS URL, or any CalDAV export).
     */
    suspend fun fetchIcsEvents(
        rawUrl: String,
        sourceLabel: String = "Calendar",
        maxEvents: Int = 24,
    ): Result<List<CalendarFeedEvent>> = withContext(Dispatchers.IO) {
        runCatching {
            val normalizedUrl = normalizeCalendarUrl(rawUrl.trim())
            require(normalizedUrl.startsWith("https://") || normalizedUrl.startsWith("http://")) {
                "Calendar feed must use http(s)://"
            }
            val conn = (URL(normalizedUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 10_000
                setRequestProperty("User-Agent", "Noor-Android/1.14")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            parseIcs(body, sourceLabel).take(maxEvents)
        }
    }

    internal fun normalizeCalendarUrl(url: String): String {
        return when {
            url.startsWith("webcal://") -> "https://" + url.removePrefix("webcal://")
            url.startsWith("webcals://") -> "https://" + url.removePrefix("webcals://")
            else -> url
        }
    }

    internal fun parseIcs(icsText: String, sourceLabel: String): List<CalendarFeedEvent> {
        val unfolded = icsText
            .replace("
 ", "")
            .replace("
	", "")
            .replace("
 ", "")
            .replace("
	", "")

        val blocks = unfolded.split("BEGIN:VEVENT").drop(1)
        val today = LocalDate.now()
        val events = mutableListOf<CalendarFeedEvent>()

        for (block in blocks) {
            val endIdx = block.indexOf("END:VEVENT")
            val slice = if (endIdx >= 0) block.substring(0, endIdx) else block
            val lines = slice.lines()

            var summary: String? = null
            var dtStart: LocalDate? = null

            for (line in lines) {
                when {
                    line.startsWith("SUMMARY") -> {
                        val idx = line.indexOf(':')
                        if (idx >= 0) {
                            summary = unescapeIcs(line.substring(idx + 1).trim())
                        }
                    }
                    line.startsWith("DTSTART") -> {
                        val idx = line.indexOf(':')
                        if (idx >= 0) {
                            dtStart = parseIcsDate(line.substring(idx + 1).trim())
                        }
                    }
                }
            }

            if (summary != null && dtStart != null && !dtStart.isBefore(today.minusDays(1))) {
                events += CalendarFeedEvent(title = summary, date = dtStart, source = sourceLabel)
            }
        }

        return events.sortedBy { it.date }
    }

    private fun parseIcsDate(raw: String): LocalDate? {
        val clean = raw.substringBefore('Z')
        return runCatching {
            when {
                clean.length == 8 -> LocalDate.parse(clean, DateTimeFormatter.BASIC_ISO_DATE)
                clean.contains('T') && clean.length >= 15 -> {
                    val dt = LocalDateTime.parse(clean.take(15), DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss"))
                    dt.atZone(ZoneId.systemDefault()).toLocalDate()
                }
                else -> OffsetDateTime.parse(raw).toLocalDate()
            }
        }.getOrNull()
    }

    private fun unescapeIcs(value: String): String =
        value.replace("\n", " ")
            .replace("\N", " ")
            .replace("\,", ",")
            .replace("\;", ";")
            .replace("\\", "\")

    fun daysFromToday(date: LocalDate): Long = ChronoUnit.DAYS.between(LocalDate.now(), date)
}

/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Liquid-glass monthly Hijri calendar card with Google / Proton ICS sync support.
 */
package com.s1lverarch.noor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.s1lverarch.noor.domain.CalendarFeedEvent
import com.s1lverarch.noor.domain.HijriCalendar
import com.s1lverarch.noor.domain.HijriCalendarSync
import com.s1lverarch.noor.ui.theme.LocalGlassSettings
import com.s1lverarch.noor.ui.theme.LocalNoorGlass
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale

@Composable
fun GlassHijriCalendarCard(
    modifier: Modifier = Modifier,
) {
    val glass = LocalGlassSettings.current
    val noorGlass = LocalNoorGlass.current
    val scope = rememberCoroutineScope()

    val todayHijri = remember { HijriDate.from(LocalDate.now()) }
    var yearOffset by remember { mutableIntStateOf(0) }
    var monthOffset by remember { mutableIntStateOf(0) }

    val targetHijri = remember(yearOffset, monthOffset) {
        val base = todayHijri.with(ChronoField.DAY_OF_MONTH, 1)
        val totalMonths = (base.get(ChronoField.YEAR_OF_ERA) * 12 + (base.get(ChronoField.MONTH_OF_YEAR) - 1)) +
            yearOffset * 12 + monthOffset
        val y = Math.floorDiv(totalMonths, 12)
        val m = Math.floorMod(totalMonths, 12) + 1
        runCatching { HijrahDate.of(y, m, 1) }.getOrDefault(base)
    }

    val monthTitle = remember(targetHijri) {
        DateTimeFormatter.ofPattern("MMMM", Locale.getDefault())
            .withChronology(HijrahChronology.INSTANCE)
            .format(targetHijri)
            .uppercase(Locale.getDefault())
    }
    val yearText = targetHijri.get(ChronoField.YEAR_OF_ERA).toString()
    val lengthOfMonth = remember(targetHijri) { targetHijri.lengthOfMonth() }
    val firstDayOfWeek = remember(targetHijri) { DayOfWeek.from(targetHijri) }
    val leadingBlanks = (firstDayOfWeek.value % 7) // SUN = 0 .. SAT = 6

    var showSyncEditor by remember { mutableStateOf(false) }
    var googleIcsUrl by remember { mutableStateOf("") }
    var protonIcsUrl by remember { mutableStateOf("") }
    var syncedEvents by remember { mutableStateOf<List<CalendarFeedEvent>>(emptyList()) }
    var syncStatus by remember { mutableStateOf("Umm al-Qura (offline ready)") }

    fun syncFeeds() {
        scope.launch {
            val collected = mutableListOf<CalendarFeedEvent>()
            val statuses = mutableListOf<String>()

            if (googleIcsUrl.isNotBlank()) {
                HijriCalendarSync.fetchIcsEvents(googleIcsUrl, "Google").fold(
                    onSuccess = {
                        collected += it
                        statuses += "Google (${it.size})"
                    },
                    onFailure = { statuses += "Google err" },
                )
            }
            if (protonIcsUrl.isNotBlank()) {
                HijriCalendarSync.fetchIcsEvents(protonIcsUrl, "Proton").fold(
                    onSuccess = {
                        collected += it
                        statuses += "Proton (${it.size})"
                    },
                    onFailure = { statuses += "Proton err" },
                )
            }

            syncedEvents = collected.sortedBy { it.date }
            syncStatus = if (statuses.isEmpty()) {
                "Umm al-Qura (offline ready)"
            } else {
                statuses.joinToString(" · ")
            }
        }
    }

    LaunchedEffect(Unit) {
        if (googleIcsUrl.isNotBlank() || protonIcsUrl.isNotBlank()) {
            syncFeeds()
        }
    }

    val cardShape = RoundedCornerShape(26.dp)
    val glassBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surface.copy(alpha = glass.fillAlpha.coerceIn(0.32f, 0.72f)),
            noorGlass.glassFillElevated.copy(alpha = 0.42f),
        ),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(glassBrush)
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        noorGlass.glassStrokeStart,
                        glass.accent.copy(alpha = 0.45f),
                        noorGlass.glassStrokeEnd,
                    ),
                ),
                cardShape,
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Frosted header bar matching the reference calendar aesthetic
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = if (noorGlass.isDark) 0.08f else 0.24f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = monthTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = yearText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(onClick = { showSyncEditor = !showSyncEditor }, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "Sync Google or Proton Calendar",
                        tint = glass.accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Weekday headers
        val days = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
        Row(modifier = Modifier.fillMaxWidth()) {
            days.forEachIndexed { idx, d ->
                val isTodayCol = idx == (DayOfWeek.from(todayHijri).value % 7) &&
                    targetHijri.get(ChronoField.YEAR_OF_ERA) == todayHijri.get(ChronoField.YEAR_OF_ERA) &&
                    targetHijri.get(ChronoField.MONTH_OF_YEAR) == todayHijri.get(ChronoField.MONTH_OF_YEAR)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isTodayCol) Color.White.copy(alpha = 0.16f) else Color.Transparent)
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = d,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)),
        )

        // Month grid
        val totalCells = leadingBlanks + lengthOfMonth
        val rows = (totalCells + 6) / 7
        val currentMonthEvents = remember(targetHijri) {
            val y = targetHijri.get(ChronoField.YEAR_OF_ERA)
            val m = targetHijri.get(ChronoField.MONTH_OF_YEAR)
            HijriCalendar.events.filter { it.month == m }.map { it.day }.toSet()
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (c in 0 until 7) {
                        val cellIndex = r * 7 + c
                        val dayNum = cellIndex - leadingBlanks + 1
                        if (dayNum in 1..lengthOfMonth) {
                            val isToday = dayNum == todayHijri.get(ChronoField.DAY_OF_MONTH) &&
                                targetHijri.get(ChronoField.MONTH_OF_YEAR) == todayHijri.get(ChronoField.MONTH_OF_YEAR) &&
                                targetHijri.get(ChronoField.YEAR_OF_ERA) == todayHijri.get(ChronoField.YEAR_OF_ERA)
                            val hasEvent = dayNum in currentMonthEvents

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isToday -> glass.accent.copy(alpha = 0.35f)
                                            hasEvent -> glass.accent.copy(alpha = 0.14f)
                                            else -> Color.Transparent
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                    )
                                    if (hasEvent) {
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .clip(CircleShape)
                                                .background(glass.accent),
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        }
                    }
                }
            }
        }

        // Optional Google / Proton ICS sync panel
        if (showSyncEditor) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.35f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Calendar ICS Feeds (Google & Proton)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = googleIcsUrl,
                    onValueChange = { googleIcsUrl = it },
                    singleLine = true,
                    label = { Text("Google Calendar ICS URL") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = protonIcsUrl,
                    onValueChange = { protonIcsUrl = it },
                    singleLine = true,
                    label = { Text("Proton Calendar ICS / webcal URL") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = { showSyncEditor = false }) { Text("Close") }
                    TextButton(onClick = { syncFeeds() }) { Text("Sync Now") }
                }
            }
        }

        // Synced events preview if any
        if (syncedEvents.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                syncedEvents.take(3).forEach { ev ->
                    Text(
                        text = "[${ev.source}] ${ev.date} — ${ev.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                    )
                }
            }
        }

        // Bottom navigation arrows matching the reference card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = if (noorGlass.isDark) 0.14f else 0.35f))
                    .clickable { monthOffset -= 1 }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous Hijri month",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }

            Text(
                text = syncStatus,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = if (noorGlass.isDark) 0.14f else 0.35f))
                    .clickable { monthOffset += 1 }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next Hijri month",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

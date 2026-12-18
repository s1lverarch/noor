package com.s1lverarch.noor.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.s1lverarch.noor.data.local.UserPreferencesState
import com.s1lverarch.noor.domain.model.PrayerType
import com.s1lverarch.noor.domain.prayer.PrayerTimeCalculator
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale

object AdhanScheduler {

  const val CHANNEL_ADHAN_ID = "noor_adhan_channel"
  const val CHANNEL_REMINDER_ID = "noor_reminder_channel"
  const val EXTRA_PRAYER_KEY = "extra_prayer_key"
  const val EXTRA_IS_REMINDER = "extra_is_reminder"
  const val EXTRA_ADHAN_SOUND_ID = "extra_adhan_sound_id"

  fun createNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

      val adhanChannel =
        NotificationChannel(
            CHANNEL_ADHAN_ID,
            "Adhan Prayer Alerts",
            NotificationManager.IMPORTANCE_HIGH,
          )
          .apply {
            description = "Customizable Adhan notifications at prayer times"
            enableVibration(true)
          }

      val reminderChannel =
        NotificationChannel(
            CHANNEL_REMINDER_ID,
            "Pre-Adhan Reminders",
            NotificationManager.IMPORTANCE_DEFAULT,
          )
          .apply {
            description = "Gentle reminders before prayer time begins"
          }

      manager.createNotificationChannel(adhanChannel)
      manager.createNotificationChannel(reminderChannel)
    }
  }

  fun scheduleNextDayAlarms(context: Context, prefs: UserPreferencesState) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val zoneId =
      try {
        ZoneId.of(prefs.timeZoneId)
      } catch (_: Throwable) {
        ZoneId.systemDefault()
      }

    val today = LocalDate.now(zoneId)
    val now = LocalDateTime.now(zoneId)

    listOf(today, today.plusDays(1)).forEachIndexed { dayIndex, date ->
      val schedule =
        PrayerTimeCalculator.calculateDaySchedule(
          date = date,
          latitude = prefs.latitude,
          longitude = prefs.longitude,
          zoneId = zoneId,
          method = prefs.calculationMethod,
          madhab = prefs.madhab,
          locale = Locale.forLanguageTag(prefs.language.code),
        )

      PrayerType.entries.forEach { prayer ->
        val enabled = prefs.isNotifEnabled(prayer)
        val triggerTime = LocalDateTime.of(date, schedule.timeFor(prayer))
        val requestCode = dayIndex * 100 + prayer.ordinal * 2
        val reminderCode = requestCode + 1

        cancelAlarm(context, alarmManager, requestCode)
        cancelAlarm(context, alarmManager, reminderCode)

        if (enabled && triggerTime.isAfter(now)) {
          val triggerMillis = triggerTime.atZone(zoneId).toInstant().toEpochMilli()
          setAlarm(
            context = context,
            alarmManager = alarmManager,
            requestCode = requestCode,
            triggerAtMillis = triggerMillis,
            prayer = prayer,
            isReminder = false,
            soundId = prefs.adhanSound.id,
          )

          if (prefs.reminderOffsetMinutes > 0 && prayer.isObligatory) {
            val reminderTime = triggerTime.minusMinutes(prefs.reminderOffsetMinutes.toLong())
            if (reminderTime.isAfter(now)) {
              val reminderMillis = reminderTime.atZone(zoneId).toInstant().toEpochMilli()
              setAlarm(
                context = context,
                alarmManager = alarmManager,
                requestCode = reminderCode,
                triggerAtMillis = reminderMillis,
                prayer = prayer,
                isReminder = true,
                soundId = prefs.adhanSound.id,
              )
            }
          }
        }
      }
    }
  }

  private fun setAlarm(
    context: Context,
    alarmManager: AlarmManager,
    requestCode: Int,
    triggerAtMillis: Long,
    prayer: PrayerType,
    isReminder: Boolean,
    soundId: String,
  ) {
    val intent =
      Intent(context, AdhanAlarmReceiver::class.java).apply {
        putExtra(EXTRA_PRAYER_KEY, prayer.key)
        putExtra(EXTRA_IS_REMINDER, isReminder)
        putExtra(EXTRA_ADHAN_SOUND_ID, soundId)
      }
    val pi =
      PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val canExact =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        alarmManager.canScheduleExactAlarms()
      } else {
        true
      }

    if (canExact) {
      alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    } else {
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }
  }

  private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
    val intent = Intent(context, AdhanAlarmReceiver::class.java)
    val pi =
      PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
      )
    if (pi != null) {
      alarmManager.cancel(pi)
      pi.cancel()
    }
  }
}

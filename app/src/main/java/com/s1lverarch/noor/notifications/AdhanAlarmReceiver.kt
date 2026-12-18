package com.s1lverarch.noor.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.s1lverarch.noor.MainActivity
import com.s1lverarch.noor.R
import com.s1lverarch.noor.domain.model.AdhanSoundOption
import com.s1lverarch.noor.domain.model.PrayerType
import com.s1lverarch.noor.media.NoorAudioController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AdhanAlarmReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    AdhanScheduler.createNotificationChannels(context)
    val prayerKey = intent.getStringExtra(AdhanScheduler.EXTRA_PRAYER_KEY) ?: PrayerType.FAJR.key
    val isReminder = intent.getBooleanExtra(AdhanScheduler.EXTRA_IS_REMINDER, false)
    val soundId = intent.getStringExtra(AdhanScheduler.EXTRA_ADHAN_SOUND_ID) ?: AdhanSoundOption.MAKKAH.id

    val prayer = PrayerType.entries.find { it.key == prayerKey } ?: PrayerType.FAJR
    val prayerLabel =
      when (prayer) {
        PrayerType.FAJR -> context.getString(R.string.prayer_fajr)
        PrayerType.SUNRISE -> context.getString(R.string.prayer_sunrise)
        PrayerType.DHUHR -> context.getString(R.string.prayer_dhuhr)
        PrayerType.ASR -> context.getString(R.string.prayer_asr)
        PrayerType.MAGHRIB -> context.getString(R.string.prayer_maghrib)
        PrayerType.ISHA -> context.getString(R.string.prayer_isha)
      }

    showNotification(context, prayerLabel, isReminder, soundId)
  }

  companion object {
    fun showNotification(
      context: Context,
      prayerLabel: String,
      isReminder: Boolean,
      soundId: String,
    ) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val granted =
          ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) return
      }

      val openIntent =
        Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
      val contentPendingIntent =
        PendingIntent.getActivity(
          context,
          prayerLabel.hashCode(),
          openIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

      val title =
        if (isReminder) {
          "$prayerLabel approaching"
        } else {
          "Time for $prayerLabel"
        }
      val body =
        if (isReminder) {
          "Prepare for $prayerLabel prayer • Noor"
        } else {
          "Allahu Akbar • Hayya 'ala-s-Salah"
        }

      val channelId =
        if (isReminder) AdhanScheduler.CHANNEL_REMINDER_ID else AdhanScheduler.CHANNEL_ADHAN_ID

      val soundOption =
        AdhanSoundOption.entries.find { it.id == soundId } ?: AdhanSoundOption.MAKKAH

      val notificationBuilder =
        NotificationCompat.Builder(context, channelId)
          .setSmallIcon(R.drawable.ic_launcher_foreground)
          .setContentTitle(title)
          .setContentText(body)
          .setPriority(
            if (isReminder) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH
          )
          .setAutoCancel(true)
          .setContentIntent(contentPendingIntent)

      if (soundOption == AdhanSoundOption.SILENT) {
        notificationBuilder.setSilent(true)
      } else if (!isReminder) {
        val defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        notificationBuilder.setSound(defaultSound)
      }

      NotificationManagerCompat.from(context)
        .notify(prayerLabel.hashCode() + if (isReminder) 1 else 0, notificationBuilder.build())

      // Play Adhan stream or soft chime when triggered (non-reminder & non-silent)
      if (!isReminder && soundOption != AdhanSoundOption.SILENT) {
        val streamUrl = soundOption.streamUrl
        if (streamUrl != null) {
          NoorAudioController.playAdhanUrl(context, streamUrl, "Adhan • $prayerLabel")
        } else {
          playSoftChime()
        }
      }
    }

    private fun playSoftChime() {
      CoroutineScope(Dispatchers.Default).launch {
        try {
          val tone = ToneGenerator(android.media.AudioManager.STREAM_NOTIFICATION, 70)
          tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 350)
          delay(450)
          tone.release()
        } catch (_: Throwable) {
        }
      }
    }
  }
}

package com.s1lverarch.noor.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.s1lverarch.noor.data.local.NoorPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val action = intent.action ?: return
    if (
      action == Intent.ACTION_BOOT_COMPLETED ||
        action == Intent.ACTION_TIME_CHANGED ||
        action == Intent.ACTION_TIMEZONE_CHANGED
    ) {
      val pendingResult = goAsync()
      CoroutineScope(Dispatchers.IO).launch {
        try {
          val prefs = NoorPreferences(context.applicationContext).state.first()
          AdhanScheduler.scheduleNextDayAlarms(context.applicationContext, prefs)
        } finally {
          pendingResult.finish()
        }
      }
    }
  }
}

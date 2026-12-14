package com.example

import android.app.Application
import com.example.data.local.NoorPreferences
import com.example.data.local.QuranDatabase
import com.example.data.remote.QuranApiService
import com.example.data.repository.NoorRepository
import com.example.notifications.AdhanScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NoorApplication : Application() {

  lateinit var repository: NoorRepository
    private set

  private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onCreate() {
    super.onCreate()
    AdhanScheduler.createNotificationChannels(this)

    val prefs = NoorPreferences(this)
    val db = QuranDatabase.getInstance(this)
    val api = QuranApiService.create()
    repository = NoorRepository(prefs, db.quranDao(), api)

    appScope.launch {
      val currentPrefs = prefs.state.first()
      AdhanScheduler.scheduleNextDayAlarms(this@NoorApplication, currentPrefs)
    }
  }
}

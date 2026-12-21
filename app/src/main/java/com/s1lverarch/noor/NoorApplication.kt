_

















021
+
+
+
+
package com.s1lverarch.noor

import android.app.Application
import com.s1lverarch.noor.data.local.NoorPreferences
import com.s1lverarch.noor.data.local.QuranDatabase
import com.s1lverarch.noor.data.remote.QuranApiService
import com.s1lverarch.noor.data.repository.NoorRepository
import com.s1lverarch.noor.notifications.AdhanScheduler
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

package com.s1lverarch.noor.auto

import android.content.Intent
import android.content.pm.ApplicationInfo
import androidx.car.app.CarAppService
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.hardware.CarHardwareManager
import androidx.car.app.hardware.common.CarValue
import androidx.car.app.hardware.common.OnCarDataAvailableListener
import androidx.car.app.hardware.info.CarSensors
import androidx.car.app.hardware.info.Compass
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.car.app.validation.HostValidator
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.s1lverarch.noor.data.local.NoorPreferences
import com.s1lverarch.noor.data.local.UserPreferencesState
import com.s1lverarch.noor.domain.model.PrayerType
import com.s1lverarch.noor.domain.prayer.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class NoorCarAppService : CarAppService() {

  override fun createHostValidator(): HostValidator {
    return if ((applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
      HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    } else {
      HostValidator.Builder(applicationContext)
        .addAllowedHosts(androidx.car.app.R.array.hosts_allowlist_sample)
        .build()
    }
  }

  override fun onCreateSession(): Session = NoorCarSession()
}

class NoorCarSession : Session() {
  override fun onCreateScreen(intent: Intent): Screen {
    return NoorCarHomeScreen(carContext)
  }
}

class NoorCarHomeScreen(carContext: CarContext) : Screen(carContext) {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
  private var prefs = UserPreferencesState()

  init {
    lifecycle.addObserver(
      object : DefaultLifecycleObserver {
        override fun onStart(owner: LifecycleOwner) {
          scope.launch {
            prefs = NoorPreferences(carContext.applicationContext).state.first()
            invalidate()
          }
        }

        override fun onDestroy(owner: LifecycleOwner) {
          scope.cancel()
        }
      }
    )
  }

  override fun onGetTemplate(): Template {
    val zoneId =
      try {
        ZoneId.of(prefs.timeZoneId)
      } catch (_: Throwable) {
        ZoneId.systemDefault()
      }
    val schedule =
      PrayerTimeCalculator.calculateDaySchedule(
        date = LocalDate.now(zoneId),
        latitude = prefs.latitude,
        longitude = prefs.longitude,
        zoneId = zoneId,
        method = prefs.calculationMethod,
        madhab = prefs.madhab,
        locale = Locale.forLanguageTag(prefs.language.code),
      )
    val formatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    val qiblaBearing =
      PrayerTimeCalculator.calculateQiblaBearing(prefs.latitude, prefs.longitude).roundToInt()
    val cardinal = PrayerTimeCalculator.cardinalDirection(qiblaBearing.toDouble())

    val listBuilder = ItemList.Builder()
    PrayerType.entries.forEach { prayer ->
      val name = prayer.name.lowercase().replaceFirstChar { it.uppercase() }
      val timeStr = schedule.timeFor(prayer).format(formatter)
      listBuilder.addItem(
        Row.Builder()
          .setTitle(name)
          .addText(
            if (prayer.isObligatory) "$timeStr • Iqamah +${prefs.iqamahOffset(prayer)}m"
            else timeStr
          )
          .build()
      )
    }

    val qiblaAction =
      Action.Builder()
        .setTitle("Qibla $qiblaBearing° $cardinal")
        .setOnClickListener { screenManager.push(QiblaCarScreen(carContext, prefs)) }
        .build()

    return ListTemplate.Builder()
      .setTitle("Noor • ${prefs.cityName}")
      .setHeaderAction(Action.APP_ICON)
      .setActionStrip(ActionStrip.Builder().addAction(qiblaAction).build())
      .setSingleList(listBuilder.build())
      .build()
  }
}

class QiblaCarScreen(
  carContext: CarContext,
  private val prefs: UserPreferencesState,
) : Screen(carContext) {

  private var vehicleHeading: Float? = null
  private val compassListener =
    OnCarDataAvailableListener<Compass> { data ->
      if (data.orientations.status == CarValue.STATUS_SUCCESS) {
        val azimuth = data.orientations.value?.firstOrNull()
        if (azimuth != null) {
          vehicleHeading = ((azimuth % 360f) + 360f) % 360f
          invalidate()
        }
      }
    }

  init {
    lifecycle.addObserver(
      object : DefaultLifecycleObserver {
        override fun onStart(owner: LifecycleOwner) {
          if (carContext.carAppApiLevel >= 3) {
            try {
              val sensors =
                carContext.getCarService(CarHardwareManager::class.java).carSensors
              sensors.addCompassListener(
                CarSensors.UPDATE_RATE_NORMAL,
                carContext.mainExecutor,
                compassListener,
              )
            } catch (_: Throwable) {
            }
          }
        }

        override fun onStop(owner: LifecycleOwner) {
          if (carContext.carAppApiLevel >= 3) {
            try {
              val sensors =
                carContext.getCarService(CarHardwareManager::class.java).carSensors
              sensors.removeCompassListener(compassListener)
            } catch (_: Throwable) {
            }
          }
        }
      }
    )
  }

  override fun onGetTemplate(): Template {
    val qiblaBearing =
      PrayerTimeCalculator.calculateQiblaBearing(prefs.latitude, prefs.longitude)
    val distanceKm =
      PrayerTimeCalculator.distanceToKaabaKm(prefs.latitude, prefs.longitude).roundToInt()
    val cardinal = PrayerTimeCalculator.cardinalDirection(qiblaBearing)

    val headingText =
      vehicleHeading?.let { heading ->
        val diff = ((qiblaBearing.toFloat() - heading + 540f) % 360f) - 180f
        when {
          abs(diff) <= 8f -> "Aligned ahead (${heading.roundToInt()}°)"
          diff > 0f -> "Turn ${diff.roundToInt()}° right toward Qibla"
          else -> "Turn ${abs(diff).roundToInt()}° left toward Qibla"
        }
      } ?: "True Qibla bearing from North: ${qiblaBearing.roundToInt()}° $cardinal"

    val pane =
      Pane.Builder()
        .addRow(
          Row.Builder()
            .setTitle("Qibla Bearing: ${qiblaBearing.roundToInt()}° ($cardinal)")
            .addText(headingText)
            .build()
        )
        .addRow(
          Row.Builder()
            .setTitle("Kaaba Distance: $distanceKm km")
            .addText("Location: ${prefs.cityName}")
            .build()
        )
        .addAction(
          Action.Builder()
            .setTitle("Prayer Times")
            .setOnClickListener { screenManager.pop() }
            .build()
        )
        .build()

    return PaneTemplate.Builder(pane)
      .setTitle("Noor Qibla Compass")
      .setHeaderAction(Action.BACK)
      .build()
  }
}

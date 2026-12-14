package com.example.domain.qibla

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

data class DetectedLocation(
  val latitude: Double,
  val longitude: Double,
  val city: String,
  val country: String,
  val timeZoneId: String,
)

object LocationHelper {

  @SuppressLint("MissingPermission")
  suspend fun detectCurrentLocation(context: Context): DetectedLocation? =
    withContext(Dispatchers.IO) {
      val fused = LocationServices.getFusedLocationProviderClient(context)
      var location: Location? = null
      try {
        location =
          suspendCancellableCoroutine { cont ->
            val cts = CancellationTokenSource()
            fused
              .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
              .addOnSuccessListener { loc -> cont.resume(loc) }
              .addOnFailureListener { cont.resume(null) }
            cont.invokeOnCancellation { cts.cancel() }
          }
      } catch (_: Throwable) {
      }

      if (location == null) {
        try {
          val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
          location =
            lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
              ?: lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        } catch (_: Throwable) {
        }
      }

      val loc = location ?: return@withContext null
      var cityName = "Current Location"
      var countryName = ""

      try {
        val geocoder = Geocoder(context, Locale.getDefault())
        @Suppress("DEPRECATION")
        val addresses = geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
        val first = addresses?.firstOrNull()
        if (first != null) {
          cityName = first.locality ?: first.subAdminArea ?: first.adminArea ?: cityName
          countryName = first.countryName.orEmpty()
        }
      } catch (_: Throwable) {
      }

      DetectedLocation(
        latitude = loc.latitude,
        longitude = loc.longitude,
        city = cityName,
        country = countryName,
        timeZoneId = TimeZone.getDefault().id,
      )
    }
}

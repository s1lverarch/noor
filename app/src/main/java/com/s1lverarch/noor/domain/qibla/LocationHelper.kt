package com.s1lverarch.noor.domain.qibla

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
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
      val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null
      var location: Location? = null

      val providers = listOf(
        LocationManager.NETWORK_PROVIDER,
        LocationManager.GPS_PROVIDER,
        LocationManager.PASSIVE_PROVIDER,
      ).filter { provider ->
        try {
          lm.isProviderEnabled(provider)
        } catch (_: Throwable) {
          false
        }
      }

      if (providers.isNotEmpty()) {
        try {
          location = withTimeoutOrNull(8_000L) {
            suspendCancellableCoroutine { cont ->
              val listeners = mutableListOf<LocationListener>()
              fun cleanup() {
                listeners.forEach { listener ->
                  try {
                    lm.removeUpdates(listener)
                  } catch (_: Throwable) {
                  }
                }
                listeners.clear()
              }

              cont.invokeOnCancellation { cleanup() }

              for (provider in providers) {
                val listener = object : LocationListener {
                  override fun onLocationChanged(loc: Location) {
                    if (cont.isActive) {
                      cleanup()
                      cont.resume(loc)
                    }
                  }
                }
                listeners += listener
                try {
                  lm.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                } catch (_: Throwable) {
                }
              }
            }
          }
        } catch (_: Throwable) {
        }
      }

      if (location == null) {
        try {
          location = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
          ).firstNotNullOfOrNull { provider ->
            try {
              lm.getLastKnownLocation(provider)
            } catch (_: Throwable) {
              null
            }
          }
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

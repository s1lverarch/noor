package com.s1lverarch.noor.domain.qibla

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class CompassReading(
  val azimuthDegrees: Float = 0f,
  val isAvailable: Boolean = true,
  val needsCalibration: Boolean = false,
)

class QiblaCompassManager(context: Context) {

  private val sensorManager =
    context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

  fun observeAzimuth(): Flow<CompassReading> = callbackFlow {
    val sm = sensorManager
    if (sm == null) {
      trySend(CompassReading(0f, isAvailable = false, needsCalibration = false))
      awaitClose { }
      return@callbackFlow
    }

    val rotationSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    val accelSensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val magSensor = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    if (rotationSensor == null && (accelSensor == null || magSensor == null)) {
      trySend(CompassReading(0f, isAvailable = false, needsCalibration = false))
      awaitClose { }
      return@callbackFlow
    }

    var smoothSin = 0.0
    var smoothCos = 1.0
    var initialized = false
    var needsCalibration = false

    val gravity = FloatArray(3)
    val geomagnetic = FloatArray(3)
    var hasGravity = false
    var hasMag = false

    fun emitSmoothed(rawDegrees: Float) {
      val rad = Math.toRadians(rawDegrees.toDouble())
      val alpha = 0.15
      if (!initialized) {
        smoothSin = sin(rad)
        smoothCos = cos(rad)
        initialized = true
      } else {
        smoothSin = smoothSin * (1.0 - alpha) + sin(rad) * alpha
        smoothCos = smoothCos * (1.0 - alpha) + cos(rad) * alpha
      }
      val smoothedDeg = ((Math.toDegrees(atan2(smoothSin, smoothCos)) + 360.0) % 360.0).toFloat()
      trySend(
        CompassReading(
          azimuthDegrees = smoothedDeg,
          isAvailable = true,
          needsCalibration = needsCalibration,
        )
      )
    }

    val listener =
      object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
          when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
              val rotMatrix = FloatArray(9)
              val orientation = FloatArray(3)
              SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
              SensorManager.getOrientation(rotMatrix, orientation)
              val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
              emitSmoothed(deg)
            }
            Sensor.TYPE_ACCELEROMETER -> {
              System.arraycopy(event.values, 0, gravity, 0, 3)
              hasGravity = true
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
              System.arraycopy(event.values, 0, geomagnetic, 0, 3)
              hasMag = true
              if (hasGravity && hasMag) {
                val r = FloatArray(9)
                val i = FloatArray(9)
                if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                  val orientation = FloatArray(3)
                  SensorManager.getOrientation(r, orientation)
                  val deg =
                    ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                  emitSmoothed(deg)
                }
              }
            }
          }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
          if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD ||
            sensor?.type == Sensor.TYPE_ROTATION_VECTOR
          ) {
            needsCalibration = accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW
          }
        }
      }

    if (rotationSensor != null) {
      sm.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
    } else {
      sm.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
      sm.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
    }

    awaitClose { sm.unregisterListener(listener) }
  }
}

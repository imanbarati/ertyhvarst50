package com.example.ui.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.atan2
import kotlin.math.sqrt

@Immutable
data class GardenSensorSnapshot(
    val hasLightSensor: Boolean = false,
    val lightLux: Float = 0f,
    val hasAccelerometer: Boolean = false,
    val hasMagnetometer: Boolean = false,
    val pitchDeg: Float = 0f,
    val rollDeg: Float = 0f,
    val azimuthDeg: Float = 0f,
    val hasTempSensor: Boolean = false,
    val ambientTempC: Float = 0f,
    val hasHumiditySensor: Boolean = false,
    val relativeHumidityPct: Float = 0f,
    val hasPressureSensor: Boolean = false,
    val pressureHpa: Float = 0f
) {
    val isStackLevel: Boolean
        get() = hasAccelerometer && kotlin.math.abs(pitchDeg) <= 2.5f && kotlin.math.abs(rollDeg) <= 2.5f

    val hasCompass: Boolean
        get() = hasAccelerometer && hasMagnetometer

    // Degrees clockwise from North (0=N, 90=E, 180=S, 270=W)
    val cardinalDirection: String
        get() = when (((azimuthDeg % 360f) + 360f) % 360f) {
            in 22.5f..67.5f -> "NE"
            in 67.5f..112.5f -> "E"
            in 112.5f..157.5f -> "SE"
            in 157.5f..202.5f -> "S"
            in 202.5f..247.5f -> "SW"
            in 247.5f..292.5f -> "W"
            in 292.5f..337.5f -> "NW"
            else -> "N"
        }

    val cardinalDirectionFa: String
        get() = when (cardinalDirection) {
            "NE" -> "شمال‌شرق"
            "E" -> "شرق"
            "SE" -> "جنوب‌شرق"
            "S" -> "جنوب"
            "SW" -> "جنوب‌غرب"
            "W" -> "غرب"
            "NW" -> "شمال‌غرب"
            else -> "شمال"
        }
}

@Composable
fun rememberGardenSensorSnapshot(): GardenSensorSnapshot {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val displayManager = remember(context) {
        context.getSystemService(DisplayManager::class.java)
    }

    val lightSensor = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) }
    val accelSensor = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val magSensor = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) }
    val tempSensor = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE) }
    val humidSensor = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_RELATIVE_HUMIDITY) }
    val pressSensor = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE) }

    var snapshot by remember {
        mutableStateOf(
            GardenSensorSnapshot(
                hasLightSensor = lightSensor != null,
                hasAccelerometer = accelSensor != null,
                hasMagnetometer = magSensor != null,
                hasTempSensor = tempSensor != null,
                hasHumiditySensor = humidSensor != null,
                hasPressureSensor = pressSensor != null
            )
        )
    }

    DisposableEffect(sensorManager, lifecycleOwner) {
        val gravity = FloatArray(3)
        val geomag = FloatArray(3)
        var hasGravityData = false
        var hasMagData = false
        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_LIGHT -> {
                        snapshot = snapshot.copy(lightLux = event.values[0])
                    }
                    Sensor.TYPE_AMBIENT_TEMPERATURE -> {
                        snapshot = snapshot.copy(ambientTempC = event.values[0])
                    }
                    Sensor.TYPE_RELATIVE_HUMIDITY -> {
                        snapshot = snapshot.copy(relativeHumidityPct = event.values[0])
                    }
                    Sensor.TYPE_PRESSURE -> {
                        snapshot = snapshot.copy(pressureHpa = event.values[0])
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        val alpha = 0.8f
                        gravity[0] = alpha * gravity[0] + (1 - alpha) * event.values[0]
                        gravity[1] = alpha * gravity[1] + (1 - alpha) * event.values[1]
                        gravity[2] = alpha * gravity[2] + (1 - alpha) * event.values[2]
                        hasGravityData = true

                        val gx = gravity[0]
                        val gy = gravity[1]
                        val gz = gravity[2]
                        val roll = Math.toDegrees(atan2(gx.toDouble(), sqrt((gy * gy + gz * gz).toDouble()))).toFloat()
                        val pitch = Math.toDegrees(atan2(gy.toDouble(), sqrt((gx * gx + gz * gz).toDouble()))).toFloat()

                        var newAzimuth = snapshot.azimuthDeg
                        if (hasMagData) {
                            newAzimuth = computeAzimuth(
                                displayManager,
                                gravity,
                                geomag,
                                rotationMatrix,
                                remappedMatrix,
                                orientationAngles
                            ) ?: newAzimuth
                        }
                        snapshot = snapshot.copy(pitchDeg = pitch, rollDeg = roll, azimuthDeg = newAzimuth)
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        val alpha = 0.8f
                        geomag[0] = alpha * geomag[0] + (1 - alpha) * event.values[0]
                        geomag[1] = alpha * geomag[1] + (1 - alpha) * event.values[1]
                        geomag[2] = alpha * geomag[2] + (1 - alpha) * event.values[2]
                        hasMagData = true

                        if (hasGravityData) {
                            val newAzimuth = computeAzimuth(
                                displayManager,
                                gravity,
                                geomag,
                                rotationMatrix,
                                remappedMatrix,
                                orientationAngles
                            )
                            if (newAzimuth != null) {
                                snapshot = snapshot.copy(azimuthDeg = newAzimuth)
                            }
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun registerAll() {
            lightSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
            magSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
            tempSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
            humidSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
            pressSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
        }

        fun unregisterAll() {
            sensorManager.unregisterListener(listener)
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> registerAll()
                Lifecycle.Event.ON_PAUSE -> unregisterAll()
                else -> Unit
            }
        }

        registerAll()
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregisterAll()
        }
    }

    return snapshot
}

private fun computeAzimuth(
    displayManager: DisplayManager?,
    gravity: FloatArray,
    geomag: FloatArray,
    rotationMatrix: FloatArray,
    remappedMatrix: FloatArray,
    orientationAngles: FloatArray
): Float? {
    if (!SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomag)) return null

    // Read screen rotation exclusively via DisplayManager (API 24-37+ safe)
    val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
    val (axisX, axisY) = when (rotation) {
        Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
        Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
        Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
        else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
    }
    SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
    SensorManager.getOrientation(remappedMatrix, orientationAngles)
    val rawDeg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
    return (rawDeg + 360f) % 360f
}

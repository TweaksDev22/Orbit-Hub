package app.orbit.hub.ui.fx

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import kotlin.math.abs

/** Device lean in -1..1 on each axis, relative to how the phone is currently held. */
val LocalTilt = compositionLocalOf<State<Offset>> { mutableStateOf(Offset.Zero) }

@Composable
fun rememberDeviceTilt(enabled: Boolean): State<Offset> {
    val context = LocalContext.current
    val tilt = remember { mutableStateOf(Offset.Zero) }
    DisposableEffect(enabled) {
        if (!enabled) {
            tilt.value = Offset.Zero
            return@DisposableEffect onDispose { }
        }
        val sm = context.getSystemService(SensorManager::class.java)
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sm == null || sensor == null) return@DisposableEffect onDispose { }

        val rotation = FloatArray(9)
        val orientation = FloatArray(3)
        var baseX = Float.NaN
        var baseY = Float.NaN
        var smoothX = 0f
        var smoothY = 0f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rawX: Float
                val rawY: Float
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    rawX = -event.values[0] / SensorManager.GRAVITY_EARTH
                    rawY = event.values[1] / SensorManager.GRAVITY_EARTH
                } else {
                    SensorManager.getRotationMatrixFromVector(rotation, event.values)
                    SensorManager.getOrientation(rotation, orientation)
                    rawX = orientation[2] // roll
                    rawY = orientation[1] // pitch
                }
                if (baseX.isNaN()) {
                    baseX = rawX
                    baseY = rawY
                }
                // The neutral position follows the hand slowly, so any grip reads as level.
                baseX += (rawX - baseX) * 0.015f
                baseY += (rawY - baseY) * 0.015f
                val targetX = ((rawX - baseX) / 0.45f).coerceIn(-1f, 1f)
                val targetY = ((rawY - baseY) / 0.45f).coerceIn(-1f, 1f)
                smoothX += (targetX - smoothX) * 0.18f
                smoothY += (targetY - smoothY) * 0.18f
                val next = Offset(smoothX, smoothY)
                val cur = tilt.value
                if (abs(next.x - cur.x) > 0.004f || abs(next.y - cur.y) > 0.004f) tilt.value = next
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        onDispose { sm.unregisterListener(listener) }
    }
    return tilt
}

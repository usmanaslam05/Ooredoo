package com.ooredoo_robot_app.ui.robot

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothCatalog
import com.ooredoo_robot_app.ui.components.booth_navigation.RobotStart
import com.ooredoo_robot_app.ui.components.booth_navigation.doorOf
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

private const val StepMetres = 0.7

/** Fixed places for the "Move marker" button: the start point, then the door of every booth. */
private val TestSpots by lazy {
    (listOf(RobotStart) + BoothCatalog.destinations.map { doorOf(it.id) }).map(BoothMapCalibration::toMetres)
}

/**
 * Test stand-in for the robot: starts where the tester says, then moves one step length for every
 * step the phone detects, in the direction the phone points. It drifts; set the position again.
 */
class PhonePositionSource(context: Context) : PositionSource {

    private val sensors = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor = sensors.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)

    private val position = MutableStateFlow<RobotPosition?>(null)

    /** Phone heading, radians, clockwise from an arbitrary zero. */
    private var heading = 0.0

    /** Turns the phone heading into a map angle (radians, anticlockwise from the x axis). */
    private var headingOffset = 0.0

    override val needsCalibration = true

    override val permission =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Manifest.permission.ACTIVITY_RECOGNITION else null

    // asked from the package manager: the sensor itself may be hidden until the permission is given
    override val isSupported = rotationSensor != null &&
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_SENSOR_STEP_DETECTOR)

    override fun calibrate(here: RobotPosition, facing: RobotPosition) {
        headingOffset = atan2(facing.y - here.y, facing.x - here.x) + heading
        position.value = here
    }

    override val canMoveByHand = true

    private var spot = 0

    override fun moveToNextSpot() {
//        spot = (spot + 1) % TestSpots.size
//        position.value = TestSpots[spot]

        position.value = RobotPosition(10.0,2.0)
    }

    override fun positions(): Flow<RobotPosition> = callbackFlow {
        val rotation = FloatArray(9)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_STEP_DETECTOR) {
                    val here = position.value ?: return
                    val angle = headingOffset - heading
                    position.value = RobotPosition(here.x + StepMetres * cos(angle), here.y + StepMetres * sin(angle))
                } else {
                    SensorManager.getRotationMatrixFromVector(rotation, event.values)
                    // the top of the phone plus its back, so it works held flat or upright
                    heading = atan2(
                        (rotation[1] - rotation[2]).toDouble(),
                        (rotation[4] - rotation[5]).toDouble()
                    )
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        rotationSensor?.let { sensors.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        // looked up on every collection, so it is found once the permission is given
        sensors.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
            ?.let { sensors.registerListener(listener, it, SensorManager.SENSOR_DELAY_FASTEST) }
        launch { position.filterNotNull().collect { send(it) } }
        awaitClose { sensors.unregisterListener(listener) }
    }
}

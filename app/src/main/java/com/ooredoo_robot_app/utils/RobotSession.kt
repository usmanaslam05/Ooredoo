package com.ooredoo_robot_app.utils

/**
 * State of the robot SDK start-up, in the order the SDK demo does it:
 * 1. authentication (MainActivity, after the storage permission)  -> [isAuthenticated]
 * 2. CsjRobot init (once, VoiceCommandViewModel)
 * 3. robot connection (connect listener / state.isConnect)
 * Robot features (rotation ...) must only be used when all three are done.
 */
object RobotSession {
    @Volatile
    var isAuthenticated = false

    @Volatile
    var isInitialized = false
}

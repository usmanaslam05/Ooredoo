package com.ooredoo_robot_app.utils

import com.ooredoo_robot_app.BuildConfig

/** The build type decides who listens and speaks: the Robot SDK on uat, Android on dev and qa. */
object SpeechMode {
    val useRobotSdk: Boolean = BuildConfig.FLAVOR == "uat"

    val description: String =
        "${BuildConfig.FLAVOR} build, using ${if (useRobotSdk) "Robot SDK" else "Android"} speech"
}

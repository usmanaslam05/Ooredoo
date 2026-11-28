package com.ooredoo_robot_app.domain.local.repository

import com.ooredoo_robot_app.domain.model.SampleRobot
import com.ooredoo_robot_app.domain.utils.Result

interface SampleRobotRepo {

    suspend fun sampleInterface(): Result<SampleRobot>
}
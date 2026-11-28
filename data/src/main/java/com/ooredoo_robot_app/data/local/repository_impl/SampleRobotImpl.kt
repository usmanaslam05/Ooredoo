package com.ooredoo_robot_app.data.local.repository_impl

import com.ooredoo_robot_app.domain.local.repository.SampleRobotRepo
import com.ooredoo_robot_app.domain.model.SampleRobot
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result

class SampleRobotImpl : SampleRobotRepo {

    override suspend fun sampleInterface(): Result<SampleRobot> {
        try {
            return Result.Success(
                SampleRobot(
                    id = "1",
                    name = "Sample Robot",
                    status = "Active"
                )
            )
        } catch (e: Exception){
            // Handle the exception
            return Result.Error(Errors.UnknownError(e))
        }
    }
}
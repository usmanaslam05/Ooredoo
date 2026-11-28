package com.ooredoo_robot_app.domain.local.usecase

import com.ooredoo_robot_app.domain.local.repository.SampleRobotRepo
import com.ooredoo_robot_app.domain.model.SampleRobot
import com.ooredoo_robot_app.domain.utils.Result

class SampleRobotUseCase(
    private val repository: SampleRobotRepo
): LocalBaseUseCase<SampleRobotUseCase.Params, Result<SampleRobot>>  {
    override suspend fun invoke(params: Params): Result<SampleRobot> {
        return repository.sampleInterface()
    }


    data class Params(
        val id: String,
        val name: String,
        val status: String,
    )
}
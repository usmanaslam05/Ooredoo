package com.ooredoo_robot_app.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sample_robots")
data class SampleRobotEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val status: String,
)

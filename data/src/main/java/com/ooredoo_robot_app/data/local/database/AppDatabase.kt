package com.ooredoo_robot_app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ooredoo_robot_app.data.local.dao.SampleRobotDao
import com.ooredoo_robot_app.data.local.model.SampleRobotEntity

@Database(
    entities = [SampleRobotEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sampleRobotDao(): SampleRobotDao
}

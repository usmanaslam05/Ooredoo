package com.ooredoo_robot_app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ooredoo_robot_app.data.local.model.SampleRobotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SampleRobotDao {
    @Query("SELECT * FROM sample_robots ORDER BY name")
    fun observeAll(): Flow<List<SampleRobotEntity>>

    @Query("SELECT * FROM sample_robots WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SampleRobotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(robot: SampleRobotEntity)

    @Query("DELETE FROM sample_robots WHERE id = :id")
    suspend fun deleteById(id: String)
}

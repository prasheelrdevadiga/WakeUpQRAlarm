package com.prasheel.wakeupqralarm.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {

    @Insert
    suspend fun insertAlarm(
        alarm: AlarmEntity
    )

    @Delete
    suspend fun deleteAlarm(
        alarm: AlarmEntity
    )

    @Query("SELECT * FROM alarms")
    fun getAllAlarms(): Flow<List<AlarmEntity>>

    @Query("SELECT * FROM alarms WHERE enabled = 1")
    suspend fun getEnabledAlarms(): List<AlarmEntity>
}
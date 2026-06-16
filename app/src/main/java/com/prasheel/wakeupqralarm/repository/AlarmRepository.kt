package com.prasheel.wakeupqralarm.repository

import com.prasheel.wakeupqralarm.database.AlarmDao
import com.prasheel.wakeupqralarm.database.AlarmEntity

class AlarmRepository(
    private val alarmDao: AlarmDao
) {

    fun getAllAlarms() =
        alarmDao.getAllAlarms()

    suspend fun insertAlarm(
        alarm: AlarmEntity
    ) {
        alarmDao.insertAlarm(alarm)
    }

    suspend fun deleteAlarm(
        alarm: AlarmEntity
    ) {
        alarmDao.deleteAlarm(alarm)
    }
}
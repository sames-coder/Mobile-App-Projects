package com.example.budilnikapp.data


class AlarmRepository(private val dao: AlarmDao) {
    val alarms = dao.getAllAlarms()

    suspend fun addAlarm(alarm: AlarmEntity) = dao.insert(alarm)
    suspend fun deleteAlarm(alarm: AlarmEntity) = dao.delete(alarm)
    suspend fun updateAlarm(alarm: AlarmEntity) = dao.update(alarm)
}

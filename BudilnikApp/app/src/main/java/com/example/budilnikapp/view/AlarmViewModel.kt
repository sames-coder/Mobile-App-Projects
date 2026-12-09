package com.example.budilnikapp.view

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.budilnikapp.data.AlarmEntity
import com.example.budilnikapp.data.AlarmRepository
import com.example.budilnikapp.receiver.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AlarmViewModel @Inject constructor(
    private val repository: AlarmRepository,
    @ApplicationContext context: Context
) : ViewModel() {

    private val scheduler = AlarmScheduler(context)

    val alarms: StateFlow<List<AlarmEntity>> = repository.alarms.stateIn(
        viewModelScope, SharingStarted.Lazily, emptyList()
    )

    fun addAlarm(hour: Int, minute: Int) {
        viewModelScope.launch {
            val alarm = AlarmEntity(hour = hour, minute = minute)
            repository.addAlarm(alarm)
            scheduler.schedule(alarm)
        }
    }

    fun updateAlarm(alarm: AlarmEntity, hour: Int, minute: Int) {
        viewModelScope.launch {
            val updatedAlarm = alarm.copy(hour = hour, minute = minute)
            repository.updateAlarm(updatedAlarm)
            if (updatedAlarm.isEnabled) {
                scheduler.schedule(updatedAlarm)
            }
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.deleteAlarm(alarm)
            scheduler.cancel(alarm)
        }
    }
    

    fun toggleAlarm(alarm: AlarmEntity, isEnabled: Boolean) {
        viewModelScope.launch {
            val updatedAlarm = alarm.copy(isEnabled = isEnabled)
            repository.updateAlarm(updatedAlarm)
            if (isEnabled) scheduler.schedule(updatedAlarm) else scheduler.cancel(updatedAlarm)

        }
    }
}

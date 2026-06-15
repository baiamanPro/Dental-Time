package com.bayan.dentaltime.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.bayan.dentaltime.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.time.DayOfWeek

enum class CalendarMode { DAY, WEEK, MONTH }

class AppointmentViewModel(app: Application) : AndroidViewModel(app) {

    private val db = Room.databaseBuilder(
        app,
        DentalDatabase::class.java,
        "dental_pro.db"
    ).build()

    private val dao = db.dao()

    private val _currentDate = MutableStateFlow(LocalDate.now())
    val currentDate: StateFlow<LocalDate> = _currentDate

    private val _mode = MutableStateFlow(CalendarMode.DAY)
    val mode: StateFlow<CalendarMode> = _mode

    @OptIn(ExperimentalCoroutinesApi::class)
    val appointments: StateFlow<List<Appointment>> = combine(currentDate, mode) { date, mode ->
        date to mode
    }.flatMapLatest { (date, mode) ->
        when (mode) {
            CalendarMode.DAY -> {
                Log.d("AppointmentVM", "Loading DAY: $date")
                dao.getByDate(date.toString())
            }
            CalendarMode.WEEK -> {
                val start = date.with(DayOfWeek.MONDAY)
                val end = start.plusDays(6)
                Log.d("AppointmentVM", "Loading WEEK: $start to $end")
                dao.getByDateRange(start.toString(), end.toString())
            }
            CalendarMode.MONTH -> {
                val start = date.with(TemporalAdjusters.firstDayOfMonth())
                val end = date.with(TemporalAdjusters.lastDayOfMonth())
                Log.d("AppointmentVM", "Loading MONTH: $start to $end")
                dao.getByDateRange(start.toString(), end.toString())
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setDate(date: LocalDate) {
        _currentDate.value = date
    }

    fun setMode(mode: CalendarMode) {
        _mode.value = mode
    }

    fun add(app: Appointment) {
        viewModelScope.launch {
            val conflicts = dao.hasConflict(
                app.date,
                app.startHour,
                app.startHour + app.duration
            )
            if (conflicts.isEmpty()) {
                dao.insert(app)
            }
        }
    }

    fun delete(app: Appointment) {
        viewModelScope.launch {
            dao.delete(app)
        }
    }
}

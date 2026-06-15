package com.bayan.dentaltime.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {

    @Query("SELECT * FROM appointments WHERE date = :date ORDER BY startHour")
    fun getByDate(date: String): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE date >= :start AND date <= :end ORDER BY date, startHour")
    fun getByDateRange(start: String, end: String): Flow<List<Appointment>>

    @Insert
    suspend fun insert(app: Appointment)

    @Delete
    suspend fun delete(app: Appointment)

    @Query("""
        SELECT * FROM appointments 
        WHERE date = :date 
        AND (
            (startHour < :end) AND (startHour + duration > :start)
        )
    """)
    suspend fun hasConflict(
        date: String,
        start: Int,
        end: Int
    ): List<Appointment>
}

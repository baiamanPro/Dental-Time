package com.bayan.dentaltime.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Appointment::class], version = 1, exportSchema = false)
abstract class DentalDatabase : RoomDatabase() {
    abstract fun dao(): AppointmentDao
}

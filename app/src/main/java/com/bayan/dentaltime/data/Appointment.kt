package com.bayan.dentaltime.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val patientName: String,
    val phone: String,
    val notes: String,

    val date: String,
    val startHour: Int,
    val duration: Int
)

package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val doctorName: String,
    val specialty: String,
    val timeLabel: String, // e.g., "2:30 PM • Today" or "Monday • 10:00 AM"
    val timestamp: Long, // for sorting
    val isUrgent: Boolean = false,
    val phone: String = "555-0199",
    val notes: String = ""
)

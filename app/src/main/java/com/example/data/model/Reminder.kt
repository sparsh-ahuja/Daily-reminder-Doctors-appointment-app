package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val timeLabel: String, // e.g., "After breakfast • 8:00 AM" or "Every 2 hours"
    val category: String, // "pill", "assignment", "water", "other"
    val isCompleted: Boolean = false,
    val notes: String = ""
)

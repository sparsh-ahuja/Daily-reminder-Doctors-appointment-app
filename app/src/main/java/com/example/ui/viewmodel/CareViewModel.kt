package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Appointment
import com.example.data.model.Reminder
import com.example.data.repository.CareRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CareViewModel(private val repository: CareRepository) : ViewModel() {

    // UI state flows
    val appointments: StateFlow<List<Appointment>> = repository.allAppointments
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val reminders: StateFlow<List<Reminder>> = repository.allReminders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val priorityAppointment: StateFlow<Appointment?> = repository.priorityAppointment
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    init {
        // Pre-populate if database is empty
        viewModelScope.launch {
            combine(repository.allAppointments, repository.allReminders) { appts, rems ->
                appts.isEmpty() && rems.isEmpty()
            }.first().let { isEmpty ->
                if (isEmpty) {
                    populateDefaultData()
                }
            }
        }
    }

    private suspend fun populateDefaultData() {
        // Default appointments (Today & Future)
        repository.insertAppointment(
            Appointment(
                doctorName = "Dr. Aris Thorne",
                specialty = "Cardiology Annual Check-up",
                timeLabel = "2:30 PM • Today",
                timestamp = System.currentTimeMillis() + 18000000, // 5 hours in future
                isUrgent = true,
                phone = "555-0199",
                notes = "Bring current prescription bottles and recent blood lab results."
            )
        )
        repository.insertAppointment(
            Appointment(
                doctorName = "Dr. Sarah Lin",
                specialty = "Dermatology Clinic Check",
                timeLabel = "10:00 AM • Tomorrow",
                timestamp = System.currentTimeMillis() + 86400000 + 3600000,
                isUrgent = false,
                phone = "555-0210",
                notes = "Skin screening and allergy reports review."
            )
        )

        // Default reminders matching the requested "Sleek Interface" mock-up
        repository.insertReminder(
            Reminder(
                title = "Vitamin D & Zinc",
                timeLabel = "After breakfast • 8:00 AM",
                category = "pill",
                isCompleted = true,
                notes = "Take with main meal for optimal absorption."
            )
        )
        repository.insertReminder(
            Reminder(
                title = "Refill Prescriptions",
                timeLabel = "CVS Pharmacy • 5:00 PM",
                category = "assignment",
                isCompleted = false,
                notes = "Pick up cholesterol and blood pressure refills."
            )
        )
        repository.insertReminder(
            Reminder(
                title = "Hydration Goal",
                timeLabel = "Daily intake • Completed",
                category = "water",
                isCompleted = true,
                notes = "8 glasses minimum reached."
            )
        )
    }

    // Actions
    fun addAppointment(
        doctorName: String,
        specialty: String,
        timeLabel: String,
        isUrgent: Boolean,
        phone: String,
        notes: String
    ) {
        viewModelScope.launch {
            val appointment = Appointment(
                doctorName = doctorName,
                specialty = specialty,
                timeLabel = timeLabel,
                timestamp = System.currentTimeMillis() + if (isUrgent) 0 else 86400000,
                isUrgent = isUrgent,
                phone = phone.ifEmpty { "555-0199" },
                notes = notes
            )
            repository.insertAppointment(appointment)
        }
    }

    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            repository.deleteAppointment(appointment)
        }
    }

    fun addReminder(title: String, timeLabel: String, category: String, notes: String = "") {
        viewModelScope.launch {
            val reminder = Reminder(
                title = title,
                timeLabel = timeLabel,
                category = category.lowercase(),
                isCompleted = false,
                notes = notes
            )
            repository.insertReminder(reminder)
        }
    }

    fun toggleReminderCompletion(reminder: Reminder) {
        viewModelScope.launch {
            repository.toggleReminderCompletion(reminder.id, !reminder.isCompleted)
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }

    fun resetData() {
        viewModelScope.launch {
            // Read current records
            val currentAppts = appointments.value
            currentAppts.forEach { repository.deleteAppointment(it) }
            val currentRems = reminders.value
            currentRems.forEach { repository.deleteReminder(it) }
            // Populate
            populateDefaultData()
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val database = AppDatabase.getDatabase(context)
                val repository = CareRepository(database.appointmentDao(), database.reminderDao())
                return CareViewModel(repository) as T
            }
        }
    }
}

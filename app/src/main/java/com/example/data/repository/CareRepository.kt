package com.example.data.repository

import com.example.data.local.AppointmentDao
import com.example.data.local.ReminderDao
import com.example.data.model.Appointment
import com.example.data.model.Reminder
import kotlinx.coroutines.flow.Flow

class CareRepository(
    private val appointmentDao: AppointmentDao,
    private val reminderDao: ReminderDao
) {
    val allAppointments: Flow<List<Appointment>> = appointmentDao.getAllAppointments()
    val allReminders: Flow<List<Reminder>> = reminderDao.getAllReminders()
    val priorityAppointment: Flow<Appointment?> = appointmentDao.getPriorityAppointment()

    suspend fun insertAppointment(appointment: Appointment) {
        appointmentDao.insertAppointment(appointment)
    }

    suspend fun deleteAppointment(appointment: Appointment) {
        appointmentDao.deleteAppointment(appointment)
    }

    suspend fun deleteAppointmentById(id: Int) {
        appointmentDao.deleteAppointmentById(id)
    }

    suspend fun insertReminder(reminder: Reminder) {
        reminderDao.insertReminder(reminder)
    }

    suspend fun updateReminder(reminder: Reminder) {
        reminderDao.updateReminder(reminder)
    }

    suspend fun deleteReminder(reminder: Reminder) {
        reminderDao.deleteReminder(reminder)
    }

    suspend fun deleteReminderById(id: Int) {
        reminderDao.deleteReminderById(id)
    }

    suspend fun toggleReminderCompletion(id: Int, isCompleted: Boolean) {
        reminderDao.toggleReminderCompletion(id, isCompleted)
    }
}

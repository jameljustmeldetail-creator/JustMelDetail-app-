package com.example.data

import kotlinx.coroutines.flow.Flow

class AppointmentRepository(private val dao: AppointmentDao) {
    val allAppointments: Flow<List<AppointmentEntity>> = dao.getAllAppointments()

    suspend fun insert(appointment: AppointmentEntity) = dao.insertAppointment(appointment)

    suspend fun delete(id: Long) = dao.deleteAppointmentById(id)

    suspend fun clearAll() = dao.deleteAllAppointments()
}

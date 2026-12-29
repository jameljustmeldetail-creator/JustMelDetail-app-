package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppointmentEntity
import com.example.data.AppointmentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AppointmentRepository

    val appointments: StateFlow<List<AppointmentEntity>>

    init {
        val dao = AppDatabase.getDatabase(application).appointmentDao()
        repository = AppointmentRepository(dao)
        appointments = repository.allAppointments.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun bookAppointment(
        customerName: String,
        phone: String,
        serviceType: String,
        tierOrRate: String,
        price: Double,
        location: String,
        date: String,
        timeSlot: String,
        paymentMethod: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val entity = AppointmentEntity(
                customerName = customerName,
                phone = phone,
                serviceType = serviceType,
                tierOrRate = tierOrRate,
                price = price,
                location = location,
                date = date,
                timeSlot = timeSlot,
                paymentMethod = paymentMethod
            )
            repository.insert(entity)
            onSuccess()
        }
    }

    fun deleteAppointment(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }
}

package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val customerName: String,
    val phone: String,
    val serviceType: String,
    val tierOrRate: String,
    val price: Double,
    val location: String,
    val date: String,
    val timeSlot: String,
    val status: String = "Confirmed",
    val paymentMethod: String = "Credit Card",
    val timestamp: Long = System.currentTimeMillis()
)

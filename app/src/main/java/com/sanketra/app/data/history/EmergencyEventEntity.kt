package com.sanketra.app.data.history

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_events")
data class EmergencyEventEntity(
    @PrimaryKey val timestamp: Long,
    val latitude: Double?,
    val longitude: Double?,
    val locationCapturedAtMillis: Long?,
    val accuracyMeters: Float?
)

package com.example.samsunghealth20.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wearable_data")
data class WearableDataEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val patientId: String,
    val sessionId: Int,
    val type: String,     // "HR", "SPO2"
    val value: Double,
    val timestamp: String,
    val source: String    // "MOCK" or "SAMSUNG"
)

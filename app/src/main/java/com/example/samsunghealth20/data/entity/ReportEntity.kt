package com.example.samsunghealth20.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val patientId: String,

    val sessionId: Long,

    val sessionStartTime: String,
    val type: String,
    val filePath: String,
    val timestamp: String
)

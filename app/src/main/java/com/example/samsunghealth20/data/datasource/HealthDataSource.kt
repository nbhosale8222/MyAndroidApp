package com.example.samsunghealth20.data.datasource

import com.example.samsunghealth20.data.entity.WearableDataEntity

interface HealthDataSource {
    suspend fun fetchHealthData(
        patientId: String,
        sessionId: Int
    ): List<WearableDataEntity>
}

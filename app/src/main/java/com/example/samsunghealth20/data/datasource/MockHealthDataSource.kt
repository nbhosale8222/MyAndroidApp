package com.example.samsunghealth20.data.datasource

import com.example.samsunghealth20.data.entity.WearableDataEntity
import com.example.samsunghealth20.getCurrentTime

class MockHealthDataSource : HealthDataSource {

    override suspend fun fetchHealthData(
        patientId: String,
        sessionId: Int
    ): List<WearableDataEntity> {

        val time = getCurrentTime()

        return listOf(
            WearableDataEntity(
                patientId = patientId,
                sessionId = sessionId,
                type = "HR",
                value = 72.0,
                timestamp = time,
                source = "MOCK"
            ),
            WearableDataEntity(
                patientId = patientId,
                sessionId = sessionId,
                type = "SPO2",
                value = 98.0,
                timestamp = time,
                source = "MOCK"
            )
        )
    }
}

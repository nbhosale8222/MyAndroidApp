package com.example.samsunghealth20.data.datasource

import android.content.Context
import android.os.Build
import com.example.samsunghealth20.data.entity.WearableDataEntity

class SamsungHealthDataSource(
    private val context: Context
) : HealthDataSource {

    override suspend fun fetchHealthData(
        patientId: String,
        sessionId: Int
    ): List<WearableDataEntity> {

        if (Build.MANUFACTURER.lowercase() != "samsung") {
            return emptyList()
        }

        // 🔒 Real Samsung Health SDK code will go here later
        return emptyList()
    }
}

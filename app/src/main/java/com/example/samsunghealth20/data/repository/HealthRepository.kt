package com.example.samsunghealth20.data.repository

import android.content.Context
import android.os.Build
import com.example.samsunghealth20.data.datasource.HealthDataSource
import com.example.samsunghealth20.data.datasource.MockHealthDataSource
import com.example.samsunghealth20.data.datasource.SamsungHealthDataSource
import com.example.samsunghealth20.data.entity.WearableDataEntity

class HealthRepository(context: Context) {

    private val dataSource: HealthDataSource =
        if (Build.MANUFACTURER.lowercase() == "samsung") {
            SamsungHealthDataSource(context)
        } else {
            MockHealthDataSource()
        }

    suspend fun getHealthData(
        patientId: String,
        sessionId: Int
    ): List<WearableDataEntity> {
        return dataSource.fetchHealthData(patientId, sessionId)
    }
}

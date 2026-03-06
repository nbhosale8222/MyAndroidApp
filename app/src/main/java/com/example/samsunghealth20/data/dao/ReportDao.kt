package com.example.samsunghealth20.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.samsunghealth20.data.entity.ReportEntity

@Dao
interface ReportDao {

    @Insert
    suspend fun insertReport(report: ReportEntity)

    @Query("SELECT * FROM reports WHERE patientId = :patientId")
    suspend fun getReportsForPatient(patientId: String): List<ReportEntity>

    @Query("SELECT * FROM reports WHERE sessionId = :sessionId")
    suspend fun getReportsForSession(sessionId: Long): List<ReportEntity>
}

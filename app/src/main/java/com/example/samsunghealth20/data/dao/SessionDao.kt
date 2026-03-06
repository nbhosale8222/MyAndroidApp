package com.example.samsunghealth20.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.samsunghealth20.data.entity.SessionEntity

@Dao
interface SessionDao {

    @Insert
    suspend fun insertSession(session: SessionEntity): Long

    @Query("SELECT * FROM sessions WHERE patientId = :patientId ORDER BY startTime DESC")
    suspend fun getSessionsForPatient(patientId: String): List<SessionEntity>

    @Update
    suspend fun updateSession(session: SessionEntity)


}

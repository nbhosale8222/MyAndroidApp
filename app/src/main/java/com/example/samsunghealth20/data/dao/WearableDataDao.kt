package com.example.samsunghealth20.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.samsunghealth20.data.entity.WearableDataEntity

@Dao
interface WearableDataDao {

    @Insert
    suspend fun insert(data: WearableDataEntity)

    @Query("""
        SELECT * FROM wearable_data
        WHERE sessionId = :sessionId
        ORDER BY timestamp ASC
    """)
    suspend fun getDataForSession(sessionId: Int): List<WearableDataEntity>
}

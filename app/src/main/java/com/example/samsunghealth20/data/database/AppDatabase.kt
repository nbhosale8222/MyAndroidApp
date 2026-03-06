package com.example.samsunghealth20.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.samsunghealth20.data.dao.SessionDao
import com.example.samsunghealth20.data.entity.PatientEntity
import com.example.samsunghealth20.data.entity.SessionEntity
import com.example.samsunghealth20.data.dao.ReportDao
import com.example.samsunghealth20.data.entity.ReportEntity
import com.example.samsunghealth20.data.dao.WearableDataDao
import com.example.samsunghealth20.data.entity.WearableDataEntity


@Database(
    entities = [PatientEntity::class, SessionEntity::class, ReportEntity::class, WearableDataEntity::class],
    version = 2
)


abstract class AppDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao
    abstract fun reportDao(): ReportDao
    abstract fun wearableDataDao(): WearableDataDao



    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "health_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

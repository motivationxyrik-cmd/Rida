package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        CertificationEntity::class,
        JobApplicationEntity::class,
        MatchedJobEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TeflDatabase : RoomDatabase() {
    abstract fun teflDao(): TeflDao

    companion object {
        @Volatile
        private var INSTANCE: TeflDatabase? = null

        fun getInstance(context: Context): TeflDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TeflDatabase::class.java,
                    "teflpath_local.db"
                ).fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        CertificationEntity::class,
        JobApplicationEntity::class,
        MatchedJobEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class TeflDatabase : RoomDatabase() {
    abstract fun teflDao(): TeflDao

    companion object {
        @Volatile
        private var INSTANCE: TeflDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN dailyAutoPrepEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE applications ADD COLUMN category TEXT NOT NULL DEFAULT 'TEACHING'")
                db.execSQL("ALTER TABLE matched_jobs ADD COLUMN category TEXT NOT NULL DEFAULT 'TEACHING'")
            }
        }

        fun getInstance(context: Context): TeflDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TeflDatabase::class.java,
                    "teflpath_local.db"
                ).addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

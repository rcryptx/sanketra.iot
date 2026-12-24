package com.sanketra.app.data.history

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [EmergencyEventEntity::class],
    version = 2,
    exportSchema = false
)
abstract class SanketraDatabase : RoomDatabase() {
    abstract fun emergencyEventDao(): EmergencyEventDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE emergency_events ADD COLUMN locationCapturedAtMillis INTEGER")
                database.execSQL("ALTER TABLE emergency_events ADD COLUMN accuracyMeters REAL")
            }
        }

        @Volatile private var INSTANCE: SanketraDatabase? = null

        fun getInstance(context: Context): SanketraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SanketraDatabase::class.java,
                    "sanketra_local.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
    }
}

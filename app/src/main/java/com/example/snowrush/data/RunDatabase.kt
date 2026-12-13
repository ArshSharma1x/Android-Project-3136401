package com.example.snowrush.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// the room database that keeps the run history on the phone, it only has the run table for now
@Database(entities = [Run::class], version = 1, exportSchema = false)
abstract class RunDatabase : RoomDatabase() {
    abstract fun runDao(): RunDao

    companion object {
        // only one copy of the database is made and every screen shares it
        private var instance: RunDatabase? = null

        fun getDatabase(context: Context): RunDatabase {
            if (instance == null) {
                instance = Room.databaseBuilder(
                    context.applicationContext,
                    RunDatabase::class.java,
                    "snow_rush_database"
                ).build()
            }
            return instance!!
        }
    }
}

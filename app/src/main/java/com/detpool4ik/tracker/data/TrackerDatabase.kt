package com.detpool4ik.tracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Три таблицы в одной SQLite-базе на телефоне.
@Database(entities = [Exercise::class, Workout::class, WorkoutSet::class],
    version = 1, exportSchema = false)
abstract class TrackerDatabase : RoomDatabase() {
    abstract fun dao(): TrackerDao

    companion object {
        @Volatile private var instance: TrackerDatabase? = null

        fun get(context: Context): TrackerDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext,
                    TrackerDatabase::class.java, "tracker.db")
                    .build().also { instance = it }
            }
    }
}

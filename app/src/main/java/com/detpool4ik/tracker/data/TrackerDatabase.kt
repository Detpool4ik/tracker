package com.detpool4ik.tracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Room создаёт базу с тремя таблицами из Entities.kt.
@Database(
    entities = [Exercise::class, Workout::class, WorkoutSet::class],
    version = 1,
    exportSchema = false
)
abstract class TrackerDatabase : RoomDatabase() {
    abstract fun dao(): TrackerDao

    companion object {
        // Храним уже созданную базу, чтобы не открывать её заново.
        private var database: TrackerDatabase? = null

        // synchronized: база создаётся только один раз даже при двух вызовах.
        @Synchronized
        fun get(context: Context): TrackerDatabase {
            val oldDatabase = database
            if (oldDatabase != null) {
                return oldDatabase
            }

            val newDatabase = Room.databaseBuilder(
                context.applicationContext,
                TrackerDatabase::class.java,
                "tracker.db"
            ).build()

            database = newDatabase
            return newDatabase
        }
    }
}

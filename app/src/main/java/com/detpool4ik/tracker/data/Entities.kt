package com.detpool4ik.tracker.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Таблица 1. Справочник упражнений.
@Entity(tableName = "Exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val muscleGroup: String
)

// Таблица 2. Тренировки по датам.
// Знак ? в String? означает, что заметка может отсутствовать (null).
@Entity(tableName = "Workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val notes: String? = null
)

// Таблица 3. Подходы. Каждая запись относится к одной тренировке
// и одному упражнению.
@Entity(
    tableName = "WorkoutSets",
    foreignKeys = [
        ForeignKey(
            entity = Workout::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.CASCADE // Удаляем подходы вместе с тренировкой.
        ),
        ForeignKey(
            entity = Exercise::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.RESTRICT // Не удаляем используемые упражнения.
        )
    ],
    indices = [Index("workoutId"), Index("exerciseId")]
)
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val exerciseId: Long,
    val weight: Double,
    val reps: Int
)

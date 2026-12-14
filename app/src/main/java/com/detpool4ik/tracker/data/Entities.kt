package com.detpool4ik.tracker.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Справочник упражнений
@Entity(tableName = "Exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val muscleGroup: String
)

// Дата: ГГГГ-ММ-ДД, заметка может отсутствовать (null).
@Entity(tableName = "Workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val notes: String? = null
)

// Сеты связывают упражнение и тренировку.
// CASCADE удаляет подходы вместе с тренировкой.
@Entity(
    tableName = "WorkoutSets",
    foreignKeys = [
        ForeignKey(entity = Workout::class, parentColumns = ["id"],
            childColumns = ["workoutId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Exercise::class, parentColumns = ["id"],
            childColumns = ["exerciseId"], onDelete = ForeignKey.RESTRICT)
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

// Вспомогательная модель для списка с названием упражнения.
data class SetWithExercise(
    val id: Long,
    val workoutId: Long,
    val exerciseId: Long,
    val name: String,
    val weight: Double,
    val reps: Int
)

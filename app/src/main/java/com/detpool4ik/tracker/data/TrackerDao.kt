package com.detpool4ik.tracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// DAO содержит все запросы к базе в одном месте.
@Dao
interface TrackerDao {
    @Query("SELECT * FROM Exercises ORDER BY name")
    fun getExercises(): Flow<List<Exercise>>

    @Insert
    suspend fun addExercise(exercise: Exercise)

    @Delete
    suspend fun deleteExercise(exercise: Exercise)

    @Query("SELECT * FROM Workouts ORDER BY date DESC, id DESC")
    fun getWorkouts(): Flow<List<Workout>>

    @Insert
    suspend fun addWorkout(workout: Workout)

    @Delete
    suspend fun deleteWorkout(workout: Workout)

    @Query("SELECT * FROM WorkoutSets ORDER BY id DESC")
    fun getSets(): Flow<List<WorkoutSet>>

    @Insert
    suspend fun addSet(set: WorkoutSet)

    @Delete
    suspend fun deleteSet(set: WorkoutSet)
}

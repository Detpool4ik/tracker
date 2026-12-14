package com.detpool4ik.tracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// DAO — методы чтения и записи в базу.
@Dao
interface TrackerDao {
    @Query("SELECT * FROM Exercises ORDER BY name")
    fun getExercises(): Flow<List<Exercise>>

    @Insert suspend fun addExercise(exercise: Exercise)
    @Delete suspend fun deleteExercise(exercise)

    @Query("SELECT * FROM Workouts ORDER BY date DESC, id DESC")
    fun getWorkouts(): Flow<List<Workout>>

    @Insert suspend fun addWorkout(workout: Workout)
    @Delete suspend fun deleteWorkout(workout)

    @Query("""
        SELECT s.id, s.workoutId, s.exerciseId, e.name, s.weight, s.reps
        FROM WorkoutSets AS s
        JOIN Exercises AS e ON s.exerciseId = e.id
        ORDER BY s.id DESC
    """)
    fun getSets(): Flow<List<SetWithExercise>>

    @Insert suspend fun addSet(set: WorkoutSet)
    @Query("DELETE FROM WorkoutSets WHERE id = :id")
    suspend fun deleteSet(id: Long)
}

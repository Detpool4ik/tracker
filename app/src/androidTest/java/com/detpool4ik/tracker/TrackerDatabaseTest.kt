package com.detpool4ik.tracker

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.detpool4ik.tracker.data.Exercise
import com.detpool4ik.tracker.data.TrackerDatabase
import com.detpool4ik.tracker.data.Workout
import com.detpool4ik.tracker.data.WorkoutSet
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

// Тест проверяет самое важное требование: CASCADE.
@RunWith(AndroidJUnit4::class)
class TrackerDatabaseTest {
    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext<Context>(),
        TrackerDatabase::class.java
    ).build()
    private val dao = database.dao()

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun deletingWorkoutDeletesSets() = runBlocking {
        dao.addExercise(Exercise(name = "Жим лёжа", muscleGroup = "Грудь"))
        dao.addWorkout(Workout(date = "2026-12-14"))

        val exercise = dao.getExercises().first().first()
        val workout = dao.getWorkouts().first().first()
        dao.addSet(WorkoutSet(workoutId = workout.id, exerciseId = exercise.id,
            weight = 40.0, reps = 10))

        assertEquals(1, dao.getSets().first().size)
        dao.deleteWorkout(workout)
        assertEquals(0, dao.getSets().first().size)
    }
}

package com.detpool4ik.tracker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.detpool4ik.tracker.data.Exercise
import com.detpool4ik.tracker.data.TrackerDao
import com.detpool4ik.tracker.data.Workout
import com.detpool4ik.tracker.data.WorkoutSet
import com.detpool4ik.tracker.ui.screens.ExercisesScreen
import com.detpool4ik.tracker.ui.screens.SetsScreen
import com.detpool4ik.tracker.ui.screens.WorkoutsScreen
import kotlinx.coroutines.launch

// TrackerApp связывает экраны с базой данных.
@Composable
fun TrackerApp(dao: TrackerDao) {
    // Room возвращает Flow. collectAsState обновляет списки на экране
    // при добавлении и удалении записей.
    val exercises by dao.getExercises().collectAsState(initial = emptyList())
    val workouts by dao.getWorkouts().collectAsState(initial = emptyList())
    val sets by dao.getSets().collectAsState(initial = emptyList())

    // scope нужен, чтобы запускать операции Room без зависания экрана.
    val scope = rememberCoroutineScope()

    // 0 — упражнения, 1 — тренировки, 2 — подходы.
    var page by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("") }

    // padding(16.dp) — обычный отступ от краёв экрана.
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Дневник тренировок", style = MaterialTheme.typography.headlineSmall)

        // Три обычные кнопки вместо сложной навигации.
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            Button(onClick = { page = 0 }) { Text("Упражнения") }
            Button(onClick = { page = 1 }) { Text("Тренировки") }
            Button(onClick = { page = 2 }) { Text("Подходы") }
        }

        if (message.isNotEmpty()) {
            Text(message)
        }

        // Остальную высоту экрана занимают страницы.
        Box(modifier = Modifier.weight(1f)) {
            if (page == 0) {
                ExercisesScreen(
                    exercises = exercises,
                    onAdd = { name, group ->
                        scope.launch {
                            dao.addExercise(Exercise(name = name, muscleGroup = group))
                            message = "Упражнение добавлено"
                        }
                    },
                    onDelete = { exercise ->
                        scope.launch {
                            // Не удаляем упражнение, пока оно используется в подходах.
                            var used = false
                            for (set in sets) {
                                if (set.exerciseId == exercise.id) {
                                    used = true
                                }
                            }

                            if (used) {
                                message = "Сначала удалите подходы этого упражнения"
                            } else {
                                dao.deleteExercise(exercise)
                                message = "Упражнение удалено"
                            }
                        }
                    }
                )
            }

            if (page == 1) {
                WorkoutsScreen(
                    workouts = workouts,
                    onAdd = { date, notes ->
                        scope.launch {
                            // String? нужен потому, что поле notes по заданию необязательное.
                            var savedNotes: String? = null
                            if (notes.isNotBlank()) {
                                savedNotes = notes
                            }
                            dao.addWorkout(Workout(date = date, notes = savedNotes))
                            message = "Тренировка добавлена"
                        }
                    },
                    onDelete = { workout ->
                        scope.launch {
                            // CASCADE в таблице удалит и связанные подходы.
                            dao.deleteWorkout(workout)
                            message = "Тренировка удалена вместе с подходами"
                        }
                    }
                )
            }

            if (page == 2) {
                SetsScreen(
                    exercises = exercises,
                    workouts = workouts,
                    sets = sets,
                    onAdd = { workoutId, exerciseId, weight, reps ->
                        scope.launch {
                            val newSet = WorkoutSet(
                                workoutId = workoutId,
                                exerciseId = exerciseId,
                                weight = weight,
                                reps = reps
                            )
                            dao.addSet(newSet)
                            message = "Подход добавлен"
                        }
                    },
                    onDelete = { set ->
                        scope.launch {
                            dao.deleteSet(set)
                            message = "Подход удалён"
                        }
                    }
                )
            }
        }
    }
}

package com.detpool4ik.tracker.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.detpool4ik.tracker.data.Exercise
import com.detpool4ik.tracker.data.Workout
import com.detpool4ik.tracker.data.WorkoutSet

// Экран подходов. Здесь нет запросов к базе — только поля и кнопки.
@Composable
fun SetsScreen(
    exercises: List<Exercise>,
    workouts: List<Workout>,
    sets: List<WorkoutSet>,
    onAdd: (Long, Long, Double, Int) -> Unit,
    onDelete: (WorkoutSet) -> Unit
) {
    var selectedWorkoutId by remember { mutableLongStateOf(0L) }
    var selectedExerciseId by remember { mutableLongStateOf(0L) }
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var showWorkouts by remember { mutableStateOf(false) }
    var showExercises by remember { mutableStateOf(false) }

    // Пишем обычные циклы вместо сложных выражений для поиска элемента.
    var workoutName = "Выбрать тренировку"
    for (workout in workouts) {
        if (workout.id == selectedWorkoutId) {
            workoutName = workout.date
        }
    }

    var exerciseName = "Выбрать упражнение"
    for (exercise in exercises) {
        if (exercise.id == selectedExerciseId) {
            exerciseName = exercise.name
        }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Добавить подход")
        if (workouts.isEmpty() || exercises.isEmpty()) {
            Text("Сначала добавьте упражнение и тренировку")
        }

        // Выпадающий список тренировок.
        Box {
            Button(onClick = { showWorkouts = true }) {
                Text(workoutName)
            }
            DropdownMenu(
                expanded = showWorkouts,
                onDismissRequest = { showWorkouts = false }
            ) {
                for (workout in workouts) {
                    DropdownMenuItem(
                        text = { Text(workout.date + " (№" + workout.id + ")") },
                        onClick = {
                            selectedWorkoutId = workout.id
                            showWorkouts = false
                        }
                    )
                }
            }
        }

        // Выпадающий список упражнений.
        Box {
            Button(onClick = { showExercises = true }) {
                Text(exerciseName)
            }
            DropdownMenu(
                expanded = showExercises,
                onDismissRequest = { showExercises = false }
            ) {
                for (exercise in exercises) {
                    DropdownMenuItem(
                        text = { Text(exercise.name) },
                        onClick = {
                            selectedExerciseId = exercise.id
                            showExercises = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it },
            label = { Text("Вес в килограммах") }
        )
        OutlinedTextField(
            value = reps,
            onValueChange = { reps = it },
            label = { Text("Количество повторений") }
        )
        Button(onClick = {
            // toDoubleOrNull и toIntOrNull преобразуют текст в число.
            // Если введено не число, они возвращают null.
            val weightNumber = weight.replace(',', '.').toDoubleOrNull()
            val repsNumber = reps.toIntOrNull()

            if (selectedWorkoutId == 0L || selectedExerciseId == 0L) {
                error = "Выберите тренировку и упражнение"
            } else if (weightNumber == null || repsNumber == null) {
                error = "Введите вес и повторения числами"
            } else if (weightNumber < 0 || repsNumber <= 0 || !weightNumber.isFinite()) {
                error = "Вес должен быть неотрицательным, а повторения больше нуля"
            } else {
                onAdd(selectedWorkoutId, selectedExerciseId, weightNumber, repsNumber)
                weight = ""
                reps = ""
                error = ""
            }
        }) {
            Text("Добавить подход")
        }
        if (error.isNotEmpty()) {
            Text(error)
        }

        HorizontalDivider()
        Text("Все подходы")
        if (sets.isEmpty()) {
            Text("Подходов пока нет")
        }

        for (set in sets) {
            // Находим названия по внешним ключам exerciseId и workoutId.
            var setExerciseName = "Упражнение"
            for (exercise in exercises) {
                if (exercise.id == set.exerciseId) {
                    setExerciseName = exercise.name
                }
            }

            var setWorkoutDate = "Тренировка"
            for (workout in workouts) {
                if (workout.id == set.workoutId) {
                    setWorkoutDate = workout.date
                }
            }

            Text(setExerciseName)
            Text("Дата: " + setWorkoutDate)
            Text("Вес: " + set.weight + " кг")
            Text("Повторений: " + set.reps)
            TextButton(onClick = { onDelete(set) }) {
                Text("Удалить подход")
            }
            HorizontalDivider()
        }
    }
}

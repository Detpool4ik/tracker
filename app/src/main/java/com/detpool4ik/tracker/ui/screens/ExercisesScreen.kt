package com.detpool4ik.tracker.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.detpool4ik.tracker.data.Exercise

// Один экран = один файл. Здесь только упражнения.
@Composable
fun ExercisesScreen(
    exercises: List<Exercise>,
    onAdd: (String, String) -> Unit,
    onDelete: (Exercise) -> Unit
) {
    // remember сохраняет текст полей при обновлении экрана.
    var name by remember { mutableStateOf("") }
    var muscleGroup by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Добавить упражнение")

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Название упражнения") }
        )
        OutlinedTextField(
            value = muscleGroup,
            onValueChange = { muscleGroup = it },
            label = { Text("Группа мышц") }
        )
        Button(onClick = {
            if (name.isNotBlank() && muscleGroup.isNotBlank()) {
                onAdd(name.trim(), muscleGroup.trim())
                name = ""
                muscleGroup = ""
            }
        }) {
            Text("Добавить")
        }

        // HorizontalDivider — просто горизонтальная разделительная линия.
        HorizontalDivider()
        Text("Список упражнений")

        if (exercises.isEmpty()) {
            Text("Упражнений пока нет")
        }

        for (exercise in exercises) {
            Text(exercise.name + " — " + exercise.muscleGroup)
            TextButton(onClick = { onDelete(exercise) }) {
                Text("Удалить")
            }
            HorizontalDivider()
        }
    }
}

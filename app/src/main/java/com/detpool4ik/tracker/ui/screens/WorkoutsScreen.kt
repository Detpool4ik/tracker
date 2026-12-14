package com.detpool4ik.tracker.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.detpool4ik.tracker.data.Workout
import java.time.LocalDate
import java.time.format.DateTimeParseException

// Экран тренировок: дата и необязательная заметка.
@Composable
fun WorkoutsScreen(
    workouts: List<Workout>,
    onAdd: (String, String) -> Unit,
    onDelete: (Workout) -> Unit
) {
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Новая тренировка")
        OutlinedTextField(
            value = date,
            onValueChange = { date = it },
            label = { Text("Дата (ГГГГ-ММ-ДД)") }
        )
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Заметка (необязательно)") }
        )
        Button(onClick = {
            // LocalDate.parse проверяет, правильно ли введена дата.
            try {
                LocalDate.parse(date)
                onAdd(date, notes.trim())
                notes = ""
                error = ""
            } catch (exception: DateTimeParseException) {
                error = "Введите дату в формате 2026-12-14"
            }
        }) {
            Text("Добавить тренировку")
        }
        if (error.isNotEmpty()) {
            Text(error)
        }
        HorizontalDivider()
        Text("Список тренировок")
        if (workouts.isEmpty()) {
            Text("Тренировок пока нет")
        }

        for (workout in workouts) {
            Text("Дата: " + workout.date)

            // Простая проверка: заметка есть или её нет.
            if (workout.notes == null) {
                Text("Без заметки")
            } else {
                Text(workout.notes)
            }

            TextButton(onClick = { onDelete(workout) }) {
                Text("Удалить тренировку")
            }
            HorizontalDivider()
        }
    }
}

package com.detpool4ik.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.detpool4ik.tracker.data.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = TrackerDatabase.get(applicationContext).dao()
        setContent { MaterialTheme { TrackerScreen(dao) } }
    }
}

@Composable
private fun TrackerScreen(dao: TrackerDao) {
    // Flow автоматически обновляет экран при изменении базы.
    val exercises by dao.getExercises().collectAsState(initial = emptyList())
    val workouts by dao.getWorkouts().collectAsState(initial = emptyList())
    val sets by dao.getSets().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Дневник тренировок", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        TabRow(selectedTabIndex = tab) {
            listOf("Упражнения", "Тренировки", "Подходы").forEachIndexed { index, title ->
                Tab(selected = tab == index, onClick = { tab = index }, text = { Text(title) })
            }
        }
        if (message.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(message, color = MaterialTheme.colorScheme.primary)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(12.dp))
            when (tab) {
                0 -> ExercisesPage(exercises,
                    onAdd = { name, group ->
                        scope.launch {
                            dao.addExercise(Exercise(name = name, muscleGroup = group))
                            message = "Упражнение добавлено"
                        }
                    },
                    onDelete = { exercise ->
                        scope.launch {
                            if (sets.any { it.exerciseId == exercise.id })
                                message = "Сначала удалите подходы с этим упражнением"
                            else {
                                dao.deleteExercise(exercise)
                                message = "Упражнение удалено"
                            }
                        }
                    })
                1 -> WorkoutsPage(workouts,
                    onAdd = { date, notes ->
                        scope.launch {
                            dao.addWorkout(Workout(date = date, notes = notes.ifBlank { null }))
                            message = "Тренировка добавлена"
                        }
                    },
                    onDelete = { workout ->
                        scope.launch {
                            dao.deleteWorkout(workout) // Удаляет подходы благодаря CASCADE
                            message = "Тренировка и её подходы удалены"
                        }
                    })
                else -> SetsPage(exercises, workouts, sets,
                    onAdd = { workoutId, exerciseId, weight, reps ->
                        scope.launch {
                            dao.addSet(WorkoutSet(workoutId = workoutId, exerciseId = exerciseId,
                                weight = weight, reps = reps))
                            message = "Подход добавлен"
                        }
                    },
                    onDelete = { id ->
                        scope.launch {
                            dao.deleteSet(id)
                            message = "Подход удалён"
                        }
                    })
            }
        }
    }
}

@Composable
private fun ExercisesPage(exercises: List<Exercise>,
    onAdd: (String, String) -> Unit, onDelete: (Exercise) -> Unit) {
    var name by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("") }
    Text("Добавить упражнение", style = MaterialTheme.typography.titleMedium)
    OutlinedTextField(name, { name = it }, label = { Text("Название") },
        modifier = Modifier.fillMaxWidth())
    OutlinedTextField(group, { group = it }, label = { Text("Группа мышц") },
        modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    Button(onClick = { onAdd(name.trim(), group.trim()); name = ""; group = "" },
        enabled = name.isNotBlank() && group.isNotBlank()) { Text("Добавить") }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    if (exercises.isEmpty()) Text("Пока нет упражнений")
    exercises.forEach { exercise ->
        ListItem(headlineContent = { Text(exercise.name) },
            supportingContent = { Text(exercise.muscleGroup) },
            trailingContent = {
                TextButton(onClick = { onDelete(exercise) }) { Text("Удалить") }
            })
        HorizontalDivider()
    }
}

@Composable
private fun WorkoutsPage(workouts: List<Workout>,
    onAdd: (String, String) -> Unit, onDelete: (Workout) -> Unit) {
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var date by remember { mutableStateOf(today) }
    var notes by remember { mutableStateOf("") }
    val validDate = remember(date) {
        Regex("\\d{4}-\\d{2}-\\d{2}").matches(date) && runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(date)
        }.getOrNull() != null
    }
    Text("Новая тренировка", style = MaterialTheme.typography.titleMedium)
    OutlinedTextField(date, { date = it }, label = { Text("Дата (ГГГГ-ММ-ДД)") },
        modifier = Modifier.fillMaxWidth(), isError = !validDate)
    OutlinedTextField(notes, { notes = it }, label = { Text("Заметка (необязательно)") },
        modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    Button(onClick = { onAdd(date, notes.trim()); notes = "" },
        enabled = validDate) { Text("Добавить тренировку") }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    if (workouts.isEmpty()) Text("Пока нет тренировок")
    workouts.forEach { workout ->
        ListItem(headlineContent = { Text(workout.date) },
            supportingContent = { Text(workout.notes ?: "Без заметки") },
            trailingContent = {
                TextButton(onClick = { onDelete(workout) }) { Text("Удалить") }
            })
        HorizontalDivider()
    }
}

@Composable
private fun <T> SelectRow(label: String, items: List<T>, selected: T?,
    title: (T) -> String, onSelect: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Text(label, style = MaterialTheme.typography.labelLarge)
    Box {
        OutlinedButton(onClick = { expanded = true }, enabled = items.isNotEmpty()) {
            Text(selected?.let(title) ?: "Выбрать")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            items.forEach { item ->
                DropdownMenuItem(text = { Text(title(item)) },
                    onClick = { onSelect(item); expanded = false })
            }
        }
    }
}

@Composable
private fun SetsPage(exercises: List<Exercise>, workouts: List<Workout>,
    sets: List<SetWithExercise>, onAdd: (Long, Long, Double, Int) -> Unit,
    onDelete: (Long) -> Unit) {
    var selectedWorkoutId by remember { mutableStateOf<Long?>(null) }
    var selectedExerciseId by remember { mutableStateOf<Long?>(null) }
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    val workout = workouts.firstOrNull { it.id == selectedWorkoutId }
    val exercise = exercises.firstOrNull { it.id == selectedExerciseId }
    val weightNumber = weight.replace(',', '.').toDoubleOrNull()
    val repsNumber = reps.toIntOrNull()
    val valid = workout != null && exercise != null && weightNumber != null &&
        weightNumber >= 0 && repsNumber != null && repsNumber > 0
    Text("Новый подход", style = MaterialTheme.typography.titleMedium)
    if (workouts.isEmpty() || exercises.isEmpty())
        Text("Сначала добавьте тренировку и упражнение")
    SelectRow("Тренировка", workouts, workout, { "${it.date} (№${it.id})" }) {
        selectedWorkoutId = it.id
    }
    SelectRow("Упражнение", exercises, exercise, { it.name }) {
        selectedExerciseId = it.id
    }
    OutlinedTextField(weight, { weight = it }, label = { Text("Вес, кг") },
        modifier = Modifier.fillMaxWidth(), singleLine = true)
    OutlinedTextField(reps, { reps = it }, label = { Text("Повторения") },
        modifier = Modifier.fillMaxWidth(), singleLine = true)
    Spacer(Modifier.height(8.dp))
    Button(onClick = {
        if (valid) {
            onAdd(workout!!.id, exercise!!.id, weightNumber!!, repsNumber!!)
            weight = ""; reps = ""
        }
    }, enabled = valid) { Text("Добавить подход") }
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    Text("Подходы", style = MaterialTheme.typography.titleMedium)
    if (sets.isEmpty()) Text("Пока нет подходов")
    sets.forEach { set ->
        val date = workouts.firstOrNull { it.id == set.workoutId }?.date ?: "—"
        ListItem(headlineContent = { Text(set.name) },
            supportingContent = { Text("$date · ${set.weight} кг · ${set.reps} повт.") },
            trailingContent = {
                TextButton(onClick = { onDelete(set.id) }) { Text("Удалить") }
            })
        HorizontalDivider()
    }
}

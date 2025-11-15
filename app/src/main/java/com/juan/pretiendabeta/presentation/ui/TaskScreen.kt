package com.juan.pretiendabeta.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.juan.pretiendabeta.domain.Priority
import com.juan.pretiendabeta.domain.Task
import com.juan.pretiendabeta.presentation.viewmodel.TaskViewModel
import com.juan.pretiendabeta.domain.weather.WeatherData // <-- Necesario

// -----------------------------------------------------------
// 1. PANTALLA PRINCIPAL (TaskScreen)
// -----------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(viewModel: TaskViewModel) {
    // Observamos los estados
    val tasks by viewModel.tasks.collectAsState()
    val isDialogVisible by viewModel.isDialogVisible.collectAsState()
    val dialogTitle by viewModel.dialogTitle.collectAsState()
    val dialogPriority by viewModel.dialogPriority.collectAsState()

    // 🔥 OBSERVAMOS EL ESTADO DEL CLIMA
    val weatherState by viewModel.weatherState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Gestor de Tareas") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                viewModel.onShowDialog() // Muestra el diálogo
            }) {
                Text("+", fontSize = 24.sp)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) { // Usamos Column para apilar la Tarjeta y la Lista

            // 🔥 Mostramos la tarjeta del clima
            WeatherCard(weatherState = weatherState)

            // Muestra la lista de tareas
            TaskList(
                tasks = tasks,
                onTaskClicked = { task -> viewModel.toggleTaskCompletion(task) },
                onDeleteClicked = { task -> viewModel.deleteTask(task) },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Muestra el diálogo SI 'isDialogVisible' es true
        if (isDialogVisible) {
            AddTaskDialog(
                title = dialogTitle,
                priority = dialogPriority,
                onTitleChange = { viewModel.onTitleChange(it) },
                onPriorityChange = { viewModel.onPriorityChange(it) },
                onConfirm = { viewModel.addTask() },
                onDismiss = { viewModel.onDismissDialog() }
            )
        }
    }
}

// -----------------------------------------------------------
// 2. TARJETA DEL CLIMA (WeatherCard)
// -----------------------------------------------------------

@Composable
fun WeatherCard(weatherState: WeatherData) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp), // Ajustado para un mejor espaciado
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            when (weatherState) {
                is WeatherData.Loading -> {
                    Text("Cargando clima...")
                }
                is WeatherData.Success -> {
                    Text(
                        text = "Clima en ${weatherState.city}:",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${weatherState.temperature}°C, ${weatherState.description}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                is WeatherData.Error -> {
                    Text("Error de Clima: ${weatherState.message}", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}


// -----------------------------------------------------------
// 3. RESTO DE COMPOSABLES (TaskList, TaskItem, AddTaskDialog)
//    (Se asume que este código ya existe en el archivo TaskScreen.kt)
// -----------------------------------------------------------

// --- LISTA DE TAREAS ---
@Composable
fun TaskList(
    tasks: List<Task>,
    onTaskClicked: (Task) -> Unit,
    onDeleteClicked: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    if (tasks.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize().padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("¡No hay tareas! Añade una con el botón +.")
        }
    } else {
        LazyColumn(
            modifier = modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tasks, key = { it.id }) { task ->
                TaskItem(
                    task = task,
                    onClicked = { onTaskClicked(task) },
                    onDelete = { onDeleteClicked(task) }
                )
            }
        }
    }
}

// --- ITEM INDIVIDUAL DE TAREA ---
@Composable
fun TaskItem(
    task: Task,
    onClicked: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onClicked() }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1.0f)) {
                Text(
                    text = task.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    style = if (task.isCompleted) LocalTextStyle.current.copy(
                        textDecoration = TextDecoration.LineThrough
                    ) else LocalTextStyle.current
                )
                Text(
                    text = "Prioridad: ${task.priority}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(onClick = onDelete, colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error)) {
                Text("X")
            }
        }
    }
}

// --- DIÁLOGO PARA AÑADIR TAREA ---
@Composable
fun AddTaskDialog(
    title: String,
    priority: Priority,
    onTitleChange: (String) -> Unit,
    onPriorityChange: (Priority) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Tarea") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text("Título de la tarea") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Prioridad:", style = MaterialTheme.typography.labelMedium)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Priority.values().forEach { prio ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = (prio == priority),
                                onClick = { onPriorityChange(prio) }
                            )
                            Text(prio.name, Modifier.padding(start = 4.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = title.isNotBlank()
            ) {
                Text("Añadir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
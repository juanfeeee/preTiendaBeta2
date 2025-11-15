package com.juan.pretiendabeta.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juan.pretiendabeta.domain.Priority
import com.juan.pretiendabeta.domain.Task
import com.juan.pretiendabeta.domain.TaskRepository
import com.juan.pretiendabeta.domain.weather.WeatherData
import com.juan.pretiendabeta.domain.weather.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

class TaskViewModel(
    private val repository: TaskRepository,
    private val weatherRepository: WeatherRepository // <-- NUEVO REPOSITORIO
) : ViewModel() {
    // --- ESTADO DEL CLIMA ---
    private val _weatherState = MutableStateFlow<WeatherData>(WeatherData.Loading)
    val weatherState = _weatherState.asStateFlow()

    init {
        // Llamar a la carga del clima al iniciar el ViewModel
        fetchWeather()
    }

    private fun fetchWeather() {
        viewModelScope.launch {
            _weatherState.value = WeatherData.Loading // Muestra cargando
            _weatherState.value = weatherRepository.getWeatherData() // Carga los datos
        }
    }
    // 1. Estado de la UI (Lista de Tareas)
    val tasks: StateFlow<List<Task>> =
        repository.getAllTasks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- LÓGICA DEL DIÁLOGO ---
    private val _isDialogVisible = MutableStateFlow(false)
    val isDialogVisible = _isDialogVisible.asStateFlow()

    private val _dialogTitle = MutableStateFlow("")
    val dialogTitle = _dialogTitle.asStateFlow()

    private val _dialogPriority = MutableStateFlow(Priority.LOW)
    val dialogPriority = _dialogPriority.asStateFlow()

    // --- Eventos ---
    fun onShowDialog() { _isDialogVisible.value = true }
    fun onDismissDialog() {
        _isDialogVisible.value = false
        _dialogTitle.value = ""
        _dialogPriority.value = Priority.LOW
    }
    fun onTitleChange(newTitle: String) { _dialogTitle.value = newTitle }
    fun onPriorityChange(newPriority: Priority) { _dialogPriority.value = newPriority }

    fun addTask() {
        viewModelScope.launch {
            val newTask = Task(
                title = _dialogTitle.value.trim(),
                description = null,
                priority = _dialogPriority.value
            )
            if (newTask.title.isNotEmpty()) {
                repository.insertTask(newTask)
            }
            onDismissDialog()
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val updatedTask = task.copy(isCompleted = !task.isCompleted)
            repository.updateTask(updatedTask)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
}
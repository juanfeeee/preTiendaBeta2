package com.juan.pretiendabeta.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

// Repositorio en Memoria (Simula la DB)
class TaskRepository {

    // Simula la tabla de la base de datos
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())

    // El ViewModel observará esto
    fun getAllTasks(): Flow<List<Task>> {
        return _tasks.asStateFlow()
            .map { list -> list.sortedByDescending { it.priority } } // Ordena (Creatividad)
    }

    // Inserta una tarea
    suspend fun insertTask(task: Task) {
        _tasks.value = _tasks.value + task
    }

    // Actualiza una tarea
    suspend fun updateTask(task: Task) {
        _tasks.value = _tasks.value.map {
            if (it.id == task.id) task else it
        }
    }

    // Borra una tarea
    suspend fun deleteTask(task: Task) {
        _tasks.value = _tasks.value - task
    }
}
package com.juan.pretiendabeta.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.juan.pretiendabeta.domain.TaskRepository
import com.juan.pretiendabeta.domain.weather.WeatherRepository // <-- AÑADIR

class TaskViewModelFactory(
    private val taskRepository: TaskRepository, // <-- CAMBIADO
    private val weatherRepository: WeatherRepository // <-- NUEVO
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(taskRepository, weatherRepository) as T // <-- PASAR AMBOS
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
package com.juan.pretiendabeta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.juan.pretiendabeta.data.remote.WeatherApiService
import com.juan.pretiendabeta.domain.TaskRepository
import com.juan.pretiendabeta.domain.weather.WeatherRepository
import com.juan.pretiendabeta.presentation.ui.TaskScreen
import com.juan.pretiendabeta.presentation.viewmodel.TaskViewModel
import com.juan.pretiendabeta.presentation.viewmodel.TaskViewModelFactory
import com.juan.pretiendabeta.ui.theme.PreTiendaBetaTheme
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {

    // 1. Inicializa el Repositorio de Tareas (Lógica en memoria)
    private val taskRepository = TaskRepository()

    // 2. Crear el cliente Retrofit y el Repositorio de Clima
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.openweathermap.org/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val weatherApiService = retrofit.create(WeatherApiService::class.java)
    private val weatherRepository = WeatherRepository(weatherApiService)

    // 3. Inicializa el ViewModel usando AMBOS repositorios a través de la Fábrica
    private val viewModel: TaskViewModel by viewModels {
        // Pasamos el repositorio de tareas Y el repositorio de clima a la fábrica
        TaskViewModelFactory(taskRepository, weatherRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PreTiendaBetaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // 4. Llama a la pantalla principal
                    TaskScreen(viewModel = viewModel)
                }
            }
        }
    }
}
package com.juan.pretiendabeta.domain.weather

import com.juan.pretiendabeta.data.remote.WeatherApiService
import com.juan.pretiendabeta.data.remote.WeatherResponse

// Aquí va tu clave API (¡REEMPLAZA ESTO CON TU CLAVE REAL!)
private const val API_KEY = "c2b5c4d88ad0bc669e45214f7ec49c86"
private const val DEFAULT_CITY = "Ourense" // Usaremos Ourense como ejemplo

class WeatherRepository(private val apiService: WeatherApiService) {

    suspend fun getWeatherData(): WeatherData {
        return try {
            val response = apiService.getCurrentWeather(
                city = DEFAULT_CITY,
                apiKey = API_KEY
            )
            WeatherData.Success(
                city = response.name,
                temperature = response.main.temp.toInt(),
                description = response.weather.firstOrNull()?.description ?: "Cargado"
            )
        } catch (e: Exception) {
            WeatherData.Error("Error al cargar el clima. ${e.message}")
        }
    }
}

// Data class para simplificar la salida de datos
sealed class WeatherData {
    data class Success(
        val city: String,
        val temperature: Int,
        val description: String
    ) : WeatherData()
    data class Error(val message: String) : WeatherData()
    object Loading : WeatherData()
}
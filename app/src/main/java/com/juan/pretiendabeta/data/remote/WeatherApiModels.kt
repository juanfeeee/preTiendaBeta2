package com.juan.pretiendabeta.data.remote

import com.google.gson.annotations.SerializedName

// Estructura simplificada para mapear la respuesta de la API (ej. OpenWeatherMap)
data class WeatherResponse(
    val name: String, // Nombre de la ciudad
    val main: MainData, // Datos de temperatura
    val weather: List<WeatherDetail> // Descripción del clima
)

data class MainData(
    val temp: Double // Temperatura
)

data class WeatherDetail(
    val main: String, // Estado principal (ej: "Clouds", "Rain")
    val description: String // Descripción (ej: "few clouds")
)
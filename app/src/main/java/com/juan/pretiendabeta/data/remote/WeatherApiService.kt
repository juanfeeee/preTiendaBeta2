package com.juan.pretiendabeta.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

// La interfaz de Retrofit que define la llamada
interface WeatherApiService {

    // Cambia la URL base en el constructor de Retrofit en el paso 2
    @GET("data/2.5/weather")
    suspend fun getCurrentWeather(
        @Query("q") city: String,
        @Query("units") units: String = "metric", // Para obtener Celsius
        @Query("appid") apiKey: String
    ): WeatherResponse
}
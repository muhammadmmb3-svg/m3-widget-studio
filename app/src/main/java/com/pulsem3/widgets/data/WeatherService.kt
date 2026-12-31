package com.pulsem3.widgets.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

data class WeatherSnapshot(
    val tempC: Int,
    val highC: Int,
    val lowC: Int,
    val humidity: Int,
    val condition: String,
    val icon: String
)

object WeatherService {

    suspend fun fetch(lat: Double, lon: Double): WeatherSnapshot? = withContext(Dispatchers.IO) {
        try {
            val endpoint = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,relative_humidity_2m,weather_code" +
                "&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1"

            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
            }

            if (conn.responseCode !in 200..299) return@withContext null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val json = JSONObject(body)
            val current = json.getJSONObject("current")
            val daily = json.getJSONObject("daily")
            val code = current.optInt("weather_code", 0)
            val (label, emoji) = describeCode(code)

            WeatherSnapshot(
                tempC = current.optDouble("temperature_2m", 0.0).roundToInt(),
                highC = daily.getJSONArray("temperature_2m_max").optDouble(0, 0.0).roundToInt(),
                lowC = daily.getJSONArray("temperature_2m_min").optDouble(0, 0.0).roundToInt(),
                humidity = current.optInt("relative_humidity_2m", 0),
                condition = label,
                icon = emoji
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun describeCode(code: Int): Pair<String, String> = when (code) {
        0 -> "Clear" to "☀️"
        1, 2 -> "Partly cloudy" to "⛅"
        3 -> "Cloudy" to "☁️"
        45, 48 -> "Foggy" to "🌫️"
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> "Rain" to "🌧️"
        71, 73, 75, 85, 86 -> "Snow" to "❄️"
        95, 96, 99 -> "Storm" to "⛈️"
        else -> "Fair" to "🌤️"
    }
}

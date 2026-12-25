package dev.lanzador.tablet.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt

/**
 * Cliente mínimo de Open-Meteo (https://open-meteo.com). No necesita clave;
 * el uso no comercial es gratuito y los datos son CC BY 4.0.
 */
object WeatherClient {

    suspend fun searchPlaces(query: String): List<WeatherPlace> = withContext(Dispatchers.IO) {
        val q = URLEncoder.encode(query.trim(), "UTF-8")
        val json = JSONObject(get("https://geocoding-api.open-meteo.com/v1/search?name=$q&count=6&language=${I18n.lang}&format=json"))
        val results = json.optJSONArray("results") ?: return@withContext emptyList()
        (0 until results.length()).map { i ->
            val o = results.getJSONObject(i)
            val name = o.optString("name")
            val detail = listOf(o.optString("admin1"), o.optString("country"))
                .filter { it.isNotBlank() && it != name }
                .joinToString(", ")
            WeatherPlace(name, detail, o.getDouble("latitude"), o.getDouble("longitude"))
        }
    }

    suspend fun current(place: WeatherPlace): WeatherNow = withContext(Dispatchers.IO) {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=${place.latitude}&longitude=${place.longitude}" +
            "&current=temperature_2m,weather_code,is_day,relative_humidity_2m,wind_speed_10m,apparent_temperature" +
            "&hourly=temperature_2m,weather_code,is_day&forecast_hours=9" +
            "&daily=temperature_2m_max,temperature_2m_min,weather_code" +
            "&timezone=auto&forecast_days=7"
        val json = JSONObject(get(url))
        val current = json.getJSONObject("current")
        val daily = json.getJSONObject("daily")
        val hourly = json.optJSONObject("hourly")
        val forecast = if (hourly == null) emptyList() else {
            val times = hourly.getJSONArray("time")
            val temps = hourly.getJSONArray("temperature_2m")
            val codes = hourly.getJSONArray("weather_code")
            val days = hourly.optJSONArray("is_day")
            (0 until times.length()).mapNotNull { i ->
                val hour = times.getString(i).substringAfter('T').take(2).toIntOrNull() ?: return@mapNotNull null
                HourForecast(hour, temps.getDouble(i).roundToInt(), codes.getInt(i), (days?.optInt(i, 1) ?: 1) == 1)
            }
        }
        val dates = daily.optJSONArray("time")
        val dailyCodes = daily.optJSONArray("weather_code")
        val days = if (dates == null || dailyCodes == null) emptyList() else (0 until dates.length()).mapNotNull { i ->
            runCatching {
                DayForecast(
                    java.time.LocalDate.parse(dates.getString(i)), dailyCodes.getInt(i),
                    daily.getJSONArray("temperature_2m_max").getDouble(i).roundToInt(),
                    daily.getJSONArray("temperature_2m_min").getDouble(i).roundToInt(),
                )
            }.getOrNull()
        }
        WeatherNow(
            place = place.name,
            temperature = current.getDouble("temperature_2m").roundToInt(),
            code = current.getInt("weather_code"),
            isDay = current.optInt("is_day", 1) == 1,
            max = daily.getJSONArray("temperature_2m_max").getDouble(0).roundToInt(),
            min = daily.getJSONArray("temperature_2m_min").getDouble(0).roundToInt(),
            hourly = forecast,
            humidity = current.optDouble("relative_humidity_2m").takeIf { !it.isNaN() }?.roundToInt(),
            windKmh = current.optDouble("wind_speed_10m").takeIf { !it.isNaN() }?.roundToInt(),
            feelsLike = current.optDouble("apparent_temperature").takeIf { !it.isNaN() }?.roundToInt(),
            daily = days,
            timezone = json.optString("timezone").takeIf { it.isNotBlank() && it != "GMT" },
        )
    }

    private fun get(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 8_000
        connection.readTimeout = 8_000
        try {
            if (connection.responseCode !in 200..299) throw IOException("HTTP ${connection.responseCode}")
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}

/** Códigos WMO que devuelve Open-Meteo. */
fun weatherDescription(code: Int): String = when (code) {
    0 -> tr("Despejado")
    1 -> tr("Casi despejado")
    2 -> tr("Nubes y claros")
    3 -> tr("Nublado")
    45, 48 -> tr("Niebla")
    in 51..57 -> tr("Llovizna")
    in 61..67 -> tr("Lluvia")
    in 71..77 -> tr("Nieve")
    in 80..82 -> tr("Chubascos")
    85, 86 -> tr("Chubascos de nieve")
    in 95..99 -> tr("Tormenta")
    else -> tr("Sin datos")
}

package dev.lanzador.tablet.data

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import android.os.UserHandle
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import java.time.LocalDate

/** Una actividad lanzable (una "app" del cajón). */
@Immutable
data class AppEntry(
    /** Identificador estable: componente + número de serie del perfil. */
    val key: String,
    val label: String,
    val packageName: String,
    val component: ComponentName,
    val user: UserHandle,
    /** Icono completo, a color. */
    val icon: ImageBitmap,
    /** Capa monocroma del icono adaptativo (Android 13+), en blanco sobre transparente. */
    val glyph: ImageBitmap?,
    /** Capa delantera del icono adaptativo, a color y sin el fondo. */
    val foreground: ImageBitmap?,
    /** Color dominante del icono, para tintar el cristal. */
    val tint: Int,
    /** ApplicationInfo.category */
    val category: Int,
    val isSystem: Boolean,
    val isWorkProfile: Boolean,
    /**
     * Silueta blanca sacada del icono cuando la app no trae capa monocroma,
     * recortada a su contenido. Sirve para que todos los iconos se vean iguales.
     */
    val silhouette: ImageBitmap? = null,
)

enum class LauncherStyle(val label: String, private val es: String) {
    CRISTAL("Cristal", "Widgets transparentes sobre un fondo vivo"),
    EXPRESIVO("Expresivo", "Formas onduladas y colores pastel"),
    BENTO("Bento", "Bloques de cristal oscuro con acento ámbar"),
    ENFOQUE("Enfoque", "Negro, reloj de puntos y apps en lista"),
    PLIEGUE("Pliegue", "Cabecera negra doblada sobre fondo naranja"),
    ;

    val description: String get() = tr(es)
}

enum class WallpaperMode(private val es: String) {
    STYLE("Del estilo"),
    PHOTO("Mi foto"),
    SYSTEM("Del sistema"),
    ;

    val label: String get() = tr(es)
}

@Immutable
data class WeatherPlace(
    val name: String,
    val detail: String,
    val latitude: Double,
    val longitude: Double,
) {
    fun encode(): String = listOf(name, detail, latitude, longitude).joinToString("\t")

    companion object {
        fun decode(raw: String?): WeatherPlace? {
            val parts = raw?.split('\t') ?: return null
            if (parts.size != 4) return null
            val lat = parts[2].toDoubleOrNull() ?: return null
            val lon = parts[3].toDoubleOrNull() ?: return null
            return WeatherPlace(parts[0], parts[1], lat, lon)
        }
    }
}

@Immutable
data class LauncherSettings(
    val style: LauncherStyle = LauncherStyle.CRISTAL,
    /** Un estilo distinto cada día, en orden. */
    val dailyRotation: Boolean = false,
    val wallpaperMode: WallpaperMode = WallpaperMode.STYLE,
    /** Ruta de la foto elegida como fondo (copiada dentro de la app). */
    val wallpaperPhoto: String? = null,
    val weatherPlace: WeatherPlace? = null,
    val timerMinutes: Int = 25,
    /** Oculta la barra de Android de abajo mientras se ve el escritorio. */
    val fullScreen: Boolean = true,
    /** Nombre y foto para la cabecera del estilo Pliegue (se quedan en la tablet). */
    val userName: String = "",
    val userPhoto: String? = null,
    /** Segundo lugar (p. ej. donde vive la familia): su hora y su tiempo en el estilo Pliegue. */
    val secondPlace: WeatherPlace? = null,
    /** Color de fondo del estilo Pliegue (ARGB); se elige en el panel de la rueda. */
    val pliegueColor: Int = PLIEGUE_ORANGE,
    /** En Pliegue, deslizar a los lados cambia de pestaña. */
    val pliegueGestures: Boolean = true,
    /** App que abre el disco de la pestaña Música (clave de la app); nula = buscarla sola. */
    val musicApp: String? = null,
    /** Último lugar hallado por la ubicación aproximada; se usa si no hay ciudad escrita a mano. */
    val autoPlace: WeatherPlace? = null,
    /** Idioma elegido en el panel del tema; nulo sigue al de Android. */
    val language: String? = null,
    val firstRunDone: Boolean = false,
) {
    fun effectiveStyle(today: LocalDate = LocalDate.now()): LauncherStyle =
        if (dailyRotation) LauncherStyle.entries[today.dayOfYear % LauncherStyle.entries.size] else style
}

/** Meses del calendario que se leen hacia atrás y hacia delante del actual. */
const val CALENDAR_MONTHS_BACK = 1
const val CALENDAR_MONTHS_AHEAD = 11

/** Naranja original del estilo Pliegue. */
const val PLIEGUE_ORANGE = 0xFFEA962F.toInt()

@Immutable
data class HourForecast(val hour: Int, val temperature: Int, val code: Int, val isDay: Boolean)

@Immutable
data class WeatherNow(
    val place: String,
    val temperature: Int,
    val code: Int,
    val isDay: Boolean,
    val max: Int,
    val min: Int,
    val hourly: List<HourForecast> = emptyList(),
    val humidity: Int? = null,
    val windKmh: Int? = null,
    val feelsLike: Int? = null,
    val daily: List<DayForecast> = emptyList(),
    /** Zona horaria del lugar según Open-Meteo, p. ej. «America/Lima». */
    val timezone: String? = null,
)

@Immutable
data class DayForecast(val date: LocalDate, val code: Int, val max: Int, val min: Int)

/** Datos para «Info de la tablet» del estilo Pliegue. */
@Immutable
data class DeviceInfo(
    val model: String = "",
    val android: String = "",
    val cpu: String = "",
    val ramUsedGb: Double = 0.0,
    val ramTotalGb: Double = 0.0,
    val storageUsedGb: Double = 0.0,
    val storageTotalGb: Double = 0.0,
)

sealed interface WeatherUi {
    data object NotSet : WeatherUi
    data class Loading(val place: String) : WeatherUi
    data class Ready(val data: WeatherNow) : WeatherUi
    /** [noLocation]: no se pudo saber dónde está la tablet (no es la red). */
    data class Error(val place: String, val noLocation: Boolean = false) : WeatherUi
}

@Immutable
data class BatteryState(val level: Int, val charging: Boolean) {
    companion object {
        fun from(intent: Intent): BatteryState? {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (level < 0 || scale <= 0) return null
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            return BatteryState(level * 100 / scale, charging)
        }
    }
}

@Immutable
data class CalendarEvent(
    val id: Long,
    val title: String,
    val begin: Long,
    val end: Long,
    val allDay: Boolean,
    val color: Int,
)

sealed interface CalendarUi {
    data object NoPermission : CalendarUi
    /**
     * [days]: los eventos de cada día con algo, desde el mes anterior hasta
     * [CALENDAR_MONTHS_AHEAD] meses por delante (con los días vecinos de cada cuadrícula).
     */
    data class Ready(
        val today: List<CalendarEvent>,
        val tomorrow: CalendarEvent?,
        val days: Map<LocalDate, List<CalendarEvent>> = emptyMap(),
    ) : CalendarUi
}

@Immutable
data class MediaInfo(
    val packageName: String,
    val title: String,
    val artist: String,
    val art: ImageBitmap?,
    val playing: Boolean,
    val durationMs: Long,
    val positionMs: Long,
    /** SystemClock.elapsedRealtime() del momento en que se midió [positionMs]. */
    val positionAt: Long,
    val speed: Float,
    val album: String = "",
    /** Título de la siguiente canción de la cola, si la app la da. */
    val next: String = "",
) {
    /** Clave de la canción para su puntuación propia: título y artista, como en el móvil. */
    val songKey: String get() = "$title|$artist"
}

@Immutable
data class NotifSummary(val packageName: String, val count: Int, val title: String?, val text: String?)

sealed interface PhotoUi {
    data object NoPermission : PhotoUi
    data object Empty : PhotoUi
    data class Ready(val title: String, val subtitle: String, val cover: ImageBitmap, val uri: Uri) : PhotoUi
}

@Immutable
data class DeviceToggles(
    val wifiOn: Boolean = false,
    val bluetoothOn: Boolean = false,
    val dndOn: Boolean = false,
    val torchOn: Boolean = false,
    val torchAvailable: Boolean = false,
    val autoRotate: Boolean = false,
    val storageUsedPercent: Int = 0,
)

@Immutable
data class TaskItem(val id: Long, val text: String, val done: Boolean)

/** Temporizador de enfoque. Si [endAt] > 0 está en marcha; si no, quedan [remainingMs]. */
@Immutable
data class TimerState(val durationMs: Long, val endAt: Long, val remainingMs: Long) {
    val running: Boolean get() = endAt > 0
    fun remainingAt(now: Long): Long = if (running) (endAt - now).coerceAtLeast(0) else remainingMs
}

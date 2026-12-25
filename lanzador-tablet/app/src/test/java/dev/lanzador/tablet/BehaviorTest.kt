package dev.lanzador.tablet

import dev.lanzador.tablet.ui.Overlay
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.hasSetTextAction
import dev.lanzador.tablet.data.decodeLaunches
import dev.lanzador.tablet.data.encodeLaunches
import dev.lanzador.tablet.data.quickRow
import dev.lanzador.tablet.data.LaunchStat
import dev.lanzador.tablet.data.I18n
import androidx.compose.ui.test.printToString
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import dev.lanzador.tablet.data.LocalWidgetHub
import dev.lanzador.tablet.data.WidgetSource
import dev.lanzador.tablet.data.WidgetOption
import dev.lanzador.tablet.data.WEATHER_WIDGET
import dev.lanzador.tablet.data.PlacedWidget
import dev.lanzador.tablet.data.MemoryWidgets
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import dev.lanzador.tablet.ui.styles.PLACE_TURN_MS
import dev.lanzador.tablet.data.DayForecast
import dev.lanzador.tablet.data.WeatherUi
import dev.lanzador.tablet.data.WeatherPlace
import dev.lanzador.tablet.data.WeatherNow
import android.content.Intent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import dev.lanzador.tablet.ui.SystemPage
import dev.lanzador.tablet.ui.styles.LocalPliegueTab
import dev.lanzador.tablet.ui.styles.PliegueTab
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.ViewModelProvider
import dev.lanzador.tablet.data.AppEntry
import dev.lanzador.tablet.data.BatteryState
import dev.lanzador.tablet.data.CalendarEvent
import dev.lanzador.tablet.data.CalendarUi
import dev.lanzador.tablet.data.LauncherSettings
import dev.lanzador.tablet.data.LauncherStyle
import dev.lanzador.tablet.data.MediaInfo
import dev.lanzador.tablet.data.PhotoUi
import dev.lanzador.tablet.ui.HomeState
import dev.lanzador.tablet.ui.LauncherActions
import dev.lanzador.tablet.ui.LauncherScreen
import dev.lanzador.tablet.ui.Permission
import dev.lanzador.tablet.ui.QuickAction
import dev.lanzador.tablet.ui.common.Backdrop
import dev.lanzador.tablet.ui.common.LocalFixedTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDateTime

/** Registra lo que la interfaz pide, sin tocar Android. */
private class Recorder : LauncherActions {
    val calls = mutableListOf<String>()
    var styleSet: LauncherStyle? = null
    val calendarOpened get() = calls.count { it == "openCalendar" }
    override fun openCalendar(event: CalendarEvent?) { calls += "openCalendar" }
    override fun openCalendarAt(millis: Long) { calls += "openCalendarAt" }
    override fun setStyle(style: LauncherStyle) { calls += "setStyle"; styleSet = style }
    override fun request(permission: Permission) { calls += "request:$permission" }
    override fun openClock() { calls += "openClock" }
    override fun launch(app: AppEntry) { calls += "launch" }
    override fun quick(action: QuickAction) { calls += "quick:$action" }
    override fun openMediaApp(media: MediaInfo) { calls += "openMediaApp" }
    override fun openMusicApp() { calls += "openMusicApp" }
    override fun refreshWeather() { calls += "refreshWeather" }
    override fun webSearch(query: String) { calls += "webSearch" }
    override fun voiceSearch() { calls += "voiceSearch" }
    override fun mediaPlayPause() { calls += "mediaPlayPause" }
    override fun mediaNext() { calls += "mediaNext" }
    var seekedTo: Long? = null
    override fun mediaSeek(positionMs: Long) { calls += "mediaSeek"; seekedTo = positionMs }
    override fun volume(up: Boolean) { calls += if (up) "volume+" else "volume-" }
    override fun rateSong(stars: Int) { calls += "rate:$stars" }
    var replaced: Pair<Int, String>? = null
    override fun replaceFavorite(slot: Int, app: AppEntry) { calls += "replaceFavorite"; replaced = slot to app.label }
    override fun timerStart() { calls += "timerStart" }
    override fun openPhoto(photos: PhotoUi) { calls += "openPhoto" }
    override fun expandNotifications() { calls += "expandNotifications" }
    var settings = LauncherSettings()
    override fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) { calls += "updateSettings"; settings = transform(settings) }
    override fun openSystemPage(page: SystemPage) { calls += "page:$page" }
}

/**
 * Comprueba los dos fallos vistos en la tablet:
 * 1. Mantener pulsado un widget abría el widget al soltar en vez del selector de estilo.
 * 2. Las apps abiertas desde el launcher quedaban encima de él al pulsar Inicio.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "es-rES-w1280dp-h800dp-land-hdpi")
class BehaviorTest {
    @org.junit.Before fun spanish() { I18n.lang = "es" }
    @org.junit.After fun backToSpanish() { I18n.lang = "es" }


    @get:Rule
    val compose = createComposeRule()

    private val now = System.currentTimeMillis()
    private val event = CalendarEvent(7, "Reunión de prueba", now + 2 * 3_600_000L, now + 3 * 3_600_000L, false, 0xFF8AB4FF.toInt())

    private fun state(style: LauncherStyle) = HomeState(
        style = style,
        settings = LauncherSettings(style = style, firstRunDone = true),
        calendar = CalendarUi.Ready(listOf(event), null),
    )

    private fun show(style: LauncherStyle, actions: LauncherActions) {
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5)) {
                LauncherScreen(state(style), actions, backdropOverride = Backdrop.None)
            }
        }
    }

    @Test
    fun enfoque_mantenerPulsadoElEvento_abreSelectorYNoElCalendario() {
        val rec = Recorder()
        show(LauncherStyle.ENFOQUE, rec)
        compose.onNodeWithText("REUNIÓN DE PRUEBA", substring = true).performTouchInput { longClick() }
        compose.waitForIdle()
        compose.onNodeWithText("Estilo de hoy").assertIsDisplayed()
        assertEquals("No debe abrir el calendario al soltar", 0, rec.calendarOpened)
    }

    @Test
    fun enfoque_tocarElEvento_abreElCalendario() {
        val rec = Recorder()
        show(LauncherStyle.ENFOQUE, rec)
        compose.onNodeWithText("REUNIÓN DE PRUEBA", substring = true).performClick()
        compose.waitForIdle()
        assertEquals(1, rec.calendarOpened)
        assertEquals(0, compose.onAllNodesWithContentDescription("Elegido").fetchSemanticsNodes().size)
    }

    @Test
    fun cristal_mantenerPulsadaLaAgenda_abreSelector() {
        val rec = Recorder()
        show(LauncherStyle.CRISTAL, rec)
        compose.onNodeWithText("Reunión de prueba").performTouchInput { longClick() }
        compose.waitForIdle()
        compose.onNodeWithText("Estilo de hoy").assertIsDisplayed()
        assertEquals(0, rec.calendarOpened)
    }

    @Test
    fun botonPaleta_abreSelector_yElegirEstiloLoCambia() {
        val rec = Recorder()
        var style by mutableStateOf(LauncherStyle.CRISTAL)
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5)) {
                LauncherScreen(state(style), rec, backdropOverride = Backdrop.None)
            }
        }
        for (s in LauncherStyle.entries) {
            style = s
            rec.styleSet = null
            compose.waitForIdle()
            if (s == LauncherStyle.PLIEGUE) {
                // En Pliegue la rueda abre «Ajustes del tema», que lleva a los estilos.
                compose.onNodeWithContentDescription("Ajustes del tema").performClick()
                compose.waitForIdle()
                compose.onNodeWithText("OTRO ESTILO").performClick()
            } else {
                compose.onAllNodesWithContentDescription("Cambiar estilo").onFirst().performClick()
            }
            compose.waitForIdle()
            compose.onNodeWithText("Estilo de hoy").assertIsDisplayed()
            compose.onNodeWithText("Bento").performClick()
            compose.waitForIdle()
            assertEquals("Desde $s", LauncherStyle.BENTO, rec.styleSet)
        }
    }

    @Test
    fun pliegue_cambiarDePestana_noAbreNada_yElEventoSeComportaIgual() {
        val rec = Recorder()
        show(LauncherStyle.PLIEGUE, rec)
        // Cada pestaña se pulsa desde otra, para que su nombre no se repita en la cabecera.
        for (t in listOf("MÚSICA", "TIEMPO", "INICIO", "CALENDARIO")) {
            compose.onNodeWithText(t).performClick()
            compose.waitForIdle()
        }
        assertEquals("Cambiar de pestaña no debe abrir nada", emptyList<String>(), rec.calls)
        // El evento sale en la cabecera («Primer evento») y en la lista; se prueba el de la lista.
        compose.onAllNodesWithText("Reunión de prueba").onLast().performTouchInput { longClick() }
        compose.waitForIdle()
        compose.onNodeWithText("Estilo de hoy").assertIsDisplayed()
        assertEquals("Mantener pulsado no abre el calendario", 0, rec.calendarOpened)
        compose.onNodeWithContentDescription("Cerrar").performClick()
        compose.waitForIdle()
        compose.onAllNodesWithText("Reunión de prueba").onLast().performClick()
        compose.waitForIdle()
        assertEquals(1, rec.calendarOpened)
    }

    @Test
    fun pliegue_cambiarLaAppDeUnCuadro() {
        val rec = Recorder()
        val apps = listOf("Chrome", "Tidal", "Teléfono").mapIndexed { i, label -> app(i, label) }
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5)) {
                val st = state(LauncherStyle.PLIEGUE).copy(apps = apps, favorites = listOf(apps[0], apps[2]), favoriteKeys = setOf(apps[0].key, apps[2].key))
                LauncherScreen(st, rec, backdropOverride = Backdrop.None)
            }
        }
        // Mantener pulsado el cuadro de Chrome → «Cambiar por otra app» → elegir Tidal.
        compose.onAllNodes(clickLabel("Abrir Chrome")).onFirst().performTouchInput { longClick() }
        compose.waitForIdle()
        compose.onNodeWithText("Cambiar por otra app").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Cuadro 1 · ahora: Chrome").assertIsDisplayed()
        compose.onNodeWithText("Tidal").performClick()
        compose.waitForIdle()
        assertEquals(0 to "Tidal", rec.replaced)
        assertEquals(0, compose.onAllNodesWithText("ELIGE").fetchSemanticsNodes().size)
        // Un cuadro vacío abre el selector directamente, para el hueco que toca.
        compose.onAllNodes(clickLabel("Elegir app para este cuadro")).onFirst().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Cuadro 3 · vacío").assertIsDisplayed()
        assertEquals("No abre ninguna app al elegir", listOf("replaceFavorite"), rec.calls)
    }

    @Test
    fun pliegue_filasDeInformacion_panelDelTema_yDeslizar() {
        val rec = Recorder()
        show(LauncherStyle.PLIEGUE, rec)
        // Las filas de información abren su pantalla de Ajustes.
        compose.onNodeWithText("MODELO").performClick()
        compose.onNodeWithText("CPU").performClick()
        compose.onNodeWithText("RAM").performClick()
        compose.onNodeWithText("ALMACENAMIENTO").performClick()
        compose.waitForIdle()
        assertEquals(listOf("page:DEVICE_INFO", "page:DEVICE_INFO", "page:APPS", "page:STORAGE"), rec.calls)
        rec.calls.clear()
        // La rueda abre «Ajustes del tema»; un color cambia el fondo y la barra se enciende.
        compose.onNodeWithContentDescription("Ajustes del tema").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("AJUSTES DEL TEMA").assertExists()
        compose.onNodeWithContentDescription("Azul").performClick()
        compose.onNodeWithText("BARRA APAGADA").performClick()
        compose.waitForIdle()
        assertEquals(0xFF5783DB.toInt(), rec.settings.pliegueColor)
        assertEquals(false, rec.settings.fullScreen)
        compose.onNodeWithContentDescription("Cerrar").performClick()
        compose.waitForIdle()
        assertEquals(0, compose.onAllNodesWithText("AJUSTES DEL TEMA").fetchSemanticsNodes().size)
        // Deslizar a la izquierda pasa a Calendario y a la derecha vuelve a Inicio.
        compose.onRoot().performTouchInput { swipeLeft(startX = width * 0.8f, endX = width * 0.2f) }
        compose.waitForIdle()
        compose.onNodeWithText("Y EVENTOS").assertExists()
        compose.onRoot().performTouchInput { swipeRight(startX = width * 0.2f, endX = width * 0.8f) }
        compose.waitForIdle()
        compose.onNodeWithText("MODELO").assertExists()
        assertEquals("Deslizar no abre nada", listOf("updateSettings", "updateSettings"), rec.calls)
    }

    @Test
    fun temporizador_trasReiniciar_seReprogramaOTermina() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = dev.lanzador.tablet.data.LauncherPrefs.get(ctx)
        val minute = 60_000L
        // Apagada más allá de la hora de fin: se da por terminado en vez de quedarse en 0:00.
        prefs.setTimer(dev.lanzador.tablet.data.TimerState(25 * minute, System.currentTimeMillis() - minute, 25 * minute))
        dev.lanzador.tablet.data.FocusTimer.sync(ctx)
        assertEquals(false, prefs.timer.value.running)
        // Aún sin terminar: se vuelve a programar el aviso a la misma hora.
        val end = System.currentTimeMillis() + 10 * minute
        prefs.setTimer(dev.lanzador.tablet.data.TimerState(25 * minute, end, 10 * minute))
        dev.lanzador.tablet.data.FocusTimer.sync(ctx)
        val alarms = org.robolectric.Shadows.shadowOf(ctx.getSystemService(android.app.AlarmManager::class.java))
        assertEquals(end, alarms.peekNextScheduledAlarm()?.triggerAtMs)
        assertEquals(true, prefs.timer.value.running)
    }

    @Test
    fun pliegue_musica_eligeLaAppYLaAbre() {
        val rec = Recorder()
        val apps = listOf("Chrome", "Tidal", "Teléfono").mapIndexed { i, label -> app(i, label) }
        var musicKey by mutableStateOf<String?>(null)
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5), LocalPliegueTab provides PliegueTab.MUSICA) {
                val base = state(LauncherStyle.PLIEGUE)
                val st = base.copy(apps = apps, mediaSupported = false, settings = base.settings.copy(musicApp = musicKey))
                LauncherScreen(st, rec, backdropOverride = Backdrop.None)
            }
        }
        // Sin app de música reconocida, el botón deja elegirla y no sale el aviso de «no tiene esa pantalla».
        compose.onNodeWithText("Elegir app de música").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("DE MÚSICA").assertExists()
        compose.onNodeWithText("Tidal").performClick()
        compose.waitForIdle()
        assertEquals(apps[1].key, rec.settings.musicApp)
        assertEquals(listOf("updateSettings", "launch"), rec.calls)
        // Ya elegida: el botón la nombra y el disco la abre.
        musicKey = rec.settings.musicApp
        rec.calls.clear()
        compose.waitForIdle()
        compose.onNodeWithText("Abrir Tidal").performClick()
        compose.onAllNodes(clickLabel("Abrir la app de música")).onFirst().performClick()
        compose.waitForIdle()
        assertEquals(listOf("launch", "launch"), rec.calls)
    }

    @Test
    fun musica_seReconoceTidalAunqueNoSeaLaPredeterminada() {
        val tidal = app(1, "TIDAL").copy(packageName = "com.aspiro.tidal", key = "com.aspiro.tidal/.Main#0")
        val otras = listOf(app(0, "Chrome"), tidal, app(2, "Notas"))
        assertEquals(tidal, dev.lanzador.tablet.data.MusicApps.pick(otras, null))
        assertEquals(otras[2], dev.lanzador.tablet.data.MusicApps.pick(otras, otras[2].key))
        assertEquals(null, dev.lanzador.tablet.data.MusicApps.pick(listOf(app(0, "Chrome")), null))
    }

    @Test
    fun pliegue_calendario_tocarUnDiaEnseñaSusEventos() {
        val rec = Recorder()
        val zone = java.time.ZoneId.systemDefault()
        val day28 = java.time.LocalDate.of(2026, 11, 28)
        val begin = day28.atTime(21, 0).atZone(zone).toInstant().toEpochMilli()
        val cena = CalendarEvent(9, "Cena familiar", begin, begin + 7_200_000L, false, 0xFF8AB4FF.toInt())
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5), LocalPliegueTab provides PliegueTab.CALENDARIO) {
                val st = state(LauncherStyle.PLIEGUE).copy(calendar = CalendarUi.Ready(listOf(event), null, mapOf(day28 to listOf(cena))))
                LauncherScreen(st, rec, backdropOverride = Backdrop.None)
            }
        }
        // Tocar el 28 enseña su evento sin abrir nada.
        compose.onNode(clickLabel("Ver sábado 28 de noviembre")).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("SÁBADO 28 DE NOVIEMBRE").assertExists()
        compose.onNodeWithText("Cena familiar").assertExists()
        compose.onNodeWithText("21:00 – 23:00").assertExists()
        assertEquals(emptyList<String>(), rec.calls)
        // El evento abre Calendario.
        compose.onNodeWithText("Cena familiar").performClick()
        // Un día vacío lo dice y deja abrir ese día en Calendario.
        compose.onNode(clickLabel("Ver jueves 26 de noviembre")).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Nada en el calendario ese día.").assertExists()
        compose.onNodeWithText("Abrir en Calendario").performClick()
        // La X vuelve a los próximos eventos.
        compose.onNodeWithContentDescription("Volver a próximos eventos").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("PRÓXIMOS EVENTOS").assertExists()
        assertEquals(listOf("openCalendar", "openCalendarAt"), rec.calls)
    }

    @Test
    fun pliegue_calendario_flechasDeMesYSiguienteDiaConEventos() {
        val rec = Recorder()
        val zone = java.time.ZoneId.systemDefault()
        fun ev(id: Long, title: String, day: java.time.LocalDate) = day.atTime(18, 0).atZone(zone).toInstant().toEpochMilli().let {
            CalendarEvent(id, title, it, it + 3_600_000L, false, 0xFF8AB4FF.toInt())
        }
        val d28 = java.time.LocalDate.of(2026, 11, 28)
        val d3 = java.time.LocalDate.of(2026, 12, 3)
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5), LocalPliegueTab provides PliegueTab.CALENDARIO) {
                val days = mapOf(d28 to listOf(ev(1, "Cena familiar", d28)), d3 to listOf(ev(2, "Dentista", d3)))
                LauncherScreen(state(LauncherStyle.PLIEGUE).copy(calendar = CalendarUi.Ready(emptyList(), null, days)), rec, backdropOverride = Backdrop.None)
            }
        }
        // «Próximos eventos» enseña lo siguiente aunque no sea hoy ni mañana.
        compose.onNodeWithText("Cena familiar").assertExists()
        compose.onNodeWithText("Dentista").assertExists()
        // › salta al siguiente día con eventos; si es de otro mes, la cuadrícula cambia de mes.
        compose.onNode(clickLabel("Siguiente día con eventos")).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("SÁBADO 28 DE NOVIEMBRE").assertExists()
        compose.onNode(clickLabel("Siguiente día con eventos")).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("JUEVES 3 DE DICIEMBRE").assertExists()
        compose.onNodeWithText("DICIEMBRE 2026").assertExists()
        assertEquals(0, compose.onAllNodes(clickLabel("Siguiente día con eventos")).fetchSemanticsNodes().size)
        compose.onNode(clickLabel("Día anterior con eventos")).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("NOVIEMBRE 2026").assertExists()
        // Las flechas del mes llegan hasta el mes anterior.
        compose.onNode(clickLabel("Mes anterior")).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("OCTUBRE 2026").assertExists()
        assertEquals(0, compose.onAllNodes(clickLabel("Mes anterior")).fetchSemanticsNodes().size)
        compose.onNode(clickLabel("Mes siguiente")).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("NOVIEMBRE 2026").assertExists()
        assertEquals("Moverse por el calendario no abre nada", emptyList<String>(), rec.calls)
    }

    @Test
    fun pliegue_tiempo_lasDosCiudadesSeTurnanCada6Segundos() {
        fun now(place: String, temp: Int, feels: Int) = WeatherNow(place, temp, 1, true, temp + 2, temp - 4, feelsLike = feels,
            daily = (0..6).map { DayForecast(java.time.LocalDate.of(2026, 11, 21).plusDays(it.toLong()), 1, temp + 2, temp - 4) })
        val madrid = WeatherPlace("Madrid", "España", 40.4, -3.7)
        val lima = WeatherPlace("Lima", "Perú", -12.05, -77.04)
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5), LocalPliegueTab provides PliegueTab.TIEMPO) {
                LauncherScreen(
                    state(LauncherStyle.PLIEGUE).copy(
                        settings = LauncherSettings(style = LauncherStyle.PLIEGUE, firstRunDone = true, weatherPlace = madrid, secondPlace = lima),
                        weather = WeatherUi.Ready(now("Madrid", 14, 12)), weather2 = WeatherUi.Ready(now("Lima", 22, 23)),
                    ),
                    Recorder(), backdropOverride = Backdrop.None,
                )
            }
        }
        // Empieza por la primera ciudad, con seis días de previsión.
        compose.onNodeWithText("16° / 10° · Sensación 12°").assertExists()
        assertEquals(6, compose.onAllNodesWithText("Máx 16°").fetchSemanticsNodes().size)
        compose.mainClock.advanceTimeBy(PLACE_TURN_MS + 1_000)
        compose.waitForIdle()
        compose.onNodeWithText("24° / 18° · Sensación 23°").assertExists()
        assertEquals(6, compose.onAllNodesWithText("Máx 24°").fetchSemanticsNodes().size)
        compose.mainClock.advanceTimeBy(PLACE_TURN_MS + 1_000)
        compose.waitForIdle()
        compose.onNodeWithText("16° / 10° · Sensación 12°").assertExists()
    }

    @Test
    fun pliegue_tiempo_errorSeVeComoErrorYOfreceReintentar() {
        val rec = Recorder()
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5), LocalPliegueTab provides PliegueTab.TIEMPO) {
                LauncherScreen(state(LauncherStyle.PLIEGUE).copy(weather = WeatherUi.Error("Madrid")), rec, backdropOverride = Backdrop.None)
            }
        }
        compose.onNodeWithText("No se pudo cargar la previsión de Madrid", substring = true).assertExists()
        assertEquals(0, compose.onAllNodesWithText("Cargando", substring = true).fetchSemanticsNodes().size)
        compose.onNodeWithText("Reintentar").performClick()
        assertEquals(listOf("refreshWeather"), rec.calls)
    }

    @Test
    fun pliegue_musica_barraArrastrable_volumen_ySiguiente() {
        val rec = Recorder()
        val media = MediaInfo("demo.music", "Clair de lune", "Claude Debussy", null, false, 300_000, 60_000, 0L, 1f, album = "Suite bergamasque", next = "Rêverie")
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5), LocalPliegueTab provides PliegueTab.MUSICA) {
                LauncherScreen(state(LauncherStyle.PLIEGUE).copy(media = media, notificationAccess = true), rec, backdropOverride = Backdrop.None)
            }
        }
        compose.onNodeWithText("A continuación : Rêverie").assertExists()
        compose.onNodeWithText("Álbum : Suite bergamasque").assertExists()
        // Arrastrar la barra hasta el final lleva la canción cerca del final; no cambia de pestaña.
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).performTouchInput {
            down(centerLeft + Offset(width * 0.25f, 0f))
            moveTo(centerLeft + Offset(width * 0.6f, 0f))
            moveTo(centerLeft + Offset(width * 0.9f, 0f))
            up()
        }
        compose.waitForIdle()
        compose.onNodeWithText("SONANDO").assertExists()
        val to = rec.seekedTo ?: error("No se movió la canción")
        assert(to in 250_000L..290_000L) { "Posición $to" }
        compose.onNode(clickLabel("Subir el volumen")).performClick()
        compose.onNode(clickLabel("Bajar el volumen")).performClick()
        compose.onNode(clickLabel("Siguiente")).performClick()
        assertEquals(listOf("mediaSeek", "volume+", "volume-", "mediaNext"), rec.calls)
    }

    @Test
    fun pliegue_musica_estrellas() {
        val rec = Recorder()
        val media = MediaInfo("demo.music", "Clair de lune", "Claude Debussy", null, false, 300_000, 60_000, 0L, 1f)
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5), LocalPliegueTab provides PliegueTab.MUSICA) {
                LauncherScreen(state(LauncherStyle.PLIEGUE).copy(media = media, notificationAccess = true, rating = 2), rec, backdropOverride = Backdrop.None)
            }
        }
        compose.onNode(clickLabel("4 de 5 estrellas")).performClick()
        compose.onNode(clickLabel("Quitar una estrella")).performClick()
        compose.onNode(clickLabel("Añadir una estrella")).performClick()
        assertEquals(listOf("rate:4", "rate:1", "rate:3"), rec.calls)
        // La clave de la nota es título y artista, como en el móvil.
        assertEquals("Clair de lune|Claude Debussy", media.songKey)
        val state = dev.lanzador.tablet.ui.buildHomeState(
            emptyList(), emptyList(), emptyList(), emptySet(), emptyMap(), LauncherSettings(), LauncherStyle.PLIEGUE, WeatherUi.NotSet, null, null,
            CalendarUi.NoPermission, media, emptyMap(), true, PhotoUi.NoPermission, dev.lanzador.tablet.data.DeviceToggles(), emptyList(), dev.lanzador.tablet.data.TimerState(0, 0, 0), false, 0, false,
            ratings = mapOf("Clair de lune|Claude Debussy" to 5),
        )
        assertEquals(5, state.rating)
    }

    @Test
    fun pliegue_widgets_anadirMoverEnsancharYQuitar() {
        val hub = MemoryWidgets(
            listOf(PlacedWidget(1, true, 4)),
            listOf(WidgetSource("demo.reloj", "Reloj", null, listOf(WidgetOption("r1", "Digital", 2, 2), WidgetOption("r3", "Ciudades", 4, 2)))),
        ) { id, modifier -> Box(modifier.semantics { contentDescription = "widget $id" }) }
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5), LocalPliegueTab provides PliegueTab.WIDGETS, LocalWidgetHub provides hub) {
                LauncherScreen(state(LauncherStyle.PLIEGUE), Recorder(), backdropOverride = Backdrop.None)
            }
        }
        // Añadir: primero la app y después el widget; el de cuatro columnas va a todo el ancho.
        compose.onNode(clickLabel("Añadir widget")).performClick()
        compose.onNode(clickLabel("Widgets de Reloj")).performClick()
        compose.onNodeWithText("UN WIDGET").assertExists()
        compose.onNode(clickLabel("Poner Ciudades")).performClick()
        compose.waitForIdle()
        assertEquals(false, hub.choosing)
        assertEquals(listOf(1 to true, 100 to false), hub.placed.map { it.id to it.half })
        // El del tiempo propio.
        compose.onNode(clickLabel("Añadir widget")).performClick()
        compose.onNode(clickLabel("Poner el widget del tiempo")).performClick()
        compose.waitForIdle()
        assertEquals(WEATHER_WIDGET, hub.placed.last().id)
        // Mantenerlo pulsado enseña los mandos.
        compose.onNodeWithContentDescription("Widget del tiempo").performTouchInput { longClick() }
        compose.waitForIdle()
        assertEquals(WEATHER_WIDGET, hub.selected)
        compose.onNode(clickLabel("Subir")).performClick()
        compose.onNode(clickLabel("Ancho")).performClick()
        compose.onNode(clickLabel("Estirar")).performClick()
        assertEquals(PlacedWidget(WEATHER_WIDGET, true, 5), hub.placed[1])
        compose.onNode(clickLabel("Quitar")).performClick()
        compose.waitForIdle()
        assertEquals(listOf(1, 100), hub.placed.map { it.id })
        compose.onNode(clickLabel("Añadir widget")).assertExists()
    }

    @Test
    fun pliegue_atras_sueltaElWidgetYVuelveAInicio() {
        val hub = MemoryWidgets(listOf(PlacedWidget(WEATHER_WIDGET, false, 4)))
        var back: androidx.activity.OnBackPressedDispatcher? = null
        compose.setContent {
            back = androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5), LocalPliegueTab provides PliegueTab.WIDGETS, LocalWidgetHub provides hub) {
                LauncherScreen(state(LauncherStyle.PLIEGUE), Recorder(), backdropOverride = Backdrop.None)
            }
        }
        compose.onNodeWithContentDescription("Widget del tiempo").performTouchInput { longClick() }
        compose.waitForIdle()
        assertEquals(WEATHER_WIDGET, hub.selected)
        compose.runOnIdle { back!!.onBackPressed() }
        compose.waitForIdle()
        assertEquals(null, hub.selected)
        compose.onNodeWithText("TUS").assertExists()
        compose.runOnIdle { back!!.onBackPressed() }
        compose.waitForIdle()
        compose.onNodeWithText("HOLA").assertExists()
    }

    @Test
    fun pliegue_widgetDelTiempo_llevaALaPestanaTiempo() {
        val hub = MemoryWidgets(listOf(PlacedWidget(WEATHER_WIDGET, false, 4)))
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5), LocalPliegueTab provides PliegueTab.WIDGETS, LocalWidgetHub provides hub) {
                LauncherScreen(state(LauncherStyle.PLIEGUE), Recorder(), backdropOverride = Backdrop.None)
            }
        }
        compose.onNodeWithContentDescription("Widget del tiempo").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("PREVISIÓN").assertExists()
    }

    @Test
    fun silueta_quitaElFondoYDejaElDibujo() {
        val w = 40
        // Fondo azul opaco con un cuadrado amarillo en el centro.
        val px = IntArray(w * w) { i -> val x = i % w; val y = i / w; if (x in 14..25 && y in 14..25) 0xFFFFD000.toInt() else 0xFF1E3A8A.toInt() }
        val out = dev.lanzador.tablet.data.Silhouette.make(px, w, w)!!
        assertEquals("centro opaco", 255, out[20 * w + 20] ushr 24)
        assertEquals("fondo transparente", 0, out[4 * w + 4] ushr 24)
        assertEquals("blanco", 0xFFFFFF, out[20 * w + 20] and 0xFFFFFF)
        // Sin fondo: la silueta es la forma tal cual.
        val disk = IntArray(w * w) { i -> val x = i % w - 20; val y = i / w - 20; if (x * x + y * y < 100) 0xFFE53935.toInt() else 0 }
        val out2 = dev.lanzador.tablet.data.Silhouette.make(disk, w, w)!!
        assertEquals(255, out2[20 * w + 20] ushr 24)
        assertEquals(0, out2[0] ushr 24)
    }

    private fun clickLabel(label: String) = SemanticsMatcher("acción de toque «$label»") { it.config.getOrNull(SemanticsActions.OnClick)?.label == label }

    private fun app(i: Int, label: String): AppEntry {
        val bmp = android.graphics.Bitmap.createBitmap(48, 48, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
        return AppEntry(
            key = "demo.app$i/.Main#0", label = label, packageName = "demo.app$i",
            component = android.content.ComponentName("demo.app$i", "demo.app$i.Main"), user = android.os.Process.myUserHandle(),
            icon = bmp, glyph = bmp, foreground = null, tint = 0xFF888888.toInt(), category = -1, isSystem = false, isWorkProfile = false,
        )
    }

    @Test
    fun cajon_filaRapida_masUsadasYUltimas() {
        val now = 1_800_000_000_000L
        val h = 3_600_000L
        val day = 24 * h
        val apps = listOf("Alfa", "Beta", "Celta", "Delta", "Eco", "Foxtrot", "Golf").mapIndexed { i, l -> app(i, l) }
        val k = apps.associate { it.label to it.key }
        val stats = mapOf(
            k.getValue("Alfa") to LaunchStat(10.0, now - 14 * day), // 2,5 puntos hoy
            k.getValue("Beta") to LaunchStat(5.0, now - day), // 4,5
            k.getValue("Celta") to LaunchStat(1.0, now - h), // la última
            k.getValue("Delta") to LaunchStat(3.0, now - 2 * h), // 3
            k.getValue("Eco") to LaunchStat(20.0, now - h / 6), // la más usada, pero está en Inicio
            k.getValue("Foxtrot") to LaunchStat(1.0, now - 3 * day),
            "app.desinstalada/.Main#0" to LaunchStat(50.0, now),
        )
        val home = setOf(k.getValue("Eco"))
        fun row(slots: Int) = quickRow(apps, stats, home, slots, now).map { it.label }
        // Mitad (redondeando hacia arriba) para las más usadas; el resto, las últimas que no estén ya.
        assertEquals(listOf("Beta", "Delta", "Celta", "Foxtrot"), row(4))
        assertEquals(listOf("Beta", "Delta", "Celta"), row(3))
        // Las de Inicio solo entran si sobran huecos; ninguna sale dos veces.
        assertEquals(listOf("Beta", "Delta", "Alfa", "Celta", "Foxtrot", "Eco"), row(7))
        assertEquals(emptyList<String>(), quickRow(apps, emptyMap(), home, 7, now).map { it.label })
        // Los puntos pierden la mitad cada semana: 4 · 0,5 + 1.
        assertEquals(3.0, LaunchStat(4.0, now).openedAt(now + LaunchStat.WEEK_MS).points, 1e-9)
        // Lo guardado se lee igual.
        assertEquals(stats, decodeLaunches(encodeLaunches(stats).split('\n')))
    }

    @Test
    fun cajon_filaRapida_soloCambiaAlVolverAlLanzador() {
        val prefs = dev.lanzador.tablet.data.LauncherPrefs.get(org.robolectric.RuntimeEnvironment.getApplication())
        val key = "demo.nueva${System.nanoTime()}/.Main#0"
        prefs.refreshLaunches()
        val before = prefs.launches.value
        prefs.recordLaunch(key, 1_800_000_000_000L)
        assertEquals(before, prefs.launches.value)
        prefs.refreshLaunches()
        assertEquals(1.0, prefs.launches.value.getValue(key).points, 1e-9)
        repeat(90) { prefs.recordLaunch("demo.relleno$it/.Main#0", 1_800_000_000_000L + it) }
        prefs.refreshLaunches()
        assert(prefs.launches.value.size <= LaunchStat.MAX_APPS) { "${prefs.launches.value.size} apps guardadas" }
    }

    @Test
    fun cajon_filaRapida_noSaleAlBuscarNiSinAperturas() {
        val apps = listOf(app(1, "Alfa"), app(2, "Beta"), app(3, "Gamma"))
        var current by mutableStateOf(
            state(LauncherStyle.PLIEGUE).copy(apps = apps, launches = mapOf(apps[1].key to LaunchStat(3.0, System.currentTimeMillis()))),
        )
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5)) {
                LauncherScreen(current, Recorder(), initialOverlay = Overlay.DRAWER, backdropOverride = Backdrop.None)
            }
        }
        // Beta sale en la fila y en la lista, con la raya en medio.
        assertEquals(2, compose.onAllNodesWithText("Beta").fetchSemanticsNodes().size)
        compose.onNodeWithTag("raya").assertExists()
        compose.onNode(hasSetTextAction()).performTextInput("bet")
        compose.waitForIdle()
        assertEquals(1, compose.onAllNodesWithText("Beta").fetchSemanticsNodes().size)
        compose.onNodeWithTag("raya").assertDoesNotExist()
        compose.onNode(hasSetTextAction()).performTextClearance()
        compose.waitForIdle()
        assertEquals(2, compose.onAllNodesWithText("Beta").fetchSemanticsNodes().size)
        compose.onNodeWithTag("raya").assertExists()
        // Sin nada contado no hay fila ni raya.
        current = current.copy(launches = emptyMap())
        compose.waitForIdle()
        assertEquals(1, compose.onAllNodesWithText("Beta").fetchSemanticsNodes().size)
        compose.onNodeWithTag("raya").assertDoesNotExist()
    }

    /** Ningún estilo debe abrir nada solo por dibujarse (el fallo de Enfoque abría el calendario). */
    @Test
    fun dibujarLosEstilos_noAbreNadaSinTocar() {
        val rec = Recorder()
        var current by mutableStateOf(state(LauncherStyle.CRISTAL))
        compose.setContent {
            CompositionLocalProvider(LocalFixedTime provides LocalDateTime.of(2026, 11, 21, 10, 5)) {
                LauncherScreen(current, rec, backdropOverride = Backdrop.None)
            }
        }
        val calendars = listOf(CalendarUi.Ready(listOf(event), null), CalendarUi.NoPermission, CalendarUi.Ready(emptyList(), null))
        for (style in LauncherStyle.entries) for (cal in calendars) for (access in listOf(false, true)) for (supported in listOf(true, false)) {
            current = state(style).copy(calendar = cal, notificationAccess = access, mediaSupported = supported, nextAlarmMillis = now + 3_600_000L)
            compose.waitForIdle()
            current = current.copy(battery = BatteryState(50, true))
            compose.waitForIdle()
        }
        assertEquals("Acciones lanzadas sin tocar nada", emptyList<String>(), rec.calls)
    }

    @Test
    fun lasAppsQueAbreElLauncher_vanEnSuPropiaTarea() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        val vm = ViewModelProvider(activity)[LauncherViewModel::class.java]
        val actions = DeviceActions(activity, vm)
        val shadow = shadowOf(activity)

        val acciones = listOf<Pair<String, () -> Unit>>(
            "calendario (evento)" to { actions.openCalendar(event) },
            "calendario (hoy)" to { actions.openCalendar(null) },
            "reloj" to { actions.openClock() },
            "Wi-Fi" to { actions.quick(QuickAction.WIFI) },
            "ajustes" to { actions.quick(QuickAction.SETTINGS) },
            "búsqueda web" to { actions.webSearch("tiempo") },
            "música" to { actions.openMusicApp() },
        )
        for ((nombre, accion) in acciones) {
            accion()
            val started: Intent? = shadow.nextStartedActivity
            assertNotNull("No se abrió nada para $nombre", started)
            assertTrue("$nombre debe abrirse con FLAG_ACTIVITY_NEW_TASK", started!!.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
        }
    }
}

package dev.lanzador.tablet.ui.styles

import androidx.compose.ui.semantics.stateDescription
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.animation.core.animateFloatAsState
import dev.lanzador.tablet.ui.common.noAbbrevDots
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.lanzador.tablet.data.LocalWidgetHub
import dev.lanzador.tablet.data.MemoryWidgets
import dev.lanzador.tablet.data.PlacedWidget
import dev.lanzador.tablet.data.WEATHER_WIDGET
import dev.lanzador.tablet.data.WidgetHub
import dev.lanzador.tablet.data.WidgetSource
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.material.icons.rounded.MyLocation
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import dev.lanzador.tablet.data.DayForecast
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import dev.lanzador.tablet.R
import dev.lanzador.tablet.data.CalendarEvent
import dev.lanzador.tablet.data.MediaInfo
import dev.lanzador.tablet.data.WeatherPlace
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import dev.lanzador.tablet.ui.SystemPage
import dev.lanzador.tablet.ui.common.formatAlarm
import dev.lanzador.tablet.ui.common.formatTimeOf
import dev.lanzador.tablet.ui.theme.LocalPliegueAccent
import dev.lanzador.tablet.ui.theme.PliegueColors
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import dev.lanzador.tablet.data.AppEntry
import dev.lanzador.tablet.data.WeatherNow
import dev.lanzador.tablet.ui.filterApps
import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TabletAndroid
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.lanzador.tablet.data.AppListKind
import dev.lanzador.tablet.data.CalendarUi
import dev.lanzador.tablet.data.WeatherUi
import dev.lanzador.tablet.data.weatherDescription
import dev.lanzador.tablet.ui.HomeNav
import dev.lanzador.tablet.ui.HomeState
import dev.lanzador.tablet.ui.LauncherActions
import dev.lanzador.tablet.ui.Permission
import dev.lanzador.tablet.ui.QuickAction
import dev.lanzador.tablet.ui.common.AppGlyph
import dev.lanzador.tablet.ui.common.AppTarget
import dev.lanzador.tablet.ui.common.DesignCanvas
import dev.lanzador.tablet.ui.common.TileMenuContext
import dev.lanzador.tablet.ui.common.eventTime
import dev.lanzador.tablet.ui.common.formatClock
import dev.lanzador.tablet.ui.common.formatDuration
import dev.lanzador.tablet.ui.common.greeting
import dev.lanzador.tablet.ui.common.is24Hour
import dev.lanzador.tablet.ui.common.mediaPosition
import dev.lanzador.tablet.ui.common.rememberNow
import dev.lanzador.tablet.ui.common.rememberTicker
import dev.lanzador.tablet.ui.common.weatherIcon
import dev.lanzador.tablet.ui.common.widgetClick
import dev.lanzador.tablet.ui.theme.Montserrat
import dev.lanzador.tablet.ui.theme.Audiowide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import dev.lanzador.tablet.data.CALENDAR_MONTHS_AHEAD
import dev.lanzador.tablet.data.CALENDAR_MONTHS_BACK
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ChevronLeft
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale
import java.time.DayOfWeek
import dev.lanzador.tablet.data.I18n
import dev.lanzador.tablet.data.tr

/** Color de fondo elegido (naranja salvo que se cambie en el panel de la rueda). */
private val Orange: Color @Composable @ReadOnlyComposable get() = LocalPliegueAccent.current
private val Ink = Color(0xFF1A1208)
private val Black = Color(0xFF0E0E0E)
private val Line = Color(0x401A1208)
private val Gray = Color(0xFFBDBDBD)
private val Card = Color(0xFFFFF6EC)

private fun m(size: TextUnit, weight: Int = 600, color: Color = Ink, spacing: TextUnit = TextUnit.Unspecified) =
    TextStyle(fontFamily = Montserrat, fontSize = size, fontWeight = FontWeight(weight), color = color, letterSpacing = spacing, lineHeight = size * 1.12f)

enum class PliegueTab(private val es: String, val icon: ImageVector) {
    INICIO("Inicio", Icons.Rounded.Home),
    CALENDARIO("Calendario", Icons.Rounded.Event),
    MUSICA("Música", Icons.Rounded.LibraryMusic),
    TIEMPO("Tiempo", Icons.Rounded.Cloud),
    WIDGETS("Widgets", Icons.Rounded.Widgets),
    ;

    val label: String get() = tr(es)
}

/** Pestaña con la que arranca el estilo (las capturas de prueba eligen otra). */
val LocalPliegueTab = staticCompositionLocalOf { PliegueTab.INICIO }

/** Cuadro cuyo selector de app sale abierto al empezar (solo lo usan las capturas de prueba). */
val LocalPickingSlot = staticCompositionLocalOf<Int?> { null }

/** Abre el selector de app para el cuadro indicado. */
private val LocalPickSlot = staticCompositionLocalOf<(Int?) -> Unit> { {} }

/** Panel «Ajustes del tema» abierto al empezar (solo lo usan las capturas de prueba). */
val LocalThemePanelOpen = staticCompositionLocalOf { false }

/** Día marcado al abrir la pestaña Calendario (solo lo usan las capturas de prueba). */
val LocalCalendarDay = staticCompositionLocalOf<LocalDate?> { null }

/** Abre el selector de la app de música (pestaña Música). */
private val LocalPickMusic = staticCompositionLocalOf<() -> Unit> { {} }

/** Abre el panel «Ajustes del tema» (la rueda de Inicio). */
private val LocalOpenTheme = staticCompositionLocalOf<() -> Unit> { {} }

/** Los widgets de la página de widgets (los de verdad los da MainActivity). */
private val LocalHub = staticCompositionLocalOf<WidgetHub> { MemoryWidgets() }

/** Cambia de pestaña desde dentro de una (el widget del tiempo lleva a Tiempo). */
private val LocalOpenTab = staticCompositionLocalOf<(PliegueTab) -> Unit> { {} }

/** Qué ciudad toca enseñar: con segunda ciudad se turnan cada 6 s, empezando por la primera. */
@Stable
class PlaceTurn(val second: Boolean, val alpha: () -> Float)

private val LocalPlaceTurn = compositionLocalOf { PlaceTurn(false) { 1f } }

@Composable
private fun rememberPlaceTurn(key: Any, hasTwo: Boolean): PlaceTurn {
    var other by remember(key, hasTwo) { mutableStateOf(false) }
    val alpha = remember(key, hasTwo) { Animatable(1f) }
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(key, hasTwo, owner) {
        if (!hasTwo) return@LaunchedEffect
        owner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            other = false
            alpha.snapTo(1f)
            while (true) {
                delay(PLACE_TURN_MS)
                alpha.animateTo(0f, tween(260))
                other = !other
                alpha.animateTo(1f, tween(380))
            }
        }
    }
    return PlaceTurn(other && hasTwo) { alpha.value }
}

/** Cada cuánto se turnan las dos ciudades del tiempo. */
const val PLACE_TURN_MS = 6_000L

/** La ciudad que toca, su tiempo y si es la segunda. */
private data class Shown(val place: WeatherPlace?, val weather: WeatherUi, val second: Boolean)

private fun shown(state: HomeState, turn: PlaceTurn): Shown {
    val second = state.settings.secondPlace
    return if (turn.second && second != null) Shown(second, state.weather2, true) else Shown(state.place, state.weather, false)
}

private val locale: Locale get() = I18n.locale

/** Descripción del tiempo en minúscula, salvo en alemán, que escribe los sustantivos con mayúscula. */
private fun weatherText(code: Int): String = weatherDescription(code).let { if (I18n.lang == "de") it else it.lowercase(locale) }

/**
 * Pliegue: el estilo de la pantalla de inicio del móvil Xiaomi del usuario,
 * pasado a la tablet. Cabecera negra con la esquina doblada sobre fondo naranja,
 * información de la tablet, diez cuadros negros y barra de cuatro pestañas.
 */
@Composable
fun PliegueHome(state: HomeState, actions: LauncherActions, nav: HomeNav, landscape: Boolean) {
    val start = LocalPliegueTab.current
    var tab by rememberSaveable { mutableStateOf(start) }
    val startPicking = LocalPickingSlot.current
    var picking by rememberSaveable { mutableStateOf(startPicking) }
    val startTheme = LocalThemePanelOpen.current
    var theme by rememberSaveable { mutableStateOf(startTheme) }
    var pickingMusic by rememberSaveable { mutableStateOf(false) }
    val provided = LocalWidgetHub.current
    val hub = provided ?: remember { MemoryWidgets() }
    LaunchedEffect(state.homePresses) {
        if (state.homePresses > 0) { tab = PliegueTab.INICIO; picking = null; theme = false; pickingMusic = false; hub.selected = null; hub.choosing = false }
    }
    LaunchedEffect(tab) { if (tab != PliegueTab.WIDGETS) hub.selected = null }
    // Atrás: primero suelta el widget elegido; después vuelve a Inicio. Las capas abiertas lo atienden antes.
    BackHandler(enabled = tab != PliegueTab.INICIO) { tab = PliegueTab.INICIO }
    BackHandler(enabled = hub.selected != null) { hub.selected = null }
    val chooseMusic = { app: AppEntry ->
        pickingMusic = false
        actions.updateSettings { it.copy(musicApp = app.key) }
        actions.launch(app)
    }
    val swipe = Modifier.tabSwipe(state.settings.pliegueGestures && picking == null && !theme && !pickingMusic && !hub.choosing) { step ->
        tab = PliegueTab.entries[(tab.ordinal + step).coerceIn(0, PliegueTab.entries.size - 1)]
    }
    val turn = rememberPlaceTurn(tab, state.settings.secondPlace != null && (tab == PliegueTab.TIEMPO || tab == PliegueTab.WIDGETS))
    CompositionLocalProvider(
        LocalContentColor provides Ink, LocalPickSlot provides { picking = it }, LocalOpenTheme provides { theme = true },
        LocalPickMusic provides { pickingMusic = true }, LocalPlaceTurn provides turn,
        LocalHub provides hub, LocalOpenTab provides { tab = it },
    ) {
        if (landscape) {
            DesignCanvas(1280.dp, 744.dp) {
                Column(Modifier.fillMaxSize().then(swipe)) {
                    Header(state, actions, nav, tab, landscape = true, Modifier.fillMaxWidth().height(290.dp))
                    Box(Modifier.weight(1f).fillMaxWidth().padding(start = 52.dp, end = 52.dp, top = 22.dp, bottom = 12.dp)) {
                        TabContent(state, actions, nav, tab, landscape = true)
                    }
                    NavBar(tab, { tab = it }, Modifier.align(Alignment.CenterHorizontally).padding(bottom = 14.dp).width(820.dp).height(92.dp))
                }
                ThemePanel(theme, state, actions, nav, landscape = true) { theme = false }
                picking?.let { slot -> TilePicker(state, slot, landscape = true, onPick = { actions.replaceFavorite(slot, it); picking = null }, onClose = { picking = null }) }
                if (pickingMusic) MusicPicker(state, landscape = true, onPick = chooseMusic, onClose = { pickingMusic = false })
                if (hub.choosing) WidgetPicker(state, hub, landscape = true)
            }
        } else {
            DesignCanvas(800.dp, 1224.dp) {
                Column(Modifier.fillMaxSize().then(swipe)) {
                    val headerHeight by animateDpAsState(if (tab == PliegueTab.INICIO) 490.dp else 400.dp, label = "cabecera")
                    Header(state, actions, nav, tab, landscape = false, Modifier.fillMaxWidth().height(headerHeight))
                    Box(Modifier.weight(1f).fillMaxWidth().padding(start = 40.dp, end = 40.dp, top = 24.dp, bottom = 12.dp)) {
                        TabContent(state, actions, nav, tab, landscape = false)
                    }
                    NavBar(tab, { tab = it }, Modifier.padding(start = 28.dp, end = 28.dp, bottom = 18.dp).fillMaxWidth().height(100.dp))
                }
                ThemePanel(theme, state, actions, nav, landscape = false) { theme = false }
                picking?.let { slot -> TilePicker(state, slot, landscape = false, onPick = { actions.replaceFavorite(slot, it); picking = null }, onClose = { picking = null }) }
                if (pickingMusic) MusicPicker(state, landscape = false, onPick = chooseMusic, onClose = { pickingMusic = false })
                if (hub.choosing) WidgetPicker(state, hub, landscape = false)
            }
        }
    }
}

// ---------- Cabecera ----------

@Composable
private fun Header(state: HomeState, actions: LauncherActions, nav: HomeNav, tab: PliegueTab, landscape: Boolean, modifier: Modifier) {
    val now = rememberNow()
    val is24 = is24Hour()
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val curl = if (landscape) 340.dp else 260.dp
    Box(modifier) {
        CurlBackground(Modifier.fillMaxSize(), extendTop = top, curlWidth = curl)
        val (l1, l2) = when (tab) {
            PliegueTab.INICIO -> tr("HOLA") to greeting(now.hour).uppercase(locale)
            PliegueTab.CALENDARIO -> tr("CALENDARIO") to tr("Y EVENTOS")
            PliegueTab.MUSICA -> tr("SONANDO") to tr("AHORA")
            PliegueTab.TIEMPO -> tr("PREVISIÓN") to tr("DEL TIEMPO")
            PliegueTab.WIDGETS -> tr("TUS") to tr("WIDGETS")
        }
        val left = @Composable { m: Modifier ->
            Column(m) {
                Title(l1, l2, if (landscape) 40.sp else 46.sp)
                Spacer(Modifier.height(if (landscape) 16.dp else 22.dp))
                when (tab) {
                    PliegueTab.INICIO -> Profile(state, nav, if (landscape) 112.dp else 120.dp)
                    PliegueTab.CALENDARIO -> CalendarSummary(state, actions, now, is24)
                    PliegueTab.MUSICA -> MusicSummary(state, actions)
                    PliegueTab.TIEMPO -> WeatherSummary(state, actions, nav)
                    PliegueTab.WIDGETS -> WidgetsSummary(LocalHub.current, landscape)
                }
            }
        }
        val alarm = state.nextAlarmMillis
        val alarmChip = @Composable {
            if (alarm != null) {
                Row(
                    Modifier.clip(RoundedCornerShape(18.dp)).widgetClick(onClickLabel = tr("Ver alarmas"), onClick = actions::openClock).padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Alarm, null, Modifier.size(24.dp), tint = Orange)
                    Spacer(Modifier.width(8.dp))
                    Text(formatAlarm(alarm, is24).uppercase(locale), style = m(20.sp, 600, Color.White), maxLines = 1)
                }
            }
        }
        val dateRow = @Composable { withAlarm: Boolean ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Event, null, Modifier.size(30.dp), tint = Color.White)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.width(2.dp).height(32.dp).background(Color.White))
                Spacer(Modifier.width(12.dp))
                Text(now.format(DateTimeFormatter.ofPattern(tr("EEEE, d MMMM yyyy"), locale)).uppercase(locale), style = m(21.sp, 400, Color.White), maxLines = 1)
                if (withAlarm && alarm != null) {
                    Spacer(Modifier.width(22.dp))
                    alarmChip()
                }
            }
        }
        val clock = @Composable { size: TextUnit ->
            // En Audiowide el cero lleva una raya; la O redonda es la del reloj del móvil.
            Text(
                formatClock(now, is24).replace('0', 'O'),
                style = TextStyle(fontFamily = Audiowide, fontSize = size, lineHeight = size * 1.0f, letterSpacing = 1.sp, color = Color.White),
                modifier = Modifier.widgetClick(onClickLabel = tr("Abrir el reloj"), onClick = actions::openClock),
            )
        }
        if (landscape) {
            Row(Modifier.fillMaxSize().padding(start = 56.dp, top = 24.dp, end = curl * 0.7f, bottom = 28.dp)) {
                left(Modifier.weight(1f).fillMaxHeight())
                Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.Bottom) {
                    // En horizontal la alarma va encima de la fecha para no quitarle sitio al nombre.
                    alarmChip()
                    if (alarm != null) Spacer(Modifier.height(6.dp))
                    dateRow(false)
                    clock(112.sp)
                }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(start = 48.dp, top = 34.dp, end = 60.dp, bottom = 26.dp)) {
                left(Modifier)
                // En vertical, el reloj solo va en Inicio; las otras pestañas usan la cabecera para lo suyo.
                if (tab == PliegueTab.INICIO) {
                    Spacer(Modifier.weight(1f))
                    dateRow(true)
                    clock(112.sp)
                }
            }
        }
    }
}

/** Página negra con la esquina inferior derecha doblada hacia fuera. */
@Composable
private fun CurlBackground(modifier: Modifier, extendTop: Dp, curlWidth: Dp) {
    val accent = Orange
    val flapColors = remember(accent) {
        arrayOf(0f to lerp(accent, Color.Black, 0.26f), 0.35f to lerp(accent, Color.Black, 0.05f), 0.75f to lerp(accent, Color.White, 0.25f), 1f to lerp(accent, Color.White, 0.42f))
    }
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val top = -extendTop.toPx() - 2f
        val cw = curlWidth.toPx().coerceAtMost(w * 0.6f)
        val a = Offset(w, h * 0.30f)
        val b = Offset(w - cw, h)
        val fold = Offset(w - cw * 0.30f, h * 0.84f)
        val page = Path().apply {
            moveTo(0f, top); lineTo(w, top); lineTo(a.x, a.y)
            quadraticBezierTo(fold.x, fold.y, b.x, b.y)
            lineTo(0f, h); close()
        }
        drawPath(page, Black)
        drawPath(page, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.06f), Color.Transparent), startY = top, endY = h))
        val flap = Path().apply {
            moveTo(a.x, a.y)
            quadraticBezierTo(fold.x, fold.y, b.x, b.y)
            cubicTo(b.x + cw * 0.52f, h * 1.03f, w - cw * 0.03f, a.y + (h - a.y) * 0.58f, a.x, a.y)
            close()
        }
        // Sombra suave del doblez sobre el naranja.
        drawIntoCanvas { canvas ->
            val paint = Paint().asFrameworkPaint().apply {
                isAntiAlias = true
                color = 0x73000000
                maskFilter = BlurMaskFilter(16.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.nativeCanvas.save()
            canvas.nativeCanvas.translate(-8.dp.toPx(), 10.dp.toPx())
            canvas.nativeCanvas.drawPath(flap.asAndroidPath(), paint)
            canvas.nativeCanvas.restore()
        }
        val mid = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)
        drawPath(
            flap,
            Brush.linearGradient(
                *flapColors,
                start = mid, end = Offset(w - cw * 0.12f, h * 0.98f),
            ),
        )
    }
}

@Composable
private fun Title(line1: String, line2: String, size: TextUnit) {
    Row(Modifier.height(IntrinsicSize.Min)) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(Orange))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(line1, style = m(size, 300, Color.White).copy(lineHeight = size * 1.02f))
            Text(line2, style = m(size, 800, Orange).copy(lineHeight = size * 1.02f))
        }
    }
}

@Composable
private fun Avatar(path: String?, size: Dp) {
    val bitmap by produceState<ImageBitmap?>(null, path) {
        value = if (path == null) null else withContext(Dispatchers.IO) { runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull() }
    }
    Box(
        Modifier.size(size).clip(CircleShape).background(Color(0xFF2A2A2A)).border(5.dp, Orange, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        val img = bitmap
        if (img != null) Image(img, null, Modifier.fillMaxSize().padding(5.dp).clip(CircleShape), contentScale = ContentScale.Crop)
        else Icon(Icons.Rounded.Person, null, Modifier.size(size * 0.56f), tint = Color(0xFF9E9E9E))
    }
}

@Composable
private fun Profile(state: HomeState, nav: HomeNav, avatar: Dp) {
    val s = state.settings
    val place = state.place
    Row(
        Modifier.clip(RoundedCornerShape(avatar)).widgetClick(onClickLabel = tr("Editar tu perfil"), onClick = nav.openSettings).padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(s.userPhoto, avatar)
        Spacer(Modifier.width(22.dp))
        Column {
            Text(s.userName.ifBlank { tr("Tu nombre") }, style = m(38.sp, 800, Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(place?.name ?: tr("Elige tu ciudad"), style = m(20.sp, 700, Color.White), maxLines = 1)
                (state.weather as? WeatherUi.Ready)?.data?.let { MiniWeather(it, Color.White, 20.sp) }
            }
            val second = s.secondPlace
            if (second != null) {
                SecondPlaceLine(second, state.weather2)
            } else {
                val country = place?.detail?.substringAfterLast(", ")?.takeIf { it.isNotBlank() }
                if (country != null) Text(country, style = m(17.sp, 500, Gray), maxLines = 1)
            }
        }
    }
}

private val zone: ZoneId get() = ZoneId.systemDefault()

private fun countryOf(place: WeatherPlace): String? = place.detail.substringAfterLast(", ").takeIf { it.isNotBlank() }

/** Hora actual en la zona del lugar (la que da Open-Meteo); nula hasta tener el dato. */
@Composable
private fun timeIn(weather: WeatherUi): LocalDateTime? {
    val tz = (weather as? WeatherUi.Ready)?.data?.timezone ?: return null
    val other = runCatching { ZoneId.of(tz) }.getOrNull() ?: return null
    return rememberNow().atZone(zone).withZoneSameInstant(other).toLocalDateTime()
}

@Composable
private fun MiniWeather(w: WeatherNow, color: Color, size: TextUnit) {
    Spacer(Modifier.width(10.dp))
    Icon(weatherIcon(w.code, w.isDay), null, Modifier.size(size.value.dp * 1.1f), tint = color)
    Spacer(Modifier.width(4.dp))
    Text("${w.temperature}°", style = m(size, 700, color))
}

/** «Paiján, Perú · 14:21 · ☀ 26°», debajo de la ciudad principal. */
@Composable
private fun SecondPlaceLine(place: WeatherPlace, weather: WeatherUi) {
    val is24 = is24Hour()
    val time = timeIn(weather)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Public, null, Modifier.size(18.dp), tint = Orange)
        Spacer(Modifier.width(6.dp))
        Text(listOfNotNull(place.name, countryOf(place)).joinToString(", "), style = m(17.sp, 600, Gray), maxLines = 1)
        if (time != null) Text(" · " + formatClock(time, is24), style = m(17.sp, 700, Color.White))
        (weather as? WeatherUi.Ready)?.data?.let { MiniWeather(it, Gray, 17.sp) }
    }
}

private fun dayOf(e: CalendarEvent): LocalDate = Instant.ofEpochMilli(e.begin).atZone(zone).toLocalDate()

private fun dayLabel(e: CalendarEvent, today: LocalDate): String = when (dayOf(e)) {
    today -> tr("Hoy")
    today.plusDays(1) -> tr("Mañana")
    else -> dayOf(e).format(DateTimeFormatter.ofPattern("EEEE d", locale)).replaceFirstChar { it.titlecase(locale) }
}

@Composable
private fun CalendarSummary(state: HomeState, actions: LauncherActions, now: LocalDateTime, is24: Boolean) {
    val today = now.toLocalDate()
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.EventAvailable, null, Modifier.size(46.dp), tint = Color.White)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(tr("Hoy es"), style = m(20.sp, 800, Color.White))
                Text(now.format(DateTimeFormatter.ofPattern(tr("EEEE, d MMM yyyy"), locale)).noAbbrevDots().replaceFirstChar { it.titlecase(locale) }, style = m(19.sp, 500, Color.White))
            }
        }
        Spacer(Modifier.height(8.dp))
        val first = state.todayEvents.firstOrNull() ?: state.tomorrowEvent
        when {
            state.calendar is CalendarUi.NoPermission -> Text(tr("Permite el calendario para ver aquí tu primer evento."), style = m(17.sp, 600, Gray))
            first == null -> Text(tr("Nada en el calendario hoy ni mañana."), style = m(17.sp, 600, Gray))
            else -> Column(Modifier.widgetClick(onClickLabel = tr("Abrir el evento")) { actions.openCalendar(first) }) {
                Text(tr("Primer evento"), style = m(15.sp, 500, Color.White))
                Text(first.title, style = m(25.sp, 800, Orange), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Alarm, null, Modifier.size(18.dp), tint = Orange)
                    Spacer(Modifier.width(6.dp))
                    Text(eventTime(first, is24), style = m(15.sp, 600, Color.White))
                    Spacer(Modifier.width(22.dp))
                    Icon(Icons.Rounded.DoneAll, null, Modifier.size(18.dp), tint = Orange)
                    Spacer(Modifier.width(6.dp))
                    Text(dayLabel(first, today), style = m(15.sp, 600, Color.White))
                }
            }
        }
    }
}

@Composable
private fun MusicSummary(state: HomeState, actions: LauncherActions) {
    val media = state.media
    val app = media?.let { md -> state.apps.firstOrNull { it.packageName == md.packageName }?.label }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Headphones, null, Modifier.size(32.dp), tint = Orange)
            Text(" : " + (media?.title ?: tr("Nada sonando")), style = m(28.sp, 800, Orange), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(8.dp))
        when {
            media != null -> {
                Text(tr("Artista") + " : " + media.artist.ifBlank { "—" }, style = m(18.sp, 500, Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (media.album.isNotBlank()) Text(tr("Álbum") + " : " + media.album, style = m(18.sp, 500, Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis)
                else if (app != null) Text(tr("App") + " : $app", style = m(18.sp, 500, Color.White), maxLines = 1)
                if (media.next.isNotBlank()) Text(tr("A continuación") + " : " + media.next, style = m(17.sp, 400, Gray), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            state.mediaSupported && !state.notificationAccess -> Text(tr("Activa el acceso a notificaciones para ver qué suena."), style = m(17.sp, 500, Gray))
            state.mediaSupported -> Text(tr("Pon música en cualquier app y saldrá aquí."), style = m(17.sp, 500, Gray))
            else -> {
                val music = state.musicApp
                val pickMusic = LocalPickMusic.current
                Text(
                    tr("Toca el disco para abrir %s.", music?.label ?: tr("tu app de música")), style = m(17.sp, 500, Gray),
                    modifier = Modifier.widgetClick { if (music != null) actions.launch(music) else pickMusic() },
                )
            }
        }
    }
}

@Composable
private fun WeatherSummary(state: HomeState, actions: LauncherActions, nav: HomeNav) {
    val turn = LocalPlaceTurn.current
    val (place, w, isSecond) = shown(state, turn)
    val is24 = is24Hour()
    val localTime = if (isSecond) timeIn(w) else null
    Box(Modifier.graphicsLayer { alpha = turn.alpha() }) {
        when (w) {
            is WeatherUi.Ready -> Column(Modifier.widgetClick(onClickLabel = tr("Actualizar el tiempo"), onClick = actions::refreshWeather)) {
                val d = w.data
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(weatherIcon(d.code, d.isDay), null, Modifier.size(64.dp), tint = Color.White)
                    Spacer(Modifier.width(16.dp))
                    Text("${d.temperature}°", style = m(60.sp, 300, Color.White))
                    Spacer(Modifier.width(20.dp))
                    Column {
                        Text("${d.max}° / ${d.min}°" + (d.feelsLike?.let { " · " + tr("Sensación") + " ${it}°" } ?: ""), style = m(18.sp, 600, Color.White))
                        Text(weatherText(d.code), style = m(17.sp, 500, Gray), maxLines = 1)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (state.autoPlace && !isSecond) Icon(Icons.Rounded.MyLocation, tr("Ubicación de la tablet"), Modifier.size(16.dp).padding(end = 2.dp), tint = Orange)
                            Text(place?.name ?: d.place, style = m(17.sp, 700, Orange), maxLines = 1)
                            if (localTime != null) Text(" · " + formatClock(localTime, is24), style = m(17.sp, 700, Color.White), maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(30.dp)) {
                    d.humidity?.let { Stat(Icons.Rounded.Opacity, "$it %", tr("Humedad")) }
                    d.windKmh?.let { Stat(Icons.Rounded.Waves, "$it km/h", tr("Viento")) }
                    d.feelsLike?.let { Stat(Icons.Rounded.DeviceThermostat, "$it°", tr("Sensación")) }
                }
            }
            WeatherUi.NotSet -> Text(tr("Toca para elegir tu ciudad"), style = m(22.sp, 600, Color.White), modifier = Modifier.widgetClick(onClick = nav.openSettings))
            is WeatherUi.Loading -> Text(if (w.place.isBlank()) tr("Buscando dónde estás…") else tr("Cargando el tiempo de %s…", w.place), style = m(22.sp, 600, Color.White))
            is WeatherUi.Error -> Text(
                if (w.noLocation) tr("No encuentro tu ubicación · toca para reintentar") else tr("Sin datos de %s · toca para reintentar", w.place),
                style = m(20.sp, 600, Color.White), modifier = Modifier.widgetClick(onClick = actions::refreshWeather),
            )
        }
    }
}

@Composable
private fun Stat(icon: ImageVector, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(22.dp), tint = Color.White)
            Spacer(Modifier.width(6.dp))
            Text(value, style = m(19.sp, 700, Color.White))
        }
        Text(label, style = m(13.sp, 500, Gray))
    }
}

// ---------- Barra de pestañas ----------

@Composable
private fun NavBar(tab: PliegueTab, onTab: (PliegueTab) -> Unit, modifier: Modifier) {
    Row(modifier.clip(RoundedCornerShape(34.dp)).background(Black).padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PliegueTab.entries.forEach { t ->
            val selected = t == tab
            Column(
                Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(26.dp)).background(if (selected) Orange else Color.Transparent)
                    .widgetClick(onClickLabel = t.label) { onTab(t) },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
            ) {
                Icon(t.icon, null, Modifier.size(30.dp), tint = if (selected) Ink else Color.White)
                Spacer(Modifier.height(4.dp))
                Text(t.label.uppercase(locale), style = m(14.sp, 700, if (selected) Ink else Color.White))
            }
        }
    }
}

// ---------- Contenido de cada pestaña ----------

@Composable
private fun TabContent(state: HomeState, actions: LauncherActions, nav: HomeNav, tab: PliegueTab, landscape: Boolean) {
    when (tab) {
        PliegueTab.INICIO -> Inicio(state, actions, nav, landscape)
        PliegueTab.CALENDARIO -> Calendario(state, actions, landscape)
        PliegueTab.MUSICA -> Musica(state, actions, landscape)
        PliegueTab.TIEMPO -> Tiempo(state, actions, nav, landscape)
        PliegueTab.WIDGETS -> WidgetsPage(state, LocalHub.current, landscape)
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) {
    Column(modifier) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(text.uppercase(locale), style = m(18.sp, 700), modifier = Modifier.weight(1f))
            trailing?.invoke()
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth(0.62f).height(1.5.dp).background(Line))
    }
}

@Composable
private fun Gear(nav: HomeNav) {
    val open = LocalOpenTheme.current
    Box(Modifier.size(52.dp).clip(CircleShape).widgetClick(onClickLabel = tr("Ajustes del tema"), onClick = open), contentAlignment = Alignment.Center) {
        Icon(Icons.Rounded.Settings, tr("Ajustes del tema"), Modifier.size(34.dp), tint = Ink)
    }
}

/** Deslizar a la izquierda o a la derecha cambia de pestaña (paso +1 o −1). */
@Composable
private fun Modifier.tabSwipe(enabled: Boolean, onSwipe: (Int) -> Unit): Modifier {
    val callback by rememberUpdatedState(onSwipe)
    val threshold = with(LocalDensity.current) { 70.dp.toPx() }
    return pointerInput(enabled) {
        if (!enabled) return@pointerInput
        var total = 0f
        detectHorizontalDragGestures(
            onDragStart = { total = 0f },
            onDragCancel = { total = 0f },
            onDragEnd = {
                when {
                    total < -threshold -> callback(1)
                    total > threshold -> callback(-1)
                }
            },
        ) { change, amount ->
            total += amount
            change.consume()
        }
    }
}

/** El panel de la rueda, como en el móvil: colores, barra de Android y gestos. */
@Composable
private fun ThemePanel(open: Boolean, state: HomeState, actions: LauncherActions, nav: HomeNav, landscape: Boolean, onClose: () -> Unit) {
    BackHandler(enabled = open, onBack = onClose)
    val noRipple = remember { MutableInteractionSource() }
    AnimatedVisibility(open, enter = fadeIn(), exit = fadeOut()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.28f)).clickable(noRipple, null, onClick = onClose))
    }
    AnimatedVisibility(open, enter = slideInHorizontally { -it }, exit = slideOutHorizontally { -it }) {
        val s = state.settings
        val accent = Orange
        val circle = if (landscape) 58.dp else 78.dp
        val panelMod = if (landscape) Modifier.width(470.dp).fillMaxHeight() else Modifier.width(500.dp)
        val close = @Composable { mod: Modifier ->
            Box(mod.size(64.dp).clip(CircleShape).widgetClick(onClickLabel = tr("Cerrar"), onClick = onClose), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Close, tr("Cerrar"), Modifier.size(40.dp), tint = Ink)
            }
        }
        Row {
          Box {
            Column(
                panelMod.background(PanelBg).clickable(noRipple, null) {}
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 26.dp, end = 30.dp, top = if (landscape) 22.dp else 48.dp, bottom = 26.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("AJUSTES DEL TEMA"), style = m(if (landscape) 30.sp else 36.sp, 800, Color.Black), maxLines = 1, modifier = Modifier.verticalText())
                    Spacer(Modifier.weight(1f))
                    Column(verticalArrangement = Arrangement.spacedBy(if (landscape) 14.dp else 22.dp)) {
                        PliegueColors.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(if (landscape) 26.dp else 34.dp)) {
                                row.forEach { (name, color) ->
                                    val chosen = color.toArgb() == accent.toArgb()
                                    Box(
                                        Modifier.size(circle).clip(CircleShape)
                                            .then(if (chosen) Modifier.background(color) else Modifier.border(4.dp, color, CircleShape))
                                            .widgetClick(onClickLabel = tr("Fondo %s", tr(name))) { actions.updateSettings { it.copy(pliegueColor = color.toArgb()) } }
                                            .semantics { contentDescription = tr(name); selected = chosen },
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(if (landscape) 18.dp else 34.dp))
                ThemeSwitch(
                    if (s.fullScreen) tr("Barra apagada") else tr("Barra encendida"),
                    if (s.fullScreen) tr("Toca para activar") else tr("Toca para quitar"),
                    checked = !s.fullScreen, accent = accent,
                ) { actions.updateSettings { it.copy(fullScreen = !it.fullScreen) } }
                ThemeSwitch(
                    if (s.pliegueGestures) tr("Gestos encendidos") else tr("Gestos apagados"),
                    if (s.pliegueGestures) tr("Toca para quitar") else tr("Toca para activar"),
                    checked = s.pliegueGestures, accent = accent,
                ) { actions.updateSettings { it.copy(pliegueGestures = !it.pliegueGestures) } }
                Spacer(Modifier.height(if (landscape) 8.dp else 22.dp))
                LanguagePicker(s.language, accent, actions)
                Spacer(Modifier.height(if (landscape) 14.dp else 26.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PanelButton(tr("Otro estilo"), Modifier.weight(1f)) { onClose(); nav.openStylePicker() }
                    PanelButton(tr("Más ajustes"), Modifier.weight(1f)) { onClose(); nav.openSettings() }
                }
            }
            // En vertical, a la derecha del panel queda la cabecera negra: la X va dentro, arriba.
            if (!landscape) close(Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.statusBars).padding(top = 10.dp, end = 10.dp))
          }
            if (landscape) {
                Box(Modifier.weight(1f).align(Alignment.CenterVertically), contentAlignment = Alignment.Center) { close(Modifier) }
            }
        }
    }
}

private val PanelBg = Color(0xFFFAF5FB)

/** Los siete idiomas del móvil, con su bandera. */
@Composable
private fun LanguagePicker(setting: String?, accent: Color, actions: LauncherActions) {
    val current = I18n.lang
    Column {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(tr("IDIOMA"), style = m(19.sp, 800, Color.Black))
            Spacer(Modifier.width(10.dp))
            Text(I18n.LANGUAGES.firstOrNull { it.first == current }?.second.orEmpty(), style = m(16.sp, 500, Color(0xFF8A8A8A)))
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            I18n.LANGUAGES.forEach { (code, name) ->
                val chosen = code == current
                val shape = RoundedCornerShape(12.dp)
                Box(
                    Modifier.size(52.dp).clip(shape).then(if (chosen) Modifier.border(3.dp, accent, shape) else Modifier)
                        .widgetClick(onClickLabel = name) { actions.updateSettings { it.copy(language = code) } }
                        .semantics { contentDescription = name; selected = chosen },
                    contentAlignment = Alignment.Center,
                ) {
                    val flagShape = RoundedCornerShape(5.dp)
                    Canvas(Modifier.size(36.dp, 26.dp).clip(flagShape).border(0.5.dp, Color(0x22000000), flagShape)) { flag(code) }
                }
            }
        }
    }
}

/** Banderas dibujadas, las mismas que en el móvil. */
private fun DrawScope.flag(code: String) {
    val w = size.width
    val h = size.height
    fun vertical(c: List<Color>, f: List<Float> = List(c.size) { 1f / c.size }) {
        var x = 0f
        c.forEachIndexed { i, k -> drawRect(k, Offset(x, 0f), Size(w * f[i] + 1, h)); x += w * f[i] }
    }
    fun horizontal(c: List<Color>, f: List<Float> = List(c.size) { 1f / c.size }) {
        var y = 0f
        c.forEachIndexed { i, k -> drawRect(k, Offset(0f, y), Size(w, h * f[i] + 1)); y += h * f[i] }
    }
    val red = Color(0xFFD5202A)
    when (code) {
        "en" -> {
            drawRect(Color(0xFF1B2F78))
            for ((g, c) in listOf(.20f to Color.White, .08f to red)) {
                drawLine(c, Offset(0f, 0f), Offset(w, h), w * g); drawLine(c, Offset(w, 0f), Offset(0f, h), w * g)
            }
            for ((g, c) in listOf(.34f to Color.White, .19f to red)) {
                drawLine(c, Offset(w / 2, 0f), Offset(w / 2, h), w * g); drawLine(c, Offset(0f, h / 2), Offset(w, h / 2), w * g)
            }
        }
        "id" -> horizontal(listOf(red, Color.White))
        "es" -> {
            horizontal(listOf(Color(0xFFC60B1E), Color(0xFFFFC400), Color(0xFFC60B1E)), listOf(.25f, .5f, .25f))
            drawRoundRect(Color(0xFFAD1519), Offset(w * .24f, h * .38f), Size(w * .17f, h * .25f), CornerRadius(w * .05f))
            drawRect(Color(0xFFF1D9A0), Offset(w * .295f, h * .44f), Size(w * .06f, h * .11f))
        }
        "pt" -> {
            vertical(listOf(Color(0xFF0B6B2E), red), listOf(.4f, .6f))
            drawCircle(Color(0xFFFFD21F), w * .19f, Offset(w * .4f, h / 2))
            drawCircle(Color.White, w * .1f, Offset(w * .4f, h / 2))
            drawCircle(red, w * .06f, Offset(w * .4f, h / 2))
        }
        "it" -> vertical(listOf(Color(0xFF0B8F45), Color.White, Color(0xFFCE2B37)))
        "fr" -> vertical(listOf(Color(0xFF1B3A93), Color.White, Color(0xFFE1323C)))
        "de" -> horizontal(listOf(Color(0xFF111111), red, Color(0xFFFFCE00)))
    }
}

@Composable
private fun ThemeSwitch(title: String, hint: String, checked: Boolean, accent: Color, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).widgetClick(onClickLabel = hint, onClick = onToggle).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title.uppercase(locale), style = m(19.sp, 800, Color.Black), maxLines = 1)
            Text(hint, style = m(16.sp, 500, Color(0xFF8A8A8A)), maxLines = 1)
        }
        // Interruptor dibujado a mano: toda la fila responde al toque.
        val knob by animateDpAsState(if (checked) 30.dp else 4.dp, label = "interruptor")
        Box(Modifier.size(64.dp, 38.dp).clip(RoundedCornerShape(19.dp)).background(if (checked) accent else Color(0xFFDDDCE6))) {
            Box(Modifier.offset(x = knob, y = 4.dp).size(30.dp).shadow(2.dp, CircleShape).clip(CircleShape).background(Color.White))
        }
    }
}

@Composable
private fun PanelButton(text: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(48.dp).clip(RoundedCornerShape(24.dp)).background(Black).widgetClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text.uppercase(locale), style = m(15.sp, 700, Color.White), maxLines = 1) }
}

/** Texto girado 90° que ocupa en el diseño lo que ocupa girado. */
private fun Modifier.verticalText() = layout { measurable, _ ->
    val p = measurable.measure(Constraints())
    layout(p.height, p.width) { p.place(-(p.width - p.height) / 2, (p.width - p.height) / 2) }
}.graphicsLayer { rotationZ = -90f }

@Composable
private fun Inicio(state: HomeState, actions: LauncherActions, nav: HomeNav, landscape: Boolean) {
    if (landscape) {
        Row(Modifier.fillMaxSize()) {
            DeviceInfoPanel(state, actions, Modifier.width(560.dp))
            Spacer(Modifier.weight(1f))
            Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.End) {
                Gear(nav)
                Spacer(Modifier.weight(1f))
                Tiles(state, actions, nav, tile = 88.dp, gap = 12.dp)
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            DeviceInfoPanel(state, actions, Modifier.fillMaxWidth(), trailing = { Gear(nav) })
            Spacer(Modifier.weight(1f))
            Tiles(state, actions, nav, tile = 104.dp, gap = 14.dp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun DeviceInfoPanel(state: HomeState, actions: LauncherActions, modifier: Modifier, trailing: (@Composable () -> Unit)? = null) {
    val i = state.deviceInfo
    Column(modifier) {
        SectionTitle(tr("Info de la tablet"), trailing = trailing)
        Spacer(Modifier.height(12.dp))
        val about = { actions.openSystemPage(SystemPage.DEVICE_INFO) }
        InfoLine(Icons.Rounded.TabletAndroid, tr("Modelo"), i.model.ifBlank { "—" }, about)
        InfoLine(Icons.Rounded.Android, tr("Versión de Android"), i.android.ifBlank { "—" }, about)
        InfoLine(Icons.Rounded.Memory, "CPU", i.cpu.ifBlank { "—" }, about)
        InfoLine(Icons.Rounded.DeveloperBoard, "RAM", if (i.ramTotalGb > 0) "%.2fGB / %.2fGB".format(locale, i.ramUsedGb, i.ramTotalGb) else "—") { actions.openSystemPage(SystemPage.APPS) }
        InfoLine(Icons.Rounded.Storage, tr("Almacenamiento"), if (i.storageTotalGb > 0) "%.0fGB / %.0fGB".format(locale, i.storageUsedGb, i.storageTotalGb) else "—") { actions.openSystemPage(SystemPage.STORAGE) }
        InfoLine(Icons.Rounded.BatteryStd, tr("Batería"), state.battery?.let { "${it.level}%" + if (it.charging) " · " + tr("cargando") else "" } ?: "—") { actions.quick(QuickAction.BATTERY) }
    }
}

@Composable
private fun InfoLine(icon: ImageVector, label: String, value: String, onClick: (() -> Unit)? = null) {
    Column(if (onClick != null) Modifier.widgetClick(onClickLabel = tr("Abrir %s en Ajustes", label), onClick = onClick) else Modifier) {
        Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(22.dp), tint = Ink)
            Spacer(Modifier.width(14.dp))
            Text(label.uppercase(locale), style = m(17.sp, 700), modifier = Modifier.weight(1f), maxLines = 1)
            Text(value, style = m(17.sp, 700), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
    }
}

@Composable
private fun Tiles(state: HomeState, actions: LauncherActions, nav: HomeNav, tile: Dp, gap: Dp, modifier: Modifier = Modifier) {
    val apps = state.favorites.take(TILES - 1)
    val shape = RoundedCornerShape(tile * 0.18f)
    val pick = LocalPickSlot.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        for (r in 0 until 2) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (c in 0 until TILES / 2) {
                    val i = r * (TILES / 2) + c
                    val app = apps.getOrNull(i)
                    when {
                        i == TILES - 1 -> Box(
                            Modifier.size(tile).clip(shape).background(Black).widgetClick(onClickLabel = tr("Todas las apps")) { nav.openDrawer(false, null) },
                            contentAlignment = Alignment.Center,
                        ) { FourSquares(tile * 0.42f) }
                        app != null -> AppTarget(app, state, actions, shape = shape, menu = TileMenuContext(AppListKind.FAVORITES, i, state.favorites.size, onReplace = { pick(i) })) {
                            Box(Modifier.size(tile).clip(shape).background(Black), contentAlignment = Alignment.Center) {
                                AppGlyph(app, tile * 0.95f, Color.White, uniform = true)
                                val count = state.notifications[app.packageName]?.count ?: 0
                                if (count > 0) {
                                    Text(if (count > 9) "9+" else "$count", style = m(16.sp, 700, Color.White), modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 12.dp))
                                }
                            }
                        }
                        else -> Box(
                            Modifier.size(tile).clip(shape).background(Black.copy(alpha = 0.25f)).widgetClick(onClickLabel = tr("Elegir app para este cuadro")) { pick(i) },
                            contentAlignment = Alignment.Center,
                        ) { Text("+", style = m(36.sp, 400, Color.White)) }
                    }
                }
            }
        }
    }
}

/** Cuadros de Inicio: dos filas de seis, el último abre todas las apps. */
private const val TILES = 12

/** Elegir la app de un cuadro: buscador y todas las apps en silueta blanca. */
@Composable
private fun TilePicker(state: HomeState, slot: Int, landscape: Boolean, onPick: (AppEntry) -> Unit, onClose: () -> Unit) {
    val current = state.favorites.getOrNull(slot)
    AppPicker(
        state, tr("ELIGE"), tr("UNA APP"), tr("Cuadro %s", slot + 1) + " · " + (current?.let { tr("ahora: %s", it.label) } ?: tr("vacío")),
        current, landscape, onPick, onClose,
    )
}

/** Elegir la app que abre el disco de la pestaña Música. */
@Composable
private fun MusicPicker(state: HomeState, landscape: Boolean, onPick: (AppEntry) -> Unit, onClose: () -> Unit) {
    val current = state.musicApp
    AppPicker(
        state, tr("TU APP"), tr("DE MÚSICA"), tr("Se abre al tocar el disco") + (current?.let { " · " + tr("ahora: %s", it.label) } ?: ""),
        current, landscape, onPick, onClose,
    )
}

@Composable
private fun AppPicker(
    state: HomeState, line1: String, line2: String, subtitle: String, current: AppEntry?,
    landscape: Boolean, onPick: (AppEntry) -> Unit, onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)
    var query by rememberSaveable { mutableStateOf("") }
    // Sin texto, todas las apps en orden alfabético (filterApps devuelve vacío sin búsqueda).
    val apps = remember(state.apps, query) { if (query.isBlank()) state.apps else filterApps(state.apps, query) }
    val noRipple = remember { MutableInteractionSource() }
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable(noRipple, null, onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.fillMaxWidth(if (landscape) 0.82f else 0.92f).fillMaxHeight(if (landscape) 0.9f else 0.84f)
                .clip(RoundedCornerShape(32.dp)).background(Black).clickable(noRipple, null) {}.padding(28.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Title(line1, line2, 32.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(subtitle, style = m(16.sp, 500, Gray))
                }
                Box(Modifier.size(52.dp).clip(CircleShape).widgetClick(onClickLabel = tr("Cerrar"), onClick = onClose), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Close, tr("Cerrar"), Modifier.size(30.dp), tint = Color.White)
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(28.dp)).background(Color(0xFF242424)).padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, null, Modifier.size(24.dp), tint = Orange)
                Spacer(Modifier.width(12.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text(tr("Buscar en %s apps", state.apps.size), style = m(18.sp, 500, Gray))
                    BasicTextField(
                        query, { query = it }, singleLine = true, textStyle = m(18.sp, 600, Color.White),
                        cursorBrush = SolidColor(Orange), modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            LazyVerticalGrid(GridCells.Adaptive(112.dp), Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(apps, key = { it.key }) { app ->
                    val chosen = app.key == current?.key
                    Column(
                        Modifier.clip(RoundedCornerShape(18.dp)).widgetClick(onClickLabel = tr("Poner %s", app.label)) { onPick(app) }.padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier.size(74.dp).clip(RoundedCornerShape(16.dp)).background(if (chosen) Orange else Color(0xFF242424)),
                            contentAlignment = Alignment.Center,
                        ) { AppGlyph(app, 74.dp, if (chosen) Ink else Color.White, uniform = true) }
                        Spacer(Modifier.height(6.dp))
                        Text(app.label, style = m(14.sp, 600, Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
            }
        }
    }
}

/** El icono de «todas las apps» de Pliegue: cuatro cuadrados blancos. */
@Composable
private fun FourSquares(size: Dp) {
    Canvas(Modifier.size(size)) {
        val gap = this.size.width * 0.12f
        val s = (this.size.width - gap) / 2f
        val r = CornerRadius(s * 0.12f)
        for (x in 0..1) for (y in 0..1) {
            drawRoundRect(Color.White, Offset(x * (s + gap), y * (s + gap)), Size(s, s), r)
        }
    }
}

@Composable
private fun BlackButton(text: String, onClick: () -> Unit) {
    Text(
        text, style = m(17.sp, 700, Orange),
        modifier = Modifier.clip(RoundedCornerShape(22.dp)).background(Black).widgetClick(onClick = onClick).padding(horizontal = 22.dp, vertical = 12.dp),
    )
}


// ---------- Calendario ----------

@Composable
private fun Calendario(state: HomeState, actions: LauncherActions, landscape: Boolean) {
    val today = rememberNow().toLocalDate()
    val startDay = LocalCalendarDay.current
    // Día tocado en el mes; nulo = próximos eventos. Se guarda como número de día para sobrevivir a giros.
    var selectedEpoch by rememberSaveable { mutableStateOf(startDay?.toEpochDay()) }
    val selected = selectedEpoch?.let(LocalDate::ofEpochDay)
    // Mes que enseña la cuadrícula (año × 12 + mes), entre el anterior y once por delante.
    val thisMonth = YearMonth.from(today)
    var shownIndex by rememberSaveable { mutableStateOf(monthIndex(YearMonth.from(startDay ?: today))) }
    val shown = monthOf(shownIndex)
    val minMonth = thisMonth.minusMonths(CALENDAR_MONTHS_BACK.toLong())
    val maxMonth = thisMonth.plusMonths(CALENDAR_MONTHS_AHEAD.toLong())
    val days = (state.calendar as? CalendarUi.Ready)?.days.orEmpty()
    val goTo = { day: LocalDate ->
        selectedEpoch = day.toEpochDay()
        shownIndex = monthIndex(YearMonth.from(day))
    }
    val select = { day: LocalDate -> if (day == selected) selectedEpoch = null else goTo(day) }
    // Botones ‹ › de los eventos: el día con algo anterior o siguiente (como en el móvil).
    val eventDays = remember(days) { days.keys.sorted() }
    val prev = eventDays.lastOrNull { it < (selected ?: today) }
    val next = eventDays.firstOrNull { if (selected == null) it >= today else it > selected }
    val steps = @Composable {
        ArrowButton(Icons.Rounded.ChevronLeft, tr("Día anterior con eventos"), prev != null) { prev?.let(goTo) }
        ArrowButton(Icons.Rounded.ChevronRight, tr("Siguiente día con eventos"), next != null) { next?.let(goTo) }
    }
    val events = @Composable { mod: Modifier ->
        if (selected != null && state.calendar is CalendarUi.Ready) {
            DayEvents(selected, days[selected].orEmpty(), today, actions, mod, steps, onBack = { selectedEpoch = null })
        } else {
            NextEvents(state, actions, today, mod, max = 3, steps = steps)
        }
    }
    val grid = @Composable { mod: Modifier, rowHeight: Dp ->
        MonthGrid(
            today, shown, selected, days, actions, select, mod, rowHeight,
            onPrevMonth = if (shown > minMonth) ({ shownIndex -= 1 }) else null,
            onNextMonth = if (shown < maxMonth) ({ shownIndex += 1 }) else null,
        )
    }
    if (landscape) {
        Row(Modifier.fillMaxSize()) {
            grid(Modifier.width(470.dp), 35.dp)
            Spacer(Modifier.width(56.dp))
            events(Modifier.weight(1f))
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            grid(Modifier.fillMaxWidth(), 44.dp)
            Spacer(Modifier.height(24.dp))
            events(Modifier.fillMaxWidth())
        }
    }
}

private fun monthIndex(m: YearMonth) = m.year * 12 + m.monthValue - 1
private fun monthOf(index: Int): YearMonth = YearMonth.of(index / 12, index % 12 + 1)

@Composable
private fun ArrowButton(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(CircleShape).then(if (enabled) Modifier.widgetClick(onClickLabel = label, onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, Modifier.size(32.dp), tint = Ink.copy(alpha = if (enabled) 1f else 0.25f)) }
}

@Composable
private fun MonthGrid(
    today: LocalDate, shown: YearMonth, selected: LocalDate?, month: Map<LocalDate, List<CalendarEvent>>,
    actions: LauncherActions, onSelect: (LocalDate) -> Unit, modifier: Modifier, rowHeight: Dp,
    onPrevMonth: (() -> Unit)?, onNextMonth: (() -> Unit)?,
) {
    val first = shown.atDay(1)
    val offset = first.dayOfWeek.value - 1
    val start = first.minusDays(offset.toLong())
    val weeks = (offset + shown.lengthOfMonth() + 6) / 7
    val dayName = remember(locale) { DateTimeFormatter.ofPattern(tr("EEEE d 'de' MMMM"), locale) }
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                (first.month.getDisplayName(JavaTextStyle.FULL_STANDALONE, locale) + " " + shown.year).uppercase(locale), style = m(21.sp, 800),
                modifier = Modifier.weight(1f).widgetClick(onClickLabel = tr("Abrir el calendario")) { actions.openCalendarAt(first.atTime(9, 0).atZone(zone).toInstant().toEpochMilli()) },
            )
            ArrowButton(Icons.Rounded.ChevronLeft, tr("Mes anterior"), onPrevMonth != null) { onPrevMonth?.invoke() }
            ArrowButton(Icons.Rounded.ChevronRight, tr("Mes siguiente"), onNextMonth != null) { onNextMonth?.invoke() }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Black).padding(vertical = 6.dp)) {
            DayOfWeek.entries.map { d -> d.getDisplayName(JavaTextStyle.SHORT_STANDALONE, locale).noAbbrevDots().uppercase(locale) }.forEach {
                Text(it, style = m(13.sp, 700, Color.White), textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
        Box(contentAlignment = Alignment.Center) {
            // El año en grande, de marca de agua, como en el tema original.
            Text("${shown.year}", style = m(rowHeight.value.sp * 3.4f, 800, Ink.copy(alpha = 0.09f)), maxLines = 1)
            Column {
                for (w in 0 until weeks) {
                    Row(Modifier.fillMaxWidth().height(rowHeight), verticalAlignment = Alignment.CenterVertically) {
                        for (d in 0 until 7) {
                            val day = start.plusDays((w * 7 + d).toLong())
                            val inMonth = YearMonth.from(day) == shown
                            val isToday = day == today
                            val isSelected = day == selected
                            val hasEvents = month[day].orEmpty().isNotEmpty()
                            val shape = RoundedCornerShape(8.dp)
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                Box(
                                    Modifier.size(rowHeight - 4.dp).clip(shape).background(if (isToday) Black else Color.Transparent)
                                        .then(if (isSelected && !isToday) Modifier.border(2.5.dp, Ink, shape) else if (isSelected) Modifier.border(2.5.dp, Color.White, shape) else Modifier)
                                        .widgetClick(onClickLabel = tr("Ver %s", day.format(dayName))) { onSelect(day) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "${day.dayOfMonth}",
                                        style = m(16.sp, if (isToday || isSelected) 800 else 600, when { isToday -> Color.White; inMonth -> Ink; else -> Ink.copy(alpha = 0.35f) }),
                                    )
                                    // Punto bajo el número si ese día hay algo.
                                    if (hasEvents) {
                                        Box(
                                            Modifier.align(Alignment.BottomCenter).padding(bottom = rowHeight * 0.08f).size(5.dp).clip(CircleShape)
                                                .background(if (isToday) Orange else Ink.copy(alpha = if (inMonth) 0.85f else 0.35f)),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NextEvents(state: HomeState, actions: LauncherActions, today: LocalDate, modifier: Modifier, max: Int, steps: @Composable () -> Unit = {}) {
    val is24 = is24Hour()
    val nowMillis = rememberNow().atZone(zone).toInstant().toEpochMilli()
    Column(modifier) {
        SectionTitle(tr("Próximos eventos"), trailing = { Row { steps() } })
        Spacer(Modifier.height(12.dp))
        when (state.calendar) {
            CalendarUi.NoPermission -> {
                Text(tr("Tus próximos eventos aparecerán aquí."), style = m(18.sp, 600))
                Spacer(Modifier.height(14.dp))
                BlackButton(tr("Permitir calendario")) { actions.request(Permission.CALENDAR) }
            }
            is CalendarUi.Ready -> {
                val cal = state.calendar
                val events = if (cal.days.isEmpty()) {
                    (state.todayEvents + listOfNotNull(state.tomorrowEvent)).take(max)
                } else {
                    // Los siguientes del calendario, aunque falten semanas (como en el móvil).
                    remember(cal.days, nowMillis / 60_000L) {
                        cal.days.values.flatten().distinctBy { it.id to it.begin }.filter { it.end > nowMillis }.sortedBy { it.begin }.take(max)
                    }
                }
                if (events.isEmpty()) Text(if (cal.days.isEmpty()) tr("Nada en el calendario hoy ni mañana.") else tr("No hay eventos próximos."), style = m(18.sp, 600))
                events.forEach { e -> EventCard(e, dayLabel(e, today) + " · " + eventTime(e, is24)) { actions.openCalendar(e) } }
            }
        }
    }
}

/** Lo que hay en el día tocado. */
@Composable
private fun DayEvents(day: LocalDate, events: List<CalendarEvent>, today: LocalDate, actions: LauncherActions, modifier: Modifier, steps: @Composable () -> Unit, onBack: () -> Unit) {
    val is24 = is24Hour()
    val title = when (day) {
        today -> tr("Hoy")
        today.plusDays(1) -> tr("Mañana")
        today.minusDays(1) -> tr("Ayer")
        else -> day.format(DateTimeFormatter.ofPattern(tr("EEEE d 'de' MMMM"), locale))
    }
    val openDay = { actions.openCalendarAt(day.atTime(9, 0).atZone(zone).toInstant().toEpochMilli()) }
    Column(modifier) {
        SectionTitle(title, trailing = {
            steps()
            Box(Modifier.size(44.dp).clip(CircleShape).widgetClick(onClickLabel = tr("Volver a próximos eventos"), onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Close, tr("Volver a próximos eventos"), Modifier.size(26.dp), tint = Ink)
            }
        })
        Spacer(Modifier.height(12.dp))
        if (events.isEmpty()) {
            Text(tr("Nada en el calendario ese día."), style = m(18.sp, 600))
            Spacer(Modifier.height(14.dp))
            BlackButton(tr("Abrir en Calendario"), openDay)
        } else {
            // Caben tres tarjetas; si hay más, dos y una línea para ver el resto en Calendario.
            val shown = if (events.size > 3) events.take(2) else events
            shown.forEach { e -> EventCard(e, timeRange(e, is24), day) { actions.openCalendar(e) } }
            if (events.size > 3) {
                Text(
                    tr("y %s más · Abrir en Calendario", events.size - 2), style = m(17.sp, 700),
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).widgetClick(onClick = openDay).padding(vertical = 8.dp, horizontal = 4.dp),
                )
            }
        }
    }
}

private fun timeRange(e: CalendarEvent, is24: Boolean): String =
    if (e.allDay) tr("Todo el día") else formatTimeOf(e.begin, is24) + " – " + formatTimeOf(e.end, is24)

@Composable
private fun EventCard(e: CalendarEvent, sub: String, day: LocalDate = dayOf(e), onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 10.dp).height(70.dp).clip(RoundedCornerShape(16.dp)).background(Card).widgetClick(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.width(84.dp).fillMaxHeight().background(Black), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("${day.dayOfMonth}", style = m(26.sp, 800, Color.White))
            Text(day.month.getDisplayName(JavaTextStyle.SHORT, locale).noAbbrevDots().uppercase(locale), style = m(13.sp, 600, Color.White))
        }
        Box(Modifier.padding(start = 16.dp).size(8.dp).clip(CircleShape).background(Orange))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(e.title, style = m(18.sp, 700), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, null, Modifier.size(14.dp), tint = Ink.copy(alpha = 0.6f))
                Spacer(Modifier.width(5.dp))
                Text(sub, style = m(14.sp, 500, Ink.copy(alpha = 0.65f)), maxLines = 1)
            }
        }
    }
}

// ---------- Música ----------

@Composable
private fun Musica(state: HomeState, actions: LauncherActions, landscape: Boolean) {
    val media = state.media
    val ask = state.mediaSupported && !state.notificationAccess
    val music = state.musicApp
    val pickMusic = LocalPickMusic.current
    val openApp = {
        when {
            media != null -> actions.openMediaApp(media)
            music != null -> actions.launch(music)
            else -> pickMusic()
        }
    }
    val disc = @Composable { size: Dp ->
        Box(Modifier.widgetClick(onClickLabel = tr("Abrir la app de música"), onClick = openApp)) { Vinyl(media, size) }
    }
    val buttons = @Composable {
        val playing = media?.playing == true
        val label = when {
            media == null -> tr("Reproducir o pausar")
            playing -> tr("Pausa")
            else -> tr("Reproducir")
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (landscape) 18.dp else 26.dp)) {
            PlainButton(Icons.AutoMirrored.Rounded.VolumeDown, tr("Bajar el volumen"), small = true) { actions.volume(false) }
            PlainButton(Icons.Rounded.SkipPrevious, tr("Anterior"), onClick = actions::mediaPrevious)
            Box(
                Modifier.size(84.dp).clip(CircleShape).background(Color.White).border(5.dp, Black, CircleShape)
                    .widgetClick(onClickLabel = label, onClick = actions::mediaPlayPause),
                contentAlignment = Alignment.Center,
            ) {
                Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, label, Modifier.size(40.dp), tint = Ink)
            }
            PlainButton(Icons.Rounded.SkipNext, tr("Siguiente"), onClick = actions::mediaNext)
            PlainButton(Icons.AutoMirrored.Rounded.VolumeUp, tr("Subir el volumen"), small = true) { actions.volume(true) }
        }
    }
    val controls = @Composable { mod: Modifier ->
        Column(mod, horizontalAlignment = Alignment.CenterHorizontally) {
            if (media != null) {
                if (media.title.isNotBlank()) {
                    Stars(state.rating, actions::rateSong)
                    Spacer(Modifier.height(14.dp))
                }
                Progress(media, actions::mediaSeek)
                Spacer(Modifier.height(18.dp))
                buttons()
            } else {
                Text(
                    when {
                        ask -> tr("Para ver lo que suena, activa el acceso a notificaciones. Los botones ya mandan en la app que suena.")
                        state.mediaSupported -> tr("Pon música en cualquier app y aparecerá aquí.")
                        else -> tr("La versión ligera no puede ver qué suena, pero los botones mandan en la app que suena. Toca el disco para abrir tu app de música.")
                    },
                    style = m(18.sp, 600), textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                if (ask) {
                    BlackButton(tr("Activar acceso")) { actions.request(Permission.NOTIFICATIONS_ACCESS) }
                } else if (music == null) {
                    BlackButton(tr("Elegir app de música"), pickMusic)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BlackButton(tr("Abrir %s", music.label), openApp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            tr("Cambiar"), style = m(17.sp, 700),
                            modifier = Modifier.clip(RoundedCornerShape(22.dp)).border(2.dp, Black, RoundedCornerShape(22.dp))
                                .widgetClick(onClickLabel = tr("Cambiar la app de música"), onClick = pickMusic).padding(horizontal = 22.dp, vertical = 10.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                buttons()
            }
        }
    }
    if (landscape) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(40.dp))
            disc(290.dp)
            Spacer(Modifier.width(80.dp))
            controls(Modifier.weight(1f))
            Spacer(Modifier.width(40.dp))
        }
    } else {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(16.dp))
            disc(380.dp)
            Spacer(Modifier.height(36.dp))
            controls(Modifier.fillMaxWidth())
        }
    }
}

/** Puntuación propia de la canción: menos, cinco estrellas y más. Tocar una estrella pone esa nota. */
@Composable
private fun Stars(rating: Int, rate: (Int) -> Unit) {
    Row(
        Modifier.semantics(mergeDescendants = false) { stateDescription = tr("%s de 5 estrellas", rating) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StarButton(Icons.Rounded.RemoveCircleOutline, tr("Quitar una estrella"), Ink.copy(alpha = 0.75f), 30.dp) { rate(rating - 1) }
        Spacer(Modifier.width(6.dp))
        for (n in 1..5) {
            StarButton(if (n <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder, tr("%s de 5 estrellas", n), if (n <= rating) Black else Ink.copy(alpha = 0.75f), 34.dp) { rate(n) }
        }
        Spacer(Modifier.width(6.dp))
        StarButton(Icons.Rounded.AddCircleOutline, tr("Añadir una estrella"), Ink.copy(alpha = 0.75f), 30.dp) { rate(rating + 1) }
    }
}

@Composable
private fun StarButton(icon: ImageVector, label: String, tint: Color, size: Dp, onClick: () -> Unit) {
    Box(Modifier.size(48.dp).clip(CircleShape).widgetClick(onClickLabel = label, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, label, Modifier.size(size), tint = tint)
    }
}

/** Disco de vinilo con la carátula en el centro; gira mientras suena. */
@Composable
private fun Vinyl(media: MediaInfo?, size: Dp) {
    var angle by remember { mutableFloatStateOf(0f) }
    val playing = media?.playing == true
    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        var last = 0L
        // Fotograma a fotograma; en las pruebas automáticas este tipo de animación se detiene sola.
        while (true) {
            withInfiniteAnimationFrameMillis { ms ->
                if (last != 0L) angle = (angle + (ms - last) * 360f / 9_000f) % 360f
                last = ms
            }
        }
    }
    val art = media?.art
    val accent = Orange
    Box(Modifier.size(size)) {
        Box(Modifier.fillMaxSize().padding(size * 0.04f).graphicsLayer { rotationZ = angle }) {
            Canvas(Modifier.fillMaxSize()) {
                val r = this.size.minDimension / 2f
                drawCircle(Color(0xFF111111), r)
                var g = r * 0.46f
                while (g < r * 0.97f) {
                    drawCircle(Color.White.copy(alpha = 0.07f), g, style = Stroke(1.dp.toPx()))
                    g += r * 0.035f
                }
                drawCircle(Color.White.copy(alpha = 0.85f), r, style = Stroke(2.dp.toPx()))
                if (art == null) drawCircle(accent, r * 0.40f)
            }
            if (art != null) {
                Image(art, null, Modifier.align(Alignment.Center).fillMaxSize(0.80f).clip(CircleShape), contentScale = ContentScale.Crop)
            } else {
                Icon(Icons.Rounded.MusicNote, null, Modifier.align(Alignment.Center).size(size * 0.18f), tint = Ink)
            }
            Canvas(Modifier.fillMaxSize()) {
                val c = center
                val r = this.size.minDimension / 2f
                // Brillo que no gira con el disco, para que se note el movimiento.
                drawCircle(Color(0xFF111111), r * 0.075f, c)
                drawCircle(Color.White.copy(alpha = 0.9f), r * 0.075f, c, style = Stroke(2.dp.toPx()))
                drawCircle(Color.White, r * 0.022f, c)
            }
        }
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val r = w / 2f
            drawArc(Color.White.copy(alpha = 0.06f), -60f, 40f, true, topLeft = Offset(w * 0.04f, w * 0.04f), size = Size(w * 0.92f, w * 0.92f))
            drawArc(Color.White.copy(alpha = 0.06f), 120f, 40f, true, topLeft = Offset(w * 0.04f, w * 0.04f), size = Size(w * 0.92f, w * 0.92f))
            // Brazo del tocadiscos.
            val pivot = Offset(w * 0.90f, w * 0.10f)
            val head = Offset(w * 0.70f, w * 0.40f)
            drawLine(Color(0xFF3A3A3A), pivot, head, 5.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color(0xFF3A3A3A), head, Offset(head.x - r * 0.06f, head.y + r * 0.10f), 9.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(Ink, r * 0.085f, pivot)
            drawCircle(accent, r * 0.085f, pivot, style = Stroke(4.dp.toPx()))
        }
    }
}

/** Barra de la canción: se toca o se arrastra para llevarla a otro punto. */
@Composable
private fun Progress(media: MediaInfo, onSeek: (Long) -> Unit) {
    val tick = rememberTicker(media.playing)
    val pos = remember(tick, media) { mediaPosition(media) }
    var dragging by remember { mutableStateOf<Float?>(null) }
    val canSeek = media.durationMs > 0
    val playedFrac = if (canSeek) (pos.toFloat() / media.durationMs).coerceIn(0f, 1f) else 0f
    val frac = dragging ?: playedFrac
    val seek by rememberUpdatedState(onSeek)
    val duration by rememberUpdatedState(media.durationMs)
    Column(Modifier.fillMaxWidth()) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().height(36.dp)
                .then(
                    if (!canSeek) Modifier else Modifier
                        .semantics { progressBarRangeInfo = ProgressBarRangeInfo(frac, 0f..1f) }
                        .pointerInput(Unit) {
                            detectTapGestures { o -> seek((duration * (o.x / size.width).coerceIn(0f, 1f)).toLong()) }
                        }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { o -> dragging = (o.x / size.width).coerceIn(0f, 1f) },
                                onDragEnd = { dragging?.let { seek((duration * it).toLong()) }; dragging = null },
                                onDragCancel = { dragging = null },
                            ) { change, _ ->
                                change.consume()
                                dragging = (change.position.x / size.width).coerceIn(0f, 1f)
                            }
                        },
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Ink.copy(alpha = 0.25f)))
            Box(Modifier.fillMaxWidth(frac).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Ink))
            val knob = if (dragging != null) 26.dp else 20.dp
            Box(Modifier.offset(x = (maxWidth - knob) * frac).size(knob).clip(CircleShape).background(Black).border(3.dp, Color.White, CircleShape))
        }
        Row(Modifier.fillMaxWidth()) {
            Text(formatDuration(if (dragging != null) (media.durationMs * frac).toLong() else pos), style = m(14.sp, 700), modifier = Modifier.weight(1f))
            if (canSeek) Text(formatDuration(media.durationMs), style = m(14.sp, 700))
        }
    }
}

@Composable
private fun PlainButton(icon: ImageVector, description: String, small: Boolean = false, onClick: () -> Unit) {
    Box(Modifier.size(if (small) 52.dp else 60.dp).clip(CircleShape).widgetClick(onClickLabel = description, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, description, Modifier.size(if (small) 32.dp else 42.dp), tint = Ink)
    }
}

// ---------- Tiempo ----------

@Composable
private fun Tiempo(state: HomeState, actions: LauncherActions, nav: HomeNav, landscape: Boolean) {
    val main = state.weather
    val secondPlace = state.settings.secondPlace
    if (main !is WeatherUi.Ready && state.weather2 !is WeatherUi.Ready) {
        WeatherMessage(state, actions, nav)
        return
    }
    val turn = LocalPlaceTurn.current
    val (place, w, isSecond) = shown(state, turn)
    val other = if (isSecond) state.place else secondPlace
    val days = @Composable { mod: Modifier ->
        Column(mod) {
            SectionTitle(tr("Previsión del tiempo"))
            Spacer(Modifier.height(12.dp))
            Box(Modifier.graphicsLayer { alpha = turn.alpha() }) {
                when (w) {
                    is WeatherUi.Ready -> DayGrid(w.data.daily.drop(1).take(6))
                    is WeatherUi.Error -> Text(tr("Sin datos de %s.", w.place), style = m(18.sp, 600))
                    else -> Text(tr("Cargando…"), style = m(18.sp, 600))
                }
            }
        }
    }
    val map = @Composable { mod: Modifier -> WorldMap(place, other, isSecond, actions, mod, turn.alpha) }
    if (landscape) {
        Row(Modifier.fillMaxSize()) {
            map(Modifier.width(540.dp))
            Spacer(Modifier.width(56.dp))
            days(Modifier.weight(1f))
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            map(Modifier.fillMaxWidth())
            Spacer(Modifier.height(18.dp))
            days(Modifier.fillMaxWidth())
        }
    }
}

/** Sin previsión todavía: elegir ciudad, usar la ubicación, esperar o reintentar. */
@Composable
private fun WeatherMessage(state: HomeState, actions: LauncherActions, nav: HomeNav) {
    val w = state.weather
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        val text = when {
            w is WeatherUi.NotSet -> tr("Elige tu ciudad o usa tu ubicación para ver la previsión.")
            w is WeatherUi.Loading && w.place.isBlank() -> tr("Buscando dónde estás…")
            w is WeatherUi.Loading -> tr("Cargando la previsión de %s…", w.place)
            w is WeatherUi.Error && w.noLocation -> tr("No encuentro tu ubicación. Revisa que esté activada o elige tu ciudad.")
            w is WeatherUi.Error -> tr("No se pudo cargar la previsión de %s. Se volverá a intentar al haber conexión.", w.place)
            else -> ""
        }
        Text(text, style = m(20.sp, 600), textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            when {
                w is WeatherUi.NotSet -> {
                    BlackButton(tr("Elegir ciudad"), nav.openSettings)
                    BlackButton(tr("Usar mi ubicación"), actions::useLocation)
                }
                w is WeatherUi.Error -> {
                    BlackButton(tr("Reintentar"), actions::refreshWeather)
                    if (w.noLocation) BlackButton(tr("Elegir ciudad"), nav.openSettings)
                }
            }
        }
    }
}

/** Los seis días siguientes, de dos en dos. */
@Composable
private fun DayGrid(days: List<DayForecast>) {
    val fmt = DateTimeFormatter.ofPattern("EEE d/MM", locale)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        days.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { day ->
                    Row(Modifier.weight(1f).height(62.dp).clip(RoundedCornerShape(14.dp)).background(Card), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(58.dp).fillMaxHeight().background(Black), contentAlignment = Alignment.Center) {
                            Icon(weatherIcon(day.code, true), null, Modifier.size(28.dp), tint = Color.White)
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(day.date.format(fmt).noAbbrevDots().replaceFirstChar { it.titlecase(locale) }, style = m(13.sp, 500, Ink.copy(alpha = 0.7f)), maxLines = 1)
                            Text(weatherText(day.code), style = m(15.sp, 700), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Column(Modifier.padding(end = 12.dp), horizontalAlignment = Alignment.End) {
                            Text(tr("Máx %s°", day.max), style = m(13.sp, 600), maxLines = 1)
                            Text(tr("Mín %s°", day.min), style = m(13.sp, 600), maxLines = 1)
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/**
 * Mapamundi (Natural Earth, dominio público) con una cruz en la ciudad que toca y un arco hasta la otra.
 * Al turnarse las ciudades el mapa se queda: la cruz viaja de una a otra y solo [fade] el nombre y LON/LAT.
 */
@Composable
private fun WorldMap(place: WeatherPlace?, other: WeatherPlace?, isSecond: Boolean, actions: LauncherActions, modifier: Modifier, fade: () -> Float = { 1f }) {
    val first = if (isSecond) other else place
    val second = if (isSecond) place else other
    val crossLat by animateFloatAsState(place?.latitude?.toFloat() ?: 0f, tween(640), label = "latitud de la cruz")
    val crossLon by animateFloatAsState(place?.longitude?.toFloat() ?: 0f, tween(640), label = "longitud de la cruz")
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tr("MAPAMUNDI"), style = m(17.sp, 800))
                if (place != null) {
                    val country = place.detail.substringAfterLast(", ").takeIf { it.isNotBlank() }
                    Text(listOfNotNull(country, place.name).joinToString(" - "), style = m(16.sp, 500, Ink.copy(alpha = 0.75f)), maxLines = 1, modifier = Modifier.graphicsLayer { alpha = fade() })
                }
            }
            Box(Modifier.size(44.dp).clip(CircleShape).widgetClick(onClickLabel = tr("Actualizar el tiempo"), onClick = actions::refreshWeather), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Sync, tr("Actualizar el tiempo"), Modifier.size(28.dp), tint = Ink)
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().aspectRatio(MAP_W / MAP_H)) {
            Image(painterResource(R.drawable.mapamundi), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
            if (place != null) {
                val accent = Orange
                Canvas(Modifier.fillMaxSize()) {
                    fun at(lon: Double, lat: Double) = Offset(
                        ((lon + 180.0) / 360.0 * size.width).toFloat(),
                        ((MAP_TOP - lat) / (MAP_TOP - MAP_BOTTOM) * size.height).toFloat(),
                    )
                    fun at(p: WeatherPlace) = at(p.longitude, p.latitude)
                    val o = at(crossLon.toDouble(), crossLat.toDouble())
                    val line = Color(0xFFFFF1E2).copy(alpha = 0.85f)
                    drawLine(line, Offset(o.x, 0f), Offset(o.x, size.height), 1.5.dp.toPx())
                    drawLine(line, Offset(0f, o.y), Offset(size.width, o.y), 1.5.dp.toPx())
                    if (first != null && second != null) {
                        val a = at(first)
                        val b = at(second)
                        // Arco entre los dos lugares.
                        val mid = Offset((a.x + b.x) / 2f, minOf(a.y, b.y) - size.height * 0.18f)
                        drawPath(Path().apply { moveTo(a.x, a.y); quadraticBezierTo(mid.x, mid.y, b.x, b.y) }, Color.White.copy(alpha = 0.9f), style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))))
                        drawCircle(Color.White, 6.dp.toPx(), b)
                        drawCircle(Ink, 6.dp.toPx(), b, style = Stroke(2.dp.toPx()))
                    }
                    first?.let {
                        drawCircle(accent, 6.dp.toPx(), at(it))
                        drawCircle(Color.White, 6.dp.toPx(), at(it), style = Stroke(2.dp.toPx()))
                    }
                    // Punto de la cruz: viaja con las dos líneas y, quieto, rodea la ciudad que se enseña.
                    drawCircle(Color(0xFFFFF1E2), 12.dp.toPx(), o, style = Stroke(2.5.dp.toPx()))
                }
            }
        }
        if (place != null) {
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                if (first != null && second != null) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(Orange).border(1.5.dp, Ink, CircleShape))
                    Text(" ${first.name}   ", style = m(13.sp, 700), maxLines = 1)
                    Box(Modifier.size(10.dp).clip(CircleShape).background(Color.White).border(1.5.dp, Ink, CircleShape))
                    Text(" ${second.name}", style = m(13.sp, 700), maxLines = 1)
                }
                Spacer(Modifier.weight(1f))
                Text("LON: %.3f   LAT: %.3f".format(locale, place.longitude, place.latitude), style = m(13.sp, 700), modifier = Modifier.graphicsLayer { alpha = fade() })
            }
        }
    }
}

// Límites del dibujo del mapa (proyección equirrectangular, de 84° N a 58° S).
private const val MAP_W = 1200f
private const val MAP_H = 520f
private const val MAP_TOP = 84.0
private const val MAP_BOTTOM = -58.0

// ---------- Widgets ----------

/** Medida de media fila de widgets, con su separación. */
private val WIDGET_ROW = 60.dp
private val WIDGET_GAP = 12.dp

/** Cabecera de la pestaña: «Añadir widget» o, con uno elegido, sus mandos. */
@Composable
private fun WidgetsSummary(hub: WidgetHub, landscape: Boolean) {
    val accent = Orange
    if (hub.placed.none { it.id == hub.selected }) {
        Column {
            Row(
                Modifier.clip(CircleShape).border(2.dp, accent, CircleShape).widgetClick(onClickLabel = tr("Añadir widget")) { hub.selected = null; hub.choosing = true }
                    .padding(start = 18.dp, end = 26.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Add, null, Modifier.size(26.dp), tint = accent)
                Spacer(Modifier.width(12.dp))
                Text(tr("Añadir widget"), style = m(20.sp, 600, Color.White))
            }
            if (hub.placed.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(tr("Mantén pulsado un widget para moverlo o quitarlo."), style = m(16.sp, 500, Gray))
            }
        }
    } else {
        val controls = listOf(
            Triple(Icons.Rounded.ArrowUpward, tr("Subir")) { hub.move(-1) },
            Triple(Icons.Rounded.ArrowDownward, tr("Bajar")) { hub.move(1) },
            Triple(Icons.Rounded.SwapHoriz, tr("Ancho")) { hub.toggleWidth() },
            Triple(Icons.Rounded.UnfoldLess, tr("Encoger")) { hub.resize(-1) },
            Triple(Icons.Rounded.UnfoldMore, tr("Estirar")) { hub.resize(1) },
            Triple(Icons.Rounded.Delete, tr("Quitar")) { hub.remove() },
            Triple(Icons.Rounded.Check, tr("Listo")) { hub.selected = null },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(if (landscape) 10.dp else 8.dp)) {
            controls.forEach { (icon, label, act) ->
                Column(
                    Modifier.width(70.dp).clip(RoundedCornerShape(16.dp)).widgetClick(onClickLabel = label, onClick = act).padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.size(54.dp).border(2.dp, accent, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(icon, null, Modifier.size(28.dp), tint = Color.White)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(label, style = m(14.sp, 700, Color.White), maxLines = 1)
                }
            }
        }
    }
}

/** Los widgets colocados, en columnas: dos en vertical y cuatro en horizontal (uno ancho ocupa dos). */
@Composable
private fun WidgetsPage(state: HomeState, hub: WidgetHub, landscape: Boolean) {
    val list = hub.placed.toList()
    val scroll = rememberScrollState()
    LifecycleStartEffect(hub) {
        hub.listen(true)
        onStopOrDispose { hub.listen(false) }
    }
    DisposableEffect(hub) { onDispose { hub.clearViews() } }
    val added = hub.added
    LaunchedEffect(added) {
        if (added == 0) return@LaunchedEffect
        delay(120)
        scroll.animateScrollTo(scroll.maxValue)
    }
    if (list.isEmpty()) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(tr("Aquí van tus widgets: los de otras apps y uno del tiempo propio."), style = m(20.sp, 600), textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            BlackButton(tr("Añadir widget")) { hub.choosing = true }
        }
        return
    }
    // Tocar fuera de los widgets suelta el elegido (sin semántica de botón: no tapa a los widgets).
    Box(Modifier.fillMaxSize().pointerInput(hub) { detectTapGestures { hub.selected = null } }) {
        Box(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Layout({ list.forEach { w -> key(w.id) { WidgetBox(state, hub, w) } } }, Modifier.padding(bottom = 12.dp)) { items, c ->
                val lanes = if (landscape) 4 else 2
                val gap = WIDGET_GAP.roundToPx()
                val laneW = (c.maxWidth - gap * (lanes - 1)) / lanes
                val heights = IntArray(lanes)
                val spots = items.mapIndexed { i, item ->
                    val w = list[i]
                    val span = if (w.half) 1 else 2
                    val h = (WIDGET_ROW * w.rows - WIDGET_GAP).roundToPx()
                    val start = (0..lanes - span step span).minBy { st -> (st until st + span).maxOf { heights[it] } }
                    val y = (start until start + span).maxOf { heights[it] }
                    val placeable = item.measure(Constraints.fixed(laneW * span + gap * (span - 1), h))
                    for (l in start until start + span) heights[l] = y + h + gap
                    Triple(placeable, start * (laneW + gap), y)
                }
                layout(c.maxWidth, (heights.max() - gap).coerceAtLeast(0)) { spots.forEach { (p, x, y) -> p.place(x, y) } }
            }
        }
    }
}

@Composable
private fun WidgetBox(state: HomeState, hub: WidgetHub, w: PlacedWidget) {
    val shape = RoundedCornerShape(18.dp)
    val chosen = hub.selected == w.id
    Box(if (chosen) Modifier.border(4.dp, Ink, shape).padding(4.dp) else Modifier) {
        if (w.id == WEATHER_WIDGET) {
            val open = LocalOpenTab.current
            WeatherWidget(
                state,
                Modifier.fillMaxSize().clip(shape).pointerInput(hub) {
                    detectTapGestures(onLongPress = { hub.selected = WEATHER_WIDGET }) { if (hub.selected != null) hub.selected = null else open(PliegueTab.TIEMPO) }
                }.semantics(mergeDescendants = true) {
                    contentDescription = tr("Widget del tiempo")
                    onClick(tr("Abrir el tiempo")) { open(PliegueTab.TIEMPO); true }
                    onLongClick(tr("Mover o quitar")) { hub.selected = WEATHER_WIDGET; true }
                },
            )
        } else {
            hub.Host(w.id, Modifier.fillMaxSize().clip(shape))
        }
    }
}

/** El widget del tiempo propio: el cielo de fondo y, si cabe, los próximos días; alterna las dos ciudades. */
@Composable
private fun WeatherWidget(state: HomeState, modifier: Modifier) = BoxWithConstraints(modifier) {
    val turn = LocalPlaceTurn.current
    val (place, weather, _) = shown(state, turn)
    val d = (weather as? WeatherUi.Ready)?.data
    val gray = d != null && d.code > 2
    val sky = when {
        d?.isDay == false -> if (gray) listOf(Color(0xFF1B2433), Color(0xFF46546B)) else listOf(Color(0xFF0D1A3F), Color(0xFF3A5190))
        gray -> listOf(Color(0xFF4C6580), Color(0xFF8CA4BA))
        else -> listOf(Color(0xFF2573DA), Color(0xFF74B4F4))
    }
    val top by animateColorAsState(sky[0], tween(640), label = "cielo arriba")
    val bottom by animateColorAsState(sky[1], tween(640), label = "cielo abajo")
    val w = maxWidth
    val h = maxHeight
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top, bottom))))
    Box(Modifier.fillMaxSize().graphicsLayer { alpha = turn.alpha() }.padding(horizontal = 20.dp, vertical = 16.dp)) {
        if (d == null) {
            Text(
                when (weather) {
                    WeatherUi.NotSet -> tr("Elige tu ciudad en Ajustes")
                    is WeatherUi.Error -> tr("Sin datos del tiempo")
                    else -> tr("Cargando el tiempo…")
                },
                style = m(18.sp, 700, Color.White), modifier = Modifier.align(Alignment.Center), textAlign = TextAlign.Center,
            )
            return@Box
        }
        val name = place?.name ?: d.place
        val desc = weatherText(d.code)
        val range = "${d.max}° / ${d.min}°"
        val wide = w > 300.dp
        when {
            h < 150.dp -> Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Text("${d.temperature}°", style = m(if (h < 100.dp) 34.sp else 48.sp, 300, Color.White))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(name, style = m(17.sp, 700, Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (wide || h >= 100.dp) Text("$desc  $range", style = m(14.sp, 500, Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(weatherIcon(d.code, d.isDay), null, Modifier.size(if (h < 100.dp) 36.dp else 48.dp), tint = Color.White)
            }
            wide -> Column(Modifier.fillMaxSize()) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(name, style = m(18.sp, 700, Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${d.temperature}°", style = m(64.sp, 300, Color.White))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Icon(weatherIcon(d.code, d.isDay), null, Modifier.size(52.dp), tint = Color.White)
                        Spacer(Modifier.height(6.dp))
                        Text(desc, style = m(16.sp, 500, Color.White), maxLines = 1)
                        Text(range, style = m(16.sp, 600, Color.White))
                    }
                }
                val days = d.daily.drop(1).take(if (w > 560.dp) 6 else 5)
                if (h >= 220.dp && days.isNotEmpty()) {
                    Spacer(Modifier.weight(1f))
                    Row(Modifier.fillMaxWidth()) {
                        days.forEach { day ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(day.date.format(DateTimeFormatter.ofPattern("EEE", locale)).noAbbrevDots().replaceFirstChar { it.titlecase(locale) }, style = m(14.sp, 500, Color.White.copy(alpha = 0.9f)))
                                Icon(weatherIcon(day.code, true), null, Modifier.padding(vertical = 4.dp).size(30.dp), tint = Color.White)
                                Text("${day.max}° / ${day.min}°", style = m(14.sp, 700, Color.White), maxLines = 1)
                            }
                        }
                    }
                }
            }
            else -> Column(Modifier.fillMaxSize()) {
                Text(name, style = m(17.sp, 700, Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${d.temperature}°", style = m(56.sp, 300, Color.White), modifier = Modifier.weight(1f))
                    Icon(weatherIcon(d.code, d.isDay), null, Modifier.size(52.dp), tint = Color.White)
                }
                Spacer(Modifier.weight(1f))
                Text(desc, style = m(15.sp, 500, Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(range, style = m(15.sp, 700, Color.White))
            }
        }
    }
}

/** Elegir un widget: primero la app y después el widget. El del tiempo propio va el primero. */
@Composable
private fun WidgetPicker(state: HomeState, hub: WidgetHub, landscape: Boolean) {
    var source by remember { mutableStateOf<WidgetSource?>(null) }
    val close = { if (source != null) source = null else hub.choosing = false }
    BackHandler(onBack = close)
    val sources by produceState<List<WidgetSource>?>(null, hub, state.apps) { value = hub.sources(state.apps) }
    val noRipple = remember { MutableInteractionSource() }
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable(noRipple, null) { hub.choosing = false },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.fillMaxWidth(if (landscape) 0.82f else 0.92f).fillMaxHeight(if (landscape) 0.9f else 0.84f)
                .clip(RoundedCornerShape(32.dp)).background(Black).clickable(noRipple, null) {}.padding(28.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (source != null) {
                    Box(Modifier.size(52.dp).clip(CircleShape).widgetClick(onClickLabel = tr("Volver a las apps")) { source = null }, contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Volver a las apps"), Modifier.size(30.dp), tint = Color.White)
                    }
                    Spacer(Modifier.width(10.dp))
                }
                Column(Modifier.weight(1f)) {
                    Title(tr("ELIGE"), if (source == null) tr("UNA APP") else tr("UN WIDGET"), 32.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(source?.label ?: tr("Apps que ofrecen widgets"), style = m(16.sp, 500, Gray))
                }
                Box(Modifier.size(52.dp).clip(CircleShape).widgetClick(onClickLabel = tr("Cerrar")) { hub.choosing = false }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Close, tr("Cerrar"), Modifier.size(30.dp), tint = Color.White)
                }
            }
            Spacer(Modifier.height(22.dp))
            val chosen = source
            if (chosen == null) {
                LazyVerticalGrid(GridCells.Adaptive(112.dp), Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    item(key = "tiempo") {
                        PickerCell(tr("Tiempo"), tr("Poner el widget del tiempo"), hub::addWeather) {
                            Icon(Icons.Rounded.Cloud, null, Modifier.size(40.dp), tint = Color.White)
                        }
                    }
                    items(sources.orEmpty(), key = { it.packageName }) { src ->
                        PickerCell(src.label, tr("Widgets de %s", src.label), { source = src }) {
                            val app = src.app
                            if (app != null) AppGlyph(app, 74.dp, Color.White, uniform = true)
                            else Icon(Icons.Rounded.Widgets, null, Modifier.size(36.dp), tint = Color.White)
                        }
                    }
                }
                if (sources?.isEmpty() == true) Text(tr("Ninguna app instalada ofrece widgets."), style = m(16.sp, 500, Gray))
            } else {
                LazyVerticalGrid(GridCells.Adaptive(if (landscape) 420.dp else 330.dp), Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(chosen.options, key = { it.key }) { option ->
                        val preview by produceState<ImageBitmap?>(null, option) { value = hub.preview(option) }
                        Row(
                            Modifier.height(110.dp).clip(RoundedCornerShape(16.dp)).background(Card).widgetClick(onClickLabel = tr("Poner %s", option.label)) { hub.add(option) },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.width(150.dp).fillMaxHeight().background(Color(0xFF242424)).padding(10.dp), contentAlignment = Alignment.Center) {
                                val img = preview
                                val app = chosen.app
                                when {
                                    img != null -> Image(img, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                                    app != null -> AppGlyph(app, 60.dp, Color.White, uniform = true)
                                    else -> Icon(Icons.Rounded.Widgets, null, Modifier.size(36.dp), tint = Color.White)
                                }
                            }
                            Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
                                Text(option.label.ifBlank { chosen.label }, style = m(17.sp, 700), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${option.cols} × ${option.rows}", style = m(15.sp, 500, Ink.copy(alpha = 0.7f)))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerCell(label: String, action: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(18.dp)).widgetClick(onClickLabel = action, onClick = onClick).padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(74.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF242424)), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.height(6.dp))
        Text(label, style = m(14.sp, 600, Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 4.dp))
    }
}

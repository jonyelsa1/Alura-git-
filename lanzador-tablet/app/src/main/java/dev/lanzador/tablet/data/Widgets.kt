package dev.lanzador.tablet.data

import android.app.Activity
import android.app.ActivityOptions
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.os.SystemClock
import android.util.SizeF
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.ViewConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.edit
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.Collator
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.roundToInt

/** Un widget puesto en la página: a todo el ancho o a la mitad ([half]), con [rows] medias filas de alto. */
data class PlacedWidget(val id: Int, val half: Boolean, val rows: Int)

/** El widget del tiempo lo dibuja el propio launcher (el de Xiaomi solo existe dentro de su pantalla de inicio). */
const val WEATHER_WIDGET = -1

/** Un widget que ofrece una app, con su tamaño en celdas. */
class WidgetOption(val key: String, val label: String, val cols: Int, val rows: Int, internal val info: AppWidgetProviderInfo? = null)

/** App que ofrece widgets. [app] falta en las que no tienen icono en el cajón. */
class WidgetSource(val packageName: String, val label: String, val app: AppEntry?, val options: List<WidgetOption>)

/** Los widgets de la página de widgets de Pliegue; la lógica es la del móvil. */
abstract class WidgetHub {
    val placed = mutableStateListOf<PlacedWidget>()
    /** El que se ha mantenido pulsado, para moverlo o quitarlo. */
    var selected by mutableStateOf<Int?>(null)
    /** Selector abierto; se cierra solo al terminar de añadir. */
    var choosing by mutableStateOf(false)
    /** Cambia al añadir uno, para que la página baje hasta él. */
    var added by mutableIntStateOf(0)
        private set

    protected abstract fun save()
    abstract suspend fun sources(apps: List<AppEntry>): List<WidgetSource>
    open suspend fun preview(option: WidgetOption): ImageBitmap? = null
    /** Empieza a añadir: permiso del sistema, ajustes del propio widget y colocarlo. */
    abstract fun add(option: WidgetOption)
    /** Solo escucha con la página delante. */
    open fun listen(on: Boolean) {}
    open fun clearViews() {}
    protected open fun deleteId(id: Int) {}

    @Composable
    abstract fun Host(id: Int, modifier: Modifier)

    protected fun place(w: PlacedWidget) {
        placed.add(w)
        save()
        added++
        choosing = false
    }

    fun addWeather() {
        if (placed.none { it.id == WEATHER_WIDGET }) {
            placed.add(PlacedWidget(WEATHER_WIDGET, half = false, rows = 4))
            save()
        }
        added++
        choosing = false
    }

    private fun change(f: (PlacedWidget) -> PlacedWidget) {
        val i = placed.indexOfFirst { it.id == selected }
        if (i >= 0) { placed[i] = f(placed[i]); save() }
    }

    fun move(delta: Int) {
        val i = placed.indexOfFirst { it.id == selected }
        if (i < 0 || i + delta !in placed.indices) return
        placed.add(i + delta, placed.removeAt(i))
        save()
    }

    fun toggleWidth() = change { it.copy(half = !it.half) }

    fun resize(delta: Int) = change { it.copy(rows = (it.rows + delta).coerceIn(1, 12)) }

    fun remove() {
        val id = selected ?: return
        selected = null
        placed.removeAll { it.id == id }
        save()
        if (id >= 0) deleteId(id)
    }

    protected fun encode() = placed.joinToString(";") { "${it.id},${if (it.half) 1 else 0},${it.rows}" }

    protected fun decode(raw: String?) = raw?.split(";")?.mapNotNull { s ->
        val v = s.split(",").mapNotNull { it.toIntOrNull() }
        if (v.size == 3) PlacedWidget(v[0], v[1] == 1, v[2]) else null
    }.orEmpty()

    companion object {
        /** Tamaño en celdas, como en el móvil: 86 dp de ancho y 100 de alto por celda. */
        fun cells(requested: Int, minDp: Float, cell: Float): Int =
            if (requested > 0) requested else ceil((minDp + 10f) / cell).toInt().coerceAtLeast(1)

        /** Al ponerlo: medio ancho si ocupa dos columnas o menos; dos medias filas por celda. */
        fun placedFor(id: Int, option: WidgetOption) = PlacedWidget(id, option.cols <= 2, option.rows * 2)
    }
}

/** Sin Android detrás: vistas previas y pruebas. [content] dibuja los widgets de otras apps. */
class MemoryWidgets(
    initial: List<PlacedWidget> = emptyList(),
    private val fake: List<WidgetSource> = emptyList(),
    private val content: @Composable (Int, Modifier) -> Unit = { _, _ -> },
) : WidgetHub() {
    private var nextId = 100

    init { placed.addAll(initial) }

    override fun save() {}
    override suspend fun sources(apps: List<AppEntry>) = fake
    override fun add(option: WidgetOption) = place(placedFor(nextId++, option))

    @Composable
    override fun Host(id: Int, modifier: Modifier) = content(id, modifier)
}

val LocalWidgetHub = staticCompositionLocalOf<WidgetHub?> { null }

/** Los widgets de verdad: AppWidgetHost propio, permiso de enlace y pantalla de ajustes de cada widget. */
class AndroidWidgets(private val activity: Activity) : WidgetHub() {
    private val app = activity.applicationContext
    private val manager = AppWidgetManager.getInstance(app)
    private val host = AppHost(app)
    private val prefs = app.getSharedPreferences("lanzador_widgets", Context.MODE_PRIVATE)
    private var pending: Pair<Int, AppWidgetProviderInfo>? = null

    private inner class AppHost(c: Context) : AppWidgetHost(c, HOST_ID) {
        override fun onCreateView(c: Context, id: Int, info: AppWidgetProviderInfo?): AppWidgetHostView = HoldView(c)
        override fun onAppWidgetRemoved(id: Int) {
            placed.removeAll { it.id == id }
            save()
        }
        public override fun clearViews() = super.clearViews()
    }

    init {
        placed.addAll(decode(prefs.getString("widgets", null)))
        // Lo que Android ya no conoce sobra aquí, y lo que se quedó a medio añadir sobra allí.
        runCatching {
            val alive = host.appWidgetIds.toSet()
            if (placed.removeAll { it.id >= 0 && it.id !in alive }) save()
            (alive - placed.map { it.id }.toSet()).forEach(host::deleteAppWidgetId)
        }
    }

    override fun save() = prefs.edit { putString("widgets", encode()) }

    override fun listen(on: Boolean) {
        runCatching { if (on) host.startListening() else host.stopListening() }
    }

    override fun clearViews() = host.clearViews()

    override fun deleteId(id: Int) = host.deleteAppWidgetId(id)

    @Composable
    override fun Host(id: Int, modifier: Modifier) {
        AndroidView({ ctx -> host.createView(ctx, id, manager.getAppWidgetInfo(id)) }, modifier)
    }

    override suspend fun sources(apps: List<AppEntry>): List<WidgetSource> = withContext(Dispatchers.IO) {
        val pm = app.packageManager
        val density = app.resources.displayMetrics.density
        runCatching { manager.getInstalledProvidersForProfile(Process.myUserHandle()) }.getOrDefault(emptyList())
            .filter {
                it.widgetCategory and AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN != 0 &&
                    it.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_HIDE_FROM_PICKER == 0
            }
            .groupBy { it.provider.packageName }
            .map { (pkg, list) ->
                val entry = apps.firstOrNull { it.packageName == pkg }
                val label = entry?.label ?: runCatching { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)
                WidgetSource(
                    pkg, label, entry,
                    list.map { w ->
                        val cols = (if (Build.VERSION.SDK_INT >= 31) w.targetCellWidth else 0).let { cells(it, w.minWidth / density, 86f) }.coerceAtMost(4)
                        val rows = (if (Build.VERSION.SDK_INT >= 31) w.targetCellHeight else 0).let { cells(it, w.minHeight / density, 100f) }.coerceAtMost(5)
                        WidgetOption(w.provider.flattenToString(), runCatching { w.loadLabel(pm) }.getOrNull().orEmpty(), cols, rows, w)
                    },
                )
            }
            .sortedWith(compareBy(Collator.getInstance()) { it.label })
    }

    override suspend fun preview(option: WidgetOption): ImageBitmap? = withContext(Dispatchers.IO) {
        val w = option.info ?: return@withContext null
        runCatching {
            w.loadPreviewImage(app, 0)?.let { d ->
                val iw = d.intrinsicWidth.coerceAtLeast(1)
                val ih = d.intrinsicHeight.coerceAtLeast(1)
                val k = minOf(1f, 480f / iw, 320f / ih)
                d.toBitmap((iw * k).roundToInt().coerceAtLeast(1), (ih * k).roundToInt().coerceAtLeast(1)).asImageBitmap()
            }
        }.getOrNull()
    }

    override fun add(option: WidgetOption) {
        val w = option.info ?: return
        drop()
        val id = host.allocateAppWidgetId()
        pending = id to w
        if (runCatching { manager.bindAppWidgetIdIfAllowed(id, w.profile, w.provider, null) }.getOrDefault(false)) return configure()
        val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, w.provider)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, w.profile)
        runCatching {
            @Suppress("DEPRECATION")
            activity.startActivityForResult(intent, REQUEST_BIND)
        }.onFailure { drop() }
    }

    private fun configure() {
        val (id, w) = pending ?: return
        val optional = AppWidgetProviderInfo.WIDGET_FEATURE_RECONFIGURABLE or AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL
        if (w.configure == null || w.widgetFeatures and optional == optional) return finish()
        val options = if (Build.VERSION.SDK_INT >= 34) {
            @Suppress("DEPRECATION")
            ActivityOptions.makeBasic().setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED).toBundle()
        } else null
        runCatching { host.startAppWidgetConfigureActivityForResult(activity, id, 0, REQUEST_CONFIGURE, options) }.onFailure { finish() }
    }

    /** Lo llama MainActivity.onActivityResult. */
    fun onResult(requestCode: Int, ok: Boolean) {
        if (requestCode != REQUEST_BIND && requestCode != REQUEST_CONFIGURE) return
        if (!ok) drop() else if (requestCode == REQUEST_BIND) configure() else finish()
    }

    private fun finish() {
        val (id, w) = pending ?: return
        pending = null
        val density = app.resources.displayMetrics.density
        val cols = (if (Build.VERSION.SDK_INT >= 31) w.targetCellWidth else 0).let { cells(it, w.minWidth / density, 86f) }.coerceAtMost(4)
        val rows = (if (Build.VERSION.SDK_INT >= 31) w.targetCellHeight else 0).let { cells(it, w.minHeight / density, 100f) }.coerceAtMost(5)
        place(PlacedWidget(id, cols <= 2, rows * 2))
    }

    private fun drop() {
        pending?.let { host.deleteAppWidgetId(it.first) }
        pending = null
    }

    /** Le dice al widget cuánto mide, solo si ha cambiado. */
    private fun measure(id: Int, width: Float, height: Float) {
        val a = width.roundToInt()
        val h = height.roundToInt()
        runCatching {
            val o = manager.getAppWidgetOptions(id)
            if (o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) == a && o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT) == h) return
            manager.updateAppWidgetOptions(id, Bundle().apply {
                putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, a)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, a)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, h)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, h)
                if (Build.VERSION.SDK_INT >= 31) putParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES, arrayListOf(SizeF(width, height)))
            })
        }
    }

    /** Mantener pulsado lo selecciona, aunque el widget tenga botones o listas dentro. */
    private inner class HoldView(c: Context) : AppWidgetHostView(c) {
        private var x0 = 0f
        private var y0 = 0f
        private var swallowing = false
        private val slop = ViewConfiguration.get(c).scaledTouchSlop
        private val longPress = Runnable {
            swallowing = true
            val t = SystemClock.uptimeMillis()
            val e = MotionEvent.obtain(t, t, MotionEvent.ACTION_CANCEL, 0f, 0f, 0)
            super.dispatchTouchEvent(e)
            e.recycle()
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            selected = appWidgetId
        }

        /** Android vuelve a poner su margen cada vez que la app del widget se actualiza. */
        override fun setAppWidget(id: Int, info: AppWidgetProviderInfo?) {
            super.setAppWidget(id, info)
            setPadding(0, 0, 0, 0)
        }

        override fun dispatchTouchEvent(e: MotionEvent): Boolean {
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    swallowing = false
                    x0 = e.x
                    y0 = e.y
                    postDelayed(longPress, ViewConfiguration.getLongPressTimeout().toLong())
                }
                MotionEvent.ACTION_MOVE -> if (hypot(e.x - x0, e.y - y0) > slop) removeCallbacks(longPress)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_DOWN -> removeCallbacks(longPress)
            }
            if (!swallowing) super.dispatchTouchEvent(e)
            return true
        }

        override fun onDetachedFromWindow() {
            removeCallbacks(longPress)
            super.onDetachedFromWindow()
        }

        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
            super.onSizeChanged(w, h, oldw, oldh)
            val d = resources.displayMetrics.density
            if (w > 0 && h > 0) post { measure(appWidgetId, w / d, h / d) }
        }
    }

    private companion object {
        const val HOST_ID = 7421
        const val REQUEST_BIND = 71
        const val REQUEST_CONFIGURE = 72
    }
}

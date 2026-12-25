package dev.lanzador.tablet

import dev.lanzador.tablet.data.I18n
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.lanzador.tablet.data.FocusTimer
import dev.lanzador.tablet.data.AppRepository
import dev.lanzador.tablet.data.BatteryState
import dev.lanzador.tablet.data.CalendarSource
import dev.lanzador.tablet.data.CalendarUi
import dev.lanzador.tablet.data.DeviceSource
import dev.lanzador.tablet.data.DeviceToggles
import dev.lanzador.tablet.data.LauncherPrefs
import dev.lanzador.tablet.data.NotificationHub
import dev.lanzador.tablet.data.PhotoSource
import dev.lanzador.tablet.data.PhotoUi
import dev.lanzador.tablet.data.AutoLocation
import dev.lanzador.tablet.data.WeatherClient
import dev.lanzador.tablet.data.WeatherNow
import dev.lanzador.tablet.data.WeatherPlace
import dev.lanzador.tablet.data.WeatherUi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val app get() = getApplication<Application>()

    val repository = AppRepository(application)
    val prefs = LauncherPrefs.get(application)

    private val _weather = MutableStateFlow<WeatherUi>(WeatherUi.NotSet)
    val weather: StateFlow<WeatherUi> = _weather.asStateFlow()

    private val _locationAllowed = MutableStateFlow(false)
    val locationAllowed: StateFlow<Boolean> = _locationAllowed.asStateFlow()

    private val _weather2 = MutableStateFlow<WeatherUi>(WeatherUi.NotSet)
    val weather2: StateFlow<WeatherUi> = _weather2.asStateFlow()
    private var weather2Job: kotlinx.coroutines.Job? = null
    private var lastWeather2At = 0L

    private val _battery = MutableStateFlow<BatteryState?>(null)
    val battery: StateFlow<BatteryState?> = _battery.asStateFlow()

    private val _nextAlarm = MutableStateFlow<Long?>(null)
    val nextAlarm: StateFlow<Long?> = _nextAlarm.asStateFlow()

    private val _darkText = MutableStateFlow(false)
    val darkTextOnWallpaper: StateFlow<Boolean> = _darkText.asStateFlow()

    private val _homePresses = MutableStateFlow(0)
    val homePresses: StateFlow<Int> = _homePresses.asStateFlow()

    private val _calendar = MutableStateFlow<CalendarUi>(CalendarUi.NoPermission)
    val calendar: StateFlow<CalendarUi> = _calendar.asStateFlow()

    private val _photos = MutableStateFlow<PhotoUi>(PhotoUi.NoPermission)
    val photos: StateFlow<PhotoUi> = _photos.asStateFlow()

    private val _deviceInfo = MutableStateFlow(dev.lanzador.tablet.data.DeviceInfo())
    val deviceInfo: StateFlow<dev.lanzador.tablet.data.DeviceInfo> = _deviceInfo.asStateFlow()

    private val _device = MutableStateFlow(DeviceToggles())
    val device: StateFlow<DeviceToggles> = _device.asStateFlow()

    private val _notificationAccess = MutableStateFlow(false)
    val notificationAccess: StateFlow<Boolean> = _notificationAccess.asStateFlow()

    /** Cambia cada día a medianoche para la rotación diaria de estilos. */
    private val _today = MutableStateFlow(LocalDate.now())
    val today: StateFlow<LocalDate> = _today.asStateFlow()

    private var weatherJob: Job? = null
    private var lastWeatherAt = 0L
    private var photosDay: LocalDate? = null
    private var torchOn = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_BATTERY_CHANGED -> _battery.value = BatteryState.from(intent)
                AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED -> refreshAlarm()
                Intent.ACTION_DATE_CHANGED -> _today.value = LocalDate.now()
                else -> refreshDevice()
            }
        }
    }

    private val wallpaperListener = WallpaperManager.OnColorsChangedListener { colors, which ->
        if (which and WallpaperManager.FLAG_SYSTEM != 0) updateWallpaperHint(colors)
    }

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            torchOn = enabled
            refreshDevice()
        }
    }

    /**
     * Al volver la conexión (o tenerla ya comprobada) se recarga lo que falló o caducó.
     * Tras reiniciar, la primera petición suele salir antes de que haya red.
     */
    private val network = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(net: Network, caps: NetworkCapabilities) {
            if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) {
                viewModelScope.launch {
                    refreshWeather(force = false)
                    refreshSecondWeather(force = false)
                }
            }
        }
    }

    init {
        repository.start()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
        }
        ContextCompat.registerReceiver(application, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
            ?.let { _battery.value = BatteryState.from(it) }
        runCatching {
            application.getSystemService(CameraManager::class.java)
                .registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        }
        runCatching {
            val wm = WallpaperManager.getInstance(application)
            wm.addOnColorsChangedListener(wallpaperListener, Handler(Looper.getMainLooper()))
            updateWallpaperHint(wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM))
        }

        runCatching { application.getSystemService(ConnectivityManager::class.java).registerDefaultNetworkCallback(network) }
        viewModelScope.launch { repository.apps.collect { prefs.applyDefaultsIfNeeded(it) } }
        refreshWeather(force = true)
        viewModelScope.launch {
            prefs.settings.map { it.weatherPlace }.distinctUntilChanged().drop(1).collect { refreshWeather(force = true) }
        }
        viewModelScope.launch {
            prefs.settings.map { it.secondPlace }.distinctUntilChanged().drop(1).collect { refreshSecondWeather(force = true) }
        }
        onResume()
    }

    fun onResume() {
        _today.value = LocalDate.now()
        prefs.refreshLaunches()
        FocusTimer.sync(app)
        refreshAlarm()
        refreshWeather(force = false)
        refreshSecondWeather(force = false)
        refreshDevice()
        refreshCalendar()
        refreshPhotos(force = false)
        _notificationAccess.value = NotificationHub.hasAccess(app)
    }

    fun onHomePressed() {
        _homePresses.value += 1
    }

    fun refreshCalendar() {
        viewModelScope.launch { _calendar.value = CalendarSource.load(app) }
    }

    fun refreshPhotos(force: Boolean) {
        val day = LocalDate.now()
        if (!force && photosDay == day && _photos.value !is PhotoUi.NoPermission) return
        viewModelScope.launch {
            _photos.value = PhotoSource.load(app)
            photosDay = day
        }
    }

    fun refreshDevice() {
        _device.value = DeviceSource.read(app, torchOn)
        _deviceInfo.value = DeviceSource.info(app)
    }

    fun toggleTorch() {
        val id = DeviceSource.torchCameraId(app) ?: return
        runCatching { app.getSystemService(CameraManager::class.java).setTorchMode(id, !torchOn) }
    }

    fun refreshWeather(force: Boolean) {
        val settings = prefs.settings.value
        val manual = settings.weatherPlace
        val auto = manual == null && AutoLocation.allowed(app)
        _locationAllowed.value = AutoLocation.allowed(app)
        val known = manual ?: settings.autoPlace.takeIf { auto }
        if (known == null && !auto) {
            weatherJob?.cancel()
            _weather.value = WeatherUi.NotSet
            return
        }
        val fresh = SystemClock.elapsedRealtime() - lastWeatherAt < WEATHER_TTL_MS
        val shown = _weather.value
        if (!force && (weatherJob?.isActive == true || fresh && shown is WeatherUi.Ready && shown.data.place == known?.name)) return
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            var place = known
            val previous = (_weather.value as? WeatherUi.Ready)?.takeIf { it.data.place == place?.name }
            if (previous == null) _weather.value = WeatherUi.Loading(place?.name.orEmpty())
            if (auto) {
                // La ciudad escrita a mano manda; sin ella, la de la ubicación aproximada.
                val found = AutoLocation.find(app, settings.autoPlace, dev.lanzador.tablet.data.I18n.locale)
                if (found != null && found != settings.autoPlace) prefs.updateSettings { it.copy(autoPlace = found) }
                place = found ?: place
            }
            if (place == null) {
                _weather.value = WeatherUi.Error("", noLocation = true)
                return@launch
            }
            _weather.value = fetch(place)?.let { WeatherUi.Ready(it).also { lastWeatherAt = SystemClock.elapsedRealtime() } }
                ?: previous?.takeIf { it.data.place == place.name } ?: WeatherUi.Error(place.name)
        }
    }

    /** Hasta tres intentos (la red puede tardar unos segundos en responder tras encender la tablet). */
    private suspend fun fetch(place: WeatherPlace): WeatherNow? {
        repeat(3) { n ->
            if (n > 0) kotlinx.coroutines.delay(1_500L * n)
            try {
                return WeatherClient.current(place)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
        return null
    }

    /** El tiempo del segundo lugar, con la misma caducidad que el principal. */
    fun refreshSecondWeather(force: Boolean) {
        val place = prefs.settings.value.secondPlace
        if (place == null) {
            weather2Job?.cancel()
            _weather2.value = WeatherUi.NotSet
            return
        }
        val fresh = SystemClock.elapsedRealtime() - lastWeather2At < WEATHER_TTL_MS
        val shown = _weather2.value
        if (!force && (weather2Job?.isActive == true || fresh && shown is WeatherUi.Ready && shown.data.place == place.name)) return
        weather2Job?.cancel()
        weather2Job = viewModelScope.launch {
            val previous = (_weather2.value as? WeatherUi.Ready)?.takeIf { it.data.place == place.name }
            if (previous == null) _weather2.value = WeatherUi.Loading(place.name)
            _weather2.value = fetch(place)?.let { WeatherUi.Ready(it).also { lastWeather2At = SystemClock.elapsedRealtime() } }
                ?: previous ?: WeatherUi.Error(place.name)
        }
    }

    private fun refreshAlarm() {
        _nextAlarm.value = app.getSystemService(AlarmManager::class.java)?.nextAlarmClock?.triggerTime
    }

    private fun updateWallpaperHint(colors: WallpaperColors?) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || colors == null) return
        _darkText.value = colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT != 0
    }

    override fun onCleared() {
        repository.stop()
        runCatching { app.unregisterReceiver(receiver) }
        runCatching { app.getSystemService(CameraManager::class.java).unregisterTorchCallback(torchCallback) }
        runCatching { WallpaperManager.getInstance(app).removeOnColorsChangedListener(wallpaperListener) }
        runCatching { app.getSystemService(ConnectivityManager::class.java).unregisterNetworkCallback(network) }
    }

    private companion object {
        const val WEATHER_TTL_MS = 20 * 60 * 1000L
    }
}

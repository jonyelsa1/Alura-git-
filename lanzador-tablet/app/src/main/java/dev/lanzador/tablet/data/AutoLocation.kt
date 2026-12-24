package dev.lanzador.tablet.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.roundToInt

/**
 * Población automática por ubicación aproximada, como en el móvil: primero la última
 * posición que ya conoce la tablet (con ubicación aproximada Android puede tardar
 * minutos en dar una nueva) y, si es vieja, se pide otra. Dos decimales (~1 km).
 */
object AutoLocation {

    fun allowed(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    fun enabled(context: Context): Boolean =
        runCatching { context.getSystemService(LocationManager::class.java).isLocationEnabled }.getOrDefault(false)

    /** El lugar donde está la tablet, o nulo si no se sabe. [previous] da el nombre si no se ha movido. */
    suspend fun find(context: Context, previous: WeatherPlace?, locale: Locale): WeatherPlace? {
        if (!allowed(context)) return null
        val lm = context.getSystemService(LocationManager::class.java) ?: return null
        val last = lastKnown(lm)
        val ageMin = last?.let { (SystemClock.elapsedRealtimeNanos() - it.elapsedRealtimeNanos) / 60_000_000_000L }
        val loc = if (ageMin == null || ageMin > 30) current(context, lm) ?: last else last
        loc ?: return null
        val lat = (loc.latitude * 100).roundToInt() / 100.0
        val lon = (loc.longitude * 100).roundToInt() / 100.0
        if (previous != null && previous.latitude == lat && previous.longitude == lon && previous.name.isNotBlank()) return previous
        val address = withContext(Dispatchers.IO) {
            runCatching {
                @Suppress("DEPRECATION")
                Geocoder(context, locale).getFromLocation(lat, lon, 1)?.firstOrNull()
            }.getOrNull()
        }
        val name = address?.locality ?: address?.subAdminArea ?: address?.adminArea
            ?: previous?.name?.takeIf { previous.latitude == lat && previous.longitude == lon }
            ?: "%.2f, %.2f".format(Locale.US, lat, lon)
        val detail = listOfNotNull(address?.adminArea, address?.countryName).filter { it.isNotBlank() && it != name }.joinToString(", ")
        return WeatherPlace(name, detail, lat, lon)
    }

    private fun lastKnown(lm: LocationManager): Location? =
        runCatching { lm.getProviders(true) }.getOrDefault(emptyList())
            .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.elapsedRealtimeNanos }

    /** Pregunta a la vez a las vías de red y se queda con la primera que conteste (30 s como mucho). */
    private suspend fun current(context: Context, lm: LocationManager): Location? {
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= 31) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
        }.filter { runCatching { it in lm.allProviders && lm.isProviderEnabled(it) }.getOrDefault(false) }
        if (providers.isEmpty()) return null
        return withTimeoutOrNull(30_000) {
            channelFlow { for (p in providers) launch { one(context, lm, p)?.let { send(it) } } }.firstOrNull()
        }
    }

    private suspend fun one(context: Context, lm: LocationManager, provider: String): Location? =
        if (Build.VERSION.SDK_INT >= 30) {
            suspendCancellableCoroutine { c ->
                val signal = CancellationSignal()
                c.invokeOnCancellation { signal.cancel() }
                try {
                    lm.getCurrentLocation(provider, signal, context.mainExecutor) { if (c.isActive) c.resume(it) }
                } catch (_: SecurityException) {
                    c.resume(null)
                } catch (_: IllegalArgumentException) {
                    c.resume(null)
                }
            }
        } else {
            callbackFlow {
                val listener = android.location.LocationListener { trySend(it) }
                try {
                    @Suppress("DEPRECATION")
                    lm.requestSingleUpdate(provider, listener, context.mainLooper)
                } catch (_: Exception) {
                    close()
                }
                awaitClose { lm.removeUpdates(listener) }
            }.firstOrNull()
        }
}

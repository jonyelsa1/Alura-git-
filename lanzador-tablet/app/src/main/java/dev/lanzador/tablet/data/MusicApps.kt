package dev.lanzador.tablet.data

import android.content.pm.ApplicationInfo

/**
 * Busca la app de música sin depender de la «app de música predeterminada»
 * de Android: Tidal, Spotify y otras no se declaran así, y entonces el botón
 * no encontraba nada.
 */
object MusicApps {

    /** Paquetes conocidos, de más a menos probable. */
    val KNOWN = listOf(
        "com.aspiro.tidal", // TIDAL
        "com.spotify.music",
        "com.google.android.apps.youtube.music",
        "com.amazon.mp3",
        "deezer.android.app",
        "com.apple.android.music",
        "com.soundcloud.android",
        "com.maxmpz.audioplayer", // Poweramp
        "com.miui.player",
        "com.sec.android.app.music",
        "com.google.android.music",
        "com.android.music",
        "org.videolan.vlc",
    )

    fun packageOf(key: String): String = key.substringBefore('/')

    /** La elegida por el usuario; si no, la primera conocida instalada; si no, la primera que se declara de audio. */
    fun pick(apps: List<AppEntry>, savedKey: String?): AppEntry? {
        if (savedKey != null) apps.firstOrNull { it.key == savedKey }?.let { return it }
        val byPackage = apps.associateBy { it.packageName }
        return KNOWN.firstNotNullOfOrNull { byPackage[it] }
            ?: apps.firstOrNull { it.category == ApplicationInfo.CATEGORY_AUDIO }
    }
}

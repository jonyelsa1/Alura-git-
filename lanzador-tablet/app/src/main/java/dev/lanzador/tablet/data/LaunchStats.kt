package dev.lanzador.tablet.data

import kotlin.math.pow

/**
 * Aperturas de una app desde el lanzador. Los puntos pierden la mitad de su valor cada semana:
 * al abrirla, puntos = puntos · 0,5^(tiempo desde la última / 7 días) + 1.
 */
data class LaunchStat(val points: Double, val lastAt: Long) {
    fun scoreAt(now: Long): Double = points * 0.5.pow((now - lastAt).coerceAtLeast(0) / WEEK_MS.toDouble())

    fun openedAt(now: Long) = LaunchStat(scoreAt(now) + 1.0, now)

    companion object {
        const val WEEK_MS = 7L * 24 * 60 * 60 * 1000

        /** Apps que se recuerdan como mucho; se olvidan las de menos puntos. */
        const val MAX_APPS = 80
    }
}

/** Una línea por app: clave, puntos y última apertura, separados por tabuladores. */
internal fun encodeLaunches(stats: Map<String, LaunchStat>): String =
    stats.entries.joinToString("\n") { "${it.key}\t${it.value.points}\t${it.value.lastAt}" }

internal fun decodeLaunches(lines: List<String>): Map<String, LaunchStat> =
    lines.mapNotNull { line ->
        val parts = line.split('\t')
        if (parts.size < 3) return@mapNotNull null
        val points = parts[parts.size - 2].toDoubleOrNull() ?: return@mapNotNull null
        val at = parts[parts.size - 1].toLongOrNull() ?: return@mapNotNull null
        parts.dropLast(2).joinToString("\t") to LaunchStat(points, at)
    }.toMap()

/**
 * Primera fila del cajón: [slots] huecos, la primera mitad (redondeando hacia arriba) para las más usadas
 * y el resto para las últimas abiertas que no estén ya. Ninguna sale dos veces. Las de [home] (ya están en
 * la pantalla de inicio) solo entran si sobran huecos. Sin nada contado, la fila queda vacía.
 */
fun quickRow(apps: List<AppEntry>, stats: Map<String, LaunchStat>, home: Set<String>, slots: Int, now: Long): List<AppEntry> {
    if (slots <= 0 || stats.isEmpty()) return emptyList()
    val counted = apps.filter { it.key in stats }
    if (counted.isEmpty()) return emptyList()
    val byScore = counted.sortedByDescending { stats.getValue(it.key).scoreAt(now) }
    val byRecent = counted.sortedByDescending { stats.getValue(it.key).lastAt }
    val row = LinkedHashMap<String, AppEntry>()
    fun fill(from: List<AppEntry>, until: Int) {
        for (app in from) {
            if (row.size >= until) return
            row.putIfAbsent(app.key, app)
        }
    }
    fill(byScore.filter { it.key !in home }, (slots + 1) / 2)
    fill(byRecent.filter { it.key !in home }, slots)
    fill(byScore.filter { it.key in home }, slots)
    return row.values.toList()
}

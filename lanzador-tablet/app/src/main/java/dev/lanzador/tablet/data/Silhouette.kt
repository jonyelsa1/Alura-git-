package dev.lanzador.tablet.data

import android.graphics.Bitmap
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Convierte un icono a color en una silueta blanca, para las apps que no traen
 * la capa monocroma de Android 13. Si el icono tiene fondo propio, se toma el
 * color del fondo y se queda solo lo que se distingue de él.
 */
object Silhouette {

    fun from(bitmap: Bitmap): Bitmap? {
        val w = bitmap.width
        val h = bitmap.height
        val px = IntArray(w * h)
        bitmap.getPixels(px, 0, w, 0, 0, w, h)
        val out = make(px, w, h) ?: return null
        val box = bounds(out, w, h) ?: return null
        // Recorta al contenido y lo centra en un cuadrado con margen, para que
        // todas las siluetas ocupen lo mismo.
        val side = (max(box[2] - box[0], box[3] - box[1]) * 1.08f).toInt().coerceAtLeast(1)
        val square = IntArray(side * side)
        val ox = (side - (box[2] - box[0])) / 2
        val oy = (side - (box[3] - box[1])) / 2
        for (y in box[1] until box[3]) for (x in box[0] until box[2]) {
            square[(y - box[1] + oy) * side + (x - box[0] + ox)] = out[y * w + x]
        }
        return Bitmap.createBitmap(square, side, side, Bitmap.Config.ARGB_8888)
    }

    /** Píxeles ARGB de entrada → píxeles blancos con la opacidad de la silueta. Nulo si queda vacía. */
    fun make(px: IntArray, w: Int, h: Int): IntArray? {
        val bg = background(px, w, h)
        val alpha = FloatArray(px.size)
        var covered = 0f
        for (i in px.indices) {
            val c = px[i]
            val a = (c ushr 24) / 255f
            if (a == 0f) continue
            val v = if (bg == null) a else a * smooth(0.10f, 0.28f, distance(c, bg))
            alpha[i] = v
            covered += v
        }
        if (covered < px.size * 0.01f) return null
        // Un bloque casi entero (foto o fondo con degradado): se usa el brillo.
        if (covered > px.size * 0.72f) {
            var sum = 0f
            var n = 0
            for (c in px) if ((c ushr 24) > 128) { sum += luminance(c); n++ }
            val mean = if (n == 0) 0.5f else sum / n
            for (i in px.indices) {
                val a = (px[i] ushr 24) / 255f
                alpha[i] = a * smooth(0.06f, 0.22f, luminance(px[i]) - mean)
            }
        }
        return IntArray(px.size) { i -> ((alpha[i] * 255f).toInt().coerceIn(0, 255) shl 24) or 0xFFFFFF }
    }

    /** Color del fondo del icono: el más repetido en un anillo cerca del borde, si es opaco. */
    private fun background(px: IntArray, w: Int, h: Int): Int? {
        val inset = (min(w, h) * 0.14f).toInt()
        val ring = ArrayList<Int>()
        for (x in inset until w - inset) { ring += px[inset * w + x]; ring += px[(h - 1 - inset) * w + x] }
        for (y in inset until h - inset) { ring += px[y * w + inset]; ring += px[y * w + w - 1 - inset] }
        val opaque = ring.filter { (it ushr 24) > 200 }
        if (ring.isEmpty() || opaque.size < ring.size * 0.6f) return null
        // Color más frecuente, agrupando en cubos de 32 niveles por canal.
        val groups = opaque.groupBy { ((it shr 19) and 0x1F) shl 10 or (((it shr 11) and 0x1F) shl 5) or ((it shr 3) and 0x1F) }
        val top = groups.maxBy { it.value.size }.value
        val r = top.map { (it shr 16) and 0xFF }.sorted()[top.size / 2]
        val g = top.map { (it shr 8) and 0xFF }.sorted()[top.size / 2]
        val b = top.map { it and 0xFF }.sorted()[top.size / 2]
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun bounds(px: IntArray, w: Int, h: Int): IntArray? {
        var x0 = w; var y0 = h; var x1 = -1; var y1 = -1
        for (y in 0 until h) for (x in 0 until w) {
            if ((px[y * w + x] ushr 24) > 24) {
                if (x < x0) x0 = x; if (x > x1) x1 = x
                if (y < y0) y0 = y; if (y > y1) y1 = y
            }
        }
        return if (x1 < 0) null else intArrayOf(x0, y0, x1 + 1, y1 + 1)
    }

    private fun distance(a: Int, b: Int): Float {
        val dr = ((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)
        val dg = ((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)
        val db = (a and 0xFF) - (b and 0xFF)
        return sqrt((dr * dr + dg * dg + db * db).toFloat()) / 441.7f
    }

    private fun luminance(c: Int): Float =
        (0.2126f * ((c shr 16) and 0xFF) + 0.7152f * ((c shr 8) and 0xFF) + 0.0722f * (c and 0xFF)) / 255f

    private fun smooth(e0: Float, e1: Float, x: Float): Float {
        val t = ((x - e0) / (e1 - e0)).coerceIn(0f, 1f)
        return t * t * (3 - 2 * t)
    }
}

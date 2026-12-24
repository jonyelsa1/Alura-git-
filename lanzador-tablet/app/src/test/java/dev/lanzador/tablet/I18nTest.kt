package dev.lanzador.tablet

import dev.lanzador.tablet.data.I18n
import dev.lanzador.tablet.data.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Cada texto que pasa por tr() tiene sus seis traducciones y los mismos huecos %s. */
class I18nTest {
    @After fun spanish() { I18n.lang = "es" }

    private fun unescape(s: String) = s.replace("\\n", "\n").replace("\\\"", "\"").replace("\\$", "$").replace("\\\\", "\\")

    private val keys: Set<String> by lazy {
        val call = Regex("""\btr\(\s*"((?:[^"\\]|\\.)*)"""")
        File("src/main/java").walk().filter { it.extension == "kt" && it.name != "I18n.kt" }
            .flatMap { f -> call.findAll(f.readText()).map { unescape(it.groupValues[1]) } }.toSet()
    }

    @Test
    fun todosLosTextosTienenTraduccion() {
        assertTrue("Se esperaban más de 200 textos y hay ${keys.size}", keys.size > 200)
        val missing = keys.filterNot { I18n.has(it) }
        assertTrue("Sin traducción: $missing", missing.isEmpty())
        assertTrue("Ningún texto puede llevar \$: ${keys.filter { '$' in it }}", keys.none { '$' in it })
    }

    @Test
    fun lasTraduccionesConservanLosHuecos() {
        val wrong = mutableListOf<String>()
        for (lang in I18n.LANGUAGES.map { it.first }) {
            I18n.lang = lang
            for (k in keys) {
                val t = tr(k)
                if (Regex("%s").findAll(t).count() != Regex("%s").findAll(k).count()) wrong += "$lang: $k → $t"
            }
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun cambiaDeIdiomaYRellenaLosHuecos() {
        I18n.lang = "en"
        assertEquals("Loading the weather for Madrid…", tr("Cargando el tiempo de %s…", "Madrid"))
        I18n.lang = "de"
        assertEquals("Wetter", tr("Tiempo"))
        I18n.lang = "es"
        assertEquals("Tiempo", tr("Tiempo"))
        // Un texto sin traducción se queda en español en vez de fallar.
        I18n.lang = "fr"
        assertEquals("Texto nuevo", tr("Texto nuevo"))
    }
}

package dev.lanzador.tablet

import dev.lanzador.tablet.data.I18n
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

/** Con Android en inglés, el idioma ya está puesto al acabar onCreate, antes del primer dibujo. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StartLanguageTest {
    @After fun spanish() { I18n.lang = "es"; Locale.setDefault(Locale.forLanguageTag("es-ES")) }

    @Test
    fun primerArranque_conAndroidEnIngles() {
        Locale.setDefault(Locale.US)
        I18n.lang = "es"
        Robolectric.buildActivity(MainActivity::class.java).create().use {
            assertEquals("en", I18n.lang)
        }
    }
}

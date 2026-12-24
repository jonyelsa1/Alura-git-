package dev.lanzador.tablet

import dev.lanzador.tablet.data.LauncherPrefs
import dev.lanzador.tablet.data.I18n
import dev.lanzador.tablet.data.tr
import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import androidx.compose.runtime.CompositionLocalProvider
import dev.lanzador.tablet.data.AndroidWidgets
import dev.lanzador.tablet.data.LocalWidgetHub
import dev.lanzador.tablet.data.PhotoSource
import dev.lanzador.tablet.data.WallpaperMode
import dev.lanzador.tablet.ui.LauncherRoot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    /** Página de widgets de Pliegue. */
    private val widgets by lazy { AndroidWidgets(this) }

    private val calendarPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.refreshCalendar()
    }

    private val photosPermission = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        viewModel.refreshPhotos(force = true)
    }

    private val locationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.refreshWeather(force = true)
    }

    private val notificationsPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) saveWallpaper(uri)
    }

    private val pickAvatar = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) saveProfilePhoto(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        // Android pone un velo detrás de los botones para que se vean; el launcher no lo necesita.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.isNavigationBarContrastEnforced = false
        // El idioma, antes del primer dibujo: si se fija durante él, la primera pantalla mezcla idiomas.
        // Se repite en cada creación para seguir a Android cuando cambia su idioma.
        I18n.lang = I18n.resolve(LauncherPrefs.get(this).settings.value.language)
        setContent { CompositionLocalProvider(LocalWidgetHub provides widgets) { LauncherRoot(viewModel) } }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    @Deprecated("Los widgets usan startActivityForResult de AppWidgetHost")
    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        widgets.onResult(requestCode, resultCode == RESULT_OK)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Pulsar «Inicio» estando ya en el launcher cierra el cajón y los paneles.
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) viewModel.onHomePressed()
    }

    fun requestCalendar() = calendarPermission.launch(Manifest.permission.READ_CALENDAR)

    fun requestLocation() = locationPermission.launch(Manifest.permission.ACCESS_COARSE_LOCATION)

    fun requestPhotos() = photosPermission.launch(PhotoSource.permissions)

    /** El aviso del temporizador necesita permiso de notificaciones (Android 13+). Se pide una vez. */
    fun requestNotificationsOnce() {
        if (Build.VERSION.SDK_INT < 33) return
        val sp = getSharedPreferences("lanzador_permisos", MODE_PRIVATE)
        if (sp.getBoolean("post_notifications_asked", false)) return
        sp.edit { putBoolean("post_notifications_asked", true) }
        notificationsPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    fun pickWallpaper() = pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))

    fun pickProfilePhoto() = pickAvatar.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))

    /** Foto del estilo Pliegue: se guarda recortada en cuadrado de 512 px dentro de la app. */
    private fun saveProfilePhoto(uri: Uri) {
        lifecycleScope.launch {
            val path = withContext(Dispatchers.IO) {
                runCatching {
                    val source = android.graphics.ImageDecoder.createSource(contentResolver, uri)
                    val bmp = android.graphics.ImageDecoder.decodeBitmap(source) { d, info, _ ->
                        d.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                        val scale = 512f / minOf(info.size.width, info.size.height)
                        if (scale < 1f) d.setTargetSize((info.size.width * scale).toInt(), (info.size.height * scale).toInt())
                    }
                    val side = minOf(bmp.width, bmp.height)
                    val square = android.graphics.Bitmap.createBitmap(bmp, (bmp.width - side) / 2, (bmp.height - side) / 2, side, side)
                    filesDir.listFiles { f -> f.name.startsWith("perfil_") }?.forEach { it.delete() }
                    val file = File(filesDir, "perfil_${System.currentTimeMillis()}.jpg")
                    file.outputStream().use { square.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, it) }
                    file.absolutePath
                }.getOrNull()
            }
            if (path == null) Toast.makeText(this@MainActivity, tr("No se pudo usar esa foto"), Toast.LENGTH_SHORT).show()
            else viewModel.prefs.updateSettings { it.copy(userPhoto = path) }
        }
    }

    /** Copia la foto elegida dentro de la app (el permiso del selector es temporal). */
    private fun saveWallpaper(uri: Uri) {
        lifecycleScope.launch {
            val path = withContext(Dispatchers.IO) {
                runCatching {
                    filesDir.listFiles { f -> f.name.startsWith("fondo_") }?.forEach { it.delete() }
                    val file = File(filesDir, "fondo_${System.currentTimeMillis()}.jpg")
                    contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { input.copyTo(it) } }
                    file.absolutePath
                }.getOrNull()
            }
            if (path == null) {
                Toast.makeText(this@MainActivity, tr("No se pudo usar esa foto"), Toast.LENGTH_SHORT).show()
            } else {
                viewModel.prefs.updateSettings { it.copy(wallpaperMode = WallpaperMode.PHOTO, wallpaperPhoto = path) }
            }
        }
    }
}

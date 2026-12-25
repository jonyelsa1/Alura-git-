package dev.lanzador.tablet.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Idioma del launcher. Los textos se escriben en español en el código y [tr] los cambia
 * al idioma elegido; leer [lang] desde Compose hace que la pantalla se redibuje al cambiarlo.
 */
object I18n {
    /** Los siete del móvil, en su orden. */
    val LANGUAGES = listOf(
        "en" to "English", "id" to "Indonesia", "es" to "Español", "pt" to "Português",
        "it" to "Italiano", "fr" to "Français", "de" to "Deutsch",
    )

    var lang by mutableStateOf("es")

    val locale: Locale get() = Locale.forLanguageTag(lang)

    /** El de Android si es uno de los siete; si no, inglés. Android aún llama «in» al indonesio. */
    fun system(): String {
        val l = Locale.getDefault().language.let { if (it == "in") "id" else it }
        return if (LANGUAGES.any { it.first == l }) l else "en"
    }

    /** [setting] nulo sigue a Android. */
    fun resolve(setting: String?): String = setting?.takeIf { s -> LANGUAGES.any { it.first == s } } ?: system()

    internal fun lookup(es: String, lang: String): String? {
        val i = ORDER.indexOf(lang)
        return if (i < 0) null else TABLE[es]?.getOrNull(i)
    }

    /** Para la prueba que comprueba que no falta ninguna traducción. */
    internal fun has(es: String) = TABLE[es]?.size == ORDER.size

    private val ORDER = listOf("en", "id", "pt", "it", "fr", "de")
    private val TABLE: Map<String, List<String>> = HashMap<String, List<String>>(512).apply {
        pliegue(); calendar(); music(); weather(); widgets(); settings(); common()
    }
}

/** El texto en el idioma elegido; los %s se rellenan con [args]. */
fun tr(es: String, vararg args: Any?): String {
    val lang = I18n.lang
    val text = if (lang == "es") es else I18n.lookup(es, lang) ?: es
    return if (args.isEmpty()) text else String.format(I18n.locale, text, *args)
}

private fun HashMap<String, List<String>>.t(es: String, en: String, id: String, pt: String, it: String, fr: String, de: String) {
    put(es, listOf(en, id, pt, it, fr, de))
}

private fun HashMap<String, List<String>>.pliegue() {
    t("Inicio", "Home", "Beranda", "Início", "Home", "Accueil", "Start")
    t("Calendario", "Calendar", "Kalender", "Calendário", "Calendario", "Agenda", "Kalender")
    t("Música", "Music", "Musik", "Música", "Musica", "Musique", "Musik")
    t("Tiempo", "Weather", "Cuaca", "Tempo", "Meteo", "Météo", "Wetter")
    t("Widgets", "Widgets", "Widget", "Widgets", "Widget", "Widgets", "Widgets")
    t("HOLA", "HELLO", "HALO", "OLÁ", "CIAO", "SALUT", "HALLO")
    t("CALENDARIO", "CALENDAR", "KALENDER", "CALENDÁRIO", "CALENDARIO", "AGENDA", "KALENDER")
    t("Y EVENTOS", "& EVENTS", "& ACARA", "E EVENTOS", "ED EVENTI", "& ÉVÉNEMENTS", "& TERMINE")
    t("SONANDO", "NOW", "SEDANG", "TOCANDO", "IN", "LECTURE", "JETZT")
    t("AHORA", "PLAYING", "DIPUTAR", "AGORA", "RIPRODUZIONE", "EN COURS", "LÄUFT")
    t("PREVISIÓN", "WEATHER", "PRAKIRAAN", "PREVISÃO", "PREVISIONI", "PRÉVISIONS", "WETTER")
    t("DEL TIEMPO", "FORECAST", "CUACA", "DO TEMPO", "METEO", "MÉTÉO", "VORHERSAGE")
    t("TUS", "YOUR", "WIDGET", "SEUS", "I TUOI", "VOS", "DEINE")
    t("WIDGETS", "WIDGETS", "ANDA", "WIDGETS", "WIDGET", "WIDGETS", "WIDGETS")
    t("ELIGE", "CHOOSE", "PILIH", "ESCOLHA", "SCEGLI", "CHOISIR", "WÄHLE")
    t("UNA APP", "AN APP", "APLIKASI", "UM APP", "UN'APP", "UNE APPLI", "EINE APP")
    t("UN WIDGET", "A WIDGET", "WIDGET", "UM WIDGET", "UN WIDGET", "UN WIDGET", "EIN WIDGET")
    t("TU APP", "YOUR MUSIC", "APLIKASI", "SEU APP", "LA TUA APP", "VOTRE APPLI", "DEINE")
    t("DE MÚSICA", "APP", "MUSIK", "DE MÚSICA", "DI MUSICA", "DE MUSIQUE", "MUSIK-APP")
    t("AJUSTES DEL TEMA", "THEME SETTINGS", "PENGATURAN TEMA", "AJUSTES DO TEMA", "IMPOSTAZIONI TEMA", "RÉGLAGES DU THÈME", "DESIGN")
    t("IDIOMA", "LANGUAGE", "BAHASA", "IDIOMA", "LINGUA", "LANGUE", "SPRACHE")
    t("Buenos días", "Good morning", "Selamat pagi", "Bom dia", "Buongiorno", "Bonjour", "Guten Morgen")
    t("Buenas tardes", "Good afternoon", "Selamat siang", "Boa tarde", "Buon pomeriggio", "Bon après-midi", "Guten Tag")
    t("Buenas noches", "Good evening", "Selamat malam", "Boa noite", "Buonasera", "Bonsoir", "Guten Abend")
    t("Ver alarmas", "View alarms", "Lihat alarm", "Ver alarmes", "Vedi sveglie", "Voir les alarmes", "Wecker ansehen")
    t("Abrir el reloj", "Open the clock", "Buka jam", "Abrir o relógio", "Apri l'orologio", "Ouvrir l'horloge", "Uhr öffnen")
    t("Editar tu perfil", "Edit your profile", "Ubah profil Anda", "Editar seu perfil", "Modifica il tuo profilo", "Modifier votre profil", "Profil bearbeiten")
    t("Tu nombre", "Your name", "Nama Anda", "Seu nome", "Il tuo nome", "Votre nom", "Dein Name")
    t("Elige tu ciudad", "Choose your city", "Pilih kota Anda", "Escolha sua cidade", "Scegli la tua città", "Choisissez votre ville", "Wähle deine Stadt")
    t("Ajustes del tema", "Theme settings", "Pengaturan tema", "Ajustes do tema", "Impostazioni tema", "Réglages du thème", "Design-Einstellungen")
    t("Fondo %s", "%s background", "Latar %s", "Fundo %s", "Sfondo %s", "Fond %s", "Hintergrund %s")
    t("Mandarina", "Tangerine", "Jeruk", "Tangerina", "Mandarino", "Mandarine", "Mandarine")
    t("Fucsia", "Fuchsia", "Fuchsia", "Fúcsia", "Fucsia", "Fuchsia", "Fuchsia")
    t("Verde", "Green", "Hijau", "Verde", "Verde", "Vert", "Grün")
    t("Turquesa", "Turquoise", "Toska", "Turquesa", "Turchese", "Turquoise", "Türkis")
    t("Violeta", "Violet", "Ungu", "Violeta", "Viola", "Violet", "Violett")
    t("Rojo", "Red", "Merah", "Vermelho", "Rosso", "Rouge", "Rot")
    t("Azul", "Blue", "Biru", "Azul", "Blu", "Bleu", "Blau")
    t("Naranja", "Orange", "Oranye", "Laranja", "Arancione", "Orange", "Orange")
    t("Barra apagada", "Navbar off", "Navbar mati", "Barra desligada", "Barra spenta", "Barre désactivée", "Leiste aus")
    t("Barra encendida", "Navbar on", "Navbar aktif", "Barra ligada", "Barra accesa", "Barre activée", "Leiste an")
    t("Toca para activar", "Tap to enable", "Ketuk untuk mengaktifkan", "Toque para ativar", "Tocca per attivare", "Touchez pour activer", "Zum Aktivieren tippen")
    t("Toca para quitar", "Tap to disable", "Ketuk untuk mematikan", "Toque para desativar", "Tocca per disattivare", "Touchez pour désactiver", "Zum Ausschalten tippen")
    t("Gestos encendidos", "Gestures on", "Gestur aktif", "Gestos ligados", "Gesti accesi", "Gestes activés", "Gesten an")
    t("Gestos apagados", "Gestures off", "Gestur mati", "Gestos desligados", "Gesti spenti", "Gestes désactivés", "Gesten aus")
    t("Otro estilo", "Another style", "Gaya lain", "Outro estilo", "Altro stile", "Autre style", "Anderer Stil")
    t("Más ajustes", "More settings", "Pengaturan lain", "Mais ajustes", "Altre impostazioni", "Plus de réglages", "Weitere Einstellungen")
    t("Info de la tablet", "Tablet info", "Info tablet", "Info do tablet", "Info del tablet", "Infos tablette", "Tablet-Info")
    t("Modelo", "Model", "Model", "Modelo", "Modello", "Modèle", "Modell")
    t("Versión de Android", "Android version", "Versi Android", "Versão do Android", "Versione Android", "Version Android", "Android-Version")
    t("Almacenamiento", "Storage", "Penyimpanan", "Armazenamento", "Memoria", "Stockage", "Speicher")
    t("Batería", "Battery", "Baterai", "Bateria", "Batteria", "Batterie", "Akku")
    t("cargando", "charging", "mengisi daya", "carregando", "in carica", "en charge", "lädt")
    t("Abrir %s en Ajustes", "Open %s in Settings", "Buka %s di Setelan", "Abrir %s nas Configurações", "Apri %s nelle Impostazioni", "Ouvrir %s dans les Paramètres", "%s in den Einstellungen öffnen")
    t("Todas las apps", "All apps", "Semua aplikasi", "Todos os apps", "Tutte le app", "Toutes les applis", "Alle Apps")
    t("Elegir app para este cuadro", "Choose an app for this tile", "Pilih aplikasi untuk kotak ini", "Escolher app para este quadro", "Scegli l'app per questo riquadro", "Choisir une appli pour cette case", "App für diese Kachel wählen")
    t("Cuadro %s", "Tile %s", "Kotak %s", "Quadro %s", "Riquadro %s", "Case %s", "Kachel %s")
    t("ahora: %s", "now: %s", "sekarang: %s", "agora: %s", "ora: %s", "actuelle : %s", "jetzt: %s")
    t("vacío", "empty", "kosong", "vazio", "vuoto", "vide", "leer")
    t("Se abre al tocar el disco", "Opens when you tap the record", "Terbuka saat piringan diketuk", "Abre ao tocar no disco", "Si apre toccando il disco", "S'ouvre en touchant le disque", "Öffnet sich beim Tippen auf die Platte")
    t("Buscar en %s apps", "Search %s apps", "Cari di %s aplikasi", "Buscar em %s apps", "Cerca tra %s app", "Rechercher parmi %s applis", "In %s Apps suchen")
    t("Poner %s", "Use %s", "Pasang %s", "Colocar %s", "Metti %s", "Placer %s", "%s einsetzen")
    t("Cerrar", "Close", "Tutup", "Fechar", "Chiudi", "Fermer", "Schließen")
}

private fun HashMap<String, List<String>>.calendar() {
    t("Hoy", "Today", "Hari ini", "Hoje", "Oggi", "Aujourd'hui", "Heute")
    t("Mañana", "Tomorrow", "Besok", "Amanhã", "Domani", "Demain", "Morgen")
    t("Ayer", "Yesterday", "Kemarin", "Ontem", "Ieri", "Hier", "Gestern")
    t("Hoy es", "Today is", "Hari ini", "Hoje é", "Oggi è", "Aujourd'hui", "Heute ist")
    t("EEEE d 'de' MMMM", "EEEE, MMMM d", "EEEE, d MMMM", "EEEE, d 'de' MMMM", "EEEE d MMMM", "EEEE d MMMM", "EEEE, d. MMMM")
    t("EEEE, d MMMM yyyy", "EEEE, MMMM d, yyyy", "EEEE, d MMMM yyyy", "EEEE, d 'de' MMMM 'de' yyyy", "EEEE d MMMM yyyy", "EEEE d MMMM yyyy", "EEEE, d. MMMM yyyy")
    t("EEEE, d MMM yyyy", "EEEE, MMM d, yyyy", "EEEE, d MMM yyyy", "EEEE, d MMM yyyy", "EEEE d MMM yyyy", "EEEE d MMM yyyy", "EEEE, d. MMM yyyy")
    t("Permite el calendario para ver aquí tu primer evento.", "Allow calendar access to see your first event here.", "Izinkan kalender untuk melihat acara pertama Anda di sini.", "Permita o calendário para ver aqui seu primeiro evento.", "Consenti il calendario per vedere qui il tuo primo evento.", "Autorisez l'agenda pour voir ici votre premier événement.", "Erlaube den Kalender, um hier deinen ersten Termin zu sehen.")
    t("Nada en el calendario hoy ni mañana.", "Nothing on the calendar today or tomorrow.", "Tidak ada acara hari ini maupun besok.", "Nada no calendário hoje nem amanhã.", "Niente in calendario oggi né domani.", "Rien dans l'agenda aujourd'hui ni demain.", "Heute und morgen nichts im Kalender.")
    t("Abrir el evento", "Open the event", "Buka acara", "Abrir o evento", "Apri l'evento", "Ouvrir l'événement", "Termin öffnen")
    t("Primer evento", "First event", "Acara pertama", "Primeiro evento", "Primo evento", "Premier événement", "Erster Termin")
    t("Día anterior con eventos", "Previous day with events", "Hari sebelumnya yang ada acara", "Dia anterior com eventos", "Giorno precedente con eventi", "Jour précédent avec événements", "Vorheriger Tag mit Terminen")
    t("Siguiente día con eventos", "Next day with events", "Hari berikutnya yang ada acara", "Próximo dia com eventos", "Giorno successivo con eventi", "Jour suivant avec événements", "Nächster Tag mit Terminen")
    t("Abrir el calendario", "Open the calendar", "Buka kalender", "Abrir o calendário", "Apri il calendario", "Ouvrir l'agenda", "Kalender öffnen")
    t("Mes anterior", "Previous month", "Bulan sebelumnya", "Mês anterior", "Mese precedente", "Mois précédent", "Vorheriger Monat")
    t("Mes siguiente", "Next month", "Bulan berikutnya", "Próximo mês", "Mese successivo", "Mois suivant", "Nächster Monat")
    t("Ver %s", "View %s", "Lihat %s", "Ver %s", "Vedi %s", "Voir %s", "%s ansehen")
    t("Próximos eventos", "Upcoming events", "Acara berikutnya", "Próximos eventos", "Prossimi eventi", "À venir", "Nächste Termine")
    t("Tus próximos eventos aparecerán aquí.", "Your upcoming events will appear here.", "Acara Anda berikutnya akan muncul di sini.", "Seus próximos eventos aparecerão aqui.", "I tuoi prossimi eventi compariranno qui.", "Vos prochains événements s'afficheront ici.", "Deine nächsten Termine erscheinen hier.")
    t("Permitir calendario", "Allow calendar", "Izinkan kalender", "Permitir calendário", "Consenti calendario", "Autoriser l'agenda", "Kalender erlauben")
    t("No hay eventos próximos.", "No upcoming events.", "Tidak ada acara mendatang.", "Não há próximos eventos.", "Nessun evento in arrivo.", "Aucun événement à venir.", "Keine anstehenden Termine.")
    t("Volver a próximos eventos", "Back to upcoming events", "Kembali ke acara berikutnya", "Voltar aos próximos eventos", "Torna ai prossimi eventi", "Retour aux événements à venir", "Zurück zu den nächsten Terminen")
    t("Nada en el calendario ese día.", "Nothing on the calendar that day.", "Tidak ada acara di hari itu.", "Nada no calendário nesse dia.", "Niente in calendario quel giorno.", "Rien dans l'agenda ce jour-là.", "An diesem Tag nichts im Kalender.")
    t("Abrir en Calendario", "Open in Calendar", "Buka di Kalender", "Abrir no Calendário", "Apri in Calendario", "Ouvrir dans l'Agenda", "Im Kalender öffnen")
    t("y %s más · Abrir en Calendario", "and %s more · Open in Calendar", "dan %s lainnya · Buka di Kalender", "e mais %s · Abrir no Calendário", "e altri %s · Apri in Calendario", "et %s de plus · Ouvrir dans l'Agenda", "und %s weitere · Im Kalender öffnen")
    t("Todo el día", "All day", "Sepanjang hari", "Dia inteiro", "Tutto il giorno", "Toute la journée", "Ganztägig")
    t("ahora", "now", "sekarang", "agora", "ora", "maintenant", "jetzt")
    t("en %s min", "in %s min", "%s mnt lagi", "em %s min", "tra %s min", "dans %s min", "in %s Min.")
    t("en %s h", "in %s h", "%s jam lagi", "em %s h", "tra %s h", "dans %s h", "in %s Std.")
    t("en %s h %s min", "in %s h %s min", "%s jam %s mnt lagi", "em %s h %s min", "tra %s h %s min", "dans %s h %s min", "in %s Std. %s Min.")
    t("(Sin título)", "(No title)", "(Tanpa judul)", "(Sem título)", "(Senza titolo)", "(Sans titre)", "(Ohne Titel)")
}

private fun HashMap<String, List<String>>.music() {
    t("Nada sonando", "Nothing playing", "Tidak ada musik", "Nada tocando", "Nessun brano", "Aucune lecture", "Keine Wiedergabe")
    t("Artista", "Artist", "Artis", "Artista", "Artista", "Artiste", "Künstler")
    t("Álbum", "Album", "Album", "Álbum", "Album", "Album", "Album")
    t("App", "App", "Aplikasi", "App", "App", "Appli", "App")
    t("Quitar una estrella", "Remove a star", "Kurangi satu bintang", "Tirar uma estrela", "Togli una stella", "Retirer une étoile", "Einen Stern entfernen")
    t("Añadir una estrella", "Add a star", "Tambah satu bintang", "Adicionar uma estrela", "Aggiungi una stella", "Ajouter une étoile", "Einen Stern hinzufügen")
    t("%s de 5 estrellas", "%s of 5 stars", "%s dari 5 bintang", "%s de 5 estrelas", "%s su 5 stelle", "%s sur 5 étoiles", "%s von 5 Sternen")
    t("A continuación", "Next up", "Berikutnya", "A seguir", "A seguire", "À suivre", "Als Nächstes")
    t("Activa el acceso a notificaciones para ver qué suena.", "Turn on notification access to see what's playing.", "Aktifkan akses notifikasi untuk melihat yang sedang diputar.", "Ative o acesso às notificações para ver o que está tocando.", "Attiva l'accesso alle notifiche per vedere cosa suona.", "Activez l'accès aux notifications pour voir ce qui joue.", "Aktiviere den Benachrichtigungszugriff, um zu sehen, was läuft.")
    t("Pon música en cualquier app y saldrá aquí.", "Play music in any app and it will show up here.", "Putar musik di aplikasi apa pun dan akan muncul di sini.", "Toque música em qualquer app e ela aparecerá aqui.", "Metti musica in qualsiasi app e comparirà qui.", "Lancez de la musique dans n'importe quelle appli et elle s'affichera ici.", "Spiel Musik in einer beliebigen App ab, dann erscheint sie hier.")
    t("Toca el disco para abrir %s.", "Tap the record to open %s.", "Ketuk piringan untuk membuka %s.", "Toque no disco para abrir %s.", "Tocca il disco per aprire %s.", "Touchez le disque pour ouvrir %s.", "Tippe auf die Platte, um %s zu öffnen.")
    t("tu app de música", "your music app", "aplikasi musik Anda", "seu app de música", "la tua app di musica", "votre appli de musique", "deine Musik-App")
    t("Abrir la app de música", "Open the music app", "Buka aplikasi musik", "Abrir o app de música", "Apri l'app di musica", "Ouvrir l'appli de musique", "Musik-App öffnen")
    t("Reproducir o pausar", "Play or pause", "Putar atau jeda", "Tocar ou pausar", "Riproduci o metti in pausa", "Lecture ou pause", "Abspielen oder pausieren")
    t("Pausa", "Pause", "Jeda", "Pausar", "Pausa", "Pause", "Pause")
    t("Reproducir", "Play", "Putar", "Tocar", "Riproduci", "Lecture", "Abspielen")
    t("Bajar el volumen", "Volume down", "Kecilkan volume", "Diminuir o volume", "Abbassa il volume", "Baisser le volume", "Leiser")
    t("Anterior", "Previous", "Sebelumnya", "Anterior", "Precedente", "Précédent", "Zurück")
    t("Siguiente", "Next", "Berikutnya", "Próxima", "Successivo", "Suivant", "Weiter")
    t("Subir el volumen", "Volume up", "Besarkan volume", "Aumentar o volume", "Alza il volume", "Monter le volume", "Lauter")
    t(
        "Para ver lo que suena, activa el acceso a notificaciones. Los botones ya mandan en la app que suena.",
        "To see what's playing, turn on notification access. The buttons already control the app that's playing.",
        "Untuk melihat yang sedang diputar, aktifkan akses notifikasi. Tombol sudah mengendalikan aplikasi yang sedang memutar.",
        "Para ver o que está tocando, ative o acesso às notificações. Os botões já controlam o app que está tocando.",
        "Per vedere cosa suona, attiva l'accesso alle notifiche. I pulsanti comandano già l'app che sta suonando.",
        "Pour voir ce qui joue, activez l'accès aux notifications. Les boutons pilotent déjà l'appli en cours de lecture.",
        "Um zu sehen, was läuft, aktiviere den Benachrichtigungszugriff. Die Tasten steuern schon die App, die gerade spielt.",
    )
    t("Pon música en cualquier app y aparecerá aquí.", "Play music in any app and it will appear here.", "Putar musik di aplikasi apa pun dan akan tampil di sini.", "Toque música em qualquer app e ela vai aparecer aqui.", "Metti musica in qualsiasi app e apparirà qui.", "Lancez de la musique dans n'importe quelle appli et elle apparaîtra ici.", "Spiel Musik in einer beliebigen App ab, dann taucht sie hier auf.")
    t(
        "La versión ligera no puede ver qué suena, pero los botones mandan en la app que suena. Toca el disco para abrir tu app de música.",
        "The light version can't see what's playing, but the buttons control the app that's playing. Tap the record to open your music app.",
        "Versi ringan tidak bisa melihat yang sedang diputar, tetapi tombol mengendalikan aplikasi yang memutar. Ketuk piringan untuk membuka aplikasi musik Anda.",
        "A versão leve não consegue ver o que está tocando, mas os botões controlam o app que está tocando. Toque no disco para abrir seu app de música.",
        "La versione leggera non vede cosa suona, ma i pulsanti comandano l'app che sta suonando. Tocca il disco per aprire la tua app di musica.",
        "La version légère ne voit pas ce qui joue, mais les boutons pilotent l'appli en cours de lecture. Touchez le disque pour ouvrir votre appli de musique.",
        "Die leichte Version sieht nicht, was läuft, aber die Tasten steuern die App, die gerade spielt. Tippe auf die Platte, um deine Musik-App zu öffnen.",
    )
    t("Activar acceso", "Turn on access", "Aktifkan akses", "Ativar acesso", "Attiva accesso", "Activer l'accès", "Zugriff aktivieren")
    t("Elegir app de música", "Choose music app", "Pilih aplikasi musik", "Escolher app de música", "Scegli app di musica", "Choisir l'appli de musique", "Musik-App wählen")
    t("Abrir %s", "Open %s", "Buka %s", "Abrir %s", "Apri %s", "Ouvrir %s", "%s öffnen")
    t("Cambiar", "Change", "Ganti", "Trocar", "Cambia", "Changer", "Ändern")
    t("Cambiar la app de música", "Change the music app", "Ganti aplikasi musik", "Trocar o app de música", "Cambia l'app di musica", "Changer l'appli de musique", "Musik-App ändern")
}

private fun HashMap<String, List<String>>.weather() {
    t("Actualizar el tiempo", "Refresh the weather", "Perbarui cuaca", "Atualizar o tempo", "Aggiorna il meteo", "Actualiser la météo", "Wetter aktualisieren")
    t("Sensación", "Feels like", "Terasa", "Sensação", "Percepita", "Ressenti", "Gefühlt")
    t("Ubicación de la tablet", "Tablet location", "Lokasi tablet", "Localização do tablet", "Posizione del tablet", "Position de la tablette", "Standort des Tablets")
    t("Ubicación de la tablet: %s", "Tablet location: %s", "Lokasi tablet: %s", "Localização do tablet: %s", "Posizione del tablet: %s", "Position de la tablette : %s", "Standort des Tablets: %s")
    t("Humedad", "Humidity", "Kelembapan", "Umidade", "Umidità", "Humidité", "Feuchte")
    t("Viento", "Wind", "Angin", "Vento", "Vento", "Vent", "Wind")
    t("Toca para elegir tu ciudad", "Tap to choose your city", "Ketuk untuk memilih kota Anda", "Toque para escolher sua cidade", "Tocca per scegliere la tua città", "Touchez pour choisir votre ville", "Tippe, um deine Stadt zu wählen")
    t("Buscando dónde estás…", "Finding where you are…", "Mencari lokasi Anda…", "Procurando onde você está…", "Cerco dove ti trovi…", "Recherche de votre position…", "Suche deinen Standort…")
    t("Cargando el tiempo de %s…", "Loading the weather for %s…", "Memuat cuaca %s…", "Carregando o tempo de %s…", "Carico il meteo di %s…", "Chargement de la météo de %s…", "Lade das Wetter für %s…")
    t("No encuentro tu ubicación · toca para reintentar", "Can't find your location · tap to retry", "Lokasi tidak ditemukan · ketuk untuk ulangi", "Não encontro sua localização · toque para tentar de novo", "Posizione non trovata · tocca per riprovare", "Position introuvable · touchez pour réessayer", "Standort nicht gefunden · zum Wiederholen tippen")
    t("Sin datos de %s · toca para reintentar", "No data for %s · tap to retry", "Tidak ada data untuk %s · ketuk untuk ulangi", "Sem dados de %s · toque para tentar de novo", "Nessun dato per %s · tocca per riprovare", "Pas de données pour %s · touchez pour réessayer", "Keine Daten für %s · zum Wiederholen tippen")
    t("Previsión del tiempo", "Weather forecast", "Prakiraan cuaca", "Previsão do tempo", "Previsioni meteo", "Prévisions météo", "Wettervorhersage")
    t("Sin datos de %s.", "No data for %s.", "Tidak ada data untuk %s.", "Sem dados de %s.", "Nessun dato per %s.", "Pas de données pour %s.", "Keine Daten für %s.")
    t("Cargando…", "Loading…", "Memuat…", "Carregando…", "Caricamento…", "Chargement…", "Wird geladen…")
    t("Elige tu ciudad o usa tu ubicación para ver la previsión.", "Choose your city or use your location to see the forecast.", "Pilih kota Anda atau gunakan lokasi Anda untuk melihat prakiraan.", "Escolha sua cidade ou use sua localização para ver a previsão.", "Scegli la tua città o usa la tua posizione per vedere le previsioni.", "Choisissez votre ville ou utilisez votre position pour voir les prévisions.", "Wähle deine Stadt oder nutze deinen Standort, um die Vorhersage zu sehen.")
    t("Cargando la previsión de %s…", "Loading the forecast for %s…", "Memuat prakiraan %s…", "Carregando a previsão de %s…", "Carico le previsioni di %s…", "Chargement des prévisions de %s…", "Lade die Vorhersage für %s…")
    t("No encuentro tu ubicación. Revisa que esté activada o elige tu ciudad.", "Can't find your location. Check that it's turned on or choose your city.", "Lokasi Anda tidak ditemukan. Pastikan lokasi aktif atau pilih kota Anda.", "Não encontro sua localização. Verifique se está ativada ou escolha sua cidade.", "Non trovo la tua posizione. Controlla che sia attiva o scegli la tua città.", "Position introuvable. Vérifiez qu'elle est activée ou choisissez votre ville.", "Standort nicht gefunden. Prüfe, ob er aktiviert ist, oder wähle deine Stadt.")
    t("No se pudo cargar la previsión de %s. Se volverá a intentar al haber conexión.", "Couldn't load the forecast for %s. It will try again when there's a connection.", "Gagal memuat prakiraan %s. Akan dicoba lagi saat ada koneksi.", "Não foi possível carregar a previsão de %s. Vai tentar de novo quando houver conexão.", "Impossibile caricare le previsioni di %s. Si riproverà quando c'è connessione.", "Impossible de charger les prévisions de %s. Nouvel essai dès que la connexion revient.", "Die Vorhersage für %s konnte nicht geladen werden. Neuer Versuch, sobald eine Verbindung besteht.")
    t("Elegir ciudad", "Choose city", "Pilih kota", "Escolher cidade", "Scegli città", "Choisir une ville", "Stadt wählen")
    t("Usar mi ubicación", "Use my location", "Gunakan lokasi saya", "Usar minha localização", "Usa la mia posizione", "Utiliser ma position", "Meinen Standort nutzen")
    t("Reintentar", "Retry", "Coba lagi", "Tentar de novo", "Riprova", "Réessayer", "Erneut versuchen")
    t("Máx %s°", "High %s°", "Maks %s°", "Máx %s°", "Max %s°", "Max %s°", "Max %s°")
    t("Mín %s°", "Low %s°", "Min %s°", "Mín %s°", "Min %s°", "Min %s°", "Min %s°")
    t("MAPAMUNDI", "WORLD MAP", "PETA DUNIA", "MAPA-MÚNDI", "MAPPA DEL MONDO", "CARTE DU MONDE", "WELTKARTE")
    t("Despejado", "Clear", "Cerah", "Céu limpo", "Sereno", "Dégagé", "Klar")
    t("Casi despejado", "Mostly clear", "Hampir cerah", "Quase limpo", "Quasi sereno", "Plutôt dégagé", "Überwiegend klar")
    t("Nubes y claros", "Partly cloudy", "Cerah berawan", "Parcialmente nublado", "Parzialmente nuvoloso", "Éclaircies", "Teilweise bewölkt")
    t("Nublado", "Cloudy", "Berawan", "Nublado", "Nuvoloso", "Nuageux", "Bewölkt")
    t("Niebla", "Fog", "Kabut", "Nevoeiro", "Nebbia", "Brouillard", "Nebel")
    t("Llovizna", "Drizzle", "Gerimis", "Chuvisco", "Pioviggine", "Bruine", "Nieselregen")
    t("Lluvia", "Rain", "Hujan", "Chuva", "Pioggia", "Pluie", "Regen")
    t("Nieve", "Snow", "Salju", "Neve", "Neve", "Neige", "Schnee")
    t("Chubascos", "Showers", "Hujan lokal", "Pancadas de chuva", "Rovesci", "Averses", "Schauer")
    t("Chubascos de nieve", "Snow showers", "Hujan salju", "Pancadas de neve", "Rovesci di neve", "Averses de neige", "Schneeschauer")
    t("Tormenta", "Thunderstorm", "Badai petir", "Tempestade", "Temporale", "Orage", "Gewitter")
    t("Sin datos", "No data", "Tidak ada data", "Sem dados", "Nessun dato", "Pas de données", "Keine Daten")
}

private fun HashMap<String, List<String>>.widgets() {
    t("Añadir widget", "Add widget", "Tambah widget", "Adicionar widget", "Aggiungi widget", "Ajouter un widget", "Widget hinzufügen")
    t("Mantén pulsado un widget para moverlo o quitarlo.", "Hold a widget to move or remove it.", "Tahan widget untuk memindah atau menghapusnya.", "Segure um widget para mover ou remover.", "Tieni premuto un widget per spostarlo o toglierlo.", "Maintenez un widget pour le déplacer ou le retirer.", "Halte ein Widget gedrückt, um es zu verschieben oder zu entfernen.")
    t("Subir", "Up", "Naik", "Subir", "Su", "Monter", "Hoch")
    t("Bajar", "Down", "Turun", "Descer", "Giù", "Baisser", "Runter")
    t("Ancho", "Width", "Lebar", "Largura", "Larghezza", "Largeur", "Breite")
    t("Encoger", "Shrink", "Kecilkan", "Encolher", "Riduci", "Réduire", "Kleiner")
    t("Estirar", "Stretch", "Besarkan", "Esticar", "Allunga", "Étirer", "Größer")
    t("Quitar", "Remove", "Hapus", "Remover", "Togli", "Retirer", "Entfernen")
    t("Listo", "Done", "Selesai", "Pronto", "Fatto", "OK", "Fertig")
    t("Aquí van tus widgets: los de otras apps y uno del tiempo propio.", "Your widgets go here: ones from other apps and a weather widget of its own.", "Widget Anda ada di sini: dari aplikasi lain dan satu widget cuaca bawaan.", "Seus widgets ficam aqui: os de outros apps e um do tempo próprio.", "Qui vanno i tuoi widget: quelli di altre app e uno meteo tutto suo.", "Vos widgets vont ici : ceux des autres applis et un widget météo maison.", "Hier sind deine Widgets: die anderer Apps und ein eigenes Wetter-Widget.")
    t("Widget del tiempo", "Weather widget", "Widget cuaca", "Widget do tempo", "Widget meteo", "Widget météo", "Wetter-Widget")
    t("Abrir el tiempo", "Open the weather", "Buka cuaca", "Abrir o tempo", "Apri il meteo", "Ouvrir la météo", "Wetter öffnen")
    t("Mover o quitar", "Move or remove", "Pindah atau hapus", "Mover ou remover", "Sposta o togli", "Déplacer ou retirer", "Verschieben oder entfernen")
    t("Elige tu ciudad en Ajustes", "Choose your city in Settings", "Pilih kota Anda di Pengaturan", "Escolha sua cidade nos Ajustes", "Scegli la tua città nelle Impostazioni", "Choisissez votre ville dans les Réglages", "Wähle deine Stadt in den Einstellungen")
    t("Sin datos del tiempo", "No weather data", "Tidak ada data cuaca", "Sem dados do tempo", "Nessun dato meteo", "Pas de données météo", "Keine Wetterdaten")
    t("Cargando el tiempo…", "Loading the weather…", "Memuat cuaca…", "Carregando o tempo…", "Carico il meteo…", "Chargement de la météo…", "Wetter wird geladen…")
    t("Volver a las apps", "Back to apps", "Kembali ke aplikasi", "Voltar aos apps", "Torna alle app", "Retour aux applis", "Zurück zu den Apps")
    t("Apps que ofrecen widgets", "Apps with widgets", "Aplikasi yang punya widget", "Apps com widgets", "App con widget", "Applis avec widgets", "Apps mit Widgets")
    t("Poner el widget del tiempo", "Add the weather widget", "Pasang widget cuaca", "Colocar o widget do tempo", "Metti il widget meteo", "Placer le widget météo", "Wetter-Widget einsetzen")
    t("Widgets de %s", "%s widgets", "Widget %s", "Widgets de %s", "Widget di %s", "Widgets de %s", "Widgets von %s")
    t("Ninguna app instalada ofrece widgets.", "No installed app offers widgets.", "Tidak ada aplikasi terpasang yang punya widget.", "Nenhum app instalado oferece widgets.", "Nessuna app installata offre widget.", "Aucune appli installée ne propose de widgets.", "Keine installierte App bietet Widgets an.")
}

private fun HashMap<String, List<String>>.settings() {
    t("Elegido", "Selected", "Dipilih", "Escolhido", "Scelto", "Choisi", "Gewählt")
    t("Estilo de hoy", "Today's style", "Gaya hari ini", "Estilo de hoje", "Stile di oggi", "Style du jour", "Stil von heute")
    t("Toca uno para cambiar al momento", "Tap one to switch right away", "Ketuk salah satu untuk langsung ganti", "Toque em um para trocar na hora", "Toccane uno per cambiare subito", "Touchez-en un pour changer tout de suite", "Tippe auf einen, um sofort zu wechseln")
    t("Un estilo distinto cada día", "A different style every day", "Gaya berbeda setiap hari", "Um estilo diferente a cada dia", "Uno stile diverso ogni giorno", "Un style différent chaque jour", "Jeden Tag ein anderer Stil")
    t("Nueva tarea", "New task", "Tugas baru", "Nova tarefa", "Nuova attività", "Nouvelle tâche", "Neue Aufgabe")
    t("Por ejemplo: comprar pan", "For example: buy bread", "Misalnya: beli roti", "Por exemplo: comprar pão", "Per esempio: comprare il pane", "Par exemple : acheter du pain", "Zum Beispiel: Brot kaufen")
    t("Cancelar", "Cancel", "Batal", "Cancelar", "Annulla", "Annuler", "Abbrechen")
    t("Añadir", "Add", "Tambah", "Adicionar", "Aggiungi", "Ajouter", "Hinzufügen")
    t("Personalizar", "Customize", "Sesuaikan", "Personalizar", "Personalizza", "Personnaliser", "Anpassen")
    t("Estilo", "Style", "Gaya", "Estilo", "Stile", "Style", "Stil")
    t("Idioma", "Language", "Bahasa", "Idioma", "Lingua", "Langue", "Sprache")
    t("Los cinco estilos, por turnos", "The five styles, taking turns", "Lima gaya, bergantian", "Os cinco estilos, em rodízio", "I cinque stili, a turno", "Les cinq styles, à tour de rôle", "Die fünf Stile im Wechsel")
    t("Pantalla completa", "Full screen", "Layar penuh", "Tela cheia", "Schermo intero", "Plein écran", "Vollbild")
    t(
        "Oculta la barra de Android de abajo en el escritorio. Desliza desde el borde inferior para verla un momento.",
        "Hides Android's bottom bar on the home screen. Swipe up from the bottom edge to see it for a moment.",
        "Menyembunyikan bilah Android di bawah pada layar utama. Geser dari tepi bawah untuk melihatnya sebentar.",
        "Oculta a barra do Android embaixo na tela inicial. Deslize da borda inferior para vê-la por um momento.",
        "Nasconde la barra di Android in basso nella schermata Home. Scorri dal bordo inferiore per vederla un attimo.",
        "Masque la barre Android du bas sur l'écran d'accueil. Balayez depuis le bord inférieur pour la voir un instant.",
        "Blendet die untere Android-Leiste auf dem Startbildschirm aus. Wische vom unteren Rand, um sie kurz zu sehen.",
    )
    t("Tu perfil (estilo Pliegue)", "Your profile (Pliegue style)", "Profil Anda (gaya Pliegue)", "Seu perfil (estilo Pliegue)", "Il tuo profilo (stile Pliegue)", "Votre profil (style Pliegue)", "Dein Profil (Stil Pliegue)")
    t("Fondo", "Background", "Latar", "Fundo", "Sfondo", "Fond d'écran", "Hintergrund")
    t("Cada estilo trae su fondo. Los cristales lo desenfocan.", "Each style brings its own background. The glass panels blur it.", "Setiap gaya punya latarnya sendiri. Panel kaca memburamkannya.", "Cada estilo traz seu fundo. Os vidros o desfocam.", "Ogni stile ha il suo sfondo. I vetri lo sfocano.", "Chaque style a son fond. Les vitres le floutent.", "Jeder Stil bringt seinen Hintergrund mit. Die Glasflächen machen ihn unscharf.")
    t("Tu foto de fondo, con los cristales desenfocándola.", "Your photo as background, blurred by the glass panels.", "Foto Anda sebagai latar, diburamkan oleh panel kaca.", "Sua foto de fundo, desfocada pelos vidros.", "La tua foto di sfondo, sfocata dai vetri.", "Votre photo en fond, floutée par les vitres.", "Dein Foto als Hintergrund, unscharf hinter den Glasflächen.")
    t("El fondo de Android. Los cristales se ven translúcidos, sin desenfoque.", "Android's wallpaper. The glass panels look translucent, without blur.", "Latar Android. Panel kaca tampak tembus pandang, tanpa buram.", "O fundo do Android. Os vidros ficam translúcidos, sem desfoque.", "Lo sfondo di Android. I vetri sono traslucidi, senza sfocatura.", "Le fond d'Android. Les vitres sont translucides, sans flou.", "Der Android-Hintergrund. Die Glasflächen sind durchscheinend, ohne Unschärfe.")
    t("Elegir otra foto", "Choose another photo", "Pilih foto lain", "Escolher outra foto", "Scegli un'altra foto", "Choisir une autre photo", "Anderes Foto wählen")
    t("Sin ubicación", "No location", "Tanpa lokasi", "Sem localização", "Nessuna posizione", "Aucune position", "Kein Standort")
    t("La población sale de la ubicación aproximada. Si buscas una ciudad, manda la que escribas.", "The town comes from the approximate location. If you search for a city, that one takes over.", "Kota diambil dari lokasi perkiraan. Jika Anda mencari kota, kota itulah yang dipakai.", "A cidade vem da localização aproximada. Se você buscar uma cidade, vale a que escrever.", "Il paese viene dalla posizione approssimativa. Se cerchi una città, vale quella che scrivi.", "La ville vient de la position approximative. Si vous cherchez une ville, c'est elle qui compte.", "Der Ort kommt vom ungefähren Standort. Suchst du eine Stadt, gilt die eingegebene.")
    t("Con la ubicación aproximada, la población se pone sola.", "With the approximate location, the town is filled in automatically.", "Dengan lokasi perkiraan, kota terisi otomatis.", "Com a localização aproximada, a cidade é preenchida sozinha.", "Con la posizione approssimativa, il paese si imposta da solo.", "Avec la position approximative, la ville se remplit seule.", "Mit dem ungefähren Standort wird der Ort automatisch gesetzt.")
    t("Segundo lugar (estilo Pliegue)", "Second place (Pliegue style)", "Tempat kedua (gaya Pliegue)", "Segundo lugar (estilo Pliegue)", "Secondo luogo (stile Pliegue)", "Deuxième lieu (style Pliegue)", "Zweiter Ort (Stil Pliegue)")
    t("Ninguno", "None", "Tidak ada", "Nenhum", "Nessuno", "Aucun", "Keiner")
    t(
        "Su hora y su tiempo salen debajo de tu nombre; en la pestaña Tiempo se turna con la primera cada 6 segundos.",
        "Its time and weather show under your name; on the Weather tab it alternates with the first one every 6 seconds.",
        "Jam dan cuacanya tampil di bawah nama Anda; di tab Cuaca bergantian dengan yang pertama setiap 6 detik.",
        "A hora e o tempo dele aparecem embaixo do seu nome; na aba Tempo ele se reveza com o primeiro a cada 6 segundos.",
        "Ora e meteo compaiono sotto il tuo nome; nella scheda Meteo si alterna con il primo ogni 6 secondi.",
        "Son heure et sa météo s'affichent sous votre nom ; dans l'onglet Météo, il alterne avec le premier toutes les 6 secondes.",
        "Uhrzeit und Wetter erscheinen unter deinem Namen; im Tab Wetter wechselt er sich alle 6 Sekunden mit dem ersten ab.",
    )
    t("Temporizador de enfoque", "Focus timer", "Timer fokus", "Timer de foco", "Timer di concentrazione", "Minuteur de concentration", "Fokus-Timer")
    t("%s min", "%s min", "%s mnt", "%s min", "%s min", "%s min", "%s Min.")
    t("Permisos", "Permissions", "Izin", "Permissões", "Autorizzazioni", "Autorisations", "Berechtigungen")
    t("Eventos de hoy y mañana", "Today's and tomorrow's events", "Acara hari ini dan besok", "Eventos de hoje e amanhã", "Eventi di oggi e domani", "Événements d'aujourd'hui et de demain", "Termine von heute und morgen")
    t("Fotos", "Photos", "Foto", "Fotos", "Foto", "Photos", "Fotos")
    t("Recuerdos de hace un año (Bento)", "Memories from a year ago (Bento)", "Kenangan setahun lalu (Bento)", "Lembranças de um ano atrás (Bento)", "Ricordi di un anno fa (Bento)", "Souvenirs d'il y a un an (Bento)", "Erinnerungen von vor einem Jahr (Bento)")
    t("Música y avisos", "Music and notifications", "Musik dan notifikasi", "Música e avisos", "Musica e notifiche", "Musique et notifications", "Musik und Benachrichtigungen")
    t("Lo que suena y contadores de notificaciones", "What's playing and notification counters", "Yang sedang diputar dan penghitung notifikasi", "O que está tocando e contadores de notificações", "Cosa suona e contatori delle notifiche", "Ce qui joue et compteurs de notifications", "Was läuft und Benachrichtigungszähler")
    t(
        "Si «Música y avisos» aparece bloqueado: Información de la app ▸ menú ⋮ ▸ Permitir ajustes restringidos, y vuelve a intentarlo.",
        "If “Music and notifications” is blocked: App info ▸ ⋮ menu ▸ Allow restricted settings, then try again.",
        "Jika «Musik dan notifikasi» diblokir: Info aplikasi ▸ menu ⋮ ▸ Izinkan setelan terbatas, lalu coba lagi.",
        "Se «Música e avisos» aparecer bloqueado: Informações do app ▸ menu ⋮ ▸ Permitir configurações restritas, e tente de novo.",
        "Se «Musica e notifiche» risulta bloccato: Info app ▸ menu ⋮ ▸ Consenti impostazioni con restrizioni, poi riprova.",
        "Si « Musique et notifications » est bloqué : Infos sur l'appli ▸ menu ⋮ ▸ Autoriser les paramètres restreints, puis réessayez.",
        "Wenn „Musik und Benachrichtigungen“ gesperrt ist: App-Info ▸ Menü ⋮ ▸ Eingeschränkte Einstellungen zulassen, dann erneut versuchen.",
    )
    t(
        "Versión ligera: sin lector de notificaciones, así que no muestra la música que suena ni los contadores de avisos. Es lo que permite instalarla sin que Play Protect la bloquee.",
        "Light version: no notification reader, so it doesn't show the music playing or notification counters. That's what lets you install it without Play Protect blocking it.",
        "Versi ringan: tanpa pembaca notifikasi, jadi tidak menampilkan musik yang diputar maupun penghitung notifikasi. Karena itulah bisa dipasang tanpa diblokir Play Protect.",
        "Versão leve: sem leitor de notificações, então não mostra a música tocando nem os contadores de avisos. É o que permite instalá-la sem que o Play Protect a bloqueie.",
        "Versione leggera: senza lettore di notifiche, quindi non mostra la musica in riproduzione né i contatori delle notifiche. È ciò che permette di installarla senza che Play Protect la blocchi.",
        "Version légère : sans lecteur de notifications, elle n'affiche ni la musique en cours ni les compteurs de notifications. C'est ce qui permet de l'installer sans que Play Protect la bloque.",
        "Leichte Version: ohne Benachrichtigungsleser, daher zeigt sie weder die laufende Musik noch Benachrichtigungszähler. Nur so lässt sie sich installieren, ohne dass Play Protect sie blockiert.",
    )
    t("Apps ocultas", "Hidden apps", "Aplikasi tersembunyi", "Apps ocultos", "App nascoste", "Applis masquées", "Ausgeblendete Apps")
    t("Ninguna. Para ocultar una, mantenla pulsada en el cajón.", "None. To hide one, hold it in the app drawer.", "Tidak ada. Untuk menyembunyikan, tahan aplikasinya di laci.", "Nenhum. Para ocultar um, segure-o na gaveta.", "Nessuna. Per nasconderne una, tienila premuta nel cassetto.", "Aucune. Pour en masquer une, maintenez-la dans le tiroir.", "Keine. Zum Ausblenden eine App in der App-Übersicht gedrückt halten.")
    t("Mostrar", "Show", "Tampilkan", "Mostrar", "Mostra", "Afficher", "Anzeigen")
    t("Sistema", "System", "Sistem", "Sistema", "Sistema", "Système", "System")
    t("Pantalla de inicio predeterminada", "Default home screen", "Layar utama default", "Tela inicial padrão", "Schermata Home predefinita", "Écran d'accueil par défaut", "Standard-Startbildschirm")
    t("Elige Lanzador como launcher", "Choose Lanzador as launcher", "Pilih Lanzador sebagai peluncur", "Escolha o Lanzador como launcher", "Scegli Lanzador come launcher", "Choisissez Lanzador comme lanceur", "Wähle Lanzador als Launcher")
    t("Fondo de pantalla de Android", "Android wallpaper", "Wallpaper Android", "Papel de parede do Android", "Sfondo di Android", "Fond d'écran d'Android", "Android-Hintergrund")
    t("Se usa con «Fondo: del sistema»", "Used with “Background: System”", "Dipakai dengan «Latar: Dari sistem»", "Usado com «Fundo: do sistema»", "Si usa con «Sfondo: di sistema»", "Utilisé avec « Fond d'écran : du système »", "Wird mit „Hintergrund: vom System“ genutzt")
    t("Gestos", "Gestures", "Gestur", "Gestos", "Gesti", "Gestes", "Gesten")
    t(
        "Desliza hacia arriba: todas las apps.\nDesliza hacia abajo: notificaciones.\nMantén pulsado el fondo: cambiar de estilo.\nDesliza desde el borde inferior: barra de Android (con pantalla completa).\nMantén pulsada una app: accesos directos, favoritos, dock y más.\nMantén pulsada una tarea: borrarla.",
        "Swipe up: all apps.\nSwipe down: notifications.\nHold the background: change style.\nSwipe from the bottom edge: Android bar (in full screen).\nHold an app: shortcuts, favorites, dock and more.\nHold a task: delete it.",
        "Geser ke atas: semua aplikasi.\nGeser ke bawah: notifikasi.\nTahan latar: ganti gaya.\nGeser dari tepi bawah: bilah Android (saat layar penuh).\nTahan aplikasi: pintasan, favorit, dok, dan lainnya.\nTahan tugas: hapus.",
        "Deslize para cima: todos os apps.\nDeslize para baixo: notificações.\nSegure o fundo: trocar de estilo.\nDeslize da borda inferior: barra do Android (em tela cheia).\nSegure um app: atalhos, favoritos, dock e mais.\nSegure uma tarefa: apagá-la.",
        "Scorri in su: tutte le app.\nScorri in giù: notifiche.\nTieni premuto lo sfondo: cambia stile.\nScorri dal bordo inferiore: barra di Android (a schermo intero).\nTieni premuta un'app: scorciatoie, preferiti, dock e altro.\nTieni premuta un'attività: eliminala.",
        "Balayez vers le haut : toutes les applis.\nBalayez vers le bas : notifications.\nMaintenez le fond : changer de style.\nBalayez depuis le bord inférieur : barre Android (en plein écran).\nMaintenez une appli : raccourcis, favoris, dock et plus.\nMaintenez une tâche : la supprimer.",
        "Nach oben wischen: alle Apps.\nNach unten wischen: Benachrichtigungen.\nHintergrund gedrückt halten: Stil wechseln.\nVom unteren Rand wischen: Android-Leiste (im Vollbild).\nApp gedrückt halten: Verknüpfungen, Favoriten, Dock und mehr.\nAufgabe gedrückt halten: löschen.",
    )
    t("Lanzador %s · Tiempo de Open-Meteo.com (CC BY 4.0)", "Lanzador %s · Weather from Open-Meteo.com (CC BY 4.0)", "Lanzador %s · Cuaca dari Open-Meteo.com (CC BY 4.0)", "Lanzador %s · Tempo do Open-Meteo.com (CC BY 4.0)", "Lanzador %s · Meteo da Open-Meteo.com (CC BY 4.0)", "Lanzador %s · Météo d'Open-Meteo.com (CC BY 4.0)", "Lanzador %s · Wetter von Open-Meteo.com (CC BY 4.0)")
    t("Guardar", "Save", "Simpan", "Salvar", "Salva", "Enregistrer", "Speichern")
    t("Elegir foto", "Choose photo", "Pilih foto", "Escolher foto", "Scegli foto", "Choisir une photo", "Foto wählen")
    t("Cambiar foto", "Change photo", "Ganti foto", "Trocar foto", "Cambia foto", "Changer de photo", "Foto ändern")
    t("Quitar foto", "Remove photo", "Hapus foto", "Remover foto", "Togli foto", "Retirer la photo", "Foto entfernen")
    t("Salen arriba en el estilo Pliegue, con la ciudad del tiempo. Se quedan solo en la tablet.", "They appear at the top in the Pliegue style, with the weather city. They stay on the tablet only.", "Tampil di atas pada gaya Pliegue, bersama kota cuaca. Hanya disimpan di tablet.", "Aparecem no topo no estilo Pliegue, com a cidade do tempo. Ficam só no tablet.", "Compaiono in alto nello stile Pliegue, con la città del meteo. Restano solo sul tablet.", "Ils s'affichent en haut dans le style Pliegue, avec la ville de la météo. Ils restent sur la tablette.", "Sie erscheinen oben im Stil Pliegue, mit der Wetterstadt. Sie bleiben nur auf dem Tablet.")
    t("Activado", "On", "Aktif", "Ativado", "Attivo", "Activé", "Aktiv")
    t("Permitir", "Allow", "Izinkan", "Permitir", "Consenti", "Autoriser", "Erlauben")
    t("No encontré «%s»", "Couldn't find “%s”", "«%s» tidak ditemukan", "Não encontrei «%s»", "Non ho trovato «%s»", "« %s » introuvable", "„%s“ nicht gefunden")
    t("Sin conexión. Prueba de nuevo.", "No connection. Try again.", "Tidak ada koneksi. Coba lagi.", "Sem conexão. Tente de novo.", "Nessuna connessione. Riprova.", "Pas de connexion. Réessayez.", "Keine Verbindung. Versuch es noch mal.")
    t("Ciudad", "City", "Kota", "Cidade", "Città", "Ville", "Stadt")
    t("Buscar", "Search", "Cari", "Buscar", "Cerca", "Rechercher", "Suchen")
    t("Widgets transparentes sobre un fondo vivo", "Transparent widgets over a vivid background", "Widget transparan di atas latar yang hidup", "Widgets transparentes sobre um fundo vivo", "Widget trasparenti su uno sfondo vivace", "Widgets transparents sur un fond vif", "Transparente Widgets auf lebhaftem Hintergrund")
    t("Formas onduladas y colores pastel", "Wavy shapes and pastel colors", "Bentuk bergelombang dan warna pastel", "Formas onduladas e cores pastel", "Forme ondulate e colori pastello", "Formes ondulées et couleurs pastel", "Wellenformen und Pastellfarben")
    t("Bloques de cristal oscuro con acento ámbar", "Dark glass blocks with an amber accent", "Blok kaca gelap dengan aksen kuning", "Blocos de vidro escuro com destaque âmbar", "Blocchi di vetro scuro con accento ambra", "Blocs de verre sombre avec accent ambre", "Dunkle Glasblöcke mit Bernstein-Akzent")
    t("Negro, reloj de puntos y apps en lista", "Black, dot clock and apps in a list", "Hitam, jam titik, dan daftar aplikasi", "Preto, relógio de pontos e apps em lista", "Nero, orologio a punti e app in elenco", "Noir, horloge à points et applis en liste", "Schwarz, Punkt-Uhr und Apps als Liste")
    t("Cabecera negra doblada sobre fondo naranja", "Folded black header over an orange background", "Kepala hitam terlipat di atas latar oranye", "Cabeçalho preto dobrado sobre fundo laranja", "Testata nera piegata su sfondo arancione", "En-tête noir plié sur fond orange", "Schwarzer gefalteter Kopf auf orangem Grund")
    t("Del estilo", "From the style", "Dari gaya", "Do estilo", "Dello stile", "Du style", "Vom Stil")
    t("Mi foto", "My photo", "Foto saya", "Minha foto", "La mia foto", "Ma photo", "Mein Foto")
    t("Del sistema", "System", "Dari sistem", "Do sistema", "Di sistema", "Du système", "Vom System")
}

private fun HashMap<String, List<String>>.common() {
    t("Todas", "All", "Semua", "Todos", "Tutte", "Toutes", "Alle")
    t("Favoritas", "Favorites", "Favorit", "Favoritos", "Preferite", "Favoris", "Favoriten")
    t("Comunicación", "Social", "Komunikasi", "Comunicação", "Comunicazione", "Communication", "Kommunikation")
    t("Trabajo", "Work", "Kerja", "Trabalho", "Lavoro", "Travail", "Arbeit")
    t("Multimedia", "Media", "Multimedia", "Multimídia", "Multimedia", "Multimédia", "Multimedia")
    t("Lectura", "Reading", "Bacaan", "Leitura", "Lettura", "Lecture", "Lesen")
    t("Mapas", "Maps", "Peta", "Mapas", "Mappe", "Cartes", "Karten")
    t("Juegos", "Games", "Game", "Jogos", "Giochi", "Jeux", "Spiele")
    t("Frecuentes", "Frequent", "Sering dipakai", "Frequentes", "Frequenti", "Fréquentes", "Häufig")
    t("Todas · A–Z", "All · A–Z", "Semua · A–Z", "Todos · A–Z", "Tutte · A–Z", "Toutes · A–Z", "Alle · A–Z")
    t("Borrar", "Clear", "Hapus", "Apagar", "Cancella", "Effacer", "Löschen")
    t("Intro: buscar en la web", "Enter: search the web", "Enter: cari di web", "Enter: buscar na web", "Invio: cerca sul web", "Entrée : rechercher sur le web", "Enter: im Web suchen")
    t("Cargando apps…", "Loading apps…", "Memuat aplikasi…", "Carregando apps…", "Caricamento app…", "Chargement des applis…", "Apps werden geladen…")
    t("No hay apps con esta etiqueta", "No apps with this label", "Tidak ada aplikasi dengan label ini", "Não há apps com esta etiqueta", "Nessuna app con questa etichetta", "Aucune appli avec cette étiquette", "Keine Apps mit diesem Label")
    t("Buscar «%s» en la web", "Search the web for “%s”", "Cari «%s» di web", "Buscar «%s» na web", "Cerca «%s» sul web", "Rechercher « %s » sur le web", "„%s“ im Web suchen")
    t("Ninguna app coincide con «%s»", "No app matches “%s”", "Tidak ada aplikasi yang cocok dengan «%s»", "Nenhum app corresponde a «%s»", "Nessuna app corrisponde a «%s»", "Aucune appli ne correspond à « %s »", "Keine App passt zu „%s“")
    t("Opciones de %s", "%s options", "Opsi %s", "Opções de %s", "Opzioni di %s", "Options de %s", "Optionen für %s")
    t("Cambiar por otra app", "Swap for another app", "Ganti dengan aplikasi lain", "Trocar por outro app", "Sostituisci con un'altra app", "Remplacer par une autre appli", "Durch andere App ersetzen")
    t("Quitar de favoritos", "Remove from favorites", "Hapus dari favorit", "Remover dos favoritos", "Togli dai preferiti", "Retirer des favoris", "Aus Favoriten entfernen")
    t("Añadir a favoritos", "Add to favorites", "Tambah ke favorit", "Adicionar aos favoritos", "Aggiungi ai preferiti", "Ajouter aux favoris", "Zu Favoriten hinzufügen")
    t("Quitar del dock", "Remove from dock", "Hapus dari dok", "Remover do dock", "Togli dal dock", "Retirer du dock", "Aus dem Dock entfernen")
    t("Fijar en el dock", "Pin to dock", "Sematkan di dok", "Fixar no dock", "Fissa nel dock", "Épingler au dock", "Im Dock anheften")
    t("Mover antes", "Move earlier", "Pindah ke depan", "Mover para antes", "Sposta prima", "Déplacer avant", "Nach vorne")
    t("Mover después", "Move later", "Pindah ke belakang", "Mover para depois", "Sposta dopo", "Déplacer après", "Nach hinten")
    t("Información de la app", "App info", "Info aplikasi", "Informações do app", "Info app", "Infos sur l'appli", "App-Info")
    t("Ocultar del cajón", "Hide from drawer", "Sembunyikan dari laci", "Ocultar da gaveta", "Nascondi dal cassetto", "Masquer du tiroir", "In der App-Übersicht ausblenden")
    t("Desinstalar", "Uninstall", "Copot", "Desinstalar", "Disinstalla", "Désinstaller", "Deinstallieren")
    t("Cambiar estilo", "Change style", "Ganti gaya", "Trocar estilo", "Cambia stile", "Changer de style", "Stil wechseln")
    t("Silencio", "Silent", "Senyap", "Silêncio", "Silenzioso", "Silencieux", "Lautlos")
    t("Linterna", "Flashlight", "Senter", "Lanterna", "Torcia", "Lampe", "Taschenlampe")
    t("Girar", "Rotate", "Putar layar", "Girar", "Ruota", "Rotation", "Drehen")
    t("Sonido", "Sound", "Suara", "Som", "Suono", "Son", "Ton")
    t("Pantalla", "Display", "Layar", "Tela", "Schermo", "Écran", "Display")
    t("Ajustes", "Settings", "Pengaturan", "Ajustes", "Impostazioni", "Réglages", "Einstellungen")
    t("No se pudo abrir %s", "Couldn't open %s", "Tidak bisa membuka %s", "Não foi possível abrir %s", "Impossibile aprire %s", "Impossible d'ouvrir %s", "%s konnte nicht geöffnet werden")
    t("No se pudo abrir la información de la app", "Couldn't open the app info", "Tidak bisa membuka info aplikasi", "Não foi possível abrir as informações do app", "Impossibile aprire le info dell'app", "Impossible d'ouvrir les infos de l'appli", "App-Info konnte nicht geöffnet werden")
    t("No se pudo abrir el acceso directo", "Couldn't open the shortcut", "Tidak bisa membuka pintasan", "Não foi possível abrir o atalho", "Impossibile aprire la scorciatoia", "Impossible d'ouvrir le raccourci", "Verknüpfung konnte nicht geöffnet werden")
    t("Permite a Lanzador controlar «No molestar»", "Allow Lanzador to control “Do not disturb”", "Izinkan Lanzador mengatur «Jangan ganggu»", "Permita que o Lanzador controle «Não perturbe»", "Consenti a Lanzador di gestire «Non disturbare»", "Autorisez Lanzador à gérer « Ne pas déranger »", "Erlaube Lanzador, „Bitte nicht stören“ zu steuern")
    t("Elegir fondo de pantalla", "Choose wallpaper", "Pilih wallpaper", "Escolher papel de parede", "Scegli sfondo", "Choisir un fond d'écran", "Hintergrund wählen")
    t("Activa «Lanzador». Si sale bloqueado: Info de la app ▸ ⋮ ▸ Permitir ajustes restringidos", "Turn on “Lanzador”. If it's blocked: App info ▸ ⋮ ▸ Allow restricted settings", "Aktifkan «Lanzador». Jika diblokir: Info aplikasi ▸ ⋮ ▸ Izinkan setelan terbatas", "Ative «Lanzador». Se aparecer bloqueado: Informações do app ▸ ⋮ ▸ Permitir configurações restritas", "Attiva «Lanzador». Se è bloccato: Info app ▸ ⋮ ▸ Consenti impostazioni con restrizioni", "Activez « Lanzador ». S'il est bloqué : Infos sur l'appli ▸ ⋮ ▸ Autoriser les paramètres restreints", "Aktiviere „Lanzador“. Falls gesperrt: App-Info ▸ ⋮ ▸ Eingeschränkte Einstellungen zulassen")
    t("No encuentro una app de música. En el estilo Pliegue puedes elegirla en la pestaña Música.", "Can't find a music app. In the Pliegue style you can choose one on the Music tab.", "Aplikasi musik tidak ditemukan. Di gaya Pliegue Anda bisa memilihnya di tab Musik.", "Não encontro um app de música. No estilo Pliegue você pode escolhê-lo na aba Música.", "Non trovo un'app di musica. Nello stile Pliegue puoi sceglierla nella scheda Musica.", "Aucune appli de musique trouvée. Dans le style Pliegue, vous pouvez la choisir dans l'onglet Musique.", "Keine Musik-App gefunden. Im Stil Pliegue kannst du sie im Tab Musik wählen.")
    t("Tarea borrada", "Task deleted", "Tugas dihapus", "Tarefa apagada", "Attività eliminata", "Tâche supprimée", "Aufgabe gelöscht")
    t("Esta tablet no tiene esa pantalla", "This tablet doesn't have that screen", "Tablet ini tidak punya layar itu", "Este tablet não tem essa tela", "Questo tablet non ha quella schermata", "Cette tablette n'a pas cet écran", "Dieses Tablet hat diese Seite nicht")
    t("Tiempo de enfoque terminado", "Focus time is over", "Waktu fokus selesai", "Tempo de foco terminado", "Tempo di concentrazione finito", "Temps de concentration terminé", "Fokuszeit vorbei")
    t("Buen trabajo. Toca para volver al inicio.", "Good work. Tap to go back home.", "Kerja bagus. Ketuk untuk kembali ke beranda.", "Bom trabalho. Toque para voltar ao início.", "Ottimo lavoro. Tocca per tornare alla Home.", "Beau travail. Touchez pour revenir à l'accueil.", "Gute Arbeit. Tippe, um zum Start zurückzukehren.")
    t("%s núcleos", "%s cores", "%s inti", "%s núcleos", "%s core", "%s cœurs", "%s Kerne")
    t("No se pudo usar esa foto", "Couldn't use that photo", "Tidak bisa memakai foto itu", "Não foi possível usar essa foto", "Impossibile usare quella foto", "Impossible d'utiliser cette photo", "Dieses Foto konnte nicht verwendet werden")
}

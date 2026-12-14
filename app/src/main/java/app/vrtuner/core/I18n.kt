package app.vrtuner.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * App languages. Each text's key is its English text;
 * TABLE gives Spanish, Portuguese, French and German. `{0}`, `{1}`… are filled from the arguments.
 */
object I18n {
    val LANGS = listOf("en" to "English", "es" to "Español", "pt" to "Português", "fr" to "Français", "de" to "Deutsch")
    private val COLUMN = mapOf("es" to 0, "pt" to 1, "fr" to 2, "de" to 3)

    /** Changing it redraws the UI. */
    var lang by mutableStateOf("en")

    fun tr(en: String, vararg args: Any?): String {
        val text = COLUMN[lang]?.let { TABLE[en]?.get(it) } ?: en
        return args.foldIndexed(text) { i, acc, a -> acc.replace("{$i}", a.toString()) }
    }

    private fun l(es: String, pt: String, fr: String, de: String) = listOf(es, pt, fr, de)

    val TABLE: Map<String, List<String>> = mapOf(
        // Navigation and status bar
        "Home" to l("Inicio", "Início", "Accueil", "Start"),
        "Profiles" to l("Perfiles", "Perfis", "Profils", "Profile"),
        "Automatic" to l("Automático", "Automático", "Automatique", "Automatisch"),
        "Statistics" to l("Estadísticas", "Estatísticas", "Statistiques", "Statistiken"),
        "Expert" to l("Experto", "Especialista", "Expert", "Experte"),
        "Connection" to l("Conexión", "Conexão", "Connexion", "Verbindung"),
        "Language" to l("Idioma", "Idioma", "Langue", "Sprache"),
        "Battery {0} %" to l("Batería {0} %", "Bateria {0} %", "Batterie {0} %", "Akku {0} %"),
        "charging" to l("cargando", "carregando", "en charge", "lädt"),
        "Connected" to l("Conectado", "Conectado", "Connecté", "Verbunden"),
        "Connecting…" to l("Conectando…", "Conectando…", "Connexion…", "Verbinde…"),
        "Not connected" to l("Sin conexión", "Sem conexão", "Non connecté", "Nicht verbunden"),
        "Paused" to l("En pausa", "Em pausa", "En pause", "Pausiert"),
        "Active: {0}" to l("Activo: {0}", "Ativo: {0}", "Actif : {0}", "Aktiv: {0}"),

        // Built-in profiles
        "Saver" to l("Ahorro", "Economia", "Économie", "Sparen"),
        "Balanced" to l("Equilibrado", "Equilibrado", "Équilibré", "Ausgewogen"),
        "Competitive" to l("Competitivo", "Competitivo", "Compétitif", "Kompetitiv"),
        "Quality" to l("Calidad", "Qualidade", "Qualité", "Qualität"),

        // Styles
        "FrameTune" to l("FrameTune", "FrameTune", "FrameTune", "FrameTune"),
        "Dark blue" to l("Azul oscuro", "Azul escuro", "Bleu foncé", "Dunkelblau"),
        "Black" to l("Negro", "Preto", "Noir", "Schwarz"),

        // Home
        "FrameTune is paused: no profile is applied." to l("FrameTune está en pausa: no se aplica ningún perfil.", "O FrameTune está em pausa: nenhum perfil é aplicado.", "FrameTune est en pause : aucun profil n'est appliqué.", "FrameTune ist pausiert: Es wird kein Profil angewendet."),
        "Resume" to l("Reanudar", "Retomar", "Reprendre", "Fortsetzen"),
        "Default profile" to l("Perfil por defecto", "Perfil padrão", "Profil par défaut", "Standardprofil"),
        "Used in Home and in games with no profile assigned." to l("Se usa en casa y en los juegos sin perfil asignado.", "Usado na Home e nos jogos sem perfil atribuído.", "Utilisé dans l'accueil et dans les jeux sans profil attribué.", "Gilt im Home-Bereich und in Spielen ohne zugewiesenes Profil."),
        "Create your own profile" to l("Crear perfil propio", "Criar perfil próprio", "Créer un profil", "Eigenes Profil erstellen"),
        "Factory reset" to l("Restaurar de fábrica", "Restaurar padrão", "Réinitialiser", "Werkseinstellungen"),
        "Your games" to l("Tus juegos", "Seus jogos", "Vos jeux", "Deine Spiele"),
        "Search game" to l("Buscar juego", "Buscar jogo", "Rechercher un jeu", "Spiel suchen"),
        "No installed games found." to l("No se encontraron juegos instalados.", "Nenhum jogo instalado encontrado.", "Aucun jeu installé trouvé.", "Keine installierten Spiele gefunden."),
        "Factory reset?" to l("¿Restaurar de fábrica?", "Restaurar padrão?", "Réinitialiser ?", "Auf Werkseinstellungen zurücksetzen?"),
        "Removes every setting FrameTune applied and pauses it. Your profiles are kept." to l("Quita todos los ajustes que puso FrameTune y lo deja en pausa. Tus perfiles no se borran.", "Remove todos os ajustes aplicados pelo FrameTune e o deixa em pausa. Seus perfis não são apagados.", "Retire tous les réglages appliqués par FrameTune et le met en pause. Vos profils sont conservés.", "Entfernt alle von FrameTune gesetzten Einstellungen und pausiert es. Deine Profile bleiben erhalten."),
        "Reset" to l("Restaurar", "Restaurar", "Réinitialiser", "Zurücksetzen"),
        "Cancel" to l("Cancelar", "Cancelar", "Annuler", "Abbrechen"),
        "Default" to l("Por defecto", "Padrão", "Par défaut", "Standard"),
        "Play" to l("Jugar", "Jogar", "Jouer", "Spielen"),

        // Profile editor
        "{0} (copy)" to l("{0} (copia)", "{0} (cópia)", "{0} (copie)", "{0} (Kopie)"),
        "Duplicate" to l("Duplicar", "Duplicar", "Dupliquer", "Duplizieren"),
        "Delete" to l("Borrar", "Excluir", "Supprimer", "Löschen"),
        "Save" to l("Guardar", "Salvar", "Enregistrer", "Speichern"),
        "Profile saved" to l("Perfil guardado", "Perfil salvo", "Profil enregistré", "Profil gespeichert"),
        "BUILT-IN" to l("DE SERIE", "PADRÃO", "INTÉGRÉS", "STANDARD"),
        "YOURS" to l("TUYOS", "SEUS", "LES VÔTRES", "DEINE"),
        "+ New profile" to l("+ Nuevo perfil", "+ Novo perfil", "+ Nouveau profil", "+ Neues Profil"),
        "Built-in profiles can't be changed. Press Duplicate to make your own from this one." to l("Los perfiles de serie no se cambian. Pulsa Duplicar para crear el tuyo a partir de este.", "Os perfis padrão não podem ser alterados. Toque em Duplicar para criar o seu a partir deste.", "Les profils intégrés ne se modifient pas. Appuyez sur Dupliquer pour créer le vôtre à partir de celui-ci.", "Standardprofile lassen sich nicht ändern. Tippe auf Duplizieren, um dein eigenes daraus zu machen."),
        "no changes" to l("sin cambios", "sem alterações", "aucun changement", "keine Änderungen"),
        "1 changed" to l("1 cambiado", "1 alterado", "1 modifié", "1 geändert"),
        "{0} changed" to l("{0} cambiados", "{0} alterados", "{0} modifiés", "{0} geändert"),
        "Delete \"{0}\"?" to l("¿Borrar \"{0}\"?", "Excluir \"{0}\"?", "Supprimer « {0} » ?", "„{0}“ löschen?"),
        "Games that used it will switch to the default profile." to l("Los juegos que lo usaban pasarán al perfil por defecto.", "Os jogos que o usavam passarão para o perfil padrão.", "Les jeux qui l'utilisaient passeront au profil par défaut.", "Spiele, die es genutzt haben, wechseln zum Standardprofil."),
        "My profile {0}" to l("Mi perfil {0}", "Meu perfil {0}", "Mon profil {0}", "Mein Profil {0}"),
        "launch from the app" to l("abrir desde la app", "abrir pelo app", "lancer depuis l'app", "aus der App starten"),
        "Keep" to l("No tocar", "Manter", "Garder", "Belassen"),
        "On" to l("Activado", "Ativado", "Activé", "An"),
        "Off" to l("Desactivado", "Desativado", "Désactivé", "Aus"),
        "Change" to l("Cambiar", "Alterar", "Modifier", "Ändern"),
        "Value" to l("Valor", "Valor", "Valeur", "Wert"),
        "Warm" to l("Cálido", "Quente", "Chaud", "Warm"),
        "Very warm" to l("Muy cálido", "Muito quente", "Très chaud", "Sehr warm"),
        "Cool" to l("Frío", "Frio", "Froid", "Kühl"),

        // Sections and settings
        "Performance" to l("Rendimiento", "Desempenho", "Performances", "Leistung"),
        "Resolution" to l("Resolución", "Resolução", "Résolution", "Auflösung"),
        "Image quality" to l("Calidad de imagen", "Qualidade de imagem", "Qualité d'image", "Bildqualität"),
        "Smoothness" to l("Fluidez", "Fluidez", "Fluidité", "Flüssigkeit"),
        "Color & display" to l("Color y pantalla", "Cor e tela", "Couleur et écran", "Farbe & Anzeige"),
        "Recording" to l("Grabación", "Gravação", "Enregistrement", "Aufnahme"),
        "Refresh rate" to l("Frecuencia de pantalla", "Taxa de atualização", "Fréquence d'affichage", "Bildwiederholrate"),
        "More Hz: smoother with less lag, but uses more battery and runs hotter." to l("Más Hz: más fluido y menos retraso, pero gasta más batería y calienta.", "Mais Hz: mais fluido e menos atraso, mas gasta mais bateria e esquenta.", "Plus de Hz : plus fluide et moins de latence, mais plus de batterie et de chaleur.", "Mehr Hz: flüssiger und weniger Verzögerung, aber mehr Akkuverbrauch und Wärme."),
        "CPU level" to l("Nivel de CPU", "Nível de CPU", "Niveau CPU", "CPU-Stufe"),
        "Minimum processor power. The system already raises it on its own when needed." to l("Potencia mínima del procesador. El sistema ya la sube solo cuando hace falta.", "Potência mínima do processador. O sistema já aumenta sozinho quando precisa.", "Puissance minimale du processeur. Le système l'augmente déjà seul si besoin.", "Mindestleistung des Prozessors. Das System erhöht sie bei Bedarf schon selbst."),
        "GPU level" to l("Nivel de GPU", "Nível de GPU", "Niveau GPU", "GPU-Stufe"),
        "Minimum graphics power. Higher: fewer stutters, more power use." to l("Potencia mínima de la gráfica. Más alto: menos tirones, más consumo.", "Potência mínima da parte gráfica. Mais alto: menos travadas, mais consumo.", "Puissance graphique minimale. Plus haut : moins de saccades, plus de consommation.", "Mindestleistung der Grafik. Höher: weniger Ruckler, mehr Verbrauch."),
        "Adaptive Hz" to l("Hz adaptativos", "Hz adaptativos", "Hz adaptatifs", "Adaptive Hz"),
        "Lowers Hz only when the game can't keep up, to avoid stutters." to l("Baja los Hz solo cuando el juego no llega, para evitar tirones.", "Baixa os Hz só quando o jogo não acompanha, para evitar travadas.", "Baisse les Hz seulement quand le jeu ne suit pas, pour éviter les saccades.", "Senkt die Hz nur, wenn das Spiel nicht mitkommt, um Ruckler zu vermeiden."),
        "Render width" to l("Ancho de render", "Largura de render", "Largeur de rendu", "Render-Breite"),
        "Resolution the game is drawn at. Higher: sharper and heavier." to l("Resolución a la que se dibuja el juego. Más alto: más nítido y más pesado.", "Resolução em que o jogo é desenhado. Mais alto: mais nítido e mais pesado.", "Résolution de rendu du jeu. Plus haut : plus net et plus lourd.", "Auflösung, in der das Spiel gezeichnet wird. Höher: schärfer und anspruchsvoller."),
        "Render height" to l("Alto de render", "Altura de render", "Hauteur de rendu", "Render-Höhe"),
        "Goes with the width: raise both together." to l("Va junto con el ancho: súbelos a la vez.", "Anda junto com a largura: aumente os dois juntos.", "Va avec la largeur : augmentez les deux ensemble.", "Gehört zur Breite: Erhöhe beide gemeinsam."),
        "Dynamic resolution" to l("Resolución dinámica", "Resolução dinâmica", "Résolution dynamique", "Dynamische Auflösung"),
        "Lowers resolution in heavy moments to keep FPS up." to l("Baja la resolución en momentos pesados para mantener los FPS.", "Baixa a resolução em momentos pesados para manter os FPS.", "Baisse la résolution dans les moments lourds pour garder les FPS.", "Senkt die Auflösung in fordernden Momenten, um die FPS zu halten."),
        "Foveated rendering (game-dependent)" to l("Foveated rendering (según el juego)", "Foveated rendering (depende do jogo)", "Rendu fovéal (selon le jeu)", "Foveated Rendering (je nach Spiel)"),
        "Draws the edges with less detail to gain FPS. Some games use their own." to l("Dibuja los bordes con menos detalle para ganar FPS. Algunos juegos usan el suyo.", "Desenha as bordas com menos detalhe para ganhar FPS. Alguns jogos usam o próprio.", "Dessine les bords avec moins de détails pour gagner des FPS. Certains jeux utilisent le leur.", "Zeichnet die Ränder mit weniger Details für mehr FPS. Manche Spiele nutzen ihr eigenes."),
        "Dynamic foveation" to l("Foveated dinámico", "Foveated dinâmico", "Rendu fovéal dynamique", "Dynamisches Foveated"),
        "Raises foveation only when the game needs it." to l("Sube el foveado solo cuando el juego lo necesita.", "Aumenta o foveated só quando o jogo precisa.", "Augmente le rendu fovéal seulement quand le jeu en a besoin.", "Erhöht Foveated nur, wenn das Spiel es braucht."),
        "Antialiasing (MSAA, may blur)" to l("Antialiasing (MSAA, puede emborronar)", "Antialiasing (MSAA, pode borrar)", "Anticrénelage (MSAA, peut flouter)", "Kantenglättung (MSAA, kann verwischen)"),
        "Smooths jagged edges. Some games look blurrier." to l("Suaviza los bordes en diente de sierra. En algunos juegos se ve más borroso.", "Suaviza bordas serrilhadas. Em alguns jogos fica mais borrado.", "Adoucit les bords en escalier. Certains jeux paraissent plus flous.", "Glättet gezackte Kanten. Manche Spiele wirken unschärfer."),
        "Sharpness" to l("Nitidez", "Nitidez", "Netteté", "Schärfe"),
        "Makes the image a bit sharper." to l("Da un poco más de nitidez a la imagen.", "Deixa a imagem um pouco mais nítida.", "Rend l'image un peu plus nette.", "Macht das Bild etwas schärfer."),
        "Bicubic filter" to l("Filtro bicúbico", "Filtro bicúbico", "Filtre bicubique", "Bikubischer Filter"),
        "Smoother texture filter. No visible difference in testing." to l("Filtro de texturas más suave. En las pruebas no se notó.", "Filtro de texturas mais suave. Nos testes não fez diferença.", "Filtre de textures plus doux. Aucune différence visible aux tests.", "Weicherer Texturfilter. Im Test kein sichtbarer Unterschied."),
        "Menu antialiasing" to l("Antialiasing de menús", "Antialiasing dos menus", "Anticrénelage des menus", "Kantenglättung für Menüs"),
        "Smooths the edges of menus and windows." to l("Suaviza los bordes de menús y ventanas.", "Suaviza as bordas de menus e janelas.", "Adoucit les bords des menus et fenêtres.", "Glättet die Kanten von Menüs und Fenstern."),
        "Forced Space Warp" to l("Space Warp forzado", "Space Warp forçado", "Space Warp forcé", "Erzwungenes Space Warp"),
        "Generates in-between frames. May leave artifacts when you move." to l("Inventa fotogramas intermedios. Puede dejar marcas al moverte.", "Cria quadros intermediários. Pode deixar marcas ao se mover.", "Génère des images intermédiaires. Peut laisser des artefacts en mouvement.", "Erzeugt Zwischenbilder. Kann bei Bewegung Artefakte hinterlassen."),
        "Adaptive Space Warp" to l("Space Warp adaptativo", "Space Warp adaptativo", "Space Warp adaptatif", "Adaptives Space Warp"),
        "Turns on Space Warp only when the game can't keep up." to l("Activa Space Warp solo cuando el juego no llega.", "Ativa o Space Warp só quando o jogo não acompanha.", "Active Space Warp seulement quand le jeu ne suit pas.", "Aktiviert Space Warp nur, wenn das Spiel nicht mitkommt."),
        "Brightness scale" to l("Escala de brillo", "Escala de brilho", "Échelle de luminosité", "Helligkeitsskala"),
        "Game brightness. Made no difference in testing." to l("Brillo del juego. En las pruebas no cambió nada.", "Brilho do jogo. Nos testes não mudou nada.", "Luminosité du jeu. Aucun changement aux tests.", "Spielhelligkeit. Im Test keine Änderung."),
        "Color tone" to l("Tono de color", "Tom de cor", "Teinte", "Farbton"),
        "Image tone. Warm is easier on the eyes at night." to l("Tono de la imagen. Cálido cansa menos la vista de noche.", "Tom da imagem. Quente cansa menos a vista à noite.", "Teinte de l'image. Chaud fatigue moins les yeux la nuit.", "Farbton des Bildes. Warm schont nachts die Augen."),
        "Desaturation" to l("Desaturación", "Dessaturação", "Désaturation", "Entsättigung"),
        "Removes color from the image." to l("Quita color a la imagen.", "Tira cor da imagem.", "Retire de la couleur à l'image.", "Nimmt dem Bild Farbe."),
        "Night mode" to l("Modo nocturno", "Modo noturno", "Mode nuit", "Nachtmodus"),
        "Automatically warmer tone at night." to l("Tono más cálido automático por la noche.", "Tom mais quente automático à noite.", "Teinte plus chaude automatique la nuit.", "Automatisch wärmerer Farbton nachts."),
        "Record at full FPS" to l("Grabar a FPS completos", "Gravar com FPS completos", "Enregistrer à pleins FPS", "Mit vollen FPS aufnehmen"),
        "Your recordings come out at the same FPS as the game. Uses more power." to l("Los vídeos que grabes salen a los mismos FPS que el juego. Gasta más.", "Os vídeos que você gravar saem com os mesmos FPS do jogo. Gasta mais.", "Vos vidéos sont enregistrées aux mêmes FPS que le jeu. Consomme plus.", "Deine Aufnahmen haben dieselben FPS wie das Spiel. Verbraucht mehr."),

        // Automatic
        "Features that work on their own while you play. Each one is turned on separately." to l("Funciones que trabajan solas mientras juegas. Cada una se enciende por separado.", "Funções que trabalham sozinhas enquanto você joga. Cada uma é ativada separadamente.", "Des fonctions qui agissent seules pendant que vous jouez. Chacune s'active séparément.", "Funktionen, die beim Spielen von selbst arbeiten. Jede wird einzeln eingeschaltet."),
        "Auto saver" to l("Ahorro automático", "Economia automática", "Économie automatique", "Automatisches Sparen"),
        "On low battery it switches to Saver, and goes back to your profile when charging or after gaining 5 %." to l("Con poca batería pasa a Ahorro y vuelve a tu perfil al cargar o al subir 5 %.", "Com pouca bateria muda para Economia e volta ao seu perfil ao carregar ou ao subir 5 %.", "Batterie faible : passe en Économie et revient à votre profil en charge ou après +5 %.", "Bei niedrigem Akku wechselt es zu Sparen und zurück zu deinem Profil beim Laden oder nach +5 %."),
        "Turn on below" to l("Activar por debajo de", "Ativar abaixo de", "Activer en dessous de", "Aktivieren unter"),
        "Heat guard" to l("Protector de temperatura", "Proteção de temperatura", "Protection thermique", "Hitzeschutz"),
        "Steps down one level before the headset throttles itself, and goes back when the chip cools 3 °C." to l("Baja un escalón antes de que las gafas se frenen solas, y vuelve cuando el chip baja 3 °C.", "Desce um nível antes que o headset se limite sozinho, e volta quando o chip esfria 3 °C.", "Descend d'un cran avant que le casque ne se bride, et revient quand la puce refroidit de 3 °C.", "Geht eine Stufe zurück, bevor das Headset selbst drosselt, und wieder hoch, wenn der Chip 3 °C kühler ist."),
        "Chip limit" to l("Límite del chip", "Limite do chip", "Limite de la puce", "Chip-Grenze"),
        "Records play time and battery used per hour for each game and profile. Stored only on the headset." to l("Apunta tiempo de juego y batería gastada por hora en cada juego y perfil. Solo se guarda en las gafas.", "Registra tempo de jogo e bateria gasta por hora em cada jogo e perfil. Fica salvo só no headset.", "Enregistre le temps de jeu et la batterie consommée par heure pour chaque jeu et profil. Stocké uniquement sur le casque.", "Erfasst Spielzeit und Akkuverbrauch pro Stunde je Spiel und Profil. Wird nur auf dem Headset gespeichert."),
        "View statistics ›" to l("Ver estadísticas ›", "Ver estatísticas ›", "Voir les statistiques ›", "Statistiken ansehen ›"),
        "Backup" to l("Copia de seguridad", "Backup", "Sauvegarde", "Sicherung"),
        "Saves your profiles, assigned games and options to a file in the Downloads folder." to l("Guarda tus perfiles, juegos asignados y opciones en un archivo de la carpeta Descargas.", "Salva seus perfis, jogos atribuídos e opções em um arquivo na pasta Downloads.", "Enregistre vos profils, jeux attribués et options dans un fichier du dossier Téléchargements.", "Speichert deine Profile, zugewiesenen Spiele und Optionen in einer Datei im Ordner Downloads."),
        "Export" to l("Exportar", "Exportar", "Exporter", "Exportieren"),
        "Import" to l("Importar", "Importar", "Importer", "Importieren"),
        "App style" to l("Estilo de la app", "Estilo do app", "Style de l'app", "App-Stil"),
        "Only changes FrameTune's colors, not your games." to l("Solo cambia los colores de FrameTune, no los juegos.", "Só muda as cores do FrameTune, não os jogos.", "Ne change que les couleurs de FrameTune, pas les jeux.", "Ändert nur die Farben von FrameTune, nicht die Spiele."),
        "Service paused." to l("Servicio en pausa.", "Serviço em pausa.", "Service en pause.", "Dienst pausiert."),
        "Service active · checks the open game every 2 s and stops while the screen is off." to l("Servicio activo · revisa el juego abierto cada 2 s y se para con la pantalla apagada.", "Serviço ativo · verifica o jogo aberto a cada 2 s e para com a tela desligada.", "Service actif · vérifie le jeu ouvert toutes les 2 s et s'arrête écran éteint.", "Dienst aktiv · prüft alle 2 s das offene Spiel und pausiert bei ausgeschaltetem Display."),

        // Statistics
        "Battery used per hour of play, not counting time spent charging." to l("Batería gastada por hora de juego, sin contar el tiempo cargando.", "Bateria gasta por hora de jogo, sem contar o tempo carregando.", "Batterie consommée par heure de jeu, hors temps de charge.", "Akkuverbrauch pro Spielstunde, ohne Ladezeit."),
        "7 days" to l("7 días", "7 dias", "7 jours", "7 Tage"),
        "30 days" to l("30 días", "30 dias", "30 jours", "30 Tage"),
        "All" to l("Todo", "Tudo", "Tout", "Alles"),
        "Statistics are off. Turn them on in Automatic." to l("Las estadísticas están apagadas. Enciéndelas en Automático.", "As estatísticas estão desligadas. Ative-as em Automático.", "Les statistiques sont désactivées. Activez-les dans Automatique.", "Statistiken sind aus. Schalte sie unter Automatisch ein."),
        "Play time" to l("Tiempo de juego", "Tempo de jogo", "Temps de jeu", "Spielzeit"),
        "Average drain" to l("Gasto medio", "Consumo médio", "Consommation moyenne", "Ø Verbrauch"),
        "Most efficient profile" to l("Perfil que más ahorra", "Perfil que mais economiza", "Profil le plus économe", "Sparsamstes Profil"),
        "BY GAME AND PROFILE" to l("POR JUEGO Y PERFIL", "POR JOGO E PERFIL", "PAR JEU ET PROFIL", "NACH SPIEL UND PROFIL"),
        "No sessions recorded in this period yet." to l("Aún no hay partidas registradas en este periodo.", "Ainda não há sessões registradas neste período.", "Aucune session enregistrée sur cette période.", "In diesem Zeitraum wurden noch keine Sitzungen erfasst."),

        // Expert
        "Expert mode" to l("Modo experto", "Modo especialista", "Mode expert", "Expertenmodus"),
        "{0} hidden settings of your headset's graphics system." to l("{0} ajustes ocultos del sistema gráfico de tus gafas.", "{0} ajustes ocultos do sistema gráfico do seu headset.", "{0} réglages cachés du système graphique de votre casque.", "{0} versteckte Einstellungen des Grafiksystems deines Headsets."),
        "Reading settings…" to l("Leyendo ajustes…", "Lendo ajustes…", "Lecture des réglages…", "Einstellungen werden gelesen…"),
        "Search setting" to l("Buscar ajuste", "Buscar ajuste", "Rechercher un réglage", "Einstellung suchen"),
        "These settings are undocumented. Everything resets when you restart the headset, and Guardian is blocked." to l("Estos ajustes no están documentados. Todo se borra al reiniciar las gafas, y el Guardian está bloqueado.", "Estes ajustes não são documentados. Tudo é apagado ao reiniciar o headset, e o Guardian está bloqueado.", "Ces réglages ne sont pas documentés. Tout est effacé au redémarrage du casque, et le Guardian est bloqué.", "Diese Einstellungen sind nicht dokumentiert. Beim Neustart des Headsets wird alles zurückgesetzt, und Guardian ist gesperrt."),
        "Connect first (Connection screen)." to l("Conecta primero (pantalla Conexión).", "Conecte primeiro (tela Conexão).", "Connectez-vous d'abord (écran Connexion).", "Zuerst verbinden (Bildschirm Verbindung)."),
        "Pick a setting from the list." to l("Elige un ajuste de la lista.", "Escolha um ajuste da lista.", "Choisissez un réglage dans la liste.", "Wähle eine Einstellung aus der Liste."),
        "Before you continue" to l("Antes de seguir", "Antes de continuar", "Avant de continuer", "Bevor du fortfährst"),
        "Here you can change internal settings without limits. An odd value can make a game look bad or run worse. Nothing is permanent: restart the headset and everything goes back to how it was." to l("Aquí puedes cambiar ajustes internos sin límites. Un valor raro puede hacer que un juego se vea mal o vaya peor. Nada es permanente: reinicia las gafas y todo vuelve a como estaba.", "Aqui você pode mudar ajustes internos sem limites. Um valor estranho pode deixar um jogo feio ou mais lento. Nada é permanente: reinicie o headset e tudo volta ao normal.", "Ici, vous pouvez modifier des réglages internes sans limite. Une valeur inhabituelle peut dégrader l'image ou les performances d'un jeu. Rien n'est permanent : redémarrez le casque et tout redevient comme avant.", "Hier kannst du interne Einstellungen ohne Grenzen ändern. Ein ungewöhnlicher Wert kann ein Spiel schlechter aussehen oder laufen lassen. Nichts ist dauerhaft: Starte das Headset neu, und alles ist wie vorher."),
        "Got it" to l("Entendido", "Entendi", "Compris", "Verstanden"),
        "SELECTED SETTING" to l("AJUSTE SELECCIONADO", "AJUSTE SELECIONADO", "RÉGLAGE SÉLECTIONNÉ", "AUSGEWÄHLTE EINSTELLUNG"),
        "Current value" to l("Valor actual", "Valor atual", "Valeur actuelle", "Aktueller Wert"),
        "no value" to l("sin valor", "sem valor", "aucune valeur", "kein Wert"),
        "New value" to l("Nuevo valor", "Novo valor", "Nouvelle valeur", "Neuer Wert"),
        "Letters, numbers and . , : - _ only (max. 64)." to l("Solo letras, números y . , : - _ (máx. 64).", "Apenas letras, números e . , : - _ (máx. 64).", "Lettres, chiffres et . , : - _ uniquement (max. 64).", "Nur Buchstaben, Zahlen und . , : - _ (max. 64)."),
        "Value not allowed" to l("Valor no permitido", "Valor não permitido", "Valeur non autorisée", "Wert nicht erlaubt"),
        "Applied" to l("Aplicado", "Aplicado", "Appliqué", "Angewendet"),
        "Couldn't apply it. Are you connected?" to l("No se pudo aplicar. ¿Estás conectado?", "Não foi possível aplicar. Você está conectado?", "Impossible d'appliquer. Êtes-vous connecté ?", "Konnte nicht angewendet werden. Bist du verbunden?"),
        "Apply" to l("Aplicar", "Aplicar", "Appliquer", "Anwenden"),
        "Clear value" to l("Quitar valor", "Remover valor", "Effacer la valeur", "Wert entfernen"),
        "Create your own profile to save settings" to l("Crea un perfil propio para guardar ajustes", "Crie um perfil próprio para salvar ajustes", "Créez votre propre profil pour enregistrer des réglages", "Erstelle ein eigenes Profil, um Einstellungen zu speichern"),
        "Add to a profile" to l("Añadir a un perfil", "Adicionar a um perfil", "Ajouter à un profil", "Zu einem Profil hinzufügen"),
        "Added to {0}" to l("Añadido a {0}", "Adicionado a {0}", "Ajouté à {0}", "Zu {0} hinzugefügt"),

        // Connection
        "FrameTune changes settings through your own headset's debugging. Nothing leaves it." to l("FrameTune cambia los ajustes a través de la depuración de tus propias gafas. Nada sale de ellas.", "O FrameTune muda os ajustes pela depuração do seu próprio headset. Nada sai dele.", "FrameTune modifie les réglages via le débogage de votre propre casque. Rien n'en sort.", "FrameTune ändert Einstellungen über das Debugging deines eigenen Headsets. Nichts verlässt es."),
        "Debugging on · 127.0.0.1 · reconnects by itself after a restart" to l("Depuración activa · 127.0.0.1 · se reconecta sola tras reiniciar", "Depuração ativa · 127.0.0.1 · reconecta sozinha após reiniciar", "Débogage actif · 127.0.0.1 · se reconnecte seul après redémarrage", "Debugging aktiv · 127.0.0.1 · verbindet sich nach einem Neustart selbst"),
        "Press Reconnect. If the \"Allow debugging\" or \"Always allow on this network\" prompt appears, accept it." to l("Pulsa Reconectar. Si sale el aviso \"Permitir depuración\" o \"Permitir siempre en esta red\", acéptalo.", "Toque em Reconectar. Se aparecer o aviso \"Permitir depuração\" ou \"Sempre permitir nesta rede\", aceite.", "Appuyez sur Reconnecter. Si l'invite « Autoriser le débogage » ou « Toujours autoriser sur ce réseau » apparaît, acceptez-la.", "Tippe auf Neu verbinden. Wenn „Debugging zulassen“ oder „In diesem Netzwerk immer zulassen“ erscheint, bestätige es."),
        "Step 1 with the PC is still missing." to l("Falta el paso 1 con el PC.", "Falta o passo 1 com o PC.", "L'étape 1 avec le PC n'est pas faite.", "Schritt 1 am PC fehlt noch."),
        "Reconnect" to l("Reconectar", "Reconectar", "Reconnecter", "Neu verbinden"),
        "STEP 1 · WITH A PC, ONCE" to l("PASO 1 · CON EL PC, UNA VEZ", "PASSO 1 · COM O PC, UMA VEZ", "ÉTAPE 1 · AVEC LE PC, UNE FOIS", "SCHRITT 1 · AM PC, EINMALIG"),
        "Give the app permission" to l("Dar permiso a la app", "Dar permissão ao app", "Autoriser l'app", "Der App die Berechtigung geben"),
        "Connect the headset over USB and run:" to l("Conecta las gafas por USB y ejecuta:", "Conecte o headset por USB e execute:", "Branchez le casque en USB et exécutez :", "Verbinde das Headset per USB und führe aus:"),
        "STEP 2 · ON THE HEADSET" to l("PASO 2 · EN LAS GAFAS", "PASSO 2 · NO HEADSET", "ÉTAPE 2 · SUR LE CASQUE", "SCHRITT 2 · AM HEADSET"),
        "Accept the prompts" to l("Aceptar los avisos", "Aceitar os avisos", "Accepter les invites", "Hinweise bestätigen"),
        "\"Allow debugging?\" → tick always allow. And \"Always allow on this network\"." to l("\"¿Permitir depuración?\" → marca permitir siempre. Y \"Permitir siempre en esta red\".", "\"Permitir depuração?\" → marque sempre permitir. E \"Sempre permitir nesta rede\".", "« Autoriser le débogage ? » → cochez toujours autoriser. Et « Toujours autoriser sur ce réseau ».", "„Debugging zulassen?“ → immer zulassen ankreuzen. Und „In diesem Netzwerk immer zulassen“."),
        "AFTER A RESTART" to l("TRAS REINICIAR", "APÓS REINICIAR", "APRÈS REDÉMARRAGE", "NACH EINEM NEUSTART"),
        "On startup, FrameTune turns wireless debugging back on and applies your profile. If the network prompt appears, accept it." to l("Al encenderse, FrameTune reactiva la depuración inalámbrica y aplica tu perfil. Si sale el aviso de red, acéptalo.", "Ao ligar, o FrameTune reativa a depuração sem fio e aplica seu perfil. Se aparecer o aviso de rede, aceite.", "Au démarrage, FrameTune réactive le débogage sans fil et applique votre profil. Si l'invite réseau apparaît, acceptez-la.", "Beim Start schaltet FrameTune das kabellose Debugging wieder ein und wendet dein Profil an. Wenn der Netzwerkhinweis erscheint, bestätige ihn."),
        "Wi-Fi must be on" to l("El WiFi tiene que estar encendido", "O Wi-Fi precisa estar ligado", "Le Wi-Fi doit être activé", "WLAN muss eingeschaltet sein"),
        "No internet needed: the headset just has to be connected to a network." to l("No hace falta internet: solo que las gafas estén conectadas a una red.", "Não precisa de internet: só que o headset esteja conectado a uma rede.", "Pas besoin d'internet : le casque doit juste être connecté à un réseau.", "Kein Internet nötig: Das Headset muss nur mit einem Netzwerk verbunden sein."),
        "Something wrong?" to l("¿Algo falla?", "Algo deu errado?", "Un problème ?", "Funktioniert etwas nicht?"),
        "Creates a report with the version, your headset model and the app's latest messages. It's saved to Downloads; nothing is sent automatically." to l("Crea un informe con la versión, tu modelo de gafas y los últimos mensajes de la app. Se guarda en Descargas; no se envía nada solo.", "Cria um relatório com a versão, o modelo do seu headset e as últimas mensagens do app. Fica salvo em Downloads; nada é enviado sozinho.", "Crée un rapport avec la version, votre modèle de casque et les derniers messages de l'app. Il est enregistré dans Téléchargements ; rien n'est envoyé automatiquement.", "Erstellt einen Bericht mit Version, Headset-Modell und den letzten App-Meldungen. Er wird unter Downloads gespeichert; nichts wird automatisch gesendet."),
        "Send it to {0} on Discord." to l("Mándalo a {0} por Discord.", "Envie para {0} no Discord.", "Envoyez-le à {0} sur Discord.", "Schick ihn an {0} auf Discord."),
        "Create report" to l("Crear informe", "Criar relatório", "Créer un rapport", "Bericht erstellen"),
        "Not a Meta app. Use at your own risk." to l("No es una app de Meta. Úsala bajo tu responsabilidad.", "Não é um app da Meta. Use por sua conta e risco.", "Ce n'est pas une app de Meta. Utilisation à vos risques.", "Keine App von Meta. Nutzung auf eigene Gefahr."),
        "Uses libadb-android, Conscrypt, Jetpack Compose and kotlinx (Apache 2.0), and Bouncy Castle (MIT)." to l("Usa libadb-android, Conscrypt, Jetpack Compose y kotlinx (Apache 2.0) y Bouncy Castle (MIT).", "Usa libadb-android, Conscrypt, Jetpack Compose e kotlinx (Apache 2.0) e Bouncy Castle (MIT).", "Utilise libadb-android, Conscrypt, Jetpack Compose et kotlinx (Apache 2.0), et Bouncy Castle (MIT).", "Verwendet libadb-android, Conscrypt, Jetpack Compose und kotlinx (Apache 2.0) sowie Bouncy Castle (MIT)."),
        "Done" to l("Hecho", "Feito", "Fait", "Erledigt"),
        "Pending" to l("Pendiente", "Pendente", "En attente", "Offen"),

        // Messages
        "Couldn't open the game" to l("No se pudo abrir el juego", "Não foi possível abrir o jogo", "Impossible d'ouvrir le jeu", "Spiel konnte nicht geöffnet werden"),
        "Factory settings restored. FrameTune paused." to l("Ajustes de fábrica restaurados. FrameTune en pausa.", "Ajustes padrão restaurados. FrameTune em pausa.", "Réglages d'usine restaurés. FrameTune en pause.", "Werkseinstellungen wiederhergestellt. FrameTune pausiert."),
        "Not connected: couldn't reset" to l("Sin conexión: no se pudo restaurar", "Sem conexão: não foi possível restaurar", "Non connecté : réinitialisation impossible", "Nicht verbunden: Zurücksetzen fehlgeschlagen"),
        "Couldn't connect. Check Wi-Fi and accept the debugging prompt." to l("No se pudo conectar. Revisa el WiFi y acepta el aviso de depuración.", "Não foi possível conectar. Verifique o Wi-Fi e aceite o aviso de depuração.", "Connexion impossible. Vérifiez le Wi-Fi et acceptez l'invite de débogage.", "Verbindung fehlgeschlagen. Prüfe das WLAN und bestätige den Debugging-Hinweis."),
        "Backup saved to Downloads" to l("Copia guardada en Descargas", "Backup salvo em Downloads", "Sauvegarde enregistrée dans Téléchargements", "Sicherung unter Downloads gespeichert"),
        "Couldn't save the backup" to l("No se pudo guardar la copia", "Não foi possível salvar o backup", "Impossible d'enregistrer la sauvegarde", "Sicherung konnte nicht gespeichert werden"),
        "Report saved to Downloads: {0}." to l("Informe guardado en Descargas: {0}.", "Relatório salvo em Downloads: {0}.", "Rapport enregistré dans Téléchargements : {0}.", "Bericht unter Downloads gespeichert: {0}."),
        "Couldn't create the report" to l("No se pudo crear el informe", "Não foi possível criar o relatório", "Impossible de créer le rapport", "Bericht konnte nicht erstellt werden"),
        "Backup imported" to l("Copia importada", "Backup importado", "Sauvegarde importée", "Sicherung importiert"),
        "That file isn't a valid backup. Nothing was changed." to l("Ese archivo no es una copia válida. No se ha cambiado nada.", "Esse arquivo não é um backup válido. Nada foi alterado.", "Ce fichier n'est pas une sauvegarde valide. Rien n'a été modifié.", "Diese Datei ist keine gültige Sicherung. Nichts wurde geändert."),
        "Connect first to read the settings" to l("Conecta primero para leer los ajustes", "Conecte primeiro para ler os ajustes", "Connectez-vous d'abord pour lire les réglages", "Zuerst verbinden, um die Einstellungen zu lesen"),
    )
}

fun tr(en: String, vararg args: Any?): String = I18n.tr(en, *args)

/** Display name: built-in profiles are translated, the user's are not. */
val Profile.shown: String get() = if (builtIn) tr(name) else name

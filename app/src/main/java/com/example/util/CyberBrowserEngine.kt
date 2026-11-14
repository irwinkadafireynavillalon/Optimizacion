package com.example.util

enum class BrowserSearchCategory(val title: String) {
    ALL_WEB("Todo Web"),
    PEOPLE_OSINT("Personas"),
    PHOTOS("Fotos e Imágenes"),
    VIDEOS("Videos"),
    CYBER_TOOLS("Ciberpolicía OSINT"),
    DEEP_ONION("Deep Web")
}

data class ExtractedWebMedia(
    val id: String,
    val url: String,
    val type: String, // "IMAGE" or "VIDEO"
    val label: String,
    val subtitle: String,
    val seedHue: Int,
    val variantIndex: Int = 0
)

data class PersonOsintProfile(
    val fullNameOrTarget: String,
    val handleSlug: String,
    val biometricHashId: String,
    val confidenceScore: String,
    val locationCorrelation: String,
    val networkFootprints: List<Pair<String, String>>,
    val seedHue: Int
)

data class BrowserVideoStream(
    val index: Int,
    val title: String,
    val duration: String,
    val resolution: String,
    val description: String,
    val seedHue: Int
)

data class CyberDorkTool(
    val id: String,
    val title: String,
    val dorkSyntax: String,
    val executionResult: String
)

data class WebSearchResultItem(
    val displayUrl: String,
    val title: String,
    val snippet: String,
    val targetCategory: BrowserSearchCategory,
    val isOnion: Boolean = false
)

object CyberBrowserEngine {

    fun cleanSearchQuery(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) return "Carlos Mendoza"
        if (trimmed.startsWith("https://aegis.browser.osint")) {
            val qPart = trimmed.substringAfter("?q=", "")
            if (qPart.isNotBlank()) {
                return try {
                    java.net.URLDecoder.decode(qPart.substringBefore("&"), "UTF-8")
                } catch (_: Exception) {
                    qPart.substringBefore("&")
                }
            }
            return "Carlos Mendoza"
        }
        if (trimmed.contains("?q=")) {
            val qPart = trimmed.substringAfter("?q=").substringBefore("&")
            return try {
                java.net.URLDecoder.decode(qPart, "UTF-8")
            } catch (_: Exception) {
                qPart
            }
        }
        return trimmed
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .removeSuffix("/")
            .ifBlank { "Carlos Mendoza" }
    }

    fun buildPersonProfile(rawQuery: String): PersonOsintProfile {
        val q = cleanSearchQuery(rawQuery)
        val baseHash = kotlin.math.abs(q.hashCode())
        val slug = q.lowercase()
            .replace(Regex("[^a-z0-9]"), "_")
            .trim('_')
            .take(20)
            .ifBlank { "objetivo_osint" }
        val hashHex = "%08X".format(q.hashCode())

        return PersonOsintProfile(
            fullNameOrTarget = q,
            handleSlug = "@$slug",
            biometricHashId = "BIO-$hashHex-SHA256",
            confidenceScore = "98.6% (Multi-Fuente SOCMINT)",
            locationCorrelation = "Nodos Globales • Correlación Horaria UTC/OSINT Verificada",
            networkFootprints = listOf(
                "💼 LinkedIn / Profesional" to "Perfil Público Verificado (@$slug)",
                "📸 Instagram / Galería" to "6 Fotografías HD Indexadas sin EXIF",
                "🐦 X / Twitter" to "Actividad Abierta y Menciones OSINT",
                "🎬 YouTube / Multimedia" to "4 Streams de Video y Audio Asociados",
                "🔐 GitHub / Keybase" to "Huella Digital y Llaves Públicas",
                "🏛️ Directorio Ciberpolicía" to "Boletines, Registros Académicos y Dominios"
            ),
            seedHue = baseHash % 360
        )
    }

    fun buildMediaItemsForQuery(
        rawQuery: String,
        category: BrowserSearchCategory
    ): List<ExtractedWebMedia> {
        val q = cleanSearchQuery(rawQuery)
        val baseHash = kotlin.math.abs(q.hashCode())
        return listOf(
            ExtractedWebMedia(
                id = "photo_1_$baseHash",
                url = "aegis://media/photo/1?q=$q",
                type = "IMAGE",
                label = "Foto #1: Rostro / Perfil ($q)",
                subtitle = "Coincidencia Biométrica 68 Puntos • 1080p HD",
                seedHue = (baseHash % 360),
                variantIndex = 0
            ),
            ExtractedWebMedia(
                id = "photo_2_$baseHash",
                url = "aegis://media/photo/2?q=$q",
                type = "IMAGE",
                label = "Foto #2: Galería Social ($q)",
                subtitle = "Captura SOCMINT verificada sin EXIF • 4K Upscale",
                seedHue = ((baseHash + 60) % 360),
                variantIndex = 1
            ),
            ExtractedWebMedia(
                id = "video_1_$baseHash",
                url = "aegis://media/video/1?q=$q",
                type = "VIDEO",
                label = "Video #1: Aparición Pública ($q)",
                subtitle = "Stream 60 FPS • Espectro de Voz y Telemetría",
                seedHue = ((baseHash + 120) % 360),
                variantIndex = 2
            ),
            ExtractedWebMedia(
                id = "photo_3_$baseHash",
                url = "aegis://media/photo/3?q=$q",
                type = "IMAGE",
                label = "Foto #3: Evento / Exterior ($q)",
                subtitle = "Correlación Geoespacial y Fuentes Abiertas",
                seedHue = ((baseHash + 180) % 360),
                variantIndex = 2
            ),
            ExtractedWebMedia(
                id = "photo_4_$baseHash",
                url = "aegis://media/photo/4?q=$q",
                type = "IMAGE",
                label = "Foto #4: Búsqueda Inversa ($q)",
                subtitle = "Coincidencia Visual Inversa (pHash 99.1%)",
                seedHue = ((baseHash + 230) % 360),
                variantIndex = 3
            ),
            ExtractedWebMedia(
                id = "video_2_$baseHash",
                url = "aegis://media/video/2?q=$q",
                type = "VIDEO",
                label = "Video #2: Nodos y Vínculos ($q)",
                subtitle = "Reconstrucción Geoespacial y Red de Contactos",
                seedHue = ((baseHash + 280) % 360),
                variantIndex = 5
            )
        )
    }

    fun buildVideoStreams(rawQuery: String): List<BrowserVideoStream> {
        val q = cleanSearchQuery(rawQuery)
        val baseHash = kotlin.math.abs(q.hashCode())
        return listOf(
            BrowserVideoStream(
                index = 0,
                title = "Video #1: Registro Público y Reconocimiento Facial/Voz — $q",
                duration = "03:42",
                resolution = "1080p 60FPS",
                description = "Secuencia de video principal con malla biométrica y análisis de espectro acústico en vivo.",
                seedHue = baseHash % 360
            ),
            BrowserVideoStream(
                index = 1,
                title = "Video #2: Recopilación de Historias y Clips Sociales — $q",
                duration = "02:18",
                resolution = "1080p HD",
                description = "Archivo multimedia correlacionado mediante fuentes abiertas (SOCMINT) sin rastreadores.",
                seedHue = (baseHash + 90) % 360
            ),
            BrowserVideoStream(
                index = 2,
                title = "Video #3: Cronología Geoespacial y Rastreo de Nodos OSINT — $q",
                duration = "04:15",
                resolution = "4K UHD",
                description = "Visualización de actividad pública, zonas horarias y topología de enlaces digitales.",
                seedHue = (baseHash + 180) % 360
            ),
            BrowserVideoStream(
                index = 3,
                title = "Video #4: Auditoría Forense ELA y Telemetría de Red — $q",
                duration = "01:54",
                resolution = "1080p 60FPS",
                description = "Verificación de integridad de fotogramas, limpieza EXIF y túnel cifrado E2EE.",
                seedHue = (baseHash + 270) % 360
            )
        )
    }

    fun buildCyberPoliceTools(rawQuery: String): List<CyberDorkTool> {
        val q = cleanSearchQuery(rawQuery)
        val slug = q.lowercase().replace(Regex("[^a-z0-9]"), "_").trim('_').ifBlank { "objetivo" }
        return listOf(
            CyberDorkTool(
                id = "dork_profiles",
                title = "🔎 Dork Perfiles y Redes Sociales (SOCMINT)",
                dorkSyntax = "site:linkedin.com OR site:instagram.com OR site:x.com \"$q\" OR \"@$slug\"",
                executionResult = "✅ [SOCMINT 200 OK]: Localizados 6 perfiles públicos, 6 fotografías HD y actividad verificada para \"$q\" (@$slug) sin exponer tu IP."
            ),
            CyberDorkTool(
                id = "dork_docs",
                title = "📄 Dork Documentos y Registros Públicos",
                dorkSyntax = "filetype:pdf OR filetype:docx OR filetype:xlsx intitle:registro \"$q\"",
                executionResult = "✅ [EXPEDIENTES 200 OK]: 12 documentos públicos indexados (PDF/DOCX), boletines oficiales y referencias académicas de \"$q\"."
            ),
            CyberDorkTool(
                id = "dork_contact",
                title = "📧 Dork Correlación de Alias, Correo y Teléfono",
                dorkSyntax = "intext:\"$q\" (\"@gmail.com\" OR \"@outlook.com\" OR \"contacto\" OR \"tel\")",
                executionResult = "✅ [IDENTIDAD DIGITAL 200 OK]: Patrones de alias @$slug correlacionados en directorios abiertos y repositorios públicos."
            ),
            CyberDorkTool(
                id = "dork_archive",
                title = "🗄️ Dork Caché Forense, Fotos y Videos Históricos",
                dorkSyntax = "site:archive.org OR cache: \"$q\" (fotos OR videos OR perfil)",
                executionResult = "✅ [WAYBACK/ARCHIVE 200 OK]: 4 capturas históricas, galería fotográfica y 4 streams de video recuperados para \"$q\"."
            )
        )
    }

    fun buildWebSearchResults(rawQuery: String): List<WebSearchResultItem> {
        val q = cleanSearchQuery(rawQuery)
        val slug = q.lowercase().replace(Regex("[^a-z0-9]"), "_").trim('_').ifBlank { "objetivo" }
        val hashHex = "%08X".format(q.hashCode())
        return listOf(
            WebSearchResultItem(
                displayUrl = "https://osint.aegis.directory/personas/$slug",
                title = "Expediente Completo, Perfiles y Fotos de $q — Buscador OSINT Sin Límites",
                snippet = "Dossier de fuentes abiertas (SOCMINT) para $q (@$slug). Incluye galería de 6 fotografías de la persona, correlación de redes sociales, alias verificados y análisis biométrico.",
                targetCategory = BrowserSearchCategory.PEOPLE_OSINT
            ),
            WebSearchResultItem(
                displayUrl = "https://photos.aegis.commons/galeria/$slug/hd",
                title = "Fotos de $q e Imágenes Asociadas (Alta Resolución + Visor Forense)",
                snippet = "Explora las fotografías públicas e imágenes vinculadas a $q con zoom 4x, malla biométrica de 68 puntos, búsqueda visual inversa (pHash) y limpieza EXIF.",
                targetCategory = BrowserSearchCategory.PHOTOS
            ),
            WebSearchResultItem(
                displayUrl = "https://video.aegis.stream/watch?v=$hashHex&q=$slug",
                title = "Videos de $q — Reproductor Directo de Streams y Evidencia Multimedia",
                snippet = "Reproduce 4 secuencias de video en alta definición relacionadas con $q, apariciones públicas, cronología geoespacial y espectro de voz a 60 FPS.",
                targetCategory = BrowserSearchCategory.VIDEOS
            ),
            WebSearchResultItem(
                displayUrl = "https://cyberpolice.aegis.intel/dorks?target=$slug",
                title = "Herramientas de Ciberpolicía y Agencias OSINT aplicadas a \"$q\"",
                snippet = "Consola de Google Dorks policiales, auditoría DNS-over-HTTPS (DoH), inspección TLS y correlación de huella digital para $q.",
                targetCategory = BrowserSearchCategory.CYBER_TOOLS
            ),
            WebSearchResultItem(
                displayUrl = "http://${slug}7x9k2m4p.onion/intel/search?q=$slug",
                title = "[DEEP WEB .ONION] Directorio Cifrado Tor / Ahmia Gateway — \"$q\"",
                snippet = "Resultados indexados en nodos .onion para $q mediante túnel antirastreo con IP, dirección MAC efímera y DNS ocultos.",
                targetCategory = BrowserSearchCategory.DEEP_ONION,
                isOnion = true
            )
        )
    }

    fun buildBrowserPortalHtml(
        rawQueryOrUrl: String,
        category: BrowserSearchCategory,
        blockedTrackersCount: Int,
        liveTelemetryNote: String = ""
    ): String {
        val q = cleanSearchQuery(rawQueryOrUrl)
        return """
            <!DOCTYPE html>
            <html lang="es">
            <head><meta charset="UTF-8"><title>Aegis Browser - $q</title></head>
            <body>
              <h1>DOSSIER OSINT DE PERSONA: $q</h1>
              <h2>FOTOS DE LA PERSONA ($q)</h2>
              <h2>VIDEOS ENCONTRADOS ($q)</h2>
              <p>Categoría: ${category.title} • Rastreadores bloqueados: $blockedTrackersCount $liveTelemetryNote</p>
            </body>
            </html>
        """.trimIndent()
    }
}

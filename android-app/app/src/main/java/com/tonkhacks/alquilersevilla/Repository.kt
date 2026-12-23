package com.tonkhacks.alquilersevilla

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Repository {
    const val REMOTE_JSON_URL =
        "https://raw.githubusercontent.com/TonkHacks/alquiler-sevilla-brenes/main/data/candidatos.json"

    private const val PREFS_NAME = "alquiler_svq_prefs"
    private const val KEY_CACHED_JSON = "cached_json"
    private const val KEY_SEEN_IDS = "seen_ids"
    private const val KEY_SEEN_RETIRED_IDS = "seen_retired_ids"
    private const val KEY_LAST_SYNC_TEXT = "last_sync_text"

    fun loadLocalPayload(context: Context): ListingPayload {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cached = prefs.getString(KEY_CACHED_JSON, null)
        val raw = if (!cached.isNullOrBlank()) {
            cached
        } else {
            context.assets.open("candidatos.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
        val payload = parsePayload(raw)
        val editor = prefs.edit()
        var changed = false
        if (!prefs.contains(KEY_SEEN_IDS)) {
            editor.putStringSet(KEY_SEEN_IDS, payload.candidatos.map { it.id }.toSet())
            changed = true
        }
        if (!prefs.contains(KEY_SEEN_RETIRED_IDS)) {
            editor.putStringSet(KEY_SEEN_RETIRED_IDS, payload.retirados.map { it.id }.toSet())
            changed = true
        }
        if (changed) editor.apply()
        return payload
    }

    fun getLastSyncText(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAST_SYNC_TEXT, null)
    }

    fun fetchRemoteAndCompare(context: Context): SyncResult {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val previousRaw = prefs.getString(KEY_CACHED_JSON, null)
        val previousCandidatesById = if (!previousRaw.isNullOrBlank()) {
            runCatching { parsePayload(previousRaw).candidatos.associateBy { it.id } }.getOrDefault(emptyMap())
        } else {
            emptyMap()
        }

        val urlWithTs = "$REMOTE_JSON_URL?t=${System.currentTimeMillis()}"
        val connection = (URL(urlWithTs).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 15_000
            useCaches = false
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("Pragma", "no-cache")
        }

        val body = try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code al descargar candidatos.json")
            }
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }

        val payload = parsePayload(body)
        val hasSeenBefore = prefs.contains(KEY_SEEN_IDS)
        val seenIds = prefs.getStringSet(KEY_SEEN_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()
        val seenRetiredIds = prefs.getStringSet(KEY_SEEN_RETIRED_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()

        val currentActiveIds = payload.candidatos.map { it.id }.toSet()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale("es", "ES")).format(Date())

        val newCandidates = if (hasSeenBefore) {
            payload.candidatos.filter { !seenIds.contains(it.id) }
        } else {
            emptyList()
        }

        val newlyRetired = if (hasSeenBefore) {
            val fromArray = payload.retirados.filter { !seenRetiredIds.contains(it.id) }
            val explicitIds = payload.retirados.map { it.id }.toSet()
            val synthetic = previousCandidatesById.values
                .filter { !currentActiveIds.contains(it.id) && !explicitIds.contains(it.id) && !seenRetiredIds.contains(it.id) }
                .map { prev ->
                    RetiredListing(
                        id = prev.id,
                        titulo = prev.titulo,
                        portal = prev.portal,
                        ubicacion = prev.ubicacion,
                        municipio = prev.municipio,
                        nivelSeguridad = prev.nivelSeguridad,
                        precioMensualEur = prev.precioMensualEur,
                        habitaciones = prev.habitaciones,
                        metrosM2 = prev.metrosM2,
                        fechaRetirada = today,
                        motivoRetirada = "Ya no aparece en la lista activa",
                        enlace = prev.enlace
                    )
                }
            fromArray + synthetic
        } else {
            emptyList()
        }

        seenIds.addAll(currentActiveIds)
        seenRetiredIds.addAll(payload.retirados.map { it.id })
        seenRetiredIds.addAll(newlyRetired.map { it.id })

        val nowLabel = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "ES")).format(Date())

        prefs.edit()
            .putString(KEY_CACHED_JSON, body)
            .putStringSet(KEY_SEEN_IDS, seenIds)
            .putStringSet(KEY_SEEN_RETIRED_IDS, seenRetiredIds)
            .putString(KEY_LAST_SYNC_TEXT, nowLabel)
            .apply()

        return SyncResult(
            payload = payload,
            newCandidates = newCandidates,
            newlyRetired = newlyRetired
        )
    }

    private fun parsePayload(rawJson: String): ListingPayload {
        val root = JSONObject(rawJson)
        val updated = root.optString("ultima_actualizacion", "")
        val candArray = root.optJSONArray("candidatos")
        val candidatos = mutableListOf<Candidate>()
        if (candArray != null) {
            for (i in 0 until candArray.length()) {
                val obj = candArray.getJSONObject(i)
                val banos = if (obj.isNull("banos")) null else obj.optInt("banos")
                val metros = if (obj.isNull("metros_m2")) null else obj.optInt("metros_m2")
                candidatos.add(
                    Candidate(
                        id = obj.optString("id"),
                        titulo = obj.optString("titulo"),
                        portal = obj.optString("portal"),
                        ubicacion = obj.optString("ubicacion"),
                        municipio = obj.optString("municipio"),
                        barrioOCalle = obj.optString("barrio_o_calle"),
                        nivelSeguridad = obj.optInt("nivel_seguridad", 3),
                        justificacionSeguridad = obj.optString("justificacion_seguridad"),
                        precioMensualEur = obj.optInt("precio_mensual_eur", 0),
                        habitaciones = obj.optInt("habitaciones", 0),
                        banos = banos,
                        metrosM2 = metros,
                        fianza = obj.optString("fianza", "Consultar"),
                        mascotas = obj.optString("mascotas", "No indicado — preguntar"),
                        tipoContrato = obj.optString("tipo_contrato", "Consultar"),
                        condicionesEspeciales = obj.optString("condiciones_especiales", ""),
                        enlace = obj.optString("enlace"),
                        enlaceTipo = obj.optString("enlace_tipo", "busqueda_portal"),
                        verificacionFuente = obj.optString("verificacion_fuente", ""),
                        primeraDeteccion = obj.optString("primera_deteccion"),
                        ultimaVerificacion = obj.optString("ultima_verificacion"),
                        estado = obj.optString("estado", "ACTIVO")
                    )
                )
            }
        }

        val retArray = root.optJSONArray("retirados")
        val retirados = mutableListOf<RetiredListing>()
        if (retArray != null) {
            for (i in 0 until retArray.length()) {
                val obj = retArray.getJSONObject(i)
                val metros = if (obj.isNull("metros_m2")) null else obj.optInt("metros_m2")
                retirados.add(
                    RetiredListing(
                        id = obj.optString("id", "ret-$i"),
                        titulo = obj.optString("titulo"),
                        portal = obj.optString("portal", ""),
                        ubicacion = obj.optString("ubicacion", ""),
                        municipio = obj.optString("municipio", ""),
                        nivelSeguridad = obj.optInt("nivel_seguridad", 3),
                        precioMensualEur = obj.optInt("precio_mensual_eur", 0),
                        habitaciones = obj.optInt("habitaciones", 0),
                        metrosM2 = metros,
                        fechaRetirada = obj.optString("fecha_retirada", ""),
                        motivoRetirada = obj.optString("motivo_retirada", "Ya no aparece activo en los portales"),
                        enlace = obj.optString("enlace", "")
                    )
                )
            }
        }

        val discArray = root.optJSONArray("descartados")
        val descartados = mutableListOf<DiscardedListing>()
        if (discArray != null) {
            for (i in 0 until discArray.length()) {
                val obj = discArray.getJSONObject(i)
                descartados.add(
                    DiscardedListing(
                        titulo = obj.optString("titulo"),
                        precioEur = obj.optInt("precio_eur", 0),
                        habitaciones = obj.optInt("habitaciones", 0),
                        motivo = obj.optString("motivo")
                    )
                )
            }
        }

        val sorted = candidatos.sortedWith(compareBy<Candidate> { it.nivelSeguridad }.thenBy { it.precioMensualEur })
        val sortedRetired = retirados.sortedByDescending { it.fechaRetirada }
        return ListingPayload(
            ultimaActualizacion = updated,
            candidatos = sorted,
            retirados = sortedRetired,
            descartados = descartados
        )
    }

    fun getSafetyTiers(): List<SafetyTier> = listOf(
        SafetyTier(
            level = 0,
            title = "Cómo se calculan estos niveles",
            summary = "El Balance de Criminalidad del Ministerio del Interior publica datos por municipio completo (no por barrio). Para priorizar calle a calle se cruzan 4 fuentes: Ministerio del Interior, INE / ERACIS (Junta de Andalucía), operativos de Policía Nacional / Guardia Civil e informes Unespa, y hemeroteca local reciente (2024–2026).",
            zones = "Orden automático de la lista: Nivel 1 → Nivel 5, y a igualdad de nivel por precio ascendente."
        ),
        SafetyTier(
            level = 1,
            title = "Nivel 1 · Muy Alta (Prioridad máxima)",
            summary = "Zonas residenciales consolidadas de renta media-alta/alta, ambiente familiar y muy baja conflictividad de día y de noche.",
            zones = "Los Remedios, El Porvenir, Huerta de la Salud, Santa Clara, Heliópolis / Los Bermejales (en chalets acomodados vigilar robos oportunistas en viviendas, sin violencia callejera)."
        ),
        SafetyTier(
            level = 2,
            title = "Nivel 2 · Alta (Zonas muy seguras)",
            summary = "Barrios tranquilos y comerciales. Solo precaución habitual frente a hurtos al descuido o robos ocasionales en garajes.",
            zones = "Nervión, Triana, Bellavista, Casco Antiguo (carterismo turístico, poca violencia grave), San Pablo–Santa Justa, Sevilla Este residencial."
        ),
        SafetyTier(
            level = 3,
            title = "Nivel 3 · Media / Estándar urbano",
            summary = "Barrios populares consolidados o pueblos tranquilos con incidencias puntuales. Conviene valorar la calle exacta al visitar.",
            zones = "Macarena (Pío XII / Cruz Roja), Pino Montano, San Jerónimo, Rochelambert, Cerro del Águila y Brenes (localidad tranquila en general, con alerta 2025–ene 2026 por asaltos/tirones en el entorno de la estación de tren)."
        ),
        SafetyTier(
            level = 4,
            title = "Nivel 4 · Baja / Precaución alta",
            summary = "Denuncias frecuentes de okupaciones ilegales, robos reiterados en trasteros/garajes, falta de vigilancia o persecuciones policiales.",
            zones = "Padre Pío–Palmete y Parque Alcosa (especialmente lindando con el Parque del Tamarguillo)."
        ),
        SafetyTier(
            level = 5,
            title = "Nivel 5 · Muy baja / Evitar",
            summary = "Focos históricos de exclusión social severa, narcotráfico o conflictividad continua con operativos especiales frecuentes.",
            zones = "Polígono Sur (Tres Mil Viviendas), Tres Barrios–Amate (Los Pajaritos / La Candelaria), Torreblanca, Polígono Norte / El Vacie."
        )
    )

    fun getPortals(): List<PortalEntry> = listOf(
        PortalEntry("Prefiltrado · Brenes", "Idealista Brenes", "https://www.idealista.com/alquiler-viviendas/brenes-sevilla/", "Todo el alquiler activo en Brenes."),
        PortalEntry("Prefiltrado · Brenes", "Fotocasa Brenes", "https://www.fotocasa.es/es/alquiler/viviendas/brenes/todas-las-zonas/l", "Oferta de agencias y particulares en Brenes."),
        PortalEntry("Prefiltrado · Brenes", "Trovit Brenes", "https://casas.trovit.es/alquiler-brenes", "Agregador que rastrea agencias pequeñas."),
        PortalEntry("Prefiltrado · Brenes", "Wallapop Brenes", "https://es.wallapop.com/inmobiliaria/alquilar-casa/brenes", "Chat directo con propietarios."),
        PortalEntry("Inmobiliaria local · Brenes", "Sorte Inmobiliaria", "https://www.sorteinmobiliaria.es/inmobiliaria-brenes-sevilla-alqu.html", "Principal agencia física en Brenes (C/ Blas Infante, 76)."),
        PortalEntry("Prefiltrado · Brenes", "Habitaclia Brenes", "https://www.habitaclia.com/alquiler/viviendas/sevilla-provincia/brenes/s", "Listado actualizado de alquiler en Brenes."),
        PortalEntry("Prefiltrado · Sevilla", "Idealista Sevilla (por precio)", "https://www.idealista.com/alquiler-viviendas/sevilla-sevilla/?ordenado-por=precios-asc", "Todo el alquiler en Sevilla capital ordenado por precio ascendente."),
        PortalEntry("Prefiltrado · Sevilla", "Idealista Sevilla (larga duración)", "https://www.idealista.com/alquiler-viviendas/sevilla-sevilla/con-alquiler-de-larga-temporada/?ordenado-por=precios-asc", "Ordenado por precio ascendente."),
        PortalEntry("Proptech · Sevilla", "Alquiler Seguro Sevilla", "https://www.alquilerseguro.es/viviendas?provincia=SEVILLA", "Cartera activa verificada en Sevilla provincia."),
        PortalEntry("Prefiltrado · Sevilla", "Enalquiler Sevilla (2 hab.)", "https://www.enalquiler.com/alquilar/alquiler-piso-2-habitaciones-sevilla_2_46424_43.html", "Portal 100 % especializado en alquiler."),
        PortalEntry("Prefiltrado · Sevilla", "Indomio Sevilla (2 hab.)", "https://www.indomio.es/alquiler-pisos/sevilla/dos-habitaciones/", "Grupo Immobiliare.it con agencias de Sevilla."),
        PortalEntry("Grandes portales", "Fotocasa", "https://www.fotocasa.es", "Segundo mayor portal de España."),
        PortalEntry("Grandes portales", "Pisos.com", "https://www.pisos.com", "Cobertura en Sevilla capital y provincia."),
        PortalEntry("Grandes portales", "Habitaclia", "https://www.habitaclia.com", "Indexa agencias locales de Sevilla y Brenes."),
        PortalEntry("Grandes portales", "Yaencontre", "https://www.yaencontre.com", "Buen filtro para particulares en Andalucía."),
        PortalEntry("Particulares / Clasificados", "Milanuncios", "https://www.milanuncios.com", "Muy usado por propietarios en pueblos."),
        PortalEntry("Agregadores", "Mitula", "https://www.mitula.com", "Meta-buscador de cientos de webs inmobiliarias."),
        PortalEntry("Proptech / Digital", "Wolo", "https://www.wolo.es", "Alquiler directo verificado."),
        PortalEntry("Proptech / Digital", "Zazume", "https://www.zazume.com", "Revisar condiciones de duración y mascotas."),
        PortalEntry("Vivienda pública", "Emvisesa (Ayto. Sevilla)", "https://www.emvisesa.org", "VPO y programa Alquila Sevilla."),
        PortalEntry("Vivienda pública", "Junta de Andalucía · Vivienda", "https://www.juntadeandalucia.es/organismos/fomentoarticulaciondelterritorioyvivienda.html", "Programa PIMA y ayudas al alquiler."),
        PortalEntry("Inmobiliarias Sevilla", "Sevilla 2000 Inmobiliaria", "https://www.sevilla-2000.com", "Oficinas en capital y Sevilla Este."),
        PortalEntry("Inmobiliarias Sevilla", "InmoAndal", "https://www.inmoandal.com", "Sevilla capital y provincia."),
        PortalEntry("Inmobiliarias Sevilla", "Cambalache Inmobiliaria", "https://www.cambalacheinmobiliaria.com", "Especialistas en Centro y Nervión.")
    )
}

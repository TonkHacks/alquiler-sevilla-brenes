package com.tonkhacks.alquilersevilla

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.Chip
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatusBar: TextView
    private lateinit var filterScroll: HorizontalScrollView
    private lateinit var chipAll: Chip
    private lateinit var chipOnlyNew: Chip
    private lateinit var chipOnlyRetired: Chip
    private lateinit var chipBrenes: Chip
    private lateinit var chipSevilla: Chip
    private lateinit var chipHideRisky: Chip
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var bottomNav: BottomNavigationView

    private lateinit var candidateAdapter: CandidateAdapter
    private lateinit var safetyAdapter: SafetyAdapter
    private lateinit var portalAdapter: PortalAdapter
    private lateinit var discardedAdapter: DiscardedAdapter

    private var payload: ListingPayload = ListingPayload("", emptyList(), emptyList(), emptyList())
    private var currentTabId: Int = R.id.nav_candidates

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var lastSyncStartedMs: Long = 0L

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(
                    this,
                    "Puedes activar las notificaciones más tarde en Ajustes para recibir avisos cada 6h.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        NotificationHelper.ensureChannel(this)
        requestNotificationPermissionIfNeeded()
        SyncWorker.schedulePeriodicSync(this)

        val toolbar: MaterialToolbar = findViewById(R.id.topAppBar)
        tvStatusBar = findViewById(R.id.tvStatusBar)
        filterScroll = findViewById(R.id.filterScroll)
        chipAll = findViewById(R.id.chipAll)
        chipOnlyNew = findViewById(R.id.chipOnlyNew)
        chipOnlyRetired = findViewById(R.id.chipOnlyRetired)
        chipBrenes = findViewById(R.id.chipBrenes)
        chipSevilla = findViewById(R.id.chipSevilla)
        chipHideRisky = findViewById(R.id.chipHideRisky)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        recyclerView = findViewById(R.id.recyclerView)
        bottomNav = findViewById(R.id.bottomNav)

        recyclerView.layoutManager = LinearLayoutManager(this)

        candidateAdapter = CandidateAdapter(
            items = emptyList(),
            onOpenClick = { openUrl(it.enlace) },
            onShareClick = { shareCandidate(it) }
        )
        safetyAdapter = SafetyAdapter(Repository.getSafetyTiers())
        portalAdapter = PortalAdapter(Repository.getPortals()) { openUrl(it.url) }
        discardedAdapter = DiscardedAdapter(emptyList())

        payload = Repository.loadLocalPayload(this)
        renderCurrentTab()
        updateStatusBar(prefix = null)

        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_refresh -> {
                    syncNow()
                    true
                }
                R.id.action_test_notification -> {
                    val sent = NotificationHelper.showTestNotification(this)
                    if (!sent) {
                        requestNotificationPermissionIfNeeded()
                        Toast.makeText(this, "Activa el permiso de notificaciones para probarlo.", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                else -> false
            }
        }

        swipeRefresh.setOnRefreshListener { syncNow() }

        chipAll.setOnClickListener {
            chipAll.isChecked = true
            chipOnlyNew.isChecked = false
            chipOnlyRetired.isChecked = false
            chipBrenes.isChecked = false
            chipSevilla.isChecked = false
            applyCandidateFilters()
        }
        chipOnlyNew.setOnClickListener {
            if (chipOnlyNew.isChecked) {
                chipAll.isChecked = false
                chipOnlyRetired.isChecked = false
            } else {
                ensureAllCheckedIfNone()
            }
            applyCandidateFilters()
        }
        chipOnlyRetired.setOnClickListener {
            if (chipOnlyRetired.isChecked) {
                chipAll.isChecked = false
                chipOnlyNew.isChecked = false
            } else {
                ensureAllCheckedIfNone()
            }
            applyCandidateFilters()
        }
        chipBrenes.setOnClickListener {
            if (chipBrenes.isChecked) {
                chipAll.isChecked = false
                chipSevilla.isChecked = false
            } else {
                ensureAllCheckedIfNone()
            }
            applyCandidateFilters()
        }
        chipSevilla.setOnClickListener {
            if (chipSevilla.isChecked) {
                chipAll.isChecked = false
                chipBrenes.isChecked = false
            } else {
                ensureAllCheckedIfNone()
            }
            applyCandidateFilters()
        }
        chipHideRisky.setOnClickListener { applyCandidateFilters() }

        bottomNav.setOnItemSelectedListener { item ->
            currentTabId = item.itemId
            renderCurrentTab()
            true
        }

        syncNow(silent = true)
    }

    override fun onResume() {
        super.onResume()
        val now = System.currentTimeMillis()
        if (now - lastSyncStartedMs > 60_000L) {
            syncNow(silent = true)
        }
    }

    private fun ensureAllCheckedIfNone() {
        if (!chipOnlyNew.isChecked && !chipOnlyRetired.isChecked && !chipBrenes.isChecked && !chipSevilla.isChecked) {
            chipAll.isChecked = true
        }
    }

    private fun renderCurrentTab() {
        when (currentTabId) {
            R.id.nav_candidates -> {
                filterScroll.visibility = View.VISIBLE
                recyclerView.adapter = candidateAdapter
                applyCandidateFilters()
            }
            R.id.nav_safety -> {
                filterScroll.visibility = View.GONE
                recyclerView.adapter = safetyAdapter
            }
            R.id.nav_portals -> {
                filterScroll.visibility = View.GONE
                recyclerView.adapter = portalAdapter
            }
            R.id.nav_discarded -> {
                filterScroll.visibility = View.GONE
                recyclerView.adapter = discardedAdapter
                discardedAdapter.update(payload.descartados)
            }
        }
    }

    private fun applyCandidateFilters() {
        val filterCity: (String) -> Boolean = { municipio ->
            when {
                chipBrenes.isChecked -> municipio.equals("Brenes", ignoreCase = true)
                chipSevilla.isChecked -> municipio.equals("Sevilla", ignoreCase = true)
                else -> true
            }
        }
        val filterSafety: (Int) -> Boolean = { nivel ->
            if (chipHideRisky.isChecked) nivel <= 3 else true
        }

        val items = mutableListOf<MarketListItem>()
        if (chipOnlyRetired.isChecked) {
            val retired = payload.retirados.filter { filterCity(it.municipio) && filterSafety(it.nivelSeguridad) }
            items.add(MarketListItem.SectionHeader("Salidos del mercado (${retired.size})"))
            retired.forEach { items.add(MarketListItem.RetiredItem(it)) }
        } else {
            val active = payload.candidatos.filter { c ->
                val cityOk = filterCity(c.municipio)
                val safetyOk = filterSafety(c.nivelSeguridad)
                val newOk = if (chipOnlyNew.isChecked) c.estado.equals("NUEVO", ignoreCase = true) else true
                cityOk && safetyOk && newOk
            }
            active.forEach { items.add(MarketListItem.ActiveItem(it)) }

            if (!chipOnlyNew.isChecked) {
                val retired = payload.retirados.filter { filterCity(it.municipio) && filterSafety(it.nivelSeguridad) }
                if (retired.isNotEmpty()) {
                    items.add(MarketListItem.SectionHeader("Salidos del mercado (${retired.size})"))
                    retired.forEach { items.add(MarketListItem.RetiredItem(it)) }
                }
            }
        }
        candidateAdapter.update(items)
    }

    private fun syncNow(silent: Boolean = false) {
        lastSyncStartedMs = System.currentTimeMillis()
        if (!silent) swipeRefresh.isRefreshing = true
        executor.execute {
            try {
                val result = Repository.fetchRemoteAndCompare(applicationContext)
                mainHandler.post {
                    swipeRefresh.isRefreshing = false
                    payload = result.payload
                    discardedAdapter.update(payload.descartados)
                    if (currentTabId == R.id.nav_candidates) applyCandidateFilters()

                    val hasChanges = result.newCandidates.isNotEmpty() || result.newlyRetired.isNotEmpty()
                    if (hasChanges) {
                        NotificationHelper.showMarketChangesNotification(
                            this,
                            result.newCandidates,
                            result.newlyRetired
                        )
                        val msgParts = mutableListOf<String>()
                        if (result.newCandidates.isNotEmpty()) msgParts.add("${result.newCandidates.size} nuevo(s)")
                        if (result.newlyRetired.isNotEmpty()) msgParts.add("${result.newlyRetired.size} salido(s)")
                        updateStatusBar(msgParts.joinToString(", "))
                    } else {
                        updateStatusBar(if (silent) null else "Sin cambios")
                    }
                }
            } catch (e: Exception) {
                mainHandler.post {
                    swipeRefresh.isRefreshing = false
                    if (!silent) {
                        Toast.makeText(
                            this,
                            "No se pudo conectar para actualizar (${e.message ?: "error de red"}).",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    updateStatusBar("Copia local")
                }
            }
        }
    }

    private fun updateStatusBar(prefix: String?) {
        val syncText = Repository.getLastSyncText(this)
        val dataStamp = formatDatasetStamp(payload.ultimaActualizacion)
        val newCount = payload.candidatos.count { it.estado.equals("NUEVO", ignoreCase = true) }
        val activeCount = payload.candidatos.size - newCount
        val retiredCount = payload.retirados.size
        val summary = "$newCount nuevos · $activeCount activos · $retiredCount salidos"
        val parts = mutableListOf<String>()
        if (!prefix.isNullOrBlank()) parts.add(prefix)
        parts.add(summary)
        if (!dataStamp.isNullOrBlank()) parts.add("Datos: $dataStamp")
        if (!syncText.isNullOrBlank()) parts.add("Sync: $syncText")
        parts.add("Auto 6h")
        tvStatusBar.text = parts.joinToString(" · ")
    }

    private fun formatDatasetStamp(raw: String): String? {
        if (raw.length < 16) return null
        return try {
            val month = raw.substring(5, 7)
            val day = raw.substring(8, 10)
            val time = raw.substring(11, 16)
            "$day/$month $time"
        } catch (_: Exception) {
            null
        }
    }

    private fun openUrl(url: String) {
        if (url.isBlank()) return
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "No se pudo abrir el enlace.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareCandidate(item: Candidate) {
        val text = buildString {
            appendLine("${item.titulo}")
            appendLine("${item.ubicacion}")
            appendLine("Estado: ${item.estado}")
            appendLine("Precio: ${item.precioMensualEur} €/mes · ${item.habitaciones} hab." +
                (item.metrosM2?.let { " · $it m²" } ?: ""))
            appendLine("Seguridad: Nivel ${item.nivelSeguridad}/5")
            appendLine("Fianza: ${item.fianza}")
            appendLine("Mascotas: ${item.mascotas}")
            appendLine("Enlace: ${item.enlace}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text.trim())
        }
        startActivity(Intent.createChooser(intent, "Compartir piso"))
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdown()
    }
}

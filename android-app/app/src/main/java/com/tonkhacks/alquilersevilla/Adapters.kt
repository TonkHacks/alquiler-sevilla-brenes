package com.tonkhacks.alquilersevilla

import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class CandidateAdapter(
    private var items: List<MarketListItem>,
    private val onOpenClick: (Candidate) -> Unit,
    private val onShareClick: (Candidate) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_ACTIVE = 0
        private const val TYPE_HEADER = 1
        private const val TYPE_RETIRED = 2
    }

    class ActiveVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvSafetyBadge: TextView = view.findViewById(R.id.tvSafetyBadge)
        val tvStatusBadge: TextView = view.findViewById(R.id.tvStatusBadge)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvLocation: TextView = view.findViewById(R.id.tvLocation)
        val tvMetrics: TextView = view.findViewById(R.id.tvMetrics)
        val tvDeposit: TextView = view.findViewById(R.id.tvDeposit)
        val tvPets: TextView = view.findViewById(R.id.tvPets)
        val tvContract: TextView = view.findViewById(R.id.tvContract)
        val tvConditions: TextView = view.findViewById(R.id.tvConditions)
        val tvSafetyReason: TextView = view.findViewById(R.id.tvSafetyReason)
        val tvVerification: TextView = view.findViewById(R.id.tvVerification)
        val btnOpen: MaterialButton = view.findViewById(R.id.btnOpenListing)
        val btnShare: MaterialButton = view.findViewById(R.id.btnShareListing)
    }

    class HeaderVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvHeader: TextView = view.findViewById(R.id.tvSectionHeader)
    }

    class RetiredVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvRetiredBadge: TextView = view.findViewById(R.id.tvRetiredBadge)
        val tvRetiredSafety: TextView = view.findViewById(R.id.tvRetiredSafety)
        val tvRetiredPrice: TextView = view.findViewById(R.id.tvRetiredPrice)
        val tvRetiredTitle: TextView = view.findViewById(R.id.tvRetiredTitle)
        val tvRetiredLocation: TextView = view.findViewById(R.id.tvRetiredLocation)
        val tvRetiredMeta: TextView = view.findViewById(R.id.tvRetiredMeta)
    }

    override fun getItemViewType(position: Int): Int = when (items[position]) {
        is MarketListItem.ActiveItem -> TYPE_ACTIVE
        is MarketListItem.SectionHeader -> TYPE_HEADER
        is MarketListItem.RetiredItem -> TYPE_RETIRED
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderVH(inflater.inflate(R.layout.item_section_header, parent, false))
            TYPE_RETIRED -> RetiredVH(inflater.inflate(R.layout.item_retired, parent, false))
            else -> ActiveVH(inflater.inflate(R.layout.item_candidate, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = items[position]) {
            is MarketListItem.ActiveItem -> bindActive(holder as ActiveVH, row.candidate)
            is MarketListItem.SectionHeader -> (holder as HeaderVH).tvHeader.text = row.title
            is MarketListItem.RetiredItem -> bindRetired(holder as RetiredVH, row.retired)
        }
    }

    private fun bindActive(holder: ActiveVH, item: Candidate) {
        val ctx = holder.itemView.context

        val (safetyLabel, safetyColorRes) = when (item.nivelSeguridad) {
            1 -> "Nivel 1 · Muy Alta" to R.color.safety_level_1
            2 -> "Nivel 2 · Alta" to R.color.safety_level_2
            3 -> "Nivel 3 · Media" to R.color.safety_level_3
            4 -> "Nivel 4 · Precaución" to R.color.safety_level_4
            else -> "Nivel 5 · Evitar" to R.color.safety_level_5
        }

        holder.tvSafetyBadge.text = safetyLabel
        setPillColor(holder.tvSafetyBadge, ContextCompat.getColor(ctx, safetyColorRes))

        val isNew = item.estado.equals("NUEVO", ignoreCase = true)
        holder.tvStatusBadge.text = if (isNew) "🆕 NUEVO" else item.estado.uppercase()
        setPillColor(
            holder.tvStatusBadge,
            ContextCompat.getColor(ctx, if (isNew) R.color.badge_new_bg else R.color.badge_active_bg)
        )

        holder.tvPrice.text = "${item.precioMensualEur} €/mes"
        holder.tvTitle.text = item.titulo
        holder.tvLocation.text = item.ubicacion

        val parts = mutableListOf<String>()
        parts.add("${item.habitaciones} hab.")
        if (item.banos != null) parts.add("${item.banos} baño(s)")
        if (item.metrosM2 != null) parts.add("${item.metrosM2} m²")
        parts.add(item.portal)
        holder.tvMetrics.text = parts.joinToString(" · ")

        holder.tvDeposit.text = "Fianza: ${item.fianza}"
        holder.tvPets.text = "Mascotas: ${item.mascotas}"

        val petsYes = item.mascotas.startsWith("Sí", ignoreCase = true) ||
            item.mascotas.startsWith("Si", ignoreCase = true) ||
            item.mascotas.startsWith("Admit", ignoreCase = true)
        holder.tvPets.setBackgroundColor(
            ContextCompat.getColor(ctx, if (petsYes) R.color.pet_ok_bg else R.color.pet_warn_bg)
        )
        holder.tvPets.setTextColor(
            ContextCompat.getColor(ctx, if (petsYes) R.color.pet_ok_text else R.color.pet_warn_text)
        )

        holder.tvContract.text = "Contrato: ${item.tipoContrato}"
        holder.tvConditions.visibility = if (item.condicionesEspeciales.isNotBlank()) View.VISIBLE else View.GONE
        holder.tvConditions.text = "Condiciones: ${item.condicionesEspeciales}"
        holder.tvSafetyReason.text = "Seguridad: ${item.justificacionSeguridad}"

        val verificationText = when {
            item.verificacionFuente.isNotBlank() -> item.verificacionFuente
            item.ultimaVerificacion.isNotBlank() -> "Última verificación: ${item.ultimaVerificacion}"
            else -> ""
        }
        holder.tvVerification.visibility = if (verificationText.isNotBlank()) View.VISIBLE else View.GONE
        holder.tvVerification.text = verificationText

        holder.btnOpen.text = when (item.enlaceTipo) {
            "anuncio_directo" -> "Ver anuncio en ${item.portal}"
            "busqueda_portal" -> "Ver zona en ${item.portal}"
            else -> ctx.getString(R.string.btn_view_listing)
        }
        holder.btnOpen.setOnClickListener { onOpenClick(item) }
        holder.btnShare.setOnClickListener { onShareClick(item) }
    }

    private fun bindRetired(holder: RetiredVH, item: RetiredListing) {
        val ctx = holder.itemView.context
        setPillColor(holder.tvRetiredBadge, ContextCompat.getColor(ctx, R.color.retired_badge_bg))
        holder.tvRetiredSafety.text = "Nivel ${item.nivelSeguridad}"
        holder.tvRetiredPrice.text = "${item.precioMensualEur} €/mes"
        holder.tvRetiredPrice.paintFlags = holder.tvRetiredPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        holder.tvRetiredTitle.text = item.titulo
        val sizePart = item.metrosM2?.let { " · $it m²" } ?: ""
        holder.tvRetiredLocation.text = "${item.ubicacion} · ${item.habitaciones} hab.$sizePart"
        val datePart = if (item.fechaRetirada.isNotBlank()) "Retirado: ${item.fechaRetirada} · " else ""
        holder.tvRetiredMeta.text = "$datePart${item.motivoRetirada}"
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<MarketListItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun setPillColor(view: TextView, color: Int) {
        val bg = view.background?.mutate()
        if (bg is GradientDrawable) {
            bg.setColor(color)
        } else {
            view.setBackgroundColor(color)
        }
    }
}

class SafetyAdapter(private val items: List<SafetyTier>) :
    RecyclerView.Adapter<SafetyAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvHeader: TextView = view.findViewById(R.id.tvTierHeader)
        val tvSummary: TextView = view.findViewById(R.id.tvTierSummary)
        val tvZones: TextView = view.findViewById(R.id.tvTierZones)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_safety_level, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        val colorRes = when (item.level) {
            0 -> R.color.brand_primary
            1 -> R.color.safety_level_1
            2 -> R.color.safety_level_2
            3 -> R.color.safety_level_3
            4 -> R.color.safety_level_4
            else -> R.color.safety_level_5
        }
        holder.tvHeader.text = item.title
        holder.tvHeader.setBackgroundColor(ContextCompat.getColor(ctx, colorRes))
        holder.tvSummary.text = item.summary
        holder.tvZones.text = item.zones
    }

    override fun getItemCount(): Int = items.size
}

class PortalAdapter(
    private val items: List<PortalEntry>,
    private val onOpenClick: (PortalEntry) -> Unit
) : RecyclerView.Adapter<PortalAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvCategory: TextView = view.findViewById(R.id.tvPortalCategory)
        val tvName: TextView = view.findViewById(R.id.tvPortalName)
        val tvNotes: TextView = view.findViewById(R.id.tvPortalNotes)
        val btnOpen: MaterialButton = view.findViewById(R.id.btnOpenPortal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_portal, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvCategory.text = item.category
        holder.tvName.text = item.name
        holder.tvNotes.text = item.notes
        holder.btnOpen.setOnClickListener { onOpenClick(item) }
    }

    override fun getItemCount(): Int = items.size
}

class DiscardedAdapter(private var items: List<DiscardedListing>) :
    RecyclerView.Adapter<DiscardedAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvDiscardedTitle)
        val tvPrice: TextView = view.findViewById(R.id.tvDiscardedPrice)
        val tvReason: TextView = view.findViewById(R.id.tvDiscardedReason)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_discarded, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvTitle.text = item.titulo
        holder.tvPrice.text = "${item.precioEur} € · ${item.habitaciones} hab."
        holder.tvReason.text = item.motivo
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<DiscardedListing>) {
        items = newItems
        notifyDataSetChanged()
    }
}

package com.tonkhacks.alquilersevilla

data class Candidate(
    val id: String,
    val titulo: String,
    val portal: String,
    val ubicacion: String,
    val municipio: String,
    val barrioOCalle: String,
    val nivelSeguridad: Int,
    val justificacionSeguridad: String,
    val precioMensualEur: Int,
    val habitaciones: Int,
    val banos: Int?,
    val metrosM2: Int?,
    val fianza: String,
    val mascotas: String,
    val tipoContrato: String,
    val condicionesEspeciales: String,
    val enlace: String,
    val enlaceTipo: String,
    val verificacionFuente: String = "",
    val primeraDeteccion: String,
    val ultimaVerificacion: String,
    val estado: String
)

data class RetiredListing(
    val id: String,
    val titulo: String,
    val portal: String,
    val ubicacion: String,
    val municipio: String,
    val nivelSeguridad: Int,
    val precioMensualEur: Int,
    val habitaciones: Int,
    val metrosM2: Int?,
    val fechaRetirada: String,
    val motivoRetirada: String,
    val enlace: String
)

data class DiscardedListing(
    val titulo: String,
    val precioEur: Int,
    val habitaciones: Int,
    val motivo: String
)

data class ListingPayload(
    val ultimaActualizacion: String,
    val candidatos: List<Candidate>,
    val retirados: List<RetiredListing> = emptyList(),
    val descartados: List<DiscardedListing>
)

sealed class MarketListItem {
    data class ActiveItem(val candidate: Candidate) : MarketListItem()
    data class SectionHeader(val title: String) : MarketListItem()
    data class RetiredItem(val retired: RetiredListing) : MarketListItem()
}

data class SafetyTier(
    val level: Int,
    val title: String,
    val summary: String,
    val zones: String
)

data class PortalEntry(
    val category: String,
    val name: String,
    val url: String,
    val notes: String
)

data class SyncResult(
    val payload: ListingPayload,
    val newCandidates: List<Candidate>,
    val newlyRetired: List<RetiredListing> = emptyList()
)

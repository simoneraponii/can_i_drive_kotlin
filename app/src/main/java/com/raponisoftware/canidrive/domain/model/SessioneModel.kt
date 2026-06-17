package com.raponisoftware.canidrive.domain.model

import java.time.LocalDateTime

data class SessioneModel(
    val id: Int = 0,
    val utenteId: Int,
    val dataOra: LocalDateTime,
    val isBaseline: Boolean = false,
    val tassoAlcolemicoStimato: Double = 0.0,
    val bevande: List<SessioneBevandaModel> = emptyList(),
    val punteggioFinale: Double? = null,
    val canIDrive: Boolean? = null
) {
    val totaleGrammiAlcool: Double get() = bevande.sumOf { it.grammiAlcool }
}
package com.raponisoftware.canidrive.domain.usecases.calcolopunti.reazione

data class ReazioneRisultato(
    val punteggio: Double,
    val tempoMedioMs: Long,
    val tempoMinimoMs: Long,
    val tempoMassimoMs: Long,
    val numeroTentativi: Int
)
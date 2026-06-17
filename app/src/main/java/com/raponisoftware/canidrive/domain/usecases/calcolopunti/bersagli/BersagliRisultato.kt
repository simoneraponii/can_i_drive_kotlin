package com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli

data class BersagliRisultato(
    val punteggio: Double,
    val colpiTotali: Int,
    val colpiMancati: Int,
    val distanzaMediaPx: Double,
    val tempoMedioMs: Long
)
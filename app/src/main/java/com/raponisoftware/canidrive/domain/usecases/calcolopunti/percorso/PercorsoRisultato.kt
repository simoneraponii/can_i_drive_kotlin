package com.raponisoftware.canidrive.domain.usecases.calcolopunti.percorso

data class PercorsoRisultato(
    val punteggio: Double,
    val deviazioneMedia: Double,
    val tempoCompletamentoMs: Long
)
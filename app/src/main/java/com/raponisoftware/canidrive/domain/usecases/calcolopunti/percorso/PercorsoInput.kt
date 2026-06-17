package com.raponisoftware.canidrive.domain.usecases.calcolopunti.percorso

data class PercorsoInput(
    val puntiSeguiti: List<Pair<Float, Float>>,
    val puntiPercorso: List<Pair<Float, Float>>,
    val tempoCompletamentoMs: Long
)
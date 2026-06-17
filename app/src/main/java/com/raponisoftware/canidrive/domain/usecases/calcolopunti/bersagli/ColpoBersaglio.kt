package com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli

data class ColpoBersaglio(
    val tempoMs: Long,
    val distanzaDalCentroPx: Float,
    val colpito: Boolean
)
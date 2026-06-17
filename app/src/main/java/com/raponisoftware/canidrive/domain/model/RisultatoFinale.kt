package com.raponisoftware.canidrive.domain.model

import com.raponisoftware.canidrive.domain.model.enums.TipoTest

data class RisultatoFinale(
    val punteggioFinale: Double,
    val bacPermille: Double,
    val canIDrive: Boolean,
    val dettagli: Map<TipoTest, Pair<Double, Double>>
)
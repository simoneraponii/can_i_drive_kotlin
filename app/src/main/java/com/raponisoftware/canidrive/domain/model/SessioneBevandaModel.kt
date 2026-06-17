package com.raponisoftware.canidrive.domain.model

data class SessioneBevandaModel(
    val bevanda: BevandaModel,
    val quantita: Int,
    val mlCustom: Int? = null
) {
    val mlEffettivi get() = (mlCustom ?: bevanda.volumeStandardMl) * quantita
    val grammiAlcool get() = mlEffettivi * (bevanda.gradazioneAlcolica / 100.0) * 0.789
}
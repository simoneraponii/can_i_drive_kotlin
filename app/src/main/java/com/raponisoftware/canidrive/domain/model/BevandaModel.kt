package com.raponisoftware.canidrive.domain.model

data class BevandaModel(
    val id: Int = 0,
    val nome: String,
    val gradazioneAlcolica: Double,
    val volumeStandardMl: Int,
    val isCustom: Boolean = false
) {
    fun mlTotali(quantita: Int, mlCustom: Int?) =
        (mlCustom ?: volumeStandardMl) * quantita
}
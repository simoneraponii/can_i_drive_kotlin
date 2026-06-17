package com.raponisoftware.canidrive.domain.usecases.calcolopunti.stabilita

data class StabilitaRisultato(
    val punteggio: Double,
    val deviazioneAccelerometro: Double,
    val deviazioneGiroscopio: Double
)
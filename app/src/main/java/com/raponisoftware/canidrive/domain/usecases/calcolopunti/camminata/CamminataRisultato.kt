package com.raponisoftware.canidrive.domain.usecases.calcolopunti.camminata



data class CamminataRisultato(
    val punteggio: Double,
    val deviazioneTraiettoria: Double,
    val passiContati: Int
)
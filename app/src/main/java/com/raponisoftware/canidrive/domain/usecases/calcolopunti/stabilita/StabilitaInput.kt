package com.raponisoftware.canidrive.domain.usecases.calcolopunti.stabilita

data class StabilitaInput(
    val campioniAccelerometro: List<Triple<Float,Float, Float>>,
    val campioniGiroscopio: List<Triple<Float,Float,Float>>
)
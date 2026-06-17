package com.raponisoftware.canidrive.domain.usecases.calcolopunti.camminata

data class CamminataInput(
    val campioni: List<Triple<Float, Float, Float>>,
    val duratMs: Long
)
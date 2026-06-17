package com.raponisoftware.canidrive.domain.usecases.calcolopunti.bac

import com.raponisoftware.canidrive.domain.model.enums.Sesso

data class BacInput(
    val grammiAlcoolTotali: Double,
    val pesoKg: Double,
    val sesso: Sesso,
    val oreTrascorse: Double = 0.0
)
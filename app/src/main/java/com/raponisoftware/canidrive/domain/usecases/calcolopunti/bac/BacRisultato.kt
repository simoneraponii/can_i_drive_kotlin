package com.raponisoftware.canidrive.domain.usecases.calcolopunti.bac

import com.raponisoftware.canidrive.domain.model.enums.LivelloBac

data class BacRisultato(
    val bacPermille: Double,
    val livello: LivelloBac
)
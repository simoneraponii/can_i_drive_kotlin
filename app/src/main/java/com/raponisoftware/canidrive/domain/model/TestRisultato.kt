package com.raponisoftware.canidrive.domain.model

import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import java.time.LocalDateTime

interface TestRisultato {
    val id: Int
    val sessioneId: Int
    val tipoTest: TipoTest
    val punteggio: Double
    val completatoAlle: LocalDateTime
}
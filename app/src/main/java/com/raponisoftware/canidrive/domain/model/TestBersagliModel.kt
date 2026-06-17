package com.raponisoftware.canidrive.domain.model

import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import java.time.LocalDateTime

data class TestBersagliModel(
    override val id: Int = 0,
    override val sessioneId: Int,
    override val tipoTest: TipoTest = TipoTest.BERSAGLI,
    override val punteggio: Double,
    override val completatoAlle: LocalDateTime,
    val colpiTotali: Int,
    val colpiMancati: Int,
    val distanzaMediaPx: Double,
    val tempoMedioMs: Long
) : TestRisultato {
    val percentualeColpi get() = if (colpiTotali > 0)
        ((colpiTotali - colpiMancati).toDouble() / colpiTotali) * 100 else 0.0
}
package com.raponisoftware.canidrive.domain.model

import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import java.time.LocalDateTime

data class TestReazioneModel(
    override val id: Int = 0,
    override val sessioneId: Int,
    override val tipoTest: TipoTest = TipoTest.REAZIONE,
    override val punteggio: Double,
    override val completatoAlle: LocalDateTime,
    val tempoMedioMs: Long,
    val tempoMinimoMs: Long,
    val tempoMassimoMs: Long,
    val numeroTentativi: Int
) : TestRisultato
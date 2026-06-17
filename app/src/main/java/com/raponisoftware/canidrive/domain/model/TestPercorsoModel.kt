package com.raponisoftware.canidrive.domain.model

import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import java.time.LocalDateTime

data class TestPercorsoModel(
    override val id: Int = 0,
    override val sessioneId: Int,
    override val tipoTest: TipoTest = TipoTest.PERCORSO,
    override val punteggio: Double,
    override val completatoAlle: LocalDateTime,
    val deviazioneMedia: Double,
    val tempoCompletamentoMs: Long
) : TestRisultato
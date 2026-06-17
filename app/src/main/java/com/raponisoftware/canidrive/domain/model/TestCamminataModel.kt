package com.raponisoftware.canidrive.domain.model

import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import java.time.LocalDateTime

data class TestCamminataModel(
    override val id: Int = 0,
    override val sessioneId: Int,
    override val tipoTest: TipoTest = TipoTest.CAMMINATA,
    override val punteggio: Double,
    override val completatoAlle: LocalDateTime,
    val deviazioneTraiettoria: Double,
    val passiContati: Int
) : TestRisultato
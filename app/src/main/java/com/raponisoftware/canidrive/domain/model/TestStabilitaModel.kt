package com.raponisoftware.canidrive.domain.model

import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import java.time.LocalDateTime

data class TestStabilitaModel(
    override val id: Int = 0,
    override val sessioneId: Int,
    override val tipoTest: TipoTest = TipoTest.STABILITA,
    override val punteggio: Double,
    override val completatoAlle: LocalDateTime,
    val deviazioneAccelerometro: Double,
    val deviazioneGiroscopio: Double
) : TestRisultato
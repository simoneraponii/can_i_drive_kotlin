package com.raponisoftware.canidrive

import com.raponisoftware.canidrive.domain.model.enums.LivelloBac
import com.raponisoftware.canidrive.domain.model.enums.Sesso
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.bac.BacInput
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.bac.CalcolaBacUseCase
import com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli.BersagliInput
import com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli.CalcolaPunteggioBersagli
import com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli.ColpoBersaglio
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.camminata.CalcolaPunteggioCamminata
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.camminata.CamminataInput
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.percorso.CalcolaPunteggioPercorso
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.percorso.PercorsoInput
import com.raponisoftware.canidrive.domain.usecase.reazione.CalcolaPunteggioReazione
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.reazione.ReazioneInput
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.stabilita.CalcolaPunteggioStabilita
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.stabilita.StabilitaInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Host (JVM) unit tests for the pure scoring use cases. These run without an
 * emulator via `gradlew testDebugUnitTest`.
 */
class CalcolaBacTest {
    private val useCase = CalcolaBacUseCase()

    @Test fun nessunAlcol_bacZeroSicuro() {
        val r = useCase.calcola(BacInput(0.0, 75.0, Sesso.MASCHIO))
        assertEquals(0.0, r.bacPermille, 0.001)
        assertEquals(LivelloBac.SICURO, r.livello)
    }

    @Test fun widmark_uomo_r068() {
        // 20 / (80 * 0.68) = 0.3676
        val r = useCase.calcola(BacInput(20.0, 80.0, Sesso.MASCHIO))
        assertEquals(0.3676, r.bacPermille, 0.001)
        assertEquals(LivelloBac.ATTENZIONE, r.livello)
    }

    @Test fun donnaHaFattoreDistribuzionePiuAlto() {
        val uomo = useCase.calcola(BacInput(20.0, 70.0, Sesso.MASCHIO))
        val donna = useCase.calcola(BacInput(20.0, 70.0, Sesso.FEMMINA))
        assertTrue(donna.bacPermille > uomo.bacPermille)
    }

    @Test fun metabolismoNonRendeBacNegativo() {
        val r = useCase.calcola(BacInput(10.0, 80.0, Sesso.MASCHIO, oreTrascorse = 100.0))
        assertEquals(0.0, r.bacPermille, 0.001)
    }

    @Test fun bacAltoPericoloso() {
        val r = useCase.calcola(BacInput(200.0, 70.0, Sesso.MASCHIO))
        assertEquals(LivelloBac.PERICOLOSO, r.livello)
    }
}

class CalcolaStabilitaTest {
    private val useCase = CalcolaPunteggioStabilita()

    @Test fun nessunCampione_100() {
        assertEquals(100.0, useCase.calcola(StabilitaInput(emptyList(), emptyList())).punteggio, 0.001)
    }

    @Test fun stabile_punteggioAlto() {
        val acc = List(100) { Triple(0.01f, 0.01f, 9.81f) }
        val gyro = List(100) { Triple(0.001f, 0.001f, 0.001f) }
        assertTrue(useCase.calcola(StabilitaInput(acc, gyro)).punteggio > 80.0)
    }

    @Test fun instabile_punteggioBasso() {
        val acc = List(100) { i -> Triple(i.toFloat(), -i.toFloat(), 9.81f) }
        val gyro = List(100) { i -> Triple(i.toFloat() * 0.5f, 0f, 0f) }
        assertTrue(useCase.calcola(StabilitaInput(acc, gyro)).punteggio < 50.0)
    }

    @Test fun punteggioClampato() {
        val estremi = List(100) { Triple(100f, 100f, 100f) }
        val p = useCase.calcola(StabilitaInput(estremi, estremi)).punteggio
        assertTrue(p in 0.0..100.0)
    }
}

class CalcolaBersagliTest {
    private val useCase = CalcolaPunteggioBersagli()

    @Test fun tuttiColpitiFulminei_alto() {
        val colpi = List(10) { ColpoBersaglio(200, 10f, true) }
        assertTrue(useCase.calcola(BersagliInput(colpi)).punteggio > 70.0)
    }

    @Test fun tuttiMancati_zero() {
        val colpi = List(10) { ColpoBersaglio(2500, 999f, false) }
        assertEquals(0.0, useCase.calcola(BersagliInput(colpi)).punteggio, 0.001)
    }

    @Test fun listaVuota_zero() {
        assertEquals(0.0, useCase.calcola(BersagliInput(emptyList())).punteggio, 0.001)
    }

    @Test fun punteggioClampato() {
        val colpi = listOf(ColpoBersaglio(100, 5f, true), ColpoBersaglio(3000, 999f, false))
        assertTrue(useCase.calcola(BersagliInput(colpi)).punteggio in 0.0..100.0)
    }
}

class CalcolaPercorsoTest {
    private val useCase = CalcolaPunteggioPercorso()
    private val percorso = listOf(Pair(0.1f, 0.5f), Pair(0.5f, 0.5f), Pair(0.9f, 0.5f))

    @Test fun perfetto_alto() {
        val punti = listOf(Pair(0.1f, 0.5f), Pair(0.3f, 0.5f), Pair(0.5f, 0.5f), Pair(0.9f, 0.5f))
        assertTrue(useCase.calcola(PercorsoInput(punti, percorso, 4000)).punteggio > 80.0)
    }

    @Test fun deviato_basso() {
        val punti = listOf(Pair(0.1f, 0.1f), Pair(0.5f, 0.9f), Pair(0.9f, 0.1f))
        assertTrue(useCase.calcola(PercorsoInput(punti, percorso, 5000)).punteggio < 50.0)
    }

    @Test fun listaVuota_zero() {
        assertEquals(0.0, useCase.calcola(PercorsoInput(emptyList(), percorso, 0)).punteggio, 0.001)
    }
}

class CalcolaReazioneTest {
    private val useCase = CalcolaPunteggioReazione()

    @Test fun fulminea_max() {
        assertEquals(100.0, useCase.calcola(ReazioneInput(listOf(150, 180, 160, 140, 170))).punteggio, 0.001)
    }

    @Test fun lenta_zero() {
        assertEquals(0.0, useCase.calcola(ReazioneInput(listOf(900, 950, 1000, 880, 920))).punteggio, 0.001)
    }

    @Test fun mediaMinMax() {
        val r = useCase.calcola(ReazioneInput(listOf(200L, 400L, 600L)))
        assertEquals(400L, r.tempoMedioMs)
        assertEquals(200L, r.tempoMinimoMs)
        assertEquals(600L, r.tempoMassimoMs)
        assertEquals(3, r.numeroTentativi)
    }

    @Test fun listaVuota_zero() {
        assertEquals(0.0, useCase.calcola(ReazioneInput(emptyList())).punteggio, 0.001)
    }
}

class CalcolaCamminataTest {
    private val useCase = CalcolaPunteggioCamminata()

    @Test fun rettilinea_alto() {
        val campioni = List(500) { Triple(0.01f, it.toFloat() % 3, 9.81f) }
        assertTrue(useCase.calcola(CamminataInput(campioni, 10000)).punteggio > 60.0)
    }

    @Test fun deviata_basso() {
        val campioni = List(500) { i -> Triple(i.toFloat(), 0f, 0f) }
        assertTrue(useCase.calcola(CamminataInput(campioni, 10000)).punteggio < 50.0)
    }

    @Test fun listaVuota_zero() {
        assertEquals(0.0, useCase.calcola(CamminataInput(emptyList(), 10000)).punteggio, 0.001)
    }
}

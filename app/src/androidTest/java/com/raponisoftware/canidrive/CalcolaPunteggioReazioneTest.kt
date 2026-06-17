package com.raponisoftware.canidrive

import com.raponisoftware.canidrive.domain.usecase.reazione.CalcolaPunteggioReazione
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.reazione.ReazioneInput
import org.junit.Assert.*
import org.junit.Test

class CalcolaPunteggioReazioneTest {

    private val useCase = CalcolaPunteggioReazione()

    @Test
    fun reazioneFulminea_punteggioMassimo() {
        val input = ReazioneInput(tempiMs = listOf(150, 180, 160, 140, 170))
        val risultato = useCase.calcola(input)
        assertEquals(100.0, risultato.punteggio, 0.001)
    }

    @Test
    fun reazioneNormale_punteggioMedio() {
        val input = ReazioneInput(tempiMs = listOf(400, 450, 420, 380, 430))
        val risultato = useCase.calcola(input)
        assertTrue(risultato.punteggio > 20.0)
        assertTrue(risultato.punteggio < 80.0)
    }

    @Test
    fun reazioneAlta_punteggioZero() {
        val input = ReazioneInput(tempiMs = listOf(900, 950, 1000, 880, 920))
        val risultato = useCase.calcola(input)
        assertEquals(0.0, risultato.punteggio, 0.001)
    }

    @Test
    fun listaVuota_punteggioZero() {
        val input = ReazioneInput(tempiMs = emptyList())
        val risultato = useCase.calcola(input)
        assertEquals(0.0, risultato.punteggio, 0.001)
    }

    @Test
    fun mediaCalcolataCorrettamente() {
        val input = ReazioneInput(tempiMs = listOf(200L, 400L, 600L))
        val risultato = useCase.calcola(input)
        assertEquals(400L, risultato.tempoMedioMs)
        assertEquals(200L, risultato.tempoMinimoMs)
        assertEquals(600L, risultato.tempoMassimoMs)
        assertEquals(3, risultato.numeroTentativi)
    }

    @Test
    fun punteggioSempreTra0e100() {
        val input = ReazioneInput(tempiMs = listOf(1, 5000, 300))
        val risultato = useCase.calcola(input)
        assertTrue(risultato.punteggio >= 0.0)
        assertTrue(risultato.punteggio <= 100.0)
    }
}
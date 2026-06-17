package com.raponisoftware.canidrive

import com.raponisoftware.canidrive.domain.usecases.calcolopunti.camminata.CalcolaPunteggioCamminata
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.camminata.CamminataInput
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test

class CalcolaPunteggioCamminataTest {
    private val useCase = CalcolaPunteggioCamminata()

    @Test
    fun camminataRettissima_punteggioAlto() {
        val campioni = List(500) { Triple(0.01f, it.toFloat() % 3, 9.81f) }
        val r = useCase.calcola(CamminataInput(campioni, 10000))
        assertTrue(r.punteggio > 60.0)
    }

    @Test
    fun camminataMoltoDeviata_punteggioBasso() {
        val campioni = List(500) { i -> Triple(i.toFloat(), 0f, 0f) }
        val r = useCase.calcola(CamminataInput(campioni, 10000))
        assertTrue(r.punteggio < 50.0)
    }

    @Test
    fun listaVuota_punteggioZero() {
        val r = useCase.calcola(CamminataInput(emptyList(), 10000))
        assertEquals(0.0, r.punteggio, 0.001)
    }
}
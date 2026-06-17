package com.raponisoftware.canidrive

import com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli.BersagliInput
import com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli.CalcolaPunteggioBersagli
import com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli.ColpoBersaglio
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test

class CalcolaPunteggioBersagliTest {
    private val useCase = CalcolaPunteggioBersagli()

    @Test
    fun tuttiColpitiFulminei_punteggioAlto() {
        val colpi = List(10) { ColpoBersaglio(200, 10f, true) }
        val r = useCase.calcola(BersagliInput(colpi))
        assertTrue(r.punteggio > 70.0)
    }

    @Test
    fun tuttiMancati_punteggioZero() {
        val colpi = List(10) { ColpoBersaglio(2500, 999f, false) }
        val r = useCase.calcola(BersagliInput(colpi))
        assertEquals(0.0, r.punteggio, 0.001)
    }

    @Test
    fun listaVuota_punteggioZero() {
        val r = useCase.calcola(BersagliInput(emptyList()))
        assertEquals(0.0, r.punteggio, 0.001)
    }

    @Test
    fun punteggioSempreTra0e100() {
        val colpi = listOf(
            ColpoBersaglio(100, 5f, true),
            ColpoBersaglio(3000, 999f, false)
        )
        val r = useCase.calcola(BersagliInput(colpi))
        assertTrue(r.punteggio in 0.0..100.0)
    }
}
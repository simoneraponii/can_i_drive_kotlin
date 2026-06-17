package com.raponisoftware.canidrive


import com.raponisoftware.canidrive.domain.usecases.calcolopunti.percorso.CalcolaPunteggioPercorso
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.percorso.PercorsoInput
import org.junit.Assert.*
import org.junit.Test

class CalcolaPunteggioPercorsoTest {
    private val useCase = CalcolaPunteggioPercorso()
    private val percorso = listOf(Pair(0.1f, 0.5f), Pair(0.5f, 0.5f), Pair(0.9f, 0.5f))

    @Test
    fun percorsoPerfetto_punteggioAlto() {
        val punti = listOf(Pair(0.1f, 0.5f), Pair(0.3f, 0.5f), Pair(0.5f, 0.5f), Pair(0.9f, 0.5f))
        val r = useCase.calcola(PercorsoInput(punti, percorso, 4000))
        assertTrue(r.punteggio > 80.0)
    }

    @Test
    fun percorsoDeviato_punteggioBasso() {
        val punti = listOf(Pair(0.1f, 0.1f), Pair(0.5f, 0.9f), Pair(0.9f, 0.1f))
        val r = useCase.calcola(PercorsoInput(punti, percorso, 5000))
        assertTrue(r.punteggio < 50.0)
    }

    @Test
    fun listaVuota_punteggioZero() {
        val r = useCase.calcola(PercorsoInput(emptyList(), percorso, 0))
        assertEquals(0.0, r.punteggio, 0.001)
    }
}
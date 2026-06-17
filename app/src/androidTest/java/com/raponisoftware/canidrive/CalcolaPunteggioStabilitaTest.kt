package com.raponisoftware.canidrive

import com.raponisoftware.canidrive.domain.usecases.calcolopunti.stabilita.CalcolaPunteggioStabilita
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.stabilita.StabilitaInput
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test

class CalcolaPunteggioStabilitaTest {
    private val useCase = CalcolaPunteggioStabilita()

    @Test
    fun telefonoStabileRestituiscePunteggioAlto() {
        //Arrange
        val campioniAccelerometro = List(100){ Triple(0.01f, 0.01f, 9.81f) }
        val campioniGiroscopio = List(100){ Triple(0.001f, 0.001f, 0.001f) }
        //Act
        val risultato = useCase.calcola(StabilitaInput(campioniAccelerometro,campioniGiroscopio))
        //Assert
        assertTrue("Punteggio dovrebbe essere > 80", risultato.punteggio > 80.0)
    }

    @Test
    fun telefonoInstabilePunteggioBasso(){
        //arrange
        val campioniAcc = List(100) { i ->
            Triple(i.toFloat(), -i.toFloat(), 9.81f)
        }
        val campioniGyro = List(100) { i ->
            Triple(i.toFloat() * 0.5f, 0f, 0f)
        }
        //ACT
        val risultato = useCase.calcola(StabilitaInput(campioniAcc, campioniGyro))
        //Assert
        assertTrue("Punteggio dovrebbe essere < 50", risultato.punteggio < 50.0)
    }

    @Test
    fun campioniVuotiRestituisce100(){
        val risultato = useCase.calcola(StabilitaInput(emptyList(), emptyList()))

        assertEquals(100.0, risultato.punteggio, 0.001)
    }

    @Test
    fun punteggioTraZeroeCento(){
        val campioniEstremi = List(100) { Triple(100f, 100f, 100f) }
        val risultato = useCase.calcola(StabilitaInput(campioniEstremi, campioniEstremi))

        assertTrue(risultato.punteggio >= 0.0)
        assertTrue(risultato.punteggio <= 100.0)
    }
}
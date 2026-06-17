package com.raponisoftware.canidrive


import com.raponisoftware.canidrive.domain.model.enums.LivelloBac
import com.raponisoftware.canidrive.domain.model.enums.Sesso
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.bac.BacInput
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.bac.CalcolaBacUseCase
import org.junit.Assert.*
import org.junit.Test

class CalcolaBacUseCaseTest {

    private val useCase = CalcolaBacUseCase()

    @Test
    fun nessunaBevanada_bacZero() {
        val input = BacInput(
            grammiAlcoolTotali = 0.0,
            pesoKg = 75.0,
            sesso = Sesso.MASCHIO
        )
        val r = useCase.calcola(input)
        assertEquals(0.0, r.bacPermille, 0.001)
        assertEquals(LivelloBac.SICURO, r.livello)
    }

    @Test
    fun bircchiereVino_uomo_attenzione() {
        // 125ml vino 13% = 125 * 0.13 * 0.789 = ~12.8g alcool
        val input = BacInput(
            grammiAlcoolTotali = 12.8,
            pesoKg = 75.0,
            sesso = Sesso.MASCHIO
        )
        val r = useCase.calcola(input)
        assertTrue(r.bacPermille > 0.1)
        assertTrue(r.bacPermille < 0.5)
    }

    @Test
    fun donnaPesoPiccolo_bacPiuAlto() {
        val inputUomo = BacInput(50.0, 80.0, Sesso.MASCHIO)
        val inputDonna = BacInput(50.0, 60.0, Sesso.FEMMINA)
        val uomo = useCase.calcola(inputUomo)
        val donna = useCase.calcola(inputDonna)
        assertTrue(donna.bacPermille > uomo.bacPermille)
    }

    @Test
    fun bacNonPuoEssereNegativo() {
        val input = BacInput(0.0, 75.0, Sesso.MASCHIO, oreTrascorse = 10.0)
        val r = useCase.calcola(input)
        assertTrue(r.bacPermille >= 0.0)
    }

    @Test
    fun bacAlto_livelloPericoloso() {
        // 200g alcool = molto ubriaco
        val input = BacInput(200.0, 70.0, Sesso.MASCHIO)
        val r = useCase.calcola(input)
        assertEquals(LivelloBac.PERICOLOSO, r.livello)
    }

    @Test
    fun oreTrascorse_riduconoBac() {
        val inputSubito = BacInput(50.0, 75.0, Sesso.MASCHIO, oreTrascorse = 0.0)
        val inputDopo2Ore = BacInput(50.0, 75.0, Sesso.MASCHIO, oreTrascorse = 2.0)
        val subito = useCase.calcola(inputSubito)
        val dopo = useCase.calcola(inputDopo2Ore)
        assertTrue(subito.bacPermille > dopo.bacPermille)
    }
}
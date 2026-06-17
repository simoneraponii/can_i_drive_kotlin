package com.raponisoftware.canidrive.domain.usecases.calcolopunti.bac

import com.raponisoftware.canidrive.domain.model.enums.*

class CalcolaBacUseCase {
    /** Stima il tasso alcolemico (‰) con la formula di Widmark e lo classifica per livello di rischio. */
    fun calcola(input: BacInput): BacRisultato {
        val r = if (input.sesso == Sesso.MASCHIO) 0.68 else 0.55
        val bac = (input.grammiAlcoolTotali / (input.pesoKg * r)) - (0.15 * input.oreTrascorse)
        val bacFinale = bac.coerceAtLeast(0.0)
        return BacRisultato(
            bacPermille = bacFinale,
            livello = when {
                bacFinale < 0.2 -> LivelloBac.SICURO
                bacFinale < 0.5 -> LivelloBac.ATTENZIONE
                bacFinale < 0.8 -> LivelloBac.LIMITE
                else -> LivelloBac.PERICOLOSO
            }
        )
    }
}

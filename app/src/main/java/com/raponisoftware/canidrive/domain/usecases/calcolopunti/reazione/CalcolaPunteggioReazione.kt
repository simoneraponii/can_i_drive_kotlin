package com.raponisoftware.canidrive.domain.usecase.reazione

import com.raponisoftware.canidrive.domain.usecases.calcolopunti.CalcolaPunteggioUseCase
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.reazione.ReazioneInput
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.reazione.ReazioneRisultato

class CalcolaPunteggioReazione : CalcolaPunteggioUseCase<ReazioneInput, ReazioneRisultato> {

    /** Calcola punteggio e statistiche (medio, minimo, massimo) dai tempi di reazione raccolti. */
    override fun calcola(input: ReazioneInput): ReazioneRisultato {
        if (input.tempiMs.isEmpty()) {
            return ReazioneRisultato(
                punteggio = 0.0,
                tempoMedioMs = 0,
                tempoMinimoMs = 0,
                tempoMassimoMs = 0,
                numeroTentativi = 0
            )
        }

        val medio = input.tempiMs.average().toLong()
        val minimo = input.tempiMs.min()
        val massimo = input.tempiMs.max()
        val punteggio = calcolaPunteggio(medio)

        return ReazioneRisultato(
            punteggio = punteggio,
            tempoMedioMs = medio,
            tempoMinimoMs = minimo,
            tempoMassimoMs = massimo,
            numeroTentativi = input.tempiMs.size
        )
    }

    /** Converte il [tempoMedioMs] in un punteggio 0–100: <200ms=100, >800ms=0. */
    private fun calcolaPunteggio(tempoMedioMs: Long): Double {
        // < 200ms = 100 punti (riflessi fulminei)
        // 200-400ms = range normale
        // > 800ms = 0 punti
        return when {
            tempoMedioMs < 200 -> 100.0
            tempoMedioMs > 800 -> 0.0
            else -> {
                val normalizzato = (tempoMedioMs - 200).toDouble() / (800 - 200)
                (100.0 * (1.0 - normalizzato)).coerceIn(0.0, 100.0)
            }
        }
    }
}

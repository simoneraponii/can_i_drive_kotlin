package com.raponisoftware.canidrive.domain.usecases.calcolopunti.percorso


import com.raponisoftware.canidrive.domain.usecases.calcolopunti.CalcolaPunteggioUseCase
import kotlin.math.sqrt

class CalcolaPunteggioPercorso : CalcolaPunteggioUseCase<PercorsoInput, PercorsoRisultato> {

    /** Calcola il punteggio combinando deviazione dalla traiettoria ideale (80%) e tempo (20%). */
    override fun calcola(input: PercorsoInput): PercorsoRisultato {
        if (input.puntiSeguiti.isEmpty()) return PercorsoRisultato(0.0, 0.0, input.tempoCompletamentoMs)

        val deviazioneMedia = input.puntiSeguiti.map { punto ->
            input.puntiPercorso.minOf { p ->
                val dx = punto.first - p.first
                val dy = punto.second - p.second
                sqrt((dx * dx + dy * dy).toDouble())
            }
        }.average()

        val pDeviazione = (100.0 - deviazioneMedia * 500).coerceIn(0.0, 100.0)
        val pTempo = when {
            input.tempoCompletamentoMs < 5000 -> 100.0
            input.tempoCompletamentoMs > 20000 -> 50.0
            else -> (100.0 - (input.tempoCompletamentoMs - 5000).toDouble() / 300).coerceIn(50.0, 100.0)
        }

        return PercorsoRisultato(
            punteggio = (pDeviazione * 0.8 + pTempo * 0.2).coerceIn(0.0, 100.0),
            deviazioneMedia = deviazioneMedia,
            tempoCompletamentoMs = input.tempoCompletamentoMs
        )
    }
}

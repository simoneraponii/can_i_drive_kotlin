package com.raponisoftware.canidrive.domain.usecases.calcolopunti.camminata

import com.raponisoftware.canidrive.domain.usecases.calcolopunti.CalcolaPunteggioUseCase
import kotlin.math.sqrt

class CalcolaPunteggioCamminata : CalcolaPunteggioUseCase<CamminataInput, CamminataRisultato> {

    /** Calcola il punteggio combinando deviazione laterale (70%) e passi rilevati rispetto all'atteso (30%). */
    override fun calcola(input: CamminataInput): CamminataRisultato {
        if (input.campioni.isEmpty()) return CamminataRisultato(0.0, 0.0, 0)

        val valoriX = input.campioni.map { it.first.toDouble() }
        val mediaX = valoriX.average()
        val devX = sqrt(valoriX.map { (it - mediaX) * (it - mediaX) }.average())

        val passi = contaPassi(input.campioni)
        val passiAttesi = (input.duratMs / 1000.0 * 2).toInt()

        val pDeviazione = (100.0 - devX * 30).coerceIn(0.0, 100.0)

        // penalizzo se l'utente fa il furbo e non cammina
        val pPassi = if (passiAttesi == 0) 50.0 else
            (100.0 - kotlin.math.abs(passi - passiAttesi).toDouble() / passiAttesi * 100).coerceIn(0.0, 100.0)

        return CamminataRisultato(
            punteggio = (pDeviazione * 0.7 + pPassi * 0.3).coerceIn(0.0, 100.0),
            deviazioneTraiettoria = devX,
            passiContati = passi
        )
    }

    /** Conta i passi rilevati sull'asse Z mediante soglia di picco sul segnale dell'accelerometro. */
    private fun contaPassi(campioni: List<Triple<Float, Float, Float>>): Int {
        val valoriZ = campioni.map { it.third.toDouble() }
        val media = valoriZ.average()
        var passi = 0
        var sopra = false
        val soglia = 1.5

        for (v in valoriZ) {
            if (!sopra && v > media + soglia) { sopra = true; passi++ }
            else if (sopra && v < media) sopra = false
        }
        return passi
    }
}

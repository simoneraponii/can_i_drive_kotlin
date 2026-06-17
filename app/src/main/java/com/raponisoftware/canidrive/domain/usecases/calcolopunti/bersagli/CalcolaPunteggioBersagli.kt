package com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli


import com.raponisoftware.canidrive.domain.usecases.calcolopunti.CalcolaPunteggioUseCase

class CalcolaPunteggioBersagli : CalcolaPunteggioUseCase<BersagliInput, BersagliRisultato> {

    /** Calcola il punteggio combinando accuratezza (50%), precisione (25%) e velocità (25%) sui colpi. */
    override fun calcola(input: BersagliInput): BersagliRisultato {
        val totali = input.colpi.size
        if (totali == 0) return BersagliRisultato(0.0, 0, 0, 0.0, 0)

        val mancati = input.colpi.count { !it.colpito }
        val colpiti = input.colpi.filter { it.colpito }

        val percentualeColpiti = (totali - mancati).toDouble() / totali
        val distanzaMedia = if (colpiti.isEmpty()) 200.0
        else colpiti.map { it.distanzaDalCentroPx.toDouble() }.average()
        val tempoMedio = if (colpiti.isEmpty()) 2000L
        else colpiti.map { it.tempoMs }.average().toLong()

        val pAccuratezza = percentualeColpiti * 100
        val pPrecisione = (100.0 - distanzaMedia / 2.0).coerceIn(0.0, 100.0)
        val pVelocita = when {
            tempoMedio < 300 -> 100.0
            tempoMedio > 1500 -> 0.0
            else -> (100.0 * (1.0 - (tempoMedio - 300).toDouble() / 1200)).coerceIn(0.0, 100.0)
        }

        return BersagliRisultato(
            punteggio = (pAccuratezza * 0.5 + pPrecisione * 0.25 + pVelocita * 0.25).coerceIn(0.0, 100.0),
            colpiTotali = totali,
            colpiMancati = mancati,
            distanzaMediaPx = distanzaMedia,
            tempoMedioMs = tempoMedio
        )
    }
}

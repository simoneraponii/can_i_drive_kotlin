package com.raponisoftware.canidrive.domain.usecases.calcolopunti.stabilita

import com.raponisoftware.canidrive.domain.usecases.calcolopunti.CalcolaPunteggioUseCase
import kotlin.math.sqrt

class CalcolaPunteggioStabilita : CalcolaPunteggioUseCase<StabilitaInput, StabilitaRisultato> {

    /** Calcola punteggio, deviazione accelerometro e deviazione giroscopio a partire dai campioni raccolti. */
    override fun calcola(input: StabilitaInput): StabilitaRisultato {
        val deviazioneAccelerometro = calcolaDeviazione(input.campioniAccelerometro)
        val deviazioneGiroscopio = calcolaDeviazione(input.campioniGiroscopio)
        val punteggio = calcolaPunteggio(deviazioneAccelerometro, deviazioneGiroscopio)

        return StabilitaRisultato(
            punteggio = punteggio,
            deviazioneAccelerometro = deviazioneAccelerometro,
            deviazioneGiroscopio = deviazioneGiroscopio
        )
    }

    /** Calcola la deviazione standard del modulo dei vettori 3D nei [campioni]. */
    private fun calcolaDeviazione(campioni: List<Triple<Float, Float, Float>>):Double {
        if(campioni.isEmpty()) return 0.0

        val moduloVettori = campioni.map {
            sqrt((it.first * it.first + it.second * it.second + it.third * it.third).toDouble())
        }

        var media = moduloVettori.average()
        val varianza = moduloVettori.map {(it-media)*(it-media)}.average()
        return sqrt(varianza)
    }

    /** Converte deviazione accelerometro e giroscopio in un punteggio da 0 a 100. */
    private fun calcolaPunteggio(devAcc: Double, devGyro: Double): Double {
        val penalita = (devAcc * 20) + (devGyro * 30)
        return (100.0 - penalita).coerceIn(0.0, 100.0)
    }


}

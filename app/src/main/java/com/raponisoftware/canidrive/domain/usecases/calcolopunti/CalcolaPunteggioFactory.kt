package com.raponisoftware.canidrive.domain.usecases.calcolopunti

import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli.CalcolaPunteggioBersagli
import com.raponisoftware.canidrive.domain.usecase.reazione.CalcolaPunteggioReazione
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.camminata.CalcolaPunteggioCamminata
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.percorso.CalcolaPunteggioPercorso
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.stabilita.CalcolaPunteggioStabilita

class CalcolaPunteggioFactory {
    /** Restituisce l'implementazione di [CalcolaPunteggioUseCase] corretta per il [tipo] di test indicato.
     * Di base è la factory per lo strategy patterm*/
    fun get(tipo: TipoTest): CalcolaPunteggioUseCase<*, *> = when (tipo) {
        TipoTest.STABILITA -> CalcolaPunteggioStabilita()
        TipoTest.REAZIONE -> CalcolaPunteggioReazione()
        TipoTest.BERSAGLI  -> CalcolaPunteggioBersagli()
        TipoTest.PERCORSO  -> CalcolaPunteggioPercorso()
        TipoTest.CAMMINATA -> CalcolaPunteggioCamminata()

    }
}

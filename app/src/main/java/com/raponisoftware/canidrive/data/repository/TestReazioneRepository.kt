package com.raponisoftware.canidrive.data.repository

import com.raponisoftware.canidrive.data.db.dao.TestReazioneDao
import com.raponisoftware.canidrive.data.db.entity.TestReazione
import com.raponisoftware.canidrive.domain.model.TestReazioneModel
import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TestReazioneRepository(private val dao: TestReazioneDao) {

    /** Inserisce il risultato del test reazione nel database e restituisce l'ID generato. */
    suspend fun inserisci(model: TestReazioneModel): Long =
        dao.inserisciTestReazione(model.toEntity())

    /** Restituisce il test reazione associato alla sessione [sessioneId], o null se assente. */
    fun getBySessione(sessioneId: Int): Flow<TestReazioneModel?> =
        dao.getTestReazioneDiSessione(sessioneId).map { it?.toModel() }

    /** Restituisce i test reazione baseline dell'utente con [utenteId]. */
    fun getBaseline(utenteId: Int): Flow<List<TestReazioneModel>> =
        dao.getBaselineReazione(utenteId).map { lista -> lista.map { it.toModel() } }
}

/** Converte l'entità Room [TestReazione] nel modello di dominio [TestReazioneModel]. */
fun TestReazione.toModel() = TestReazioneModel(
    id = id,
    sessioneId = sessioneId,
    tipoTest = TipoTest.REAZIONE,
    punteggio = punteggio,
    completatoAlle = completatoAlle,
    tempoMedioMs = tempoMedioMs,
    tempoMinimoMs = tempoMinimoMs,
    tempoMassimoMs = tempoMassimoMs,
    numeroTentativi = numeroTentativi
)

/** Converte il modello di dominio [TestReazioneModel] nell'entità Room [TestReazione]. */
fun TestReazioneModel.toEntity() = TestReazione(
    id = id,
    sessioneId = sessioneId,
    punteggio = punteggio,
    completatoAlle = completatoAlle,
    tempoMedioMs = tempoMedioMs,
    tempoMinimoMs = tempoMinimoMs,
    tempoMassimoMs = tempoMassimoMs,
    numeroTentativi = numeroTentativi
)

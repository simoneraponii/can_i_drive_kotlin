package com.raponisoftware.canidrive.data.repository

import com.raponisoftware.canidrive.data.db.dao.TestCamminataDao
import com.raponisoftware.canidrive.data.db.entity.TestCamminata
import com.raponisoftware.canidrive.domain.model.TestCamminataModel
import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TestCamminataRepository(private val dao: TestCamminataDao) {

    /** Inserisce il risultato del test camminata nel database e restituisce l'ID generato. */
    suspend fun inserisci(model: TestCamminataModel): Long =
        dao.inserisciTestCamminata(model.toEntity())

    /** Restituisce il test camminata associato alla sessione [sessioneId], o null se assente. */
    fun getBySessione(sessioneId: Int): Flow<TestCamminataModel?> =
        dao.getTestCamminataDiSessione(sessioneId).map { it?.toModel() }

    /** Restituisce i test camminata baseline dell'utente con [utenteId]. */
    fun getBaseline(utenteId: Int): Flow<List<TestCamminataModel>> =
        dao.getBaselineCamminata(utenteId).map { lista -> lista.map { it.toModel() } }
}

/** Converte l'entità Room [TestCamminata] nel modello di dominio [TestCamminataModel]. */
fun TestCamminata.toModel() = TestCamminataModel(
    id = id,
    sessioneId = sessioneId,
    tipoTest = TipoTest.CAMMINATA,
    punteggio = punteggio,
    completatoAlle = completatoAlle,
    deviazioneTraiettoria = deviazioneTraiettoria,
    passiContati = passiContati
)

/** Converte il modello di dominio [TestCamminataModel] nell'entità Room [TestCamminata]. */
fun TestCamminataModel.toEntity() = TestCamminata(
    id = id,
    sessioneId = sessioneId,
    punteggio = punteggio,
    completatoAlle = completatoAlle,
    deviazioneTraiettoria = deviazioneTraiettoria,
    passiContati = passiContati
)

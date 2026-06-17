package com.raponisoftware.canidrive.data.repository

import com.raponisoftware.canidrive.data.db.dao.TestPercorsoDao
import com.raponisoftware.canidrive.data.db.entity.TestPercorso
import com.raponisoftware.canidrive.domain.model.TestPercorsoModel
import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TestPercorsoRepository(private val dao: TestPercorsoDao) {

    /** Inserisce il risultato del test percorso nel database e restituisce l'ID generato. */
    suspend fun inserisci(model: TestPercorsoModel): Long =
        dao.inserisciTestPercorso(model.toEntity())

    /** Restituisce il test percorso associato alla sessione [sessioneId], o null se assente. */
    fun getBySessione(sessioneId: Int): Flow<TestPercorsoModel?> =
        dao.getTestPercorsoDiSessione(sessioneId).map { it?.toModel() }

    /** Restituisce i test percorso baseline dell'utente con [utenteId]. */
    fun getBaseline(utenteId: Int): Flow<List<TestPercorsoModel>> =
        dao.getBaselinePercorso(utenteId).map { lista -> lista.map { it.toModel() } }
}

/** Converte l'entità Room [TestPercorso] nel modello di dominio [TestPercorsoModel]. */
fun TestPercorso.toModel() = TestPercorsoModel(
    id = id,
    sessioneId = sessioneId,
    tipoTest = TipoTest.PERCORSO,
    punteggio = punteggio,
    completatoAlle = completatoAlle,
    deviazioneMedia = deviazioneMedia,
    tempoCompletamentoMs = tempoCompletamentoMs
)

/** Converte il modello di dominio [TestPercorsoModel] nell'entità Room [TestPercorso]. */
fun TestPercorsoModel.toEntity() = TestPercorso(
    id = id,
    sessioneId = sessioneId,
    punteggio = punteggio,
    completatoAlle = completatoAlle,
    deviazioneMedia = deviazioneMedia,
    tempoCompletamentoMs = tempoCompletamentoMs
)

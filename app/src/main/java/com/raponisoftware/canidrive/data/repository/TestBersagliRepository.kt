package com.raponisoftware.canidrive.data.repository

import com.raponisoftware.canidrive.data.db.dao.TestBersagliDao
import com.raponisoftware.canidrive.data.db.entity.TestBersagli
import com.raponisoftware.canidrive.domain.model.TestBersagliModel
import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TestBersagliRepository(private val dao: TestBersagliDao) {

    /** Inserisce il risultato del test bersagli nel database e restituisce l'ID generato. */
    suspend fun inserisci(model: TestBersagliModel): Long =
        dao.inserisciTestBersagli(model.toEntity())

    /** Restituisce il test bersagli associato alla sessione [sessioneId], o null se assente. */
    fun getBySessione(sessioneId: Int): Flow<TestBersagliModel?> =
        dao.getTestBersagliDiSessione(sessioneId).map { it?.toModel() }

    /** Restituisce i test bersagli baseline dell'utente con [utenteId]. */
    fun getBaseline(utenteId: Int): Flow<List<TestBersagliModel>> =
        dao.getBaselineBersagli(utenteId).map { lista -> lista.map { it.toModel() } }
}

/** Converte l'entità Room [TestBersagli] nel modello di dominio [TestBersagliModel]. */
fun TestBersagli.toModel() = TestBersagliModel(
    id = id,
    sessioneId = sessioneId,
    tipoTest = TipoTest.BERSAGLI,
    punteggio = punteggio,
    completatoAlle = completatoAlle,
    colpiTotali = colpiTotali,
    colpiMancati = colpiMancati,
    distanzaMediaPx = distanzaMediaPx,
    tempoMedioMs = tempoMedioMs
)

/** Converte il modello di dominio [TestBersagliModel] nell'entità Room [TestBersagli]. */
fun TestBersagliModel.toEntity() = TestBersagli(
    id = id,
    sessioneId = sessioneId,
    punteggio = punteggio,
    completatoAlle = completatoAlle,
    colpiTotali = colpiTotali,
    colpiMancati = colpiMancati,
    distanzaMediaPx = distanzaMediaPx,
    tempoMedioMs = tempoMedioMs
)

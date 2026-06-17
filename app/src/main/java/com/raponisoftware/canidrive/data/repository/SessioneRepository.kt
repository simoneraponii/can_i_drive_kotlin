package com.raponisoftware.canidrive.data.repository

import com.raponisoftware.canidrive.data.db.dao.SessioneBevandaDao
import com.raponisoftware.canidrive.data.db.dao.SessioneDao
import com.raponisoftware.canidrive.data.db.entity.Sessione
import com.raponisoftware.canidrive.data.db.entity.SessioneBevanda
import com.raponisoftware.canidrive.domain.model.SessioneBevandaModel
import com.raponisoftware.canidrive.domain.model.SessioneModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessioneRepository(
    private val sessioneDao: SessioneDao,
    private val sessioneBevandaDao: SessioneBevandaDao
) {
    /** Restituisce tutte le sessioni (baseline e reali) dell'utente con [utenteId]. */
    fun getSessioniUtente(utenteId: Int): Flow<List<SessioneModel>> =
        sessioneDao.getSessioniUtente(utenteId)
            .map { lista -> lista.map { it.toModel() } }

    /** Restituisce solo le sessioni baseline dell'utente con [utenteId]. */
    fun getSessioniBaseline(utenteId: Int): Flow<List<SessioneModel>> =
        sessioneDao.getSessioniBaseline(utenteId)
            .map { lista -> lista.map { it.toModel() } }

    /** Restituisce la sessione con il dato [id] o null se non esiste. */
    fun getSessioneById(id: Int): Flow<SessioneModel?> =
        sessioneDao.getSessioneById(id)
            .map { it?.toModel() }

    /** Inserisce una nuova sessione nel database e restituisce il suo ID generato. */
    suspend fun inserisciSessione(model: SessioneModel): Long =
        sessioneDao.inserisciSessione(model.toEntity())

    /** Aggiorna i dati di una sessione esistente nel database. */
    suspend fun aggiornaSessione(model: SessioneModel) =
        sessioneDao.aggiornaSessione(model.toEntity())

    /** Rimuove la sessione e i dati correlati dal database. */
    suspend fun eliminaSessione(model: SessioneModel) =
        sessioneDao.eliminaSessione(model.toEntity())

    /** Aggiorna il punteggio finale e il flag canIDrive della sessione con [id]. */
    suspend fun aggiornaRisultatoFinale(id: Int, punteggio: Double, canIDrive: Boolean) =
        sessioneDao.aggiornaRisultatoFinale(id, punteggio, canIDrive)

    /** Inserisce in blocco tutte le bevande consumate nella sessione [sessioneId]. */
    suspend fun inserisciBevande(sessioneId: Int, lista: List<SessioneBevandaModel>) =
        sessioneBevandaDao.inserisciTutte(lista.map { it.toEntity(sessioneId) })

    /** Restituisce le bevande associate alla sessione [sessioneId] come flusso reattivo. */
    fun getSessioneBevande(sessioneId: Int): Flow<List<SessioneBevanda>> =
        sessioneBevandaDao.getBevandeDiSessione(sessioneId)

    /** Elimina tutte le bevande associate alla sessione [sessioneId]. */
    suspend fun eliminaBevandeDiSessione(sessioneId: Int) =
        sessioneBevandaDao.eliminaTutteDiSessione(sessioneId)

    /** Restituisce solo le sessioni non-baseline dell'utente con [utenteId]. */
    fun getSessioniReali(utenteId: Int): Flow<List<SessioneModel>> =
        sessioneDao.getSessioniReali(utenteId)
            .map { lista -> lista.map { it.toModel() } }

    /** Aggiorna il tasso alcolemico stimato della sessione con [id]. */
    suspend fun aggiornaBac(id: Int, bac: Double) =
        sessioneDao.aggiornaBac(id, bac)
}

/** Converte l'entità Room [Sessione] nel modello di dominio [SessioneModel]. */
fun Sessione.toModel() = SessioneModel(
    id = id,
    utenteId = utenteId,
    dataOra = dataOra,
    isBaseline = isBaseline,
    tassoAlcolemicoStimato = tassoAlcolemicoStimato,
    bevande = emptyList(),
    punteggioFinale = punteggioFinale,
    canIDrive = canIDrive
)

/** Converte il modello di dominio [SessioneModel] nell'entità Room [Sessione]. */
fun SessioneModel.toEntity() = Sessione(
    id = id,
    utenteId = utenteId,
    dataOra = dataOra,
    isBaseline = isBaseline,
    tassoAlcolemicoStimato = tassoAlcolemicoStimato,
    punteggioFinale = punteggioFinale,
    canIDrive = canIDrive ?: false
)

/** Converte il modello [SessioneBevandaModel] nell'entità Room legata alla sessione [sessioneId]. */
fun SessioneBevandaModel.toEntity(sessioneId: Int) = SessioneBevanda(
    sessioneId = sessioneId,
    bevandaId = bevanda.id,
    quantita = quantita,
    mlCustom = mlCustom
)

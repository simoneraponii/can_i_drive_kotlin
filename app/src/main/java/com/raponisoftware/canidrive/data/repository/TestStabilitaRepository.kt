package com.raponisoftware.canidrive.data.repository

import com.raponisoftware.canidrive.data.db.dao.TestStabilitaDao
import com.raponisoftware.canidrive.data.db.entity.TestStabilita
import com.raponisoftware.canidrive.domain.model.TestStabilitaModel
import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime

class TestStabilitaRepository(private val dao: TestStabilitaDao) {

    /** Inserisce il risultato del test stabilità nel database e restituisce l'ID generato. */
    suspend fun inserisci(model: TestStabilitaModel): Long =
        dao.inserisciTestStabilita(model.toEntity())

    /** Restituisce il test stabilità associato alla sessione [sessioneId], o null se assente. */
    fun getBySessione(sessioneId: Int): Flow<TestStabilitaModel?> =
        dao.getTestStabilitaDiSessione(sessioneId).map { it?.toModel() }

    /** Restituisce i test stabilità baseline dell'utente con [utenteId]. */
    fun getBaseline(utenteId: Int): Flow<List<TestStabilitaModel>> =
        dao.getBaselineStabilita(utenteId).map { lista -> lista.map { it.toModel() } }
}

/** Converte l'entità Room [TestStabilita] nel modello di dominio [TestStabilitaModel]. */
fun TestStabilita.toModel() = TestStabilitaModel(
    id = id,
    sessioneId = sessioneId,
    tipoTest = TipoTest.STABILITA,
    punteggio = punteggio,
    completatoAlle = completatoAlle,
    deviazioneAccelerometro = deviazioneAccelerometro,
    deviazioneGiroscopio = deviazioneGiroscopio
)

/** Converte il modello di dominio [TestStabilitaModel] nell'entità Room [TestStabilita]. */
fun TestStabilitaModel.toEntity() = TestStabilita(
    id = id,
    sessioneId = sessioneId,
    punteggio = punteggio,
    completatoAlle = completatoAlle,
    deviazioneAccelerometro = deviazioneAccelerometro,
    deviazioneGiroscopio = deviazioneGiroscopio
)

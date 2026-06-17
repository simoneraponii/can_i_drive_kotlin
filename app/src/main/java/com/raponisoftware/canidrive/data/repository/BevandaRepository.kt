package com.raponisoftware.canidrive.data.repository

import com.raponisoftware.canidrive.data.db.dao.BevandaDao
import com.raponisoftware.canidrive.data.db.entity.Bevanda
import com.raponisoftware.canidrive.domain.model.BevandaModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BevandaRepository(private val dao: BevandaDao) {

    /** Restituisce tutte le bevande disponibili. */
    fun getAllBevande(): Flow<List<BevandaModel>> =
        dao.getAllBevande().map { lista -> lista.map { it.toModel() } }
}

/** Converte l'entità Room [Bevanda] nel modello di dominio [BevandaModel]. */
fun Bevanda.toModel() = BevandaModel(
    id = id,
    nome = nome,
    gradazioneAlcolica = gradazioneAlcolica,
    volumeStandardMl = volumeStandardMl,
    isCustom = isCustom
)

/** Converte il modello di dominio [BevandaModel] nell'entità Room [Bevanda]. */
fun BevandaModel.toEntity() = Bevanda(
    id = id,
    nome = nome,
    gradazioneAlcolica = gradazioneAlcolica,
    volumeStandardMl = volumeStandardMl,
    isCustom = isCustom
)

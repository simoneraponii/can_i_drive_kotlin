package com.raponisoftware.canidrive.data.repository

import com.raponisoftware.canidrive.data.db.dao.UtenteDao
import com.raponisoftware.canidrive.data.db.entity.Utente
import com.raponisoftware.canidrive.domain.model.UtenteModel
import com.raponisoftware.canidrive.domain.model.enums.Sesso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UtenteRepository(private val utenteDao: UtenteDao) {

    /** Restituisce la lista di tutti gli utenti registrati come flusso reattivo. */
    fun getAllUtenti(): Flow<List<UtenteModel>> =
        utenteDao.getAllUtenti().map { lista -> lista.map { it.toModel() } }

    /** Restituisce l'utente con il dato [id] o null se non esiste. */
    fun getUtenteById(id: Int): Flow<UtenteModel?> =
        utenteDao.getUtenteById(id).map { it?.toModel() }

    /** Inserisce un nuovo utente nel database e restituisce il suo ID generato. */
    suspend fun inserisciUtente(model: UtenteModel): Long =
        utenteDao.insertUtente(model.toEntity())

    /** Aggiorna i dati di un utente esistente nel database. */
    suspend fun aggiornaUtente(model: UtenteModel) =
        utenteDao.updateUtente(model.toEntity())

    /** Rimuove l'utente e tutti i dati associati dal database. */
    suspend fun eliminaUtente(model: UtenteModel) =
        utenteDao.deleteUtente(model.toEntity())

    /** Aggiorna il peso corporeo dell'utente identificato da [id]. */
    suspend fun aggiornaPeso(id: Int, peso: Double) =
        utenteDao.aggiornaPesoUtente(id, peso)

    /** Imposta il flag baseline come completata per l'utente con il dato [id]. */
    suspend fun setBaselineCompletata(id: Int) =
        utenteDao.setBaselineCompletata(id)
}

/** Calcola l'hash SHA-256 della stringa [input] e lo restituisce in formato esadecimale. */
fun sha256(input: String): String {
    val bytes = java.security.MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}

/** Converte l'entità Room [Utente] nel modello di dominio [UtenteModel]. */
fun Utente.toModel() = UtenteModel(
    id = id,
    nome = nome,
    cognome = cognome,
    dataNascita = dataNascita,
    sesso = Sesso.fromDbString(sesso),
    pesoKg = pesoKg,
    altezzaCm = altezzaCm,
    baselineCompletata = baselineCompletata,
    email = email,
    passwordHash = passwordHash
)

/** Converte il modello di dominio [UtenteModel] nell'entità Room [Utente]. */
fun UtenteModel.toEntity() = Utente(
    id = id,
    nome = nome,
    cognome = cognome,
    dataNascita = dataNascita,
    sesso = sesso.toDbString(),
    pesoKg = pesoKg,
    altezzaCm = altezzaCm,
    baselineCompletata = baselineCompletata,
    email = email,
    passwordHash = passwordHash
)

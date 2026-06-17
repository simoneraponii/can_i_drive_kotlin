package com.raponisoftware.canidrive.data.db.dao

import androidx.room.*
import com.raponisoftware.canidrive.data.db.entity.Utente
import kotlinx.coroutines.flow.Flow

@Dao
interface UtenteDao {

    @Insert
    suspend fun insertUtente(utente: Utente): Long

    @Update
    suspend fun updateUtente(utente: Utente)

    @Delete
    suspend fun deleteUtente(utente: Utente)

    @Query("SELECT * FROM utenti")
    fun getAllUtenti(): Flow<List<Utente>>

    @Query("SELECT * FROM utenti WHERE id = :id")
    fun getUtenteById(id: Int): Flow<Utente?>

    @Query("UPDATE utenti SET baselineCompletata = 1 WHERE id = :id")
    suspend fun setBaselineCompletata(id: Int)

    @Query("UPDATE utenti SET pesoKg = :peso WHERE id = :id")
    suspend fun aggiornaPesoUtente(id: Int, peso: Double)
}
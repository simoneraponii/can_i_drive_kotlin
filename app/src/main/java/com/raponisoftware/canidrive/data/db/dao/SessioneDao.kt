package com.raponisoftware.canidrive.data.db.dao


import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.raponisoftware.canidrive.data.db.entity.Sessione
import kotlinx.coroutines.flow.Flow

@Dao
interface SessioneDao {

    @Insert
    suspend fun inserisciSessione(sessione: Sessione): Long

    @Update
    suspend fun aggiornaSessione(sessione: Sessione)

    @Delete
    suspend fun eliminaSessione(sessione: Sessione)

    @Query("SELECT * FROM sessioni WHERE utenteId = :utenteId ORDER BY dataOra DESC")
    fun getSessioniUtente(utenteId: Int): Flow<List<Sessione>>

    @Query("SELECT * FROM sessioni WHERE utenteId = :utenteId AND isBaseline = 1")
    fun getSessioniBaseline(utenteId: Int): Flow<List<Sessione>>

    @Query("SELECT * FROM sessioni WHERE id = :id")
    fun getSessioneById(id: Int): Flow<Sessione?>

    @Query("UPDATE sessioni SET punteggioFinale = :punteggio, canIDrive = :canIDrive WHERE id = :id")
    suspend fun aggiornaRisultatoFinale(id: Int, punteggio: Double, canIDrive: Boolean)

    @Query("SELECT * FROM sessioni WHERE utenteId = :utenteId AND isBaseline = 0 ORDER BY dataOra DESC")
    fun getSessioniReali(utenteId: Int): Flow<List<Sessione>>

    @Query("UPDATE sessioni SET tassoAlcolemicoStimato = :bac WHERE id = :id")
    suspend fun aggiornaBac(id: Int, bac: Double)
}
package com.raponisoftware.canidrive.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.raponisoftware.canidrive.data.db.entity.Bevanda
import com.raponisoftware.canidrive.data.db.entity.SessioneBevanda
import kotlinx.coroutines.flow.Flow

@Dao
interface SessioneBevandaDao {

    @Insert
    suspend fun inserisciSessioneBevanda(sessioneBevanda: SessioneBevanda)

    @Insert
    suspend fun inserisciTutte(lista: List<SessioneBevanda>)

    @Delete
    suspend fun eliminaSessioneBevanda(sessioneBevanda: SessioneBevanda)

    @Query("SELECT * FROM sessione_bevande WHERE sessioneId = :sessioneId")
    fun getBevandeDiSessione(sessioneId: Int): Flow<List<SessioneBevanda>>

    @Query("""
        SELECT b.* FROM bevande b
        INNER JOIN sessione_bevande sb ON sb.bevandaId = b.id
        WHERE sb.sessioneId = :sessioneId
    """)
    fun getBevandeDiSessioneConDettagli(sessioneId: Int): Flow<List<Bevanda>>

    @Query("DELETE FROM sessione_bevande WHERE sessioneId = :sessioneId")
    suspend fun eliminaTutteDiSessione(sessioneId: Int)
}
package com.raponisoftware.canidrive.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.raponisoftware.canidrive.data.db.entity.TestPercorso
import kotlinx.coroutines.flow.Flow

@Dao
interface TestPercorsoDao {

    @Insert
    suspend fun inserisciTestPercorso(test: TestPercorso): Long

    @Query("SELECT * FROM test_percorso WHERE sessioneId = :sessioneId")
    fun getTestPercorsoDiSessione(sessioneId: Int): Flow<TestPercorso?>

    @Query("SELECT * FROM test_percorso WHERE sessioneId IN (SELECT id FROM sessioni WHERE utenteId = :utenteId AND isBaseline = 1)")
    fun getBaselinePercorso(utenteId: Int): Flow<List<TestPercorso>>
}
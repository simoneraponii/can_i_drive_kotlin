package com.raponisoftware.canidrive.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.raponisoftware.canidrive.data.db.entity.TestReazione
import kotlinx.coroutines.flow.Flow

@Dao
interface TestReazioneDao {

    @Insert
    suspend fun inserisciTestReazione(test: TestReazione): Long

    @Query("SELECT * FROM test_reazione WHERE sessioneId = :sessioneId")
    fun getTestReazioneDiSessione(sessioneId: Int): Flow<TestReazione?>

    @Query("SELECT * FROM test_reazione WHERE sessioneId IN (SELECT id FROM sessioni WHERE utenteId = :utenteId AND isBaseline = 1)")
    fun getBaselineReazione(utenteId: Int): Flow<List<TestReazione>>
}
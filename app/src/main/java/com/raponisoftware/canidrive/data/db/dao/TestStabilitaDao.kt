package com.raponisoftware.canidrive.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.raponisoftware.canidrive.data.db.entity.TestStabilita
import kotlinx.coroutines.flow.Flow

@Dao
interface TestStabilitaDao {

    @Insert
    suspend fun inserisciTestStabilita(test: TestStabilita): Long

    @Query("SELECT * FROM test_stabilita WHERE sessioneId = :sessioneId")
    fun getTestStabilitaDiSessione(sessioneId: Int): Flow<TestStabilita?>

    @Query("SELECT * FROM test_stabilita WHERE sessioneId IN (SELECT id FROM sessioni WHERE utenteId = :utenteId AND isBaseline = 1)")
    fun getBaselineStabilita(utenteId: Int): Flow<List<TestStabilita>>
}
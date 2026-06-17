package com.raponisoftware.canidrive.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.raponisoftware.canidrive.data.db.entity.TestBersagli
import kotlinx.coroutines.flow.Flow

@Dao
interface TestBersagliDao {

    @Insert
    suspend fun inserisciTestBersagli(test: TestBersagli): Long

    @Query("SELECT * FROM test_bersagli WHERE sessioneId = :sessioneId")
    fun getTestBersagliDiSessione(sessioneId: Int): Flow<TestBersagli?>

    @Query("SELECT * FROM test_bersagli WHERE sessioneId IN (SELECT id FROM sessioni WHERE utenteId = :utenteId AND isBaseline = 1)")
    fun getBaselineBersagli(utenteId: Int): Flow<List<TestBersagli>>
}
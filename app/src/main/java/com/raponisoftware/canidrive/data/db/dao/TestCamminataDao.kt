package com.raponisoftware.canidrive.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.raponisoftware.canidrive.data.db.entity.TestCamminata
import kotlinx.coroutines.flow.Flow

@Dao
interface TestCamminataDao {

    @Insert
    suspend fun inserisciTestCamminata(test: TestCamminata): Long

    @Query("SELECT * FROM test_camminata WHERE sessioneId = :sessioneId")
    fun getTestCamminataDiSessione(sessioneId: Int): Flow<TestCamminata?>

    @Query("SELECT * FROM test_camminata WHERE sessioneId IN (SELECT id FROM sessioni WHERE utenteId = :utenteId AND isBaseline = 1)")
    fun getBaselineCamminata(utenteId: Int): Flow<List<TestCamminata>>
}
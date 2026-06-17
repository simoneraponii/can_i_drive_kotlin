package com.raponisoftware.canidrive.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.raponisoftware.canidrive.data.db.entity.Bevanda
import kotlinx.coroutines.flow.Flow

@Dao
interface BevandaDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserisciTutte(bevande: List<Bevanda>)

    @Query("SELECT * FROM bevande ORDER BY nome ASC")
    fun getAllBevande(): Flow<List<Bevanda>>
}

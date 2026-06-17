package com.raponisoftware.canidrive.data.db.entity


import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "sessione_bevande")
data class SessioneBevanda(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessioneId: Int,
    val bevandaId: Int,
    val quantita: Int,
    val mlCustom: Int? = null
)
package com.raponisoftware.canidrive.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "test_bersagli")
data class TestBersagli(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessioneId: Int,
    val punteggio: Double,
    val colpiTotali: Int,
    val colpiMancati: Int,
    val distanzaMediaPx: Double,
    val tempoMedioMs: Long,
    val completatoAlle: LocalDateTime = LocalDateTime.now()
)


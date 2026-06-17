package com.raponisoftware.canidrive.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "test_reazione")
data class TestReazione(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessioneId: Int,
    val punteggio: Double,
    val tempoMedioMs: Long,
    val tempoMinimoMs: Long,
    val tempoMassimoMs: Long,
    val numeroTentativi: Int,
    val completatoAlle: LocalDateTime = LocalDateTime.now()
)
package com.raponisoftware.canidrive.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "test_percorso")
data class TestPercorso(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessioneId: Int,
    val punteggio: Double,
    val deviazioneMedia: Double,
    val tempoCompletamentoMs: Long,
    val completatoAlle: LocalDateTime = LocalDateTime.now()
)
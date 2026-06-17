package com.raponisoftware.canidrive.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "test_camminata")
data class TestCamminata(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessioneId: Int,
    val punteggio: Double,
    val deviazioneTraiettoria: Double,
    val passiContati: Int,
    val completatoAlle: LocalDateTime = LocalDateTime.now()
)
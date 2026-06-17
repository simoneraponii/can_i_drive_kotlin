package com.raponisoftware.canidrive.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "test_stabilita")
data class TestStabilita(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessioneId: Int,
    val punteggio: Double,
    val deviazioneAccelerometro: Double,
    val deviazioneGiroscopio: Double,
    val completatoAlle: LocalDateTime = LocalDateTime.now()
)
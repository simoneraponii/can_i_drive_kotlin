package com.raponisoftware.canidrive.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime


@Entity(tableName = "sessioni")
data class Sessione(
    @PrimaryKey(autoGenerate = true) val id:Int=0,
    val utenteId: Int,
    val dataOra: LocalDateTime = LocalDateTime.now(),
    val isBaseline: Boolean = false,
    val tassoAlcolemicoStimato: Double = 0.0,
    val punteggioFinale: Double? = null,
    val canIDrive: Boolean? = null
)
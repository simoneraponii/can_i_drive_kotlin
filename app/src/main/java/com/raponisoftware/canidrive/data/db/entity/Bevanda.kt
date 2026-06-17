package com.raponisoftware.canidrive.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "bevande")
data class Bevanda(
    @PrimaryKey(autoGenerate = true) val id:Int=0,
    val nome: String,
    val gradazioneAlcolica: Double,
    val volumeStandardMl: Int,
    val isCustom: Boolean = false
)
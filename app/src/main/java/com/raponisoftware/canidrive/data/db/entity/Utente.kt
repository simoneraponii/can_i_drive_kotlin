package com.raponisoftware.canidrive.data.db.entity


import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "utenti")
data class Utente(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nome: String,
    val cognome: String,
    val dataNascita: LocalDate,
    val sesso: String,
    val pesoKg: Double,
    val altezzaCm: Int,
    val baselineCompletata: Boolean = false,
    val email: String = "",
    val passwordHash: String = ""
)
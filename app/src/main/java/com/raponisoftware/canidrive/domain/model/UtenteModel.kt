package com.raponisoftware.canidrive.domain.model

import com.raponisoftware.canidrive.domain.model.enums.Sesso
import java.time.LocalDate

data class UtenteModel(
    val id: Int = 0,
    val nome: String,
    val cognome: String,
    val dataNascita: LocalDate,
    val sesso: Sesso,
    val pesoKg: Double,
    val altezzaCm: Int,
    val baselineCompletata: Boolean = false,
    val email: String = "",
    val passwordHash: String = ""
) {
    val nomeCompleto get() = "$nome $cognome"
    val eta get() = java.time.Period.between(dataNascita, LocalDate.now()).years
}
package com.raponisoftware.canidrive.domain.model.enums

enum class Sesso {
    MASCHIO,
    FEMMINA;

    /** Restituisce la stringa "M" o "F" usata per la persistenza nel database. */
    fun toDbString() = when (this) {
        MASCHIO -> "M"
        FEMMINA -> "F"
    }

    companion object {
        /** Converte la stringa "M"/"F" letta dal database nel corrispondente valore enum. */
        fun fromDbString(value: String) = when (value) {
            "M" -> MASCHIO
            "F" -> FEMMINA
            else -> throw IllegalArgumentException("Sesso non valido: $value")
        }
    }
}

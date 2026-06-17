package com.raponisoftware.canidrive.domain.model.enums

enum class LivelloBac {
    SICURO,    // < 0.2
    ATTENZIONE, // 0.2 - 0.5
    LIMITE,    // 0.5 - 0.8
    PERICOLOSO  // > 0.8
}
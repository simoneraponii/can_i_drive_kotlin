package com.raponisoftware.canidrive.domain.usecases.calcolopunti

interface CalcolaPunteggioUseCase<T,R> {
    fun calcola(input: T):R
}
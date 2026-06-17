package com.raponisoftware.canidrive.ui.tests.reazione

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.raponisoftware.canidrive.CanIDriveApp
import com.raponisoftware.canidrive.data.repository.TestReazioneRepository
import com.raponisoftware.canidrive.domain.model.TestReazioneModel
import com.raponisoftware.canidrive.domain.usecase.reazione.CalcolaPunteggioReazione
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.reazione.ReazioneInput
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.reazione.ReazioneRisultato
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import kotlin.random.Random

class ReazioneViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TestReazioneRepository(
        (application as CanIDriveApp).database.testReazioneDao()
    )
    private val useCase = CalcolaPunteggioReazione()

    companion object {
        const val RIPETIZIONI = 5
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.AndroidViewModelFactory() {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = extras[APPLICATION_KEY]!!
                return ReazioneViewModel(application) as T
            }
        }
    }

    private val _stato = MutableStateFlow<ReazioneStato>(ReazioneStato.Attesa)
    val stato: StateFlow<ReazioneStato> = _stato.asStateFlow()

    private val _ripetizionCorrente = MutableStateFlow(0)
    val ripetizionCorrente: StateFlow<Int> = _ripetizionCorrente.asStateFlow()

    private val _ultimoTempoMs = MutableStateFlow<Long?>(null)
    val ultimoTempoMs: StateFlow<Long?> = _ultimoTempoMs.asStateFlow()

    private val _risultato = MutableStateFlow<ReazioneRisultato?>(null)
    val risultato: StateFlow<ReazioneRisultato?> = _risultato.asStateFlow()

    private val tempiRaccolti = mutableListOf<Long>()
    private var tempoInizioReazione = 0L

    /** Azzera i tempi raccolti e avvia la prima ripetizione del test. */
    fun iniziaTest() {
        tempiRaccolti.clear()
        _ripetizionCorrente.value = 0
        _stato.value = ReazioneStato.Preparazione
        avviaProssima()
    }

    /** Mostra lo schermo di preparazione, poi attende un ritardo casuale prima di chiedere la reazione. */
    private fun avviaProssima() {
        viewModelScope.launch {
            _stato.value = ReazioneStato.Preparazione
            delay(2000) // "preparati..."

            _stato.value = ReazioneStato.InAttesa
            val attesaRandom = Random.nextLong(1000, 4000)
            delay(attesaRandom)

            // cambia colore — registra inizio reazione
            tempoInizioReazione = System.currentTimeMillis()
            _stato.value = ReazioneStato.Reagisci
        }
    }

    /** Registra il tempo di reazione al tocco e avanza alla ripetizione successiva o chiude il test. */
    fun toccoRilevato() {
        if (_stato.value != ReazioneStato.Reagisci) return

        val tempoReazione = System.currentTimeMillis() - tempoInizioReazione
        tempiRaccolti.add(tempoReazione)
        _ultimoTempoMs.value = tempoReazione
        _ripetizionCorrente.value++

        if (_ripetizionCorrente.value >= RIPETIZIONI) {
            val risultato = useCase.calcola(ReazioneInput(tempiRaccolti.toList()))
            _risultato.value = risultato
            _stato.value = ReazioneStato.Completato
        } else {
            _stato.value = ReazioneStato.RisultatoParziale
            viewModelScope.launch {
                delay(1500)
                avviaProssima()
            }
        }
    }

    /** Registra una penalità di 1500 ms per tocco anticipato e avanza alla ripetizione successiva. */
    fun toccoPrematuro() {
        if (_stato.value != ReazioneStato.InAttesa) return

        tempiRaccolti.add(1500L)
        _ultimoTempoMs.value = 1500L
        _ripetizionCorrente.value++

        if (_ripetizionCorrente.value >= RIPETIZIONI) {
            val risultato = useCase.calcola(ReazioneInput(tempiRaccolti.toList()))
            _risultato.value = risultato
            _stato.value = ReazioneStato.Completato
        } else {
            _stato.value = ReazioneStato.Penalita
            viewModelScope.launch {
                delay(1500)
                avviaProssima()
            }
        }
    }

    /** Persiste il risultato del test nella sessione identificata da [sessioneId]. */
    suspend fun salva(sessioneId: Int) {
        val r = _risultato.value ?: return
        repository.inserisci(
            TestReazioneModel(
                sessioneId = sessioneId,
                punteggio = r.punteggio,
                tempoMedioMs = r.tempoMedioMs,
                tempoMinimoMs = r.tempoMinimoMs,
                tempoMassimoMs = r.tempoMassimoMs,
                numeroTentativi = r.numeroTentativi,
                completatoAlle = LocalDateTime.now()
            )
        )
    }
}

sealed class ReazioneStato {
    object Attesa : ReazioneStato()
    object Preparazione : ReazioneStato()
    object InAttesa : ReazioneStato()
    object Reagisci : ReazioneStato()
    object RisultatoParziale : ReazioneStato()
    object Penalita : ReazioneStato()
    object Completato : ReazioneStato()
}

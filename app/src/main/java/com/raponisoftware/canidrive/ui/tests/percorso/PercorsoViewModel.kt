package com.raponisoftware.canidrive.ui.tests.percorso


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.raponisoftware.canidrive.CanIDriveApp
import com.raponisoftware.canidrive.data.repository.TestPercorsoRepository
import com.raponisoftware.canidrive.domain.model.TestPercorsoModel
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.percorso.CalcolaPunteggioPercorso
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.percorso.PercorsoInput
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.percorso.PercorsoRisultato
import kotlinx.coroutines.flow.*
import java.time.LocalDateTime
import kotlin.math.sqrt

sealed class PercorsoStato {
    object Attesa : PercorsoStato()
    object InCorso : PercorsoStato()
    object Completato : PercorsoStato()
}

class PercorsoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TestPercorsoRepository(
        (application as CanIDriveApp).database.testPercorsoDao()
    )
    private val useCase = CalcolaPunteggioPercorso()

    companion object {
        val PUNTI_PERCORSO = listOf(
            Pair(0.05f, 0.5f), Pair(0.2f, 0.25f), Pair(0.35f, 0.65f),
            Pair(0.5f, 0.3f), Pair(0.65f, 0.7f), Pair(0.8f, 0.35f), Pair(0.95f, 0.5f)
        )
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.AndroidViewModelFactory() {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = extras[APPLICATION_KEY]!!
                return PercorsoViewModel(application) as T
            }
        }
    }

    private val _stato = MutableStateFlow<PercorsoStato>(PercorsoStato.Attesa)
    val stato: StateFlow<PercorsoStato> = _stato.asStateFlow()

    private val _puntiSeguiti = MutableStateFlow<List<Pair<Float, Float>>>(emptyList())
    val puntiSeguiti: StateFlow<List<Pair<Float, Float>>> = _puntiSeguiti.asStateFlow()

    private val _risultato = MutableStateFlow<PercorsoRisultato?>(null)
    val risultato: StateFlow<PercorsoRisultato?> = _risultato.asStateFlow()

    private var tempoInizio = 0L

    /** Azzera i punti seguiti, registra il tempo di inizio e passa allo stato InCorso. */
    fun iniziaTest() {
        _puntiSeguiti.value = emptyList()
        _stato.value = PercorsoStato.InCorso
        tempoInizio = System.currentTimeMillis()
    }

    /** Aggiunge il punto ([x],[y]) alla traiettoria; se vicino al traguardo calcola il risultato finale. */
    fun onPunto(x: Float, y: Float) {
        if (_stato.value != PercorsoStato.InCorso) return
        _puntiSeguiti.value = _puntiSeguiti.value + Pair(x, y)

        val fine = PUNTI_PERCORSO.last()
        val dx = x - fine.first; val dy = y - fine.second
        if (sqrt((dx * dx + dy * dy).toDouble()) < 0.08 && _puntiSeguiti.value.size > 20) {
            val tempoMs = System.currentTimeMillis() - tempoInizio
            _risultato.value = useCase.calcola(
                PercorsoInput(
                    _puntiSeguiti.value,
                    PUNTI_PERCORSO,
                    tempoMs
                )
            )
            _stato.value = PercorsoStato.Completato
        }
    }

    /** Persiste il risultato del test nella sessione identificata da [sessioneId]. */
    suspend fun salva(sessioneId: Int) {
        val r = _risultato.value ?: return
        repository.inserisci(TestPercorsoModel(
            sessioneId = sessioneId,
            punteggio = r.punteggio,
            deviazioneMedia = r.deviazioneMedia,
            tempoCompletamentoMs = r.tempoCompletamentoMs,
            completatoAlle = LocalDateTime.now()
        ))
    }
}

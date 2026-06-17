package com.raponisoftware.canidrive.ui.tests.bersagli

import android.app.Application
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.raponisoftware.canidrive.CanIDriveApp
import com.raponisoftware.canidrive.data.repository.TestBersagliRepository
import com.raponisoftware.canidrive.domain.model.TestBersagliModel
import com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli.BersagliInput
import com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli.BersagliRisultato
import com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli.CalcolaPunteggioBersagli
import com.raponisoftware.canidrive.domain.usecase.calcolopunti.bersagli.ColpoBersaglio
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class Bersaglio(
    val id: Int,
    val xBase: Float,
    val yBase: Float,
    val raggio: Float = 70f,
    val inMovimento: Boolean,
    val x: Float = xBase,
    val y: Float = yBase,
    val stato: StatoBersaglio = StatoBersaglio.ATTIVO,
    val tempoApparsoMs: Long = System.currentTimeMillis()
)

enum class StatoBersaglio { ATTIVO, COLPITO, MANCATO }

sealed class BersagliStato {
    object Attesa : BersagliStato()
    object InCorso : BersagliStato()
    object Completato : BersagliStato()
}

class BersagliViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TestBersagliRepository(
        (application as CanIDriveApp).database.testBersagliDao()
    )
    private val useCase = CalcolaPunteggioBersagli()

    companion object {
        const val NUMERO_BERSAGLI = 10
        const val TIMEOUT_MS = 2500L
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.AndroidViewModelFactory() {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = extras[APPLICATION_KEY]!!
                return BersagliViewModel(application) as T
            }
        }
    }

    private val _stato = MutableStateFlow<BersagliStato>(BersagliStato.Attesa)
    val stato: StateFlow<BersagliStato> = _stato.asStateFlow()

    private val _bersaglioAttivo = MutableStateFlow<Bersaglio?>(null)
    val bersaglioAttivo: StateFlow<Bersaglio?> = _bersaglioAttivo.asStateFlow()

    private val _risultato = MutableStateFlow<BersagliRisultato?>(null)
    val risultato: StateFlow<BersagliRisultato?> = _risultato.asStateFlow()

    private val _completati = MutableStateFlow(0)
    val completati: StateFlow<Int> = _completati.asStateFlow()

    private val colpiRaccolti = mutableListOf<ColpoBersaglio>()
    private var movimentoJob: Job? = null
    private var timeoutJob: Job? = null
    private var animAngle = 0f

    private val bersagliPredefiniti = List(NUMERO_BERSAGLI) { i ->
        Bersaglio(
            id = i,
            xBase = Random.nextFloat() * 0.7f + 0.15f,
            yBase = Random.nextFloat() * 0.6f + 0.2f,
            inMovimento = i >= 5
        )
    }

    /** Azzera i colpi raccolti e mostra il primo bersaglio. */
    fun iniziaTest() {
        colpiRaccolti.clear()
        _completati.value = 0
        _stato.value = BersagliStato.InCorso
        mostraProssimo()
    }

    /** Visualizza il bersaglio successivo nella sequenza; se tutti completati chiude il test. */
    private fun mostraProssimo() {
        val indice = _completati.value
        if (indice >= NUMERO_BERSAGLI) { completaTest(); return }

        val b = bersagliPredefiniti[indice].copy(tempoApparsoMs = System.currentTimeMillis())
        _bersaglioAttivo.value = b
        if (b.inMovimento) avviaMovimento(b.id)

        timeoutJob?.cancel()
        timeoutJob = viewModelScope.launch {
            delay(TIMEOUT_MS)
            if (_bersaglioAttivo.value?.id == b.id &&
                _bersaglioAttivo.value?.stato == StatoBersaglio.ATTIVO) {
                colpiRaccolti.add(ColpoBersaglio(TIMEOUT_MS, 9999f, false))
                _completati.value++
                mostraProssimo()
            }
        }
    }

    /** Anima il bersaglio con [id] lungo una traiettoria sinusoidale a 60 fps. */
    private fun avviaMovimento(id: Int) {
        movimentoJob?.cancel()
        animAngle = 0f
        movimentoJob = viewModelScope.launch {
            while (true) {
                val b = _bersaglioAttivo.value ?: break
                if (b.id != id) break
                animAngle += 0.04f
                _bersaglioAttivo.value = b.copy(
                    x = (b.xBase + 0.2f * cos(animAngle)).coerceIn(0.1f, 0.9f),
                    y = (b.yBase + 0.1f * sin(animAngle * 2)).coerceIn(0.1f, 0.9f)
                )
                delay(16)
            }
        }
    }

    /** Registra il colpo all'[offset] sullo schermo e determina se il bersaglio è stato colpito. */
    fun onTocco(offset: Offset, canvasW: Float, canvasH: Float) {
        val b = _bersaglioAttivo.value ?: return
        if (b.stato != StatoBersaglio.ATTIVO) return

        val bx = b.x * canvasW
        val by = b.y * canvasH
        val distanza = sqrt((offset.x - bx) * (offset.x - bx) + (offset.y - by) * (offset.y - by))
        val tempoReazione = System.currentTimeMillis() - b.tempoApparsoMs
        val colpito = distanza <= b.raggio

        timeoutJob?.cancel()
        movimentoJob?.cancel()

        colpiRaccolti.add(ColpoBersaglio(tempoReazione, distanza, colpito))
        _bersaglioAttivo.value = b.copy(stato = if (colpito) StatoBersaglio.COLPITO else StatoBersaglio.MANCATO)
        _completati.value++

        viewModelScope.launch { delay(400); mostraProssimo() }
    }

    /** Calcola il risultato finale dai colpi raccolti e aggiorna lo stato a Completato. */
    private fun completaTest() {
        _bersaglioAttivo.value = null
        _risultato.value = useCase.calcola(BersagliInput(colpiRaccolti.toList()))
        _stato.value = BersagliStato.Completato
    }

    /** Persiste il risultato del test nella sessione identificata da [sessioneId]. */
    suspend fun salva(sessioneId: Int) {
        val r = _risultato.value ?: return
        repository.inserisci(TestBersagliModel(
            sessioneId = sessioneId,
            punteggio = r.punteggio,
            colpiTotali = r.colpiTotali,
            colpiMancati = r.colpiMancati,
            distanzaMediaPx = r.distanzaMediaPx,
            tempoMedioMs = r.tempoMedioMs,
            completatoAlle = LocalDateTime.now()
        ))
    }

    /** Cancella i job di animazione e timeout alla distruzione del ViewModel. */
    override fun onCleared() {
        super.onCleared()
        movimentoJob?.cancel()
        timeoutJob?.cancel()
    }
}

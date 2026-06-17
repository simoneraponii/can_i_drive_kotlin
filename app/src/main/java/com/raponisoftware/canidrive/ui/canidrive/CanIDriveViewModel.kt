package com.raponisoftware.canidrive.ui.canidrive

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.raponisoftware.canidrive.CanIDriveApp
import com.raponisoftware.canidrive.data.repository.*
import com.raponisoftware.canidrive.domain.model.*
import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.bac.BacInput
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.bac.BacRisultato
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.bac.CalcolaBacUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime

enum class CanIDriveStep { BEVANDE, CONFERMA_BAC, TESTS, RISULTATO }

class CanIDriveViewModel(application: Application) : AndroidViewModel(application) {

    private val db = (application as CanIDriveApp).database
    private val sessioneRepo = SessioneRepository(db.sessioneDao(), db.sessioneBevandaDao())
    private val bevandaRepo = BevandaRepository(db.bevandaDao())
    private val utenteRepo = UtenteRepository(db.utenteDao())
    private val stabilitaRepo = TestStabilitaRepository(db.testStabilitaDao())
    private val reazioneRepo = TestReazioneRepository(db.testReazioneDao())
    private val bersagliRepo = TestBersagliRepository(db.testBersagliDao())
    private val percorsoRepo = TestPercorsoRepository(db.testPercorsoDao())
    private val camminataRepo = TestCamminataRepository(db.testCamminataDao())
    private val calcolaBac = CalcolaBacUseCase()

    private var utenteId = 0
    private var utente: UtenteModel? = null

    val bevande: StateFlow<List<BevandaModel>> = bevandaRepo.getAllBevande()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _step = MutableStateFlow(CanIDriveStep.BEVANDE)
    val step: StateFlow<CanIDriveStep> = _step.asStateFlow()

    private val _sessioneId = MutableStateFlow<Int?>(null)
    val sessioneId: StateFlow<Int?> = _sessioneId.asStateFlow()

    private val _bevandeScelti = MutableStateFlow<List<SessioneBevandaModel>>(emptyList())
    val bevandeScelti: StateFlow<List<SessioneBevandaModel>> = _bevandeScelti.asStateFlow()

    private val _bacRisultato = MutableStateFlow<BacRisultato?>(null)
    val bacRisultato: StateFlow<BacRisultato?> = _bacRisultato.asStateFlow()

    private val _testCompletati = MutableStateFlow<Set<TipoTest>>(emptySet())
    val testCompletati: StateFlow<Set<TipoTest>> = _testCompletati.asStateFlow()

    val tuttiTestCompletati: StateFlow<Boolean> = _testCompletati
        .map { it.size == TipoTest.entries.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _risultatoFinale = MutableStateFlow<RisultatoFinale?>(null)
    val risultatoFinale: StateFlow<RisultatoFinale?> = _risultatoFinale.asStateFlow()

    /** Crea la sessione nel database e carica i dati dell'utente; eseguito una sola volta. */
    fun inizializza(utenteId: Int) {
        if (_sessioneId.value != null) return
        this.utenteId = utenteId
        viewModelScope.launch {
            utente = utenteRepo.getUtenteById(utenteId).first()
            val id = sessioneRepo.inserisciSessione(
                SessioneModel(
                    utenteId = utenteId,
                    dataOra = LocalDateTime.now(),
                    isBaseline = false,
                    tassoAlcolemicoStimato = 0.0
                )
            )
            _sessioneId.value = id.toInt()
        }
    }

    /** Aggiunge la [bevanda] alla lista corrente e ricalcola il BAC stimato. */
    fun aggiungiBevanda(bevanda: BevandaModel, quantita: Int, mlCustom: Int? = null) {
        _bevandeScelti.value = _bevandeScelti.value +
                SessioneBevandaModel(bevanda = bevanda, quantita = quantita, mlCustom = mlCustom)
        ricalcolaBac()
    }

    /** Rimuove la bevanda all'[index] dalla lista corrente e ricalcola il BAC stimato. */
    fun rimuoviBevanda(index: Int) {
        _bevandeScelti.value = _bevandeScelti.value.toMutableList().also { it.removeAt(index) }
        ricalcolaBac()
    }

    /** Ricalcola il tasso alcolemico stimato in base alle bevande selezionate e al profilo utente. */
    private fun ricalcolaBac() {
        val u = utente ?: return
        val grammi = _bevandeScelti.value.sumOf { it.grammiAlcool }
        _bacRisultato.value = calcolaBac.calcola(
            BacInput(grammiAlcoolTotali = grammi, pesoKg = u.pesoKg, sesso = u.sesso)
        )
    }

    /** Persiste le bevande scelte nel database e avanza allo step di conferma BAC. */
    fun confermaBevande() {
        viewModelScope.launch {
            val sid = _sessioneId.value ?: return@launch
            sessioneRepo.inserisciBevande(sid, _bevandeScelti.value)
            val bac = _bacRisultato.value?.bacPermille ?: 0.0
            sessioneRepo.aggiornaBac(sid, bac)
            _step.value = CanIDriveStep.CONFERMA_BAC
        }
    }

    /** Avanza dallo step di conferma BAC alla lista dei test da eseguire. */
    fun confermaEProcedi() {
        _step.value = CanIDriveStep.TESTS
    }

    /** Aggiunge [tipo] all'insieme dei test già completati nella sessione corrente. */
    fun segnaTestCompletato(tipo: TipoTest) {
        _testCompletati.value = _testCompletati.value + tipo
    }

    /** Recupera i risultati di tutti i test, li confronta con la baseline e calcola il risultato finale. */
    suspend fun calcolaRisultatoFinale() {
        val sid = _sessioneId.value ?: return

        fun safeAverage(list: List<Double>) = list.average().takeIf { !it.isNaN() } ?: 50.0

        val bStabilita = safeAverage(stabilitaRepo.getBaseline(utenteId).first().map { it.punteggio })
        val bReazione = safeAverage(reazioneRepo.getBaseline(utenteId).first().map { it.punteggio })
        val bBersagli = safeAverage(bersagliRepo.getBaseline(utenteId).first().map { it.punteggio })
        val bPercorso = safeAverage(percorsoRepo.getBaseline(utenteId).first().map { it.punteggio })
        val bCamminata = safeAverage(camminataRepo.getBaseline(utenteId).first().map { it.punteggio })

        val cStabilita = stabilitaRepo.getBySessione(sid).first()?.punteggio ?: 0.0
        val cReazione = reazioneRepo.getBySessione(sid).first()?.punteggio ?: 0.0
        val cBersagli = bersagliRepo.getBySessione(sid).first()?.punteggio ?: 0.0
        val cPercorso = percorsoRepo.getBySessione(sid).first()?.punteggio ?: 0.0
        val cCamminata = camminataRepo.getBySessione(sid).first()?.punteggio ?: 0.0

        val punteggioFinale = listOf(cStabilita, cReazione, cBersagli, cPercorso, cCamminata).average()
        val bac = _bacRisultato.value?.bacPermille ?: 0.0
        val canIDrive = bac <= 0.5 && punteggioFinale >= 60.0

        sessioneRepo.aggiornaRisultatoFinale(sid, punteggioFinale, canIDrive)

        _risultatoFinale.value = RisultatoFinale(
            punteggioFinale = punteggioFinale,
            bacPermille = bac,
            canIDrive = canIDrive,
            dettagli = mapOf(
                TipoTest.STABILITA to Pair(bStabilita, cStabilita),
                TipoTest.REAZIONE to Pair(bReazione, cReazione),
                TipoTest.BERSAGLI to Pair(bBersagli, cBersagli),
                TipoTest.PERCORSO to Pair(bPercorso, cPercorso),
                TipoTest.CAMMINATA to Pair(bCamminata, cCamminata)
            )
        )
        _step.value = CanIDriveStep.RISULTATO
    }

    /** Ripristina lo stato iniziale del ViewModel per una nuova sessione. */
    fun reset() {
        _step.value = CanIDriveStep.BEVANDE
        _sessioneId.value = null
        _bevandeScelti.value = emptyList()
        _bacRisultato.value = null
        _testCompletati.value = emptySet()
        _risultatoFinale.value = null
        utente = null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.AndroidViewModelFactory() {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = extras[APPLICATION_KEY]!!
                return CanIDriveViewModel(application) as T
            }
        }
    }
}

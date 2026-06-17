package com.raponisoftware.canidrive.ui.baseline

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.raponisoftware.canidrive.CanIDriveApp
import com.raponisoftware.canidrive.data.repository.SessioneRepository
import com.raponisoftware.canidrive.data.repository.UtenteRepository
import com.raponisoftware.canidrive.domain.model.SessioneModel
import com.raponisoftware.canidrive.domain.model.enums.TipoTest
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class BaselineViewModel(application: Application) : AndroidViewModel(application) {

    private val db = (application as CanIDriveApp).database

    private val sessioneRepository = SessioneRepository(
        db.sessioneDao(),
        db.sessioneBevandaDao()
    )
    private val utenteRepository = UtenteRepository(db.utenteDao())

    // sessioneId creata nel DB per questa baseline
    private val _sessioneId = MutableStateFlow<Int?>(null)
    val sessioneId: StateFlow<Int?> = _sessioneId.asStateFlow()

    private val _testCompletati = MutableStateFlow<Set<TipoTest>>(emptySet())
    val testCompletati: StateFlow<Set<TipoTest>> = _testCompletati.asStateFlow()

    val tuttiCompletati: StateFlow<Boolean> = _testCompletati
        .map { it.size == TipoTest.entries.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    /** Crea la sessione baseline nel database solo se non ne esiste già una per questa istanza. */
    fun inizializza(utenteId: Int) {
        // crea la sessione baseline solo se non esiste già
        if (_sessioneId.value != null) return
        viewModelScope.launch {
            val id = sessioneRepository.inserisciSessione(
                SessioneModel(
                    utenteId = utenteId,
                    dataOra = LocalDateTime.now(),
                    isBaseline = true,
                    tassoAlcolemicoStimato = 0.0
                )
            )
            _sessioneId.value = id.toInt()
        }
    }

    /** Aggiunge [tipo] all'insieme dei test completati nella baseline corrente. */
    fun segnaCompletato(tipo: TipoTest) {
        _testCompletati.value = _testCompletati.value + tipo
    }

    /** Segna la baseline come completata nel database e invoca [onCompletata] al termine. */
    fun completaBaseline(utenteId: Int, onCompletata: () -> Unit) {
        viewModelScope.launch {
            utenteRepository.setBaselineCompletata(utenteId)
            onCompletata()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.AndroidViewModelFactory() {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = extras[APPLICATION_KEY]!!
                return BaselineViewModel(application) as T
            }
        }
    }
}

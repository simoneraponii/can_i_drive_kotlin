package com.raponisoftware.canidrive.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.raponisoftware.canidrive.CanIDriveApp
import com.raponisoftware.canidrive.data.repository.UtenteRepository
import com.raponisoftware.canidrive.domain.model.UtenteModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class UtenteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UtenteRepository(
        (application as CanIDriveApp).database.utenteDao()
    )

    // lista di tutti i profili
    val profili: StateFlow<List<UtenteModel>> = repository
        .getAllUtenti()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllUtenti().first()
            _isLoading.value = false
        }
    }

    // profilo selezionato attualmente
    private val _profiloAttivo = MutableStateFlow<UtenteModel?>(null)
    val profiloAttivo: StateFlow<UtenteModel?> = _profiloAttivo.asStateFlow()

    /** Imposta [utente] come profilo attivo della sessione corrente. */
    fun selezionaProfilo(utente: UtenteModel) {
        _profiloAttivo.value = utente
    }

    /** Persiste il nuovo profilo nel database e lo seleziona automaticamente come attivo. */
    fun registra(model: UtenteModel) {
        viewModelScope.launch {
            val id = repository.inserisciUtente(model)
            // seleziona automaticamente il profilo appena creato
            _profiloAttivo.value = model.copy(id = id.toInt())
        }
    }

    /** Aggiorna il peso corporeo dell'utente con [id] nel database. */
    fun aggiornaPeso(id: Int, peso: Double) {
        viewModelScope.launch { repository.aggiornaPeso(id, peso) }
    }

    /** Marca la baseline come completata per l'utente con [id]. */
    fun setBaselineCompletata(id: Int) {
        viewModelScope.launch { repository.setBaselineCompletata(id) }
    }

    /** Elimina il profilo dal database e deseleziona l'attivo se coincide. */
    fun eliminaProfilo(model: UtenteModel) {
        viewModelScope.launch {
            repository.eliminaUtente(model)
            if (_profiloAttivo.value?.id == model.id) {
                _profiloAttivo.value = null
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.AndroidViewModelFactory() {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = extras[APPLICATION_KEY]!!
                return UtenteViewModel(application) as T
            }
        }
    }
}

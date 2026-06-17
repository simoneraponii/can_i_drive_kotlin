package com.raponisoftware.canidrive.ui.profilepicker

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raponisoftware.canidrive.CanIDriveApp
import com.raponisoftware.canidrive.data.repository.UtenteRepository
import com.raponisoftware.canidrive.data.repository.sha256
import com.raponisoftware.canidrive.domain.model.UtenteModel
import com.raponisoftware.canidrive.domain.model.enums.Sesso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class AzionePost { SELEZIONA, MODIFICA, ELIMINA }

class ProfilePickerViewModel(application: Application) : AndroidViewModel(application){

    private val repository = UtenteRepository(
        (application as CanIDriveApp).database.utenteDao()
    )


    val profili: StateFlow<List<UtenteModel>> = repository
        .getAllUtenti()
        .onEach { _isLoading.value = false }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _showForm = MutableStateFlow(false)
    val showForm: StateFlow<Boolean> = _showForm.asStateFlow()

    private val _utenteInModifica = MutableStateFlow<UtenteModel?>(null)
    val utenteInModifica: StateFlow<UtenteModel?> = _utenteInModifica.asStateFlow()

    private val _showAuth = MutableStateFlow(false)
    val showAuth: StateFlow<Boolean> = _showAuth.asStateFlow()

    private val _utenteInAuth = MutableStateFlow<UtenteModel?>(null)
    val utenteInAuth: StateFlow<UtenteModel?> = _utenteInAuth.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    /** Apre il form in modalità creazione, senza pre-popolare alcun utente. */
    fun apriFormNuovo() {
        _utenteInModifica.value = null
        _showForm.value = true
    }

    /** Apre il form pre-popolato con i dati dell'[utente] da modificare. */
    fun apriFormModifica(utente: UtenteModel) {
        _utenteInModifica.value = utente
        _showForm.value = true
    }

    /** Chiude il form e azzera l'utente in modifica. */
    fun chiudiForm() {
        _showForm.value = false
        _utenteInModifica.value = null
    }

    /** Persiste il profilo nel database; esegue l'hash della password se fornita in chiaro. */
    fun salva(model: UtenteModel, plainPassword: String?) {
        viewModelScope.launch {
            val toSave = if (plainPassword != null) {
                model.copy(passwordHash = sha256(plainPassword))
            } else {
                model
            }
            if (toSave.id == 0) {
                repository.inserisciUtente(toSave)
            } else {
                repository.aggiornaUtente(toSave)
            }
            chiudiForm()
        }
    }

    /** Rimuove il profilo dal database. */
    fun elimina(model: UtenteModel) {
        viewModelScope.launch {
            repository.eliminaUtente(model)
        }
    }

    private val _pendingAzione = MutableStateFlow(AzionePost.SELEZIONA)
    val pendingAzione: StateFlow<AzionePost> = _pendingAzione.asStateFlow()

    /** Avvia il flusso di autenticazione per eseguire [azione] sul profilo [utente] protetto da password. */
    fun avviaAuth(utente: UtenteModel, azione: AzionePost = AzionePost.SELEZIONA) {
        _pendingAzione.value = azione
        _utenteInAuth.value = utente
        _authError.value = null
        _showAuth.value = true
    }

    /** Verifica email e password; se corrette esegue l'azione pendente e restituisce l'utente o null. */
    fun verificaCredenziali(email: String, password: String): UtenteModel? {
        val utente = _utenteInAuth.value ?: return null
        return if (email.equals(utente.email, ignoreCase = true) &&
            sha256(password) == utente.passwordHash
        ) {
            _showAuth.value = false
            _utenteInAuth.value = null
            _authError.value = null
            when (_pendingAzione.value) {
                AzionePost.SELEZIONA -> utente
                AzionePost.MODIFICA  -> { apriFormModifica(utente); null }
                AzionePost.ELIMINA   -> { elimina(utente); null }
            }
        } else {
            _authError.value = "Email o password errata"
            null
        }
    }

    /** Annulla il flusso di autenticazione e ripristina lo stato iniziale. */
    fun annullaAuth() {
        _showAuth.value = false
        _utenteInAuth.value = null
        _authError.value = null
    }
}

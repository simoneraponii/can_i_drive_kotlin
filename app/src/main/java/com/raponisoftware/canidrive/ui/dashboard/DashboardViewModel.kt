package com.raponisoftware.canidrive.ui.dashboard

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
import com.raponisoftware.canidrive.domain.model.UtenteModel
import kotlinx.coroutines.flow.*

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val db = (application as CanIDriveApp).database
    private val utenteRepository = UtenteRepository(db.utenteDao())
    private val sessioneRepository = SessioneRepository(db.sessioneDao(), db.sessioneBevandaDao())

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.AndroidViewModelFactory() {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = extras[APPLICATION_KEY]!!
                return DashboardViewModel(application) as T
            }
        }
    }

    /** Restituisce i dati dell'utente con [utenteId] come StateFlow reattivo. */
    fun getUtente(utenteId: Int): StateFlow<UtenteModel?> =
        utenteRepository.getUtenteById(utenteId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Restituisce le sessioni non-baseline dell'utente con [utenteId] come StateFlow reattivo. */
    fun getSessioniReali(utenteId: Int): StateFlow<List<SessioneModel>> =
        sessioneRepository.getSessioniReali(utenteId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

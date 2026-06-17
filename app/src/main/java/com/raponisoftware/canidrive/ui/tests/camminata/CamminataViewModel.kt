package com.raponisoftware.canidrive.ui.tests.camminata

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.raponisoftware.canidrive.CanIDriveApp
import com.raponisoftware.canidrive.data.repository.TestCamminataRepository
import com.raponisoftware.canidrive.domain.model.TestCamminataModel
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.camminata.CalcolaPunteggioCamminata
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.camminata.CamminataInput
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.camminata.CamminataRisultato
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime

sealed class CamminataStato {
    object Attesa : CamminataStato()
    object InCorso : CamminataStato()
    object Completato : CamminataStato()
}

class CamminataViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TestCamminataRepository(
        (application as CanIDriveApp).database.testCamminataDao()
    )
    private val useCase = CalcolaPunteggioCamminata()
    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    companion object {
        const val DURATA_SECONDI = 10
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.AndroidViewModelFactory() {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = extras[APPLICATION_KEY]!!
                return CamminataViewModel(application) as T
            }
        }
    }

    private val _stato = MutableStateFlow<CamminataStato>(CamminataStato.Attesa)
    val stato: StateFlow<CamminataStato> = _stato.asStateFlow()

    private val _secondiRimasti = MutableStateFlow(DURATA_SECONDI)
    val secondiRimasti: StateFlow<Int> = _secondiRimasti.asStateFlow()

    private val _accX = MutableStateFlow(0f)
    val accX: StateFlow<Float> = _accX.asStateFlow()

    private val _risultato = MutableStateFlow<CamminataRisultato?>(null)
    val risultato: StateFlow<CamminataRisultato?> = _risultato.asStateFlow()

    private val campioni = mutableListOf<Triple<Float, Float, Float>>()
    private val campioniCalibrazione = mutableListOf<Triple<Float, Float, Float>>()
    private var baselineAcc = Triple(0f, 0f, 0f)
    private var calibrato = false
    private var sensorListener: SensorEventListener? = null
    private var countdownJob: Job? = null

    /** Azzera i campioni, avvia la registrazione dell'accelerometro e il countdown di 10 secondi. */
    fun iniziaTest() {
        campioni.clear()
        campioniCalibrazione.clear()
        calibrato = false
        baselineAcc = Triple(0f, 0f, 0f)
        _secondiRimasti.value = DURATA_SECONDI
        _stato.value = CamminataStato.InCorso
        registraSensori()
        avviaCountdown()
    }

    /** Registra l'accelerometro; calibra il baseline sui primi 25 campioni prima di raccogliere dati utili. */
    private fun registraSensori() {
        val accSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        sensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
                if (!calibrato) {
                    campioniCalibrazione.add(Triple(event.values[0], event.values[1], event.values[2]))
                    if (campioniCalibrazione.size >= 25) {
                        baselineAcc = Triple(
                            campioniCalibrazione.map { it.first }.average().toFloat(),
                            campioniCalibrazione.map { it.second }.average().toFloat(),
                            campioniCalibrazione.map { it.third }.average().toFloat()
                        )
                        calibrato = true
                    }
                } else {
                    val dX = event.values[0] - baselineAcc.first
                    val dY = event.values[1] - baselineAcc.second
                    val dZ = event.values[2] - baselineAcc.third
                    _accX.value = dX
                    campioni.add(Triple(dX, dY, dZ))
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(sensorListener, accSensor, SensorManager.SENSOR_DELAY_GAME)
    }

    /** Decrementa il contatore ogni secondo; al termine deregistra i sensori e calcola il risultato. */
    private fun avviaCountdown() {
        countdownJob = viewModelScope.launch {
            repeat(DURATA_SECONDI) { delay(1000); _secondiRimasti.value-- }
            deregistraSensori()
            _risultato.value = useCase.calcola(
                CamminataInput(
                    campioni.toList(),
                    DURATA_SECONDI * 1000L
                )
            )
            _stato.value = CamminataStato.Completato
        }
    }

    /** Rimuove il listener dal sensore per evitare memory leak. */
    private fun deregistraSensori() {
        sensorListener?.let { sensorManager.unregisterListener(it) }
        sensorListener = null
    }

    /** Persiste il risultato del test nella sessione identificata da [sessioneId]. */
    suspend fun salva(sessioneId: Int) {
        val r = _risultato.value ?: return
        repository.inserisci(TestCamminataModel(
            sessioneId = sessioneId,
            punteggio = r.punteggio,
            deviazioneTraiettoria = r.deviazioneTraiettoria,
            passiContati = r.passiContati,
            completatoAlle = LocalDateTime.now()
        ))
    }

    /** Deregistra i sensori e cancella il job del countdown alla distruzione del ViewModel. */
    override fun onCleared() {
        super.onCleared()
        deregistraSensori()
        countdownJob?.cancel()
    }
}

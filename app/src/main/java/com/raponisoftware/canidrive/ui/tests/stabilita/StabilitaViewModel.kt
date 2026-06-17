package com.raponisoftware.canidrive.ui.tests.stabilita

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
import com.raponisoftware.canidrive.data.db.entity.TestStabilita
import com.raponisoftware.canidrive.data.repository.TestStabilitaRepository
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.stabilita.CalcolaPunteggioStabilita
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.stabilita.StabilitaInput
import com.raponisoftware.canidrive.domain.usecases.calcolopunti.stabilita.StabilitaRisultato
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class StabilitaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TestStabilitaRepository(
        (application as CanIDriveApp).database.testStabilitaDao()
    )

    private val useCase = CalcolaPunteggioStabilita()

    private val sensorManager = application.getSystemService(
        Context.SENSOR_SERVICE
    ) as SensorManager

    // ===== STATE =====

    private val _statoTest = MutableStateFlow(StabilitaStato.ATTESA)
    val statoTest: StateFlow<StabilitaStato> = _statoTest.asStateFlow()

    private val _secondiRimasti = MutableStateFlow(10)
    val secondiRimasti: StateFlow<Int> = _secondiRimasti.asStateFlow()

    private val _risultato = MutableStateFlow<StabilitaRisultato?>(null)
    val risultato: StateFlow<StabilitaRisultato?> = _risultato.asStateFlow()

    // valori in tempo reale per la bolla
    private val _accX = MutableStateFlow(0f)
    val accX: StateFlow<Float> = _accX.asStateFlow()

    private val _accY = MutableStateFlow(0f)
    val accY: StateFlow<Float> = _accY.asStateFlow()

    // campioni raccolti
    private val campioniAccelerometro = mutableListOf<Triple<Float, Float, Float>>()
    private val campioniGiroscopio = mutableListOf<Triple<Float, Float, Float>>()

    private var sensorListener: SensorEventListener? = null
    private var countdownJob: Job? = null

    private var baselineAcc = Triple(0f, 0f, 0f)
    private var calibrato = false
    private val campioniCalibrazione = mutableListOf<Triple<Float, Float, Float>>()

    // ===== AZIONI =====

    /** Azzera i campioni, avvia la registrazione dei sensori e il countdown di 10 secondi. */
    fun iniziaTest() {
        campioniAccelerometro.clear()
        campioniGiroscopio.clear()
        _secondiRimasti.value = 10
        _statoTest.value = StabilitaStato.IN_CORSO

        registraSensori()
        avviaCountdown()
    }

    /** Registra accelerometro e giroscopio; calibra il baseline sui primi 25 campioni prima di raccogliere dati utili. */
    private fun registraSensori() {
        val accSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val gyroSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)


        sensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        if (!calibrato) {
                            campioniCalibrazione.add(
                                Triple(event.values[0], event.values[1], event.values[2])
                            )
                            if (campioniCalibrazione.size >= 25) {
                                baselineAcc = Triple(
                                    campioniCalibrazione.map { it.first }.average().toFloat(),
                                    campioniCalibrazione.map { it.second }.average().toFloat(),
                                    campioniCalibrazione.map { it.third }.average().toFloat()
                                )
                                calibrato = true
                            }
                        } else {
                            val deltaX = event.values[0] - baselineAcc.first
                            val deltaY = event.values[1] - baselineAcc.second
                            val deltaZ = event.values[2] - baselineAcc.third

                            _accX.value = deltaX
                            _accY.value = deltaY
                            campioniAccelerometro.add(Triple(deltaX, deltaY, deltaZ))
                        }
                    }
                    Sensor.TYPE_GYROSCOPE -> {
                        campioniGiroscopio.add(Triple(event.values[0], event.values[1], event.values[2]))
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(sensorListener, accSensor, SensorManager.SENSOR_DELAY_GAME)
        sensorManager.registerListener(sensorListener, gyroSensor, SensorManager.SENSOR_DELAY_GAME)
    }

    /** Avvia un countdown di 10 secondi al termine del quale chiama [completaTest]. */
    private fun avviaCountdown() {
        countdownJob = viewModelScope.launch {
            repeat(10) {
                delay(1000)
                _secondiRimasti.value--
            }
            completaTest()
        }
    }

    /** Deregistra i sensori, calcola il risultato e aggiorna lo stato a COMPLETATO. */
    private fun completaTest() {
        deregistraSensori()

        val risultato = useCase.calcola(
            StabilitaInput(
                campioniAccelerometro = campioniAccelerometro.toList(),
                campioniGiroscopio = campioniGiroscopio.toList()
            )
        )
        _risultato.value = risultato
        _statoTest.value = StabilitaStato.COMPLETATO
    }

    /** Persiste il risultato del test nella sessione identificata da [sessioneId]. */
    suspend fun salvaESegnala(sessioneId: Int) {
        val r = _risultato.value ?: return
        repository.inserisci(
            com.raponisoftware.canidrive.domain.model.TestStabilitaModel(
                sessioneId = sessioneId,
                punteggio = r.punteggio,
                deviazioneAccelerometro = r.deviazioneAccelerometro,
                deviazioneGiroscopio = r.deviazioneGiroscopio,
                completatoAlle = LocalDateTime.now()
            )
        )
    }

    /** Rimuove il listener dai sensori per evitare memory leak. */
    private fun deregistraSensori() {
        sensorListener?.let { sensorManager.unregisterListener(it) }
        sensorListener = null
    }

    /** Deregistra i sensori e cancella il job del countdown alla distruzione del ViewModel. */
    override fun onCleared() {
        super.onCleared()
        deregistraSensori()
        countdownJob?.cancel()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.AndroidViewModelFactory() {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = extras[APPLICATION_KEY]!!
                return StabilitaViewModel(application) as T
            }
        }
    }
}

enum class StabilitaStato { ATTESA, IN_CORSO, COMPLETATO }

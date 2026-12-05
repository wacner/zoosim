package com.wacner.zoosim.presentation.metrics

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wacner.zoosim.domain.model.Experiment
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.domain.model.SimulationMetrics
import com.wacner.zoosim.domain.repository.AnimalRepository
import com.wacner.zoosim.domain.repository.ClinicalRecordRepository
import com.wacner.zoosim.domain.repository.ExperimentRepository
import com.wacner.zoosim.domain.usecase.ExportDatasetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MetricsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val experimentRepository: ExperimentRepository,
    private val animalRepository: AnimalRepository,
    private val clinicalRecordRepository: ClinicalRecordRepository,
    private val exportDatasetUseCase: ExportDatasetUseCase
) : ViewModel() {

    private val _metrics = MutableStateFlow<SimulationMetrics?>(null)
    val metrics: StateFlow<SimulationMetrics?> = _metrics.asStateFlow()

    private val _exportMessage = MutableStateFlow<String?>(null)
    val exportMessage: StateFlow<String?> = _exportMessage.asStateFlow()

    val experiment: StateFlow<Experiment?> = experimentRepository
        .observeActiveExperiment()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            experimentRepository.observeActiveExperiment().collect { experiment ->
                if (experiment != null) {
                    val animals = animalRepository.getByExperiment(experiment.id)
                    val alive = animals.filter { it.healthState.isAlive }
                    val feedings = clinicalRecordRepository.countFeedings(experiment.id)
                    val avgInitial = alive.map { it.initialWeight }.average().takeUnless { it.isNaN() } ?: 0.0
                    val avgCurrent = alive.map { it.currentWeight }.average().takeUnless { it.isNaN() } ?: 0.0
                    val adg = if (experiment.simulationDay > 1) {
                        (avgCurrent - avgInitial) / (experiment.simulationDay - 1)
                    } else {
                        0.0
                    }
                    _metrics.update {
                        SimulationMetrics(
                            experimentId = experiment.id,
                            day = experiment.simulationDay,
                            score = experiment.score,
                            totalAnimals = animals.size,
                            healthy = animals.count { it.healthState == HealthState.SANO },
                            sick = animals.count { it.healthState == HealthState.SICK },
                            critical = animals.count { it.healthState == HealthState.CRITICAL },
                            dead = animals.count { it.healthState == HealthState.DEAD },
                            averageWeight = avgCurrent,
                            averageDailyGain = adg,
                            totalFeedCost = feedings * 0.5,
                            mortalityRate = if (animals.isEmpty()) 0.0 else
                                animals.count { it.healthState == HealthState.DEAD }.toDouble() / animals.size * 100.0
                        )
                    }
                }
            }
        }
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch {
            try {
                val content = exportDatasetUseCase.executeCsv()
                writeToUri(uri, content)
                _exportMessage.value = "Dataset CSV exportado correctamente"
            } catch (e: Exception) {
                _exportMessage.value = "Error al exportar CSV: ${e.message}"
            }
        }
    }

    fun exportJson(uri: Uri) {
        viewModelScope.launch {
            try {
                val content = exportDatasetUseCase.executeJson()
                writeToUri(uri, content)
                _exportMessage.value = "Dataset JSON exportado correctamente"
            } catch (e: Exception) {
                _exportMessage.value = "Error al exportar JSON: ${e.message}"
            }
        }
    }

    fun finishExperiment() {
        viewModelScope.launch {
            val current = experiment.value ?: return@launch
            experimentRepository.update(current.copy(isFinished = true))
            _exportMessage.value = "Experimento finalizado. Registros bloqueados para exportación."
        }
    }

    private suspend fun writeToUri(uri: Uri, content: String) = withContext(Dispatchers.IO) {
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(content.toByteArray(Charsets.UTF_8))
            output.flush()
        } ?: throw IllegalStateException("No se pudo abrir el destino seleccionado")
    }
}

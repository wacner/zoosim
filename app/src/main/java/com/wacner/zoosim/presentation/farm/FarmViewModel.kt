package com.wacner.zoosim.presentation.farm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.Area
import com.wacner.zoosim.domain.model.Experiment
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.domain.repository.AnimalRepository
import com.wacner.zoosim.domain.repository.AreaRepository
import com.wacner.zoosim.domain.repository.ExperimentRepository
import com.wacner.zoosim.worker.SimulationScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AreaCell(
    val area: Area,
    val animalCount: Int,
    val averageHunger: Int,
    val averageThirst: Int,
    val sickCount: Int
)

data class FarmUiState(
    val experiment: Experiment? = null,
    val cells: List<AreaCell> = emptyList(),
    val alerts: List<String> = emptyList(),
    val totalSick: Int = 0,
    val totalCritical: Int = 0,
    val totalDead: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FarmViewModel @Inject constructor(
    experimentRepository: ExperimentRepository,
    areaRepository: AreaRepository,
    animalRepository: AnimalRepository,
    private val simulationScheduler: SimulationScheduler
) : ViewModel() {

    val state: StateFlow<FarmUiState> = experimentRepository
        .observeActiveExperiment()
        .flatMapLatest { experiment ->
            if (experiment == null) {
                flowOf(FarmUiState())
            } else {
                combine(
                    areaRepository.observeByExperiment(experiment.id),
                    animalRepository.observeByExperiment(experiment.id)
                ) { areas, animals ->
                    buildState(experiment, areas, animals)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FarmUiState())

    fun advanceDay() {
        simulationScheduler.runTickNow()
    }

    private fun buildState(
        experiment: Experiment,
        areas: List<Area>,
        animals: List<Animal>
    ): FarmUiState {
        val cells = areas.map { area ->
            val inArea = animals.filter { it.currentAreaId == area.id }
            AreaCell(
                area = area,
                animalCount = inArea.size,
                averageHunger = inArea.map { it.hungerLevel }.average()
                    .takeUnless { it.isNaN() }?.toInt() ?: 0,
                averageThirst = inArea.map { it.thirstLevel }.average()
                    .takeUnless { it.isNaN() }?.toInt() ?: 0,
                sickCount = inArea.count { it.healthState.isCompromised }
            )
        }
        val alerts = animals
            .filter { it.healthState.isCompromised }
            .take(5)
            .map { "${it.uniqueCode}: ${it.healthState.label}" }
        return FarmUiState(
            experiment = experiment,
            cells = cells,
            alerts = alerts,
            totalSick = animals.count { it.healthState == HealthState.SICK },
            totalCritical = animals.count { it.healthState == HealthState.CRITICAL },
            totalDead = animals.count { it.healthState == HealthState.DEAD }
        )
    }
}

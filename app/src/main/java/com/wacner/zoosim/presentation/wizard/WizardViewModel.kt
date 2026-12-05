package com.wacner.zoosim.presentation.wizard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wacner.zoosim.domain.model.Experiment
import com.wacner.zoosim.domain.model.Feed
import com.wacner.zoosim.domain.model.ProductionPurpose
import com.wacner.zoosim.domain.model.Sex
import com.wacner.zoosim.domain.model.Species
import com.wacner.zoosim.domain.repository.CatalogRepository
import com.wacner.zoosim.domain.repository.UserRepository
import com.wacner.zoosim.domain.usecase.StartExperimentUseCase
import com.wacner.zoosim.worker.SimulationScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WizardUiState(
    val step: Int = 1,
    val species: Species? = null,
    val breed: String? = null,
    val purpose: ProductionPurpose? = null,
    val sex: Sex = Sex.MACHO,
    val ageClass: String? = null,
    val hectares: Double = 5.0,
    val forage: String? = null,
    val feeds: List<Feed> = emptyList(),
    val isStarting: Boolean = false,
    val error: String? = null,
    val startedExperimentId: Long? = null
) {
    val canAdvanceFromStep1: Boolean
        get() = species != null && breed != null && purpose != null && ageClass != null
    val canAdvanceFromStep2: Boolean
        get() = hectares in 0.5..50.0 && forage != null
    val canFinish: Boolean get() = canAdvanceFromStep1 && canAdvanceFromStep2
}

@HiltViewModel
class WizardViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val catalogRepository: CatalogRepository,
    private val startExperimentUseCase: StartExperimentUseCase,
    private val simulationScheduler: SimulationScheduler
) : ViewModel() {

    private val _state = MutableStateFlow(WizardUiState())
    val state: StateFlow<WizardUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val feeds = catalogRepository.getFeeds()
            _state.update { it.copy(feeds = feeds, forage = feeds.firstOrNull()?.name) }
        }
    }

    fun onSpeciesChange(species: Species) = _state.update {
        it.copy(
            species = species,
            breed = null,
            purpose = null,
            ageClass = null
        )
    }

    fun onBreedChange(breed: String) = _state.update { it.copy(breed = breed) }

    fun onPurposeChange(purpose: ProductionPurpose) = _state.update { it.copy(purpose = purpose) }

    fun onSexChange(sex: Sex) = _state.update { it.copy(sex = sex) }

    fun onAgeClassChange(ageClass: String) = _state.update { it.copy(ageClass = ageClass) }

    fun onHectaresChange(value: Double) = _state.update { it.copy(hectares = value) }

    fun onForageChange(name: String) = _state.update { it.copy(forage = name) }

    fun nextStep() = _state.update {
        if (it.step < 3 && (it.step == 1 && it.canAdvanceFromStep1 || it.step == 2 && it.canAdvanceFromStep2)) {
            it.copy(step = it.step + 1, error = null)
        } else {
            it
        }
    }

    fun previousStep() = _state.update { it.copy(step = (it.step - 1).coerceAtLeast(1)) }

    fun startExperiment() {
        val current = _state.value
        if (!current.canFinish || current.isStarting) return
        viewModelScope.launch {
            _state.update { it.copy(isStarting = true, error = null) }
            try {
                val researcherId = userRepository.observeActiveUser().first()?.id ?: 1L
                val experiment = Experiment(
                    researcherId = researcherId,
                    species = current.species!!,
                    breed = current.breed!!,
                    productionPurpose = current.purpose!!,
                    sex = current.sex,
                    ageClass = current.ageClass!!,
                    farmSizeHectares = current.hectares,
                    primaryForageType = current.forage!!
                )
                val experimentId = startExperimentUseCase.execute(experiment)
                simulationScheduler.schedulePeriodicTick(experiment.tickIntervalMinutes)
                _state.update { it.copy(isStarting = false, startedExperimentId = experimentId) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isStarting = false, error = "No se pudo iniciar la simulación: ${e.message}")
                }
            }
        }
    }
}

package com.wacner.zoosim.presentation.treatment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.Area
import com.wacner.zoosim.domain.model.ClinicalRecordType
import com.wacner.zoosim.domain.model.Disease
import com.wacner.zoosim.domain.model.Drug
import com.wacner.zoosim.domain.model.Feed
import com.wacner.zoosim.domain.model.HandlingAction
import com.wacner.zoosim.domain.repository.AnimalRepository
import com.wacner.zoosim.domain.repository.AreaRepository
import com.wacner.zoosim.domain.repository.CatalogRepository
import com.wacner.zoosim.domain.repository.ExperimentRepository
import com.wacner.zoosim.domain.usecase.ApplyTreatmentUseCase
import com.wacner.zoosim.domain.usecase.TreatmentResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TreatmentUiState(
    val feeds: List<Feed> = emptyList(),
    val drugs: List<Drug> = emptyList(),
    val activeDisease: Disease? = null,
    val areas: List<Area> = emptyList(),
    val message: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class TreatmentViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    animalRepository: AnimalRepository,
    private val areaRepository: AreaRepository,
    private val experimentRepository: ExperimentRepository,
    private val catalogRepository: CatalogRepository,
    private val applyTreatmentUseCase: ApplyTreatmentUseCase
) : ViewModel() {

    private val animalId: Long = savedStateHandle.get<Long>("animalId") ?: 0L

    private val _state = MutableStateFlow(TreatmentUiState())
    val state: StateFlow<TreatmentUiState> = _state.asStateFlow()

    val animal: StateFlow<Animal?> = animalRepository.observeById(animalId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            val feeds = catalogRepository.getFeeds()
            _state.update { it.copy(feeds = feeds) }
        }
        viewModelScope.launch {
            val experiment = experimentRepository.getActive()
            val areas = experiment?.let { areaRepository.getByExperiment(it.id) } ?: emptyList()
            _state.update { it.copy(areas = areas) }
        }
        viewModelScope.launch {
            animalRepository.observeById(animalId).collect { animal ->
                if (animal == null) return@collect
                val disease = animal.activeDiseaseId?.let { catalogRepository.getDiseaseById(it) }
                val drugs = catalogRepository.getDrugs()
                    .filter { it.species.contains(animal.species) }
                _state.update { it.copy(activeDisease = disease, drugs = drugs) }
            }
        }
    }

    fun apply(
        type: ClinicalRecordType,
        itemName: String,
        handlingAction: HandlingAction? = null,
        targetAreaId: Long? = null
    ) {
        viewModelScope.launch {
            when (val result = applyTreatmentUseCase.execute(
                animalId = animalId,
                type = type,
                itemName = itemName,
                targetAreaId = targetAreaId,
                handlingAction = handlingAction
            )) {
                is TreatmentResult.Success -> _state.update {
                    it.copy(message = result.message, errorMessage = null)
                }
                is TreatmentResult.Failure -> _state.update {
                    it.copy(message = null, errorMessage = result.message)
                }
            }
        }
    }
}

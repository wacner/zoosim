package com.wacner.zoosim.presentation.animal

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.ClinicalRecord
import com.wacner.zoosim.domain.model.Disease
import com.wacner.zoosim.domain.model.WeightRecord
import com.wacner.zoosim.domain.repository.AnimalRepository
import com.wacner.zoosim.domain.repository.CatalogRepository
import com.wacner.zoosim.domain.repository.ClinicalRecordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AnimalDetailUiState(
    val animal: Animal? = null,
    val records: List<ClinicalRecord> = emptyList(),
    val weights: List<WeightRecord> = emptyList(),
    val diseaseName: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AnimalDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    animalRepository: AnimalRepository,
    clinicalRecordRepository: ClinicalRecordRepository,
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val animalId: Long = savedStateHandle.get<Long>("animalId") ?: 0L

    val state: StateFlow<AnimalDetailUiState> = animalRepository.observeById(animalId)
        .flatMapLatest { animal ->
            if (animal == null) {
                flowOf(AnimalDetailUiState())
            } else {
                combine(
                    clinicalRecordRepository.observeByAnimal(animalId),
                    clinicalRecordRepository.observeWeightsByAnimal(animalId)
                ) { records, weights ->
                    val diseaseName = animal.activeDiseaseId?.let {
                        catalogRepository.getDiseaseById(it)?.name
                    }
                    AnimalDetailUiState(animal, records, weights, diseaseName)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnimalDetailUiState())
}

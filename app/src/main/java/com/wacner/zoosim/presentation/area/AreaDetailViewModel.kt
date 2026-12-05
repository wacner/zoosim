package com.wacner.zoosim.presentation.area

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.Area
import com.wacner.zoosim.domain.repository.AnimalRepository
import com.wacner.zoosim.domain.repository.AreaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AreaDetailUiState(
    val area: Area? = null,
    val animals: List<Animal> = emptyList()
)

@HiltViewModel
class AreaDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    areaRepository: AreaRepository,
    animalRepository: AnimalRepository
) : ViewModel() {

    private val areaId: Long = savedStateHandle.get<Long>("areaId") ?: 0L

    val state: StateFlow<AreaDetailUiState> = combine(
        areaRepository.getById(areaId)?.let { kotlinx.coroutines.flow.flowOf(it) }
            ?: kotlinx.coroutines.flow.flowOf<Area?>(null),
        animalRepository.observeByArea(areaId)
    ) { area, animals -> AreaDetailUiState(area, animals) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AreaDetailUiState())
}

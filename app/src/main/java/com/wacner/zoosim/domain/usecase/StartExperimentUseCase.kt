package com.wacner.zoosim.domain.usecase

import javax.inject.Inject
import com.wacner.zoosim.domain.engine.SimulationEngine
import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.Area
import com.wacner.zoosim.domain.model.AreaType
import com.wacner.zoosim.domain.model.Experiment
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.domain.repository.AnimalRepository
import com.wacner.zoosim.domain.repository.AreaRepository
import com.wacner.zoosim.domain.repository.ClinicalRecordRepository
import com.wacner.zoosim.domain.repository.ExperimentRepository
import kotlin.math.ceil
import kotlin.random.Random

class StartExperimentUseCase @Inject constructor(
    private val experimentRepository: ExperimentRepository,
    private val areaRepository: AreaRepository,
    private val animalRepository: AnimalRepository,
    private val clinicalRecordRepository: ClinicalRecordRepository
) {

    suspend fun execute(draft: Experiment): Long {
        val experimentId = experimentRepository.insert(draft)

        val areaCount = maxOf(2, ceil(draft.farmSizeHectares / 5.0).toInt())
        val hectaresPerArea = draft.farmSizeHectares / areaCount
        val type = if (draft.species.confinementOnly) AreaType.GALPON else AreaType.POTRERO
        val capacityPerArea = maxOf(
            (100 / areaCount) * 2,
            (hectaresPerArea * draft.species.animalsPerHa).toInt().coerceAtLeast(1)
        )
        val areas = (1..areaCount).map { index ->
            Area(
                experimentId = experimentId,
                name = if (type == AreaType.GALPON) "Galpón $index" else "Potrero $index",
                type = type,
                hectares = hectaresPerArea,
                capacityAnimals = capacityPerArea,
                cleanedAtDay = 1
            )
        }
        val areaIds = areaRepository.insertAll(areas)

        val random = Random(draft.createdAt)
        val animals = (1..INITIAL_ANIMALS).map { index ->
            val initialWeight = draft.species.initialWeightKg *
                (1.0 + random.nextDouble(-0.10, 0.10))
            Animal(
                experimentId = experimentId,
                uniqueCode = "AN-%03d".format(index),
                species = draft.species,
                breed = draft.breed,
                sex = draft.sex,
                ageClass = draft.ageClass,
                currentWeight = initialWeight,
                initialWeight = initialWeight,
                healthState = HealthState.SANO,
                productionPurpose = draft.productionPurpose,
                daysInSimulation = 0,
                currentAreaId = areaIds[(index - 1) % areaIds.size]
            )
        }
        val animalIds = animalRepository.insertAll(animals)

        clinicalRecordRepository.insertWeightRecords(
            animalIds.mapIndexed { index, animalId ->
                com.wacner.zoosim.domain.model.WeightRecord(
                    animalId = animalId,
                    experimentId = experimentId,
                    day = 1,
                    weightKg = animals[index].initialWeight
                )
            }
        )

        return experimentId
    }

    companion object {
        const val INITIAL_ANIMALS = 100
    }
}

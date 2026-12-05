package com.wacner.zoosim.domain.usecase

import javax.inject.Inject
import com.wacner.zoosim.domain.engine.SimulationEngine
import com.wacner.zoosim.domain.model.ClinicalRecordType
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.domain.model.WeightRecord
import com.wacner.zoosim.domain.repository.AnimalRepository
import com.wacner.zoosim.domain.repository.AreaRepository
import com.wacner.zoosim.domain.repository.CatalogRepository
import com.wacner.zoosim.domain.repository.ClinicalRecordRepository
import com.wacner.zoosim.domain.repository.ExperimentRepository
import kotlin.random.Random

data class TickOutcome(
    val day: Int,
    val score: Double,
    val newlySickCodes: List<String>,
    val newlyDeadCodes: List<String>,
    val finished: Boolean
)

class RunSimulationTickUseCase @Inject constructor(
    private val experimentRepository: ExperimentRepository,
    private val areaRepository: AreaRepository,
    private val animalRepository: AnimalRepository,
    private val catalogRepository: CatalogRepository,
    private val clinicalRecordRepository: ClinicalRecordRepository,
    private val random: Random = Random.Default
) {

    suspend fun execute(): TickOutcome? {
        val experiment = experimentRepository.getActive() ?: return null
        if (experiment.isFinished) return null

        val areas = areaRepository.getByExperiment(experiment.id).associateBy { it.id }
        val diseases = catalogRepository.getDiseases().filter { experiment.species in it.species }
        val diseaseIds = diseases.map { it.id }
        val diseaseById = diseases.associateBy { it.id }
        val feeds = catalogRepository.getFeeds()
        val forage = feeds.firstOrNull { it.name == experiment.primaryForageType }
        val forageFactor = forage
            ?.let { SimulationEngine.forageQualityFactor(it.crudeProteinPercent, it.dryMatterPercent) }
            ?: 1.0

        val aliveAnimals = animalRepository.getAliveByExperiment(experiment.id)
        val protectedIds = clinicalRecordRepository.protectedAnimalIds(
            experiment.id,
            experiment.simulationDay
        )

        val updatedAnimals = mutableListOf<com.wacner.zoosim.domain.model.Animal>()
        val newlySickCodes = mutableListOf<String>()
        val newlyDeadCodes = mutableListOf<String>()

        val animalsByArea = aliveAnimals.groupBy { it.currentAreaId }
        for ((areaId, group) in animalsByArea) {
            val area = areas[areaId] ?: continue
            val daysSinceCleaning = experiment.simulationDay - area.cleanedAtDay

            for (animal in group) {
                val protectedAnimal = animal.id in protectedIds
                val probability = if (protectedAnimal || diseaseIds.isEmpty()) {
                    0.0
                } else {
                    diseaseIds.maxOf { disease ->
                        SimulationEngine.finalRisk(
                            baseProbability = diseaseById[disease]!!.baseProbabilityPerDay,
                            animalCount = group.size,
                            capacity = area.capacityAnimals,
                            daysSinceCleaning = daysSinceCleaning
                        )
                    }
                }

                val result = SimulationEngine.advanceDay(
                    animal = animal,
                    forageFactor = forageFactor,
                    diseaseProbability = probability,
                    availableDiseases = if (protectedAnimal) emptyList() else diseaseIds,
                    random = random
                )
                updatedAnimals.add(result.animal)
                if (result.newlySick) newlySickCodes.add(animal.uniqueCode)
                if (result.newlyDead) newlyDeadCodes.add(animal.uniqueCode)
            }
        }

        animalRepository.updateAll(updatedAnimals)

        val nextDay = experiment.simulationDay + 1
        clinicalRecordRepository.insertWeightRecords(
            updatedAnimals.filter { it.healthState.isAlive }.map {
                WeightRecord(
                    animalId = it.id,
                    experimentId = experiment.id,
                    day = nextDay,
                    weightKg = it.currentWeight
                )
            }
        )

        val sickCount = animalRepository.countByState(experiment.id, HealthState.SICK)
        val deadCount = animalRepository.countByState(experiment.id, HealthState.DEAD)
        val score = SimulationEngine.computeScore(sickCount, deadCount)

        val updatedExperiment = experiment.copy(
            simulationDay = nextDay,
            score = score
        )
        experimentRepository.update(updatedExperiment)

        return TickOutcome(
            day = nextDay,
            score = score,
            newlySickCodes = newlySickCodes,
            newlyDeadCodes = newlyDeadCodes,
            finished = deadCount >= updatedAnimals.size
        )
    }
}

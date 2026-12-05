package com.wacner.zoosim.domain.usecase

import javax.inject.Inject
import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.ClinicalRecord
import com.wacner.zoosim.domain.model.ClinicalRecordType
import com.wacner.zoosim.domain.model.HandlingAction
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.domain.model.WeightRecord
import com.wacner.zoosim.domain.repository.AnimalRepository
import com.wacner.zoosim.domain.repository.AreaRepository
import com.wacner.zoosim.domain.repository.CatalogRepository
import com.wacner.zoosim.domain.repository.ClinicalRecordRepository
import com.wacner.zoosim.domain.repository.ExperimentRepository

sealed class TreatmentResult {
    data class Success(val message: String, val animal: Animal) : TreatmentResult()
    data class Failure(val message: String) : TreatmentResult()
}

class ApplyTreatmentUseCase @Inject constructor(
    private val animalRepository: AnimalRepository,
    private val areaRepository: AreaRepository,
    private val catalogRepository: CatalogRepository,
    private val clinicalRecordRepository: ClinicalRecordRepository,
    private val experimentRepository: ExperimentRepository
) {

    suspend fun execute(
        animalId: Long,
        type: ClinicalRecordType,
        itemName: String,
        targetAreaId: Long? = null,
        handlingAction: HandlingAction? = null
    ): TreatmentResult {
        val animal = animalRepository.getById(animalId)
            ?: return TreatmentResult.Failure("Animal no encontrado")
        val experiment = experimentRepository.getActive()
            ?: return TreatmentResult.Failure("No hay experimento activo")

        val updated = when (type) {
            ClinicalRecordType.FEEDING -> applyFeeding(animal, itemName, experiment.id, experiment.simulationDay)
            ClinicalRecordType.HYDRATION -> applyHydration(animal, itemName, experiment.id, experiment.simulationDay)
            ClinicalRecordType.HEALTH -> applyHealth(animal, itemName, experiment.id, experiment.simulationDay)
            ClinicalRecordType.HANDLING -> applyHandling(
                animal,
                handlingAction,
                targetAreaId,
                experiment.id,
                experiment.simulationDay
            )
        }

        return when (val result = updated) {
            is Applied -> {
                animalRepository.updateAll(listOf(result.animal))
                TreatmentResult.Success(result.message, result.animal)
            }
            is Rejected -> TreatmentResult.Failure(result.message)
        }
    }

    private suspend fun applyFeeding(
        animal: Animal,
        feedName: String,
        experimentId: Long,
        day: Int
    ): Outcome {
        val feed = catalogRepository.getFeedByName(feedName)
            ?: return Rejected("Insumo de alimentación no reconocido")
        val reduction = when {
            feed.category.contains("Energético", ignoreCase = true) -> 45
            feed.category.contains("Proteico", ignoreCase = true) -> 40
            else -> 30
        }
        clinicalRecordRepository.insert(
            ClinicalRecord(
                animalId = animal.id,
                experimentId = experimentId,
                day = day,
                type = ClinicalRecordType.FEEDING,
                itemName = feed.name,
                detail = "${feed.crudeProteinPercent}% PC, ${feed.energyMcalPerKg} Mcal/kg (base MS)"
            )
        )
        val fed = animal.copy(hungerLevel = (animal.hungerLevel - reduction).coerceAtLeast(0))
        return Applied("Se suministró ${feed.name}", fed)
    }

    private suspend fun applyHydration(
        animal: Animal,
        itemName: String,
        experimentId: Long,
        day: Int
    ): Outcome {
        val isElectrolyte = itemName.contains("electro", ignoreCase = true)
        val reduction = if (isElectrolyte) 75 else 60
        clinicalRecordRepository.insert(
            ClinicalRecord(
                animalId = animal.id,
                experimentId = experimentId,
                day = day,
                type = ClinicalRecordType.HYDRATION,
                itemName = itemName,
                detail = if (isElectrolyte) "Solución electrolítica (estado clínico)" else "Agua limpia"
            )
        )
        val hydrated = animal.copy(thirstLevel = (animal.thirstLevel - reduction).coerceAtLeast(0))
        return Applied("Se suministró $itemName", hydrated)
    }

    private suspend fun applyHealth(
        animal: Animal,
        drugName: String,
        experimentId: Long,
        day: Int
    ): Outcome {
        val drug = catalogRepository.getDrugs().firstOrNull { it.name == drugName }
            ?: return Rejected("Fármaco no reconocido")

        clinicalRecordRepository.insert(
            ClinicalRecord(
                animalId = animal.id,
                experimentId = experimentId,
                day = day,
                type = ClinicalRecordType.HEALTH,
                itemName = drug.name,
                detail = "${drug.activePrinciple} · ${drug.doseDescription} · ${drug.routeAndFrequency}"
            )
        )

        if (drug.isPreventive) {
            return Applied(
                "Prevención aplicada: ${drug.name} (protege 30 días simulados)",
                animal
            )
        }

        val diseaseId = animal.activeDiseaseId
            ?: return Rejected("El animal está ${animal.healthState.label}; el fármaco no aplica")
        val disease = catalogRepository.getDiseaseById(diseaseId)
            ?: return Rejected("Enfermedad desconocida")

        return if (drug.id in disease.curativeDrugs) {
            val cured = animal.copy(
                healthState = HealthState.SANO,
                activeDiseaseId = null,
                daysInSickState = 0,
                daysInCriticalState = 0
            )
            Applied("Tratamiento eficaz contra ${disease.name}: animal recuperado", cured)
        } else {
            Rejected("${drug.name} no es eficaz contra ${disease.name}. Verifique el diagnóstico")
        }
    }

    private suspend fun applyHandling(
        animal: Animal,
        action: HandlingAction?,
        targetAreaId: Long?,
        experimentId: Long,
        day: Int
    ): Outcome {
        if (action == null) return Rejected("Seleccione una acción de manejo")
        return when (action) {
            HandlingAction.ROTATE, HandlingAction.QUARANTINE -> {
                val targetId = targetAreaId
                    ?: return Rejected("Seleccione el área de destino")
                val target = areaRepository.getById(targetId)
                    ?: return Rejected("Área de destino inválida")
                clinicalRecordRepository.insert(
                    ClinicalRecord(
                        animalId = animal.id,
                        experimentId = experimentId,
                        day = day,
                        type = ClinicalRecordType.HANDLING,
                        itemName = action.label,
                        detail = "Movido a ${target.name}"
                    )
                )
                val moved = animal.copy(currentAreaId = target.id)
                Applied("Animal trasladado a ${target.name}", moved)
            }
            HandlingAction.WEIGHING -> {
                clinicalRecordRepository.insertWeightRecord(
                    WeightRecord(
                        animalId = animal.id,
                        experimentId = experimentId,
                        day = day,
                        weightKg = animal.currentWeight
                    )
                )
                clinicalRecordRepository.insert(
                    ClinicalRecord(
                        animalId = animal.id,
                        experimentId = experimentId,
                        day = day,
                        type = ClinicalRecordType.HANDLING,
                        itemName = action.label,
                        detail = "Peso registrado: %.2f kg".format(animal.currentWeight)
                    )
                )
                Applied("Pesaje registrado: %.2f kg".format(animal.currentWeight), animal)
            }
            HandlingAction.CLEAN -> {
                val area = areaRepository.getById(animal.currentAreaId)
                    ?: return Rejected("Área actual inválida")
                areaRepository.update(area.copy(cleanedAtDay = day))
                clinicalRecordRepository.insert(
                    ClinicalRecord(
                        animalId = animal.id,
                        experimentId = experimentId,
                        day = day,
                        type = ClinicalRecordType.HANDLING,
                        itemName = action.label,
                        detail = "Higiene aplicada en ${area.name}"
                    )
                )
                Applied("Limpieza registrada en ${area.name}", animal)
            }
        }
    }

    private sealed class Outcome
    private data class Applied(val message: String, val animal: Animal) : Outcome()
    private data class Rejected(val message: String) : Outcome()
}

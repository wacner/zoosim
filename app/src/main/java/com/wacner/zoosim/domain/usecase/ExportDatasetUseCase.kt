package com.wacner.zoosim.domain.usecase

import javax.inject.Inject
import com.wacner.zoosim.domain.repository.AnimalRepository
import com.wacner.zoosim.domain.repository.ClinicalRecordRepository
import com.wacner.zoosim.domain.repository.ExperimentRepository
import java.util.Locale

class ExportDatasetUseCase @Inject constructor(
    private val experimentRepository: ExperimentRepository,
    private val animalRepository: AnimalRepository,
    private val clinicalRecordRepository: ClinicalRecordRepository
) {

    suspend fun executeCsv(): String {
        val experiment = experimentRepository.getActive()
            ?: throw IllegalStateException("No existe un experimento activo")
        val animals = animalRepository.getByExperiment(experiment.id)
        val header = "ANIMAL_ID,ESPECIE,RAZA,TRATAMIENTO_ALIMENTICIO,PESO_INICIAL,PESO_FINAL,ESTADO_SALUD,DIAS_VIVO"
        val lines = buildList {
            for (animal in animals) {
                val feed = clinicalRecordRepository.lastFeedingItem(animal.id)
                    ?: experiment.primaryForageType
                add(
                    listOf(
                        animal.uniqueCode,
                        animal.species.label,
                        animal.breed,
                        feed,
                        String.format(Locale.US, "%.1f", animal.initialWeight),
                        String.format(Locale.US, "%.1f", animal.currentWeight),
                        animal.healthState.label,
                        animal.daysInSimulation.toString()
                    ).joinToString(",").sanitizeCell()
                )
            }
        }
        return (listOf(header) + lines).joinToString("\n")
    }

    suspend fun executeJson(): String {
        val experiment = experimentRepository.getActive()
            ?: throw IllegalStateException("No existe un experimento activo")
        val animals = animalRepository.getByExperiment(experiment.id)
        val rows = buildList {
            for (animal in animals) {
                val feed = clinicalRecordRepository.lastFeedingItem(animal.id)
                    ?: experiment.primaryForageType
                add(
                    buildString {
                        append("{")
                        append("\"animal_id\":\"${animal.uniqueCode}\",")
                        append("\"especie\":\"${animal.species.label}\",")
                        append("\"raza\":\"${animal.breed}\",")
                        append("\"tratamiento_alimenticio\":\"$feed\",")
                        append("\"peso_inicial\":${String.format(Locale.US, "%.2f", animal.initialWeight)},")
                        append("\"peso_final\":${String.format(Locale.US, "%.2f", animal.currentWeight)},")
                        append("\"estado_salud\":\"${animal.healthState.label}\",")
                        append("\"dias_vivo\":${animal.daysInSimulation}")
                        append("}")
                    }
                )
            }
        }.joinToString(",")
        return """{"experimento_id":${experiment.id},"especie":"${experiment.species.label}","raza":"${experiment.breed}","duracion_dias_simulados":${experiment.simulationDay},"score_academico_obtenido":${experiment.score},"animales":[$rows]}"""
    }

    private fun String.sanitizeCell(): String = replace("\"", "'")
}

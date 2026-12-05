package com.wacner.zoosim

import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.ClinicalRecord
import com.wacner.zoosim.domain.model.ClinicalRecordType
import com.wacner.zoosim.domain.model.Experiment
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.domain.model.ProductionPurpose
import com.wacner.zoosim.domain.model.Sex
import com.wacner.zoosim.domain.model.Species
import com.wacner.zoosim.domain.usecase.ExportDatasetUseCase
import com.wacner.zoosim.fakes.FakeAnimalRepository
import com.wacner.zoosim.fakes.FakeClinicalRecordRepository
import com.wacner.zoosim.fakes.FakeExperimentRepository
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import kotlinx.coroutines.test.runTest

@DisplayName("ExportDatasetUseCase: CSV y JSON del dataset experimental")
class ExportDatasetUseCaseTest {

    private val experimentRepository = FakeExperimentRepository()
    private val animalRepository = FakeAnimalRepository()
    private val clinicalRecordRepository = FakeClinicalRecordRepository()
    private val useCase = ExportDatasetUseCase(
        experimentRepository = experimentRepository,
        animalRepository = animalRepository,
        clinicalRecordRepository = clinicalRecordRepository
    )

    private suspend fun seedExperiment(): Experiment {
        val experiment = Experiment(
            researcherId = 1L,
            species = Species.BOVINOS,
            breed = "Brahman",
            productionPurpose = ProductionPurpose.CARNE,
            sex = Sex.HEMBRA,
            ageClass = "Joven",
            farmSizeHectares = 12.0,
            primaryForageType = "Pasto Cenchrus",
            score = 97.5,
            simulationDay = 10,
            createdAt = 1_700_000_000_000
        )
        val experimentId = experimentRepository.insert(experiment)
        animalRepository.insertAll(
            listOf(
                Animal(
                    experimentId = experimentId,
                    uniqueCode = "AN-001",
                    species = Species.BOVINOS,
                    breed = "Brahman",
                    sex = Sex.HEMBRA,
                    ageClass = "Joven",
                    currentWeight = 185.4,
                    initialWeight = 40.0,
                    healthState = HealthState.SANO,
                    productionPurpose = ProductionPurpose.CARNE,
                    daysInSimulation = 10,
                    currentAreaId = 1L
                ),
                Animal(
                    experimentId = experimentId,
                    uniqueCode = "AN-002",
                    species = Species.BOVINOS,
                    breed = "Brahman",
                    sex = Sex.MACHO,
                    ageClass = "Joven",
                    currentWeight = 39.0,
                    initialWeight = 40.0,
                    healthState = HealthState.SICK,
                    productionPurpose = ProductionPurpose.CARNE,
                    daysInSimulation = 10,
                    currentAreaId = 1L
                )
            )
        )
        clinicalRecordRepository.insert(
            ClinicalRecord(
                animalId = 1L,
                experimentId = experimentId,
                day = 5,
                type = ClinicalRecordType.FEEDING,
                itemName = "Sorgo forrajero",
                detail = "Ración diaria"
            )
        )
        return experimentRepository.getById(experimentId)!!
    }

    @Test
    fun `csv usa la cabecera oficial del esquema del backend`() = runTest {
        seedExperiment()
        val csv = useCase.executeCsv()
        val expectedHeader =
            "ANIMAL_ID,ESPECIE,RAZA,TRATAMIENTO_ALIMENTICIO,PESO_INICIAL,PESO_FINAL,ESTADO_SALUD,DIAS_VIVO"
        assertEquals(expectedHeader, csv.lineSequence().first())
        assertEquals(3, csv.lines().size)
    }

    @Test
    fun `csv incluye ultima alimentacion o tipo de forraje del experimento`() = runTest {
        seedExperiment()
        val csv = useCase.executeCsv()
        val firstRow = csv.lines()[1].split(",")
        val secondRow = csv.lines()[2].split(",")
        assertEquals("AN-001", firstRow[0])
        assertEquals("Sorgo forrajero", firstRow[3])
        assertEquals("Pasto Cenchrus", secondRow[3])
        assertEquals("SANO", firstRow[6])
        assertEquals("ENFERMO", secondRow[6])
    }

    @Test
    fun `csv registra pesos con un decimal y dias vivos`() = runTest {
        seedExperiment()
        val firstRow = useCase.executeCsv().lines()[1].split(",")
        assertEquals("40.0", firstRow[4])
        assertEquals("185.4", firstRow[5])
        assertEquals("10", firstRow[7])
    }

    @Test
    fun `json contiene experimento, score y animales`() = runTest {
        val experiment = seedExperiment()
        val json = useCase.executeJson()
        assertTrue(json.contains("\"experimento_id\":${experiment.id}"))
        assertTrue(json.contains("\"especie\":\"Bovinos\""))
        assertTrue(json.contains("\"raza\":\"Brahman\""))
        assertTrue(json.contains("\"duracion_dias_simulados\":10"))
        assertTrue(json.contains("\"score_academico_obtenido\":97.5"))
        assertTrue(json.contains("\"animal_id\":\"AN-001\""))
        assertTrue(json.contains("\"animal_id\":\"AN-002\""))
        assertTrue(json.contains("\"estado_salud\":\"ENFERMO\""))
    }

    @Test
    fun `falla si no existe un experimento activo`() = runTest {
        val csvError = runCatching { useCase.executeCsv() }.exceptionOrNull()
        assertTrue(csvError is IllegalStateException)
        val jsonError = runCatching { useCase.executeJson() }.exceptionOrNull()
        assertTrue(jsonError is IllegalStateException)
    }
}

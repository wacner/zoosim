package com.wacner.zoosim

import com.wacner.zoosim.domain.model.Experiment
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.domain.model.ProductionPurpose
import com.wacner.zoosim.domain.model.Sex
import com.wacner.zoosim.domain.model.Species
import com.wacner.zoosim.domain.usecase.StartExperimentUseCase
import com.wacner.zoosim.fakes.FakeAnimalRepository
import com.wacner.zoosim.fakes.FakeAreaRepository
import com.wacner.zoosim.fakes.FakeClinicalRecordRepository
import com.wacner.zoosim.fakes.FakeExperimentRepository
import kotlin.math.abs
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import kotlinx.coroutines.test.runTest

@DisplayName("StartExperimentUseCase: retícula dinámica y población inicial")
class StartExperimentUseCaseTest {

    private val experimentRepository = FakeExperimentRepository()
    private val areaRepository = FakeAreaRepository()
    private val animalRepository = FakeAnimalRepository()
    private val clinicalRecordRepository = FakeClinicalRecordRepository()
    private val useCase = StartExperimentUseCase(
        experimentRepository = experimentRepository,
        areaRepository = areaRepository,
        animalRepository = animalRepository,
        clinicalRecordRepository = clinicalRecordRepository
    )

    private fun draft(hectares: Double, species: Species = Species.BOVINOS) = Experiment(
        researcherId = 1L,
        species = species,
        breed = "Brahman",
        productionPurpose = ProductionPurpose.CARNE,
        sex = Sex.HEMBRA,
        ageClass = "Joven",
        farmSizeHectares = hectares,
        primaryForageType = "Pasto Cenchrus",
        createdAt = 1_700_000_000_000
    )

    @Test
    fun `crea exactamente 100 animales SANO con codigos AN-001 a AN-100`() = runTest {
        val experimentId = useCase.execute(draft(hectares = 12.0))

        val animals = animalRepository.getByExperiment(experimentId)
        assertEquals(100, animals.size)
        assertTrue(animals.all { it.healthState == HealthState.SANO })
        assertEquals("AN-001", animals.first().uniqueCode)
        assertEquals("AN-100", animals.last().uniqueCode)
    }

    @Test
    fun `genera al menos 2 areas y una por cada 5 hectareas`() = runTest {
        useCase.execute(draft(hectares = 3.0))
        assertEquals(2, areaRepository.getByExperiment(1L).size)

        useCase.execute(draft(hectares = 12.0))
        assertEquals(3, areaRepository.getByExperiment(2L).size)

        useCase.execute(draft(hectares = 23.0))
        assertEquals(5, areaRepository.getByExperiment(3L).size)
    }

    @Test
    fun `usa galpones para especies de confinamiento y potreros para el resto`() = runTest {
        useCase.execute(draft(hectares = 12.0, species = Species.AVES_ENGORDE))
        assertTrue(areaRepository.getByExperiment(1L).all { it.name.startsWith("Galpón") })

        useCase.execute(draft(hectares = 12.0, species = Species.BOVINOS))
        assertTrue(areaRepository.getByExperiment(2L).all { it.name.startsWith("Potrero") })
    }

    @Test
    fun `distribuye los animales entre las areas de forma equitativa`() = runTest {
        val experimentId = useCase.execute(draft(hectares = 12.0))
        val animals = animalRepository.getByExperiment(experimentId)
        val areaIds = animals.map { it.currentAreaId }.toSet()
        assertEquals(3, areaIds.size)
        areaIds.forEach { areaId ->
            val count = animals.count { it.currentAreaId == areaId }
            assertTrue(abs(count - 34) <= 1)
        }
    }

    @Test
    fun `pesos iniciales dentro de mas menos 10 por ciento del valor de la especie`() = runTest {
        val experimentId = useCase.execute(draft(hectares = 12.0))
        val base = Species.BOVINOS.initialWeightKg
        animalRepository.getByExperiment(experimentId).forEach { animal ->
            assertTrue(abs(animal.initialWeight - base) <= base * 0.10 + 1e-9)
            assertEquals(animal.initialWeight, animal.currentWeight)
        }
    }

    @Test
    fun `registra el peso inicial de cada animal en su historial`() = runTest {
        val experimentId = useCase.execute(draft(hectares = 12.0))
        val animals = animalRepository.getByExperiment(experimentId)
        assertEquals(100, clinicalRecordRepository.weightRecords.size)
        assertTrue(
            clinicalRecordRepository.weightRecords.all { it.experimentId == experimentId && it.day == 1 }
        )
        animals.forEach { animal ->
            val record = clinicalRecordRepository.weightRecords.first { it.animalId == animal.id }
            assertEquals(animal.initialWeight, record.weightKg)
        }
    }
}

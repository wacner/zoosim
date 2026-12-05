package com.wacner.zoosim

import com.wacner.zoosim.domain.engine.SimulationEngine
import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.domain.model.ProductionPurpose
import com.wacner.zoosim.domain.model.Sex
import com.wacner.zoosim.domain.model.Species
import kotlin.math.abs
import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Reglas del motor de simulación (TRD 4.2)")
class SimulationEngineTest {

    private fun animal(
        state: HealthState = HealthState.SANO,
        hunger: Int = 0,
        thirst: Int = 0,
        weight: Double = 40.0,
        daysSick: Int = 0,
        daysCritical: Int = 0,
        diseaseId: Long? = null
    ) = Animal(
        experimentId = 1L,
        uniqueCode = "AN-001",
        species = Species.BOVINOS,
        breed = "Brahman",
        sex = Sex.HEMBRA,
        ageClass = "Joven",
        currentWeight = weight,
        initialWeight = 40.0,
        healthState = state,
        hungerLevel = hunger,
        thirstLevel = thirst,
        productionPurpose = ProductionPurpose.CARNE,
        daysInSimulation = 0,
        daysInSickState = daysSick,
        daysInCriticalState = daysCritical,
        currentAreaId = 1L,
        activeDiseaseId = diseaseId
    )

    @Test
    fun `el hambre y la sed aumentan por tick con los incrementos definidos`() {
        val result = SimulationEngine.advanceDay(
            animal = animal(),
            forageFactor = 1.0,
            diseaseProbability = 0.0,
            availableDiseases = emptyList(),
            random = Random(42)
        )
        assertEquals(SimulationEngine.HUNGER_INCREMENT_PER_TICK, result.animal.hungerLevel)
        assertEquals(SimulationEngine.THIRST_INCREMENT_PER_TICK, result.animal.thirstLevel)
        assertFalse(result.newlySick)
        assertFalse(result.newlyCritical)
        assertFalse(result.newlyDead)
    }

    @Test
    fun `sed mayor o igual a 90 conduce a estado critico`() {
        val result = SimulationEngine.advanceDay(
            animal = animal(thirst = 82),
            forageFactor = 1.0,
            diseaseProbability = 0.0,
            availableDiseases = emptyList(),
            random = Random(42)
        )
        assertEquals(HealthState.CRITICAL, result.animal.healthState)
        assertTrue(result.newlyCritical)
    }

    @Test
    fun `hambre mayor o igual a 95 conduce a estado critico`() {
        val result = SimulationEngine.advanceDay(
            animal = animal(hunger = 90),
            forageFactor = 1.0,
            diseaseProbability = 0.0,
            availableDiseases = emptyList(),
            random = Random(42)
        )
        assertEquals(HealthState.CRITICAL, result.animal.healthState)
        assertTrue(result.newlyCritical)
    }

    @Test
    fun `sed saturada a 100 provoca muerte inmediata`() {
        val result = SimulationEngine.advanceDay(
            animal = animal(thirst = 99),
            forageFactor = 1.0,
            diseaseProbability = 0.0,
            availableDiseases = emptyList(),
            random = Random(42)
        )
        assertEquals(HealthState.DEAD, result.animal.healthState)
        assertTrue(result.newlyDead)
    }

    @Test
    fun `un animal sano enferma cuando la probabilidad se cumple`() {
        val result = SimulationEngine.advanceDay(
            animal = animal(),
            forageFactor = 1.0,
            diseaseProbability = 1.0,
            availableDiseases = listOf(201L, 202L),
            random = Random(7)
        )
        assertEquals(HealthState.SICK, result.animal.healthState)
        assertTrue(result.newlySick)
        assertTrue(result.animal.activeDiseaseId in setOf(201L, 202L))
    }

    @Test
    fun `enfermedad sin tratamiento pasa a critico despues de 2 dias`() {
        var current = SimulationEngine.advanceDay(
            animal = animal(),
            forageFactor = 1.0,
            diseaseProbability = 1.0,
            availableDiseases = listOf(201L),
            random = Random(7)
        ).animal

        repeat(2) {
            current = SimulationEngine.advanceDay(
                animal = current,
                forageFactor = 1.0,
                diseaseProbability = 0.0,
                availableDiseases = listOf(201L),
                random = Random(42)
            ).animal
        }
        assertEquals(HealthState.SICK, current.healthState)

        val critical = SimulationEngine.advanceDay(
            animal = current,
            forageFactor = 1.0,
            diseaseProbability = 0.0,
            availableDiseases = listOf(201L),
            random = Random(42)
        )
        assertEquals(HealthState.CRITICAL, critical.animal.healthState)
        assertTrue(critical.newlyCritical)
    }

    @Test
    fun `critico sin tratamiento muere despues de 2 dias adicionales`() {
        var current = animal(state = HealthState.CRITICAL, daysCritical = 1)
        current = SimulationEngine.advanceDay(
            animal = current,
            forageFactor = 1.0,
            diseaseProbability = 0.0,
            availableDiseases = emptyList(),
            random = Random(42)
        ).animal
        assertEquals(HealthState.CRITICAL, current.healthState)

        val result = SimulationEngine.advanceDay(
            animal = current,
            forageFactor = 1.0,
            diseaseProbability = 0.0,
            availableDiseases = emptyList(),
            random = Random(42)
        )
        assertEquals(HealthState.DEAD, result.animal.healthState)
        assertTrue(result.newlyDead)
    }

    @Test
    fun `animal sano gana peso segun especie y factor de forraje`() {
        val result = SimulationEngine.advanceDay(
            animal = animal(),
            forageFactor = 1.0,
            diseaseProbability = 0.0,
            availableDiseases = emptyList(),
            random = Random(42)
        )
        val expected = 40.0 + Species.BOVINOS.monthlyGainPastureKg / 30.0
        assertEquals(expected, result.animal.currentWeight, 1e-9)
    }

    @Test
    fun `animal enfermo pierde peso por catabolismo`() {
        val result = SimulationEngine.advanceDay(
            animal = animal(state = HealthState.SICK, weight = 100.0),
            forageFactor = 1.0,
            diseaseProbability = 0.0,
            availableDiseases = emptyList(),
            random = Random(42)
        )
        val expected = 100.0 * (1.0 - SimulationEngine.CATABOLISM_RATE)
        assertEquals(expected, result.animal.currentWeight, 1e-9)
    }

    @Test
    fun `animal muerto no cambia de estado`() {
        val result = SimulationEngine.advanceDay(
            animal = animal(state = HealthState.DEAD),
            forageFactor = 1.0,
            diseaseProbability = 1.0,
            availableDiseases = listOf(201L),
            random = Random(7)
        )
        assertEquals(HealthState.DEAD, result.animal.healthState)
        assertFalse(result.newlyDead)
        assertFalse(result.newlySick)
    }

    @Test
    fun `el score penaliza 0,5 por enfermo y 1,0 por muerto`() {
        assertEquals(96.0, SimulationEngine.computeScore(sickCount = 2, deadCount = 3))
        assertEquals(100.0, SimulationEngine.computeScore(sickCount = 0, deadCount = 0))
        assertEquals(0.0, SimulationEngine.computeScore(sickCount = 50, deadCount = 100))
    }

    @Test
    fun `factor de forraje depende de la proteina efectiva y esta acotado`() {
        assertEquals(0.6, SimulationEngine.forageQualityFactor(0.0, 100.0))
        assertTrue(SimulationEngine.forageQualityFactor(18.0, 20.0) <= 1.3)
        assertTrue(
            SimulationEngine.forageQualityFactor(3.0, 20.0) >
                SimulationEngine.forageQualityFactor(1.0, 20.0)
        )
    }

    @Test
    fun `factor de densidad crece con la ocupacion y se satura en 0,15`() {
        assertEquals(0.0, SimulationEngine.densityFactor(animalCount = 0, capacity = 100))
        assertEquals(0.025, SimulationEngine.densityFactor(animalCount = 50, capacity = 100))
        assertEquals(0.15, SimulationEngine.densityFactor(animalCount = 150, capacity = 100))
        assertEquals(0.15, SimulationEngine.densityFactor(animalCount = 10, capacity = 0))
    }

    @Test
    fun `factor de higiene crece 0,02 por dia sin limpieza con tope 0,10`() {
        assertEquals(0.0, SimulationEngine.hygieneFactor(0))
        assertEquals(0.06, SimulationEngine.hygieneFactor(3))
        assertEquals(0.10, SimulationEngine.hygieneFactor(10))
    }

    @Test
    fun `el riesgo final suma base, densidad e higiene con tope 0,9`() {
        val risk = SimulationEngine.finalRisk(
            baseProbability = 0.05,
            animalCount = 50,
            capacity = 100,
            daysSinceCleaning = 5
        )
        assertEquals(0.175, risk, 1e-9)

        val capped = SimulationEngine.finalRisk(0.85, 200, 50, 30)
        assertEquals(0.9, capped)
    }

    @Test
    fun `los incrementos coinciden con los valores de la TRD`() {
        assertEquals(5, SimulationEngine.HUNGER_INCREMENT_PER_TICK)
        assertEquals(8, SimulationEngine.THIRST_INCREMENT_PER_TICK)
        assertEquals(95, SimulationEngine.HUNGER_CRITICAL_THRESHOLD)
        assertEquals(90, SimulationEngine.THIRST_CRITICAL_THRESHOLD)
        assertEquals(2, SimulationEngine.SICK_TO_CRITICAL_DAYS)
        assertEquals(2, SimulationEngine.CRITICAL_TO_DEATH_DAYS)
        assertEquals(0.015, SimulationEngine.CATABOLISM_RATE, 1e-9)
        assertTrue(abs(SimulationEngine.INITIAL_SCORE - 100.0) < 1e-9)
    }
}

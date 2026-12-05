package com.wacner.zoosim.domain.engine

import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.domain.model.Species
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Reglas biológicas puras del motor de simulación (TRD sección 4.2).
 * Sin dependencias de Android para permitir una cobertura unitaria del 100%
 * sobre la capa de dominio con JUnit 5.
 */
object SimulationEngine {

    const val HUNGER_INCREMENT_PER_TICK = 5
    const val THIRST_INCREMENT_PER_TICK = 8
    const val HUNGER_CRITICAL_THRESHOLD = 95
    const val THIRST_CRITICAL_THRESHOLD = 90
    const val MAX_LEVEL = 100
    const val SICK_TO_CRITICAL_DAYS = 2
    const val CRITICAL_TO_DEATH_DAYS = 2
    const val CATABOLISM_RATE = 0.015

    const val SCORE_PENALTY_SICK = 0.5
    const val SCORE_PENALTY_DEAD = 1.0
    const val INITIAL_SCORE = 100.0

    data class TickResult(
        val animal: Animal,
        val newlySick: Boolean,
        val newlyCritical: Boolean,
        val newlyDead: Boolean
    )

    fun computeScore(sickCount: Int, deadCount: Int): Double =
        (INITIAL_SCORE - sickCount * SCORE_PENALTY_SICK - deadCount * SCORE_PENALTY_DEAD)
            .coerceIn(0.0, INITIAL_SCORE)

    fun forageQualityFactor(crudeProteinPercent: Double, dryMatterPercent: Double): Double {
        val effectiveProtein = crudeProteinPercent * (dryMatterPercent / 100.0) / 100.0
        return (0.6 + effectiveProtein * 40.0).coerceIn(0.6, 1.3)
    }

    fun dailyWeightGain(animal: Animal, forageFactor: Double): Double {
        val monthly = if (animal.species.confinementOnly) {
            animal.species.monthlyGainConfinementKg
        } else {
            animal.species.monthlyGainPastureKg
        }
        return monthly / 30.0 * forageFactor
    }

    fun advanceDay(
        animal: Animal,
        forageFactor: Double,
        diseaseProbability: Double,
        availableDiseases: List<Long>,
        random: Random = Random.Default
    ): TickResult {
        if (!animal.healthState.isAlive) {
            return TickResult(animal, newlySick = false, newlyCritical = false, newlyDead = false)
        }

        var state = animal.healthState
        var hunger = min(animal.hungerLevel + HUNGER_INCREMENT_PER_TICK, MAX_LEVEL)
        var thirst = min(animal.thirstLevel + THIRST_INCREMENT_PER_TICK, MAX_LEVEL)
        var daysSick = animal.daysInSickState
        var daysCritical = animal.daysInCriticalState
        var diseaseId = animal.activeDiseaseId
        var newlySick = false
        var newlyCritical = false
        var newlyDead = false

        when {
            thirst >= MAX_LEVEL || (hunger >= MAX_LEVEL && state == HealthState.CRITICAL) -> {
                state = HealthState.DEAD
                newlyDead = true
            }
            hunger >= HUNGER_CRITICAL_THRESHOLD || thirst >= THIRST_CRITICAL_THRESHOLD -> {
                if (state == HealthState.SANO) {
                    state = HealthState.CRITICAL
                    newlyCritical = true
                    daysCritical = 1
                } else if (state == HealthState.SICK) {
                    state = HealthState.CRITICAL
                    newlyCritical = true
                    daysCritical = 1
                } else if (state == HealthState.CRITICAL) {
                    daysCritical += 1
                    if (daysCritical > CRITICAL_TO_DEATH_DAYS) {
                        state = HealthState.DEAD
                        newlyDead = true
                    }
                }
            }
            state == HealthState.SICK -> {
                daysSick += 1
                if (daysSick > SICK_TO_CRITICAL_DAYS) {
                    state = HealthState.CRITICAL
                    newlyCritical = true
                    daysCritical = 1
                }
            }
            state == HealthState.CRITICAL -> {
                daysCritical += 1
                if (daysCritical > CRITICAL_TO_DEATH_DAYS) {
                    state = HealthState.DEAD
                    newlyDead = true
                }
            }
            state == HealthState.SANO -> {
                if (diseaseId == null && availableDiseases.isNotEmpty() &&
                    random.nextDouble() < diseaseProbability
                ) {
                    state = HealthState.SICK
                    diseaseId = availableDiseases[random.nextInt(availableDiseases.size)]
                    daysSick = 0
                    newlySick = true
                }
            }
        }

        var weight = animal.currentWeight
        when {
            state == HealthState.SANO ->
                weight += dailyWeightGain(animal, forageFactor)
            state == HealthState.SICK || state == HealthState.CRITICAL ->
                weight -= weight * CATABOLISM_RATE
            else -> Unit
        }

        val updated = animal.copy(
            healthState = state,
            hungerLevel = hunger,
            thirstLevel = thirst,
            daysInSickState = if (state == HealthState.SICK) daysSick else 0,
            daysInCriticalState = if (state == HealthState.CRITICAL) daysCritical else 0,
            currentWeight = (weight * 1000).roundToInt() / 1000.0,
            daysInSimulation = animal.daysInSimulation + 1,
            activeDiseaseId = diseaseId
        )

        return TickResult(
            animal = updated,
            newlySick = newlySick,
            newlyCritical = newlyCritical,
            newlyDead = newlyDead
        )
    }

    fun densityFactor(animalCount: Int, capacity: Int): Double {
        if (capacity <= 0) return 0.15
        val ratio = animalCount.toDouble() / capacity
        return if (ratio > 1.0) 0.15 else ratio * 0.05
    }

    fun hygieneFactor(daysSinceCleaning: Int): Double =
        min(0.10, daysSinceCleaning * 0.02)

    fun finalRisk(
        baseProbability: Double,
        animalCount: Int,
        capacity: Int,
        daysSinceCleaning: Int
    ): Double =
        (baseProbability + densityFactor(animalCount, capacity) + hygieneFactor(daysSinceCleaning))
            .coerceAtMost(0.9)
}

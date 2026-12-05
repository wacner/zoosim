package com.wacner.zoosim.domain.repository

import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.HealthState
import kotlinx.coroutines.flow.Flow

interface AnimalRepository {
    fun observeByExperiment(experimentId: Long): Flow<List<Animal>>
    fun observeByArea(areaId: Long): Flow<List<Animal>>
    fun observeById(animalId: Long): Flow<Animal?>
    suspend fun getByExperiment(experimentId: Long): List<Animal>
    suspend fun getAliveByExperiment(experimentId: Long): List<Animal>
    suspend fun getById(animalId: Long): Animal?
    suspend fun insertAll(animals: List<Animal>): List<Long>
    suspend fun updateAll(animals: List<Animal>)
    suspend fun countByState(experimentId: Long, state: HealthState): Int
}

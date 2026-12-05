package com.wacner.zoosim.data.repository

import com.wacner.zoosim.data.local.dao.AnimalDao
import com.wacner.zoosim.data.mapper.toDomain
import com.wacner.zoosim.data.mapper.toEntity
import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.domain.repository.AnimalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AnimalRepositoryImpl @Inject constructor(
    private val animalDao: AnimalDao
) : AnimalRepository {

    override fun observeByExperiment(experimentId: Long): Flow<List<Animal>> =
        animalDao.observeByExperiment(experimentId).map { list -> list.map { it.toDomain() } }

    override fun observeByArea(areaId: Long): Flow<List<Animal>> =
        animalDao.observeByArea(areaId).map { list -> list.map { it.toDomain() } }

    override fun observeById(animalId: Long): Flow<Animal?> =
        animalDao.observeById(animalId).map { it?.toDomain() }

    override suspend fun getByExperiment(experimentId: Long): List<Animal> =
        animalDao.getByExperiment(experimentId).map { it.toDomain() }

    override suspend fun getAliveByExperiment(experimentId: Long): List<Animal> =
        animalDao.getAliveByExperiment(experimentId).map { it.toDomain() }

    override suspend fun getById(animalId: Long): Animal? = animalDao.getById(animalId)?.toDomain()

    override suspend fun insertAll(animals: List<Animal>): List<Long> =
        animalDao.insertAll(animals.map { it.toEntity() })

    override suspend fun updateAll(animals: List<Animal>) =
        animalDao.updateAll(animals.map { it.toEntity() })

    override suspend fun countByState(experimentId: Long, state: HealthState): Int =
        animalDao.countByState(experimentId, state.name)
}

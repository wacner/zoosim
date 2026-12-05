package com.wacner.zoosim.data.repository

import com.wacner.zoosim.data.local.dao.ExperimentDao
import com.wacner.zoosim.data.mapper.toDomain
import com.wacner.zoosim.data.mapper.toEntity
import com.wacner.zoosim.domain.model.Experiment
import com.wacner.zoosim.domain.repository.ExperimentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ExperimentRepositoryImpl @Inject constructor(
    private val experimentDao: ExperimentDao
) : ExperimentRepository {

    override fun observeActiveExperiment(): Flow<Experiment?> =
        experimentDao.observeActive().map { it?.toDomain() }

    override suspend fun getActive(): Experiment? = experimentDao.getActive()?.toDomain()

    override suspend fun getById(id: Long): Experiment? = experimentDao.getById(id)?.toDomain()

    override suspend fun insert(experiment: Experiment): Long = experimentDao.insert(experiment.toEntity())

    override suspend fun update(experiment: Experiment) = experimentDao.update(experiment.toEntity())
}

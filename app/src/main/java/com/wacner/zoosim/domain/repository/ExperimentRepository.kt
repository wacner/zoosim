package com.wacner.zoosim.domain.repository

import com.wacner.zoosim.domain.model.Experiment
import kotlinx.coroutines.flow.Flow

interface ExperimentRepository {
    fun observeActiveExperiment(): Flow<Experiment?>
    suspend fun getActive(): Experiment?
    suspend fun getById(id: Long): Experiment?
    suspend fun insert(experiment: Experiment): Long
    suspend fun update(experiment: Experiment)
}

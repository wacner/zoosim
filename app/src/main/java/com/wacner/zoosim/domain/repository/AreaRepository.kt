package com.wacner.zoosim.domain.repository

import com.wacner.zoosim.domain.model.Area
import kotlinx.coroutines.flow.Flow

interface AreaRepository {
    fun observeByExperiment(experimentId: Long): Flow<List<Area>>
    suspend fun getByExperiment(experimentId: Long): List<Area>
    suspend fun getById(id: Long): Area?
    suspend fun insertAll(areas: List<Area>): List<Long>
    suspend fun update(area: Area)
}

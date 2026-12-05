package com.wacner.zoosim.data.repository

import com.wacner.zoosim.data.local.dao.AreaDao
import com.wacner.zoosim.data.mapper.toDomain
import com.wacner.zoosim.data.mapper.toEntity
import com.wacner.zoosim.domain.model.Area
import com.wacner.zoosim.domain.repository.AreaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AreaRepositoryImpl @Inject constructor(
    private val areaDao: AreaDao
) : AreaRepository {

    override fun observeByExperiment(experimentId: Long): Flow<List<Area>> =
        areaDao.observeByExperiment(experimentId).map { list -> list.map { it.toDomain() } }

    override suspend fun getByExperiment(experimentId: Long): List<Area> =
        areaDao.getByExperiment(experimentId).map { it.toDomain() }

    override suspend fun getById(id: Long): Area? = areaDao.getById(id)?.toDomain()

    override suspend fun insertAll(areas: List<Area>): List<Long> =
        areaDao.insertAll(areas.map { it.toEntity() })

    override suspend fun update(area: Area) = areaDao.update(area.toEntity())
}

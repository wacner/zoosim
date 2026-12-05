package com.wacner.zoosim.data.repository

import com.wacner.zoosim.data.local.dao.CatalogDao
import com.wacner.zoosim.data.mapper.toDomain
import com.wacner.zoosim.data.seed.CatalogSeed
import com.wacner.zoosim.domain.model.Disease
import com.wacner.zoosim.domain.model.Drug
import com.wacner.zoosim.domain.model.Feed
import com.wacner.zoosim.domain.repository.CatalogRepository
import javax.inject.Inject

class CatalogRepositoryImpl @Inject constructor(
    private val catalogDao: CatalogDao
) : CatalogRepository {

    override suspend fun getDiseases(): List<Disease> =
        catalogDao.getDiseases().map { it.toDomain() }

    override suspend fun getDiseaseById(id: Long): Disease? =
        catalogDao.getDiseaseById(id)?.toDomain()

    override suspend fun getDrugs(): List<Drug> =
        catalogDao.getDrugs().map { it.toDomain() }

    override suspend fun getDrugById(id: Long): Drug? =
        catalogDao.getDrugById(id)?.toDomain()

    override suspend fun getFeeds(): List<Feed> =
        catalogDao.getFeeds().map { it.toDomain() }

    override suspend fun getFeedByName(name: String): Feed? =
        catalogDao.getFeedByName(name)?.toDomain()

    override suspend fun seedIfEmpty() {
        if (catalogDao.countFeeds() == 0) {
            catalogDao.insertDiseases(CatalogSeed.DISEASES)
            catalogDao.insertDrugs(CatalogSeed.DRUGS)
            catalogDao.insertFeeds(CatalogSeed.FEEDS)
        }
    }
}

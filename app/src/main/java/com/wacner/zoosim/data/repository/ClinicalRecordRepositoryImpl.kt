package com.wacner.zoosim.data.repository

import com.wacner.zoosim.data.local.dao.CatalogDao
import com.wacner.zoosim.data.local.dao.ClinicalRecordDao
import com.wacner.zoosim.data.mapper.toDomain
import com.wacner.zoosim.data.mapper.toEntity
import com.wacner.zoosim.domain.model.ClinicalRecord
import com.wacner.zoosim.domain.model.ClinicalRecordType
import com.wacner.zoosim.domain.model.WeightRecord
import com.wacner.zoosim.domain.repository.ClinicalRecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ClinicalRecordRepositoryImpl @Inject constructor(
    private val clinicalRecordDao: ClinicalRecordDao,
    private val catalogDao: CatalogDao
) : ClinicalRecordRepository {

    override fun observeByAnimal(animalId: Long): Flow<List<ClinicalRecord>> =
        clinicalRecordDao.observeByAnimal(animalId).map { list -> list.map { it.toDomain() } }

    override suspend fun insert(record: ClinicalRecord): Long {
        val isPreventive = if (record.type == ClinicalRecordType.HEALTH) {
            catalogDao.getDrugs().firstOrNull { it.name == record.itemName }?.isPreventive ?: false
        } else {
            false
        }
        return clinicalRecordDao.insert(record.toEntity(isPreventive))
    }

    override suspend fun insertAll(records: List<ClinicalRecord>) {
        records.forEach { insert(it) }
    }

    override suspend fun lastFeedingItem(animalId: Long): String? =
        clinicalRecordDao.lastFeedingItem(animalId)

    override suspend fun countFeedings(experimentId: Long): Int =
        clinicalRecordDao.countFeedings(experimentId)

    override suspend fun insertWeightRecord(record: WeightRecord) =
        clinicalRecordDao.insertWeightRecord(record.toEntity())

    override suspend fun insertWeightRecords(records: List<WeightRecord>) =
        clinicalRecordDao.insertWeightRecords(records.map { it.toEntity() })

    override fun observeWeightsByAnimal(animalId: Long): Flow<List<WeightRecord>> =
        clinicalRecordDao.observeWeightsByAnimal(animalId).map { list -> list.map { it.toDomain() } }

    override suspend fun protectedAnimalIds(experimentId: Long, currentDay: Int): Set<Long> =
        clinicalRecordDao.protectedAnimalIds(experimentId, currentDay).toSet()

    override suspend fun getForAnimal(animalId: Long): List<ClinicalRecord> =
        clinicalRecordDao.getForAnimal(animalId).map { it.toDomain() }
}

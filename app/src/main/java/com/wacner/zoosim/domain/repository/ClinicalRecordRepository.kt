package com.wacner.zoosim.domain.repository

import com.wacner.zoosim.domain.model.ClinicalRecord
import com.wacner.zoosim.domain.model.ClinicalRecordType
import com.wacner.zoosim.domain.model.WeightRecord
import kotlinx.coroutines.flow.Flow

interface ClinicalRecordRepository {
    fun observeByAnimal(animalId: Long): Flow<List<ClinicalRecord>>
    suspend fun insert(record: ClinicalRecord): Long
    suspend fun insertAll(records: List<ClinicalRecord>)
    suspend fun lastFeedingItem(animalId: Long): String?
    suspend fun countFeedings(experimentId: Long): Int
    suspend fun insertWeightRecord(record: WeightRecord)
    suspend fun insertWeightRecords(records: List<WeightRecord>)
    fun observeWeightsByAnimal(animalId: Long): Flow<List<WeightRecord>>
    suspend fun protectedAnimalIds(experimentId: Long, currentDay: Int): Set<Long>
    suspend fun getForAnimal(animalId: Long): List<ClinicalRecord>
}

package com.wacner.zoosim.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.wacner.zoosim.data.local.entity.ClinicalRecordEntity
import com.wacner.zoosim.data.local.entity.WeightRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClinicalRecordDao {

    @Query("SELECT * FROM clinical_records WHERE animalId = :animalId ORDER BY day DESC, id DESC")
    fun observeByAnimal(animalId: Long): Flow<List<ClinicalRecordEntity>>

    @Query("SELECT * FROM clinical_records WHERE animalId = :animalId ORDER BY day DESC, id DESC")
    suspend fun getForAnimal(animalId: Long): List<ClinicalRecordEntity>

    @Insert
    suspend fun insert(record: ClinicalRecordEntity): Long

    @Query(
        "SELECT itemName FROM clinical_records WHERE animalId = :animalId AND type = 'FEEDING' " +
            "ORDER BY day DESC, id DESC LIMIT 1"
    )
    suspend fun lastFeedingItem(animalId: Long): String?

    @Query("SELECT COUNT(*) FROM clinical_records WHERE experimentId = :experimentId AND type = 'FEEDING'")
    suspend fun countFeedings(experimentId: Long): Int

    @Query(
        "SELECT DISTINCT animalId FROM clinical_records WHERE experimentId = :experimentId " +
            "AND type = 'HEALTH' AND isPreventiveAction = 1 AND day >= :currentDay - 30"
    )
    suspend fun protectedAnimalIds(experimentId: Long, currentDay: Int): List<Long>

    @Insert
    suspend fun insertWeightRecord(record: WeightRecordEntity)

    @Insert
    suspend fun insertWeightRecords(records: List<WeightRecordEntity>)

    @Query("SELECT * FROM weight_records WHERE animalId = :animalId ORDER BY day")
    fun observeWeightsByAnimal(animalId: Long): Flow<List<WeightRecordEntity>>
}

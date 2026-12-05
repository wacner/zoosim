package com.wacner.zoosim.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.wacner.zoosim.data.local.entity.DiseaseEntity
import com.wacner.zoosim.data.local.entity.DrugEntity
import com.wacner.zoosim.data.local.entity.FeedEntity

@Dao
interface CatalogDao {

    @Query("SELECT * FROM diseases")
    suspend fun getDiseases(): List<DiseaseEntity>

    @Query("SELECT * FROM diseases WHERE id = :id LIMIT 1")
    suspend fun getDiseaseById(id: Long): DiseaseEntity?

    @Query("SELECT * FROM drugs")
    suspend fun getDrugs(): List<DrugEntity>

    @Query("SELECT * FROM drugs WHERE id = :id LIMIT 1")
    suspend fun getDrugById(id: Long): DrugEntity?

    @Query("SELECT * FROM feeds ORDER BY name")
    suspend fun getFeeds(): List<FeedEntity>

    @Query("SELECT * FROM feeds WHERE name = :name LIMIT 1")
    suspend fun getFeedByName(name: String): FeedEntity?

    @Query("SELECT COUNT(*) FROM feeds")
    suspend fun countFeeds(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiseases(diseases: List<DiseaseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrugs(drugs: List<DrugEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeds(feeds: List<FeedEntity>)
}

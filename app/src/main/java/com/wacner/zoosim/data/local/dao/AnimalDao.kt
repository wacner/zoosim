package com.wacner.zoosim.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.wacner.zoosim.data.local.entity.AnimalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnimalDao {

    @Query("SELECT * FROM animals WHERE experimentId = :experimentId ORDER BY uniqueCode")
    fun observeByExperiment(experimentId: Long): Flow<List<AnimalEntity>>

    @Query("SELECT * FROM animals WHERE currentAreaId = :areaId AND healthState != 'MUERTO' ORDER BY uniqueCode")
    fun observeByArea(areaId: Long): Flow<List<AnimalEntity>>

    @Query("SELECT * FROM animals WHERE id = :animalId LIMIT 1")
    fun observeById(animalId: Long): Flow<AnimalEntity?>

    @Query("SELECT * FROM animals WHERE experimentId = :experimentId ORDER BY uniqueCode")
    suspend fun getByExperiment(experimentId: Long): List<AnimalEntity>

    @Query("SELECT * FROM animals WHERE experimentId = :experimentId AND healthState != 'MUERTO' ORDER BY uniqueCode")
    suspend fun getAliveByExperiment(experimentId: Long): List<AnimalEntity>

    @Query("SELECT * FROM animals WHERE id = :animalId LIMIT 1")
    suspend fun getById(animalId: Long): AnimalEntity?

    @Insert
    suspend fun insertAll(animals: List<AnimalEntity>): List<Long>

    @Update
    suspend fun updateAll(animals: List<AnimalEntity>)

    @Query("SELECT COUNT(*) FROM animals WHERE experimentId = :experimentId AND healthState = :state")
    suspend fun countByState(experimentId: Long, state: String): Int
}

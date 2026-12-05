package com.wacner.zoosim.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.wacner.zoosim.data.local.entity.AreaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AreaDao {

    @Query("SELECT * FROM areas WHERE experimentId = :experimentId ORDER BY id")
    fun observeByExperiment(experimentId: Long): Flow<List<AreaEntity>>

    @Query("SELECT * FROM areas WHERE experimentId = :experimentId ORDER BY id")
    suspend fun getByExperiment(experimentId: Long): List<AreaEntity>

    @Query("SELECT * FROM areas WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): AreaEntity?

    @Insert
    suspend fun insertAll(areas: List<AreaEntity>): List<Long>

    @Update
    suspend fun update(area: AreaEntity)
}

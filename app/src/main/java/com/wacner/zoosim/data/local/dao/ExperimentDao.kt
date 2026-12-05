package com.wacner.zoosim.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.wacner.zoosim.data.local.entity.ExperimentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExperimentDao {

    @Query("SELECT * FROM experiments WHERE isFinished = 0 ORDER BY createdAt DESC LIMIT 1")
    fun observeActive(): Flow<ExperimentEntity?>

    @Query("SELECT * FROM experiments WHERE isFinished = 0 ORDER BY createdAt DESC LIMIT 1")
    suspend fun getActive(): ExperimentEntity?

    @Query("SELECT * FROM experiments WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ExperimentEntity?

    @Insert
    suspend fun insert(experiment: ExperimentEntity): Long

    @Update
    suspend fun update(experiment: ExperimentEntity)
}

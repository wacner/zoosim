package com.wacner.zoosim.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "animals",
    indices = [Index("experimentId"), Index("uniqueCode"), Index("currentAreaId")]
)
data class AnimalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val experimentId: Long,
    val uniqueCode: String,
    val speciesName: String,
    val breed: String,
    val sex: String,
    val ageClass: String,
    val currentWeight: Double,
    val initialWeight: Double,
    val healthState: String,
    val hungerLevel: Int,
    val thirstLevel: Int,
    val productionPurpose: String,
    val daysInSimulation: Int,
    val daysInSickState: Int,
    val daysInCriticalState: Int,
    val currentAreaId: Long,
    val activeDiseaseId: Long?
)

package com.wacner.zoosim.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "experiments")
data class ExperimentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val researcherId: Long,
    val speciesName: String,
    val breed: String,
    val productionPurpose: String,
    val sex: String,
    val ageClass: String,
    val farmSizeHectares: Double,
    val primaryForageType: String,
    val score: Double = 100.0,
    val simulationDay: Int = 1,
    val tickIntervalMinutes: Long = 60,
    val isFinished: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

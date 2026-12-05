package com.wacner.zoosim.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "clinical_records",
    indices = [Index("animalId"), Index("experimentId")]
)
data class ClinicalRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val animalId: Long,
    val experimentId: Long,
    val day: Int,
    val type: String,
    val itemName: String,
    val detail: String,
    val isPreventiveAction: Boolean = false
)

@Entity(
    tableName = "weight_records",
    indices = [Index("animalId"), Index("experimentId")]
)
data class WeightRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val animalId: Long,
    val experimentId: Long,
    val day: Int,
    val weightKg: Double
)

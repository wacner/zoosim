package com.wacner.zoosim.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diseases")
data class DiseaseEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val pathogen: String,
    val speciesNames: List<String>,
    val baseProbabilityPerDay: Double,
    val preventiveDrugIds: List<Long>,
    val curativeDrugIds: List<Long>
)

@Entity(tableName = "drugs")
data class DrugEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val activePrinciple: String,
    val doseDescription: String,
    val routeAndFrequency: String,
    val speciesNames: List<String>,
    val isPreventive: Boolean
)

@Entity(tableName = "feeds")
data class FeedEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val crudeProteinPercent: Double,
    val energyMcalPerKg: Double,
    val dryMatterPercent: Double,
    val isPasture: Boolean
)

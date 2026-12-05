package com.wacner.zoosim.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "areas",
    indices = [Index("experimentId")]
)
data class AreaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val experimentId: Long,
    val name: String,
    val type: String,
    val hectares: Double,
    val capacityAnimals: Int,
    val cleanedAtDay: Int = 1
)

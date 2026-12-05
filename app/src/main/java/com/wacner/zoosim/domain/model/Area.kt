package com.wacner.zoosim.domain.model

data class Area(
    val id: Long = 0,
    val experimentId: Long,
    val name: String,
    val type: AreaType,
    val hectares: Double,
    val capacityAnimals: Int,
    val cleanedAtDay: Int = 1
)

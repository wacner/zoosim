package com.wacner.zoosim.domain.model

data class Experiment(
    val id: Long = 0,
    val researcherId: Long,
    val species: Species,
    val breed: String,
    val productionPurpose: ProductionPurpose,
    val sex: Sex,
    val ageClass: String,
    val farmSizeHectares: Double,
    val primaryForageType: String,
    val score: Double = 100.0,
    val simulationDay: Int = 1,
    val tickIntervalMinutes: Long = 60,
    val isFinished: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

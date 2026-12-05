package com.wacner.zoosim.domain.model

data class Animal(
    val id: Long = 0,
    val experimentId: Long,
    val uniqueCode: String,
    val species: Species,
    val breed: String,
    val sex: Sex,
    val ageClass: String,
    val currentWeight: Double,
    val initialWeight: Double,
    val healthState: HealthState = HealthState.SANO,
    val hungerLevel: Int = 0,
    val thirstLevel: Int = 0,
    val productionPurpose: ProductionPurpose,
    val daysInSimulation: Int = 0,
    val daysInSickState: Int = 0,
    val daysInCriticalState: Int = 0,
    val currentAreaId: Long,
    val activeDiseaseId: Long? = null
)

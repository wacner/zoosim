package com.wacner.zoosim.domain.model

data class Disease(
    val id: Long = 0,
    val name: String,
    val pathogen: String,
    val species: List<Species>,
    val baseProbabilityPerDay: Double,
    val preventiveDrugs: List<Long> = emptyList(),
    val curativeDrugs: List<Long> = emptyList()
)

data class Drug(
    val id: Long = 0,
    val name: String,
    val activePrinciple: String,
    val doseDescription: String,
    val routeAndFrequency: String,
    val species: List<Species>,
    val isPreventive: Boolean
)

data class Feed(
    val id: Long = 0,
    val name: String,
    val category: String,
    val crudeProteinPercent: Double,
    val energyMcalPerKg: Double,
    val dryMatterPercent: Double,
    val isPasture: Boolean
)

data class ClinicalRecord(
    val id: Long = 0,
    val animalId: Long,
    val experimentId: Long,
    val day: Int,
    val type: ClinicalRecordType,
    val itemName: String,
    val detail: String
)

enum class ClinicalRecordType(val label: String) {
    FEEDING("Alimentación"),
    HYDRATION("Hidratación"),
    HEALTH("Sanidad"),
    HANDLING("Manejo Zootécnico")
}

data class WeightRecord(
    val id: Long = 0,
    val animalId: Long,
    val experimentId: Long,
    val day: Int,
    val weightKg: Double
)

data class SimulationMetrics(
    val experimentId: Long,
    val day: Int,
    val score: Double,
    val totalAnimals: Int,
    val healthy: Int,
    val sick: Int,
    val critical: Int,
    val dead: Int,
    val averageWeight: Double,
    val averageDailyGain: Double,
    val totalFeedCost: Double,
    val mortalityRate: Double
)

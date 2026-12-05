package com.wacner.zoosim.data.mapper

import com.wacner.zoosim.data.local.entity.AnimalEntity
import com.wacner.zoosim.data.local.entity.AreaEntity
import com.wacner.zoosim.data.local.entity.ClinicalRecordEntity
import com.wacner.zoosim.data.local.entity.DiseaseEntity
import com.wacner.zoosim.data.local.entity.DrugEntity
import com.wacner.zoosim.data.local.entity.ExperimentEntity
import com.wacner.zoosim.data.local.entity.FeedEntity
import com.wacner.zoosim.data.local.entity.UserEntity
import com.wacner.zoosim.data.local.entity.WeightRecordEntity
import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.Area
import com.wacner.zoosim.domain.model.AreaType
import com.wacner.zoosim.domain.model.ClinicalRecord
import com.wacner.zoosim.domain.model.ClinicalRecordType
import com.wacner.zoosim.domain.model.Disease
import com.wacner.zoosim.domain.model.Drug
import com.wacner.zoosim.domain.model.Experiment
import com.wacner.zoosim.domain.model.Feed
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.domain.model.ProductionPurpose
import com.wacner.zoosim.domain.model.Sex
import com.wacner.zoosim.domain.model.Species
import com.wacner.zoosim.domain.model.User
import com.wacner.zoosim.domain.model.WeightRecord

fun UserEntity.toDomain(): User = User(
    id = id,
    fullName = fullName,
    email = email,
    idCard = idCard,
    phone = phone,
    avatarPath = avatarPath,
    createdAt = createdAt
)

fun User.toEntity(): UserEntity = UserEntity(
    id = id,
    fullName = fullName,
    email = email,
    idCard = idCard,
    phone = phone,
    avatarPath = avatarPath,
    createdAt = createdAt
)

fun ExperimentEntity.toDomain(): Experiment = Experiment(
    id = id,
    researcherId = researcherId,
    species = Species.valueOf(speciesName),
    breed = breed,
    productionPurpose = ProductionPurpose.valueOf(productionPurpose),
    sex = Sex.valueOf(sex),
    ageClass = ageClass,
    farmSizeHectares = farmSizeHectares,
    primaryForageType = primaryForageType,
    score = score,
    simulationDay = simulationDay,
    tickIntervalMinutes = tickIntervalMinutes,
    isFinished = isFinished,
    createdAt = createdAt
)

fun Experiment.toEntity(): ExperimentEntity = ExperimentEntity(
    id = id,
    researcherId = researcherId,
    speciesName = species.name,
    breed = breed,
    productionPurpose = productionPurpose.name,
    sex = sex.name,
    ageClass = ageClass,
    farmSizeHectares = farmSizeHectares,
    primaryForageType = primaryForageType,
    score = score,
    simulationDay = simulationDay,
    tickIntervalMinutes = tickIntervalMinutes,
    isFinished = isFinished,
    createdAt = createdAt
)

fun AreaEntity.toDomain(): Area = Area(
    id = id,
    experimentId = experimentId,
    name = name,
    type = AreaType.valueOf(type),
    hectares = hectares,
    capacityAnimals = capacityAnimals,
    cleanedAtDay = cleanedAtDay
)

fun Area.toEntity(): AreaEntity = AreaEntity(
    id = id,
    experimentId = experimentId,
    name = name,
    type = type.name,
    hectares = hectares,
    capacityAnimals = capacityAnimals,
    cleanedAtDay = cleanedAtDay
)

fun AnimalEntity.toDomain(): Animal = Animal(
    id = id,
    experimentId = experimentId,
    uniqueCode = uniqueCode,
    species = Species.valueOf(speciesName),
    breed = breed,
    sex = Sex.valueOf(sex),
    ageClass = ageClass,
    currentWeight = currentWeight,
    initialWeight = initialWeight,
    healthState = HealthState.valueOf(healthState),
    hungerLevel = hungerLevel,
    thirstLevel = thirstLevel,
    productionPurpose = ProductionPurpose.valueOf(productionPurpose),
    daysInSimulation = daysInSimulation,
    daysInSickState = daysInSickState,
    daysInCriticalState = daysInCriticalState,
    currentAreaId = currentAreaId,
    activeDiseaseId = activeDiseaseId
)

fun Animal.toEntity(): AnimalEntity = AnimalEntity(
    id = id,
    experimentId = experimentId,
    uniqueCode = uniqueCode,
    speciesName = species.name,
    breed = breed,
    sex = sex.name,
    ageClass = ageClass,
    currentWeight = currentWeight,
    initialWeight = initialWeight,
    healthState = healthState.name,
    hungerLevel = hungerLevel,
    thirstLevel = thirstLevel,
    productionPurpose = productionPurpose.name,
    daysInSimulation = daysInSimulation,
    daysInSickState = daysInSickState,
    daysInCriticalState = daysInCriticalState,
    currentAreaId = currentAreaId,
    activeDiseaseId = activeDiseaseId
)

fun DiseaseEntity.toDomain(): Disease = Disease(
    id = id,
    name = name,
    pathogen = pathogen,
    species = speciesNames.map { Species.valueOf(it) },
    baseProbabilityPerDay = baseProbabilityPerDay,
    preventiveDrugs = preventiveDrugIds,
    curativeDrugs = curativeDrugIds
)

fun DrugEntity.toDomain(): Drug = Drug(
    id = id,
    name = name,
    activePrinciple = activePrinciple,
    doseDescription = doseDescription,
    routeAndFrequency = routeAndFrequency,
    species = speciesNames.map { Species.valueOf(it) },
    isPreventive = isPreventive
)

fun FeedEntity.toDomain(): Feed = Feed(
    id = id,
    name = name,
    category = category,
    crudeProteinPercent = crudeProteinPercent,
    energyMcalPerKg = energyMcalPerKg,
    dryMatterPercent = dryMatterPercent,
    isPasture = isPasture
)

fun ClinicalRecordEntity.toDomain(): ClinicalRecord = ClinicalRecord(
    id = id,
    animalId = animalId,
    experimentId = experimentId,
    day = day,
    type = ClinicalRecordType.valueOf(type),
    itemName = itemName,
    detail = detail
)

fun ClinicalRecord.toEntity(isPreventiveAction: Boolean = false): ClinicalRecordEntity =
    ClinicalRecordEntity(
        id = id,
        animalId = animalId,
        experimentId = experimentId,
        day = day,
        type = type.name,
        itemName = itemName,
        detail = detail,
        isPreventiveAction = isPreventiveAction
    )

fun WeightRecordEntity.toDomain(): WeightRecord = WeightRecord(
    id = id,
    animalId = animalId,
    experimentId = experimentId,
    day = day,
    weightKg = weightKg
)

fun WeightRecord.toEntity(): WeightRecordEntity = WeightRecordEntity(
    id = id,
    animalId = animalId,
    experimentId = experimentId,
    day = day,
    weightKg = weightKg
)

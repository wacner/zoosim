package com.wacner.zoosim.fakes

import com.wacner.zoosim.domain.model.Animal
import com.wacner.zoosim.domain.model.Area
import com.wacner.zoosim.domain.model.ClinicalRecord
import com.wacner.zoosim.domain.model.ClinicalRecordType
import com.wacner.zoosim.domain.model.Experiment
import com.wacner.zoosim.domain.model.HealthState
import com.wacner.zoosim.domain.model.User
import com.wacner.zoosim.domain.model.WeightRecord
import com.wacner.zoosim.domain.repository.AnimalRepository
import com.wacner.zoosim.domain.repository.AreaRepository
import com.wacner.zoosim.domain.repository.ClinicalRecordRepository
import com.wacner.zoosim.domain.repository.ExperimentRepository
import com.wacner.zoosim.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeUserRepository : UserRepository {
    val inserted = mutableListOf<User>()
    private val active = MutableStateFlow<User?>(null)

    override fun observeActiveUser(): Flow<User?> = active
    override suspend fun getById(id: Long): User? = inserted.firstOrNull { it.id == id }
    override suspend fun insert(user: User): Long {
        val withId = user.copy(id = (inserted.size + 1).toLong())
        inserted.add(withId)
        active.value = withId
        return withId.id
    }
    override suspend fun update(user: User) {
        val index = inserted.indexOfFirst { it.id == user.id }
        if (index >= 0) inserted[index] = user
        active.value = user
    }
    override suspend fun count(): Int = inserted.size
}

class FakeExperimentRepository : ExperimentRepository {
    val experiments = mutableListOf<Experiment>()
    val updates = mutableListOf<Experiment>()
    private val activeId = MutableStateFlow<Long?>(null)

    override fun observeActiveExperiment(): Flow<Experiment?> =
        activeId.map { id -> experiments.firstOrNull { it.id == id } }

    override suspend fun getActive(): Experiment? =
        activeId.value?.let { id -> experiments.firstOrNull { it.id == id } }

    override suspend fun getById(id: Long): Experiment? =
        experiments.firstOrNull { it.id == id }

    override suspend fun insert(experiment: Experiment): Long {
        val withId = experiment.copy(id = (experiments.size + 1).toLong())
        experiments.add(withId)
        activeId.value = withId.id
        return withId.id
    }
    override suspend fun update(experiment: Experiment) {
        val index = experiments.indexOfFirst { it.id == experiment.id }
        if (index >= 0) experiments[index] = experiment
        updates.add(experiment)
    }
}

class FakeAreaRepository : AreaRepository {
    val areas = mutableListOf<Area>()
    var nextId = 1L

    override fun observeByExperiment(experimentId: Long): Flow<List<Area>> =
        MutableStateFlow(areas.filter { it.experimentId == experimentId })

    override suspend fun getByExperiment(experimentId: Long): List<Area> =
        areas.filter { it.experimentId == experimentId }

    override suspend fun getById(id: Long): Area? = areas.firstOrNull { it.id == id }

    override suspend fun insertAll(newAreas: List<Area>): List<Long> =
        newAreas.map { area ->
            val id = nextId++
            areas.add(area.copy(id = id))
            id
        }

    override suspend fun update(area: Area) {
        val index = areas.indexOfFirst { it.id == area.id }
        if (index >= 0) areas[index] = area
    }
}

class FakeAnimalRepository : AnimalRepository {
    val animals = mutableListOf<Animal>()
    val updatedAnimals = mutableListOf<Animal>()
    var nextId = 1L

    override fun observeByExperiment(experimentId: Long): Flow<List<Animal>> =
        MutableStateFlow(animals.filter { it.experimentId == experimentId })

    override fun observeByArea(areaId: Long): Flow<List<Animal>> =
        MutableStateFlow(animals.filter { it.currentAreaId == areaId })

    override fun observeById(animalId: Long): Flow<Animal?> =
        MutableStateFlow(animals.firstOrNull { it.id == animalId })

    override suspend fun getByExperiment(experimentId: Long): List<Animal> =
        animals.filter { it.experimentId == experimentId }

    override suspend fun getAliveByExperiment(experimentId: Long): List<Animal> =
        animals.filter { it.experimentId == experimentId && it.healthState.isAlive }

    override suspend fun getById(animalId: Long): Animal? =
        animals.firstOrNull { it.id == animalId }

    override suspend fun insertAll(newAnimals: List<Animal>): List<Long> =
        newAnimals.map { animal ->
            val id = nextId++
            animals.add(animal.copy(id = id))
            id
        }

    override suspend fun updateAll(toUpdate: List<Animal>) {
        updatedAnimals.addAll(toUpdate)
        toUpdate.forEach { animal ->
            val index = animals.indexOfFirst { it.id == animal.id }
            if (index >= 0) animals[index] = animal
        }
    }

    override suspend fun countByState(experimentId: Long, state: HealthState): Int =
        animals.count { it.experimentId == experimentId && it.healthState == state }
}

class FakeClinicalRecordRepository : ClinicalRecordRepository {
    val records = mutableListOf<ClinicalRecord>()
    val weightRecords = mutableListOf<WeightRecord>()

    override fun observeByAnimal(animalId: Long): Flow<List<ClinicalRecord>> =
        MutableStateFlow(records.filter { it.animalId == animalId })

    override suspend fun insert(record: ClinicalRecord): Long {
        val withId = record.copy(id = (records.size + 1).toLong())
        records.add(withId)
        return withId.id
    }

    override suspend fun insertAll(newRecords: List<ClinicalRecord>) {
        newRecords.forEach { insert(it) }
    }

    override suspend fun lastFeedingItem(animalId: Long): String? =
        records.filter { it.animalId == animalId && it.type == ClinicalRecordType.FEEDING }
            .maxByOrNull { it.day }?.itemName

    override suspend fun countFeedings(experimentId: Long): Int =
        records.count { it.experimentId == experimentId && it.type == ClinicalRecordType.FEEDING }

    override suspend fun insertWeightRecord(record: WeightRecord) {
        weightRecords.add(record)
    }

    override suspend fun insertWeightRecords(newRecords: List<WeightRecord>) {
        weightRecords.addAll(newRecords)
    }

    override fun observeWeightsByAnimal(animalId: Long): Flow<List<WeightRecord>> =
        MutableStateFlow(weightRecords.filter { it.animalId == animalId })

    override suspend fun protectedAnimalIds(experimentId: Long, currentDay: Int): Set<Long> =
        records.filter {
            it.experimentId == experimentId &&
                it.type == ClinicalRecordType.HEALTH &&
                currentDay - it.day < 30
        }.map { it.animalId }.toSet()

    override suspend fun getForAnimal(animalId: Long): List<ClinicalRecord> =
        records.filter { it.animalId == animalId }
}

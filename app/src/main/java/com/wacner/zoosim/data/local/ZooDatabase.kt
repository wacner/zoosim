package com.wacner.zoosim.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.wacner.zoosim.data.local.converters.ListConverters
import com.wacner.zoosim.data.local.dao.AnimalDao
import com.wacner.zoosim.data.local.dao.AreaDao
import com.wacner.zoosim.data.local.dao.CatalogDao
import com.wacner.zoosim.data.local.dao.ClinicalRecordDao
import com.wacner.zoosim.data.local.dao.ExperimentDao
import com.wacner.zoosim.data.local.dao.UserDao
import com.wacner.zoosim.data.local.entity.AnimalEntity
import com.wacner.zoosim.data.local.entity.AreaEntity
import com.wacner.zoosim.data.local.entity.ClinicalRecordEntity
import com.wacner.zoosim.data.local.entity.DiseaseEntity
import com.wacner.zoosim.data.local.entity.DrugEntity
import com.wacner.zoosim.data.local.entity.ExperimentEntity
import com.wacner.zoosim.data.local.entity.FeedEntity
import com.wacner.zoosim.data.local.entity.UserEntity
import com.wacner.zoosim.data.local.entity.WeightRecordEntity

@Database(
    entities = [
        UserEntity::class,
        ExperimentEntity::class,
        AreaEntity::class,
        AnimalEntity::class,
        DiseaseEntity::class,
        DrugEntity::class,
        FeedEntity::class,
        ClinicalRecordEntity::class,
        WeightRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(ListConverters::class)
abstract class ZooDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun experimentDao(): ExperimentDao
    abstract fun areaDao(): AreaDao
    abstract fun animalDao(): AnimalDao
    abstract fun catalogDao(): CatalogDao
    abstract fun clinicalRecordDao(): ClinicalRecordDao

    companion object {
        const val DATABASE_NAME = "zoosim.db"
    }
}

package com.wacner.zoosim.di

import android.content.Context
import androidx.room.Room
import com.wacner.zoosim.data.local.ZooDatabase
import com.wacner.zoosim.data.local.dao.AnimalDao
import com.wacner.zoosim.data.local.dao.AreaDao
import com.wacner.zoosim.data.local.dao.CatalogDao
import com.wacner.zoosim.data.local.dao.ClinicalRecordDao
import com.wacner.zoosim.data.local.dao.ExperimentDao
import com.wacner.zoosim.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ZooDatabase =
        Room.databaseBuilder(context, ZooDatabase::class.java, ZooDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideUserDao(database: ZooDatabase): UserDao = database.userDao()

    @Provides
    fun provideExperimentDao(database: ZooDatabase): ExperimentDao = database.experimentDao()

    @Provides
    fun provideAreaDao(database: ZooDatabase): AreaDao = database.areaDao()

    @Provides
    fun provideAnimalDao(database: ZooDatabase): AnimalDao = database.animalDao()

    @Provides
    fun provideCatalogDao(database: ZooDatabase): CatalogDao = database.catalogDao()

    @Provides
    fun provideClinicalRecordDao(database: ZooDatabase): ClinicalRecordDao =
        database.clinicalRecordDao()
}

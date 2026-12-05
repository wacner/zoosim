package com.wacner.zoosim.di

import com.wacner.zoosim.data.repository.AnimalRepositoryImpl
import com.wacner.zoosim.data.repository.AreaRepositoryImpl
import com.wacner.zoosim.data.repository.CatalogRepositoryImpl
import com.wacner.zoosim.data.repository.ClinicalRecordRepositoryImpl
import com.wacner.zoosim.data.repository.ExperimentRepositoryImpl
import com.wacner.zoosim.data.repository.UserRepositoryImpl
import com.wacner.zoosim.domain.repository.AnimalRepository
import com.wacner.zoosim.domain.repository.AreaRepository
import com.wacner.zoosim.domain.repository.CatalogRepository
import com.wacner.zoosim.domain.repository.ClinicalRecordRepository
import com.wacner.zoosim.domain.repository.ExperimentRepository
import com.wacner.zoosim.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindExperimentRepository(impl: ExperimentRepositoryImpl): ExperimentRepository

    @Binds
    @Singleton
    abstract fun bindAreaRepository(impl: AreaRepositoryImpl): AreaRepository

    @Binds
    @Singleton
    abstract fun bindAnimalRepository(impl: AnimalRepositoryImpl): AnimalRepository

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindClinicalRecordRepository(
        impl: ClinicalRecordRepositoryImpl
    ): ClinicalRecordRepository
}

package com.medicineai.ad.data

import com.medicineai.ad.domain.AdRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AdDataModule {

    @Binds
    abstract fun bindAdRepository(impl: AdRepositoryImpl): AdRepository
}
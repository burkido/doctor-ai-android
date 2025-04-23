package com.medicineai.help.data.di

import com.medicineai.help.data.HelpRepositoryImpl
import com.medicineai.help.domain.HelpRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class HelpDataModule {

    @Binds
    abstract fun bindHelpRepository(impl: HelpRepositoryImpl): HelpRepository
}
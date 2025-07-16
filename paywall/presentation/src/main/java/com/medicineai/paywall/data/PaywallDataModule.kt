package com.medicineai.paywall.data

import com.medicineai.paywall.domain.PaywallRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class PaywallDataModule {

    @Binds
    abstract fun bindPaywallRepository(impl: PaywallRepositoryImpl): PaywallRepository
}
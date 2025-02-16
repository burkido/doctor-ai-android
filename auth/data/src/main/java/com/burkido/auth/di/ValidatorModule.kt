package com.burkido.auth.di

import com.burkido.auth.data.EmailPatternValidator
import com.burkido.auth.domain.PatternValidator
import com.burkido.auth.domain.UserDataValidator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object ValidationModule {

    @Provides
    fun providePatternValidator(): PatternValidator = EmailPatternValidator()

    @Provides
    fun provideUserDataValidator(patternValidator: PatternValidator): UserDataValidator =
        UserDataValidator(patternValidator)
}
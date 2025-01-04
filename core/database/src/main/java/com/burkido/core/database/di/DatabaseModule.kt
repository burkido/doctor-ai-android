package com.burkido.core.database.di

import android.content.Context
import androidx.room.Room
import com.burkido.core.database.MedicineAIDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MedicineAIDatabase {
        return Room.databaseBuilder(
            context,
            MedicineAIDatabase::class.java,
            "medicine-ai-database"
        ).build()
    }
}
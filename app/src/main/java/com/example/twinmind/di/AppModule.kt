package com.example.twinmind.di

import android.content.Context
import androidx.work.WorkManager
import com.example.twinmind.data.AppDatabase
import com.example.twinmind.data.RecordingRepository
import com.example.twinmind.repository.MockSummaryApi
import com.example.twinmind.repository.MockTranscriptionApi
import com.example.twinmind.repository.SummaryApi
import com.example.twinmind.repository.TranscriptionApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun provideTranscriptionApi(): TranscriptionApi = MockTranscriptionApi()

    @Provides @Singleton
    fun provideSummaryApi(): SummaryApi = MockSummaryApi()

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager {
        return WorkManager.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideRepository(db: AppDatabase): RecordingRepository =
        RecordingRepository(db)
}
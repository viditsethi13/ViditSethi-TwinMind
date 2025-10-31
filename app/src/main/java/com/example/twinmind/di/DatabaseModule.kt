package com.example.twinmind.di

import android.content.Context
import androidx.room.Room
import com.example.twinmind.data.AppDatabase
import com.example.twinmind.data.ChunkDao
import com.example.twinmind.data.SessionDao
import com.example.twinmind.data.SummaryDao
import com.example.twinmind.data.TranscriptDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * The single source for providing the AppDatabase instance.
     * Uses @ApplicationContext to safely get the context.
     */
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "twinmind_db"
        ).fallbackToDestructiveMigration().build()
    }

    /**
     * Provides the SessionDao from the database instance.
     */
    @Provides
    @Singleton
    fun provideSessionDao(db: AppDatabase): SessionDao = db.sessionDao()

    /**
     * Provides the ChunkDao from the database instance.
     */
    @Provides
    @Singleton
    fun provideChunkDao(db: AppDatabase): ChunkDao = db.chunkDao()

    /**
     * Provides the TranscriptDao from the database instance.
     */
    @Provides
    @Singleton
    fun provideTranscriptDao(db: AppDatabase): TranscriptDao = db.transcriptDao()

    @Provides
    fun provideSummaryDao(appDatabase: AppDatabase): SummaryDao {
        return appDatabase.summaryDao()
    }
}

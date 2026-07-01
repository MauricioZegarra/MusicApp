package com.musicapp.android.di

import com.musicapp.core.data.audio.AudioPeakAnalyzer
import com.musicapp.core.data.local.dao.PlaylistDao
import com.musicapp.core.data.local.dao.SongDao
import com.musicapp.core.data.repository.FolderRepositoryImpl
import com.musicapp.core.data.repository.NormalizationRepositoryImpl
import com.musicapp.core.data.repository.PlaylistRepositoryImpl
import com.musicapp.core.data.repository.QueueRepositoryImpl
import com.musicapp.core.data.repository.SongRepositoryImpl
import com.musicapp.core.data.repository.SyncRepositoryImpl
import com.musicapp.core.data.source.LocalMediaScanner
import com.musicapp.core.domain.repository.FolderRepository
import com.musicapp.core.domain.repository.NormalizationRepository
import com.musicapp.core.domain.repository.PlaylistRepository
import com.musicapp.core.domain.repository.QueueRepository
import com.musicapp.core.domain.repository.SongRepository
import com.musicapp.core.domain.repository.SyncRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideSongRepository(songDao: SongDao): SongRepository =
        SongRepositoryImpl(songDao)

    @Provides
    @Singleton
    fun providePlaylistRepository(playlistDao: PlaylistDao): PlaylistRepository =
        PlaylistRepositoryImpl(playlistDao)

    @Provides
    @Singleton
    fun provideQueueRepository(): QueueRepository =
        QueueRepositoryImpl()

    @Provides
    @Singleton
    fun provideFolderRepository(
        songDao: SongDao,
        localMediaScanner: LocalMediaScanner
    ): FolderRepository = FolderRepositoryImpl(songDao, localMediaScanner)

    @Provides
    @Singleton
    fun provideNormalizationRepository(
        audioPeakAnalyzer: AudioPeakAnalyzer
    ): NormalizationRepository = NormalizationRepositoryImpl(audioPeakAnalyzer)

    @Provides
    @Singleton
    fun provideSyncRepository(
        firestore: FirebaseFirestore,
        firebaseAuth: FirebaseAuth
    ): SyncRepository = SyncRepositoryImpl(firestore, firebaseAuth)
}

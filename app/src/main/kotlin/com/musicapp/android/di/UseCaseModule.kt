package com.musicapp.android.di

import com.musicapp.core.domain.repository.FolderRepository
import com.musicapp.core.domain.repository.NormalizationRepository
import com.musicapp.core.domain.repository.PlaylistRepository
import com.musicapp.core.domain.repository.QueueRepository
import com.musicapp.core.domain.repository.SongRepository
import com.musicapp.core.domain.repository.SyncRepository
import com.musicapp.core.domain.usecase.library.ScanLibraryUseCase
import com.musicapp.core.domain.usecase.library.SearchSongsUseCase
import com.musicapp.core.domain.usecase.normalization.NormalizePlaylistUseCase
import com.musicapp.core.domain.usecase.playlist.ConvertPlaylistOriginUseCase
import com.musicapp.core.domain.usecase.playlist.CreatePlaylistUseCase
import com.musicapp.core.domain.usecase.queue.AdvanceQueueUseCase
import com.musicapp.core.domain.usecase.queue.BuildQueueUseCase
import com.musicapp.core.domain.usecase.sync.SyncPlaylistsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideScanLibraryUseCase(
        folderRepository: FolderRepository,
        songRepository: SongRepository
    ): ScanLibraryUseCase = ScanLibraryUseCase(folderRepository, songRepository)

    @Provides
    fun provideSearchSongsUseCase(
        songRepository: SongRepository
    ): SearchSongsUseCase = SearchSongsUseCase(songRepository)

    @Provides
    fun provideBuildQueueUseCase(
        queueRepository: QueueRepository
    ): BuildQueueUseCase = BuildQueueUseCase(queueRepository)

    @Provides
    fun provideAdvanceQueueUseCase(
        queueRepository: QueueRepository
    ): AdvanceQueueUseCase = AdvanceQueueUseCase(queueRepository)

    @Provides
    fun provideCreatePlaylistUseCase(
        playlistRepository: PlaylistRepository
    ): CreatePlaylistUseCase = CreatePlaylistUseCase(playlistRepository)

    @Provides
    fun provideConvertPlaylistOriginUseCase(
        playlistRepository: PlaylistRepository,
        syncRepository: SyncRepository
    ): ConvertPlaylistOriginUseCase = ConvertPlaylistOriginUseCase(playlistRepository, syncRepository)

    @Provides
    fun provideNormalizePlaylistUseCase(
        playlistRepository: PlaylistRepository,
        songRepository: SongRepository,
        normalizationRepository: NormalizationRepository
    ): NormalizePlaylistUseCase = NormalizePlaylistUseCase(playlistRepository, songRepository, normalizationRepository)

    @Provides
    fun provideSyncPlaylistsUseCase(
        syncRepository: SyncRepository,
        playlistRepository: PlaylistRepository
    ): SyncPlaylistsUseCase = SyncPlaylistsUseCase(syncRepository, playlistRepository)
}

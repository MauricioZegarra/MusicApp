package com.musicapp.android.di

import android.content.Context
import com.musicapp.core.domain.repository.QueueRepository
import com.musicapp.core.domain.repository.SongRepository
import com.musicapp.core.domain.usecase.queue.AdvanceQueueUseCase
import com.musicapp.core.domain.usecase.queue.BuildQueueUseCase
import com.musicapp.feature.player.AutoTrackCallback
import com.musicapp.feature.player.ExoPlaybackEngine
import com.musicapp.feature.player.GainResolver
import com.musicapp.feature.player.PlaybackEngine
import com.musicapp.feature.player.PlayerController
import com.musicapp.feature.playlist.AutoPlaylistManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PlayerModule {

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Main)

    @Provides
    @Singleton
    fun providePlaybackEngine(@ApplicationContext context: Context): PlaybackEngine =
        ExoPlaybackEngine(context)

    @Provides
    @Singleton
    fun provideGainResolver(): GainResolver = GainResolver()

    @Provides
    @Singleton
    fun provideAutoTrackCallback(
        autoPlaylistManager: AutoPlaylistManager
    ): AutoTrackCallback = object : AutoTrackCallback {
        override suspend fun onTrackChanged(songId: String) {
            autoPlaylistManager.registerPlayback(songId)
        }
    }

    @Provides
    @Singleton
    fun providePlayerController(
        playbackEngine: PlaybackEngine,
        queueRepository: QueueRepository,
        songRepository: SongRepository,
        buildQueueUseCase: BuildQueueUseCase,
        advanceQueueUseCase: AdvanceQueueUseCase,
        gainResolver: GainResolver,
        autoTrackCallback: AutoTrackCallback,
        scope: CoroutineScope
    ): PlayerController = PlayerController(
        playbackEngine = playbackEngine,
        queueRepository = queueRepository,
        songRepository = songRepository,
        buildQueueUseCase = buildQueueUseCase,
        advanceQueueUseCase = advanceQueueUseCase,
        scope = scope,
        gainProvider = gainResolver,
        autoTrackCallback = autoTrackCallback
    )
}
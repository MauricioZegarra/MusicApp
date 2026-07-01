package com.musicapp.android.di

import android.content.Context
import com.musicapp.core.data.audio.AudioPeakAnalyzer
import com.musicapp.core.data.audio.CompressedPeakAnalyzer
import com.musicapp.core.data.source.AndroidMediaScanner
import com.musicapp.core.data.source.LocalMediaScanner
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ScannerModule {

    @Provides
    @Singleton
    fun provideLocalMediaScanner(@ApplicationContext context: Context): LocalMediaScanner =
        AndroidMediaScanner(context)

    @Provides
    @Singleton
    fun provideAudioPeakAnalyzer(): AudioPeakAnalyzer = CompressedPeakAnalyzer()
}

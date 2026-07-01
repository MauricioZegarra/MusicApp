package com.musicapp.android.di

import com.musicapp.feature.library.index.FolderIndex
import com.musicapp.feature.library.index.SongSearchIndex
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LibraryModule {

    @Provides
    @Singleton
    fun provideSongSearchIndex(): SongSearchIndex = SongSearchIndex()

    @Provides
    @Singleton
    fun provideFolderIndex(): FolderIndex = FolderIndex()
}

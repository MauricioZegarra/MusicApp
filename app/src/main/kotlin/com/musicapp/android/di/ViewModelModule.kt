package com.musicapp.android.di

import com.musicapp.core.domain.repository.SongRepository
import com.musicapp.feature.metadata.MetadataRepository
import com.musicapp.feature.metadata.MetadataRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
object ViewModelModule {

    @Provides
    @ViewModelScoped
    fun provideMetadataRepository(songRepository: SongRepository): MetadataRepository =
        MetadataRepositoryImpl(songRepository)
}
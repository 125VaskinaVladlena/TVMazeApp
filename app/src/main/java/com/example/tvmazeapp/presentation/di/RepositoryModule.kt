package com.example.tvmazeapp.presentation.di

import com.example.tvmazeapp.data.repository.SearchHistoryRepositoryImpl
import com.example.tvmazeapp.data.repository.ShowRepositoryImpl
import com.example.tvmazeapp.domain.repository.SearchHistoryRepository
import com.example.tvmazeapp.domain.repository.ShowRepository
import com.example.tvmazeapp.util.AndroidNetworkMonitor
import com.example.tvmazeapp.util.NetworkMonitor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindShowRepository(impl: ShowRepositoryImpl): ShowRepository

    @Binds
    @Singleton
    abstract fun bindSearchHistoryRepository(impl: SearchHistoryRepositoryImpl): SearchHistoryRepository

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(impl: AndroidNetworkMonitor): NetworkMonitor
}

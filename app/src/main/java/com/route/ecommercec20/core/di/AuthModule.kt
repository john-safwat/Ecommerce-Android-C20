package com.route.ecommercec20.core.di

import com.route.ecommercec20.features.auth.data.datasource.api.AuthApiClient
import com.route.ecommercec20.features.auth.data.datasource.local_datasource.AuthLocalDatasource
import com.route.ecommercec20.features.auth.data.datasource.local_datasource.AuthLocalDatasourceImpl
import com.route.ecommercec20.features.auth.data.repo.AuthRepoImpl
import com.route.ecommercec20.features.auth.domain.repo.AuthRepo
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    @Binds
    abstract fun bindAuthRepo(repoImpl: AuthRepoImpl): AuthRepo

    @Binds
    abstract fun bindAuthLocalDatasource(localDatasourceImpl: AuthLocalDatasourceImpl): AuthLocalDatasource

    companion object {
        @Provides
        fun provideApiClient(retrofit: Retrofit): AuthApiClient {
            return retrofit.create(AuthApiClient::class.java)
        }
    }
}
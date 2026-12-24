package com.route.ecommercec20.core.di

import com.route.ecommercec20.features.commerce.data.datasource.api.CommerceApiClient
import com.route.ecommercec20.features.commerce.data.repo.CommerceRepoImpl
import com.route.ecommercec20.features.commerce.domain.repo.CommerceRepo
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class CommerceModule {

    @Binds
    abstract fun bindCommerceRepo(commerceRepoImpl: CommerceRepoImpl): CommerceRepo

    companion object {
        @Provides
        fun provideCommerceApi(retrofit: Retrofit): CommerceApiClient =
            retrofit.create(CommerceApiClient::class.java)
    }

}
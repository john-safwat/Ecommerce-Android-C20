package com.route.ecommercec20.core.di

import com.route.ecommercec20.features.order.data.datasource.api.OrderApiClient
import com.route.ecommercec20.features.order.data.repo.OrdersRepoImpl
import com.route.ecommercec20.features.order.domain.repo.OrdersRepo
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class OrderModule {
    companion object {
        @Provides
        fun getOrdersApiClient(retrofit: Retrofit): OrderApiClient =
            retrofit.create(OrderApiClient::class.java)
    }

    @Binds
    abstract fun bindOrdersRepo(ordersRepoImpl: OrdersRepoImpl): OrdersRepo
}
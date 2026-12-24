package com.route.ecommercec20.features.commerce.data.datasource.api

import com.route.ecommercec20.features.commerce.data.models.ProductDetailsResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface CommerceApiClient {

    @GET("/api/v1/products/{productId}")
    suspend fun getProductDetails(@Path("productId") productId: String): ProductDetailsResponse
}

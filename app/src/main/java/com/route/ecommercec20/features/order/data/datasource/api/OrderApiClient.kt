package com.route.ecommercec20.features.order.data.datasource.api

import com.route.ecommercec20.features.order.data.models.AddToCartRequest
import com.route.ecommercec20.features.order.data.models.CartResponse
import com.route.ecommercec20.features.order.data.models.UpdateCartRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface OrderApiClient {

    @GET("/api/v2/cart")
    suspend fun getAllProducts(): CartResponse

    @POST("/api/v2/cart")
    suspend fun addProductToCart(@Body addToCartRequest: AddToCartRequest): CartResponse


    @PUT("/api/v2/cart/{id}")
    suspend fun updateProductInCart(
        @Body updateCartRequest: UpdateCartRequest,
        @Path("id") id: String
    ): CartResponse

    @DELETE("/api/v2/cart/{id}")
    suspend fun deleteProductFromCart(
        @Path("id") id: String
    ): CartResponse
}
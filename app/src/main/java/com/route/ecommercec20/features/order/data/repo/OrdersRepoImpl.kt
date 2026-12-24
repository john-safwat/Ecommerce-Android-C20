package com.route.ecommercec20.features.order.data.repo

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.core.network.safeCall
import com.route.ecommercec20.features.order.data.datasource.api.OrderApiClient
import com.route.ecommercec20.features.order.data.mapper.toCartItems
import com.route.ecommercec20.features.order.data.models.AddToCartRequest
import com.route.ecommercec20.features.order.data.models.UpdateCartRequest
import com.route.ecommercec20.features.order.domain.entity.CartItem
import com.route.ecommercec20.features.order.domain.repo.OrdersRepo
import javax.inject.Inject

class OrdersRepoImpl @Inject constructor(val ordersApiClient: OrderApiClient) : OrdersRepo {
    override suspend fun getCart(): Results<List<CartItem>> = safeCall {
        val response = ordersApiClient.getAllProducts()
        Results.Success(response.toCartItems())
    }

    override suspend fun addToCart(id: String): Results<List<CartItem>> = safeCall {
        val response = ordersApiClient.addProductToCart(
            AddToCartRequest(
                id
            )
        )
        Results.Success(response.toCartItems())
    }

    override suspend fun removeFromCart(id: String): Results<List<CartItem>> = safeCall {
        val response = ordersApiClient.deleteProductFromCart(id)
        Results.Success(response.toCartItems())
    }

    override suspend fun updateCart(
        id: String,
        count: Int
    ): Results<List<CartItem>> = safeCall {
        val response = ordersApiClient.updateProductInCart(
            UpdateCartRequest(count),
            id
        )
        Results.Success(response.toCartItems())
    }
}
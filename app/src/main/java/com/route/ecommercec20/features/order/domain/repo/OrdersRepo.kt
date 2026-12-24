package com.route.ecommercec20.features.order.domain.repo

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.order.domain.entity.CartItem

interface OrdersRepo {

    suspend fun getCart(): Results<List<CartItem>>
    suspend fun addToCart(id: String): Results<List<CartItem>>
    suspend fun removeFromCart(id: String): Results<List<CartItem>>
    suspend fun updateCart(id: String, count: Int): Results<List<CartItem>>

}
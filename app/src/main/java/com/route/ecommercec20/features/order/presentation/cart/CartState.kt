package com.route.ecommercec20.features.order.presentation.cart

import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.features.order.domain.entity.CartItem

data class CartState(
    val cart: Map<String, CartItem> = emptyMap(),
    val cartStatus: Resources<List<CartItem>> = Resources.Initial(),
    val pendingProductIds: Set<String> = emptySet(),
) {
    val totalItemCount: Int
        get() = cart.values.sumOf { it.count }

    val totalPrice: Double
        get() = cart.values.sumOf { it.price * it.count }
}

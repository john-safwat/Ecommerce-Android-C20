package com.route.ecommercec20.features.order.domain.use_case

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.order.domain.entity.CartItem
import com.route.ecommercec20.features.order.domain.repo.OrdersRepo
import javax.inject.Inject

class RemoveFromCartUseCase @Inject constructor(
    private val ordersRepo: OrdersRepo,
) {
    suspend operator fun invoke(id: String): Results<List<CartItem>> {
        return ordersRepo.removeFromCart(id)
    }
}

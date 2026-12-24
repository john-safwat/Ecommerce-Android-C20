package com.route.ecommercec20.features.order.domain.use_case

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.order.domain.entity.CartItem
import com.route.ecommercec20.features.order.domain.repo.OrdersRepo
import javax.inject.Inject

class GetCartUseCase @Inject constructor(
    private val ordersRepo: OrdersRepo,
) {
    suspend operator fun invoke(): Results<List<CartItem>> {
        return ordersRepo.getCart()
    }
}

package com.route.ecommercec20.features.order.presentation.cart

import com.route.ecommercec20.core.network.AppError

sealed interface CartActions {
    data object GetCartAction : CartActions
    data class AddToCartAction(val id: String, val unitPrice: Double = 0.0) : CartActions
    data class RemoveFromCartAction(val id: String) : CartActions
    data class UpdateCartAction(val id: String, val count: Int) : CartActions
}

sealed interface CartUIEvents {
    data class ShowErrorMessage(val error: AppError) : CartUIEvents
    data object SessionExpiredEvent : CartUIEvents
}

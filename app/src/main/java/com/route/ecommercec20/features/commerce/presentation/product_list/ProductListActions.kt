package com.route.ecommercec20.features.commerce.presentation.product_list

import androidx.annotation.StringRes
import com.route.ecommercec20.features.commerce.domain.enitites.Product

sealed interface ProductListActions {
    data object LoadProductsAction : ProductListActions
    data object RetryAction : ProductListActions
    data object LoadNextPageAction : ProductListActions
    data object FallbackToCategoryAction : ProductListActions
    data class UpdateSearchQueryAction(val query: String) : ProductListActions
    data class ClickProductAction(val product: Product) : ProductListActions
    data class ToggleFavoriteAction(val product: Product) : ProductListActions
    data class AddToCartAction(val product: Product) : ProductListActions
    data object ClickCartAction : ProductListActions
    data object ClickBackAction : ProductListActions
}

sealed interface ProductListUIEvents {
    data object NavigateBackEvent : ProductListUIEvents
    data class NavigateToProductDetailsEvent(val productId: String) : ProductListUIEvents
    data object NavigateToCartEvent : ProductListUIEvents
    data class ShowMessageEvent(@param:StringRes val messageResId: Int) : ProductListUIEvents
}

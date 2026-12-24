package com.route.ecommercec20.features.commerce.presentation.product_details

import androidx.annotation.StringRes
import com.route.ecommercec20.core.network.AppError

sealed interface ProductDetailsActions {
    data object RetryLoadProductAction : ProductDetailsActions
    data object IncrementQuantityAction : ProductDetailsActions
    data object DecrementQuantityAction : ProductDetailsActions
    data object ToggleDescriptionAction : ProductDetailsActions
    data object ToggleWishlistAction : ProductDetailsActions
    data object AddToCartAction : ProductDetailsActions
    data object NavigateBackAction : ProductDetailsActions
    data object ClickSearchAction : ProductDetailsActions
    data object ClickCartAction : ProductDetailsActions
}

sealed interface ProductDetailsUIEvents {
    data object NavigateBackEvent : ProductDetailsUIEvents
    data object NavigateToSearchEvent : ProductDetailsUIEvents
    data object NavigateToCartEvent : ProductDetailsUIEvents
    data class ShowMessageEvent(@param:StringRes val messageResId: Int) : ProductDetailsUIEvents
    data class ShowErrorEvent(val error: AppError) : ProductDetailsUIEvents
}

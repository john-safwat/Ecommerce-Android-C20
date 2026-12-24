package com.route.ecommercec20.features.commerce.presentation.product_details

import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.features.commerce.domain.enitites.Product

data class ProductDetailsState(
    val product: Resources<Product> = Resources.Initial(),
    val isWishlisted: Boolean = false,
    val quantity: Int = 1,
    val isDescriptionExpanded: Boolean = false,
    val addToCartStatus: Resources<Unit> = Resources.Initial(),
) {
    private val currentProduct: Product?
        get() = product.data

    val maxQuantity: Int
        get() = currentProduct?.quantityInStock?.coerceAtLeast(1) ?: 1

    val totalPrice: Double
        get() = (currentProduct?.effectivePrice ?: 0.0) * quantity

    val canDecrement: Boolean
        get() = (currentProduct?.isInStock == true) && quantity > 1

    val canIncrement: Boolean
        get() = (currentProduct?.isInStock == true) && quantity < maxQuantity
}

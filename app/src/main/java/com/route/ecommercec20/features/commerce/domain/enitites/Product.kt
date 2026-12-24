package com.route.ecommercec20.features.commerce.domain.enitites

data class Product(
    val id: String,
    val name: String,
    val image: String,
    val price: Double,
    val priceAfterDiscount: Double,
    val rating: Double,
    val description: String = "",
    val images: List<String> = emptyList(),
    val ratingsQuantity: Int = 0,
    val sold: Long = 0L,
    val quantityInStock: Int = 0,
    val categoryName: String = "",
    val brandName: String = "",
) {
    val hasDiscount: Boolean
        get() = priceAfterDiscount > 0.0 && priceAfterDiscount < price

    val effectivePrice: Double
        get() = if (hasDiscount) priceAfterDiscount else price

    val isInStock: Boolean
        get() = quantityInStock > 0
}
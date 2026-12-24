package com.route.ecommercec20.features.commerce.domain.enitites

data class PaginatedProducts(
    val products: List<Product>,
    val currentPage: Int,
    val numberOfPages: Int,
    val nextPage: Int?,
) {
    val hasNextPage: Boolean
        get() = nextPage != null && currentPage < numberOfPages
}

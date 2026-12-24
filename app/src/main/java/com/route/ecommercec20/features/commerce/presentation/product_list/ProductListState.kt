package com.route.ecommercec20.features.commerce.presentation.product_list

import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.core.network.AppError
import com.route.ecommercec20.features.commerce.domain.enitites.Product

data class ProductListState(
    val title: String = "",
    val categoryId: String? = null,
    val subCategoryId: String? = null,
    val isShowingCategoryFallback: Boolean = false,
    val products: Resources<List<Product>> = Resources.Initial(),
    val searchQuery: String = "",
    val favoriteProductIds: Set<String> = emptySet(),
    val currentPage: Int = 1,
    val hasNextPage: Boolean = false,
    val isLoadingMore: Boolean = false,
    val loadMoreError: AppError? = null,
) {
    val canFallbackToCategory: Boolean
        get() = !subCategoryId.isNullOrBlank() &&
            !categoryId.isNullOrBlank() &&
            !isShowingCategoryFallback

    val filteredProducts: List<Product>
        get() {
            val loaded = products.data.orEmpty()
            val query = searchQuery.trim()
            if (query.isEmpty()) return loaded
            return loaded.filter { product ->
                product.name.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true)
            }
        }
}

package com.route.ecommercec20.features.commerce.domain.repo

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.commerce.domain.enitites.Category
import com.route.ecommercec20.features.commerce.domain.enitites.PaginatedProducts
import com.route.ecommercec20.features.commerce.domain.enitites.Product
import com.route.ecommercec20.features.commerce.domain.enitites.SubCategory

interface CommerceRepo {

    suspend fun getBanners(): Results<List<Int>>
    suspend fun getCategories(): Results<List<Category>>
    suspend fun getSubCategories(categoryId: String): Results<List<SubCategory>>
    suspend fun getProducts(category: String): Results<List<Product>>
    suspend fun getProductsPage(
        categoryId: String? = null,
        subCategoryId: String? = null,
        page: Int = 1,
        limit: Int = DEFAULT_PRODUCTS_PAGE_LIMIT,
    ): Results<PaginatedProducts>
    suspend fun getProductDetails(productId: String): Results<Product>

    companion object {
        const val DEFAULT_PRODUCTS_PAGE_LIMIT = 40
    }
}
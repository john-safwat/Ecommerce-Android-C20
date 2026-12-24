package com.route.ecommercec20.features.commerce.domain.use_case

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.commerce.domain.enitites.PaginatedProducts
import com.route.ecommercec20.features.commerce.domain.repo.CommerceRepo
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val repo: CommerceRepo,
) {
    suspend operator fun invoke(
        categoryId: String? = null,
        subCategoryId: String? = null,
        page: Int = 1,
        limit: Int = CommerceRepo.DEFAULT_PRODUCTS_PAGE_LIMIT,
    ): Results<PaginatedProducts> {
        val trimmedSubCategoryId = subCategoryId?.trim()?.takeIf { it.isNotEmpty() }
        val trimmedCategoryId = if (trimmedSubCategoryId != null) {
            null
        } else {
            categoryId?.trim()?.takeIf { it.isNotEmpty() }
        }
        return repo.getProductsPage(
            categoryId = trimmedCategoryId,
            subCategoryId = trimmedSubCategoryId,
            page = page.coerceAtLeast(1),
            limit = limit.coerceAtLeast(1),
        )
    }
}

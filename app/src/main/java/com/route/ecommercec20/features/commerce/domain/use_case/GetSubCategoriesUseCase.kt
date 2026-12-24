package com.route.ecommercec20.features.commerce.domain.use_case

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.commerce.domain.enitites.SubCategory
import com.route.ecommercec20.features.commerce.domain.repo.CommerceRepo
import javax.inject.Inject

class GetSubCategoriesUseCase @Inject constructor(
    private val commerceRepo: CommerceRepo,
) {
    suspend operator fun invoke(categoryId: String): Results<List<SubCategory>> {
        return commerceRepo.getSubCategories(categoryId)
    }
}

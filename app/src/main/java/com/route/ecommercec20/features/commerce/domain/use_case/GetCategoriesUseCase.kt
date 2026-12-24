package com.route.ecommercec20.features.commerce.domain.use_case

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.commerce.domain.enitites.Category
import com.route.ecommercec20.features.commerce.domain.repo.CommerceRepo
import javax.inject.Inject

class GetCategoriesUseCase @Inject constructor(
    private val commerceRepo: CommerceRepo,
) {
    suspend operator fun invoke(): Results<List<Category>> {
        return commerceRepo.getCategories()
    }
}

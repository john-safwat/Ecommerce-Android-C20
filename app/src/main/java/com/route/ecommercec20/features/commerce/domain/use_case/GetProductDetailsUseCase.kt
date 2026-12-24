package com.route.ecommercec20.features.commerce.domain.use_case

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.commerce.domain.enitites.Product
import com.route.ecommercec20.features.commerce.domain.repo.CommerceRepo
import javax.inject.Inject

class GetProductDetailsUseCase @Inject constructor(
    private val commerceRepo: CommerceRepo,
) {
    suspend operator fun invoke(productId: String): Results<Product> {
        return commerceRepo.getProductDetails(productId)
    }
}

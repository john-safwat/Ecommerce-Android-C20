package com.route.ecommercec20.features.commerce.data.repo

import com.route.ecommercec20.core.network.AppError
import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.core.network.safeCall
import com.route.ecommercec20.core.utils.isValidProductId
import com.route.ecommercec20.features.commerce.data.datasource.api.CommerceApiClient
import com.route.ecommercec20.features.commerce.data.mapper.toProduct
import com.route.ecommercec20.features.commerce.domain.enitites.Product
import com.route.ecommercec20.features.commerce.domain.repo.CommerceRepo
import javax.inject.Inject

class CommerceRepoImpl @Inject constructor(val commerceApiClient: CommerceApiClient) :
    CommerceRepo {

    override suspend fun getProductDetails(productId: String): Results<Product> = safeCall {
        val trimmedId = productId.trim()
        if (!trimmedId.isValidProductId()) {
            return@safeCall Results.Fail(
                AppError.BadRequestError(
                    message = "Invalid product identifier",
                    error = IllegalArgumentException("Invalid product identifier format"),
                ),
            )
        }
        val result = commerceApiClient.getProductDetails(trimmedId)
        val product = result.toProduct()
        if (product == null) {
            Results.Fail(
                AppError.NotFoundError(
                    message = "Product not found",
                    error = NoSuchElementException("Product details payload missing"),
                ),
            )
        } else {
            Results.Success(product)
        }
    }
}

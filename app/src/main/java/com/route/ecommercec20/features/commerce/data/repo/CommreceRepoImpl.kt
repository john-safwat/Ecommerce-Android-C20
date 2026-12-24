package com.route.ecommercec20.features.commerce.data.repo


import com.route.ecommercec20.R
import com.route.ecommercec20.core.network.AppError
import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.core.network.safeCall
import com.route.ecommercec20.core.utils.isValidProductId
import com.route.ecommercec20.features.commerce.data.datasource.api.CommerceApiClient
import com.route.ecommercec20.features.commerce.data.mapper.toCategories
import com.route.ecommercec20.features.commerce.data.mapper.toPaginatedProducts
import com.route.ecommercec20.features.commerce.data.mapper.toProduct
import com.route.ecommercec20.features.commerce.data.mapper.toProducts
import com.route.ecommercec20.features.commerce.data.mapper.toSubCategories
import com.route.ecommercec20.features.commerce.domain.enitites.Category
import com.route.ecommercec20.features.commerce.domain.enitites.PaginatedProducts
import com.route.ecommercec20.features.commerce.domain.enitites.Product
import com.route.ecommercec20.features.commerce.domain.enitites.SubCategory
import com.route.ecommercec20.features.commerce.domain.repo.CommerceRepo
import javax.inject.Inject

class CommerceRepoImpl @Inject constructor(val commerceApiClient: CommerceApiClient) :
    CommerceRepo {
    override suspend fun getBanners(): Results<List<Int>> = safeCall {
        Results.Success(
            listOf(
                R.drawable.banner_1,
                R.drawable.banner_2,
                R.drawable.banner_3,
            )
        )
    }

    override suspend fun getCategories(): Results<List<Category>> = safeCall {
        val result = commerceApiClient.getCategories()
        Results.Success(result.toCategories())
    }

    override suspend fun getSubCategories(categoryId: String): Results<List<SubCategory>> = safeCall {
        val result = commerceApiClient.getSubCategories(categoryId)
        Results.Success(result.toSubCategories())
    }

    override suspend fun getProducts(category: String): Results<List<Product>> = safeCall {
        val result = commerceApiClient.getProducts(categoryId = category)
        Results.Success(result.toProducts())
    }

    override suspend fun getProductsPage(
        categoryId: String?,
        subCategoryId: String?,
        page: Int,
        limit: Int,
    ): Results<PaginatedProducts> = safeCall {
        val result = commerceApiClient.getProducts(
            categoryId = categoryId,
            subCategoryId = subCategoryId,
            page = page,
            limit = limit,
        )
        Results.Success(result.toPaginatedProducts())
    }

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
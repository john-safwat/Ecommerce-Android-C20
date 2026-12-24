package com.route.ecommercec20.features.commerce.data.datasource.api

import com.route.ecommercec20.features.commerce.data.models.CategoriesResponse
import com.route.ecommercec20.features.commerce.data.models.ProductDetailsResponse
import com.route.ecommercec20.features.commerce.data.models.ProductsResponse
import com.route.ecommercec20.features.commerce.data.models.SubCategoriesResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface CommerceApiClient {

    @GET("/api/v1/categories")
    suspend fun getCategories(): CategoriesResponse

    @GET("/api/v1/categories/{categoryId}/subcategories")
    suspend fun getSubCategories(@Path("categoryId") categoryId: String): SubCategoriesResponse

    @GET("/api/v1/products")
    suspend fun getProducts(
        @Query("category[in]") categoryId: String? = null,
        @Query("subcategory[in]") subCategoryId: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null,
        @Query("sort") sort: String? = null,
    ): ProductsResponse

    @GET("/api/v1/products/{productId}")
    suspend fun getProductDetails(@Path("productId") productId: String): ProductDetailsResponse
}
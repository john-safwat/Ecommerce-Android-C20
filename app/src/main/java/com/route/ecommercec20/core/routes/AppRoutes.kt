package com.route.ecommercec20.core.routes

import kotlinx.serialization.Serializable


@Serializable
object LoginRoute

@Serializable
object RegisterRoute

@Serializable
object HomeRoute

@Serializable
data class ProductListRoute(
    val categoryId: String? = null,
    val subCategoryId: String? = null,
    val title: String? = null,
)

@Serializable
data class ProductDetailsRoute(
    val productId: String,
)
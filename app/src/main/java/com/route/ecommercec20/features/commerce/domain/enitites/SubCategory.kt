package com.route.ecommercec20.features.commerce.domain.enitites

data class SubCategory(
    val id: String,
    val name: String,
    val categoryId: String,
    val imageUrl: String? = null,
)

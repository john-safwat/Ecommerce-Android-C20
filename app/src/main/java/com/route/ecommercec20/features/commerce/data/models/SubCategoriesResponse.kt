package com.route.ecommercec20.features.commerce.data.models

import com.google.gson.annotations.SerializedName

data class SubCategoriesResponse(
    @SerializedName("results")
    val results: Int? = null,
    @SerializedName("data")
    val data: List<SubCategoryDto?>? = null,
) {
    data class SubCategoryDto(
        @SerializedName("_id")
        val id: String? = null,
        @SerializedName("name")
        val name: String? = null,
        @SerializedName("slug")
        val slug: String? = null,
        @SerializedName("category")
        val category: String? = null,
        @SerializedName("image")
        val image: String? = null,
        @SerializedName("createdAt")
        val createdAt: String? = null,
        @SerializedName("updatedAt")
        val updatedAt: String? = null,
    )
}

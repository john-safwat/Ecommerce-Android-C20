package com.route.ecommercec20.features.commerce.domain.enitites

const val BANNERS_INDEX = 0
const val CATEGORIES_INDEX = 1
const val PRODUCTS_INDEX = 2

sealed class HomeSection(val index: Int) {

    class BannersSection(val data: List<Int>) : HomeSection(BANNERS_INDEX)
    class CategoriesSection(val data: List<Category>) : HomeSection(CATEGORIES_INDEX)
    class ProductsSection(
        val title :String,
        val data: List<Product>
    ) : HomeSection(PRODUCTS_INDEX)

}
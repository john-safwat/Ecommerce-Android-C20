package com.route.ecommercec20.features.commerce.presentation.categories

import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.features.commerce.domain.enitites.Category
import com.route.ecommercec20.features.commerce.domain.enitites.SubCategory

data class CategoriesState(
    val categories: Resources<List<Category>> = Resources.Initial(),
    val selectedCategory: Category? = null,
    val subcategories: Resources<List<SubCategory>> = Resources.Initial(),
    val searchQuery: String = "",
) {
    val filteredSubCategories: List<SubCategory>
        get() {
            val all = subcategories.data.orEmpty()
            val query = searchQuery.trim()
            if (query.isEmpty()) return all
            return all.filter { it.name.contains(query, ignoreCase = true) }
        }
}

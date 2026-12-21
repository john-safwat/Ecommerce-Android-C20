package com.route.ecommercec20.features.commerce.presentation.home

import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.features.commerce.domain.enitites.HomeSection

data class HomeState(
    val sections: List<Resources<HomeSection>> = listOf(
        Resources.Initial<HomeSection.BannersSection>(),
        Resources.Initial<HomeSection.CategoriesSection>(),
        Resources.Initial<HomeSection.ProductsSection>(),
    ),
    val favoriteProductIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
)

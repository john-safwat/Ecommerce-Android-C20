package com.route.ecommercec20.features.commerce.domain.use_case

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.commerce.domain.enitites.Category
import com.route.ecommercec20.features.commerce.domain.enitites.HomeSection
import com.route.ecommercec20.features.commerce.domain.enitites.Product
import com.route.ecommercec20.features.commerce.domain.repo.CommerceRepo
import javax.inject.Inject

class GetHomeDataUseCase @Inject constructor(val repo: CommerceRepo) {

    suspend fun getData(): List<Results<HomeSection>> {
        val sections = mutableListOf<Results<HomeSection>>()

        sections.add(getBanners())

        when (val result = repo.getCategories()) {
            is Results.Fail<List<Category>> -> {
                sections.add(Results.Fail<HomeSection.CategoriesSection>(result.error))
            }

            is Results.Success<List<Category>> -> {
                val categories = result.data ?: listOf()
                sections.add(Results.Success(HomeSection.CategoriesSection(categories)))

                if (categories.isNotEmpty()) {
                    val selectedCategories = categories.shuffled().take(3)
                    selectedCategories.forEach { category ->
                        when (val productsResult = repo.getProducts(category.id)) {
                            is Results.Fail<List<Product>> -> {
                                sections.add(Results.Fail<HomeSection.ProductsSection>(productsResult.error))
                            }

                            is Results.Success<List<Product>> -> {
                                if ((productsResult.data.isNullOrEmpty().not())) {
                                    sections.add(
                                        Results.Success(
                                            HomeSection.ProductsSection(
                                                data = productsResult.data,
                                                title = category.name
                                            )
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }


        return sections
    }


    private suspend fun getBanners(): Results<HomeSection.BannersSection> =
        when (val result = repo.getBanners()) {
            is Results.Fail<List<Int>> -> {
                Results.Fail(result.error)
            }

            is Results.Success<List<Int>> -> {
                Results.Success(
                    HomeSection.BannersSection(
                        result.data ?: listOf()
                    )
                )
            }
        }

}
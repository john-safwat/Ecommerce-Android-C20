package com.route.ecommercec20.features.commerce.presentation.home

import androidx.lifecycle.viewModelScope
import com.route.ecommercec20.R
import com.route.ecommercec20.core.base.BaseViewModel
import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.commerce.domain.enitites.HomeSection
import com.route.ecommercec20.features.commerce.domain.use_case.GetHomeDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val useCase: GetHomeDataUseCase,
) : BaseViewModel<HomeState, HomeActions, HomeUIEvents>() {

    init {
        getHomeData()
    }

    override fun createState(): HomeState = HomeState()

    override fun doAction(action: HomeActions) {
        when (action) {
            HomeActions.LoadHomeDataAction -> getHomeData()
            HomeActions.ViewAllCategoriesAction -> {
                emitNavigation(HomeUIEvents.NavigateToCategoriesEvent)
            }
            is HomeActions.ClickBannerAction -> {
                emitNavigation(HomeUIEvents.ShowMessageEvent(R.string.home_banner_coming_soon))
            }
            is HomeActions.ClickCategoryAction -> {
                emitNavigation(HomeUIEvents.ShowMessageEvent(R.string.home_category_coming_soon))
            }
            is HomeActions.ClickProductAction -> {
                emitNavigation(HomeUIEvents.ShowMessageEvent(R.string.home_product_coming_soon))
            }
            is HomeActions.ToggleFavoriteAction -> toggleFavorite(action.product.id)
            is HomeActions.AddToCartAction -> {
                emitNavigation(HomeUIEvents.ShowMessageEvent(R.string.home_cart_coming_soon))
            }
        }
    }

    private fun getHomeData() {
        if (state.value.isLoading) return
        viewModelScope.launch(Dispatchers.IO) {
            state.update {
                it.copy(
                    isLoading = true,
                    sections = listOf(
                        Resources.Loading<HomeSection.BannersSection>(),
                        Resources.Loading<HomeSection.CategoriesSection>(),
                        Resources.Loading<HomeSection.ProductsSection>(),
                    ),
                )
            }
            val results = useCase.getData()
            val sections = results.map { section ->
                when (section) {
                    is Results.Fail<HomeSection> -> Resources.Error(section.error)
                    is Results.Success<HomeSection> -> Resources.Success(section.data)
                }
            }
            state.update {
                it.copy(
                    isLoading = false,
                    sections = sections,
                )
            }
        }
    }

    private fun toggleFavorite(productId: String) {
        state.update { current ->
            val updated = current.favoriteProductIds.toMutableSet().apply {
                if (!add(productId)) {
                    remove(productId)
                }
            }
            current.copy(favoriteProductIds = updated)
        }
    }
}

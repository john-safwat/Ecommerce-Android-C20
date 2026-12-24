package com.route.ecommercec20.features.commerce.presentation.product_list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.route.ecommercec20.R
import com.route.ecommercec20.core.base.BaseViewModel
import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.core.base.Status
import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.core.routes.ProductListRoute
import com.route.ecommercec20.features.commerce.domain.use_case.GetProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getProductsUseCase: GetProductsUseCase,
) : BaseViewModel<ProductListState, ProductListActions, ProductListUIEvents>() {

    private var loadJob: Job? = null

    init {
        val route = savedStateHandle.toRoute<ProductListRoute>()
        state.update {
            it.copy(
                title = route.title.orEmpty().trim(),
                categoryId = route.categoryId?.trim()?.takeIf { id -> id.isNotEmpty() },
                subCategoryId = route.subCategoryId?.trim()?.takeIf { id -> id.isNotEmpty() },
            )
        }
        loadFirstPage()
    }

    override fun createState(): ProductListState = ProductListState()

    override fun doAction(action: ProductListActions) {
        when (action) {
            ProductListActions.LoadProductsAction,
            ProductListActions.RetryAction,
            -> loadFirstPage()

            ProductListActions.LoadNextPageAction -> loadNextPage()
            ProductListActions.FallbackToCategoryAction -> fallbackToCategory()
            is ProductListActions.UpdateSearchQueryAction -> updateSearchQuery(action.query)
            is ProductListActions.ClickProductAction -> {
                emitNavigation(ProductListUIEvents.NavigateToProductDetailsEvent(action.product.id))
            }

            is ProductListActions.ToggleFavoriteAction -> toggleFavorite(action.product.id)
            is ProductListActions.AddToCartAction -> {
                emitNavigation(ProductListUIEvents.ShowMessageEvent(R.string.home_cart_coming_soon))
            }

            ProductListActions.ClickCartAction -> {
                emitNavigation(ProductListUIEvents.NavigateToCartEvent)
            }

            ProductListActions.ClickBackAction -> {
                emitNavigation(ProductListUIEvents.NavigateBackEvent)
            }
        }
    }

    private fun loadFirstPage(force: Boolean = false) {
        if (!force && state.value.products.status == Status.LOADING) return
        val snapshot = state.value
        val activeCategoryId = snapshot.categoryId
        val activeSubCategoryId = if (snapshot.isShowingCategoryFallback) null else snapshot.subCategoryId
        val requestIsFallback = snapshot.isShowingCategoryFallback

        loadJob?.cancel()
        loadJob = viewModelScope.launch(Dispatchers.IO) {
            state.update {
                it.copy(
                    products = Resources.Loading(),
                    currentPage = 1,
                    hasNextPage = false,
                    isLoadingMore = false,
                    loadMoreError = null,
                )
            }
            when (
                val result = getProductsUseCase(
                    categoryId = activeCategoryId,
                    subCategoryId = activeSubCategoryId,
                    page = 1,
                )
            ) {
                is Results.Fail -> {
                    if (state.value.isShowingCategoryFallback == requestIsFallback) {
                        state.update { it.copy(products = Resources.Error(result.error)) }
                    }
                }

                is Results.Success -> {
                    if (state.value.isShowingCategoryFallback == requestIsFallback) {
                        val pageData = result.data
                        val items = pageData?.products.orEmpty().distinctBy { it.id }
                        state.update {
                            it.copy(
                                products = Resources.Success(items),
                                currentPage = pageData?.currentPage ?: 1,
                                hasNextPage = pageData?.hasNextPage ?: false,
                                isLoadingMore = false,
                                loadMoreError = null,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun loadNextPage() {
        val current = state.value
        if (current.products.status != Status.SUCCESS ||
            current.isLoadingMore ||
            !current.hasNextPage ||
            current.searchQuery.isNotBlank()
        ) {
            return
        }

        val nextPage = current.currentPage + 1
        val activeCategoryId = current.categoryId
        val activeSubCategoryId = if (current.isShowingCategoryFallback) null else current.subCategoryId
        val requestIsFallback = current.isShowingCategoryFallback

        loadJob?.cancel()
        loadJob = viewModelScope.launch(Dispatchers.IO) {
            state.update { it.copy(isLoadingMore = true, loadMoreError = null) }
            when (
                val result = getProductsUseCase(
                    categoryId = activeCategoryId,
                    subCategoryId = activeSubCategoryId,
                    page = nextPage,
                )
            ) {
                is Results.Fail -> {
                    if (state.value.isShowingCategoryFallback == requestIsFallback) {
                        state.update { it.copy(isLoadingMore = false, loadMoreError = result.error) }
                    }
                }

                is Results.Success -> {
                    if (state.value.isShowingCategoryFallback == requestIsFallback) {
                        val pageData = result.data
                        val incoming = pageData?.products.orEmpty()
                        state.update {
                            val merged = (it.products.data.orEmpty() + incoming).distinctBy { product ->
                                product.id
                            }
                            it.copy(
                                products = Resources.Success(merged),
                                currentPage = pageData?.currentPage ?: nextPage,
                                hasNextPage = pageData?.hasNextPage ?: false,
                                isLoadingMore = false,
                                loadMoreError = null,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun fallbackToCategory() {
        if (!state.value.canFallbackToCategory) return
        state.update {
            it.copy(
                isShowingCategoryFallback = true,
                searchQuery = "",
                currentPage = 1,
                hasNextPage = false,
                isLoadingMore = false,
                loadMoreError = null,
            )
        }
        loadFirstPage(force = true)
    }

    private fun updateSearchQuery(query: String) {
        if (state.value.searchQuery == query) return
        state.update { it.copy(searchQuery = query) }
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

    override fun onCleared() {
        loadJob?.cancel()
    }
}

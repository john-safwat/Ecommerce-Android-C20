package com.route.ecommercec20.features.commerce.presentation.categories

import androidx.lifecycle.viewModelScope
import com.route.ecommercec20.core.base.BaseViewModel
import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.core.base.Status
import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.commerce.domain.enitites.Category
import com.route.ecommercec20.features.commerce.domain.enitites.SubCategory
import com.route.ecommercec20.features.commerce.domain.use_case.GetCategoriesUseCase
import com.route.ecommercec20.features.commerce.domain.use_case.GetSubCategoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getSubCategoriesUseCase: GetSubCategoriesUseCase,
) : BaseViewModel<CategoriesState, CategoriesActions, CategoriesUIEvents>() {

    private val subCategoriesCache = mutableMapOf<String, List<SubCategory>>()
    private var subcategoriesJob: Job? = null

    init {
        loadCategories()
    }

    override fun createState(): CategoriesState = CategoriesState()

    override fun doAction(action: CategoriesActions) {
        when (action) {
            CategoriesActions.LoadCategoriesAction,
            CategoriesActions.RetryCategoriesAction,
            -> loadCategories()

            is CategoriesActions.SelectCategoryAction -> selectCategory(action.category)
            CategoriesActions.RetrySubCategoriesAction -> retrySubCategories()
            is CategoriesActions.UpdateSearchQueryAction -> updateSearchQuery(action.query)
            is CategoriesActions.ClickShopNowAction -> {
                emitNavigation(CategoriesUIEvents.NavigateToCategoryProductsEvent(action.category))
            }

            is CategoriesActions.ClickSubCategoryAction -> {
                emitNavigation(CategoriesUIEvents.NavigateToSubCategoryProductsEvent(action.subCategory))
            }
        }
    }

    private fun loadCategories() {
        if (state.value.categories.status == Status.LOADING) return
        viewModelScope.launch(Dispatchers.IO) {
            state.update { it.copy(categories = Resources.Loading()) }
            when (val result = getCategoriesUseCase()) {
                is Results.Fail -> {
                    state.update { it.copy(categories = Resources.Error(result.error)) }
                }

                is Results.Success -> {
                    val categories = result.data.orEmpty()
                    val currentSelected = state.value.selectedCategory
                    val nextSelected = categories.firstOrNull { it.id == currentSelected?.id }
                        ?: categories.firstOrNull()
                    state.update {
                        it.copy(
                            categories = Resources.Success(categories),
                            selectedCategory = nextSelected,
                            subcategories = if (nextSelected == null) {
                                Resources.Success(emptyList())
                            } else {
                                it.subcategories
                            },
                        )
                    }
                    if (nextSelected != null) {
                        loadSubCategories(category = nextSelected, forceRefresh = false)
                    }
                }
            }
        }
    }

    private fun selectCategory(category: Category) {
        if (state.value.selectedCategory?.id == category.id &&
            state.value.subcategories.status != Status.ERROR
        ) {
            return
        }
        state.update { it.copy(selectedCategory = category) }
        loadSubCategories(category = category, forceRefresh = false)
    }

    private fun retrySubCategories() {
        val current = state.value.selectedCategory ?: return
        loadSubCategories(category = current, forceRefresh = true)
    }

    private fun loadSubCategories(category: Category, forceRefresh: Boolean) {
        subcategoriesJob?.cancel()

        if (!forceRefresh) {
            val cached = subCategoriesCache[category.id]
            if (cached != null) {
                state.update { it.copy(subcategories = Resources.Success(cached.filter {
                    it.categoryId == category.id
                })) }
                return
            }
        }

        subcategoriesJob = viewModelScope.launch(Dispatchers.IO) {
            state.update { it.copy(subcategories = Resources.Loading()) }
            when (val result = getSubCategoriesUseCase(category.id)) {
                is Results.Fail -> {
                    if (state.value.selectedCategory?.id == category.id) {
                        state.update { it.copy(subcategories = Resources.Error(result.error)) }
                    }
                }

                is Results.Success -> {
                    val items = result.data.orEmpty()
                    subCategoriesCache[category.id] = items
                    if (state.value.selectedCategory?.id == category.id) {
                        state.update { it.copy(subcategories = Resources.Success(items.filter {
                            it.categoryId == category.id
                        })) }
                    }
                }
            }
        }
    }

    private fun updateSearchQuery(query: String) {
        if (state.value.searchQuery == query) return
        state.update { it.copy(searchQuery = query) }
    }

    override fun onCleared() {
        subcategoriesJob?.cancel()
        super.onCleared()
    }
}

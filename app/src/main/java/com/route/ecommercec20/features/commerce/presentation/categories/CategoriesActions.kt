package com.route.ecommercec20.features.commerce.presentation.categories

import androidx.annotation.StringRes
import com.route.ecommercec20.features.commerce.domain.enitites.Category
import com.route.ecommercec20.features.commerce.domain.enitites.SubCategory

sealed interface CategoriesActions {
    data object LoadCategoriesAction : CategoriesActions
    data object RetryCategoriesAction : CategoriesActions
    data class SelectCategoryAction(val category: Category) : CategoriesActions
    data object RetrySubCategoriesAction : CategoriesActions
    data class UpdateSearchQueryAction(val query: String) : CategoriesActions
    data class ClickShopNowAction(val category: Category) : CategoriesActions
    data class ClickSubCategoryAction(val subCategory: SubCategory) : CategoriesActions
}

sealed interface CategoriesUIEvents {
    data class NavigateToCategoryProductsEvent(val category: Category) : CategoriesUIEvents
    data class NavigateToSubCategoryProductsEvent(val subCategory: SubCategory) : CategoriesUIEvents
    data class ShowMessageEvent(@param:StringRes val messageResId: Int) : CategoriesUIEvents
}

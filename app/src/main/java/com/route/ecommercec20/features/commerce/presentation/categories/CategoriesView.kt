package com.route.ecommercec20.features.commerce.presentation.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.route.ecommercec20.R
import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.core.base.Status
import com.route.ecommercec20.core.composobles.HorizontalSpacing
import com.route.ecommercec20.core.composobles.VerticalSpacing
import com.route.ecommercec20.core.network.AppError
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo
import com.route.ecommercec20.features.commerce.domain.enitites.Category
import com.route.ecommercec20.features.commerce.domain.enitites.SubCategory

@Composable
fun CategoriesView(
    searchQuery: String,
    modifier: Modifier = Modifier,
    onCategoryShopNow: ((Category) -> Unit)? = null,
    onSubCategoryClick: ((SubCategory) -> Unit)? = null,
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    LaunchedEffect(searchQuery) {
        viewModel.doAction(CategoriesActions.UpdateSearchQueryAction(searchQuery))
    }

    LaunchedEffect(viewModel, onCategoryShopNow, onSubCategoryClick) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is CategoriesUIEvents.NavigateToCategoryProductsEvent -> {
                    if (onCategoryShopNow != null) {
                        onCategoryShopNow(event.category)
                    } else {
                        showSnackbar(
                            snackbarHostState,
                            resources.getString(R.string.categories_products_coming_soon),
                        )
                    }
                }

                is CategoriesUIEvents.NavigateToSubCategoryProductsEvent -> {
                    if (onSubCategoryClick != null) {
                        onSubCategoryClick(event.subCategory)
                    } else {
                        showSnackbar(
                            snackbarHostState,
                            resources.getString(R.string.categories_products_coming_soon),
                        )
                    }
                }

                is CategoriesUIEvents.ShowMessageEvent -> {
                    showSnackbar(
                        snackbarHostState,
                        resources.getString(event.messageResId),
                    )
                }
            }
        }
    }

    CategoriesContent(
        state = state,
        onAction = viewModel::doAction,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

private suspend fun showSnackbar(snackbarHostState: SnackbarHostState, message: String) {
    snackbarHostState.currentSnackbarData?.dismiss()
    snackbarHostState.showSnackbar(message = message)
}

@Composable
internal fun CategoriesContent(
    state: CategoriesState,
    onAction: (CategoriesActions) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_categories_tab"),
    ) {
        when (state.categories.status) {
            Status.INITIAL,
            Status.LOADING,
            -> CategoriesLoadingShimmer()

            Status.ERROR -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CategoriesErrorView(
                    title = stringResource(id = R.string.categories_error_title),
                    message = state.categories.error?.message,
                    onRetry = { onAction(CategoriesActions.RetryCategoriesAction) },
                    containerTestTag = "categories_error_view",
                    retryButtonTestTag = "categories_retry_button",
                )
            }

            Status.SUCCESS -> {
                val categories = state.categories.data.orEmpty()
                if (categories.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CategoriesEmptyView(
                            title = stringResource(id = R.string.categories_empty_title),
                            subtitle = stringResource(id = R.string.categories_empty_subtitle),
                        )
                    }
                } else {
                    CategoriesMasterDetailPane(
                        categories = categories,
                        state = state,
                        onAction = onAction,
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun CategoriesMasterDetailPane(
    categories: List<Category>,
    state: CategoriesState,
    onAction: (CategoriesActions) -> Unit,
) {
    val selectedCategory = state.selectedCategory ?: categories.first()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp),
    ) {
        CategoryRail(
            categories = categories,
            selectedCategoryId = selectedCategory.id,
            onSelectCategory = { onAction(CategoriesActions.SelectCategoryAction(it)) },
        )
        16.HorizontalSpacing()
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = selectedCategory.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("categories_selected_title"),
            )
            12.VerticalSpacing()
            CategoryPromoBanner(
                category = selectedCategory,
                onShopNowClick = { onAction(CategoriesActions.ClickShopNowAction(selectedCategory)) },
            )
            16.VerticalSpacing()
            SubCategoriesPane(
                state = state,
                selectedCategory = selectedCategory,
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun SubCategoriesPane(
    state: CategoriesState,
    selectedCategory: Category,
    onAction: (CategoriesActions) -> Unit,
) {
    when (state.subcategories.status) {
        Status.INITIAL,
        Status.LOADING,
        -> SubcategoriesGridShimmer()

        Status.ERROR -> CategoriesErrorView(
            title = stringResource(id = R.string.categories_subcategories_error_title),
            message = state.subcategories.error?.message,
            onRetry = { onAction(CategoriesActions.RetrySubCategoriesAction) },
            containerTestTag = "categories_subcategories_error_view",
            retryButtonTestTag = "categories_subcategories_retry_button",
        )

        Status.SUCCESS -> {
            val filtered = state.filteredSubCategories
            if (filtered.isEmpty()) {
                val isSearchActive = state.searchQuery.isNotBlank()
                CategoriesEmptyView(
                    title = stringResource(
                        id = if (isSearchActive) {
                            R.string.categories_search_empty_title
                        } else {
                            R.string.categories_subcategories_empty_title
                        },
                    ),
                    subtitle = stringResource(
                        id = if (isSearchActive) {
                            R.string.categories_search_empty_subtitle
                        } else {
                            R.string.categories_subcategories_empty_subtitle
                        },
                    ),
                    actionLabel = stringResource(id = R.string.categories_shop_all),
                    onActionClick = { onAction(CategoriesActions.ClickShopNowAction(selectedCategory)) },
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("categories_subcategories_grid"),
                ) {
                    items(items = filtered, key = { it.id }) { subCategory ->
                        SubcategoryGridTile(
                            subCategory = subCategory,
                            fallbackImageUrl = selectedCategory.image,
                            onClick = { onAction(CategoriesActions.ClickSubCategoryAction(subCategory)) },
                        )
                    }
                }
            }
        }
    }
}

private val previewCategories = listOf(
    Category(id = "1", name = "Men's Fashion", image = ""),
    Category(id = "2", name = "Women's Fashion", image = ""),
    Category(id = "3", name = "Skincare", image = ""),
    Category(id = "4", name = "Beauty", image = ""),
    Category(id = "5", name = "Electronics", image = ""),
)

private val previewSubCategories = listOf(
    SubCategory(id = "s1", name = "Dresses", categoryId = "2"),
    SubCategory(id = "s2", name = "Jeans", categoryId = "2"),
    SubCategory(id = "s3", name = "Skirts", categoryId = "2"),
    SubCategory(id = "s4", name = "Bags", categoryId = "2"),
    SubCategory(id = "s5", name = "T-shirts", categoryId = "2"),
    SubCategory(id = "s6", name = "Footwear", categoryId = "2"),
)

@Preview(showBackground = true)
@Composable
private fun CategoriesViewPopulatedPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        CategoriesContent(
            state = CategoriesState(
                categories = Resources.Success(previewCategories),
                selectedCategory = previewCategories[1],
                subcategories = Resources.Success(previewSubCategories),
            ),
            onAction = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CategoriesViewLoadingPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        CategoriesContent(
            state = CategoriesState(categories = Resources.Loading()),
            onAction = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CategoriesViewErrorPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        CategoriesContent(
            state = CategoriesState(categories = Resources.Error(AppError.InternetConnectionError)),
            onAction = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CategoriesViewEmptyPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        CategoriesContent(
            state = CategoriesState(categories = Resources.Success(emptyList())),
            onAction = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

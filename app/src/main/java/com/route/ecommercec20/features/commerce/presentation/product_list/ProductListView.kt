package com.route.ecommercec20.features.commerce.presentation.product_list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.route.ecommercec20.R
import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.core.base.Status
import com.route.ecommercec20.core.composobles.ProductCard
import com.route.ecommercec20.core.composobles.RouteBrandHeader
import com.route.ecommercec20.core.network.AppError
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo
import com.route.ecommercec20.features.commerce.domain.enitites.Product

private const val PAGINATION_THRESHOLD = 4

@Composable
fun ProductListView(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onProductClick: ((String) -> Unit)? = null,
    onCartClick: (() -> Unit)? = null,
    cartItemCount: Int = 0,
    cartQuantities: Map<String, Int> = emptyMap(),
    onAddToCart: ((productId: String, unitPrice: Double) -> Unit)? = null,
    onUpdateCartQuantity: ((productId: String, count: Int) -> Unit)? = null,
    onRemoveFromCart: ((productId: String) -> Unit)? = null,
    viewModel: ProductListViewModel = hiltViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    LaunchedEffect(viewModel, onBackClick, onProductClick, onCartClick) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                ProductListUIEvents.NavigateBackEvent -> onBackClick()
                is ProductListUIEvents.NavigateToProductDetailsEvent -> {
                    if (onProductClick != null) {
                        onProductClick(event.productId)
                    } else {
                        showSnackbar(
                            snackbarHostState,
                            resources.getString(R.string.home_product_coming_soon),
                        )
                    }
                }

                ProductListUIEvents.NavigateToCartEvent -> {
                    if (onCartClick != null) {
                        onCartClick()
                    } else {
                        showSnackbar(
                            snackbarHostState,
                            resources.getString(R.string.home_cart_coming_soon),
                        )
                    }
                }

                is ProductListUIEvents.ShowMessageEvent -> {
                    showSnackbar(snackbarHostState, resources.getString(event.messageResId))
                }
            }
        }
    }

    ProductListContent(
        state = state,
        onAction = viewModel::doAction,
        snackbarHostState = snackbarHostState,
        cartItemCount = cartItemCount,
        cartQuantities = cartQuantities,
        onAddToCart = onAddToCart,
        onUpdateCartQuantity = onUpdateCartQuantity,
        onRemoveFromCart = onRemoveFromCart,
        modifier = modifier,
    )
}

private suspend fun showSnackbar(snackbarHostState: SnackbarHostState, message: String) {
    snackbarHostState.currentSnackbarData?.dismiss()
    snackbarHostState.showSnackbar(message = message)
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun ProductListContent(
    state: ProductListState,
    onAction: (ProductListActions) -> Unit,
    snackbarHostState: SnackbarHostState,
    cartItemCount: Int = 0,
    cartQuantities: Map<String, Int> = emptyMap(),
    onAddToCart: ((productId: String, unitPrice: Double) -> Unit)? = null,
    onUpdateCartQuantity: ((productId: String, count: Int) -> Unit)? = null,
    onRemoveFromCart: ((productId: String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val headerTitle = state.title.ifBlank { stringResource(id = R.string.products_default_title) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true }
            .testTag("screen_product_list"),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding(),
            )
        },
        topBar = {
            RouteBrandHeader(
                searchQuery = state.searchQuery,
                onSearchQueryChange = { onAction(ProductListActions.UpdateSearchQueryAction(it)) },
                onSearchSubmit = { query ->
                    keyboardController?.hide()
                    onAction(ProductListActions.UpdateSearchQueryAction(query))
                },
                onCartClick = { onAction(ProductListActions.ClickCartAction) },
                cartItemCount = cartItemCount,
                onBackClick = { onAction(ProductListActions.ClickBackAction) },
                title = headerTitle,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            ProductListBody(
                state = state,
                onAction = onAction,
                cartQuantities = cartQuantities,
                onAddToCart = onAddToCart,
                onUpdateCartQuantity = onUpdateCartQuantity,
                onRemoveFromCart = onRemoveFromCart,
            )
        }
    }
}

@Composable
private fun ProductListBody(
    state: ProductListState,
    onAction: (ProductListActions) -> Unit,
    cartQuantities: Map<String, Int>,
    onAddToCart: ((productId: String, unitPrice: Double) -> Unit)?,
    onUpdateCartQuantity: ((productId: String, count: Int) -> Unit)?,
    onRemoveFromCart: ((productId: String) -> Unit)?,
) {
    when (state.products.status) {
        Status.INITIAL,
        Status.LOADING,
        -> ProductListLoadingShimmer()

        Status.ERROR -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            ProductListErrorView(
                message = state.products.error?.message,
                onRetry = { onAction(ProductListActions.RetryAction) },
            )
        }

        Status.SUCCESS -> {
            val filtered = state.filteredProducts
            if (filtered.isEmpty()) {
                ProductListEmptyState(state = state, onAction = onAction)
            } else {
                ProductListGrid(
                    products = filtered,
                    state = state,
                    onAction = onAction,
                    cartQuantities = cartQuantities,
                    onAddToCart = onAddToCart,
                    onUpdateCartQuantity = onUpdateCartQuantity,
                    onRemoveFromCart = onRemoveFromCart,
                )
            }
        }
    }
}

@Composable
private fun ProductListEmptyState(
    state: ProductListState,
    onAction: (ProductListActions) -> Unit,
) {
    val isSearchActive = state.searchQuery.isNotBlank()
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        when {
            isSearchActive -> ProductListEmptyView(
                title = stringResource(id = R.string.products_search_empty_title),
                subtitle = stringResource(id = R.string.products_search_empty_subtitle),
                actionLabel = stringResource(id = R.string.products_clear_search),
                onActionClick = { onAction(ProductListActions.UpdateSearchQueryAction("")) },
            )

            state.canFallbackToCategory -> ProductListEmptyView(
                title = stringResource(id = R.string.products_empty_title),
                subtitle = stringResource(id = R.string.products_empty_subtitle),
                actionLabel = stringResource(id = R.string.products_browse_all_in_category),
                onActionClick = { onAction(ProductListActions.FallbackToCategoryAction) },
            )

            else -> ProductListEmptyView(
                title = stringResource(id = R.string.products_empty_title),
                subtitle = stringResource(id = R.string.products_empty_subtitle),
            )
        }
    }
}

@Composable
private fun ProductListGrid(
    products: List<Product>,
    state: ProductListState,
    onAction: (ProductListActions) -> Unit,
    cartQuantities: Map<String, Int>,
    onAddToCart: ((productId: String, unitPrice: Double) -> Unit)?,
    onUpdateCartQuantity: ((productId: String, count: Int) -> Unit)?,
    onRemoveFromCart: ((productId: String) -> Unit)?,
) {
    val gridState = rememberLazyGridState()
    val shouldLoadMore by remember(
        state.searchQuery,
        state.hasNextPage,
        state.isLoadingMore,
        state.loadMoreError,
    ) {
        derivedStateOf {
            if (state.searchQuery.isNotBlank() ||
                !state.hasNextPage ||
                state.isLoadingMore ||
                state.loadMoreError != null
            ) {
                false
            } else {
                val layoutInfo = gridState.layoutInfo
                val totalItems = layoutInfo.totalItemsCount
                val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                totalItems > 0 && lastVisibleIndex >= totalItems - PAGINATION_THRESHOLD
            }
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            onAction(ProductListActions.LoadNextPageAction)
        }
    }

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("product_list_grid"),
    ) {
        items(items = products, key = { it.id }) { product ->
            val currentQty = cartQuantities[product.id] ?: 0
            val activePrice = if (product.priceAfterDiscount > 0.0 && product.priceAfterDiscount < product.price) {
                product.priceAfterDiscount
            } else {
                product.price
            }
            ProductCard(
                title = product.name,
                subtitle = product.description,
                imageUrl = product.image,
                price = product.price,
                priceAfterDiscount = product.priceAfterDiscount
                    .takeIf { it > 0.0 && it < product.price },
                rating = product.rating,
                isFavorite = product.id in state.favoriteProductIds,
                cartQuantity = currentQty,
                onClick = { onAction(ProductListActions.ClickProductAction(product)) },
                onFavoriteClick = { onAction(ProductListActions.ToggleFavoriteAction(product)) },
                onAddToCartClick = {
                    if (onAddToCart != null) {
                        onAddToCart(product.id, activePrice)
                    } else {
                        onAction(ProductListActions.AddToCartAction(product))
                    }
                },
                onIncrementCartClick = {
                    if (onUpdateCartQuantity != null && currentQty > 0) {
                        onUpdateCartQuantity(product.id, currentQty + 1)
                    } else if (onAddToCart != null) {
                        onAddToCart(product.id, activePrice)
                    } else {
                        onAction(ProductListActions.AddToCartAction(product))
                    }
                },
                onDecrementCartClick = {
                    if (onUpdateCartQuantity != null && currentQty > 1) {
                        onUpdateCartQuantity(product.id, currentQty - 1)
                    }
                },
                onRemoveFromCartClick = {
                    onRemoveFromCart?.invoke(product.id)
                },
                testTag = "product_list_item_${product.id}",
            )
        }

        if (state.isLoadingMore || state.loadMoreError != null) {
            item(
                key = "product_list_footer",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                ProductListLoadMoreFooter(
                    isLoadingMore = state.isLoadingMore,
                    error = state.loadMoreError,
                    onRetry = { onAction(ProductListActions.LoadNextPageAction) },
                )
            }
        }
    }
}

private val previewProducts = listOf(
    Product("p1", "Nike Air Jordan", "", 2000.0, 1200.0, 4.6, "Nike shoes flexible for workouts and daily wear"),
    Product("p2", "Nike Air Force 1", "", 1500.0, 1100.0, 4.5, "Classic low-top sneakers with leather upper"),
    Product("p3", "Adidas Ultraboost", "", 1300.0, 0.0, 4.8, "Responsive running shoes with knit comfort"),
    Product("p4", "Puma RS-X", "", 2000.0, 1500.0, 4.7, "Retro-inspired chunky sneakers in bold colors"),
)

@Preview(showBackground = true)
@Composable
private fun ProductListPopulatedPreview() {
    ProductListPreviewTheme(
        state = ProductListState(
            title = "Footwear",
            products = Resources.Success(previewProducts),
            favoriteProductIds = setOf("p2"),
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun ProductListLoadingPreview() {
    ProductListPreviewTheme(
        state = ProductListState(title = "Footwear", products = Resources.Loading()),
    )
}

@Preview(showBackground = true)
@Composable
private fun ProductListErrorPreview() {
    ProductListPreviewTheme(
        state = ProductListState(
            title = "Footwear",
            products = Resources.Error(AppError.InternetConnectionError),
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun ProductListEmptyPreview() {
    ProductListPreviewTheme(
        state = ProductListState(
            title = "Footwear",
            categoryId = "cat-1",
            subCategoryId = "sub-1",
            products = Resources.Success(emptyList()),
        ),
    )
}

@Composable
private fun ProductListPreviewTheme(state: ProductListState) {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        ProductListContent(
            state = state,
            onAction = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

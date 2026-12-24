package com.route.ecommercec20.features.commerce.presentation.product_details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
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
import com.route.ecommercec20.core.composobles.RouteTopAppBar
import com.route.ecommercec20.core.composobles.StickyPriceCheckoutBar
import com.route.ecommercec20.core.composobles.VerticalSpacing
import com.route.ecommercec20.core.network.AppError
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo
import com.route.ecommercec20.core.utils.PriceFormatter
import com.route.ecommercec20.features.commerce.domain.enitites.Product

@Composable
fun ProductDetailsView(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSearchClick: (() -> Unit)? = null,
    onCartClick: (() -> Unit)? = null,
    cartItemCount: Int = 0,
    cartQuantities: Map<String, Int> = emptyMap(),
    onAddToCart: ((productId: String, unitPrice: Double) -> Unit)? = null,
    onUpdateCartQuantity: ((productId: String, count: Int) -> Unit)? = null,
    onRemoveFromCart: ((productId: String) -> Unit)? = null,
    viewModel: ProductDetailsViewModel = hiltViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    LaunchedEffect(viewModel, onBackClick, onSearchClick, onCartClick) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                ProductDetailsUIEvents.NavigateBackEvent -> onBackClick()
                ProductDetailsUIEvents.NavigateToSearchEvent -> {
                    if (onSearchClick != null) {
                        onSearchClick()
                    } else {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            message = resources.getString(R.string.product_details_search_coming_soon),
                        )
                    }
                }
                ProductDetailsUIEvents.NavigateToCartEvent -> {
                    if (onCartClick != null) {
                        onCartClick()
                    } else {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            message = resources.getString(R.string.home_cart_coming_soon),
                        )
                    }
                }
                is ProductDetailsUIEvents.ShowMessageEvent -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = resources.getString(event.messageResId),
                    )
                }
                is ProductDetailsUIEvents.ShowErrorEvent -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(message = event.error.message)
                }
            }
        }
    }

    ProductDetailsContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::doAction,
        cartItemCount = cartItemCount,
        cartQuantities = cartQuantities,
        onAddToCart = onAddToCart,
        onUpdateCartQuantity = onUpdateCartQuantity,
        onRemoveFromCart = onRemoveFromCart,
        modifier = modifier,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun ProductDetailsContent(
    state: ProductDetailsState,
    snackbarHostState: SnackbarHostState,
    onAction: (ProductDetailsActions) -> Unit,
    modifier: Modifier = Modifier,
    cartItemCount: Int = 0,
    cartQuantities: Map<String, Int> = emptyMap(),
    onAddToCart: ((productId: String, unitPrice: Double) -> Unit)? = null,
    onUpdateCartQuantity: ((productId: String, count: Int) -> Unit)? = null,
    onRemoveFromCart: ((productId: String) -> Unit)? = null,
) {
    val currentProduct = state.product.data
    val showBottomBar = state.product.status == Status.SUCCESS && currentProduct != null
    val inCartQuantity = currentProduct?.let { cartQuantities[it.id] ?: 0 } ?: 0
    val displayedTotalPrice = if (inCartQuantity > 0 && currentProduct != null) {
        currentProduct.effectivePrice * inCartQuantity
    } else {
        state.totalPrice
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true }
            .testTag("screen_product_details"),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            RouteTopAppBar(
                title = stringResource(id = R.string.product_details_title),
                onBackClick = { onAction(ProductDetailsActions.NavigateBackAction) },
                onSearchClick = { onAction(ProductDetailsActions.ClickSearchAction) },
                onCartClick = { onAction(ProductDetailsActions.ClickCartAction) },
                cartItemCount = cartItemCount,
            )
        },
        bottomBar = {
            if (showBottomBar) {
                val formattedTotal = remember(displayedTotalPrice) {
                    PriceFormatter.formatAmount(displayedTotalPrice)
                }
                StickyPriceCheckoutBar(
                    totalLabel = stringResource(id = R.string.product_details_total_price),
                    formattedTotalPrice = stringResource(
                        id = R.string.product_price_egp,
                        formattedTotal,
                    ),
                    ctaLabel = stringResource(
                        id = if (currentProduct.isInStock) {
                            R.string.product_details_add_to_cart
                        } else {
                            R.string.product_details_out_of_stock
                        },
                    ),
                    leadingIcon = if (currentProduct.isInStock) {
                        Icons.Outlined.AddShoppingCart
                    } else {
                        null
                    },
                    isLoading = state.addToCartStatus.status == Status.LOADING,
                    enabled = currentProduct.isInStock,
                    onCtaClick = {
                        if (onAddToCart != null) {
                            onAddToCart(currentProduct.id, currentProduct.effectivePrice)
                        } else {
                            onAction(ProductDetailsActions.AddToCartAction)
                        }
                    },
                    priceTestTag = "product_details_total_price",
                    ctaTestTag = "product_details_add_to_cart_button",
                )
            }
        },
    ) { paddingValues ->
        when (state.product.status) {
            Status.INITIAL,
            Status.LOADING,
            -> ProductDetailsLoadingShimmer(modifier = Modifier.padding(paddingValues))

            Status.ERROR -> ProductDetailsErrorView(
                message = state.product.error?.message,
                onRetry = { onAction(ProductDetailsActions.RetryLoadProductAction) },
                modifier = Modifier.padding(paddingValues),
            )

            Status.SUCCESS -> {
                if (currentProduct == null) {
                    ProductDetailsErrorView(
                        message = null,
                        onRetry = { onAction(ProductDetailsActions.RetryLoadProductAction) },
                        modifier = Modifier.padding(paddingValues),
                    )
                } else {
                    ProductDetailsLoadedBody(
                        product = currentProduct,
                        state = state,
                        onAction = onAction,
                        inCartQuantity = inCartQuantity,
                        onUpdateCartQuantity = onUpdateCartQuantity,
                        onRemoveFromCart = onRemoveFromCart,
                        modifier = Modifier.padding(paddingValues),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductDetailsLoadedBody(
    product: Product,
    state: ProductDetailsState,
    onAction: (ProductDetailsActions) -> Unit,
    modifier: Modifier = Modifier,
    inCartQuantity: Int = 0,
    onUpdateCartQuantity: ((productId: String, count: Int) -> Unit)? = null,
    onRemoveFromCart: ((productId: String) -> Unit)? = null,
) {
    val images = remember(product.image, product.images) {
        product.images.ifEmpty {
            listOfNotNull(product.image.takeIf { it.isNotBlank() })
        }
    }
    val useCartStepper = inCartQuantity > 0 && onUpdateCartQuantity != null
    val displayedQuantity = if (useCartStepper) inCartQuantity else state.quantity
    val canDecrement = if (useCartStepper) {
        product.isInStock && (inCartQuantity > 1 || onRemoveFromCart != null)
    } else {
        state.canDecrement
    }
    val canIncrement = if (useCartStepper) {
        product.isInStock && inCartQuantity < state.maxQuantity
    } else {
        state.canIncrement
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        ProductImageCarousel(
            productName = product.name,
            images = images,
            isWishlisted = state.isWishlisted,
            onFavoriteClick = { onAction(ProductDetailsActions.ToggleWishlistAction) },
        )
        20.VerticalSpacing()
        ProductTitlePriceSection(product = product)
        16.VerticalSpacing()
        ProductMetricsQuantityRow(
            product = product,
            quantity = displayedQuantity,
            canDecrement = canDecrement,
            canIncrement = canIncrement,
            onDecrement = {
                if (useCartStepper) {
                    if (inCartQuantity <= 1) {
                        onRemoveFromCart?.invoke(product.id)
                    } else {
                        onUpdateCartQuantity(product.id, inCartQuantity - 1)
                    }
                } else {
                    onAction(ProductDetailsActions.DecrementQuantityAction)
                }
            },
            onIncrement = {
                if (useCartStepper) {
                    onUpdateCartQuantity(
                        product.id,
                        (inCartQuantity + 1).coerceAtMost(state.maxQuantity),
                    )
                } else {
                    onAction(ProductDetailsActions.IncrementQuantityAction)
                }
            },
        )
        if (product.description.isNotBlank()) {
            24.VerticalSpacing()
            ProductDescriptionSection(
                description = product.description,
                isExpanded = state.isDescriptionExpanded,
                onToggleExpanded = { onAction(ProductDetailsActions.ToggleDescriptionAction) },
            )
        }
        16.VerticalSpacing()
    }
}

private val PreviewSampleProduct = Product(
    id = "preview-1",
    name = "Nike Air Jordan",
    image = "",
    price = 3500.0,
    priceAfterDiscount = 0.0,
    rating = 4.8,
    description = "Nike is a multinational corporation that designs, develops, and sells athletic footwear, apparel, and accessories engineered for comfort and everyday performance across workouts and casual wear.",
    images = listOf("", "", ""),
    ratingsQuantity = 7500,
    sold = 3230L,
    quantityInStock = 18,
    categoryName = "Men's Fashion",
    brandName = "Nike",
)

@Preview(showBackground = true, name = "Populated")
@Composable
private fun ProductDetailsPopulatedPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        ProductDetailsContent(
            state = ProductDetailsState(product = Resources.Success(PreviewSampleProduct)),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
        )
    }
}

@Preview(showBackground = true, name = "Discounted")
@Composable
private fun ProductDetailsDiscountedPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        ProductDetailsContent(
            state = ProductDetailsState(
                product = Resources.Success(
                    PreviewSampleProduct.copy(price = 4200.0, priceAfterDiscount = 3500.0),
                ),
                isWishlisted = true,
                quantity = 2,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
        )
    }
}

@Preview(showBackground = true, name = "Out Of Stock")
@Composable
private fun ProductDetailsOutOfStockPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        ProductDetailsContent(
            state = ProductDetailsState(
                product = Resources.Success(PreviewSampleProduct.copy(quantityInStock = 0)),
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
        )
    }
}

@Preview(showBackground = true, name = "Loading")
@Composable
private fun ProductDetailsLoadingPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        ProductDetailsContent(
            state = ProductDetailsState(product = Resources.Loading()),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
        )
    }
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun ProductDetailsErrorPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        ProductDetailsContent(
            state = ProductDetailsState(
                product = Resources.Error(AppError.InternetConnectionError),
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
        )
    }
}

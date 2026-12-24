package com.route.ecommercec20.features.commerce.presentation.product_details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.route.ecommercec20.R
import com.route.ecommercec20.core.base.BaseViewModel
import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.core.base.Status
import com.route.ecommercec20.core.network.AppError
import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.core.routes.ProductDetailsRoute
import com.route.ecommercec20.core.utils.isValidProductId
import com.route.ecommercec20.features.commerce.domain.use_case.GetProductDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getProductDetailsUseCase: GetProductDetailsUseCase,
) : BaseViewModel<ProductDetailsState, ProductDetailsActions, ProductDetailsUIEvents>() {

    private val productId: String = savedStateHandle.toRoute<ProductDetailsRoute>().productId.trim()

    init {
        loadProductDetails()
    }

    override fun createState(): ProductDetailsState = ProductDetailsState()

    override fun doAction(action: ProductDetailsActions) {
        when (action) {
            ProductDetailsActions.RetryLoadProductAction -> loadProductDetails()
            ProductDetailsActions.IncrementQuantityAction -> incrementQuantity()
            ProductDetailsActions.DecrementQuantityAction -> decrementQuantity()
            ProductDetailsActions.ToggleDescriptionAction -> toggleDescription()
            ProductDetailsActions.ToggleWishlistAction -> toggleWishlist()
            ProductDetailsActions.AddToCartAction -> handleAddToCart()
            ProductDetailsActions.NavigateBackAction -> emitNavigation(ProductDetailsUIEvents.NavigateBackEvent)
            ProductDetailsActions.ClickSearchAction -> emitNavigation(ProductDetailsUIEvents.NavigateToSearchEvent)
            ProductDetailsActions.ClickCartAction -> emitNavigation(ProductDetailsUIEvents.NavigateToCartEvent)
        }
    }

    private fun loadProductDetails() {
        if (!productId.isValidProductId()) {
            val error = AppError.BadRequestError(
                message = "Invalid product identifier",
                error = IllegalArgumentException("Invalid product identifier format"),
            )
            state.update { it.copy(product = Resources.Error(error)) }
            return
        }
        if (state.value.product.status == Status.LOADING) return

        viewModelScope.launch(Dispatchers.IO) {
            state.update { it.copy(product = Resources.Loading()) }
            when (val result = getProductDetailsUseCase(productId)) {
                is Results.Fail -> {
                    state.update { it.copy(product = Resources.Error(result.error)) }
                    emitNavigation(ProductDetailsUIEvents.ShowErrorEvent(result.error))
                }
                is Results.Success -> {
                    val fetched = result.data
                    if (fetched == null) {
                        val error = AppError.NotFoundError(
                            message = "Product not found",
                            error = NoSuchElementException("Product details payload missing"),
                        )
                        state.update { it.copy(product = Resources.Error(error)) }
                    } else {
                        state.update { current ->
                            current.copy(
                                product = Resources.Success(fetched),
                                quantity = 1,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun incrementQuantity() {
        state.update { current ->
            if (!current.canIncrement) current
            else current.copy(quantity = (current.quantity + 1).coerceAtMost(current.maxQuantity))
        }
    }

    private fun decrementQuantity() {
        state.update { current ->
            if (!current.canDecrement) current
            else current.copy(quantity = (current.quantity - 1).coerceAtLeast(1))
        }
    }

    private fun toggleDescription() {
        state.update { it.copy(isDescriptionExpanded = !it.isDescriptionExpanded) }
    }

    private fun toggleWishlist() {
        state.update { it.copy(isWishlisted = !it.isWishlisted) }
    }

    private fun handleAddToCart() {
        val product = state.value.product.data ?: return
        if (!product.isInStock) return
        emitNavigation(ProductDetailsUIEvents.ShowMessageEvent(R.string.home_cart_coming_soon))
    }
}

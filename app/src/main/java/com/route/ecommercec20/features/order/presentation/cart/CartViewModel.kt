package com.route.ecommercec20.features.order.presentation.cart

import androidx.lifecycle.viewModelScope
import com.route.ecommercec20.core.base.BaseViewModel
import com.route.ecommercec20.core.base.Resources
import com.route.ecommercec20.core.network.AppError
import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.order.domain.entity.CartItem
import com.route.ecommercec20.features.order.domain.use_case.AddToCartUseCase
import com.route.ecommercec20.features.order.domain.use_case.GetCartUseCase
import com.route.ecommercec20.features.order.domain.use_case.RemoveFromCartUseCase
import com.route.ecommercec20.features.order.domain.use_case.UpdateCartUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

private const val UPDATE_DEBOUNCE_MS = 300L

@Singleton
class CartViewModel @Inject constructor(
    private val addToCartUseCase: AddToCartUseCase,
    private val getCartUseCase: GetCartUseCase,
    private val removeFromCartUseCase: RemoveFromCartUseCase,
    private val updateCartUseCase: UpdateCartUseCase,
) : BaseViewModel<CartState, CartActions, CartUIEvents>() {

    private var isLoadingCart = false
    private val inFlightAddIds = mutableSetOf<String>()
    private val updateJobs = mutableMapOf<String, Job>()
    private val mutationVersions = mutableMapOf<String, Long>()
    private val confirmedSnapshots = mutableMapOf<String, CartItem?>()

    init {
        doAction(CartActions.GetCartAction)
    }

    override fun createState(): CartState = CartState()

    override fun doAction(action: CartActions) {
        when (action) {
            CartActions.GetCartAction -> getCart()
            is CartActions.AddToCartAction -> addToCart(action.id, action.unitPrice)
            is CartActions.RemoveFromCartAction -> removeFromCart(action.id)
            is CartActions.UpdateCartAction -> updateCart(action.id, action.count)
        }
    }

    private fun getCart() {
        if (isLoadingCart) return
        isLoadingCart = true
        state.update { it.copy(cartStatus = Resources.Loading()) }

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { getCartUseCase() }
            isLoadingCart = false

            when (result) {
                is Results.Success -> {
                    val serverMap = result.data.orEmpty().associateBy { it.id }
                    state.update { current ->
                        val mergedCart = mergeWithPending(serverMap, current)
                        current.copy(
                            cart = mergedCart,
                            cartStatus = Resources.Success(mergedCart.values.toList()),
                        )
                    }
                }

                is Results.Fail -> {
                    state.update { current ->
                        current.copy(cartStatus = Resources.Error(result.error))
                    }
                    emitError(result.error)
                }
            }
        }
    }

    private fun addToCart(id: String, unitPrice: Double) {
        val previousItem = state.value.cart[id]
        if (previousItem != null) {
            updateCart(id, previousItem.count + 1)
            return
        }
        if (id in inFlightAddIds) return

        inFlightAddIds.add(id)
        confirmedSnapshots[id] = null
        val version = nextVersion(id)
        val optimisticItem = CartItem(
            id = id,
            count = 1,
            price = unitPrice.coerceAtLeast(0.0),
        )

        state.update { current ->
            current.copy(
                cart = current.cart + (id to optimisticItem),
                pendingProductIds = current.pendingProductIds + id,
            )
        }

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { addToCartUseCase(id) }
            inFlightAddIds.remove(id)
            if (mutationVersions[id] != version) return@launch

            when (result) {
                is Results.Success -> reconcileSuccess(id, result.data.orEmpty())
                is Results.Fail -> rollbackFailure(id, null, result.error)
            }
        }
    }

    private fun updateCart(id: String, count: Int) {
        if (count <= 0) {
            removeFromCart(id)
            return
        }

        val currentItem = state.value.cart[id]
        if (!confirmedSnapshots.containsKey(id)) {
            confirmedSnapshots[id] = currentItem
        }
        updateJobs[id]?.cancel()

        val version = nextVersion(id)
        val updatedItem = currentItem?.copy(count = count)
            ?: CartItem(id = id, count = count, price = 0.0)

        state.update { current ->
            current.copy(
                cart = current.cart + (id to updatedItem),
                pendingProductIds = current.pendingProductIds + id,
            )
        }

        updateJobs[id] = viewModelScope.launch {
            delay(UPDATE_DEBOUNCE_MS)
            val result = withContext(Dispatchers.IO) { updateCartUseCase(id, count) }
            if (mutationVersions[id] != version) return@launch
            updateJobs.remove(id)

            when (result) {
                is Results.Success -> reconcileSuccess(id, result.data.orEmpty())
                is Results.Fail -> rollbackFailure(id, confirmedSnapshots[id], result.error)
            }
        }
    }

    private fun removeFromCart(id: String) {
        val snapshot = if (confirmedSnapshots.containsKey(id)) {
            confirmedSnapshots[id]
        } else {
            state.value.cart[id]
        } ?: return

        updateJobs.remove(id)?.cancel()
        confirmedSnapshots[id] = snapshot
        val version = nextVersion(id)

        state.update { current ->
            current.copy(
                cart = current.cart - id,
                pendingProductIds = current.pendingProductIds + id,
            )
        }

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { removeFromCartUseCase(id) }
            if (mutationVersions[id] != version) return@launch

            when (result) {
                is Results.Success -> reconcileSuccess(id, result.data.orEmpty())
                is Results.Fail -> rollbackFailure(id, snapshot, result.error)
            }
        }
    }

    private fun reconcileSuccess(id: String, serverItems: List<CartItem>) {
        val serverMap = serverItems.associateBy { it.id }
        confirmedSnapshots.remove(id)
        state.update { current ->
            val remainingPending = current.pendingProductIds - id
            val mergedCart = if (remainingPending.isEmpty()) {
                serverMap
            } else {
                mergeWithPending(serverMap, current.copy(pendingProductIds = remainingPending))
            }
            current.copy(
                cart = mergedCart,
                cartStatus = Resources.Success(mergedCart.values.toList()),
                pendingProductIds = remainingPending,
            )
        }
    }

    private fun rollbackFailure(id: String, fallbackItem: CartItem?, error: AppError?) {
        confirmedSnapshots.remove(id)
        state.update { current ->
            val nextCart = if (fallbackItem != null) {
                current.cart + (id to fallbackItem)
            } else {
                current.cart - id
            }
            current.copy(
                cart = nextCart,
                pendingProductIds = current.pendingProductIds - id,
            )
        }
        emitError(error)
    }

    private fun mergeWithPending(
        serverMap: Map<String, CartItem>,
        current: CartState,
    ): Map<String, CartItem> {
        if (current.pendingProductIds.isEmpty()) return serverMap
        val merged = serverMap.toMutableMap()
        current.pendingProductIds.forEach { pendingId ->
            val localItem = current.cart[pendingId]
            if (localItem != null) {
                merged[pendingId] = localItem
            } else {
                merged.remove(pendingId)
            }
        }
        return merged.toMap()
    }

    private fun nextVersion(id: String): Long {
        val next = (mutationVersions[id] ?: 0L) + 1L
        mutationVersions[id] = next
        return next
    }

    private fun emitError(error: AppError?) {
        if (error == null) return
        when (error) {
            is AppError.UnauthorizedError -> emitNavigation(CartUIEvents.SessionExpiredEvent)
            else -> emitNavigation(CartUIEvents.ShowErrorMessage(error))
        }
    }
}

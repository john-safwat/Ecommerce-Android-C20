# Feature Deep Dive: Cart (Optimistic UI & `ProductCard` Wiring)

> Ground truth: `app/src/main/java/com/route/ecommercec20/features/order/` and `MainActivity.kt`.
> Module boundary: `features/commerce` never imports `features/order`. Cart quantities and primitive callbacks are hoisted in `MainActivity.kt`.

---

## 1. Architecture Overview

```mermaid
flowchart LR
    Main["MainActivity<br/>(@Inject CartViewModel)"] -->|cartState / callbacks| Shell["MainShellView<br/>(cartItemCount)"]
    Main -->|cartQuantities / callbacks| Home["HomeView → ProductsHomeFactoryImpl"]
    Main -->|cartQuantities / callbacks| List["ProductListView → ProductListGrid"]
    Home --> Card["ProductCard + InlineCartStepper"]
    List --> Card
    Main --> VM["@Singleton CartViewModel"]
    VM --> UC["Get/Add/Update/Remove Cart UseCases"]
    UC --> Repo["OrdersRepo / OrdersRepoImpl"]
    Repo --> API["OrderApiClient (/api/v2/cart)"]
    API --> Auth["AuthInterceptor (token header)"]
```

---

## 2. Package & File Layout (`features/order/`)

| Layer | File | Responsibility |
| :--- | :--- | :--- |
| **Data (API)** | `data/datasource/api/OrderApiClient.kt` | Retrofit `/api/v2/cart` endpoints (`GET`, `POST`, `PUT /{id}`, `DELETE /{id}`). |
| **Data (DTOs)** | `data/models/CartResponse.kt`, `AddToCartRequest.kt`, `UpdateCartRequest.kt` | Request/response models. `CartProductResponse.product` uses `JsonElement?` for polymorphic API responses. |
| **Data (Mapper)** | `data/mapper/OrderMapper.kt` | `CartResponse.toCartItems()` with `extractProductId()` supporting string primitives (`POST`) and JSON objects `_id`/`id` (`GET`/`PUT`/`DELETE`). |
| **Data (Repo)** | `data/repo/OrdersRepoImpl.kt` | Wraps `OrderApiClient` calls with `safeCall` and maps to `List<CartItem>`. |
| **Domain** | `domain/entity/CartItem.kt`, `domain/repo/OrdersRepo.kt` | Pure domain entity (`id`, `count`, `price`) and repository interface. |
| **Domain (UseCases)** | `domain/use_case/GetCartUseCase.kt`, `AddToCartUseCase.kt`, `UpdateCartUseCase.kt`, `RemoveFromCartUseCase.kt` | Constructor-injected (`@Inject`) single-responsibility use cases. |
| **Presentation** | `presentation/cart/CartState.kt`, `CartActions.kt`, `CartViewModel.kt` | `@Singleton` MVI ViewModel managing optimistic updates, debouncing, snapshots, and reconciliation. |

---

## 3. MVI Contract

### 3.1 `CartState`
```kotlin
data class CartState(
    val cart: Map<String, CartItem> = emptyMap(),
    val cartStatus: Resources<List<CartItem>> = Resources.Initial(),
    val pendingProductIds: Set<String> = emptySet(),
) {
    val totalItemCount: Int get() = cart.values.sumOf { it.count }
    val totalPrice: Double get() = cart.values.sumOf { it.price * it.count }
}
```

### 3.2 `CartActions` & `CartUIEvents`
```kotlin
sealed interface CartActions {
    data object GetCartAction : CartActions
    data class AddToCartAction(val id: String, val unitPrice: Double = 0.0) : CartActions
    data class RemoveFromCartAction(val id: String) : CartActions
    data class UpdateCartAction(val id: String, val count: Int) : CartActions
}

sealed interface CartUIEvents {
    data class ShowErrorMessage(val error: AppError) : CartUIEvents
    data object SessionExpiredEvent : CartUIEvents
}
```

---

## 4. Optimistic UI & Race-Free Reconciliation

- **Initial & Post-Login Load:** `CartViewModel` dispatches `GetCartAction` in `init {}` and `MainActivity` dispatches it again on successful login navigation (`onHomeNav`).
- **Duplicate `POST` Guard:** `inFlightAddIds` prevents issuing concurrent `POST /api/v2/cart` calls for the same product ID. If the product is already present in `cart`, `AddToCartAction` routes directly to `UpdateCartAction(id, previousItem.count + 1)`.
- **300ms Debounce:** `UpdateCartAction` cancels any pending `Job` for `id`, applies the optimistic count immediately, adds `id` to `pendingProductIds`, and delays `300ms` (`UPDATE_DEBOUNCE_MS`) before calling `UpdateCartUseCase`. Counts `<= 0` delegate to `RemoveFromCartAction`.
- **Pre-Burst Rollback Snapshots:** `confirmedSnapshots[id]` records the last confirmed `CartItem?` before a burst of rapid edits begins. On failure, `rollbackFailure()` restores that snapshot (or removes the item if `null`) and emits `ShowErrorMessage` or `SessionExpiredEvent`.
- **Stale Response Protection:** Each mutation increments a per-product monotonic counter (`mutationVersions[id]`). Responses whose captured `version` no longer matches are discarded.
- **Reconciliation:** On success, `reconcileSuccess()` removes `id` from `pendingProductIds` and merges the authoritative server map with any other still-pending product IDs via `mergeWithPending()`.

---

## 5. `ProductCard` Inline Cart Stepper Wiring

- `ProductCard` (`core/composobles/ProductCard.kt`) remains pure and backward-compatible with new defaulted parameters: `cartQuantity: Int = 0`, `onIncrementCartClick`, `onDecrementCartClick`, `onRemoveFromCartClick`.
- When `cartQuantity <= 0`, it renders `AddToCartCircleButton`.
- When `cartQuantity > 0`, it renders `InlineCartStepper`:
  - At `quantity == 1`: trash icon (`Icons.Outlined.DeleteOutline`, `cd_remove_from_cart`) calling `onRemoveFromCartClick`.
  - At `quantity > 1`: minus icon (`Icons.Rounded.Remove`, `cd_decrease_quantity`) calling `onDecrementCartClick`.
  - Quantity readout (`<testTag>_quantity`).
  - Plus icon (`Icons.Rounded.Add`, `cd_increase_quantity`) calling `onIncrementCartClick`.
- Wired through `MainActivity.kt` → `HomeView` → `ProductsHomeFactoryImpl` and `MainActivity.kt` → `ProductListView` → `ProductListGrid`.

---

## 6. Known Limitations & Security Follow-Ups

- **`SEC-01` (Pre-existing, HIGH):** `NetworkModule.kt` attaches `HttpLoggingInterceptor` (`BODY` and `HEADERS`) unconditionally and `ChuckerInterceptor` does not redact the `token` header. Gate verbose logging behind `BuildConfig.DEBUG` and redact `token` in Chucker.
- **`SEC-04` (Follow-up):** `CartUIEvents.SessionExpiredEvent` is emitted on `AppError.UnauthorizedError` (`401`), but `MainActivity.kt` currently does not navigate back to `LoginRoute` or clear DataStore. Add logout/session-expiry handling and a `ClearCartAction` to clear in-memory cart state on sign-out.
- **Cart Screen UI:** Full Cart screen (`CartView`, checkout flow, coupons) is not yet implemented; only the shared cart state, badge count, and `ProductCard` inline stepper are active.

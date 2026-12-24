# Feature: Product Details Screen (`ProductDetailsView`)

> Packages: `features/commerce/presentation/product_details/`, `features/commerce/domain/`, `features/commerce/data/`.
> Route: `ProductDetailsRoute(productId: String)` ([03-routing.md](./03-routing.md)) — top-level destination pushed above `HomeRoute` / `ProductListRoute` (bottom bar hidden).

---

## 1. Overview

`ProductDetailsView` implements the **Product Details** screen matching `06_product_details.png` backed by `GET /api/v1/products/{productId}`. It provides:

1. **Top App Bar (`RouteTopAppBar`):** Shared center-aligned top bar with RTL-aware back arrow, localized **Product Details** title, optional search button, and optional cart button with badge support.
2. **Product Image Carousel (`ProductImageCarousel`):** `300.dp` rounded `HorizontalPager` loading sanitized HTTPS images via Coil 3 `AsyncImage` (`crossfade(true)`), animated pill page indicators (when `images.size > 1`), placeholder fallback (`Icons.Outlined.ImageNotSupported`) when empty, and floating `FavoriteCircleButton` overlay.
3. **Title & Price Section (`ProductTitlePriceSection`):** 2-line ellipsized product name alongside active formatted EGP price (`product.effectivePrice`) and optional strikethrough original price (`product.price`) when `product.hasDiscount`.
4. **Metrics & Quantity Row (`ProductMetricsQuantityRow`):** Sold count pill badge (`PriceFormatter.formatCount`), star rating with review count (`PriceFormatter.formatRating` + `PriceFormatter.formatCount`), and shared `QuantityStepperPill` bounded to `1..maxQuantity` (disabled when out of stock).
5. **Expandable Description (`ProductDescriptionSection`):** 3-line collapsed description preserving line breaks (`normalizeDescription`), revealing a `48.dp` minimum-height **Read More** / **Read Less** toggle when overflowing or expanded. Hidden entirely when `description.isBlank()`.
6. **Sticky Bottom Checkout Bar (`StickyPriceCheckoutBar`):** Elevated sticky footer displaying live total price (`effectivePrice * quantity`) and **Add to cart** pill CTA (or disabled **Out of stock** when `!product.isInStock`). Only shown when `state.product.status == Status.SUCCESS && currentProduct != null`.
7. **Loading & Error States:** Shimmer skeleton (`ProductDetailsLoadingShimmer`) mirroring the layout geometry for `INITIAL`/`LOADING`, and centered error state (`ProductDetailsErrorView`) with `48.dp` minimum **Retry** button.

### 1.1 Key Design Decisions
- **Unified `CartProductResponse` Entity (No `ProductDetails` Entity):** The existing domain entity `features/commerce/domain/enitites/Product.kt` was expanded in place with default-valued detail fields (`description`, `images`, `ratingsQuantity`, `sold`, `quantityInStock`, `categoryName`, `brandName`) and computed properties (`hasDiscount`, `effectivePrice`, `isInStock`). **No separate `ProductDetails` entity was created.**
- **Intentional Removal of Size & Color Selectors:** Size and Color variant selector rows from the design reference are **intentionally omitted** because the Route E-Commerce API (`GET /api/v1/products/{productId}`) does not return variant metadata (no sizes or color options exist in the backend schema).
- **Option 1 Scope (Pre-Cart / Pre-Wishlist API):**
  - Wishlist heart toggle (`ToggleWishlistAction`) updates local in-memory `ProductDetailsState.isWishlisted` only (not persisted or synced to `/api/v1/wishlist`).
  - **Add to cart** (`AddToCartAction`), top-bar **Search** (`ClickSearchAction`), and top-bar **Cart** (`ClickCartAction`) emit localized "coming soon" snackbars (`R.string.home_cart_coming_soon`, `R.string.product_details_search_coming_soon`) when navigation callbacks are omitted in `MainActivity.kt`.

---

## 2. Clean Architecture & MVI Flow

```mermaid
flowchart TD
    Home["HomeView (onProductClick)"] -->|"ProductDetailsRoute(productId)"| MainAct["MainActivity.kt"]
    PL["ProductListView (onProductClick)"] -->|"ProductDetailsRoute(productId)"| MainAct
    MainAct --> View["ProductDetailsView"]
    View -->|ProductDetailsActions| VM["ProductDetailsViewModel<br/>(SavedStateHandle.toRoute)"]
    VM -->|StateFlow ProductDetailsState| View
    VM -->|SharedFlow ProductDetailsUIEvents| View
    VM -->|"productId.isValidProductId()"| Val["Validation.kt"]
    VM --> UC["GetProductDetailsUseCase"]
    UC --> Repo["CommerceRepo"]
    Repo -.implemented by.-> RepoImpl["CommerceRepoImpl<br/>(isValidProductId + safeCall)"]
    RepoImpl --> API["CommerceApiClient<br/>GET /api/v1/products/{productId}"]
    RepoImpl --> Mapper["CommerceMapper<br/>toProduct() + HTTPS/finite guards"]
```

---

## 3. Data & Domain Layer

### 3.1 API Endpoint (`CommerceApiClient.kt`)
```kotlin
@GET("/api/v1/products/{productId}")
suspend fun getProductDetails(@Path("productId") productId: String): ProductDetailsResponse
```

### 3.2 DTO (`ProductDetailsResponse.kt`)
- **File:** `app/src/main/java/com/route/ecommercec20/features/commerce/data/models/ProductDetailsResponse.kt`
- Single-object Gson DTO (`data: Data?`) with nullable `@SerializedName` properties: `_id` (`mongoId`), `id`, `title`, `slug`, `description`, `price`, `priceAfterDiscount`, `imageCover`, `images`, `ratingsAverage`, `ratingsQuantity`, `sold`, `quantity`, `category` (`ProductsResponse.Data.Category?`), and `brand` (`ProductsResponse.Data.Brand?`).

### 3.3 Mapper (`CommerceMapper.kt`)
- `ProductDetailsResponse.toProduct(): Product?` resolves `id` from `id` falling back to `_id` (`mongoId`), returning `null` if `data == null` or both identifiers are blank.
- `buildOrderedImages(imageCover, images)` places the cover image first, filters via `sanitizeImageUrl()`, and deduplicates with `.distinct()`.
- `sanitizeImageUrl(raw)` parses via `java.net.URI` and accepts only URLs with `scheme == "https"` (case-insensitive) and a non-blank host (`SEC-05`).
- `safeNonNegative()` requires `Double.isFinite()` and clamps `>= 0.0` (default `0.0`); `safeRating()` requires `Double.isFinite()` and clamps `0.0..5.0` (default `0.0`) (`SEC-04`).
- `normalizeDescription(raw)` replaces `\t` with `": "`, trims each line, and preserves line breaks.
- `ProductsResponse.toProducts()` was updated to share these same `sanitizeImageUrl`, `buildOrderedImages`, `safeNonNegative`, and `safeRating` guards and populate the unified `CartProductResponse` fields.

### 3.4 Unified Domain Entity (`Product.kt`)
- **File:** `app/src/main/java/com/route/ecommercec20/features/commerce/domain/enitites/Product.kt`
```kotlin
data class Product(
    val id: String,
    val name: String,
    val image: String,
    val price: Double,
    val priceAfterDiscount: Double,
    val rating: Double,
    val description: String = "",
    val images: List<String> = emptyList(),
    val ratingsQuantity: Int = 0,
    val sold: Long = 0L,
    val quantityInStock: Int = 0,
    val categoryName: String = "",
    val brandName: String = "",
) {
    val hasDiscount: Boolean get() = priceAfterDiscount > 0.0 && priceAfterDiscount < price
    val effectivePrice: Double get() = if (hasDiscount) priceAfterDiscount else price
    val isInStock: Boolean get() = quantityInStock > 0
}
```

### 3.5 Repository & Use Case
- **`CommerceRepo.getProductDetails(productId: String): Results<Product>`**
- **`CommerceRepoImpl.getProductDetails(productId: String)`:** Trims and validates via `String.isValidProductId()` (`SEC-08`); wraps Retrofit call in `safeCall`; returns static `AppError.NotFoundError("Product not found", NoSuchElementException("Product details payload missing"))` when `toProduct()` returns `null` (`SEC-09`).
- **`GetProductDetailsUseCase`** (`features/commerce/domain/use_case/GetProductDetailsUseCase.kt`): `suspend operator fun invoke(productId: String): Results<Product>`.

---

## 4. Presentation Layer Contracts

### 4.1 `ProductDetailsState` (`ProductDetailsState.kt`)
```kotlin
data class ProductDetailsState(
    val product: Resources<Product> = Resources.Initial(),
    val isWishlisted: Boolean = false,
    val quantity: Int = 1,
    val isDescriptionExpanded: Boolean = false,
    val addToCartStatus: Resources<Unit> = Resources.Initial(),
) {
    private val currentProduct: Product? get() = product.data
    val maxQuantity: Int get() = currentProduct?.quantityInStock?.coerceAtLeast(1) ?: 1
    val totalPrice: Double get() = (currentProduct?.effectivePrice ?: 0.0) * quantity
    val canDecrement: Boolean get() = (currentProduct?.isInStock == true) && quantity > 1
    val canIncrement: Boolean get() = (currentProduct?.isInStock == true) && quantity < maxQuantity
}
```

### 4.2 `ProductDetailsActions` & `ProductDetailsUIEvents` (`ProductDetailsActions.kt`)
```kotlin
sealed interface ProductDetailsActions {
    data object RetryLoadProductAction : ProductDetailsActions
    data object IncrementQuantityAction : ProductDetailsActions
    data object DecrementQuantityAction : ProductDetailsActions
    data object ToggleDescriptionAction : ProductDetailsActions
    data object ToggleWishlistAction : ProductDetailsActions
    data object AddToCartAction : ProductDetailsActions
    data object NavigateBackAction : ProductDetailsActions
    data object ClickSearchAction : ProductDetailsActions
    data object ClickCartAction : ProductDetailsActions
}

sealed interface ProductDetailsUIEvents {
    data object NavigateBackEvent : ProductDetailsUIEvents
    data object NavigateToSearchEvent : ProductDetailsUIEvents
    data object NavigateToCartEvent : ProductDetailsUIEvents
    data class ShowMessageEvent(@param:StringRes val messageResId: Int) : ProductDetailsUIEvents
    data class ShowErrorEvent(val error: AppError) : ProductDetailsUIEvents
}
```

### 4.3 `ProductDetailsViewModel` (`ProductDetailsViewModel.kt`)
- Extends `BaseViewModel<ProductDetailsState, ProductDetailsActions, ProductDetailsUIEvents>`, annotated `@HiltViewModel`.
- Extracts `productId = savedStateHandle.toRoute<ProductDetailsRoute>().productId.trim()` and calls `loadProductDetails()` in `init`.
- Validates `productId.isValidProductId()` before issuing a network call; sets `Resources.Error(AppError.BadRequestError(...))` on invalid format.
- Guards duplicate loads (`if (state.value.product.status == Status.LOADING) return`) and launches on `viewModelScope.launch(Dispatchers.IO)`.
- Resets `quantity = 1` on successful fetch; guards `incrementQuantity`/`decrementQuantity` with `canIncrement`/`canDecrement`.
- `handleAddToCart()` no-ops if product is missing or `!product.isInStock`; otherwise emits `ShowMessageEvent(R.string.home_cart_coming_soon)`.

---

## 5. Composables

### 5.1 Shared Core Composables Added (`core/composobles/`)
Catalogued with full parameter signatures in [04-theme-and-ui-components.md](./04-theme-and-ui-components.md):
- `RouteTopAppBar` (`core/composobles/RouteTopAppBar.kt`)
- `QuantityStepperPill` (`core/composobles/QuantityStepperPill.kt`)
- `StickyPriceCheckoutBar` (`core/composobles/StickyPriceCheckoutBar.kt`)

### 5.2 Feature Composables (`features/commerce/presentation/product_details/`)

| Composable | File | Visibility | Purpose |
| :--- | :--- | :--- | :--- |
| `ProductDetailsView` | `ProductDetailsView.kt` | `public` | Hilt entry point collecting state/events, snackbar host, and optional `onSearchClick`/`onCartClick` callbacks. |
| `ProductDetailsContent` | `ProductDetailsView.kt` | `internal` | Stateless `Scaffold` (`testTagsAsResourceId = true`) rendering top bar, body states, and conditional sticky bottom bar. |
| `ProductDetailsLoadedBody` | `ProductDetailsView.kt` | `private` | Vertically scrollable column combining carousel, title/price, metrics/quantity row, and optional description. |
| `ProductImageCarousel` | `ProductDetailsComposables.kt` | `internal` | `300.dp` `HorizontalPager` with Coil 3 `AsyncImage`, empty-image fallback, animated indicators, and `FavoriteCircleButton`. |
| `PagerIndicators` | `ProductDetailsComposables.kt` | `private` | Animated dot/pill page indicators (`24.dp` active pill vs `8.dp` outlined circle). |
| `ProductTitlePriceSection` | `ProductDetailsComposables.kt` | `internal` | 2-line title, active EGP price, and optional strikethrough original price. |
| `ProductMetricsQuantityRow` | `ProductDetailsComposables.kt` | `internal` | Sold pill badge, star rating/review summary, and `QuantityStepperPill`. |
| `ProductDescriptionSection` | `ProductDetailsComposables.kt` | `internal` | Animated expandable description (3 lines collapsed) with overflow-aware **Read More** / **Read Less** toggle. |
| `ProductDetailsLoadingShimmer` | `ProductDetailsStateViews.kt` | `internal` | Shimmer skeleton mirroring the hero image, title/price, metrics/stepper, and description lines. |
| `ProductDetailsErrorView` | `ProductDetailsStateViews.kt` | `internal` | Centered error view with icon, localized title, optional message, and `48.dp` **Retry** button. |

**Previews:** `ProductDetailsPopulatedPreview`, `ProductDetailsDiscountedPreview`, `ProductDetailsOutOfStockPreview`, `ProductDetailsLoadingPreview`, `ProductDetailsErrorPreview`.

---

## 6. UI Automation `testTag`s & Localization

All `testTag`s and EN/AR strings for this screen and its shared core composables are registered in [04-theme-and-ui-components.md](./04-theme-and-ui-components.md) (§3 and §4).

---

## 7. Edge Cases & Security Hardening

| Case / Finding | Handling |
| :--- | :--- |
| **Invalid `productId` (`SEC-08`)** | Trimmed and matched against `^[a-zA-Z0-9_-]{1,64}$` (`Validation.isValidProductId()`) in both ViewModel and Repository; returns `AppError.BadRequestError` without calling API. |
| **Missing / null payload (`SEC-09`)** | Static `AppError.NotFoundError("Product not found", NoSuchElementException("Product details payload missing"))` — never interpolates raw input. |
| **Non-finite `Double` (`SEC-04`)** | `safeNonNegative()` and `safeRating()` reject `NaN`/`Infinity` and clamp negative/out-of-range values. |
| **Non-HTTPS / malformed image URL (`SEC-05`)** | `sanitizeImageUrl()` parses via `java.net.URI` and keeps only `https` URLs with a non-blank host. |
| **Empty `images` list** | Falls back to `product.image`; if still empty, displays `Icons.Outlined.ImageNotSupported` placeholder inside carousel. |
| **Blank `description`** | Description section is omitted entirely instead of showing an empty heading. |
| **Out of stock (`quantityInStock <= 0`)** | Stepper disabled (`canDecrement = false`, `canIncrement = false`, `enabled = false`); bottom CTA shows disabled **Out of stock**. |
| **Missing discount** | Original strikethrough price hidden unless `priceAfterDiscount > 0.0 && priceAfterDiscount < price`. |
| **Stage 4 Security Audit** | **PASS** — `0 CRITICAL` / `0 HIGH` in Product Details scope. Pre-existing baseline findings (`SEC-01` `HttpLoggingInterceptor`, `SEC-02` Auth state defaults, `SEC-03` DataStore backup, `SEC-06` `usesCleartextTraffic`, `SEC-07` R8 `packageScope`) were outside scope and intentionally left untouched. |

---

## 8. Follow-Ups
- Integrate Wishlist API (`POST`/`DELETE /api/v1/wishlist`) and shared wishlist state so `isWishlisted` persists across screens and sessions.
- Integrate Cart v2 API (`POST /api/v2/cart`, `PUT /api/v2/cart/{productId}` when `quantity > 1`) and wire `onCartClick` / `cartItemCount` into `RouteTopAppBar`.
- Wire `onSearchClick` once the dedicated Search destination is implemented.
- Optional Stage 3 QA tests (`ProductDetailsViewModelTest`, `CommerceMapperTest`, `ValidationTest` for `isValidProductId()`, Compose UI tests) were not requested in this delivery.

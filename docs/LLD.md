# Low-Level Design (LLD) Document
## Route E-Commerce Mobile Application (`com.route.ecommercec20`)

| Document Metadata | Details |
| :--- | :--- |
| **Application ID** | `com.route.ecommercec20` |
| **Architecture Pattern** | Feature-based Clean Architecture + Unidirectional Data Flow (MVI / MVVM) |
| **Language & UI** | Kotlin 2.2.10, Jetpack Compose (BOM `2026.02.01`), Material 3 |
| **DI / Async / Networking** | Dagger Hilt 2.61 (KSP), Coroutines & Flow, Retrofit 3.0.0 + OkHttp + Gson, Chucker |
| **Image Loading** | Coil 3.3.0 (`coil-compose`, `coil-network-okhttp` — separate unauthenticated `OkHttpClient`) |
| **Navigation & Storage** | Navigation Compose 2.10.2 (Kotlinx Serialization), DataStore Preferences 1.3.0 |
| **Related Docs** | [BRD.md](./BRD.md), [PRD.md](./PRD.md), [API_REFERENCE.md](./API_REFERENCE.md), [Postman Collection](./api/Route_Ecommerce_App.postman_collection.json) |

---

## 1. Architectural Overview

The codebase follows a **Feature-First Clean Architecture** with three strict layers per feature (`presentation`, `domain`, `data`) and a shared `core` module.

```mermaid
flowchart LR
    subgraph Presentation["Presentation Layer (Compose + MVI)"]
        View["Composable Screen"] -->|Action A| VM["BaseViewModel<S, A, UIE>"]
        VM -->|StateFlow S| View
        VM -->|SharedFlow UIE| View
    end

    subgraph Domain["Domain Layer (Pure Kotlin)"]
        UC["UseCase"]
        RepoInt["Repository Interface"]
        Entity["Domain Entity"]
    end

    subgraph Data["Data Layer"]
        RepoImpl["Repository Impl"]
        RemoteDS["Retrofit API Client"]
        LocalDS["DataStore LocalDataSource"]
        Mapper["DTO <-> Entity Mapper"]
    end

    VM --> UC
    UC --> RepoInt
    RepoImpl -.implements.-> RepoInt
    RepoImpl --> RemoteDS
    RepoImpl --> LocalDS
    RepoImpl --> Mapper
```

### 1.1 Unidirectional Data Flow (`BaseViewModel`)
All ViewModels extend `com.route.ecommercec20.core.base.BaseViewModel<S, A, UIE>`:
- **`S` (State):** Immutable Kotlin `data class` exposed via `stateFlow: StateFlow<S>`, collected in Compose using `collectAsStateWithLifecycle()`.
- **`A` (Action):** Sealed interface representing user intents dispatched via `doAction(action: A)`.
- **`UIE` (UI Event):** One-shot events (navigation, snackbars) emitted via `uiEvents: SharedFlow<UIE>`.
- **`Resources<out T>`:** Wrapper sealed class (`Initial`, `Loading`, `Success(data)`, `Error(appError)`) embedded in screen states for async operations.

> **Note:** `BaseViewModel.emitNavigation()` launches on `viewModelScope.launch { _events.emit(event) }` so event emission is properly scoped to the ViewModel lifecycle. Unused `features.auth.*` imports were also removed from `BaseViewModel.kt` to preserve the `core/` → `features/` boundary.

---

## 2. Package Structure

```text
com.route.ecommercec20/
├── CommerceApp.kt                          # @HiltAndroidApp Application class
├── MainActivity.kt                         # Single-activity Compose host + NavHost
├── core/
│   ├── base/
│   │   ├── BaseViewModel.kt                # Generic MVI ViewModel base
│   │   └── Resources.kt                    # Initial / Loading / Success / Error wrapper
│   ├── composobles/                        # Shared UI primitives (note actual package spelling)
│   │   ├── Spacing.kt                      # [Implemented] Standardized vertical/horizontal spacers
│   │   ├── RouteBrandHeader.kt             # [Implemented] Shared Route logo / optional back+title + search pill + cart badge
│   │   ├── RouteBottomNavBar.kt            # [Implemented] 4-tab rounded #004182 bottom navigation bar
│   │   ├── TabTemplatePlaceholder.kt       # [Implemented] Reusable branded tab placeholder template
│   │   ├── FavoriteCircleButton.kt         # [Implemented] Reusable 32.dp circular heart toggle button
│   │   ├── ProductCard.kt                  # [Implemented] Pure core/ reusable product card (Coil 3, optional subtitle, InlineCartStepper)
│   │   ├── shimmer/ShimmerModifier.kt      # [Implemented] Modifier.shimmerEffect() skeleton animation
│   │   ├── RouteTopAppBar.kt               # [Implemented] Center-aligned top bar with back, search & badged cart
│   │   ├── QuantityStepperPill.kt          # [Implemented] Reusable primary pill (- count +) control
│   │   └── StickyPriceCheckoutBar.kt       # [Implemented] Elevated sticky bottom total price + CTA bar
│   ├── datastore/
│   │   └── LocalStorageService.kt          # DataStore<Preferences> wrapper (TOKEN, USER)
│   ├── di/
│   │   ├── NetworkModule.kt                # OkHttp, AuthInterceptor, Retrofit, Gson
│   │   ├── StorageModule.kt                # DataStore & LocalStorageService
│   │   ├── AuthModule.kt                   # Auth API, LocalDS, Repo
│   │   ├── CommerceModule.kt               # [Implemented] CommerceApiClient, CommerceRepo binding
│   │   ├── WishlistModule.kt               # [Planned] Wishlist API, Repo, UseCases
│   │   └── OrderModule.kt                  # [Implemented] OrderApiClient, OrdersRepo -> OrdersRepoImpl binding
│   ├── network/
│   │   ├── AuthInterceptor.kt              # Injects `token` header from DataStore
│   │   ├── AppError.kt                     # Sealed error hierarchy (Network, 4xx, 5xx)
│   │   ├── Results.kt                      # Sealed interface Success / Fail
│   │   └── SafeCall.kt                     # try/catch + HttpException JSON parser
│   ├── routes/
│   │   └── AppRoutes.kt                    # @Serializable type-safe navigation routes
│   ├── theme/
│   │   ├── AppColors.kt                    # Brand color tokens
│   │   ├── AppTheme.kt                     # Material 3 ColorScheme & Shapes
│   │   └── AppTypo.kt                      # Roboto typography scale
│   └── utils/
│       ├── Validation.kt                   # Email, Password, Name, Egyptian Phone, Product ID allowlist regex
│       └── PriceFormatter.kt               # [Implemented] Locale-aware amount, rating & count formatting utility
└── features/
    ├── splash/
    │   └── presentation/                   # SplashView, SplashViewModel (token check)
    ├── auth/                               # [Implemented] Login, Register (+ ForgotPwd)
    │   ├── data/                           # AuthApiClient, AuthLocalDatasource, DTOs, Mapper, AuthRepoImpl
    │   ├── domain/                         # User, AuthRepo, LoginUserUseCase, RegisterUserUseCase
    │   └── presentation/                   # login/, register/, forgot_password/, composables/
    ├── commerce/
    │   ├── data/                           # [Implemented] CommerceApiClient, DTOs (Categories, SubCategories, Products, ProductDetails), CommerceMapper, CommerceRepoImpl
    │   ├── domain/                         # [Implemented] Category, SubCategory, Product, PaginatedProducts, HomeSection, CommerceRepo, UseCases (GetHomeData, GetCategories, GetSubCategories, GetProducts, GetProductDetails)
    │   └── presentation/
    │       ├── main/                       # [Implemented] HomeTab, MainShellView (Scaffold + Header + BottomNav)
    │       ├── home/                       # [Implemented] HomeView, HomeViewModel, HomeState, HomeActions
    │       │   └── sections_factory/       # HomeSectionsFactory, Banners/Categories/ProductsHomeFactoryImpl
    │       ├── categories/                 # [Implemented] CategoriesView, CategoriesViewModel, CategoriesState, CategoriesActions, CategoriesComposables, CategoriesStateViews
    │       ├── product_list/               # [Implemented] ProductListView, ProductListViewModel, ProductListState, ProductListActions, ProductListStateViews
    │       └── product_details/            # [Implemented] ProductDetailsView, ProductDetailsViewModel, ProductDetailsState, ProductDetailsActions, ProductDetailsComposables, ProductDetailsStateViews
    ├── wishlist/
    │   ├── data/                           # [Planned] WishlistApiClient, DTOs, WishlistRepoImpl
    │   ├── domain/                         # [Planned] WishlistRepo, GetWishlistUseCase, ToggleWishlistUseCase
    │   └── presentation/                   # [Implemented template] WishlistView (+ planned WishlistViewModel, WishlistState)
    ├── order/
    │   ├── data/                           # [Implemented] OrderApiClient (/api/v2/cart), CartResponse (JsonElement?), Add/Update DTOs, OrderMapper, OrdersRepoImpl
    │   ├── domain/                         # [Implemented] CartItem, OrdersRepo, GetCart/AddToCart/UpdateCart/RemoveFromCart UseCases
    │   └── presentation/cart/              # [Implemented] @Singleton CartViewModel, CartState, CartActions, CartUIEvents (optimistic UI)
    └── profile/
        └── presentation/                   # [Implemented template] ProfileView (+ planned ProfileViewModel)
```

---

## 3. Navigation Design (`AppRoutes.kt`)

Type-safe Kotlinx Serialization routes for `androidx.navigation.compose.NavHost`:

```kotlin
@Serializable object SplashRoute
@Serializable object LoginRoute
@Serializable object RegisterRoute
@Serializable object ForgotPasswordRoute

// Authenticated Main Shell containing the 4 Bottom Navigation tabs
@Serializable object HomeRoute

@Serializable
data class ProductListRoute(
    val categoryId: String? = null,
    val subCategoryId: String? = null,
    val title: String? = null,
)

@Serializable
data class ProductDetailsRoute(val productId: String)

@Serializable object CartRoute

@Serializable
data class CheckoutRoute(val cartId: String, val totalPrice: Double)
```

**Back-Stack Rules:**
- `SplashRoute` → `LoginRoute` or `HomeRoute`: `popUpTo<SplashRoute> { inclusive = true }`.
- `LoginRoute` → `HomeRoute`: `popUpTo<LoginRoute> { inclusive = true }`.
- `Profile` Logout → `LoginRoute`: `popUpTo(0) { inclusive = true }` after clearing `LocalKey.TOKEN` & `LocalKey.USER`.

### 3.1 Main Tabbed Shell (`HomeRoute` → `MainShellView`) & Pushed Routes
Currently implemented routes in `core/routes/AppRoutes.kt` are `LoginRoute`, `RegisterRoute`, `HomeRoute`, `ProductListRoute`, and `ProductDetailsRoute` (see [03-routing.md](./03-routing.md), [13-feature-home-shell.md](./13-feature-home-shell.md), and [13-feature-product-list.md](./13-feature-product-list.md)).

- `composable<HomeRoute>` in `MainActivity.kt` renders `MainShellView` (`features/commerce/presentation/main/MainShellView.kt`), passing the four feature tab screens via slot lambdas (`homeContent`, `categoriesContent`, `wishlistContent`, `profileContent`) so `commerce`, `wishlist`, and `profile` never import each other.
- `HomeView.onCategoryClick`, `CategoriesView.onCategoryShopNow` (**Shop Now** / **Shop All**), and `CategoriesView.onSubCategoryClick` navigate to `ProductListRoute` pushed above `HomeRoute` (bottom bar hidden).
- `HomeView.onProductClick` and `ProductListView.onProductClick` navigate to `ProductDetailsRoute(productId)` pushed above the current destination (bottom bar hidden; see [13-feature-product-details.md](./13-feature-product-details.md)).
- `HomeTab` (`HOME`, `CATEGORIES`, `WISHLIST`, `PROFILE`) drives `RouteBottomNavBar` and toggles `RouteBrandHeader` via `AnimatedVisibility(visible = selectedTab.showsSearchHeader)` (`PROFILE` sets `showsSearchHeader = false`).
- `selectedTab` and `searchQuery` survive configuration changes via `rememberSaveable`; per-tab UI state is preserved via `rememberSaveableStateHolder().SaveableStateProvider(key = selectedTab.name)`.
- `BackHandler(enabled = selectedTab != HomeTab.HOME)` returns non-Home tabs to `HomeTab.HOME` before exiting.
- Shared header, bottom bar, and placeholder primitives are catalogued in [04-theme-and-ui-components.md](./04-theme-and-ui-components.md).

---

## 4. Networking & API Specifications

**Base URL:** `https://ecommerce.routemisr.com`

### 4.1 Authentication Interceptor (`AuthInterceptor.kt`)
Route's `/api/v1/cart`, `/api/v1/wishlist`, and `/api/v1/orders` endpoints require the JWT in the **`token`** HTTP header (not `Authorization: Bearer`).

```kotlin
class AuthInterceptor @Inject constructor(
    private val localStorageService: LocalStorageService
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking {
            localStorageService.readData(LocalKey.TOKEN).firstOrNull()
        }
        val request = chain.request().newBuilder().apply {
            if (!token.isNullOrBlank()) {
                addHeader("token", token)
            }
        }.build()
        return chain.proceed(request)
    }
}
```
> **Security Note:** Gate `HttpLoggingInterceptor` behind `BuildConfig.DEBUG` so request bodies and JWT tokens are never written to Logcat in release builds.

### 4.2 REST API Endpoints Matrix (Aligned with Postman Collection)

For full request/response schemas and all 41 endpoints across 11 resource groups, see [API_REFERENCE.md](./API_REFERENCE.md) and [Route_Ecommerce_App.postman_collection.json](./api/Route_Ecommerce_App.postman_collection.json).

| Resource Group | Method | Endpoint | Auth (`token`) | Request Body / Query Params |
| :--- | :--- | :--- | :--- | :--- |
| **Auth** | `POST` | `/api/v1/auth/signup` | No | `RegisterRequestDto(name, email, password, rePassword, phone)` |
| **Auth** | `POST` | `/api/v1/auth/signin` | No | `LoginRequestDto(email, password)` |
| **Auth** | `GET` | `/api/v1/auth/verifyToken` | Yes | — |
| **Auth** | `POST` | `/api/v1/auth/forgotPasswords` | No | `{ "email" }` |
| **Auth** | `POST` | `/api/v1/auth/verifyResetCode` | No | `{ "resetCode" }` |
| **Auth** | `PUT` | `/api/v1/auth/resetPassword` | No | `{ "email", "newPassword" }` |
| **Users** | `PUT` | `/api/v1/users/changeMyPassword` | Yes | `{ "currentPassword", "password", "rePassword" }` |
| **Users** | `PUT` | `/api/v1/users/updateMe/` | Yes | `{ "name", "email", "phone" }` |
| **Categories** | `GET` | `/api/v1/categories` | No | `?limit=&page=&keyword=` |
| **Categories** | `GET` | `/api/v1/categories/{id}` | No | Path `id` |
| **SubCategories** | `GET` | `/api/v1/categories/{id}/subcategories` | No | Path `id` |
| **SubCategories** | `GET` | `/api/v1/subcategories` / `/{id}` | No | `?limit=` |
| **Brands** | `GET` | `/api/v1/brands` / `/{id}` | No | `?limit=&keyword=` |
| **Products** | `GET` | `/api/v1/products` | No | `?limit=&page=&sort=&category[in]=&subcategory[in]=` (API also documents `fields`, `price[gte]`, `price[lte]`, `brand`; note `?keyword=` returns `0` results on Route backend — see [09-network-layer.md](./09-network-layer.md)) |
| **Products** | `GET` | `/api/v1/products/{id}` | No | Path `id` |
| **Wishlist** | `GET` / `POST` / `DELETE` | `/api/v1/wishlist` & `/{productId}` | Yes | `POST`: `{ "productId" }` |
| **Addresses** | `GET` / `POST` / `DELETE` | `/api/v1/addresses` & `/{addressId}` | Yes | `POST`: `{ "name", "details", "phone", "city" }` |
| **Cart (v2 — Preferred)** | `GET` / `POST` / `PUT` / `DELETE` | `/api/v2/cart`, `/{productId}`, `/applyCoupon` | Yes | `POST`: `{ "productId" }`, `PUT /{id}`: `{ "count": Int }`, `PUT /applyCoupon`: `{ "couponName" }`, `DELETE /api/v2/cart` (clear) |
| **Cart (v1 — Legacy)** | `GET` / `POST` / `PUT` / `DELETE` | `/api/v1/cart` & `/{productId}` | Yes | `PUT /{id}`: `{ "count": String }` |
| **Reviews** | `GET` / `POST` / `PUT` / `DELETE` | `/api/v1/products/{id}/reviews`, `/api/v1/reviews/{reviewId}` | `POST`/`PUT`/`DELETE`: Yes | `{ "review": String, "rating": Int }` |
| **Orders (v2 COD)** | `POST` | `/api/v2/orders/{cartId}` | Yes | `{ "shippingAddress": { details, phone, city, postalCode } }` |
| **Orders (v1 COD / Online)** | `POST` | `/api/v1/orders/{cartId}` & `/api/v1/orders/checkout-session/{cartId}?url=` | Yes | `{ "shippingAddress": { details, phone, city } }` |
| **Orders (History)** | `GET` | `/api/v1/orders/user/{userId}` | No | Path `userId` |

---

## 5. Data Models & Domain Entities

### 5.1 Domain Entities (Pure Kotlin — no Gson/Retrofit annotations)

```kotlin
data class Category(
    val id: String,
    val name: String,
    val slug: String,
    val imageUrl: String
)

data class SubCategory(
    val id: String,
    val name: String,
    val categoryId: String,
    val imageUrl: String? = null
)

// Implemented in features/commerce/domain/enitites/Product.kt (unified entity — NO separate ProductDetails entity)
data class Product(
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

// Implemented in features/commerce/domain/enitites/PaginatedProducts.kt
data class PaginatedProducts(
    val products: List<Product>,
    val currentPage: Int,
    val numberOfPages: Int,
    val nextPage: Int?,
) {
    val hasNextPage: Boolean get() = nextPage != null && currentPage < numberOfPages
}

data class Cart(
    val cartId: String,
    val numOfCartItems: Int,
    val totalCartPrice: Double,
    val items: List<CartItem>
)

data class CartItem(
    val id: String,
    val productId: String,
    val title: String,
    val imageCoverUrl: String,
    val unitPrice: Double,
    val count: Int,
    val selectedColorName: String? = null,
    val selectedColorHex: Long? = null,
    val selectedSize: String? = null
) {
    val lineTotal: Double get() = unitPrice * count
}

data class Brand(
    val id: String,
    val name: String,
    val slug: String,
    val imageUrl: String
)

data class UserAddress(
    val id: String,
    val name: String,
    val details: String,
    val phone: String,
    val city: String
)

data class ProductReview(
    val id: String,
    val review: String,
    val rating: Double,
    val userId: String,
    val userName: String,
    val productId: String,
    val createdAt: String
)
```

### 5.2 Shared Generic API Response DTOs

```kotlin
data class PaginatedResponseDto<T>(
    @SerializedName("results") val results: Int?,
    @SerializedName("metadata") val metadata: MetadataDto?,
    @SerializedName("data") val data: List<T>?
)

data class MetadataDto(
    @SerializedName("currentPage") val currentPage: Int?,
    @SerializedName("numberOfPages") val numberOfPages: Int?,
    @SerializedName("limit") val limit: Int?,
    @SerializedName("nextPage") val nextPage: Int?
)

data class SingleDataResponseDto<T>(
    @SerializedName("data") val data: T?
)
```

---

## 6. Presentation Layer Contracts (State, Actions & Events)

### 6.1 Categories Screen
```kotlin
data class CategoriesState(
    val categories: Resources<List<Category>> = Resources.Initial(),
    val selectedCategory: Category? = null,
    val subcategories: Resources<List<SubCategory>> = Resources.Initial(),
    val searchQuery: String = "",
) {
    val filteredSubCategories: List<SubCategory>
}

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
```
See [13-feature-categories.md](./13-feature-categories.md) for full `CategoriesViewModel` caching, job-cancellation, and UI component details.

### 6.2 Product List Screen
```kotlin
data class ProductListState(
    val title: String = "",
    val categoryId: String? = null,
    val subCategoryId: String? = null,
    val isShowingCategoryFallback: Boolean = false,
    val products: Resources<List<Product>> = Resources.Initial(),
    val searchQuery: String = "",
    val favoriteProductIds: Set<String> = emptySet(),
    val currentPage: Int = 1,
    val hasNextPage: Boolean = false,
    val isLoadingMore: Boolean = false,
    val loadMoreError: AppError? = null,
) {
    val canFallbackToCategory: Boolean
    val filteredProducts: List<Product>
}

sealed interface ProductListActions {
    data object LoadProductsAction : ProductListActions
    data object RetryAction : ProductListActions
    data object LoadNextPageAction : ProductListActions
    data object FallbackToCategoryAction : ProductListActions
    data class UpdateSearchQueryAction(val query: String) : ProductListActions
    data class ClickProductAction(val product: Product) : ProductListActions
    data class ToggleFavoriteAction(val product: Product) : ProductListActions
    data class AddToCartAction(val product: Product) : ProductListActions
    data object ClickCartAction : ProductListActions
    data object ClickBackAction : ProductListActions
}

sealed interface ProductListUIEvents {
    data object NavigateBackEvent : ProductListUIEvents
    data class NavigateToProductDetailsEvent(val productId: String) : ProductListUIEvents
    data object NavigateToCartEvent : ProductListUIEvents
    data class ShowMessageEvent(@param:StringRes val messageResId: Int) : ProductListUIEvents
}
```
See [13-feature-product-list.md](./13-feature-product-list.md) for `ProductListViewModel` pagination, subcategory fallback, `GetProductsUseCase`, `CommerceRepo.getProductsPage`, and UI states.

### 6.3 Product Details Screen
> **Design Decisions:** Uses the unified `CartProductResponse` entity directly (no separate `ProductDetails` entity). **Size & Color selectors were intentionally removed** because the Route E-Commerce API (`/api/v1/products/{id}`) does not return variant metadata. In Option 1 scope, wishlist toggling is local in-memory state and Add to Cart / Search / Cart header actions show localized "coming soon" snackbars.

```kotlin
data class ProductDetailsState(
    val product: Resources<Product> = Resources.Initial(),
    val isWishlisted: Boolean = false,
    val quantity: Int = 1,
    val isDescriptionExpanded: Boolean = false,
    val addToCartStatus: Resources<Unit> = Resources.Initial(),
) {
    val maxQuantity: Int
        get() = product.data?.quantityInStock?.coerceAtLeast(1) ?: 1

    val totalPrice: Double
        get() = (product.data?.effectivePrice ?: 0.0) * quantity

    val canDecrement: Boolean
        get() = (product.data?.isInStock == true) && quantity > 1

    val canIncrement: Boolean
        get() = (product.data?.isInStock == true) && quantity < maxQuantity
}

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
See [13-feature-product-details.md](./13-feature-product-details.md) for full `ProductDetailsViewModel`, image carousel, `testTag`s, Option 1 scope, and security hardening details.

### 6.4 Wishlist Screen
```kotlin
data class WishlistState(
    val items: Resources<List<Product>> = Resources.Initial(),
    val searchQuery: String = "",
    val busyProductIds: Set<String> = emptySet()
)

sealed interface WishlistAction {
    data object LoadWishlist : WishlistAction
    data class RemoveFromWishlist(val productId: String) : WishlistAction
    data class MoveToCart(val productId: String) : WishlistAction
    data class OnSearchChange(val query: String) : WishlistAction
}
```

### 6.5 Cart State & Optimistic UI (`@Singleton CartViewModel`)
Implemented in `features/order/presentation/cart/` and hoisted in `MainActivity.kt` so `features/commerce` remains decoupled from `features/order` (receiving only `cartQuantities: Map<String, Int>` and primitive callbacks).

```kotlin
data class CartState(
    val cart: Map<String, CartItem> = emptyMap(),
    val cartStatus: Resources<List<CartItem>> = Resources.Initial(),
    val pendingProductIds: Set<String> = emptySet(),
) {
    val totalItemCount: Int get() = cart.values.sumOf { it.count }
    val totalPrice: Double get() = cart.values.sumOf { it.price * it.count }
}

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

- **Optimistic UI & Reconciliation:** Loads cart in `init {}` and on login (`MainActivity`). `UpdateCartAction` debounces API calls by `300ms` per product ID, cancels superseded jobs, guards against duplicate `POST` calls with `inFlightAddIds`, tracks monotonic per-product `mutationVersions`, preserves pre-burst `confirmedSnapshots` for rollback on failure, and merges server responses with still-pending local edits via `mergeWithPending()`.
- **Security Follow-Ups:** `SEC-01` (gate `HttpLoggingInterceptor` behind `BuildConfig.DEBUG` + Chucker `token` header redaction) and `SEC-04` (wire `SessionExpiredEvent` navigation to `LoginRoute` and add `ClearCartAction` for logout).

---

## 7. Key Sequence Diagrams

### 7.1 App Launch & Session Verification (`verifyToken`)
```mermaid
sequenceDiagram
    participant App as SplashView
    participant VM as SplashViewModel
    participant DS as LocalStorageService (DataStore)
    participant API as AuthApiClient (/api/v1/auth/verifyToken)
    participant Nav as NavController

    App->>VM: init / CheckSession
    VM->>DS: readData(LocalKey.TOKEN).firstOrNull()
    DS-->>VM: token: String?
    alt token is present
        VM->>API: GET /api/v1/auth/verifyToken (header: token)
        alt HTTP 200 Verified
            API-->>VM: Verified (decoded userId)
            VM-->>App: UIEvent.NavigateToHome
            App->>Nav: navigate(HomeRoute) { popUpTo(SplashRoute, inclusive=true) }
        else HTTP 401 Invalid/Expired
            API-->>VM: UnauthorizedError
            VM->>DS: clearToken()
            VM-->>App: UIEvent.NavigateToLogin
            App->>Nav: navigate(LoginRoute) { popUpTo(SplashRoute, inclusive=true) }
        end
    else token is null/blank
        VM-->>App: UIEvent.NavigateToLogin
        App->>Nav: navigate(LoginRoute) { popUpTo(SplashRoute, inclusive=true) }
    end
```

### 7.2 Add to Cart & Cart Synchronization (Cart v2) — *Planned Integration*
> Note: Currently in Option 1 scope, `ProductDetailsActions.AddToCartAction` guards `product.isInStock` and emits `ShowMessageEvent(R.string.home_cart_coming_soon)`. The sequence below documents the target Cart v2 integration.
```mermaid
sequenceDiagram
    participant UI as ProductDetailsView
    participant VM as ProductDetailsViewModel
    participant UC as AddToCartUseCase
    participant Repo as CartRepoImpl
    participant API as CartApiClient + AuthInterceptor

    UI->>VM: doAction(AddToCart)
    VM->>VM: state.copy(addToCartStatus = Loading)
    VM->>UC: invoke(productId, quantity)
    UC->>Repo: addToCart(productId)
    Repo->>API: safeCall { POST /api/v2/cart (header: token) }
    alt HTTP 200 OK
        API-->>Repo: CartResponseDto
        alt quantity > 1
            Repo->>API: PUT /api/v2/cart/{productId} { "count": quantity }
            API-->>Repo: CartResponseDto
        end
        Repo-->>UC: Results.Success(Cart)
        UC-->>VM: Results.Success(Cart)
        VM->>VM: state.copy(addToCartStatus = Success)
        VM-->>UI: UIEvent.ShowSnackbar("Added to cart")
    else HTTP 401 / Network Error
        API-->>Repo: HttpException / IOException
        Repo-->>UC: Results.Fail(AppError)
        UC-->>VM: Results.Fail(AppError)
        VM->>VM: state.copy(addToCartStatus = Error(appError))
        VM-->>UI: UIEvent.ShowError(appError.message)
    end
```

---

## 8. Dependency Additions Required (`gradle/libs.versions.toml`)

The current project already includes Compose BOM, Material 3, Hilt, Retrofit, Gson, OkHttp, Chucker, DataStore, Navigation Compose, and Kotlinx Serialization. To implement the remaining screens cleanly, add:

1. **Image Loading:** ~~`io.coil-kt.coil3:coil-compose` + `coil-network-okhttp`~~ *(Already implemented — Coil 3.3.0).*
2. **Splash Screen API:** `androidx.core:core-splashscreen` (for seamless Android 12+ branded launch transition).
3. **Unit Testing:** `org.jetbrains.kotlinx:kotlinx-coroutines-test`, `io.mockk:mockk`, and `app.cash.turbine:turbine` (for testing `StateFlow` / `SharedFlow` emissions).

---

## 9. Error Handling & Edge Cases

| Error Scenario | `AppError` Mapping | UI Behavior |
| :--- | :--- | :--- |
| Offline / DNS failure | `AppError.InternetConnectionError` | Full-screen offline state with Retry button (list screens) or Snackbar (mutations) |
| Request timeout | `AppError.TimeoutError` | Retryable error banner |
| Expired / Invalid JWT (`401`) | `AppError.UnauthorizedError` | Clear DataStore token, emit global session-expired event, redirect to `LoginRoute` |
| Duplicate Registration (`409`) | `AppError.ConflictError` | Display backend `"Account Already Exists"` message |
| Empty Cart / Wishlist / Search | `Resources.Success(emptyList())` | Dedicated empty-state Composable with primary CTA |
| Missing Variant Metadata | Route API omits size/color variants | Size & Color selectors are intentionally omitted from `ProductDetailsView` (see [13-feature-product-details.md](./13-feature-product-details.md)) |
| Invalid `productId` Route Arg | `AppError.BadRequestError` | Rejected early by `String.isValidProductId()` (`^[a-zA-Z0-9_-]{1,64}$`) in both ViewModel and Repository with retryable error state |

---

## 10. Testing Strategy

1. **Unit Tests (`app/src/test`):**
   - `ValidationTest`: Verify `isValidEmail()`, `isValidPassword()`, `isValidName()`, `isValidPhone()` (Egyptian prefixes `010/011/012/015`), and `isValidProductId()` (`^[a-zA-Z0-9_-]{1,64}$`).
   - `ErrorParserTest`: Verify `safeCall` maps `400`, `401`, `409`, `500`, `UnknownHostException`, `SocketTimeoutException`, and `JsonParseException` accurately.
   - `MapperTest`: Verify `ProductDto` → `CartProductResponse` (discount math, null safety) and `CartResponseDto` → `Cart`.
   - `ViewModelTest`: Verify `LoginViewModel`, `CategoriesViewModel`, `ProductDetailsViewModel` (total price math, min quantity = 1), `WishlistViewModel`, and `CartViewModel` using `runTest` + `Turbine`.
2. **UI Tests (`app/src/androidTest`):**
   - Compose UI tests (`createComposeRule()`) covering Login form validation, Product Details quantity stepper price updates, and Cart item removal.

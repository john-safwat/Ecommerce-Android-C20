# Feature: Products List Screen (`ProductListView`)

> Packages: `features/commerce/presentation/product_list/`, `features/commerce/domain/`, `features/commerce/data/`.
> Route: `@Serializable data class ProductListRoute(val categoryId: String? = null, val subCategoryId: String? = null, val title: String? = null)` ([03-routing.md](./03-routing.md)).

---

## 1. Overview

`ProductListView` is a top-level pushed screen outside `MainShellView` (bottom navigation bar hidden). It displays a paginated, searchable 2-column grid of products filtered by category or subcategory:

- **Top Header:** Reuses `RouteBrandHeader` in back-button + title mode (`onBackClick`, RTL-aware `Icons.AutoMirrored.Outlined.ArrowBack`, 1-line ellipsized title defaulting to `R.string.products_default_title`), paired with the shared search pill and cart button.
- **Product Grid:** 2-column `LazyVerticalGrid` (`GridCells.Fixed(2)`, `16.dp` spacing) rendering shared `ProductCard` items with optional 1-line product description `subtitle`, discount strikethrough pricing (`primary.copy(alpha = 0.6f)`), star rating, favorite toggle, and add-to-cart `+` button.
- **Client-Side Search:** Filters loaded items case-insensitively by `name` or `description` (`ProductListState.filteredProducts`) because the Route API `?keyword=` parameter returns `0` results ([09-network-layer.md](./09-network-layer.md)).
- **Pagination:** Automatically triggers `LoadNextPageAction` when scrolling within `PAGINATION_THRESHOLD = 4` items of the end of the grid (paused while search is active, loading, or in a load-more error state), with a full-span loading/retry footer.
- **Empty Subcategory Fallback:** When a subcategory returns zero products and `categoryId` was passed alongside `subCategoryId`, displays a **Browse All in Category** CTA (`FallbackToCategoryAction`) that switches seamlessly to category-wide products.

### Entry Points (`MainActivity.kt`)

| Entry Point | Source Callback | `ProductListRoute` Arguments |
| :--- | :--- | :--- |
| Home category tile | `HomeView.onCategoryClick(category)` | `categoryId = category.id`, `title = category.name` |
| Categories banner **Shop Now** / empty **Shop All** | `CategoriesView.onCategoryShopNow(category)` | `categoryId = category.id`, `title = category.name` |
| Categories subcategory tile | `CategoriesView.onSubCategoryClick(subCategory)` | `categoryId = subCategory.categoryId`, `subCategoryId = subCategory.id`, `title = subCategory.name` |

---

## 2. Clean Architecture & MVI Flow

```mermaid
flowchart TD
    Home["HomeView (onCategoryClick)"] --> Nav["NavHost: ProductListRoute"]
    Cat["CategoriesView (onCategoryShopNow / onSubCategoryClick)"] --> Nav
    Nav --> View["ProductListView (Scaffold + RouteBrandHeader)"]
    View -->|ProductListActions| VM["ProductListViewModel (SavedStateHandle)"]
    VM -->|StateFlow ProductListState| View
    VM -->|SharedFlow ProductListUIEvents| View
    VM --> UC["GetProductsUseCase"]
    UC --> Repo["CommerceRepo.getProductsPage"]
    Repo -.implemented by.-> RepoImpl["CommerceRepoImpl (safeCall)"]
    RepoImpl --> API["CommerceApiClient.getProducts"]
    RepoImpl --> Mapper["CommerceMapper.toPaginatedProducts()"]
```

---

## 3. Data & Domain Layer

### 3.1 API Endpoint (`CommerceApiClient.kt`)
```kotlin
@GET("/api/v1/products")
suspend fun getProducts(
    @Query("category[in]") categoryId: String? = null,
    @Query("subcategory[in]") subCategoryId: String? = null,
    @Query("page") page: Int? = null,
    @Query("limit") limit: Int? = null,
    @Query("sort") sort: String? = null,
): ProductsResponse
```
- **Default Limit:** `CommerceRepo.DEFAULT_PRODUCTS_PAGE_LIMIT = 40`.
- **Quirk:** `?keyword=` is intentionally omitted because Route's backend returns `0` results for valid product keywords.

### 3.2 Mapper & Entities
- **`ProductsResponse.toProducts()`** (`CommerceMapper.kt`): Filters out null/blank IDs, collapses `description` whitespace (`Regex("\\s+")`), clamps price/rating/stock values, and builds a deduplicated ordered `images` gallery.
- **`ProductsResponse.toPaginatedProducts()`** (`CommerceMapper.kt`): Normalizes `currentPage` and `numberOfPages` (`>= 1`) and preserves nullable `nextPage`.
- **`PaginatedProducts`** (`features/commerce/domain/enitites/PaginatedProducts.kt`):
  ```kotlin
  data class PaginatedProducts(
      val products: List<Product>,
      val currentPage: Int,
      val numberOfPages: Int,
      val nextPage: Int?,
  ) {
      val hasNextPage: Boolean
          get() = nextPage != null && currentPage < numberOfPages
  }
  ```
- **`CartProductResponse`** (`features/commerce/domain/enitites/Product.kt`): Includes `description: String = ""` (displayed as `ProductCard.subtitle`), plus `images`, `ratingsQuantity`, `sold`, `quantityInStock`, `categoryName`, `brandName`, and computed `hasDiscount`, `effectivePrice`, `isInStock`.

### 3.3 Repository & Use Case
- **`CommerceRepo.getProductsPage(...)` / `CommerceRepoImpl.getProductsPage(...)`:** Fetches paginated products wrapped in `safeCall`.
- **`GetProductsUseCase`** (`features/commerce/domain/use_case/GetProductsUseCase.kt`): Constructor-injected (`@Inject`); reuses existing `CommerceRepo` binding in `CommerceModule`. Trims IDs, enforces mutual exclusion (`categoryId = null` when `subCategoryId` is non-blank), and coerces `page >= 1` and `limit >= 1`.

---

## 4. Presentation Layer Contracts

### 4.1 `ProductListState` (`ProductListState.kt`)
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
```
- `canFallbackToCategory` is `true` only when `subCategoryId` and `categoryId` are both non-blank and `isShowingCategoryFallback` is `false`.
- `filteredProducts` filters `products.data.orEmpty()` case-insensitively by `name` or `description` when `searchQuery.trim()` is non-empty.

### 4.2 `ProductListActions` & `ProductListUIEvents` (`ProductListActions.kt`)
```kotlin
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

### 4.3 `ProductListViewModel` (`ProductListViewModel.kt`)
- `@HiltViewModel` extending `BaseViewModel<ProductListState, ProductListActions, ProductListUIEvents>`.
- Extracts `ProductListRoute` arguments via `savedStateHandle.toRoute<ProductListRoute>()`, trims values, converts blank IDs to `null`, and immediately calls `loadFirstPage()`.
- Runs network calls on `viewModelScope.launch(Dispatchers.IO)` with a single tracked `loadJob` cancelled on new requests and in `onCleared()`.
- Guards stale responses by verifying `state.value.isShowingCategoryFallback == requestIsFallback` before committing results.
- Deduplicates products by `id` (`distinctBy { it.id }`) on initial load and when appending subsequent pages.
- `loadNextPage()` is guarded against non-`SUCCESS` status, concurrent `isLoadingMore`, `!hasNextPage`, or active `searchQuery`.
- `fallbackToCategory()` sets `isShowingCategoryFallback = true`, clears `searchQuery`, resets pagination, and calls `loadFirstPage(force = true)`.
- `toggleFavorite(productId)` toggles `productId` in the in-memory `favoriteProductIds` set.

---

## 5. Visual States & Composables

| State | Composable | Behavior |
| :--- | :--- | :--- |
| **Initial / Loading** | `ProductListLoadingShimmer` (`ProductListStateViews.kt`) | Non-scrollable 2-column grid of 6 shimmer card placeholders (`product_list_loading_shimmer`). |
| **Populated** | `ProductListGrid` (`ProductListView.kt`) | 2-column `LazyVerticalGrid` (`GridCells.Fixed(2)`, `16.dp` spacing) rendering shared `ProductCard` with `subtitle = product.description`. |
| **Initial Error / Retry** | `ProductListErrorView` (`ProductListStateViews.kt`) | Centered error icon, localized title (`products_error_title`), optional error message, and `48.dp` min-height Retry button. |
| **Empty (No Subcategory Fallback)** | `ProductListEmptyView` (`ProductListStateViews.kt`) | Centered bag icon, `products_empty_title`, and `products_empty_subtitle`. |
| **Empty (Subcategory Fallback Available)** | `ProductListEmptyView` (`ProductListStateViews.kt`) | Same empty view plus **Browse All in Category** button (`products_browse_all_in_category`) dispatching `FallbackToCategoryAction`. |
| **Search No-Match** | `ProductListEmptyView` (`ProductListStateViews.kt`) | `products_search_empty_title`, `products_search_empty_subtitle`, and **Clear Search** button (`products_clear_search`). |
| **Pagination Loading Footer** | `ProductListLoadMoreFooter` (`ProductListStateViews.kt`) | Full-span (`GridItemSpan(maxLineSpan)`) `28.dp` `CircularProgressIndicator`. |
| **Pagination Error Footer** | `ProductListLoadMoreFooter` (`ProductListStateViews.kt`) | Full-span `products_load_more_error` label with `48.dp` min-height Retry `TextButton`. |

**Entry / Stateless Composables:**
- `ProductListView(onBackClick, modifier, onProductClick = null, onCartClick = null, viewModel = hiltViewModel())`
- `internal ProductListContent(state, onAction, snackbarHostState, modifier)` (used by `@Preview`s)

**Previews (`ProductListView.kt`):** `ProductListPopulatedPreview`, `ProductListLoadingPreview`, `ProductListErrorPreview`, `ProductListEmptyPreview`.

---

## 6. UI Automation `testTag`s & Localization

All `testTag`s and EN/AR strings are registered centrally in [04-theme-and-ui-components.md](./04-theme-and-ui-components.md) (§3 and §4).

- **Key `testTag`s:** `screen_product_list`, `header_back_button`, `header_title`, `product_list_grid`, `product_list_item_<id>`, `product_list_item_<id>_favorite`, `product_list_item_<id>_add_to_cart`, `product_list_loading_shimmer`, `product_list_error_view`, `product_list_retry_button`, `product_list_empty_view`, `product_list_empty_action_button`, `product_list_load_more_indicator`, `product_list_load_more_retry`.
- **Key EN/AR String Keys:** `products_default_title`, `products_error_title`, `products_empty_title`, `products_empty_subtitle`, `products_search_empty_title`, `products_search_empty_subtitle`, `products_clear_search`, `products_browse_all_in_category`, `products_load_more_error`, `cd_navigate_back`.

---

## 7. Known Deferred Integrations & Follow-Ups

- **Wishlist API (Deferred):** `ToggleFavoriteAction` currently updates only the in-memory `ProductListState.favoriteProductIds` set; integrate with `/api/v1/wishlist` once implemented.
- **Cart API & Cart Navigation (Deferred):** `AddToCartAction` emits `ShowMessageEvent(R.string.home_cart_coming_soon)`, and `MainActivity.kt` omits `onCartClick` (falling back to the same snackbar) until `CartRoute` / `/api/v2/cart` are implemented.
- **Product Details Callback:** `ProductListView` keeps `onProductClick: ((String) -> Unit)? = null` optional with a snackbar fallback (`R.string.home_product_coming_soon`) for standalone previews/isolation; `MainActivity.kt` currently wires it to `ProductDetailsRoute(productId)` (separate feature track).
- **Client-side Search Scope:** Search filters only the currently fetched pages (`filteredProducts`). If the backend fixes `?keyword=`, server-side search can be added later without changing the header UI.

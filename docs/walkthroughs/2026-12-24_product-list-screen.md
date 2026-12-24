# Walkthrough: Products List Screen (`ProductListView`)

- **Date:** 2026-12-24
- **Summary:** Implemented the top-level pushed **Products List** screen (`ProductListView`) outside `MainShellView` (bottom navigation bar hidden) following Clean Architecture + MVI, wired from Home categories, Categories **Shop Now**/**Shop All**, and Categories subcategory tiles. Extended `GET /api/v1/products` with category/subcategory/page/limit/sort query parameters, added `PaginatedProducts`, `GetProductsUseCase`, and `CommerceRepo.getProductsPage`, added client-side search (working around Route API's `?keyword=` quirk returning `0` results), automatic pagination with retry footer, empty-subcategory fallback to parent category, backward-compatible `ProductCard` (`subtitle`, strikethrough price tint) and `RouteBrandHeader` (`onBackClick`, `title`, RTL-aware arrow) enhancements, and full EN/AR localization.

---

## Files Changed

### Created
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/enitites/PaginatedProducts.kt` — Pagination wrapper entity (`products`, `currentPage`, `numberOfPages`, `nextPage`, computed `hasNextPage`).
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/use_case/GetProductsUseCase.kt` — Constructor-injected use case delegating to `CommerceRepo.getProductsPage` with trimming, `subCategoryId` vs `categoryId` mutual exclusion, and `>= 1` coercion.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_list/ProductListState.kt` — MVI state with `canFallbackToCategory` and `filteredProducts` (case-insensitive search over `name` & `description`).
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_list/ProductListActions.kt` — `ProductListActions` and `ProductListUIEvents` sealed interfaces.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_list/ProductListViewModel.kt` — `@HiltViewModel` reading `ProductListRoute` via `SavedStateHandle`, managing first-page load, pagination, deduplication, job cancellation, stale-response guard, category fallback, and in-memory favorite toggle.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_list/ProductListView.kt` — Top-level `ProductListView`, stateless `ProductListContent`, `ProductListGrid` (with scroll-threshold pagination), and 4 `@Preview`s.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_list/ProductListStateViews.kt` — `ProductListLoadingShimmer`, `ProductListErrorView`, `ProductListEmptyView`, and `ProductListLoadMoreFooter`.

### Modified
- `app/src/main/java/com/route/ecommercec20/core/routes/AppRoutes.kt` — Added `@Serializable data class ProductListRoute(val categoryId: String? = null, val subCategoryId: String? = null, val title: String? = null)`.
- `app/src/main/java/com/route/ecommercec20/core/composobles/ProductCard.kt` — Added optional `subtitle: String? = null` (backward compatible) and updated strikethrough original price tint to `MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)`.
- `app/src/main/java/com/route/ecommercec20/core/composobles/RouteBrandHeader.kt` — Added optional `onBackClick: (() -> Unit)? = null` and `title: String? = null` switching top row to RTL-aware `Icons.AutoMirrored.Outlined.ArrowBack` + ellipsized title.
- `app/src/main/java/com/route/ecommercec20/core/base/BaseViewModel.kt` — Scoped `emitNavigation()` to `viewModelScope.launch`.
- `app/src/main/java/com/route/ecommercec20/core/base/Resources.kt` & `core/network/Results.kt` — Added `out` declaration-site variance.
- `app/src/main/java/com/route/ecommercec20/features/commerce/data/datasource/api/CommerceApiClient.kt` — Extended `GET /api/v1/products` with nullable `category[in]`, `subcategory[in]`, `page`, `limit`, and `sort` query parameters.
- `app/src/main/java/com/route/ecommercec20/features/commerce/data/mapper/CommerceMapper.kt` — Added `toPaginatedProducts()`, blank-ID filtering, and `Regex("\\s+")` whitespace normalization for `description`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/enitites/Product.kt` — Added `description: String = ""` (along with gallery/stock/brand/category fields).
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/repo/CommerceRepo.kt` & `data/repo/CommreceRepoImpl.kt` — Added `getProductsPage(...)` and `DEFAULT_PRODUCTS_PAGE_LIMIT = 40`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/HomeActions.kt`, `HomeViewModel.kt`, `HomeView.kt` — Wired `ClickCategoryAction` → `NavigateToCategoryProductsEvent` → `onCategoryClick`.
- `app/src/main/java/com/route/ecommercec20/MainActivity.kt` — Registered `composable<ProductListRoute>` and wired Home categories, Categories "Shop Now"/"Shop All", and Categories subcategories to navigate to `ProductListRoute`.
- `app/src/main/res/values/strings.xml` & `app/src/main/res/values-ar/strings.xml` — Added 9 `products_*` keys and `cd_navigate_back`.
- `app/src/main/keepRules/rules.keep` — Added R8 keep rules for Gson `@SerializedName` DTOs and `@Serializable` navigation routes.

### Documentation Synced
- `docs/LLD.md` — Synced `BaseViewModel`, package layout, `ProductListRoute`, `GET /api/v1/products` params, `CartProductResponse` / `PaginatedProducts`, and `ProductList` MVI contracts.
- `docs/03-routing.md` — Documented `ProductListRoute`, updated Mermaid navigation graph, `MainActivity.kt` wiring, and entry-points table.
- `docs/04-theme-and-ui-components.md` — Updated `RouteBrandHeader` & `ProductCard` signatures, added 14 `testTag` entries, and registered 10 EN/AR strings.
- `docs/08-dependency-injection.md` — Created Hilt DI reference documenting all 4 `core/di/` modules and noting `GetProductsUseCase` reuses existing `CommerceModule` bindings.
- `docs/09-network-layer.md` — Updated `GET /api/v1/products` query params, `DEFAULT_PRODUCTS_PAGE_LIMIT = 40`, `toPaginatedProducts()`, whitespace normalization, blank-ID filtering, and `?keyword=` quirk.
- `docs/13-feature-product-list.md` — Created dedicated feature deep dive for Products List.
- `docs/README.md` & `docs/walkthroughs/README.md` — Registered new docs and this walkthrough.

---

## API Changes
- Extended `GET /api/v1/products` with `@Query("category[in]")`, `@Query("subcategory[in]")`, `@Query("page")`, `@Query("limit")`, and `@Query("sort")`.
- Default page limit: `CommerceRepo.DEFAULT_PRODUCTS_PAGE_LIMIT = 40`.
- Added `ProductsResponse.toPaginatedProducts()` and blank-ID filtering / `description` whitespace normalization in `toProducts()`.
- Intentionally omitted `?keyword=` query param due to Route backend returning `0` results; search is performed client-side.

## Composables
- **Enhanced shared (`core/composobles/`):** `ProductCard` (`subtitle: String? = null`, strikethrough price tint `primary.copy(alpha = 0.6f)`), `RouteBrandHeader` (`onBackClick: (() -> Unit)? = null`, `title: String? = null`, RTL-aware `Icons.AutoMirrored.Outlined.ArrowBack`).
- **Added feature-scoped (`features/commerce/presentation/product_list/`):** `ProductListView`, `ProductListContent`, `ProductListLoadingShimmer`, `ProductListErrorView`, `ProductListEmptyView`, `ProductListLoadMoreFooter`.

## DI
- No new Hilt module or binding needed. `GetProductsUseCase` uses constructor `@Inject` and reuses existing `CommerceRepo` / `CommerceApiClient` bindings in `CommerceModule`.

## Routing
- Added `@Serializable data class ProductListRoute(val categoryId: String? = null, val subCategoryId: String? = null, val title: String? = null)` as a top-level pushed route in `MainActivity.kt` (outside `MainShellView`, bottom bar hidden).
- Wired from Home category tiles, Categories **Shop Now**/**Shop All**, and Categories subcategory tiles.

## Localization
- Added EN/AR keys: `products_default_title`, `products_error_title`, `products_empty_title`, `products_empty_subtitle`, `products_search_empty_title`, `products_search_empty_subtitle`, `products_clear_search`, `products_browse_all_in_category`, `products_load_more_error`, `cd_navigate_back`.

## Storage
- None (no new `LocalKey` DataStore keys; favorite toggles remain in-memory per ViewModel session).

## Build / Manifest / Keep Rules
- No `libs.versions.toml` or `AndroidManifest.xml` changes for Products List.
- `app/src/main/keepRules/rules.keep` updated to preserve Gson DTOs (`features.**.data.models.**`) and Kotlinx Serialization routes (`core.routes.**`).

## Verification
- **Stage 2 Build & Lint:** Passed (`./gradlew compileDebugKotlin lintDebug`).
- **Stage 4 Security Audit:** **PASS** for Products List scope — `0` new `CRITICAL`, `0` new `HIGH` findings. Pre-existing baseline findings (e.g., `BASE-01` ungated `HttpLoggingInterceptor`, `BASE-02`/`BASE-03` Manifest cleartext/backup settings) remain tracked separately.

## Testing
- Optional Stage 3 QA (`mobile-qa-engineer`) was not requested and skipped.

## Known Limitations / Follow-Ups
- **Wishlist API (deferred):** `ToggleFavoriteAction` updates only in-memory `favoriteProductIds`.
- **Cart API / Navigation (deferred):** `AddToCartAction` and omitted `onCartClick` show `R.string.home_cart_coming_soon`.
- **Product Details Callback:** Optional/nullable in `ProductListView` (falls back to `R.string.home_product_coming_soon` when null); wired in `MainActivity.kt` to `ProductDetailsRoute(productId)` (separate feature track).
- **Pre-existing Baseline Security Findings:** `BASE-01` (HIGH — `HttpLoggingInterceptor` not gated behind `BuildConfig.DEBUG`) and `BASE-02`/`BASE-03` (MEDIUM — Manifest cleartext/backup rules).

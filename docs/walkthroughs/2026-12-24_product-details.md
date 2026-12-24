# Walkthrough: Product Details Screen

- **Date:** 2026-12-24
- **Summary:** Implemented the **Product Details** screen (`ProductDetailsView`, `ProductDetailsViewModel`) matching `06_product_details.png` backed by `GET /api/v1/products/{productId}`, updating the unified `CartProductResponse` entity in place (no separate `ProductDetails` entity) and intentionally removing Size & Color selectors because the Route API omits variant metadata. Added three reusable core composables (`RouteTopAppBar`, `QuantityStepperPill`, `StickyPriceCheckoutBar`), wired navigation from both `HomeView` and `ProductListView`, added EN/AR RTL strings and accessibility descriptions, fixed `BaseViewModel` boundary/lifecycle issues, and applied four Stage 4 security hardening guards (`SEC-04`, `SEC-05`, `SEC-08`, `SEC-09`).

---

## Files Changed

### Created (11)
- `app/src/main/java/com/route/ecommercec20/core/composobles/RouteTopAppBar.kt` — Shared center-aligned top bar with RTL back arrow, title, optional search, and optional badged cart action.
- `app/src/main/java/com/route/ecommercec20/core/composobles/QuantityStepperPill.kt` — Shared primary-filled pill quantity stepper (`48.dp` touch targets, bound dimming, optional `testTagPrefix`).
- `app/src/main/java/com/route/ecommercec20/core/composobles/StickyPriceCheckoutBar.kt` — Shared elevated sticky bottom total price + CTA bar with loading/disabled states.
- `app/src/main/java/com/route/ecommercec20/features/commerce/data/models/ProductDetailsResponse.kt` — Nullable Gson DTO for `GET /api/v1/products/{productId}`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/use_case/GetProductDetailsUseCase.kt` — Use case delegating to `CommerceRepo.getProductDetails(productId)`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_details/ProductDetailsState.kt` — MVI state with computed `maxQuantity`, `totalPrice`, `canDecrement`, `canIncrement`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_details/ProductDetailsActions.kt` — `ProductDetailsActions` & `ProductDetailsUIEvents` sealed interfaces.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_details/ProductDetailsViewModel.kt` — `@HiltViewModel` reading `ProductDetailsRoute.productId` via `SavedStateHandle.toRoute`, validating via `isValidProductId()`, loading on `viewModelScope.launch(Dispatchers.IO)`, managing local wishlist/quantity/description state.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_details/ProductDetailsComposables.kt` — `ProductImageCarousel`, `PagerIndicators`, `ProductTitlePriceSection`, `ProductMetricsQuantityRow`, `ProductDescriptionSection`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_details/ProductDetailsStateViews.kt` — `ProductDetailsLoadingShimmer` and `ProductDetailsErrorView`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_details/ProductDetailsView.kt` — `ProductDetailsView`, `ProductDetailsContent`, `ProductDetailsLoadedBody`, and 5 `@Preview`s.

### Modified (14)
- `app/src/main/java/com/route/ecommercec20/core/base/BaseViewModel.kt` — Removed unused `features.auth.*` imports; `emitNavigation` now uses `viewModelScope.launch`.
- `app/src/main/java/com/route/ecommercec20/core/utils/PriceFormatter.kt` — Added `formatCount(count: Long, locale: Locale = Locale.getDefault()): String`.
- `app/src/main/java/com/route/ecommercec20/core/utils/Validation.kt` — Added `PRODUCT_ID_REGEX` (`^[a-zA-Z0-9_-]{1,64}$`) and `String.isValidProductId()`.
- `app/src/main/java/com/route/ecommercec20/core/routes/AppRoutes.kt` — Added `@Serializable data class ProductDetailsRoute(val productId: String)`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/enitites/Product.kt` — Expanded unified `CartProductResponse` entity in place (`description`, `images`, `ratingsQuantity`, `sold`, `quantityInStock`, `categoryName`, `brandName`, `hasDiscount`, `effectivePrice`, `isInStock`).
- `app/src/main/java/com/route/ecommercec20/features/commerce/data/datasource/api/CommerceApiClient.kt` — Added `getProductDetails(@Path("productId") productId: String): ProductDetailsResponse`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/data/mapper/CommerceMapper.kt` — Added `ProductDetailsResponse.toProduct()`, `buildOrderedImages()`, `normalizeDescription()`, `safeNonNegative()`, `safeRating()`, and HTTPS-only `sanitizeImageUrl()`; enriched `ProductsResponse.toProducts()`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/repo/CommerceRepo.kt` — Added `getProductDetails(productId: String): Results<Product>`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/data/repo/CommreceRepoImpl.kt` — Implemented `getProductDetails` with `isValidProductId()` guard, `safeCall`, and static `NotFoundError` message.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/HomeActions.kt`, `HomeViewModel.kt`, `HomeView.kt` — Added `HomeUIEvents.NavigateToProductDetailsEvent(productId)` and `onProductClick` callback.
- `app/src/main/java/com/route/ecommercec20/MainActivity.kt` — Wired `onProductClick` from `HomeView` and `ProductListView` to `ProductDetailsRoute(productId)` and registered `composable<ProductDetailsRoute>`.
- `app/src/main/res/values/strings.xml` & `app/src/main/res/values-ar/strings.xml` — Added 15 EN/AR strings and accessibility content descriptions.

### Documentation Synced
- `docs/13-feature-product-details.md` — Created full feature deep dive.
- `docs/LLD.md` — Updated §1.1, §2, §3.1, §5.1, §6.3, §7.2, §8, §9, and §10.
- `docs/03-routing.md` — Added `ProductDetailsRoute` entry points (§3.2) and updated back-navigation flow.
- `docs/04-theme-and-ui-components.md` — Catalogued `RouteTopAppBar`, `QuantityStepperPill`, `StickyPriceCheckoutBar`, `PriceFormatter.formatCount`, `testTag`s, and EN/AR strings.
- `docs/09-network-layer.md` — Added `ProductDetailsResponse`, `toProduct()`, HTTPS/finite guards, and `isValidProductId()` / static `NotFoundError` notes.
- `docs/README.md` & `docs/walkthroughs/README.md` — Registered new feature doc and this walkthrough.

---

## API Changes
- Added `GET /api/v1/products/{productId}` (`CommerceApiClient.getProductDetails`).
- Added `ProductDetailsResponse` DTO and `ProductDetailsResponse.toProduct(): Product?` mapper with `SEC-04` finite `Double` guards and `SEC-05` HTTPS-only image URL sanitization.
- Added `isValidProductId()` allowlist guard (`SEC-08`) and static missing-payload `NotFoundError` message (`SEC-09`).

## Composables
- **Shared (`core/composobles/`, catalogued in `docs/04-theme-and-ui-components.md`):**
  - `RouteTopAppBar`
  - `QuantityStepperPill`
  - `StickyPriceCheckoutBar`
- **Feature (`features/commerce/presentation/product_details/`):**
  - `ProductDetailsView`, `ProductDetailsContent`, `ProductDetailsLoadedBody`
  - `ProductImageCarousel`, `PagerIndicators`, `ProductTitlePriceSection`, `ProductMetricsQuantityRow`, `ProductDescriptionSection`
  - `ProductDetailsLoadingShimmer`, `ProductDetailsErrorView`

## DI
- No changes to `core/di/`. `GetProductDetailsUseCase` and `ProductDetailsViewModel` use constructor injection (`@Inject` / `@HiltViewModel`).

## Routing
- Added `@Serializable data class ProductDetailsRoute(val productId: String)` to `core/routes/AppRoutes.kt`.
- Registered `composable<ProductDetailsRoute>` in `MainActivity.kt` and wired `onProductClick` from both `HomeView` and `ProductListView`.

## Localization
- Added 15 EN/AR keys in `app/src/main/res/values/strings.xml` and `app/src/main/res/values-ar/strings.xml`:
  - `product_details_title`, `product_details_sold_count`, `product_details_rating_summary`
  - `product_details_description`, `product_details_read_more`, `product_details_read_less`
  - `product_details_total_price`, `product_details_add_to_cart`, `product_details_out_of_stock`
  - `product_details_error_title`, `product_details_search_coming_soon`
  - `cd_search`, `cd_decrease_quantity`, `cd_increase_quantity`, `cd_product_image_slide`

## Storage
- None (no new `LocalKey` DataStore keys; wishlist state is local in-memory in Option 1 scope).

## Build / Manifest / Keep Rules
- None modified for this feature (`libs.versions.toml`, `AndroidManifest.xml`, `rules.keep` untouched).

## Verification
- **Gradle:** `./gradlew compileDebugKotlin lintDebug` — `BUILD SUCCESSFUL` (exit code 0, 0 new warnings).
- **Security Audit (Stage 4):** **PASS** — `0 CRITICAL` / `0 HIGH` in Product Details feature. Applied 4 scoped hardening fixes (`SEC-04`, `SEC-05`, `SEC-08`, `SEC-09`).

## Testing
- Optional Stage 3 QA (`mobile-qa-engineer`) was not requested and skipped.

## Known Limitations / Follow-Ups
- **Option 1 scope:** Wishlist toggle is local in-memory only; Add to Cart, Search, and Cart header buttons emit localized "coming soon" snackbars.
- **No Size & Color selectors:** Intentionally removed because the Route E-Commerce API does not provide variant metadata.
- **Pre-existing baseline security findings (out of scope, intentionally untouched):**
  - `SEC-01`: `HttpLoggingInterceptor` not debug-gated in `NetworkModule.kt` (also tracked as `BASE-01`).
  - `SEC-02`: Auth state defaults.
  - `SEC-03`: DataStore backup rules in `AndroidManifest.xml`.
  - `SEC-06`: `usesCleartextTraffic` in `AndroidManifest.xml`.
  - `SEC-07`: R8 `packageScope` rules.

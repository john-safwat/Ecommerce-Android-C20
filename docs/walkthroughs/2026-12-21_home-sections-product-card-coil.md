# Walkthrough: Home Sections, Reusable ProductCard & Coil 3 Integration

- **Date:** 2026-12-21
- **Summary:** Implemented the Home tab's 3 factory-driven sections (promotional banners pager, 2-row categories grid, and product carousels) backed by Coil 3.3.0, introduced pure `core/` reusable UI components (`ProductCard`, `FavoriteCircleButton`, `Modifier.shimmerEffect()`) and `PriceFormatter`, migrated `HomeViewModel` to `viewModelScope` with lifecycle-aware state collection and one-shot events, wired "View All" categories navigation through `MainShellView`, and added full EN/AR localization.

---

## Files Changed

### Created
- `app/src/main/java/com/route/ecommercec20/core/utils/PriceFormatter.kt` — Locale-aware `formatAmount(...)` and `formatRating(...)` utilities.
- `app/src/main/java/com/route/ecommercec20/core/composobles/shimmer/ShimmerModifier.kt` — `Modifier.shimmerEffect()` infinite linear-gradient loading skeleton.
- `app/src/main/java/com/route/ecommercec20/core/composobles/FavoriteCircleButton.kt` — Reusable `32.dp` circular white heart toggle button (`minimumInteractiveComponentSize()`, `Role.Button`, previews).
- `app/src/main/java/com/route/ecommercec20/core/composobles/ProductCard.kt` — Pure `core/` reusable product card (primitive parameters only, zero `features/` imports, Coil 3 `AsyncImage`, optional strikethrough discount, rating row, add-to-cart `+` button, RTL-safe, `testTag`s, previews).
- `app/src/main/res/drawable/banner_1.png`, `banner_2.png`, `banner_3.png` — Local promotional banner assets.

### Modified
- `gradle/libs.versions.toml` & `app/build.gradle.kts` — Added Coil 3.3.0 (`coil-compose`, `coil-network-okhttp`).
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/enitites/HomeSection.kt` — Fixed `PRODUCTS_INDEX = 2` (was `1`) and removed unused `FillableData` import.
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/use_case/GetHomeDataUseCase.kt` — Preserved `result.data.isNullOrEmpty().not()` check; added empty-categories guard and `categories.shuffled().take(3)`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/HomeActions.kt` — Defined `HomeActions` and `HomeUIEvents` (`NavigateToCategoriesEvent`, `ShowMessageEvent`).
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/HomeState.kt` — Added `favoriteProductIds: Set<String>` (in-memory only) and `isLoading: Boolean`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/HomeViewModel.kt` — Migrated `CoroutineScope(Dispatchers.IO)` to `viewModelScope.launch(Dispatchers.IO)`, added duplicate-load guard, local favorite toggle, and event emission.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/sections_factory/BannersHomeFactoryImpl.kt` — `HorizontalPager` rendering `banner_1/2/3.png` as-is, shimmer loading, and `internal HomeSectionErrorCard`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/sections_factory/CategoriesHomeFactoryImpl.kt` — Header with clickable **View All**, 2-row `LazyHorizontalGrid` (`80.dp` circular Coil 3 `AsyncImage` + 2-line label), shimmer loading, and error card.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/sections_factory/ProductsHomeFactoryImpl.kt` — Section header + `LazyRow` of `ProductCard` (`176.dp`), shimmer loading, and error card.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/HomeView.kt` — `collectAsStateWithLifecycle()`, `LaunchedEffect(Unit)` event collector with `SnackbarHost`, `onViewAllCategories`, stable `LazyColumn` keys, `itemsIndexed` null-data fallback, and remembered factories.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/main/MainShellView.kt` & `app/src/main/java/com/route/ecommercec20/MainActivity.kt` — Wired `onViewAllCategories` to switch to `HomeTab.CATEGORIES`.
- `app/src/main/res/values/strings.xml` & `app/src/main/res/values-ar/strings.xml` — Added 13 matching EN/AR string keys.

### Documentation Synced
- `docs/04-theme-and-ui-components.md` — Catalogued `FavoriteCircleButton`, `ProductCard`, `Modifier.shimmerEffect()`, `PriceFormatter`, new `testTag`s, and 13 EN/AR strings.
- `docs/LLD.md` — Added Coil 3.3.0 to metadata and updated `core/` and `features/commerce/presentation/home/` package structure.
- `docs/13-feature-home.md` — Created Home tab feature deep dive.
- `docs/README.md` & `docs/walkthroughs/README.md` — Registered new docs and this walkthrough.

---

## API Changes
- None added in this slice (uses existing `CommerceApiClient` categories/products endpoints via `CommerceRepo`).

## Composables
- Added `FavoriteCircleButton`, `ProductCard`, and `Modifier.shimmerEffect()` in `core/composobles/`; catalogued in [docs/04-theme-and-ui-components.md](../04-theme-and-ui-components.md).
- Implemented `BannersHomeFactoryImpl`, `CategoriesHomeFactoryImpl`, `ProductsHomeFactoryImpl`, and `internal HomeSectionErrorCard` in `features/commerce/presentation/home/sections_factory/`.

## DI
- None (no new Hilt bindings). Coil 3 uses its own default unauthenticated `OkHttpClient`, isolated from Retrofit's authenticated client.

## Routing
- No new `@Serializable` routes. Wired `HomeView.onViewAllCategories` → `MainShellView` tab switch to `HomeTab.CATEGORIES`.

## Localization
- Added 13 matching EN/AR keys in `values/strings.xml` and `values-ar/strings.xml`:
  - `home_categories_title`, `home_view_all`, `home_section_error`, `common_retry`, `home_product_coming_soon`, `home_category_coming_soon`, `home_banner_coming_soon`
  - `product_price_egp`, `product_review_rating`
  - `cd_home_banner`, `cd_add_to_favorites`, `cd_remove_from_favorites`, `cd_add_to_cart`

## Storage
- None (`favoriteProductIds` is held in memory in `HomeState` until Wishlist API integration).

## Build / Manifest / Keep Rules
- Updated `gradle/libs.versions.toml` and `app/build.gradle.kts` to add `io.coil-kt.coil3:coil-compose:3.3.0` and `io.coil-kt.coil3:coil-network-okhttp:3.3.0`.
- `AndroidManifest.xml` and `app/src/main/keepRules/rules.keep` unchanged.

## Verification
- **Gradle:** `./gradlew compileDebugKotlin lintDebug` — `BUILD SUCCESSFUL` (0 errors).
- **Security Audit (Stage 4):** **PASS WITH NOTES** (0 issues introduced in Stage 2 changes; pre-existing baseline issues noted).

## Testing
- Stage 3 QA (`mobile-qa-engineer`) was not requested and skipped per workflow.

## Known Limitations / Follow-Ups
- `favoriteProductIds` is in-memory only; persist via Wishlist API when integrated.
- Banner, category, product, and add-to-cart taps display placeholder snackbars until target screens/APIs are wired.
- `HomeView` receives `searchQuery` from `MainShellView` but does not yet filter Home sections.

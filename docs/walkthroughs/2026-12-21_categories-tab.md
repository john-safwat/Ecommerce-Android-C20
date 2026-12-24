# Walkthrough: Categories Tab (Master-Detail Browse)

- **Date:** 2026-12-21
- **Summary:** Replaced the `TabTemplatePlaceholder` Categories tab with a full Clean Architecture + MVI master-detail Categories screen featuring a vertical category rail, promotional category banner with Coil 3 image loading, 3-column subcategory grid with parent-image fallback, client-side search filtering, per-session in-memory caching with job cancellation on rapid category switching, full EN/AR RTL localization, shimmer/error/empty states, and UI automation test tags.

---

## Files Changed

### Created (9)
- `app/src/main/java/com/route/ecommercec20/features/commerce/data/models/SubCategoriesResponse.kt` — Nullable Gson DTO for `GET /api/v1/categories/{categoryId}/subcategories` (with defensive nullable `image: String? = null`).
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/enitites/SubCategory.kt` — Domain entity (`id`, `name`, `categoryId`, `imageUrl: String? = null`).
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/use_case/GetCategoriesUseCase.kt` — Use case delegating to `CommerceRepo.getCategories()`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/use_case/GetSubCategoriesUseCase.kt` — Use case delegating to `CommerceRepo.getSubCategories(categoryId)`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/categories/CategoriesState.kt` — MVI state (`categories`, `selectedCategory`, `subcategories`, `searchQuery`, computed `filteredSubCategories`).
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/categories/CategoriesActions.kt` — `CategoriesActions` & `CategoriesUIEvents` sealed interfaces.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/categories/CategoriesViewModel.kt` — `@HiltViewModel` extending `BaseViewModel`, `viewModelScope.launch(Dispatchers.IO)`, duplicate-load guard, auto-select first category, `subcategoriesJob` cancellation + ID verification on rapid switch, per-session `subCategoriesCache` (bypassed on explicit retry).
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/categories/CategoriesComposables.kt` — `CategoryRail`, `CategoryRailItem`, `CategoryPromoBanner`, and `SubcategoryGridTile` (Coil 3 `AsyncImage`; subcategory tiles fall back to selected parent `Category.image`).
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/categories/CategoriesStateViews.kt` — `CategoriesLoadingShimmer`, `SubcategoriesGridShimmer`, `CategoriesErrorView`, and `CategoriesEmptyView`.

### Modified (7)
- `app/src/main/java/com/route/ecommercec20/features/commerce/data/datasource/api/CommerceApiClient.kt` — Added `getSubCategories(@Path("categoryId") categoryId: String): SubCategoriesResponse`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/data/mapper/CommerceMapper.kt` — Added `SubCategoriesResponse.toSubCategories(): List<SubCategory>`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/domain/repo/CommerceRepo.kt` — Added `getSubCategories(categoryId: String): Results<List<SubCategory>>`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/data/repo/CommreceRepoImpl.kt` — Implemented `getSubCategories` wrapped in `safeCall`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/categories/CategoriesView.kt` — Replaced `TabTemplatePlaceholder` with full master-detail Categories tab (no duplicate `Scaffold`/top/bottom bar), optional `onCategoryShopNow`/`onSubCategoryClick` callbacks defaulting to localized "coming soon" snackbar, EN/AR RTL-safe, `@Preview`s.
- `app/src/main/java/com/route/ecommercec20/MainActivity.kt` — Wired `searchQuery`, `onCategoryShopNow = null`, `onSubCategoryClick = null` into `CategoriesView`.
- `app/src/main/res/values/strings.xml` & `app/src/main/res/values-ar/strings.xml` — Added 13 EN/AR strings and content descriptions for Categories.

### Documentation Synced
- `docs/13-feature-categories.md` — Created feature deep dive for the Categories tab.
- `docs/09-network-layer.md` — Created network layer reference covering `NetworkModule`, `CommerceApiClient`, DTOs, `Results`, `safeCall`, and `AppError`.
- `docs/LLD.md` — Updated §2 package structure and §6.1 Categories MVI contract.
- `docs/04-theme-and-ui-components.md` — Added Categories `testTag`s (§3) and EN/AR strings (§4).
- `docs/13-feature-home-shell.md` — Updated Categories row in §4 to link to `13-feature-categories.md`.
- `docs/README.md` & `docs/walkthroughs/README.md` — Registered new docs and this walkthrough.

---

## API Changes
- Added `GET /api/v1/categories/{categoryId}/subcategories` (`CommerceApiClient.getSubCategories`).
- Added `SubCategoriesResponse` DTO with defensive nullable `image: String? = null` and `toSubCategories()` mapper.

## Composables
- Added feature-scoped composables in `features/commerce/presentation/categories/`: `CategoryRail`, `CategoryRailItem`, `CategoryPromoBanner`, `SubcategoryGridTile`, `CategoriesLoadingShimmer`, `SubcategoriesGridShimmer`, `CategoriesErrorView`, and `CategoriesEmptyView`.
- Replaced `CategoriesView` body and exposed `CategoriesContent` for `@Preview`s (`CategoriesViewPopulatedPreview`, `CategoriesViewLoadingPreview`, `CategoriesViewErrorPreview`, `CategoriesViewEmptyPreview`).
- No new shared composables added to `core/composobles/`.

## DI
- No changes required to `CommerceModule.kt` (scoping intentionally left unchanged per user request).
- `GetCategoriesUseCase`, `GetSubCategoriesUseCase`, and `CategoriesViewModel` use constructor injection (`@Inject` / `@HiltViewModel`).

## Routing
- No new `@Serializable` routes added to `core/routes/AppRoutes.kt`.
- Updated `HomeRoute` slot in `MainActivity.kt` to pass `searchQuery`, `onCategoryShopNow = null`, and `onSubCategoryClick = null` into `CategoriesView`.

## Localization
- Added 13 EN/AR keys in `app/src/main/res/values/strings.xml` and `app/src/main/res/values-ar/strings.xml`:
  - `categories_shop_now`, `categories_shop_all`
  - `categories_error_title`, `categories_subcategories_error_title`
  - `categories_empty_title`, `categories_empty_subtitle`
  - `categories_subcategories_empty_title`, `categories_subcategories_empty_subtitle`
  - `categories_search_empty_title`, `categories_search_empty_subtitle`
  - `categories_products_coming_soon`
  - `cd_category_banner`, `cd_subcategory_item`

## Storage
- None (no new `LocalKey` DataStore keys; subcategory cache is in-memory per ViewModel session).

## Build / Manifest / Keep Rules
- None (`gradle/libs.versions.toml`, `AndroidManifest.xml`, and `app/src/main/keepRules/rules.keep` unchanged).

## Verification
- **Gradle:** `./gradlew compileDebugKotlin lintDebug` — `BUILD SUCCESSFUL`.
- **Security Audit (Stage 4):** **PASS** for Categories tab scope (`0 CRITICAL`, `0 HIGH`, `0 MEDIUM`).

## Testing
- Optional Stage 3 QA (`mobile-qa-engineer`) was not requested and skipped.

## Known Limitations / Follow-Ups
- `onCategoryShopNow` and `onSubCategoryClick` currently default to a "coming soon" snackbar; wire both to `ProductListRoute` once implemented.
- **Stage 4 Security Audit Follow-Ups (Categories scope):**
  - `CAT-01` (LOW): Validate non-blank `categoryId` & filter blank IDs in `CategoriesResponse.toCategories()`.
  - `CAT-02` (LOW): Add R8 keep rules for `SubCategoriesResponse` and DTOs in `app/src/main/keepRules/rules.keep`.
- **Pre-existing Baseline Security Findings:**
  - `BASE-01` (HIGH): `HttpLoggingInterceptor` is not debug-gated in `NetworkModule.kt`.
  - `BASE-02` / `BASE-03` (MEDIUM): `usesCleartextTraffic="false"` and backup rules in `AndroidManifest.xml`.

# Walkthrough: Home Navigation Bar, Search Header & Tabs Template

- **Date:** 2026-12-17
- **Summary:** Implemented the authenticated `MainShellView` tabbed navigation shell for `HomeRoute`, featuring a branded top search header (`RouteBrandHeader`), a 4-tab rounded `#004182` bottom navigation bar (`RouteBottomNavBar`), reusable tab template placeholders (`TabTemplatePlaceholder`), and feature-isolated slot wiring in `MainActivity.kt` for `HomeView`, `CategoriesView`, `WishlistView`, and `ProfileView`, complete with full EN/AR RTL localization and UI automation test tags.

---

## Files Changed

### Created (9)
- `app/src/main/res/values-ar/strings.xml` — Arabic RTL translations for all 15 new string keys plus `app_name`.
- `app/src/main/java/com/route/ecommercec20/core/composobles/RouteBrandHeader.kt` — Branded top header with tinted Route logo, `50.dp` pill search bar (`BasicTextField` with clear & IME search), and `48.dp` cart button with optional `BadgedBox` count (`99+` cap).
- `app/src/main/java/com/route/ecommercec20/core/composobles/RouteBottomNavBar.kt` — `RouteNavItem` data class and `RouteBottomNavBar` (`#004182` surface, `16.dp` top corners, `navigationBarsPadding()`, `60.dp` row, `48.dp` `Role.Tab` targets, `40.dp` animated white circle indicator).
- `app/src/main/java/com/route/ecommercec20/core/composobles/TabTemplatePlaceholder.kt` — Reusable centered tab placeholder with icon badge, localized title/subtitle, and active search query pill.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/main/HomeTab.kt` — 4-tab enum (`HOME`, `CATEGORIES`, `WISHLIST`, `PROFILE`) with `showsSearchHeader = false` on `PROFILE` and `toRouteNavItem()`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/main/MainShellView.kt` — Root `Scaffold` with `AnimatedVisibility` header, `RouteBottomNavBar`, `SnackbarHost`, `rememberSaveable` tab & query state, `rememberSaveableStateHolder`, `BackHandler`, and `testTagsAsResourceId = true`.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/categories/CategoriesView.kt` — Categories tab template (`screen_categories_tab`).
- `app/src/main/java/com/route/ecommercec20/features/wishlist/presentation/WishlistView.kt` — Wishlist tab template (`screen_wishlist_tab`).
- `app/src/main/java/com/route/ecommercec20/features/profile/presentation/ProfileView.kt` — Profile tab template (`screen_profile_tab`).

### Modified (3)
- `app/src/main/res/values/strings.xml` — Added 15 EN keys for search, tabs, placeholder subtitles, and accessibility content descriptions.
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/HomeView.kt` — Replaced stub with `HomeView(searchQuery: String, modifier: Modifier = Modifier)` (`screen_home_tab`).
- `app/src/main/java/com/route/ecommercec20/MainActivity.kt` — Wired `composable<HomeRoute>` to `MainShellView` with all 4 feature tab slots and removed unused `dagger.hilt.EntryPoint` import.

### Documentation Synced
- `docs/LLD.md` — Updated package layout (`core/composobles/`, `main/`, template views) and added §3.1 Main Tabbed Shell.
- `docs/03-routing.md` — Created active route table, navigation graph, and `MainShellView` tab/back-stack behavior.
- `docs/04-theme-and-ui-components.md` — Created theme token reference, full `core/composobles/` catalogue, `testTag` registry, and EN/AR string table.
- `docs/13-feature-home-shell.md` — Created feature deep dive for `MainShellView` and tab templates.
- `docs/README.md` & `docs/walkthroughs/README.md` — Registered all new docs and this walkthrough.

---

## API Changes
- None.

## Composables
- Added `RouteBrandHeader`, `RouteBottomNavBar` (+ `RouteNavItem`), and `TabTemplatePlaceholder` in `core/composobles/`, all catalogued in [docs/04-theme-and-ui-components.md](../04-theme-and-ui-components.md).
- Added feature shell `MainShellView` (`features/commerce/presentation/main/`) and 4 tab templates (`HomeView`, `CategoriesView`, `WishlistView`, `ProfileView`).

## DI
- None (no new Hilt `@Module`, `@Provides`, or `@Binds` bindings).

## Routing
- No new `@Serializable` routes added to `core/routes/AppRoutes.kt`.
- Updated `composable<HomeRoute>` in `MainActivity.kt` to render `MainShellView` with slot lambdas for all 4 tabs; documented in [docs/03-routing.md](../03-routing.md).

## Localization
- Created `app/src/main/res/values-ar/strings.xml` and updated `app/src/main/res/values/strings.xml` with 15 EN/AR keys:
  - `home_search_placeholder`, `home_search_active_query`, `home_cart_coming_soon`, `home_search_submitted`
  - `tab_home`, `tab_categories`, `tab_wishlist`, `tab_profile`
  - `tab_home_placeholder_subtitle`, `tab_categories_placeholder_subtitle`, `tab_wishlist_placeholder_subtitle`, `tab_profile_placeholder_subtitle`
  - `cd_route_logo`, `cd_open_cart`, `cd_clear_search`

## Storage
- None (no new `LocalKey` DataStore keys).

## Build / Manifest / Keep Rules
- None (`gradle/libs.versions.toml`, `AndroidManifest.xml`, and `app/src/main/keepRules/rules.keep` unchanged).

## Verification
- **Gradle:** `./gradlew compileDebugKotlin lintDebug` — `BUILD SUCCESSFUL in 1m 16s` (0 errors, 0 new lint warnings across all created/modified files).
- **Security Audit (Stage 4):** **PASS** (`0 CRITICAL`, `0 HIGH`, `0 MEDIUM`, `2 LOW`, `1 INFO`). Confirmed zero secrets/PII, safe `%1$s` string formatting, zero `core/` → `features/` imports, and zero cross-feature imports.

## Testing
- Stage 3 QA (`mobile-qa-engineer`) was not requested and skipped per workflow.
- All 15 interactive elements and tab roots include `Modifier.testTag(...)` with `testTagsAsResourceId = true` on `MainShellView`'s `Scaffold` for future Compose UI and Appium tests.

## Known Limitations / Follow-Ups
- All 4 tab screens currently render `TabTemplatePlaceholder`; replace with real MVI screens (`HomeViewModel`, `CategoriesViewModel`, `WishlistViewModel`, `ProfileViewModel`) in upcoming feature slices.
- Cart icon and IME search submit currently display placeholder snackbars; wire `onCartClick` → `CartRoute` and `onSearchSubmit` → `ProductListRoute` once implemented.
- **Low-severity security follow-ups from Stage 4:**
  - `SEC-L1`: Cap `searchQuery` length (e.g., `it.take(120)`) in `MainShellView` `onSearchQueryChange` to prevent oversized `rememberSaveable` bundles.
  - `SEC-L2`: Use `HomeTab.entries.getOrNull(index)?.let { selectedTab = it }` instead of direct indexing in `MainShellView`.
- **Repo hygiene note (`SEC-I1`):** Do not commit untracked `.kotlin/` build artifacts.

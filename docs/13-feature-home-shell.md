# Feature: Home Navigation Bar, Search Header & Tabs Shell (`MainShellView`)

> Packages: `features/commerce/presentation/main/`, `features/commerce/presentation/home/`, `features/commerce/presentation/categories/`, `features/wishlist/presentation/`, `features/profile/presentation/`.
> Shared UI primitives: `core/composobles/RouteBrandHeader.kt`, `RouteBottomNavBar.kt`, `TabTemplatePlaceholder.kt` (see [04-theme-and-ui-components.md](./04-theme-and-ui-components.md)).

---

## 1. Overview

`MainShellView` is the authenticated root shell hosted by `HomeRoute` in `MainActivity.kt`. It provides:
1. **Branded Top Search Header (`RouteBrandHeader`):** Route logo, pill-shaped search input with clear button and IME search action, and a cart icon button with optional item-count badge (capped at `99+`). Automatically hidden via `AnimatedVisibility` on the Profile tab.
2. **4-Tab Bottom Navigation Bar (`RouteBottomNavBar`):** Rounded `#004182` surface with `Home`, `Categories`, `Wishlist`, and `Profile` tabs, `48.dp` `Role.Tab` targets, and an animated `40.dp` white circular active indicator.
3. **Feature-Isolated Tab Slots:** Four composable slot lambdas wired in `MainActivity.kt` so `commerce`, `wishlist`, and `profile` never import each other.

---

## 2. Component Architecture

```mermaid
flowchart TD
    MainAct["MainActivity.kt (composable<HomeRoute>)"] --> Shell["MainShellView (Scaffold + SnackbarHost)"]
    Shell -->|"topBar (AnimatedVisibility)"| Header["RouteBrandHeader"]
    Shell -->|bottomBar| NavBar["RouteBottomNavBar"]
    Shell -->|"SaveableStateHolder (key = selectedTab.name)"| Slots["Tab Content Slots"]
    Slots -->|HomeTab.HOME| Home["HomeView(searchQuery)"]
    Slots -->|HomeTab.CATEGORIES| Cat["CategoriesView(searchQuery)"]
    Slots -->|HomeTab.WISHLIST| Wish["WishlistView(searchQuery)"]
    Slots -->|HomeTab.PROFILE| Prof["ProfileView()"]
```

---

## 3. Contracts

### 3.1 `HomeTab` (`features/commerce/presentation/main/HomeTab.kt`)

```kotlin
enum class HomeTab(
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    val testTag: String,
    val showsSearchHeader: Boolean = true,
) {
    HOME(R.string.tab_home, Icons.Outlined.Home, "tab_home"),
    CATEGORIES(R.string.tab_categories, Icons.Outlined.GridView, "tab_categories"),
    WISHLIST(R.string.tab_wishlist, Icons.Outlined.FavoriteBorder, "tab_wishlist"),
    PROFILE(R.string.tab_profile, Icons.Outlined.Person, "tab_profile", showsSearchHeader = false);

    fun toRouteNavItem(): RouteNavItem
}
```

### 3.2 `MainShellView` (`features/commerce/presentation/main/MainShellView.kt`)

```kotlin
@Composable
fun MainShellView(
    homeContent: @Composable (searchQuery: String) -> Unit,
    categoriesContent: @Composable (searchQuery: String) -> Unit,
    wishlistContent: @Composable (searchQuery: String) -> Unit,
    profileContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    cartItemCount: Int = 0,
    onCartClick: (() -> Unit)? = null,
    onSearchSubmit: ((String) -> Unit)? = null,
)
```

### 3.3 State & Interaction Rules
- **Local Saveable State:** `selectedTab` (`HomeTab.HOME` default) and `searchQuery` (`""` default) are stored with `rememberSaveable`.
- **Per-Tab State Preservation:** `rememberSaveableStateHolder().SaveableStateProvider(key = selectedTab.name)` preserves scroll and UI state when switching tabs.
- **Back Navigation:** `BackHandler(enabled = selectedTab != HomeTab.HOME)` navigates back to `HomeTab.HOME` before allowing the system back action to exit.
- **Fallback Placeholder Actions:**
  - When `onCartClick == null`, tapping the cart icon displays a snackbar (`R.string.home_cart_coming_soon`).
  - When `onSearchSubmit == null` and trimmed query is non-empty, IME Search displays a snackbar (`R.string.home_search_submitted`).
- **Accessibility & Testability:** Root `Scaffold` enables `semantics { testTagsAsResourceId = true }`; all 15 interactive elements and tab roots carry `Modifier.testTag(...)`.

---

## 4. Tab Template Screens

All four tabs currently render `TabTemplatePlaceholder` as ready-to-replace feature shells:

| Tab | File | Signature | `testTag` |
| :--- | :--- | :--- | :--- |
| Home | `features/commerce/presentation/home/HomeView.kt` | `HomeView(searchQuery: String, modifier: Modifier = Modifier)` | `screen_home_tab` |
| Categories | `features/commerce/presentation/categories/CategoriesView.kt` | `CategoriesView(searchQuery: String, modifier: Modifier = Modifier, onCategoryShopNow: ((Category) -> Unit)? = null, onSubCategoryClick: ((SubCategory) -> Unit)? = null, viewModel: CategoriesViewModel = hiltViewModel())` (implemented — see [13-feature-categories.md](./13-feature-categories.md)) | `screen_categories_tab` |
| Wishlist | `features/wishlist/presentation/WishlistView.kt` | `WishlistView(searchQuery: String, modifier: Modifier = Modifier)` | `screen_wishlist_tab` |
| Profile | `features/profile/presentation/ProfileView.kt` | `ProfileView(modifier: Modifier = Modifier)` | `screen_profile_tab` |

---

## 5. Known Follow-Ups
- Wire real `HomeViewModel`, `CategoriesViewModel`, `WishlistViewModel`, and `ProfileViewModel` backed by Route REST APIs (`LLD.md` §4–§6).
- Wire `onCartClick` to `CartRoute` and `onSearchSubmit` to `ProductListRoute(searchQuery = ...)` once those routes are implemented.
- **Security audit low-priority hardening (Stage 4):**
  - `SEC-L1`: Cap `searchQuery` length (e.g., `it.take(120)`) in `onSearchQueryChange` to prevent oversized strings in `rememberSaveable` bundles.
  - `SEC-L2`: Replace direct `HomeTab.entries[index]` lookup with `HomeTab.entries.getOrNull(index)?.let { selectedTab = it }`.

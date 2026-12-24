# Navigation & Routing (`AppRoutes.kt`)

> Ground truth: `app/src/main/java/com/route/ecommercec20/core/routes/AppRoutes.kt` and `app/src/main/java/com/route/ecommercec20/MainActivity.kt`.
> Navigation library: Navigation Compose `2.10.2` with type-safe Kotlinx Serialization routes.

---

## 1. Active `@Serializable` Routes

| Route | Type | Arguments | Destination Composable | Back-Stack Behavior |
| :--- | :--- | :--- | :--- | :--- |
| `LoginRoute` | `@Serializable object` | None | `LoginView` (`startDestination`) | Navigates to `RegisterRoute` or replaces stack on `HomeRoute` via `popUpTo<LoginRoute> { inclusive = true }` |
| `RegisterRoute` | `@Serializable object` | None | `RegisterView` | Returns to `LoginRoute` via `navController.popBackStack()` |
| `HomeRoute` | `@Serializable object` | None | `MainShellView` (4-tab shell) | Root authenticated destination; internal tab switching managed inside `MainShellView` |
| `ProductDetailsRoute` | `@Serializable data class` | `productId: String` | `ProductDetailsView` (top-level, bottom bar hidden) | Pushed above `HomeRoute` / `ProductListRoute`; pops back to the previous destination via `navController.navigateUp()` |

---

## 2. Navigation Graph

```mermaid
flowchart LR
    Login["LoginRoute (startDestination)"] -->|onRegisterNav| Register["RegisterRoute"]
    Register -->|popBackStack| Login
    Login -->|"onHomeNav (popUpTo LoginRoute, inclusive=true)"| Home["HomeRoute → MainShellView"]

    subgraph Shell["MainShellView (SaveableStateHolder + BackHandler)"]
        T1["HomeTab.HOME → HomeView(searchQuery)"]
        T2["HomeTab.CATEGORIES → CategoriesView(searchQuery)"]
        T3["HomeTab.WISHLIST → WishlistView(searchQuery)"]
        T4["HomeTab.PROFILE → ProfileView()"]
    end

    Home --> Shell
    T1 -->|"onProductClick(productId)"| PD["ProductDetailsRoute → ProductDetailsView"]
    PD -->|"onBackClick / navigateUp"| Prev["Previous destination<br/>(HomeRoute)"]
```

---

## 3. `HomeRoute` & `MainShellView` Tab Behavior

`composable<HomeRoute>` in `MainActivity.kt` hosts `MainShellView` and wires all four feature tabs via slot lambdas so feature packages remain isolated (zero cross-feature imports):

```kotlin
composable<HomeRoute> {
    MainShellView(
        homeContent = { searchQuery, onViewAllCategories ->
            HomeView(
                searchQuery = searchQuery,
                onViewAllCategories = onViewAllCategories,
                onProductClick = { productId ->
                    navController.navigate(ProductDetailsRoute(productId))
                },
            )
        },
        categoriesContent = { searchQuery -> CategoriesView(searchQuery = searchQuery) },
        wishlistContent = { searchQuery -> WishlistView(searchQuery = searchQuery) },
        profileContent = { ProfileView() },
    )
}
composable<ProductDetailsRoute> {
    ProductDetailsView(
        onBackClick = { navController.navigateUp() },
    )
}
```

### 3.1 `ProductDetailsRoute` Entry Points (Top-Level Pushed Route)
`ProductDetailsRoute(productId: String)` is declared directly under `NavHost` (outside `MainShellView`), so the bottom navigation bar is hidden and `ProductDetailsView` renders its own `Scaffold`, `RouteTopAppBar`, and `StickyPriceCheckoutBar`.

| Entry Point | Source Callback | Route Arguments Passed |
| :--- | :--- | :--- |
| Home product carousel card | `HomeView.onProductClick(productId)` | `productId = product.id` |

> `ProductDetailsViewModel` reads `productId` type-safely via `savedStateHandle.toRoute<ProductDetailsRoute>().productId.trim()` and validates it against `String.isValidProductId()`. `onSearchClick` and `onCartClick` are omitted in `MainActivity.kt` and currently fall back to localized "coming soon" snackbars (`R.string.product_details_search_coming_soon`, `R.string.home_cart_coming_soon`). See [13-feature-product-details.md](./13-feature-product-details.md).

### Internal Shell Rules
- **Tab enum:** `HomeTab` (`HOME`, `CATEGORIES`, `WISHLIST`, `PROFILE`) in `features/commerce/presentation/main/HomeTab.kt`.
- **Header visibility:** `RouteBrandHeader` is wrapped in `AnimatedVisibility(visible = selectedTab.showsSearchHeader)` — shown on `HOME`, `CATEGORIES`, and `WISHLIST`, and hidden on `PROFILE` (`showsSearchHeader = false`).
- **State preservation:**
  - `selectedTab` and `searchQuery` use `rememberSaveable` to survive configuration changes and process recreation.
  - Per-tab composable state (scroll position, local state) is preserved across tab switches via `rememberSaveableStateHolder().SaveableStateProvider(key = selectedTab.name)`.
- **System Back handling:** `BackHandler(enabled = selectedTab != HomeTab.HOME)` resets `selectedTab = HomeTab.HOME` instead of immediately exiting the app when on `CATEGORIES`, `WISHLIST`, or `PROFILE`. Pressing Back on `HOME` delegates to the default activity back behavior.
- **Future navigation hooks:** `MainShellView` exposes optional `onCartClick: (() -> Unit)? = null` and `onSearchSubmit: ((String) -> Unit)? = null` callbacks so `CartRoute` and `ProductListRoute` can be wired in `MainActivity.kt` without changing `MainShellView`.

---

## 4. Planned Routes (Not Yet Implemented)

Tracked in [LLD.md](./LLD.md#3-navigation-design-approuteskt):
- `SplashRoute` (session verification via `/api/v1/auth/verifyToken`)
- `ForgotPasswordRoute`
- `ProductListRoute(categoryId, subcategoryId, title, searchQuery)`
- `ProductDetailsRoute(productId)`
- `CartRoute`
- `CheckoutRoute(cartId, totalPrice)`

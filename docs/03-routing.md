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
| `ProductListRoute` | `@Serializable data class` | `categoryId: String? = null`, `subCategoryId: String? = null`, `title: String? = null` | `ProductListView` (top-level, bottom bar hidden) | Pushed above `HomeRoute` from Home categories, Categories "Shop Now"/"Shop All", and Categories subcategories; pops back via `navController.popBackStack()` |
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
    T1 -->|"onCategoryClick(category)"| PL["ProductListRoute → ProductListView<br/>(bottom bar hidden)"]
    T2 -->|"onCategoryShopNow(category)<br/>Shop Now / Shop All"| PL
    T2 -->|"onSubCategoryClick(subCategory)"| PL
    PL -->|onBackClick / popBackStack| Home
    T1 -->|"onProductClick(productId)"| PD["ProductDetailsRoute → ProductDetailsView"]
    PL -->|"onProductClick(productId)"| PD
    PD -->|"onBackClick / navigateUp"| Prev["Previous destination<br/>(HomeRoute or ProductListRoute)"]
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
                onCategoryClick = { category ->
                    navController.navigate(
                        ProductListRoute(
                            categoryId = category.id,
                            title = category.name,
                        ),
                    )
                },
                onProductClick = { productId ->
                    navController.navigate(ProductDetailsRoute(productId))
                },
            )
        },
        categoriesContent = { searchQuery ->
            CategoriesView(
                searchQuery = searchQuery,
                onCategoryShopNow = { category ->
                    navController.navigate(
                        ProductListRoute(
                            categoryId = category.id,
                            title = category.name,
                        ),
                    )
                },
                onSubCategoryClick = { subCategory ->
                    navController.navigate(
                        ProductListRoute(
                            categoryId = subCategory.categoryId,
                            subCategoryId = subCategory.id,
                            title = subCategory.name,
                        ),
                    )
                },
            )
        },
        wishlistContent = { searchQuery -> WishlistView(searchQuery = searchQuery) },
        profileContent = { ProfileView() },
    )
}
composable<ProductListRoute> {
    ProductListView(
        onBackClick = { navController.popBackStack() },
        onProductClick = { productId ->
            navController.navigate(ProductDetailsRoute(productId))
        },
    )
}
composable<ProductDetailsRoute> {
    ProductDetailsView(
        onBackClick = { navController.navigateUp() },
    )
}
```

### 3.1 `ProductListRoute` Entry Points (Top-Level Pushed Route)
`ProductListRoute` is declared directly under `NavHost` (outside `MainShellView`), so the bottom navigation bar is hidden and `ProductListView` renders its own `Scaffold` + `RouteBrandHeader` with back navigation (`onBackClick`).

| Entry Point | Source Callback | Route Arguments Passed |
| :--- | :--- | :--- |
| Home category tile | `HomeView.onCategoryClick(category)` | `categoryId = category.id`, `title = category.name` |
| Categories banner **Shop Now** / empty-state **Shop All** | `CategoriesView.onCategoryShopNow(category)` | `categoryId = category.id`, `title = category.name` |
| Categories subcategory grid tile | `CategoriesView.onSubCategoryClick(subCategory)` | `categoryId = subCategory.categoryId`, `subCategoryId = subCategory.id`, `title = subCategory.name` |

> Passing `categoryId` alongside `subCategoryId` enables the empty-subcategory fallback ("Browse All in Category") inside `ProductListViewModel` without an extra navigation hop. `onCartClick` is omitted in `MainActivity.kt` and currently falls back to a localized "coming soon" snackbar.

### 3.2 `ProductDetailsRoute` Entry Points (Top-Level Pushed Route)
`ProductDetailsRoute(productId: String)` is declared directly under `NavHost` (outside `MainShellView`), so the bottom navigation bar is hidden and `ProductDetailsView` renders its own `Scaffold`, `RouteTopAppBar`, and `StickyPriceCheckoutBar`.

| Entry Point | Source Callback | Route Arguments Passed |
| :--- | :--- | :--- |
| Home product carousel card | `HomeView.onProductClick(productId)` | `productId = product.id` |
| Products List 2-column grid card | `ProductListView.onProductClick(productId)` | `productId = product.id` |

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
- `CartRoute`
- `CheckoutRoute(cartId, totalPrice)`

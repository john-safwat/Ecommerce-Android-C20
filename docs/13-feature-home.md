# Feature Deep Dive: Home Tab (`features/commerce/presentation/home/`)

> Ground truth: `HomeView.kt`, `HomeViewModel.kt`, `HomeState.kt`, `HomeActions.kt`, `sections_factory/`, and `domain/use_case/GetHomeDataUseCase.kt`.
> Related docs: [04-theme-and-ui-components.md](./04-theme-and-ui-components.md), [13-feature-home-shell.md](./13-feature-home-shell.md), [LLD.md](./LLD.md).

---

## 1. Overview

The **Home** tab renders a vertically scrolling `LazyColumn` (`testTag = "home_sections_list"`) composed of three section types backed by a factory pattern (`HomeSectionsFactory<T>`):

1. **Banners** (`BannersHomeFactoryImpl`) — `HorizontalPager` displaying local promotional drawables (`banner_1.png`, `banner_2.png`, `banner_3.png`) as-is (text, button, and indicator dots are baked into the PNGs).
2. **Categories** (`CategoriesHomeFactoryImpl`) — section header with clickable **View All** (`onViewAllCategories` → switches to `HomeTab.CATEGORIES`) and a 2-row `LazyHorizontalGrid` of `80.dp` circular Coil 3 `AsyncImage` items with 2-line labels.
3. **Product Carousels** (`ProductsHomeFactoryImpl`) — category-titled `LazyRow`s of reusable `ProductCard` items (`176.dp` width) with discount strikethrough pricing, rating, favorite toggle, and add-to-cart button.

---

## 2. MVI Contract

### 2.1 `HomeState` (`HomeState.kt`)
- `sections: List<Resources<HomeSection>>` — defaults to `[Initial<BannersSection>, Initial<CategoriesSection>, Initial<ProductsSection>]`.
- `favoriteProductIds: Set<String> = emptySet()` — **in-memory only** until the Wishlist API is integrated.
- `isLoading: Boolean = false` — guards against duplicate concurrent loads.

### 2.2 `HomeActions` (`HomeActions.kt`)
| Action | Handler |
| :--- | :--- |
| `LoadHomeDataAction` | Re-invokes `GetHomeDataUseCase.getData()` on `viewModelScope.launch(Dispatchers.IO)` if not already loading. |
| `ViewAllCategoriesAction` | Emits `HomeUIEvents.NavigateToCategoriesEvent`. |
| `ClickBannerAction(index)` | Emits `ShowMessageEvent(R.string.home_banner_coming_soon)`. |
| `ClickCategoryAction(category)` | Emits `ShowMessageEvent(R.string.home_category_coming_soon)`. |
| `ClickProductAction(product)` | Emits `ShowMessageEvent(R.string.home_product_coming_soon)`. |
| `ToggleFavoriteAction(product)` | Toggles `product.id` in `HomeState.favoriteProductIds`. |
| `AddToCartAction(product)` | Emits `ShowMessageEvent(R.string.home_cart_coming_soon)`. |

### 2.3 `HomeUIEvents` (`HomeActions.kt`)
- `NavigateToCategoriesEvent` — collected in `HomeView` to invoke `onViewAllCategories()`.
- `ShowMessageEvent(@param:StringRes val messageResId: Int)` — displays a localized message in `HomeView`'s `SnackbarHost`.

---

## 3. Domain & Use Case (`GetHomeDataUseCase.kt`)

- `HomeSection` (`features/commerce/domain/enitites/HomeSection.kt`) defines `BANNERS_INDEX = 0`, `CATEGORIES_INDEX = 1`, and `PRODUCTS_INDEX = 2`.
- `GetHomeDataUseCase.getData()` fetches banners, then categories; when `categories.isNotEmpty()`, it selects `categories.shuffled().take(3)` and fetches products per selected category, appending non-empty `ProductsSection` entries (`productsResult.data.isNullOrEmpty().not()`).

---

## 4. Section Factories & States

| Factory | Success UI | Loading UI | Error UI |
| :--- | :--- | :--- | :--- |
| `BannersHomeFactoryImpl` | `HorizontalPager` (`aspectRatio(2f)`, `ContentScale.FillWidth`, `home_banner_$index`) | `aspectRatio(2f)` shimmer box | `internal HomeSectionErrorCard` with Retry |
| `CategoriesHomeFactoryImpl` | Header + **View All** (`home_categories_view_all`) + 2-row `LazyHorizontalGrid` (`80.dp` Coil 3 circles, `home_category_${id}`) | Shimmer header + 8 shimmer circle tiles | Header + `HomeSectionErrorCard` with Retry |
| `ProductsHomeFactoryImpl` | Category title + `LazyRow` of `ProductCard` (`176.dp`, `home_product_${id}`) | Shimmer title + 3 shimmer card placeholders (`176×228.dp`) | `HomeSectionErrorCard` with Retry |

---

## 5. Networking & Image Loading Notes

- **Coil 3.3.0** (`io.coil-kt.coil3:coil-compose` + `coil-network-okhttp`) uses its own unauthenticated `OkHttpClient`, completely separate from the app's Retrofit client, preventing `token` header leakage to external image hosts.
- `HomeView` collects state with `collectAsStateWithLifecycle()`, remembers all three factory instances, uses stable `LazyColumn` keys, and falls back to `BANNERS_INDEX` / `CATEGORIES_INDEX` / products factory when `section.data == null` (loading/error states).

---

## 6. Known Limitations / Follow-Ups

- `favoriteProductIds` is in-memory only; persist via `/api/v1/wishlist` once implemented.
- Banner, category, product, and add-to-cart taps emit placeholder snackbars until their target routes and APIs are wired.
- `MainShellView` passes `searchQuery` to `HomeView`, which does not yet filter Home sections.

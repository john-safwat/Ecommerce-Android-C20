# Theme, Design Tokens & Shared UI Component Catalogue

> Ground truth: `core/theme/` (`AppColors.kt`, `AppTheme.kt`, `AppTypo.kt`), `core/composobles/`, and `app/src/main/res/values*/strings.xml`.
> Per `AGENT.md` §1, every shared composable in `core/composobles/` must be documented here with its file path, full parameter signature (with defaults), and one-line purpose.

---

## 1. Theme Tokens

### 1.1 Colors (`core/theme/AppColors.kt` → `AppTheme.ColorScheme`)

| `AppColors` Constant | Hex | Material 3 `ColorScheme` Role(s) |
| :--- | :--- | :--- |
| `MAIN` | `#004182` | `primary`, `onPrimaryContainer`, `surfaceTint`, `outlineVariant` (15% alpha) |
| `WHITE` | `#FFFFFF` | `onPrimary`, `onSecondary`, `onError`, `background`, `surface`, `inverseOnSurface`, `surfaceBright`, `surfaceContainerLowest` |
| `TEXT` | `#06004F` | `secondary`, `onSecondaryContainer`, `onTertiary`, `onTertiaryContainer`, `onBackground`, `onSurface`, `inverseSurface` |
| `STROK` | `#4D004182` | `outline` |
| `DESCRIPTION` | `#6606004F` | `onSurfaceVariant` |
| `PRIMARY_CONTAINER` | `#D6E3FF` | `primaryContainer` |
| `INVERSE_PRIMARY` | `#A9C7FF` | `inversePrimary` |
| `SECONDARY_CONTAINER` | `#E1E0FF` | `secondaryContainer` |
| `STAR` | `#FDD835` | `tertiary` |
| `STAR_CONTAINER` | `#FFF8D6` | `tertiaryContainer` |
| `ERROR` | `#BA1A1A` | `error` |
| `ERROR_CONTAINER` | `#FFDAD6` | `errorContainer` |
| `ON_ERROR_CONTAINER` | `#410002` | `onErrorContainer` |
| `SURFACE_DIM` | `#D9DEE4` | `surfaceDim` |
| `SURFACE_CONTAINER_LOW` | `#F4F7FA` | `surfaceContainerLow` |
| `SURFACE_CONTAINER` | `#EDF1F5` | `surfaceVariant`, `surfaceContainer` |
| `SURFACE_CONTAINER_HIGH` | `#E4EAF1` | `surfaceContainerHigh` |
| `SURFACE_CONTAINER_HIGHEST` | `#DCE3EC` | `surfaceContainerHighest` |
| `BLACK` | `#000000` | `scrim` |

### 1.2 Shapes (`core/theme/AppTheme.kt`)

| Token | Shape |
| :--- | :--- |
| `extraSmall` | `RoundedCornerShape(4.dp)` |
| `small` | `RoundedCornerShape(8.dp)` |
| `medium` | `RoundedCornerShape(12.dp)` |
| `large` | `RoundedCornerShape(16.dp)` |
| `extraLarge` | `RoundedCornerShape(24.dp)` |

### 1.3 Typography (`core/theme/AppTypo.kt`)

Font family: `R.font.roboto` (`RobotoFontFamily`). Scales from `displayLarge` (`36.sp`, Bold) through `headlineLarge` (`24.sp`, W900), `titleLarge` (`18.sp`, SemiBold), `bodyLarge`/`bodyMedium`/`bodySmall` (`16`/`14`/`12.sp`, Normal), to `labelLarge`/`labelMedium`/`labelSmall` (`14`/`12`/`11.sp`, Medium).

---

## 2. Shared Composable Catalogue (`core/composobles/`)

> Note: Package path is `com.route.ecommercec20.core.composobles`. Shared composables must never import from `features/`.

### 2.1 `Spacing.kt`
- **File:** `app/src/main/java/com/route/ecommercec20/core/composobles/Spacing.kt`
- **Signatures:**
  ```kotlin
  @Composable fun Int.VerticalSpacing()
  @Composable fun Int.HorizontalSpacing()
  @Composable fun Int.Spacing()
  ```
- **Purpose:** Concise `dp`-based vertical, horizontal, and square `Spacer` extensions for consistent spacing across Compose layouts.

### 2.2 `RouteBrandHeader`
- **File:** `app/src/main/java/com/route/ecommercec20/core/composobles/RouteBrandHeader.kt`
- **Signature:**
  ```kotlin
  @Composable
  fun RouteBrandHeader(
      searchQuery: String,
      onSearchQueryChange: (String) -> Unit,
      onSearchSubmit: (String) -> Unit,
      onCartClick: () -> Unit,
      modifier: Modifier = Modifier,
      cartItemCount: Int = 0,
  )
  ```
- **Purpose:** Branded top header with status-bar inset padding, primary-tinted `img_route_logo` (`22.dp` height), pill-shaped `BasicTextField` search bar (`50.dp` min-height, `1.dp` primary border, clear button when non-empty, `ImeAction.Search`), and `48.dp` cart `IconButton` with optional `BadgedBox` count (hidden at `0`, capped at `"99+"`).
- **Previews:** `RouteBrandHeaderEmptyPreview`, `RouteBrandHeaderActiveBadgePreview`.

### 2.3 `RouteBottomNavBar` & `RouteNavItem`
- **File:** `app/src/main/java/com/route/ecommercec20/core/composobles/RouteBottomNavBar.kt`
- **Signatures:**
  ```kotlin
  data class RouteNavItem(
      val id: String,
      @param:StringRes val labelRes: Int,
      val icon: ImageVector,
      val testTag: String,
  )

  @Composable
  fun RouteBottomNavBar(
      items: List<RouteNavItem>,
      selectedIndex: Int,
      onItemSelected: (Int) -> Unit,
      modifier: Modifier = Modifier,
  )
  ```
- **Purpose:** Rounded top-corner (`16.dp`) `#004182` (`primary`) bottom navigation bar with `navigationBarsPadding()` inside the surface, `60.dp` icon row, `48.dp` `Role.Tab` touch targets inside a `selectableGroup()`, and a `40.dp` animated white (`onPrimary`) circular active indicator.
- **Previews:** `RouteBottomNavBarHomePreview`, `RouteBottomNavBarWishlistPreview`.

### 2.4 `TabTemplatePlaceholder`
- **File:** `app/src/main/java/com/route/ecommercec20/core/composobles/TabTemplatePlaceholder.kt`
- **Signature:**
  ```kotlin
  @Composable
  fun TabTemplatePlaceholder(
      icon: ImageVector,
      title: String,
      subtitle: String,
      modifier: Modifier = Modifier,
      searchQuery: String = "",
  )
  ```
- **Purpose:** Reusable centered tab template placeholder showing a `64.dp` circular `primaryContainer` icon badge, localized title and subtitle, and an optional active search-query pill when `searchQuery.isNotBlank()`.
- **Previews:** `TabTemplatePlaceholderPreview`, `TabTemplatePlaceholderQueryPreview`.

### 2.5 `FavoriteCircleButton`
- **File:** `app/src/main/java/com/route/ecommercec20/core/composobles/FavoriteCircleButton.kt`
- **Signature:**
  ```kotlin
  @Composable
  fun FavoriteCircleButton(
      isFavorite: Boolean,
      onClick: () -> Unit,
      modifier: Modifier = Modifier,
      testTag: String? = null,
  )
  ```
- **Purpose:** Reusable `32.dp` circular surface heart toggle button with `4.dp` elevation, `minimumInteractiveComponentSize()` (`48.dp` touch target), `Role.Button`, and localized add/remove accessibility labels.
- **Previews:** `FavoriteCircleButtonPreview`, `FavoriteCircleButtonActivePreview`.

### 2.6 `ProductCard`
- **File:** `app/src/main/java/com/route/ecommercec20/core/composobles/ProductCard.kt`
- **Signature:**
  ```kotlin
  @Composable
  fun ProductCard(
      title: String,
      imageUrl: String,
      price: Double,
      rating: Double,
      onClick: () -> Unit,
      onFavoriteClick: () -> Unit,
      onAddToCartClick: () -> Unit,
      modifier: Modifier = Modifier,
      priceAfterDiscount: Double? = null,
      isFavorite: Boolean = false,
      isAddingToCart: Boolean = false,
      testTag: String? = null,
  )
  ```
- **Purpose:** Pure `core/` reusable product card accepting primitive parameters only (zero `features/` imports). Renders a `128.dp` Coil 3 `AsyncImage` with `crossfade(true)` and `FavoriteCircleButton` overlay, 1-line ellipsized title, formatted EGP price with optional strikethrough original price when discounted, star rating row, and a `32.dp` circular primary add-to-cart button with loading spinner support.
- **Previews:** `ProductCardPreview`, `ProductCardDiscountedFavoritePreview`.

### 2.7 `Modifier.shimmerEffect()`
- **File:** `app/src/main/java/com/route/ecommercec20/core/composobles/shimmer/ShimmerModifier.kt`
- **Signature:**
  ```kotlin
  fun Modifier.shimmerEffect(): Modifier
  ```
- **Purpose:** Infinite linear-gradient shimmer animation (`1200ms`, `surfaceContainer` → `surfaceContainerHigh` → `surfaceContainer`) for loading skeleton placeholders.

### 2.8 `PriceFormatter` (`core/utils/`)
- **File:** `app/src/main/java/com/route/ecommercec20/core/utils/PriceFormatter.kt`
- **Signatures:**
  ```kotlin
  object PriceFormatter {
      fun formatAmount(amount: Double, locale: Locale = Locale.getDefault()): String
      fun formatRating(rating: Double, locale: Locale = Locale.getDefault()): String
  }
  ```
- **Purpose:** Locale-aware number formatting utilities for prices (grouping enabled, `0..2` fraction digits) and 1-decimal product ratings (`"%.1f"`).

---

## 3. UI Automation `testTag` Registry

`MainShellView` sets `semantics { testTagsAsResourceId = true }` on its root `Scaffold` so all tags below are exposed to both Compose UI tests and Appium/UIAutomator.

| `testTag` | Component / Screen | Role |
| :--- | :--- | :--- |
| `home_brand_logo` | `RouteBrandHeader` | Branded Route logo image |
| `home_search_bar` | `RouteBrandHeader` | Search pill container |
| `home_search_input` | `RouteBrandHeader` | `BasicTextField` search input |
| `home_search_clear` | `RouteBrandHeader` | Clear-query `IconButton` (visible when query non-empty) |
| `home_cart_button` | `RouteBrandHeader` | Cart `IconButton` |
| `home_cart_badge` | `RouteBrandHeader` | Cart item count `Badge` (visible when `cartItemCount > 0`) |
| `home_bottom_nav` | `RouteBottomNavBar` | Bottom navigation bar `Surface` |
| `tab_home` | `RouteBottomNavBar` (`HomeTab.HOME`) | Home tab (`Role.Tab`) |
| `tab_categories` | `RouteBottomNavBar` (`HomeTab.CATEGORIES`) | Categories tab (`Role.Tab`) |
| `tab_wishlist` | `RouteBottomNavBar` (`HomeTab.WISHLIST`) | Wishlist tab (`Role.Tab`) |
| `tab_profile` | `RouteBottomNavBar` (`HomeTab.PROFILE`) | Profile tab (`Role.Tab`) |
| `screen_home_tab` | `HomeView` | Home tab content root |
| `screen_categories_tab` | `CategoriesView` | Categories tab content root |
| `screen_wishlist_tab` | `WishlistView` | Wishlist tab content root |
| `screen_profile_tab` | `ProfileView` | Profile tab content root |
| `home_sections_list` | `HomeView` | Root `LazyColumn` of Home sections |
| `home_banner_<index>` | `BannersHomeFactoryImpl` | Promotional banner image in `HorizontalPager` |
| `home_categories_view_all` | `CategoriesHomeFactoryImpl` | Clickable "View All" action in Categories header |
| `home_category_<id>` | `CategoriesHomeFactoryImpl` | Circular category item in 2-row `LazyHorizontalGrid` |
| `home_product_<id>` | `ProductsHomeFactoryImpl` | `ProductCard` root in Home product carousel |
| `home_product_<id>_favorite` | `ProductCard` / `FavoriteCircleButton` | Favorite toggle button inside `ProductCard` |
| `home_product_<id>_add_to_cart` | `ProductCard` | Add-to-cart `+` button inside `ProductCard` |
| `categories_loading_shimmer` | `CategoriesLoadingShimmer` | Full master-detail shimmer skeleton |
| `categories_error_view` | `CategoriesErrorView` | Top-level categories error container |
| `categories_retry_button` | `CategoriesErrorView` | Retry button for top-level categories |
| `categories_empty_view` | `CategoriesEmptyView` | Empty categories, subcategories, or search matches container |
| `categories_rail` | `CategoryRail` | Left vertical category rail `LazyColumn` |
| `categories_rail_item_<id>` | `CategoryRailItem` | Individual category row in the rail |
| `categories_selected_title` | `CategoriesView` | Selected category title above hero banner |
| `categories_promo_banner` | `CategoryPromoBanner` | Selected category hero banner |
| `categories_shop_now_button` | `CategoryPromoBanner` | **Shop Now** button inside hero banner |
| `categories_subcategories_grid` | `CategoriesView` | 3-column subcategories `LazyVerticalGrid` |
| `categories_subcategories_error_view` | `CategoriesErrorView` | Subcategories error container |
| `categories_subcategories_retry_button` | `CategoriesErrorView` | Retry button for subcategories |
| `categories_subcategory_tile_<id>` | `SubcategoryGridTile` | Subcategory tile inside the 3-column grid |

---

## 4. Localization Strings (EN / AR)

Default strings live in `app/src/main/res/values/strings.xml` and Arabic RTL translations in `app/src/main/res/values-ar/strings.xml`.

| Key | English (`values/strings.xml`) | Arabic (`values-ar/strings.xml`) |
| :--- | :--- | :--- |
| `home_search_placeholder` | `what do you search for?` | `عمّ تبحث؟` |
| `home_search_active_query` | `Filtering by: %1$s` | `البحث عن: %1$s` |
| `home_cart_coming_soon` | `Shopping cart is coming soon` | `سلة التسوق قريباً` |
| `home_search_submitted` | `Searching for "%1$s"` | `جارٍ البحث عن "%1$s"` |
| `tab_home` | `Home` | `الرئيسية` |
| `tab_categories` | `Categories` | `الفئات` |
| `tab_wishlist` | `Wishlist` | `المفضلة` |
| `tab_profile` | `Profile` | `حسابي` |
| `tab_home_placeholder_subtitle` | `Featured offers, categories, and top products will appear here.` | `ستظهر العروض المميزة والفئات وأفضل المنتجات هنا.` |
| `tab_categories_placeholder_subtitle` | `Browse all categories and subcategories here.` | `تصفح جميع الفئات والفئات الفرعية هنا.` |
| `tab_wishlist_placeholder_subtitle` | `Your saved favorite products will appear here.` | `ستظهر منتجاتك المفضلة المحفوظة هنا.` |
| `tab_profile_placeholder_subtitle` | `Manage your account, addresses, and orders here.` | `أدر حسابك وعناوينك وطلباتك هنا.` |
| `cd_route_logo` | `Route logo` | `شعار روت` |
| `cd_open_cart` | `Open shopping cart` | `فتح سلة التسوق` |
| `cd_clear_search` | `Clear search` | `مسح البحث` |
| `home_categories_title` | `Categories` | `الفئات` |
| `home_view_all` | `View All` | `عرض الكل` |
| `home_section_error` | `Couldn't load this section` | `تعذّر تحميل هذا القسم` |
| `common_retry` | `Retry` | `إعادة المحاولة` |
| `home_product_coming_soon` | `Product details are coming soon` | `تفاصيل المنتج قريباً` |
| `home_category_coming_soon` | `Category products are coming soon` | `منتجات الفئة قريباً` |
| `home_banner_coming_soon` | `Offer details are coming soon` | `تفاصيل العرض قريباً` |
| `product_price_egp` | `EGP %1$s` | `%1$s ج.م` |
| `product_review_rating` | `Review (%1$s)` | `التقييم (%1$s)` |
| `cd_home_banner` | `Promotional banner %1$d` | `بانر ترويجي %1$d` |
| `cd_add_to_favorites` | `Add to favorites` | `إضافة إلى المفضلة` |
| `cd_remove_from_favorites` | `Remove from favorites` | `إزالة من المفضلة` |
| `cd_add_to_cart` | `Add to cart` | `إضافة إلى السلة` |
| `categories_shop_now` | `Shop Now` | `تسوق الآن` |
| `categories_shop_all` | `Shop All` | `تسوق الكل` |
| `categories_error_title` | `Couldn't load categories` | `تعذّر تحميل الفئات` |
| `categories_subcategories_error_title` | `Couldn't load subcategories` | `تعذّر تحميل الفئات الفرعية` |
| `categories_empty_title` | `No categories available` | `لا توجد فئات متاحة` |
| `categories_empty_subtitle` | `Please check back later for new collections.` | `يرجى المحاولة لاحقاً للاطلاع على التشكيلات الجديدة.` |
| `categories_subcategories_empty_title` | `No subcategories found` | `لا توجد فئات فرعية` |
| `categories_subcategories_empty_subtitle` | `Explore all products available in this category.` | `تصفح جميع المنتجات المتاحة ضمن هذه الفئة.` |
| `categories_search_empty_title` | `No matching subcategories` | `لا توجد فئات فرعية مطابقة` |
| `categories_search_empty_subtitle` | `Try another keyword or clear your search.` | `جرّب كلمة بحث أخرى أو امسح البحث.` |
| `categories_products_coming_soon` | `Category products are coming soon` | `منتجات الفئة قريباً` |
| `cd_category_banner` | `%1$s promotional banner` | `بانر ترويجي لفئة %1$s` |
| `cd_subcategory_item` | `%1$s subcategory` | `الفئة الفرعية %1$s` |

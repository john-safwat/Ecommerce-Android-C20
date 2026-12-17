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

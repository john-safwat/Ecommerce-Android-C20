# Route E-Commerce Reusable Component Specifications

Reusable Jetpack Compose components derived from the 8 Route E-Commerce UI screens. Place shared commerce components under `com.route.ecommercec20.core.composobles` (or feature-specific `presentation/composables/` when scoped to one feature).

---

## 1. Navigation & Chrome Components

### 1.1 `RouteBrandHeader` (Search + Cart Header)
Used on: **Categories**, **Product List**, **Wishlist** (and **Home**).
- **Layout:** `Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))`
  1. Top-left `Route` vector logo (`R.drawable.img_route_logo`, tinted `AppColors.MAIN`, height ~`22.dp`).
  2. `12.VerticalSpacing()`
  3. `Row(verticalAlignment = Alignment.CenterVertically)`
     - **Search Bar** (`Modifier.weight(1f).height(50.dp)`): `RoundedCornerShape(25.dp)`, `1.dp` border in `AppColors.MAIN`, white fill, leading search icon (`24.dp`, `AppColors.MAIN`), placeholder `"what do you search for?"` (`AppTypo().bodyMedium`, `AppColors.DESCRIPTION`).
     - `12.HorizontalSpacing()`
     - **Cart IconButton** (`48.dp` touch target): Shopping cart icon (`24.dp`, `AppColors.MAIN`) with optional live badge count.

### 1.2 `RouteTopAppBar` (Detail / Checkout Header)
Used on: **Product Details**, **Cart**.
- **Layout:** `CenterAlignedTopAppBar` on `AppColors.WHITE`.
  - **Navigation Icon:** Back arrow (`AppColors.MAIN`).
  - **Title:** Centered `Text` (`AppTypo().headlineSmall`, `AppColors.TEXT`), e.g. `"Product Details"`, `"Cart"`.
  - **Actions:** Search icon button + Shopping Cart icon button (`AppColors.MAIN`).

### 1.3 `RouteBottomNavBar`
Used on: **Home**, **Categories**, **Product List**, **Wishlist**, **Profile**.
- **Container:** Full-width `Surface` with `color = AppColors.MAIN`, `shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)`, height ~`56.dp`–`64.dp` (+ `navigationBarsPadding()`).
- **Items (4 evenly spaced tabs):**
  1. Home (House outline)
  2. Categories (4-square grid)
  3. Wishlist (Heart outline)
  4. Profile (Person outline)
- **States:**
  - **Selected:** `40.dp` `CircleShape` `Box` with `AppColors.WHITE` background and `24.dp` icon tinted `AppColors.MAIN`.
  - **Unselected:** `24.dp` icon tinted `AppColors.WHITE` (no background circle).

---

## 2. Auth Components

### 2.1 `AuthTextField` *(Implemented)*
Path: `features/auth/presentation/composables/AuthTextField.kt`
- White `OutlinedTextField` (`AppColors.WHITE` container, `AppTheme.shapes.large` / `16.dp` radius, transparent unfocused/focused indicator, `AppColors.ERROR` error indicator).
- Label above field in `AppTypo().bodyLarge` (`AppColors.WHITE` on `AppColors.MAIN` background) + `8.VerticalSpacing()`.
- Optional password mode with trailing `Visibility` / `VisibilityOff` icon toggle.
- Inline error `supportingText` in `AppTypo().bodySmall` (`AppColors.ERROR`).

### 2.2 `AuthPrimaryButton`
Used on: **Login**, **Register**.
- Full-width `Button`, `height = 64.dp`, `shape = AppTheme.shapes.large` (`16.dp`).
- Colors: `containerColor = AppColors.WHITE`, `contentColor = AppColors.MAIN`, `disabledContainerColor = AppColors.STROK`.
- Label: `AppTypo().headlineSmall` (SemiBold 20.sp). Replaces label with `CircularProgressIndicator(color = AppColors.MAIN)` when `Status.LOADING`.

---

## 3. Commerce Cards & Controls

### 3.1 `FavoriteCircleButton`
Used on: **Product Grid Card**, **Product Details Hero**, **Wishlist Item Card**.
- `32.dp` circular `Surface` (`CircleShape`, `color = AppColors.WHITE`, `shadowElevation = 4.dp`).
- Centered `18.dp`–`20.dp` heart icon (`AppColors.MAIN`):
  - Outlined heart when not in wishlist.
  - Filled heart when in wishlist.

### 3.2 `QuantityStepperPill`
Used on: **Product Details**, **Cart**.
- Capsule `Row` (`height = 42.dp`, `minWidth = 122.dp`, `background = AppColors.MAIN`, `shape = RoundedCornerShape(24.dp)`, `padding(horizontal = 12.dp)`).
- Contents:
  - Decrement icon (`RemoveCircleOutline`, `20.dp`, `AppColors.WHITE`)
  - Quantity `Text` (`AppTypo().titleLarge`, `AppColors.WHITE`, centered)
  - Increment icon (`AddCircleOutline`, `20.dp`, `AppColors.WHITE`)

### 3.3 `ProductGridCard`
Used on: **Product List** (2-column `LazyVerticalGrid`).
- **Container:** `Card` / `Surface` (`AppColors.WHITE`, `shape = AppTheme.shapes.large`, `border = BorderStroke(1.5.dp, AppColors.STROK)`).
- **Top Media (`~128.dp` height):** Full-width product image (`ContentScale.Crop`) with `FavoriteCircleButton` anchored `Alignment.TopEnd` (`padding = 8.dp`).
- **Body (`padding = 8.dp`):**
  1. Product title (`AppTypo().titleSmall`, `AppColors.TEXT`, `maxLines = 2`, `overflow = TextOverflow.Ellipsis`).
  2. `6.VerticalSpacing()`
  3. **Price Row:** Current price (`EGP 1,200`, `AppTypo().titleSmall`, `AppColors.TEXT`) + `8.HorizontalSpacing()` + optional strikethrough old price (`2000 EGP`, `AppTypo().labelMedium`, `AppColors.MAIN.copy(alpha = 0.6f)`, `TextDecoration.LineThrough`).
  4. `6.VerticalSpacing()`
  5. **Footer Row (`Arrangement.SpaceBetween`, `Alignment.CenterVertically`):**
     - Left: `Review (4.6)` (`AppTypo().bodySmall`, `AppColors.TEXT`) + `4.HorizontalSpacing()` + yellow star (`16.dp`, `AppColors.STAR`).
     - Right: `30.dp` circular `+` button (`AppColors.MAIN` fill, `AppColors.WHITE` plus icon).

### 3.4 `WishlistItemCard`
Used on: **Wishlist**.
- **Container:** Horizontal `Row` inside `Surface` (`AppColors.WHITE`, `shape = AppTheme.shapes.large`, `border = BorderStroke(1.dp, AppColors.STROK)`, `height = 113.dp`–`120.dp`).
- **Left Image:** `120.dp × matchHeight` rounded image (`AppTheme.shapes.large`, `1.dp` `AppColors.STROK` border).
- **Right Column (`Modifier.weight(1f).padding(10.dp)`):**
  1. **Top Row:** Title (`AppTypo().titleLarge`, `AppColors.TEXT`, `maxLines = 1`, ellipsis) + `FavoriteCircleButton` (filled heart).
  2. **Middle Row:** `15.dp` color swatch dot + `8.HorizontalSpacing()` + color label (`"Black color"`, `AppTypo().bodyMedium`, `AppColors.TEXT`).
  3. **Bottom Row (`Arrangement.SpaceBetween`, `Alignment.CenterVertically`):**
     - Left: Current price (`EGP 1,200`, `AppTypo().titleLarge`, `AppColors.TEXT`) + optional strikethrough old price (`EGP 1,500`, `AppTypo().labelMedium`, `AppColors.TEXT.copy(alpha = 0.6f)`).
     - Right: Compact `Button` (`AppColors.MAIN` fill, `AppTheme.shapes.large`, `height = 36.dp`, `"Add to Cart"` in `AppTypo().titleSmall`, `AppColors.WHITE`).

### 3.5 `CartItemCard`
Used on: **Cart**.
- **Container:** Horizontal `Row` inside `Surface` (`AppColors.WHITE`, `shape = AppTheme.shapes.large`, `border = BorderStroke(1.dp, AppColors.STROK)`, `height = 113.dp`–`120.dp`).
- **Left Image:** `120.dp × matchHeight` rounded image (`AppTheme.shapes.large`, `1.dp` `AppColors.STROK` border).
- **Right Column (`Modifier.weight(1f).padding(10.dp)`):**
  1. **Top Row:** Title (`AppTypo().titleLarge`, `AppColors.TEXT`, `maxLines = 1`, ellipsis) + Trash/Delete icon button (`22.dp`, `AppColors.TEXT`).
  2. **Middle Row:** `15.dp` color swatch dot + `6.HorizontalSpacing()` + variant metadata (`"Orange | Size: 40"`, `AppTypo().bodyMedium`, `AppColors.DESCRIPTION`).
  3. **Bottom Row (`Arrangement.SpaceBetween`, `Alignment.CenterVertically`):**
     - Left: Item price (`EGP 3,500`, `AppTypo().titleLarge`, `AppColors.TEXT`).
     - Right: `QuantityStepperPill`.

### 3.6 `StickyPriceCheckoutBar`
Used on: **Product Details**, **Cart**.
- **Container:** `Row(Modifier.fillMaxWidth().background(AppColors.WHITE).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically)`
- **Left Column:**
  - `"Total price"` (`AppTypo().titleLarge`, `AppColors.DESCRIPTION`)
  - `"EGP 3,500"` (`AppTypo().titleLarge`, `AppColors.TEXT`)
- **Right CTA (`Modifier.weight(1f).height(48.dp)`):**
  - `Button` with `containerColor = AppColors.MAIN`, `shape = RoundedCornerShape(24.dp)`.
  - **Product Details variant:** Leading add-to-cart icon + `"Add to cart"` (`AppColors.WHITE`).
  - **Cart variant:** `"Check Out"` + trailing right arrow icon (`→`, `AppColors.WHITE`).

---

## 4. Category & Product Detail Controls

### 4.1 `CategoryRailItem`
Used on: **Categories** left pane (`~137.dp` width, `AppColors.SURFACE_CONTAINER` background, `1.dp` `AppColors.STROK` border, `RoundedCornerShape(topStart = 12.dp)`).
- Height `~72.dp`–`80.dp`, vertical center alignment.
- **Selected:** `AppColors.WHITE` background + left vertical pill bar (`width = 7.dp`, `height = 60.dp`, `AppColors.MAIN`, `RoundedCornerShape(20.dp)`).
- **Unselected:** Transparent (inherits `SURFACE_CONTAINER`).
- **Text:** `AppTypo().titleSmall`, `AppColors.TEXT`, max 2 lines.

### 4.2 `CategoryPromoBanner`
Used on: **Categories** right pane top.
- Rounded `12.dp` card (`height = 94.dp`–`110.dp`), full-width photo background with subtle dark/teal gradient scrim on left for legibility.
- Left overlay: Category title (`AppTypo().titleMedium`, `AppColors.TEXT`, 2 lines) + compact `"Shop Now"` button (`AppColors.MAIN`, `RoundedCornerShape(10.dp)`, `AppColors.WHITE` text).

### 4.3 `SubcategoryGridTile`
Used on: **Categories** right pane 3-column grid.
- `Column(horizontalAlignment = Alignment.CenterHorizontally)`:
  - `70.dp × 70.dp` rounded image (`AppTheme.shapes.small` / `8.dp`, `1.dp` subtle border, `ContentScale.Crop`).
  - `6.VerticalSpacing()`
  - Centered label (`AppTypo().bodySmall`, `AppColors.TEXT`, `maxLines = 1`, ellipsis).

### 4.4 `SizeSelectorRow` & `ColorSwatchRow`
Used on: **Product Details**.
- **SizeSelectorRow:** Horizontal `Row` of `35.dp` `CircleShape` clickable boxes (`38`, `39`, `40`, `41`, `42`).
  - Selected: `AppColors.MAIN` fill, `AppColors.WHITE` text.
  - Unselected: Transparent fill, `AppColors.TEXT` text.
- **ColorSwatchRow:** Horizontal `Row` (`10.dp` spacing) of `35.dp` `CircleShape` swatches.
  - Selected: Centered white `Icons.Default.Check` (`18.dp`).

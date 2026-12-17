---
name: design-system
description: >-
  Route E-Commerce (EcommerceC20) UI design system, design tokens, reusable
  Jetpack Compose components, and screen blueprints. Use whenever building,
  styling, updating, or reviewing any screen, composable, theme token, color,
  typography, shape, or layout in EcommerceC20.
---

# Route E-Commerce Design System (`EcommerceC20`)

Authoritative visual design language for the **Route E-Commerce** Android app (Jetpack Compose + Material 3). All UI implementations must adhere to the tokens in `com.route.ecommercec20.core.theme` and match the screen blueprints below.

---

## Quick-Reference Design Tokens

### Core Colors (`AppColors.kt`)

| Role | Token | Hex | Primary Usage |
| :--- | :--- | :--- | :--- |
| Brand Primary | `AppColors.MAIN` | `#FF004182` | Auth/Splash backgrounds, Bottom Nav bar, CTA buttons, Quantity Stepper, icons, active borders |
| Primary Ink | `AppColors.TEXT` | `#FF06004F` | Titles, product names, prices, headings, category labels |
| Muted Ink | `AppColors.DESCRIPTION` | `#6606004F` | Descriptions, placeholders, `"Total price"`, variant metadata |
| Card Stroke | `AppColors.STROK` | `#4D004182` | Card borders, image frames, sold badge border, category rail border |
| Surface / Canvas | `AppColors.WHITE` | `#FFFFFFFF` | Commerce screen backgrounds, Auth inputs/CTAs, active bottom nav badge |
| Category Rail | `AppColors.SURFACE_CONTAINER` | `#FFEDF1F5` | Categories left sidebar background |
| Rating Star | `AppColors.STAR` | `#FFFDD835` | Review stars |
| Error | `AppColors.ERROR` | `#FFBA1A1A` | Validation errors & error borders |

### Typography (`AppTypo.kt` — `Roboto`)

- **Auth Greeting:** `headlineLarge` (24.sp Black) + `bodyLarge` (16.sp Normal)
- **Top Bar / Auth CTA:** `headlineSmall` (20.sp SemiBold)
- **Product Title / Price / Section Headings / Sticky CTA:** `titleLarge` (18.sp SemiBold)
- **Category Header / Auth Labels / Links:** `titleMedium` (16.sp Medium)
- **Grid Card Title & Price / Rail Items / Compact CTA:** `titleSmall` (14.sp Medium)
- **Description / Search Hint / Metadata:** `bodyMedium` (14.sp Normal)
- **Subcategory Labels / Grid Ratings / Field Errors:** `bodySmall` (12.sp Normal)
- **Strikethrough Old Prices:** `labelMedium` (12.sp Medium)

### Shapes (`AppTheme.shapes`) & Spacing (`Spacing.kt`)

- **Radii:** `extraSmall = 4.dp`, `small = 8.dp` (subcategory tiles), `medium = 12.dp` (banners/rail), `large = 16.dp` (cards, inputs, auth buttons, bottom nav top corners), `extraLarge = 24.dp` (search bar, quantity stepper, sold pill, sticky checkout CTAs), `CircleShape` (favorite badge, `+` button, size/color selectors, active nav indicator).
- **Spacing Helpers:** Use `Int.VerticalSpacing()` and `Int.HorizontalSpacing()` from `com.route.ecommercec20.core.composobles`. Standard screen horizontal margin is `16.dp`.

> For the complete token tables (all tonal surfaces, semantic tokens, product color swatches, border widths, elevations, and icon sizes), read [references/design-tokens.md](./references/design-tokens.md).

---

## Screen Catalog & Blueprints

Visual mockups are bundled in [`resources/screens/`](./resources/screens/) and specified in detail in [references/screens.md](./references/screens.md):

| # | Screen | Chrome | Background | Mockup |
| :--- | :--- | :--- | :--- | :--- |
| 1 | **Splash** | Full-screen (no bars) | `#004182` + top/bottom glow | [`01_splash.png`](./resources/screens/01_splash.png) |
| 2 | **Login** | Full-screen | Solid `AppColors.MAIN` | [`02_login.png`](./resources/screens/02_login.png) |
| 3 | **Sign Up / Register** | Full-screen | Solid `AppColors.MAIN` | [`03_register.png`](./resources/screens/03_register.png) |
| 4 | **Categories** | `RouteBrandHeader` + `RouteBottomNavBar` | `AppColors.WHITE` | [`04_categories.png`](./resources/screens/04_categories.png) |
| 5 | **Products Listing** | `RouteBrandHeader` + `RouteBottomNavBar` | `AppColors.WHITE` | [`05_product_list.png`](./resources/screens/05_product_list.png) |
| 6 | **Product Details** | `RouteTopAppBar` + `StickyPriceCheckoutBar` | `AppColors.WHITE` | [`06_product_details.png`](./resources/screens/06_product_details.png) |
| 7 | **Wishlist / Favorites** | `RouteBrandHeader` + `RouteBottomNavBar` | `AppColors.WHITE` | [`07_wishlist.png`](./resources/screens/07_wishlist.png) |
| 8 | **Cart** | `RouteTopAppBar` + `StickyPriceCheckoutBar` | `AppColors.WHITE` | [`08_cart.png`](./resources/screens/08_cart.png) |

---

## Workflow: Implementing or Reviewing UI

1. **Inspect the screen blueprint & visual mockup:** Open the matching section in [references/screens.md](./references/screens.md) and (when pixel-level fidelity matters) read the mockup PNG in `resources/screens/`.
2. **Reuse shared components:** Check [references/components.md](./references/components.md) before creating new composables (`RouteBrandHeader`, `RouteTopAppBar`, `RouteBottomNavBar`, `AuthTextField`, `ProductGridCard`, `WishlistItemCard`, `CartItemCard`, `QuantityStepperPill`, `FavoriteCircleButton`, `StickyPriceCheckoutBar`).
3. **Bind strictly to theme tokens:** Use `AppColors.*`, `AppTypo().*`, `AppTheme.shapes.*`, and `Int.VerticalSpacing()` / `Int.HorizontalSpacing()`. Never hardcode raw hex values or custom `RoundedCornerShape` when a token matches.
4. **Verify Compose UI:**
   - Ensure edge-to-edge insets (`Scaffold` `paddingValues` / `navigationBarsPadding()`).
   - Provide `@Preview` composables wrapped in `MaterialTheme(colorScheme = AppTheme.ColorScheme, typography = AppTypo(), shapes = AppTheme.shapes)`.
   - Confirm all interactive controls meet `48.dp` touch target minimums and include meaningful `contentDescription` strings.

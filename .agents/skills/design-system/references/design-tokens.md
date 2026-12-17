# Route E-Commerce Design Tokens

All UI code in `EcommerceC20` **must** reference tokens from `com.route.ecommercec20.core.theme` (`AppColors`, `AppTheme`, `AppTypo`) and `com.route.ecommercec20.core.composobles` (`Spacing.kt`). Never hardcode raw hex colors, arbitrary corner radii, or inline `FontFamily` instances when a token exists.

---

## 1. Color Tokens (`AppColors.kt` & `AppTheme.ColorScheme`)

### 1.1 Core Brand & Text Palette

| Token (`AppColors`) | Hex | Material 3 Role (`AppTheme.ColorScheme`) | Visual Usage |
| :--- | :--- | :--- | :--- |
| `AppColors.MAIN` | `#FF004182` | `primary`, `surfaceTint`, `onPrimaryContainer` | Brand primary blue: Splash/Auth backgrounds, Bottom Nav bar, primary pill buttons, Quantity Stepper, active category indicator, icons, Route logo (on light). |
| `AppColors.TEXT` | `#FF06004F` | `secondary`, `onBackground`, `onSurface`, `onSecondaryContainer`, `inverseSurface` | Deep navy ink for headings, product titles, prices, section titles, category labels, top bar titles. |
| `AppColors.DESCRIPTION` | `#6606004F` | `onSurfaceVariant` | Muted navy (40% alpha) for descriptions, placeholders, `"Total price"` label, item metadata (`Orange \| Size: 40`). |
| `AppColors.STROK` | `#4D004182` | `outline` | Soft blue border (30% alpha) for product cards, cart/wishlist cards, image frames, sold badge pill, category rail border. |
| `AppColors.WHITE` | `#FFFFFFFF` | `background`, `surface`, `onPrimary`, `onSecondary`, `onError`, `surfaceBright`, `surfaceContainerLowest` | Screen backgrounds (commerce), Auth CTA buttons, Auth text fields, active bottom nav badge, text/icons on `MAIN`. |
| `AppColors.BLACK` | `#FF000000` | `scrim` | Modal scrim / backdrop overlays. |

### 1.2 Surface & Tonal Container Hierarchy

| Token (`AppColors`) | Hex | Material 3 Role | Visual Usage |
| :--- | :--- | :--- | :--- |
| `AppColors.PRIMARY_CONTAINER` | `#FFD6E3FF` | `primaryContainer` | Soft blue highlight / tonal chips. |
| `AppColors.INVERSE_PRIMARY` | `#FFA9C7FF` | `inversePrimary` | Links or highlights on dark/inverse surfaces. |
| `AppColors.SECONDARY_CONTAINER` | `#FFE1E0FF` | `secondaryContainer` | Secondary tonal containers. |
| `AppColors.SURFACE_CONTAINER_LOW` | `#FFF4F7FA` | `surfaceContainerLow` | Subtle elevated card/image placeholder fill. |
| `AppColors.SURFACE_CONTAINER` | `#FFEDF1F5` | `surfaceContainer`, `surfaceVariant` | Categories left sidebar rail background. |
| `AppColors.SURFACE_CONTAINER_HIGH` | `#FFE4EAF1` | `surfaceContainerHigh` | Pressed/selected subtle containers. |
| `AppColors.SURFACE_CONTAINER_HIGHEST` | `#FFDCE3EC` | `surfaceContainerHighest` | Highest tonal container. |
| `AppColors.SURFACE_DIM` | `#FFD9DEE4` | `surfaceDim` | Dimmed surface / skeleton shimmer base. |
| *(derived)* | `AppColors.MAIN.copy(alpha = 0.15f)` | `outlineVariant` | Subtle hairlines & dividers. |

### 1.3 Semantic & Status Colors

| Token (`AppColors`) | Hex | Material 3 Role | Visual Usage |
| :--- | :--- | :--- | :--- |
| `AppColors.STAR` | `#FFFDD835` | `tertiary` | Product rating star icon (`Review (4.6) ★`, `★ 4.8 (7,500)`). |
| `AppColors.STAR_CONTAINER` | `#FFFFF8D6` | `tertiaryContainer` | Optional rating highlight pill background. |
| `AppColors.ERROR` | `#FFBA1A1A` | `error` | Validation error text, error border, destructive alerts. |
| `AppColors.ERROR_CONTAINER` | `#FFFFDAD6` | `errorContainer` | Error banner / snackbar container. |
| `AppColors.ON_ERROR_CONTAINER` | `#FF410002` | `onErrorContainer` | Text/icons inside error containers. |

### 1.4 Special Visual Accent Colors (From Mockups)

| Usage | Hex / Expression | Notes |
| :--- | :--- | :--- |
| Strikethrough Old Price (Grid) | `AppColors.MAIN.copy(alpha = 0.6f)` (`#99004182`) | Used in Product List 2-column cards (`2000 EGP`). |
| Strikethrough Old Price (Wishlist) | `AppColors.TEXT.copy(alpha = 0.6f)` (`#9906004F`) | Used in Wishlist horizontal cards (`EGP 1,500`). |
| Splash Luminous Glow | `#FF4A7CB0` → `#FF004182` → `#FF4A7CB0` | Soft radial/vertical glow at top and bottom of Splash screen. |
| Product Swatch — Charcoal Black | `#FF2F2929` | Product Details & Wishlist color dot. |
| Product Swatch — Burnt Orange/Red | `#FFBC3018` | Product Details & Cart color dot. |
| Product Swatch — Royal Blue | `#FF0973DD` | Product Details color dot. |
| Product Swatch — Emerald Green | `#FF02B935` | Product Details color dot. |
| Product Swatch — Coral Pink | `#FFFF645A` | Product Details color dot. |
| Product Swatch — Orange | `#FFF28C00` | Wishlist color dot (`Orange color`). |
| Product Swatch — Champagne Gold | `#FFFCE2C4` | Wishlist color dot (`Gold Watch`). |

---

## 2. Typography Tokens (`AppTypo.kt`)

Font family: **`Roboto`** (`R.font.roboto` in `app/src/main/res/font/roboto.ttf`).

| Style (`AppTypo()`) | Weight | Size | Line Height | Letter Spacing | Screen Usage |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `displayLarge` | Bold (700) | 36.sp | 44.sp | -0.25.sp | Hero promotional displays |
| `displayMedium` | Bold (700) | 32.sp | 40.sp | 0.sp | Large display headers |
| `displaySmall` | SemiBold (600) | 28.sp | 36.sp | 0.sp | Splash / empty-state hero |
| `headlineLarge` | Black (W900) | 24.sp | 32.sp | 0.sp | Auth greeting (`"Welcome Back To Route"`) |
| `headlineMedium` | Bold (700) | 22.sp | 28.sp | 0.sp | Promo banner titles (`"Women's Fashion"`) |
| `headlineSmall` | SemiBold (600) | 20.sp | 26.sp | 0.sp | Top App Bar titles (`Cart`, `Product Details`), Auth CTA button labels (`Login`, `Sign up`) |
| `titleLarge` | SemiBold (600) | 18.sp | 24.sp | 0.sp | Product title, price (`EGP 3,500`), section headings (`Description`, `Size`, `Color`), `"Total price"`, primary bottom CTA (`Add to cart`, `Check Out`) |
| `titleMedium` | Medium (500) | 16.sp | 24.sp | 0.15.sp | Category header, Auth field labels, `"Forgot password"`, `"Don't have an account? Create Account"` |
| `titleSmall` | Medium (500) | 14.sp | 20.sp | 0.1.sp | Product grid card title & price, category rail items, sold badge (`3,230 Sold`), `"Read More"`, `"Shop Now"`, `"Add to Cart"` compact CTA |
| `bodyLarge` | Normal (400) | 16.sp | 24.sp | 0.5.sp | Auth subtitle (`"Please sign in with your mail"`), input text |
| `bodyMedium` | Normal (400) | 14.sp | 20.sp | 0.25.sp | Product description body, search bar placeholder, cart/wishlist variant metadata (`Orange \| Size: 40`), rating (`4.8 (7,500)`) |
| `bodySmall` | Normal (400) | 12.sp | 16.sp | 0.4.sp | Subcategory tile labels (`Dresses`, `Jeans`), grid rating (`Review (4.6)`), form validation errors |
| `labelLarge` | Medium (500) | 14.sp | 20.sp | 0.1.sp | Button labels, chips, size selector numbers (`38`–`42`) |
| `labelMedium` | Medium (500) | 12.sp | 16.sp | 0.5.sp | Strikethrough original prices (`2000 EGP`, `EGP 1,500`) |
| `labelSmall` | Medium (500) | 11.sp | 16.sp | 0.5.sp | Badges, micro-captions |

---

## 3. Shape & Corner Radius Tokens (`AppTheme.shapes`)

| Token | Value | Visual Usage |
| :--- | :--- | :--- |
| `AppTheme.shapes.extraSmall` | `RoundedCornerShape(4.dp)` | Small tags, active category left pill indicator (`6.dp`–`8.dp` wide vertical pill). |
| `AppTheme.shapes.small` | `RoundedCornerShape(8.dp)` | Subcategory image thumbnails, compact `"Shop Now"` button (`10.dp`). |
| `AppTheme.shapes.medium` | `RoundedCornerShape(12.dp)` | Category promotional banner, category left rail top corner (`RoundedCornerShape(topStart = 12.dp)`). |
| `AppTheme.shapes.large` | `RoundedCornerShape(16.dp)` | **Primary card & input radius**: Auth text fields, Auth CTA buttons, Product grid cards, Cart/Wishlist item cards, Product Details hero carousel, Bottom Navigation Bar top corners (`RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)`), compact `"Add to Cart"` pill. |
| `AppTheme.shapes.extraLarge` | `RoundedCornerShape(24.dp)` | Search bar pill, Quantity Stepper pill, Sold badge pill, sticky bottom CTA buttons (`Add to cart`, `Check Out`). |
| `CircleShape` | `50%` | Bottom nav active indicator (`40.dp`), Favorite heart button (`32.dp`), Grid `+` button (`30.dp`), Size selector circles (`35.dp`), Color swatch dots (`15.dp` in cards, `35.dp` in selector). |

---

## 4. Spacing, Borders & Elevation Tokens

### 4.1 Spacing Scale (`Spacing.kt`)

Use `Int.VerticalSpacing()` and `Int.HorizontalSpacing()` from `com.route.ecommercec20.core.composobles`:

| Token | Value | Usage |
| :--- | :--- | :--- |
| `xs` | `4.dp` | Tight inline gaps (rating text ↔ star, price ↔ strikethrough price). |
| `sm` | `8.dp` | Label ↔ TextField (`8.VerticalSpacing()`), inner card padding, grid tile label gap. |
| `md` | `12.dp` | Spacing between horizontal list cards (Cart, Wishlist), subcategory grid spacing. |
| `lg` | `16.dp` | Standard screen horizontal padding (`16.dp`), 2-column product grid spacing, section gaps. |
| `xl` | `24.dp` | Major vertical section separation (e.g., Auth greeting ↔ form fields `24.VerticalSpacing()`). |
| `2xl` | `32.dp` | Form ↔ primary CTA button (`30.VerticalSpacing()`–`32.VerticalSpacing()`). |
| `3xl` | `48.dp` | Auth logo ↔ greeting block (`48.VerticalSpacing()`). |

### 4.2 Borders & Strokes

| Usage | Width | Color |
| :--- | :--- | :--- |
| Search Bar outline | `1.dp` | `AppColors.MAIN` |
| Product Grid Card border | `1.5.dp`–`2.dp` | `AppColors.STROK` |
| Cart / Wishlist Card & Image Frame border | `1.dp` | `AppColors.STROK` |
| Product Details Hero Carousel border | `1.dp` | `AppColors.STROK` |
| Sold Badge Pill border | `1.dp` | `AppColors.STROK` |
| Category Left Rail border | `1.dp` | `AppColors.STROK` |

### 4.3 Elevation & Shadows

| Component | Elevation | Notes |
| :--- | :--- | :--- |
| Standard cards (Product, Cart, Wishlist) | `0.dp` | Flat white surface with `STROK` border (Material 3 outlined style). |
| Floating Favorite Heart Button | `4.dp` (`shadowElevation`) | Soft circular drop shadow over product imagery. |
| Sticky Bottom Checkout / Add-to-Cart Bar | `0.dp`–`4.dp` | Clean white bar anchored at bottom of `Scaffold.bottomBar`. |
| Bottom Navigation Bar | `0.dp` | Solid `AppColors.MAIN` bar with `16.dp` top corners. |

### 4.4 Icon & Asset Sizes

| Element | Size | Color |
| :--- | :--- | :--- |
| Top Header Route Logo | `66.dp × 22.dp` (approx.) | `AppColors.MAIN` (on light) |
| Auth / Splash Route Logo | `~237.dp × 71.dp` | `AppColors.WHITE` (on `MAIN`) |
| Top Bar Action Icons (Back, Search, Cart) | `24.dp` (in `48.dp` touch target) | `AppColors.MAIN` |
| Bottom Nav Icons | `24.dp` (active badge `40.dp` circle) | `AppColors.WHITE` (inactive) / `AppColors.MAIN` (active) |
| Rating Star Icon | `16.dp` | `AppColors.STAR` |
| Quantity Stepper `-` / `+` Icons | `20.dp` | `AppColors.WHITE` |

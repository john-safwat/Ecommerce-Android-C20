# Route E-Commerce Screen Blueprints

Screen-by-screen UI specifications derived from the official Route E-Commerce visual mockups stored in [`../resources/screens/`](../resources/screens/).

---

## 1. Splash Screen (`01_splash.png`)

- **Mockup:** [`01_splash.png`](../resources/screens/01_splash.png)
- **Route / Status:** App entry point (routes to `HomeRoute` if valid token in DataStore, else `LoginRoute`).
- **Surface & Background:** Full-screen edge-to-edge `AppColors.MAIN` (`#004182`) with soft lighter-blue luminous glow gradients (`#4A7CB0`) at the top and bottom edges fading smoothly into deep `#004182` at the center.
- **Layout Hierarchy:**
  - `Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center)`
    - Centered white `Route` vector logo (`R.drawable.img_route_logo`, width ~`237.dp`).
- **Behavior:** No interactive controls; transitions automatically once session verification completes.

---

## 2. Login Screen (`02_login.png`)

- **Mockup:** [`02_login.png`](../resources/screens/02_login.png)
- **Route / Implementation:** `LoginRoute` → `features/auth/presentation/login/LoginView.kt`
- **Surface & Background:** Solid `AppColors.MAIN` (`#004182`) `Scaffold(containerColor = AppColors.MAIN)`.
- **Layout Hierarchy:** `Column(Modifier.padding(16.dp).fillMaxSize())` (scrollable on small screens):
  1. Centered white `Route` logo (`R.drawable.img_route_logo`).
  2. `48.VerticalSpacing()`
  3. Greeting block (left-aligned, `AppColors.WHITE`):
     - `"Welcome Back To Route"` (`AppTypo().headlineLarge`)
     - `"Please sign in with your mail"` (`AppTypo().bodyLarge`)
  4. `24.VerticalSpacing()`
  5. `AuthTextField` — Label: `"User Name"` / `"Email"`, Hint: `"enter your name"`.
  6. `16.VerticalSpacing()`
  7. `AuthTextField` — Label: `"Password"`, Hint: `"enter your password"`, `password = true` (trailing eye visibility toggle).
  8. Right-aligned `"Forgot password"` text button (`AppTypo().titleMedium`, `AppColors.WHITE`).
  9. `30.VerticalSpacing()`
  10. `AuthPrimaryButton` — Full-width white button (`64.dp`, `AppTheme.shapes.large`, `"Login"` in `AppColors.MAIN`, inline `CircularProgressIndicator` during loading).
  11. `24.VerticalSpacing()`
  12. Centered footer text `"Don’t have an account? Create Account"` (`AppTypo().titleMedium`, `AppColors.WHITE`, navigates to `RegisterRoute`).

---

## 3. Sign Up / Register Screen (`03_register.png`)

- **Mockup:** [`03_register.png`](../resources/screens/03_register.png)
- **Route / Implementation:** `RegisterRoute` → `features/auth/presentation/register/RegisterView.kt`
- **Surface & Background:** Solid `AppColors.MAIN` (`#004182`).
- **Layout Hierarchy:** `Column(Modifier.padding(16.dp).verticalScroll(...))`:
  1. Centered white `Route` logo (`R.drawable.img_route_logo`).
  2. `32.VerticalSpacing()`
  3. `AuthTextField` — `"Full Name"` (`"enter your full name"`).
  4. `16.VerticalSpacing()`
  5. `AuthTextField` — `"Mobile Number"` (`"enter your mobile no."`, `KeyboardType.Phone`).
  6. `16.VerticalSpacing()`
  7. `AuthTextField` — `"E-mail address"` (`"enter your email address"`, `KeyboardType.Email`).
  8. `16.VerticalSpacing()`
  9. `AuthTextField` — `"Password"` (`"enter your password"`, `password = true` with visibility toggle).
  10. `32.VerticalSpacing()`
  11. `AuthPrimaryButton` — Full-width white button (`64.dp`, `"Sign up"` in `AppColors.MAIN`).

---

## 4. Categories Screen (`04_categories.png`)

- **Mockup:** [`04_categories.png`](../resources/screens/04_categories.png)
- **Tab:** Main Shell Tab 2 (Categories — 4-square grid icon active in `RouteBottomNavBar`).
- **Surface & Background:** `AppColors.WHITE`.
- **Layout Hierarchy:**
  - `Scaffold(topBar = { RouteBrandHeader(...) }, bottomBar = { RouteBottomNavBar(selectedTab = 1) })`
  - **Body:** Split 2-pane `Row(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, top = 8.dp))`:
    1. **Left Rail (`width = 137.dp`, `LazyColumn`):**
       - Container: `AppColors.SURFACE_CONTAINER` (`#EDF1F5`), `1.dp` `AppColors.STROK` border, `RoundedCornerShape(topStart = 12.dp)`.
       - Vertical list of `CategoryRailItem`s (`Men's Fashion`, `Women's Fashion`, `Skincare`, `Beauty`, `Headphones`, `Cameras`, `Laptops & Electronics`, `Baby & Toys`).
       - Active item switches to `AppColors.WHITE` background + left `AppColors.MAIN` vertical indicator pill.
    2. `16.HorizontalSpacing()`
    3. **Right Pane (`Modifier.weight(1f)`):**
       - Selected category title (`"Women's Fashion"`, `AppTypo().titleMedium`, `AppColors.TEXT`).
       - `12.VerticalSpacing()`
       - `CategoryPromoBanner` (rounded `12.dp` photo card with category title + `"Shop Now"` `#004182` button).
       - `16.VerticalSpacing()`
       - 3-column `LazyVerticalGrid(GridCells.Fixed(3))` of `SubcategoryGridTile`s (`Dresses`, `Jeans`, `skirts`, `pijamas`, `Bags`, `T-shirts`, `Footwear`, `Eyewear`, `Watches`) with `12.dp` spacing.

---

## 5. Products Listing Screen (`05_product_list.png`)

- **Mockup:** [`05_product_list.png`](../resources/screens/05_product_list.png)
- **Entry:** Tapping a subcategory tile, `"Shop Now"`, or `"View All"` from Home/Categories.
- **Surface & Background:** `AppColors.WHITE`.
- **Layout Hierarchy:**
  - `Scaffold(topBar = { RouteBrandHeader(...) }, bottomBar = { RouteBottomNavBar(selectedTab = 1) })`
  - **Body:** 2-column `LazyVerticalGrid`:
    - `columns = GridCells.Fixed(2)`
    - `contentPadding = PaddingValues(16.dp)`
    - `horizontalArrangement = Arrangement.spacedBy(16.dp)`
    - `verticalArrangement = Arrangement.spacedBy(16.dp)`
    - Items: `ProductGridCard` (image + top-right `FavoriteCircleButton`, 2-line title, current price + strikethrough old price, `Review (4.6) ★`, bottom-right circular `+` add-to-cart button).

---

## 6. Product Details Screen (`06_product_details.png`)

- **Mockup:** [`06_product_details.png`](../resources/screens/06_product_details.png)
- **Entry:** Tapping any product card from Home, Product List, or Wishlist.
- **Surface & Background:** `AppColors.WHITE`.
- **Layout Hierarchy:**
  - `Scaffold(topBar = { RouteTopAppBar(title = "Product Details", ...) }, bottomBar = { StickyPriceCheckoutBar(ctaLabel = "Add to cart", ...) })`
  - **Body:** Scrollable `Column(Modifier.padding(horizontal = 16.dp).verticalScroll(...))`:
    1. **Hero Image Carousel (`HorizontalPager`, `height = 300.dp`):**
       - Rounded `AppTheme.shapes.large` (`16.dp`), `1.dp` `AppColors.STROK` border.
       - Top-right `FavoriteCircleButton` (`padding = 12.dp`).
       - Bottom-center pager dots: active elongated pill (`28.dp × 7.dp`, `AppColors.MAIN`), inactive outlined circles (`7.dp`, `AppColors.MAIN`).
    2. `16.VerticalSpacing()`
    3. **Title & Price Row (`Arrangement.SpaceBetween`):**
       - Left: Product name (`"Nike Air Jordon"`, `AppTypo().titleLarge`, `AppColors.TEXT`).
       - Right: Price (`"EGP 3,500"`, `AppTypo().titleLarge`, `AppColors.TEXT`).
    4. `12.VerticalSpacing()`
    5. **Metrics & Quantity Row (`Alignment.CenterVertically`):**
       - Outlined pill badge (`RoundedCornerShape(24.dp)`, `1.dp` `AppColors.STROK` border, `"3,230 Sold"`, `AppTypo().titleSmall`, `AppColors.TEXT`).
       - `12.HorizontalSpacing()`
       - Yellow star (`AppColors.STAR`) + `"4.8 (7,500)"` (`AppTypo().bodyMedium`, `AppColors.TEXT`).
       - `Spacer(Modifier.weight(1f))`
       - `QuantityStepperPill` (`- 1 +`).
    6. `16.VerticalSpacing()`
    7. **Description Section:**
       - Heading `"Description"` (`AppTypo().titleLarge`, `AppColors.TEXT`).
       - Expandable body (`AppTypo().bodyMedium`, `AppColors.DESCRIPTION`) with inline clickable `"Read More"` / `"Read Less"` in `AppColors.TEXT` (Medium).
    8. `16.VerticalSpacing()`
    9. **Size Section:** Heading `"Size"` (`AppTypo().titleLarge`, `AppColors.TEXT`) + `SizeSelectorRow` (`38`, `39`, `40`, `41`, `42`).
    10. `16.VerticalSpacing()`
    11. **Color Section:** Heading `"Color"` (`AppTypo().titleLarge`, `AppColors.TEXT`) + `ColorSwatchRow` (5 circular swatches with white check on selected).

---

## 7. Wishlist / Favorites Screen (`07_wishlist.png`)

- **Mockup:** [`07_wishlist.png`](../resources/screens/07_wishlist.png)
- **Tab:** Main Shell Tab 3 (Wishlist — Heart icon active in `RouteBottomNavBar`).
- **Surface & Background:** `AppColors.WHITE`.
- **Layout Hierarchy:**
  - `Scaffold(topBar = { RouteBrandHeader(...) }, bottomBar = { RouteBottomNavBar(selectedTab = 2) })`
  - **Body:** `LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp))`
    - Items: `WishlistItemCard` (left `120.dp` rounded image, title + filled heart button, color dot + color name, price + strikethrough old price, compact `"Add to Cart"` `#004182` pill button).

---

## 8. Cart Screen (`08_cart.png`)

- **Mockup:** [`08_cart.png`](../resources/screens/08_cart.png)
- **Entry:** Tapping the shopping cart icon in `RouteBrandHeader` or `RouteTopAppBar`.
- **Surface & Background:** `AppColors.WHITE`.
- **Layout Hierarchy:**
  - `Scaffold(topBar = { RouteTopAppBar(title = "Cart", ...) }, bottomBar = { StickyPriceCheckoutBar(ctaLabel = "Check Out", showTrailingArrow = true, ...) })`
  - **Body:** `LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp))`
    - Items: `CartItemCard` (left `120.dp` rounded image, title + delete trash icon, color dot + `"Orange | Size: 40"`, item price, `QuantityStepperPill`).
- **Sticky Bottom Bar:** Left `"Total price"` + `"EGP 3,500"`; right full-width pill CTA `"Check Out →"` (`AppColors.MAIN`, `AppColors.WHITE`).

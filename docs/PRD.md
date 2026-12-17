# Product Requirements Document (PRD)
## Route E-Commerce Mobile Application (`EcommerceC20`)

| Document Metadata | Details |
| :--- | :--- |
| **Product Name** | Route E-Commerce Android App |
| **Package ID** | `com.route.ecommercec20` |
| **Document Version** | 1.0 |
| **Date** | December 17, 2026 |
| **Related Docs** | [BRD.md](./BRD.md), [LLD.md](./LLD.md), [API_REFERENCE.md](./API_REFERENCE.md), [Postman Collection](./api/Route_Ecommerce_App.postman_collection.json) |

---

## 1. Product Overview

The **Route E-Commerce Android App** delivers a complete mobile shopping journey—from onboarding and category discovery to product evaluation, wishlist curation, and cart checkout. Every screen is built with **Jetpack Compose + Material 3**, following the Route visual identity and backed by the `ecommerce.routemisr.com` REST API.

---

## 2. User Journeys & Navigation Map

```mermaid
flowchart TD
    Splash["Splash Screen"] -->|Token Valid| MainShell["Main Shell (Bottom Nav)"]
    Splash -->|No Token / Invalid| Login["Login Screen"]
    Login -->|"Create Account"| Register["Sign Up Screen"]
    Login -->|"Forgot password"| ForgotPwd["Forgot Password Flow"]
    Register -->|Success| Login
    Login -->|Success| MainShell

    subgraph MainShell["Main Navigation Shell (4 Tabs)"]
        Home["Tab 1: Home"]
        Categories["Tab 2: Categories"]
        Wishlist["Tab 3: Wishlist"]
        Profile["Tab 4: Profile"]
    end

    Categories -->|"Tap Subcategory / Shop Now"| ProductList["Product List Screen"]
    Home -->|"Tap Category / See All"| ProductList
    Home -->|"Tap Product Card"| ProductDetails["Product Details Screen"]
    ProductList -->|"Tap Product Card"| ProductDetails
    Wishlist -->|"Tap Item"| ProductDetails
    ProductList -->|"Tap Cart Icon"| Cart["Cart Screen"]
    ProductDetails -->|"Tap Cart Icon"| Cart
    Categories -->|"Tap Cart Icon"| Cart
    Wishlist -->|"Tap Cart Icon"| Cart
    Cart -->|"Check Out ->"| Checkout["Checkout & Order Confirmation"]
    Profile -->|"Logout"| Login
```

---

## 3. Detailed Functional Specifications (Screen-by-Screen)

### 3.1 Splash Screen (`FR-01`)
- **Visual Design:** Full-screen vertical/radial blue gradient (`#004182` core with lighter blue glow at top and bottom edges) with centered white `Route` vector logo.
- **Behavior:**
  - Displays on cold start while checking persisted JWT token in DataStore (`LocalKey.TOKEN`) and verifying session validity via `GET /api/v1/auth/verifyToken` (falling back gracefully on offline state).
  - Minimum display duration ~1.0–1.5s (or instant via Android 12+ SplashScreen API transition) to prevent jarring flicker.
  - **Authenticated (Valid Token):** Navigates to `HomeRoute` clearing Splash from back stack.
  - **Unauthenticated / Expired Token:** Clears stale token and navigates to `LoginRoute` clearing Splash from back stack.
- **Acceptance Criteria:**
  - [ ] App routes to `HomeRoute` automatically if a non-empty auth token exists in DataStore.
  - [ ] App routes to `LoginRoute` if no token is stored.
  - [ ] Pressing Back from the destination exits the app rather than returning to Splash.

---

### 3.2 Login Screen (`FR-02`)
- **Visual Design:** Solid Route Primary Blue (`#004182`) background, centered white `Route` logo, bold white heading `"Welcome Back To Route"`, subtitle `"Please sign in with your mail"`.
- **Form Fields & Controls:**
  1. **User Name / Email Input:** White rounded text field (`enter your name` / email address), single-line, keyboard `Email`.
  2. **Password Input:** White rounded text field (`enter your password`), masked by default with trailing eye/eye-off visibility toggle icon.
  3. **Forgot Password Link:** Right-aligned white text `"Forgot password"` below Password field.
  4. **Primary CTA:** Full-width white rounded button `"Login"` with bold `#004182` text (shows inline loading indicator while request is in flight).
  5. **Sign Up Link:** Centered white text `"Don’t have an account? Create Account"`.
- **Validation & Behavior:**
  - Client-side validation runs before API call (`isValidEmail()`, `isValidPassword()`). Inline field error messages appear under invalid fields.
  - Calls `POST /api/v1/auth/signin`.
  - On success: saves `token` and serialized `User` to DataStore, navigates to `HomeRoute` (`popUpTo<LoginRoute>(inclusive = true)`).
  - On failure: displays API error message (e.g., `"Incorrect email or password"`) or network error via Snackbar/inline banner.
- **Acceptance Criteria:**
  - [ ] Invalid email or weak/empty password blocks submission and highlights the field.
  - [ ] Password visibility toggle switches between masked dots and plain text.
  - [ ] Successful login persists session and navigates to Main Shell.
  - [ ] Tapping `"Create Account"` navigates to Sign Up screen.

---

### 3.3 Sign Up Screen (`FR-03`)
- **Visual Design:** Solid Route Primary Blue (`#004182`) background, centered white `Route` logo.
- **Form Fields & Controls:**
  1. **Full Name:** White rounded field (`enter your full name`) — min 3 trimmed characters.
  2. **Mobile Number:** White rounded field (`enter your mobile no.`), numeric/phone keyboard — Egyptian mobile format `^01[0125][0-9]{8}$`.
  3. **E-mail address:** White rounded field (`enter your email address`), email keyboard — valid email format.
  4. **Password:** White rounded field (`enter your password`), masked with eye visibility toggle — ≥ 8 chars, 1 upper, 1 lower, 1 digit, 1 special char (`@#$%^&+=!`).
  5. **Primary CTA:** Full-width white rounded button `"Sign up"` with bold `#004182` text.
- **Behavior:**
  - Validates all 4 fields locally; sends `POST /api/v1/auth/signup` (mapping `rePassword = password` to satisfy backend contract).
  - On success: shows confirmation / navigates to Login (or auto-logs in via returned token).
  - On conflict (`409` — Account Already Exists): displays clear server error message.
- **Acceptance Criteria:**
  - [ ] Non-Egyptian phone numbers (e.g., wrong prefix or length != 11) show a clear validation error.
  - [ ] Loading state prevents duplicate submissions.
  - [ ] Successful registration completes without unhandled errors.

---

### 3.4 Shared Top Header & Persistent Bottom Navigation (`FR-04`)
- **Top Search Header (Home, Categories, Product List, Wishlist):**
  - Top-left `Route` brand logo (`#004182`).
  - Rounded pill search input (`border: #004182`, magnifying glass icon, placeholder `"what do you search for?"`).
  - Trailing Shopping Cart icon (`#004182`) with optional live item-count badge; tapping opens **Cart Screen**.
- **Bottom Navigation Bar:**
  - Rounded top corners (`#004182` background) with 4 evenly spaced tabs:
    1. **Home** (House icon)
    2. **Categories** (4-square grid icon)
    3. **Wishlist** (Heart icon)
    4. **Profile** (User silhouette icon)
  - Active tab icon is enclosed in a solid white circular highlight with `#004182` icon tint; inactive tabs display white outlined icons.

---

### 3.5 Categories Screen (`FR-05`)
- **Visual Design (Split-Pane Master-Detail Layout):**
  - **Left Vertical Category Rail (~32–35% width):** Light tonal surface (`#EDF1F5`), scrollable list of top-level categories (e.g., *Men's Fashion*, *Women's Fashion*, *Skincare*, *Beauty*, *Headphones*, *Cameras*, *Laptops & Electronics*, *Baby & Toys*).
    - Selected category has a white background, bold `#06004F` text, and a vertical `#004182` rounded accent bar on the left edge.
  - **Right Content Pane (~65–68% width):**
    - Selected category title (`#06004F`, semi-bold).
    - **Promotional Category Banner:** Rounded image card overlaying category title and a `#004182` `"Shop Now"` CTA button.
    - **Subcategories Grid:** 3-column grid of rounded square thumbnail images with centered subcategory labels underneath (e.g., *Dresses*, *Jeans*, *Skirts*, *Pijamas*, *Bags*, *T-shirts*, *Footwear*, *Eyewear*, *Watches*).
- **Interactions:**
  - Selecting a category on the left rail fetches/filters its subcategories (`GET /api/v1/categories/{id}/subcategories`).
  - Tapping `"Shop Now"` opens **Product List** filtered by the selected `categoryId`.
  - Tapping any subcategory tile opens **Product List** filtered by `subcategoryId` (or `categoryId`).
- **Acceptance Criteria:**
  - [ ] First category is selected by default once categories load.
  - [ ] Switching categories updates the header, banner, and subcategory grid with a smooth loading indicator.
  - [ ] Empty subcategory list displays a friendly empty state with a `"Shop All in <Category>"` fallback.

---

### 3.6 Product List Screen (`FR-06`)
- **Visual Design:**
  - Top `Route` header with search bar and cart icon; persistent bottom navigation bar.
  - **2-Column Product Grid (`LazyVerticalGrid`):**
    - Each card has rounded corners, thin `#4D004182` border, and white background.
    - **Top Image Area:** Product photo with a floating circular white Wishlist button (heart icon) in the top-right corner.
    - **Body:**
      - Product title (1 line, ellipsis) & short description (1 line, ellipsis) in `#06004F`.
      - Price row: Active price (`EGP 1,200`, `#06004F`) + optional strikethrough original price (`2000 EGP`, muted blue/gray) when `priceAfterDiscount` exists.
      - Footer row: Rating text `Review (4.6)` + gold star (`#FDD835`), and bottom-right circular `#004182` `+` Quick Add-to-Cart button.
- **Interactions:**
  - Tapping a card navigates to **Product Details Screen** with `productId`.
  - Tapping the heart icon toggles Wishlist status (`POST /api/v1/wishlist` / `DELETE /api/v1/wishlist/{productId}`) with optimistic UI update and rollback on API failure.
  - Tapping the `+` button adds 1 unit of the product to Cart (`POST /api/v2/cart`) and shows confirmation feedback (Toast/Snackbar + Cart badge update).
  - Supports server-side filtering, sorting, and search via `GET /api/v1/products` query params (`category[in]`, `brand`, `keyword`, `sort`, `price[gte]`, `price[lte]`, `page`, `limit`).
- **Acceptance Criteria:**
  - [ ] Grid displays 2 columns cleanly across standard phone screen widths without text clipping.
  - [ ] Discounted products show both sale price and strikethrough original price; non-discounted products show single price.
  - [ ] Heart and `+` actions work independently without triggering card navigation.

---

### 3.7 Product Details Screen (`FR-07`)
- **Visual Design:**
  - **Top App Bar:** Back arrow, centered `"Product Details"` title (`#06004F`), trailing Search icon and Cart icon.
  - **Image Carousel (`HorizontalPager`):** Rounded image container with subtle border, floating top-right Wishlist heart button, and bottom-center pill pagination indicators.
  - **Header Row:** Product title (left, bold `#06004F`) and unit price (right, `EGP 3,500`).
  - **Metrics & Quantity Row:**
    - Sold count chip (`3,230 Sold`, pill outline).
    - Rating summary (`★ 4.8 (7,500)`).
    - Pill Quantity Stepper (`#004182` pill with `-`, current count `1`, and `+` icons in white).
  - **Description Section:** `"Description"` heading + body text in muted navy (`#6606004F`) truncated to 3 lines with inline interactive `"Read More"` / `"Read Less"` toggle.
  - **Size Selector:** `"Size"` heading + horizontal row of circular size options (`38`, `39`, `40`, `41`, `42`). Selected size has `#004182` fill and white text.
  - **Color Selector:** `"Color"` heading + horizontal row of circular color swatches. Selected swatch displays a centered white checkmark.
  - **Sticky Bottom Action Bar:**
    - Left: `"Total price"` label + dynamically computed `EGP <unitPrice * quantity>`.
    - Right: Wide `#004182` pill CTA button with shopping-cart-plus icon and `"Add to cart"` text.
  - **Customer Reviews (API-Backed):** Tapping the rating summary (`★ 4.8 (7,500)`) opens/expands product reviews (`GET /api/v1/products/{productId}/reviews`) where authenticated users can post, edit, or delete their own review (`POST`/`PUT`/`DELETE` reviews endpoints).
- **Acceptance Criteria:**
  - [ ] Incrementing/decrementing quantity updates `"Total price"` immediately (`quantity >= 1`, capped by available stock if provided).
  - [ ] `"Read More"` expands the full description and toggles to `"Read Less"`.
  - [ ] Swiping the carousel updates the active indicator dot.
  - [ ] Tapping `"Add to cart"` submits the product (and selected quantity/variant) to Cart and displays confirmation.

---

### 3.8 Wishlist / Favorites Screen (`FR-08`)
- **Visual Design:**
  - Top `Route` header with search bar and cart icon; Bottom Navigation with Heart tab active.
  - **Vertical List of Saved Product Cards:**
    - Rounded card with `#4D004182` stroke.
    - Left: Rounded square product thumbnail.
    - Right:
      - Top row: Product title + top-right circular filled `#004182` heart icon (tapping removes from wishlist).
      - Middle row: Color dot + color/variant label (e.g., `Black color`, `Orange color`, `Gold Watch`).
      - Bottom row: Active price (`EGP 1,200`) + strikethrough original price (`EGP 1,500`) on left; `#004182` pill `"Add to Cart"` button on right.
- **Interactions:**
  - Tapping the heart icon calls `DELETE /api/v1/wishlist/{productId}` and removes the card from the list.
  - Tapping `"Add to Cart"` adds the item to the user's cart (`POST /api/v1/cart`).
  - Tapping the card navigates to **Product Details**.
  - Empty wishlist displays an empty state illustration/message with a `"Browse Products"` button.
- **Acceptance Criteria:**
  - [ ] Wishlist stays synchronized with heart toggles made on Product List and Product Details screens.
  - [ ] Removing an item updates the list immediately and handles API failures gracefully.

---

### 3.9 Cart Screen (`FR-09`)
- **Visual Design:**
  - **Top App Bar:** Back arrow, centered `"Cart"` title (`#06004F`), trailing Search icon and Cart icon.
  - **Cart Items List:**
    - Rounded card with `#4D004182` stroke.
    - Left: Rounded square product thumbnail.
    - Right:
      - Top row: Product title + top-right Trash/Delete icon (`#06004F`).
      - Middle row: Variant info (Color dot + Color name `|` `Size: 40`).
      - Bottom row: Line price (`EGP 3,500`) on left + `#004182` pill Quantity Stepper (`- 1 +`) on right.
  - **Sticky Bottom Checkout Bar:**
    - Left: `"Total price"` label + total cart amount (`EGP 3,500`).
    - Right: Wide `#004182` pill button `"Check Out →"`.
- **Interactions:**
  - Loads cart via `GET /api/v2/cart` (Cart v2).
  - Tapping `+` or `-` calls `PUT /api/v2/cart/{productId}` with integer `count` (debounced or disabled while updating) and refreshes cart total.
  - Tapping Trash icon calls `DELETE /api/v2/cart/{productId}` and removes the item.
  - Supports clearing the entire cart (`DELETE /api/v2/cart`) and applying promotional coupon codes (`PUT /api/v2/cart/applyCoupon` with `{ "couponName": "..." }`).
  - Tapping `"Check Out →"` initiates the Checkout flow.
  - Empty cart disables `"Check Out →"` and displays an empty cart state with a `"Start Shopping"` CTA.
- **Acceptance Criteria:**
  - [ ] Total price always matches the sum of `item.price * item.count` returned by the Cart API.
  - [ ] Decrementing an item with quantity `1` either removes the item or keeps minimum `1` (trash used for deletion) — no negative or zero quantities sent to API.

---

### 3.10 Supporting Flows (Home, Profile, Addresses, Forgot Password, Checkout) (`FR-10`)
To ensure a complete end-to-end app matching the 4-tab shell and all Route Postman APIs:
- **Home Tab:** Promotional hero slider, horizontal Categories strip (`GET /api/v1/categories`), Featured/Best-Selling Products horizontal carousel (`GET /api/v1/products`), and Brands strip (`GET /api/v1/brands`).
- **Profile Tab:**
  - Displays and edits logged-in user's Full Name, Email, Mobile Number (`PUT /api/v1/users/updateMe/`).
  - Change Password (`PUT /api/v1/users/changeMyPassword`).
  - Saved Shipping Addresses manager (`GET`/`POST`/`DELETE /api/v1/addresses`).
  - Past Orders History (`GET /api/v1/orders/user/{userId}`).
  - **Log Out** button (clears DataStore token & navigates to `LoginRoute`).
- **Forgot Password Flow:** 3-step recovery via Route API (`POST /api/v1/auth/forgotPasswords` → `POST /api/v1/auth/verifyResetCode` → `PUT /api/v1/auth/resetPassword`).
- **Checkout Flow:** Select or enter shipping address (`details`, `phone`, `city`, `postalCode`) + Payment method selection:
  - **Cash on Delivery (COD):** `POST /api/v2/orders/{cartId}` (or v1 fallback).
  - **Online Card Payment:** `POST /api/v1/orders/checkout-session/{cartId}?url=<redirectUrl>`.

---

## 4. Design System & UI Specifications

Grounded directly in `core/theme/AppColors.kt`, `AppTheme.kt`, and the approved screen designs:

| Token | Hex Value | Usage |
| :--- | :--- | :--- |
| `AppColors.MAIN` | `#004182` | Primary brand blue (Auth backgrounds, CTA buttons, Bottom Nav bar, Quantity stepper, Active indicators) |
| `AppColors.TEXT` | `#06004F` | Primary headings, product titles, prices, top bar titles |
| `AppColors.STROK` | `#4D004182` | 30% alpha primary blue for card borders, search bar border, chip outlines |
| `AppColors.DESCRIPTION` | `#6606004F` | 40% alpha navy for product descriptions, muted labels, strikethrough prices |
| `AppColors.STAR` | `#FDD835` | Star rating icon fill |
| `AppColors.SURFACE_CONTAINER` | `#EDF1F5` | Categories left sidebar rail background |
| `AppColors.WHITE` | `#FFFFFF` | Card surfaces, screen backgrounds, Auth input fields, Auth button fills |
| `AppColors.ERROR` | `#BA1A1A` | Form validation errors, destructive feedback |

- **Typography:** Roboto (`res/font/roboto.ttf`) via Material 3 `AppTypo()`.
- **Corner Radii:** Cards (`15.dp`), Pill buttons & search bar (`25.dp` / `CircleShape`), Auth text fields (`15.dp`), Bottom Nav top corners (`15.dp`).

---

## 5. Non-Functional Requirements (NFRs)

| Category | Requirement |
| :--- | :--- |
| **Performance** | Cold start to first frame < 1.5s; smooth 60fps scrolling in `LazyVerticalGrid` / `LazyColumn`; remote images cached in memory & disk. |
| **Security** | All API traffic over HTTPS; JWT token stored privately in Jetpack DataStore; no sensitive tokens logged in release builds (Chucker no-op in release, HTTP logging disabled in release). |
| **Error Handling** | Every network failure (offline, timeout, SSL, 4xx, 5xx, parse error) mapped via `AppError` to a human-readable message with a Retry action. |
| **Accessibility** | Minimum `48dp` touch targets for interactive controls (heart, `+`, `-`, trash, nav icons); meaningful `contentDescription` on all icons and product images. |
| **Compatibility** | Android API 24 (Android 7.0) through API 37; edge-to-edge layout with proper `WindowInsets` / safe-area padding. |
| **Testability** | Unit tests for ViewModels, UseCases, Mappers, and `Validation.kt`; Compose UI tests for critical auth and cart flows. |

---

## 6. Release Roadmap

- **Milestone 1 (Completed / Foundation):** Core architecture, Hilt DI, Retrofit/OkHttp/Chucker, DataStore, `AppError`/`SafeCall`, Design System (`AppColors`, `AppTheme`), Login & Register features.
- **Milestone 2 (Core Discovery):** Splash auto-routing, Main Bottom Nav Shell, Home Tab, Categories & Subcategories Tab, Product List & Search.
- **Milestone 3 (Conversion):** Product Details (carousel, variants, quantity), Wishlist Tab, Cart Screen (add/update/delete), live Cart badge.
- **Milestone 4 (Completion & Polish):** Checkout (Cash/Online), Profile & Logout, Forgot Password, unit/UI test suite, release optimization.

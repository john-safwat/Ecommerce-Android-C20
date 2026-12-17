# Business Requirements Document (BRD)
## Route E-Commerce Mobile Application (`EcommerceC20`)

| Document Metadata | Details |
| :--- | :--- |
| **Project Name** | Route E-Commerce Android Application (`com.route.ecommercec20`) |
| **Document Version** | 1.0 |
| **Date** | December 17, 2026 |
| **Target Market** | Egypt (Currency: EGP — Egyptian Pound; Phone format: Egyptian mobile numbers) |
| **Platform** | Native Android (Kotlin, Jetpack Compose, Min SDK 24 / Target SDK 37) |
| **Backend Platform** | Route E-Commerce REST API (`https://ecommerce.routemisr.com`, `/api/v1` & `/api/v2`) — [API Reference](./API_REFERENCE.md) / [Postman Collection](./api/Route_Ecommerce_App.postman_collection.json) |

---

## 1. Executive Summary

The **Route E-Commerce Mobile Application** is a native Android B2C shopping platform designed to provide Egyptian consumers with a fast, intuitive, mobile-first retail experience across multiple verticals—including Fashion (Men's & Women's), Skincare, Beauty, Electronics, Headphones, Cameras, and Baby & Toys.

Built on a clean, brand-consistent design system (Route Deep Blue `#004182` and Navy `#06004F`), the application enables shoppers to discover products via structured category/subcategory hierarchies and search, inspect rich product details (variants, ratings, social proof), curate personal wishlists, manage shopping carts, and complete purchases seamlessly.

---

## 2. Business Objectives & Goals

| ID | Business Objective | Target Outcome |
| :--- | :--- | :--- |
| **BO-01** | **Establish a Mobile-First Retail Channel** | Deliver a responsive, native Android storefront that converts mobile traffic into repeat shoppers. |
| **BO-02** | **Maximize Product Discovery & Conversion** | Reduce time-to-product via a two-tier Category/Subcategory browser, global search bar, and prominent promotional banners. |
| **BO-03** | **Increase Average Order Value (AOV)** | Support frictionless one-tap Add-to-Cart from product listings and wishlists, real-time quantity controls, and clear promotional discount pricing (strikethrough MSRP vs. sale price). |
| **BO-04** | **Drive User Retention & Repeat Purchases** | Provide persistent user authentication, saved wishlists ("Favorites"), and synced server-side shopping carts across sessions. |
| **BO-05** | **Localized Market Fit (Egypt)** | Standardize pricing in **EGP** and enforce Egyptian mobile phone validation (`010/011/012/015`) during onboarding. |

---

## 3. Target Audience & Stakeholders

### 3.1 Target Users (Personas)
1. **Everyday Mobile Shopper (Primary):** Tech-savvy consumers in Egypt (ages 18–45) browsing fashion, beauty, and electronics on Android smartphones, comparing discounted prices and ratings before purchasing.
2. **Deal-Driven Browser:** Users who curate items in a Wishlist while comparing options and return later to move items to Cart during promotions.
3. **Returning Registered Customer:** Authenticated users expecting persistent sessions, saved wishlists, and quick checkout.

### 3.2 Stakeholders
- **Product Owner / Business Sponsor:** Defines catalog strategy, promotions, pricing, and KPIs.
- **UI/UX Design Team:** Owns the Route visual identity, screen specifications, and interaction patterns.
- **Android Engineering Team:** Builds and maintains the native Kotlin/Compose application.
- **Backend / API Team:** Maintains `ecommerce.routemisr.com` REST APIs, authentication, catalog, wishlist, cart, and order endpoints.
- **QA & Release Engineering:** Validates functional compliance, device compatibility, and Play Store release readiness.

---

## 4. Project Scope

### 4.1 In-Scope (Phase 1 — Core Storefront)
Based on the approved UI designs and backend capabilities:
- **App Launch & Session Routing:** Branded Splash screen with automatic session check (authenticated users proceed to Home; unauthenticated users proceed to Login).
- **User Authentication & Onboarding:**
  - Sign In with email/username and password, password visibility toggle, and "Forgot Password" entry point.
  - Sign Up with Full Name, Egyptian Mobile Number, Email Address, and Password.
  - Persistent JWT session storage via local encrypted/DataStore storage.
- **Catalog Discovery:**
  - Bottom-navigation shell with 4 tabs: **Home**, **Categories**, **Wishlist**, and **Profile**.
  - **Categories & Subcategories:** Master-detail split view with left vertical category rail, right promotional banner ("Shop Now"), and 3-column subcategory grid.
  - **Product Listing:** 2-column product grid displaying image, wishlist toggle, title/summary, discounted & original price (EGP), review rating, and quick-add (`+`) to cart.
  - **Global Search:** Search bar accessible across browsing screens (`"what do you search for?"`).
- **Product Details:**
  - Swipeable image gallery with pagination indicators and wishlist toggle.
  - Product title, unit price, units sold badge (`3,230 Sold`), star rating & review count (`4.8 (7,500)`).
  - Quantity stepper (`- / +`), expandable description (`Read More`), Size selector, Color selector, live calculated Total Price, and `Add to cart` action.
- **Wishlist Management:**
  - Dedicated Favorites tab displaying saved items with variant color indicator, discounted/original EGP pricing, one-tap remove from wishlist, and direct `Add to Cart` action.
- **Shopping Cart & Checkout Initiation:**
  - Cart screen listing selected items with variant metadata (Color & Size), item deletion (trash icon), live quantity increment/decrement, real-time Total Price calculation, and `Check Out` CTA.

### 4.2 Out-of-Scope (Future Phases / Phase 2+)
- Multi-currency / International shipping outside Egypt.
- In-app live customer support chat.
- Social login (Google / Facebook OAuth) — unless added in Phase 2.
- Seller / Vendor portal (this app is strictly B2C buyer-facing).
- Augmented Reality (AR) virtual try-on.
- Offline order placement (read-only browsing cache may be added later; cart/checkout require network connectivity).

---

## 5. High-Level Business Requirements

| ID | Category | Business Requirement | Priority |
| :--- | :--- | :--- | :--- |
| **BR-01** | Authentication | Users must be able to create an account using valid Full Name, Egyptian Mobile Number, Email, and strong Password, and log in securely with JWT token persistence. | Must Have |
| **BR-02** | Authentication | Users must be able to recover access to their account via a Forgot Password flow. | Should Have |
| **BR-03** | Navigation | Users must be able to switch seamlessly between Home, Categories, Wishlist, and Profile via a persistent bottom navigation bar, and access Cart and Search from top headers. | Must Have |
| **BR-04** | Merchandising | Users must be able to browse all top-level categories and drill into subcategories or featured promotional banners ("Shop Now"). | Must Have |
| **BR-05** | Product Discovery | Users must be able to view products in a 2-column grid showing imagery, discounted vs. original EGP pricing, and customer ratings, and search products by keyword. | Must Have |
| **BR-06** | Product Evaluation | Users must be able to view full product details including multi-image carousel, sales volume, ratings, expandable descriptions, and selectable variants (size, color, quantity). | Must Have |
| **BR-07** | Wishlist | Authenticated users must be able to add/remove products to/from their Wishlist from Product Lists, Product Details, and the Wishlist screen, and move items directly to the Cart. | Must Have |
| **BR-08** | Cart Management | Authenticated users must be able to view their cart, adjust item quantities, remove individual items, clear the cart, apply promotional coupons (Cart v2), see accurate real-time EGP totals, and initiate Checkout. | Must Have |
| **BR-09** | Checkout & Orders | Users must be able to manage saved shipping addresses, proceed from Cart to Checkout (Cash on Delivery via Orders v2 or Online Card Checkout Session), and view their past order history. | Must Have |
| **BR-10** | Account & Reviews | Users must be able to update profile details, change passwords, log out securely from the Profile tab, and read/write product reviews & ratings. | Should Have |

---

## 6. Business Rules & Constraints

1. **Currency & Pricing Display:** All prices are displayed in Egyptian Pounds (`EGP`) with comma-separated thousands (e.g., `EGP 3,500`). When a product is discounted, both the active sale price and the strikethrough original price must be displayed.
2. **Input Validation Rules:**
   - **Full Name:** Minimum 3 non-whitespace characters.
   - **Mobile Number:** Must match Egyptian mobile format (`^01[0125][0-9]{8}$`, 11 digits).
   - **Email:** Standard RFC-compliant email format.
   - **Password:** Minimum 8 characters, containing at least 1 uppercase letter, 1 lowercase letter, 1 digit, and 1 special character (`@#$%^&+=!`), with no whitespace.
3. **Cart Quantity Rules:** Minimum item quantity in Cart/Details is `1`. Decrementing at `1` either disables `-` or removes the item upon confirmation/trash tap; total price must recalculate immediately (`unitPrice × quantity`).
4. **Authentication Guard:** Wishlist persistence, Cart synchronization, and Checkout require a valid authenticated JWT token sent in request headers (`token`). Expired or `401 Unauthorized` tokens must clear local session state and redirect the user to Login.
5. **Brand Consistency:** All screens must strictly adhere to the Route color palette (`#004182` Primary Blue, `#06004F` Deep Navy Text, `#FDD835` Rating Star Yellow, `#EDF1F5` Category Rail Surface).

---

## 7. Key Performance Indicators (KPIs) & Success Metrics

| Metric | Target (First 90 Days Post-Launch) | Measurement Method |
| :--- | :--- | :--- |
| **Registration Completion Rate** | ≥ 75% of users who open Sign Up | Analytics funnel (`signup_view` → `signup_success`) |
| **Browse-to-Cart Conversion** | ≥ 18% of active sessions add ≥ 1 item | Cart API events / Analytics |
| **Cart-to-Checkout Conversion** | ≥ 45% of cart sessions initiate checkout | Checkout funnel tracking |
| **Wishlist-to-Cart Conversion** | ≥ 20% of wishlisted items moved to cart | `wishlist_add_to_cart` event |
| **App Crash-Free Sessions** | ≥ 99.5% | Firebase Crashlytics / Play Console |
| **API P95 Response Rendering** | < 1.5 seconds on 4G networks | Network telemetry / Performance monitoring |

---

## 8. Assumptions, Dependencies & Risks

### 8.1 Assumptions
- The Route E-Commerce backend (`https://ecommerce.routemisr.com`) remains available and maintains backward-compatible `/api/v1` contracts.
- Product images are hosted on a reliable CDN and served over HTTPS.
- Product variant attributes (Size, Color) shown in the UI designs may require fallback defaults if not returned by specific backend endpoints.

### 8.2 Dependencies
- **Backend APIs** (see [API_REFERENCE.md](./API_REFERENCE.md) & [Postman Collection](./api/Route_Ecommerce_App.postman_collection.json)):
  - Auth & Users (`/api/v1/auth/*`, `/api/v1/users/updateMe/`, `/api/v1/users/changeMyPassword`)
  - Catalog (`/api/v1/categories`, `/api/v1/subcategories`, `/api/v1/brands`, `/api/v1/products`)
  - Reviews (`/api/v1/products/{id}/reviews`, `/api/v1/reviews`)
  - Wishlist (`/api/v1/wishlist`) & User Addresses (`/api/v1/addresses`)
  - Cart (`/api/v2/cart` with Coupons; `/api/v1/cart` legacy) & Orders (`/api/v2/orders/{cartId}`, `/api/v1/orders/checkout-session/{cartId}`, `/api/v1/orders/user/{userId}`)
- **Android Platform:** Android 7.0 (API 24) and above.

### 8.3 Risks & Mitigations
| Risk | Impact | Mitigation |
| :--- | :--- | :--- |
| **API Schema Drift (Variants)** — Backend product DTOs may lack explicit `sizes`/`colors` arrays shown in UI mocks. | Medium | Design domain models with optional variant lists and sensible UI fallbacks (hide selector if empty or use configurable defaults). |
| **Network Latency / Unstable Mobile Data** | High | Implement `safeCall` error parsing, clear retry states, loading skeletons, and graceful offline error messaging. |
| **Token Expiration Mid-Session** | Medium | Centralize `401 Unauthorized` handling in OkHttp/Repository layer to prompt re-authentication cleanly without crashing. |
| **Image Loading Memory Pressure** | Medium | Use Coil (`coil-compose`) with disk/memory caching and proper image sizing in `LazyVerticalGrid` / `LazyColumn`. |

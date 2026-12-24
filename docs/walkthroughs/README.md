# Walkthrough History

Chronological log of completed features, fixes, and significant refactors in **EcommerceC20** (per `AGENT.md` §3).

| Date | Walkthrough | Summary |
| :--- | :--- | :--- |
| 2026-12-17 | [2026-12-17_home-navigation-bar-search-header-tabs.md](./2026-12-17_home-navigation-bar-search-header-tabs.md) | Home Navigation Bar (`RouteBottomNavBar`), Branded Search Header (`RouteBrandHeader`), `MainShellView`, 4 tab templates, EN/AR strings, and `HomeRoute` slot wiring. |
| 2026-12-21 | [2026-12-21_categories-tab.md](./2026-12-21_categories-tab.md) | Master-detail Categories tab (`CategoriesView`, `CategoriesViewModel`), `GET /api/v1/categories/{categoryId}/subcategories`, caching, Coil 3 banner & grid tiles, shimmer/error/empty states, and EN/AR strings. |
| 2026-12-21 | [2026-12-21_home-sections-product-card-coil.md](./2026-12-21_home-sections-product-card-coil.md) | Coil 3.3.0 integration, reusable `ProductCard`/`FavoriteCircleButton`/`shimmerEffect`/`PriceFormatter`, 3 Home section factories, `HomeViewModel` lifecycle migration, and EN/AR strings. |
| 2026-12-24 | [2026-12-24_product-details.md](./2026-12-24_product-details.md) | Product Details screen (`ProductDetailsView`, `ProductDetailsViewModel`), unified `Product` entity, `GET /api/v1/products/{productId}`, Size/Color removed, `RouteTopAppBar`/`QuantityStepperPill`/`StickyPriceCheckoutBar`, EN/AR strings, and `SEC-04`/`05`/`08`/`09` hardening. |
| 2026-12-24 | [2026-12-24_product-list-screen.md](./2026-12-24_product-list-screen.md) | Pushed Products List screen (`ProductListView`, `ProductListViewModel`), `ProductListRoute`, pagination + subcategory fallback, client-side search, `ProductCard`/`RouteBrandHeader` enhancements, Home/Categories navigation wiring, and EN/AR strings. |

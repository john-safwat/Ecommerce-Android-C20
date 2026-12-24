# Route E-Commerce (`EcommerceC20`) — Documentation Bundle

This directory contains the complete product, API, and engineering specification bundle for the **Route E-Commerce Android Application** (`com.route.ecommercec20`).

| Document / Artifact | Purpose | Audience |
| :--- | :--- | :--- |
| **[BRD.md](./BRD.md)** | Business Requirements Document — executive summary, business objectives, personas, scope, business rules, KPIs, and risks. | Stakeholders, Product Owners, Project Managers |
| **[PRD.md](./PRD.md)** | Product Requirements Document — user journeys, screen-by-screen functional specs, acceptance criteria, design tokens, NFRs, and release milestones. | Product, UI/UX Design, QA, Engineering |
| **[LLD.md](./LLD.md)** | Low-Level Design — Clean Architecture + MVI structure, package layout, Navigation routes, Route REST API contracts, DTOs/Entities, ViewModel states, sequence diagrams, and testing strategy. | Android & Backend Engineers |
| **[API_REFERENCE.md](./API_REFERENCE.md)** | Complete REST API Reference documenting all 41 endpoints across 11 resource groups (`/api/v1` & `/api/v2`), headers, query parameters, and payloads. | Android, Backend & QA Engineers |
| **[03-routing.md](./03-routing.md)** | Active `@Serializable` routes (`AppRoutes.kt`), `NavHost` wiring (`MainActivity.kt`), and `MainShellView` tab/back-stack behavior. | Android & QA Engineers |
| **[04-theme-and-ui-components.md](./04-theme-and-ui-components.md)** | Material 3 theme tokens (`core/theme/`), shared composable catalogue (`core/composobles/`), `testTag` registry, and EN/AR localization strings. | Android, UI/UX & QA Engineers |
| **[08-dependency-injection.md](./08-dependency-injection.md)** | Hilt modules (`core/di/`), `@Provides`/`@Binds` bindings, and constructor-injected use cases. | Android Engineers |
| **[09-network-layer.md](./09-network-layer.md)** | Retrofit `*ApiClient.kt` endpoints, DTOs, `NetworkModule`, `Results<out T>`, `safeCall`, and `AppError` hierarchy. | Android & QA Engineers |
| **[13-feature-home-shell.md](./13-feature-home-shell.md)** | Feature deep dive for `MainShellView`, `HomeTab`, and the 4 feature tab templates (`HomeView`, `CategoriesView`, `WishlistView`, `ProfileView`). | Android Engineers |
| **[13-feature-categories.md](./13-feature-categories.md)** | Feature deep dive for the master-detail Categories tab (`CategoriesView`, `CategoriesViewModel`, subcategory API/DTO/mapper, caching, and UI components). | Android & QA Engineers |
| **[13-feature-home.md](./13-feature-home.md)** | Feature deep dive for the Home tab MVI contract, `GetHomeDataUseCase`, 3 section factories, and Coil 3 image loading. | Android Engineers |
| **[13-feature-product-list.md](./13-feature-product-list.md)** | Feature deep dive for the pushed Products List screen (`ProductListView`, `ProductListViewModel`, pagination, client-side search, subcategory fallback, and visual states). | Android & QA Engineers |
| **[13-feature-product-details.md](./13-feature-product-details.md)** | Feature deep dive for the pushed Product Details screen (`ProductDetailsView`, `ProductDetailsViewModel`, unified `CartProductResponse` entity, image carousel, quantity stepper, security hardening, and Option 1 scope). | Android & QA Engineers |
| **[13-feature-cart.md](./13-feature-cart.md)** | Feature deep dive for the shared `@Singleton CartViewModel`, `/api/v2/cart` network layer, optimistic UI & debounced reconciliation, `ProductCard` inline cart stepper wiring, and security follow-ups. | Android & QA Engineers |
| **[walkthroughs/README.md](./walkthroughs/README.md)** | Chronological walkthrough history of completed features, fixes, and refactors (`AGENT.md` §3). | Engineering & QA |
| **[Route_Ecommerce_App.postman_collection.json](./api/Route_Ecommerce_App.postman_collection.json)** | Official importable Postman v2.1 collection for `ecommerce.routemisr.com`. | Engineers & QA |

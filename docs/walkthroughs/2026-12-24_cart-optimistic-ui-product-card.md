# Walkthrough: Cart Optimistic UI & `ProductCard` Inline Stepper Wiring

- **Date:** 2026-12-24
- **Summary:** Implemented the end-to-end cart network and state layer (`features/order/`) with optimistic UI, 300ms update debouncing, pre-burst rollback snapshots, duplicate `POST` guards, and race-free reconciliation inside a `@Singleton CartViewModel`. Fixed `AuthInterceptor` to send Route's `token` header, changed `updateProductInCart` to `@PUT("/api/v2/cart/{id}")`, handled polymorphic `CartResponse.product` (`JsonElement?`) in `OrderMapper.kt`, extended `ProductCard` with a backward-compatible `InlineCartStepper`, and hoisted cart quantities and callbacks in `MainActivity.kt` so `features/commerce` stays decoupled from `features/order`.

---

## Files Changed

### Created
- `app/src/main/java/com/route/ecommercec20/core/di/OrderModule.kt`
- `app/src/main/java/com/route/ecommercec20/core/network/AuthInterceptor.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/data/datasource/api/OrderApiClient.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/data/mapper/OrderMapper.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/data/models/AddToCartRequest.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/data/models/CartResponse.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/data/models/UpdateCartRequest.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/data/repo/OrdersRepoImpl.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/domain/entity/CartItem.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/domain/repo/OrdersRepo.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/domain/use_case/AddToCartUseCase.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/domain/use_case/GetCartUseCase.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/domain/use_case/RemoveFromCartUseCase.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/domain/use_case/UpdateCartUseCase.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/presentation/cart/CartActions.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/presentation/cart/CartState.kt`
- `app/src/main/java/com/route/ecommercec20/features/order/presentation/cart/CartViewModel.kt`

### Modified
- `app/src/main/java/com/route/ecommercec20/core/di/NetworkModule.kt`
- `app/src/main/java/com/route/ecommercec20/core/composobles/ProductCard.kt`
- `app/src/main/java/com/route/ecommercec20/MainActivity.kt`
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/HomeView.kt`
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/home/sections_factory/ProductsHomeFactoryImpl.kt`
- `app/src/main/java/com/route/ecommercec20/features/commerce/presentation/product_list/ProductListView.kt`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values-ar/strings.xml`

---

## API Changes
- **`AuthInterceptor`:** Changed request header from `Authorization: Bearer $token` to `token: $token` (Route API requirement).
- **`OrderApiClient`:**
  - `GET /api/v2/cart` (`getAllProducts`)
  - `POST /api/v2/cart` (`addProductToCart`)
  - `PUT /api/v2/cart/{id}` (`updateProductInCart` — fixed from `@POST` to `@PUT`)
  - `DELETE /api/v2/cart/{id}` (`deleteProductFromCart`)
- **DTOs & Mapper:** `CartResponse.Data.CartProductResponse.product` changed to `JsonElement?`. `OrderMapper.extractProductId()` parses both string primitives (`POST`) and JSON objects `_id`/`id` (`GET`/`PUT`/`DELETE`).

---

## Composables (`docs/04-theme-and-ui-components.md` updated)
- **`ProductCard` (`core/composobles/ProductCard.kt`):** Added backward-compatible `cartQuantity`, `onIncrementCartClick`, `onDecrementCartClick`, `onRemoveFromCartClick`; added private `InlineCartStepper` (trash icon at `1`, minus icon at `> 1`, count, plus icon); added review text ellipsis; added `testTag` suffixes (`_decrement`, `_quantity`, `_increment`); added `ProductCardInCartSinglePreview` and `ProductCardInCartMultiplePreview`.

---

## DI (`docs/08-dependency-injection.md` updated)
- `NetworkModule.provideAuthInterceptor(LocalStorageService)` and injected `AuthInterceptor` into `provideOkHttpClient`.
- `OrderModule` (`core/di/OrderModule.kt`) provides `OrderApiClient` and binds `OrdersRepoImpl` → `OrdersRepo`.
- `@Singleton CartViewModel` field-injected in `MainActivity`.

---

## Routing
- No new `@Serializable` routes added. Existing `LoginRoute`, `HomeRoute`, and `ProductListRoute` wiring in `MainActivity.kt` updated to pass `cartState.totalItemCount`, `cartQuantities`, and cart action callbacks.

---

## Localization
| Key | EN (`values/strings.xml`) | AR (`values-ar/strings.xml`) |
| :--- | :--- | :--- |
| `cd_remove_from_cart` | `Remove from cart` | `إزالة من السلة` |

---

## Storage
- No new `LocalKey` DataStore keys. `AuthInterceptor` reads existing `LocalKey.TOKEN`.

---

## Build / Manifest / Keep Rules
- No changes to `gradle/libs.versions.toml`, `AndroidManifest.xml`, or `rules.keep`.

---

## Verification
- Verified against repository source files and `git diff` during Stage 5 documentation sync.

---

## Testing
- Stage 3 QA was not requested for this task.

---

## Known Limitations / Follow-Ups
- **`SEC-01` (Pre-existing, HIGH):** Gate `HttpLoggingInterceptor` (`BODY` and `HEADERS`) behind `BuildConfig.DEBUG` in `NetworkModule.kt` and configure Chucker header redaction for `token`.
- **`SEC-04` (Follow-up):** Wire `CartUIEvents.SessionExpiredEvent` in `MainActivity.kt` to clear session/navigate to `LoginRoute`, and add `ClearCartAction` for logout.
- **Cart Screen UI:** Full Cart screen and checkout flow remain to be implemented.

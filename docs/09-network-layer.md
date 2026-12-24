# Network Layer Reference

> Ground truth: `core/network/` (`Results.kt`, `AppError.kt`, `SafeCall.kt`), `core/di/NetworkModule.kt`, and feature `*ApiClient.kt` interfaces.

---

## 1. Base Configuration (`core/di/NetworkModule.kt`)

| Setting | Value |
| :--- | :--- |
| **Base URL** | `https://ecommerce.routemisr.com` |
| **Converter** | `GsonConverterFactory` |
| **OkHttp Interceptors** | `HttpLoggingInterceptor` (`BODY` & `HEADERS`), `AuthInterceptor`, `ChuckerInterceptor` |
| **Auth Header** | `AuthInterceptor` injects `token: <jwt>` from `LocalStorageService` (`LocalKey.TOKEN`) when non-blank (Route API expects `token`, not `Authorization: Bearer`). |
| **DI Scope** | `@Singleton` in `SingletonComponent` |

> **Security Follow-Up (`SEC-01` / `BASE-01`, HIGH):** `HttpLoggingInterceptor` is currently not gated behind `BuildConfig.DEBUG` in `NetworkModule.kt`, and `ChuckerInterceptor` does not redact sensitive headers (such as `token`). Gate verbose logging for release builds and configure Chucker header redaction.

---

## 2. Retrofit API Clients

### 2.1 `CommerceApiClient`
- **File:** `app/src/main/java/com/route/ecommercec20/features/commerce/data/datasource/api/CommerceApiClient.kt`
- **DI Binding:** `CommerceModule.provideCommerceApi(retrofit: Retrofit)`

| Method | Endpoint | Function Signature | Response DTO |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/categories` | `suspend fun getCategories(): CategoriesResponse` | `CategoriesResponse` |
| `GET` | `/api/v1/categories/{categoryId}/subcategories` | `suspend fun getSubCategories(@Path("categoryId") categoryId: String): SubCategoriesResponse` | `SubCategoriesResponse` |
| `GET` | `/api/v1/products` | `suspend fun getProducts(@Query("category[in]") categoryId: String? = null, @Query("subcategory[in]") subCategoryId: String? = null, @Query("page") page: Int? = null, @Query("limit") limit: Int? = null, @Query("sort") sort: String? = null): ProductsResponse` | `ProductsResponse` |
| `GET` | `/api/v1/products/{productId}` | `suspend fun getProductDetails(@Path("productId") productId: String): ProductDetailsResponse` | `ProductDetailsResponse` |

#### `GET /api/v1/products` Notes
- **Default page limit:** `CommerceRepo.DEFAULT_PRODUCTS_PAGE_LIMIT = 40` (used by `CommerceRepo.getProductsPage(...)` and `GetProductsUseCase`).
- **Mutual exclusion in `GetProductsUseCase`:** When `subCategoryId` is non-blank, `categoryId` is omitted (`null`) so the request filters strictly by `subcategory[in]`.
- **Route API `?keyword=` quirk:** The Route backend `/api/v1/products?keyword=<term>` endpoint returns `0` results for valid product keywords. Consequently, `CommerceApiClient.getProducts` does **not** expose a `keyword` parameter, and `ProductListViewModel` / `ProductListState.filteredProducts` perform case-insensitive client-side filtering over `name` and `description` of the loaded items.

#### `GET /api/v1/products/{productId}` Notes
- **Input validation (`SEC-08`):** Both `ProductDetailsViewModel.loadProductDetails()` and `CommerceRepoImpl.getProductDetails(productId)` trim and validate `productId` using `String.isValidProductId()` (`core/utils/Validation.kt`, regex `^[a-zA-Z0-9_-]{1,64}$`). Invalid IDs fail fast with `AppError.BadRequestError("Invalid product identifier", IllegalArgumentException("Invalid product identifier format"))` without issuing a network request.
- **Missing payload handling (`SEC-09`):** If `ProductDetailsResponse.toProduct()` returns `null` (missing `data` or blank `id`/`_id`), `CommerceRepoImpl.getProductDetails` returns `AppError.NotFoundError("Product not found", NoSuchElementException("Product details payload missing"))` using a static message that never echoes raw input.

### 2.2 `OrderApiClient`
- **File:** `app/src/main/java/com/route/ecommercec20/features/order/data/datasource/api/OrderApiClient.kt`
- **DI Binding:** `OrderModule.getOrdersApiClient(retrofit: Retrofit)`

| Method | Endpoint | Function Signature | Request / Response DTO |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v2/cart` | `suspend fun getAllProducts(): CartResponse` | Response: `CartResponse` |
| `POST` | `/api/v2/cart` | `suspend fun addProductToCart(@Body addToCartRequest: AddToCartRequest): CartResponse` | Body: `AddToCartRequest(productId: String?)`<br/>Response: `CartResponse` |
| `PUT` | `/api/v2/cart/{id}` | `suspend fun updateProductInCart(@Body updateCartRequest: UpdateCartRequest, @Path("id") id: String): CartResponse` | Body: `UpdateCartRequest(count: Int?)`<br/>Response: `CartResponse` |
| `DELETE` | `/api/v2/cart/{id}` | `suspend fun deleteProductFromCart(@Path("id") id: String): CartResponse` | Response: `CartResponse` |

#### Cart v2 Response Polymorphism (`CartResponse` & `OrderMapper.kt`)
- The Route API returns `data.products[].product` as a **JSON string primitive** (product ID) on `POST /api/v2/cart`, whereas `GET`, `PUT`, and `DELETE` return a **JSON object** containing `_id` / `id`.
- `CartResponse.Data.CartProductResponse.product` is typed as `JsonElement?`.
- `OrderMapper.kt` (`CartResponse.toCartItems()`) uses `extractProductId(product, fallbackId)` to handle both JSON string primitives and JSON objects (`_id` then `id`), falling back to `CartProductResponse.id` if missing. Counts and prices are coerced non-negative (`>= 0` / `>= 0.0`).

---

## 3. DTOs & Mappers (Commerce & Order)

| DTO | File | Notes |
| :--- | :--- | :--- |
| `CategoriesResponse` | `features/commerce/data/models/CategoriesResponse.kt` | List of top-level categories. |
| `SubCategoriesResponse` | `features/commerce/data/models/SubCategoriesResponse.kt` | Contains `results: Int?` and `data: List<SubCategoryDto?>?`. `SubCategoryDto` includes defensive nullable `image: String? = null`. |
| `ProductsResponse` | `features/commerce/data/models/ProductsResponse.kt` | Contains `results: Int?`, `metadata: Metadata?` (`currentPage`, `limit`, `nextPage`, `numberOfPages`), and `data: List<Data?>?` of products. |
| `ProductDetailsResponse` | `features/commerce/data/models/ProductDetailsResponse.kt` | Single-object wrapper (`data: Data?`) supporting `_id`/`id`, `title`, `slug`, `description`, `price`, `priceAfterDiscount`, `imageCover`, `images`, `ratingsAverage`, `ratingsQuantity`, `sold`, `quantity`, and nested `ProductsResponse.Data.Category?`/`Brand?`. |
| `CartResponse` | `features/order/data/models/CartResponse.kt` | Cart v2 response wrapper with `data.products[]` (`CartProductResponse.product: JsonElement?`). |
| `AddToCartRequest` | `features/order/data/models/AddToCartRequest.kt` | `POST /api/v2/cart` body: `productId: String?`. |
| `UpdateCartRequest` | `features/order/data/models/UpdateCartRequest.kt` | `PUT /api/v2/cart/{id}` body: `count: Int?`. |

### 3.1 `CommerceMapper.kt` Product Mapping & Hardening Guards
- **`ProductsResponse.toProducts(): List<Product>`:**
  - Filters out `null` entries and products with null/blank `id`.
  - Sanitizes `imageCover` and `images` via `sanitizeImageUrl()` (`HTTPS`-only scheme + non-blank host parsed via `java.net.URI`, `SEC-05`).
  - Builds a deduplicated, ordered `images` gallery via `buildOrderedImages()` starting with the sanitized `imageCover`.
  - Normalizes `description` whitespace by collapsing consecutive whitespace (`Regex("\\s+")`) into single spaces and trimming.
  - Guards numeric fields with `safeNonNegative()` (requires `Double.isFinite()`, coerces `>= 0.0`, default `0.0`) for `price`/`priceAfterDiscount`, `safeRating()` (requires `Double.isFinite()`, coerces `0.0..5.0`, default `0.0`) for `rating` (`SEC-04`), and coerces `ratingsQuantity`/`sold`/`quantityInStock` to non-negative values.
- **`ProductDetailsResponse.toProduct(): Product?`:**
  - Returns `null` if `data == null` or neither `id` nor `_id` (`mongoId`) is non-blank.
  - Maps into the **unified `CartProductResponse` domain entity** (no separate `ProductDetails` entity).
  - Applies the same `sanitizeImageUrl()`, `buildOrderedImages()`, `safeNonNegative()`, `safeRating()`, and non-negative integer/long coercion guards.
  - Preserves multi-line structure in `description` via `normalizeDescription()` (replaces `\t` with `": "`, trims each line, and trims outer whitespace).
- **`ProductsResponse.toPaginatedProducts(): PaginatedProducts`:**
  - Normalizes `currentPage` with `.coerceAtLeast(1)` (default `1`) and `numberOfPages` with `.coerceAtLeast(1)` (default `currentPage`), preserving nullable `nextPage`.
  - `PaginatedProducts.hasNextPage` evaluates `nextPage != null && currentPage < numberOfPages`.

---

## 4. Result Wrapper & Error Handling (`core/network/`)

### 4.1 `Results<T>` (`Results.kt`)
```kotlin
sealed interface Results<out T> {
    class Success<out T>(val data: T?) : Results<T>
    class Fail<out T>(val error: AppError) : Results<T>
}
```

### 4.2 `safeCall` (`SafeCall.kt`)
Wraps suspending repository calls, rethrows `CancellationException` to preserve structured concurrency, and converts all other exceptions into `Results.Fail(errorParser(e))`.

### 4.3 `AppError` (`AppError.kt`)
| Category | `AppError` Subtypes | Source Condition |
| :--- | :--- | :--- |
| **Connectivity** | `InternetConnectionError`, `TimeoutError`, `SSLError`, `NetworkError` | `UnknownHostException`, `ConnectException`, `NoRouteToHostException`, `SocketTimeoutException`, `SSLException`, `IOException` |
| **HTTP 4xx** | `BadRequestError` (400), `UnauthorizedError` (401), `ForbiddenError` (403), `NotFoundError` (404), `ConflictError` (409), `ValidationError` (422), `TooManyRequestsError` (429), `ClientError` (other 4xx) | `HttpException` (extracts JSON `"message"` field if present) |
| **HTTP 5xx** | `ServerError` | `HttpException` (500..599) |
| **Parsing** | `SerializationError` | `JsonParseException`, `SerializationException` |
| **Fallback** | `UnknownError` | Any other `Throwable` |

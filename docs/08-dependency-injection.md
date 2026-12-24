# Dependency Injection (`core/di/`)

> Ground truth: `app/src/main/java/com/route/ecommercec20/core/di/`.
> DI framework: Dagger Hilt `2.61` (KSP), installed in `SingletonComponent`.

---

## 1. Active Hilt Modules

| Module | File | Component | Type | Bindings / Provisions |
| :--- | :--- | :--- | :--- | :--- |
| `NetworkModule` | `core/di/NetworkModule.kt` | `SingletonComponent` | `object` | `@Provides @Singleton provideOkHttpClient(@ApplicationContext Context, AuthInterceptor): OkHttpClient`<br/>`@Provides @Singleton provideRetrofit(OkHttpClient): Retrofit` (`https://ecommerce.routemisr.com`, `GsonConverterFactory`)<br/>`@Provides @Singleton provideGson(): Gson`<br/>`@Provides @Singleton provideAuthInterceptor(LocalStorageService): AuthInterceptor` |
| `StorageModule` | `core/di/StorageModule.kt` | `SingletonComponent` | `object` | `@Provides @Singleton provideDataStore(@ApplicationContext Context): DataStore<Preferences>` (`name = "commerce"`)<br/>`@Provides @Singleton provideLocalStorageService(DataStore<Preferences>): LocalStorageService` |
| `AuthModule` | `core/di/AuthModule.kt` | `SingletonComponent` | `abstract class` | `@Binds bindAuthRepo(AuthRepoImpl): AuthRepo`<br/>`@Binds bindAuthLocalDatasource(AuthLocalDatasourceImpl): AuthLocalDatasource`<br/>`@Provides provideApiClient(Retrofit): AuthApiClient` |
| `CommerceModule` | `core/di/CommerceModule.kt` | `SingletonComponent` | `abstract class` | `@Binds bindCommerceRepo(CommerceRepoImpl): CommerceRepo`<br/>`@Provides provideCommerceApi(Retrofit): CommerceApiClient` |
| `OrderModule` | `core/di/OrderModule.kt` | `SingletonComponent` | `abstract class` | `@Binds bindOrdersRepo(OrdersRepoImpl): OrdersRepo`<br/>`@Provides getOrdersApiClient(Retrofit): OrderApiClient` |

---

## 2. Products List Feature DI Notes

- **No new Hilt module or binding is required** for the Products List feature.
- `GetProductsUseCase` (`features/commerce/domain/use_case/GetProductsUseCase.kt`) uses constructor `@Inject` and directly reuses the existing `CommerceRepo` → `CommerceRepoImpl` and `CommerceApiClient` bindings in `CommerceModule`.
- `ProductListViewModel` (`features/commerce/presentation/product_list/ProductListViewModel.kt`) is annotated with `@HiltViewModel`, receives `SavedStateHandle` (for `savedStateHandle.toRoute<ProductListRoute>()`) and `GetProductsUseCase`, and is resolved via `hiltViewModel()`.

---

## 3. Order / Cart Feature DI Notes

- `OrderModule` (`core/di/OrderModule.kt`) provides `OrderApiClient` and binds `OrdersRepoImpl` → `OrdersRepo` in `SingletonComponent`.
- `GetCartUseCase`, `AddToCartUseCase`, `UpdateCartUseCase`, and `RemoveFromCartUseCase` (`features/order/domain/use_case/`) are constructor-injected via `@Inject`.
- `CartViewModel` (`features/order/presentation/cart/CartViewModel.kt`) is annotated with `@Singleton` (not `@HiltViewModel`) so a single shared cart state lives across `MainShellView`, `HomeView`, and `ProductListView`. It is field-injected into `MainActivity` and passed into `AppNavigation(cartViewModel)`.

---

## 4. Baseline Security Note

- `NetworkModule.provideOkHttpClient` attaches `HttpLoggingInterceptor` (`BODY` and `HEADERS`) unconditionally and builds `ChuckerInterceptor` without header redaction (`SEC-01` / `BASE-01`, HIGH). Gate verbose HTTP logging behind `BuildConfig.DEBUG` and redact the `token` header in Chucker in a dedicated hardening pass.

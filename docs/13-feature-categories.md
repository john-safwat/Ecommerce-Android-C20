# Feature: Categories Tab (`CategoriesView`)

> Packages: `features/commerce/presentation/categories/`, `features/commerce/domain/`, `features/commerce/data/`.
> Shared shell: `MainShellView` ([13-feature-home-shell.md](./13-feature-home-shell.md)) — hosted inside `HomeTab.CATEGORIES`.

---

## 1. Overview

`CategoriesView` implements the master-detail **Categories** tab inside `MainShellView` with no duplicate `Scaffold`, top bar, or bottom bar. It provides:
1. **Left Category Rail (`CategoryRail` / `CategoryRailItem`):** Vertical list of top-level categories (`120.dp–137.dp` wide, `topStart = 12.dp` rounded container) with an active primary bar indicator.
2. **Right Detail Pane:**
   - Selected category title (`categories_selected_title`).
   - Promotional hero banner (`CategoryPromoBanner`) displaying the selected category's Coil 3 image with a gradient scrim and **Shop Now** button.
   - 3-column subcategory grid (`LazyVerticalGrid`, `SubcategoryGridTile`). Subcategory tiles render `SubCategory.imageUrl` when non-blank and fall back to the selected parent `Category.image`.
3. **Search Filtering:** Reads `searchQuery` from `MainShellView` and filters subcategories client-side via `CategoriesState.filteredSubCategories`.
4. **Loading, Error & Empty States:** Full shimmer skeletons (`CategoriesLoadingShimmer`, `SubcategoriesGridShimmer`), localized error views with independent retry actions (`CategoriesErrorView`), and empty states (`CategoriesEmptyView`) for empty categories, empty subcategories, and empty search matches.
5. **Callback Defaults:** `onCategoryShopNow` and `onSubCategoryClick` are optional; when `null`, tapping displays a localized "coming soon" snackbar (`R.string.categories_products_coming_soon`).

---

## 2. Clean Architecture & MVI Flow

```mermaid
flowchart TD
    MainAct["MainActivity.kt (HomeRoute)"] --> Shell["MainShellView"]
    Shell -->|"HomeTab.CATEGORIES (searchQuery)"| View["CategoriesView"]
    View -->|CategoriesActions| VM["CategoriesViewModel"]
    VM -->|StateFlow CategoriesState| View
    VM -->|SharedFlow CategoriesUIEvents| View
    VM --> UC1["GetCategoriesUseCase"]
    VM --> UC2["GetSubCategoriesUseCase"]
    UC1 --> Repo["CommerceRepo"]
    UC2 --> Repo
    Repo -.implemented by.-> RepoImpl["CommerceRepoImpl (safeCall)"]
    RepoImpl --> API["CommerceApiClient"]
    RepoImpl --> Mapper["CommerceMapper"]
```

---

## 3. Data & Domain Layer

### 3.1 API Endpoint (`CommerceApiClient.kt`)
```kotlin
@GET("/api/v1/categories/{categoryId}/subcategories")
suspend fun getSubCategories(@Path("categoryId") categoryId: String): SubCategoriesResponse
```

### 3.2 DTO (`SubCategoriesResponse.kt`)
- **File:** `app/src/main/java/com/route/ecommercec20/features/commerce/data/models/SubCategoriesResponse.kt`
- Nullable Gson DTO with `@SerializedName` mappings for `results`, `data[]` (`_id`, `name`, `slug`, `category`, defensive nullable `image: String? = null`, `createdAt`, `updatedAt`).

### 3.3 Mapper (`CommerceMapper.kt`)
- `SubCategoriesResponse.toSubCategories(): List<SubCategory>` filters out null entries or entries with blank `_id`, maps `name` and `category` with `.orEmpty()`, and normalizes blank `image` to `null`.

### 3.4 Domain Entity & Use Cases
- **`SubCategory`** (`features/commerce/domain/enitites/SubCategory.kt`): `data class SubCategory(val id: String, val name: String, val categoryId: String, val imageUrl: String? = null)`
- **`GetCategoriesUseCase`** (`features/commerce/domain/use_case/GetCategoriesUseCase.kt`): `suspend operator fun invoke(): Results<List<Category>>`
- **`GetSubCategoriesUseCase`** (`features/commerce/domain/use_case/GetSubCategoriesUseCase.kt`): `suspend operator fun invoke(categoryId: String): Results<List<SubCategory>>`
- **`CommerceRepo` / `CommerceRepoImpl`:** Added `suspend fun getSubCategories(categoryId: String): Results<List<SubCategory>>` wrapped in `safeCall`.

---

## 4. Presentation Layer Contracts

### 4.1 `CategoriesState` (`CategoriesState.kt`)
```kotlin
data class CategoriesState(
    val categories: Resources<List<Category>> = Resources.Initial(),
    val selectedCategory: Category? = null,
    val subcategories: Resources<List<SubCategory>> = Resources.Initial(),
    val searchQuery: String = "",
) {
    val filteredSubCategories: List<SubCategory>
}
```

### 4.2 `CategoriesActions` & `CategoriesUIEvents` (`CategoriesActions.kt`)
```kotlin
sealed interface CategoriesActions {
    data object LoadCategoriesAction : CategoriesActions
    data object RetryCategoriesAction : CategoriesActions
    data class SelectCategoryAction(val category: Category) : CategoriesActions
    data object RetrySubCategoriesAction : CategoriesActions
    data class UpdateSearchQueryAction(val query: String) : CategoriesActions
    data class ClickShopNowAction(val category: Category) : CategoriesActions
    data class ClickSubCategoryAction(val subCategory: SubCategory) : CategoriesActions
}

sealed interface CategoriesUIEvents {
    data class NavigateToCategoryProductsEvent(val category: Category) : CategoriesUIEvents
    data class NavigateToSubCategoryProductsEvent(val subCategory: SubCategory) : CategoriesUIEvents
    data class ShowMessageEvent(@param:StringRes val messageResId: Int) : CategoriesUIEvents
}
```

### 4.3 `CategoriesViewModel` (`CategoriesViewModel.kt`)
- Extends `BaseViewModel<CategoriesState, CategoriesActions, CategoriesUIEvents>`, annotated `@HiltViewModel`.
- Launches network calls on `viewModelScope.launch(Dispatchers.IO)`.
- Triggers `loadCategories()` in `init` with a duplicate-load guard (`if (state.value.categories.status == Status.LOADING) return`).
- Auto-selects the first category (or preserves the previously selected category if still present) on success.
- Cancels any in-flight `subcategoriesJob` on rapid category switches and clears it in `onCleared()`.
- Verifies `state.value.selectedCategory?.id == category.id` before committing subcategory success or error state.
- Maintains a per-session in-memory `subCategoriesCache: MutableMap<String, List<SubCategory>>`, bypassed when `forceRefresh = true` (explicit `RetrySubCategoriesAction`).

---

## 5. Feature Composables

| Composable | File | Visibility | Purpose |
| :--- | :--- | :--- | :--- |
| `CategoriesView` | `CategoriesView.kt` | `public` | Hilt entry point wiring `CategoriesViewModel`, `searchQuery`, snackbar host, and optional navigation callbacks. |
| `CategoriesContent` | `CategoriesView.kt` | `internal` | Stateless UI renderer for `INITIAL`/`LOADING`, `ERROR`, empty, and populated states (used by `@Preview`s). |
| `CategoryRail` | `CategoriesComposables.kt` | `internal` | Left vertical `LazyColumn` category rail (`120.dp–137.dp`, `RoundedCornerShape(topStart = 12.dp)`). |
| `CategoryRailItem` | `CategoriesComposables.kt` | `internal` | Rail row (`minHeight = 64.dp`) with active primary bar indicator and 2-line ellipsized label. |
| `CategoryPromoBanner` | `CategoriesComposables.kt` | `internal` | `104.dp` hero banner with Coil 3 `AsyncImage`, horizontal scrim, category title, and **Shop Now** button. |
| `SubcategoryGridTile` | `CategoriesComposables.kt` | `internal` | Square Coil 3 tile falling back to parent `Category.image`, with centered 2-line subcategory label. |
| `CategoriesLoadingShimmer` | `CategoriesStateViews.kt` | `internal` | Master-detail shimmer skeleton matching the rail, title, banner, and 3-column grid. |
| `SubcategoriesGridShimmer` | `CategoriesStateViews.kt` | `internal` | Non-scrollable 3x3 shimmer grid while switching categories. |
| `CategoriesErrorView` | `CategoriesStateViews.kt` | `internal` | Centered error state with icon, title, optional message, and `48.dp` minimum retry button. |
| `CategoriesEmptyView` | `CategoriesStateViews.kt` | `internal` | Centered empty state with optional action button (e.g., **Shop All**). |

**Previews:** `CategoriesViewPopulatedPreview`, `CategoriesViewLoadingPreview`, `CategoriesViewErrorPreview`, `CategoriesViewEmptyPreview`.

---

## 6. UI Automation `testTag`s & Localization

All `testTag`s and EN/AR strings for this feature are registered in [04-theme-and-ui-components.md](./04-theme-and-ui-components.md) (§3 and §4).

---

## 7. Known Limitations & Follow-Ups
- **Navigation wiring:** `MainActivity.kt` currently passes `onCategoryShopNow = null` and `onSubCategoryClick = null`, displaying `R.string.categories_products_coming_soon`. Wire both to `ProductListRoute` once implemented.
- **DI scoping:** `CommerceModule.kt` scoping was intentionally left unchanged.
- **Security Audit Follow-Ups (Stage 4):**
  - `CAT-01` (LOW): Validate non-blank `categoryId` before calling the API and filter blank IDs in `CategoriesResponse.toCategories()`.
  - `CAT-02` (LOW): Add R8 keep rules for `SubCategoriesResponse` and other Gson DTOs in `app/src/main/keepRules/rules.keep`.

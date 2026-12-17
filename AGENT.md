# EcommerceC20 Android — Agent Development Rules

> Read and follow every rule before starting **any** task (feature, fix, refactor, chore, hot-fix, spike). "It's only a small change" never excuses skipping a rule.
> A task ends only when code compiles cleanly, tests pass, and matching `docs/*.md` files are updated (§24). Code that merely compiles is not "done".
> Scope: Android Kotlin + Jetpack Compose codebase (`com.route.ecommercec20`), `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`, Kotlin `2.2.10`, AGP `9.5.3`, Compose BOM `2026.02.01`, Hilt `2.61` (KSP), Retrofit `3.0.0`, Navigation Compose `2.10.2`.
> Backend API: Route E-Commerce API (`https://ecommerce.routemisr.com`).
> Already-implemented features: `auth` (Login, Register) and `commerce` (Home).

---

## 0. Mandatory Multi-Agent Delivery Workflow & Pre-Task Checklist

> Full workflow specification: `.agents/WORKFLOW.md` (always-on rule: `.agents/rules/app-workflow.md`). Every feature, enhancement, refactor, or non-trivial task **MUST** follow this agent pipeline in order:

```text
User Request
  └─► 1. system-design-architect  (reads docs/LLD.md, docs/BRD.md, docs/PRD.md,
                                   docs/api/Route_Ecommerce_App.postman_collection.json,
                                   and .agents/skills/design-system/SKILL.md)
        └─► [USER DISCUSSION & EXPLICIT PLAN CONFIRMATION GATE]
              └─► 2. senior-android-compose-engineer  (builds approved design)
                    └─► 3. mobile-qa-engineer         (OPTIONAL — only if user explicitly requests testing;
                                                       on any bug → return to senior-android-compose-engineer
                                                       to fix → re-test until clean)
                          └─► 4. security-audit-agent (OWASP MASVS & §7 audit; fix CRITICAL/HIGH if found)
                                └─► 5. documentation-agent (sync docs/ & walkthrough history per §3 & §24)
                                      └─► 6. git-expert    (hygiene audit & Conventional Commit per §2)
```

### Workflow Stage Details

1. **System Design & Planning (`.agents/agents/system-design-architect.md`) — Mandatory:**
   - Must read `docs/LLD.md`, `docs/BRD.md`, `docs/PRD.md`, `docs/api/Route_Ecommerce_App.postman_collection.json`, `AGENT.md`, and `.agents/skills/design-system/SKILL.md`.
   - Builds a detailed architectural design and implementation plan (architecture/sequence diagrams, package/file blueprint, API DTOs/mappers, MVI contracts, Hilt DI, routes, design-system alignment, risks).
   - **Approval Gate:** Discuss the design and plan with the user and **wait for explicit confirmation** before passing it to implementation.
2. **Implementation (`.agents/agents/senior-android-compose-engineer.md`) — Mandatory:**
   - Receives the user-confirmed design plan and builds the feature across `data/`, `domain/`, `presentation/`, Hilt DI, Navigation, EN/AR strings, and `Modifier.testTag(...)`.
   - Verifies clean compilation and lint (`./gradlew compileDebugKotlin lintDebug`).
3. **QA Testing & Bug-Fix Loop (`.agents/agents/mobile-qa-engineer.md`) — Optional:**
   - **Skipped by default unless the user explicitly requests testing.**
   - When requested, QA tests the feature (JUnit 4 unit tests, Compose UI tests, and/or Appium emulator E2E tests).
   - Whenever QA finds a bug, the task **must** return to `senior-android-compose-engineer` to fix it, and then return to `mobile-qa-engineer` to re-test until all bugs are resolved.
4. **Security Audit (`.agents/agents/security-audit-agent.md`) — Mandatory:**
   - Runs an OWASP MASVS & `AGENT.md` §4/§7 security audit on all changes. Any `CRITICAL`/`HIGH` findings must be returned to `senior-android-compose-engineer` for remediation and re-verification.
5. **Documentation Sync (`.agents/agents/documentation-agent.md`) — Mandatory:**
   - Updates all affected docs in `docs/` (`LLD.md`, routing, component catalogue, DI, network, feature doc, and walkthrough history per §3 & §24).
6. **Git Commit (`.agents/agents/git-expert.md`) — Mandatory:**
   - Audits `git status`/`git diff` for hygiene (no secrets or build artifacts) and commits changes using Conventional Commits (§2).

### Pre-Task Checklist

1. Read this file (`AGENT.md`) in full.
2. Complete Stage 1 (`system-design-architect`) and **wait for user approval** before writing code.
3. Check the theme & shared UI catalogue (`core/theme/AppColors.kt`, `core/theme/AppTheme.kt`, `core/theme/AppTypo.kt`, `core/composobles/`, and `docs/04-theme-and-ui-components.md` if present) before inventing any colour, typography style, shape, button, input, or spacing helper. Never duplicate an existing composable.
4. Check existing Retrofit API clients (`features/<feature>/data/datasource/api/*ApiClient.kt`), `docs/api/Route_Ecommerce_App.postman_collection.json`, and API docs (`docs/09-network-layer.md` if present). If a required endpoint contract is unclear or missing, **stop and report exactly which** — no invented payloads or workarounds.
5. If modifying an existing feature, read all files in that feature (`data/`, `domain/`, `presentation/`) and its feature doc (`docs/13-feature-*.md` if present).
6. Grep for existing `UseCase`s, mappers, composables, and validation extensions (`core/utils/Validation.kt`) before reinventing.
7. State the plan and wait for approval on any destructive action (`./gradlew clean` on a busy build, `rm -rf`, keystore overwrite, force-push, deleting DataStore/schema files, or renaming existing packages).

---

## 1. Component Catalogue

- Shared cross-feature UI primitives live in `app/src/main/java/com/route/ecommercec20/core/composobles/` (currently `Spacing.kt`: `Int.VerticalSpacing()`, `Int.HorizontalSpacing()`, `Int.Spacing()`), documented in `docs/04-theme-and-ui-components.md`.
- Every new shared composable gets an entry in `docs/04-theme-and-ui-components.md` before commit: function name, file path, full parameter signature (with defaults), and one-line purpose.
- Check `core/composobles/` before building any UI primitive; extend/parameterise rather than duplicate. Update the catalogue entry when parameters change.
- Feature-shared composables live in `features/<feature>/presentation/composables/` (e.g., `features/auth/presentation/composables/AuthTextField.kt`).
- Screen-local composables stay in `features/<feature>/presentation/<screen>/` (or private composables inside `<Screen>View.kt`) and are **not** globally catalogued.

---

## 2. Git Commits

- Commit after every completed, working unit. Format:

  ```
  <type>(<scope>): <short description>

  <body — what & why, if non-obvious>
  ```

- Types: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `build`.
- Scopes: `auth`, `commerce`, `home`, `categories`, `products`, `cart`, `wishlist`, `orders`, `profile`, `network`, `di`, `routing`, `theme`, `storage`, `l10n`, `gradle`, `ci`.
- **Never commit:** secrets/signing files (`local.properties`, `keystore.properties`, `*.jks`, `*.keystore`, `google-services.json`, `.env*`); build artefacts (`.gradle/`, `build/`, `app/build/`, `.kotlin/`, `.idea/`); failing tests; stray `println`/`Log.d` in release paths; commented-out dead code (e.g., do not leave commented-out classes like `ApiClientFactory.kt` when adding new code).
- Never `--no-verify`, `git push --force` on `main`/`development`/`release/*`, or `git reset --hard` without explicit user instruction.

---

## 3. Walkthrough History

- After every completed feature, fix, or significant refactor: create/update `docs/walkthroughs/YYYY-MM-DD_<slug>.md` and add a one-line entry to `docs/walkthroughs/README.md`.
- Contents: **Date**; **Summary** (one paragraph); **Files changed** (all created/modified); **API changes** (endpoints + DTOs); **Composables** (+ `docs/04` change); **DI** (new Hilt `@Module`/`@Provides`/`@Binds` bindings); **Routing** (new `@Serializable` routes + `NavHost` entries); **Localization** (new `strings.xml` keys EN/AR); **Storage** (new `LocalKey` DataStore keys); **Build / Manifest / Keep rules** (`libs.versions.toml`, `AndroidManifest.xml`, `rules.keep`); **Verification** (Gradle build/lint/test commands run); **Testing** (what + coverage); **Known limitations / follow-ups**.

---

## 4. Secrets & Environment

- `local.properties` is gitignored — never commit it or any signing keystore (`*.jks`, `*.keystore`, `keystore.properties`).
- Currently `BASE_URL` (`https://ecommerce.routemisr.com`) lives in `core/di/NetworkModule.kt`. When introducing environment-specific URLs, API keys, or third-party SDK keys, store them in gitignored `local.properties`/`secrets.properties` and expose them via Gradle `buildConfigField` or `manifestPlaceholders` — never hard-code secrets in Kotlin source.
- Never commit hardcoded credentials or test accounts into release paths. (Note: `LoginState` and `RegisterState` currently hold dev default strings — clear them before any production release and never add new hardcoded defaults.)

---

## 5. Localisation & String Resources (EN / AR)

- **Every** new user-facing string belongs in Android string resources: `app/src/main/res/values/strings.xml` (default EN) and `app/src/main/res/values-ar/strings.xml` (Arabic RTL when AR is enabled).
- Reference strings in Compose via `stringResource(R.string.<scope>_<key>)` (e.g., `R.string.auth_login_title`, `R.string.common_retry`). Never hard-code new user-facing copy directly in Composables.
  - Note: early screens (`LoginView.kt`, `RegisterView.kt`) still contain inline strings; migrate touched screens incrementally when modifying them.
- For ViewModel validation/error messages that must be localised, emit a `@StringRes` ID (or typed error enum/sealed class) and resolve it in the Composable via `stringResource(...)` — never pass `Context` into a ViewModel.
- **RTL-first:** `android:supportsRtl="true"` is enabled in `AndroidManifest.xml`. Always use `start`/`end` (`PaddingValues(start = ..., end = ...)`, `Arrangement.Start/End`, `Alignment.CenterStart/CenterEnd`) — never `left`/`right`.

---

## 6. Timestamps, Currency & Formatting

- Parse backend UTC ISO-8601 timestamps via `java.time.Instant` / `ZonedDateTime` (enable core library desugaring if targeting API < 26 with `java.time`). Never display raw ISO strings or `toString()` in Composables.
- Centralise date, time, and price/currency formatting (e.g., EGP formatting) in `core/utils/` formatter helpers using `Locale.getDefault()` — never scatter `SimpleDateFormat` or string concatenation across screens.
- Always send UTC ISO-8601 strings to the backend when posting timestamps.

---

## 7. Security Checklist (run before every commit)

- [ ] No API keys, tokens, passwords, or secrets in source code, `State` defaults, or logs.
- [ ] Auth token stored exclusively through `LocalStorageService` (`LocalKey.TOKEN`) via DataStore (`commerce`) — never raw `SharedPreferences` or in-memory global singletons. (Encrypt sensitive DataStore entries with Android Keystore / Tink before production release.)
- [ ] `HttpLoggingInterceptor` body/header logging gated on debug builds only; Chucker stays `debugImplementation(libs.library)` with `releaseImplementation(libs.library.no.op)` (already configured in `app/build.gradle.kts`).
- [ ] No PII logged (email, phone, password, address, token).
- [ ] No new `println` or raw `Log.d/i/w/e` in release paths.
- [ ] Cleartext HTTP disallowed in release (`android:usesCleartextTraffic="false"`).
- [ ] R8/ProGuard keep rules in `app/src/main/keepRules/rules.keep` preserve `@SerializedName` DTOs and `@Serializable` navigation routes for release builds.
- [ ] Permissions in `AndroidManifest.xml` are minimal and justified (currently `INTERNET`, `POST_NOTIFICATIONS`).

---

## 8. Testing (≥ 70 % coverage)

- Every new `UseCase`, mapper, `RepoImpl`, and `ViewModel` gets unit tests. Target ≥ 70 % line coverage on domain/data/presentation logic.

| Layer | Location | Tools |
| --- | --- | --- |
| Unit (UseCase, Repo, Mapper, ViewModel, Validation) | `app/src/test/java/com/route/ecommercec20/...` | JUnit 4 (`libs.junit`), `kotlinx-coroutines-test`, MockK / fakes, Turbine (for `StateFlow`/`SharedFlow`) |
| Network / Error Parser | `app/src/test/java/com/route/ecommercec20/core/network/...` | JUnit 4, Retrofit `HttpException` / `MockWebServer` |
| Compose UI / Instrumented | `app/src/androidTest/java/com/route/ecommercec20/...` | `androidx.compose.ui:ui-test-junit4`, Espresso, Hilt testing |

- Mirror main source paths under `app/src/test/java/com/route/ecommercec20/` (e.g., `features/auth/presentation/login/LoginViewModel.kt` → `features/auth/presentation/login/LoginViewModelTest.kt`).
- Test names: `` `action_condition_expectedResult` `` (backtick Kotlin style).
- Never use `Thread.sleep` or real `Dispatchers.IO` waits in unit tests — inject `CoroutineDispatcher` (or use `StandardTestDispatcher` + `runTest`).
- Run `./gradlew testDebugUnitTest` before every commit.

---

## 9. Clean Architecture (MVI + `BaseViewModel`)

Feature layout (matching `features/auth/`):

```
app/src/main/java/com/route/ecommercec20/features/<feature>/
├── data/
│   ├── datasource/
│   │   ├── api/<Feature>ApiClient.kt
│   │   └── local_datasource/
│   │       ├── <Feature>LocalDatasource.kt
│   │       └── <Feature>LocalDatasourceImpl.kt
│   ├── mapper/<Feature>Mapper.kt
│   ├── models/
│   │   ├── <Name>RequestDto.kt
│   │   └── <Name>ResponseDto.kt
│   └── repo/<Feature>RepoImpl.kt
├── domain/
│   ├── entities/<Entity>.kt          # Note: existing auth uses `enitites/` — use `entities/` for new features
│   ├── repo/<Feature>Repo.kt
│   └── use_case/<Verb><Noun>UseCase.kt
└── presentation/
    ├── composables/                  # Feature-shared composables (e.g., AuthTextField.kt)
    └── <screen>/
        ├── <Screen>Actions.kt        # sealed interface <Screen>Actions + sealed interface <Screen>UIEvents
        ├── <Screen>State.kt          # data class <Screen>State
        ├── <Screen>ViewModel.kt      # @HiltViewModel : BaseViewModel<S, A, UIE>
        └── <Screen>View.kt           # @Composable fun <Screen>View(...)
```

Top-level `app/src/main/java/com/route/ecommercec20/`:
- `CommerceApp.kt` (`@HiltAndroidApp`), `MainActivity.kt` (`@AndroidEntryPoint` + `AppNavigation()`)
- `core/`: `base/` (`BaseViewModel`, `Resources`), `composobles/` (`Spacing`), `datastore/` (`LocalStorageService`, `LocalKey`), `di/` (`NetworkModule`, `StorageModule`, `<Feature>Module`), `network/` (`Results`, `AppError`, `safeCall`, `errorParser`), `routes/` (`AppRoutes`), `theme/` (`AppColors`, `AppTheme`, `AppTypo`), `utils/` (`Validation`)
- `features/`: `auth/`, `commerce/`, …

### 9.1 Limits
Kotlin file ≤ 400 lines; `@Composable` function ≤ 100 lines (extract private sub-composables like `LoginHeader`, `LoginForm`); regular function ≤ 25 lines (extract private helpers; each extracted logic helper is testable).

### 9.2 Structure
Organise by **feature**, not by global file type. Each feature owns its `data`, `domain`, and `presentation` packages.

### 9.3 `BaseViewModel<S, A, UIE>`
Every screen ViewModel extends `BaseViewModel<S, A, UIE>` (`core/base/BaseViewModel.kt`):

```kotlin
abstract class BaseViewModel<S, A, UIE> : ViewModel() {
    abstract fun createState(): S
    protected val state: MutableStateFlow<S> = MutableStateFlow(createState())
    val stateFlow = state.asStateFlow()

    abstract fun doAction(action: A)

    private val _events = MutableSharedFlow<UIE>()
    val uiEvents = _events.asSharedFlow()

    fun emitNavigation(event: UIE) {
        viewModelScope.launch { _events.emit(event) }
    }
}
```

- **State (`S`)**: immutable Kotlin `data class` with sensible defaults. Mutate **only** via `state.update { it.copy(...) }`. Never mutate nested lists/maps in place.
- **Actions (`A`)**: `sealed interface <Screen>Actions` — single entry point `doAction(action: A)`.
- **One-shot UI Events (`UIE`)**: `sealed interface <Screen>UIEvents` emitted through `emitNavigation(event)` — never model navigation or snackbars as sticky boolean flags in `State`.
- ViewModels never hold `Context`, `NavController`, or Compose UI state (`SnackbarHostState`, `ScrollState`).
- **Coroutine scope rule:** Always launch ViewModel coroutines on `viewModelScope.launch(Dispatchers.IO)` (never untracked `CoroutineScope(Dispatchers.IO).launch`, which leaks if the ViewModel is cleared). Migrate existing `CoroutineScope(Dispatchers.IO)` usages in `BaseViewModel`, `LoginViewModel`, and `RegisterViewModel` when touching them.

### 9.4 Screen (`<Screen>View`)
Stateless `@Composable` (aside from UI-only `remember` state like `SnackbarHostState` or `ScrollState`) that:
- Resolves its ViewModel via `viewModel: <Screen>ViewModel = hiltViewModel()`
- Receives navigation lambdas from `AppNavigation()` (e.g., `onRegisterNav: () -> Unit`, `onHomeNav: () -> Unit`)
- Collects `state` via `viewModel.stateFlow.collectAsStateWithLifecycle()`
- Collects `viewModel.uiEvents` inside `LaunchedEffect(Unit)` with an exhaustive `when (event)`
- Dispatches all user intents exclusively through `viewModel.doAction(...)` — never calls other ViewModel methods directly

```kotlin
@Composable
fun LoginView(
    viewModel: LoginViewModel = hiltViewModel(),
    onRegisterNav: () -> Unit,
    onHomeNav: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                LoginUIEvents.NavigateToRegisterEvent -> onRegisterNav()
                LoginUIEvents.NavigateToHomeEvent -> onHomeNav()
                is LoginUIEvents.ShowErrorMessage -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(message = event.error.message)
                }
            }
        }
    }
    // Scaffold + UI dispatching viewModel.doAction(...)
}
```

### 9.5 State / Actions / UIEvents

```kotlin
data class LoginState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false,
    val user: Resources<User> = Resources.Initial(),
)

sealed interface LoginActions {
    data class ChangeEmailAction(val email: String) : LoginActions
    data class ChangePasswordAction(val password: String) : LoginActions
    data object ChangePasswordVisibilityAction : LoginActions
    data object NavigateToRegisterAction : LoginActions
    data class LoginUserAction(val email: String, val password: String) : LoginActions
}

sealed interface LoginUIEvents {
    data object NavigateToRegisterEvent : LoginUIEvents
    data object NavigateToHomeEvent : LoginUIEvents
    data class ShowErrorMessage(val error: AppError) : LoginUIEvents
}
```

- Use `sealed interface` with `data class` / `data object` (exhaustive `when`, no `else` branch).
- If a state grows beyond ~12 fields, group related fields into nested immutable `data class`es.
- State never holds lambdas, `Context`, `NavController`, or `Flow`s.

### 9.6 ViewModel Template

```kotlin
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUserUseCase: LoginUserUseCase,
) : BaseViewModel<LoginState, LoginActions, LoginUIEvents>() {

    override fun createState(): LoginState = LoginState()

    override fun doAction(action: LoginActions) {
        when (action) {
            is LoginActions.ChangeEmailAction -> updateEmail(action)
            is LoginActions.ChangePasswordAction -> changePassword(action)
            LoginActions.ChangePasswordVisibilityAction -> togglePasswordVisibility()
            is LoginActions.LoginUserAction -> loginUser(action)
            LoginActions.NavigateToRegisterAction -> emitNavigation(LoginUIEvents.NavigateToRegisterEvent)
        }
    }

    private fun loginUser(action: LoginActions.LoginUserAction) {
        if (state.value.user.status == Status.LOADING) return
        viewModelScope.launch(Dispatchers.IO) {
            state.update { it.copy(user = Resources.Loading()) }
            when (val result = loginUserUseCase.login(action.email, action.password)) {
                is Results.Fail -> {
                    state.update { it.copy(user = Resources.Error(result.error)) }
                    emitNavigation(LoginUIEvents.ShowErrorMessage(result.error))
                }
                is Results.Success -> {
                    state.update { it.copy(user = Resources.Success(result.data)) }
                    emitNavigation(LoginUIEvents.NavigateToHomeEvent)
                }
            }
        }
    }
}
```

- Constructor injection with `javax.inject.Inject` (standardise on `javax.inject.Inject` across all classes — avoid mixing `jakarta.inject.Inject`).
- `doAction` is a thin exhaustive dispatcher delegating to private methods.
- Async handlers follow: **guard duplicate loading → emit `Resources.Loading()` → call UseCase → exhaustive `when (result)` on `Results` → emit `Success`/`Error` → emit `UIEvent`**.
- ViewModels never `try/catch` HTTP exceptions (`safeCall` in the data layer converts them) and never access `LocalStorageService` directly.

### 9.7 UseCase
`class <Verb><Noun>UseCase @Inject constructor(private val repo: <Feature>Repo)` with a single public `suspend fun` (or `operator fun invoke`) returning `Results<T>` (or `Flow<Results<T>>` for reactive streams). May compose other injected UseCases; never instantiates dependencies directly.

### 9.8 Async / Coroutines / Lifecycle
- All network and disk I/O runs in `suspend` functions or `Flow`s off the main thread (`Dispatchers.IO` or Retrofit/DataStore built-in async).
- Never swallow `CancellationException` (`safeCall` explicitly rethrows it).
- Collect `StateFlow` in Compose with `collectAsStateWithLifecycle()`. Collect `uiEvents` in `LaunchedEffect(Unit)`.
- Debounce search/filter actions inside the ViewModel by cancelling and relaunching a stored `Job?` on `viewModelScope` (with `delay(300)`).

### 9.9 Naming

| Artefact | Convention | Example |
| --- | --- | --- |
| Screen Composable | `<Screen>View` | `LoginView`, `RegisterView`, `HomeView` |
| Shared Composable | PascalCase descriptive | `AuthTextField`, `VerticalSpacing` |
| ViewModel | `<Screen>ViewModel` | `LoginViewModel`, `RegisterViewModel` |
| State | `<Screen>State` | `LoginState`, `RegisterState` |
| Actions / UIEvents | `<Screen>Actions` / `<Screen>UIEvents` | `LoginActions`, `LoginUIEvents` |
| Action subclass | `<Verb><Noun>Action` | `ChangeEmailAction`, `LoginUserAction` |
| UIEvent subclass | `NavigateTo<Screen>Event` / `Show<Effect>` | `NavigateToHomeEvent`, `ShowErrorMessage` |
| UseCase | `<Verb><Noun>UseCase` | `LoginUserUseCase`, `RegisterUserUseCase` |
| Repo interface / impl | `<Feature>Repo` / `<Feature>RepoImpl` | `AuthRepo`, `AuthRepoImpl` |
| Remote API client | `<Feature>ApiClient` | `AuthApiClient` |
| Local datasource / impl | `<Feature>LocalDatasource` / `Impl` | `AuthLocalDatasource`, `AuthLocalDatasourceImpl` |
| Request / Response DTO | `<Name>RequestDto` / `<Name>ResponseDto` | `LoginRequestDto`, `AuthResponseDto` |
| Mapper file & extensions | `<Feature>Mapper.kt` (`Dto.to<Entity>()`) | `AuthMapper.kt` (`AuthResponseDto.toUser()`) |
| Hilt Module | `<Feature>Module` | `AuthModule`, `NetworkModule`, `StorageModule` |
| Navigation Route | `<Screen>Route` (`@Serializable`) | `LoginRoute`, `RegisterRoute`, `HomeRoute` |

### 9.10 Lint & Verification
Before every commit run:
```bash
./gradlew compileDebugKotlin testDebugUnitTest lintDebug
```
Fix all warnings/errors introduced by your changes. Avoid `@SuppressLint(...)` unless strictly justified (e.g., don't suppress `UnusedMaterial3ScaffoldPaddingParameter` when `paddingValues` is already used).

---

## 10. Separation of Concerns

- **Views** → `viewModel.doAction(...)` only (never Repos, UseCases, `Retrofit`, `LocalStorageService`, or `Gson`).
- **ViewModels** → UseCases only (never Repos or DataSources directly), switching on `Results<T>`.
- **UseCases** → `<Feature>Repo` interface only, returning `Results<T>`.
- **RepoImpl** → `<Feature>ApiClient` + `<Feature>LocalDatasource` + extension mappers, wrapping every call in `safeCall { ... }`.
- **Mappers** → pure DTO ↔ Domain entity transformations only (no side effects, no I/O).
- **Package boundaries**: `core/` never imports `features/` (remove any stray feature imports in `BaseViewModel.kt`); `features/<X>` never imports `features/<Y>` directly (share via `core/` or DI-injected domain UseCases); `core/di/` imports all layers by design.

---

## 11. API Integration

- HTTP calls go through feature Retrofit interfaces (`features/<feature>/data/datasource/api/<Feature>ApiClient.kt`) provided via `@Provides` in `core/di/<Feature>Module.kt`.
- Single `OkHttpClient` + `Retrofit` + `Gson` provided as `@Singleton` in `core/di/NetworkModule.kt`. Never instantiate `Retrofit` or `OkHttpClient` manually in features.
- DTOs are Kotlin `data class`es annotated with `@SerializedName("...")` (Gson). Response DTO fields are nullable (`String?`, `Int?`, etc.); mappers apply safe defaults when creating non-null Domain entities.
- Wrap every repository call in `safeCall { ... }` (`core/network/SafeCall.kt`) so no raw `HttpException`, `IOException`, or `JsonParseException` escapes the data layer.
- Update API docs (`docs/09-network-layer.md`) whenever adding/changing an endpoint.

### 11.1 `Results<T>` (data & domain envelope)

```kotlin
sealed interface Results<T> {
    class Success<T>(val data: T?) : Results<T>
    class Fail<T>(val error: AppError) : Results<T>
}
```

- All Repos and UseCases return `Results<T>` (never raw `T`, `Response<T>`, `Result<T>`, or `Either`). ViewModels switch exhaustively with `when (val result = ...)`.

### 11.2 `Resources<T>` (UI state envelope)

```kotlin
enum class Status { SUCCESS, ERROR, LOADING, INITIAL }

sealed class Resources<T>(
    val status: Status,
    val data: T?,
    val error: AppError?,
) {
    class Initial<T> : Resources<T>(Status.INITIAL, null, null)
    class Loading<T> : Resources<T>(Status.LOADING, null, null)
    class Error<T>(error: AppError?) : Resources<T>(Status.ERROR, null, error)
    class Success<T>(data: T?) : Resources<T>(Status.SUCCESS, data, null)
}
```

- One `Resources<T>` field per async operation in `<Screen>State`, defaulting to `Resources.Initial()`. Never invent a second loading/error wrapper. For per-item async states (e.g., per-product add-to-cart), use `Map<String, Resources<T>>`.

---

## 12. Loading — Shimmer & Indicators

- List, grid, and product/category card loading uses Compose shimmer skeleton placeholders (shared primitives in `core/composobles/shimmer/`, feature skeletons in `features/<feature>/presentation/composables/`) mirroring real content dimensions — never blank screens or full-screen spinners for lists.
- `CircularProgressIndicator` is allowed inside submit buttons (as in `LoginView` and `RegisterView` when `state.user.status == Status.LOADING`) or single-action blocking dialogs.
- Driven strictly by `state.<resource>.status == Status.LOADING` — never fixed `delay(...)`.
- List/screen error states render a reusable error view with a Retry action dispatching the reload `Action`.

---

## 13. Optimistic UI

- Safe, reversible mutations (e.g., wishlist heart toggle, cart quantity +/-): 1) snapshot current state, 2) emit optimistic `state.update { ... }`, 3) call UseCase, 4) keep/merge on `Results.Success`, 5) roll back to snapshot + `emitNavigation(ShowErrorMessage(result.error))` on `Results.Fail`.
- **Do not** apply optimistic updates for auth (`signin`/`signup`), checkout/order placement, payments, or account mutations — emit `Resources.Loading()` and wait for the server response.
- Per-item loading/optimistic tracking uses `Map<String, Resources<T>>` copied via `toMutableMap().apply { ... }` (never mutating in place).

---

## 14. Token Management & Auth Interceptor

- Auth tokens are persisted by `AuthLocalDatasourceImpl` via `LocalStorageService` under `LocalKey.TOKEN` (and user JSON under `LocalKey.USER`).
- Authenticated API endpoints (cart, wishlist, orders, profile) must attach the `token` header automatically via a dedicated `AuthInterceptor` registered in `core/di/NetworkModule.kt` (skipping public auth endpoints like `/api/v1/auth/signin`, `/api/v1/auth/signup`, forgot/reset password) — never pass tokens manually from ViewModels or Composables.
- On `AppError.UnauthorizedError` (HTTP 401), clear stored session (`TOKEN` + `USER`) and redirect to `LoginRoute` clearing the back stack (`popUpTo(0) { inclusive = true }`).

---

## 15. Error Handling & User Feedback

- Every error flows as `AppError` (`core/network/AppError.kt`):
  - Connectivity: `InternetConnectionError`, `TimeoutError`, `SSLError`, `NetworkError`
  - HTTP 4xx: `BadRequestError` (400), `UnauthorizedError` (401), `ForbiddenError` (403), `NotFoundError` (404), `ConflictError` (409), `ValidationError` (422), `TooManyRequestsError` (429), `ClientError` (other 4xx)
  - HTTP 5xx: `ServerError`
  - Parsing / Fallback: `SerializationError`, `UnknownError`
- `safeCall` + `errorParser` (`core/network/SafeCall.kt`) catches `HttpException`, network, and parsing exceptions, extracts the API JSON `"message"` field automatically, and rethrows `CancellationException`. Feature code never `try/catch`es Retrofit exceptions.
- User feedback flows via `<Screen>UIEvents.ShowErrorMessage(error: AppError)` (or success message event) collected in `LaunchedEffect(Unit)` and rendered through `Scaffold`'s `SnackbarHostState` (dismissing any active snackbar before showing the next, as in `LoginView`).

---

## 16. Auth-Gated UI & Navigation

- All destinations are declared as `@Serializable` objects or data classes in `core/routes/AppRoutes.kt` (`LoginRoute`, `RegisterRoute`, `HomeRoute`, and future typed routes like `data class ProductDetailsRoute(val productId: String)`).
- `NavHost` lives in `MainActivity.kt` (`AppNavigation()`). Keep route callbacks (`onHomeNav`, `onRegisterNav`, `onLoginNav`) passed into `<Screen>View` so screens remain decoupled from `NavController`.
- Post-login navigation clears auth routes from the back stack (`popUpTo<LoginRoute> { inclusive = true }`).
- Auth-gated features (home, cart, wishlist, orders, profile) require a valid stored token; logout wipes `LocalKey.TOKEN` and `LocalKey.USER` unconditionally (even if a remote call fails) and navigates to `LoginRoute` clearing the back stack.

---

## 17. Form State (ViewModel + Validation)

- All forms use **ViewModel-controlled state** (matching `LoginViewModel` and `RegisterViewModel`):
  - State holds `<field>: String`, `<field>Error: String?`, `isPasswordVisible: Boolean` (if applicable), and `<submission>: Resources<T>`.
  - View dispatches `Change<Field>Action(value)` on every input change; ViewModel validates and emits updated state.
  - On submit, validate all fields and guard duplicate submissions with `if (state.value.<submission>.status == Status.LOADING) return`.
- Centralise all validation rules as `String` extension functions in `core/utils/Validation.kt` (currently `isValidEmail()`, `isValidPassword()`, `isValidName()`, `isValidPhone()` — Egyptian `^01[0125][0-9]{8}$`). Never scatter regex in ViewModels or Composables.
- Reuse `AuthTextField` (or shared `AppTextField` in `core/composobles/`) rather than configuring raw `OutlinedTextField` colors inline on every screen.

---

## 18. Performance

- **Hilt DI:** `@Singleton` for `OkHttpClient`, `Retrofit`, `Gson`, `DataStore<Preferences>`, `LocalStorageService`, and stateful shared repositories; `@HiltViewModel` for screen ViewModels; `@Binds` in abstract `@Module @InstallIn(SingletonComponent::class)` for interface-to-impl bindings (`AuthModule` pattern).
- **Large lists:** Use `LazyColumn` / `LazyRow` / `LazyVerticalGrid` with stable `key = { it.id }` (never list index). Pagination triggers a `LoadMoreAction` when nearing the end of the list; State owns `hasReachedEnd` / `isLoadingMore`.
- **Recomposition:** Always read theme tokens via `MaterialTheme.colorScheme.*`, `MaterialTheme.typography.*`, and `MaterialTheme.shapes.*` inside Composables — avoid calling `AppTypo()` directly inside screens/items because it allocates a new `FontFamily` and `Typography` on every recomposition. Keep State classes immutable (`val` properties only). Use `remember` / `derivedStateOf` for derived UI calculations.
- **Images & Assets:** Use Coil (`coil-compose`) for remote product/category images with placeholder/error states — never decode bitmaps on the main thread. Prefer VectorDrawables (`res/drawable/*.xml`) for icons and brand marks (like `img_route_logo.xml`).

---

## 19. State Management Boundaries

| State type | Lives in |
| --- | --- |
| UI-only ephemeral (snackbar, scroll, expanded, active tab) | `remember` / `rememberSaveable` inside `@Composable` |
| Single-screen async data & form inputs | `@HiltViewModel` `StateFlow<S>` using `Resources<T>` |
| One-shot UI effects (navigation, snackbar, dialog trigger) | `BaseViewModel.uiEvents` (`SharedFlow<UIE>`) |
| Cross-feature persisted data (token, user, theme/locale prefs) | `LocalStorageService` (Preferences DataStore) via feature local datasource |
| Cross-feature shared reactive state (cart count, wishlist IDs, session) | `@Singleton` repository exposing `StateFlow` |
| Route arguments (IDs, filters) | `@Serializable` route `data class` in `core/routes/AppRoutes.kt` |

- Never lift state higher than necessary. Never pass full domain entities through navigation routes when an ID suffices.

---

## 20. Accessibility

- Provide meaningful `contentDescription` on interactive `Icon`/`Image` elements; use `contentDescription = null` only for purely decorative visuals.
- Ensure all touch targets are ≥ 48.dp (Material 3 `Button`/`IconButton` handle this; wrap clickable text/icons with adequate padding or `sizeIn(minWidth = 48.dp, minHeight = 48.dp)`).
- Maintain WCAG AA contrast using palette tokens from `core/theme/AppColors.kt` and `AppTheme.ColorScheme` — no ad-hoc hardcoded hex colors in screens.
- Support RTL (`start`/`end` alignment and padding) and system font scaling (use `MaterialTheme.typography.*` with `sp`, never hardcoded `dp` for text).

---

## 21. HTTP Caching & Deduplication

- Cache frequently-read, rarely-mutated catalog data (categories, brands, user profile) in a `@Singleton` repository in-memory field (`MutableStateFlow` / map) or DataStore when appropriate; clear explicitly after mutations.
- Do **not** cache mutating requests (`POST`/`PUT`/`PATCH`/`DELETE`), checkout flows, or filtered/paginated search results blindly.
- Deduplicate concurrent identical actions in ViewModels via `if (state.value.<resource>.status == Status.LOADING) return` and in repositories via a `Mutex` if multiple screens trigger the same fetch concurrently.

---

## 22. Dead Code, Module Boundaries & Tech Stack

- Remove unused imports, variables, and dead files on sight — never leave commented-out source files or unused imports (e.g., clean up commented-out `ApiClientFactory.kt` when refactoring network code).
- Boundaries: `core/` never imports `features/`; `features/<X>` never imports `features/<Y>` directly; `core/di/` wires everything.
- **Sanctioned stack** (from `gradle/libs.versions.toml`):
  - UI: Jetpack Compose + Material 3 + Material Icons Extended
  - Architecture: `BaseViewModel` (MVI), `StateFlow` / `SharedFlow`, Coroutines
  - DI: Hilt (`2.61`) + KSP (`2.3.15`) + `hilt-navigation-compose` / `hilt-lifecycle-viewmodel-compose`
  - Navigation: `navigation-compose` (`2.10.2`) + `kotlinx-serialization-json`
  - Networking: Retrofit `3.0.0` + `converter-gson` + OkHttp `logging-interceptor` + Chucker (`debugImplementation` / `releaseImplementation` no-op)
  - Persistence: Jetpack DataStore Preferences (`1.3.0`)
  - Testing: JUnit 4, Compose UI Test (`ui-test-junit4`), Espresso
- **Forbidden:** Legacy XML Activity/Fragment UI for new screens, `LiveData`, KAPT (always use KSP), `GlobalScope` or uncancelled `CoroutineScope(...)` inside ViewModels, raw `SharedPreferences`, introducing a second DI framework (Koin) alongside Hilt.

---

## 23. Check Before Building

1. Read `AGENT.md` and `docs/01-project-overview.md` (if present).
2. Inspect existing implementations in `features/auth/` to mirror exact conventions (`AuthApiClient`, `AuthRepoImpl`, `LoginViewModel`, `LoginView`, `AuthModule`).
3. Check `core/theme/` (`AppColors`, `AppTheme`, `AppTypo`) and `core/composobles/`.
4. Check `core/network/` (`safeCall`, `Results`, `AppError`) and `core/base/` (`BaseViewModel`, `Resources`).
5. Check `core/routes/AppRoutes.kt` and `MainActivity.kt` for navigation wiring.
6. Grep for existing UseCases, mappers, composables, and `Validation.kt` extensions; extend/reuse before creating new ones.

---

## 24. Post-Task Documentation Updates

**Every non-trivial task ends with a docs update** (create `docs/` files as the documentation suite grows):

1. **Feature docs (`docs/13-feature-<name>.md`):** added/changed a screen, ViewModel, Action/UIEvent, UseCase, Repo, or DTO → update the feature doc.
2. **Component catalogue (`docs/04-theme-and-ui-components.md`):** added/modified a shared composable in `core/composobles/` or theme token in `core/theme/` → update the catalogue.
3. **Network (`docs/09-network-layer.md`):** added/changed an endpoint in `*ApiClient.kt`, DTO, or `AppError` case → update the network doc.
4. **Routing (`docs/03-routing.md`):** added/changed a `@Serializable` route in `AppRoutes.kt` → update the routing table.
5. **DI (`docs/08-dependency-injection.md`):** added a Hilt `@Module` or binding in `core/di/` → update the DI doc.
6. **Walkthrough (`docs/walkthroughs/YYYY-MM-DD_<slug>.md`):** required for every non-trivial feature/fix/refactor (§3) + update `docs/walkthroughs/README.md`.

Verify before commit:
```bash
git status
./gradlew compileDebugKotlin testDebugUnitTest lintDebug
```

---

## 25. Code Generation & Build Hygiene (KSP / Hilt / Serialization)

- Unlike Flutter, Android generated sources (Hilt, KSP, Kotlin Serialization, Compose compiler) live under `app/build/generated/` and are **gitignored** — never commit generated build outputs.
- Dependency versions live exclusively in `gradle/libs.versions.toml` (version catalog). Never add hardcoded dependency versions directly in `app/build.gradle.kts` (prefer `alias(libs.plugins.*)` and `libs.*`).
- After any change to `@HiltViewModel`, `@Module`, `@Provides`, `@Binds`, `@Inject`, or `@Serializable` routes, run `./gradlew compileDebugKotlin` to verify KSP + Hilt graph validation succeeds.

---

## 26. Build Types & Flavors

- Current build types in `app/build.gradle.kts`: `debug` (Chucker enabled, unminified) and `release` (R8 optimization enabled, Chucker no-op, keep rules in `app/src/main/keepRules/rules.keep`).
- When multi-environment flavors (`dev`, `staging`, `prod`) are introduced:
  - Define `flavorDimensions += "env"` and `productFlavors` in `app/build.gradle.kts` with distinct `applicationIdSuffix`, `resValue("string", "app_name", ...)`, and `buildConfigField("String", "BASE_URL", ...)`.
  - Enable `buildFeatures { buildConfig = true }` and read `BuildConfig.BASE_URL` in `core/di/NetworkModule.kt`.
  - Verify all flavors compile (`./gradlew assembleDebug`).

---

## 27. Quick Reference — Mandatory Actions Per Task

All task types require **Plan & Approval**, **Clean Build & Lint**, a **Commit**, and **Walkthrough / Docs Updates** where applicable.

| Task | Theme+a11y | API (`safeCall`) | Catalogue | Shimmer | Optimistic | Hilt / KSP | Tests |
| --- | --- | --- | --- | --- | --- | --- | --- |
| New feature/screen | ✅ | ✅ | ✅ if shared | ✅ for lists | if safe mutation | Module+VM+Route | ≥70 % |
| New composable | ✅ | — | ✅ Add | if fetching | — | — | UI test |
| Modified composable | ✅ | — | ✅ Update | if fetching | — | — | UI test |
| New UseCase/Mapper | — | if new endpoint | — | — | — | `@Inject` | ≥70 % |
| New form | ✅ | ✅ | ✅ if shared | — | — (wait) | VM+UseCase | ≥70 % |
| New endpoint | — | ✅ DTO+Mapper | — | — | — | `@Provides` API | Unit |
| New route | — | — | — | — | — | `@Serializable` | Nav test |
| New Hilt module/binding | — | — | — | — | — | `compileDebugKotlin` | ✅ |
| New DataStore key | — | — | — | — | — | `LocalKey` | Unit |
| New string resource | ✅ RTL | — | — | — | — | — | — |
| Bug fix | if UI | if API | if changed | if affected | if affected | if DI/Route | Regression |
| Refactor | if UI | if API surface | if changed | if affected | if affected | if DI/Route | ≥70 % |
| Build/Gradle change | — | — | — | — | — | `libs.versions.toml` | Full build |

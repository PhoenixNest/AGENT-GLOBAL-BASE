# ADR-002 — Architecture Pattern

| Field       | Value                                        |
| :---------- | :------------------------------------------- |
| **ID**      | ADR-002                                      |
| **Status**  | Accepted — Stage 3 · Awaiting CEO Gate       |
| **Authors** | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta |
| **Date**    | 2026-06-05                                   |
| **Project** | MAPAPER (`io.dev.mapaper`)                   |

## Context

MAPAPER is a single-screen, immersive Android wallpaper app. Its architecture must support:

1. **A stateful 3D map surface (MapboxMap)** that continuously receives light-preset updates
   (60-second polling), responds to user landmark selection, and must render at ≥55 FPS idle.
2. **14 real-time AGSL shaders** applied as `RenderEffect` to the MapView composite — state changes
   must propagate from a UI gesture to a GPU shader within 100ms.
3. **Several overlapping transient surfaces** — landmark panel, search, history, settings — each
   opening as `ModalBottomSheet` over the persistent map without navigating away.
4. **A multi-step Save+Set flow** that hides UI chrome, captures a `PixelCopy`, presents a
   preview/crop screen, then invokes `WallpaperManager` and `MediaStore`.
5. **Local-only data persistence** via DataStore (history, preferences, onboarding) and a bundled
   JSON asset (`landmarks.json`) — zero backend or network state.
6. **Testability** — Stage 7 requires ≥80% unit coverage on business logic; the architecture must
   isolate business logic from Android framework dependencies.

These constraints favour an architecture that provides clear separation between UI state,
business logic, and data access — without adding abstraction overhead that would slow a two-to-three
developer Stage 5 implementation.

---

## Decision

**MAPAPER adopts Clean Architecture with MVVM, Hilt dependency injection, Kotlin Coroutines + StateFlow,
and Jetpack Compose. The app runs in a single Activity (`MainActivity`). `OnboardingActivity` is
the only additional Activity and is used on first launch only.**

### Architecture Layers

```
Presentation Layer   ←  Jetpack Compose composables + ViewModels (MVVM)
        ↓ depends on
Domain Layer         ←  UseCases + Repository interfaces + Domain models
        ↓ depends on
Data Layer           ←  Repository implementations + DataSources (DataStore, AssetManager)
        ↓ depends on
Infrastructure       ←  Mapbox SDK, AGSL engine, PixelCopy, WallpaperManager, Hilt
```

**The dependency rule is strictly top-down. The Domain layer has no Android dependencies — it is
pure Kotlin. The Presentation layer depends on Domain only, never directly on Data.**

### Module Structure

For v1.0 (single-team, fixed Stage 5 timeline), the project uses a **single Gradle module** (`:app`)
containing all four logical layers in separate Kotlin packages:

```
io.dev.mapaper/
├── presentation/     ← Compose screens, ViewModels
│   ├── map/          ← MapScreen, MapViewModel
│   ├── panel/        ← LandmarkPanelSheet, LandmarkPanelViewModel
│   ├── filter/       ← FilterStrip, FilterViewModel
│   ├── history/      ← HistorySheet, HistoryViewModel
│   ├── search/       ← SearchSheet, SearchViewModel
│   ├── save/         ← SaveWallpaperFlow composable
│   ├── settings/     ← SettingsSheet, SettingsViewModel
│   └── onboarding/   ← OnboardingActivity, OnboardingViewModel
├── domain/
│   ├── model/        ← Landmark, Filter, LightPreset, HistoryEntry, etc.
│   ├── repository/   ← LandmarkRepository, HistoryRepository, PreferencesRepository (interfaces)
│   └── usecase/      ← GetLandmarksUseCase, NavigateToLandmarkUseCase, etc.
├── data/
│   ├── source/       ← LandmarkDataSource (AssetManager), HistoryDataStore, PreferencesDataStore
│   └── repository/   ← LandmarkRepositoryImpl, HistoryRepositoryImpl, PreferencesRepositoryImpl
└── di/               ← Hilt modules (@Module / @InstallIn)
```

Multi-module refactoring (`:domain`, `:data`, `:ui`) is deferred to a post-v1.0 ADR if team size
or build-time pressure warrants it.

### MVVM State Management

Each ViewModel exposes a single `StateFlow<XxxUiState>` collected in the Compose tree via
`collectAsStateWithLifecycle()`. State is immutable — updates produce new state objects via `copy()`.

```kotlin
// Pattern for all ViewModels
class MapViewModel @Inject constructor(
    private val navigateToLandmarkUseCase: NavigateToLandmarkUseCase,
    private val applyFilterUseCase: ApplyFilterUseCase,
    private val lightPresetSelector: LightPresetSelector,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()
    // ...
}
```

`MapUiState` (and all `XxxUiState` data classes) are defined in the `presentation` package.
They may reference Domain models directly (Landmark, Filter, LightPreset).

### Hilt Dependency Injection

- `@HiltAndroidApp` on `MahaperApplication`
- `@AndroidEntryPoint` on `MainActivity` and `OnboardingActivity`
- `@HiltViewModel` on all ViewModels
- Constructor injection on all UseCases, Repositories, and DataSources
- `@Singleton` scope for repositories and data sources
- `@ViewModelScoped` for UseCase instances that hold transient state (e.g., `GetRandomLandmarkUseCase`
  which owns the sliding-window state)

### Coroutines + Flow

- ViewModels launch coroutines in `viewModelScope`
- Data operations run on `Dispatchers.IO` via `withContext(Dispatchers.IO)` in repositories
- LightPreset polling uses a `flow { while(true) { emit(selectPreset()); delay(60_000L) } }` cold
  flow collected in `MapViewModel` with `viewModelScope.launch`
- On foreground resume, `MapViewModel` re-evaluates the current preset immediately via
  `Lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED)`

### Navigation

Navigation between surfaces uses Compose `ModalBottomSheet` state hoisting — no `NavController` is
needed for the single-screen use case. The `MainActivity` Compose tree hosts a single root
`MapScreen` composable with `showLandmarkPanel`, `showSearch`, `showHistory`, `showSettings` boolean
state values hoisted to `MapViewModel`'s `MapUiState`. Sheets open/close in response to user
gestures and ViewModel state changes.

The only cross-Activity navigation is the first-launch `OnboardingActivity → MainActivity` transition,
managed via a simple `startActivity(Intent(...))` + `finish()` pattern in `OnboardingActivity`.

---

## Rationale

### Why Clean Architecture

Clean Architecture enforces the dependency rule that keeps business logic (`domain/`) free of
Android framework imports. This is the primary enabler for Stage 7's ≥80% unit test coverage
target: UseCases and Repository interfaces can be tested with pure JUnit + MockK without Robolectric
or instrumented tests. The data layer can be tested with fake repository implementations. Only the
presentation layer requires Compose UI tests.

MAPAPER's domain logic — random landmark selection with a no-repeat window, light preset assignment
from device time, filter application rules, history FIFO eviction — all fit cleanly as UseCase
classes with no Android dependencies.

### Why MVVM over MVI

MVI (Model-View-Intent) adds a unidirectional action/intent dispatch layer that provides strong
guarantees about state derivation in complex apps with many concurrent state mutations. MAPAPER's
state model is straightforward: each screen has a single ViewModel with at most 2–3 concurrent
state-modifying operations. The additional boilerplate of a sealed `Intent` hierarchy per ViewModel
(5–6 ViewModels) does not pay for itself. MVVM with `StateFlow` and immutable `UiState` objects
provides the same correctness guarantees with less ceremony.

### Why Hilt over Manual DI or Koin

Hilt is the Jetpack-recommended DI framework and integrates with `@HiltViewModel` to provide
ViewModel injection without manual ViewModelFactory boilerplate. It generates compile-time DI code
(no runtime reflection), which aligns with MAPAPER's APK size constraint (≤35 MB). Koin is a valid
alternative but uses runtime reflection and has historically produced harder-to-diagnose runtime
errors in larger dependency graphs. Hilt's compile-time validation is the correct tradeoff for a
production project with a Stage 6 architecture review gate.

### Why single-module for v1.0

Multi-module Gradle projects reduce incremental build times in large team environments by enabling
parallel module compilation. For a 2–3 developer Stage 5 team working in a single repository on a
tight timeline, the module scaffolding overhead (BuildSrc/version catalog alignment, inter-module
API surface definitions, `implementation` vs `api` dependency management) costs more time than it
saves. The single-module layout with strict package boundaries provides equivalent logical
separation, and the package structure is designed for clean extraction into modules post-v1.0 if
needed.

### Why `ModalBottomSheet` over `NavController` for panels

The R5 requirement is a single-Activity immersive experience where the map is always visible as the
background. Using `NavController` with screen-level destinations would cause the `MapboxMap`
composable to enter the Compose tree on navigation and be re-initialized on back navigation —
introducing a visible loading flash inconsistent with the Cartographic Luxe premium feel. The
`ModalBottomSheet` pattern keeps `MapboxMap` permanently in the composition; panels slide over it
without disrupting the map lifecycle.

---

## Alternatives Considered

### MVI (Model-View-Intent) — Redux-style

**Rejected.** The unidirectional intent-dispatch overhead is not warranted for MAPAPER's complexity
level. MVVM with immutable `StateFlow` provides equivalent correctness guarantees. MVI would add
~200–300 lines of boilerplate per ViewModel with no measurable benefit given the app's state model.

### Koin (service-locator DI)

**Rejected.** Koin's runtime resolution means errors surface at runtime rather than compile time.
Hilt's compile-time code generation is the correct choice for a production project with an
architecture review gate. Hilt's Android Jetpack integration (`@HiltViewModel`) also eliminates
significant boilerplate.

### Multi-module at v1.0

**Rejected for v1.0.** Module boundaries enforced via package conventions provide equivalent logical
separation at lower toolchain complexity cost. Multi-module extraction is captured as a post-v1.0
option in §Implementation Notes.

### Multi-Activity navigation (separate Activities per screen)

**Rejected.** Violates the R5 requirement for a single-Activity immersive UI/UX. Multiple
Activities would require Activity launch animations that break the fullscreen map continuity.

### RxJava for reactive streams

**Rejected.** Kotlin Coroutines + Flow is the current Android Jetpack standard for reactive
programming, fully supported by Compose via `collectAsStateWithLifecycle()`. RxJava adds APK size
(~400 KB), a separate concurrency model, and is in maintenance mode for Android.

---

## Consequences

### Positive

- Domain layer is 100% pure Kotlin — no Android framework imports — maximising unit test coverage
- Hilt compile-time DI eliminates runtime injection errors; integrates seamlessly with `@HiltViewModel`
- `StateFlow` + immutable `UiState` enables Compose to use `collectAsStateWithLifecycle()` with
  lifecycle-aware collection — prevents leaks on backgrounding
- Single-module layout minimises build configuration overhead at Stage 5 start
- `ModalBottomSheet` navigation preserves `MapboxMap` lifecycle across all panel open/close operations
- Architecture is production-standard Android — familiar to any Android engineer joining at Stage 5

### Negative / Trade-offs

- **Single-module build times:** As the codebase grows post-v1.0, full recompilation on class
  changes becomes slower. This is acceptable for v1.0 scope (estimated ~15K LOC) and documented
  as a post-v1.0 refactor trigger.
- **`ModalBottomSheet` state complexity:** Hoisting multiple `show*` boolean flags through
  `MapUiState` can become unwieldy if surfaces multiply post-v1.0. A `BottomSheetManager` abstraction
  is recommended if >6 distinct sheet surfaces are added.
- **No NavController:** If a genuinely separate screen (e.g., a full-screen crop editor) is added
  post-v1.0, the navigation model must be revisited. The current design assumes all surfaces overlay
  the persistent map.

---

## Implementation Notes

For Stage 5 Android Lead:

1. **LightPresetSelector implementation:**

   ```kotlin
   class LightPresetSelector @Inject constructor() {
       fun selectPreset(localTime: LocalTime = LocalTime.now(ZoneId.systemDefault())): LightPreset =
           when (localTime.hour) {
               in 5..6   -> LightPreset.DAWN
               in 7..17  -> LightPreset.DAY
               in 18..19 -> LightPreset.DUSK
               else      -> LightPreset.NIGHT
           }
   }
   ```

2. **Random landmark no-repeat window (N=60):** `GetRandomLandmarkUseCase` maintains a
   `MutableList<String>` sliding window of recently-shown landmark IDs, `@ViewModelScoped`.
   On each call, pick a random landmark whose ID is not in the window; add it to the window;
   if window size exceeds 60, remove the oldest entry. If the full pool is exhausted before
   the window rolls, reset the window.

3. **History FIFO eviction (200-entry cap, PRD NFR-DATA-01):**
   `HistoryRepositoryImpl` reads the current list from DataStore on each `addEntry()` call,
   prepends the new entry, truncates to 200 entries, and writes back atomically via
   `DataStore.updateData { }`.

4. **AGSL shader fallback:**

   ```kotlin
   fun applyFilter(filter: Filter): RenderEffect? = try {
       val shader = RuntimeShader(filter.glsl)
       RenderEffect.createShaderEffect(shader)
   } catch (e: Exception) {
       null  // Original / identity — no crash, no dialog
   }
   ```

5. **Compose lifecycle-aware collection pattern:**

   ```kotlin
   val uiState by viewModel.uiState.collectAsStateWithLifecycle()
   ```

   Use `collectAsStateWithLifecycle()` (not `collectAsState()`) in all composables to prevent
   coroutine collection when the app is backgrounded.

6. **Multi-module extraction (post-v1.0):** When extracting modules, expose only interfaces at the
   `:domain` module boundary. `:data` and `:ui` modules depend on `:domain`. `:app` coordinates
   Hilt module installation. The existing package structure maps 1:1 to this future module layout.

---

## Immutability Note

This ADR is locked on CEO gate approval at Stage 3. Any change to the decisions herein after CEO
approval requires a new ADR and a full Stage 3 re-entry (Technology Decision Lock — pipeline rule
§9 Rule 5).

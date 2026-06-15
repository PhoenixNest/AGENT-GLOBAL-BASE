# MAPAPER — Stage 7 Automated Testing Implementation Plan

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App  
**Stage:** 7 — Automated Testing  
**Document Type:** Stage 7 Implementation Plan  
**Version:** 1.0 — DRAFT (awaiting CEO + Client approval)  
**Authors:** CTO Dr. Kenji Nakamura · Test Lead Priscilla Oduya · VP Quality Aisha Patel  
**Date:** 2026-06-16  
**Branch:** `company/dev/mapaper`  
**Pipeline:** Mobile Development Pipeline — Track A FULL (Android-only)

---

## 1. Stage Context

### 1.1 Entry State

Stage 6 — Architecture & Conformance Review was closed on 2026-06-15 with full C-suite panel
sign-off (CPO · CDO · CTO · CIO · CSO). Client approved Stage 6 completion on 2026-06-16.
The project enters Stage 7 with the following baseline:

| Item                  | Value                                                                         |
| :-------------------- | :---------------------------------------------------------------------------- |
| HEAD commit           | `2be1f82` on `company/dev/mapaper`                                            |
| Build status          | `assembleDebug` BUILD SUCCESSFUL — verified post-Phase 6D (no code changes)   |
| Existing unit tests   | 59 total: 24 `:domain` + 35 `:presentation`                                   |
| Existing androidTests | 5: WallpaperManager, MediaStore, TutorialSeenFlag, OnboardingFlow, FlagSecure |
| Open defects          | 1 — ARCH-P3-002 (manual TTF deletion — pre-Stage-7 user action)               |
| Technology lock       | ACTIVE — ADR-001–ADR-009 + TSD v1.0 locked since Stage 3 (2026-06-06)         |

### 1.2 Pre-Stage-7 Required Action

**ARCH-P3-002 (User Action Required):** Before Phase 7B begins, the user must manually delete:

- `presentation/src/main/res/font/google_product_sans.ttf`
- `presentation/src/main/res/font/google_sans_display_regular.ttf`

These files were flagged in Stage 6 post-gate validation. Agent permission restrictions
prevent automated deletion. Failure to remove them before the test run does not block Phase 7A
(plan) but will produce lint warnings during Phase 7B test compilation.

### 1.3 Responsible Personnel

| Role                       | Person             | Stage 7 Responsibility                              |
| :------------------------- | :----------------- | :-------------------------------------------------- |
| CTO (responsible producer) | Dr. Kenji Nakamura | Overall Stage 7 ownership, gate sign-off            |
| Test Lead                  | Priscilla Oduya    | Test execution owner, Test Results Report author    |
| VP Quality                 | Aisha Patel        | Coverage gate enforcement, gate sign-off            |
| Android Chapter Lead       | Kofi Asante-Mensah | Integration merge, build verification               |
| Engineer 1                 | (R&D)              | Agent-1: domain unit test suite expansion           |
| Engineer 2                 | (R&D)              | Agent-2: data module unit tests + integration tests |
| Engineer 3                 | (R&D)              | Agent-3: SaveViewModel + OnboardingViewModel tests  |
| Engineer 4                 | (R&D)              | Agent-4: Compose UI test suite (androidTest)        |
| VP Mobile (coordinator)    | Marcus Andersson   | Stage 7 coordination, branch management             |

### 1.4 Reference Documents

| Document                         | Path                                                        |
| :------------------------------- | :---------------------------------------------------------- |
| Test Architecture Document (TAD) | `stage-4-implementation-plan/TEST-ARCHITECTURE-DOCUMENT.md` |
| Requirements Traceability Matrix | `stage-4-implementation-plan/RTM.md`                        |
| IDS v1.1                         | `stage-2-prototype-ids/IDS.md`                              |
| Stage 6 Defect Report            | `stage-6-code-review/DEFECT-REPORT.md`                      |
| Stage 6 Gate Checkpoint          | `monitoring/checkpoints/stage6-gate-approved.json`          |
| Pipeline Specification (Stage 7) | `company/pipeline/mobile-development/pipeline.md` §Stage 7  |

---

## 2. Stage 7 Scope

### 2.1 What Stage 7 Produces

Stage 7 delivers the **Automated Test Suite** (new test files) and the **Test Results Report**
(execution evidence). Per the pipeline specification, the responsible producer is the CTO, who
designates R&D personnel to develop test cases and execute automated tests targeting a 100% pass
rate.

### 2.2 What is In Scope

Stage 7 — Android-only (Track A FULL). No iOS, KMP, or Flutter scope applies.

| Category                     | In Scope                                                                                                           |
| :--------------------------- | :----------------------------------------------------------------------------------------------------------------- |
| Unit tests — `:domain`       | All missing use case and service tests to reach ≥80% coverage (100% on critical paths)                             |
| Unit tests — `:data`         | `LandmarkRepositoryImpl`, `FilterRepositoryImpl`, `HistoryRepositoryImpl` (FIFO 200→201), `SettingsRepositoryImpl` |
| Unit tests — `:presentation` | `SaveViewModel`, `OnboardingViewModel` (currently absent); gap-fill on existing VMs                                |
| Integration tests            | `LandmarkDataSource` → `LandmarkRepository` JSON parsing pipeline; DataStore FIFO eviction                         |
| Compose UI tests             | All screens and sheets per TAD §2.3 (androidTest on emulator)                                                      |
| Security-critical paths      | 100% coverage: FIFO eviction, random no-repeat window, token handling                                              |
| Build verification           | `assembleDebug` + `testDebugUnitTest` + `connectedDebugAndroidTest` must all pass                                  |

### 2.3 What is Out of Scope at Stage 7

| Item                   | Reason                                                                          |
| :--------------------- | :------------------------------------------------------------------------------ |
| E2E Maestro flows      | Maestro not installed in current environment — deferred to TAD §2.4 pre-release |
| DAST (OWASP ZAP)       | Scheduled at Stage 8 / pre-release RC per TAD §4                                |
| Penetration test       | Manual, scheduled pre-release per TAD §4                                        |
| Performance benchmarks | Firebase Test Lab required; deferred to nightly CI per TAD §5                   |
| iOS testing            | MAPAPER is Android-only (ADR-001)                                               |

---

## 3. Test Gap Analysis (Phase 7A Findings)

### 3.1 Current Coverage — `:domain` Module (24 tests, 6 files)

| File (existing)                            | Status  | TAD Requirement Met?                                |
| :----------------------------------------- | :------ | :-------------------------------------------------- |
| `LightPresetSelectorTest.kt`               | ✅ Done | Yes — 11 assertions, all preset transitions covered |
| `AddHistoryEntryUseCaseTest.kt`            | ✅ Done | Partial — delegates only; no FIFO path              |
| `GetLandmarksUseCaseTest.kt`               | ✅ Done | Yes                                                 |
| `GetRandomLandmarkUseCaseTest.kt`          | ✅ Done | Yes — sliding-window invariant                      |
| `SearchLandmarksUseCaseTest.kt`            | ✅ Done | Yes                                                 |
| `ScheduleLightPresetPollingUseCaseTest.kt` | ✅ Done | Yes — Turbine + advanceTimeBy                       |

**Missing `:domain` test files (17 use cases untested):**

| New Test File (to create)                     | Tests | Priority |
| :-------------------------------------------- | :---- | :------- |
| `GetFeaturedLandmarksUseCaseTest.kt`          | 2     | Medium   |
| `GetLandmarkByIdUseCaseTest.kt`               | 3     | Medium   |
| `GetOnboardingLandmarksUseCaseUseCaseTest.kt` | 2     | Medium   |
| `GetActiveFilterUseCaseTest.kt`               | 2     | Medium   |
| `SetActiveFilterUseCaseTest.kt`               | 2     | Medium   |
| `GetHistoryUseCaseTest.kt`                    | 2     | Medium   |
| `ClearHistoryUseCaseTest.kt`                  | 2     | Medium   |
| `GetTelemetryConsentUseCaseTest.kt`           | 2     | Medium   |
| `SetTelemetryConsentUseCaseTest.kt`           | 2     | Medium   |
| `IsOnboardingCompletedUseCaseTest.kt`         | 2     | Medium   |
| `SetOnboardingCompletedUseCaseTest.kt`        | 2     | Medium   |
| `IsTutorialSeenUseCaseTest.kt`                | 2     | Medium   |
| `SetTutorialSeenUseCaseTest.kt`               | 2     | Medium   |
| `GetActiveLightPresetUseCaseTest.kt`          | 2     | Medium   |
| `SetLightPresetUseCaseTest.kt`                | 2     | Medium   |
| `SaveWallpaperUseCaseTest.kt`                 | 3     | High     |
| `SetWallpaperUseCaseTest.kt`                  | 3     | High     |

**Estimated new `:domain` test count: ~37 additional tests**

### 3.2 Current Coverage — `:data` Module (0 test files)

The `:data` module has no test suite. All four repository implementations and the JSON data
source are untested. These represent the `≥80%` coverage gap identified in TAD §1.2.

| New Test File (to create)              | Tests | Priority                                                            |
| :------------------------------------- | :---- | :------------------------------------------------------------------ |
| `LandmarkRepositoryImplTest.kt`        | 5     | High                                                                |
| `FilterRepositoryImplTest.kt`          | 4     | High                                                                |
| `HistoryRepositoryImplTest.kt`         | 6     | **Critical** (FIFO 200/201 boundary is a 100%-coverage requirement) |
| `SettingsRepositoryImplTest.kt`        | 6     | High                                                                |
| `LandmarkDataSourceIntegrationTest.kt` | 3     | High (real JSON parse)                                              |

**Estimated new `:data` test count: ~24 tests**

**Approach:** Use MockK to mock `DataStore<Preferences>` and capture `edit { }` transform lambdas
via `CapturingSlot`. Use `coEvery { store.edit(captureLambda()) } coAnswers { ... }` pattern to
exercise real serialization logic without Android runtime. For `LandmarkDataSourceIntegrationTest`,
run as `androidTest` on the emulator to access real `AssetManager` and the production
`landmarks.json` asset — this tests the complete JSON parse pipeline on the real device.

**Rationale for not adding Robolectric:** The TAD mentions Robolectric as an option for `:data`
tests but does not mandate it. Adding Robolectric introduces a new dependency class (not in
`libs.versions.toml`) and requires `testOptions { unitTests.isIncludeAndroidResources = true }`
in the `data/build.gradle.kts`. The `LandmarkDataSourceIntegrationTest` is better served as an
`androidTest` against the real emulator (which the client has approved), and all other data
layer tests are achievable via MockK alone. This decision does not alter any Stage 3-locked
technology (test frameworks are not ADR-locked). It is recorded here for CTO + VP Quality review.

### 3.3 Current Coverage — `:presentation` Module (35 tests, 4 files)

| File (existing)                 | Tests | Gap                                                     |
| :------------------------------ | :---- | :------------------------------------------------------ |
| `MapViewModelTest.kt`           | 12    | Missing: `navigateToLandmarkById()`, tutorial auto-show |
| `FilterViewModelTest.kt`        | ~8    | None identified                                         |
| `LandmarkPanelViewModelTest.kt` | ~8    | None identified                                         |
| `SettingsViewModelTest.kt`      | ~7    | None identified                                         |

**Missing `:presentation` test files:**

| New Test File (to create)    | Tests | Priority |
| :--------------------------- | :---- | :------- |
| `SaveViewModelTest.kt`       | 6     | High     |
| `OnboardingViewModelTest.kt` | 5     | High     |

**MapViewModelTest gap-fill additions (in existing file):**

| Additional Test Case                          | Covers                     |
| :-------------------------------------------- | :------------------------- |
| `navigateToLandmarkById finds and navigates`  | `navigateToLandmarkById()` |
| `showTutorial sets isTutorialVisible to true` | Tutorial state             |
| `dismissTutorial marks tutorial as seen`      | `setTutorialSeenUseCase`   |

**Estimated new `:presentation` test count: ~14 additional tests**

### 3.4 Compose UI Tests (androidTest — currently 5 tests, 5 files in `:app`)

The existing 5 androidTests (`FlagSecureTest`, `WallpaperManagerTest`, `MediaStoreWriteTest`,
`TutorialSeenFlagTest`, `OnboardingFlowTest`) cover security and platform integration. No
Compose UI tests exist for the main screens. TAD §2.3 requires all screens and sheets covered.

**New Compose UI test files (all in `:presentation/src/androidTest/`):**

| New Test File                      | Scope                                                                | Tests |
| :--------------------------------- | :------------------------------------------------------------------- | :---- |
| `FilterStripComposeTest.kt`        | 14 filters rendered, active chip highlighted, chip tap updates state | 4     |
| `LandmarkPanelSheetComposeTest.kt` | Sheet open on tap, sections render, navigate CTA fires correctly     | 3     |
| `SearchSheetComposeTest.kt`        | Open on FAB, type query, results list populated                      | 3     |
| `HistorySheetComposeTest.kt`       | Entries render, tap entry triggers camera fly-to state               | 2     |
| `SettingsSheetComposeTest.kt`      | Telemetry toggle changes state, toggle persists across close/reopen  | 2     |
| `OnboardingScreensComposeTest.kt`  | Screen 1→2→3 navigation, skip button, hero selection on screen 3     | 4     |

**Estimated new Compose UI test count: ~18 tests**

### 3.5 Summary of Gap Closure

| Module                                   | Existing Tests | New Tests (planned) | Total After Stage 7 |
| :--------------------------------------- | :------------- | :------------------ | :------------------ |
| `:domain` unit                           | 24             | ~37                 | ~61                 |
| `:data` unit                             | 0              | ~21                 | ~21                 |
| `:data` integration (androidTest)        | 0              | ~3                  | ~3                  |
| `:presentation` unit                     | 35             | ~14                 | ~49                 |
| `:app` androidTest                       | 5              | 0                   | 5                   |
| `:presentation` Compose UI (androidTest) | 0              | ~18                 | ~18                 |
| **Total**                                | **64**         | **~93**             | **~157**            |

---

## 4. CC-00 Engineering Integration (Dr. Elias Vance's Framework)

Stage 7 applies CC-00 multi-agent engineering patterns across all phases. This section
documents how each CC-00 layer (Layers 1–5 + ASE) is integrated:

### 4.1 Layer 1 — Prompt Engineering

Each agent receives a scoped prompt containing: (a) exact target file paths, (b) the precise
test cases to implement with expected inputs and assertions, (c) existing code to read before
writing, (d) import conventions from existing test files to maintain consistency. Prompts are
structured using the Result-Oriented pattern from CC-00 — the agent is told what `result:`
the test must prove, not how to implement the test infrastructure.

### 4.2 Layer 2 — Context Engineering (4-Slot Assembly)

Each agent's context window is assembled with: **System context** (this plan + TAD §2.x
for the agent's assigned layer), **User context** (the specific gap list and priority), **Agent
memory** (existing test files to read before writing), **Tool state** (current build.gradle.kts
for the module, repository interface to mock). Context budget per agent: ≤60,000 tokens.
Agents do not receive the full codebase — only the files directly relevant to their test scope.

### 4.3 Layer 3 — Harness Engineering (Error Boundaries)

All test coroutine contexts use `UnconfinedTestDispatcher` with `Dispatchers.setMain()` /
`resetMain()` in `@BeforeEach` / `@AfterEach`. Mock initialization failures are caught by
MockK's `mockk(relaxed = true)` pattern for pure delegation tests, and explicit `coEvery`
stubs for behavior verification tests. Test timeout: JUnit 5 `@Test(timeout = 5000)` on
all coroutine tests (prevents infinite-poll loops from blocking CI).

### 4.4 Layer 4 — Context Engineering / RAG

The `LandmarkDataSourceIntegrationTest` uses the **real** production `landmarks.json` (350
entries) as the data source — no stub or sample. This validates the full retrieval pipeline
(AssetManager → JSON parser → domain model list) against production data, satisfying TAD §8's
requirement that integration tests must parse the real file, not a stub.

### 4.5 Layer 5 — Multi-Agent Engineering (FORK_JOIN Swarm)

Phase 7B employs a FORK_JOIN topology: 4 worker agents execute in parallel (each in an isolated
git worktree), then Kofi (Integration Agent) merges all 4 branches sequentially with conflict
resolution. The swarm lifecycle follows the 5-phase worktree protocol from
`core-component-00/multi-agent-engineering/fundamentals/git-worktree-orchestration.md`:
Provision → Execute → Integrate → Resolve → Clean up.

### 4.6 ASE Governance

All test code is governed by ASE compliance requirements:

- **Context Isolation**: Each test instantiates fresh mocks in `@BeforeEach`; no shared mutable state between tests.
- **Determinism**: Random-number-dependent tests (e.g., `GetRandomLandmarkUseCase` window) use fixed seed or explicit assertion of statistical properties over a controlled input set.
- **Observable Outputs**: Tests assert on `StateFlow.value` (not internal fields), `Flow` emissions via Turbine, and `coVerify` call patterns — testable contracts, not implementation details.

---

## 5. Phase Plan

### Phase 7A — Deep Scan & Gap Confirmation (Serial, No Worktree)

**Owner:** CTO Dr. Kenji Nakamura + Test Lead Priscilla Oduya  
**Duration:** 1 session  
**Branch:** `company/dev/mapaper` directly

**Tasks:**

| ID    | Task                                                                                                               | Owner     |
| :---- | :----------------------------------------------------------------------------------------------------------------- | :-------- |
| 7A-01 | Read all existing test files; confirm current test count against §3 gap analysis                                   | Test Lead |
| 7A-02 | Run `./gradlew :domain:test` — confirm 24 tests pass on current HEAD                                               | Kofi      |
| 7A-03 | Run `./gradlew :presentation:testDebugUnitTest` — confirm 35 tests pass                                            | Kofi      |
| 7A-04 | Read all production source files for modules assigned to each Phase 7B agent — confirm interface contracts         | Test Lead |
| 7A-05 | Identify any new Gradle dependencies required (add to `libs.versions.toml` and module build files before Phase 7B) | CTO       |
| 7A-06 | Confirm emulator availability for androidTest runs                                                                 | Kofi      |
| 7A-07 | Update `monitoring/progress.md` and create `monitoring/sessions/session-20260616-STAGE7-START.md`                  | CTO       |

**Phase 7A Exit Criteria:**

- [ ] All existing tests verified passing on current HEAD
- [ ] Gap analysis confirmed (numbers match §3)
- [ ] Gradle dependency additions confirmed (no new deps required beyond what §6.1 specifies)
- [ ] Emulator confirmed available

---

### Phase 7B — Test Implementation (4-Agent Parallel Swarm)

**Owner:** CTO Dr. Kenji Nakamura (swarm supervisor)  
**Duration:** 1–2 sessions  
**Topology:** FORK_JOIN — 4 worker agents in parallel, 1 integration agent (Kofi) after

#### Git Worktree Strategy

| Agent   | Branch                               | Worktree Path               |
| :------ | :----------------------------------- | :-------------------------- |
| Agent-1 | `stage7/agent/eng1/domain-tests`     | `../mapaper-stage7-domain`  |
| Agent-2 | `stage7/agent/eng2/data-tests`       | `../mapaper-stage7-data`    |
| Agent-3 | `stage7/agent/eng3/vm-tests`         | `../mapaper-stage7-vm`      |
| Agent-4 | `stage7/agent/eng4/compose-ui-tests` | `../mapaper-stage7-compose` |

**Provision command template (PowerShell):**

```powershell
git worktree add "..\mapaper-stage7-domain" -b "stage7/agent/eng1/domain-tests"
git worktree add "..\mapaper-stage7-data" -b "stage7/agent/eng2/data-tests"
git worktree add "..\mapaper-stage7-vm" -b "stage7/agent/eng3/vm-tests"
git worktree add "..\mapaper-stage7-compose" -b "stage7/agent/eng4/compose-ui-tests"
```

**Commit subject format (AGENTS.md §8.5):**

```
agent/<name>: <verb-phrase in imperative mood>

- <discrete change 1>
- <discrete change 2>
- <discrete change 3>
```

#### Agent-1 Assignment: Domain Unit Tests

**Agent ID:** eng1  
**Branch:** `stage7/agent/eng1/domain-tests`  
**Module:** `:domain`  
**Files to read before writing:** All existing test files in `domain/src/test/`, all use case
source files in `domain/src/main/kotlin/io/dev/mapaper/domain/usecase/`

**Files to create:**

```
domain/src/test/kotlin/io/dev/mapaper/domain/usecase/
├── landmark/
│   ├── GetFeaturedLandmarksUseCaseTest.kt     (2 tests)
│   ├── GetLandmarkByIdUseCaseTest.kt           (3 tests)
│   └── GetOnboardingLandmarksUseCaseTest.kt    (2 tests)
├── filter/
│   ├── GetActiveFilterUseCaseTest.kt           (2 tests)
│   └── SetActiveFilterUseCaseTest.kt           (2 tests)
├── history/
│   ├── GetHistoryUseCaseTest.kt                (2 tests)
│   └── ClearHistoryUseCaseTest.kt              (2 tests)
├── wallpaper/
│   ├── GetTelemetryConsentUseCaseTest.kt       (2 tests)
│   ├── SetTelemetryConsentUseCaseTest.kt       (2 tests)
│   ├── SaveWallpaperUseCaseTest.kt             (3 tests)
│   └── SetWallpaperUseCaseTest.kt              (3 tests)
├── settings/
│   ├── IsOnboardingCompletedUseCaseTest.kt     (2 tests)
│   ├── SetOnboardingCompletedUseCaseTest.kt    (2 tests)
│   ├── IsTutorialSeenUseCaseTest.kt            (2 tests)
│   └── SetTutorialSeenUseCaseTest.kt           (2 tests)
└── lightpreset/
    ├── GetActiveLightPresetUseCaseTest.kt      (2 tests)
    └── SetLightPresetUseCaseTest.kt            (2 tests)
```

**Files to modify:**

```
domain/src/test/kotlin/io/dev/mapaper/domain/usecase/history/
└── AddHistoryEntryUseCaseTest.kt  (add FIFO boundary tests — 3 new test cases)
```

**Test pattern for all delegate use cases** (e.g., `GetHistoryUseCaseTest`):

```kotlin
// Pattern: use case delegates to repository; verify call is forwarded correctly.
// Use mockk(relaxed = true) for repository; coVerify that the correct method was called.
```

**Test pattern for `SaveWallpaperUseCase`** (wraps `WallpaperRepository.save()`):

```kotlin
// Pattern: mock WallpaperRepository; stub save() to return WallpaperResult.Success;
// verify use case returns the same result. Also test WallpaperResult.Failure propagation.
```

**Commit message:** `agent/eng1: add missing domain use case unit tests (37 new tests)`

#### Agent-2 Assignment: Data Module Unit Tests + Integration Test

**Agent ID:** eng2  
**Branch:** `stage7/agent/eng2/data-tests`  
**Modules:** `:data` (unit + androidTest)  
**Files to read before writing:** All 4 repository implementations + `LandmarkJsonDataSource.kt`,
`DataModule.kt`, `AgslShaderSources.kt`, `FilterShaderCache.kt`, existing `domain/model/` files

**Gradle dependency to add (in this agent's branch):**

In `data/build.gradle.kts`, add the `JUnit 5 Platform launcher` runtime dependency:

```kotlin
testRuntimeOnly(libs.test.junit5.launcher)
```

This is already present in `:domain` and `:presentation` build files; `:data` is missing it.

**Files to create:**

```
data/src/test/java/io/dev/mapaper/data/repository/
├── LandmarkRepositoryImplTest.kt      (5 tests)
├── FilterRepositoryImplTest.kt        (4 tests)
├── HistoryRepositoryImplTest.kt       (6 tests)  ← CRITICAL: FIFO 200/201 boundary
└── SettingsRepositoryImplTest.kt      (6 tests)

data/src/androidTest/java/io/dev/mapaper/data/source/
└── LandmarkDataSourceIntegrationTest.kt  (3 tests)
```

**Test specification — `HistoryRepositoryImplTest` (100%-coverage requirement):**

| Test Name                                             | Assertion                                                   |
| :---------------------------------------------------- | :---------------------------------------------------------- |
| `addEntry stores entry and returns it via getHistory` | Single entry added → `getHistory()` emits list of size 1    |
| `addEntry preserves newest-first ordering`            | Add A then B → `getHistory()` emits `[B, A]`                |
| `addEntry at 200 entries does not evict`              | 200 entries → list size remains 200; oldest entry present   |
| `addEntry at 201 entries evicts oldest`               | 201 entries → list size is 200; entry added first is absent |
| `clearHistory removes all entries`                    | Add 3, clear → `getHistory()` emits empty list              |
| `getHistory returns empty list when store is empty`   | Fresh store → `getHistory()` emits empty list               |

**MockK approach for `DataStore<Preferences>` in unit tests:**

```kotlin
// Create an in-memory fake DataStore using the DataStore testing API or
// mock DataStore with a MutablePreferences capture that executes the edit lambda.
// Pattern: Use CapturingSlot<suspend (MutablePreferences) -> Unit> to capture
// the transform passed to dataStore.edit { }; execute it against a real
// PreferencesMutable created via preferencesOf() in the test.
// This tests real serialization logic (json.encodeToString / decodeFromString)
// without an Android runtime.
```

**`LandmarkDataSourceIntegrationTest` (androidTest on emulator):**

| Test Name                                      | Assertion                                                    |
| :--------------------------------------------- | :----------------------------------------------------------- |
| `landmarks list contains exactly 350 entries`  | `landmarks.size == 350`                                      |
| `all landmarks have non-null non-empty nameEn` | `landmarks.all { it.nameEn.isNotBlank() }`                   |
| `all landmarks have valid lat and lng bounds`  | `lat in -90.0..90.0`, `lng in -180.0..180.0` for all entries |

**Commit message:** `agent/eng2: add data module unit tests and landmark integration test`

#### Agent-3 Assignment: Missing ViewModel Tests

**Agent ID:** eng3  
**Branch:** `stage7/agent/eng3/vm-tests`  
**Module:** `:presentation`  
**Files to read before writing:** `SaveViewModel.kt`, `OnboardingViewModel.kt`,
`SaveUiState.kt`, `OnboardingUiState.kt`, `MapViewModelTest.kt` (style reference)

**Files to create:**

```
presentation/src/test/java/io/dev/mapaper/presentation/viewmodel/
├── SaveViewModelTest.kt           (6 tests)
└── OnboardingViewModelTest.kt     (5 tests)
```

**Files to modify:**

```
presentation/src/test/java/io/dev/mapaper/presentation/viewmodel/
└── MapViewModelTest.kt  (add 3 test cases: navigateToLandmarkById, showTutorial, dismissTutorial)
```

**Test specification — `SaveViewModelTest`:**

| Test Name                                         | Assertion                                                          |
| :------------------------------------------------ | :----------------------------------------------------------------- |
| `startSave transitions to Saving state`           | `uiState.value is SaveUiState.Saving`                              |
| `cancelSave returns to Idle state`                | After startSave + cancelSave → `uiState.value is SaveUiState.Idle` |
| `saveWallpaper on success transitions to Success` | Stub `saveWallpaperUseCase` success → state is Success             |
| `saveWallpaper on error transitions to Error`     | Stub use case to throw → state is Error                            |
| `setWallpaper delegates to use case`              | Verify `setWallpaperUseCase` called exactly once                   |
| `setWallpaper success resets to Idle`             | After set completes → state back to Idle                           |

**Test specification — `OnboardingViewModelTest`:**

| Test Name                                                 | Assertion                                                 |
| :-------------------------------------------------------- | :-------------------------------------------------------- |
| `initial state is WelcomeScreen`                          | `uiState.value.currentScreen == OnboardingScreen.WELCOME` |
| `nextScreen advances to FeaturesScreen`                   | Call `nextScreen()` → screen becomes FEATURES             |
| `nextScreen from FeaturesScreen advances to PickLandmark` | Two `nextScreen()` calls → PICK_LANDMARK                  |
| `selectLandmark records the selected landmark id`         | Call `selectLandmark("CL-001")` → id stored in state      |
| `completeOnboarding calls setOnboardingCompleted`         | Verify `setOnboardingCompletedUseCase` called once        |

**Commit message:** `agent/eng3: add SaveViewModel and OnboardingViewModel tests; expand MapViewModelTest`

#### Agent-4 Assignment: Compose UI Test Suite

**Agent ID:** eng4  
**Branch:** `stage7/agent/eng4/compose-ui-tests`  
**Module:** `:presentation` (androidTest)  
**Files to read before writing:** `FilterStrip.kt`, `LandmarkPanelSheet.kt`, `SearchSheet.kt`,
`HistorySheet.kt`, `SettingsSheet.kt`, `OnboardingHost.kt`, `FeaturesScreen.kt`,
`PickLandmarkScreen.kt`, `MapScreen.kt` (for tag references), all UI state files

**Files to create:**

```
presentation/src/androidTest/java/io/dev/mapaper/presentation/ui/
├── FilterStripComposeTest.kt           (4 tests)
├── LandmarkPanelSheetComposeTest.kt    (3 tests)
├── SearchSheetComposeTest.kt           (3 tests)
├── HistorySheetComposeTest.kt          (2 tests)
├── SettingsSheetComposeTest.kt         (2 tests)
└── OnboardingScreensComposeTest.kt     (4 tests)
```

**Framework:** `androidx.compose.ui:ui-test-junit4` (already in `presentation/build.gradle.kts`
`androidTestImplementation`), `ComposeTestRule` via `createComposeRule()`.

**Test pattern for all Compose UI tests:**

```kotlin
// Pattern:
// 1. Use createComposeRule() or createAndroidComposeRule<ComponentActivity>()
// 2. Set content with the composable under test + a fake ViewModel (no Hilt in androidTest)
// 3. Use onNodeWithTag("semantic_tag") for reliable node location (add testTag() modifiers
//    to source components where needed — see §6.2 for the testTag additions required)
// 4. performClick() / performTextInput() for interactions
// 5. assert(isDisplayed()), assert(hasText(...)), assertIsSelected() for state assertions
```

**Important:** Compose UI tests require `testTag()` Modifiers to be added to key composables in
production source files. These additions are **non-functional** (testTag only affects testing
infrastructure) and do not alter app behavior. They will be listed in §6.2.

**Test specification — `FilterStripComposeTest`:**

| Test Name                                               | Assertion                                                        |
| :------------------------------------------------------ | :--------------------------------------------------------------- |
| `filter strip renders 14 filter chips`                  | 14 nodes with `testTag("filter_chip_*")`                         |
| `ORIGINAL filter chip is selected by default`           | ORIGINAL chip asserts `isSelected()`                             |
| `tapping a filter chip calls onFilterSelected callback` | Capture callback; verify called with correct `FilterType`        |
| `active filter chip has amber background`               | Selected chip semantic: `hasContentDescription("active_filter")` |

**`testTag` additions required (see §6.2):** `FilterStrip.kt`, `LandmarkPanelSheet.kt`,
`SearchSheet.kt`, `HistorySheet.kt`, `SettingsSheet.kt`, `OnboardingHost.kt`.

**Commit message:** `agent/eng4: add Compose UI test suite (18 tests across 6 screens/sheets)`

---

### Phase 7C — Integration, Build & Test Run

**Owner:** Kofi Asante-Mensah (Android Chapter Lead) · Test Lead Priscilla Oduya  
**Duration:** 1 session  
**Branch:** `company/dev/mapaper`

**Tasks:**

| ID    | Task                                                                                                                                       | Owner      |
| :---- | :----------------------------------------------------------------------------------------------------------------------------------------- | :--------- |
| 7C-01 | Merge `stage7/agent/eng1/domain-tests` → `company/dev/mapaper` (`--no-ff`)                                                                 | Kofi       |
| 7C-02 | Merge `stage7/agent/eng2/data-tests` → `company/dev/mapaper` (`--no-ff`)                                                                   | Kofi       |
| 7C-03 | Merge `stage7/agent/eng3/vm-tests` → `company/dev/mapaper` (`--no-ff`)                                                                     | Kofi       |
| 7C-04 | Merge `stage7/agent/eng4/compose-ui-tests` → `company/dev/mapaper` (`--no-ff`)                                                             | Kofi       |
| 7C-05 | Resolve any merge conflicts; maintain all test code from all branches                                                                      | Kofi       |
| 7C-06 | Run `assembleDebug` — must be `BUILD SUCCESSFUL`                                                                                           | Kofi       |
| 7C-07 | Run `:domain:test` — must pass (≥61 tests)                                                                                                 | Test Lead  |
| 7C-08 | Run `:data:test` — must pass (≥21 tests)                                                                                                   | Test Lead  |
| 7C-09 | Run `:presentation:testDebugUnitTest` — must pass (≥49 tests)                                                                              | Test Lead  |
| 7C-10 | Run `connectedDebugAndroidTest` on emulator — must pass (`LandmarkDataSourceIntegrationTest` + Compose UI tests + existing 5 androidTests) | Test Lead  |
| 7C-11 | If any test fails: classify defect (P0–P3), remediate, re-run regression on affected module                                                | CTO + Kofi |
| 7C-12 | Delete all 4 agent worktrees and branches post-merge (Phase 5 of lifecycle)                                                                | Kofi       |
| 7C-13 | Author `TEST-RESULTS-REPORT.md` — capture all test counts, pass/fail, coverage summary                                                     | Test Lead  |
| 7C-14 | Author `stage7-test-results.json` checkpoint in `monitoring/checkpoints/`                                                                  | Test Lead  |
| 7C-15 | Update `monitoring/progress.md` and session log                                                                                            | CTO        |

**Merge commit format:**

```
[MAPAPER] test(stage-7): merge agent/eng{N}/<task> — <N> new tests passing

- Merged branch stage7/agent/eng{N}/<task> (no-ff)
- <N> new test cases added to :<module>
- All existing <M> tests continue to pass
- Build remains BUILD SUCCESSFUL
```

---

### Phase 7D — Gate Close

**Owner:** CTO Dr. Kenji Nakamura · VP Quality Aisha Patel  
**Duration:** Within same session as 7C

**Tasks:**

| ID    | Task                                                                          | Owner     |
| :---- | :---------------------------------------------------------------------------- | :-------- |
| 7D-01 | VP Quality reviews `TEST-RESULTS-REPORT.md` for coverage completeness         | Aisha     |
| 7D-02 | CTO reviews for TAD §1 compliance (all mandatory test scenarios present)      | Dr. Kenji |
| 7D-03 | Prepare `stage-7-testing/STAGE-7-GATE-SIGN-OFF.md` for User approval          | CTO       |
| 7D-04 | Submit gate package to User — request Stage 7 sign-off                        | CTO       |
| 7D-05 | Upon User approval: update `monitoring/checkpoints/stage7-gate-approved.json` | Test Lead |

---

## 6. Technical Specifications

### 6.1 New Gradle Dependencies

No new external dependencies are required. Only an internal alignment fix:

**`data/build.gradle.kts` — add missing JUnit 5 Platform launcher** (required for AGP 9.x):

```kotlin
testRuntimeOnly(libs.test.junit5.launcher)
```

This aligns `:data` with `:domain` and `:presentation` which already declare it.

**`data/build.gradle.kts` — add JaCoCo plugin** (for coverage reporting):

```kotlin
plugins {
    // ... existing plugins ...
    jacoco
}

tasks.withType<Test> {
    useJUnitPlatform()
    finalizedBy(tasks.named("jacocoTestReport"))
}

tasks.named<JacocoReport>("jacocoTestReport") {
    dependsOn(tasks.withType<Test>())
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}
```

No changes to `libs.versions.toml` are required.

### 6.2 Required `testTag()` Additions to Production Source Files

These are non-functional additions (semantic testing infrastructure only). They do not alter
app behavior, visual appearance, or any Stage 3-locked decision.

Agent-4 is responsible for adding these in the compose-ui-tests branch:

| File                                      | Addition                                         |
| :---------------------------------------- | :----------------------------------------------- |
| `FilterStrip.kt` — each `MapaperChip`     | `.testTag("filter_chip_${filterType.name}")`     |
| `LandmarkPanelSheet.kt` — navigate CTA    | `.testTag("landmark_navigate_cta")`              |
| `SearchSheet.kt` — query text field       | `.testTag("search_query_input")`                 |
| `SearchSheet.kt` — result list            | `.testTag("search_results_list")`                |
| `HistorySheet.kt` — each history row      | `.testTag("history_row_${index}")`               |
| `SettingsSheet.kt` — telemetry toggle     | `.testTag("settings_telemetry_toggle")`          |
| `OnboardingHost.kt` / `FeaturesScreen.kt` | `.testTag("onboarding_next_button")`             |
| `PickLandmarkScreen.kt` — landmark grid   | `.testTag("onboarding_landmark_${landmark.id}")` |

### 6.3 Test Data Specifications

| Data Set                     | Source                                                          | Usage                               |
| :--------------------------- | :-------------------------------------------------------------- | :---------------------------------- |
| Production `landmarks.json`  | `app/src/main/assets/landmarks.json` (350 entries)              | `LandmarkDataSourceIntegrationTest` |
| 5-landmark deterministic set | Hardcoded in test helpers (all fields populated, no nulls)      | All unit tests needing landmarks    |
| 201 `HistoryEntry` set       | Generated in-test via loop with unique `landmarkId` + timestamp | `HistoryRepositoryImplTest` FIFO    |

### 6.4 Test Isolation Requirements (CC-00 ASE — Context Isolation)

- Each test class instantiates fresh mocks in `@BeforeEach`.
- No static mutable state shared between test classes.
- Coroutine `TestDispatcher` is set/reset in `@BeforeEach`/`@AfterEach` on all ViewModel tests.
- `DataStore` mock captures are reset between tests via `clearMocks(...)` or re-instantiation.
- Compose UI tests use `createComposeRule()` (per-test rule) not a shared static rule.

---

## 7. Exit Gate Criteria

All criteria must be satisfied before Stage 7 gate sign-off. P0/P1 criteria are
non-negotiable and cannot be deferred.

### 7.1 Mandatory (P0/P1 — Non-Deferrable)

- [ ] All test cases pass — 100% pass rate (no test failures, no skips)
- [ ] `:domain` JaCoCo coverage ≥80% (lines + branches); FIFO eviction path at 100%
- [ ] `:data` JaCoCo coverage ≥80% (lines + branches); FIFO at 200/201 boundary at 100%
- [ ] `:presentation` JaCoCo coverage ≥80% (lines + branches)
- [ ] Random no-repeat window invariant (60-window) verified — already covered by existing `GetRandomLandmarkUseCaseTest`, confirmed still passing
- [ ] Token path coverage: Mapbox token retrieval path verified not to log or expose the token value in any test assertion or output
- [ ] `LandmarkDataSourceIntegrationTest` passes on emulator — 350 entries, no null names/coords
- [ ] `assembleDebug` BUILD SUCCESSFUL post-merge
- [ ] All 5 existing androidTests continue to pass (regression)
- [ ] All existing 59 unit tests continue to pass (regression)
- [ ] Regression testing complete on all affected modules after any defect fix

### 7.2 User-Reviewable (P2/P3 — User May Defer)

- [ ] ≥90% combined branch coverage across all three modules (aspirational; 80% is the hard floor)
- [ ] Compose UI test semantic coverage: all 6 screens/sheets have at least 2 passing tests each
- [ ] ARCH-P3-002 font files deleted before final androidTest run (removes lint warnings; does not block test compilation)

### 7.3 Gate Artifacts

All of the following must exist before gate close:

- [ ] `stage-7-testing/TEST-RESULTS-REPORT.md` — authored by Test Lead Priscilla Oduya
- [ ] `monitoring/checkpoints/stage7-gate-approved.json` — machine-readable gate checkpoint
- [ ] `monitoring/progress.md` — updated to reflect Stage 7 completion
- [ ] `monitoring/sessions/session-YYYYMMDD-HHMMSS.md` — session audit trail for Stage 7

---

## 8. Risk Register

| ID    | Risk                                                                                                    | Probability | Impact | Mitigation                                                                                                                                    |
| :---- | :------------------------------------------------------------------------------------------------------ | :---------- | :----- | :-------------------------------------------------------------------------------------------------------------------------------------------- |
| R7-01 | `DataStore.edit { }` MockK capture fails on AGP 9.x                                                     | Medium      | P2     | Fall back to in-memory `FakeDataStore` implementation if capture fails                                                                        |
| R7-02 | Compose UI tests require `testTag()` additions that Agent-4 misses                                      | Low         | P2     | Phase 7A review confirms all required tags are listed in §6.2                                                                                 |
| R7-03 | `connectedDebugAndroidTest` emulator unavailable or crashes                                             | Low         | P1     | Retry on fresh emulator cold boot; `LandmarkDataSourceIntegrationTest` can be promoted to `:data:test` with mocked `AssetManager` as fallback |
| R7-04 | Merge conflicts between Agent-3 (MapViewModelTest edits) and Agent-1 (AddHistoryEntryUseCaseTest edits) | Low         | P2     | Both agents write to different files; Agent-1 edits domain; Agent-3 edits presentation — no overlap                                           |
| R7-05 | JaCoCo coverage below 80% on `:data` after unit tests                                                   | Medium      | P1     | `:data` module has 4 implementations; ~21 planned tests should reach ≥80% on each; gap-fill during 7C if needed                               |
| R7-06 | `SaveViewModel` source file has no existing tests; interface may have changed post-Stage-6              | Low         | P2     | Agent-3 reads `SaveViewModel.kt` and `SaveUiState.kt` before writing — any API changes captured at read time                                  |
| R7-07 | Build fails due to Compose BOM `2026.06.00` resolution issue (known — client screenshot Stage 6)        | Low         | P0     | BOM is pinned to `2026.05.00` in `libs.versions.toml`; no version change in this stage                                                        |

---

## 9. Commit Convention Reference

All Stage 7 commits follow the format from AGENTS.md §8.5 and the MAPAPER git commit history:

**Agent commits (during worktree execution):**

```
agent/<name>: <verb-phrase>

- <change 1>
- <change 2>
- <change 3>
```

**Integration merge commits:**

```
[MAPAPER] test(stage-7): merge agent/<name>/<task> — <N> tests added

- Merged branch stage7/agent/<name>/<task> (--no-ff)
- <N> new tests in :<module>
- All existing tests continue to pass
- assembleDebug BUILD SUCCESSFUL
```

**Monitoring / gate commits:**

```
[MAPAPER] docs(stage-7): <short description>

- <change 1>
- <change 2>
```

---

## 10. Monitoring Update Protocol

Per CLAUDE.md §10 and AGENTS.md §8.4, the following monitoring artifacts are updated
at each phase boundary:

| Phase Boundary    | Update Required                                                 |
| :---------------- | :-------------------------------------------------------------- |
| Phase 7A start    | `progress.md` (Stage 7 status → IN PROGRESS), new session log   |
| Phase 7B complete | `progress.md` (swarm summary, test counts per branch)           |
| Phase 7C complete | `progress.md` (full test results), session log                  |
| Stage 7 gate pass | `progress.md` (Stage 7 → COMPLETE), `stage7-gate-approved.json` |

---

## 11. Plan Summary

| Phase | What                                         | Who                     | Duration     | Worktrees  |
| :---- | :------------------------------------------- | :---------------------- | :----------- | :--------- |
| 7A    | Deep scan, gap confirm, emulator check       | CTO + Test Lead         | 1 session    | None       |
| 7B    | Test implementation — 4-agent parallel swarm | 4 Agents (eng1–eng4)    | 1–2 sessions | 4 isolated |
| 7C    | Merge, build, full test run, results report  | Kofi + Test Lead        | 1 session    | Removed    |
| 7D    | Gate close, checkpoint, User sign-off        | CTO + VP Quality + User | Same as 7C   | —          |

**Estimated new test count:** ~93 tests (taking total from 64 → ~157)  
**All tests required to pass:** 100% pass rate  
**Builds required to pass:** `assembleDebug`, `:domain:test`, `:data:test`,
`:presentation:testDebugUnitTest`, `connectedDebugAndroidTest`

---

_Awaiting CEO (Peter Chen) and Client (Party A) approval before Phase 7B execution begins._

_Maintained by: CTO Dr. Kenji Nakamura · Test Lead Priscilla Oduya_  
_Authority: `company/pipeline/mobile-development/pipeline.md` Stage 7 · TAD v1.0 · AGENTS.md §4.4_

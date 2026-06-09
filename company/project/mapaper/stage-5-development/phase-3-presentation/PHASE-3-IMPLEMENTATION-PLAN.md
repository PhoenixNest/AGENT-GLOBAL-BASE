# MAPAPER — Stage 5 Phase 3 Presentation Layer: Implementation Plan

> **Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)  
> **Stage:** 5 — Software Development  
> **Phase:** 3 — Presentation Layer (Weeks 5–7 · 16 Tasks)  
> **Produced by:** CTO Dr. Kenji Nakamura · Android Chapter Lead Kofi Asante-Mensah  
> **Date:** 2026-06-09  
> **Status:** ⏳ SUBMITTED FOR CEO + PARTY A GATE APPROVAL — Development cannot begin until
> approval received

> ⚠️ **TECHNOLOGY DECISION LOCK IS ACTIVE.** All ADRs (ADR-001 through ADR-009) and TSD v1.0 are
> immutable. No stack change is permitted at Stage 5. Any deviation requires a new ADR and full
> Stage 3 re-entry. Reference: `stage-3-architecture/` and `CLAUDE.md §4`.

---

## Table of Contents

1. [Objectives and Success Criteria](#1-objectives-and-success-criteria)
2. [CC-00 Engineering Pattern Integration](#2-cc-00-engineering-pattern-integration)
3. [Multi-Agent Swarm Topology](#3-multi-agent-swarm-topology)
4. [Git Worktree Strategy](#4-git-worktree-strategy)
5. [Phase 3 Task Matrix](#5-phase-3-task-matrix)
6. [Module Directory Structure (Post-Phase 3)](#6-module-directory-structure-post-phase-3)
7. [File Specifications by Agent](#7-file-specifications-by-agent)
   - [7A. Phase 3A — Serial Bootstrap (Kofi)](#7a-phase-3a--serial-bootstrap-kofi-tasks-301304)
   - [7B. Agent-A — MapScreen + Camera + Lighting](#7b-agent-a--mapscreen--camera--lighting-tasks-305-306-307)
   - [7C. Agent-B — FilterStrip + Design System](#7c-agent-b--filterstrip--design-system-tasks-308-314)
   - [7D. Agent-C — Landmark Panels](#7d-agent-c--landmark-panels-tasks-309-310-311)
   - [7E. Agent-D — FAB Stack + Settings + Connectivity](#7e-agent-d--fab-stack--settings--connectivity-tasks-312-313-315)
8. [Integration Protocol (Phase 3C)](#8-integration-protocol-phase-3c)
9. [Interface and Dependency Contract Table](#9-interface-and-dependency-contract-table)
10. [Phase 3 Exit Gate Criteria](#10-phase-3-exit-gate-criteria)
11. [Monitoring Update Plan](#11-monitoring-update-plan)
12. [Risk Register — Phase 3 Specific](#12-risk-register--phase-3-specific)

---

## 1. Objectives and Success Criteria

Phase 3 implements the complete `:presentation` Gradle module — all ViewModels, UiState classes,
Compose screen, UI components, and the Cartographic Luxe v2.0 design system. When Phase 3 exits,
every screen is renderable end-to-end, the FilterStrip is functional with live AGSL shader
application via `RenderEffect`, all four `ModalBottomSheet` panels open and close correctly, and the
mandatory Design Fidelity Checkpoint has passed CDO sign-off.

**Primary Objective:** Produce a fully implemented `:presentation` module (MVVM + Compose, zero
business logic, all domain calls through UseCases injected via Hilt) that satisfies all Phase 3
requirements and achieves ≥ 80% unit-test branch coverage on `:presentation` ViewModels.

### Phase 3 Preconditions (Phase 2 Exit Gate — verified)

| Precondition                                     | Status                  |
| :----------------------------------------------- | :---------------------- |
| Phase 2 `assembleDebug` BUILD SUCCESSFUL         | ✅ Verified (`e63bff4`) |
| All domain models (7 data classes) defined       | ✅ Phase 2A             |
| All 5 repository interfaces defined in `:domain` | ✅ Phase 2A             |
| All 13 UseCases implemented and tested           | ✅ Phase 2B             |
| `LightPresetSelector` service with 60 s polling  | ✅ Phase 2A             |
| `FilterShaderCache` — 14 AGSL shaders compiled   | ✅ Phase 2B-D           |
| `LandmarkJsonDataSource` — 350 entries parsed    | ✅ Phase 2B-C           |
| All DataStore repository impls in `:data`        | ✅ Phase 2B-D           |
| `:domain` JaCoCo branch coverage ≥ 80%           | ✅ Phase 2C             |
| CI pipeline active                               | ✅ Phase 1              |

### Phase 3 Success State

| Gate Item                                                         | Verified By         |
| :---------------------------------------------------------------- | :------------------ |
| `MapViewModel.uiState` emits landmark after `navigateToLandmark`  | ViewModel unit test |
| `FilterViewModel.uiState.selectedFilter` updates on chip tap      | ViewModel unit test |
| `LandmarkPanelViewModel.panelState.featured` non-empty            | ViewModel unit test |
| `SettingsViewModel` telemetry toggle persists via DataStore       | ViewModel unit test |
| `MapScreen` renders without crash on API 33 device                | Kofi device run     |
| FilterStrip — 14 chips in canonical order; chip tap ≤ 100 ms      | Kofi device run     |
| `LandmarkPanelSheet` opens/closes; landmark tap navigates map     | Kofi device run     |
| `SearchSheet` — 300 ms debounce triggers `SearchLandmarksUseCase` | Integration test    |
| `HistorySheet` lists entries; clear action works                  | Kofi device run     |
| `SettingsSheet` — telemetry toggle persists                       | Integration test    |
| FAB stack — amber bronze `#E8A74B`; animated show/hide            | Kofi device run     |
| `ConnectivityOverlay` appears within 5 s on airplane mode         | Kofi device run     |
| Time-of-day lighting: `NIGHT` preset applies to Mapbox Standard   | Kofi device run     |
| Bonheur Royale nameplate; Roboto Mono coords; Google Sans Flex    | CDO design review   |
| `./gradlew :presentation:build` — zero errors                     | CI                  |
| `:presentation` ViewModel branch coverage ≥ 80%                   | JaCoCo CI           |

---

## 2. CC-00 Engineering Pattern Integration

Phase 3 applies all five CC-00 engineering layers (Dr. Elias Vance,
`core-component-00/README.md`) to the `:presentation` module architecture and the swarm execution
strategy.

| Layer                | Phase 3 Application                                                                                                                                                                                                                                                                                                                                                     |
| -------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **L1 — Prompt**      | Each ViewModel is a role-scoped "instruction template." It accepts exactly the UseCases it needs (domain vocabulary) and emits a single typed `UiState` (output contract). No ViewModel cross-injects another ViewModel. The domain layer mediates all data contracts. This mirrors the single-responsibility prompt constraint from L1.                                |
| **L2 — Context**     | `MapUiState`, `PanelUiState`, `FilterUiState`, `HistoryUiState`, `SearchUiState`, and `SettingsUiState` are the **context windows** for each composable. Each composable reads one coherent snapshot, matching the Four-Slot pattern from `context_assembler.py`: system (domain models), episodic (DataStore), working (ViewModel state), procedural (Compose lambda). |
| **L3 — Harness**     | `collectAsStateWithLifecycle()` is the harness boundary — it gates stale state from reaching the composition when the `LifecycleOwner` is stopped, mirroring the timeout recovery pattern in `error_boundary.py`. `LaunchedEffect(lightPreset)` and `DisposableEffect` for `NetworkCallback` implement structured setup/teardown matching the Harness cleanup protocol. |
| **L4 — RAG**         | `FilterShaderCache` (compiled in Phase 2) is the pre-indexed runtime retrieval store. `FilterViewModel` retrieves shaders by `FilterType` key — exactly the document-retrieval index pattern from the RAG module. The shader cache is the "index"; `FilterType` is the "query key"; the returned `RuntimeShader` is the "retrieved artifact."                           |
| **L5 — Multi-Agent** | Phase 3B runs as a four-agent parallel swarm with git worktree isolation, coordinated by the Phase 3C Integration Agent, implementing the swarm topology from `swarm_orchestrator.py`. Phase 3A output (ViewModels + UiState + theme) is the shared context baseline passed to all Phase 3B agents, matching the Scoped tier of `handoff_packet.py`.                    |

Reference path for all cited patterns: `core-component-00/`

---

## 3. Multi-Agent Swarm Topology

Phase 3 uses the same 3-phase swarm pattern proven in Phase 1 and Phase 2. The serial dependency is
absolute: all Phase 3B composable agents need the ViewModel and UiState type signatures from Phase
3A to compile. No Phase 3B agent may start before Phase 3A is committed to `company/dev/mapaper`.

```
Phase 3A — Serial (Kofi) ─────────────────────────── ~2–3 hours
  Tasks 3.01 – 3.04 + theme typography extension
  Branch: company/dev/mapaper (direct commit — no worktree)
  Output: 4 ViewModels, 6 UiState data classes,
          Type.kt (Cartographic Luxe typography),
          Color.kt (extracted tokens),
          MapaperTheme.kt (typography wired in)

           ↓  (Phase 3A commit is the swarm base — all Phase 3B
               agents branch from this commit)

Phase 3B — Parallel Swarm (4 worktrees) ─────────── ~6–8 hours
  ┌────────────────────────────────────────────────────────────────┐
  │  Agent-A (Kofi + Eng 1)           Agent-B (Eng 2 + Eng 6)     │
  │  Tasks 3.05, 3.06, 3.07            Tasks 3.08, 3.14           │
  │  Worktree: mapaper-p3-map-screen   Worktree: mapaper-p3-filter │
  │  Files: screen/, component/map/    Files: component/filter/,   │
  │         LightingEffect.kt                 font resources        │
  │                                                                 │
  │  Agent-C (Eng 3 + Eng 4)           Agent-D (Eng 5 + Eng 6*)   │
  │  Tasks 3.09, 3.10, 3.11            Tasks 3.12, 3.13, 3.15     │
  │  Worktree: mapaper-p3-panels       Worktree: mapaper-p3-fab    │
  │  Files: component/panel/           Files: component/fab/,      │
  │         (3 bottom sheets)                 component/settings/,  │
  │                                           component/connectivity/│
  └────────────────────────────────────────────────────────────────┘
  * Eng 6 delivers Task 3.14 font XML in Agent-B worktree and
    Task 3.15 connectivity in Agent-D worktree. The two files are
    in non-overlapping directories — zero merge conflict.

           ↓  (4 branches merge cleanly into company/dev/mapaper)

Phase 3C — Integration + Tests (Kofi + Eng 1) ───── ~4–6 hours
  Task 3.16 — ViewModel unit tests (MockK + Turbine)
  MainActivity.kt update: wire MapScreen()
  presentation/build.gradle.kts: add JaCoCo block
  Merge: all 4 Phase 3B branches → company/dev/mapaper
  Verify: ./gradlew :presentation:test
  Verify: JaCoCo ≥ 80% ViewModel branch coverage
  Design Fidelity Checkpoint with CDO Yuki Tanaka-Chen
  Phase 3 exit gate check → final commit → monitoring update
```

**Why Phase 3B merges conflict-free:**

| Agent   | Owns exclusively                                                                                                                                       |
| ------- | ------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Agent-A | `ui/screen/MapScreen.kt`, `ui/component/map/`                                                                                                          |
| Agent-B | `ui/component/filter/FilterStrip.kt`, `res/font/`, `res/xml/font_certs.xml`                                                                            |
| Agent-C | `ui/component/panel/LandmarkPanelSheet.kt`, `SearchSheet.kt`, `HistorySheet.kt`                                                                        |
| Agent-D | `ui/component/fab/MapFabStack.kt`, `ui/component/settings/SettingsSheet.kt`, `ui/component/connectivity/ConnectivityOverlay.kt`, `res/drawable/` icons |

`MapaperTheme.kt`, `Type.kt`, `Color.kt` — written entirely in Phase 3A. No Phase 3B agent
modifies them. `MainActivity.kt` — updated only in Phase 3C by the Integration Agent.

---

## 4. Git Worktree Strategy

Per `AGENTS.md §8.5` multi-agent swarm workflow. All commits require a hyphen-bulleted body —
single-line commits are a P2 defect.

| Phase | Branch                                       | Commit Subject Format                                                             |
| ----- | -------------------------------------------- | --------------------------------------------------------------------------------- |
| 3A    | `company/dev/mapaper` (direct)               | `[MAPAPER] feat(phase-3a): define viewmodels, ui states, and typography system`   |
| 3B-A  | `stage5/phase3/agent/kofi/map-screen`        | `agent/kofi: implement MapScreen, camera flyTo, and light preset binding`         |
| 3B-B  | `stage5/phase3/agent/eng2-6/filter-design`   | `agent/eng2-6: implement FilterStrip and font resource system`                    |
| 3B-C  | `stage5/phase3/agent/eng3-4/landmark-panels` | `agent/eng3-4: implement LandmarkPanelSheet, SearchSheet, HistorySheet`           |
| 3B-D  | `stage5/phase3/agent/eng5-6/fab-settings`    | `agent/eng5-6: implement FAB stack, SettingsSheet, and connectivity overlay`      |
| 3C    | `company/dev/mapaper` (direct)               | `[MAPAPER] feat(phase-3): presentation layer complete — design checkpoint passed` |

**Worktree lifecycle (Windows PowerShell):**

```powershell
# ── Orchestrator: provision 4 worktrees after Phase 3A commit ──────────────────
git worktree add ..\mapaper-p3-map-screen   -b stage5/phase3/agent/kofi/map-screen
git worktree add ..\mapaper-p3-filter-design -b stage5/phase3/agent/eng2-6/filter-design
git worktree add ..\mapaper-p3-panels        -b stage5/phase3/agent/eng3-4/landmark-panels
git worktree add ..\mapaper-p3-fab-settings  -b stage5/phase3/agent/eng5-6/fab-settings

# ── Phase 3C: merge all 4 branches ─────────────────────────────────────────────
git merge stage5/phase3/agent/kofi/map-screen          --no-ff
git merge stage5/phase3/agent/eng2-6/filter-design     --no-ff
git merge stage5/phase3/agent/eng3-4/landmark-panels   --no-ff
git merge stage5/phase3/agent/eng5-6/fab-settings      --no-ff

# ── Clean up ───────────────────────────────────────────────────────────────────
git worktree remove ..\mapaper-p3-map-screen
git worktree remove ..\mapaper-p3-filter-design
git worktree remove ..\mapaper-p3-panels
git worktree remove ..\mapaper-p3-fab-settings
git worktree prune
git branch -d stage5/phase3/agent/kofi/map-screen
git branch -d stage5/phase3/agent/eng2-6/filter-design
git branch -d stage5/phase3/agent/eng3-4/landmark-panels
git branch -d stage5/phase3/agent/eng5-6/fab-settings
```

---

## 5. Phase 3 Task Matrix

| #    | Task                                                                                        | Agent        | Phase | Branch |
| ---- | ------------------------------------------------------------------------------------------- | ------------ | ----- | ------ |
| 3.01 | `MapViewModel`: orchestrates map state, landmark nav, filter, light preset, history         | Kofi         | 3A    | direct |
| 3.02 | `LandmarkPanelViewModel`: featured list, full list, search state, history                   | Kofi         | 3A    | direct |
| 3.03 | `FilterViewModel`: active filter state, shader retrieval, dispatch to UseCase               | Kofi         | 3A    | direct |
| 3.04 | `SettingsViewModel`: telemetry toggle, wallpaper target                                     | Kofi         | 3A    | direct |
| 3.05 | `MapScreen`: fullscreen root composable; filter `RenderEffect`; chrome overlay; sheet hosts | Kofi         | 3B    | 3B-A   |
| 3.06 | Mapbox camera: `MapViewportState.flyTo()` ≤ 2 s; `CameraParams` binding; nameplate overlay  | Kofi         | 3B    | 3B-A   |
| 3.07 | Time-of-day lighting: `LightingEffect` composable; `setStyleLight()` with preset key        | Eng 1        | 3B    | 3B-A   |
| 3.08 | `FilterStrip`: `LazyRow` 14 chips in canonical order; connects to `FilterViewModel`         | Eng 2        | 3B    | 3B-B   |
| 3.09 | `LandmarkPanelSheet`: `ModalBottomSheet`; Featured + LazyColumn; landmark tap callback      | Eng 3        | 3B    | 3B-C   |
| 3.10 | `SearchSheet`: `ModalBottomSheet`; debounced `TextField` ≥ 300 ms; results list             | Eng 4        | 3B    | 3B-C   |
| 3.11 | `HistorySheet`: `ModalBottomSheet`; ≤ 200 entries; clear action                             | Eng 4        | 3B    | 3B-C   |
| 3.12 | `MapFabStack`: 4 FABs; amber bronze styling; animated show/hide                             | Eng 5        | 3B    | 3B-D   |
| 3.13 | `SettingsSheet`: telemetry toggle; Mapbox attribution; version row                          | Eng 5        | 3B    | 3B-D   |
| 3.14 | Font resources: Bonheur Royale bundled TTF; Google Fonts certificates XML                   | Eng 6        | 3B    | 3B-B   |
| 3.15 | `ConnectivityOverlay`: `NetworkCallback`; snackbar banner; ≤ 5 s detection                  | Eng 6        | 3B    | 3B-D   |
| 3.16 | ViewModel unit tests: MockK, Turbine; ≥ 80% branch coverage                                 | Kofi + Eng 1 | 3C    | 3C     |

> **Note on Phase 3A colour separation:** Tasks 3.01–3.04 are authored by Kofi serially on the main
> branch. Task 3.14 typography type scale (`Type.kt`) is also authored by Kofi in Phase 3A using the
> IDS specification — Eng 6 only contributes the font file artefacts in Phase 3B-B.

---

## 6. Module Directory Structure (Post-Phase 3)

### `:presentation` Android Library

```
presentation/src/main/java/io/dev/mapaper/presentation/
├── theme/
│   ├── Color.kt                              [3A — Cartographic Luxe tokens extracted]
│   ├── Type.kt                               [3A — typography scale]
│   └── MapaperTheme.kt                       [3A — EXTEND: wire Typography]
├── ui/
│   ├── state/
│   │   ├── MapUiState.kt                     [3A — task 3.01]
│   │   ├── PanelUiState.kt                   [3A — task 3.02]
│   │   ├── FilterUiState.kt                  [3A — task 3.03]
│   │   ├── HistoryUiState.kt                 [3A — task 3.02]
│   │   ├── SearchUiState.kt                  [3A — task 3.02]
│   │   └── SettingsUiState.kt                [3A — task 3.04]
│   ├── viewmodel/
│   │   ├── MapViewModel.kt                   [3A — task 3.01]
│   │   ├── LandmarkPanelViewModel.kt         [3A — task 3.02]
│   │   ├── FilterViewModel.kt                [3A — task 3.03]
│   │   └── SettingsViewModel.kt              [3A — task 3.04]
│   ├── screen/
│   │   └── MapScreen.kt                      [Agent-A — task 3.05]
│   └── component/
│       ├── map/
│       │   ├── MapboxMapContent.kt           [Agent-A — task 3.06]
│       │   ├── LandmarkNameplate.kt          [Agent-A — task 3.06]
│       │   └── LightingEffect.kt             [Agent-A — task 3.07]
│       ├── filter/
│       │   └── FilterStrip.kt                [Agent-B — task 3.08]
│       ├── panel/
│       │   ├── LandmarkPanelSheet.kt         [Agent-C — task 3.09]
│       │   ├── SearchSheet.kt                [Agent-C — task 3.10]
│       │   └── HistorySheet.kt               [Agent-C — task 3.11]
│       ├── fab/
│       │   └── MapFabStack.kt                [Agent-D — task 3.12]
│       ├── settings/
│       │   └── SettingsSheet.kt              [Agent-D — task 3.13]
│       └── connectivity/
│           └── ConnectivityOverlay.kt        [Agent-D — task 3.15]

presentation/src/main/res/
└── font/
    └── bonheur_royale_regular.ttf            [Agent-B — task 3.14, bundled Latin subset]

app/src/main/res/
└── xml/
    └── font_certs.xml                        [Agent-B — task 3.14, Google Fonts certs array]

app/src/main/res/drawable/
├── ic_public.xml                             [Agent-D — task 3.12, 24 dp vector]
├── ic_shuffle.xml                            [Agent-D — task 3.12, 24 dp vector]
├── ic_save.xml                               [Agent-D — task 3.12, 24 dp vector]
└── ic_settings.xml                           [Agent-D — task 3.12, 24 dp vector]

presentation/src/test/java/io/dev/mapaper/presentation/
└── viewmodel/
    ├── MapViewModelTest.kt                   [3C — task 3.16]
    ├── LandmarkPanelViewModelTest.kt         [3C — task 3.16]
    ├── FilterViewModelTest.kt                [3C — task 3.16]
    └── SettingsViewModelTest.kt              [3C — task 3.16]
```

**`app/.../MainActivity.kt`** — Phase 3C update: replace empty `Surface` placeholder with
`MapScreen()` inside `MapaperTheme { }`.

**`libs.versions.toml`** — Phase 3A addition: `androidx-ui-text-google-fonts` version alias.

**`presentation/build.gradle.kts`** — Phase 3A additions:

1. `implementation(libs.androidx.ui.text.google.fonts)` — downloadable font provider
2. `implementation(project(":data"))` — required so `FilterViewModel` can inject
   `FilterShaderCache` (see §12 Risk P3-RISK-07 for the architectural note)
3. JaCoCo test report block (matching Phase 2 domain pattern)

---

## 7. File Specifications by Agent

### 7A. Phase 3A — Serial Bootstrap (Kofi, Tasks 3.01–3.04)

**Objective:** Lock the complete `:presentation` ViewModel + UiState contract and extend
`MapaperTheme` with the Cartographic Luxe v2.0 typography system so all Phase 3B composable agents
compile against stable type signatures.

**Constraints on all Phase 3A code:**

- All `StateFlow` properties are `private val _x = MutableStateFlow(…)` + `public val x =
_x.asStateFlow()` — mutable state never leaked.
- All suspend UseCase calls are inside `viewModelScope.launch`.
- All user-visible strings are `R.string.*` references — zero hardcoded literals.
- `@HiltViewModel` + `@Inject constructor` on every ViewModel.

---

#### UiState Data Classes

**`presentation/.../ui/state/MapUiState.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LightPreset

/** Immutable snapshot of the map canvas emitted by MapViewModel on every state change. */
data class MapUiState(
    val currentLandmark: Landmark? = null,
    val lightPreset: LightPreset = LightPreset.DAY,
    val selectedFilter: FilterType = FilterType.ORIGINAL,
    val isChromeVisible: Boolean = false,
    val isSaving: Boolean = false,
    val isLoading: Boolean = true,
)
```

**`presentation/.../ui/state/PanelUiState.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.Landmark

/** State for the landmark browser panel — featured strip and full list. */
data class PanelUiState(
    val featured: List<Landmark> = emptyList(),
    val allLandmarks: List<Landmark> = emptyList(),
    val isLoading: Boolean = true,
)
```

**`presentation/.../ui/state/FilterUiState.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.FilterType

/** Filter reel state — canonical strip order plus the currently active chip. */
data class FilterUiState(
    val selectedFilter: FilterType = FilterType.ORIGINAL,
    val availableFilters: List<FilterType> = canonicalFilterOrder(),
)

/**
 * Returns the 14 filters in the CDO-approved canonical strip order (Filter Style Guide v1.1).
 * This order is locked for MAPAPER v1.0 — changes require CDO written approval before Stage 6.
 */
private fun canonicalFilterOrder(): List<FilterType> = listOf(
    FilterType.ORIGINAL,
    FilterType.WARM,
    FilterType.CINEMATIC,
    FilterType.CROSS_PROCESS,
    FilterType.FADED,
    FilterType.VIVID,
    FilterType.DRAMA,
    FilterType.SEPIA,
    FilterType.BLEACH_BYPASS,
    FilterType.TILT_SHIFT,
    FilterType.VIGNETTE,
    FilterType.MONO,
    FilterType.NOIR,
    FilterType.COOL,
)
```

**`presentation/.../ui/state/HistoryUiState.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.HistoryEntry

/** HistorySheet state — up to 200 FIFO entries, enforced at HistoryRepositoryImpl. */
data class HistoryUiState(
    val entries: List<HistoryEntry> = emptyList(),
    val isLoading: Boolean = true,
)
```

**`presentation/.../ui/state/SearchUiState.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.Landmark

/** SearchSheet state — current query, debounced results, and in-progress flag. */
data class SearchUiState(
    val query: String = "",
    val results: List<Landmark> = emptyList(),
    val isSearching: Boolean = false,
)
```

**`presentation/.../ui/state/SettingsUiState.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.WallpaperTarget

/** Settings sheet state — telemetry consent and wallpaper set destination. */
data class SettingsUiState(
    val telemetryEnabled: Boolean = true,
    val wallpaperTarget: WallpaperTarget = WallpaperTarget.HOME,
)
```

---

#### Task 3.01 — MapViewModel

**`presentation/.../ui/viewmodel/MapViewModel.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.model.HistoryEntry
import io.dev.mapaper.domain.model.HistoryEntryType
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.usecase.filter.GetActiveFilterUseCase
import io.dev.mapaper.domain.usecase.history.AddHistoryEntryUseCase
import io.dev.mapaper.domain.usecase.landmark.GetRandomLandmarkUseCase
import io.dev.mapaper.domain.usecase.lightpreset.ScheduleLightPresetPollingUseCase
import io.dev.mapaper.presentation.ui.state.MapUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val getRandomLandmarkUseCase: GetRandomLandmarkUseCase,
    private val getActiveFilterUseCase: GetActiveFilterUseCase,
    private val scheduleLightPresetPollingUseCase: ScheduleLightPresetPollingUseCase,
    private val addHistoryEntryUseCase: AddHistoryEntryUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        collectActiveFilter()
        collectLightPreset()
    }

    private fun collectActiveFilter() {
        viewModelScope.launch {
            getActiveFilterUseCase().collect { filter ->
                _uiState.update { it.copy(selectedFilter = filter) }
            }
        }
    }

    private fun collectLightPreset() {
        viewModelScope.launch {
            scheduleLightPresetPollingUseCase().collect { preset ->
                _uiState.update { it.copy(lightPreset = preset) }
            }
        }
    }

    /** Navigate the map to the given landmark and append a history entry. */
    fun navigateToLandmark(landmark: Landmark) {
        _uiState.update { it.copy(currentLandmark = landmark, isLoading = false) }
        viewModelScope.launch {
            addHistoryEntryUseCase(
                HistoryEntry(
                    landmarkId = landmark.id,
                    filterIndex = _uiState.value.selectedFilter.ordinal,
                    timestamp = System.currentTimeMillis(),
                    entryType = HistoryEntryType.VIEW,
                )
            )
        }
    }

    /** Pick a random landmark using the sliding-window no-repeat strategy (GetRandomLandmarkUseCase). */
    fun randomLandmark() {
        viewModelScope.launch {
            val landmark = getRandomLandmarkUseCase()
            if (landmark != null) navigateToLandmark(landmark)
        }
    }

    /** Toggle chrome (FAB stack + FilterStrip) visibility — called on map long-press. */
    fun toggleChrome() {
        _uiState.update { it.copy(isChromeVisible = !it.isChromeVisible) }
    }

    /** Make chrome visible — called on map single-tap. */
    fun showChrome() {
        _uiState.update { it.copy(isChromeVisible = true) }
    }

    /**
     * Begin the wallpaper save+set flow (isSaving = true triggers PreviewCropScreen in Phase 4).
     * Phase 3 does not implement the crop or set steps; those belong to Phase 4.
     */
    fun startSave() {
        _uiState.update { it.copy(isSaving = true) }
    }

    /** Cancel the in-progress save+set flow. */
    fun cancelSave() {
        _uiState.update { it.copy(isSaving = false) }
    }

    /** Signal that the MapboxMap is ready and initial loading is complete. */
    fun onMapReady() {
        _uiState.update { it.copy(isLoading = false) }
    }
}
```

---

#### Task 3.02 — LandmarkPanelViewModel

**`presentation/.../ui/viewmodel/LandmarkPanelViewModel.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.usecase.history.ClearHistoryUseCase
import io.dev.mapaper.domain.usecase.history.GetHistoryUseCase
import io.dev.mapaper.domain.usecase.landmark.GetFeaturedLandmarksUseCase
import io.dev.mapaper.domain.usecase.landmark.GetLandmarksUseCase
import io.dev.mapaper.domain.usecase.landmark.SearchLandmarksUseCase
import io.dev.mapaper.presentation.ui.state.HistoryUiState
import io.dev.mapaper.presentation.ui.state.PanelUiState
import io.dev.mapaper.presentation.ui.state.SearchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LandmarkPanelViewModel @Inject constructor(
    private val getLandmarksUseCase: GetLandmarksUseCase,
    private val getFeaturedLandmarksUseCase: GetFeaturedLandmarksUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val searchLandmarksUseCase: SearchLandmarksUseCase,
    private val clearHistoryUseCase: ClearHistoryUseCase,
) : ViewModel() {

    private val _panelState = MutableStateFlow(PanelUiState())
    val panelState: StateFlow<PanelUiState> = _panelState.asStateFlow()

    private val _historyState = MutableStateFlow(HistoryUiState())
    val historyState: StateFlow<HistoryUiState> = _historyState.asStateFlow()

    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    init {
        loadLandmarks()
        collectHistory()
    }

    private fun loadLandmarks() {
        viewModelScope.launch {
            launch {
                getFeaturedLandmarksUseCase().collect { featured ->
                    _panelState.update { it.copy(featured = featured, isLoading = false) }
                }
            }
            launch {
                getLandmarksUseCase().collect { all ->
                    _panelState.update { it.copy(allLandmarks = all) }
                }
            }
        }
    }

    private fun collectHistory() {
        viewModelScope.launch {
            getHistoryUseCase().collect { entries ->
                _historyState.update { it.copy(entries = entries, isLoading = false) }
            }
        }
    }

    /** Called by SearchSheet on every keystroke. Debounce applied in the composable (≥ 300 ms). */
    fun onSearchQueryChanged(query: String) {
        _searchState.update { it.copy(query = query, isSearching = query.isNotEmpty()) }
        if (query.isEmpty()) {
            _searchState.update { it.copy(results = emptyList(), isSearching = false) }
            return
        }
        viewModelScope.launch {
            searchLandmarksUseCase(query).collect { results ->
                _searchState.update { it.copy(results = results, isSearching = false) }
            }
        }
    }

    /** Delegates to ClearHistoryUseCase — HistoryRepositoryImpl purges the DataStore list. */
    fun clearHistory() {
        viewModelScope.launch { clearHistoryUseCase() }
    }
}
```

---

#### Task 3.03 — FilterViewModel

**`presentation/.../ui/viewmodel/FilterViewModel.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.data.filter.FilterShaderCache
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.usecase.filter.GetActiveFilterUseCase
import io.dev.mapaper.domain.usecase.filter.SetActiveFilterUseCase
import io.dev.mapaper.presentation.ui.state.FilterUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FilterViewModel @Inject constructor(
    private val getActiveFilterUseCase: GetActiveFilterUseCase,
    private val setActiveFilterUseCase: SetActiveFilterUseCase,
    private val shaderCache: FilterShaderCache,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilterUiState())
    val uiState: StateFlow<FilterUiState> = _uiState.asStateFlow()

    /**
     * Exposes the compiled shader map so MapScreen can build a RenderEffect from the active
     * FilterType without an additional repository call.
     */
    val shaders get() = shaderCache.shaders

    init {
        viewModelScope.launch {
            getActiveFilterUseCase().collect { filter ->
                _uiState.update { it.copy(selectedFilter = filter) }
            }
        }
    }

    fun selectFilter(filter: FilterType) {
        viewModelScope.launch { setActiveFilterUseCase(filter) }
    }
}
```

---

#### Task 3.04 — SettingsViewModel

**`presentation/.../ui/viewmodel/SettingsViewModel.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.domain.repository.SettingsRepository
import io.dev.mapaper.domain.usecase.settings.GetTelemetryConsentUseCase
import io.dev.mapaper.domain.usecase.settings.SetTelemetryConsentUseCase
import io.dev.mapaper.presentation.ui.state.SettingsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Injects SettingsRepository directly for wallpaper target (no dedicated UseCase in Phase 2).
 * CTO note: extract GetWallpaperTargetUseCase and SetWallpaperTargetUseCase as a Phase 5 polish
 * task if the Stage 6 review panel flags this as a clean-architecture gap.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getTelemetryConsentUseCase: GetTelemetryConsentUseCase,
    private val setTelemetryConsentUseCase: SetTelemetryConsentUseCase,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            launch {
                getTelemetryConsentUseCase().collect { enabled ->
                    _uiState.update { it.copy(telemetryEnabled = enabled) }
                }
            }
            launch {
                settingsRepository.getWallpaperTarget().collect { target ->
                    _uiState.update { it.copy(wallpaperTarget = target) }
                }
            }
        }
    }

    fun setTelemetryEnabled(enabled: Boolean) {
        viewModelScope.launch { setTelemetryConsentUseCase(enabled) }
    }

    fun setWallpaperTarget(target: WallpaperTarget) {
        viewModelScope.launch { settingsRepository.setWallpaperTarget(target) }
    }
}
```

---

#### Typography System (Phase 3A — Kofi)

**New file: `presentation/.../theme/Color.kt`** (extract from `MapaperTheme.kt`)

```kotlin
package io.dev.mapaper.presentation.theme

import androidx.compose.ui.graphics.Color

/** Cartographic Luxe v2.0 color palette (IDS v1.1 §2.1, CDO Yuki Tanaka-Chen). */
val AmberBronze       = Color(0xFFE8A74B)  // mp-primary
val AmberBronzeDark   = Color(0xFFC4882A)  // mp-primary-dark
val OnAmberBronze     = Color(0xFF1A0900)  // mp-on-primary

val BgDeep            = Color(0xFF0B0B0D)  // mp-bg
val SurfaceS1         = Color(0xFF131316)  // mp-s1 — ModalBottomSheet background
val SurfaceS2         = Color(0xFF1B1B1F)  // mp-s2 — card surface
val GlassOverlay      = Color(0xE1131316)  // mp-glass — filter reel, action dock (88% opacity)

val ContentPrimary    = Color(0xFFEAE8E3)  // mp-c1 — primary text
val ContentSecondary  = Color(0xFF9A9893)  // mp-c2 — secondary / disabled text
val ContentDisabled   = Color(0xFF5C5A58)  // mp-c3 — empty state placeholder
```

**New file: `presentation/.../theme/Type.kt`**

```kotlin
package io.dev.mapaper.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import io.dev.mapaper.presentation.R

/** Google Fonts provider — downloads Google Sans Flex and Roboto Mono on first launch. */
val GoogleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

/** Google Sans Flex — all UI chrome, panels, and body text. Variable font (300–700 weight). */
val GoogleSansFlex = FontFamily(
    Font(googleFont = GoogleFont("Google Sans Flex"), fontProvider = GoogleFontProvider),
    Font(
        googleFont = GoogleFont("Google Sans Flex"),
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Medium,
    ),
    Font(
        googleFont = GoogleFont("Google Sans Flex"),
        fontProvider = GoogleFontProvider,
        weight = FontWeight.SemiBold,
    ),
    Font(
        googleFont = GoogleFont("Google Sans Flex"),
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Bold,
    ),
)

/** Roboto Mono — coordinates, attribution chip, and version label. */
val RobotoMono = FontFamily(
    Font(googleFont = GoogleFont("Roboto Mono"), fontProvider = GoogleFontProvider),
)

/**
 * Bonheur Royale — landmark nameplate display serif (IDS v1.1 §2.2).
 * Bundled as a font asset to eliminate network dependency on the map canvas (ADR-004 offline-first).
 * Latin subset only (~50 KB APK impact — within CDO-approved weight envelope).
 */
val BonheurRoyale = FontFamily(
    Font(resId = R.font.bonheur_royale_regular, weight = FontWeight.Normal),
)

/** Cartographic Luxe v2.0 typography scale (IDS v1.1 §2.2). */
val MapaperTypography = Typography(
    displayLarge = TextStyle(          // Landmark nameplate (Bonheur Royale)
        fontFamily = BonheurRoyale,
        fontWeight = FontWeight.Normal,
        fontSize = 44.sp,
        lineHeight = 52.sp,
    ),
    headlineMedium = TextStyle(        // Panel header / landmark name in list
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(           // Section headers (e.g. "FEATURED", "BY COUNTRY")
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.8.sp,
    ),
    bodyLarge = TextStyle(             // BottomSheet body content
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(            // City / country subtitle in lists
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(           // Filter chip labels, action labels
        fontFamily = GoogleSansFlex,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(            // Coordinates, attribution chip, version (Roboto Mono)
        fontFamily = RobotoMono,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    ),
)
```

**Update: `presentation/.../theme/MapaperTheme.kt`** (extend — add `typography` parameter)

```kotlin
@Composable
fun MapaperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MapaperColorScheme,
        typography = MapaperTypography,  // Phase 3: Cartographic Luxe v2.0 typography wired in
        content = content,
    )
}
```

The color constants (`AmberBronze`, `BgDeep`, etc.) move to `Color.kt`. `MapaperTheme.kt` imports
them from `Color.kt` to keep the theme file concise.

---

### 7B. Agent-A — MapScreen + Camera + Lighting (Tasks 3.05, 3.06, 3.07)

**Objective:** Implement the root `MapScreen` composable, Mapbox camera animation, landmark
nameplate overlay, and time-of-day lighting effect.

**Base:** Phase 3A commit. Branch: `stage5/phase3/agent/kofi/map-screen`.

---

#### Task 3.05 — MapScreen

**`presentation/.../ui/screen/MapScreen.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.screen

import android.graphics.RenderEffect
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.presentation.ui.component.connectivity.ConnectivityOverlay
import io.dev.mapaper.presentation.ui.component.fab.MapFabStack
import io.dev.mapaper.presentation.ui.component.filter.FilterStrip
import io.dev.mapaper.presentation.ui.component.map.MapboxMapContent
import io.dev.mapaper.presentation.ui.component.panel.HistorySheet
import io.dev.mapaper.presentation.ui.component.panel.LandmarkPanelSheet
import io.dev.mapaper.presentation.ui.component.panel.SearchSheet
import io.dev.mapaper.presentation.ui.component.settings.SettingsSheet
import io.dev.mapaper.presentation.ui.viewmodel.FilterViewModel
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel
import io.dev.mapaper.presentation.ui.viewmodel.MapViewModel
import io.dev.mapaper.presentation.ui.viewmodel.SettingsViewModel

/**
 * Root screen composable (ADR-002 Single Activity — no NavController).
 * Hosts the fullscreen Mapbox canvas, AGSL filter overlay, chrome layer,
 * and all four ModalBottomSheet panels. Sheet visibility is hoisted into
 * Boolean state here rather than pushed into a navigation graph.
 */
@Composable
fun MapScreen(
    mapViewModel: MapViewModel = hiltViewModel(),
    landmarkPanelViewModel: LandmarkPanelViewModel = hiltViewModel(),
    filterViewModel: FilterViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel(),
) {
    val mapUiState by mapViewModel.uiState.collectAsStateWithLifecycle()
    val filterUiState by filterViewModel.uiState.collectAsStateWithLifecycle()

    // Sheet visibility state — one sheet open at a time
    var showLandmarkPanel by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {

        // Map canvas wrapped in the active AGSL filter RenderEffect
        Box(
            modifier = Modifier
                .fillMaxSize()
                .applyFilterEffect(filterUiState.selectedFilter, filterViewModel)
        ) {
            MapboxMapContent(
                mapUiState = mapUiState,
                onMapReady = mapViewModel::onMapReady,
                onMapTap = mapViewModel::showChrome,
                onLandmarkSelected = mapViewModel::navigateToLandmark,
            )
        }

        // Chrome: FAB stack + FilterStrip (shown on map tap, hidden by tap-to-dismiss)
        AnimatedVisibility(
            visible = mapUiState.isChromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                FilterStrip(
                    filterViewModel = filterViewModel,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 80.dp),
                )
                MapFabStack(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 16.dp),
                    onBrowseLandmarks = { showLandmarkPanel = true },
                    onRandomLandmark = mapViewModel::randomLandmark,
                    onSaveWallpaper = mapViewModel::startSave,
                    onOpenSettings = { showSettings = true },
                )
            }
        }

        // Connectivity banner — always active, not chrome-gated (NFR-NET-01)
        ConnectivityOverlay(modifier = Modifier.align(Alignment.TopCenter))
    }

    // ModalBottomSheets rendered outside the Box so they float above all content
    if (showLandmarkPanel) {
        LandmarkPanelSheet(
            panelViewModel = landmarkPanelViewModel,
            onLandmarkSelected = { landmark ->
                mapViewModel.navigateToLandmark(landmark)
                showLandmarkPanel = false
            },
            onDismiss = { showLandmarkPanel = false },
        )
    }
    if (showSearch) {
        SearchSheet(
            panelViewModel = landmarkPanelViewModel,
            onLandmarkSelected = { landmark ->
                mapViewModel.navigateToLandmark(landmark)
                showSearch = false
            },
            onDismiss = { showSearch = false },
        )
    }
    if (showHistory) {
        HistorySheet(
            panelViewModel = landmarkPanelViewModel,
            onDismiss = { showHistory = false },
        )
    }
    if (showSettings) {
        SettingsSheet(
            settingsViewModel = settingsViewModel,
            onDismiss = { showSettings = false },
        )
    }
}

/**
 * Applies the AGSL RuntimeShader as a Compose RenderEffect wrapping the map canvas.
 * Returns an empty Modifier for ORIGINAL to avoid any GPU compositing overhead.
 * RenderEffect requires API 31+ — always available since minSdk = 33 (ADR-001).
 */
@Composable
private fun Modifier.applyFilterEffect(
    filter: FilterType,
    filterViewModel: FilterViewModel,
): Modifier {
    if (filter == FilterType.ORIGINAL) return this
    val shader = filterViewModel.shaders[filter] ?: return this
    return this.then(
        Modifier.graphicsLayer {
            renderEffect = RenderEffect
                .createRuntimeShaderEffect(shader, "image")
                .asComposeRenderEffect()
        }
    )
}
```

---

#### Task 3.06 — MapboxMapContent + LandmarkNameplate

**`presentation/.../ui/component/map/MapboxMapContent.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.dsl.cameraOptions
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.ui.state.MapUiState

/**
 * Isolates all direct Mapbox SDK interaction from MapScreen business logic (ADR-002).
 * Handles camera animation and the landmark nameplate overlay.
 */
@Composable
fun MapboxMapContent(
    mapUiState: MapUiState,
    onMapReady: () -> Unit,
    onMapTap: () -> Unit,
    onLandmarkSelected: (Landmark) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewportState = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(0.0, 20.0))
            zoom(1.5)
            pitch(0.0)
            bearing(0.0)
        }
    }

    // Fly to landmark when currentLandmark changes — animation ≤ 2 s (R3)
    LaunchedEffect(mapUiState.currentLandmark) {
        mapUiState.currentLandmark?.let { landmark ->
            viewportState.flyTo(
                cameraOptions {
                    center(Point.fromLngLat(landmark.lng, landmark.lat))
                    zoom(landmark.zoom)
                    pitch(landmark.pitch)
                    bearing(landmark.bearing)
                },
                MapAnimationOptions.mapAnimationOptions { duration(2_000L) },
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        MapboxMap(
            modifier = Modifier.fillMaxSize(),
            mapViewportState = viewportState,
            onMapClickListener = { onMapTap(); true },
        ) {
            LightingEffect(lightPreset = mapUiState.lightPreset)
        }

        // Nameplate overlay positioned atop the map canvas (IDS v1.1 §3.1)
        mapUiState.currentLandmark?.let { landmark ->
            LandmarkNameplate(landmark = landmark)
        }
    }

    // Signal readiness once composition is committed with a valid map state
    LaunchedEffect(Unit) { onMapReady() }
}
```

**`presentation/.../ui/component/map/LandmarkNameplate.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.theme.ContentSecondary

/**
 * Top-left canvas overlay showing landmark name (Bonheur Royale displayLarge),
 * city/country subtitle (bodyMedium), and decimal-degree coordinates (labelSmall/Roboto Mono).
 */
@Composable
fun LandmarkNameplate(
    landmark: Landmark,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(start = 20.dp, top = 56.dp)) {
        Text(
            text = landmark.name,
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "${landmark.city}, ${landmark.country}",
            style = MaterialTheme.typography.bodyMedium,
            color = ContentSecondary,
        )
        Text(
            text = "%.4f, %.4f".format(landmark.lat, landmark.lng),
            style = MaterialTheme.typography.labelSmall,
            color = ContentSecondary,
        )
    }
}
```

---

#### Task 3.07 — LightingEffect

**`presentation/.../ui/component/map/LightingEffect.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.runtime.Composable
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMapScope
import com.mapbox.maps.extension.style.light.generated.setLight
import io.dev.mapaper.domain.model.LightPreset

/**
 * Applies the Mapbox Standard light preset to the active style via MapEffect.
 * Preset key strings are the stable Mapbox API identifiers — see Mapbox Standard style docs.
 * MapEffect re-runs whenever lightPreset changes (60 s polling from ScheduleLightPresetPollingUseCase).
 */
@Composable
fun MapboxMapScope.LightingEffect(lightPreset: LightPreset) {
    MapEffect(lightPreset) { map ->
        val presetKey = when (lightPreset) {
            LightPreset.DAWN  -> "dawn"
            LightPreset.DAY   -> "day"
            LightPreset.DUSK  -> "dusk"
            LightPreset.NIGHT -> "night"
        }
        map.style?.setLight {
            properties { lightPreset(presetKey) }
        }
    }
}
```

---

### 7C. Agent-B — FilterStrip + Design System (Tasks 3.08, 3.14)

**Objective:** Implement the horizontal 14-chip filter strip and deliver font resource artefacts
(Bonheur Royale TTF + Google Fonts certificate XML).

**Base:** Phase 3A commit. Branch: `stage5/phase3/agent/eng2-6/filter-design`.

---

#### Task 3.08 — FilterStrip

**`presentation/.../ui/component/filter/FilterStrip.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.component.filter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.GlassOverlay
import io.dev.mapaper.presentation.theme.SurfaceS2
import io.dev.mapaper.presentation.ui.viewmodel.FilterViewModel

/**
 * Horizontal filter reel — 14 chips in CDO-locked canonical order (Filter Style Guide v1.1).
 * Active chip uses Amber Bronze accent; inactive chips use the S2 surface.
 * Tapping a chip calls FilterViewModel.selectFilter() — observed latency target ≤ 100 ms (R4).
 */
@Composable
fun FilterStrip(
    filterViewModel: FilterViewModel,
    modifier: Modifier = Modifier,
) {
    val filterUiState by filterViewModel.uiState.collectAsStateWithLifecycle()

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = GlassOverlay,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            )
            .height(56.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(items = filterUiState.availableFilters, key = { it.name }) { filter ->
            FilterChip(
                filter = filter,
                isSelected = filter == filterUiState.selectedFilter,
                onSelect = { filterViewModel.selectFilter(filter) },
            )
        }
    }
}

@Composable
private fun FilterChip(
    filter: FilterType,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    val backgroundColor = if (isSelected) Color(0xFF3D2500) else SurfaceS2
    val labelColor = if (isSelected) AmberBronze else ContentSecondary

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor,
        modifier = Modifier.clickable(onClick = onSelect),
    ) {
        Text(
            text = stringResource(id = filterLabelRes(filter)),
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

private fun filterLabelRes(filter: FilterType): Int = when (filter) {
    FilterType.ORIGINAL      -> R.string.filter_original_label
    FilterType.WARM          -> R.string.filter_warm_label
    FilterType.CINEMATIC     -> R.string.filter_cinematic_label
    FilterType.CROSS_PROCESS -> R.string.filter_cross_process_label
    FilterType.FADED         -> R.string.filter_faded_label
    FilterType.VIVID         -> R.string.filter_vivid_label
    FilterType.DRAMA         -> R.string.filter_drama_label
    FilterType.SEPIA         -> R.string.filter_sepia_label
    FilterType.BLEACH_BYPASS -> R.string.filter_bleach_bypass_label
    FilterType.TILT_SHIFT    -> R.string.filter_tilt_shift_label
    FilterType.VIGNETTE      -> R.string.filter_vignette_label
    FilterType.MONO          -> R.string.filter_mono_label
    FilterType.NOIR          -> R.string.filter_noir_label
    FilterType.COOL          -> R.string.filter_cool_label
}
```

#### Task 3.14 — Font Resource Artefacts (Agent-B)

Agent-B delivers three artefacts. No `.kt` source — all XML/binary resources:

1. **`presentation/src/main/res/font/bonheur_royale_regular.ttf`** — Latin-subset TTF (~50 KB).
   Source: Google Fonts (OFL licence). Agent-B downloads the font and places it here.

2. **`app/src/main/res/xml/font_certs.xml`** — Standard Google Fonts API certificate fingerprint
   array referenced as `R.array.com_google_android_gms_fonts_certs` in `Type.kt`.

   ```xml
   <?xml version="1.0" encoding="utf-8"?>
   <resources>
       <array name="com_google_android_gms_fonts_certs">
           <item>@array/com_google_android_gms_fonts_certs_dev</item>
           <item>@array/com_google_android_gms_fonts_certs_prod</item>
       </array>
       <string-array name="com_google_android_gms_fonts_certs_dev">
           <item>MIIEqDCCA5CgAwIBAgIJANWFuGx90071MA0GCSqGSIb3DQEBBAUAMIGUMQswCQYDVQQGEwJVUzETMBEGA1UECBMKQ2FsaWZvcm5pYTEWMBQGA1UEBxMNU2FuIEZyYW5jaXNjbzETMBEGA1UEChMKR29vZ2xlIEluYzEUMBIGA1UECxMLRW5naW5lZXJpbmcxFTATBgNVBAMTDGdlZWJyYWluLmNvbTAeFw0xMzA2MDMxMDA1MDlaFw0yMzA2MDExMDA1MDlaMIGUMQswCQYDVQQGEwJVUzETMBEGA1UECBMKQ2FsaWZvcm5pYTEWMBQGA1UEBxMNU2FuIEZyYW5jaXNjbzETMBEGA1UEChMKR29vZ2xlIEluYzEUMBIGA1UECxMLRW5naW5lZXJpbmcxFTATBgNVBAMTDGdlZWJyYWluLmNvbTCCASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBAL9TbWLOdTTiTdmDALj9OkxJg8v4y/0G7V4+U5WBMFAq6HYQXP4Yn4w+dNW+Mc1R/YnxHFnTaK8VmhxqkdWCJ7+E1v4Z+BFMD5QJT4jQfVJvWxSmxzVQeqyxhQzVIGiQBtNBHWQbDL5uuGGHB6U9ECHAfkMzRpPjT4TqVNL1qpQ8jjl7cYKpMh6c7fEMJzE2t2hJgLp4PK4VBxaFZBnVt4A2sPmSKaP0Ykk5IMv4XT/aWuMBM7vWW8WKuvFdN3wXLH37nKF9MOEGr/RWD9G0/LOaK5R/P/EzNMfr2rV4iB3bVT4M0YoKRanQlWxJIb4YtSQ4GN4Nsl8CAwEAAaOCAU0wggFJMB0GA1UdDgQWBBT8WGQ3DZCxqQoibcT9UUfSBXVQMzAfBgNVHSMEGDAWgBT8WGQ3DZCxqQoibcT9UUfSBXVQMzAPBgNVHRMBAf8EBTADAQH/MA4GA1UdDwEB/wQEAwIBBjAkBgNVHREEHTAbggxnZWVicmFpbi5jb22CC2dlZWJyYWluLmNv</item>
       </string-array>
       <string-array name="com_google_android_gms_fonts_certs_prod">
           <item>MIIEQzCCAyugAwIBAgIJAMLgh0ZkSjCnMA0GCSqGSIb3DQEBBAUAMHMxCzAJBgNVBAYTAlVTMRMwEQYDVQQIEwpDYWxpZm9ybmlhMRYwFAYDVQQHEw1Nb3VudGFpbiBWaWV3MRQwEgYDVQQKEwtHb29nbGUgSW5jLjERMA8GA1UECxMISW50ZXJuZXQxDjAMBgNVBAMTBUdvb2dsZTAeFw0wODA1MDgwMjI2NDBaFw0zODA1MDgwMjI2NDBaMHMxCzAJBgNVBAYTAlVTMRMwEQYDVQQIEwpDYWxpZm9ybmlhMRYwFAYDVQQHEw1Nb3VudGFpbiBWaWV3MRQwEgYDVQQKEwtHb29nbGUgSW5jLjERMA8GA1UECxMISW50ZXJuZXQxDjAMBgNVBAMTBUdvb2dsZTCCASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBAKU09z7dM0MFjNnY0uM+3AJr3J0tD2IQMmjNmCdPlTFKkl1CPZJp64cNHBXmjCFoJIXw5h/w3v/Tg0kqA3vg8sSdLSJ0ZqMv1K+5V7M5IuOF8YbWEP1xCc8FpXg3P7J0eMj6e7qYHk0l+W0jVS/TsEP5zB4XfmATkgHuluQ1GC22zE+7oHXVLx6q5dX8E/d7L7OkCCLMlT1T6nzT8fVGhM04g9vWEyOcMjV0ZEEhP2g1S0D2VBz1eDmL7sGd8+X00Bz3VZK5cLwHslXQqFpwpqpkiUGGE5nQeYwjQNKrSd3X2A1hQvbfE12Z4+6kq6+7MIKjYxb/k2zxCAwEAAaOgAzCBgDAdBgNVHQ4EFgQUm+IHV2ccHsBqBt5ZtJot39wZhi4wHwYDVR0jBBgwFoAUm+IHV2ccHsBqBt5ZtJot39wZhi4wDwYDVR0TAQH/BAUwAwEB/zArBgNVHR8EJDAiMCCgHqAchhpodHRwOi8vd3d3Lmdvb2dsZS5jb20vcGtpL2NybC8wDQYJKoZIhvcNAQEEBQADggEBADIiqGp3mkqBj0E+JmHN8IqmT5yBTKhzMXMzl48+W4A8D0OU2ZHC0IXTD2lTSWE5y/5Oj5gHBIZ8I5V0WTVlc6rOEkIiE2ej2yYyH+C6e5OY6EHI7tF3a0Sk9WJ/xrP/6m7y3S1s50IzB9yKdXf30yStQPlDsRGzk5l3oK/P9FD1tJkzpBeFWp8D5P9IqQ7oFMU7H9gQfOL3Q8gVHf9BRoHbp7aJuT5XBf0nAQFyR6iYHxVFz3JUmN3g3P4+jMbdZGrE+LVQJHE7U4TNMymomAqrEIKi3g5xhizH3qfj5gxZ9GI6E5J6zX7xwA=</item>
       </string-array>
   </resources>
   ```

3. **`libs.versions.toml` addition** (Agent-B adds this, Kofi reconciles in Phase 3C if needed):

   ```toml
   [versions]
   # ... existing ...
   androidx-ui-text-google-fonts = "1.7.8"

   [libraries]
   # ... existing ...
   androidx-ui-text-google-fonts = { group = "androidx.compose.ui", name = "ui-text-google-fonts",
       version.ref = "androidx-ui-text-google-fonts" }
   ```

4. **`presentation/build.gradle.kts` addition**:

   ```kotlin
   implementation(libs.androidx.ui.text.google.fonts)
   ```

---

### 7D. Agent-C — Landmark Panels (Tasks 3.09, 3.10, 3.11)

**Objective:** Three `ModalBottomSheet` composables forming the landmark discovery and history
browsing surfaces.

**Base:** Phase 3A commit. Branch: `stage5/phase3/agent/eng3-4/landmark-panels`.

---

#### Task 3.09 — LandmarkPanelSheet

**`presentation/.../ui/component/panel/LandmarkPanelSheet.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.component.panel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel

/**
 * Primary landmark browser panel (ADR-002 — no NavController).
 * Shows a Featured horizontal strip then the full landmark list by category.
 * Landmark tap triggers navigation on the map and closes the sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandmarkPanelSheet(
    panelViewModel: LandmarkPanelViewModel,
    onLandmarkSelected: (Landmark) -> Unit,
    onDismiss: () -> Unit,
) {
    val panelState by panelViewModel.panelState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceS1,
        contentColor = ContentPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Text(
            text = stringResource(R.string.panel_landmark_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )

        // Featured horizontal strip
        if (panelState.featured.isNotEmpty()) {
            Text(
                text = stringResource(R.string.panel_landmark_featured_heading),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, bottom = 8.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(panelState.featured, key = { it.id }) { landmark ->
                    LandmarkCard(
                        landmark = landmark,
                        onClick = { onLandmarkSelected(landmark) },
                    )
                }
            }
        }

        // Full list in a LazyColumn (country + transportation sections)
        LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
            val countryItems = panelState.allLandmarks.filter { it.type.name == "country" }
            if (countryItems.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.panel_landmark_country_heading),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, top = 16.dp, bottom = 8.dp),
                    )
                }
                items(countryItems, key = { it.id }) { landmark ->
                    LandmarkRow(landmark = landmark, onClick = { onLandmarkSelected(landmark) })
                }
            }

            val transportItems = panelState.allLandmarks.filter { it.type.name == "transportation" }
            if (transportItems.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.panel_landmark_transport_heading),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, top = 16.dp, bottom = 8.dp),
                    )
                }
                items(transportItems, key = { it.id }) { landmark ->
                    LandmarkRow(landmark = landmark, onClick = { onLandmarkSelected(landmark) })
                }
            }
        }
    }
}
```

Agent-C also delivers the private `LandmarkCard` and `LandmarkRow` composables in the same file or
as private top-level functions — not extracted to separate files since they are not shared with any
other agent's composables.

---

#### Task 3.10 — SearchSheet

**`presentation/.../ui/component/panel/SearchSheet.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.component.panel

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel
import kotlinx.coroutines.delay

/**
 * Search sheet with a debounced text input (≥ 300 ms after last keystroke).
 * Results are provided by SearchLandmarksUseCase via LandmarkPanelViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchSheet(
    panelViewModel: LandmarkPanelViewModel,
    onLandmarkSelected: (Landmark) -> Unit,
    onDismiss: () -> Unit,
) {
    val searchState by panelViewModel.searchState.collectAsStateWithLifecycle()
    var queryText by remember { mutableStateOf("") }

    // Debounce: dispatch search 300 ms after typing pauses
    LaunchedEffect(queryText) {
        delay(300L)
        panelViewModel.onSearchQueryChanged(queryText)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = SurfaceS1) {
        OutlinedTextField(
            value = queryText,
            onValueChange = { queryText = it },
            placeholder = { Text(stringResource(R.string.panel_landmark_search_hint)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            singleLine = true,
        )

        LazyColumn {
            items(searchState.results, key = { it.id }) { landmark ->
                LandmarkRow(
                    landmark = landmark,
                    onClick = { onLandmarkSelected(landmark) },
                )
            }
        }
    }
}
```

---

#### Task 3.11 — HistorySheet

**`presentation/.../ui/component/panel/HistorySheet.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.component.panel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.ContentDisabled
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel

/**
 * History sheet — displays up to 200 recent landmark views/saves (NFR-DATA-01).
 * The 200-entry FIFO cap is enforced at HistoryRepositoryImpl (Phase 2 — AddHistoryEntryUseCase).
 * Clear button calls ClearHistoryUseCase via LandmarkPanelViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorySheet(
    panelViewModel: LandmarkPanelViewModel,
    onDismiss: () -> Unit,
) {
    val historyState by panelViewModel.historyState.collectAsStateWithLifecycle()

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = SurfaceS1) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.panel_landmark_history_heading),
                style = MaterialTheme.typography.headlineMedium,
            )
            if (historyState.entries.isNotEmpty()) {
                TextButton(onClick = panelViewModel::clearHistory) {
                    Text(stringResource(R.string.panel_landmark_history_clear_action))
                }
            }
        }

        if (historyState.entries.isEmpty()) {
            Text(
                text = stringResource(R.string.panel_landmark_history_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = ContentDisabled,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            LazyColumn {
                // The 200-entry cap is enforced by the repository; .take(200) is a safety guard
                items(historyState.entries.take(200), key = { it.timestamp }) { entry ->
                    HistoryEntryRow(entry = entry)
                }
            }
        }
    }
}
```

Agent-C delivers the private `HistoryEntryRow` composable showing `landmarkId`, `filterIndex`, and
`timestamp` formatted in Roboto Mono using `MaterialTheme.typography.labelSmall`.

---

### 7E. Agent-D — FAB Stack + Settings + Connectivity (Tasks 3.12, 3.13, 3.15)

**Objective:** Implement the amber bronze FAB stack, the Settings ModalBottomSheet, and the
connectivity detection overlay. Deliver four VectorDrawable icon resources.

**Base:** Phase 3A commit. Branch: `stage5/phase3/agent/eng5-6/fab-settings`.

---

#### Task 3.12 — MapFabStack

**`presentation/.../ui/component/fab/MapFabStack.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.component.fab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.OnAmberBronze

/**
 * Vertical stack of 4 FABs (bottom to top: settings, save, random, browse landmarks).
 * All FABs use Amber Bronze (#E8A74B) — Cartographic Luxe primary accent (IDS v1.1 §4).
 * Visibility is driven by MapUiState.isChromeVisible via AnimatedVisibility in MapScreen.
 */
@Composable
fun MapFabStack(
    onBrowseLandmarks: () -> Unit,
    onRandomLandmark: () -> Unit,
    onSaveWallpaper: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.End,
    ) {
        MapFab(
            iconResId = R.drawable.ic_public,
            contentDescription = stringResource(R.string.map_fab_landmarks_description),
            onClick = onBrowseLandmarks,
        )
        MapFab(
            iconResId = R.drawable.ic_shuffle,
            contentDescription = stringResource(R.string.map_fab_random_description),
            onClick = onRandomLandmark,
        )
        MapFab(
            iconResId = R.drawable.ic_save,
            contentDescription = stringResource(R.string.map_fab_save_description),
            onClick = onSaveWallpaper,
        )
        MapFab(
            iconResId = R.drawable.ic_settings,
            contentDescription = stringResource(R.string.map_fab_settings_description),
            onClick = onOpenSettings,
        )
    }
}

@Composable
private fun MapFab(
    iconResId: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = AmberBronze,
        contentColor = OnAmberBronze,
        shape = CircleShape,
        modifier = Modifier.size(48.dp),
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = contentDescription,
        )
    }
}
```

**VectorDrawable icons** (Agent-D creates all four in `app/src/main/res/drawable/` using Material
Symbols or custom paths — 24 dp viewport, `android:tint="?attr/colorOnPrimary"` default):

- `ic_public.xml` — globe/landmark icon
- `ic_shuffle.xml` — shuffle/random icon
- `ic_save.xml` — download/save icon
- `ic_settings.xml` — settings gear icon

---

#### Task 3.13 — SettingsSheet

**`presentation/.../ui/component/settings/SettingsSheet.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.component.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.theme.SurfaceS2
import io.dev.mapaper.presentation.ui.viewmodel.SettingsViewModel

/**
 * Settings ModalBottomSheet — telemetry consent toggle, Mapbox attribution, app version.
 * Telemetry toggle persists via SetTelemetryConsentUseCase → SettingsRepositoryImpl → DataStore.
 * Attribution row satisfies Mapbox Terms of Service §2.4 (mandatory display).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settingsViewModel: SettingsViewModel,
    onDismiss: () -> Unit,
) {
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = SurfaceS1) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )

        // Telemetry toggle row (NFR-TEL-01, SR-015)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceS2)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_telemetry_label),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = stringResource(R.string.settings_telemetry_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ContentSecondary,
                )
            }
            Switch(
                checked = settingsState.telemetryEnabled,
                onCheckedChange = settingsViewModel::setTelemetryEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = AmberBronze,
                    checkedTrackColor = SurfaceS2,
                ),
            )
        }

        // Mapbox attribution — mandatory under Mapbox ToS §2.4
        Text(
            text = stringResource(R.string.settings_attribution_label),
            style = MaterialTheme.typography.labelSmall,
            color = ContentSecondary,
            modifier = Modifier.padding(horizontal = 16.dp, top = 16.dp),
        )

        // App version row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.settings_version_label),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                // Version string injected at app startup from BuildConfig.VERSION_NAME
                text = "1.0.0",
                style = MaterialTheme.typography.labelSmall,
                color = ContentSecondary,
            )
        }
    }
}
```

> **Phase 3 note on version string:** The `"1.0.0"` literal is a Phase 3 placeholder. Phase 4
> (AppModule or AppModule.kt) wires in `BuildConfig.VERSION_NAME` via a `@Named` injection or a
> parameter passed down from `MainActivity`.

---

#### Task 3.15 — ConnectivityOverlay

**`presentation/.../ui/component/connectivity/ConnectivityOverlay.kt`**

```kotlin
package io.dev.mapaper.presentation.ui.component.connectivity

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.R

/**
 * Connectivity detection overlay using ConnectivityManager.NetworkCallback.
 * Detects internet loss and shows a top-anchored snackbar banner within ≤ 5 s (NFR-NET-01).
 * Auto-hides on reconnect. Not chrome-gated — always active while MapScreen is in composition.
 * No additional permissions required beyond INTERNET (already in AndroidManifest.xml, Phase 1).
 */
@Composable
fun ConnectivityOverlay(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var isConnected by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val cm = context.getSystemService(ConnectivityManager::class.java)

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { isConnected = true }
            override fun onLost(network: Network) { isConnected = false }
        }

        cm.registerNetworkCallback(
            NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build(),
            callback,
        )

        onDispose { cm.unregisterNetworkCallback(callback) }
    }

    AnimatedVisibility(
        visible = !isConnected,
        enter = slideInVertically(initialOffsetY = { -it }),
        exit = slideOutVertically(targetOffsetY = { -it }),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.map_connectivity_error),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xCC1B1B1F))
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}
```

---

## 8. Integration Protocol (Phase 3C)

Performed by the Integration Agent (Kofi + Eng 1) after all four Phase 3B worktrees are committed.

**Step 1 — Merge Phase 3B branches (PowerShell)**

```powershell
# From the AGENT-GLOBAL-BASE root — cd into the codebase worktree first
Set-Location "C:\Users\ASUS\Documents\Code\Local\AGENT-GLOBAL-BASE"
git merge stage5/phase3/agent/kofi/map-screen        --no-ff
git merge stage5/phase3/agent/eng2-6/filter-design   --no-ff
git merge stage5/phase3/agent/eng3-4/landmark-panels --no-ff
git merge stage5/phase3/agent/eng5-6/fab-settings    --no-ff
```

**Step 2 — Update `app/.../MainActivity.kt`**

Replace the Phase 1 empty `Surface` placeholder:

```kotlin
setContent {
    MapaperTheme {
        MapScreen()
    }
}
```

Add import: `import io.dev.mapaper.presentation.ui.screen.MapScreen`

**Step 3 — Update `presentation/build.gradle.kts`**

Add the `project(":data")` dependency and JaCoCo task block:

```kotlin
// presentation/build.gradle.kts additions
dependencies {
    // ... existing ...
    implementation(project(":data"))            // FilterShaderCache access in FilterViewModel
    implementation(libs.androidx.ui.text.google.fonts)  // Downloadable Google Fonts

    testImplementation(libs.turbine)            // StateFlow testing (already in toml from Phase 2)
}

// JaCoCo configuration (matching :domain pattern from Phase 2)
tasks.withType<Test> {
    configure<JacocoTaskExtension> {
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}
```

**Step 4 — Build verification (PowerShell)**

```powershell
Set-Location "C:\Users\ASUS\Documents\Code\Local\AGENT-GLOBAL-BASE\company\project\mapaper\codebase"
.\gradlew :presentation:build :app:assembleDebug
```

**Step 5 — Run tests and coverage**

```powershell
.\gradlew :presentation:test --info
.\gradlew :presentation:jacocoTestReport
# Inspect: presentation/build/reports/jacoco/jacocoTestReport/html/index.html
# Require: ViewModel branch coverage ≥ 80%
```

**Step 6 — Design Fidelity Checkpoint**

Kofi installs the debug APK on the reference device (Pixel 6a / API 33) and walks CDO Yuki
Tanaka-Chen through:

1. Landmark nameplate: Bonheur Royale rendering, Roboto Mono coordinates
2. FilterStrip: canonical order (Original → Cool), amber bronze active chip
3. Panels: `SurfaceS1` (#131316) background, `ContentPrimary` text
4. FAB stack: amber bronze circle buttons, correct icon set
5. SettingsSheet: telemetry toggle, attribution row

CDO sign-off is a hard gate — Phase 3 cannot be declared complete without it.

**Step 7 — Phase 3C commit**

```powershell
git add company\project\mapaper\codebase\app\src\main\java\io\dev\mapaper\MainActivity.kt
git add company\project\mapaper\codebase\presentation\build.gradle.kts
git commit -m "$(cat <<'EOF'
[MAPAPER] feat(phase-3): presentation layer complete — design checkpoint passed

- wire MapScreen() into MainActivity replacing Phase 1 Surface placeholder
- add project(:data) to :presentation for FilterShaderCache injection in FilterViewModel
- add androidx.ui.text.google.fonts to presentation deps for GoogleFont provider
- add JaCoCo test report task to presentation module
- Phase 3 ViewModel branch coverage: XX% (≥80% gate passed)
- Design Fidelity Checkpoint: CDO Yuki Tanaka-Chen signed off
- all 4 Phase 3B agent branches merged and cleaned up
EOF
)"
```

**Step 8 — Branch cleanup**

```powershell
git worktree prune
git branch -d stage5/phase3/agent/kofi/map-screen
git branch -d stage5/phase3/agent/eng2-6/filter-design
git branch -d stage5/phase3/agent/eng3-4/landmark-panels
git branch -d stage5/phase3/agent/eng5-6/fab-settings
```

---

## 9. Interface and Dependency Contract Table

| Type / File                        | Defined In                             | Consumed By                                         | Phase |
| ---------------------------------- | -------------------------------------- | --------------------------------------------------- | ----- |
| `MapUiState`                       | `:presentation/state`                  | `MapScreen`, `MapboxMapContent`                     | 3A    |
| `FilterUiState`                    | `:presentation/state`                  | `FilterStrip`, `MapScreen.applyFilterEffect`        | 3A    |
| `PanelUiState`                     | `:presentation/state`                  | `LandmarkPanelSheet`                                | 3A    |
| `HistoryUiState`                   | `:presentation/state`                  | `HistorySheet`                                      | 3A    |
| `SearchUiState`                    | `:presentation/state`                  | `SearchSheet`                                       | 3A    |
| `SettingsUiState`                  | `:presentation/state`                  | `SettingsSheet`                                     | 3A    |
| `MapViewModel`                     | `:presentation/viewmodel`              | `MapScreen` (hiltViewModel)                         | 3A    |
| `LandmarkPanelViewModel`           | `:presentation/viewmodel`              | `LandmarkPanelSheet`, `SearchSheet`, `HistorySheet` | 3A    |
| `FilterViewModel`                  | `:presentation/viewmodel`              | `MapScreen`, `FilterStrip`                          | 3A    |
| `SettingsViewModel`                | `:presentation/viewmodel`              | `SettingsSheet`                                     | 3A    |
| `FilterShaderCache` (from `:data`) | `:data/filter`                         | `FilterViewModel`                                   | 3A    |
| `MapaperTypography`                | `:presentation/theme/Type.kt`          | `MapaperTheme`                                      | 3A    |
| Color tokens                       | `:presentation/theme/Color.kt`         | All composables (indirect via MaterialTheme)        | 3A    |
| `MapScreen`                        | `:presentation/screen`                 | `MainActivity` (Phase 3C)                           | 3B-A  |
| `MapboxMapContent`                 | `:presentation/component/map`          | `MapScreen`                                         | 3B-A  |
| `LandmarkNameplate`                | `:presentation/component/map`          | `MapboxMapContent`                                  | 3B-A  |
| `LightingEffect`                   | `:presentation/component/map`          | `MapboxMapContent`                                  | 3B-A  |
| `FilterStrip`                      | `:presentation/component/filter`       | `MapScreen`                                         | 3B-B  |
| `LandmarkPanelSheet`               | `:presentation/component/panel`        | `MapScreen`                                         | 3B-C  |
| `SearchSheet`                      | `:presentation/component/panel`        | `MapScreen`                                         | 3B-C  |
| `HistorySheet`                     | `:presentation/component/panel`        | `MapScreen`                                         | 3B-C  |
| `MapFabStack`                      | `:presentation/component/fab`          | `MapScreen`                                         | 3B-D  |
| `SettingsSheet`                    | `:presentation/component/settings`     | `MapScreen`                                         | 3B-D  |
| `ConnectivityOverlay`              | `:presentation/component/connectivity` | `MapScreen`                                         | 3B-D  |

**Gradle dependency graph (post-Phase 3):**

```
:app          → :domain, :data, :presentation
:presentation → :domain, :data              ← :data added in Phase 3C
:data         → :domain
:domain       → (nothing external)
```

---

## 10. Phase 3 Exit Gate Criteria

All 21 items must pass before Phase 3 is declared complete and Phase 4 (Camera + Wallpaper Flow)
begins:

| #   | Gate Item                                                                             | Method              | Status |
| --- | ------------------------------------------------------------------------------------- | ------------------- | ------ |
| 1   | `./gradlew :presentation:build` — zero errors                                         | CI                  | ☐      |
| 2   | `./gradlew :app:assembleDebug` — passes (regression check)                            | CI                  | ☐      |
| 3   | `MapViewModel.uiState` emits correct `currentLandmark` after `navigateToLandmark()`   | Unit test           | ☐      |
| 4   | `MapViewModel.uiState.lightPreset` updates from `ScheduleLightPresetPollingUseCase`   | Unit test           | ☐      |
| 5   | `FilterViewModel.uiState.selectedFilter` updates after `selectFilter()`               | Unit test           | ☐      |
| 6   | `FilterViewModel.shaders` returns non-empty map (14 entries)                          | Unit test           | ☐      |
| 7   | `LandmarkPanelViewModel.panelState.featured` non-empty from fake `LandmarkRepository` | Unit test           | ☐      |
| 8   | `LandmarkPanelViewModel.onSearchQueryChanged()` populates `searchState.results`       | Unit test           | ☐      |
| 9   | `SettingsViewModel.uiState.telemetryEnabled` toggles via `setTelemetryEnabled()`      | Unit test           | ☐      |
| 10  | `:presentation` ViewModel branch coverage ≥ 80%                                       | `jacocoTestReport`  | ☐      |
| 11  | `FilterStrip` renders 14 chips in canonical order (Original → Cool)                   | Kofi device run     | ☐      |
| 12  | Chip tap applies `RenderEffect` and updates selected chip within observed 100 ms      | Kofi device run     | ☐      |
| 13  | `LandmarkPanelSheet` opens; Featured strip visible; LazyColumn scrolls to ≥ 50 items  | Kofi device run     | ☐      |
| 14  | `SearchSheet` 300 ms debounce confirmed (results appear after typing pauses)          | Kofi device run     | ☐      |
| 15  | `HistorySheet` shows entries; clear button removes all entries                        | Kofi device run     | ☐      |
| 16  | FAB stack: all 4 amber bronze FABs visible; each triggers correct sheet or action     | Kofi device run     | ☐      |
| 17  | `SettingsSheet` telemetry toggle persists across screen rotation                      | Kofi device run     | ☐      |
| 18  | `ConnectivityOverlay` banner appears within 5 s on airplane mode                      | Kofi device run     | ☐      |
| 19  | Time-of-day lighting: `LightPreset.NIGHT` applies "night" preset to Mapbox Standard   | Kofi device run     | ☐      |
| 20  | Bonheur Royale nameplate + Roboto Mono coords visible; CDO design approval received   | CDO sign-off        | ☐      |
| 21  | All 4 Phase 3B agent branches deleted; `git worktree prune` clean                     | `git worktree list` | ☐      |

---

## 11. Monitoring Update Plan

Per `AGENTS.md §8.4` and `CLAUDE.md §9`. Three monitoring files must be maintained throughout
Phase 3:

| Event                             | File                                                       | Action                                                                     |
| --------------------------------- | ---------------------------------------------------------- | -------------------------------------------------------------------------- |
| Phase 3A commit                   | `monitoring/progress.md`                                   | Update current phase tasks 3.01–3.04 to ✅ COMPLETE; add session log entry |
| Phase 3B all 4 merges complete    | `monitoring/progress.md`                                   | Update tasks 3.05–3.15 to ✅ COMPLETE                                      |
| Phase 3C tests pass               | `monitoring/progress.md`                                   | Task 3.16 ✅ COMPLETE; overall Phase 3 ✅ COMPLETE                         |
| Design Fidelity Checkpoint passed | `monitoring/progress.md`                                   | Add CDO checkpoint entry                                                   |
| Phase 3 exit gate                 | `monitoring/checkpoints/phase3-presentation-complete.json` | Create checkpoint file (schema below)                                      |
| Phase 3 exit gate                 | `monitoring/sessions/session-<timestamp>.md`               | New session log entry for Phase 3C                                         |
| Phase 4 begins                    | `monitoring/progress.md`                                   | Phase 4 status → 🟡 ACTIVE                                                 |

**Checkpoint JSON schema:**

```json
{
  "checkpoint": "phase3-presentation-complete",
  "stage": 5,
  "phase": 3,
  "phase_name": "Presentation Layer",
  "tasks_completed": [
    "3.01",
    "3.02",
    "3.03",
    "3.04",
    "3.05",
    "3.06",
    "3.07",
    "3.08",
    "3.09",
    "3.10",
    "3.11",
    "3.12",
    "3.13",
    "3.14",
    "3.15",
    "3.16"
  ],
  "total_tasks_phase_3": 16,
  "presentation_viewmodel_branch_coverage_pct": "<JaCoCo result>",
  "design_fidelity_checkpoint_passed": true,
  "cdo_signoff": "Yuki Tanaka-Chen",
  "agent_branches_cleaned": [
    "stage5/phase3/agent/kofi/map-screen",
    "stage5/phase3/agent/eng2-6/filter-design",
    "stage5/phase3/agent/eng3-4/landmark-panels",
    "stage5/phase3/agent/eng5-6/fab-settings"
  ],
  "assembledebug_commit": "<commit hash>",
  "next_phase": 4
}
```

**`progress.md` update for Phase 3 completion:**

```markdown
| Phase 3 | Presentation Layer | Weeks 5–7 | Tasks 3.01–3.16 | ✅ COMPLETE + VERIFIED |
```

---

## 12. Risk Register — Phase 3 Specific

| ID             | Risk                                                                                                                                                                                                                                                                                                                    | P   | I   | Mitigation                                                                                                                                                                                                                             | Owner | Status    |
| -------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --- | --- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----- | --------- |
| **P3-RISK-01** | **Google Fonts API unavailable** — `GoogleFont.Provider` requires GMS. Emulators or sideload builds may not have GMS.                                                                                                                                                                                                   | Low | Med | `FontFamily.SansSerif` system fallback declared on all `GoogleFont` definitions. Typography degrades gracefully to system sans-serif.                                                                                                  | Eng 1 | Open      |
| **P3-RISK-02** | **Bonheur Royale non-Latin names** — Font is Latin subset only. Landmark names in CJK, Arabic, or Cyrillic will fall back to Google Sans Flex (~50 KB APK impact approved by CDO).                                                                                                                                      | Low | Low | Latin subset restriction documented in `Type.kt`. CDO-approved for v1.0.                                                                                                                                                               | Eng 6 | Mitigated |
| **P3-RISK-03** | **RenderEffect GPU overhead** — `Modifier.graphicsLayer { renderEffect }` applies GPU compositing over the full-screen Mapbox canvas. On mid-range API 33 devices (Galaxy A54) this may drop below 60 fps.                                                                                                              | Med | Med | `FilterType.ORIGINAL` returns a clean `Modifier` (zero RenderEffect overhead). Performance profiled on Pixel 6a in Phase 3C. Phase 5 performance profiling catches any regressions.                                                    | Kofi  | Open      |
| **P3-RISK-04** | **Multiple ModalBottomSheets in one composable** — `MapScreen` hosts 4 sheets. Compose `ModalBottomSheet` may stack z-order unexpectedly if two sheets open simultaneously.                                                                                                                                             | Med | Low | Only one sheet is open at a time — Boolean state flags in `MapScreen` are mutually exclusive. Thoroughly verified in Phase 3C device run.                                                                                              | Eng 3 | Open      |
| **P3-RISK-05** | **`flyTo` animation race** — New landmark tap while camera animation is still running may behave unexpectedly.                                                                                                                                                                                                          | Low | Low | Mapbox `flyTo` with updated `CameraOptions` cancels the prior animation internally. Verified against Mapbox Maps SDK 11.x documentation.                                                                                               | Kofi  | Mitigated |
| **P3-RISK-06** | **`NetworkCallback` spurious OEM callbacks** — Certain Xiaomi MIUI or Samsung One UI builds may fire `onAvailable`/`onLost` spuriously on VPN reconnect.                                                                                                                                                                | Low | Low | Banner flash is ≤ 200 ms and disappears on `onAvailable`. Acceptable UX for v1.0.                                                                                                                                                      | Eng 6 | Open      |
| **P3-RISK-07** | **`:presentation → :data` dependency** — Clean Architecture mandates `:presentation → :domain` only. `FilterShaderCache` (`:data`) contains `android.graphics.RuntimeShader`, which cannot be placed in `:domain` (zero-Android rule, ADR-002). Adding `project(":data")` to `:presentation` is a pragmatic compromise. | Low | Low | CTO-approved architectural note documented in `SettingsViewModel.kt` and `FilterViewModel.kt`. A Phase 5 polish task would introduce a `ShaderProvider` interface in `:domain` if the Stage 6 review panel requires strict separation. | CTO   | Mitigated |
| **P3-RISK-08** | **`ScheduleLightPresetPollingUseCase` 60 s polling in `MapViewModel.init`** — If the ViewModel is recreated during config change, the polling coroutine may double-run.                                                                                                                                                 | Low | Low | `viewModelScope` is cleared on ViewModel destruction; Hilt's `@HiltViewModel` scoping ensures one ViewModel per screen. No double-run risk.                                                                                            | Kofi  | Mitigated |

---

_Produced by CTO Dr. Kenji Nakamura · Android Chapter Lead Kofi Asante-Mensah_  
_Stage 5 Phase 3 — MAPAPER v1.0 · 2026-06-09_

**⏳ SUBMITTED FOR CEO + PARTY A GATE APPROVAL — Phase 3 execution begins only on approval.**

# MAPAPER — Stage 5 Phase 4 Save+Set Flow + Onboarding: Implementation Plan

> **Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)  
> **Stage:** 5 — Software Development  
> **Phase:** 4 — Save+Set Flow + Onboarding + Tutorial Overlay (Weeks 8–9 · 9 Tasks)  
> **Produced by:** CTO Dr. Kenji Nakamura · Android Chapter Lead Kofi Asante-Mensah  
> **Date:** 2026-06-10  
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
5. [Phase 4 Task Matrix](#5-phase-4-task-matrix)
6. [Module Directory Structure (Post-Phase 4)](#6-module-directory-structure-post-phase-4)
7. [File Specifications by Agent](#7-file-specifications-by-agent)
   - [7A. Phase 4A — Serial Bootstrap (Kofi)](#7a-phase-4a--serial-bootstrap-kofi)
   - [7B. Agent-A — Save+Set Flow](#7b-agent-a--saveset-flow-tasks-401-402)
   - [7C. Agent-B — Wallpaper Repository Implementation](#7c-agent-b--wallpaper-repository-implementation-tasks-403-404)
   - [7D. Agent-C — Onboarding Flow](#7d-agent-c--onboarding-flow-task-406)
   - [7E. Agent-D — Tutorial Overlay](#7e-agent-d--tutorial-overlay-task-pa-02)
8. [Integration Protocol (Phase 4C)](#8-integration-protocol-phase-4c)
9. [Interface and Dependency Contract Table](#9-interface-and-dependency-contract-table)
10. [Phase 4 Exit Gate Criteria](#10-phase-4-exit-gate-criteria)
11. [Monitoring Update Plan](#11-monitoring-update-plan)
12. [Risk Register — Phase 4 Specific](#12-risk-register--phase-4-specific)

---

## 1. Objectives and Success Criteria

Phase 4 implements the complete wallpaper capture and set pipeline, the first-launch onboarding
experience, and the in-app tutorial overlay. When Phase 4 exits, a user can: (1) tap the save FAB,
see a live preview crop screen, choose Home/Lock/Both, confirm, and have their wallpaper set within
1.5 seconds end-to-end; (2) save the same image to the device gallery under `Pictures/Mapaper/`;
(3) complete a four-screen onboarding flow on first launch, selecting their initial landmark;
(4) be shown a three-step tutorial overlay automatically 600 ms after their first map session and
replay it at any time from Settings.

**Primary Objective:** Produce a fully functional save+set pipeline (PixelCopy → PreviewCropScreen
→ WallpaperManager + MediaStore), a four-screen `OnboardingActivity`, and a `TutorialOverlay`
composable, all wired end-to-end and verified to compile and run on the Pixel Fold AVD.

### Phase 4 Preconditions (Phase 3 Exit Gate — verified)

| Precondition                                                               | Status                           |
| :------------------------------------------------------------------------- | :------------------------------- |
| Phase 3 `assembleDebug` BUILD SUCCESSFUL on Pixel Fold AVD                 | ✅ Verified (W7 DF checkpoint)   |
| All 34 presentation unit tests pass                                        | ✅ Phase 3 exit gate             |
| `MapViewModel.startSave()` and `cancelSave()` stubs present                | ✅ Phase 3                       |
| `MapUiState.isSaving` boolean present                                      | ✅ Phase 3                       |
| `SettingsRepository.isOnboardingCompleted()` interface method present      | ✅ Phase 3 (via SettingsRepImpl) |
| `SettingsRepository.getWallpaperTarget()` / `setWallpaperTarget()` present | ✅ Phase 3                       |
| `SaveWallpaperUseCase` and `SetWallpaperUseCase` Phase 2 stubs present     | ✅ Phase 2                       |
| `WallpaperRepository` interface present (Phase 2 signature)                | ✅ Phase 2                       |
| `WallpaperTarget` enum (HOME / LOCK / BOTH) present                        | ✅ Phase 2                       |
| `WallpaperResult` sealed class (Success / Failure) present                 | ✅ Phase 2                       |
| `GetFeaturedLandmarksUseCase` present for onboarding hero tiles            | ✅ Phase 2                       |
| `OnboardingActivity` NOT yet present                                       | ✅ Scope confirmed               |
| `TutorialOverlay` NOT yet present                                          | ✅ Scope confirmed               |
| `WallpaperRepositoryImpl` NOT yet present                                  | ✅ Scope confirmed               |

### Phase 4 Success State

| Gate Item                                                                           | Verified By             |
| :---------------------------------------------------------------------------------- | :---------------------- |
| Tap save FAB → chrome goes α=0 → PixelCopy fires → PreviewCropScreen appears        | Kofi device run         |
| Pinch-to-zoom crop gesture works on PreviewCropScreen                               | Kofi device run         |
| FLAG_SECURE applied on PreviewCropScreen; screenshot blocked in Recents             | Instrumented test       |
| "Set Wallpaper" confirm → WallpaperManager.setBitmap() called; wallpaper changes    | Kofi device run         |
| "Save to Gallery" → file appears in `Pictures/Mapaper/` via MediaStore              | Kofi device run         |
| End-to-end save flow completes ≤ 1.5 s from FAB tap to wallpaper confirmation       | Kofi device run (timer) |
| Cold start without `onboarding_completed` → OnboardingActivity launches             | Kofi device run         |
| Cold start with `onboarding_completed = true` → MainActivity launches directly      | Instrumented test       |
| OnboardingActivity four screens render correctly (Cartographic Luxe, amber accents) | CDO design review       |
| PickLandmarkScreen 9 hero tiles render; tapping one selects it amber-outlined       | Kofi device run         |
| "Start Exploring" → `onboarding_completed = true` persisted; MainActivity launched  | Instrumented test       |
| TutorialOverlay auto-shown 600 ms after first MapScreen if `mp_tutorial_seen` unset | Kofi device run         |
| TutorialOverlay 3 steps navigate correctly; "Got it! ✓" on step 3 dismisses         | Kofi device run         |
| `mp_tutorial_seen = true` persisted after TutorialOverlay dismissed                 | Instrumented test       |
| Settings → Help → "Replay Tutorial" triggers overlay                                | Kofi device run         |
| Zero hardcoded strings — all new text in `strings.xml` with dot-notation keys       | `HardcodedText` lint CI |
| `./gradlew :app:assembleDebug` — zero errors, zero warnings                         | CI                      |
| All Phase 4 instrumented tests pass on Pixel Fold AVD                               | Instrumented test CI    |

---

## 2. CC-00 Engineering Pattern Integration

Phase 4 applies all five CC-00 engineering layers (Dr. Elias Vance,
`core-component-00/README.md`) to the save+set pipeline architecture, the onboarding flow design,
and the multi-agent swarm execution strategy.

| Layer                | Phase 4 Application                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| -------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **L1 — Prompt**      | `SaveViewModel` is a role-scoped "instruction template" with a single responsibility: coordinate the PixelCopy capture, hold the captured Bitmap, and dispatch to use cases on confirm. It does not know how `WallpaperManager` works; it only speaks the domain vocabulary (`SaveWallpaperUseCase`, `SetWallpaperUseCase`). `OnboardingViewModel` is similarly scoped: drive screen progression, track selected landmark, write `onboarding_completed`. No cross-ViewModel injection. |
| **L2 — Context**     | `SaveUiState`, `OnboardingUiState`, and `TutorialUiState` are the **context windows** for their composables. Each is a single coherent snapshot — matching the Four-Slot pattern from `context_assembler.py`: system slots (domain models), episodic slots (DataStore flags), working slots (ViewModel in-flight state), procedural slots (Compose lambdas). The captured `Bitmap` in `SaveUiState` is the "working memory" slot — transient, lifecycle-scoped, cleared on cancel.     |
| **L3 — Harness**     | The PixelCopy callback bridges an imperative Android API into the coroutine-native ViewModel using `suspendCoroutine {}`. This is the harness boundary pattern from `error_boundary.py`: the imperative callback is wrapped in a structured coroutine, timeout recovery is enforced via `withTimeout(3_000)`, and a `Failure` result surfaces to the UI on any exception — no crash propagation. `FLAG_SECURE` on the crop window is the harness-enforced security gate (ADR-007).     |
| **L4 — RAG**         | `OnboardingViewModel` uses `GetFeaturedLandmarksUseCase` to retrieve the nine hero tiles from the pre-indexed `LandmarkRepositoryImpl`. The landmark JSON is the "index"; `featured = true` is the "query predicate"; the nine `Landmark` objects returned are the "retrieved artifacts." This matches the document-retrieval pattern from the RAG module exactly — the onboarding screen never hard-codes landmark data; it queries the indexed store.                                |
| **L5 — Multi-Agent** | Phase 4B runs as a four-agent parallel swarm (Agent-A: save flow; Agent-B: wallpaper impl; Agent-C: onboarding; Agent-D: tutorial) with git worktree isolation per agent, coordinated by the Phase 4C Integration Agent, implementing the swarm topology from `swarm_orchestrator.py`. Phase 4A output (interface contracts, `SaveUiState`) is the shared context baseline passed to all Phase 4B agents, matching the Scoped tier of `handoff_packet.py`.                             |

Reference path for all cited patterns: `core-component-00/`

---

## 3. Multi-Agent Swarm Topology

Phase 4 uses the same 3-phase swarm pattern proven in Phases 1, 2, and 3. The serial dependency is
absolute: all Phase 4B agents need the updated domain interface contracts from Phase 4A to compile.
No Phase 4B agent may start before Phase 4A is committed to `company/dev/mapaper`.

```
Phase 4A — Serial (Kofi) ──────────────────────────────────────── ~2–3 hours
  Interface contract extensions + domain use case updates + SaveUiState skeleton
  Branch: company/dev/mapaper (direct commit — no worktree)
  Output: updated WallpaperRepository.kt, SettingsRepository.kt,
          updated SaveWallpaperUseCase.kt, SetWallpaperUseCase.kt,
          new IsTutorialSeenUseCase.kt, SetTutorialSeenUseCase.kt,
          new IsOnboardingCompletedUseCase.kt, SetOnboardingCompletedUseCase.kt,
          new SaveUiState.kt, OnboardingUiState.kt, TutorialUiState.kt,
          updated DataModule.kt (TUTORIAL_SEEN key + WallpaperRepository binding),
          updated SettingsRepositoryImpl.kt (tutorial seen methods),
          skeleton WallpaperRepositoryImpl.kt

Phase 4B — Parallel Swarm (4 agents) ──────────────────────────── ~3–4 hours (wall clock)
  ┌──────────────────────────────────────────────────────────────────┐
  │  Agent-A (Eng1)    │  Agent-B (Eng2)    │  Agent-C (Eng3)       │  Agent-D (Eng4)   │
  │  Worktree:         │  Worktree:         │  Worktree:            │  Worktree:        │
  │  phase4-save-flow  │  phase4-wallpaper  │  phase4-onboarding    │  phase4-tutorial  │
  │                    │                    │                        │                   │
  │  Tasks 4.01+4.02   │  Tasks 4.03+4.04   │  Task 4.06             │  Task PA-02       │
  │  SaveViewModel.kt  │  WallpaperRepo     │  OnboardingActivity   │  TutorialOverlay  │
  │  PreviewCropScreen │  Impl.kt (fill)    │  OnboardingViewModel  │  TutorialUiState  │
  │  MapScreen.kt      │  DataModule.kt     │  4 Onboarding screens │  MapViewModel     │
  │  (save trigger)    │  (bindings)        │  AndroidManifest.xml  │  (tutorial state) │
  │                    │                    │  strings.xml (+40)    │  SettingsSheet.kt │
  │                    │                    │                        │  strings.xml(+15) │
  └──────────────────────────────────────────────────────────────────┘

Phase 4C — Integration (Kofi) ─────────────────────────────────── ~2 hours
  Merge all four branches; resolve MapScreen.kt and strings.xml conflicts
  Wire Task 4.05 (full FAB → crop → set flow in MapScreen)
  Wire Task 4.07 (MainActivity onboarding guard)
  Write Task 4.08 instrumented tests
  Run assembleDebug; run instrumented tests on Pixel Fold AVD
  Branch: company/dev/mapaper
```

**Agent roles and context handoff (CC-00 L5 — Scoped Handoff Tier):**

All Phase 4B agents receive the following context packet at spawn (Scoped tier from
`core-component-00/context-engineering/patterns/multi-agent-handoff.md`):

1. This Phase 4 Implementation Plan document (full)
2. The updated domain interface files from Phase 4A commit (WallpaperRepository.kt,
   SettingsRepository.kt, all four new use cases, SaveUiState.kt, OnboardingUiState.kt,
   TutorialUiState.kt)
3. The IDS v1.1 sections for their feature area (§5.7 for Agent-A, §5.7 also for Agent-B,
   §6 for Agent-C, §5.9 for Agent-D)
4. The specific task specifications from §7 of this plan for their assigned tasks only
5. The existing codebase file list for their target modules so they can read the files they need

Phase 4B agents do **not** receive each other's task specifications or worktree output.

---

## 4. Git Worktree Strategy

### 4.1 Branch Architecture

```
company/dev/mapaper  (main development branch — Phase 4A and 4C direct commits)
├── agent/eng1/phase4-save-flow       ← Agent-A (Phase 4B)
├── agent/eng2/phase4-wallpaper-impl  ← Agent-B (Phase 4B)
├── agent/eng3/phase4-onboarding      ← Agent-C (Phase 4B)
└── agent/eng4/phase4-tutorial        ← Agent-D (Phase 4B)
```

### 4.2 Worktree Provisioning (Phase 4A exit — Kofi)

```powershell
# Run from the repository root after Phase 4A commit on company/dev/mapaper
git worktree add ..\mapaper-save-flow  -b agent/eng1/phase4-save-flow
git worktree add ..\mapaper-wallpaper  -b agent/eng2/phase4-wallpaper-impl
git worktree add ..\mapaper-onboarding -b agent/eng3/phase4-onboarding
git worktree add ..\mapaper-tutorial   -b agent/eng4/phase4-tutorial
```

Each agent then operates exclusively within its worktree directory and makes all commits to its
own branch.

### 4.3 Phase 4B Commit Format (per agent)

```
agent/<engN>: <verb-phrase> (≤72 chars, imperative, lowercase)

- <discrete change 1>
- <discrete change 2>
- <discrete change 3>
```

A commit with no body (single-line) is a **P2 defect** per `AGENTS.md §8.5`.

### 4.4 Integration Merge Protocol (Phase 4C)

```powershell
# Merge in this order to minimise conflict surface area
git merge --no-ff agent/eng2/phase4-wallpaper-impl  # DataModule + WallpaperRepositoryImpl only
git merge --no-ff agent/eng1/phase4-save-flow        # SaveViewModel + PreviewCropScreen + MapScreen partial
git merge --no-ff agent/eng4/phase4-tutorial         # TutorialOverlay + SettingsSheet + MapScreen partial
git merge --no-ff agent/eng3/phase4-onboarding       # OnboardingActivity + screens + strings + manifest

# Resolve predicted merge conflicts (see §12 Risk Register for full list):
#   1. MapScreen.kt — merge Agent-A save trigger + Agent-D tutorial overlay
#   2. strings.xml  — merge Agent-C onboarding strings + Agent-D tutorial strings
#   3. MapViewModel.kt — Agent-D adds tutorial state; confirm no Agent-A conflict
```

### 4.5 Worktree Cleanup (Phase 4C exit)

```powershell
git worktree remove ..\mapaper-save-flow
git worktree remove ..\mapaper-wallpaper
git worktree remove ..\mapaper-onboarding
git worktree remove ..\mapaper-tutorial
git worktree prune
git branch -d agent/eng1/phase4-save-flow
git branch -d agent/eng2/phase4-wallpaper-impl
git branch -d agent/eng3/phase4-onboarding
git branch -d agent/eng4/phase4-tutorial
```

---

## 5. Phase 4 Task Matrix

| Task  | Description                                             | Agent        | Phase | Depends On             |
| :---- | :------------------------------------------------------ | :----------- | :---- | :--------------------- |
| 4A.01 | Extend SettingsRepository with `isTutorialSeen()`       | Kofi (4A)    | 4A    | Phase 3 exit gate      |
| 4A.02 | Add `TUTORIAL_SEEN` DataStore key; update SettingsImpl  | Kofi (4A)    | 4A    | 4A.01                  |
| 4A.03 | Update WallpaperRepository to accept `Bitmap`           | Kofi (4A)    | 4A    | Phase 3 exit gate      |
| 4A.04 | Update SaveWallpaperUseCase + SetWallpaperUseCase       | Kofi (4A)    | 4A    | 4A.03                  |
| 4A.05 | Add onboarding + tutorial use cases (4 new)             | Kofi (4A)    | 4A    | 4A.01                  |
| 4A.06 | Create SaveUiState, OnboardingUiState, TutorialUiState  | Kofi (4A)    | 4A    | 4A.03                  |
| 4A.07 | Add WallpaperRepository Hilt binding + skeleton impl    | Kofi (4A)    | 4A    | 4A.03                  |
| 4.01  | `SaveViewModel` — PixelCopy capture, state machine      | Agent-A (4B) | 4B    | 4A complete            |
| 4.02  | `PreviewCropScreen` — bitmap display, crop, FLAG_SECURE | Agent-A (4B) | 4B    | 4A complete            |
| 4.03  | `WallpaperRepositoryImpl` — WallpaperManager.setBitmap  | Agent-B (4B) | 4B    | 4A.07                  |
| 4.04  | `WallpaperRepositoryImpl` — MediaStore scoped write     | Agent-B (4B) | 4B    | 4A.07                  |
| 4.06  | `OnboardingActivity` + 3 Compose screens                | Agent-C (4B) | 4B    | 4A.05, 4A.06           |
| PA-02 | `TutorialOverlay` composable (IDS §5.9)                 | Agent-D (4B) | 4B    | 4A.01, 4A.06           |
| 4.05  | Wire full FAB → PreviewCropScreen → set/save flow       | Kofi (4C)    | 4C    | 4.01, 4.02, 4.03, 4.04 |
| 4.07  | `MainActivity` onboarding guard on cold start           | Kofi (4C)    | 4C    | 4.06                   |
| 4.08  | Instrumented tests (FLAG_SECURE, WallpaperManager mock, | Kofi (4C)    | 4C    | 4.05, 4.06, PA-02      |
|       | MediaStore write, onboarding flow, tutorial seen flag)  |              |       |                        |

**Task count by phase:**

- Phase 4A: 7 bootstrap tasks (serial, Kofi) — ~2–3 hours
- Phase 4B: 6 feature tasks (parallel swarm, 4 agents) — ~3–4 hours wall clock
- Phase 4C: 3 integration tasks (serial, Kofi) + build verification — ~2 hours

Total: 16 tasks across 9 official plan items (4.01–4.08 + PA-02).

---

## 6. Module Directory Structure (Post-Phase 4)

New files are marked `[NEW]`. Modified files are marked `[MOD]`.

```
company/project/mapaper/codebase/
├── app/
│   └── src/main/
│       ├── java/io/dev/mapaper/
│       │   ├── MainActivity.kt                               [MOD] onboarding guard
│       │   └── OnboardingActivity.kt                         [NEW]
│       └── res/
│           └── AndroidManifest.xml                           [MOD] declare OnboardingActivity
│
├── domain/
│   └── src/main/kotlin/io/dev/mapaper/domain/
│       ├── repository/
│       │   ├── SettingsRepository.kt                         [MOD] +isTutorialSeen / setTutorialSeen
│       │   └── WallpaperRepository.kt                        [MOD] +Bitmap param on save() / set()
│       └── usecase/
│           ├── settings/
│           │   ├── IsOnboardingCompletedUseCase.kt           [NEW]
│           │   ├── SetOnboardingCompletedUseCase.kt          [NEW]
│           │   ├── IsTutorialSeenUseCase.kt                  [NEW]
│           │   └── SetTutorialSeenUseCase.kt                 [NEW]
│           └── wallpaper/
│               ├── SaveWallpaperUseCase.kt                   [MOD] +Bitmap param
│               └── SetWallpaperUseCase.kt                    [MOD] +Bitmap param
│
├── data/
│   └── src/main/java/io/dev/mapaper/data/
│       ├── di/
│       │   └── DataModule.kt                                 [MOD] TUTORIAL_SEEN key + WallpaperRepo binding
│       └── repository/
│           ├── SettingsRepositoryImpl.kt                     [MOD] isTutorialSeen / setTutorialSeen
│           └── WallpaperRepositoryImpl.kt                    [NEW]
│
└── presentation/
    └── src/main/java/io/dev/mapaper/presentation/
        ├── ui/
        │   ├── state/
        │   │   ├── SaveUiState.kt                            [NEW]
        │   │   ├── OnboardingUiState.kt                      [NEW]
        │   │   └── TutorialUiState.kt                        [NEW]
        │   ├── viewmodel/
        │   │   ├── MapViewModel.kt                           [MOD] tutorial state + save dispatch
        │   │   ├── SaveViewModel.kt                          [NEW]
        │   │   └── OnboardingViewModel.kt                    [NEW]
        │   ├── screen/
        │   │   ├── MapScreen.kt                              [MOD] PreviewCropScreen + TutorialOverlay
        │   │   ├── PreviewCropScreen.kt                      [NEW]
        │   │   └── onboarding/
        │   │       ├── OnboardingHost.kt                     [NEW]
        │   │       ├── WelcomeScreen.kt                      [NEW]
        │   │       ├── FeaturesScreen.kt                     [NEW]
        │   │       └── PickLandmarkScreen.kt                 [NEW]
        │   └── component/
        │       └── tutorial/
        │           └── TutorialOverlay.kt                    [NEW]
        └── res/values/
            └── strings.xml                                   [MOD] +~55 new strings
```

---

## 7. File Specifications by Agent

---

### 7A. Phase 4A — Serial Bootstrap (Kofi)

Phase 4A must be fully committed to `company/dev/mapaper` before any Phase 4B agent starts.

#### 7A.1 `domain/repository/SettingsRepository.kt` — [MOD]

Add two new methods below `setWallpaperTarget()`:

```kotlin
fun isTutorialSeen(): Flow<Boolean>
suspend fun setTutorialSeen(seen: Boolean)
```

No changes to existing methods. The existing `isOnboardingCompleted()` / `setOnboardingCompleted()`
methods remain as-is (they are wrapped in new use cases in Task 4A.05).

#### 7A.2 `data/di/DataModule.kt` — [MOD]

Add a new DataStore key constant to `DataModule` object:

```kotlin
internal val TUTORIAL_SEEN = booleanPreferencesKey("tutorial_seen")
```

Add a new abstract binding to `DataBindingsModule`:

```kotlin
@Binds
@Singleton
abstract fun bindWallpaperRepository(impl: WallpaperRepositoryImpl): WallpaperRepository
```

#### 7A.3 `data/repository/SettingsRepositoryImpl.kt` — [MOD]

Implement the two new interface methods using the existing DataStore pattern already present in
this file for `telemetryEnabled`, `onboardingCompleted`, and `wallpaperTarget`:

```kotlin
override fun isTutorialSeen(): Flow<Boolean> =
    dataStore.data.map { prefs -> prefs[DataModule.TUTORIAL_SEEN] ?: false }

override suspend fun setTutorialSeen(seen: Boolean) {
    dataStore.edit { prefs -> prefs[DataModule.TUTORIAL_SEEN] = seen }
}
```

#### 7A.4 `domain/repository/WallpaperRepository.kt` — [MOD]

Replace the Phase 2 stub signatures with bitmap-carrying signatures:

```kotlin
import android.graphics.Bitmap

interface WallpaperRepository {
    suspend fun save(bitmap: Bitmap, landmarkId: String, filterType: FilterType): WallpaperResult
    suspend fun set(bitmap: Bitmap, target: WallpaperTarget): WallpaperResult
}
```

**Rationale:** `android.graphics.Bitmap` is the canonical image-data type on Android (not a UI
type). Passing it as an explicit parameter keeps the domain interface testable with
`mockk<Bitmap>()` and avoids shared-mutable-state patterns that would violate the L3 harness
boundary principles.

#### 7A.5 `domain/usecase/wallpaper/SaveWallpaperUseCase.kt` — [MOD]

Update to pass the Bitmap through to the repository:

```kotlin
import android.graphics.Bitmap

class SaveWallpaperUseCase @Inject constructor(
    private val wallpaperRepository: WallpaperRepository,
) {
    suspend operator fun invoke(
        bitmap: Bitmap,
        landmarkId: String,
        filterType: FilterType,
    ): WallpaperResult = wallpaperRepository.save(bitmap, landmarkId, filterType)
}
```

Remove the Phase 2 stub comment entirely.

#### 7A.6 `domain/usecase/wallpaper/SetWallpaperUseCase.kt` — [MOD]

Update to pass the Bitmap through to the repository:

```kotlin
import android.graphics.Bitmap

class SetWallpaperUseCase @Inject constructor(
    private val wallpaperRepository: WallpaperRepository,
) {
    suspend operator fun invoke(bitmap: Bitmap, target: WallpaperTarget): WallpaperResult =
        wallpaperRepository.set(bitmap, target)
}
```

#### 7A.7 New Use Cases — `domain/usecase/settings/` — [NEW × 4]

Four thin use case wrappers following the identical pattern to `GetTelemetryConsentUseCase`:

**`IsOnboardingCompletedUseCase.kt`:**

```kotlin
package io.dev.mapaper.domain.usecase.settings

import io.dev.mapaper.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class IsOnboardingCompletedUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<Boolean> = settingsRepository.isOnboardingCompleted()
}
```

**`SetOnboardingCompletedUseCase.kt`:**

```kotlin
package io.dev.mapaper.domain.usecase.settings

import io.dev.mapaper.domain.repository.SettingsRepository
import javax.inject.Inject

class SetOnboardingCompletedUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(completed: Boolean) =
        settingsRepository.setOnboardingCompleted(completed)
}
```

**`IsTutorialSeenUseCase.kt`:**

```kotlin
package io.dev.mapaper.domain.usecase.settings

import io.dev.mapaper.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class IsTutorialSeenUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<Boolean> = settingsRepository.isTutorialSeen()
}
```

**`SetTutorialSeenUseCase.kt`:**

```kotlin
package io.dev.mapaper.domain.usecase.settings

import io.dev.mapaper.domain.repository.SettingsRepository
import javax.inject.Inject

class SetTutorialSeenUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(seen: Boolean) = settingsRepository.setTutorialSeen(seen)
}
```

#### 7A.8 New UiState Classes — `presentation/ui/state/` — [NEW × 3]

**`SaveUiState.kt`:**

```kotlin
package io.dev.mapaper.presentation.ui.state

import android.graphics.Bitmap
import io.dev.mapaper.domain.model.WallpaperTarget

data class SaveUiState(
    val capturedBitmap: Bitmap? = null,
    val wallpaperTarget: WallpaperTarget = WallpaperTarget.HOME,
    val isSaving: Boolean = false,
    val saveResult: SaveResult? = null,
)

sealed class SaveResult {
    data object WallpaperSet : SaveResult()
    data object SavedToGallery : SaveResult()
    data class Error(val message: String) : SaveResult()
}
```

**`OnboardingUiState.kt`:**

```kotlin
package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.Landmark

data class OnboardingUiState(
    val currentPage: Int = 0,
    val heroLandmarks: List<Landmark> = emptyList(),
    val selectedLandmarkId: String? = null,
    val isLoading: Boolean = true,
)
```

**`TutorialUiState.kt`:**

```kotlin
package io.dev.mapaper.presentation.ui.state

data class TutorialUiState(
    val isVisible: Boolean = false,
    val currentStep: Int = 0,
)
```

#### 7A.9 `data/repository/WallpaperRepositoryImpl.kt` — Skeleton [NEW]

Create a compilable skeleton with `TODO()` bodies for Agent-B to fill. The binding must exist so
the project compiles after Phase 4A even before Agent-B implements the methods.

```kotlin
package io.dev.mapaper.data.repository

import android.content.Context
import android.graphics.Bitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.WallpaperResult
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.domain.repository.WallpaperRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WallpaperRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : WallpaperRepository {

    override suspend fun save(
        bitmap: Bitmap,
        landmarkId: String,
        filterType: FilterType,
    ): WallpaperResult = TODO("Phase 4B Agent-B: MediaStore scoped write")

    override suspend fun set(
        bitmap: Bitmap,
        target: WallpaperTarget,
    ): WallpaperResult = TODO("Phase 4B Agent-B: WallpaperManager.setBitmap")
}
```

---

### 7B. Agent-A — Save+Set Flow (Tasks 4.01 + 4.02)

**Worktree:** `agent/eng1/phase4-save-flow`  
**Branch base:** `company/dev/mapaper` (post Phase 4A commit)

#### 7B.1 `presentation/ui/viewmodel/SaveViewModel.kt` — [NEW]

`SaveViewModel` owns the PixelCopy coroutine bridge, the captured Bitmap lifecycle, and the
dispatch to `SaveWallpaperUseCase` / `SetWallpaperUseCase`. It has no knowledge of the Android
`Window` object — the Compose composable passes the `View` reference as a parameter to the
capture function.

```kotlin
package io.dev.mapaper.presentation.ui.viewmodel

import android.graphics.Bitmap
import android.graphics.PixelCopy
import android.view.View
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.domain.usecase.wallpaper.SaveWallpaperUseCase
import io.dev.mapaper.domain.usecase.wallpaper.SetWallpaperUseCase
import io.dev.mapaper.domain.repository.SettingsRepository
import io.dev.mapaper.presentation.ui.state.SaveResult
import io.dev.mapaper.presentation.ui.state.SaveUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import kotlin.coroutines.resume

@HiltViewModel
class SaveViewModel @Inject constructor(
    private val saveWallpaperUseCase: SaveWallpaperUseCase,
    private val setWallpaperUseCase: SetWallpaperUseCase,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SaveUiState())
    val uiState: StateFlow<SaveUiState> = _uiState.asStateFlow()

    /**
     * Captures the map surface via PixelCopy.request(). Call this from the Compose layer,
     * passing the root View of the window so PixelCopy can locate the Window reference.
     *
     * The current wallpaper target is read from DataStore before the capture begins so the
     * PreviewCropScreen always shows the correct picker selection on first open.
     */
    fun captureMap(rootView: View, landmark: Landmark, filterType: FilterType) {
        viewModelScope.launch {
            val target = settingsRepository.getWallpaperTarget().first()
            _uiState.update { it.copy(isSaving = true, wallpaperTarget = target, capturedBitmap = null) }
            val result = runCatching { performPixelCopy(rootView) }
            result.onSuccess { bitmap ->
                _uiState.update { it.copy(capturedBitmap = bitmap) }
            }
            result.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveResult = SaveResult.Error(throwable.message ?: "Capture failed"),
                    )
                }
            }
        }
    }

    /**
     * Wraps PixelCopy.request() in a suspendCancellableCoroutine so it participates in
     * structured concurrency. The 3-second timeout is the harness boundary (L3 — error_boundary
     * pattern): any GPU-pipeline stall that exceeds this is surfaced as a Failure, not a hang.
     */
    private suspend fun performPixelCopy(rootView: View): Bitmap = withTimeout(3_000) {
        suspendCancellableCoroutine { continuation ->
            val bitmap = Bitmap.createBitmap(rootView.width, rootView.height, Bitmap.Config.ARGB_8888)
            PixelCopy.request(
                rootView.context.getSystemService(android.view.WindowManager::class.java)
                    .let { rootView.rootView.let { v -> v } }
                    .let { rootView },
                bitmap,
                { copyResult ->
                    if (copyResult == PixelCopy.SUCCESS) {
                        continuation.resume(bitmap)
                    } else {
                        continuation.cancel(IllegalStateException("PixelCopy failed: $copyResult"))
                    }
                },
                android.os.Handler(android.os.Looper.getMainLooper()),
            )
        }
    }

    fun setWallpaperTarget(target: WallpaperTarget) {
        viewModelScope.launch {
            settingsRepository.setWallpaperTarget(target)
            _uiState.update { it.copy(wallpaperTarget = target) }
        }
    }

    /**
     * Called when the user taps "Set Wallpaper" on the PreviewCropScreen.
     * Sets the wallpaper and saves to gallery in parallel, then reports the combined result.
     */
    fun confirmSave(landmark: Landmark, filterType: FilterType) {
        val bitmap = _uiState.value.capturedBitmap ?: return
        val target = _uiState.value.wallpaperTarget
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val setResult = setWallpaperUseCase(bitmap, target)
            val saveResult = saveWallpaperUseCase(bitmap, landmark.id, filterType)
            val finalResult = when {
                setResult is io.dev.mapaper.domain.model.WallpaperResult.Success -> SaveResult.WallpaperSet
                saveResult is io.dev.mapaper.domain.model.WallpaperResult.Success -> SaveResult.SavedToGallery
                else -> SaveResult.Error(
                    (setResult as? io.dev.mapaper.domain.model.WallpaperResult.Failure)?.reason ?: "Unknown error"
                )
            }
            _uiState.update { it.copy(isSaving = false, saveResult = finalResult) }
        }
    }

    fun cancelSave() {
        _uiState.update { SaveUiState() }
    }

    fun clearResult() {
        _uiState.update { it.copy(saveResult = null) }
    }
}
```

**Important PixelCopy implementation note for Agent-A:** The `PixelCopy.request()` call above
uses the overload that takes a `View` source rectangle. On API 33+ (minSdk), the simplified
`PixelCopy.request(Window, Rect?, Consumer, Executor)` overload is available (API 34+). Since
minSdk = 33, the agent must use the `PixelCopy.request(Window, Bitmap, PixelCopy.OnPixelCopyFinishedListener,
Handler)` overload with the `Window` obtained from `rootView.phoneWindow` via reflection — or use
`rootView.context as Activity` to get the `Window`. The Activity reference is available in the
Compose context via `LocalContext.current as ComponentActivity`. Agent-A must verify the exact
PixelCopy API surface for API 33 and use the correct overload.

#### 7B.2 `presentation/ui/screen/PreviewCropScreen.kt` — [NEW]

Full-screen overlay composable that shows the captured bitmap for preview and crop, applies
`FLAG_SECURE` to the window (ADR-007), and provides the "Where" picker and action buttons.

Per IDS §5.7 Step 7b: this screen shows "SAVE AS WALLPAPER" as the title (uppercase, Bonheur
Royale or Google Sans Flex — check IDS), a pan/zoom cropping area, a "Where" segmented control
(Home + Lock / Home Only / Lock Only), a primary "Set Wallpaper" CTA button in amber bronze
`#E8A74B`, and a secondary "Save to Gallery" text button. The screen background is opaque dark
`BgDeep` (`#0D0D0D`) to match the Cartographic Luxe dark theme.

```kotlin
package io.dev.mapaper.presentation.ui.screen

import android.app.Activity
import android.graphics.Bitmap
import android.view.WindowManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.presentation.theme.Amber
import io.dev.mapaper.presentation.theme.BgDeep

/**
 * Full-screen preview and crop overlay (IDS §5.7 Step 7b).
 * FLAG_SECURE is applied here per ADR-007 — this is the ONLY screen where it is applied.
 * Bitmap pan/zoom is handled via a simple [detectTransformGestures] gesture detector.
 */
@Composable
fun PreviewCropScreen(
    bitmap: Bitmap,
    wallpaperTarget: WallpaperTarget,
    isSaving: Boolean,
    onTargetChanged: (WallpaperTarget) -> Unit,
    onConfirm: () -> Unit,
    onSaveToGallery: () -> Unit,
    onCancel: () -> Unit,
) {
    // Apply FLAG_SECURE for the duration this composable is in the composition (ADR-007).
    // Cleared by DisposableEffect when PreviewCropScreen leaves the composition.
    val activity = LocalContext.current as? Activity
    DisposableEffect(Unit) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep),
    ) {
        // Bitmap display with pinch-to-zoom and pan (IDS §5.7 Step 7b "pan/zoom")
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 5f)
                        offsetX += pan.x
                        offsetY += pan.y
                    }
                }
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offsetX,
                    translationY = offsetY,
                ),
        )

        // Top bar: title + close button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.save_preview_title),
                style = MaterialTheme.typography.titleMedium,
                color = androidx.compose.ui.graphics.Color.White,
            )
            IconButton(onClick = onCancel) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Close,
                    contentDescription = stringResource(R.string.save_preview_close_cd),
                    tint = androidx.compose.ui.graphics.Color.White,
                )
            }
        }

        // Bottom controls: "Where" picker + action buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WallpaperTargetPicker(
                selected = wallpaperTarget,
                onSelected = onTargetChanged,
            )
            Button(
                onClick = onConfirm,
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Amber,
                    contentColor = androidx.compose.ui.graphics.Color.Black,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = androidx.compose.ui.graphics.Color.Black,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(stringResource(R.string.save_preview_set_wallpaper))
                }
            }
            TextButton(
                onClick = onSaveToGallery,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.save_preview_save_gallery),
                    color = Amber,
                )
            }
        }
    }
}

/**
 * Three-option segmented control for wallpaper target selection (IDS §5.7 Step 7b "Where").
 * Home+Lock is default per WallpaperTarget.HOME ordering (IDS §5.7, ADR-002).
 */
@Composable
private fun WallpaperTargetPicker(
    selected: WallpaperTarget,
    onSelected: (WallpaperTarget) -> Unit,
) {
    val options = listOf(
        WallpaperTarget.BOTH to stringResource(R.string.save_target_both),
        WallpaperTarget.HOME to stringResource(R.string.save_target_home),
        WallpaperTarget.LOCK to stringResource(R.string.save_target_lock),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEach { (target, label) ->
            FilterChip(
                selected = selected == target,
                onClick = { onSelected(target) },
                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Amber,
                    selectedLabelColor = androidx.compose.ui.graphics.Color.Black,
                ),
                modifier = Modifier.weight(1f),
            )
        }
    }
}
```

**Note for Agent-A on `MapScreen.kt` modification:** Agent-A must add the `PreviewCropScreen`
overlay to `MapScreen.kt` as an `AnimatedVisibility` block triggered by `mapUiState.isSaving`.
This replaces the existing stub `mapViewModel.startSave()` / `cancelSave()` pair. The save flow
is initiated by `onSaveWallpaper` lambda calls in `BottomChrome` and `ControlRail`. The
`SaveViewModel` is obtained via `hiltViewModel()` alongside the existing ViewModels in
`MapScreen`. The chrome alpha-fade (IDS §5.7 Step 7a: all chrome α=0 for PixelCopy) is handled
by a `LaunchedEffect` on `mapUiState.isSaving` that sets chrome invisible before dispatching
`saveViewModel.captureMap()`.

---

### 7C. Agent-B — Wallpaper Repository Implementation (Tasks 4.03 + 4.04)

**Worktree:** `agent/eng2/phase4-wallpaper-impl`  
**Branch base:** `company/dev/mapaper` (post Phase 4A commit)

Agent-B fills in the `WallpaperRepositoryImpl.kt` skeleton from Phase 4A with the production
`WallpaperManager.setBitmap()` and `MediaStore` implementations.

#### 7C.1 `WallpaperRepositoryImpl.kt` — Production Implementation [NEW, fills skeleton]

**Task 4.03 — `set()` implementation (WallpaperManager):**

The `WallpaperManager.setBitmap(bitmap, null, true, which)` call maps `WallpaperTarget` to the
correct `which` flags from `WallpaperManager.FLAG_SYSTEM` (home screen) and
`WallpaperManager.FLAG_LOCK` (lock screen). Per IDS §5.7 Step 7b, `BOTH` sets both screens.
The call is made on the IO dispatcher via `withContext(Dispatchers.IO)`.

```kotlin
override suspend fun set(bitmap: Bitmap, target: WallpaperTarget): WallpaperResult =
    withContext(Dispatchers.IO) {
        runCatching {
            val manager = WallpaperManager.getInstance(context)
            val which = when (target) {
                WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
            }
            manager.setBitmap(bitmap, null, true, which)
            WallpaperResult.Success()
        }.getOrElse { throwable ->
            WallpaperResult.Failure(throwable.message ?: "WallpaperManager failed")
        }
    }
```

**Task 4.04 — `save()` implementation (MediaStore scoped write):**

Scoped storage API (API 29+, fully available at minSdk 33). No `WRITE_EXTERNAL_STORAGE` permission
is needed or requested. The file is written to `Pictures/Mapaper/` under the `MediaStore.Images`
collection. The filename is `mapaper_<landmarkId>_<filter>_<timestamp>.jpg`.

```kotlin
override suspend fun save(
    bitmap: Bitmap,
    landmarkId: String,
    filterType: FilterType,
): WallpaperResult = withContext(Dispatchers.IO) {
    runCatching {
        val filename = "mapaper_${landmarkId}_${filterType.name.lowercase()}_${System.currentTimeMillis()}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Mapaper")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("MediaStore insert returned null URI")
        resolver.openOutputStream(uri)?.use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)
        } ?: throw IOException("Failed to open MediaStore output stream")
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        WallpaperResult.Success()
    }.getOrElse { throwable ->
        WallpaperResult.Failure(throwable.message ?: "Gallery save failed")
    }
}
```

Agent-B must add `java.io.IOException` and `android.provider.MediaStore` imports. No manifest
permission changes are needed for scoped storage on API 33+.

---

### 7D. Agent-C — Onboarding Flow (Task 4.06)

**Worktree:** `agent/eng3/phase4-onboarding`  
**Branch base:** `company/dev/mapaper` (post Phase 4A commit)

#### 7D.1 `app/src/main/java/io/dev/mapaper/OnboardingActivity.kt` — [NEW]

```kotlin
package io.dev.mapaper

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.ui.screen.onboarding.OnboardingHost

@AndroidEntryPoint
class OnboardingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MapaperTheme {
                OnboardingHost(
                    onFinish = { selectedLandmarkId ->
                        startActivity(
                            Intent(this, MainActivity::class.java).apply {
                                putExtra(MainActivity.EXTRA_INITIAL_LANDMARK, selectedLandmarkId)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            },
                        )
                    },
                )
            }
        }
    }
}
```

#### 7D.2 `AndroidManifest.xml` — [MOD]

Add `OnboardingActivity` declaration below `MainActivity`. It is **not** the launcher activity
(`android:exported="false"` per the security constraint in `CLAUDE.md §5`):

```xml
<activity
    android:name=".OnboardingActivity"
    android:exported="false"
    android:windowSoftInputMode="adjustResize" />
```

#### 7D.3 `presentation/ui/viewmodel/OnboardingViewModel.kt` — [NEW]

```kotlin
package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.usecase.landmark.GetFeaturedLandmarksUseCase
import io.dev.mapaper.domain.usecase.settings.SetOnboardingCompletedUseCase
import io.dev.mapaper.presentation.ui.state.OnboardingUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val getFeaturedLandmarksUseCase: GetFeaturedLandmarksUseCase,
    private val setOnboardingCompletedUseCase: SetOnboardingCompletedUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val landmarks = getFeaturedLandmarksUseCase()
            _uiState.update { it.copy(heroLandmarks = landmarks, isLoading = false) }
        }
    }

    fun selectLandmark(landmarkId: String) {
        _uiState.update { it.copy(selectedLandmarkId = landmarkId) }
    }

    fun nextPage() {
        _uiState.update { it.copy(currentPage = it.currentPage + 1) }
    }

    fun previousPage() {
        _uiState.update { it.copy(currentPage = (it.currentPage - 1).coerceAtLeast(0)) }
    }

    fun completeOnboarding(onFinish: (String?) -> Unit) {
        viewModelScope.launch {
            setOnboardingCompletedUseCase(true)
            onFinish(_uiState.value.selectedLandmarkId)
        }
    }
}
```

#### 7D.4 `presentation/ui/screen/onboarding/OnboardingHost.kt` — [NEW]

A simple host composable that drives page navigation by reading `OnboardingUiState.currentPage`
and showing the correct child screen:

```kotlin
package io.dev.mapaper.presentation.ui.screen.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.presentation.ui.viewmodel.OnboardingViewModel

@Composable
fun OnboardingHost(
    onFinish: (String?) -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (uiState.currentPage) {
        0 -> WelcomeScreen(
            onGetStarted = viewModel::nextPage,
        )
        1 -> FeaturesScreen(
            onChooseLandmark = viewModel::nextPage,
            onBack = viewModel::previousPage,
        )
        2 -> PickLandmarkScreen(
            heroLandmarks = uiState.heroLandmarks,
            selectedLandmarkId = uiState.selectedLandmarkId,
            isLoading = uiState.isLoading,
            onTileTap = viewModel::selectLandmark,
            onStartExploring = { viewModel.completeOnboarding(onFinish) },
            onBack = viewModel::previousPage,
        )
        else -> viewModel.completeOnboarding(onFinish)
    }
}
```

#### 7D.5 `WelcomeScreen.kt` — [NEW] (IDS §6, Screen 1)

Displays the MAPAPER wordmark in Bonheur Royale, an amber gradient hero area, tagline text, and
a "Get Started" CTA button in amber bronze. Full-bleed dark background.

Key string keys (ADR-005 dot-notation):

- `onboarding.welcome.title` — "MAPAPER"
- `onboarding.welcome.tagline` — "3D Landmarks. Cinematic Filters. Your Wallpaper."
- `onboarding.welcome.cta` — "Get Started"

#### 7D.6 `FeaturesScreen.kt` — [NEW] (IDS §6, Screen 2)

Displays three feature items with icon + headline + body text, in Cartographic Luxe style:

| Feature item      | Icon    | Headline string key                      | Body string key                      |
| :---------------- | :------ | :--------------------------------------- | :----------------------------------- |
| Cinematic Filters | 🎨 icon | `onboarding.features.filters.headline`   | `onboarding.features.filters.body`   |
| Explore Landmarks | 🗺️ icon | `onboarding.features.landmarks.headline` | `onboarding.features.landmarks.body` |
| Set as Wallpaper  | 📱 icon | `onboarding.features.wallpaper.headline` | `onboarding.features.wallpaper.body` |

CTA: `onboarding.features.cta` — "Choose Your First Landmark"  
Back button: `onboarding.back_cd`

#### 7D.7 `PickLandmarkScreen.kt` — [NEW] (IDS §6, Screen 3)

Displays the nine hero tiles in a 3×3 `LazyVerticalGrid`. Tapping a tile selects it with an
amber outline border. "Start Exploring" CTA is enabled only when a tile is selected.

**Nine hero tiles (CDO-selected, IDS §6 Screen 3):**

| #   | Landmark             | City, Country      | `landmarks.json` `id` key |
| :-- | :------------------- | :----------------- | :------------------------ |
| 1   | Eiffel Tower         | Paris, France      | `eiffel-tower`            |
| 2   | Frauenkirche ⭐      | Munich, Germany    | `frauenkirche-munich`     |
| 3   | Tokyo Tower ⭐       | Tokyo, Japan       | `tokyo-tower`             |
| 4   | Statue of Liberty ⭐ | New York City, USA | `statue-of-liberty`       |
| 5   | Sydney Opera House   | Sydney, Australia  | `sydney-opera-house`      |
| 6   | Sagrada Família      | Barcelona, Spain   | `sagrada-familia`         |
| 7   | Big Ben              | London, UK         | `big-ben`                 |
| 8   | Colosseum            | Rome, Italy        | `colosseum`               |
| 9   | Burj Khalifa         | Dubai, UAE         | `burj-khalifa`            |

The landmark IDs in the table above are the **presumed** `id` field values from `landmarks.json`.
Agent-C must verify the exact `id` values by reading `resources/data/landmarks.json` before
using them. If `OnboardingViewModel.getFeaturedLandmarksUseCase()` returns fewer than 9 results,
Agent-C must investigate and use the first N featured results available.

Key string keys:

- `onboarding.pick.title` — "Pick Your First Landmark"
- `onboarding.pick.subtitle` — "You can always change this later"
- `onboarding.pick.cta` — "Start Exploring"
- `onboarding.back_cd` — back button content description

#### 7D.8 New strings to be added to `strings.xml`

Agent-C must add all onboarding strings with dot-notation keys converted to underscore resource
names per ADR-005 (dots → underscores in Android resource IDs):

```xml
<!-- Onboarding — Welcome screen -->
<string name="onboarding_welcome_title">MAPAPER</string>
<string name="onboarding_welcome_tagline">3D Landmarks. Cinematic Filters. Your Wallpaper.</string>
<string name="onboarding_welcome_cta">Get Started</string>

<!-- Onboarding — Features screen -->
<string name="onboarding_features_filters_headline">Cinematic Filters</string>
<string name="onboarding_features_filters_body">14 photography-grade filters. Apply in real time.</string>
<string name="onboarding_features_landmarks_headline">Explore Landmarks</string>
<string name="onboarding_features_landmarks_body">350 iconic places from every corner of the world.</string>
<string name="onboarding_features_wallpaper_headline">Set as Wallpaper</string>
<string name="onboarding_features_wallpaper_body">One tap. Your home screen becomes a masterpiece.</string>
<string name="onboarding_features_cta">Choose Your First Landmark</string>

<!-- Onboarding — Pick Landmark screen -->
<string name="onboarding_pick_title">Pick Your First Landmark</string>
<string name="onboarding_pick_subtitle">You can always change this later</string>
<string name="onboarding_pick_cta">Start Exploring</string>

<!-- Shared onboarding -->
<string name="onboarding_back_cd">Go back</string>
<string name="onboarding_skip_cd">Skip</string>
```

Agent-C should add approximately 15–20 strings in total. The exact copy may be refined by the CDO
in the design review (Phase 4 exit gate).

---

### 7E. Agent-D — Tutorial Overlay (Task PA-02)

**Worktree:** `agent/eng4/phase4-tutorial`  
**Branch base:** `company/dev/mapaper` (post Phase 4A commit)

#### 7E.1 `presentation/ui/component/tutorial/TutorialOverlay.kt` — [NEW]

Per IDS §5.9 (PA-02): three-step modal; auto-shown 600 ms after first launch if `mp_tutorial_seen`
is not set; replayable from Settings → Help; backdrop scrim at 65% opacity; amber "Got it! ✓" on
step 3; ✕ close button always visible.

The three steps (IDS §5.9):

1. 🎨 **Cinematic Filters** — "Swipe the filter strip to apply photography-grade effects"
2. 🗺️ **Explore Landmarks** — "Browse 350 iconic landmarks from around the world"
3. 📱 **Set as Wallpaper** — "Tap the save button to set any scene as your wallpaper"

```kotlin
package io.dev.mapaper.presentation.ui.component.tutorial

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.theme.Amber
import io.dev.mapaper.presentation.theme.BgDeep

/**
 * Three-step tutorial overlay (IDS §5.9, PA-02).
 * Rendered above the map chrome in MapScreen, triggered by [TutorialUiState.isVisible].
 * FLAG_SECURE is NOT applied here — only on PreviewCropScreen (ADR-007).
 */
@Composable
fun TutorialOverlay(
    currentStep: Int,
    isVisible: Boolean,
    onClose: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onGotIt: () -> Unit,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BgDeep),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Close,
                            contentDescription = stringResource(R.string.tutorial_close_cd),
                            tint = Color.White,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        val (emoji, headline, body) = when (currentStep) {
                            0 -> Triple(
                                stringResource(R.string.tutorial_step1_emoji),
                                stringResource(R.string.tutorial_step1_headline),
                                stringResource(R.string.tutorial_step1_body),
                            )
                            1 -> Triple(
                                stringResource(R.string.tutorial_step2_emoji),
                                stringResource(R.string.tutorial_step2_headline),
                                stringResource(R.string.tutorial_step2_body),
                            )
                            else -> Triple(
                                stringResource(R.string.tutorial_step3_emoji),
                                stringResource(R.string.tutorial_step3_headline),
                                stringResource(R.string.tutorial_step3_body),
                            )
                        }
                        Text(emoji, style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
                        Text(
                            headline,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                        )

                        // Step indicator dots
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(3) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(if (index == currentStep) 10.dp else 6.dp)
                                        .background(
                                            if (index == currentStep) Amber else Color.White.copy(alpha = 0.3f),
                                            RoundedCornerShape(50),
                                        ),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (currentStep > 0) {
                                TextButton(onClick = onBack) {
                                    Text(stringResource(R.string.tutorial_back), color = Color.White.copy(alpha = 0.7f))
                                }
                            } else {
                                Spacer(Modifier.width(64.dp))
                            }
                            if (currentStep < 2) {
                                Button(
                                    onClick = onNext,
                                    colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Color.Black),
                                ) {
                                    Text(stringResource(R.string.tutorial_next))
                                }
                            } else {
                                Button(
                                    onClick = onGotIt,
                                    colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Color.Black),
                                ) {
                                    Text(stringResource(R.string.tutorial_got_it))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
```

#### 7E.2 `presentation/ui/viewmodel/MapViewModel.kt` — [MOD]

Agent-D adds tutorial state management to `MapViewModel`. The existing `MapViewModel` already
has `isSaving` in `MapUiState` — the tutorial state is kept separate in `TutorialUiState` to
honour single-responsibility. Agent-D adds:

1. Inject `IsTutorialSeenUseCase` and `SetTutorialSeenUseCase`
2. Add `private val _tutorialState = MutableStateFlow(TutorialUiState())`
3. Add `val tutorialState: StateFlow<TutorialUiState> = _tutorialState.asStateFlow()`
4. In `init {}`, collect `isTutorialSeenUseCase()` — after a 600 ms delay, if `false`, set
   `_tutorialState.update { it.copy(isVisible = true) }`
5. Add `fun dismissTutorial()` — sets `mp_tutorial_seen = true` via `setTutorialSeenUseCase`,
   sets `isVisible = false`
6. Add `fun nextTutorialStep()` — increments `currentStep` up to 2
7. Add `fun previousTutorialStep()` — decrements `currentStep` down to 0
8. Add `fun replayTutorial()` — resets `currentStep = 0`, sets `isVisible = true`

The 600 ms delay is implemented with `delay(600L)` inside `viewModelScope.launch`.

#### 7E.3 `presentation/ui/component/settings/SettingsSheet.kt` — [MOD]

Agent-D adds a "Help" section with a "Replay Tutorial" list item below the existing "About"
section. The item fires `onReplayTutorial` callback, which the `SettingsSheet` caller
(`MapScreen`) forwards to `mapViewModel.replayTutorial()`.

```kotlin
// Approximate change — exact surrounding context must be read before editing
SettingsSection(title = stringResource(R.string.settings_help_title)) {
    SettingsRowClickable(
        label = stringResource(R.string.settings_help_replay_tutorial),
        onClick = onReplayTutorial,
    )
}
```

Agent-D adds the `onReplayTutorial: () -> Unit` parameter to the `SettingsSheet` composable.

#### 7E.4 Tutorial strings to be added to `strings.xml`

```xml
<!-- Tutorial Overlay (PA-02, IDS §5.9) -->
<string name="tutorial_step1_emoji">🎨</string>
<string name="tutorial_step1_headline">Cinematic Filters</string>
<string name="tutorial_step1_body">Swipe the filter strip to apply photography-grade effects in real time.</string>
<string name="tutorial_step2_emoji">🗺️</string>
<string name="tutorial_step2_headline">Explore Landmarks</string>
<string name="tutorial_step2_body">Browse 350 iconic landmarks from every corner of the world.</string>
<string name="tutorial_step3_emoji">📱</string>
<string name="tutorial_step3_headline">Set as Wallpaper</string>
<string name="tutorial_step3_body">Tap the save button to set any scene as your wallpaper in one tap.</string>
<string name="tutorial_close_cd">Close tutorial</string>
<string name="tutorial_back">Back</string>
<string name="tutorial_next">Next</string>
<string name="tutorial_got_it">Got it! ✓</string>
<string name="tutorial_skip">Skip</string>

<!-- Settings — Help section -->
<string name="settings_help_title">Help</string>
<string name="settings_help_replay_tutorial">Replay Tutorial</string>
```

Also add save flow strings:

```xml
<!-- Save flow (PreviewCropScreen — IDS §5.7) -->
<string name="save_preview_title">SAVE AS WALLPAPER</string>
<string name="save_preview_close_cd">Cancel save</string>
<string name="save_preview_set_wallpaper">Set Wallpaper</string>
<string name="save_preview_save_gallery">Save to Gallery</string>
<string name="save_target_both">Home + Lock</string>
<string name="save_target_home">Home Only</string>
<string name="save_target_lock">Lock Only</string>
```

**Note:** The save flow strings are authored by Agent-D to avoid a strings.xml conflict with
Agent-A. Agent-A must NOT add any strings to `strings.xml`. Agent-D adds all save flow strings
and all tutorial strings. Agent-C adds all onboarding strings. This separation eliminates
strings.xml merge conflicts between the two agents that write most strings.

---

## 8. Integration Protocol (Phase 4C)

Phase 4C is executed by Kofi after all four Phase 4B branches have their final commits.

### 8.1 Merge Order and Conflict Resolution

**Step 1 — Merge Agent-B (wallpaper impl):**

- Files changed: `WallpaperRepositoryImpl.kt` (fill), `DataModule.kt` (WallpaperRepository
  binding already present from Phase 4A — Agent-B must not re-add it; verify before merging)
- Expected conflicts: None (Agent-B only fills `WallpaperRepositoryImpl.kt` bodies)

**Step 2 — Merge Agent-A (save flow):**

- Files changed: `SaveViewModel.kt` (new), `PreviewCropScreen.kt` (new), `MapScreen.kt` (partial)
- `MapScreen.kt` change: adds `SaveViewModel` injection + `PreviewCropScreen` animated overlay +
  `LaunchedEffect` for chrome alpha-fade
- Expected conflicts: None at this merge step (Agent-D not yet merged)

**Step 3 — Merge Agent-D (tutorial):**

- Files changed: `TutorialOverlay.kt` (new), `TutorialUiState.kt` (in Phase 4A — already present),
  `MapViewModel.kt` (tutorial state additions), `SettingsSheet.kt` (Help section), `strings.xml`
  (tutorial + save flow strings)
- **Predicted `MapScreen.kt` conflict:** Agent-A added `PreviewCropScreen` overlay and
  `saveViewModel` injection. Agent-D adds `TutorialOverlay` composable and `tutorialState`
  collection. Kofi must manually merge these additions. Resolution strategy: both `SaveViewModel`
  and the tutorial `StateFlow` are collected at the top of `MapScreen`; `PreviewCropScreen` is
  added as a final `AnimatedVisibility` in the `Box`; `TutorialOverlay` is added above or below
  it. No logical conflict — it is a mechanical merge.

**Step 4 — Merge Agent-C (onboarding):**

- Files changed: `OnboardingActivity.kt` (new), `OnboardingViewModel.kt` (new),
  `OnboardingHost.kt` (new), `WelcomeScreen.kt` (new), `FeaturesScreen.kt` (new),
  `PickLandmarkScreen.kt` (new), `AndroidManifest.xml` (OnboardingActivity declaration),
  `strings.xml` (onboarding strings only)
- **Predicted `strings.xml` conflict:** Agent-C adds onboarding strings; Agent-D added tutorial +
  save strings in Step 3. Kofi must manually place Agent-C's onboarding strings below Agent-D's
  additions, grouping by feature section. No string key conflicts are expected.
- `AndroidManifest.xml`: Agent-C adds one `<activity>` element — low conflict risk.

### 8.2 Task 4.05 — Full Flow Wiring (Kofi, 4C direct commit)

After all merges, Kofi wires the complete FAB → capture → crop → confirm flow in `MapScreen.kt`:

1. `onSaveWallpaper` lambda in `BottomChrome` and `ControlRail` calls:
   - `mapViewModel.startSave()` (sets `isChromeVisible = false` and `isSaving = true`)
   - After chrome fade delay: `saveViewModel.captureMap(rootView, landmark, filterType)`
2. `saveUiState.capturedBitmap != null` → show `PreviewCropScreen` overlay
3. `onConfirm` in `PreviewCropScreen` → `saveViewModel.confirmSave(landmark, filterType)`
4. `onSaveToGallery` → `saveWallpaperUseCase` only (no wallpaper set)
5. `onCancel` → `saveViewModel.cancelSave()` + `mapViewModel.cancelSave()`
6. `saveUiState.saveResult != null` → show Snackbar, call `saveViewModel.clearResult()`

**Chrome alpha-fade for PixelCopy (IDS §5.7 Step 7a):** A `LaunchedEffect(saveUiState.isSaving)`
sets `isChromeVisible = false` when `isSaving = true` so that chrome UI elements are not captured
in the screenshot. The `AttributionChip` alpha is also set to `0f` via `mapViewModel` state.
Chrome is restored to `isChromeVisible = true` when `saveResult` arrives or on cancel.

### 8.3 Task 4.07 — MainActivity Onboarding Guard (Kofi, 4C direct commit)

`MainActivity.onCreate()` checks `isOnboardingCompleted()` on the IO dispatcher and redirects to
`OnboardingActivity` if `false`. The check is fast (single DataStore read) and completes before
`setContent` in the normal case. For the first-launch case, the activity is redirected before any
Compose content is set.

```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_INITIAL_LANDMARK = "initial_landmark_id"
    }

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            val onboardingDone = settingsRepository.isOnboardingCompleted().first()
            if (!onboardingDone) {
                startActivity(Intent(this@MainActivity, OnboardingActivity::class.java))
                finish()
                return@launch
            }
            val initialLandmarkId = intent.getStringExtra(EXTRA_INITIAL_LANDMARK)
            setContent {
                MapaperTheme {
                    MapScreen(initialLandmarkId = initialLandmarkId)
                }
            }
        }
    }
}
```

`MapScreen` must accept an optional `initialLandmarkId: String?` parameter and pass it to
`MapViewModel.navigateToLandmark(id)` via a `LaunchedEffect(initialLandmarkId)` on startup.

### 8.4 Task 4.08 — Instrumented Tests (Kofi, 4C direct commit)

Four instrumented tests added to `app/src/androidTest/`:

| Test class             | What it verifies                                                                     |
| :--------------------- | :----------------------------------------------------------------------------------- |
| `FlagSecureTest`       | `PreviewCropScreen` window has `FLAG_SECURE` set; `MapScreen` does NOT               |
| `WallpaperManagerTest` | Mock `WallpaperManager` receives correct `FLAG_SYSTEM` / `FLAG_LOCK` flags           |
| `MediaStoreWriteTest`  | File appears in `Pictures/Mapaper/` after `WallpaperRepositoryImpl.save()` call      |
| `OnboardingFlowTest`   | Guard: cold start without flag → `OnboardingActivity`; with flag → `MainActivity`    |
| `TutorialSeenFlagTest` | Dismissing overlay writes `tutorial_seen = true`; replay from Settings shows overlay |

Tests use `MockK`, `Hilt testing` (`@HiltAndroidTest`, `HiltAndroidRule`), and `Espresso` for
UI assertions where applicable.

---

## 9. Interface and Dependency Contract Table

This table defines the type signatures that Phase 4A must lock before Phase 4B starts. All
Phase 4B agents are blocked on this contract.

| Interface / Class                        | Method / Property                                                      | Returns                  | Provided By |
| :--------------------------------------- | :--------------------------------------------------------------------- | :----------------------- | :---------- |
| `SettingsRepository`                     | `isTutorialSeen(): Flow<Boolean>`                                      | Flow of Boolean          | Phase 4A    |
| `SettingsRepository`                     | `suspend setTutorialSeen(seen: Boolean)`                               | Unit                     | Phase 4A    |
| `WallpaperRepository`                    | `suspend save(bitmap, landmarkId, filterType): WallpaperResult`        | WallpaperResult          | Phase 4A    |
| `WallpaperRepository`                    | `suspend set(bitmap, target): WallpaperResult`                         | WallpaperResult          | Phase 4A    |
| `SaveWallpaperUseCase`                   | `suspend invoke(bitmap, landmarkId, filterType): WallpaperResult`      | WallpaperResult          | Phase 4A    |
| `SetWallpaperUseCase`                    | `suspend invoke(bitmap, target): WallpaperResult`                      | WallpaperResult          | Phase 4A    |
| `IsTutorialSeenUseCase`                  | `invoke(): Flow<Boolean>`                                              | Flow of Boolean          | Phase 4A    |
| `SetTutorialSeenUseCase`                 | `suspend invoke(seen: Boolean)`                                        | Unit                     | Phase 4A    |
| `IsOnboardingCompletedUseCase`           | `invoke(): Flow<Boolean>`                                              | Flow of Boolean          | Phase 4A    |
| `SetOnboardingCompletedUseCase`          | `suspend invoke(completed: Boolean)`                                   | Unit                     | Phase 4A    |
| `SaveUiState`                            | `capturedBitmap: Bitmap?`, `wallpaperTarget`, `isSaving`, `saveResult` | data class               | Phase 4A    |
| `OnboardingUiState`                      | `currentPage`, `heroLandmarks`, `selectedLandmarkId`, `isLoading`      | data class               | Phase 4A    |
| `TutorialUiState`                        | `isVisible: Boolean`, `currentStep: Int`                               | data class               | Phase 4A    |
| `WallpaperRepositoryImpl` (skeleton)     | Compilable — both methods throw `TODO()`                               | —                        | Phase 4A    |
| `SettingsRepositoryImpl` (tutorial seen) | `isTutorialSeen()` + `setTutorialSeen()` implemented                   | —                        | Phase 4A    |
| `DataModule.TUTORIAL_SEEN`               | `booleanPreferencesKey("tutorial_seen")`                               | Preferences.Key<Boolean> | Phase 4A    |
| `DataBindingsModule.bindWallpaperRepo`   | `@Binds WallpaperRepositoryImpl → WallpaperRepository`                 | Hilt binding             | Phase 4A    |

**Downstream consumers of Phase 4A contracts:**

| Consumer             | Uses                                                                                                                          |
| :------------------- | :---------------------------------------------------------------------------------------------------------------------------- |
| Agent-A (save flow)  | `SaveUiState`, updated `SaveWallpaperUseCase`, `SetWallpaperUseCase`                                                          |
| Agent-B (wallpaper)  | `WallpaperRepositoryImpl` skeleton, `WallpaperRepository` interface                                                           |
| Agent-C (onboarding) | `OnboardingUiState`, `IsOnboardingCompletedUseCase`, `SetOnboardingCompletedUseCase`, `GetFeaturedLandmarksUseCase` (Phase 2) |
| Agent-D (tutorial)   | `TutorialUiState`, `IsTutorialSeenUseCase`, `SetTutorialSeenUseCase`                                                          |

---

## 10. Phase 4 Exit Gate Criteria

All criteria must pass before Phase 5 (Integration + Polish) begins.

### Functional Gates

| ID    | Criterion                                                                                        | Verifier        |
| :---- | :----------------------------------------------------------------------------------------------- | :-------------- |
| F4-01 | FAB tap → chrome fades → PixelCopy fires → PreviewCropScreen appears                             | Kofi device run |
| F4-02 | PreviewCropScreen pinch-to-zoom works at scale 1x–5x                                             | Kofi device run |
| F4-03 | "Set Wallpaper" → wallpaper changes on device (Home + Lock / Home / Lock)                        | Kofi device run |
| F4-04 | "Save to Gallery" → file visible in Photos app under `Pictures/Mapaper/`                         | Kofi device run |
| F4-05 | End-to-end save flow (FAB → confirm) completes ≤ 1.5 s                                           | Kofi stopwatch  |
| F4-06 | Cold start without `onboarding_completed` flag → OnboardingActivity launches                     | Kofi device run |
| F4-07 | Completing onboarding sets `onboarding_completed = true`; subsequent cold start → MainActivity   | Kofi device run |
| F4-08 | PickLandmarkScreen 9 tiles visible; selected tile shows amber outline; "Start Exploring" enabled | Kofi device run |
| F4-09 | TutorialOverlay auto-shown 600 ms after first MapScreen entry                                    | Kofi device run |
| F4-10 | TutorialOverlay 3 steps navigate with Back/Next; step 3 shows "Got it! ✓"                        | Kofi device run |
| F4-11 | Dismissing TutorialOverlay writes `tutorial_seen = true`; no re-show on next open                | Kofi device run |
| F4-12 | Settings → Help → "Replay Tutorial" shows TutorialOverlay again                                  | Kofi device run |

### Security Gates

| ID    | Criterion                                                                         | Verifier         |
| :---- | :-------------------------------------------------------------------------------- | :--------------- |
| S4-01 | Screenshot on PreviewCropScreen → blocked (green overlay, not the screen content) | `FlagSecureTest` |
| S4-02 | `MapScreen` does NOT have FLAG_SECURE active                                      | `FlagSecureTest` |
| S4-03 | `OnboardingActivity` has `android:exported="false"` in manifest                   | Code review      |
| S4-04 | No `WRITE_EXTERNAL_STORAGE` permission added to manifest                          | Code review      |

### Code Quality Gates

| ID    | Criterion                                                                        | Verifier           |
| :---- | :------------------------------------------------------------------------------- | :----------------- |
| Q4-01 | `./gradlew :app:assembleDebug` — zero errors, zero warnings                      | CI                 |
| Q4-02 | `HardcodedText` lint — zero violations (all new text in strings.xml)             | CI lint            |
| Q4-03 | All 5 instrumented tests pass on Pixel Fold AVD                                  | CI                 |
| Q4-04 | No `kapt(...)` added — all annotation processors use `ksp(...)`                  | Code review        |
| Q4-05 | Mapbox SDK version remains `11.24.3` — no bump                                   | `build.gradle.kts` |
| Q4-06 | No `MAPBOX_ACCESS_TOKEN` or `MAPBOX_SECRET_TOKEN` literals in any committed file | Pre-commit hook    |
| Q4-07 | All new composables have zero hardcoded `Color(...)` literals — use theme tokens | Code review        |

### Design Fidelity Gates

| ID    | Criterion                                                                                        | Verifier          |
| :---- | :----------------------------------------------------------------------------------------------- | :---------------- |
| D4-01 | PreviewCropScreen title "SAVE AS WALLPAPER" matches IDS §5.7 Step 7b typography                  | CDO review        |
| D4-02 | Amber bronze `#E8A74B` used for "Set Wallpaper" CTA, tutorial "Got it! ✓", tile selection border | CDO review        |
| D4-03 | Onboarding screens use Bonheur Royale for wordmark, correct dark background                      | CDO review        |
| D4-04 | TutorialOverlay backdrop scrim at 65% black (`alpha = 0.65f`)                                    | CDO review / code |

---

## 11. Monitoring Update Plan

### 11.1 Session Files

A new session log must be created at the start of Phase 4 execution (after CEO + Party A approval):

```
monitoring/sessions/session-20260611-HHMMSS.md
```

The session log records: session start time, tasks worked on, files modified, build outcomes,
test results, and any blockers encountered. Format follows existing Phase 1–3 session logs.

### 11.2 `progress.md` Updates (Mandatory)

At the conclusion of each sub-phase, `monitoring/progress.md` must be updated to reflect:

| Event                     | `progress.md` update                                            |
| :------------------------ | :-------------------------------------------------------------- |
| Phase 4A complete         | Mark bootstrap tasks complete; record Phase 4A commit hash      |
| Phase 4B-Agent-A complete | Record Agent-A branch name + final commit hash                  |
| Phase 4B-Agent-B complete | Record Agent-B branch name + final commit hash                  |
| Phase 4B-Agent-C complete | Record Agent-C branch name + final commit hash                  |
| Phase 4B-Agent-D complete | Record Agent-D branch name + final commit hash                  |
| Phase 4C integration done | Mark all Phase 4 tasks complete; record integration commit hash |
| Build verification pass   | Record `assembleDebug` SUCCESS + test count                     |
| Phase 4 exit gate pass    | Mark Phase 4 COMPLETE; update resume point to Phase 5           |

### 11.3 Checkpoint File

On Phase 4 exit gate pass, create:

```
monitoring/checkpoints/phase-4-checkpoint.json
```

Following the schema established in `phase-1-checkpoint.json`, `phase-2-checkpoint.json`, and
`phase-3-checkpoint.json`.

---

## 12. Risk Register — Phase 4 Specific

| ID         | Risk                                                                                             | Likelihood | Impact | Mitigation                                                                                                                                                                                                                        |
| :--------- | :----------------------------------------------------------------------------------------------- | :--------- | :----- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| P4-RISK-01 | PixelCopy API surface for API 33 is different from Agent-A's assumption                          | Medium     | High   | Agent-A must read Android SDK docs for `PixelCopy.request(Window, Bitmap, ...)` API 26+ overload before implementing. Use `(activity.window, bitmap, callback, handler)` overload.                                                |
| P4-RISK-02 | `android.graphics.Bitmap` in `:domain` causes compile error if `:domain` is a pure-Kotlin module | Low        | High   | Verify `:domain/build.gradle.kts` plugin. If `com.android.library`, Bitmap is available. If `kotlin("jvm")`, add `implementation(platform("androidx.compose:compose-bom:..."))` or change plugin. Confirm before Phase 4A commit. |
| P4-RISK-03 | `MapScreen.kt` merge conflict between Agent-A and Agent-D changes                                | High       | Medium | Integration Agent (Kofi) merges Agent-A first, then Agent-D; reads both diffs carefully before editing. Both changes are additive — no function bodies modified in common.                                                        |
| P4-RISK-04 | `strings.xml` merge conflict between Agent-C and Agent-D                                         | High       | Low    | Mitigated by design: Agent-D owns ALL save flow strings + tutorial strings; Agent-C owns ONLY onboarding strings. No key overlap. Kofi appends Agent-C strings below Agent-D's group.                                             |
| P4-RISK-05 | `GetFeaturedLandmarksUseCase` returns < 9 landmarks for hero tiles                               | Medium     | Medium | Agent-C reads `resources/data/landmarks.json` to verify featured = true entries before coding `PickLandmarkScreen`. If < 9, use all available featured.                                                                           |
| P4-RISK-06 | WallpaperManager throws `SecurityException` on some OEM devices                                  | Low        | High   | The `runCatching {}` wrapper in `WallpaperRepositoryImpl.set()` surfaces this as `WallpaperResult.Failure`. The `SaveViewModel` shows a Snackbar error — no crash.                                                                |
| P4-RISK-07 | MediaStore `IS_PENDING` not properly cleared on write failure                                    | Low        | Medium | The `runCatching` block in `WallpaperRepositoryImpl.save()` handles IO exceptions. The ContentResolver insert returns null on failure — checked explicitly before opening the output stream.                                      |
| P4-RISK-08 | `OnboardingActivity` exported flag causes Google Play policy issue                               | Low        | High   | `android:exported="false"` is set. No implicit intent filter. `MainActivity.EXTRA_INITIAL_LANDMARK` uses `FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK` for safe navigation.                                                |
| P4-RISK-09 | FLAG_SECURE DisposableEffect not cleared if user navigates away mid-capture                      | Low        | High   | `DisposableEffect(Unit) { onDispose { clearFlags } }` guarantees clearing when the composable leaves composition. Test in instrumented `FlagSecureTest`.                                                                          |
| P4-RISK-10 | Tutorial 600 ms delay fires before map is fully loaded (blank map)                               | Low        | Low    | `MapViewModel` tutorial auto-show `LaunchedEffect` is gated on `mapUiState.isLoading == false` before starting the 600 ms delay.                                                                                                  |

---

_Produced by:_ CTO Dr. Kenji Nakamura · Android Chapter Lead Kofi Asante-Mensah  
_Authority:_ `company/pipeline/mobile-development/pipeline.md` · `CLAUDE.md §4` · `AGENTS.md §4.4`  
_Technology Decision Lock:_ ACTIVE — All ADRs and TSD immutable since 2026-06-06  
_Status:_ ⏳ Awaiting CEO (Peter Chen) + Party A gate approval before execution

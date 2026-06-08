# MAPAPER — Stage 5 Phase 2 Data + Domain Layer: Implementation Plan

> **Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
> **Stage:** 5 — Software Development
> **Phase:** 2 — Data + Domain Layer (Weeks 3–4, 16 Tasks)
> **Produced by:** CTO Dr. Kenji Nakamura · Android Chapter Lead Kofi Asante-Mensah
> **Date:** 2026-06-08
> **Status:** SUBMITTED FOR CEO + PARTY A GATE APPROVAL — Development cannot begin until approval
> received

> ⚠️ TECHNOLOGY DECISION LOCK IS ACTIVE. All ADRs (ADR-001 through ADR-009) and TSD v1.0 are
> immutable. No stack change is permitted at Stage 5. Any deviation requires a new ADR and full
> Stage 3 re-entry. Reference: `stage-3-architecture/` and `CLAUDE.md §4`.

---

## Table of Contents

1. [Objectives and Success Criteria](#1-objectives-and-success-criteria)
2. [CC-00 Engineering Pattern Integration](#2-cc-00-engineering-pattern-integration)
3. [Multi-Agent Swarm Topology](#3-multi-agent-swarm-topology)
4. [Git Worktree Strategy](#4-git-worktree-strategy)
5. [Phase 2 Task Matrix](#5-phase-2-task-matrix)
6. [Module Directory Structure (Post-Phase 2)](#6-module-directory-structure-post-phase-2)
7. [File Specifications by Agent](#7-file-specifications-by-agent)
   - [7A. Phase 2A — Serial Bootstrap (Kofi)](#7a-phase-2a--serial-bootstrap-kofi-tasks-201202)
   - [7B. Agent-A Worktree — Landmark UseCases + LightPresetSelector](#7b-agent-a-worktree--landmark-use-cases--lightpresetselector-tasks-203-204-208)
   - [7C. Agent-B Worktree — Filter / History / Wallpaper / Telemetry UseCases](#7c-agent-b-worktree--filter--history--wallpaper--telemetry-use-cases-tasks-205-206-207)
   - [7D. Agent-C Worktree — Landmark Data Source + Repository + JSON](#7d-agent-c-worktree--landmark-data-source--repository--json-tasks-209-210-211)
   - [7E. Agent-D Worktree — DataStore Repositories + AGSL Filter Engine](#7e-agent-d-worktree--datastore-repositories--agsl-filter-engine-tasks-212-213-214-215)
8. [Integration Protocol](#8-integration-protocol)
9. [Interface and Dependency Contract Table](#9-interface-and-dependency-contract-table)
10. [Phase 2 Exit Gate Criteria](#10-phase-2-exit-gate-criteria)
11. [Monitoring Update Plan](#11-monitoring-update-plan)
12. [Risk Register — Phase 2 Specific](#12-risk-register--phase-2-specific)

---

## 1. Objectives and Success Criteria

Phase 2 implements the complete `:domain` and `:data` Gradle modules. When Phase 2 exits, the
entire data contract is defined, all business logic is unit-testable with pure JUnit, and the
`:presentation` layer has a stable API surface to target in Phase 3.

**Primary Objective:** Produce a fully defined `:domain` module (zero Android deps — pure Kotlin)
and a fully implemented `:data` module (DataStore, AssetManager, AGSL engine) that satisfies all
Phase 2 requirements and achieves ≥ 80% unit test branch coverage on `:domain`.

**Phase 2 Preconditions (Phase 1 Exit Gate — already passed):**

| Precondition                                  | Status                      |
| :-------------------------------------------- | :-------------------------- |
| Phase 1 `assembleDebug` BUILD SUCCESSFUL      | ✅ Verified (`1842338`)     |
| CI pipeline active (lint + test gates)        | ✅ Phase 1                  |
| Pre-commit token hook active                  | ✅ Phase 1                  |
| `key-index.csv` committed                     | ✅ Phase 1                  |
| Hilt graph valid (`AppModule` stub installed) | ✅ Phase 1                  |
| KSP + Hilt processing verified end-to-end     | ✅ Phase 1 (compiled clean) |

**Phase 2 Success State:**

| Gate Item                                                            | Verifiable By                   |
| :------------------------------------------------------------------- | :------------------------------ | -------------- |
| All domain models defined — no Android imports in `:domain`          | `./gradlew :domain:build` clean |
| All 4 repository interfaces defined                                  | CTO code review                 |
| All 13 UseCases implemented (12 listed + `GetRandomLandmarkUseCase`) | Unit tests pass                 |
| `LightPresetSelector` correct time-to-preset mapping                 | Unit tests: 4 time zones        |
| `LandmarkJsonDataSource` parses 350-entry `landmarks.json`           | Instrumented test               |
| `LandmarkRepositoryImpl` exposes `Flow<List<Landmark>>`              | Unit test (fake DataSource)     |
| `FilterRepositoryImpl` reads/writes DataStore                        | Unit test (fake DataStore)      |
| `SettingsRepositoryImpl` reads/writes DataStore                      | Unit test (fake DataStore)      |
| `HistoryRepositoryImpl` FIFO eviction at 200 entries                 | Unit test: 201-write invariant  |
| `FilterShaderCache` compiles all 14 AGSL shaders at init             | Instrumented test on device     |
| `DataModule.kt` provides `Json` + `DataStore` singletons             | Hilt component compile check    |
| `landmarks.json` scaffold: 350 entries in `app/src/main/assets/`     | `jq '.                          | length'` = 350 |
| `:domain` unit test branch coverage ≥ 80%                            | JaCoCo report via CI            |

---

## 2. CC-00 Engineering Pattern Integration

Phase 2 applies all five CC-00 engineering layers to the multi-agent swarm:

| Layer                | Phase 2 Application                                                                                                                                                                        |
| -------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **L1 — Prompt**      | Each agent receives a role-scoped prompt referencing only its assigned files and the ADRs it needs (ADR-002 for all agents; ADR-003 for Agent-D; ADR-004 for Agents C and D)               |
| **L2 — Context**     | Phase 2A commit (domain models + interfaces) is the shared baseline for all Phase 2B worktrees; each agent's context window includes the relevant ADR and the Phase 2A diff                |
| **L3 — Harness**     | Compilation gate: each agent runs `./gradlew :domain:build` (Agent-A, Agent-B) or `./gradlew :data:build` (Agent-C, Agent-D) before committing; failed compilation is a retry trigger      |
| **L4 — RAG**         | ADR-002, ADR-003, ADR-004 code snippets attached as retrieval context to relevant agents; data class signatures, DataStore key schema, AGSL source strings are pre-loaded in agent context |
| **L5 — Multi-Agent** | 4-agent parallel worktree swarm for Phase 2B with zero file ownership conflicts; Phase 2C integration agent merges and runs the full test suite before closing the phase                   |

---

## 3. Multi-Agent Swarm Topology

Phase 2 uses the same 3-phase swarm pattern as Phase 1. The critical serial dependency is that
`:domain` models and interfaces (Phase 2A) must be committed before any Phase 2B agent can
compile, because all agents depend on `:domain` types.

```
Phase 2A — Serial (Kofi) ─────────────────── ~2 hours
  Tasks 2.01, 2.02
  Branch: company/dev/mapaper (direct commit)
  Output: domain/model/*.kt, domain/repository/*.kt — all `:domain` contracts locked

      ↓ (Phase 2A commit is the swarm base)

Phase 2B — Parallel Swarm (4 worktrees) ───── ~4–6 hours
  ┌─────────────────────────────────────────────────────────────┐
  │  Agent-A (Kofi)            Agent-B (Eng 1)                  │
  │  Tasks 2.03, 2.04, 2.08    Tasks 2.05, 2.06, 2.07           │
  │  :domain/usecase/landmark/ :domain/usecase/filter/          │
  │  :domain/usecase/lightpres/:domain/usecase/history/         │
  │  :domain/service/          :domain/usecase/wallpaper/       │
  │                                                             │
  │  Agent-C (Eng 4)           Agent-D (Eng 6)                  │
  │  Tasks 2.09, 2.10, 2.11    Tasks 2.12, 2.13, 2.14, 2.15     │
  │  :data/source/             :data/repository/ (3 impls)      │
  │  :data/repository/ (1)     :data/filter/ (AGSL engine)      │
  │  app/src/main/assets/      :data/di/DataModule.kt           │
  └─────────────────────────────────────────────────────────────┘
  No file ownership conflicts: Agent-A+B own :domain; Agent-C+D own :data
  (Agent-C and Agent-D own distinct subdirectories within :data)

      ↓ (4 branches merge cleanly)

Phase 2C — Integration + Tests (Kofi + Eng 1) ─ ~3–4 hours
  Tasks 2.16 (unit tests)
  Merge: all 4 Phase 2B branches → company/dev/mapaper
  Run: ./gradlew :domain:test :data:test
  Verify: JaCoCo coverage ≥ 80% on :domain
  Phase 2 exit gate check → commit + monitoring update
```

**Conflict analysis — why Phase 2B merges cleanly:**

- Agent-A and Agent-B own separate subdirectories within `:domain/usecase/`
- Agent-C owns `:data/source/`, one repository file, and `app/assets/`
- Agent-D owns the three remaining repository files, the `filter/` subdirectory, and `DataModule.kt`
- No two agents touch the same file

---

## 4. Git Worktree Strategy

Per `AGENTS.md §8.5` multi-agent swarm workflow:

| Phase    | Branch                                            | Commit Subject Format                                                    |
| -------- | ------------------------------------------------- | ------------------------------------------------------------------------ |
| 2A       | `company/dev/mapaper` (direct)                    | `[MAPAPER] feat(domain): define domain models and repository interfaces` |
| 2B-A     | `stage5/agent/kofi/landmark-lightpreset-usecases` | `agent/kofi: implement landmark use cases and light preset selector`     |
| 2B-B     | `stage5/agent/eng1/filter-history-usecases`       | `agent/eng1: implement filter history wallpaper telemetry use cases`     |
| 2B-C     | `stage5/agent/eng4/landmark-datasource`           | `agent/eng4: implement landmark json datasource and repository`          |
| 2B-D     | `stage5/agent/eng6/datastore-repos-agsl`          | `agent/eng6: implement datastore repositories and agsl filter cache`     |
| 2C merge | `company/dev/mapaper` (direct)                    | `[MAPAPER] feat(phase-2): data+domain layer complete — tests green`      |

All Phase 2B commits must have a hyphen-bulleted body (single-line commits are a P2 defect per
`AGENTS.md §8.5`).

**Worktree lifecycle:**

```powershell
# Orchestrator: provision 4 worktrees after Phase 2A commit
git worktree add ../mapaper-agent-a -b stage5/agent/kofi/landmark-lightpreset-usecases
git worktree add ../mapaper-agent-b -b stage5/agent/eng1/filter-history-usecases
git worktree add ../mapaper-agent-c -b stage5/agent/eng4/landmark-datasource
git worktree add ../mapaper-agent-d -b stage5/agent/eng6/datastore-repos-agsl

# Phase 2C: merge all 4 branches
git merge stage5/agent/kofi/landmark-lightpreset-usecases --no-ff
git merge stage5/agent/eng1/filter-history-usecases --no-ff
git merge stage5/agent/eng4/landmark-datasource --no-ff
git merge stage5/agent/eng6/datastore-repos-agsl --no-ff

# Clean up
git worktree remove ../mapaper-agent-a
git worktree remove ../mapaper-agent-b
git worktree remove ../mapaper-agent-c
git worktree remove ../mapaper-agent-d
git worktree prune
```

---

## 5. Phase 2 Task Matrix

| #    | Task                                                                                                                                                    | Agent        | Branch | Phase |
| ---- | ------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------ | ------ | ----- |
| 2.01 | Domain models: `Landmark`, `LightPreset`, `FilterType`, `CameraParams`, `WallpaperResult`, `HistoryEntry`, `WallpaperTarget`                            | Kofi         | 2A     | 2A    |
| 2.02 | Repository interfaces: `LandmarkRepository`, `FilterRepository`, `SettingsRepository`, `HistoryRepository`                                              | Kofi         | 2A     | 2A    |
| 2.03 | Landmark UseCases: `GetLandmarksUseCase`, `GetFeaturedLandmarksUseCase`, `SearchLandmarksUseCase`, `GetLandmarkByIdUseCase`, `GetRandomLandmarkUseCase` | Agent-A      | 2B-A   | 2B    |
| 2.04 | LightPreset UseCases: `GetActiveLightPresetUseCase`, `SetLightPresetUseCase`, `ScheduleLightPresetPollingUseCase`                                       | Agent-A      | 2B-A   | 2B    |
| 2.08 | `LightPresetSelector`: time-based preset (dawn/day/dusk/night), pure Kotlin, no Android deps                                                            | Agent-A      | 2B-A   | 2B    |
| 2.05 | Filter UseCases: `GetActiveFilterUseCase`, `SetActiveFilterUseCase`                                                                                     | Agent-B      | 2B-B   | 2B    |
| 2.06 | History UseCases: `GetHistoryUseCase`, `AddHistoryEntryUseCase`, `ClearHistoryUseCase`                                                                  | Agent-B      | 2B-B   | 2B    |
| 2.07 | Wallpaper + Telemetry UseCases: `SaveWallpaperUseCase`, `SetWallpaperUseCase`, `GetTelemetryConsentUseCase`, `SetTelemetryConsentUseCase`               | Agent-B      | 2B-B   | 2B    |
| 2.09 | `LandmarkJsonDataSource`: parse `landmarks.json` via `AssetManager`                                                                                     | Agent-C      | 2B-C   | 2B    |
| 2.10 | `LandmarkRepositoryImpl`: delegates to data source, exposes `Flow<List<Landmark>>`                                                                      | Agent-C      | 2B-C   | 2B    |
| 2.11 | `landmarks.json` scaffold (350 entries, ADR-004 PRODUCTION schema, `mapboxIconId=""` placeholder per Q-LM-1)                                            | Agent-C      | 2B-C   | 2B    |
| 2.12 | `FilterRepositoryImpl`: DataStore-backed filter persistence                                                                                             | Agent-D      | 2B-D   | 2B    |
| 2.13 | `SettingsRepositoryImpl`: DataStore-backed telemetry toggle + onboarding flag                                                                           | Agent-D      | 2B-D   | 2B    |
| 2.14 | `HistoryRepositoryImpl`: DataStore-backed FIFO history, 200-entry eviction (NFR-DATA-01)                                                                | Agent-D      | 2B-D   | 2B    |
| 2.15 | `FilterShaderCache`: 14 `RuntimeShader` programs, compile-at-init, Hilt `@Singleton`                                                                    | Agent-D      | 2B-D   | 2B    |
| 2.16 | Unit tests for all UseCases + `LightPresetSelector` (JUnit 5, MockK, Turbine); ≥ 80% `:domain` coverage                                                 | Kofi + Eng 1 | 2C     | 2C    |

> **Note on 2.03:** `GetRandomLandmarkUseCase` (ADR-002 §Implementation Notes, N=60 sliding
> window, `@ViewModelScoped`) is included here — it is a domain-layer class with no Phase 3
> dependency. Deferring it to Phase 3 would leave a gap in the `LandmarkRepository` API that
> `MapViewModel` depends on. CTO decision: include in Phase 2 as part of 2.03.

---

## 6. Module Directory Structure (Post-Phase 2)

### `:domain` — Pure Kotlin/JVM (zero Android deps)

```
domain/src/main/kotlin/io/dev/mapaper/domain/
├── model/
│   ├── Landmark.kt             [2.01]
│   ├── LightPreset.kt          [2.01]
│   ├── FilterType.kt           [2.01]
│   ├── CameraParams.kt         [2.01]
│   ├── WallpaperResult.kt      [2.01]
│   ├── HistoryEntry.kt         [2.01]
│   └── WallpaperTarget.kt      [2.01]
├── repository/
│   ├── LandmarkRepository.kt   [2.02]
│   ├── FilterRepository.kt     [2.02]
│   ├── SettingsRepository.kt   [2.02]
│   └── HistoryRepository.kt    [2.02]
├── usecase/
│   ├── landmark/
│   │   ├── GetLandmarksUseCase.kt          [2.03]
│   │   ├── GetFeaturedLandmarksUseCase.kt  [2.03]
│   │   ├── SearchLandmarksUseCase.kt       [2.03]
│   │   ├── GetLandmarkByIdUseCase.kt       [2.03]
│   │   └── GetRandomLandmarkUseCase.kt     [2.03]
│   ├── lightpreset/
│   │   ├── GetActiveLightPresetUseCase.kt          [2.04]
│   │   ├── SetLightPresetUseCase.kt                [2.04]
│   │   └── ScheduleLightPresetPollingUseCase.kt    [2.04]
│   ├── filter/
│   │   ├── GetActiveFilterUseCase.kt   [2.05]
│   │   └── SetActiveFilterUseCase.kt   [2.05]
│   ├── history/
│   │   ├── GetHistoryUseCase.kt        [2.06]
│   │   ├── AddHistoryEntryUseCase.kt   [2.06]
│   │   └── ClearHistoryUseCase.kt      [2.06]
│   └── wallpaper/
│       ├── SaveWallpaperUseCase.kt           [2.07]
│       ├── SetWallpaperUseCase.kt            [2.07]
│       ├── GetTelemetryConsentUseCase.kt     [2.07]
│       └── SetTelemetryConsentUseCase.kt     [2.07]
└── service/
    └── LightPresetSelector.kt              [2.08]

domain/src/test/kotlin/io/dev/mapaper/domain/
├── usecase/landmark/
│   ├── GetLandmarksUseCaseTest.kt          [2.16]
│   ├── SearchLandmarksUseCaseTest.kt       [2.16]
│   └── GetRandomLandmarkUseCaseTest.kt     [2.16]
├── usecase/lightpreset/
│   └── ScheduleLightPresetPollingUseCaseTest.kt [2.16]
├── usecase/history/
│   └── AddHistoryEntryUseCaseTest.kt       [2.16]
└── service/
    └── LightPresetSelectorTest.kt          [2.16]
```

### `:data` — Android Library

```
data/src/main/java/io/dev/mapaper/data/
├── source/
│   └── LandmarkJsonDataSource.kt           [2.09]
├── repository/
│   ├── LandmarkRepositoryImpl.kt           [2.10]
│   ├── FilterRepositoryImpl.kt             [2.12]
│   ├── SettingsRepositoryImpl.kt           [2.13]
│   └── HistoryRepositoryImpl.kt            [2.14]
├── filter/
│   ├── FilterShaderCache.kt                [2.15]
│   └── AgslShaderSources.kt                [2.15]
└── di/
    └── DataModule.kt                       [2.12 / 2.13 / 2.14]

app/src/main/assets/
└── landmarks.json                          [2.11]  ← 350 entries, ADR-004 PRODUCTION schema
```

> **`AppModule.kt` in `:app`:** Remains as the Phase 1 empty stub. `DataModule.kt` in `:data`
> handles all data layer DI. No Phase 2 changes needed to `:app/di/AppModule.kt`.

---

## 7. File Specifications by Agent

### 7A. Phase 2A — Serial Bootstrap (Kofi, Tasks 2.01–2.02)

**Objective:** Lock the full `:domain` contract so all Phase 2B agents have a stable type
system to compile against.

**Constraint:** `:domain` must have zero Android imports. Any `android.*`, `androidx.*`, or
`com.google.*` import in `:domain` is a build error (the module uses `kotlin.jvm` plugin).

---

#### Task 2.01 — Domain Models

**File: `domain/src/main/kotlin/io/dev/mapaper/domain/model/Landmark.kt`**

```kotlin
package io.dev.mapaper.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Landmark(
    val id: String,
    @SerialName("name_en") val nameEn: String,
    val name: String,
    val type: LandmarkType,
    val country: String,
    val city: String,
    val lat: Double,
    val lng: Double,
    val zoom: Double,
    val pitch: Double,
    val bearing: Double,
    val cameraMode: CameraMode,
    val featured: Boolean,
    val mapboxIconId: String = ""  // Q-LM-1: populate in Phase 5 spike
)

@Serializable
enum class LandmarkType { country, transportation }

@Serializable
enum class CameraMode { outdoor, indoor }
```

> **Schema authority:** ADR-004 §Implementation Notes. Field names and types are PRODUCTION-locked.
> Any addition requires a new ADR. The `Json { ignoreUnknownKeys = true }` configuration in
> `DataModule` means the Stage 2 extended fields (`brief`, `yearBuilt`, etc.) in `landmarks.json`
> are silently discarded — no code change needed for those fields.

**File: `domain/src/main/kotlin/io/dev/mapaper/domain/model/LightPreset.kt`**

```kotlin
package io.dev.mapaper.domain.model

enum class LightPreset { DAWN, DAY, DUSK, NIGHT }
```

**File: `domain/src/main/kotlin/io/dev/mapaper/domain/model/FilterType.kt`**

```kotlin
package io.dev.mapaper.domain.model

enum class FilterType {
    ORIGINAL,   // Identity (no effect)
    VIVID,
    DRAMA,
    MONO,
    NOIR,
    CINEMATIC,
    FADED,
    WARM,
    COOL,
    SEPIA,
    BLEACH_BYPASS,
    CROSS_PROCESS,
    TILT_SHIFT,
    VIGNETTE;

    companion object {
        val DEFAULT = ORIGINAL
    }
}
```

> 14 filter IDs — exact count per ADR-003 §Implementation Notes. `FilterShaderCache` in `:data`
> uses `FilterType.entries` to compile all shaders at init.

**File: `domain/src/main/kotlin/io/dev/mapaper/domain/model/CameraParams.kt`**

```kotlin
package io.dev.mapaper.domain.model

data class CameraParams(
    val lat: Double,
    val lng: Double,
    val zoom: Double,
    val pitch: Double,
    val bearing: Double,
    val cameraMode: CameraMode
)
```

**File: `domain/src/main/kotlin/io/dev/mapaper/domain/model/WallpaperResult.kt`**

```kotlin
package io.dev.mapaper.domain.model

sealed class WallpaperResult {
    data class Success(val message: String = "") : WallpaperResult()
    data class Failure(val reason: String) : WallpaperResult()
}
```

**File: `domain/src/main/kotlin/io/dev/mapaper/domain/model/HistoryEntry.kt`**

```kotlin
package io.dev.mapaper.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class HistoryEntry(
    val landmarkId: String,
    val filterIndex: Int,
    val timestamp: Long,
    val entryType: HistoryEntryType = HistoryEntryType.VIEW
)

@Serializable
enum class HistoryEntryType { VIEW, SAVE }
```

**File: `domain/src/main/kotlin/io/dev/mapaper/domain/model/WallpaperTarget.kt`**

```kotlin
package io.dev.mapaper.domain.model

enum class WallpaperTarget { HOME, LOCK, BOTH }
```

---

#### Task 2.02 — Repository Interfaces

**File: `domain/src/main/kotlin/io/dev/mapaper/domain/repository/LandmarkRepository.kt`**

```kotlin
package io.dev.mapaper.domain.repository

import io.dev.mapaper.domain.model.Landmark
import kotlinx.coroutines.flow.Flow

interface LandmarkRepository {
    fun getAll(): Flow<List<Landmark>>
    fun getFeatured(): Flow<List<Landmark>>
    fun search(query: String): Flow<List<Landmark>>
    suspend fun getById(id: String): Landmark?
    fun getAllSync(): List<Landmark>  // Used by GetRandomLandmarkUseCase (sliding window)
}
```

> **Design note:** A `Flow<List<Landmark>>` is used for consistency with the MVVM StateFlow
> pattern even though landmark data is static (loaded once). A cold Flow wrapping the in-memory
> list is zero-cost. Alternative: `suspend fun getAll(): List<Landmark>` — both are correct;
> Flow is chosen for Compose `collectAsStateWithLifecycle()` compatibility.

**File: `domain/src/main/kotlin/io/dev/mapaper/domain/repository/FilterRepository.kt`**

```kotlin
package io.dev.mapaper.domain.repository

import io.dev.mapaper.domain.model.FilterType
import kotlinx.coroutines.flow.Flow

interface FilterRepository {
    fun getActiveFilter(): Flow<FilterType>
    suspend fun setActiveFilter(filter: FilterType)
}
```

**File: `domain/src/main/kotlin/io/dev/mapaper/domain/repository/SettingsRepository.kt`**

```kotlin
package io.dev.mapaper.domain.repository

import io.dev.mapaper.domain.model.WallpaperTarget
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun isTelemetryEnabled(): Flow<Boolean>
    suspend fun setTelemetryEnabled(enabled: Boolean)
    fun isOnboardingCompleted(): Flow<Boolean>
    suspend fun setOnboardingCompleted(completed: Boolean)
    fun getWallpaperTarget(): Flow<WallpaperTarget>
    suspend fun setWallpaperTarget(target: WallpaperTarget)
}
```

**File: `domain/src/main/kotlin/io/dev/mapaper/domain/repository/HistoryRepository.kt`**

```kotlin
package io.dev.mapaper.domain.repository

import io.dev.mapaper.domain.model.HistoryEntry
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun getHistory(): Flow<List<HistoryEntry>>
    suspend fun addEntry(entry: HistoryEntry)
    suspend fun clearHistory()
}
```

---

### 7B. Agent-A Worktree — Landmark Use Cases + LightPresetSelector (Tasks 2.03, 2.04, 2.08)

**Objective:** Implement all landmark-query use cases, all light-preset use cases, and the
`LightPresetSelector` service. All files are in `:domain` — zero Android deps.

**Base:** Phase 2A commit. Agent-A branches at `stage5/agent/kofi/landmark-lightpreset-usecases`.

---

#### Task 2.03 — Landmark Use Cases

**File: `domain/.../usecase/landmark/GetLandmarksUseCase.kt`**

```kotlin
class GetLandmarksUseCase @Inject constructor(
    private val repository: LandmarkRepository
) {
    operator fun invoke(): Flow<List<Landmark>> = repository.getAll()
}
```

**File: `domain/.../usecase/landmark/GetFeaturedLandmarksUseCase.kt`**

```kotlin
class GetFeaturedLandmarksUseCase @Inject constructor(
    private val repository: LandmarkRepository
) {
    operator fun invoke(): Flow<List<Landmark>> = repository.getFeatured()
}
```

**File: `domain/.../usecase/landmark/SearchLandmarksUseCase.kt`**

```kotlin
class SearchLandmarksUseCase @Inject constructor(
    private val repository: LandmarkRepository
) {
    operator fun invoke(query: String): Flow<List<Landmark>> = repository.search(query)
}
```

**File: `domain/.../usecase/landmark/GetLandmarkByIdUseCase.kt`**

```kotlin
class GetLandmarkByIdUseCase @Inject constructor(
    private val repository: LandmarkRepository
) {
    suspend operator fun invoke(id: String): Landmark? = repository.getById(id)
}
```

**File: `domain/.../usecase/landmark/GetRandomLandmarkUseCase.kt`**

```kotlin
// @ViewModelScoped — maintains no-repeat sliding window of N=60 IDs (ADR-002 §2)
@ViewModelScoped  // NOTE: @ViewModelScoped is an androidx.hilt annotation — see §9
class GetRandomLandmarkUseCase @Inject constructor(
    private val repository: LandmarkRepository
) {
    private val window = mutableListOf<String>()  // sliding no-repeat window (N=60)

    suspend operator fun invoke(): Landmark? {
        val all = repository.getAllSync()
        if (all.isEmpty()) return null
        val candidates = if (window.size < all.size) all.filter { it.id !in window } else all
        val pick = candidates.random()
        window.add(pick.id)
        if (window.size > 60) window.removeAt(0)
        return pick
    }
}
```

> **Hilt scope note:** `@ViewModelScoped` requires `androidx.hilt:hilt-compiler:1.3.0` (already
> in `libs.versions.toml`). Agent-A must import from `dagger.hilt.android.scopes` — this is an
> Android import. Since `:domain` forbids Android imports, `GetRandomLandmarkUseCase` must NOT
> carry `@ViewModelScoped` in the domain model. The `@Inject constructor` is sufficient; the
> scope annotation lives in the Hilt module binding in `:data/di/DataModule.kt` (or a domain-DI
> bridge). **CTO decision: remove `@ViewModelScoped` from the class; binding is handled in the
> DI module. The sliding window state makes this `@ViewModelScoped` — this is declared in the
> `@Binds @ViewModelScoped` binding in `DataModule.kt`.**

---

#### Task 2.04 — LightPreset Use Cases

**File: `domain/.../usecase/lightpreset/GetActiveLightPresetUseCase.kt`**

```kotlin
class GetActiveLightPresetUseCase @Inject constructor(
    private val selector: LightPresetSelector
) {
    operator fun invoke(): LightPreset = selector.selectPreset()
}
```

**File: `domain/.../usecase/lightpreset/SetLightPresetUseCase.kt`**

```kotlin
class SetLightPresetUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    // Manual override: user can pin a preset (optional v1.0 feature; expose via SettingsRepository)
    suspend operator fun invoke(preset: LightPreset) {
        // v1.0: LightPreset is purely time-driven; no manual override persisted.
        // This use case is a no-op at v1.0, reserved for future settings extension.
    }
}
```

**File: `domain/.../usecase/lightpreset/ScheduleLightPresetPollingUseCase.kt`**

```kotlin
class ScheduleLightPresetPollingUseCase @Inject constructor(
    private val selector: LightPresetSelector
) {
    // Emits the current preset immediately, then re-emits every 60 seconds (R1, ADR-002)
    operator fun invoke(): Flow<LightPreset> = flow {
        while (true) {
            emit(selector.selectPreset())
            delay(60_000L)
        }
    }
}
```

---

#### Task 2.08 — LightPresetSelector

**File: `domain/.../service/LightPresetSelector.kt`**

```kotlin
package io.dev.mapaper.domain.service

import io.dev.mapaper.domain.model.LightPreset
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LightPresetSelector @Inject constructor() {

    fun selectPreset(
        localTime: LocalTime = LocalTime.now(ZoneId.systemDefault())
    ): LightPreset = when (localTime.hour) {
        in 5..6   -> LightPreset.DAWN
        in 7..17  -> LightPreset.DAY
        in 18..19 -> LightPreset.DUSK
        else      -> LightPreset.NIGHT
    }
}
```

> **No Android deps.** Uses `java.time.*` (JDK 8+), which is available in pure Kotlin/JVM.
> `javax.inject.Inject` is the standard Hilt annotation compatible with `:domain`.
> The `localTime` default parameter enables deterministic unit tests without mocking.

**Unit test (authored in Phase 2C, 2.16):**

```kotlin
class LightPresetSelectorTest {
    private val selector = LightPresetSelector()

    @Test fun `5h maps to DAWN`()  { assertEquals(LightPreset.DAWN,  selector.selectPreset(LocalTime.of(5,  0))) }
    @Test fun `7h maps to DAY`()   { assertEquals(LightPreset.DAY,   selector.selectPreset(LocalTime.of(12, 0))) }
    @Test fun `18h maps to DUSK`() { assertEquals(LightPreset.DUSK,  selector.selectPreset(LocalTime.of(18, 30))) }
    @Test fun `23h maps to NIGHT`(){ assertEquals(LightPreset.NIGHT, selector.selectPreset(LocalTime.of(23, 59))) }
    @Test fun `0h maps to NIGHT`() { assertEquals(LightPreset.NIGHT, selector.selectPreset(LocalTime.of(0,  0))) }
}
```

---

### 7C. Agent-B Worktree — Filter / History / Wallpaper / Telemetry Use Cases (Tasks 2.05, 2.06, 2.07)

**Objective:** Implement filter, history, wallpaper, and telemetry use cases. All in `:domain`.
**Base:** Phase 2A commit. Branch: `stage5/agent/eng1/filter-history-usecases`.

---

#### Task 2.05 — Filter Use Cases

**File: `domain/.../usecase/filter/GetActiveFilterUseCase.kt`**

```kotlin
class GetActiveFilterUseCase @Inject constructor(
    private val filterRepository: FilterRepository
) {
    operator fun invoke(): Flow<FilterType> = filterRepository.getActiveFilter()
}
```

**File: `domain/.../usecase/filter/SetActiveFilterUseCase.kt`**

```kotlin
class SetActiveFilterUseCase @Inject constructor(
    private val filterRepository: FilterRepository
) {
    suspend operator fun invoke(filter: FilterType) = filterRepository.setActiveFilter(filter)
}
```

---

#### Task 2.06 — History Use Cases

**File: `domain/.../usecase/history/GetHistoryUseCase.kt`**

```kotlin
class GetHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository
) {
    operator fun invoke(): Flow<List<HistoryEntry>> = historyRepository.getHistory()
}
```

**File: `domain/.../usecase/history/AddHistoryEntryUseCase.kt`**

```kotlin
class AddHistoryEntryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository
) {
    suspend operator fun invoke(entry: HistoryEntry) = historyRepository.addEntry(entry)
}
```

**File: `domain/.../usecase/history/ClearHistoryUseCase.kt`**

```kotlin
class ClearHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository
) {
    suspend operator fun invoke() = historyRepository.clearHistory()
}
```

---

#### Task 2.07 — Wallpaper + Telemetry Use Cases

**File: `domain/.../usecase/wallpaper/SaveWallpaperUseCase.kt`**

```kotlin
// Stub at Phase 2: full implementation (PixelCopy, WallpaperManager) in Phase 4.
// Domain contract defined here so WallpaperRepository interface is testable.
class SaveWallpaperUseCase @Inject constructor(
    private val wallpaperRepository: WallpaperRepository
) {
    suspend operator fun invoke(landmarkId: String, filterType: FilterType): WallpaperResult =
        wallpaperRepository.save(landmarkId, filterType)
}
```

**File: `domain/.../usecase/wallpaper/SetWallpaperUseCase.kt`**

```kotlin
class SetWallpaperUseCase @Inject constructor(
    private val wallpaperRepository: WallpaperRepository
) {
    suspend operator fun invoke(target: WallpaperTarget): WallpaperResult =
        wallpaperRepository.set(target)
}
```

**File: `domain/.../usecase/wallpaper/GetTelemetryConsentUseCase.kt`**

```kotlin
class GetTelemetryConsentUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Flow<Boolean> = settingsRepository.isTelemetryEnabled()
}
```

**File: `domain/.../usecase/wallpaper/SetTelemetryConsentUseCase.kt`**

```kotlin
class SetTelemetryConsentUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(enabled: Boolean) = settingsRepository.setTelemetryEnabled(enabled)
}
```

> **Note on `WallpaperRepository` interface:** Agent-B must also define this interface in
> `:domain/repository/WallpaperRepository.kt` since it is referenced by `SaveWallpaperUseCase`
> and `SetWallpaperUseCase`. Its implementation (`WallpaperRepositoryImpl`) is a Phase 4 task.
> Agent-B defines the interface; Phase 4 provides the implementation.

**WallpaperRepository interface (Agent-B, Phase 2):**

```kotlin
interface WallpaperRepository {
    suspend fun save(landmarkId: String, filterType: FilterType): WallpaperResult
    suspend fun set(target: WallpaperTarget): WallpaperResult
}
```

> **Updated 2.02:** This interface was not listed in Kofi's Phase 2A task because its
> dependency on `FilterType` and `WallpaperTarget` (both defined in 2.01) would have been
> forward-referenced. Agent-B creates this file as part of 2.07. Kofi creates the other 4
> interfaces in 2.02. No conflict — distinct files.

---

### 7D. Agent-C Worktree — Landmark Data Source + Repository + JSON (Tasks 2.09, 2.10, 2.11)

**Objective:** Parse `landmarks.json` from `AssetManager`, implement `LandmarkRepositoryImpl`,
and commit the 350-entry `landmarks.json` scaffold to `app/src/main/assets/`.
**Base:** Phase 2A commit. Branch: `stage5/agent/eng4/landmark-datasource`.

---

#### Task 2.09 — LandmarkJsonDataSource

**File: `data/src/main/java/io/dev/mapaper/data/source/LandmarkJsonDataSource.kt`**

```kotlin
package io.dev.mapaper.data.source

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import io.dev.mapaper.domain.model.Landmark
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LandmarkJsonDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    // Lazy load — parses once on first access. ~5–15 ms cold (ADR-004 §Consequences)
    val landmarks: List<Landmark> by lazy {
        context.assets.open("landmarks.json").use { stream ->
            json.decodeFromString<List<Landmark>>(stream.readBytes().decodeToString())
        }
    }
}
```

---

#### Task 2.10 — LandmarkRepositoryImpl

**File: `data/src/main/java/io/dev/mapaper/data/repository/LandmarkRepositoryImpl.kt`**

```kotlin
package io.dev.mapaper.data.repository

import io.dev.mapaper.data.source.LandmarkJsonDataSource
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.repository.LandmarkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LandmarkRepositoryImpl @Inject constructor(
    private val dataSource: LandmarkJsonDataSource
) : LandmarkRepository {

    override fun getAll(): Flow<List<Landmark>> = flowOf(dataSource.landmarks)

    override fun getFeatured(): Flow<List<Landmark>> =
        flowOf(dataSource.landmarks.filter { it.featured })

    override fun search(query: String): Flow<List<Landmark>> {
        val q = query.lowercase()
        return flowOf(dataSource.landmarks.filter {
            it.nameEn.lowercase().contains(q) ||
            it.name.lowercase().contains(q) ||
            it.country.lowercase().contains(q)
        })
    }

    override suspend fun getById(id: String): Landmark? =
        dataSource.landmarks.find { it.id == id }

    override fun getAllSync(): List<Landmark> = dataSource.landmarks
}
```

---

#### Task 2.11 — `landmarks.json` Scaffold

**File location:** `app/src/main/assets/landmarks.json`

**Schema:** ADR-004 PRODUCTION locked schema only. Extended Stage 2 prototype fields
(`brief`, `yearBuilt`, `architect`, `height`, `area`, `visitorsPerYear`, `unescoSite`,
`wikiUrl`) are present in the Stage 2 JSON and are silently ignored at runtime by
`Json { ignoreUnknownKeys = true }`. Agent-C uses the Stage 2 data directly as source.

**JSON structure (350-entry array):**

```json
[
  {
    "id": "jp-tokyo-skytree",
    "name_en": "Tokyo Skytree",
    "name": "東京スカイツリー",
    "type": "country",
    "country": "Japan",
    "city": "Tokyo",
    "lat": 35.7101,
    "lng": 139.8107,
    "zoom": 15.5,
    "pitch": 55.0,
    "bearing": 30.0,
    "cameraMode": "outdoor",
    "featured": true,
    "mapboxIconId": ""
  },
  ...
]
```

**Q-LM-1 flag:** `mapboxIconId` is `""` for all 350 entries. This is intentional per the
IMPLEMENTATION-PLAN §11 Q-LM-1 open item. The field will be populated in Phase 5 task 5.04
before Stage 6 handoff. Stages 2 through 4 compilation and preview use the default Mapbox POI
icon when `mapboxIconId` is empty.

**Agent-C delivery:**

1. Copy Stage 2 `landmarks.json` (350 entries) to `app/src/main/assets/landmarks.json`
2. Strip or tolerate extended fields — `ignoreUnknownKeys = true` makes stripping optional
3. Ensure all 350 entries have the `mapboxIconId` field present (even as `""`)
4. Validate: `jq '. | length'` = 350; `jq '.[0] | keys'` includes all 14 ADR-004 schema fields

---

### 7E. Agent-D Worktree — DataStore Repositories + AGSL Filter Engine (Tasks 2.12, 2.13, 2.14, 2.15)

**Objective:** Implement three DataStore-backed repositories, the Hilt `DataModule`, and the
AGSL `FilterShaderCache` with all 14 `RuntimeShader` programs.
**Base:** Phase 2A commit. Branch: `stage5/agent/eng6/datastore-repos-agsl`.

---

#### Task 2.12 — FilterRepositoryImpl

**File: `data/src/main/java/io/dev/mapaper/data/repository/FilterRepositoryImpl.kt`**

```kotlin
@Singleton
class FilterRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : FilterRepository {

    override fun getActiveFilter(): Flow<FilterType> =
        dataStore.data.map { prefs ->
            val index = prefs[SELECTED_FILTER_INDEX] ?: 0
            FilterType.entries.getOrElse(index) { FilterType.DEFAULT }
        }

    override suspend fun setActiveFilter(filter: FilterType) {
        dataStore.edit { it[SELECTED_FILTER_INDEX] = filter.ordinal }
    }
}
```

---

#### Task 2.13 — SettingsRepositoryImpl

**File: `data/src/main/java/io/dev/mapaper/data/repository/SettingsRepositoryImpl.kt`**

```kotlin
@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    override fun isTelemetryEnabled(): Flow<Boolean> =
        dataStore.data.map { it[TELEMETRY_ENABLED] ?: true }  // default: opt-in per ADR-008

    override suspend fun setTelemetryEnabled(enabled: Boolean) {
        dataStore.edit { it[TELEMETRY_ENABLED] = enabled }
    }

    override fun isOnboardingCompleted(): Flow<Boolean> =
        dataStore.data.map { it[ONBOARDING_COMPLETED] ?: false }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[ONBOARDING_COMPLETED] = completed }
    }

    override fun getWallpaperTarget(): Flow<WallpaperTarget> =
        dataStore.data.map { prefs ->
            WallpaperTarget.valueOf(prefs[WALLPAPER_TARGET] ?: WallpaperTarget.HOME.name)
        }

    override suspend fun setWallpaperTarget(target: WallpaperTarget) {
        dataStore.edit { it[WALLPAPER_TARGET] = target.name }
    }
}
```

---

#### Task 2.14 — HistoryRepositoryImpl

**File: `data/src/main/java/io/dev/mapaper/data/repository/HistoryRepositoryImpl.kt`**

```kotlin
@Singleton
class HistoryRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val json: Json
) : HistoryRepository {

    override fun getHistory(): Flow<List<HistoryEntry>> =
        dataStore.data.map { prefs ->
            prefs[HISTORY_JSON]?.let { json.decodeFromString<List<HistoryEntry>>(it) }
                ?: emptyList()
        }

    // FIFO cap: newest first, evict tail at 200 (NFR-DATA-01, ADR-004)
    override suspend fun addEntry(entry: HistoryEntry) {
        dataStore.edit { prefs ->
            val current = prefs[HISTORY_JSON]
                ?.let { json.decodeFromString<List<HistoryEntry>>(it) }
                ?: emptyList()
            val updated = (listOf(entry) + current).take(200)
            prefs[HISTORY_JSON] = json.encodeToString(updated)
        }
    }

    override suspend fun clearHistory() {
        dataStore.edit { it.remove(HISTORY_JSON) }
    }
}
```

**Unit test invariant (Phase 2C, 2.16):** After 201 `addEntry()` calls, exactly 200 entries
remain and the first-added entry is gone. Testable with a `TestCoroutineRule` + in-memory
`DataStore` fake.

---

#### DataModule — PreferenceKeys (Task 2.12 / 2.13 / 2.14)

**File: `data/src/main/java/io/dev/mapaper/data/di/DataModule.kt`**

```kotlin
package io.dev.mapaper.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("mapaper_prefs")

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Provides @Singleton
    fun provideDataStore(@ApplicationContext ctx: Context): DataStore<Preferences> =
        ctx.dataStore

    // --- Preference Keys (internal to DataModule) ---
    internal val SELECTED_FILTER_INDEX = intPreferencesKey("selected_filter_index")
    internal val TELEMETRY_ENABLED     = booleanPreferencesKey("telemetry_enabled")
    internal val ONBOARDING_COMPLETED  = booleanPreferencesKey("onboarding_completed")
    internal val WALLPAPER_TARGET      = stringPreferencesKey("wallpaper_target")
    internal val HISTORY_JSON          = stringPreferencesKey("history_json")
    internal val LAST_LANDMARK_ID      = stringPreferencesKey("last_landmark_id")
    internal val RANDOM_WINDOW_JSON    = stringPreferencesKey("random_window_json")
}
```

> The preference keys are `internal` — they are only accessed by repository implementations
> within the `:data` module. This is the preferred encapsulation pattern for DataStore in
> multi-module projects.

---

#### Task 2.15 — FilterShaderCache + AGSL Shaders

**File: `data/src/main/java/io/dev/mapaper/data/filter/AgslShaderSources.kt`**

Contains all 14 AGSL shader source strings as a `Map<FilterType, String>`, exactly as
specified in ADR-003 §Implementation Notes. The 14 shaders:
`ORIGINAL`, `VIVID`, `DRAMA`, `MONO`, `NOIR`, `CINEMATIC`, `FADED`, `WARM`, `COOL`,
`SEPIA`, `BLEACH_BYPASS`, `CROSS_PROCESS`, `TILT_SHIFT`, `VIGNETTE`.

**File: `data/src/main/java/io/dev/mapaper/data/filter/FilterShaderCache.kt`**

```kotlin
package io.dev.mapaper.data.filter

import android.graphics.RuntimeShader
import io.dev.mapaper.domain.model.FilterType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilterShaderCache @Inject constructor() {

    // Lazy: compiled on first access from a background coroutine in ViewModel.init{}
    val shaders: Map<FilterType, RuntimeShader> by lazy {
        FilterType.entries.associateWith { filterType ->
            try {
                RuntimeShader(AgslShaderSources.SOURCE[filterType]!!)
            } catch (e: Exception) {
                // Identity fallback — never crash (ADR-003 §Fallback Path)
                RuntimeShader(AgslShaderSources.SOURCE[FilterType.ORIGINAL]!!)
            }
        }
    }
}
```

> **Android API 33 constraint:** `RuntimeShader` requires `minSdk = 33`. This is already enforced
> at the module level (`data/build.gradle.kts: minSdk = 33`). No version check needed.

**AGSL source reference:** Full 14-shader AGSL source strings are reproduced verbatim from
ADR-003 §Implementation Notes (shaders 1–14, Original through Vignette). Agent-D transcribes
each shader source string into `AgslShaderSources.kt` without modification.

---

## 8. Integration Protocol

**Phase 2C Integration Agent (Kofi + Eng 1):**

1. Merge all 4 Phase 2B branches into `company/dev/mapaper` using `--no-ff`:

   ```powershell
   git merge stage5/agent/kofi/landmark-lightpreset-usecases --no-ff
   git merge stage5/agent/eng1/filter-history-usecases --no-ff
   git merge stage5/agent/eng4/landmark-datasource --no-ff
   git merge stage5/agent/eng6/datastore-repos-agsl --no-ff
   ```

2. Resolve any conflicts (expected: none — agents own distinct files).

3. Verify compilation:

   ```powershell
   ./gradlew :domain:build :data:build :app:assembleDebug
   ```

4. Run full test suite:

   ```powershell
   ./gradlew :domain:test :data:test --info
   ```

5. Generate JaCoCo coverage report:

   ```powershell
   ./gradlew :domain:jacocoTestReport
   # Open domain/build/reports/jacoco/test/html/index.html
   # Verify branch coverage ≥ 80%
   ```

6. Clean up worktrees:

   ```powershell
   git worktree prune
   git branch -d stage5/agent/kofi/landmark-lightpreset-usecases
   git branch -d stage5/agent/eng1/filter-history-usecases
   git branch -d stage5/agent/eng4/landmark-datasource
   git branch -d stage5/agent/eng6/datastore-repos-agsl
   ```

7. Update monitoring: `progress.md`, new session log, Phase 2 exit gate checkpoint.

**Conflict-free guarantee:** All agents work in fully disjoint file trees. Agent-A and Agent-B
both write to `:domain/usecase/` but in different subdirectories (`landmark/`, `lightpreset/`
vs `filter/`, `history/`, `wallpaper/`). Agent-C and Agent-D both write to `:data/` but in
different subdirectories (`source/`, `repository/landmark*` vs `repository/filter*,settings*,history*`,
`filter/`, `di/`). No file is owned by two agents.

---

## 9. Interface and Dependency Contract Table

| Interface / Type         | Defined In           | Implemented In           | Used By                     | Phase |
| ------------------------ | -------------------- | ------------------------ | --------------------------- | ----- |
| `Landmark`               | `:domain/model`      | —                        | All modules                 | 2A    |
| `FilterType`             | `:domain/model`      | —                        | All modules                 | 2A    |
| `LightPreset`            | `:domain/model`      | —                        | All modules                 | 2A    |
| `HistoryEntry`           | `:domain/model`      | —                        | `:data`, `:domain`          | 2A    |
| `WallpaperResult`        | `:domain/model`      | —                        | `:domain`, `:app`           | 2A    |
| `LandmarkRepository`     | `:domain/repository` | `LandmarkRepositoryImpl` | All UseCases                | 2A/2B |
| `FilterRepository`       | `:domain/repository` | `FilterRepositoryImpl`   | Filter UseCases             | 2A/2B |
| `SettingsRepository`     | `:domain/repository` | `SettingsRepositoryImpl` | Settings/Telemetry UseCases | 2A/2B |
| `HistoryRepository`      | `:domain/repository` | `HistoryRepositoryImpl`  | History UseCases            | 2A/2B |
| `WallpaperRepository`    | `:domain/repository` | _Phase 4 stub_           | Wallpaper UseCases          | 2B/4  |
| `LightPresetSelector`    | `:domain/service`    | (self — @Singleton)      | LightPreset UseCases        | 2B    |
| `LandmarkJsonDataSource` | `:data/source`       | (self — @Singleton)      | `LandmarkRepositoryImpl`    | 2B    |
| `FilterShaderCache`      | `:data/filter`       | (self — @Singleton)      | `FilterViewModel` (Phase 3) | 2B    |
| `DataModule`             | `:data/di`           | —                        | All `:data` classes         | 2B    |

**Dependency rule verification (compile-time enforcement):**

```
:domain → nothing external (zero Android imports verified by kotlin.jvm plugin)
:data   → :domain (implementation)
:app    → :domain, :data, :presentation (unchanged from Phase 1)
```

---

## 10. Phase 2 Exit Gate Criteria

All 19 items below must pass before Phase 2 is declared complete and Phase 3 begins:

| #   | Gate Item                                                                 | Tool / Method                        | Status              |
| --- | ------------------------------------------------------------------------- | ------------------------------------ | ------------------- | --- |
| 1   | `./gradlew :domain:build` passes with zero errors                         | CI                                   | ☐                   |
| 2   | `./gradlew :data:build` passes with zero errors                           | CI                                   | ☐                   |
| 3   | `./gradlew :app:assembleDebug` still passes (Phase 1 regression check)    | CI                                   | ☐                   |
| 4   | All domain models defined — 7 files in `domain/model/`                    | CTO code review                      | ☐                   |
| 5   | All 5 repository interfaces defined (incl. `WallpaperRepository`)         | CTO code review                      | ☐                   |
| 6   | All 13 UseCase classes present and implement correct `invoke()` signature | CTO code review                      | ☐                   |
| 7   | `LightPresetSelector.selectPreset()` unit tests: 5 time cases pass        | `./gradlew :domain:test`             | ☐                   |
| 8   | `ScheduleLightPresetPollingUseCase` emits preset every 60s (Turbine test) | `./gradlew :domain:test`             | ☐                   |
| 9   | `GetRandomLandmarkUseCase` no-repeat window test: 61 calls, 60 unique     | `./gradlew :domain:test`             | ☐                   |
| 10  | `AddHistoryEntryUseCase` FIFO cap test: 201 calls → 200 entries remain    | `./gradlew :domain:test`             | ☐                   |
| 11  | `LandmarkJsonDataSource` parses `landmarks.json`: count = 350             | Instrumented test                    | ☐                   |
| 12  | `LandmarkRepositoryImpl.getAll()` flow emits non-empty list               | Unit test (fake DataSource)          | ☐                   |
| 13  | `FilterRepositoryImpl` reads/writes DataStore filter index                | Unit test (in-memory DataStore)      | ☐                   |
| 14  | `HistoryRepositoryImpl` FIFO eviction at 200 entries                      | Unit test (in-memory DataStore)      | ☐                   |
| 15  | `DataModule` compiles with Hilt (KSP generates component code)            | `./gradlew :data:kspDebugKotlin`     | ☐                   |
| 16  | `FilterShaderCache.shaders.size` == 14 (confirmed via unit log / device)  | Instrumented test or device log      | ☐                   |
| 17  | `landmarks.json` in `app/src/main/assets/`; `jq '.                        | length'` = 350                       | Manual verification | ☐   |
| 18  | `:domain` JaCoCo branch coverage ≥ 80%                                    | `./gradlew :domain:jacocoTestReport` | ☐                   |
| 19  | All 4 stale Phase 2B agent branches deleted after merge                   | `git branch -d ...`                  | ☐                   |

---

## 11. Monitoring Update Plan

Per `AGENTS.md §8.4` (progress sync protocol):

| Event                                     | Action                                                                                                                                 |
| ----------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------- |
| Phase 2A commit                           | Update `progress.md`: Phase 2A tasks 2.01–2.02 complete; session log entry                                                             |
| Phase 2B completion (all 4 agents merged) | Update `progress.md`: Phase 2B tasks 2.03–2.15 complete                                                                                |
| Phase 2 exit gate passed                  | Create `monitoring/checkpoints/phase2-data-domain-complete.json`; update `progress.md` phase status to COMPLETE; new session log entry |
| Phase 3 begins                            | Update `progress.md` Phase 3 status to ACTIVE                                                                                          |

**Checkpoint JSON schema (Phase 2 completion):**

```json
{
  "checkpoint": "phase2-data-domain-complete",
  "stage": 5,
  "phase": 2,
  "tasks_completed": [
    "2.01",
    "2.02",
    "2.03",
    "2.04",
    "2.05",
    "2.06",
    "2.07",
    "2.08",
    "2.09",
    "2.10",
    "2.11",
    "2.12",
    "2.13",
    "2.14",
    "2.15",
    "2.16"
  ],
  "domain_coverage_pct": "<JaCoCo result>",
  "landmarks_count": 350,
  "filter_shader_count": 14
}
```

---

## 12. Risk Register — Phase 2 Specific

| ID             | Description                                                                                                                                                                                                    | Probability | Impact        | Mitigation                                                                                                                                                       | Owner        | Status         |
| -------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------- | ------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------ | -------------- |
| **P2-RISK-01** | `GetRandomLandmarkUseCase` `@ViewModelScoped` — scoping annotation is Android-specific; `:domain` forbids Android imports. Without it, the sliding window state is `@Singleton` (shared across all instances). | Low         | Low           | CTO decision (§7B): Annotate as `@Inject constructor` only; binding scope declared in `DataModule` via `@Binds @ViewModelScoped`.                                | CTO          | Open           |
| **P2-RISK-02** | `WallpaperRepository` interface depends on `FilterType` — Agent-B defines this interface (not Kofi in Phase 2A). If Agent-B completes before Phase 2A is merged, the compile will fail.                        | Very Low    | Low           | Phase 2A is a hard prerequisite for Phase 2B start. All agents base on Phase 2A commit.                                                                          | Kofi         | Mitigated      |
| **P2-RISK-03** | `JaCoCo` configuration not yet in `:domain/build.gradle.kts`. Phase 2C needs to add the JaCoCo plugin before coverage can be measured.                                                                         | Medium      | Medium        | Add `jacoco` plugin application to `:domain/build.gradle.kts` in Phase 2C before running coverage report. Not a Technology Decision Lock issue (Gradle tooling). | Kofi + Eng 1 | Open           |
| **P2-RISK-04** | `landmarks.json` extended fields from Stage 2 (brief, yearBuilt, etc.) produce unexpected behaviour if `ignoreUnknownKeys` is false.                                                                           | Low         | Medium        | `DataModule` sets `ignoreUnknownKeys = true` (ADR-004 §Hilt Module). Mitigated by design.                                                                        | Agent-D      | Mitigated      |
| **Q-LM-1**     | `mapboxIconId` values unpopulated across all 350 entries. POI rendering falls back to default Mapbox icon during Phase 2 development (acceptable for data layer testing).                                      | High        | Low (Phase 2) | Task 2.11 sets `mapboxIconId = ""` explicitly. Phase 5 task 5.04 closes Q-LM-1 before Stage 6.                                                                   | Kofi         | Open — Phase 5 |
| **P2-RISK-05** | `FilterShaderCache` (task 2.15) uses `RuntimeShader` (API 33). The `:data` module has `minSdk = 33`. However, any instrumented test running on an API < 33 emulator will crash.                                | Low         | Low           | CI device matrix must use API 33+ AVDs only. Document in `TEST-ARCHITECTURE-DOCUMENT.md` §4.                                                                     | Eng 6        | Open           |

---

_Produced by CTO Dr. Kenji Nakamura · Stage 5 Phase 2 — MAPAPER v1.0 · 2026-06-08_
_Submitted for CEO + Party A gate approval. Phase 2 execution begins only on approval._

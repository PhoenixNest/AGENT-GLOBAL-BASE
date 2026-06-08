# MAPAPER — Stage 5 Phase 1 Foundation: Implementation Plan

> **Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
> **Stage:** 5 — Software Development
> **Phase:** 1 — Foundation (Weeks 1–2, 14 Tasks)
> **Produced by:** CTO Dr. Kenji Nakamura · Android Chapter Lead Kofi Asante-Mensah
> **Date:** 2026-06-08
> **Status:** SUBMITTED FOR CEO GATE APPROVAL — Development cannot begin until approval received

> ⚠️ TECHNOLOGY DECISION LOCK IS ACTIVE. All ADRs (ADR-001 through ADR-009) and TSD v1.0 are
> immutable. No stack change is permitted at Stage 5. Any deviation requires a new ADR and full
> Stage 3 re-entry. Reference: `stage-3-architecture/` and `CLAUDE.md §4`.

---

## Table of Contents

1. [Objectives and Success Criteria](#1-objectives-and-success-criteria)
2. [CC-00 Engineering Pattern Integration](#2-cc-00-engineering-pattern-integration)
3. [Multi-Agent Swarm Topology](#3-multi-agent-swarm-topology)
4. [Git Worktree Strategy](#4-git-worktree-strategy)
5. [Phase 1 Task Matrix](#5-phase-1-task-matrix)
6. [Codebase Directory Structure](#6-codebase-directory-structure)
7. [File Specifications by Agent](#7-file-specifications-by-agent)
   - [7A. Phase 1A — Serial Bootstrap (Kofi)](#7a-phase-1a--serial-bootstrap-kofi-tasks-101102)
   - [7B. Agent-A Worktree — Hilt DI + R8 (Kofi)](#7b-agent-a-worktree--hilt-di--r8-tasks-105-109)
   - [7C. Agent-B Worktree — Compose + Mapbox + Theme (Android Eng 1 + 4)](#7c-agent-b-worktree--compose--mapbox--theme-tasks-103-104-114)
   - [7D. Agent-C Worktree — Token Security (Android Eng 2)](#7d-agent-c-worktree--token-security-tasks-106-107-108)
   - [7E. Agent-D Worktree — CI/CD + Network + Strings (Android Eng 3 + 4)](#7e-agent-d-worktree--cicd--network--strings-tasks-110-111-112-113)
8. [Integration Protocol](#8-integration-protocol)
9. [Dependency Version Table](#9-dependency-version-table)
10. [Phase 1 Exit Gate Criteria](#10-phase-1-exit-gate-criteria)
11. [Monitoring Update Plan](#11-monitoring-update-plan)
12. [Risk Register — Phase 1 Specific](#12-risk-register--phase-1-specific)

---

## 1. Objectives and Success Criteria

Phase 1 establishes the buildable, lintable, test-green multi-module Android project skeleton
before any feature code is written. Every subsequent phase (Data+Domain, Presentation,
Save+Set, Integration+Polish) is blocked until Phase 1 is complete and its exit gate passes.

**Primary Objective:** Create a compilable, lint-clean, CI-passing multi-module Android
project at `company/project/mapaper/codebase/` that satisfies all security controls (ADR-006
through ADR-009) and has no hardcoded strings, no committed tokens, and a fully active
pre-commit hook.

**Phase 1 Success State:**

| Gate Item                                                    | Verifiable By             |
| :----------------------------------------------------------- | :------------------------ |
| `./gradlew build` succeeds on clean checkout                 | CI + Android Lead         |
| `./gradlew lint` passes with zero errors                     | CI                        |
| All unit test suites pass (empty at Phase 1)                 | CI                        |
| Pre-commit hook blocks `pk.eyJ…` / `sk.eyJ…` tokens          | Android Lead manual test  |
| `key-index.csv` committed and correctly populated            | Android Lead + CTO review |
| `strings.xml` scaffold present + `HardcodedText` lint active | CI lint pass              |
| `SingleActivity` (MapaperActivity) renders                   | Android Lead device run   |
| Cartographic Luxe dark theme active as app theme             | Android Lead device run   |
| Semgrep + CodeQL scans integrated into CI                    | CI run on first PR        |
| `network_security_config.xml` present + referenced           | Android Lead + CTO review |

---

## 2. CC-00 Engineering Pattern Integration

Per the CEO's directive, Phase 1 integrates Dr. Elias Vance's CC-00 engineering concepts
across five dimensions. Every architectural decision below can be traced to a CC-00 pattern.

### Layer 1 — Prompt Engineering → String Taxonomy (ADR-005)

The `strings.xml` dot-notation key structure (`<feature>.<screen>.<element>`) directly
implements the **structured prompt template** principle from CC-00 Layer 1. Instead of
freeform, context-free strings, every user-visible string is a typed, scoped instruction with
a canonical identifier. The `HardcodedText` CI lint rule enforces prompt discipline — no
string may exist outside the taxonomy, just as no instruction may exist outside the prompt
template structure.

Reference: `core-component-00/prompt-engineering/`

### Layer 2 — Context Engineering → Module Architecture

The four-module Gradle structure maps directly to the **Four-Slot Context Window**:

| CC-00 Slot        | MAPAPER Module  | Analogous Role                                       |
| :---------------- | :-------------- | :--------------------------------------------------- |
| System Context    | `:domain`       | Pure Kotlin contracts — immutable, zero Android deps |
| Episodic Memory   | `:data`         | Persistent state — DataStore, AssetManager           |
| Working Memory    | `:presentation` | Transient UI state — ViewModels, StateFlow           |
| Procedural Memory | `:app`          | Entry points — wiring, DI root, Activity             |

Hilt functions as the **Context Assembler** (`context_assembler.py` equivalent): it provisions
the correct component instances into each context slot at the right lifecycle scope
(`@Singleton`, `@ViewModelScoped`).

Reference: `core-component-00/context-engineering/implementations/context_assembler.py`

### Layer 3 — Harness Engineering → CI/CD + Pre-Commit Guards

The Phase 1 CI/CD pipeline and pre-commit hook implement the CC-00 **Error Boundary Pattern**:

| CC-00 Pattern        | Phase 1 Implementation                                             |
| :------------------- | :----------------------------------------------------------------- |
| `error_boundary.py`  | CI gates: build fails fast on compile error, lint error, test fail |
| `tool_registry.py`   | Pre-commit hook: blocks staged files containing token patterns     |
| `context_monitor.py` | Semgrep + CodeQL SAST: continuous security monitoring on every PR  |

The fail-on-high-severity policy for SAST mirrors the harness's `ABORT` recovery strategy for
critical boundary violations.

Reference: `core-component-00/harness-engineering/implementations/error_boundary.py`

### Layer 4 — RAG → Bundled Asset Knowledge Base

The `assets/landmarks.json` + `AssetManager` architecture implements the **Retrieval-Augmented
Generation** pattern: a pre-indexed, domain-curated knowledge store accessed at runtime without
network latency. The ADR-004 data layer is the "retrieval pipeline" — `LandmarkDataSource`
plays the role of the retriever, and `LandmarkRepositoryImpl` is the augmented response generator.

Phase 1 creates the `assets/` folder structure within `:data` to receive `landmarks.json` in
Phase 2.

Reference: `core-component-00/retrieval-augmented-generation/`

### Layer 5 — Multi-Agent Engineering → Parallel Worktree Swarm

Phase 1B executes as a **four-agent parallel swarm** using git worktree isolation — the
canonical MAE pattern from `core-component-00/multi-agent-engineering/fundamentals/git-worktree-orchestration.md`.
Each worktree agent operates on an isolated branch, eliminating filesystem contention. The
integration agent (Kofi) performs the merge lifecycle after all four complete, applying the
three-tier **Context Handoff Protocol** (Scoped tier) between each merge.

Reference: `core-component-00/multi-agent-engineering/implementations/swarm_orchestrator.py`

---

## 3. Multi-Agent Swarm Topology

Phase 1 executes in two sequential macro-phases:

```
Phase 1A: Serial Bootstrap (Kofi, ~2 days)
    Tasks 1.01 → 1.02
    Creates the shared Gradle scaffold that all Phase 1B agents branch from
    No worktree needed — direct commit on company/dev/mapaper

Phase 1B: Parallel Swarm (4 agents, ~7 days concurrent)
    Agent A: Kofi          →  Hilt DI + R8
    Agent B: Eng 1 + Eng 4 →  Compose BOM + Mapbox + Theme + SingleActivity
    Agent C: Eng 2         →  Token security protocol
    Agent D: Eng 3 + Eng 4 →  CI/CD + Network Security Config + strings.xml

Phase 1C: Integration (Kofi, ~1 day)
    Merge all 4 worktrees → company/dev/mapaper
    Resolve conflicts → verify buildability → update monitoring
```

### Swarm Roles

| Role             | Personnel                         | Scope                                         |
| :--------------- | :-------------------------------- | :-------------------------------------------- |
| **Orchestrator** | Kofi Asante-Mensah (Android Lead) | Provisions worktrees, owns Phase 1A and 1C    |
| **Worker A**     | Kofi Asante-Mensah                | Hilt DI + R8 obfuscation                      |
| **Worker B**     | Android Eng 1 + Android Eng 4     | Compose, Mapbox, theme, SingleActivity        |
| **Worker C**     | Android Eng 2                     | Token protocol, pre-commit hook, key-index    |
| **Worker D**     | Android Eng 3 + Android Eng 4     | CI/CD pipeline, Network Security, strings.xml |
| **Integration**  | Kofi Asante-Mensah                | Merge all 4 worktrees, conflict resolution    |
| **Stage Coord.** | Marcus Andersson (VP Mobile)      | Checkpoint sync with CTO and CDO              |

---

## 4. Git Worktree Strategy

### Branches

| Worktree | Branch Name                              | Owner           | Tasks                  |
| :------- | :--------------------------------------- | :-------------- | :--------------------- |
| —        | `company/dev/mapaper` (main)             | Kofi (Phase 1A) | 1.01, 1.02             |
| Agent A  | `agent/kofi/p1-hilt-r8`                  | Kofi            | 1.05, 1.09             |
| Agent B  | `agent/android-eng-1-4/p1-compose-theme` | Eng 1 + Eng 4   | 1.03, 1.04, 1.14       |
| Agent C  | `agent/android-eng-2/p1-token-security`  | Eng 2           | 1.06, 1.07, 1.08       |
| Agent D  | `agent/android-eng-3-4/p1-ci-infra`      | Eng 3 + Eng 4   | 1.10, 1.11, 1.12, 1.13 |

### Worktree Lifecycle Commands (PowerShell)

```powershell
# Phase 1A completes on company/dev/mapaper
# Phase 1B provision — run from repo root after Phase 1A merges
git worktree add ..\mapaper-p1-hilt-r8 -b agent/kofi/p1-hilt-r8
git worktree add ..\mapaper-p1-compose-theme -b "agent/android-eng-1-4/p1-compose-theme"
git worktree add ..\mapaper-p1-token -b agent/android-eng-2/p1-token-security
git worktree add ..\mapaper-p1-ci-infra -b "agent/android-eng-3-4/p1-ci-infra"

# Phase 1C integration — merge in dependency order
git merge --no-ff agent/kofi/p1-hilt-r8
git merge --no-ff "agent/android-eng-1-4/p1-compose-theme"
git merge --no-ff agent/android-eng-2/p1-token-security
git merge --no-ff "agent/android-eng-3-4/p1-ci-infra"

# Cleanup after all merges verified
git worktree remove ..\mapaper-p1-hilt-r8
git worktree remove ..\mapaper-p1-compose-theme
git worktree remove ..\mapaper-p1-token
git worktree remove ..\mapaper-p1-ci-infra
git worktree prune
```

### Commit Format (Mandatory — per AGENTS.md §8.5)

```
agent/<name>: <verb-phrase> (≤72 chars, imperative, lowercase)

- Detailed change item 1
- Detailed change item 2
- Detailed change item 3
```

Single-line commits with no body are a **P2 defect**. Every commit must have at least three
bulleted body items describing discrete changes.

### Conflict Prediction and Resolution

| File                               | Conflicting Agents | Resolution Strategy                                                                               |
| :--------------------------------- | :----------------- | :------------------------------------------------------------------------------------------------ |
| `app/build.gradle.kts`             | A, B, C            | Integrate sequentially: A → B sections → C section                                                |
| `app/src/main/AndroidManifest.xml` | B, D               | D adds `<meta-data>` + `network_security_config`; B adds activity declaration; integrate manually |

---

## 5. Phase 1 Task Matrix

| #    | Task                                                                    | Agent   | Week | Files Produced (primary)                                                                                                       |
| :--- | :---------------------------------------------------------------------- | :------ | :--- | :----------------------------------------------------------------------------------------------------------------------------- |
| 1.01 | Create Gradle multi-module project scaffold                             | Kofi    | W1   | `settings.gradle.kts`, `build.gradle.kts` (root + 4 modules), `gradle/libs.versions.toml`, `gradle/wrapper/`                   |
| 1.02 | Configure SDK versions, Kotlin K2, AGP, Gradle wrapper                  | Kofi    | W1   | Modifies files from 1.01; `.gitignore`, `local.properties` (template)                                                          |
| 1.03 | Add Compose BOM 2026.06.00 + Material3 to `:presentation`               | Agent B | W1–2 | `:presentation/build.gradle.kts`                                                                                               |
| 1.04 | Add Mapbox Maps SDK 11.24.3 + Compose Extension to `:presentation`      | Agent B | W1–2 | `:presentation/build.gradle.kts` (extends 1.03)                                                                                |
| 1.05 | Configure Hilt DI: `@HiltAndroidApp`, module graph                      | Agent A | W1–2 | `app/src/main/java/io/dev/mapaper/MapaperApplication.kt`, `app/src/main/java/io/dev/mapaper/di/AppModule.kt`                   |
| 1.06 | Implement two-token protocol: `local.properties` + `BuildConfig` inject | Agent C | W1–2 | `local.properties.template`, `app/build.gradle.kts` (buildConfigField section)                                                 |
| 1.07 | Write + register pre-commit hook; validate in CI                        | Agent C | W1–2 | `scripts/pre-commit`, `.git/hooks/pre-commit` (symlink), CI step                                                               |
| 1.08 | Create `key-index.csv` with all BuildConfig token fields                | Agent C | W1–2 | `key-index.csv`                                                                                                                |
| 1.09 | Configure R8 full-mode obfuscation + ProGuard keep-rules                | Agent A | W1–2 | `app/proguard-rules.pro`, `app/build.gradle.kts` (release block)                                                               |
| 1.10 | Set up Network Security Config + reference in `AndroidManifest.xml`     | Agent D | W1–2 | `app/src/main/res/xml/network_security_config.xml`, `app/src/main/AndroidManifest.xml`                                         |
| 1.11 | Configure CI/CD (GitHub Actions): build, lint, unit-test on every PR    | Agent D | W1   | `.github/workflows/android-ci.yml`                                                                                             |
| 1.12 | Integrate Semgrep + CodeQL SAST; fail-on-high-severity policy           | Agent D | W1–2 | `.github/workflows/security-scan.yml`                                                                                          |
| 1.13 | Scaffold `strings.xml` + `HardcodedText` lint rule                      | Agent D | W1–2 | `app/src/main/res/values/strings.xml`, `lint.xml`                                                                              |
| 1.14 | Scaffold `MapaperActivity`, Cartographic Luxe theme, colors             | Agent B | W2   | `app/src/main/java/io/dev/mapaper/MainActivity.kt`, `app/src/main/res/values/themes.xml`, `app/src/main/res/values/colors.xml` |

**Phase 1 Exit Gate:** All 14 tasks complete and green, CI passes on main branch, pre-commit
hook active, `key-index.csv` present, `strings.xml` scaffold committed.

---

## 6. Codebase Directory Structure

The following structure will be created under `company/project/mapaper/codebase/` at the
completion of Phase 1. Directories marked `(Phase 2+)` will have placeholder `.gitkeep` files
only; feature code is written in later phases.

```
codebase/
├── .gitignore                              ← Excludes local.properties, *.keystore, /build/
├── .gitattributes                          ← CRLF/LF normalization for Windows (*.md text=crlf)
├── local.properties.template              ← Token placeholders ONLY — never committed with real values
├── key-index.csv                          ← BuildConfig token registry (ADR-006, Task 1.08)
├── lint.xml                               ← Project-level lint config (HardcodedText severity=error)
├── settings.gradle.kts                    ← Module includes + Mapbox Maven repo credentials
├── build.gradle.kts                       ← Root project — plugin declarations only
├── gradle/
│   ├── libs.versions.toml                 ← Version catalog (single source of all dependency versions)
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties      ← Gradle 9.4.1 distribution URL
├── scripts/
│   └── pre-commit                         ← Bash hook: blocks pk.eyJ / sk.eyJ patterns (ADR-008)
├── .github/
│   └── workflows/
│       ├── android-ci.yml                 ← Build + lint + unit-test on every PR (Task 1.11)
│       └── security-scan.yml             ← Semgrep + CodeQL SAST (Task 1.12)
├── app/
│   ├── build.gradle.kts                   ← App module: plugins, android config, dependencies, buildConfigField
│   ├── proguard-rules.pro                 ← R8 keep rules for Mapbox, Hilt, Compose, Serialization
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml        ← SingleActivity (exported), HTTPS-only, FLAG_SECURE, network_security_config ref
│       │   ├── java/io/dev/mapaper/
│       │   │   ├── MapaperApplication.kt  ← @HiltAndroidApp, MapboxOptions.accessToken init (ADR-008)
│       │   │   ├── MainActivity.kt        ← @AndroidEntryPoint, enableEdgeToEdge, Scaffold placeholder
│       │   │   └── di/
│       │   │       └── AppModule.kt       ← @Module @InstallIn(SingletonComponent) — empty Phase 1 stub
│       │   └── res/
│       │       ├── values/
│       │       │   ├── strings.xml        ← Dot-notation scaffold: app.name, onboarding.*, settings.* (ADR-005)
│       │       │   ├── themes.xml         ← MapaperTheme: MaterialTheme3 dark + Cartographic Luxe amber bronze
│       │       │   └── colors.xml         ← Amber bronze #E8A74B, dark surface, on-surface, background
│       │       ├── xml/
│       │       │   └── network_security_config.xml  ← HTTPS-only, system CA trust (ADR-009)
│       │       └── font/                  ← (Phase 3) Typeface assets declared here
│       ├── test/
│       │   └── java/io/dev/mapaper/
│       │       └── .gitkeep
│       └── androidTest/
│           └── java/io/dev/mapaper/
│               └── .gitkeep
├── domain/
│   ├── build.gradle.kts                   ← Pure Kotlin module — zero Android deps, JUnit 5 test config
│   └── src/
│       ├── main/
│       │   └── java/io/dev/mapaper/domain/
│       │       └── .gitkeep               ← Phase 2: model/, repository/, usecase/ created here
│       └── test/
│           └── java/io/dev/mapaper/domain/
│               └── .gitkeep
├── data/
│   ├── build.gradle.kts                   ← Android library: DataStore, serialization, :domain dep
│   └── src/
│       ├── main/
│       │   ├── java/io/dev/mapaper/data/
│       │   │   └── .gitkeep               ← Phase 2: source/, repository/, di/ created here
│       │   └── assets/
│       │       └── .gitkeep               ← Phase 2: landmarks.json placed here (ADR-004)
│       └── test/
│           └── java/io/dev/mapaper/data/
│               └── .gitkeep
└── presentation/
    ├── build.gradle.kts                   ← Android library: Compose BOM, Mapbox, :domain dep
    └── src/
        ├── main/
        │   └── java/io/dev/mapaper/presentation/
        │       └── .gitkeep               ← Phase 3: map/, panel/, filter/, etc. created here
        ├── test/
        │   └── java/io/dev/mapaper/presentation/
        │       └── .gitkeep
        └── androidTest/
            └── java/io/dev/mapaper/presentation/
                └── .gitkeep
```

---

## 7. File Specifications by Agent

### 7A. Phase 1A — Serial Bootstrap (Kofi, Tasks 1.01–1.02)

#### `settings.gradle.kts`

```kotlin
pluginManagement {
    repositories {
        google { mavenContent { includeGroupByRegex(".*google.*"); includeGroupByRegex(".*android.*") } }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google { mavenContent { includeGroupByRegex(".*google.*"); includeGroupByRegex(".*android.*") } }
        mavenCentral()
        maven {
            url = uri("https://api.mapbox.com/downloads/v2/releases/maven")
            credentials {
                username = "mapbox"
                password = providers.gradleProperty("MAPBOX_SECRET_TOKEN")
                    .orElse(System.getenv("MAPBOX_SECRET_TOKEN") ?: "")
                    .get()
            }
            authentication { create<BasicAuthentication>("basic") }
        }
    }
}

rootProject.name = "mapaper"
include(":app", ":domain", ":data", ":presentation")
```

**Note:** `MAPBOX_SECRET_TOKEN` is read from `local.properties` (via `providers.gradleProperty`)
or the CI environment secret `MAPBOX_SECRET_TOKEN`. It is never hardcoded.

#### `build.gradle.kts` (root)

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
```

#### `gradle/libs.versions.toml`

```toml
[versions]
agp                 = "9.2.0"
kotlin              = "2.4.0"
ksp                 = "2.4.0-1.0.30"
hilt                = "2.59.2"
hilt-androidx       = "1.3.0"
compose-bom         = "2026.06.00"
activity-compose    = "1.13.0"
lifecycle           = "2.10.0"
datastore           = "1.2.1"
coroutines          = "1.11.0"
serialization       = "1.11.0"
mapbox              = "11.24.3"
junit4              = "4.13.2"
junit5              = "6.1.0"
mockk               = "1.14.9"
turbine             = "1.2.1"
espresso            = "3.7.0"
androidx-test       = "1.7.0"

[libraries]
# Mapbox (exact pin — ADR-001, TSD §4)
mapbox-maps         = { group = "com.mapbox.maps", name = "android", version.ref = "mapbox" }
mapbox-maps-compose = { group = "com.mapbox.maps", name = "android-compose", version.ref = "mapbox" }

# Compose BOM (ADR-002, TSD §3)
compose-bom         = { group = "androidx.compose", name = "compose-bom", version.ref = "compose-bom" }
compose-ui          = { group = "androidx.compose.ui", name = "ui" }
compose-ui-preview  = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
compose-material3   = { group = "androidx.compose.material3", name = "material3" }

# Activity + Lifecycle (ADR-002)
activity-compose    = { group = "androidx.activity", name = "activity-compose", version.ref = "activity-compose" }
lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }
lifecycle-runtime-compose   = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycle" }

# Hilt — KSP mandatory; kapt FORBIDDEN (ADR-002, TSD §10)
hilt-android        = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler       = { group = "com.google.dagger", name = "hilt-android-compiler", version.ref = "hilt" }
hilt-nav-compose    = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hilt-androidx" }
hilt-compiler-androidx = { group = "androidx.hilt", name = "hilt-compiler", version.ref = "hilt-androidx" }

# DataStore (ADR-004, TSD §6)
datastore-prefs     = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }

# Coroutines (ADR-002, TSD §2)
coroutines-android  = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }

# Serialization (ADR-004, TSD §6)
serialization-json  = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "serialization" }

# Test
test-junit4         = { group = "junit", name = "junit", version.ref = "junit4" }
test-junit5-api     = { group = "org.junit.jupiter", name = "junit-jupiter-api", version.ref = "junit5" }
test-junit5-engine  = { group = "org.junit.jupiter", name = "junit-jupiter-engine", version.ref = "junit5" }
test-mockk          = { group = "io.mockk", name = "mockk", version.ref = "mockk" }
test-turbine        = { group = "app.cash.turbine", name = "turbine", version.ref = "turbine" }
test-coroutines     = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "coroutines" }
test-compose-ui     = { group = "androidx.compose.ui", name = "ui-test-junit4" }
test-espresso       = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espresso" }
test-rules          = { group = "androidx.test", name = "rules", version.ref = "androidx-test" }
test-runner         = { group = "androidx.test", name = "runner", version.ref = "androidx-test" }

[plugins]
android-application     = { id = "com.android.application", version.ref = "agp" }
android-library         = { id = "com.android.library", version.ref = "agp" }
kotlin-android          = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose          = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
ksp                     = { id = "com.google.devtools.ksp", version.ref = "ksp" }
hilt                    = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
kotlin-serialization    = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
```

#### `gradle/wrapper/gradle-wrapper.properties`

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-9.4.1-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

#### `.gitignore`

```
# Build outputs
/build/
**/build/
*.apk
*.aab

# Secrets — NEVER committed (ADR-008, SR-001)
local.properties
*.jks
*.keystore

# IDE
.idea/
*.iml
.DS_Store

# Gradle cache
.gradle/
gradle/caches/

# Android generated
/app/release/
```

#### `local.properties.template`

```properties
# MAPAPER local.properties — TEMPLATE ONLY
# Copy to local.properties and fill in real values.
# local.properties is gitignored and MUST NEVER be committed.
# See key-index.csv for rotation ownership. (ADR-008, SR-001, SR-002)

sdk.dir=/path/to/android/sdk
MAPBOX_PUBLIC_TOKEN=pk.eyJ<REPLACE_WITH_YOUR_PUBLIC_TOKEN>
MAPBOX_SECRET_TOKEN=sk.eyJ<REPLACE_WITH_YOUR_SECRET_TOKEN>
```

---

### 7B. Agent-A Worktree — Hilt DI + R8 (Tasks 1.05, 1.09)

#### `app/src/main/java/io/dev/mapaper/MapaperApplication.kt`

```kotlin
package io.dev.mapaper

import android.app.Application
import com.mapbox.maps.MapboxOptions
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point. Initialises Mapbox SDK with the access token
 * injected at build time via BuildConfig (ADR-006, ADR-008).
 *
 * Hilt generates the component hierarchy from this class upward (@HiltAndroidApp).
 */
@HiltAndroidApp
class MapaperApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        MapboxOptions.accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN
    }
}
```

#### `app/src/main/java/io/dev/mapaper/di/AppModule.kt`

```kotlin
package io.dev.mapaper.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Root Hilt module. Binds singleton-scoped infrastructure providers.
 * Phase 2 will populate this module with AssetManager, DataStore, and
 * repository bindings. Phase 1 stub satisfies Hilt's component graph
 * requirements without circular dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule
```

#### `app/proguard-rules.pro`

```proguard
# Mapbox Maps SDK — preserve all public API surface
-keep class com.mapbox.** { *; }
-dontwarn com.mapbox.**
-keep interface com.mapbox.** { *; }

# Hilt — preserve generated DI component classes
-keep @dagger.hilt.InstallIn class * { *; }
-keep class dagger.hilt.** { *; }
-dontwarn dagger.hilt.**

# Kotlin serialization — preserve @SerialName annotated fields (ADR-004)
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class ** {
    @kotlinx.serialization.SerialName <fields>;
}
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**

# Kotlin coroutines
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**

# Jetpack Compose — tooling exclusions
-dontwarn androidx.compose.ui.tooling.**
-keep class androidx.compose.ui.tooling.** { *; }
```

#### `app/build.gradle.kts` — Agent-A sections

Agent A fills in these sections of `app/build.gradle.kts` (started in Phase 1A and extended
by each agent):

```kotlin
// Agent-A additions: plugins, Hilt, R8 release block
plugins {
    // ... (base plugins from Phase 1A)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    // ... (base config from Phase 1A)
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }
}

dependencies {
    // Hilt — KSP only, never kapt (ADR-002, TSD §10)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.compiler.androidx)
    implementation(libs.hilt.nav.compose)
}
```

---

### 7C. Agent-B Worktree — Compose + Mapbox + Theme (Tasks 1.03, 1.04, 1.14)

#### `:presentation/build.gradle.kts`

```kotlin
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "io.dev.mapaper.presentation"
    compileSdk = 37

    defaultConfig {
        minSdk = 33
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions { jvmTarget = "17" }

    buildFeatures { compose = true }
}

dependencies {
    implementation(project(":domain"))

    // Compose BOM — all compose versions pinned by BOM (ADR-002, TSD §3)
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.preview)
    implementation(libs.compose.material3)

    // Lifecycle + ViewModel Compose integration (ADR-002)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)

    // Mapbox Maps SDK + Compose Extension (exact pin 11.24.3 — ADR-001, TSD §4)
    implementation(libs.mapbox.maps)
    implementation(libs.mapbox.maps.compose)

    // Hilt ViewModel injection
    implementation(libs.hilt.nav.compose)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.compiler.androidx)

    // Test
    testImplementation(libs.test.junit5.api)
    testRuntimeOnly(libs.test.junit5.engine)
    testImplementation(libs.test.mockk)
    testImplementation(libs.test.turbine)
    testImplementation(libs.test.coroutines)
    androidTestImplementation(composeBom)
    androidTestImplementation(libs.test.compose.ui)
    androidTestImplementation(libs.test.espresso)
    androidTestImplementation(libs.test.runner)
    androidTestImplementation(libs.test.rules)
}
```

#### `app/src/main/java/io/dev/mapaper/MainActivity.kt`

```kotlin
package io.dev.mapaper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import io.dev.mapaper.presentation.theme.MapaperTheme

/**
 * Single Activity entry point (ADR-002). All navigation uses ModalBottomSheet
 * state hoisting — no NavController for panels.
 *
 * Phase 1: Cartographic Luxe dark theme scaffold only.
 * Phase 3: MapScreen composable wired in.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MapaperTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    // Phase 3: MapScreen() injected here
                }
            }
        }
    }
}
```

#### `app/src/main/res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!--
        Cartographic Luxe v2.0 — always-dark theme (ADR-002, IDS v1.1).
        Primary accent: Amber Bronze #E8A74B.
        Map canvas is always dark regardless of system dark-mode setting.
    -->
    <style name="Theme.Mapaper" parent="Theme.Material3.Dark.NoActionBar">
        <item name="colorPrimary">@color/amber_bronze</item>
        <item name="colorPrimaryVariant">@color/amber_bronze_dark</item>
        <item name="colorOnPrimary">@color/on_primary</item>
        <item name="colorSurface">@color/surface_dark</item>
        <item name="colorOnSurface">@color/on_surface</item>
        <item name="android:windowBackground">@color/background_dark</item>
        <item name="android:statusBarColor">@android:color/transparent</item>
        <item name="android:navigationBarColor">@android:color/transparent</item>
        <item name="android:windowLightStatusBar">false</item>
    </style>
</resources>
```

#### `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Cartographic Luxe v2.0 palette (IDS v1.1, CDO Yuki Tanaka-Chen) -->
    <color name="amber_bronze">#E8A74B</color>
    <color name="amber_bronze_dark">#C4882A</color>
    <color name="on_primary">#1C1208</color>
    <color name="surface_dark">#121212</color>
    <color name="on_surface">#E0D8CC</color>
    <color name="background_dark">#0A0A0A</color>
    <color name="map_overlay_scrim">#80000000</color>
</resources>
```

> **Note for Phase 3:** Typefaces (Bonheur Royale, Roboto Mono, Google Sans Flex) are
> declared in a Compose `Typography` object in `:presentation`, not in XML resources. The
> `font/` resource directory is created in Phase 3 alongside the `MapaperTheme` composable.

---

### 7D. Agent-C Worktree — Token Security (Tasks 1.06, 1.07, 1.08)

#### `app/build.gradle.kts` — Agent-C sections (buildConfigField additions)

```kotlin
// Agent-C addition: BuildConfig token injection (ADR-006, ADR-008)
android {
    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // Inject Mapbox public access token from local.properties → CI secret → BuildConfig
        // The token is obfuscated by R8 in release builds (ADR-006).
        buildConfigField(
            "String",
            "MAPBOX_ACCESS_TOKEN",
            "\"${properties["MAPBOX_PUBLIC_TOKEN"] ?: System.getenv("MAPBOX_PUBLIC_TOKEN") ?: ""}\"",
        )
    }
}
```

#### `scripts/pre-commit`

```bash
#!/usr/bin/env bash
# Pre-commit hook: block staged files containing Mapbox token patterns (ADR-008, SR-001).
# Install: cp scripts/pre-commit .git/hooks/pre-commit && chmod +x .git/hooks/pre-commit
# CI validates this hook is active on every build (Task 1.11).

set -euo pipefail

FORBIDDEN_PATTERNS=("pk\.eyJ" "sk\.eyJ")

for pattern in "${FORBIDDEN_PATTERNS[@]}"; do
    if git diff --cached --name-only | xargs grep -rEl "$pattern" 2>/dev/null | grep -v "^$"; then
        echo "BLOCKED: staged file contains a Mapbox token pattern ($pattern)."
        echo "Remove token from staged files. Store tokens in local.properties only (ADR-008)."
        exit 1
    fi
done

exit 0
```

#### `key-index.csv`

```csv
field_name,type,injection_point,default_value,rotation_owner,adr_reference,notes
MAPBOX_ACCESS_TOKEN,String,BuildConfig via buildConfigField,<empty-string>,Party A,ADR-006/ADR-008,Public token (pk.eyJ). Injected from local.properties:MAPBOX_PUBLIC_TOKEN or CI secret MAPBOX_PUBLIC_TOKEN. R8-obfuscated in release.
MAPBOX_SECRET_TOKEN,String,settings.gradle.kts Mapbox Maven credentials,<not-in-BuildConfig>,Party A,ADR-008,Secret token (sk.eyJ). Used for SDK downloads only. Never in BuildConfig or source code. Stored in local.properties and CI secret MAPBOX_SECRET_TOKEN.
```

---

### 7E. Agent-D Worktree — CI/CD + Network + Strings (Tasks 1.10, 1.11, 1.12, 1.13)

#### `app/src/main/res/xml/network_security_config.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
    Network Security Config: HTTPS-only, system CA trust (ADR-009, SR-006).
    Certificate pinning deferred to v1.1 (ADR-009, risk-accepted).
    No cleartext traffic permitted under any configuration.
-->
<network-security-config>
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>
```

#### `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Network access for Mapbox tile streaming -->
    <uses-permission android:name="android.permission.INTERNET" />
    <!-- Wallpaper write permission for WallpaperManager (Phase 4) -->
    <uses-permission android:name="android.permission.SET_WALLPAPER" />

    <!--
        No ACCESS_FINE_LOCATION or ACCESS_COARSE_LOCATION (SR-014).
        android:allowBackup="false" — DataStore content excluded (ADR-007).
        android:usesCleartextTraffic="false" — enforced by network_security_config (ADR-009).
    -->
    <application
        android:name=".MapaperApplication"
        android:allowBackup="false"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Mapaper"
        android:usesCleartextTraffic="false"
        android:networkSecurityConfig="@xml/network_security_config">

        <!--
            MainActivity: exported=true (launcher intent, ADR-007 SR-013).
            All other components: exported=false.
        -->
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

    </application>

</manifest>
```

#### `app/src/main/res/values/strings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
    String taxonomy: <feature>.<screen>.<element> dot-notation (ADR-005).
    All user-visible text must be declared here. Zero hardcoded strings in code.
    HardcodedText lint rule: severity=error, enforced in CI (Task 1.13).
-->
<resources>
    <!-- App-level -->
    <string name="app_name">Mapaper</string>

    <!-- Onboarding (Phase 4) -->
    <string name="onboarding_welcome_title">Discover the World</string>
    <string name="onboarding_welcome_body">350 landmarks. 14 filters. One tap to set your wallpaper.</string>
    <string name="onboarding_terms_prompt">By continuing, you agree to the Mapbox Terms of Service.</string>
    <string name="onboarding_terms_action">Review Terms</string>
    <string name="onboarding_telemetry_title">Help Improve Mapbox</string>
    <string name="onboarding_telemetry_body">Mapbox may collect anonymous usage data to improve the map experience.</string>
    <string name="onboarding_telemetry_accept">Allow</string>
    <string name="onboarding_telemetry_decline">Decline</string>
    <string name="onboarding_continue_action">Get Started</string>

    <!-- Map screen (Phase 3) -->
    <string name="map_fab_landmarks_description">Browse Landmarks</string>
    <string name="map_fab_random_description">Random Landmark</string>
    <string name="map_fab_save_description">Save Wallpaper</string>
    <string name="map_fab_settings_description">Settings</string>
    <string name="map_attribution_chip">© Mapbox · © OpenStreetMap</string>
    <string name="map_connectivity_error">No internet connection. Map tiles may not load.</string>

    <!-- Landmark panel (Phase 3) -->
    <string name="panel_landmark_title">Landmarks</string>
    <string name="panel_landmark_featured_heading">Featured</string>
    <string name="panel_landmark_country_heading">Country Landmarks</string>
    <string name="panel_landmark_transport_heading">Transportation Hubs</string>
    <string name="panel_landmark_search_hint">Search landmarks…</string>
    <string name="panel_landmark_history_heading">Recently Viewed</string>
    <string name="panel_landmark_history_clear_action">Clear History</string>
    <string name="panel_landmark_history_empty">No landmarks visited yet.</string>

    <!-- Filter strip (Phase 3) -->
    <string name="filter_original_label">Original</string>
    <string name="filter_warm_label">Warm</string>
    <string name="filter_cinematic_label">Cinematic</string>
    <string name="filter_cross_process_label">Cross-Process</string>
    <string name="filter_faded_label">Faded</string>
    <string name="filter_vivid_label">Vivid</string>
    <string name="filter_drama_label">Drama</string>
    <string name="filter_sepia_label">Sepia</string>
    <string name="filter_bleach_bypass_label">Bleach Bypass</string>
    <string name="filter_tilt_shift_label">Tilt-Shift</string>
    <string name="filter_vignette_label">Vignette</string>
    <string name="filter_mono_label">Mono</string>
    <string name="filter_noir_label">Noir</string>
    <string name="filter_cool_label">Cool</string>

    <!-- Save wallpaper (Phase 4) -->
    <string name="save_preview_title">Preview Wallpaper</string>
    <string name="save_confirm_action">Set Wallpaper</string>
    <string name="save_cancel_action">Cancel</string>
    <string name="save_target_home">Home Screen</string>
    <string name="save_target_lock">Lock Screen</string>
    <string name="save_target_both">Home + Lock</string>
    <string name="save_success_message">Wallpaper set successfully.</string>
    <string name="save_error_message">Could not save wallpaper. Please try again.</string>

    <!-- Settings (Phase 3) -->
    <string name="settings_title">Settings</string>
    <string name="settings_telemetry_label">Share Anonymous Usage Data</string>
    <string name="settings_telemetry_body">Help improve Mapbox by sharing anonymous usage statistics.</string>
    <string name="settings_attribution_label">© Mapbox · © OpenStreetMap</string>
    <string name="settings_version_label">Version</string>
</resources>
```

#### `lint.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<!--
    Project lint configuration.
    HardcodedText severity=error enforces ADR-005 zero-hardcoded-strings policy.
    This rule is a CI blocker from Stage 5 onward.
-->
<lint>
    <!-- Escalate hardcoded strings to build error — ADR-005, NFR-LOC-01 -->
    <issue id="HardcodedText" severity="error" />

    <!-- Suppress for non-UI string contexts (package names, IDs) -->
    <issue id="HardcodedText">
        <ignore path="**/di/**" />
        <ignore path="**/AndroidManifest.xml" />
    </issue>
</lint>
```

#### `.github/workflows/android-ci.yml`

```yaml
name: Android CI

on:
  push:
    branches: [company/dev/mapaper, master]
  pull_request:
    branches: [company/dev/mapaper, master]

concurrency:
  group: ${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: true

jobs:
  build-lint-test:
    name: Build · Lint · Unit Tests
    runs-on: ubuntu-latest

    env:
      # Mapbox tokens injected from CI secrets (ADR-008)
      MAPBOX_PUBLIC_TOKEN: ${{ secrets.MAPBOX_PUBLIC_TOKEN }}
      MAPBOX_SECRET_TOKEN: ${{ secrets.MAPBOX_SECRET_TOKEN }}

    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 17
          cache: gradle

      - name: Verify pre-commit hook is present
        run: |
          if [ ! -f scripts/pre-commit ]; then
            echo "ERROR: scripts/pre-commit hook missing" && exit 1
          fi

      - name: Verify key-index.csv is present
        run: |
          if [ ! -f key-index.csv ]; then
            echo "ERROR: key-index.csv missing" && exit 1
          fi

      - name: Write local.properties with CI tokens
        run: |
          echo "sdk.dir=$ANDROID_SDK_ROOT" >> local.properties
          echo "MAPBOX_PUBLIC_TOKEN=$MAPBOX_PUBLIC_TOKEN" >> local.properties
          echo "MAPBOX_SECRET_TOKEN=$MAPBOX_SECRET_TOKEN" >> local.properties

      - name: Build (debug)
        run: ./gradlew assembleDebug --stacktrace

      - name: Lint
        run: ./gradlew lint --stacktrace

      - name: Unit Tests
        run: ./gradlew test --stacktrace

      - name: Upload lint results
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: lint-results
          path: "**/build/reports/lint-results*.html"
```

#### `.github/workflows/security-scan.yml`

```yaml
name: Security Scan — Semgrep + CodeQL

on:
  push:
    branches: [company/dev/mapaper, master]
  pull_request:
    branches: [company/dev/mapaper, master]
  schedule:
    # Weekly Sunday 02:00 UTC baseline scan
    - cron: "0 2 * * 0"

jobs:
  semgrep:
    name: Semgrep SAST
    runs-on: ubuntu-latest
    container:
      image: semgrep/semgrep
    steps:
      - uses: actions/checkout@v4
      - name: Run Semgrep
        run: semgrep --config=auto --error --severity=ERROR .
        env:
          SEMGREP_APP_TOKEN: ${{ secrets.SEMGREP_APP_TOKEN }}

  codeql:
    name: CodeQL Analysis
    runs-on: ubuntu-latest
    permissions:
      actions: read
      contents: read
      security-events: write
    strategy:
      matrix:
        language: [java-kotlin]
    steps:
      - uses: actions/checkout@v4
      - name: Initialize CodeQL
        uses: github/codeql-action/init@v3
        with:
          languages: ${{ matrix.language }}
      - name: Build for CodeQL
        run: |
          echo "sdk.dir=$ANDROID_SDK_ROOT" >> local.properties
          echo "MAPBOX_PUBLIC_TOKEN=demo" >> local.properties
          echo "MAPBOX_SECRET_TOKEN=demo" >> local.properties
          ./gradlew assembleDebug
      - name: Perform CodeQL Analysis
        uses: github/codeql-action/analyze@v3
        with:
          # Fail workflow on high-severity findings (ADR policy)
          category: "/language:${{ matrix.language }}"
```

---

## 8. Integration Protocol

After all four Phase 1B worktrees signal completion, Kofi (Integration Agent) executes the
following merge sequence on `company/dev/mapaper`. Merges happen in dependency order to
minimize conflicts.

### Merge Order

```
1. agent/kofi/p1-hilt-r8              (modifies: app/build.gradle.kts, new Kotlin files)
2. agent/android-eng-1-4/p1-compose-theme (modifies: presentation/build.gradle.kts, new Kotlin/XML)
3. agent/android-eng-2/p1-token-security  (modifies: app/build.gradle.kts, new scripts/CSV)
4. agent/android-eng-3-4/p1-ci-infra     (modifies: XML, YML, strings.xml — least conflicting)
```

### Conflict Resolution Guide

**`app/build.gradle.kts` (most contested file):**

The final integrated `app/build.gradle.kts` must contain:

- Plugins: `android.application`, `kotlin.android`, `kotlin.compose`, `ksp`, `hilt`, `kotlin.serialization`
- `compileSdk = 37`, `minSdk = 33`, `targetSdk = 37`
- `namespace = "io.dev.mapaper"`
- `buildFeatures { compose = true; buildConfig = true }`
- `buildConfigField("String", "MAPBOX_ACCESS_TOKEN", ...)` in `defaultConfig`
- Release block: `isMinifyEnabled = true`, `isShrinkResources = true`, ProGuard files
- All Hilt, Compose, Mapbox, DataStore, Serialization dependencies
- All test dependencies

Integration agent must manually assemble this file from sections provided by Agents A, B, C.

### Post-Merge Verification

```powershell
# From codebase/ directory
./gradlew clean build lint test
```

All three targets must pass with zero errors before Phase 1 is marked complete.

### Monitoring Update (Mandatory — AGENTS.md §8.4)

After successful integration, Kofi updates:

1. `monitoring/progress.md` — Phase 1 status → Complete
2. `monitoring/sessions/session-YYYYMMDD-HHMMSS.md` — New session entry
3. `monitoring/checkpoints/stage5-phase1-foundation.json` — Phase 1 completion record

---

## 9. Dependency Version Table

All versions are pinned in `gradle/libs.versions.toml`. No wildcard or `+` constraints.

| Dependency                    | Version        | Source          | Authority        |
| :---------------------------- | :------------- | :-------------- | :--------------- |
| Android Gradle Plugin         | `9.2.0`        | Google Maven    | ADR-001, TSD §1  |
| Gradle Wrapper                | `9.4.1`        | Gradle          | ADR-001, TSD §1  |
| Kotlin                        | `2.4.0` (K2)   | JetBrains       | ADR-001, TSD §1  |
| KSP                           | `2.4.0-1.0.30` | Google          | ADR-002, TSD §10 |
| JDK                           | `17`           | OpenJDK/Temurin | ADR-001, TSD §1  |
| Mapbox Maps SDK for Android   | `11.24.3`      | Mapbox Maven    | ADR-001, TSD §4  |
| Mapbox Compose Extension      | `11.24.3`      | Mapbox Maven    | ADR-001, TSD §4  |
| Compose BOM                   | `2026.06.00`   | Google Maven    | ADR-002, TSD §3  |
| Hilt                          | `2.59.2`       | Google Maven    | ADR-002, TSD §2  |
| AndroidX Hilt                 | `1.3.0`        | Google Maven    | ADR-002, TSD §3  |
| Activity Compose              | `1.13.0`       | Google Maven    | ADR-002, TSD §3  |
| Lifecycle                     | `2.10.0`       | Google Maven    | ADR-002, TSD §3  |
| Jetpack DataStore Preferences | `1.2.1`        | Google Maven    | ADR-004, TSD §6  |
| kotlinx.coroutines            | `1.11.0`       | JetBrains       | ADR-002, TSD §2  |
| kotlinx.serialization.json    | `1.11.0`       | JetBrains       | ADR-004, TSD §6  |
| JUnit 4                       | `4.13.2`       | Maven Central   | TSD §8           |
| JUnit 5 / Jupiter             | `6.1.0`        | Maven Central   | TSD §8           |
| MockK                         | `1.14.9`       | Maven Central   | TSD §8           |
| Turbine                       | `1.2.1`        | Maven Central   | TSD §8           |
| Espresso                      | `3.7.0`        | Google Maven    | TSD §8           |
| AndroidX Test runner + rules  | `1.7.0`        | Google Maven    | TSD §8           |

> **Mapbox SDK version is an exact pin.** Any upgrade requires a new ADR and full Stage 3
> re-entry. Review Mapbox changelogs weekly during Stage 5 (Risk MAPBOX-MIGRATION).

---

## 10. Phase 1 Exit Gate Criteria

Phase 1 is complete **only when all items below are verified**. This gate is validated by
Kofi (Android Lead) and spot-checked by CTO Dr. Kenji Nakamura before Phase 2 begins.

| #   | Criterion                                                                          | Verified By | Method                               |
| :-- | :--------------------------------------------------------------------------------- | :---------- | :----------------------------------- |
| G01 | `./gradlew build` succeeds on clean checkout with CI token env vars                | CI + Kofi   | CI run on integration branch         |
| G02 | `./gradlew lint` exits 0 — zero lint errors                                        | CI          | CI lint step                         |
| G03 | `./gradlew test` exits 0 (no test failures; empty suites acceptable at Phase 1)    | CI          | CI test step                         |
| G04 | Pre-commit hook blocks a staged file containing `pk.eyJ`                           | Kofi        | Manual test on dev machine           |
| G05 | `key-index.csv` committed with correct field entries for both Mapbox token fields  | Kofi + CTO  | Git log + file review                |
| G06 | `strings.xml` scaffold present with all Phase 1 key stubs                          | Kofi        | File review                          |
| G07 | `HardcodedText` lint rule configured at `severity=error` in `lint.xml`             | CI          | Lint pass with test hardcoded string |
| G08 | `MapaperActivity` compiles and launches on physical API 33 device                  | Kofi        | Device run                           |
| G09 | Cartographic Luxe dark theme active (amber bronze visible, status bar translucent) | Kofi        | Device run + screenshot              |
| G10 | `network_security_config.xml` present and referenced in `AndroidManifest.xml`      | Kofi        | Manifest grep + ADB network test     |
| G11 | `android:allowBackup="false"` in `AndroidManifest.xml`                             | Kofi        | Manifest review                      |
| G12 | No `ACCESS_FINE_LOCATION` or `ACCESS_COARSE_LOCATION` in `AndroidManifest.xml`     | Kofi        | Manifest grep                        |
| G13 | `android:usesCleartextTraffic="false"` in `AndroidManifest.xml`                    | Kofi        | Manifest review                      |
| G14 | Semgrep + CodeQL CI workflows present and triggered on PR to `company/dev/mapaper` | CI          | First PR after Phase 1               |
| G15 | `local.properties` is gitignored and not present in git history                    | Kofi        | `git log -- local.properties`        |
| G16 | All four worktrees merged to `company/dev/mapaper` and worktrees cleaned up        | Kofi        | `git worktree list`                  |
| G17 | `monitoring/progress.md` updated with Phase 1 Complete status                      | Kofi        | File review                          |
| G18 | `monitoring/checkpoints/stage5-phase1-foundation.json` committed                   | Kofi        | Git log                              |
| G19 | Session log entry created for Phase 1 integration session                          | Kofi        | `monitoring/sessions/` listing       |

**Phase 2 (Data + Domain Layer) cannot begin until all 19 gate criteria above are met.**

---

## 11. Monitoring Update Plan

Per AGENTS.md §8.4 and `company/pipeline/mobile-development/monitoring.md`, the following
monitoring files must be updated at Phase 1 completion.

### `monitoring/progress.md`

Update the following fields:

- `Stage 5 Phase 1 (Foundation)`: `0% → 100% (Complete)`
- `Stage 5 Phase 2 (Data + Domain)`: `0% → 0% (Active)`
- `Current Stage Details` section: replace Phase 1A/1B/1C task progress table

### `monitoring/checkpoints/stage5-phase1-foundation.json`

Create this file with the following schema:

```json
{
  "checkpoint_id": "stage5-phase1-foundation",
  "project": "MAPAPER",
  "stage": 5,
  "phase": 1,
  "phase_name": "Foundation",
  "status": "complete",
  "completion_percentage": 100,
  "date": "<completion-date>",
  "session_id": "<session-id>",
  "artifacts": {
    "settings.gradle.kts": {
      "status": "committed",
      "author": "Kofi Asante-Mensah"
    },
    "gradle/libs.versions.toml": {
      "status": "committed",
      "author": "Kofi Asante-Mensah"
    },
    "app/build.gradle.kts": {
      "status": "committed",
      "author": "Kofi (integrated)"
    },
    "MapaperApplication.kt": {
      "status": "committed",
      "author": "Kofi Asante-Mensah"
    },
    "MainActivity.kt": {
      "status": "committed",
      "author": "Android Eng 1 + Eng 4"
    },
    "themes.xml": { "status": "committed", "author": "Android Eng 1 + Eng 4" },
    "colors.xml": { "status": "committed", "author": "Android Eng 1 + Eng 4" },
    "proguard-rules.pro": {
      "status": "committed",
      "author": "Kofi Asante-Mensah"
    },
    "network_security_config.xml": {
      "status": "committed",
      "author": "Android Eng 3"
    },
    "AndroidManifest.xml": {
      "status": "committed",
      "author": "Android Eng 3 (integrated)"
    },
    "strings.xml": { "status": "committed", "author": "Android Eng 4" },
    "lint.xml": { "status": "committed", "author": "Android Eng 4" },
    "key-index.csv": { "status": "committed", "author": "Android Eng 2" },
    "scripts/pre-commit": { "status": "committed", "author": "Android Eng 2" },
    ".github/workflows/android-ci.yml": {
      "status": "committed",
      "author": "Android Eng 3"
    },
    ".github/workflows/security-scan.yml": {
      "status": "committed",
      "author": "Android Eng 3"
    }
  },
  "gate_criteria": {
    "build_passes": false,
    "lint_passes": false,
    "tests_pass": false,
    "pre_commit_hook_active": false,
    "key_index_csv_present": false,
    "strings_xml_scaffold_present": false,
    "hardcoded_text_lint_active": false,
    "single_activity_launches": false,
    "cartographic_luxe_theme_active": false,
    "network_security_config_present": false,
    "ci_workflows_active": false
  },
  "worktrees_used": [
    "agent/kofi/p1-hilt-r8",
    "agent/android-eng-1-4/p1-compose-theme",
    "agent/android-eng-2/p1-token-security",
    "agent/android-eng-3-4/p1-ci-infra"
  ],
  "agents_involved": [
    "Kofi Asante-Mensah (Android Lead)",
    "Android Eng 1",
    "Android Eng 2",
    "Android Eng 3",
    "Android Eng 4"
  ],
  "cc00_patterns_applied": [
    "Layer 2: Four-slot context window → module architecture",
    "Layer 3: Error boundary → CI/CD + pre-commit guards",
    "Layer 5: Swarm orchestrator → 4-agent parallel worktree"
  ]
}
```

### `monitoring/sessions/` — New Session Entry

Create `session-<YYYYMMDD-HHMMSS>.md` after integration completes, using the established
session log format. Include:

- All 4 worktree agent names and tasks completed
- Conflict resolution decisions
- Exit gate verification results
- Next steps (Phase 2 activation)

---

## 12. Risk Register — Phase 1 Specific

| ID     | Risk                                                                           | Likelihood | Impact | Mitigation                                                                                   | Owner |
| :----- | :----------------------------------------------------------------------------- | :--------- | :----- | :------------------------------------------------------------------------------------------- | :---- |
| P1-R01 | Mapbox Maven credentials fail in CI — MAPBOX_SECRET_TOKEN not set as CI secret | Medium     | High   | Verify CI secret before Phase 1B starts; document setup in `scripts/` README                 | Kofi  |
| P1-R02 | Compose BOM 2026.06.00 incompatibility with AGP 9.2.0                          | Low        | High   | Verify BOM + AGP combination builds before parallelizing Phase 1B agents                     | Kofi  |
| P1-R03 | KSP 2.4.0-1.0.30 not yet published — Hilt annotation processing fails          | Low        | Medium | Check KSP release page; fall back to nearest compatible version; update TSD via addendum     | Kofi  |
| P1-R04 | `app/build.gradle.kts` merge conflicts across 3 agents                         | High       | Medium | Integration agent follows merge order §8; allocate 0.5 days for conflict resolution          | Kofi  |
| P1-R05 | Pre-commit hook not portable on Windows dev machines                           | Medium     | Medium | Hook uses `bash` shebang — requires WSL or Git Bash on Windows; document in `scripts/README` | Eng 2 |
| P1-R06 | Gradle configuration cache incompatibility with Mapbox Maven auth              | Low        | Medium | Test with `--no-configuration-cache` flag; file Gradle issue if confirmed                    | Kofi  |

---

_Produced by: CTO Dr. Kenji Nakamura · Android Lead Kofi Asante-Mensah_  
_Stage 5 Phase 1 — MAPAPER v1.0 — 2026-06-08_  
_Status: SUBMITTED FOR CEO GATE APPROVAL — execution blocked until approval received_

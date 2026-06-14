# Stage 6 Implementation Plan — Architecture & Conformance Review

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
**Stage:** 6 — Architecture & Conformance Review
**Document Version:** v1.0
**Author:** CTO Dr. Kenji Nakamura · VP Mobile Marcus Andersson
**Date:** 2026-06-14
**Status:** PENDING CEO + CLIENT APPROVAL — do not execute until approval received
**Branch:** `company/dev/mapaper`
**HEAD at Plan Authoring:** `e48f1cd`
**Pipeline:** Mobile Development Pipeline — Track A FULL (Android-only)
**Authority:** `AGENTS.md` §4.4 · `company/pipeline/mobile-development/pipeline.md` Stage 6

---

## 1. Executive Summary

Stage 6 is the **Architecture & Conformance Review** — the first formal gate after software
development. It verifies that the MAPAPER codebase at HEAD `e48f1cd` faithfully implements every
PRD requirement, every IDS design specification, every ADR architectural decision, and every SRD
security control established at Stages 1–3.

Stage 6 proceeds as a **two-tier, five-phase review** executed by a multi-agent swarm anchored in
CC-00 engineering patterns. The review is NOT a partial check — it is an exhaustive audit
producing signed deliverables from every C-suite panel member before the gate closes.

### Scope Boundaries

| In Scope                                         | Out of Scope                          |
| :----------------------------------------------- | :------------------------------------ |
| All Kotlin source files across all 4 modules     | Stage 7 automated testing (next gate) |
| All resource files (strings.xml, drawables, XML) | Stage 9 translation extraction        |
| All Gradle build files and dependency versions   | Release signing (SIS-OI-003)          |
| IDS v1.1 conformance (all IDS sections)          | Backend infrastructure                |
| PRD R1–R6 requirement conformance                | iOS / KMP — Android-only project      |
| SRD SR-001–SR-017 security requirement audit     |                                       |
| ADR-001 through ADR-009 + TSD compliance         |                                       |
| 14 AGSL shaders (ADR-003 intensity ceilings)     |                                       |
| Live demo on Android emulator (CDO)              |                                       |

---

## 2. Entry Conditions — Current State

| Item                   | Value                                                                           |
| :--------------------- | :------------------------------------------------------------------------------ |
| **HEAD commit**        | `e48f1cd` on branch `company/dev/mapaper`                                       |
| **Build status**       | `:app:assembleDebug` BUILD SUCCESSFUL (last verified: 1m 55s)                   |
| **Unit tests**         | 58 passing (34 `:presentation` + 24 `:domain`)                                  |
| **Instrumented tests** | 5 in `:app` (FlagSecure, WallpaperManager, MediaStore, Onboarding, Tutorial)    |
| **Stage 5 gate**       | ✅ COMPLETE — all Phase 1–5 exit criteria met; CTO-REVIEW-MEMO signed           |
| **Stage 5 Party A**    | ✅ RESOLVED — AGSL TextureView, ToS attribution, Google Sans, ResponsiveSheet   |
| **Landmark images**    | 248/350 generated (70.86%) — non-blocking for Stage 6                           |
| **SIS-OI-001**         | `android:allowBackup="false"` confirmed in `AndroidManifest.xml` — **RESOLVED** |
| **SIS-OI-002**         | ADR-004-addendum-01 DRAFT, unsigned — **requires resolution in Phase 6A**       |
| **SIS-OI-003**         | Release keystore — non-blocking for Stage 6                                     |
| **Prior smoke test**   | R1–R6 PASS on 3 device configs (session-20260611-131900)                        |

### Open Items Entering Stage 6

| ID         | Description                           | Priority    | Resolution Target                                                                                     |
| :--------- | :------------------------------------ | :---------- | :---------------------------------------------------------------------------------------------------- |
| SIS-OI-001 | `allowBackup` configuration review    | P3          | **CLOSED** — `android:allowBackup="false"` confirmed in AndroidManifest.xml (ADR-007, MSTG-STORAGE-3) |
| SIS-OI-002 | ADR-004-addendum-01 formal sign-off   | P3          | Phase 6A.03 — CIO + CTO + User ratification                                                           |
| SIS-OI-003 | Release signing keystore provisioning | Pre-release | Before Stage 8 — non-blocking                                                                         |

---

## 3. CC-00 Engineering Integration

Per CEO directive, all review engineering is grounded in Dr. Elias Vance's five-layer CC-00
framework (`core-component-00/agent-systems-engineering/CONCEPTS.md`).

| CC-00 Layer                      | Module                            | Application in Stage 6                                                                                                                                                                                                                                  |
| :------------------------------- | :-------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **L1 — Prompt Engineering**      | `prompt-engineering/`             | Structured review templates (Defect Report, Red Team, IDS Matrix) serve as system-prompt scaffolds for each review agent persona — ensuring deterministic output format and coverage completeness                                                       |
| **L2 — Context Engineering**     | `context-engineering/`            | Scoped Context Handoff Packets (SCOPED tier) passed to each review agent, containing only the relevant authority documents: Worker-SEC receives SRD + ADR-006–009 + OWASP MASVS-L1; Worker-DESIGN receives IDS v1.1 + Filter Style Guide + prototype.md |
| **L3 — Harness Engineering**     | `harness-engineering/`            | Error-boundary logic around each review agent: if a worker agent fails to produce its output artifact, the coordinator CTO escalates to manual review before integration; the harness prevents silent review gaps from reaching C-suite sign-off        |
| **L4 — RAG**                     | `retrieval-augmented-generation/` | Authority document retrieval: PRD, SRD, IDS, all 9 ADRs, TSD, Filter Style Guide, and IDS screenshots serve as the retrieval corpus for review agents — ensuring claims are evidence-anchored, not memory-based                                         |
| **L5 — Multi-Agent Engineering** | `multi-agent-engineering/`        | FORK_JOIN parallel swarm: CTO (coordinator) provisions 4 review worker agents concurrently in Phase 6B; each operates in its scoped review domain; integration agent (CTO) merges findings into DEFECT-REPORT.md in Phase 6C                            |

**Reference:** `core-component-00/multi-agent-engineering/fundamentals/git-worktree-orchestration.md`

---

## 4. Multi-Agent Swarm Architecture

### 4.1 Phase Overview

```
Phase 6A — Pre-Review Setup          (Serial — CTO)
     │
     ▼
Phase 6B — Parallel Review Swarm     (FORK_JOIN — 4 agents concurrent)
     │          │             │               │
  Worker-SEC  Worker-ARCH  Worker-DESIGN  Worker-QA
  (Security)  (ADR/TSD)    (IDS/Design)   (PRD/Quality)
     │          │             │               │
     └──────────┴─────────────┴───────────────┘
                         │
                         ▼
Phase 6C — Defect Consolidation      (Serial — CTO + User)
                         │
                         ▼
Phase 6D — Remediation Swarm         (Conditional — parallel per defect)
                         │
                         ▼
Phase 6E — Live Demo + Sign-Off      (CDO demo → C-Suite panel)
                         │
                         ▼
Phase 6F — Gate Close + Archive      (CTO → monitoring update)
```

### 4.2 Personnel Assignments

| Agent Role             | Person                            | Phase      | Responsibility                                   |
| :--------------------- | :-------------------------------- | :--------- | :----------------------------------------------- |
| **Coordinator (CTO)**  | Dr. Kenji Nakamura                | 6A, 6C, 6F | Review orchestration, defect consolidation, gate |
| **VP Mobile**          | Marcus Andersson                  | 6A, 6F     | Stage coordinator, monitoring                    |
| **Worker-SEC**         | CSO Dr. Sarah Chen + Sana Khoury  | 6B         | Security scan, Red Team review                   |
| **Worker-ARCH**        | Dr. Elena Rostova (Sr. Architect) | 6B         | ADR/TSD compliance audit (Layer 2 defense)       |
| **Worker-DESIGN**      | CDO Yuki Tanaka-Chen              | 6B, 6E     | IDS conformance matrix, live demo                |
| **Worker-QA**          | Android Lead Kofi Asante-Mensah   | 6B         | Code quality, PRD conformance, linting           |
| **CPO**                | Marcus Tran-Yoshida               | 6E, 6F     | PRD requirement sign-off                         |
| **CIO**                | Dr. Priya Mehta                   | 6E, 6F     | Technology compliance sign-off                   |
| **Remediation agents** | Kofi + Eng 1–6 (as needed)        | 6D         | P0/P1 defect fixing (per defect worktree)        |

### 4.3 Git Worktree Strategy

**Review phases (6A, 6B, 6C, 6E):** No worktrees — read-only review against `company/dev/mapaper`.

**Remediation phase (6D):** One isolated worktree per P0/P1 defect.

```
# Provision per-defect worktree
git worktree add ..\mapaper-fix-<defect-id> -b stage6/agent/<name>/<defect-id>

# Agent works in isolated worktree, then commits:
# agent/<name>: fix <defect-id> — <short description>
#
# - precise change 1
# - precise change 2

# Integration: merge to company/dev/mapaper with --no-ff
git merge stage6/agent/<name>/<defect-id> --no-ff

# Cleanup post-merge
git worktree remove ..\mapaper-fix-<defect-id>
git worktree prune
git branch -d stage6/agent/<name>/<defect-id>
```

**Branch naming convention:** `stage6/agent/<role>/<defect-id>` (e.g., `stage6/agent/kofi/P1-001`)

**Commit format (mandatory per AGENTS.md §8.5):**

```
agent/<name>: fix <defect-id> — <short imperative description>

- specific change detail 1 (file:line)
- specific change detail 2 (file:line)
- test or verification step confirming fix
```

---

## 5. Phase 6A — Pre-Review Setup

**Owner:** CTO Dr. Kenji Nakamura  
**Mode:** Serial (no worktrees)  
**Branch:** `company/dev/mapaper`

### Tasks

| ID    | Task                                                                                                     | Owner     | Output                                           |
| :---- | :------------------------------------------------------------------------------------------------------- | :-------- | :----------------------------------------------- |
| 6A.01 | Create `stage-6-code-review/` directory structure                                                        | CTO       | Directory with subdirs `checkpoints/`            |
| 6A.02 | Close SIS-OI-001 formally — verify `allowBackup="false"` in `AndroidManifest.xml`                        | CTO       | SIS-OI-001 status updated in progress.md         |
| 6A.03 | ADR-004-addendum-01 formal ratification — CIO + CTO joint sign-off + User ratification request           | CIO + CTO | Updated ADR-004-addendum-01 with two signatures  |
| 6A.04 | Git-tag review baseline: `git tag -a stage6-review-baseline -m "Stage 6 review baseline — HEAD e48f1cd"` | CTO       | Tag on current HEAD                              |
| 6A.05 | Initialize DEFECT-REPORT.md with metadata headers, automated gate table, and section stubs               | CTO       | `stage-6-code-review/DEFECT-REPORT.md` (shell)   |
| 6A.06 | Initialize RED-TEAM-REVIEW.md from template                                                              | CSO       | `stage-6-code-review/RED-TEAM-REVIEW.md` (shell) |
| 6A.07 | Update `monitoring/progress.md` — Stage 6 status: 🟡 In Progress                                         | VP Mobile | Updated progress.md                              |
| 6A.08 | Create session log `monitoring/sessions/session-20260614-<HH>.md`                                        | CTO       | Session audit record                             |

### Phase 6A Exit Gate

- [ ] `stage-6-code-review/` directory exists with shell documents
- [ ] SIS-OI-001 formally closed in monitoring
- [ ] ADR-004-addendum-01 user ratification request sent
- [ ] Review baseline tag `stage6-review-baseline` applied at HEAD
- [ ] `monitoring/progress.md` shows Stage 6 In Progress

---

## 6. Phase 6B — Parallel Review Swarm

**Mode:** 4-agent parallel FORK_JOIN (no git worktrees — read-only review)  
**Duration:** 1 session  
**Coordinator:** CTO Dr. Kenji Nakamura  
**Gate to start:** Phase 6A complete

All four worker agents run concurrently. Each produces its section of the DEFECT-REPORT.md.

---

### 6.1 Worker-SEC — Security & Red Team Review

**Agent:** CSO Dr. Sarah Chen + Security Engineer Sana Khoury  
**Output:** `RED-TEAM-REVIEW.md` (adversarial report) + Security section of DEFECT-REPORT.md

#### Review Scope — File-Level

| File                                                                                    | Check                                                                          | ADR / SRD Ref            |
| :-------------------------------------------------------------------------------------- | :----------------------------------------------------------------------------- | :----------------------- |
| `codebase/app/src/main/AndroidManifest.xml`                                             | Permissions audit, `exported` flags, `allowBackup`, NSC ref                    | ADR-007, SR-013, SR-014  |
| `codebase/app/src/main/java/io/dev/mapaper/MapaperApplication.kt`                       | Mapbox token injection, no key literals                                        | ADR-006, ADR-008, SR-001 |
| `codebase/app/src/main/java/io/dev/mapaper/di/AppModule.kt`                             | Hilt bindings — no sensitive data in DI graph                                  | ADR-002, SR-003          |
| `codebase/app/src/main/res/xml/network_security_config.xml`                             | HTTPS-only, no cleartext domains, system CA only                               | ADR-009, SR-006          |
| `codebase/app/build.gradle.kts`                                                         | `buildConfigField` token injection pattern, `minifyEnabled`, `shrinkResources` | ADR-006, SR-002          |
| `codebase/data/src/main/java/io/dev/mapaper/data/repository/WallpaperRepositoryImpl.kt` | MediaStore IS_PENDING, no WRITE_EXTERNAL_STORAGE, scoped storage               | ADR-007, SR-011          |
| `codebase/data/src/main/java/io/dev/mapaper/data/repository/SettingsRepositoryImpl.kt`  | DataStore sandbox, telemetry default `?: false`                                | ADR-007, ADR-008, SR-015 |
| `codebase/presentation/src/main/java/.../PreviewCropScreen.kt`                          | FLAG_SECURE scope (only this screen)                                           | ADR-007, SR-012          |
| `codebase/presentation/src/main/java/.../MapboxMapContent.kt`                           | Telemetry MapEffect, TEXTURE_VIEW mode                                         | ADR-008, SR-015          |
| `codebase/presentation/src/main/java/.../SettingsSheet.kt`                              | Mapbox Privacy Policy link functional, telemetry toggle wired                  | SR-015                   |
| `codebase/data/src/main/java/.../AgslShaderSources.kt`                                  | AGSL shaders: 14 present, no external network calls                            | ADR-003                  |
| `.github/workflows/android-ci.yml`                                                      | CI secret injection, no token in YAML                                          | ADR-008                  |
| `.github/workflows/security-scan.yml`                                                   | SAST + secret scan wired                                                       | ADR-006                  |
| `scripts/pre-commit`                                                                    | Token regex blocks `pk.eyJ` / `sk.eyJ`                                         | ADR-008, SR-001          |

#### Red Team Attack Vectors

Per `company/pipeline/mobile-development/templates/stage-6-code-review/RED-TEAM-REVIEW.md`:

**A. Security Attack Surface:**

| Attack Vector           | Check                                                                                                                                                                                                                                           |
| :---------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Secret hardcoding       | Scan all `.kt`, `.kts`, `.xml`, `.json`, `.yml` files for `pk.eyJ` and `sk.eyJ` token patterns                                                                                                                                                  |
| Cleartext traffic       | Verify `android:usesCleartextTraffic="false"` + NSC `<base-config cleartextTrafficPermitted="false">`                                                                                                                                           |
| Data exposure in logs   | Scan for `Log.d/e/w/i` calls containing user data, token fragments, or PII                                                                                                                                                                      |
| Permission over-request | Confirm only **three** permissions in manifest: `INTERNET`, `SET_WALLPAPER`, `ACCESS_NETWORK_STATE`; `ACCESS_NETWORK_STATE` is **expected** (added `933f7ab` for `ConnectivityManager.registerNetworkCallback`) — do NOT flag it as a violation |
| Exported component risk | Confirm `android:exported="false"` on all components except `MainActivity`                                                                                                                                                                      |
| Cryptographic weakness  | Confirm no MD5/SHA-1 usage; R8 obfuscation active; no `SecureRandom` misuse                                                                                                                                                                     |

**B. Architectural Integrity:**

| Check                          | Expected Result                                                                        |
| :----------------------------- | :------------------------------------------------------------------------------------- |
| ADR-002 module isolation       | `:domain` has zero Android deps (javax.inject only); `:data` depends on `:domain` only |
| Unauthorized dependencies      | No library absent from `libs.versions.toml` and `TSD.md §4`                            |
| KSP-only annotation processing | Zero `kapt(...)` declarations in any `build.gradle.kts`                                |
| FLAG_SECURE scope              | Applied only in `PreviewCropScreen.kt`, nowhere else                                   |

**C. Failure Mode Analysis:**

| Failure Scenario                        | Expected Handling                                                                                                                                                                                |
| :-------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Network offline                         | `ConnectivityOverlay` visible; app gracefully degrades (cached tiles); no crash                                                                                                                  |
| landmarks.json parse failure            | `trimStart()` BOM guard in `LandmarkJsonDataSource` + `JsonDecodingException` catch                                                                                                              |
| Mapbox token missing/invalid            | `BuildConfig.MAPBOX_ACCESS_TOKEN` guard; `MapboxConfigurationException` surfaced cleanly                                                                                                         |
| Telemetry NPE on first composition      | `MapboxMapContent.kt`: `AttributionUtils.getAttribution()` call wrapped in `runCatching` (commit `d83c280`); transient NPE absorbed; re-fires on next state change — **verify guard is present** |
| Wallpaper capture before preview exists | `SaveViewModel.kt`: graceful fallback — reset save flow and restore ambient chrome (NowPill, brief card, attribution); no stranded chrome-less map state                                         |
| Wallpaper save failure                  | `withTimeout(3000)` L3 harness in `SaveViewModel`; error result propagated to UI                                                                                                                 |
| MediaStore write rejection              | `IS_PENDING` cleanup; scoped storage error handled                                                                                                                                               |
| OOM during AGSL shader compile          | All 14 shaders compiled at `FilterShaderCache` init (`@Singleton`); not on every render frame                                                                                                    |

**D. OWASP MASVS-L1 Checklist:**

| Category   | Requirement                                        | Check                                                      |
| :--------- | :------------------------------------------------- | :--------------------------------------------------------- |
| STORAGE-1  | No sensitive data in SharedPreferences unencrypted | DataStore used (not SharedPreferences)                     |
| STORAGE-3  | `android:allowBackup="false"`                      | Confirmed in AndroidManifest.xml                           |
| STORAGE-4  | No sensitive data in log files                     | Zero-PII audit PASS (Phase 5B Agent-4)                     |
| NETWORK-1  | HTTPS only (TLS 1.2+)                              | NSC + `usesCleartextTraffic="false"`                       |
| NETWORK-3  | SSL validation not disabled                        | ADR-009 confirms no pinning bypass                         |
| PLATFORM-1 | No sensitive data in IPC mechanisms                | Only `EXTRA_INITIAL_LANDMARK` (landmark ID, non-sensitive) |
| PLATFORM-2 | No JavaScript interfaces exposed                   | No WebView in app                                          |
| PLATFORM-4 | `android:exported` correctly set                   | Confirmed                                                  |
| CODE-1     | App not debuggable in release                      | `debuggable false` in release build                        |
| CODE-2     | No test code in release build                      | `testInstrumentationRunner` only in debug                  |
| CODE-9     | App does not load code from untrusted sources      | No dynamic code loading                                    |

---

### 6.2 Worker-ARCH — Architecture & ADR Compliance Audit

**Agent:** Senior Architect Dr. Elena Rostova  
**Output:** Architecture Compliance Audit section of DEFECT-REPORT.md  
**Authority:** Three-Layer Defense Layer 2 (per `pipeline.md` Stage 6)

#### ADR Compliance Verification Matrix

| ADR     | Title                | Compliance Checks                                                                                                                                                                                                                                                                                                                                       | Files to Audit                                                                                                                                         |
| :------ | :------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | :----------------------------------------------------------------------------------------------------------------------------------------------------- |
| ADR-001 | Platform Strategy    | minSdk=33, targetSdk=37, AGP=9.2.0, Kotlin=2.3.20, KSP version, no iOS artifacts                                                                                                                                                                                                                                                                        | `app/build.gradle.kts`, `libs.versions.toml`, `TSD.md`                                                                                                 |
| ADR-002 | Architecture Pattern | 4-module isolation, no `:domain` Android imports, no `kapt`, MVVM ViewModel pattern, Hilt DI only                                                                                                                                                                                                                                                       | All `build.gradle.kts`, all `@HiltViewModel` classes, all repository interfaces/implementations                                                        |
| ADR-003 | AGSL Filter Engine   | Exactly 14 `RuntimeShader` instances in `AgslShaderSources.kt`; compile-at-init in `FilterShaderCache`; `TEXTURE_VIEW` mode in `MapboxMapContent.kt`; all 14 FilterType enum values present; `AttributionUtils.getAttribution()` wrapped in `runCatching` in `MapboxMapContent.kt` (P0 crash guard — commit `d83c280`)                                  | `AgslShaderSources.kt`, `FilterShaderCache.kt`, `FilterType.kt`, `MapboxMapContent.kt`                                                                 |
| ADR-004 | Data Layer           | `landmarks.json` 350 entries at `app/src/main/assets/`; `@Serializable` models; `ignoreUnknownKeys = true`; no network data fetches for landmark data; `SettingsRepository` now exposes `getLastLandmarkId()` / `setLastLandmarkId()` (added F5 — commit `002e796`) — verify these are DataStore-backed and consistent with ADR-004 data layer contract | `LandmarkJsonDataSource.kt`, `LandmarkRepositoryImpl.kt`, `Landmark.kt`, `assets/landmarks.json`, `SettingsRepository.kt`, `SettingsRepositoryImpl.kt` |
| ADR-005 | String Key Taxonomy  | Zero hardcoded user-visible strings in code; all keys follow `<feature>_<screen>_<element>` pattern; HardcodedText lint passes                                                                                                                                                                                                                          | All `.kt` composables, `strings.xml` in both `:app` and `:presentation`                                                                                |
| ADR-006 | Security Crypto      | `minifyEnabled=true`, `shrinkResources=true` on release build, `BuildConfig.MAPBOX_ACCESS_TOKEN` from `local.properties`, R8 rules in `proguard-rules.pro`                                                                                                                                                                                              | `app/build.gradle.kts`, `proguard-rules.pro`                                                                                                           |
| ADR-007 | Security Storage     | `FLAG_SECURE` in `PreviewCropScreen.kt` only, no `WRITE_EXTERNAL_STORAGE`, `android:allowBackup="false"`, `android:exported="false"` on all components except `MainActivity`                                                                                                                                                                            | `AndroidManifest.xml`, `PreviewCropScreen.kt`, `WallpaperRepositoryImpl.kt`                                                                            |
| ADR-008 | Security API Key     | No `pk.eyJ…` or `sk.eyJ…` in committed files, `local.properties` in `.gitignore`, pre-commit hook active, telemetry opt-out default                                                                                                                                                                                                                     | `.gitignore`, `scripts/pre-commit`, `BuildConfig` references, `SettingsRepositoryImpl.kt`                                                              |
| ADR-009 | Security Pinning     | `network_security_config.xml` HTTPS-only config, `android:usesCleartextTraffic="false"`, SDK-managed TLS (no custom `TrustManager`)                                                                                                                                                                                                                     | `AndroidManifest.xml`, `app/src/main/res/xml/network_security_config.xml`                                                                              |

#### TSD Compliance Verification

| TSD Section             | Decision                      | Check                                                                                                                                                                                                   |
| :---------------------- | :---------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| §4 — Mapbox SDK version | `11.24.3` exact pin           | `libs.versions.toml` → `mapbox-maps = "11.24.3"`                                                                                                                                                        |
| §4 — Compose BOM        | `2026.05.00`                  | `libs.versions.toml` → `compose-bom`                                                                                                                                                                    |
| §4 — KSP version        | Compatible with Kotlin 2.3.20 | `libs.versions.toml` → `ksp`                                                                                                                                                                            |
| §10 — KSP mandatory     | Zero `kapt`                   | Grep all `build.gradle.kts` for `kapt(`                                                                                                                                                                 |
| §4 — Hilt version       | `2.59.2`                      | `libs.versions.toml` → `hilt`                                                                                                                                                                           |
| §4 — DataStore version  | `1.2.1`                       | `libs.versions.toml` → `datastore-preferences`                                                                                                                                                          |
| §4 — Serialization JSON | `1.11.0`                      | `libs.versions.toml` → `kotlinx-serialization-json`                                                                                                                                                     |
| Font delivery (Stage 5) | Bundled TTF — no GMS download | Verify `androidx-ui-text-google-fonts` **absent** from `libs.versions.toml` and `presentation/build.gradle.kts`; `font_certs.xml` **deleted**; 8 TTF files present in `presentation/src/main/res/font/` |

#### Module Dependency Compliance

Expected dependency graph (ADR-002):

```
:domain   — no internal deps
:data     — depends on :domain only
:presentation — depends on :domain only (ViewModels receive domain models)
:app      — depends on :presentation, :data, :domain (Hilt wiring)
```

Audit: inspect each `build.gradle.kts` `dependencies { }` block for correct `project(":module")` references.

#### UML Diagram Compliance

Cross-reference UML class diagram (`stage-3-architecture/uml/class-diagram.md`) against
actual implemented classes. The following classes were added **after Stage 3** (during Stage 5
closing verification) and are not in the original UML — verify they are architecturally
consistent with ADR-002 module isolation and ADR-004 data layer contracts:

| New Class                       | Module          | Added In         | Architectural Risk                                                             |
| :------------------------------ | :-------------- | :--------------- | :----------------------------------------------------------------------------- |
| `GetOnboardingLandmarksUseCase` | `:domain`       | commit `01c8807` | New domain use case — must have zero Android imports; follows use case pattern |
| `SettingsActionRow`             | `:presentation` | commit `933f7ab` | New composable — UI-only, no domain logic leaking into it                      |

These additions are expected and correct; their presence in the codebase is not a defect. The
audit confirms they follow the established class patterns.

---

### 6.3 Worker-DESIGN — IDS Conformance Matrix

**Agent:** CDO Yuki Tanaka-Chen  
**Output:** IDS-CONFORMANCE-MATRIX section of DEFECT-REPORT.md + Live Demo screenshots  
**Authority:** IDS v1.1 (`stage-2-prototype-ids/IDS.md`) + Filter Style Guide v1.1

> **Threshold:** ≥ 95% IDS conformance required for CDO sign-off (pipeline.md Stage 8 rule, applied
> prospectively here). Any "Major Deviation" or "Not Implemented" item is automatically P1.

#### IDS v1.1 Amendment Note

> **IDS.md was amended in Stage 5** (commit `01c8807`, agent/eng-onboarding). Section 6 Screen 3
> (PickLandmarkScreen) was updated: the stale rule "enabled without selection" was corrected to
> "disabled until a tile is selected" to match the prototype source of truth. Worker-DESIGN must
> audit against the **amended** IDS v1.1, not the original Stage 2 text.

### Screen-by-Screen Review

| Screen                                | IDS Section                | Key Checks                                                                                                                                                                                                                                                                                                                 |
| :------------------------------------ | :------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Map Screen (idle)**                 | IDS §3.1                   | Canvas full-bleed, no chrome visible in idle state, Landmark Brief Card visible bottom-left, NowPill removed (replaced by native `MapboxMapScope.Attribution()` + `Logo()` after Party A B-2 fix); `statusBarsPadding` on NowPill/connectivity banner; `navigationBarsPadding` on dock                                     |
| **Map Screen (revealed)**             | IDS §3.2                   | FAB dock visible (5 buttons: Browse, Search, Random, Save, Settings), filter strip visible, LandmarkNameplate (name + city + coords + Est./UNESCO), correct amber accent; corner-anchored ellipse scrim (no hard vertical seam)                                                                                            |
| **Filter Strip**                      | IDS §4, Filter Style Guide | 14 chips present in **canonical prototype order**: Original, Drama, Mono, Noir, Sepia, Bleach, Cool, Tilt-Shift, Vignette, Warm, Fade, Velvia, Cross-Process, Infrared (verify `FilterUiState.canonicalFilterOrder`); horizontal reel (compact) / 2-col grid (expanded); 8dp corners; 48dp height; AmberBronze active chip |
| **Landmark Panel Sheet**              | IDS §5.1                   | Featured section (8 cities) at top, Country Landmarks section (300), Transportation section (50); country filter chips with **no flag emojis** (plain country names only); thumbnail images; sticky section headers; PREMIUM badge on **Featured section header only** — no per-row star on featured landmark rows         |
| **Search Sheet**                      | IDS §5.2                   | Title + close button, RESULTS header, 150ms debounce, matches name_en + name_local, tappable rows                                                                                                                                                                                                                          |
| **History Sheet**                     | IDS §5.3                   | Recent landmarks in order, enriched entries (thumbnail + light preset label), cursive title, ✕ close, tappable rows                                                                                                                                                                                                        |
| **Settings Sheet**                    | IDS §5.4                   | 4 sections (Display, Privacy, About, Developer); amber headers; amber toggle track; all toggle rows have `bodyResId` descriptor strings; light preset labels show emoji (🌅 Dawn, ☀️ Day, 🌆 Dusk, 🌙 Night); `SettingsActionRow` composable for Replay Tutorial row; Mapbox Privacy Policy link; version number; ✕ close  |
| **Landmark Detail Sheet**             | IDS §5.5                   | Title + ✕; square hero image (or gradient fallback); City · Country · Est caption; BUILT/ARCHITECT/HEIGHT/VISITORS/HERITAGE grid; visitors/year; **"Open in Wikipedia" button + `nameEn` English-name subtitle** (added Party A fix)                                                                                       |
| **Save+Set Flow (PreviewCropScreen)** | IDS §6                     | Bitmap preview via `PixelCopy.request` (not `View.draw`); wallpaper target picker (HOME/LOCK/BOTH); FLAG_SECURE active; ambient chrome (NowPill, brief card, attribution) **hidden while `isSaving`** and restored on capture failure                                                                                      |
| **Onboarding (5 screens)**            | IDS §7 (amended §6 S3)     | WelcomeScreen, FeaturesScreen, PickLandmarkScreen (curated 3×3 grid of 9 globally-recognisable landmarks via `GetOnboardingLandmarksUseCase`; **'Start Exploring' disabled until tile selected** — no default skip path; Bonheur Royale heading); 3-step tutorial overlay (auto-show, replay)                              |
| **Connectivity Overlay**              | IDS §8                     | Appears on network loss; amber warning styling; `ACCESS_NETWORK_STATE` permission required (expected in manifest — not a violation)                                                                                                                                                                                        |
| **Tutorial Overlay**                  | IDS §9                     | 3 modal steps: "Tap to explore" → "Apply a filter" → "Save your scene"; dismiss + replay from Settings                                                                                                                                                                                                                     |
| **Foldable (expanded ≥840dp)**        | IDS §10                    | Right rail (360/400dp), radial scrim, PeekPill + 2-col FilterGrid, all 5 sheets as left side-panels (ResponsiveSheet `heightIn` constraint on inner Box)                                                                                                                                                                   |

#### Color Token Verification

| IDS Token      | Expected                 | Check                                          |
| :------------- | :----------------------- | :--------------------------------------------- |
| `--mp-primary` | `#E8A74B` (Amber Bronze) | `Color.kt` → `AmberBronze = Color(0xFFE8A74B)` |
| `--mp-bg`      | `#0B0B0D`                | `Color.kt` → `MapaperBackground`               |
| `--mp-s1`      | `#131316`                | `Color.kt` → `MapaperSurface1`                 |
| `--mp-glass`   | `rgba(11,11,13,0.88)`    | Glass composables                              |

#### Typography Verification

| Slot                         | Expected                    | Check                                                                                                                      |
| :--------------------------- | :-------------------------- | :------------------------------------------------------------------------------------------------------------------------- |
| `displayLarge/Medium/Small`  | Bonheur Royale Regular      | `Type.kt` → `BonheurRoyale_Regular`                                                                                        |
| `headlineLarge/Medium/Small` | Google Sans Bold/Medium     | `Type.kt`                                                                                                                  |
| `titleLarge/Medium/Small`    | Google Sans Medium          | `Type.kt`                                                                                                                  |
| `bodyLarge/Medium/Small`     | Google Sans Regular         | `Type.kt`                                                                                                                  |
| `labelLarge/Medium/Small`    | Google Sans Medium/Regular  | `Type.kt` — **`labelSmall` must be GoogleSans, not RobotoMono** (commit `0dbc0dd` removed RobotoMono from all slots)       |
| Font delivery                | Bundled TTF (8 files)       | `res/font/google_sans_*.ttf`; `font_certs.xml` must not exist; `GoogleSansFlex` references replaced with `GoogleSans`      |
| No system-font fallback      | All 15 M3 slots explicit    | `displaySmall`, `headlineLarge`, `headlineSmall`, `titleLarge`, `titleSmall`, `bodySmall`, `labelLarge` all explicitly set |
| City label on onboarding     | GoogleSans (not RobotoMono) | `PickLandmarkScreen.kt` — `fontFamily` on city label must be `GoogleSans`, not `FontFamily.Monospace`                      |

#### Gesture & Animation Verification

| Gesture / Animation     | IDS Spec                                                  | Check                                     |
| :---------------------- | :-------------------------------------------------------- | :---------------------------------------- |
| Tap map → reveal chrome | Single tap; AnimatedVisibility fade-in                    | `MapboxMapContent.kt` `onMapTap`          |
| Filter chip tap → apply | 150ms debounce, map AGSL updates                          | `FilterStrip.kt`, `FilterViewModel.kt`    |
| Landmark panel open     | Swipe-up or Browse FAB; ModalBottomSheet                  | `MapFabStack.kt`, `LandmarkPanelSheet.kt` |
| Landmark tap → flyTo    | Map camera animates ≤2s to landmark                       | `MapViewModel.kt`, `MapboxMapContent.kt`  |
| Filter reel scroll      | Horizontal LazyRow, no page snap                          | `FilterStrip.kt`                          |
| Side-panel slide-in     | Expanded: `translateX` slide from left, `ResponsiveSheet` | `ResponsiveSheet.kt`                      |
| Save flow → FLAG_SECURE | Screen recording blocked                                  | `PreviewCropScreen.kt`                    |

#### Accessibility Audit (WCAG 2.1 AA)

| Element                   | Expected                                                                       | Check                  |
| :------------------------ | :----------------------------------------------------------------------------- | :--------------------- |
| All filter chips          | `contentDescription` = `"Apply <name> filter, currently active"` (when active) | Phase 5B Agent-1       |
| Landmark rows             | `contentDescription` = `"{name_en}, {country}"`                                | Phase 5B Agent-1       |
| FAB dock buttons          | Each has `contentDescription` + `Role.Button`                                  | Phase 5B Agent-1       |
| Telemetry toggle          | `Role.Switch` + `"On/Off"` state                                               | Phase 5B Agent-1       |
| Touch targets             | ≥ 48dp for all interactive elements                                            | FABs=56dp, chips=48dp  |
| AttributionChip           | `"Map attribution: Mapbox and OpenStreetMap"`                                  | Phase 5B Agent-1       |
| TalkBack navigation order | Logical top-to-bottom, left-to-right                                           | `MapScreen.kt` z-order |

---

### 6.4 Worker-QA — Code Quality & PRD Conformance

**Agent:** Android Lead Kofi Asante-Mensah  
**Output:** Pre-Tier 1 automated gate results + PRD conformance section of DEFECT-REPORT.md

#### Pre-Tier 1 Automated Quality Gates

Run these commands from `company/project/mapaper/codebase/` via PowerShell:

```powershell
# Unit tests — must all pass (58 tests expected)
.\gradlew :presentation:testDebugUnitTest :domain:test --no-build-cache

# Lint — HardcodedText must be zero violations
.\gradlew lintDebug

# Compile check (full build)
.\gradlew :app:assembleDebug

# Dependency tree audit
.\gradlew :app:dependencies --configuration releaseRuntimeClasspath
```

**Automated gate pass criteria:**

| Gate        | Tool               | Pass Criterion                              | Failure Action                 |
| :---------- | :----------------- | :------------------------------------------ | :----------------------------- |
| Unit tests  | Gradle test runner | 58/58 pass (0 failures)                     | P1 defect per failing test     |
| Lint        | `lintDebug`        | 0 `HardcodedText` violations                | P1 per violation (ADR-005)     |
| Lint        | `lintDebug`        | 0 Error-level lint issues                   | P1 per issue                   |
| Compile     | `assembleDebug`    | BUILD SUCCESSFUL exit 0                     | P0 — blocks all further review |
| Secret scan | Manual grep        | Zero `pk.eyJ` / `sk.eyJ` in committed files | P0 — security breach           |

> **Gate Rule:** If `assembleDebug` fails, Tier 1 review is immediately blocked. Kofi escalates to
> CTO and remediation begins before any other review proceeds.

#### PRD R1–R6 Conformance Checklist

| Req         | Title                                              | Verification Method                                                                                                                                                                                                 | Expected Result                                                                                                                                                                                                                                                                                                                               |
| :---------- | :------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| R1          | Photorealistic 3D Cityscape + Time-of-Day Lighting | Code: `LightPresetSelector.kt`, `GetActiveLightPresetUseCase.kt`, `ScheduleLightPresetPollingUseCase.kt`; Runtime: light preset matches local hour                                                                  | 4 presets: dawn/day/dusk/night per boundary table; 60s poll; foreground-resume re-evaluates immediately                                                                                                                                                                                                                                       |
| R2          | Country-Categorised Landmark Panel (350 entries)   | Code: `LandmarkPanelSheet.kt`, `LandmarkJsonDataSource.kt`; Data: `landmarks.json` entry count                                                                                                                      | 300 country + 50 transportation; 3 sections (Featured/Country/Transportation); full scrollable                                                                                                                                                                                                                                                |
| R3          | Built-In Optimal Viewing Parameters                | Code: `MapboxMapContent.kt` flyTo logic; Data: `landmarks.json` `zoom`/`pitch`/`bearing` fields                                                                                                                     | Non-null params for all 350; flyTo ≤2s; cameraMode handled                                                                                                                                                                                                                                                                                    |
| R4          | 14 AGSL Photography Filters                        | Code: `AgslShaderSources.kt`, `FilterStrip.kt`, `FilterShaderCache.kt`; `FilterType.kt` enum count                                                                                                                  | Exactly 14 `FilterType` values; 14 shaders in `AgslShaderSources`; runtime shader applies to map                                                                                                                                                                                                                                              |
| R5          | Save+Set Wallpaper Flow                            | Code: `SaveViewModel.kt`, `WallpaperRepositoryImpl.kt`, `PreviewCropScreen.kt`; Runtime: wallpaper set; verify `PixelCopy.request` (not `View.draw(Canvas)`) used for bitmap capture so GL/AGSL surface is included | Single-tap save; `PixelCopy.request` on host Activity window; MediaStore IS_PENDING; WallpaperManager.FLAG_HOME/LOCK/BOTH; FLAG_SECURE; chrome hidden during save and restored on failure                                                                                                                                                     |
| R6          | Onboarding + Tutorial                              | Code: `OnboardingActivity.kt`, all onboarding screens, `TutorialOverlay.kt`; DataStore guard; `MapViewModel.loadInitialLandmark()`                                                                                  | 5-screen onboarding (mandatory pick via `GetOnboardingLandmarksUseCase`); 3-step tutorial; DataStore completion flag; replay from Settings; **cold-start restore**: `loadInitialLandmark()` prefers onboarding pick → stored last landmark ID (without recording a history view) → random fallback; map never shows empty world on cold start |
| NFR-PERF-01 | Cold start ≤ 2.5s                                  | Benchmark report (session-20260611-131900)                                                                                                                                                                          | Benchmark ≤ 2.5s (emulator baseline)                                                                                                                                                                                                                                                                                                          |
| NFR-PERF-02 | Sustained FPS ≥ 55 (map), ≥ 45 (filter)            | Benchmark report                                                                                                                                                                                                    | Within targets                                                                                                                                                                                                                                                                                                                                |
| NFR-PERF-03 | Release APK ≤ 35MB                                 | Benchmark report                                                                                                                                                                                                    | ~26MB estimated                                                                                                                                                                                                                                                                                                                               |
| NFR-LOC-01  | Zero hardcoded strings                             | Lint HardcodedText gate                                                                                                                                                                                             | 0 violations                                                                                                                                                                                                                                                                                                                                  |
| NFR-PRIV-01 | Zero PII collected/transmitted                     | Phase 5B Agent-4 zero-PII audit                                                                                                                                                                                     | PASS                                                                                                                                                                                                                                                                                                                                          |
| NFR-A11Y-01 | WCAG 2.1 AA                                        | contentDescriptions + touch targets                                                                                                                                                                                 | All interactive elements labeled                                                                                                                                                                                                                                                                                                              |

#### Code Quality Spot-Checks

| Category                                  | Check                                                       | Files                                      |
| :---------------------------------------- | :---------------------------------------------------------- | :----------------------------------------- |
| Compose state hoisting                    | ViewModels own state, composables receive it via parameters | All ViewModel + Screen files               |
| Kotlin coroutine scoping                  | `viewModelScope` used for ViewModel coroutines              | All ViewModel files                        |
| Sealed class usage                        | `FilterType`, `WallpaperTarget` use sealed/enum             | `FilterType.kt`, `WallpaperTarget.kt`      |
| `LaunchedEffect` key correctness          | Keys prevent unnecessary restarts                           | `MapboxMapContent.kt`, `LightingEffect.kt` |
| No `MutableState` leaking from ViewModels | ViewModels expose `StateFlow` / `State<T>` immutable        | All ViewModel files                        |
| `@Preview` annotations                    | Debug-only, not in release build                            | All composable files                       |

---

## 7. Phase 6C — Defect Consolidation

**Owner:** CTO Dr. Kenji Nakamura  
**Mode:** Serial  
**Input:** All 4 worker reports from Phase 6B

### Tasks

| ID    | Task                                                                        | Owner | Output                       |
| :---- | :-------------------------------------------------------------------------- | :---- | :--------------------------- |
| 6C.01 | Merge all 4 worker reports into `DEFECT-REPORT.md`                          | CTO   | Complete DEFECT-REPORT.md    |
| 6C.02 | Classify every finding P0/P1/P2/P3 per pipeline defect severity definitions | CTO   | Classified defect table      |
| 6C.03 | Resolve duplicate findings (same defect from multiple reviewers)            | CTO   | Deduplicated defect list     |
| 6C.04 | Present complete DEFECT-REPORT.md to User                                   | CTO   | User-facing report           |
| 6C.05 | Await User decisions on all P2/P3 items (skip / defer / fix)                | User  | Annotated DEFECT-REPORT.md   |
| 6C.06 | CTO assigns specific personnel to remediate each confirmed defect           | CTO   | Remediation assignment table |

### Defect Classification Rules

| Severity | Definition for MAPAPER                                                   | Immediate Action                                 |
| :------- | :----------------------------------------------------------------------- | :----------------------------------------------- |
| **P0**   | App crash / data loss / security breach / Mapbox ToS violation           | Blocks all advancement; immediate CTO escalation |
| **P1**   | Core R1–R6 feature broken / ADR violation / P1-level MASVS failure       | Blocks advancement; must fix before gate         |
| **P2**   | Non-critical degradation / minor IDS deviation / cosmetic compliance gap | User decides: fix or defer to Stage 7+           |
| **P3**   | Polish / nice-to-have / informational                                    | User decides: fix or defer                       |

---

## 8. Phase 6D — Remediation Swarm (Conditional)

**Owner:** CTO Dr. Kenji Nakamura (orchestrator)  
**Mode:** One worktree per P0/P1 defect (parallel where defects are independent)  
**Trigger:** Only if Phase 6C identifies P0/P1 defects (User has decided on all P2/P3)

### Remediation Protocol

```
For each P0/P1 defect confirmed for fixing:
  1. CTO provisions worktree: git worktree add
  2. Assigned engineer works exclusively in that worktree
  3. Engineer commits with mandatory body format
  4. CTO integrates: git merge --no-ff
  5. CTO removes worktree and prunes branch post-merge
  6. Full Phase 6B review panel REPEATS from the beginning (pipeline rule)
```

**Pipeline Rule (non-negotiable):** After any remediation, the **full Stage 6 review panel
repeats from Phase 6B beginning**. The review does NOT resume at defect verification only.
This cycle continues until all P0/P1 defects are resolved.

### Remediation Agent File Scope

Agents will be assigned based on defect domain:

| Domain          | Agent                        | Branch Pattern                  |
| :-------------- | :--------------------------- | :------------------------------ |
| Security        | CSO-assigned Sana Khoury     | `stage6/agent/sana/<defect-id>` |
| Architecture    | CTO (or Kofi for code-level) | `stage6/agent/kofi/<defect-id>` |
| Design fidelity | CDO-assigned Eng 2 or Eng 3  | `stage6/agent/eng2/<defect-id>` |
| PRD feature gap | Android Lead Kofi            | `stage6/agent/kofi/<defect-id>` |

---

## 9. Phase 6E — Live Demo

**Owner:** CDO Yuki Tanaka-Chen  
**Mode:** Serial; requires Android emulator  
**Tool:** `android-cli` (for emulator management) + `adb` (for APK deployment and interaction)

### Demo Setup

```powershell
# Verify emulator is running (or start one)
# android-cli: list-avds, start-avd

# Build debug APK
.\gradlew :app:assembleDebug

# Install on emulator
adb install -r app\build\outputs\apk\debug\app-debug.apk

# Verify installation
adb shell pm list packages | findstr "io.dev.mapaper"

# Launch app
adb shell am start -n io.dev.mapaper/.OnboardingActivity
```

### CDO Demo Script — Walk-Through Against IDS v1.1

| Step | CDO Action                                                       | IDS Reference        | Pass Criterion                                                               |
| :--- | :--------------------------------------------------------------- | :------------------- | :--------------------------------------------------------------------------- |
| D1   | Cold launch on **compact** AVD (Pixel 7 API 34)                  | IDS §7               | OnboardingActivity → 5 screens → PickLandmarkScreen (mandatory selection)    |
| D2   | Complete onboarding → confirm map loads with correct lightPreset | IDS §3.1, PRD R1     | Map visible; NowPill… → nameplate shows light label; correct preset for hour |
| D3   | Tap map → reveal chrome                                          | IDS §3.2             | FAB dock + filter strip appear; amber accent correct                         |
| D4   | Apply each of 14 filters in sequence                             | IDS §4, ADR-003      | AGSL shader updates visible on map; no crash; performance acceptable         |
| D5   | Open Browse panel → scroll to Featured section                   | IDS §5.1, PRD R2     | Featured cities (8) at top; PREMIUM badge; thumbnail images                  |
| D6   | Select a non-featured landmark → map animates                    | PRD R3               | flyTo animation ≤2s; camera params correct                                   |
| D7   | Open Search sheet → type partial name → confirm result           | IDS §5.2             | Debounced results; name_en + name_local matching                             |
| D8   | Open History sheet → verify recent landmark in list              | IDS §5.3             | Enriched row with thumbnail + light preset label                             |
| D9   | Open Settings → toggle telemetry → check Privacy Policy link     | IDS §5.4             | Toggle animates; link opens browser                                          |
| D10  | Replay Tutorial from Settings                                    | IDS §9               | 3-step tutorial overlay re-appears                                           |
| D11  | Tap Save FAB → complete Save+Set flow                            | IDS §6, PRD R5       | PreviewCropScreen → target picker → wallpaper set; snackbar confirmation     |
| D12  | Repeat key steps on **expanded** AVD (Pixel Fold API 35)         | IDS §10              | Right rail visible; FilterGrid 2-col; all 5 sheets as side-panels            |
| D13  | CDO takes screenshots at key screens (all IDS sections)          | Design documentation | Screenshots archived to `stage-6-code-review/screenshots/`                   |

### Demo Defect Classification

Any design or interaction defect discovered during the demo:

- Classified P0–P3 using pipeline severity definitions
- Added to DEFECT-REPORT.md as `CDO-DEMO-<N>` defects
- Triggers remediation loop if P0/P1

---

## 10. Phase 6F — Gate Close & Archive

**Owner:** CTO Dr. Kenji Nakamura  
**Mode:** Sequential sign-offs

### C-Suite Panel Sign-Off

Each panel member reviews within their domain and signs the DEFECT-REPORT.md:

| #   | Panel Member        | Role | Review Domain                         | Sign-Off Criterion                    |
| :-- | :------------------ | :--- | :------------------------------------ | :------------------------------------ |
| 1   | Marcus Tran-Yoshida | CPO  | PRD R1–R6 conformance                 | All PRD requirements implemented      |
| 2   | Yuki Tanaka-Chen    | CDO  | IDS conformance ≥95%                  | All design specs accurately realised  |
| 3   | Dr. Kenji Nakamura  | CTO  | Architecture + UML/ADR/TSD compliance | All architectural decisions upheld    |
| 4   | Dr. Priya Mehta     | CIO  | Technology compliance                 | All ADR/TSD decisions match codebase  |
| 5   | Dr. Sarah Chen      | CSO  | Security requirements                 | All SRD requirements + OWASP MASVS-L1 |

### Gate Close Tasks

| ID    | Task                                                                   | Owner         |
| :---- | :--------------------------------------------------------------------- | :------------ |
| 6F.01 | All 5 panel members sign DEFECT-REPORT.md                              | CTO (collect) |
| 6F.02 | Produce `STAGE-6-TRANSITION-SUMMARY.md`                                | CTO           |
| 6F.03 | Write `monitoring/checkpoints/stage6-gate-approved.json`               | VP Mobile     |
| 6F.04 | Update `monitoring/progress.md` — Stage 6: ✅ Complete                 | VP Mobile     |
| 6F.05 | Write final session log `monitoring/sessions/session-20260614-<HH>.md` | CTO           |
| 6F.06 | Git commit all Stage 6 artifacts                                       | CTO           |
| 6F.07 | Notify Test Lead (Priscilla Oduya) — Stage 7 ready                     | CTO           |

---

## 11. Stage 6 Artifacts

All artifacts will be stored under `company/project/mapaper/stage-6-code-review/`:

| Artifact                 | Path                                                | Produced In           |
| :----------------------- | :-------------------------------------------------- | :-------------------- |
| Defect Report            | `stage-6-code-review/DEFECT-REPORT.md`              | Phase 6B–6C           |
| Red Team Review          | `stage-6-code-review/RED-TEAM-REVIEW.md`            | Phase 6B (Worker-SEC) |
| Stage Transition Summary | `stage-6-code-review/STAGE-6-TRANSITION-SUMMARY.md` | Phase 6F              |
| Demo Screenshots         | `stage-6-code-review/screenshots/`                  | Phase 6E              |
| Gate Checkpoint          | `monitoring/checkpoints/stage6-gate-approved.json`  | Phase 6F              |
| Updated Progress         | `monitoring/progress.md`                            | Phase 6A, 6F          |
| Session Logs             | `monitoring/sessions/session-20260614-<HH>.md`      | Per session           |

---

## 12. Exit Gate Criteria

All criteria must be satisfied before the Stage 6 gate closes:

### Hard Gates (P0/P1 — Non-Negotiable)

- [ ] All P0 defects resolved (zero remaining)
- [ ] All P1 defects resolved (zero remaining)
- [ ] `assembleDebug` BUILD SUCCESSFUL (0 errors)
- [ ] All 58 unit tests pass (0 failures)
- [ ] Zero `HardcodedText` lint violations
- [ ] Zero `pk.eyJ…` or `sk.eyJ…` tokens in committed code
- [ ] ADR compliance audit PASS for all 9 ADRs and TSD
- [ ] IDS conformance ≥ 95% (CDO threshold)

### User Decision Gates (P2/P3)

- [ ] User has reviewed all P2 defects and made explicit Fix/Defer decisions
- [ ] User has reviewed all P3 defects and made explicit Fix/Defer decisions

### Panel Sign-Off Gates

- [ ] CPO Marcus Tran-Yoshida — signed
- [ ] CDO Yuki Tanaka-Chen — signed
- [ ] CTO Dr. Kenji Nakamura — signed
- [ ] CIO Dr. Priya Mehta — signed
- [ ] CSO Dr. Sarah Chen — signed

### Monitoring Gates

- [ ] `monitoring/progress.md` updated to Stage 6 Complete
- [ ] `monitoring/checkpoints/stage6-gate-approved.json` written
- [ ] Session log for final session written and committed
- [ ] `STAGE-6-TRANSITION-SUMMARY.md` produced and committed

---

## 13. Risk Register

| #   | Risk                                                 | Likelihood | Impact                                | Mitigation                                                                          | Owner     |
| :-- | :--------------------------------------------------- | :--------- | :------------------------------------ | :---------------------------------------------------------------------------------- | :-------- |
| 1   | IDS conformance < 95% discovered in CDO review       | Medium     | High (blocks gate)                    | Phase 6E demo surfaces gaps; CDO review dimensions pre-scoped in Phase 6B           | CDO       |
| 2   | ADR-004-addendum-01 User ratification rejected       | Low        | Medium (SIS-OI-002 unresolved)        | Addendum is backward-compatible; rejection scope-limited to documentation fix       | CIO       |
| 3   | P0/P1 security finding from Red Team                 | Low        | Very High (full review loop restarts) | Worker-SEC scope is exhaustive; SIS.md pre-audit reduces surprise surface area      | CSO       |
| 4   | Emulator unavailable for live demo                   | Low        | Medium (CDO sign-off delayed)         | Plan: use `android-cli` to provision a fresh AVD if existing one is unresponsive    | VP Mobile |
| 5   | AGSL filter not rendering on specific API level      | Low        | High (R4 P0)                          | TEXTURE_VIEW fix already applied (commit `119f2b0`); multi-config smoke test passed | CTO       |
| 6   | Hardcoded string found post-Phase-5B-audit           | Low        | P1 (ADR-005)                          | Phase 5B Agent-2 + sr-005 audit clean; Worker-QA linting adds second pass           | Kofi      |
| 7   | Full panel review repeat due to P0/P1 in remediation | Low–Medium | Timeline (one additional session)     | All Phase 6B agents re-run in parallel; < 1 session overhead                        | CTO       |

---

## 14. Monitoring Update Protocol

Per `company/project/mapaper/CLAUDE.md §10` (mandatory Stage 4+):

**Layer 1 — `progress.md`:** Updated at Phase 6A (In Progress) and Phase 6F (Complete).

**Layer 2 — Session logs:** New `session-20260614-<HH>.md` created per session.

**Layer 3 — Checkpoints:** `stage6-gate-approved.json` written at gate close:

```json
{
  "project": "MAPAPER",
  "stage": 6,
  "stage_name": "Architecture & Conformance Review",
  "status": "APPROVED",
  "gate_date": "2026-06-14",
  "head_commit": "<commit-hash>",
  "p0_defects_remaining": 0,
  "p1_defects_remaining": 0,
  "p2_p3_deferred": <N>,
  "panel_signoffs": {
    "CPO": "Marcus Tran-Yoshida",
    "CDO": "Yuki Tanaka-Chen",
    "CTO": "Dr. Kenji Nakamura",
    "CIO": "Dr. Priya Mehta",
    "CSO": "Dr. Sarah Chen"
  },
  "next_stage": 7,
  "next_coordinator": "Priscilla Oduya (Test Lead)"
}
```

---

## 15. Commit Strategy

All Stage 6 artifacts are committed per session using the project commit format:

```
[MAPAPER] <type>(stage-6): <short description>

- artifact 1: <what was produced/updated>
- artifact 2: <what was produced/updated>
- <review finding or resolution summary>
```

**Types:**

- `docs(stage-6)` — Review artifact documents
- `fix(stage-6)` — Defect remediation commits (via worktree merges)
- `chore(monitoring)` — Progress/session/checkpoint updates

---

## 16. Prerequisites Before Execution

The following must be true before Phase 6A begins:

1. **CEO + Client approval** of this implementation plan
2. **All prior exit gates met** (confirmed in monitoring/progress.md — Stage 5: COMPLETE)
3. **Branch state clean** — `company/dev/mapaper` has no uncommitted changes
4. **Emulator available** — at least one AVD (Pixel 7 API 34 or Pixel Fold API 35) for Phase 6E
5. **`local.properties`** in place at `codebase/local.properties` with valid Mapbox token (for build + demo)

---

## 17. Stage 6 → Stage 7 Transition

Upon Stage 6 gate close:

| Handoff Item                       | Details                                                                                       |
| :--------------------------------- | :-------------------------------------------------------------------------------------------- |
| **Next Stage**                     | Stage 7 — Automated Testing                                                                   |
| **Coordinator**                    | Priscilla Oduya (Test Lead) + Aisha Patel (VP Quality)                                        |
| **Branch**                         | `company/dev/mapaper` (post-remediation HEAD)                                                 |
| **Key artifacts to carry forward** | Code Review Sign-off, DEFECT-REPORT.md (deferred items listed), STAGE-6-TRANSITION-SUMMARY.md |
| **P2/P3 deferred defects**         | Listed in STAGE-6-TRANSITION-SUMMARY.md §5; available for Stage 7 consideration               |
| **Known risks entering Stage 7**   | To be identified in Phase 6F STAGE-6-TRANSITION-SUMMARY.md                                    |

---

## 18. Stage 5 Dynamic Adjustments Register

> **Amendment v1.1 — 2026-06-14.** Added after CEO/client requested verification that the Stage 6
> plan accounts for all dynamic UI and logic adjustments made during Stage 5. This section is the
> authoritative reference for all review agents. Each entry includes the commit, the change, and
> which review worker must verify it.

All adjustments are derived from git log analysis of `company/dev/mapaper` commits between Stage 4
exit (`442c169`) and Stage 6 plan baseline (`e48f1cd`).

| #      | Commit    | Change Description                                                                                                                                                                               | Impact Class                            | Reviewing Worker                |
| :----- | :-------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :-------------------------------------- | :------------------------------ |
| S5-A01 | `119f2b0` | **AGSL TextureView mode** — `MapboxMapContent.kt` switched to `ComposeMapInitOptions(mapSurface = MapSurface.TEXTURE_VIEW)` enabling `graphicsLayer renderEffect` capture                        | ADR-003 compliance                      | Worker-ARCH                     |
| S5-A02 | `119f2b0` | **ToS attribution** — `AttributionChip` + `NowPill` deleted; replaced with native `MapboxMapScope.Attribution()` + `MapboxMapScope.Logo()` composables                                           | IDS §3.1, PRD R1, Mapbox ToS            | Worker-DESIGN, Worker-SEC       |
| S5-A03 | `119f2b0` | **ResponsiveSheet fix** — `heightIn(max=...)` applied to inner Box; ModalBottomSheet modifier ignored height constraints                                                                         | IDS §10 foldable layout                 | Worker-DESIGN                   |
| S5-A04 | `119f2b0` | **Wikipedia link + nameEn subtitle** — `LandmarkDetailSheet.kt` gained "Open in Wikipedia" button and English-name subtitle                                                                      | IDS §5.5, PRD R2                        | Worker-DESIGN                   |
| S5-A05 | `35869a2` | **Inset-aware chrome** — `statusBarsPadding` on NowPill + connectivity banner; `navigationBarsPadding` on dock, brief card, attribution                                                          | IDS §3.2 immersive layout               | Worker-DESIGN                   |
| S5-A06 | `35869a2` | **Corner-anchored ellipse scrim** — rail scrim rewritten as X-scaled radial gradient; removes hard vertical seam over map                                                                        | IDS §10 expanded layout                 | Worker-DESIGN                   |
| S5-A07 | `35869a2` | **Canonical filter order corrected** — `FilterUiState.canonicalFilterOrder` updated to prototype sequence: Original → Drama → Mono → Noir → Sepia → Bleach → Cool → Tilt-Shift → Vignette → …    | IDS §4, Filter Style Guide              | Worker-DESIGN                   |
| S5-A08 | `35869a2` | **Flag emojis removed** — country filter chips and country group headers in `LandmarkPanelSheet.kt` now use plain country names; no flag emojis                                                  | IDS §5.1                                | Worker-DESIGN                   |
| S5-A09 | `35869a2` | **Featured row star removed** — per-row star removed from featured landmark rows; star retained only on the FEATURED section header                                                              | IDS §5.1                                | Worker-DESIGN                   |
| S5-A10 | `35869a2` | **Onboarding tile thumbnails** — `PickLandmarkScreen.kt` tiles show bundled line-art thumbnail when available, falling back to gradient swatch                                                   | IDS §7                                  | Worker-DESIGN                   |
| S5-A11 | `002e796` | **Cold-start landmark restore** — `MapViewModel.loadInitialLandmark()`: prefers onboarding pick → stored `lastLandmarkId` (without history entry) → random fallback; map never shows empty world | PRD R6, new behavior                    | Worker-QA                       |
| S5-A12 | `002e796` | **`getLastLandmarkId`/`setLastLandmarkId`** — new public API on `SettingsRepository` + `SettingsRepositoryImpl`; DataStore-backed                                                                | ADR-004 data layer                      | Worker-ARCH                     |
| S5-A13 | `002e796` | **Map labels default off** — `SettingsUiState`: `showPlaceLabels`, `showRoadLabels`, `showPoiLabels`, `showTransitLabels` default to `false` (clean wallpaper aesthetic per prototype)           | IDS §3.1, PRD R1                        | Worker-DESIGN                   |
| S5-A14 | `3840bd1` | **PixelCopy wallpaper capture** — `SaveViewModel.kt` switched from `View.draw(Canvas)` to `PixelCopy.request` on host Activity window; GL surface + AGSL filter now captured in saved bitmap     | PRD R5 architectural pattern            | Worker-QA, Worker-ARCH          |
| S5-A15 | `3840bd1` | **Chrome hide + restore during save** — ambient chrome hidden while `isSaving`; graceful fallback restores chrome if capture fails before preview exists                                         | IDS §6, failure mode                    | Worker-DESIGN, Worker-SEC       |
| S5-A16 | `01c8807` | **Mandatory onboarding selection** — `PickLandmarkScreen.kt`: 'Start Exploring' disabled until tile selected; default-on-skip path removed                                                       | IDS §7 (amended §6 S3)                  | Worker-DESIGN                   |
| S5-A17 | `01c8807` | **`GetOnboardingLandmarksUseCase`** — new domain use case added post-Stage-4; returns 9 curated globally-recognisable landmarks; wired into `OnboardingViewModel`                                | ADR-002 module isolation, UML delta     | Worker-ARCH                     |
| S5-A18 | `01c8807` | **IDS.md Section 6 Screen 3 amended** — "enabled without selection" rule corrected to "disabled until tile selected" to match prototype                                                          | IDS authority document                  | Worker-DESIGN (use amended IDS) |
| S5-A19 | `d83c280` | **`runCatching` telemetry guard** — `MapboxMapContent.kt`: `AttributionUtils.getAttribution()` wrapped in `runCatching` to absorb transient NPE on first composition; opt-out default preserved  | P0 crash fix, ADR-008/SR-015            | Worker-SEC, Worker-ARCH         |
| S5-A20 | `933f7ab` | **GMS font dependency removed** — `androidx-ui-text-google-fonts` removed from `libs.versions.toml` and `presentation/build.gradle.kts`; `font_certs.xml` deleted                                | TSD compliance (no GMS fonts)           | Worker-ARCH                     |
| S5-A21 | `933f7ab` | **Bundled Google Sans TTFs** — 8 TTF files added to `res/font/`; `Type.kt` rewritten to use bundled `GoogleSans FontFamily`; all `GoogleSansFlex` references → `GoogleSans`                      | IDS typography, TSD                     | Worker-DESIGN, Worker-ARCH      |
| S5-A22 | `933f7ab` | **`ACCESS_NETWORK_STATE` permission** — added to `AndroidManifest.xml` for `ConnectivityManager.registerNetworkCallback`; expected permission — **not a security violation**                     | SRD SR-013, Worker-SEC false-alarm risk | Worker-SEC                      |
| S5-A23 | `933f7ab` | **SettingsSheet enhancements** — `SettingsActionRow` composable; `bodyResId` on all toggle rows; emoji light preset labels (🌅 Dawn, ☀️ Day, 🌆 Dusk, 🌙 Night)                                  | IDS §5.4                                | Worker-DESIGN                   |
| S5-A24 | `0dbc0dd` | **RobotoMono fully removed** — `labelSmall` in `Type.kt` + city label in `PickLandmarkScreen.kt` changed from `FontFamily.Monospace` / RobotoMono to `GoogleSans`                                | IDS typography                          | Worker-DESIGN                   |
| S5-A25 | `687340f` | **All 15 M3 type slots assigned** — `displaySmall`, `headlineLarge`, `headlineSmall`, `titleLarge`, `titleSmall`, `bodySmall`, `labelLarge` (previously unset, fell back to system Roboto)       | IDS typography, no system-font fallback | Worker-DESIGN                   |

**Total Stage 5 dynamic adjustments: 25.** All are incorporated into the relevant Phase 6B review
checklists in §6.1 (Worker-SEC), §6.2 (Worker-ARCH), §6.3 (Worker-DESIGN), and §6.4 (Worker-QA)
above. This register serves as the audit trail confirming that no Stage 5 change is missed by any
review agent.

---

_Produced by: CTO Dr. Kenji Nakamura · VP Mobile Marcus Andersson_
_MAPAPER v1.0 · Stage 6 Architecture & Conformance Review Plan_
_Date: 2026-06-14_

> **AWAITING CEO + CLIENT APPROVAL.** Execution of Phase 6A begins only after explicit approval
> is received. Coordinator: Marcus Andersson (VP Mobile).

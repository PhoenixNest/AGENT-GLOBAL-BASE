# MAPAPER — Stage 5 Phase 5 Integration + Polish: Implementation Plan

> **Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
> **Stage:** 5 — Software Development
> **Phase:** 5 — Integration + Polish + Pre-Handoff (Weeks 10–11 · 13 Tasks)
> **Produced by:** CTO Dr. Kenji Nakamura · Android Chapter Lead Kofi Asante-Mensah
> **Date:** 2026-06-11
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
5. [Phase 5 Task Matrix](#5-phase-5-task-matrix)
6. [Module Directory Structure (Post-Phase 5)](#6-module-directory-structure-post-phase-5)
7. [File Specifications by Agent](#7-file-specifications-by-agent)
   - [7A. Phase 5A — Serial Bootstrap (Kofi)](#7a-phase-5a--serial-bootstrap-kofi)
   - [7B. Agent-1 — Accessibility](#7b-agent-1--accessibility-task-501)
   - [7C. Agent-2 — String Completeness](#7c-agent-2--string-completeness-tasks-502--511)
   - [7D. Agent-3 — Performance + APK](#7d-agent-3--performance--apk-tasks-507--508)
   - [7E. Agent-4 — Security + PII](#7e-agent-4--security--pii-tasks-505--510)
8. [Integration Protocol (Phase 5C)](#8-integration-protocol-phase-5c)
9. [Interface and Dependency Contract Table](#9-interface-and-dependency-contract-table)
10. [Phase 5 Exit Gate Criteria](#10-phase-5-exit-gate-criteria)
11. [Monitoring Update Plan](#11-monitoring-update-plan)
12. [Risk Register — Phase 5 Specific](#12-risk-register--phase-5-specific)

---

## 1. Objectives and Success Criteria

Phase 5 closes all open items from the Stage 4 risk register (CTO-09, Q-LM-1, SR-007, SIS), hardens
the codebase to WCAG 2.1 AA accessibility standards, verifies zero PII capture and zero hardcoded
strings, meets all NFR performance targets, and produces the CTO internal review memo and Stage 5 →
Stage 6 handoff package. When Phase 5 exits, the app is Stage 6 ready: architecturally clean,
accessibility-compliant, security-documented, and verified against all PRD/SRD requirements.

**Primary Objective:** Deliver a production-quality MAPAPER build that satisfies every exit gate in
the Stage 4 Implementation Plan §Phase 5, confirms complete prototype fidelity against IDS v1.1 +
prototype.md, and is signed off by CTO Dr. Kenji Nakamura for Stage 6 entry.

### Phase 5 Preconditions (Phase 4 Exit Gate — verified)

| Precondition                                                                         | Status                                |
| :----------------------------------------------------------------------------------- | :------------------------------------ |
| Phase 4 `assembleDebug` BUILD SUCCESSFUL — commit `5082fea`                          | ✅ Verified (session-20260610-230000) |
| All 34 `:presentation` unit tests pass; all 24 `:domain` tests pass                  | ✅ Phase 4 exit gate                  |
| `WallpaperRepositoryImpl` production implementation complete                         | ✅ Phase 4                            |
| `OnboardingActivity` (4 screens) complete; onboarding guard in `MainActivity` active | ✅ Phase 4                            |
| `TutorialOverlay` (3 steps) complete; replay from Settings wired                     | ✅ Phase 4                            |
| `PreviewCropScreen` with `FLAG_SECURE`, pinch-to-zoom, target picker complete        | ✅ Phase 4                            |
| All 4 Phase 4B agent worktrees removed; all 4 agent branches deleted                 | ✅ Phase 4                            |
| W7 mid-term DF review (17 findings) fully remediated; verified on Pixel Fold AVD     | ✅ session-20260610-145200            |
| Responsive / foldable layout (compact + expanded rail + 5 side panels) deployed      | ✅ session-20260610-160000            |
| CTO-09, Q-LM-1, SR-007 open items still unresolved (Phase 5 closes them)             | ⚠️ Open — Phase 5 closes              |
| `mapboxIconId` populated in `landmarks.json` for all 350 entries                     | ⚠️ Open — Task 5.04 resolves          |
| SR-007 token-handling runbook signed by CSO                                          | ⚠️ Open — Task 5.05 resolves          |
| Security Implementation Specification (SIS) signed by CSO + CTO                      | ⚠️ Open — Task 5.06 resolves          |

### Phase 5 Success State

| Gate Item                                                                                    | Verified By              |
| :------------------------------------------------------------------------------------------- | :----------------------- |
| All interactive Compose elements have non-empty `contentDescription` (WCAG 2.1 AA)           | TalkBack session + tests |
| All touch targets ≥ 48dp (PRD R2 AC-9, R4 AC-4)                                              | Manual audit             |
| All 350 landmark rows expose `{name_en}, {country}` contentDescription (PRD R2 AC-9)         | Code review              |
| Zero hardcoded strings in any Compose file — `HardcodedText` lint clean                      | CI gate                  |
| Zero PII captured or transmitted — log audit clean                                           | Eng 3 audit report       |
| MapboxTelemetry disable method verified against Mapbox SDK 11.24.3 javadoc (CTO-09)          | Kofi verification report |
| All 350 `mapboxIconId` fields in `landmarks.json` populated or formally documented (Q-LM-1)  | Kofi audit report        |
| SR-007 token-handling runbook authored and signed by CSO Dr. Sarah Chen                      | Signed document          |
| Security Implementation Specification authored, CSO-signed, CTO-countersigned                | Signed SIS document      |
| Cold start ≤ 2.5 s on Pixel 7 (reference device); ≥ 55 FPS sustained @ 1080p (NFR)           | Eng 6 benchmark report   |
| Filter switch ≥ 45 FPS; battery ≤ 2%/10 min idle (NFR)                                       | Eng 6 benchmark report   |
| Release APK ≤ 35 MB (NFR)                                                                    | Eng 6 APK size report    |
| End-to-end smoke test: all R1–R6 flows pass on ≥ 3 physical API 33+ devices                  | Kofi smoke test log      |
| IDS prototype fidelity final verification: all screens match Stage 2 IDS v1.1 + prototype.md | Kofi fidelity report     |
| CTO Dr. Kenji Nakamura review memo produced and signed                                       | CTO review memo          |
| `progress.md`, `session-log.md`, `checkpoint.json` updated; VP Mobile notified               | Monitoring system        |

---

## 2. CC-00 Engineering Pattern Integration

Phase 5 applies all five CC-00 engineering layers (Dr. Elias Vance,
`core-component-00/README.md`) to the accessibility hardening, security documentation, performance
verification, and multi-agent swarm execution strategy.

| Layer                | Phase 5 Application                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| -------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **L1 — Prompt**      | The accessibility pass treats each composable as a "role-scoped instruction": every interactive element carries an unambiguous `contentDescription` that tells TalkBack exactly what the element does and its current state. This mirrors the L1 pattern of single-responsibility, context-complete instruction templates — a filter chip description "Apply Cinematic filter, currently active" is a fully self-contained instruction for the accessibility API, with no implicit context needed. |
| **L2 — Context**     | The agent context handoff in Phase 5B uses the Scoped tier from `handoff_packet.py`. Each Phase 5B agent receives only the file list and task specification for its domain: Agent-1 receives composable files; Agent-2 receives strings.xml + composable files; Agent-3 receives build/config files; Agent-4 receives security docs + code files. The Scoped tier prevents cross-agent context pollution while ensuring each agent has the precise artifacts they need.                            |
| **L3 — Harness**     | The existing `withTimeout(3_000)` harness on the PixelCopy capture path (Phase 4) is preserved intact. Phase 5 adds no new harness patterns but verifies existing timeout + error-boundary boundaries at smoke-test time. The `error_boundary.py` principle — "surface failures, never hang" — is validated across all six R1–R6 user flows in Task 5.09.                                                                                                                                          |
| **L4 — RAG**         | The `landmarks.json` data store (indexed at Phase 2) is the RAG foundation for landmark retrieval. Task 5.04 (Q-LM-1) closes the outstanding data quality gap: all 350 `mapboxIconId` fields must reference valid Mapbox POI icon values or be formally documented as `""` (empty, non-null per ADR-004 locked schema). This brings the bundled index to production-grade quality for Stage 6 review.                                                                                              |
| **L5 — Multi-Agent** | Phase 5B runs as a four-agent parallel swarm (Agent-1: accessibility; Agent-2: strings; Agent-3: performance; Agent-4: security + PII) with git worktree isolation per agent, coordinated by the Phase 5C Integration Agent (Kofi). This is the same FORK_JOIN topology from `swarm_orchestrator.py` used in Phases 1–4: Phase 5A output (verified MapboxTelemetry API + updated mapboxIconId data) forms the Scoped handoff context for Phase 5B agents.                                          |

Reference path for all cited patterns: `core-component-00/`

---

## 3. Multi-Agent Swarm Topology

Phase 5 uses the same proven 3-phase swarm pattern from Phases 1–4. The serial dependency from
5A → 5B is partial: Agents 2, 3, and 4 can begin from Phase 4 HEAD without waiting for 5A; Agent-1
may also begin in parallel. 5A must be committed before Phase 5C begins (MapboxTelemetry fix must
be included in the integration build).

```
Phase 5A — Serial Bootstrap (Kofi) ───────────────────────────── ~2–3 hours
  Verification tasks + data fix that require single-owner edits.
  Branch: company/dev/mapaper (direct commit — no worktree)
  Outputs:
    - Task 5.03: MapboxTelemetry API verified; SettingsViewModel.kt updated
    - Task 5.04: landmarks.json — mapboxIconId field populated or gap documented
    - Commit with full body to company/dev/mapaper

Phase 5B — Parallel Swarm (4 agents) ─────────────────────────── ~3–4 hours (wall clock)
  ┌────────────────────────────┬────────────────────────────┬─────────────────────────────┬────────────────────────────┐
  │  Agent-1 (Eng 5)           │  Agent-2 (Eng 4 + Tomas)   │  Agent-3 (Eng 6)            │  Agent-4 (Eng 3)           │
  │  Worktree:                 │  Worktree:                 │  Worktree:                  │  Worktree:                 │
  │  phase5-accessibility      │  phase5-strings            │  phase5-performance         │  phase5-security-pii       │
  │                            │                            │                             │                            │
  │  Task 5.01                 │  Tasks 5.02 + 5.11         │  Tasks 5.07 + 5.08          │  Tasks 5.05 + 5.10         │
  │  Add contentDescription    │  String audit + strings.xml│  Performance profiling      │  SR-007 runbook document   │
  │  to all interactive        │  completeness + add missing│  + APK size check +         │  + zero-PII code audit     │
  │  composables; semantics;   │  accessibility strings;    │  R8 config tune; benchmark  │  + PII-log removal         │
  │  touch-target verification │  hardcoded-text lint audit │  report document            │  if found                  │
  └────────────────────────────┴────────────────────────────┴─────────────────────────────┴────────────────────────────┘

Phase 5C — Integration (Kofi + CTO) ──────────────────────────── ~3–4 hours
  Merge all four branches; resolve conflicts in strings.xml + composable files
  Task 5.06: CSO + CTO sign Security Implementation Specification (SIS document)
  Task 5.09: End-to-end smoke test on Pixel Fold AVD + 2 additional configs
  Task 5.12: CTO Dr. Kenji Nakamura authors and signs internal review memo
  Task 5.13: Update progress.md + session-log.md + checkpoint.json; notify VP Mobile
  Run assembleDebug + testDebugUnitTest; confirm all tests pass
  Branch: company/dev/mapaper
```

**Agent roles and context handoff (CC-00 L5 — Scoped Handoff Tier):**

All Phase 5B agents receive the following context packet at spawn (Scoped tier from
`core-component-00/context-engineering/patterns/multi-agent-handoff.md`):

1. This Phase 5 Implementation Plan document (full)
2. The Phase 5A output commit (updated `SettingsViewModel.kt`, updated `landmarks.json`)
3. The IDS v1.1, PRD v1, SRD v1 sections relevant to their task (§2 for Agent-1; §5 for
   Agent-2; §10 for Agent-3; §12 + ADR-006/008 for Agent-4)
4. The specific task specifications from §7 of this plan for their assigned tasks only
5. The existing codebase file list for their target modules

Phase 5B agents do **not** receive each other's task specifications or worktree output.

---

## 4. Git Worktree Strategy

### 4.1 Branch Architecture

```
company/dev/mapaper  (main development branch — Phase 5A and 5C direct commits)
├── agent/eng5/phase5-accessibility   ← Agent-1 (Phase 5B)
├── agent/eng4/phase5-strings         ← Agent-2 (Phase 5B)
├── agent/eng6/phase5-performance     ← Agent-3 (Phase 5B)
└── agent/eng3/phase5-security-pii    ← Agent-4 (Phase 5B)
```

### 4.2 Worktree Provisioning (Phase 5A exit — Kofi)

```powershell
# Run from the repository root after Phase 5A commit on company/dev/mapaper
git worktree add ..\mapaper-accessibility -b agent/eng5/phase5-accessibility
git worktree add ..\mapaper-strings       -b agent/eng4/phase5-strings
git worktree add ..\mapaper-performance   -b agent/eng6/phase5-performance
git worktree add ..\mapaper-security-pii  -b agent/eng3/phase5-security-pii
```

Each agent operates exclusively within its worktree directory and makes all commits to its own branch.

### 4.3 Phase 5B Commit Format (per agent)

```
agent/<engN>: <verb-phrase> (≤72 chars, imperative, lowercase)

- <discrete change 1>
- <discrete change 2>
- <discrete change 3>
```

A commit with no body (single-line) is a **P2 defect** per `AGENTS.md §8.5`.

### 4.4 Integration Merge Protocol (Phase 5C)

```powershell
# Merge in this order to minimise conflict surface area
git merge --no-ff agent/eng6/phase5-performance   # build config only — no UI files
git merge --no-ff agent/eng3/phase5-security-pii  # documents + minor code audit fixes
git merge --no-ff agent/eng4/phase5-strings       # strings.xml + composable CD strings
git merge --no-ff agent/eng5/phase5-accessibility  # composable semantics changes

# Predicted merge conflict areas:
#   1. strings.xml — Agent-2 adds accessibility strings; Agent-1 may reference them
#   2. Individual composable files where Agent-1 and Agent-2 both modify (unlikely — see §12)
#   3. proguard-rules.pro — Agent-3 only; no conflict expected
```

### 4.5 Worktree Cleanup (Phase 5C exit)

```powershell
git worktree remove ..\mapaper-accessibility
git worktree remove ..\mapaper-strings
git worktree remove ..\mapaper-performance
git worktree remove ..\mapaper-security-pii
git worktree prune
git branch -d agent/eng5/phase5-accessibility
git branch -d agent/eng4/phase5-strings
git branch -d agent/eng6/phase5-performance
git branch -d agent/eng3/phase5-security-pii
```

---

## 5. Phase 5 Task Matrix

| Task  | Description                                                          | Agent           | Phase | Depends On             |
| :---- | :------------------------------------------------------------------- | :-------------- | :---- | :--------------------- |
| 5A.01 | Verify MapboxTelemetry v11.24.3 API; update SettingsViewModel.kt     | Kofi (5A)       | 5A    | Phase 4 complete       |
| 5A.02 | Audit and populate `mapboxIconId` for all 350 landmarks.json entries | Kofi (5A)       | 5A    | Phase 4 complete       |
| 5.01  | Accessibility: contentDescriptions + semantics + touch targets       | Agent-1 (5B)    | 5B    | Phase 4 complete       |
| 5.02  | String extraction readiness check (Tomas Dvoracek co-owner)          | Agent-2 (5B)    | 5B    | Phase 4 complete       |
| 5.05  | SR-007 token-handling runbook (CSO co-owner) — document production   | Agent-4 (5B)    | 5B    | Phase 4 complete       |
| 5.07  | Performance profiling baseline on reference device + emulator        | Agent-3 (5B)    | 5B    | Phase 4 complete       |
| 5.08  | APK size verification + R8 config optimisation if over budget        | Agent-3 (5B)    | 5B    | 5.07                   |
| 5.10  | Zero-PII audit: log statements + analytics calls (static + manual)   | Agent-4 (5B)    | 5B    | Phase 4 complete       |
| 5.11  | Final strings.xml completeness: all string keys referenced in code   | Agent-2 (5B)    | 5B    | 5.02                   |
| 5.03  | CTO-09 resolution confirmed + key-index.csv updated                  | Kofi (5C)       | 5C    | 5A.01 (5B merged)      |
| 5.04  | Q-LM-1 resolution confirmed + landmarks.json final state documented  | Kofi (5C)       | 5C    | 5A.02 (5B merged)      |
| 5.06  | SIS: Security Implementation Specification authored + CSO/CTO signed | CSO + CTO (5C)  | 5C    | 5.05, 5.10 merged      |
| 5.09  | End-to-end smoke test pass on ≥ 3 device configs (all R1–R6 flows)   | Eng 5–6 (5C)    | 5C    | All 5B branches merged |
| 5.12  | CTO Dr. Kenji Nakamura internal review memo                          | CTO (5C)        | 5C    | 5.03–5.11 complete     |
| 5.13  | Stage 5 → Stage 6 handoff package preparation                        | Kofi + CTO (5C) | 5C    | 5.12                   |

**Task count by phase:**

- Phase 5A: 2 verification + data tasks (serial, Kofi) — ~2–3 hours
- Phase 5B: 7 feature tasks (parallel swarm, 4 agents) — ~3–4 hours wall clock
- Phase 5C: 6 integration + sign-off tasks (serial, Kofi + CTO) — ~3–4 hours

Total: 15 sub-tasks across 13 official plan items (5.01–5.13).

---

## 6. Module Directory Structure (Post-Phase 5)

New files are marked `[NEW]`. Modified files are marked `[MOD]`.

```
company/project/mapaper/codebase/
├── app/
│   └── src/main/
│       ├── java/io/dev/mapaper/
│       │   └── MainActivity.kt               [MOD] minor: EXTRA_INITIAL_LANDMARK const (if missing)
│       └── build.gradle.kts                  [MOD] R8 + performance config (Agent-3)
│
├── domain/
│   └── src/main/kotlin/io/dev/mapaper/domain/
│       └── (no changes — domain layer stable after Phase 4)
│
├── data/
│   └── src/main/
│       ├── assets/landmarks.json             [MOD] mapboxIconId fields populated (Phase 5A)
│       └── java/io/dev/mapaper/data/         (no other changes)
│
├── presentation/
│   └── src/main/
│       ├── java/io/dev/mapaper/presentation/
│       │   ├── ui/viewmodel/
│       │   │   ├── MapViewModel.kt            [MOD] 5A.01 — telemetry method verified/updated
│       │   │   └── SettingsViewModel.kt       [MOD] 5A.01 — telemetry API method corrected
│       │   ├── ui/component/
│       │   │   ├── fab/MapFabStack.kt         [MOD] 5.01 — semantic roles for FAB buttons
│       │   │   ├── filter/FilterStrip.kt      [MOD] 5.01 — filter chip contentDescriptions
│       │   │   ├── panel/LandmarkPanelSheet.kt[MOD] 5.01 — landmark row contentDescriptions
│       │   │   ├── panel/LandmarkDetailSheet.kt[MOD] 5.01 — detail sheet semantics
│       │   │   ├── panel/SearchSheet.kt       [MOD] 5.01 — search semantics
│       │   │   ├── panel/HistorySheet.kt      [MOD] 5.01 — history row contentDescriptions
│       │   │   ├── settings/SettingsSheet.kt  [MOD] 5.01 — toggle semantics, section CDs
│       │   │   ├── map/LandmarkNameplate.kt   [MOD] 5.01 — details button CD
│       │   │   ├── map/LandmarkBriefCard.kt   [MOD] 5.01 — card + details button CDs
│       │   │   ├── common/MapaperChip.kt      [MOD] 5.01 — chip accessibility state
│       │   │   └── common/MapaperToggle.kt    [MOD] 5.01 — toggle state CD
│       │   ├── ui/screen/
│       │   │   ├── MapScreen.kt               [MOD] 5.01 — NowPill, AttributionChip, ConnectivityOverlay CDs
│       │   │   ├── PreviewCropScreen.kt       [MOD] 5.01 — bitmap image CD, picker CDs
│       │   │   └── onboarding/
│       │   │       ├── WelcomeScreen.kt       [MOD] 5.01 — hero area + CTA CD
│       │   │       ├── FeaturesScreen.kt      [MOD] 5.01 — feature icons CDs
│       │   │       └── PickLandmarkScreen.kt  [MOD] 5.01 — tile CDs
│       │   └── ui/component/tutorial/
│       │       └── TutorialOverlay.kt         [MOD] 5.01 — close/back/next CDs
│       └── res/values/
│           └── strings.xml                   [MOD] 5.11 — accessibility + completeness strings
│
├── proguard-rules.pro                         [MOD] 5.08 — R8 keep rules if needed
│
app/
└── build.gradle.kts                           [MOD] 5.08 — R8 config if APK > 35 MB
│
company/project/mapaper/
└── stage-3-architecture/
    └── security/
        ├── sr-007-token-runbook.md            [NEW] Task 5.05 — signed token-handling runbook
        └── SIS.md                             [NEW] Task 5.06 — Security Implementation Specification
```

---

## 7. File Specifications by Agent

---

### 7A. Phase 5A — Serial Bootstrap (Kofi)

Phase 5A must be fully committed to `company/dev/mapaper` before Phase 5C integration begins.
Phase 5B agents can start immediately from Phase 4 HEAD (they do not depend on 5A output).

#### 7A.1 Task 5.03 — CTO-09: MapboxTelemetry API Verification

Kofi verifies the exact Mapbox Maps SDK 11.24.3 telemetry-disable method by reading the SDK
javadoc or source via the local Gradle cache. The answer from `CLAUDE.md §6` is:

```
mapView.attribution.getMapAttributionDelegate().telemetry().setUserTelemetryRequestState(false)
```

**Verification steps:**

1. Locate the `mapbox-maps-android` dependency in the Gradle cache at:
   `%USERPROFILE%\.gradle\caches\modules-2\files-2.1\com.mapbox.maps\android\11.24.3\`
2. Confirm `setUserTelemetryRequestState(Boolean)` exists on the telemetry interface in the AAR.
3. If confirmed, update `SettingsViewModel.kt` to replace any `TODO()` stub with the verified call:

```kotlin
// In SettingsViewModel.setTelemetryEnabled():
// Replace stub with verified Mapbox Maps SDK 11.24.3 API
fun setTelemetryEnabled(enabled: Boolean) {
    viewModelScope.launch {
        settingsRepository.setTelemetryEnabled(enabled)
        // MapboxTelemetry disable via the attribution delegate (CTO-09 verified)
        // This call is safe to make from any coroutine context — no threading restriction
        mapView?.attribution?.getMapAttributionDelegate()
            ?.telemetry()
            ?.setUserTelemetryRequestState(enabled)
    }
}
```

> **Note:** `SettingsViewModel` currently has no reference to `MapView`. If the telemetry API
> requires a `MapView` reference, the integration must go in `MapViewModel` (which already holds
> the Mapbox map state) or via an `@ApplicationContext`-scoped singleton approach. Kofi resolves
> this architectural question during 5A and documents the resolution in the Phase 5A commit body.

4. Update `key-index.csv` if the method name differs from the TSD assumption.
5. Commit: `[MAPAPER] fix(phase-5a): resolve CTO-09 — verify MapboxTelemetry SDK 11.24.3 API`

#### 7A.2 Task 5.04 — Q-LM-1: `mapboxIconId` Audit + Population

Kofi audits all 350 entries in `app/src/main/assets/landmarks.json` for the `mapboxIconId` field.
Per ADR-004 (locked schema) and CLAUDE.md §6, `mapboxIconId` must be `String = ""` (non-null);
`null` is **not** valid.

**Audit strategy:**

1. Check the Mapbox Standard style for available POI landmark icon IDs using the
   `StandardLandmarkIconsFeature` interface in the SDK. The format is a string ID from the
   Mapbox style spec (e.g., `"airport"`, `"train-station"`, `"monument"`).
2. For each of the 350 entries:
   - Transportation/airport entries: map to `"airport"` or Mapbox's airport icon ID.
   - Transportation/train station entries: map to `"train-station"` or equivalent.
   - Country landmarks: cross-reference against Mapbox's POI icon catalogue; use the closest
     available icon or leave as `""` (empty string) if no match exists.
3. Produce a brief audit report comment in the Phase 5A commit body documenting:
   - How many entries received a non-empty `mapboxIconId`
   - How many remain `""` and why (no matching Mapbox POI icon)
4. Commit: `[MAPAPER] feat(phase-5a): resolve Q-LM-1 — populate mapboxIconId for 350 landmarks`

> **Scope boundary:** Kofi does NOT redesign the data schema (ADR-004 locked). The `mapboxIconId`
> values are informational hints for optional map pin display; empty strings are a valid final
> state per the locked schema. Q-LM-1 closes when the audit is complete and the result is
> documented — not when every entry has a non-empty icon ID.

---

### 7B. Agent-1 — Accessibility (Task 5.01)

**Worktree:** `agent/eng5/phase5-accessibility`
**Branch base:** `company/dev/mapaper` (Phase 4 HEAD)

Task 5.01 adds `contentDescription`, `Semantics` modifiers, and `Role` annotations to every
interactive Compose element in the `:presentation` module. The goal is full WCAG 2.1 AA compliance
(PRD R2 AC-9, R4 AC-4, CTO-03, Stage 4 IMPLEMENTATION-PLAN §Phase 5 Task 5.01).

#### Accessibility Standards Applied

| Standard          | Requirement                                                                |
| :---------------- | :------------------------------------------------------------------------- |
| WCAG 2.1 AA 1.1.1 | All non-text content has a text alternative                                |
| WCAG 2.1 AA 4.1.2 | All UI components have name, role, value exposed to accessibility services |
| WCAG 2.1 AA 2.5.5 | All touch targets ≥ 48 × 48 dp                                             |
| PRD R2 AC-9       | Landmark rows: `contentDescription = "{name_en}, {country}"`               |
| PRD R4 AC-4       | Filter chips: `contentDescription` on each chip                            |

#### 7B.1 `FilterStrip.kt` — [MOD]

For each of the 14 filter chips in the `LazyRow`, add `contentDescription` using a string resource
that describes the filter and its active state. The `MapaperChip` composable in this file accepts
a `modifier` parameter — pass the semantics there.

The content description format (using the existing filter label strings and new accessibility
strings to be added by Agent-2):

```kotlin
// Each MapaperChip call in FilterStrip — add contentDescription
MapaperChip(
    label = filterLabel,
    active = isActive,
    modifier = Modifier.semantics {
        contentDescription = if (isActive) {
            context.getString(R.string.filter_chip_active_description, filterLabel)
        } else {
            context.getString(R.string.filter_chip_description, filterLabel)
        }
        stateDescription = if (isActive) {
            context.getString(R.string.filter_chip_state_selected)
        } else {
            context.getString(R.string.filter_chip_state_unselected)
        }
    },
    // ... existing params
)
```

New string keys Agent-1 needs from Agent-2 (must be added to strings.xml first, or Agent-1 adds them
directly and Agent-2 removes duplicates during integration — see §12 Risk Register):

- `filter_chip_description` — format: "Apply %1$s filter"
- `filter_chip_active_description` — format: "Apply %1$s filter, currently active"
- `filter_chip_state_selected` — "Selected"
- `filter_chip_state_unselected` — "Not selected"

#### 7B.2 `LandmarkPanelSheet.kt` — [MOD]

Each landmark row `LazyColumn` item must expose `contentDescription = "{name_en}, {country}"` per
PRD R2 AC-9. The `Landmark` model carries both `name_en` and `country` (ISO code). Use
`LandmarkVisuals.countryDisplayName(country)` for the full country name:

```kotlin
// On each landmark row item modifier:
.semantics {
    contentDescription = "${landmark.name_en}, ${countryDisplayName(landmark.country)}"
}
```

For section headers (Featured, Country Landmarks, Transportation Hubs), add:

```kotlin
.semantics(mergeDescendants = true) {
    heading()
}
```

#### 7B.3 `MapFabStack.kt` — [MOD]

The FAB buttons already have `contentDescription` strings from Phase 3 (`map_fab_*_description`).
Agent-1 verifies:

1. All 5 FAB buttons use `stringResource(R.string.map_fab_*_description)` — not hardcoded.
2. The `PeekPill` has `contentDescription = stringResource(R.string.map_fab_peek_description)`.
3. All FAB buttons have `Modifier.size(56.dp)` or larger (the `large` FAB variant is 96dp total
   size but the touchable area — `IconButton` within — must be ≥ 48dp). The existing `large` FAB
   variant meets this requirement; verify no custom sizing reduces it.
4. Add `Role.Button` semantic to any `clickable` modifier that is not already a `Button`:

```kotlin
.semantics { role = Role.Button }
```

#### 7B.4 `SettingsSheet.kt` — [MOD]

For each `MapaperToggle` instance:

```kotlin
// Add semantics for toggle state — "On" / "Off" + label
Modifier.semantics {
    contentDescription = if (isChecked) {
        "${stringResource(labelResId)}, ${stringResource(R.string.accessibility_state_on)}"
    } else {
        "${stringResource(labelResId)}, ${stringResource(R.string.accessibility_state_off)}"
    }
    role = Role.Switch
    toggleableState = if (isChecked) ToggleableState.On else ToggleableState.Off
}
```

For the Mapbox Privacy Policy link row, add `Role.Button` + `contentDescription`.
For the "Replay Tutorial" list item row, add `contentDescription = stringResource(R.string.settings_replay_tutorial_label)` + `Role.Button`.

#### 7B.5 `LandmarkDetailSheet.kt`, `SearchSheet.kt`, `HistorySheet.kt` — [MOD]

For each sheet's `SheetCloseButton` (the circular ✕ at top-right):

```kotlin
// Verify existing close button CD; add if missing:
contentDescription = stringResource(R.string.accessibility_close_sheet)
```

For each `HistorySheet` landmark row (tappable): add `contentDescription = "${entry.name_en}, ${entry.country}"` + `Role.Button`.

For `SearchSheet` results rows: add `contentDescription = "${landmark.name_en}, ${landmark.country}"`.

#### 7B.6 `PreviewCropScreen.kt` — [MOD]

The full-screen `Image` composable showing the captured bitmap:

```kotlin
Image(
    bitmap = bitmap.asImageBitmap(),
    contentDescription = stringResource(R.string.save_preview_bitmap_description),
    // ... existing params
)
```

The `WallpaperTargetPicker` chips:

```kotlin
// Each FilterChip in WallpaperTargetPicker:
FilterChip(
    selected = selected == target,
    label = { Text(label) },
    contentDescription = if (selected == target) {
        "$label, ${stringResource(R.string.accessibility_state_selected)}"
    } else {
        label
    },
    // ...
)
```

#### 7B.7 `TutorialOverlay.kt` — [MOD]

Verify the ✕ close button has `contentDescription = stringResource(R.string.tutorial_close_cd)` —
this already exists in strings.xml (Phase 4). Verify "Back", "Next", and "Got it! ✓" buttons have
their text via `stringResource` (already done in Phase 4). Add to the `Card`:

```kotlin
Modifier.semantics { contentDescription = stringResource(R.string.tutorial_overlay_description) }
```

#### 7B.8 `WelcomeScreen.kt`, `FeaturesScreen.kt`, `PickLandmarkScreen.kt` — [MOD]

For `WelcomeScreen`: the wordmark "MAPAPER" `Text` is decorative; add `invisibleToUser()` or
provide a meaningful description for the gradient hero area:

```kotlin
// Hero gradient area
Box(modifier = Modifier.semantics { contentDescription = stringResource(R.string.onboarding_welcome_hero_cd) })
```

For `PickLandmarkScreen`: each tile in the `LazyVerticalGrid` needs:

```kotlin
Modifier.semantics {
    contentDescription = "${landmark.name_en}, ${countryDisplayName(landmark.country)}, " +
        if (selectedLandmarkId == landmark.id) stringResource(R.string.accessibility_state_selected)
        else stringResource(R.string.accessibility_state_unselected)
    role = Role.Button
}
```

---

### 7C. Agent-2 — String Completeness (Tasks 5.02 + 5.11)

**Worktree:** `agent/eng4/phase5-strings`
**Branch base:** `company/dev/mapaper` (Phase 4 HEAD)

Agent-2 owns Tasks 5.02 (String Extraction Readiness Check) and 5.11 (Final strings.xml
completeness). Tomas Dvoracek (CTO-L team) is the co-owner for sign-off; Agent-2 does the
technical work.

#### 7C.1 Task 5.02 — String Extraction Readiness Check

**Hardcoded-string audit procedure:**

1. Run the `HardcodedText` lint rule against the entire `:presentation` module:

```powershell
# From the codebase root
.\gradlew :presentation:lintDebug
```

2. Review the lint HTML output at `presentation/build/reports/lint-results-debug.html`.
3. For each `HardcodedText` violation found, locate the composable file and extract the string
   into `strings.xml` using the ADR-005 dot-notation key taxonomy.
4. Produce a one-page **String Extraction Readiness Report** (`sr-005-string-readiness.md`) in
   `stage-3-architecture/security/` documenting:
   - Total string keys in `strings.xml` post-Phase 5 (count)
   - Any violations found and resolved
   - Zero-violation confirmation (or blocking issues)
   - Sign-off: Android Eng 4 + Tomas Dvoracek

#### 7C.2 Task 5.11 — Final strings.xml Completeness

Add all accessibility content description strings required by Agent-1 (§7B). These are the new
keys Agent-2 must add to `strings.xml` before Agent-1's composable changes can compile:

```xml
<!-- Accessibility — Filter strip -->
<!-- format: "Apply %1$s filter" — %1$s is the filter display name -->
<string name="filter_chip_description">Apply %1$s filter</string>
<!-- format: "Apply %1$s filter, currently active" -->
<string name="filter_chip_active_description">Apply %1$s filter, currently active</string>
<string name="filter_chip_state_selected">Selected</string>
<string name="filter_chip_state_unselected">Not selected</string>

<!-- Accessibility — Settings toggles -->
<string name="accessibility_state_on">On</string>
<string name="accessibility_state_off">Off</string>
<string name="accessibility_state_selected">Selected</string>
<string name="accessibility_state_unselected">Not selected</string>

<!-- Accessibility — Landmark rows (used in LandmarkPanelSheet, HistorySheet, SearchSheet) -->
<!-- format: "%1$s, %2$s" — %1$s name_en, %2$s country display name -->
<string name="landmark_row_description">%1$s, %2$s</string>

<!-- Accessibility — Sheets close button -->
<string name="accessibility_close_sheet">Close</string>

<!-- Accessibility — Save flow -->
<!-- Bitmap preview description in PreviewCropScreen -->
<string name="save_preview_bitmap_description">Map wallpaper preview</string>

<!-- Accessibility — Tutorial overlay -->
<string name="tutorial_overlay_description">Tutorial overlay</string>

<!-- Accessibility — Onboarding -->
<string name="onboarding_welcome_hero_cd">MAPAPER hero banner</string>

<!-- Accessibility — MapaperToggle role description -->
<string name="accessibility_toggle_role">toggle</string>

<!-- Accessibility — NowPill (map current light preset indicator) -->
<string name="map_now_pill_description">Current lighting preset: %1$s</string>

<!-- Accessibility — AttributionChip -->
<string name="map_attribution_chip_description">Map attribution: Mapbox and OpenStreetMap</string>

<!-- Accessibility — LandmarkBriefCard "Details ›" button -->
<string name="map_brief_details_button_cd">View landmark details</string>

<!-- Accessibility — Landmark nameplate "ⓘ Details" button -->
<string name="map_nameplate_details_button_cd">View landmark details</string>
```

Agent-2 must also verify that `settings_version_value` (currently `"1.0.0"` in strings.xml)
is properly extracted — it already is in Phase 3 strings.xml but must be confirmed as not
hardcoded anywhere else.

#### 7C.3 Merge Conflict Protocol (Agent-2 ↔ Agent-1)

Agent-2's `strings.xml` changes must be merged **before** Agent-1's composable changes. The
integration order in §4.4 merges Agent-3 and Agent-4 first (no strings.xml conflict), then Agent-2
(strings.xml additions), then Agent-1 (uses those new string references). This prevents any
unresolved reference compile errors at merge time.

---

### 7D. Agent-3 — Performance + APK (Tasks 5.07 + 5.08)

**Worktree:** `agent/eng6/phase5-performance`
**Branch base:** `company/dev/mapaper` (Phase 4 HEAD)

#### 7D.1 Task 5.07 — Performance Profiling

Agent-3 profiles the debug build on the Pixel Fold AVD to establish baselines and identify
any blocking performance regressions. Target benchmarks (Stage 4 IMPLEMENTATION-PLAN §Phase 5):

| Metric                      | Target   | Measurement Method                                          |
| :-------------------------- | :------- | :---------------------------------------------------------- |
| Cold start time             | ≤ 2.5 s  | `am start -W io.dev.mapaper` — `TotalTime` reading × 5 runs |
| Sustained FPS (map render)  | ≥ 55 FPS | Android GPU Inspector or Logcat frame time in Choreographer |
| Filter switch FPS           | ≥ 45 FPS | Time `setActiveFilter` → next rendered frame                |
| Battery (10 min idle)       | ≤ 2%     | Battery Historian baseline (or estimate from profiler)      |
| Network per landmark switch | ≤ 500 KB | Android Profiler network tab                                |

**Profiling procedure:**

1. Run `assembleDebug` with `isDebuggable = true` (debug build).
2. Launch app on Pixel Fold AVD (emulator — actual device metrics will vary but emulator
   establishes relative baseline).
3. Record `am start` TotalTime across 5 cold-start runs; take the median.
4. Navigate through 5 landmark switches; record Choreographer frame times.
5. Apply 5 different filters in sequence; verify no dropped frames > 50 ms.
6. Produce a **Performance Benchmark Report** (`perf-benchmark-report.md`) in
   `stage-5-development/phase-5-integration-polish/` documenting all measured values.

**If cold start exceeds 2.5 s**, investigate:

- `MapaperApplication.onCreate()` — ensure Hilt + Mapbox init are not blocking the main thread
- Consider `AppStartup` library (but check ADR-002 first — any new library needs CTO sign-off)
- Deferred initialisation of `FilterShaderCache` (compile-at-init) — profile its impact

Agent-3 must **not** add new dependencies without a new ADR (Technology Decision Lock is active).
Configuration-level fixes (R8 rules, lazy init) are within scope.

#### 7D.2 Task 5.08 — APK Size Verification

1. Build the release APK:

```powershell
# Must have local.properties populated with MAPBOX_PUBLIC_TOKEN
.\gradlew :app:assembleRelease
```

2. Measure the APK size:

```powershell
(Get-Item "app\build\outputs\apk\release\app-release.apk").Length / 1MB
```

3. If APK ≤ 35 MB: record the result in the Benchmark Report. No code changes needed.
4. If APK > 35 MB: identify blocker:
   - Check `proguard-rules.pro` — are any overly broad `-keep` rules preventing R8 shrinking?
   - Check `libs.versions.toml` — are all declared dependencies actually used?
   - Check `presentation/src/main/res/` — are any large unused drawables included?
   - Use `./gradlew :app:analyzeReleaseBundle` to identify the largest contributors.
5. Apply targeted fixes to `proguard-rules.pro` and/or `app/build.gradle.kts`. Document any
   changes in the commit body.

**R8 full-mode configuration verification** (ADR-006):

Confirm `app/build.gradle.kts` contains:

```kotlin
release {
    isMinifyEnabled = true
    isShrinkResources = true
    proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
}
```

If the existing `proguard-rules.pro` has placeholder content from Phase 1, Agent-3 should review
it for correctness and add any missing keep rules for Mapbox, Hilt, Kotlinx Serialization,
and Compose Runtime (these are commonly needed).

---

### 7E. Agent-4 — Security + PII (Tasks 5.05 + 5.10)

**Worktree:** `agent/eng3/phase5-security-pii`
**Branch base:** `company/dev/mapaper` (Phase 4 HEAD)

#### 7E.1 Task 5.05 — SR-007 Token-Handling Runbook

Agent-4 upgrades the existing draft at `stage-3-architecture/security/sr-007-token-policy.md`
into a full **token-handling runbook** suitable for CSO Dr. Sarah Chen's signature.

The runbook must cover (per SRD SR-007 requirement):

1. **Token inventory:** All Mapbox tokens in use (`MAPBOX_PUBLIC_TOKEN`, `MAPBOX_SECRET_TOKEN`),
   their storage location (`local.properties`, `BuildConfig`), rotation owners, and expiry policy.
2. **Token rotation procedure:** Step-by-step for regenerating and deploying new tokens:
   - Generate new token at `account.mapbox.com`
   - Update `local.properties` on all developer machines
   - Rebuild and redeploy APK (Stage 5 → CI pipeline)
   - Revoke the old token via Mapbox dashboard
3. **Incident response — token exposure:** Steps if a token is committed to git or otherwise exposed:
   - Immediate: revoke token at `account.mapbox.com`
   - Emergency build with new token
   - Git history purge if the token entered the repo (requires Force Push — User approval required)
   - Incident report to CSO + CTO within 4 hours
4. **Pre-commit hook verification:** Confirm the hook at `scripts/pre-commit` blocks `pk.eyJ` and
   `sk.eyJ` patterns. Include a test case: create a file containing a dummy token, stage it, and
   verify the hook rejects the commit.
5. **CI gate verification:** Confirm `security-scan.yml` includes the token-pattern SAST scan.

**Output:** `stage-3-architecture/security/sr-007-token-runbook.md` — a new file replacing or
supplementing the existing draft. The runbook is marked `DRAFT` until CSO Dr. Sarah Chen
provides a signature block in Phase 5C.

#### 7E.2 Task 5.10 — Zero-PII Audit

Agent-4 performs a static + manual audit to confirm no Personally Identifiable Information is
captured, stored, or transmitted (NFR-PRIV-01, SRD SR-015).

**PII audit checklist:**

| Check                                             | Method                                                                                      |
| :------------------------------------------------ | :------------------------------------------------------------------------------------------ |
| No `Log.d/Log.i/Log.e` calls containing user data | Grep all Kotlin source files for `Log.` + visual review                                     |
| No analytics events with user identifiers         | Confirm no Firebase/Amplitude/Mixpanel SDK added (ADR-004 allows none)                      |
| Mapbox telemetry default state                    | `SettingsRepositoryImpl` — confirm telemetry defaults to `false`                            |
| `landmarks.json` — no user-generated content      | Bundled asset — user does not modify this; confirmed                                        |
| DataStore preferences — no PII keys               | Audit `DataModule.kt` key constants: `FILTER`, `SETTINGS_*`, etc.                           |
| No `Crashlytics` or remote error reporting        | Confirm no Firebase BOM in `libs.versions.toml`                                             |
| No location data captured                         | Confirm `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` absent from `AndroidManifest.xml` |

**Audit output:** Agent-4 writes a brief **Zero-PII Audit Report** as a comment in the commit body
(not a separate file). If any PII-logging `Log.*` calls are found, Agent-4 removes them in the
same commit. The commit body lists each finding and its resolution (or "No PII found" if clean).

---

## 8. Integration Protocol (Phase 5C)

### 8.1 Phase 5C Sequence

Phase 5C begins when all four Phase 5B branches are ready to merge. Kofi performs the merge
sequence, resolves conflicts, and then:

1. Runs `./gradlew :presentation:testDebugUnitTest :domain:test :app:assembleDebug`
2. Confirms zero test failures and zero compilation errors
3. Performs the end-to-end smoke test (Task 5.09)
4. Produces the final design fidelity confirmation memo

### 8.2 Task 5.09 — End-to-End Smoke Test

All six R1–R6 flows from the PRD must be executed on at least three device configurations:

| Flow | PRD Requirement      | Test Scenario                                                                  |
| :--- | :------------------- | :----------------------------------------------------------------------------- |
| R1   | Time-of-day lighting | Launch app; verify `lightPreset` matches current hour; wait 1 min; no crash    |
| R2   | Landmark panel       | Open panel; scroll to 3 countries; tap landmark; map navigates; row CD audible |
| R3   | Camera params        | Navigate to 5 landmarks; verify flyTo animation ≤ 2 s each                     |
| R4   | Filter strip         | Apply all 14 filters in sequence; map updates; no FPS drop below 45            |
| R5   | Settings             | Open Settings; toggle telemetry off/on; version correct; replay tutorial       |
| R6   | Save+Set flow        | Tap Save FAB; PreviewCropScreen; target HOME; confirm; wallpaper changes       |

**Device configurations for smoke test:**

| Config   | Device / AVD                         | Why Included                         |
| :------- | :----------------------------------- | :----------------------------------- |
| Config 1 | Pixel Fold AVD (≥840dp inner screen) | Foldable / expanded layout path      |
| Config 2 | Pixel 7 AVD (411dp compact)          | Standard phone / compact layout path |
| Config 3 | API 33 emulator (minSdk baseline)    | Minimum supported API level          |

### 8.3 Task 5.12 — CTO Internal Review Memo

CTO Dr. Kenji Nakamura reviews the complete Phase 5 diff (or the full Stage 5 diff since Phase 1)
against the Stage 3 UML package to confirm architectural compliance:

- Confirm all four modules (`:app`, `:domain`, `:data`, `:presentation`) maintain clean
  dependency direction per ADR-002 (`:domain` ← `:data` ← `:presentation` ← `:app`)
- Confirm no ADR violations introduced across Phases 1–5
- Confirm `FLAG_SECURE` applied only on `PreviewCropScreen` (ADR-007)
- Confirm `kapt(...)` absent from all `build.gradle.kts` files (KSP only — ADR-002 footnote)
- Confirm zero `WRITE_EXTERNAL_STORAGE` permission requests (ADR-007, scoped storage)

**Output:** `stage-5-development/phase-5-integration-polish/CTO-REVIEW-MEMO.md` —
authored and signed by CTO Dr. Kenji Nakamura.

### 8.4 Task 5.06 — Security Implementation Specification (SIS)

The SIS consolidates all security-relevant decisions, implementations, and verifications from
Phases 1–5 into a single document signed by CSO Dr. Sarah Chen (primary) and CTO Dr. Kenji
Nakamura (countersignature). Produced in Phase 5C after SR-007 runbook is merged.

**SIS sections:**

1. Security architecture summary (references ADR-006 through ADR-009)
2. Token management status (CTO-09 resolved, SR-007 runbook location)
3. Storage security (ADR-007 DataStore sandbox, `FLAG_SECURE`, MediaStore scoped write)
4. Network security (ADR-009 TLS, Network Security Config, HTTPS-only)
5. Telemetry and privacy (SR-015 opt-out default, NFR-PRIV-01 zero-PII audit result)
6. OWASP MASVS-L1 requirements status (map each to implementation)
7. Open items and tracking (any items deferred to Stage 6+)
8. CSO signature + CTO countersignature

**Output:** `stage-3-architecture/security/SIS.md`

### 8.5 Task 5.13 — Stage 5 → Stage 6 Handoff Package

Kofi and CTO update all three monitoring files and notify stakeholders:

```
Files to update:
  monitoring/progress.md      — Stage 5 marked COMPLETE; Stage 6 entry imminent
  monitoring/sessions/session-20260611-<TIME>.md — this session log
  monitoring/checkpoints/stage5-complete.json    — all Phase 5 gates recorded
```

**Checkpoint JSON schema (as established in Phase 1):**

```json
{
  "project": "MAPAPER",
  "stage": 5,
  "phase": 5,
  "status": "COMPLETE",
  "completedAt": "<ISO 8601 timestamp>",
  "exitGates": {
    "accessibility": "PASS",
    "stringCompleteness": "PASS",
    "zeroPII": "PASS",
    "performance": "PASS",
    "apkSize": "PASS",
    "smokeTest": "PASS",
    "ctoReviewMemo": "SIGNED",
    "sr007Runbook": "SIGNED",
    "sis": "SIGNED",
    "cto09": "RESOLVED",
    "qlm1": "RESOLVED"
  },
  "headCommit": "<SHA>",
  "nextStage": 6,
  "notifications": [
    "Marcus Andersson (VP Mobile)",
    "Priscilla Oduya (Test Lead)"
  ]
}
```

**Stakeholders to notify:**

- Marcus Andersson (VP Mobile) — Stage 6 coordinator
- Priscilla Oduya (Test Lead) — Stage 7 automated testing begins immediately after Stage 6 gate

---

## 9. Interface and Dependency Contract Table

Phase 5 introduces no new interfaces or API contracts. All changes are additive modifications to
existing composables (accessibility semantics), string resources (new keys), build configuration
(R8/APK), and document production.

| Component            | Change Type | Impact                                              | Backwards Compatible?                        |
| :------------------- | :---------- | :-------------------------------------------------- | :------------------------------------------- |
| `FilterStrip.kt`     | Additive    | New `Modifier.semantics` on each chip               | Yes — semantics do not change behaviour      |
| `LandmarkPanelSheet` | Additive    | New `contentDescription` on rows + section headings | Yes                                          |
| `strings.xml`        | Additive    | ~20 new accessibility string keys                   | Yes — new keys only                          |
| `landmarks.json`     | In-place    | `mapboxIconId` fields populated (were `""`)         | Yes — same schema, just filling empty values |
| `SettingsViewModel`  | Fix         | Telemetry method corrected per CTO-09               | Yes — functional fix                         |
| `proguard-rules.pro` | Config      | R8 keep rules verified/expanded                     | Yes — R8 is release-only                     |
| Security documents   | New         | `sr-007-token-runbook.md` + `SIS.md`                | N/A — documents                              |

No new Gradle dependencies are added in Phase 5. The Technology Decision Lock remains intact.

---

## 10. Phase 5 Exit Gate Criteria

All criteria must be met before Stage 5 is declared COMPLETE and Stage 6 entry is unlocked.

| ID   | Gate Criterion                                                                           | Verified By            |
| :--- | :--------------------------------------------------------------------------------------- | :--------------------- |
| A-01 | All interactive Compose elements have non-empty `contentDescription` (Compose Semantics) | TalkBack + code review |
| A-02 | All landmark rows: `contentDescription = "{name_en}, {country}"` format (PRD R2 AC-9)    | Code review            |
| A-03 | All filter chips: `contentDescription` present (PRD R4 AC-4)                             | Code review            |
| A-04 | All toggle controls: `Role.Switch` + state description present                           | Code review            |
| A-05 | All touch targets ≥ 48dp (primary FABs, chips, rows)                                     | Manual audit           |
| S-01 | `HardcodedText` lint passes with zero violations (ADR-005)                               | `lintDebug` output     |
| S-02 | Zero PII found in Logcat / source audit (NFR-PRIV-01)                                    | Eng 3 audit report     |
| S-03 | SR-007 token runbook authored and CSO-signed                                             | Signed document        |
| S-04 | Security Implementation Specification (SIS) CSO-signed + CTO-countersigned               | Signed document        |
| P-01 | Cold start ≤ 2.5 s (median of 5 runs on Pixel Fold AVD)                                  | Benchmark report       |
| P-02 | Sustained FPS ≥ 55 on map render; filter switch ≥ 45 FPS                                 | Benchmark report       |
| P-03 | Release APK ≤ 35 MB                                                                      | APK size report        |
| Q-01 | `./gradlew :app:assembleDebug` exits 0; zero errors, zero warnings                       | CI / local build       |
| Q-02 | All 34 `:presentation` unit tests pass; all 24 `:domain` unit tests pass                 | Test runner output     |
| Q-03 | End-to-end smoke test: all R1–R6 flows pass on ≥ 3 device configs                        | Kofi smoke test log    |
| Q-04 | CTO-09 resolved: MapboxTelemetry method verified + `SettingsViewModel` wired correctly   | Kofi verification note |
| Q-05 | Q-LM-1 resolved: `mapboxIconId` audit complete; landmarks.json final state documented    | Kofi audit note        |
| D-01 | Final IDS fidelity verification: all screens match IDS v1.1 + prototype.md               | Kofi fidelity report   |
| D-02 | CTO Dr. Kenji Nakamura review memo produced and signed                                   | CTO-REVIEW-MEMO.md     |
| D-03 | Monitoring documents updated (`progress.md`, `session-log.md`, `checkpoint.json`)        | Monitoring system      |
| D-04 | VP Mobile (Marcus Andersson) + Test Lead (Priscilla Oduya) notified                      | Direct notification    |

---

## 11. Monitoring Update Plan

Per `AGENTS.md §8.4` and the MAPAPER monitoring spec, all three monitoring files must be updated
at Phase 5 completion (and at session boundaries during Phase 5 execution).

| Event                    | File                      | Update                                              |
| :----------------------- | :------------------------ | :-------------------------------------------------- |
| Phase 5A commit complete | `monitoring/progress.md`  | Mark 5A tasks ✅; update Current State              |
| Phase 5B merge complete  | `monitoring/progress.md`  | Mark all 5B tasks ✅; note any build issues         |
| Phase 5C all gates met   | `monitoring/progress.md`  | Stage 5 → COMPLETE; Stage 6 entry status updated    |
| Each session boundary    | `monitoring/sessions/`    | `session-20260611-<HHMMSS>.md` authored per session |
| Phase 5 exit gate passed | `monitoring/checkpoints/` | `stage5-complete.json` written per §8.5 schema      |

---

## 12. Risk Register — Phase 5 Specific

| ID    | Risk                                                                                       | Likelihood | Impact | Mitigation                                                                                                                                                                                                           | Owner          |
| :---- | :----------------------------------------------------------------------------------------- | :--------- | :----- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :------------- |
| R5-01 | Agent-1 and Agent-2 both modify composable files (accessibility strings)                   | Medium     | Low    | Merge order: Agent-2 first (strings.xml additions), then Agent-1. At merge time, Agent-1's `stringResource(R.string.filter_chip_description)` calls will resolve cleanly.                                            | Kofi (5C)      |
| R5-02 | `SettingsViewModel` telemetry method requires `MapView` reference — architectural mismatch | Medium     | Medium | Phase 5A resolves this. If MapView is required, Kofi routes the telemetry call through `MapViewModel` (which already holds the Mapbox state), passing the resolved method to `SettingsViewModel` via a shared event. | Kofi (5A)      |
| R5-03 | Release APK exceeds 35 MB due to Mapbox tile sources or Compose runtime                    | Low        | Medium | Agent-3 measures APK size and applies targeted R8 rules. If APK > 35 MB after R8 optimisation, escalate to CTO for a bundle/APK-splits decision (no ADR needed for build config).                                    | Agent-3/CTO    |
| R5-04 | Performance cold-start > 2.5 s on AVD due to Hilt component init + AGSL shader compile     | Medium     | Medium | Phase 5A checks if AGSL compile happens synchronously on UI thread. If so, Kofi can move shader compile to `Dispatchers.Default` via `LaunchedEffect` (no ADR needed — implementation detail).                       | Kofi + Agent-3 |
| R5-05 | SIS not signed before Stage 5 exit (CSO availability)                                      | Low        | High   | CSO Dr. Sarah Chen is co-owner of Task 5.06. This plan must be reviewed and her sign-off timeline confirmed before Phase 5 coding begins. Stage 5 cannot close without SIS.                                          | CSO            |
| R5-06 | ADR-004-addendum-01 (6 extended Landmark fields) still UNSIGNED                            | Low        | Medium | This addendum documents backward-compatible fields already in production code. It is not a hard gate for Stage 6 but should be formally signed by CIO + CTO before Stage 6 review begins.                            | CIO + CTO      |
| R5-07 | `mapboxIconId` values unavailable for most country landmarks (Q-LM-1)                      | High       | Low    | Q-LM-1 priority is "close the open item," not "fill every field." Per ADR-004 the fallback is `""` (empty string). The audit report documents the closure. No blocking impact on user experience.                    | Kofi (5A)      |

---

_Produced by CTO Dr. Kenji Nakamura · Android Chapter Lead Kofi Asante-Mensah_
_Stage 5 Phase 5 — MAPAPER v1.0 · 2026-06-11_
_Status: SUBMITTED FOR CEO (Peter Chen) + PARTY A GATE APPROVAL_
_Next stage after Phase 5: Stage 6 — Arch. & Conformance Review (CTO + full panel)_

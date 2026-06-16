# MAPAPER — Stage 8 Integrity Verification Implementation Plan

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)  
**Stage:** 8 — Integrity Verification  
**Document:** STAGE-8-IMPLEMENTATION-PLAN.md v1.1  
**Author:** CTO Dr. Kenji Nakamura (convener) · assisted by Claude Code Executor (Type B Agent)  
**Date:** 2026-06-16  
**Status:** APPROVED — CEO (Peter Chen) + Client (Party A) approved 2026-06-16 · EXECUTION IN PROGRESS  
**Branch:** `company/dev/mapaper`  
**Entry Commit:** `aac69be` (Stage 7 gate commit — 169/169 tests PASS)

---

## 1. Purpose and Scope

Stage 8 — Integrity Verification is the **anti-trim gate**. It confirms that the remediation
activities performed during Stage 7 — Automated Testing did **not** silently remove, disable, or
weaken any product feature, design specification, architecture standard, or security control in
order to achieve a passing test suite.

This plan defines the full execution approach: review panel composition, multi-agent FORK_JOIN
swarm topology, git worktree isolation strategy, per-domain verification checklists, deliverable
templates, exit gate criteria, and monitoring obligations.

> **Pipeline authority:** `company/pipeline/mobile-development/pipeline.md` §Stage 8  
> **Template:** `company/pipeline/mobile-development/templates/stage-8-integrity/INTEGRITY-SIGNOFF.md`  
> **CC-00 engineering principles:** `core-component-00/` — applied in the multi-agent harness,
> context scoping, and handoff protocol designed into this plan.

---

## 2. Entry State

| Item                     | Value                                                                                             |
| :----------------------- | :------------------------------------------------------------------------------------------------ |
| HEAD commit              | `aac69be` on `company/dev/mapaper`                                                                |
| Phase 7D fix commit      | `1a28dac`                                                                                         |
| Total tests passing      | 169 / 169 (139 JVM unit + 30 instrumented)                                                        |
| Open defects             | **0** — ARCH-P3-002 RESOLVED (unreferenced fonts deleted)                                         |
| Technology Decision Lock | **ACTIVE** since Stage 3 gate approval 2026-06-06 (ADR-001 – ADR-009 + TSD v1.0)                  |
| Stage 6 gate close date  | 2026-06-15 (5/5 C-suite signed)                                                                   |
| Stage 6 baseline HEAD    | `e48f1cd` (approximate; exact ref in `stage-6-code-review/checkpoints/stage6-gate-approved.json`) |
| Stage 7 defects resolved | ARCH-P3-002 only (P3 — font file deletion, pre-approved by user)                                  |
| Debug APK                | `assembleDebug` BUILD SUCCESSFUL at `1a28dac`                                                     |

---

## 3. Stage 7 Change Delta — What Must Be Verified

Stage 7 made **minimal production code changes**. The following table enumerates every change that
touched non-test files, which is the precise scope of the Stage 8 anti-trim review:

| #   | File(s) Changed                                         | Change Type                       | Anti-Trim Risk                                                                              | Verification Action                                                                 |
| :-- | :------------------------------------------------------ | :-------------------------------- | :------------------------------------------------------------------------------------------ | :---------------------------------------------------------------------------------- |
| D1  | 7 Compose UI files (testTag additions)                  | Production — semantics-only       | Low — `Modifier.semantics { testTag = "..." }` does not alter rendering, state, or behavior | Confirm each `testTag` modifier is a pure semantics addition with no side-effects   |
| D2  | `google_product_sans.ttf` — DELETED                     | Resource — unreferenced font      | None — file was unused (ARCH-P3-002); no code referenced it                                 | Confirm no `@Font` or `font/` resource reference pointed to this file               |
| D3  | `google_sans_display_regular.ttf` — DELETED             | Resource — unreferenced font      | None — same as D2                                                                           | Same as D2                                                                          |
| D4  | `libs.versions.toml` — F1 fix                           | Build — version alias addition    | None — `androidTestImplementation` scope only, no runtime impact                            | Confirm alias is test-scoped                                                        |
| D5  | `presentation/build.gradle.kts` — F2 fix                | Build — androidTestImplementation | None — test classpath only                                                                  | Confirm `androidTestImplementation(libs.material)` not promoted to `implementation` |
| D6  | `app/build.gradle.kts` — F3 fix                         | Build — androidTestImplementation | None — test classpath only                                                                  | Same as D5                                                                          |
| D7  | `data/build.gradle.kts` — F4 fix                        | Build — androidTestImplementation | None — test classpath only                                                                  | Same as D5                                                                          |
| D8  | `presentation/src/androidTest/AndroidManifest.xml` — F5 | Test infra — new file             | None — lives in `androidTest/` directory, not merged into release APK                       | Confirm file path; release build excludes androidTest sources                       |

**Conclusion:** No production logic was modified in Stage 7. The anti-trim risk surface is
the 7 `testTag` additions (D1) and the 2 font deletions (D2–D3). All other changes are
test infrastructure only.

---

## 4. Stage 6 Baseline Reference

This is the snapshot against which all Stage 8 integrity checks are measured.

| Metric                      | Stage 6 Value                                                                                                                                         |
| :-------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------- |
| Total PRD requirements      | 71 (RTM v1 — REQ-001 to REQ-071, across R1–R6)                                                                                                        |
| Total features implemented  | 6 (R1 Lighting · R2 Panel · R3 Camera · R4 Filters · R5 UX · R6 Identity)                                                                             |
| Active security controls    | 10 (SRD §16 anti-trim clause — SR-001/002/003/005/006/008/009/010/011/012/013/014/015; minus N/A: cert-pinning, root detection, Play Integrity, RASP) |
| Total screen flows (smoke)  | 6 (R1–R6 per `smoke-test-report.md`: all PASS)                                                                                                        |
| Custom API endpoints        | 0 (no backend; Mapbox SDK handles all network)                                                                                                        |
| IDS items verified (S6 E5)  | 26 / 26 (100% — CDO live demo 2026-06-15, D1–D13 all PASS)                                                                                            |
| Defect count at S6 sign-off | P0:0 · P1:0 · P2:12 (deferred) · P3:10 (deferred)                                                                                                     |
| Stage 6 sign-off date       | 2026-06-15                                                                                                                                            |
| Defect Report reference     | `stage-6-code-review/DEFECT-REPORT.md` v1.0                                                                                                           |
| Analytics instrumentation   | **N/A at v1.0** — PRD §9 explicitly defers analytics SDK to v1.1+                                                                                     |

---

## 5. Review Panel

As required by `pipeline.md` §Stage 8, all key personnel must sign off.

| Role             | Person                     | Domain Responsibility                               | Phase      |
| :--------------- | :------------------------- | :-------------------------------------------------- | :--------- |
| **CTO**          | Dr. Kenji Nakamura         | Convener; Architecture/UML/ADR/TSD integrity        | 8A, 8C, 8D |
| **CPO**          | Marcus Tran-Yoshida        | PRD feature completeness; all R1–R6 features intact | 8B         |
| **CDO**          | Yuki Tanaka-Chen           | IDS/design conformance re-verification (≥95%)       | 8B         |
| **CIO**          | Dr. Priya Mehta            | ADR compliance; TSD; data architecture              | 8B         |
| **CSO**          | Dr. Sarah Chen             | SRD security anti-trim; all SR-001–SR-015 controls  | 8B         |
| **Brand Design** | CDO Rep (Yuki Tanaka-Chen) | Visual/branding polish fidelity                     | 8B         |
| **R&D**          | Kofi Asante-Mensah         | Implementation integrity; build verification        | 8B, 8C     |

---

## 6. Multi-Agent Architecture (CC-00 Principles Applied)

This stage applies **CC-00 multi-agent engineering patterns** (Dr. Elias Vance's framework) to the
integrity review:

### 6.1 Pattern: FORK_JOIN Parallel Review Swarm

Four specialist agents review in parallel across isolated git worktrees. Each agent receives a
**precisely scoped context window** (CC-00 Context Engineering Layer 2) consisting only of the
artifacts relevant to their domain. This prevents cross-domain contamination, reduces context
bloat, and enables true parallel verification.

```
Phase 8B — FORK_JOIN Parallel Review
┌─────────────────────────────────────────────────────────────────────────┐
│                    company/dev/mapaper  (HEAD: aac69be)                  │
│                            │ FORK                                        │
├──────────────┬─────────────┼────────────────┬─────────────────────────┐ │
│ stage8/      │ stage8/     │ stage8/         │ stage8/                 │ │
│ agent/cpow/  │ agent/cdo/  │ agent/cto-cio/  │ agent/cso/              │ │
│ prd-integrity│ ids-recheck │ arch-verify     │ security-antitrim       │ │
│              │             │                 │                         │ │
│ CPO Review   │ CDO Review  │ CTO+CIO Review  │ CSO Review              │ │
│ (PRD R1-R6)  │ (IDS 26/26) │ (ADR-001–009)   │ (SRD SR-001–SR-015)     │ │
│              │             │                 │                         │ │
│ → PRD-REVIEW │ → IDS-CONF. │ → ARCH-REVIEW   │ → SEC-ANTITRIM          │ │
│   .md section│   .md section│  .md section   │   .md section           │ │
├──────────────┴─────────────┴────────────────┴─────────────────────────┘ │
│                            │ JOIN (--no-ff merges)                       │
│                    company/dev/mapaper                                   │
│                    → INTEGRITY-SIGNOFF.md consolidated                   │
└─────────────────────────────────────────────────────────────────────────┘
```

### 6.2 CC-00 Harness Engineering (Layer 3)

Each review agent operates under a **bounded execution harness** (CC-00 Harness Engineering):

- **Bounded output:** Each agent produces a single structured markdown section conforming to the
  `INTEGRITY-SIGNOFF.md` template. No freeform narrative.
- **Error boundary:** If an agent finds a defect, it classifies it (P0–P3) and stops — it does NOT
  attempt remediation. Remediation is a Phase 8C integration decision.
- **Tool restriction:** Review agents read files and produce documents. No code writing,
  no `git push`, no Gradle execution (Phase 8C runs the build verification).

### 6.3 CC-00 Context Engineering (Layer 2)

Each agent receives a **scoped context packet** — only the artifacts needed for their domain:

| Agent          | Context In                                                                                          | Context Out                                                              |
| :------------- | :-------------------------------------------------------------------------------------------------- | :----------------------------------------------------------------------- |
| CPO (PRD)      | PRD.md · RTM.md · smoke-test-report.md · Stage 7 change delta (§3)                                  | PRD per-feature checklist (rows in INTEGRITY-SIGNOFF §3)                 |
| CDO (IDS)      | IDS.md · filter-style-guide.md · Stage 6 screenshots · Stage 6 DEFECT-REPORT Phase 6E results       | IDS Conformance Matrix (INTEGRITY-SIGNOFF §7)                            |
| CTO+CIO (Arch) | ADR-001–ADR-009 · TSD.md · UML diagrams · Stage 7 change delta (§3)                                 | Architecture verification section (INTEGRITY-SIGNOFF §2 UML/ADR/TSD row) |
| CSO (Security) | SRD.md §16 · AndroidManifest.xml · app/build.gradle.kts · SettingsUiState.kt · Stage 7 change delta | Anti-Trim Verification table (INTEGRITY-SIGNOFF §4)                      |

### 6.4 CC-00 Multi-Agent Handoff (Layer 5)

Between Phase 8B and Phase 8C, the **Scoped Handoff Protocol** is used: each worktree merges
to `company/dev/mapaper` with `--no-ff`, producing a clear audit trail. The integration agent
reads all merged sections and produces the final consolidated `INTEGRITY-SIGNOFF.md`.

---

## 7. Git Worktree Plan

### 7.1 Decision Rationale

Stage 8 uses git worktree isolation for the four parallel review agents. Although Stage 8 is
primarily a documentation/review stage, worktrees:

- Prevent file-write conflicts when agents produce overlapping document sections
- Enable genuine parallelism in a multi-agent environment
- Maintain a clean audit trail (each agent's contribution is traceable via its branch)
- Follow the mandated multi-agent worktree protocol (`AGENTS.md` §8.5)

### 7.2 Branch Convention

```
stage8/agent/cpow/prd-integrity        ← CPO PRD feature review
stage8/agent/cdo/ids-recheck           ← CDO IDS conformance re-verification
stage8/agent/cto-cio/arch-verify       ← CTO + CIO architecture integrity
stage8/agent/cso/security-antitrim     ← CSO security anti-trim verification
```

All branches fork from `company/dev/mapaper` HEAD (`aac69be`).

### 7.3 Commit Convention (per AGENTS.md §8.5)

All agent commits in worktrees follow:

```
agent/<name>: <verb-phrase>

- Bullet-point description of discrete change 1
- Bullet-point description of discrete change 2
```

Example:

```
agent/cpow: verify PRD feature integrity for Stage 8

- Confirmed all 71 REQ-NNN items present and functionally intact vs Stage 6 baseline
- R1–R6 feature checklist: all items PASS
- Analytics instrumentation: N/A at v1.0 (PRD §9 explicit deferral)
```

Single-line commits with no body are a P2 defect.

### 7.4 Integration and Cleanup

After Phase 8B:

1. Each agent branch merges to `company/dev/mapaper` with `--no-ff`
2. All 4 worktrees removed (`git worktree remove` + `git worktree prune`)
3. All 4 branches deleted (history preserved via --no-ff merges)
4. Integration agent consolidates into final `INTEGRITY-SIGNOFF.md`

---

## 8. Phase Breakdown

### Phase 8A — Pre-Setup and Baseline Confirmation (CTO, serial)

**Owner:** CTO Dr. Kenji Nakamura  
**Approach:** Direct work on `company/dev/mapaper` (no worktree — administrative only)  
**Duration:** ~1 session

**Tasks:**

| #     | Task                                                             | Deliverable           |
| :---- | :--------------------------------------------------------------- | :-------------------- |
| 8A.01 | Create `stage-8-integrity/` folder structure                     | Directory created     |
| 8A.02 | Author this implementation plan (STAGE-8-IMPLEMENTATION-PLAN.md) | This document         |
| 8A.03 | Update `monitoring/progress.md` — Stage 8 in-progress            | `progress.md` updated |
| 8A.04 | Create `monitoring/sessions/session-20260616-190000.md`          | Session log created   |
| 8A.05 | Provision 4 agent worktrees for Phase 8B                         | 4 worktrees active    |
| 8A.06 | Confirm `assembleDebug` still builds cleanly at HEAD `aac69be`   | Build verification    |

**Exit criteria:** All worktrees provisioned; build confirmed GREEN; plan saved to
`stage-8-integrity/STAGE-8-IMPLEMENTATION-PLAN.md`.

---

### Phase 8B — FORK_JOIN Parallel Review Swarm (4 agents, parallel)

**Owner:** CTO coordinates; 4 specialist agents execute in parallel  
**Duration:** ~1 session

#### Phase 8B-PRD — CPO Marcus Tran-Yoshida

**Branch:** `stage8/agent/cpow/prd-integrity`  
**Worktree:** `.claude/worktrees/mapaper-prd-integrity/`

**Context provided to agent:** PRD.md · RTM.md (71 requirements) · smoke-test-report.md ·
Stage 7 GATE-SIGN-OFF.md · Stage 7 change delta (§3 of this plan)

**Deliverable:** PRD per-feature completeness section for `INTEGRITY-SIGNOFF.md`:

- All 71 REQ-NNN items verified against Stage 6 baseline
- Each R1–R6 feature confirmed: Present? Yes/No · Functionally equivalent to Stage 6? Yes/No
- Analytics instrumentation: N/A (PRD §9 — no first-party analytics SDK at v1.0)
- Regression check: any PRD feature degraded by Stage 7 changes?

**Verification checklist for CPO agent:**

| Feature                              | Verification Method                                                                                                  |
| :----------------------------------- | :------------------------------------------------------------------------------------------------------------------- |
| R1 — Time-of-day lighting            | Review `MapViewModel.kt` lightPreset logic; `LightingEffect.kt`; confirm polling coroutine unchanged                 |
| R2 — Landmark Panel (350 entries)    | Review `LandmarkPanelSheet.kt`; confirm 3-section structure (Featured/Country/Transportation)                        |
| R3 — Optimal viewing parameters      | Review `MapboxMapContent.kt` camera flyTo; confirm `landmarks.json` schema unmodified                                |
| R4 — 14 AGSL filters                 | Review `FilterStrip.kt` + `FilterShaderCache`; confirm all 14 filter names present                                   |
| R5 — Single-Activity UX (8 surfaces) | Review `MapScreen.kt`; confirm all surfaces reachable: panel, search, history, filter, FABs, save+set, settings, map |
| R5 — Save+Set flow                   | Review `SaveViewModel.kt` + `PreviewCropScreen.kt`; confirm PixelCopy + WallpaperManager flow intact                 |
| R5 — Onboarding (3-screen)           | Review `OnboardingHost.kt`; confirm WelcomeScreen/FeaturesScreen/PickLandmarkScreen intact                           |
| R5 — Random FAB (N=60 window)        | Review `GetRandomLandmarkUseCase.kt`; confirm sliding window logic unchanged                                         |
| R5 — History (200 FIFO)              | Review `HistoryRepositoryImpl.kt`; confirm 200-entry FIFO cap logic                                                  |
| R6 — Project identity                | Review `AndroidManifest.xml` (`io.dev.mapaper`); `build.gradle.kts` (minSdk 33, targetSdk 35)                        |

---

#### Phase 8B-DES — CDO Yuki Tanaka-Chen

**Branch:** `stage8/agent/cdo/ids-recheck`  
**Worktree:** `.claude/worktrees/mapaper-ids-recheck/`

**Context provided to agent:** IDS.md v1.1 · filter-style-guide.md v1.2 · Stage 6 DEFECT-REPORT Phase 6E results (D1–D13 PASS, 26/26) · Stage 7 testTag change delta (D1 in §3)

**Deliverable:** IDS Conformance Matrix section for `INTEGRITY-SIGNOFF.md` (≥95% required):

- Re-verify all IDS categories: Components · Gestures · States · Edge Cases · Accessibility ·
  Animations · Visual Specifications · Design Tokens · Platform Conventions
- Stage 6 baseline: 100% (26/26). Stage 8 target: same or better (no regression).
- Delta analysis: did any of the 7 testTag additions change composable layout, padding,
  color, typography, or interaction behavior?
- Confirm filter intensity ceilings per filter-style-guide.md v1.2 still honored in
  `AgslShaderSources.kt` (AGSL shader parameters unchanged).
- Confirm `MapaperTheme.kt` Cartographic Luxe v2.0 tokens unchanged.

**Reference Ambiguity Resolution (v1.1 amendment — approved 2026-06-16):**

Per `CROSS-CHECK-REPORT.md` §6: the following four areas contain known IDS v1.1 documentation gaps
that predate Stage 7. For these areas, `prototype.html` is the authoritative reference per Client
directive (2026-06-16). The CDO agent must evaluate the Android App against the prototype, not IDS
v1.1, for these items and record them as "Compliant — prototype parity confirmed":

| Area | IDS v1.1 | Prototype (authoritative) | App status |
| :--- | :------- | :------------------------ | :--------- |
| Attribution chip (§3.1) | Custom chip always visible | Custom chip removed per Party A | Compliant |
| LandmarkBriefCard (§5.1) | Not documented | Present in idle state | Compliant |
| Panel navigation (§5.3) | Direct fly-to | Row → Detail → Navigate | Compliant |
| Onboarding order (§6) | Different order | CL-085…CL-065 order | Compliant |

Filter label differences (D5: "Bleach Bypass" vs. prototype "Bleach"; D6: "Cross-Process" vs.
prototype "X-Process") are display-label-only. App uses IDS/style-guide canonical names. Both
are "Compliant."

**Verification checklist for CDO agent:**

| IDS Category          | Stage 6 % | Items to Re-Verify                                                      |
| :-------------------- | :-------- | :---------------------------------------------------------------------- |
| Components            | 100%      | All 7 testTag-modified composables: no layout/visual change introduced  |
| Gestures              | 100%      | No gesture handlers added or removed in Stage 7                         |
| States                | 100%      | No new `remember` / `MutableState` fields in production files           |
| Edge Cases            | 100%      | Edge case screens/states unchanged from Stage 6                         |
| Accessibility         | 100%      | testTag ≠ contentDescription — confirm no contentDescription regression |
| Animations            | 100%      | No animation parameters changed in Stage 7                              |
| Visual Specifications | 100%      | No color, typography, or spacing changed                                |
| Design Tokens         | 100%      | `Color.kt`, `Type.kt`, `Shape.kt` unmodified in Stage 7                 |
| Platform Conventions  | 100%      | No Material3 component API changes introduced                           |
| **Overall**           | **100%**  | **Target: ≥95%**                                                        |

---

#### Phase 8B-ARCH — CTO Dr. Kenji Nakamura + CIO Dr. Priya Mehta

**Branch:** `stage8/agent/cto-cio/arch-verify`  
**Worktree:** `.claude/worktrees/mapaper-arch-verify/`

**Context provided to agent:** ADR-001–ADR-009 · TSD.md v1.0 · UML diagrams · Stage 7 change delta (§3) · `libs.versions.toml` · root `build.gradle.kts` · per-module `build.gradle.kts`

**Deliverable:** Architecture/UML/ADR/TSD integrity section for `INTEGRITY-SIGNOFF.md`:

- Confirm every locked ADR decision remains enforced in the codebase:
  - ADR-001: `minSdk=33`, Kotlin 2.3.20, AGP 9.2.0, Gradle 9.4.1, Mapbox 11.24.3
  - ADR-002: MVVM + Clean Architecture, 4-module structure, Hilt DI, KSP only (no kapt)
  - ADR-003: AGSL `RuntimeShader` filter engine; 14 shaders compiled at init
  - ADR-004: Bundled `landmarks.json`; DataStore; `kotlinx-serialization-json`
  - ADR-005: String key taxonomy (`<feature>_<screen>_<element>`)
  - ADR-006–009: Security decisions (BuildConfig injection, R8, FLAG_SECURE, TLS, no pinning)
- Confirm Phase 7D build dependency additions (`androidTestImplementation`) are in test
  scopes only — no `implementation` scope regression
- Confirm `libs.versions.toml` `androidx-test-ext-junit = "1.2.1"` alias is test-scoped
- Confirm font deletions (D2/D3) leave the `res/font/` directory containing only the 8
  correctly licensed Google Sans TTF files (`google_sans_regular.ttf`,
  `google_sans_medium.ttf`, `google_sans_bold.ttf`, `google_sans_italic.ttf`,
  `google_sans_medium_italic.ttf`, `google_sans_bold_italic.ttf`,
  `google_sans_regular.ttf` × fonts for all 15 M3 Typography slots)
- Confirm KSP annotation processing unchanged (no `kapt` introduced in Stage 7)
- Verify UML class diagram still matches the 4-module code structure

---

#### Phase 8B-SEC — CSO Dr. Sarah Chen

**Branch:** `stage8/agent/cso/security-antitrim`  
**Worktree:** `.claude/worktrees/mapaper-security-antitrim/`

**Context provided to agent:** SRD.md §15–§16 (SR-001–SR-015) · `AndroidManifest.xml` · `app/build.gradle.kts` · `SettingsUiState.kt` · `MapaperApplication.kt` · `network_security_config.xml` (if exists) · `.gitignore` · `pre-commit` hook script · Stage 7 change delta (§3)

**Deliverable:** Security Anti-Trim Verification section for `INTEGRITY-SIGNOFF.md`:

The following SRD §16 controls must each be confirmed **Present AND Effective** (not just present):

| Control                           | SR#             | Verification Method                                                                           | P0 if Violated? |
| :-------------------------------- | :-------------- | :-------------------------------------------------------------------------------------------- | :-------------- |
| Token never in source control     | SR-001 / SR-002 | `.gitignore` contains `local.properties`; no `pk.eyJ…` in git history since Stage 5           | P0              |
| BuildConfig injection only        | SR-003          | `app/build.gradle.kts` `buildConfigField`; no alternative token retrieval path                | P0              |
| URL restriction (Party A control) | SR-004          | Verify runbook references exist; Party A action — cannot verify in-repo                       | P1              |
| No PII or token in logs           | SR-005          | No `Log.d/e/i/w` calls exposing `BuildConfig.MAPBOX_ACCESS_TOKEN`                             | P0              |
| HTTPS-only                        | SR-006          | `android:usesCleartextTraffic="false"` in `AndroidManifest.xml` unchanged                     | P0              |
| R8 obfuscation in release         | SR-008          | `app/build.gradle.kts`: `minifyEnabled = true`, `shrinkResources = true` in release config    | P1              |
| DataStore scope non-PII           | SR-009          | No new DataStore fields added in Stage 7                                                      | P1              |
| Scoped storage                    | SR-010          | `MediaStore` write in `WallpaperRepositoryImpl.kt`; no `WRITE_EXTERNAL_STORAGE` in manifest   | P1              |
| FLAG_SECURE on Preview/Crop       | SR-011          | `PreviewCropScreen.kt` `DisposableEffect` FLAG_SECURE block unchanged                         | P2              |
| Graceful connectivity loss        | SR-012          | `ConnectivityOverlay.kt` logic unchanged; no network-fail crash paths added                   | P1              |
| `android:exported=false`          | SR-013          | `AndroidManifest.xml`: only `MainActivity` exported=true                                      | P1              |
| No location permissions           | SR-014          | `AndroidManifest.xml`: no `ACCESS_*_LOCATION`                                                 | P0              |
| Telemetry opt-out toggle          | SR-015          | `SettingsUiState.telemetryEnabled` default = `false`; `SettingsViewModel` calls telemetry API | P1              |
| Pre-commit hook                   | SR-001          | `scripts/pre-commit` hook file intact; still rejects `pk.eyJ…` patterns                       | P0              |

**Anti-trim rule:** Any security control listed above that is missing, disabled, or weakened
(even subtly) relative to Stage 6 is an **immediate P0 defect** that blocks Stage 8 sign-off.

**Additional check:** Logcat Audit

- Run `adb logcat` on a debug build launch and confirm no Mapbox token value appears.
- Confirm no new `BuildConfig.MAPBOX_ACCESS_TOKEN` log calls introduced in Stage 7.

---

### Phase 8C — Integration, Defect Consolidation, and Build Verification

**Owner:** CTO Dr. Kenji Nakamura + Kofi Asante-Mensah (Android Chapter Lead)  
**Approach:** Direct work on `company/dev/mapaper` post-merge  
**Duration:** ~1 session

**Tasks:**

| #     | Task                                                                                                                          | Owner      |
| :---- | :---------------------------------------------------------------------------------------------------------------------------- | :--------- |
| 8C.01 | Merge all 4 agent branches to `company/dev/mapaper` (--no-ff)                                                                 | CTO        |
| 8C.02 | Remove all 4 worktrees; delete all 4 agent branches                                                                           | CTO        |
| 8C.03 | Consolidate agent findings into `INTEGRITY-SIGNOFF.md`                                                                        | CTO + Kofi |
| 8C.04 | Classify any findings (P0–P3); create defect table if needed                                                                  | CTO        |
| 8C.05 | Run `./gradlew assembleDebug` — verify BUILD SUCCESSFUL at integration HEAD                                                   | Kofi       |
| 8C.06 | Run `./gradlew testDebugUnitTest` — confirm 139 JVM tests still pass                                                          | Kofi       |
| 8C.07 | Run `adb logcat` audit — confirm no token exposure                                                                            | CSO / Kofi |
| 8C.08 | **If P0/P1 defects found:** Open Phase 8C-REM (remediation). Assign fix to R&D. After fix, restart full review from Phase 8B. | CTO        |
| 8C.09 | **If P2/P3 defects found:** Submit to CEO + Client for skip/defer decision (per pipeline authority)                           | CTO        |
| 8C.10 | **If no defects found:** Advance directly to Phase 8D sign-off                                                                | CTO        |

**Expected outcome:** No defects, given Stage 7's minimal production code footprint. The review
should confirm all features, security controls, and design specs are intact.

---

### Phase 8D — Panel Sign-Off and Gate Close

**Owner:** CTO Dr. Kenji Nakamura (convener)  
**Approach:** Direct work on `company/dev/mapaper`  
**Duration:** ~1 session

**Tasks:**

| #     | Task                                                                                     | Deliverable                  |
| :---- | :--------------------------------------------------------------------------------------- | :--------------------------- |
| 8D.01 | All 7 panel members sign `INTEGRITY-SIGNOFF.md`                                          | All signatures collected     |
| 8D.02 | Create `monitoring/checkpoints/stage8-gate-approved.json`                                | Machine-readable gate record |
| 8D.03 | Update `monitoring/progress.md` — Stage 8 COMPLETE                                       | `progress.md` updated        |
| 8D.04 | Create `monitoring/sessions/session-YYYYMMDD-HHMMSS.md` (gate close)                     | Session log                  |
| 8D.05 | Run Prettier on all created/modified Markdown files                                      | Format compliance            |
| 8D.06 | Commit: `[MAPAPER] docs(stage-8): integrity verification sign-off — all controls intact` | Committed                    |
| 8D.07 | Submit Stage 8 gate package to CEO (Peter Chen) for review                               | Gate submitted               |

---

## 9. Exit Gate Criteria

Per `pipeline.md` §Stage 8:

### Mandatory (all required — non-deferrable)

| #   | Criterion                                                                    | Verification                             |
| :-- | :--------------------------------------------------------------------------- | :--------------------------------------- |
| M1  | No functionality reduced or removed relative to Stage 6 Code Review baseline | CPO PRD review + CDO IDS re-verification |
| M2  | All PRD features (R1–R6, 71 requirements) confirmed intact                   | CPO sign-off in INTEGRITY-SIGNOFF.md     |
| M3  | IDS Conformance Matrix overall ≥ 95% (Stage 8 re-verification)               | CDO sign-off; no category regressed      |
| M4  | All ADR-001–ADR-009 decisions enforced in codebase                           | CTO + CIO sign-off                       |
| M5  | All active SRD security controls (SR-001–SR-015) present AND effective       | CSO sign-off; stealthy weakening = P0    |
| M6  | `assembleDebug` BUILD SUCCESSFUL at Phase 8C integration HEAD                | Kofi / Gradle run                        |
| M7  | 139 JVM unit tests still pass post-integration                               | Gradle `testDebugUnitTest` output        |
| M8  | No P0 or P1 defects open (all resolved or pre-approved N/A)                  | CTO defect table                         |
| M9  | All 7 panel members signed `INTEGRITY-SIGNOFF.md`                            | Document sign-off section                |
| M10 | `stage8-gate-approved.json` checkpoint created                               | Monitoring checkpoint                    |
| M11 | `monitoring/progress.md` updated to Stage 8 COMPLETE                         | Progress log                             |

### User-Reviewable (P2/P3 — submitted for CEO/Client decision)

| #   | Criterion                             | Note                                           |
| :-- | :------------------------------------ | :--------------------------------------------- |
| U1  | Any P2/P3 defects found during review | CEO + Client make explicit skip/defer decision |

---

## 10. Monitoring Obligations

Per `AGENTS.md` §8.4 and `CLAUDE.md` §10 — the following files must be updated at each phase:

| File                                               | Update Point                 | Content                         |
| :------------------------------------------------- | :--------------------------- | :------------------------------ |
| `monitoring/progress.md`                           | Phase 8A start; Phase 8D end | Stage 8 in-progress → COMPLETE  |
| `monitoring/sessions/session-20260616-190000.md`   | Phase 8A                     | Session log: planning and setup |
| `monitoring/sessions/session-YYYYMMDD-HHMMSS.md`   | Phase 8B/8C                  | Agent review session            |
| `monitoring/sessions/session-YYYYMMDD-HHMMSS.md`   | Phase 8D                     | Gate close session              |
| `monitoring/checkpoints/stage8-gate-approved.json` | Phase 8D                     | Machine-readable gate record    |

---

## 11. CC-00 Engineering Integration Summary

This plan integrates Dr. Elias Vance's five-module CC-00 engineering stack:

| CC-00 Module                          | Application in Stage 8                                                                                                                                                                                                  |
| :------------------------------------ | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Layer 1 — Prompt Engineering**      | Each review agent receives a role-specific, precisely scoped prompt (see §6.3 context packets). Prompts reference profile.md + relevant skill files before agent activation.                                            |
| **Layer 2 — Context Engineering**     | Context windows are pre-scoped per agent domain. CPO agent never receives ADR files; CSO agent never receives prototype HTML. Each agent works in the smallest correct context window.                                  |
| **Layer 3 — Harness Engineering**     | Agents are bounded: read-only review + document production. No agent may modify production code without CTO authorization in Phase 8C. Error boundary: defect found → classify and stop (never remediate unilaterally). |
| **Layer 4 — RAG**                     | No RAG pipeline required at Stage 8 — all artifacts are in-workspace. Agent context is assembled via direct `Read` operations on canonical document paths.                                                              |
| **Layer 5 — Multi-Agent Engineering** | FORK_JOIN topology: 4 parallel worker agents, each in isolated worktree, each producing a document section. Integration agent (CTO) performs JOIN: merges branches, consolidates findings, makes remediation decisions. |

---

## 12. Deliverables Summary

| Deliverable                     | Path                                               | Status           |
| :------------------------------ | :------------------------------------------------- | :--------------- |
| Stage 8 Implementation Plan     | `stage-8-integrity/STAGE-8-IMPLEMENTATION-PLAN.md` | ✅ This document |
| Integrity Verification Sign-Off | `stage-8-integrity/INTEGRITY-SIGNOFF.md`           | ⚪ Phase 8C/8D   |
| Stage 8 Gate Checkpoint         | `monitoring/checkpoints/stage8-gate-approved.json` | ⚪ Phase 8D      |
| Progress Update                 | `monitoring/progress.md`                           | ⚪ Phase 8A      |
| Session Logs                    | `monitoring/sessions/session-*.md`                 | ⚪ Each phase    |

---

## 13. Risk Register

| Risk                                                     | Likelihood                                         | Impact | Mitigation                                                                                       |
| :------------------------------------------------------- | :------------------------------------------------- | :----- | :----------------------------------------------------------------------------------------------- |
| testTag additions inadvertently change composable layout | Low — semantics only                               | P2     | CDO agent verifies all 7 modified files                                                          |
| Font deletions break UI rendering                        | Very Low — files were confirmed unreferenced       | P1     | CTO+CIO agent verifies `res/font/` contains exactly the 8 Google Sans TTFs used by Typography.kt |
| Phase 7D build deps leaked to implementation scope       | Low — all F1–F8 fixes were test-scoped             | P1     | CTO+CIO agent reads all 4 `build.gradle.kts` changes                                             |
| SEC-P1-001 telemetry fix reverted                        | Very Low — no telemetry code touched in Stage 7    | P1     | CSO agent re-verifies `SettingsUiState.telemetryEnabled = false`                                 |
| P0/P1 defect found requiring remediation                 | Very Low — Stage 7 had no production logic changes | High   | Phase 8C-REM worktree; full Stage 8B re-run after fix                                            |

---

## 14. Budget and Timeline Estimate

| Phase     | Duration         | Agents                 | Notes                                          |
| :-------- | :--------------- | :--------------------- | :--------------------------------------------- |
| 8A        | 1 session        | 1 (CTO, serial)        | Plan + setup + provisioning                    |
| 8B        | 1 session        | 4 (parallel FORK_JOIN) | All 4 review agents run in parallel            |
| 8C        | 1 session        | 1 (CTO + Kofi)         | Merge + consolidate + build verify             |
| 8D        | 1 session        | 7 (sign-off panel)     | Sequential sign-offs + gate commit             |
| **Total** | **3–4 sessions** |                        | Compact given minimal Stage 7 production delta |

---

_Plan produced by: CTO Dr. Kenji Nakamura (persona) · Claude Code Executor (Type B Agent)_  
_Pipeline authority: `company/pipeline/mobile-development/pipeline.md` §Stage 8_  
_Template used: `company/pipeline/mobile-development/templates/stage-8-integrity/INTEGRITY-SIGNOFF.md`_  
_CC-00 reference: `core-component-00/multi-agent-engineering/` · `core-component-00/context-engineering/`_

---

**✅ PLAN STATUS: APPROVED — EXECUTION IN PROGRESS**

_CEO (Peter Chen) + Client (Party A) approved 2026-06-16. Cross-check report reviewed and accepted.
CDO-brief amendment (§8B-DES Reference Ambiguity Resolution) incorporated as v1.1. Phase 8A execution begun._

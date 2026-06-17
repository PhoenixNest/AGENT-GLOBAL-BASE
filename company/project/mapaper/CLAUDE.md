# MAPAPER — Project CLAUDE.md

> **Project ID:** MAPAPER-001  
> **Package:** `io.dev.mapaper`  
> **Branch:** `company/dev/mapaper`  
> **Pipeline:** Mobile Development Pipeline — Track A FULL (Android-only)  
> **Last Updated:** 2026-06-18

This file is the Claude Code operating layer for the MAPAPER project. Read it in full before
taking any action in `company/project/mapaper/`. For workspace-level rules that also apply here,
see the root `AGENTS.md` and `CLAUDE.md`.

---

## 1. What MAPAPER Is

MAPAPER is an **Android-only 3D-landmark wallpaper app** (API 33+) powered by Mapbox Standard
Style. Users browse 350 curated landmarks (300 country + 50 transportation), apply 14 AGSL
photography filters in real time, and set any scene as their home/lock screen wallpaper in a
single tap — with no ads, no accounts, and no PII collection.

| Field              | Value                                                                           |
| :----------------- | :------------------------------------------------------------------------------ |
| **Client**         | Party A (Client #1)                                                             |
| **Current Stage**  | Stage 10 — Release Readiness Check · **COMPLETE** · Awaiting User Approval Gate |
| **Stage 5 Exit**   | 2026-06-13 — HEAD `2776651` — all exit gates PASS                               |
| **Stage 0 Source** | `telescope/2026-05-28-mapaper-requirements-investigation/`                      |

---

## 2. Project Directory Map

```
company/project/mapaper/
├── CLAUDE.md                          ← This file
├── README.md                          ← Project index + stage deliverable tracker
├── resources/
│   ├── README.md                      ← Asset inventory + image generation status
│   ├── data/landmarks.json            ← 350-entry landmark dataset (DRAFT → PRODUCTION pending Q-LM-1)
│   └── images/CL-{id}.png             ← AI-generated landmark thumbnails (214/350 complete)
├── monitoring/
│   ├── progress.md                    ← Layer 1: real-time pipeline state (update every session)
│   ├── sessions/                      ← Layer 2: session audit trails
│   └── checkpoints/                   ← Layer 3: machine-readable stage gate records
├── stage-1-requirements/              ← PRD v1 + SRD v1 + SOW-attribution + CTO/CIO reviews
├── stage-2-prototype-ids/             ← Prototype + IDS + Filter Style Guide + Q-VP-1 spike
├── stage-3-architecture/              ← ADR-001–ADR-009 + UML package + TSD + gate summary + SR-007 draft
├── stage-4-implementation-plan/       ← IMPLEMENTATION-PLAN + GANTT + RTM + TEST-ARCHITECTURE-DOCUMENT
└── stage-5-development/               ← Phase 1–5 plans + codebase + CTO memo + smoke test + perf report
```

---

## 3. Current Status (as of 2026-06-06)

| Stage | Name                       | Status                                                                           |
| ----- | -------------------------- | -------------------------------------------------------------------------------- |
| 0–3   | Through Architecture       | ✅ All complete and CEO gate approved                                            |
| 4     | Implementation Plan        | ✅ Complete — CEO (Peter Chen) gate approved 2026-06-06                          |
| 5     | Development                | ✅ **COMPLETE** — HEAD `2776651` · all exit gates PASS · Party A issues resolved |
| 6     | Arch. & Conformance Review | ✅ Complete — gate closed 2026-06-15 · client approved 2026-06-16                |
| 7     | Automated Testing          | ✅ Complete — 169/169 tests PASS · CEO + Client approved 2026-06-16              |
| 8     | Integrity Verification     | ✅ Complete — M1–M11 all PASS · 7-panel sign-off 2026-06-16                      |
| 9     | Translation Production     | ✅ Complete — GC1–GC4 PASS · OI-9B-01 CLOSED · gate approved 2026-06-17          |
| 9.5   | Internal Dogfood           | ✅ Complete — R1–R6 PASS · P2-DOG-001 deferred · client waiver approved          |
| 10    | Release Readiness          | ✅ COMPLETE — 12/12 items PASS · **Awaiting User Approval Gate**                 |
| 11    | Live Operations            | ⚪ Pending — Stage 10 User Approval required                                     |

**Resume point:** Stage 10 is COMPLETE. The project is at the Stage 10 User Approval Gate.
Sign-off on `stage-10-release/RELEASE-READINESS-REPORT.md` is required to advance to Stage 11
(Live Operations / Google Play submission).

---

## 4. Technology Decision Lock — CRITICAL

**The Technology Decision Lock is ACTIVE as of 2026-06-06 (CEO gate approval).**

All ADRs (ADR-001 through ADR-009) and the TSD v1.0 are **immutable**. Any request to change
the technology stack — at Stage 4, Stage 5, or any subsequent stage — requires:

1. A new ADR filed with CTO + CIO
2. A full Stage 3 re-entry

**Never edit an existing ADR to accommodate a changed decision. Never bypass this rule.**

### Locked Technology Stack (summary)

| Component          | Locked Value                                                                                  | Authority        |
| :----------------- | :-------------------------------------------------------------------------------------------- | :--------------- |
| Platform           | Android-only · minSdk=33 · targetSdk=37                                                       | ADR-001          |
| Language           | Kotlin 2.3.20 (K2 compiler)                                                                   | ADR-001          |
| Build              | AGP 9.2.0 · Gradle 9.4.1 · JDK 17                                                             | ADR-001          |
| Architecture       | MVVM + Clean Architecture · 4 modules (`:app`, `:domain`, `:data`, `:presentation`) · Hilt DI | ADR-002          |
| Annotation proc    | KSP mandatory — `kapt(...)` is **FORBIDDEN**                                                  | ADR-002, TSD §10 |
| Navigation         | Single `MainActivity` + Compose · no NavController for sheets                                 | ADR-002          |
| UI                 | Jetpack Compose · Compose BOM 2026.05.00 · Material 3                                         | ADR-002          |
| Design language    | Cartographic Luxe v2.0 — amber bronze `#E8A74B` accent                                        | IDS v1.1         |
| Map SDK            | Mapbox Maps SDK `11.24.3` (**exact pin**)                                                     | ADR-001, TSD §4  |
| Map Compose ext    | Mapbox Compose Extension `11.24.3` (exact pin)                                                | ADR-001          |
| Filter engine      | AGSL `RuntimeShader` · 14 shaders compiled at init                                            | ADR-003          |
| Data source        | Bundled `assets/landmarks.json` + `AssetManager`                                              | ADR-004          |
| Persistent storage | Jetpack Preferences DataStore `1.2.1`                                                         | ADR-004          |
| Serialization      | `kotlinx-serialization-json` `1.11.0`                                                         | ADR-004          |
| String taxonomy    | `<feature>_<screen>_<element>` dot-notation                                                   | ADR-005          |

---

## 5. Security Constraints (Non-Negotiable)

These are binding across all remaining stages. Violating any one is a **P0 or P1 defect**.

| Constraint                  | Rule                                                                                             | Authority           |
| :-------------------------- | :----------------------------------------------------------------------------------------------- | :------------------ |
| **Tokens never committed**  | `MAPBOX_PUBLIC_TOKEN` and `MAPBOX_SECRET_TOKEN` live in `local.properties` only — never in git   | ADR-008, SR-001     |
| **Pre-commit hook**         | Blocks any staged file containing `pk.eyJ…` or `sk.eyJ…` patterns                                | ADR-008             |
| **BuildConfig injection**   | Token injected via `buildConfigField` in `local.properties` → `BuildConfig.MAPBOX_ACCESS_TOKEN`  | ADR-006             |
| **R8 obfuscation**          | `minifyEnabled = true`, `shrinkResources = true` on all release builds                           | ADR-006             |
| **Zero hardcoded strings**  | All user-visible text via `stringResource(R.string.<key>)`; `HardcodedText` lint is a CI blocker | ADR-005, NFR-LOC-01 |
| **`FLAG_SECURE`**           | Applied to Preview & Crop screen only (ADR-007); not used elsewhere                              | ADR-007             |
| **HTTPS only**              | `android:usesCleartextTraffic="false"` + Network Security Config                                 | ADR-009             |
| **Zero PII**                | No user data collected or transmitted; Mapbox telemetry is opt-out via Settings toggle (SR-015)  | NFR-PRIV-01         |
| **No location permissions** | Manifest must not contain `ACCESS_FINE_LOCATION` or `ACCESS_COARSE_LOCATION` at any point        | SR-014              |
| **OWASP MASVS-L1**          | All MASVS-L1 requirements must pass at Stage 8                                                   | SRD §12             |
| **`android:exported`**      | Only `MainActivity` = `true` (launcher intent); all other components = `false`                   | ADR-007             |

---

## 6. Open Items at Release (v1.1 Targets)

Stage 10 is COMPLETE. The following items are open but do not block release (no P0/P1):

| ID              | Item                                                                | Owner               | Status                                                             |
| :-------------- | :------------------------------------------------------------------ | :------------------ | :----------------------------------------------------------------- |
| **SIS-OI-001**  | `allowBackup` config review (MSTG-STORAGE-3)                        | CIO Dr. Priya Mehta | ✅ CLOSED — Phase 6D (`allowBackup=false` + `dataExtractionRules`) |
| **SIS-OI-002**  | ADR-004-addendum-01 formal sign-off (CIO + CTO + User ratification) | CIO + CTO + User    | ✅ CLOSED — Phase 6D (ADR-004-addendum-01 ACCEPTED)                |
| **SIS-OI-003**  | Release signing keystore provisioning                               | CTO + CSO           | ✅ CLOSED — Phase 10B (RSA-2048 keystore generated)                |
| **P2-DOG-001**  | System BACK from PreviewCropScreen exits app                        | VP Quality          | ⬜ P2 — deferred v1.1                                              |
| **PERF-OI-001** | Real Pixel Fold hardware benchmarks (BM-02, BM-03)                  | CTO + VP Mobile     | ⬜ P3 — 90-day QBR                                                 |
| **SIS-OI-004**  | Certificate pinning (MSTG-NETWORK-2 upgrade)                        | CSO                 | ⬜ P3 — deferred v1.1 per ADR-009                                  |
| **OI-9B-02**    | Translation context screenshots for TMS                             | CTO-L               | ⬜ P3 — deferred v1.1+                                             |
| **OI-9B-03**    | Chinese Simplified language support                                 | CTO-L               | ⬜ P3 — deferred v1.1+                                             |

> **CTO-09:** ✅ RESOLVED — `mapView.attribution.getMapAttributionDelegate().telemetry().setUserTelemetryRequestState(false)` confirmed v11.24.3. Applied in session-20260611-010000.

> **Q-LM-1:** ✅ RESOLVED — All 350 `mapboxIconId` fields populated (239 entries updated; 111 entries remain `""` per ADR-004 closure criterion). Applied in session-20260611-010000.

> **SR-007 + SIS:** ✅ RESOLVED — `sr-007-token-runbook.md` complete; `SIS.md` signed by CSO + CTO. Applied in session-20260611-131900.

---

## 7. landmarks.json Schema (PRODUCTION-locked — ADR-004)

```
{ id, name_en, name, type ("country"|"transportation"), country, city,
  lat, lng, zoom, pitch, bearing, cameraMode ("outdoor"|"indoor"),
  featured, mapboxIconId }
```

- Schema is immutable. Field additions require an ADR-004 addendum and Stage 3 re-entry.
- `mapboxIconId` is `String = ""` (non-null). Using `null` violates the locked schema.
- DRAFT → PRODUCTION promotion requires Q-LM-1 (mapboxIconId) + Q-VP-1 (viewing params) to complete.
- 350 entries: 300 Country + 50 Transportation (25 airports + 25 train stations).
- 8 featured cities: Munich, Berlin, Stuttgart, San Francisco, New York City, Las Vegas, Helsinki, Tokyo.

---

## 8. Stage 5 Development — COMPLETE

Stage 5 was a **47-task, 5-phase, 11-week** development cycle for a team of 7 (Track A, Android).
All phases complete. Final HEAD commit: `2776651`.

| Phase | Weeks | Focus                                    | Status                                       |
| ----- | ----- | ---------------------------------------- | -------------------------------------------- |
| 1     | 1–2   | Foundation (project setup, CI, security) | ✅ COMPLETE — commit `1842338`               |
| 2     | 3–4   | Data + Domain layer                      | ✅ COMPLETE — commit `17d6b0e`               |
| 3     | 5–7   | Presentation layer                       | ✅ COMPLETE — commit `daf7827`               |
| 4     | 8–9   | Save+Set flow + Onboarding               | ✅ COMPLETE — commit `5082fea`               |
| 5     | 10–11 | Integration, polish, CTO review          | ✅ COMPLETE — commit `5aaf5bb` (5B/5C merge) |
| —     | Post  | Closing Verification (F1–F6)             | ✅ COMPLETE — commit `db82210`               |
| —     | Post  | Party A fixes + Google Sans fonts        | ✅ COMPLETE — HEAD `2776651` (2026-06-13)    |

**Team:** Kofi Asante-Mensah (Android Chapter Lead) + 6 engineers  
**Stage coordinator:** Marcus Andersson (VP Mobile)  
**Reference documents:** `stage-4-implementation-plan/IMPLEMENTATION-PLAN.md` · `GANTT.md`  
**Stage 5 plans:** `stage-5-development/phase-{1-5}-*/`

---

## 9. Key Personnel for This Project

| Role                       | Person                | Responsibility                                             |
| :------------------------- | :-------------------- | :--------------------------------------------------------- |
| CPO (Stage 0–1 author)     | Marcus Tran-Yoshida   | PRD owner                                                  |
| CTO (Stage 3–5 lead)       | Dr. Kenji Nakamura    | Architecture, Implementation Plan, Stage 5 oversight       |
| CIO (Stage 3 co-lead)      | Dr. Priya Mehta       | ADRs, TSD, security architecture                           |
| CDO (Stage 2 + design)     | Yuki Tanaka-Chen      | Prototype, IDS, Filter Style Guide, image thumbnails       |
| CSO (Stage 1 SRD + SR-007) | Dr. Sarah Chen        | SRD, security review, token runbook, SIS                   |
| Android Chapter Lead       | Kofi Asante-Mensah    | Stage 5 implementation owner                               |
| VP Mobile (coordinator)    | Marcus Andersson      | Stage 5 coordination                                       |
| Test Lead                  | Priscilla Oduya       | Stage 7 automated testing, TAD co-author                   |
| VP Quality (TAD author)    | Aisha Patel           | Test Architecture Document                                 |
| CTO-L (Stage 9)            | Dr. Amara Osei-Mensah | Translation production (English-only at v1.0)              |
| Client                     | Party A               | Token rotation, URL restriction, image generation (Gemini) |

---

## 10. Monitoring System (Mandatory from Stage 4 Onward)

Three-layer Progress Monitoring & Recovery System — initialized 2026-06-02.

| Layer | File                      | Purpose                                            | Update Cadence      |
| ----- | ------------------------- | -------------------------------------------------- | ------------------- |
| 1     | `monitoring/progress.md`  | Real-time pipeline state, resume point             | Every session       |
| 2     | `monitoring/sessions/`    | Session audit trail (`session-YYYYMMDD-HHMMSS.md`) | End of each session |
| 3     | `monitoring/checkpoints/` | Machine-readable gate records (JSON)               | On each gate pass   |

**Spec:** `company/pipeline/mobile-development/monitoring.md`

Always update `progress.md` at the end of any work session in this project.

---

## 11. ADR and Document Index

| Document                       | Path                                                                      | Status                                   |
| :----------------------------- | :------------------------------------------------------------------------ | :--------------------------------------- |
| PRD v1                         | `stage-1-requirements/PRD.md`                                             | ✅ Approved — locked                     |
| SRD v1                         | `stage-1-requirements/SRD.md`                                             | ✅ Approved — locked                     |
| SOW + Attribution Checklist    | `stage-1-requirements/SOW-attribution.md`                                 | ✅ Approved                              |
| IDS v1.1                       | `stage-2-prototype-ids/IDS.md`                                            | ✅ Approved                              |
| Filter Style Guide v1.1        | `stage-2-prototype-ids/filter-style-guide.md`                             | ✅ Approved — binding intensity ceilings |
| ADR-001: Platform Strategy     | `stage-3-architecture/adrs/ADR-001-platform-strategy.md`                  | ✅ Locked                                |
| ADR-002: Architecture Pattern  | `stage-3-architecture/adrs/ADR-002-architecture-pattern.md`               | ✅ Locked                                |
| ADR-003: AGSL Filter Engine    | `stage-3-architecture/adrs/ADR-003-agsl-filter-engine.md`                 | ✅ Locked                                |
| ADR-004: Data Layer            | `stage-3-architecture/adrs/ADR-004-data-layer.md`                         | ✅ Locked                                |
| ADR-005: String Key Taxonomy   | `stage-3-architecture/adrs/ADR-005-string-key-taxonomy.md`                | ✅ Locked                                |
| ADR-006–009: Security Suite    | `stage-3-architecture/adrs/ADR-006–ADR-009`                               | ✅ Locked                                |
| TSD v1.0                       | `stage-3-architecture/TSD.md`                                             | ✅ Locked                                |
| Stage 3 Transition Summary     | `stage-3-architecture/gate/STAGE-3-TRANSITION-SUMMARY.md`                 | ✅ With client responses                 |
| SR-007 Token Policy (draft)    | `stage-3-architecture/security/sr-007-token-policy.md`                    | 🗂 Superseded by sr-007-token-runbook.md |
| SR-007 Token Runbook           | `stage-3-architecture/security/sr-007-token-runbook.md`                   | ✅ Complete                              |
| SIS.md                         | `stage-3-architecture/security/SIS.md`                                    | ✅ Complete — CSO + CTO signed           |
| ADR-004-addendum-01 (draft)    | `stage-3-architecture/adrs/ADR-004-addendum-01-*.md`                      | 🔵 DRAFT — UNSIGNED (SIS-OI-002)         |
| Implementation Plan            | `stage-4-implementation-plan/IMPLEMENTATION-PLAN.md`                      | ✅ Approved — CEO gate 2026-06-06        |
| Gantt Chart                    | `stage-4-implementation-plan/GANTT.md`                                    | ✅ Approved — CEO gate 2026-06-06        |
| RTM (71 requirements)          | `stage-4-implementation-plan/RTM.md`                                      | ✅ Approved — CEO gate 2026-06-06        |
| Test Architecture Document     | `stage-4-implementation-plan/TEST-ARCHITECTURE-DOCUMENT.md`               | ✅ Approved — CEO gate 2026-06-06        |
| Phase 1–5 Implementation Plans | `stage-5-development/phase-*/`                                            | ✅ Complete — Stage 5 DONE               |
| CTO Review Memo                | `stage-5-development/phase-5-integration-polish/CTO-REVIEW-MEMO.md`       | ✅ CTO signed                            |
| Smoke Test Report (R1–R6)      | `stage-5-development/phase-5-integration-polish/smoke-test-report.md`     | ✅ PASS (3 configs)                      |
| Performance Benchmark Report   | `stage-5-development/phase-5-integration-polish/perf-benchmark-report.md` | ✅ Complete                              |

---

## 12. Guardrails for Agents Working in This Project

1. **Technology Decision Lock is non-negotiable.** Any stack change request at Stage 4/5+ is
   invalid unless a new ADR is filed and full Stage 3 re-entry is approved by the User.

2. **Never edit locked ADRs or the TSD.** Create addendum documents (`ADR-NNN-addendum.md`)
   for corrections; do not silently overwrite.

3. **`landmarks.json` schema is PRODUCTION-locked.** Do not add, remove, or rename fields
   without a formal ADR-004 addendum. The `mapboxIconId` field is `String = ""` (non-null).

4. **`kapt(...)` is forbidden.** All annotation processing must use `ksp(...)`. This applies to
   Hilt and any other annotation processor added to the project.

5. **Mapbox SDK version `11.24.3` is an exact pin.** Do not bump it without a new ADR + Stage 3
   re-entry.

6. **Filter Style Guide intensity ceilings are binding.** The CDO's per-filter intensity limits
   in `stage-2-prototype-ids/filter-style-guide.md` cap the AGSL implementation. Do not exceed them.

7. **Zero hardcoded strings.** `HardcodedText` lint is a CI blocker from Stage 5 onward. All
   user-visible text must go in `strings.xml` with dot-notation key taxonomy (ADR-005).

8. **PRD + SRD travel as a pair.** Any change to one requires updating the other and Stage 1
   re-entry with CEO approval.

9. **Respect stage gates.** Stage 6 (Architecture & Conformance Review) is the next gate.
   Coordinator: Marcus Andersson (VP Mobile). Open items: SIS-OI-001, SIS-OI-002, SIS-OI-003
   (see §6). Stage 6 requires CTO + full review panel (see pipeline.md).

10. **Multi-agent work uses git worktree isolation.** Branch naming: `agent/<role>/<task>`.
    Commit subjects: `agent/<name>: <verb-phrase>` with a hyphen-bulleted body (single-line
    commits are a P2 defect). Full spec:
    `core-component-00/multi-agent-engineering/fundamentals/git-worktree-orchestration.md`

---

## 13. Where to Look

| I need…                                        | Go to                                                        |
| :--------------------------------------------- | :----------------------------------------------------------- |
| Current pipeline state + resume point          | `monitoring/progress.md`                                     |
| Full product requirements                      | `stage-1-requirements/PRD.md`                                |
| Security requirements                          | `stage-1-requirements/SRD.md`                                |
| Visual design spec + filter intensity ceilings | `stage-2-prototype-ids/IDS.md` · `filter-style-guide.md`     |
| Architecture decisions (all locked)            | `stage-3-architecture/adrs/` + `stage-3-architecture/TSD.md` |
| UML diagrams                                   | `stage-3-architecture/uml/`                                  |
| Implementation task list + owner assignments   | `stage-4-implementation-plan/IMPLEMENTATION-PLAN.md`         |
| Stage 5 schedule                               | `stage-4-implementation-plan/GANTT.md`                       |
| Full requirement coverage map                  | `stage-4-implementation-plan/RTM.md`                         |
| Test strategy + coverage targets               | `stage-4-implementation-plan/TEST-ARCHITECTURE-DOCUMENT.md`  |
| Landmark data (350 entries, DRAFT)             | `resources/data/landmarks.json`                              |
| All stage gate records                         | `monitoring/checkpoints/`                                    |
| Stage 0 research + Q&A resolutions             | `telescope/2026-05-28-mapaper-requirements-investigation/`   |
| Mobile pipeline rules                          | `company/pipeline/mobile-development/pipeline.md`            |

---

_Maintained by: CTO Dr. Kenji Nakamura · CPO Marcus Tran-Yoshida_  
_Authority: `AGENTS.md` §4.4 · `company/pipeline/mobile-development/pipeline.md`_

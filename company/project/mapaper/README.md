# MAPAPER — Project Index

| Field              | Value                                                                                                               |
| :----------------- | :------------------------------------------------------------------------------------------------------------------ |
| **Project ID**     | MAPAPER-001                                                                                                         |
| **Project Name**   | MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)                                                       |
| **Package**        | `io.dev.mapaper`                                                                                                    |
| **Client**         | Party A (Client #1)                                                                                                 |
| **Pipeline**       | Mobile Development Pipeline (Android-only — Track A FULL)                                                           |
| **Branch**         | `company/dev/mapaper`                                                                                               |
| **Stage 1 Entry**  | 2026-05-29                                                                                                          |
| **Current Stage**  | Stage 6 — Architecture & Conformance Review · **IN PROGRESS** · Phase 6E ✅ COMPLETE · Phase 6F ⚪ Pending sign-off |
| **Stage 2 Exit**   | 2026-06-05 — Party A + CEO approved                                                                                 |
| **Stage 3 Entry**  | 2026-06-05                                                                                                          |
| **Stage 3 Exit**   | 2026-06-06 — CEO (Peter Chen) approved · Technology Decision Locked                                                 |
| **Stage 4 Entry**  | 2026-06-06                                                                                                          |
| **Stage 4 Exit**   | 2026-06-06 — CEO (Peter Chen) approved                                                                              |
| **Stage 5 Entry**  | 2026-06-06                                                                                                          |
| **Stage 5 Exit**   | 2026-06-13 — Stage 5 COMPLETE · HEAD `2776651`                                                                      |
| **Stage Owner**    | CTO Dr. Kenji Nakamura · CDO Yuki Tanaka-Chen · CIO Dr. Priya Mehta                                                 |
| **Stage 0 Source** | `telescope/2026-05-28-mapaper-requirements-investigation/`                                                          |

---

## Stage Deliverables

| Stage | Deliverable                            | Path                                                                      | Status                                                |
| :---- | :------------------------------------- | :------------------------------------------------------------------------ | :---------------------------------------------------- |
| 0     | Research Report                        | `telescope/…/research-report.md`                                          | ✅ Complete                                           |
| 0     | Q&A Document (22 Q resolved)           | `telescope/…/qa-document.md`                                              | ✅ Complete                                           |
| 0     | landmarks.json (350 entries, DRAFT)    | `telescope/…/landmarks/landmarks.json`                                    | ✅ DRAFT (spikes pending)                             |
| 1     | PRD v1                                 | `stage-1-requirements/PRD.md`                                             | ✅ Approved — CEO gate cleared 2026-05-31             |
| 1     | SRD v1                                 | `stage-1-requirements/SRD.md`                                             | ✅ Approved — CEO gate cleared 2026-05-31             |
| 1     | SOW + Mapbox Attribution Checklist     | `stage-1-requirements/SOW-attribution.md`                                 | ✅ Approved — CEO gate cleared 2026-05-31             |
| 1     | CTO Stage 1 Review                     | `stage-1-requirements/reviews/REVIEW-CTO.md`                              | ✅ APPROVED WITH REVISIONS — applied                  |
| 1     | CIO Stage 1 Review                     | `stage-1-requirements/reviews/REVIEW-CIO.md`                              | ✅ APPROVED WITH REVISIONS — applied                  |
| 2     | Web Prototype (Cartographic Luxe)      | `stage-2-prototype-ids/prototype.html`                                    | ✅ Approved — Party A + CEO 2026-06-05                |
| 2     | Prototype Wireframes + Annotations     | `stage-2-prototype-ids/prototype.md`                                      | ✅ Approved — Party A + CEO 2026-06-05                |
| 2     | Interaction Design Specification       | `stage-2-prototype-ids/IDS.md`                                            | ✅ Approved — Party A + CEO 2026-06-05                |
| 2     | Filter Style Guide                     | `stage-2-prototype-ids/filter-style-guide.md`                             | ✅ Approved — Party A + CEO 2026-06-05                |
| 2     | Landmark Images (214 / 350)            | `resources/images/`                                                       | 🟡 Partial — 61.14% complete, Gemini pipeline ongoing |
| 3     | ADR-001: Platform Strategy             | `stage-3-architecture/adrs/ADR-001-platform-strategy.md`                  | ✅ Approved — CEO gate 2026-06-06 · Locked            |
| 3     | ADR-002: Architecture Pattern          | `stage-3-architecture/adrs/ADR-002-architecture-pattern.md`               | ✅ Approved — CEO gate 2026-06-06 · Locked            |
| 3     | ADR-003: AGSL Filter Engine            | `stage-3-architecture/adrs/ADR-003-agsl-filter-engine.md`                 | ✅ Approved — CEO gate 2026-06-06 · Locked            |
| 3     | ADR-004: Data Layer                    | `stage-3-architecture/adrs/ADR-004-data-layer.md`                         | ✅ Approved — CEO gate 2026-06-06 · Locked            |
| 3     | ADR-005: String Key Taxonomy           | `stage-3-architecture/adrs/ADR-005-string-key-taxonomy.md`                | ✅ Approved — CEO gate 2026-06-06 · Locked            |
| 3     | ADR-006–009: Security Suite            | `stage-3-architecture/adrs/ADR-006–ADR-009`                               | ✅ Approved — CEO gate 2026-06-06 · Locked            |
| 3     | UML Class Diagram                      | `stage-3-architecture/uml/class-diagram.md`                               | ✅ Approved — CEO gate 2026-06-06                     |
| 3     | UML Component Diagram                  | `stage-3-architecture/uml/component-diagram.md`                           | ✅ Approved — CEO gate 2026-06-06                     |
| 3     | UML Sequence Diagrams (×3)             | `stage-3-architecture/uml/sequence-*.md`                                  | ✅ Approved — CEO gate 2026-06-06                     |
| 3     | Technology Selection Document (TSD)    | `stage-3-architecture/TSD.md`                                             | ✅ Approved — CEO gate 2026-06-06 · Locked            |
| 3     | Stage Transition Summary               | `stage-3-architecture/gate/STAGE-3-TRANSITION-SUMMARY.md`                 | ✅ Updated with client responses 2026-06-06           |
| 3     | SR-007 Token-Handling Policy           | `stage-3-architecture/security/sr-007-token-policy.md`                    | 🔵 Draft initiated 2026-06-06 · CSO to finalize       |
| 4     | Coding Implementation Plan             | `stage-4-implementation-plan/IMPLEMENTATION-PLAN.md`                      | ✅ Approved — CEO gate 2026-06-06                     |
| 4     | Gantt Chart                            | `stage-4-implementation-plan/GANTT.md`                                    | ✅ Approved — CEO gate 2026-06-06                     |
| 4     | Requirements Traceability Matrix (RTM) | `stage-4-implementation-plan/RTM.md`                                      | ✅ Approved — CEO gate 2026-06-06                     |
| 4     | Test Architecture Document (TAD)       | `stage-4-implementation-plan/TEST-ARCHITECTURE-DOCUMENT.md`               | ✅ Approved — CEO gate 2026-06-06                     |
| 5     | Android Codebase (4 modules, R1–R6)    | `stage-5-development/codebase/`                                           | ✅ Complete — HEAD `2776651`                          |
| 5     | Phase 1–5 Implementation Plans         | `stage-5-development/phase-*/`                                            | ✅ Complete                                           |
| 5     | Security Implementation Spec (SIS.md)  | `stage-3-architecture/security/SIS.md`                                    | ✅ Complete — CSO + CTO signed                        |
| 5     | SR-007 Token Runbook                   | `stage-3-architecture/security/sr-007-token-runbook.md`                   | ✅ Complete                                           |
| 5     | CTO Review Memo                        | `stage-5-development/phase-5-integration-polish/CTO-REVIEW-MEMO.md`       | ✅ Complete — CTO signed                              |
| 5     | Smoke Test Report (R1–R6)              | `stage-5-development/phase-5-integration-polish/smoke-test-report.md`     | ✅ PASS (3 configs)                                   |
| 5     | Performance Benchmark Report           | `stage-5-development/phase-5-integration-polish/perf-benchmark-report.md` | ✅ Complete                                           |
| 6     | Stage 6 Implementation Plan            | `stage-6-code-review/STAGE-6-IMPLEMENTATION-PLAN.md`                      | ✅ Complete — plan authored 2026-06-14                |
| 6     | Defect Report (24 defects)             | `stage-6-code-review/DEFECT-REPORT.md`                                    | 🔵 In Progress — Phase 6F sign-off pending            |
| 6     | Red Team Review                        | `stage-6-code-review/RED-TEAM-REVIEW.md`                                  | ✅ Complete — CSO Dr. Sarah Chen + Sana Khoury        |
| 6     | Phase 6D Remediation Plan              | `stage-6-code-review/PHASE-6D-REMEDIATION-PLAN.md`                        | ✅ COMPLETE — 22 Phase 6B defects remediated          |
| 6     | Demo Screenshots (36 files)            | `stage-6-code-review/screenshots/`                                        | ✅ Complete — D1–D13 evidence captured 2026-06-15     |
| 6     | Stage 6 Transition Summary             | `stage-6-code-review/STAGE-6-TRANSITION-SUMMARY.md`                       | ⚪ Pending — Phase 6F                                 |

---

## Stage 3 Gate Criteria

| Criterion                                                                 | Status                                                   |
| :------------------------------------------------------------------------ | :------------------------------------------------------- |
| Platform Strategy ADR authored (CTO Dr. Kenji Nakamura)                   | ✅ Complete                                              |
| Architecture Pattern ADR authored (CTO)                                   | ✅ Complete                                              |
| AGSL Filter Engine ADR authored (CIO Dr. Priya Mehta)                     | ✅ Complete                                              |
| Data Layer ADR authored — landmarks.json schema PRODUCTION-locked (CIO)   | ✅ Complete                                              |
| String Key Taxonomy ADR authored (CIO)                                    | ✅ Complete                                              |
| Security Architecture ADRs authored × 4 (CIO)                             | ✅ Complete                                              |
| UML Class Diagram complete (CTO)                                          | ✅ Complete                                              |
| UML Component Diagram complete (CTO)                                      | ✅ Complete                                              |
| UML Sequence Diagrams complete × 3 (CTO)                                  | ✅ Complete                                              |
| Technology Selection Document (TSD) complete (CIO)                        | ✅ Complete                                              |
| CTO + CIO joint review — both branches merged                             | ✅ Complete                                              |
| CEO (Peter Chen) gate approval — **Technology Decision Lock on approval** | ✅ Approved 2026-06-06 · Technology Decision Lock ACTIVE |

---

## Stage 4 Gate Criteria

| Criterion                                                         | Status                 |
| :---------------------------------------------------------------- | :--------------------- |
| Implementation Plan covers all PRD/SRD IDs and UML elements       | ✅ Complete            |
| Gantt chart included with weekly milestones                       | ✅ Complete            |
| Personnel assignments explicitly named per task                   | ✅ Complete            |
| Progress sync protocol documented                                 | ✅ Complete            |
| RTM achieves 100% requirement coverage (71/71 requirements)       | ✅ Complete            |
| SIS referenced in CI/CD readiness section                         | ✅ Complete            |
| Technology decision registry compliant with all 9 ADRs + TSD      | ✅ Complete            |
| CEO (Peter Chen) gate approval — Technology Decision Lock remains | ✅ Approved 2026-06-06 |

---

## Stage 2 Gate Criteria

| Criterion                                                          | Status                 |
| :----------------------------------------------------------------- | :--------------------- |
| Web prototype (Cartographic Luxe v2.0) built and delivered         | ✅ Complete            |
| Prototype wireframes and annotations complete                      | ✅ Complete            |
| Interaction Design Specification (IDS) complete                    | ✅ Complete            |
| Filter Style Guide complete                                        | ✅ Complete            |
| Spike Q-VP-1: optimal viewing angles for all 350 landmarks curated | ✅ Complete            |
| Verification Mode overlay (Shift+Alt+V) implemented and tested     | ✅ Complete            |
| All verification-phase bugs resolved                               | ✅ Complete            |
| Party A gate approval                                              | ✅ Approved 2026-06-05 |
| CEO gate approval                                                  | ✅ Approved 2026-06-05 |

---

## Stage 1 Gate Criteria

| Criterion                                       | Status                           |
| :---------------------------------------------- | :------------------------------- |
| Target platform confirmed (Android-only)        | ✅ Confirmed (Stage 0 · Party A) |
| CTO + CIO review complete and revisions applied | ✅ Complete (2026-05-29)         |
| PRD finalised — no further revisions pending    | ✅ (pending CEO confirmation)    |
| SRD finalised — no further revisions pending    | ✅ (pending CEO confirmation)    |
| PRD + SRD archived as paired artifact           | ✅ Approved — CEO gate cleared   |

---

## Directory Structure

```
mapaper/
├── README.md                              ← This file — project index
├── resources/                             ← Shared project assets
│   ├── README.md                          ← Asset inventory + generation status
│   ├── user-image-generation-prompt.txt   ← Gemini generation prompt + style reference
│   ├── images/                            ← Landmark thumbnail images (AI-generated)
│   │   └── CL-{id}.png                   ← Named by landmark ID (49 generated / 350 total)
│   └── data/                              ← Landmark dataset
│       └── landmarks.json                 ← 350-entry landmark dataset (DRAFT)
├── monitoring/                            ← Progress Monitoring & Recovery System
│   ├── progress.md                        ← Layer 1: real-time pipeline state
│   ├── sessions/                          ← Layer 2: session audit trails
│   └── checkpoints/                       ← Layer 3: machine-readable milestones
├── stage-1-requirements/                  ← Stage 1 deliverables
│   ├── PRD.md · SRD.md · SOW-attribution.md
│   └── reviews/REVIEW-CTO.md · REVIEW-CIO.md
├── stage-2-prototype-ids/                 ← Stage 2 deliverables (approved)
│   ├── prototype.html · prototype.md      ← Interactive prototype + wireframes
│   ├── IDS.md · filter-style-guide.md     ← Interaction Design Spec + Filter Guide
│   └── spikes/spike-qvp1-landmark-params.md ← Q-VP-1 validation spike
├── stage-4-implementation-plan/          ← Stage 4 deliverables (CEO-approved 2026-06-06)
│   ├── IMPLEMENTATION-PLAN.md            ← Coding Implementation Plan (CTO Dr. Kenji Nakamura)
│   ├── GANTT.md                          ← Gantt chart — 11-week Stage 5 timeline
│   ├── RTM.md                            ← Requirements Traceability Matrix (71 requirements)
│   └── TEST-ARCHITECTURE-DOCUMENT.md    ← Test Architecture Document (VP Quality)
├── stage-5-development/                  ← Stage 5 deliverables (COMPLETE — HEAD 2776651)
│   ├── phase-1-foundation/               ← Foundation plan + phase log
│   ├── phase-2-data-domain/              ← Data+Domain layer plan
│   ├── phase-3-presentation/             ← Presentation layer plan
│   ├── phase-4-save-set/                 ← Save+Set + Onboarding plan
│   └── phase-5-integration-polish/       ← Integration+Polish plan + CTO memo + smoke test + perf
├── stage-6-code-review/                  ← Stage 6 deliverables (IN PROGRESS — Phase 6F pending)
│   ├── STAGE-6-IMPLEMENTATION-PLAN.md
│   ├── DEFECT-REPORT.md                  ← 24 defects; Phase 6E CDO inspection report
│   ├── RED-TEAM-REVIEW.md
│   ├── PHASE-6D-REMEDIATION-PLAN.md
│   ├── VERSION-VERIFICATION-EVIDENCE.md
│   └── screenshots/                      ← 36 PNG files (D1–D13 evidence)
└── stage-3-architecture/                  ← Stage 3 deliverables (CEO gate approved)
    ├── adrs/                              ← Architecture Decision Records
    │   ├── ADR-001-platform-strategy.md
    │   ├── ADR-002-architecture-pattern.md
    │   ├── ADR-003-agsl-filter-engine.md
    │   ├── ADR-004-data-layer.md
    │   ├── ADR-005-string-key-taxonomy.md
    │   ├── ADR-006-security-crypto.md
    │   ├── ADR-007-security-storage.md
    │   ├── ADR-008-security-api-key.md
    │   └── ADR-009-security-pinning.md
    ├── uml/                               ← UML Engineering Package
    │   ├── class-diagram.md
    │   ├── component-diagram.md
    │   ├── sequence-landmark-navigation.md
    │   ├── sequence-filter-application.md
    │   └── sequence-wallpaper-save.md
    ├── TSD.md                             ← Technology Selection Document (CEO-approved, locked)
    ├── gate/                              ← Stage 3 gate artifacts
    │   └── STAGE-3-TRANSITION-SUMMARY.md ← Stage gate record + client responses
    └── security/                          ← Security policy documents
        └── sr-007-token-policy.md         ← Mapbox token-handling policy (SR-007 draft)
```

## Monitoring System

Progress Monitoring & Recovery System (three-layer) — mandatory from Stage 4; initialized 2026-06-02.

| Layer | File                                               | Purpose                                                         |
| :---- | :------------------------------------------------- | :-------------------------------------------------------------- |
| 1     | `monitoring/progress.md`                           | Real-time pipeline state (working memory)                       |
| 2     | `monitoring/sessions/session-YYYYMMDD-HHMMSS.md`   | Session audit trails (episodic memory) — 44 sessions total      |
| 3     | `monitoring/checkpoints/stage1-gate-approved.json` | Stage 1 gate approval record                                    |
| 3     | `monitoring/checkpoints/stage2-gate-approved.json` | Stage 2 gate approval record                                    |
| 3     | `monitoring/checkpoints/stage3-gate-approved.json` | Stage 3 gate approval record — Technology Decision Lock ACTIVE  |
| 3     | `monitoring/checkpoints/stage4-gate-approved.json` | Stage 4 gate approval record — CEO Peter Chen 2026-06-06        |
| 3     | `monitoring/checkpoints/stage5-gate-approved.json` | Stage 5 completion record — HEAD `2776651`, all exit gates PASS |

**Spec:** `company/pipeline/mobile-development/monitoring.md`

---

## Key References

- **Stage 0 package:** `telescope/2026-05-28-mapaper-requirements-investigation/README.md`
- **Pipeline rules:** `company/pipeline/mobile-development/pipeline.md`
- **Personnel roster:** `company/library/overview/personnel.md`

---

**Maintained By:** CTO Dr. Kenji Nakamura · CPO Marcus Tran-Yoshida
**Authority:** `AGENTS.md` § 4.4 · `company/pipeline/mobile-development/pipeline.md`

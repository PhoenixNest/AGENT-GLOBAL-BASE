# MAPAPER — Project Index

| Field              | Value                                                                                         |
| :----------------- | :-------------------------------------------------------------------------------------------- |
| **Project ID**     | MAPAPER-001                                                                                   |
| **Project Name**   | MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)                                 |
| **Package**        | `io.dev.mapaper`                                                                              |
| **Client**         | Party A (Client #1)                                                                           |
| **Pipeline**       | Mobile Development Pipeline (Android-only — Track A FULL)                                     |
| **Branch**         | `company/dev/mapaper`                                                                         |
| **Stage 1 Entry**  | 2026-05-29                                                                                    |
| **Current Stage**  | Stage 2 — PRD → Web Prototype + IDS · **Gate Review (Verification Phase — approval pending)** |
| **Stage Owner**    | CPO Marcus Tran-Yoshida (PRD) · CSO Dr. Sarah Chen (SRD)                                      |
| **Stage 0 Source** | `telescope/2026-05-28-mapaper-requirements-investigation/`                                    |

---

## Stage Deliverables

| Stage | Deliverable                         | Path                                          | Status                                    |
| :---- | :---------------------------------- | :-------------------------------------------- | :---------------------------------------- |
| 0     | Research Report                     | `telescope/…/research-report.md`              | ✅ Complete                               |
| 0     | Q&A Document (22 Q resolved)        | `telescope/…/qa-document.md`                  | ✅ Complete                               |
| 0     | landmarks.json (350 entries, DRAFT) | `telescope/…/landmarks/landmarks.json`        | ✅ DRAFT (spikes pending)                 |
| 1     | PRD v1                              | `stage-1-requirements/PRD.md`                 | ✅ Approved — CEO gate cleared 2026-05-31 |
| 1     | SRD v1                              | `stage-1-requirements/SRD.md`                 | ✅ Approved — CEO gate cleared 2026-05-31 |
| 1     | SOW + Mapbox Attribution Checklist  | `stage-1-requirements/SOW-attribution.md`     | ✅ Approved — CEO gate cleared 2026-05-31 |
| 1     | CTO Stage 1 Review                  | `stage-1-requirements/reviews/REVIEW-CTO.md`  | ✅ APPROVED WITH REVISIONS — applied      |
| 1     | CIO Stage 1 Review                  | `stage-1-requirements/reviews/REVIEW-CIO.md`  | ✅ APPROVED WITH REVISIONS — applied      |
| 2     | Web Prototype (Cartographic Luxe)   | `stage-2-prototype-ids/prototype.html`        | 🟠 Gate Review — awaiting Party A + CEO   |
| 2     | Prototype Wireframes + Annotations  | `stage-2-prototype-ids/prototype.md`          | 🟠 Gate Review                            |
| 2     | Interaction Design Specification    | `stage-2-prototype-ids/IDS.md`                | 🟠 Gate Review                            |
| 2     | Filter Style Guide                  | `stage-2-prototype-ids/filter-style-guide.md` | 🟠 Gate Review                            |

---

## Stage 2 Gate Criteria

| Criterion                                                          | Status      |
| :----------------------------------------------------------------- | :---------- |
| Web prototype (Cartographic Luxe v2.0) built and delivered         | ✅ Complete |
| Prototype wireframes and annotations complete                      | ✅ Complete |
| Interaction Design Specification (IDS) complete                    | ✅ Complete |
| Filter Style Guide complete                                        | ✅ Complete |
| Spike Q-VP-1: optimal viewing angles for all 350 landmarks curated | ✅ Complete |
| Verification Mode overlay (Shift+Alt+V) implemented and tested     | ✅ Complete |
| All verification-phase bugs resolved                               | ✅ Complete |
| Party A gate approval                                              | ⏳ Pending  |
| CEO gate approval                                                  | ⏳ Pending  |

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
├── monitoring/                            ← Progress Monitoring & Recovery System
│   ├── progress.md                        ← Layer 1: real-time pipeline state
│   ├── sessions/                          ← Layer 2: session audit trails
│   └── checkpoints/                       ← Layer 3: machine-readable milestones
├── stage-1-requirements/                  ← Stage 1 deliverables
│   ├── PRD.md · SRD.md · SOW-attribution.md
│   └── reviews/REVIEW-CTO.md · REVIEW-CIO.md
└── stage-2-prototype-ids/                 ← Stage 2 deliverables
    ├── prototype.html · prototype.md      ← Interactive prototype + wireframes
    ├── IDS.md · filter-style-guide.md     ← Interaction Design Spec + Filter Guide
    ├── data/landmarks.json                ← 350-entry landmark dataset (DRAFT)
    └── spikes/spike-qvp1-landmark-params.md ← Q-VP-1 validation spike
```

## Monitoring System

Progress Monitoring & Recovery System (three-layer) — mandatory from Stage 4; initialized 2026-06-02.

| Layer | File                                               | Purpose                                   |
| :---- | :------------------------------------------------- | :---------------------------------------- |
| 1     | `monitoring/progress.md`                           | Real-time pipeline state (working memory) |
| 2     | `monitoring/sessions/session-20260602-120000.md`   | Session audit trail (episodic memory)     |
| 3     | `monitoring/checkpoints/stage1-gate-approved.json` | Stage 1 gate approval record              |
| 3     | `monitoring/checkpoints/stage2-gate-review.json`   | Stage 2 verification-phase snapshot       |

**Spec:** `company/pipeline/mobile-development/monitoring.md`

---

## Key References

- **Stage 0 package:** `telescope/2026-05-28-mapaper-requirements-investigation/README.md`
- **Pipeline rules:** `company/pipeline/mobile-development/pipeline.md`
- **Personnel roster:** `company/library/overview/personnel.md`

---

**Maintained By:** CTO Dr. Kenji Nakamura · CPO Marcus Tran-Yoshida
**Authority:** `AGENTS.md` § 4.4 · `company/pipeline/mobile-development/pipeline.md`

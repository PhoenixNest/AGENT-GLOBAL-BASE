# Pipeline Progress — MAPAPER

## Current State

- **Stage:** 3 (Architecture — UML Engineering Package)
- **Stage Progress:** 0% (architecture phase begun — multi-agent swarm active)
- **Platform Strategy:** Android-only
- **Status:** In Progress
- **Last Updated:** 2026-06-05 00:00:00 UTC
- **Session ID:** session-20260605-000000

## Stage Status

| Stage | Name                       | Status         | Entry Date | Exit Date  | Artifacts Produced                                                                                                                                           | User Approval?         |
| ----- | -------------------------- | -------------- | ---------- | ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------ | ---------------------- |
| 0     | Problem Validation         | ✅ Complete    | 2026-05-28 | 2026-05-28 | Research Report, Q&A Doc (22 Q), landmarks.json (350 entries DRAFT)                                                                                          | ❌ No                  |
| 1     | Requirements               | ✅ Complete    | 2026-05-29 | 2026-05-31 | PRD v1, SRD v1, SOW-attribution.md, REVIEW-CTO.md, REVIEW-CIO.md                                                                                             | ✅ Yes                 |
| 2     | Prototype + IDS            | ✅ Complete    | 2026-05-31 | 2026-06-05 | prototype.html (Cartographic Luxe v2.0), prototype.md, IDS.md, filter-style-guide.md, spike-qvp1-landmark-params.md, resources/ (49 images + landmarks.json) | ✅ Approved 2026-06-05 |
| 3     | Architecture               | 🟡 In Progress | 2026-06-05 | —          | —                                                                                                                                                            | ✅ Yes                 |
| 4     | Implementation Plan        | ⚪ Pending     | —          | —          | —                                                                                                                                                            | ✅ Yes                 |
| 5     | Development                | ⚪ Pending     | —          | —          | —                                                                                                                                                            | ❌ No                  |
| 6     | Arch. & Conformance Review | ⚪ Pending     | —          | —          | —                                                                                                                                                            | ✅ Yes                 |
| 7     | Automated Testing          | ⚪ Pending     | —          | —          | —                                                                                                                                                            | ✅ Yes                 |
| 8     | Integrity Verification     | ⚪ Pending     | —          | —          | —                                                                                                                                                            | ❌ No                  |
| 9     | Translation Production     | ⚪ Pending     | —          | —          | —                                                                                                                                                            | ❌ No                  |
| 9.5   | Internal Dogfood           | ⚪ Pending     | —          | —          | —                                                                                                                                                            | ❌ No                  |
| 10    | Release Readiness          | ⚪ Pending     | —          | —          | —                                                                                                                                                            | ✅ Yes                 |
| 11    | Live Operations            | —              | —          | —          | —                                                                                                                                                            | ⚠️ QBR                 |

## Current Stage Details (Stage 3 — Architecture)

### Platform Progress (Stage 5 only)

> N/A — Stage 5 not active.

```
Stage 3: Architecture — UML Engineering Package (In Progress)
Overall: 0%
├── Track A Android — Architecture phase (multi-agent: CTO + CIO)
├── Track B iOS — N/A (Android-only project)
└── Track C Cross-Platform — N/A (Android-only project)
```

### Cross-Track Dependencies (Stage 5 only)

> N/A — Stage 5 not active.

### Stage 2 Completed Artifacts

- [x] Web prototype (Cartographic Luxe v2.0) built and delivered (`prototype.html`)
- [x] Prototype wireframes and annotations documented (`prototype.md`)
- [x] Interaction Design Specification authored (`IDS.md`)
- [x] Filter Style Guide produced (`filter-style-guide.md`)
- [x] Spike Q-VP-1: landmark viewing angle parameters validated (`spike-qvp1-landmark-params.md`)
- [x] CDO Material Design 3 redesign with dynamic landmark theming applied
- [x] Verification Mode overlay (Shift+Alt+V) implemented and null-reference fixed
- [x] Canvas-tap blocker on Continue button during onboarding fixed
- [x] `</script>` in comment breaking JS block fixed
- [x] Q-VP-1 optimal viewing angles curated for all 350 landmarks
- [x] landmarks.json (350 entries) loaded in prototype via `fetch("./landmarks.json")`; 20-entry DEMO_LANDMARKS fallback for file:// environments
- [x] `adaptLandmark()` schema adapter: normalises α-3 country codes, derives gradient palette, preset, and formatted coords
- [x] `runValidationSweep()` Q-VP-1 automated check on all 350 entries at prototype startup (range check + hero-range check)
- [x] Prototype onboarding grid now draws from `featured` landmark set (not hardcoded first 9 entries)
- [x] Search extended to match `name_local` (local-language names, e.g. 東京タワー, Tour Eiffel)
- [x] Control panel auto-hide: always-on at start; 5-second timer starts on tap/touchend; suspended while finger is on screen
- [x] Attribution chip (`© Mapbox · © OpenStreetMap`) removed from map overlay (Party A feedback)
- [x] Landmark nameplate (name, city, coords) always visible — no longer gated to revealed state
- [x] Landmark switching fly animation: fixed 1-second duration, then adjusted to 1.5 seconds (Party A follow-up)
- [x] `brief` field added to all 350 landmarks.json entries (historical/construction note per entry)
- [x] `adaptLandmark()` updated to pass `brief` through to UI model
- [x] `.landmark-brief` overlay added — fades in at bottom-left when controls hide; full-width mobile, 340px desktop
- [x] Stage 2 directory restructured: `monitoring/` · `data/` · `spikes/`; `fetch` path updated
- [x] SPIKE-BRIEF-001: Phase 2 landmark brief implementation plan authored
- [x] §2.3 Extended data: yearBuilt, architect, height, area, visitorsPerYear, unescoSite, wikiUrl added to all 350 landmarks.json entries
- [x] `adaptLandmark()` extended — all 7 new fields passed through to UI model
- [x] Nameplate fact line: Est. YEAR · UNESCO WH badge shown below city/coords
- [x] Landmark panel rows: year + visitors/pax meta line added under city
- [x] Token validation: `restoreSession()` rejects non-`pk.`/`"demo"` stored tokens; `initMap()` adds secondary guard (commit `ecab3fd`)
- [x] Party A S3-round-1: `.landmark-brief` redesigned as frosted-glass card with gradient accent bar, "LANDMARK BRIEF" tag, 3-line text, and "Details ›" button wired to `openLandmarkDetail()`
- [x] Party A S3-round-1: Font upgrade — Roboto Flex replaced with DM Sans (optical-size variable, 300–700) throughout; Google Fonts URL updated
- [x] Party A S3-round-1: `.nameplate-info-btn` — `pointer-events: all` added to fix unclickable detail button (parent had `pointer-events: none`)
- [x] Party A S3-round-1: `.bottom-chrome` at 840px+ — `right: 0 → 20px`; nameplate right offsets `360px → 384px` (840px+) and `400px → 424px` (1200px+) (commits `79de49d`)
- [x] Party A S3-round-2 (three-agent swarm): Brief panel redesigned as immersive map overlay at 840px+ — card container stripped, full description text unclamped, text-shadow for readability, positioned left zone (left: 20px, right: 404px) matching nameplate visual language (`agent/ui/brief-panel`)
- [x] Party A S3-round-2 (three-agent swarm): Right-panel gradient softened at 840px+ — peak opacity 0.72 → 0.56, 4-stop natural feathered curve (`agent/ui/shadow-fix`)
- [x] Party A S3-round-2 (three-agent swarm): `.bottom-sheet` transforms to left-side panel at 840px+ — `translateX(-100%)` slide-in, full height, 400px wide, right edge rounded, drag handle hidden (`agent/ui/detail-panel`)
- [x] Party A S3-round-3 (three-agent swarm): `.bottom-chrome` shadow replaced with `radial-gradient(ellipse 110% 90% at 100% 100%)` — no left-edge intrusion, shadow concentrates at controls zone (`agent/ui/shadow-r3`)
- [x] Party A S3-round-3 (three-agent swarm): "Ambient Editorial" brief panel — bottom-left anchor (`left: 0, bottom: 0, width: min(520px, 100vw-424px)`), radial gradient from corner, `blur(10px) saturate(1.15)`, full unclamped text, amber tag (`agent/ui/brief-r3`)
- [x] Party A S3-round-3 (three-agent swarm): Day-mode adaptive text — `applyCanvasPreset()` toggles `map-light` on `#main-app`; nameplate-name → `#1c1208` dark brown + white glow; city/coords/facts dark tones (`agent/ui/daymode-text`)
- [x] Bug fix: `#main-app:not(.revealed)` → `#main-app.active:not(.revealed)` — prevents brief panel from blocking onboarding clicks at 840px+
- [x] Landmark image integration: loaded generated images (49/350) into prototype onboarding, details UI, and row swatches; history panel expanded by default

### Stage 3 In Progress

- [ ] Platform Strategy ADR (CTO Dr. Kenji Nakamura — agent/cto/stage3-uml)
- [ ] Architecture Pattern ADR (CTO — agent/cto/stage3-uml)
- [ ] AGSL Filter Engine ADR (CIO Dr. Priya Mehta — agent/cio/stage3-adr)
- [ ] Data Layer ADR (CIO — agent/cio/stage3-adr)
- [ ] String Key Taxonomy ADR (CIO — agent/cio/stage3-adr)
- [ ] Security Architecture ADRs (CIO + CSO — agent/cio/stage3-adr)
- [ ] UML Class Diagram (CTO — agent/cto/stage3-uml)
- [ ] UML Component Diagram (CTO — agent/cto/stage3-uml)
- [ ] UML Sequence Diagrams (CTO — agent/cto/stage3-uml)
- [ ] Technology Selection Document (TSD) (CIO — agent/cio/stage3-adr)

### Stage 3 Pending

- [ ] CTO + CIO joint review of all deliverables
- [ ] CEO Stage 3 gate approval
- [ ] Stage 4 entry (Implementation Plan + Gantt)
- [ ] Generate remaining 301/350 landmark images using Gemini (currently 49/350 generated, ~14.0% complete — parallel work)

## Resume Instructions

**If interrupted, resume here:**

1. Open `company/project/mapaper/stage-3-architecture/` — review in-progress ADRs and UML diagrams
2. CTO agent (`agent/cto/stage3-uml`): Platform Strategy ADR + UML Package (class, component, sequence diagrams)
3. CIO agent (`agent/cio/stage3-adr`): Architecture ADRs (AGSL, Data Layer, String Key, Security) + TSD
4. After both agents complete: CTO + CIO joint review → integrate to `company/dev/mapaper`
5. Submit UML Engineering Package to CEO for Stage 3 gate approval before proceeding to Stage 4

## Session Log

| Session ID              | Date       | Duration | Accomplishments                                                                                                                              | Next Steps                                           |
| ----------------------- | ---------- | -------- | -------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------- |
| session-20260602-120000 | 2026-06-02 | —        | Bootstrapped Progress Monitoring & Recovery System (Layers 1–3)                                                                              | Client prototype verification                        |
| session-20260602-140000 | 2026-06-02 | —        | Prototype verification: 12 camera params corrected; validation fn added; landmarks.json integrated (350 entries); Q-VP-1 sweep complete      | Await Stage 2 gate approval from Party A + CEO       |
| session-20260602-160000 | 2026-06-02 | —        | Party A feedback applied: control panel auto-hide redesign; attribution chip removed; nameplate always-visible; 1s fly animation             | CEO gate approval                                    |
| session-20260602-180000 | 2026-06-02 | —        | Fly → 1.5s; brief info (350 entries); directory restructure; SPIKE-BRIEF-001 plan authored                                                   | CEO gate approval                                    |
| session-20260603-000000 | 2026-06-03 | —        | §2.3 extended data: 7 fields × 350 entries; prototype fact line + row meta; adaptLandmark extended                                           | CEO gate approval                                    |
| session-20260603-010000 | 2026-06-03 | —        | Token validation fix (localStorage CORS bug); Party A S3-round-1: brief card redesign, DM Sans font, pointer-events fix, panel spacing       | Party A + CEO gate approval                          |
| session-20260603-020000 | 2026-06-03 | —        | Party A S3-round-2 (three-agent swarm): brief panel map overlay; shadow gradient; detail sheet → left side panel at 840px+                   | Party A + CEO gate approval                          |
| session-20260603-030000 | 2026-06-03 | —        | Party A S3-round-3 (three-agent swarm): radial shadow; Ambient Editorial brief; day-mode dark text; onboarding pointer-events bug fix        | Party A + CEO gate approval                          |
| session-20260605-164600 | 2026-06-05 | —        | Loaded landmark images (49/350) into prototype; expanded history panel; updated progress monitoring with incomplete Gemini image status      | Await Stage 2 gate approval from Party A + CEO       |
| session-20260605-000000 | 2026-06-05 | —        | Stage 2 gate APPROVED (Party A + CEO); documents updated; resources/ committed; Stage 3 begun — multi-agent swarm provisioned for UML + ADRs | Stage 3 Architecture deliverables (CTO + CIO agents) |

## Risk Flags

| Risk                                                          | Severity | Mitigation                                                                                          | Owner                   |
| ------------------------------------------------------------- | -------- | --------------------------------------------------------------------------------------------------- | ----------------------- |
| Stage 2 gate approval — RESOLVED                              | —        | Approved by Party A and CEO on 2026-06-05                                                           | CPO Marcus Tran-Yoshida |
| landmarks.json (350 entries) is DRAFT — not formally approved | Medium   | Spike Q-VP-1 viewing angles validated; formal approval pending Stage 3 entry                        | CTO Dr. Kenji Nakamura  |
| Landmark image generation (Gemini) is incomplete              | High     | Gemini per-session limits capped generation at 49/350 images (~14.0%); remaining 301 images pending | CDO Yuki Tanaka-Chen    |

## Security Gate Failures

> No CI/CD pipeline active at Stage 2. Security gate tracking begins at Stage 5.

| Gate | Failure Details | Severity | Owner | SLA | Resolved? |
| ---- | --------------- | -------- | ----- | --- | --------- |
| —    | —               | —        | —     | —   | —         |

## Technology Risk Register

> Tracks technology-specific risks: ADR compliance status, technology decision health, vendor/dependency vulnerabilities, platform SDK deprecation timelines.

| Risk                                                | ADR Reference                       | Current Status | Likelihood | Impact | Mitigation                                                                                            | Owner                  | Review Date |
| --------------------------------------------------- | ----------------------------------- | -------------- | ---------- | ------ | ----------------------------------------------------------------------------------------------------- | ---------------------- | ----------- |
| Mapbox Standard SDK v11.24.3 — breaking API changes | TSD §3 (not yet authored — Stage 3) | Monitoring     | Low        | High   | Pin SDK version in Stage 3 ADR; review Mapbox release notes before lock                               | CTO Dr. Kenji Nakamura | 2026-06-09  |
| landmarks.json 350-entry dataset — DRAFT status     | —                                   | Active         | Medium     | Medium | Spike Q-VP-1 viewing angles validated; await formal dataset approval before Stage 3 data layer design | CTO Dr. Kenji Nakamura | 2026-06-09  |

## Security Metrics (Stage 5+)

> Not yet active — security metrics tracked from Stage 5 (Development) onward.

| Metric                       | Android | iOS | KMP Shared |
| ---------------------------- | ------- | --- | ---------- |
| SRD requirements implemented | —       | N/A | N/A        |
| SAST findings (open)         | —       | N/A | N/A        |
| Dependency vulnerabilities   | —       | N/A | N/A        |
| Security review coverage     | —       | N/A | N/A        |

## Translation Progress (Stage 9)

> Not yet active — translation tracked from Stage 9 onward.

| Language | Total Strings | TM Leverage % | Post-Editing % | BLEU Score | TER Score | Linguistic QA Pass Rate | Status     |
| -------- | ------------- | ------------- | -------------- | ---------- | --------- | ----------------------- | ---------- |
| English  | —             | —             | —              | —          | —         | —                       | ⚪ Pending |
| Chinese  | —             | —             | —              | —          | —         | —                       | ⚪ Pending |
| Japanese | —             | —             | —              | —          | —         | —                       | ⚪ Pending |
| Korean   | —             | —             | —              | —          | —         | —                       | ⚪ Pending |
| French   | —             | —             | —              | —          | —         | —                       | ⚪ Pending |

### Stage 9 Checkpoint Status

> Not yet active.

| Phase                              | Status        | Owner          | Output                       |
| ---------------------------------- | ------------- | -------------- | ---------------------------- |
| String Extraction Readiness        | ☐ Not Started | Tomas Dvoracek | Pre-audit results            |
| Phase A: R&D Extraction            | ☐ Not Started | Tomas Dvoracek | STRING-EXTRACTION-HANDOFF.md |
| Phase B: TMS Translation           | ☐ Not Started | CTO-L          | Translation package          |
| Linguistic QA                      | ☐ Not Started | Linguists      | QA results per language      |
| Platform Resource Validation       | ☐ Not Started | CTO-L          | Resource file audit          |
| TRANSLATION-VERIFICATION-REPORT.md | ☐ Not Started | CTO-L          | Final report                 |

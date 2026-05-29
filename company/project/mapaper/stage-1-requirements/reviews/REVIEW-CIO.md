# CIO Stage 1 Review — MAPAPER

**Reviewer:** Dr. Priya Mehta (CIO)
**Date:** 2026-05-29
**Documents Reviewed:** PRD v1, SRD v1, SOW-attribution.md
**Verdict:** APPROVED WITH REVISIONS (P2 items — no P0/P1 blockers)

---

## Verdict Summary

Both documents are substantive and correctly grounded in the Stage 0 research findings. The SRD is particularly strong: security decisions are explicit, reasoned, and carry defined future-trigger conditions. The PRD is functionally complete for Stage 1 gate purposes. Four P2 issues were identified — two in the PRD, one cross-document inconsistency, and one in the SOW. None block the Stage 1 CEO gate, but all must be resolved before Stage 3 entry. I am signing with the expectation that the CPO, CSO, and CLO address the P2 items during the Stage 1 → Stage 2 transition window.

---

## Issues Found

| ID      | Severity | Document  | Section                                                           | Finding                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              | Required Action                                                                                                                                                                                                                                                                           |
| :------ | :------- | :-------- | :---------------------------------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| CIO-001 | P2       | PRD       | §4.6 R6                                                           | Build baseline table is incomplete. `compileSdk`, `targetSdk`, `minSdk`, `applicationId`, `namespace`, and `Project Name` are listed — but `AGP` version (8.7+), `Kotlin` version (2.0.x with K2), `Compose BOM` (latest stable), `Gradle wrapper` (8.10+), `JDK toolchain` (17), `Hilt` (latest stable), and the `Mapbox Compose extension` coordinate (`com.mapbox.maps:android-compose:11.24.3`) are absent. These are locked inputs for the Stage 3 TSD and Stage 4 Gradle baseline.                                             | CPO to add a second R6 table block — "Build Toolchain Baseline" — containing the missing coordinates from Stage 0 Finding 7. Values are already established in Stage 0; this is a documentation gap only. Owner: CPO. Deadline: before Stage 3 entry.                                     |
| CIO-002 | P2       | PRD       | §12 Dependencies                                                  | The PRD correctly lists Mapbox v11.24.3 as the pinned dependency but does not note the Mapbox v11 → v12 migration risk or the Stage 11 quarterly version-evaluation cadence. Stage 0 Finding 9 explicitly surfaced this risk. Without a PRD-level note, the CTO's Stage 4 Gantt will not budget for the Stage 11 CIO-led evaluation, and it will be treated as unplanned work.                                                                                                                                                       | CPO to add a "Dependency Risk" note beneath the Dependencies table: "Mapbox v11 line is pinned strictly. CIO-led quarterly version evaluation is a Stage 11 Live Ops recurring task; any major-version migration (v11 → v12) constitutes a Stage 3 re-entry." Owner: CPO. Before Stage 3. |
| CIO-003 | P2       | PRD + SRD | PRD §5 (History Journey, §5.1 Edge Case R5-row-5), SRD §15 SR-009 | History scope inconsistency. The PRD's History journey (§5.2 step 1) and edge case matrix state "last 200 entries" as a single pool. SRD SR-009 explicitly lists "landmark history IDs" and "wallpaper history IDs" as separate DataStore fields, implying two independent lists each potentially up to 200. The Q&A resolution (Q-HISTORY-1) states "last 200 history entries — combined landmark history + saved-wallpaper history." The SRD needs to align with the Q&A decision (combined 200, not two separate 200-item lists). | CSO to update SR-009 DataStore scope description to confirm "200 combined entries (landmark views + wallpaper saves in a single reverse-chronological list)" consistent with Q-HISTORY-1. CPO to confirm the PRD's history journey is correct. Owner: CSO + CPO. Before Stage 3.          |
| CIO-004 | P2       | SOW       | §2 — missing                                                      | The SOW §2.1 enumerates all pipeline deliverables but is silent on post-delivery warranty. There is no clause stating the Company's obligation (if any) to remedy defects discovered after Stage 10 sign-off and Google Play submission. This is a standard SOW element; its absence creates ambiguity about defect responsibility post-launch.                                                                                                                                                                                      | CLO to add §2.3 "Post-Delivery Warranty" specifying: (a) the warranty period (e.g., 30 days post-launch), (b) the scope of warranty coverage (P0/P1 defects only vs. all defects), (c) the remedy (patch release vs. credit against future SOW). Owner: CLO. Before Stage 3.              |

---

## Approved Items

The following sections are explicitly approved with no issues:

- **PRD §1 (Product Vision)** — Accurate, concise, and consistent with Stage 0 findings.
- **PRD §2 (Target Audience)** — JTBD columns (Functional/Emotional/Social) are well-populated and segment-appropriate.
- **PRD §4.1–§4.5 (Core Features)** — Acceptance criteria are specific, testable, and correctly reference all Q&A resolutions. The AGSL technology choice and minSdk=33 rationale are correct.
- **PRD §4.6 R6 (platform/SDK identity fields)** — `applicationId`, `namespace`, `compileSdk`, `targetSdk`, `minSdk = 33` are all correct and consistent with Stage 0 Finding 7.
- **PRD §5 (User Journeys)** — All five journeys are complete and consistent with the acceptance criteria in §4.
- **PRD §6 (Performance Requirements)** — Pre-targets from Stage 0 Finding 9 are correctly transcribed.
- **PRD §8 (Localisation)** — NFR-LOC-01 i18n constraint correctly encodes Q-LANG-1. No hardcoded strings is a sound engineering constraint.
- **PRD §11 (Out of Scope)** — Comprehensive and correctly references all Q&A decisions.
- **PRD §12 (Dependencies)** — `landmarks.json` DRAFT status and spike dependencies correctly flagged.
- **SRD §1–§3 (Security Context, Data Asset Inventory, STRIDE)** — STRIDE table is well-structured for Stage 1. Data asset inventory is complete and accurately classifies the Mapbox token as the sole security-relevant secret.
- **SRD §4–§6 (Privacy, Auth, Encryption)** — Correctly reflects zero-PII, zero-auth, HTTPS-only posture.
- **SRD §7 (Platform Security)** — Play Integrity, root detection, RASP, and pinning decisions are all explicitly documented with risk acceptance rationale. This is the correct posture for a free, zero-auth, zero-PII wallpaper app.
- **SRD §10 (Mapbox Token Security)** — Controls are comprehensive and correctly enforce SR-001 through SR-007.
- **SRD §12 (OWASP MASVS)** — MASVS-RESILIENCE Accepted-L1 posture with explicit future trigger is the correct approach.
- **SRD §15 (SR-NNN requirements)** — All 15 requirements have verification methods and stage-pipeline ownership assigned. This is a well-structured, testable SRD.
- **SOW §3 (Mapbox Commercial Terms)** — Zero billing exposure for the Company, indemnification clause, and MAU capacity gate are all correct.
- **SOW §4 (Token Confidentiality)** — Controls mirror the SRD's SR-001–SR-007; the security incident disclosure (§4.2) is appropriately transparent.
- **SOW §5 (Party A Pass-Through Obligations)** — Attribution non-circumvention, ToS acceptance, and token rotation obligations correctly documented.
- **SOW §6–§7 (Attribution + Imagery Rights)** — Attribution requirements are correctly derived from Mapbox ToS. The "wallpaper imagery rights" section and draft ToS clause for Party A are sound.
- **SOW Part II + III (Attribution and Privacy Checklists)** — The stage-gated checklists are thorough, ownership is clear, and the verification methods are testable. This is the right format for cross-stage compliance tracking.

---

## Stage 3 ADR Pre-Screen (CIO Advisory — Not a Review Issue)

The following technology decisions are implicit in the PRD and must be captured as explicit Stage 3 ADR candidates. The CTO and CIO will author these at Stage 3; noting them here so they do not arrive at Stage 3 as surprises:

| ADR                            | Implicit PRD Decision                                                            | CIO Note                                                                       |
| :----------------------------- | :------------------------------------------------------------------------------- | :----------------------------------------------------------------------------- |
| Platform Strategy ADR          | Android-only, Track A FULL (§3)                                                  | Required by pipeline. Decision is simple; ADR authorship is procedural.        |
| Mapbox Vendor Lock-In ADR      | Mapbox is a hard requirement; no alternative evaluation (R1, Stage 0 Finding 10) | CIO authors rationale + stage-11 evaluation cadence. Lock-in risk is accepted. |
| Filter Engine Architecture ADR | AGSL primary; `FilterEngine` abstraction recommended in Stage 0 (Finding 10)     | CTO authors; CIO reviews for technology lock-in implications.                  |
| DataStore Technology ADR       | DataStore prescribed for history/preferences (Q-HISTORY-1, SR-009)               | Low complexity; confirming Room is not needed simplifies Stage 5.              |
| String Key Taxonomy ADR        | NFR-LOC-01 mandates `stringResource` usage; taxonomy pattern not yet defined     | Pipeline requires this at Stage 3; CPO/CTO co-own.                             |
| Hilt Dependency Injection ADR  | Stage 0 Finding 7 recommended Hilt; not formally in PRD                          | Android Lead confirms; Stage 3 locks this in. No alternative evaluated.        |

---

## Signature

**Approved by CIO Dr. Priya Mehta: SIGNED WITH CONDITIONS**

The Stage 1 PRD and SRD are approved for CEO stage-gate presentation. Issues CIO-001 through CIO-004 are P2 and do not block the Stage 1 gate, but are tracked as open items that must be resolved before the Stage 3 gate closes. The SOW-attribution.md is approved for CEO and Party A signature.

_Dr. Priya Mehta · CIO · 2026-05-29_

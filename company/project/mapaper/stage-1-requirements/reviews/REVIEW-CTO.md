# CTO Stage 1 Review — MAPAPER

**Reviewer:** Dr. Kenji Nakamura (CTO)
**Date:** 2026-05-29
**Documents Reviewed:** PRD v1 · SRD v1 · SOW-attribution.md
**Verdict:** APPROVED WITH REVISIONS

---

## Verdict Summary

The three Stage 1 documents are strong for a first submission — technically grounded in Stage 0 research,
all Q&A resolutions are correctly encoded, and the SRD's 15 SR-NNN requirements are the most thorough
security posture I have seen at Stage 1 for a zero-PII app. However, five issues in the PRD and one in
the SRD must be resolved before Stage 1 closes, the most significant being a missing Settings-screen
requirement (P1) and an ambiguous device-size floor that could block Stage 3 ADR authorship. The SOW
is approved without revisions.

---

## Issues Found

| ID     | Severity | Document  | Section          | Finding                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      | Required Action                                                                                                                                                                                                                     |
| :----- | :------- | :-------- | :--------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| CTO-01 | P2       | PRD       | §4.1 R1          | AC #2 states the preset "updates automatically within 60 seconds of a boundary crossing." This is technically correct but the 60-second maximum lag is under-specified. A user opening the app precisely at 07:00 could see `dawn` for up to 59 more seconds. Stage 3 ADR needs a documented decision: "lag up to 60 s is accepted" or "app foreground resume triggers an immediate re-evaluation." The current AC doesn't distinguish these two behaviours.                                                                 | CPO to add a note to AC #2: "On app foreground resume, `LightPresetSelector` evaluates the current time immediately; the 60-second polling cadence applies while the app is in the foreground."                                     |
| CTO-02 | P1       | PRD       | §4.2 R2          | AC #8 specifies "360dp to 600dp width" as the target range but does not declare tablets or sub-360dp devices as explicitly out of scope. This creates ambiguity for Stage 3 ADR (responsive layout design) and Stage 7 device-farm matrix selection. Some recent small-phone form factors (Samsung Galaxy A-series) have 360dp display width; the lower bound must be confirmed as intentional.                                                                                                                              | CPO to add to §3 Platform Requirements: a "Device-Size Floor" row specifying the minimum supported display width (360dp recommended) and explicitly list tablet support as out of scope at v1.0.                                    |
| CTO-03 | P2       | PRD       | §4.2 R2          | AC #8 and the general §7 Accessibility section require screen-reader labels on all interactive elements, but R2's acceptance criteria make no explicit mention of `contentDescription` on landmark panel entries. This will surface as a Stage 6 defect.                                                                                                                                                                                                                                                                     | CPO to add to R2 AC: "Each landmark entry in the panel exposes a `contentDescription` of the format `[name_en], [country], [type]` for screen readers."                                                                             |
| CTO-04 | P2       | PRD       | §4.3 R3          | AC #7 states "The camera never clips through buildings or terrain during animation." Mapbox's `flyTo` API provides no collision-avoidance guarantee; the 3D models themselves can change between Mapbox releases. This criterion, as written, creates an undeliverable P0 requirement. The curated parameters from Spike Q-VP-1 will be validated at curation time, but Mapbox-side model updates post-curation may reintroduce clipping without any app change.                                                             | CPO to soften AC #7 to: "Camera animations use hand-curated parameters validated during Spike Q-VP-1. Minor camera clipping caused by Mapbox-side 3D model updates is classified as P3 and handled in Stage 11 ops."                |
| CTO-05 | P1       | PRD       | §4.4 R4          | AC #7 states "The selected filter is included in the wallpaper capture." This depends on `PixelCopy.request(window, ...)` capturing the composited output of the AGSL `RenderEffect` chain. Based on Stage 0 research, this _should_ work because `PixelCopy` operates on the rendered `Window` surface. However, this is a critical unverified assumption — if `RenderEffect` is not captured by `PixelCopy` on any given OEM/driver combination, the saved wallpaper will be un-filtered (silent UX failure, not a crash). | CPO to add a note under R4 Dependencies: "Android Lead must verify `PixelCopy` captures `RenderEffect` output on the Stage 2 prototype device set before PRD is locked for Stage 3." CTO to track as Stage 2 prototype deliverable. |
| CTO-06 | P2       | PRD       | §4.5 R5          | AC #4 specifies onboarding includes a "Pick a hero landmark" screen with "6–9 curated tiles" but does not specify whether these are live `MapboxMap` renders or static pre-rendered images. Architecturally, this matters: a live map in `OnboardingActivity` requires the Mapbox token to be initialized before `MainActivity`, adding cold-start complexity and a dependency on network availability during first launch.                                                                                                  | CPO to clarify in AC #4: "Onboarding hero tiles are static pre-rendered reference images (not live map renders), avoiding Mapbox SDK initialization dependency during onboarding."                                                  |
| CTO-07 | P1       | PRD       | §4.6 R6          | Section §4.6 specifies `compileSdk`, `targetSdk`, and `minSdk` correctly but omits the full dependency baseline that Stage 3 TSD authorship requires. Without these, the CIO will need to re-derive them from Stage 0 Finding 7 without the PRD's endorsement, which risks version drift.                                                                                                                                                                                                                                    | CPO to add a "Dependency Baseline" subsection to §4.6 listing: Kotlin 2.0.x (K2 compiler), AGP 8.7+, Compose BOM (latest stable), Gradle wrapper 8.10+, JDK toolchain 17, Hilt (latest stable), Mapbox v11.24.3.                    |
| CTO-08 | P2       | PRD       | §4.5 R5          | The `Settings` screen is required by SRD SR-015 (Mapbox Telemetry toggle) and NFR-TEL-01, but is entirely absent from the PRD §4.5 (R5) surface inventory ("Surfaces" row lists 7 surfaces; Settings is not one of them). The CDO will not design it in the Stage 2 IDS without a PRD requirement.                                                                                                                                                                                                                           | CPO to add Settings as an eighth surface to R5: a minimal Settings screen (accessible from a persistent icon on the main map) containing the Mapbox Telemetry opt-out toggle (Q-TEL-1 / NFR-TEL-01).                                |
| CTO-09 | P1       | SRD       | §13              | SR-015 calls `MapboxTelemetry.disableTelemetryCollection()` to disable telemetry. This API name is from a pre-v11 Mapbox release. The Maps SDK for Android v11 telemetry API surface changed significantly. The correct API in v11+ is `MapboxMapsOptions.Builder` or a `TelemetryEnabledChangeObserver` — the exact method must be verified against v11.24.3 before Stage 3 ADR lock. If the API is wrong, SR-015 is unimplementable as written and will fail Stage 6 review.                                               | CSO + Android Lead to verify the correct v11.24.3 telemetry disable API during Stage 1 Week 1 and update SR-015 with the verified method name before Stage 1 gate closes.                                                           |
| CTO-10 | P2       | PRD       | §6               | The "Source" column for cold-start threshold reads "CTO pre-SRD (Stage 0 Finding 9)" — this framing implies the SLO is still provisional. As CTO, I am confirming ≤ 2.5 s as the binding cold-start target for v1.0 on a reference device (Pixel 7 class). The source column should be updated.                                                                                                                                                                                                                              | CPO to update the Source column for cold-start to "CTO Stage 1 confirmed." Minor editorial.                                                                                                                                         |
| CTO-11 | P2       | PRD + SRD | §12 PRD / §9 SRD | The 200-entry DataStore history cap is stated in the PRD (§4.5 R5 and edge case matrix) and in the SRD's SR-009 scope list, but no formal NFR or SR requirement enforces FIFO eviction behaviour, DataStore schema validation, or the entry cap as a testable gate. Without a formal requirement, Stage 7 testing has no criterion to test against.                                                                                                                                                                          | CPO to add NFR-HIST-01 to the PRD NFR table: "History DataStore capped at 200 entries; FIFO eviction when limit exceeded." CSO to add SR-016 to SRD confirming DataStore schema restricted to non-PII fields with this cap.         |

---

## Approved Items

The following sections are technically correct and approved without revision:

- **PRD §1 Product Vision** — accurate and appropriately concise
- **PRD §2 Target Audience** — JTBD framing is well-executed; all four segments are credible
- **PRD §3 Platform Requirements** — Android-only, minSdk=33, targetSdk=35 are correctly stated
- **PRD §4.1 R1** (excluding CTO-01) — Mapbox Standard lighting implementation is technically correct
- **PRD §4.2 R2** (excluding CTO-02, CTO-03) — panel structure, counts, and data source are correct
- **PRD §4.3 R3** (excluding CTO-04) — Q-VP-1 schema and spike dependency are correct
- **PRD §4.4 R4** (excluding CTO-05) — AGSL filter approach is correct; 14-filter list is locked
- **PRD §4.5 R5** (excluding CTO-06, CTO-08) — single-Activity architecture, save flow, and random-pool spec are technically sound
- **PRD §4.6 R6** (excluding CTO-07) — identity fields are correct
- **PRD §5 User Journeys** — all five journeys are well-written and technically consistent
- **PRD §5.1 Edge Case Matrix** — 20 entries, all technically valid and correctly classified
- **PRD §7 Accessibility** — minimum touch targets and dynamic-type requirements are correct
- **PRD §8 Localisation** — NFR-LOC-01 is correctly specified; v1.1+ deferral is appropriate
- **PRD §9 Analytics** — no-SDK-at-v1.0 stance is correct; priority instrumentation table is useful
- **PRD §10 Commercial Assessment** — free/no-IAP rationale is clear and correctly cross-referenced
- **PRD §11 Out of Scope** — complete and consistent with Q&A resolutions
- **PRD §12 Dependencies** — all dependencies correctly identified and statused
- **SRD §1–§6** — security context, data asset inventory, STRIDE model, and encryption requirements are all technically correct
- **SRD §7 Platform Security** (excluding CTO-09) — all four pending decisions (Play Integrity, root detection, FLAG_SECURE, exported) are correctly reasoned and documented
- **SRD §8 Certificate Pinning** — N/A decision is architecturally correct; future trigger is appropriate
- **SRD §9–§11** — network security, token security protocol, and supply chain requirements are comprehensive and correct
- **SRD §12 OWASP MASVS** — all six categories assessed; Accepted-L1 for MASVS-RESILIENCE is appropriate with documented rationale
- **SRD §13–§14** — telemetry disclosure and compliance table are complete
- **SRD SR-001 – SR-014** (excluding SR-015 / CTO-09) — all 14 requirements are correctly specified with testable verification methods
- **SRD §16 Anti-Trim Clause** — all controls correctly marked; N/A decisions properly documented
- **SRD §17 Stage 3 Architectural Implications** — SR-to-ADR mapping is exactly what the CIO needs
- **SOW-attribution.md Part I** (all sections) — commercially sound; Mapbox billing pass-through, indemnification, and token confidentiality clauses are correctly structured
- **SOW-attribution.md Part II** — attribution compliance checklist is complete and stage-gated correctly
- **SOW-attribution.md Part III** — privacy policy disclosure checklist is complete

---

## Signature

**CTO Dr. Kenji Nakamura: PENDING REVISIONS**

The 11 issues above (3 × P1, 8 × P2) must be addressed before I sign off. P1s are CTO-02, CTO-05, CTO-07, CTO-08, and CTO-09 (five P1s total as defined by the blocking rule — see note). P2s are non-blocking but must be resolved in the same revision cycle to prevent Stage 3 ADR confusion.

> **Note on P1 count:** Issues CTO-02, CTO-07, CTO-08 are P1 because they will directly block Stage 3 ADR authorship if unaddressed. CTO-05 is P1 because it is an unverified critical implementation assumption. CTO-09 is P1 because SR-015 is a mandatory security control and the API reference is potentially incorrect.

Upon receipt of revised PRD + SRD addressing all items, I will provide final sign-off in the same session.

---

_CTO Dr. Kenji Nakamura — Stage 1 Review · 2026-05-29_

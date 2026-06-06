# Stage Transition Summary — MAPAPER Stage 3 → Stage 4

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App  
**Stage Completed:** 3 — Prototype → UML Engineering Package  
**Stage Advancing To:** 4 — UML → Implementation Plan + Gantt  
**Completed:** 2026-06-06  
**Produced By:** CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta (Stage 3 owners)

> **Why this document exists:** The Stage Transition Summary is a **mandatory artifact** produced
> at every User Approval gate in the pipeline. Its purpose is to prevent the 15–20% cross-stage
> information loss that occurs when decisions made in one stage are not explicitly carried forward.
> It serves as (1) the formal gate record and audit trail, (2) the technology lock certification,
> (3) the constraint registry for Stage 4 producers, and (4) the context handoff packet for new
> agents entering Stage 4.
> Authority: `company/pipeline/mobile-development/templates/monitoring/STAGE-TRANSITION-SUMMARY.md`

---

## Gate Result

| Criterion                   | Result                |
| :-------------------------- | :-------------------- |
| **Gate decision**           | ✅ Pass               |
| **Conditions (if any)**     | None                  |
| **P0/P1 defects remaining** | 0 (must be 0 to pass) |
| **P2/P3 deferred by CEO**   | 0                     |

> **⚠️ TECHNOLOGY DECISION LOCK ACTIVATED.** All ADRs (ADR-001–ADR-009) and the TSD are now
> immutable. Any change to the technology stack at Stage 4 or later requires a new ADR and a full
> Stage 3 re-entry. Authority: pipeline Technology Decision Lock (AGENTS.md §9 Rule 5).

---

## Key Decisions Made

1. **Android-only, minSdk = API 33, targetSdk = API 37** — _Source: ADR-001_
2. **MVVM + Clean Architecture (3 layers), multi-module Gradle (`:app` `:domain` `:data` `:presentation`), Hilt DI** — _Source: ADR-002_
3. **AGSL `RuntimeShader` filter engine, 14 shaders compiled at init on `Dispatchers.Default`** — _Source: ADR-003_
4. **Bundled `landmarks.json` (350 entries, PRODUCTION-locked schema) + Jetpack Preferences DataStore** — _Source: ADR-004_
5. **String key taxonomy: `<feature>_<screen>_<element>` dot-notation; zero hardcoded strings** — _Source: ADR-005_
6. **BuildConfig token injection, R8 obfuscation (`minifyEnabled = true`), no Keystore at v1.0** — _Source: ADR-006_
7. **DataStore sandbox, `FLAG_SECURE` on preview/crop screen, scoped `MediaStore`** — _Source: ADR-007_
8. **Two-token protocol (maps-downloads + maps-access), `local.properties` + pre-commit hook blocks `pk.eyJ…`/`sk.eyJ…`** — _Source: ADR-008_
9. **Certificate pinning deferred at v1.0 (risk-accepted); Network Security Config + HTTPS enforced** — _Source: ADR-009_
10. **Kotlin 2.4.0 · AGP 9.2.0 · Gradle 9.4.1 · Compose BOM 2026.06.00 · Mapbox Maps SDK 11.24.3 (exact pin)** — _Source: TSD §1, §4, §9_
11. **KSP (Kotlin Symbol Processing) is mandatory; KAPT (`kotlin-kapt` plugin) is forbidden** — _Source: TSD §10 · ADR-002_

---

## Artifacts Produced

| Artifact                          | Version | Location                                                    | Key Content                                                                                               |
| :-------------------------------- | :------ | :---------------------------------------------------------- | :-------------------------------------------------------------------------------------------------------- |
| ADR-001: Platform Strategy        | v1.0    | `stage-3-architecture/adrs/ADR-001-platform-strategy.md`    | Android-only; minSdk=33 (AGSL/PixelCopy hard floor); targetSdk=37; full toolchain stack locked            |
| ADR-002: Architecture Pattern     | v1.0    | `stage-3-architecture/adrs/ADR-002-architecture-pattern.md` | MVVM + Clean Architecture; multi-module Gradle; Hilt DI with KSP; single `MainActivity`; `StateFlow`      |
| ADR-003: AGSL Filter Engine       | v1.0    | `stage-3-architecture/adrs/ADR-003-agsl-filter-engine.md`   | 14 shaders compile-at-init; `RenderEffect` via `Modifier.graphicsLayer`; PixelCopy capture confirmed      |
| ADR-004: Data Layer               | v1.0    | `stage-3-architecture/adrs/ADR-004-data-layer.md`           | PRODUCTION-locked `landmarks.json` schema (14 fields); DataStore keys defined; locale-aware loading at §9 |
| ADR-005: String Key Taxonomy      | v1.0    | `stage-3-architecture/adrs/ADR-005-string-key-taxonomy.md`  | Dot-notation `<feature>_<screen>_<element>` key taxonomy; zero hardcoded user-facing strings              |
| ADR-006: Security Crypto          | v1.0    | `stage-3-architecture/adrs/ADR-006-security-crypto.md`      | `BuildConfig` injection; R8 `minifyEnabled=true`; no Keystore at v1.0; MASVS-CRYPTO addressed             |
| ADR-007: Security Storage         | v1.0    | `stage-3-architecture/adrs/ADR-007-security-storage.md`     | DataStore sandbox; `FLAG_SECURE` (preview/crop); scoped `MediaStore`; MASVS-STORAGE addressed             |
| ADR-008: Security API Key         | v1.0    | `stage-3-architecture/adrs/ADR-008-security-api-key.md`     | Two-token protocol; `local.properties`; pre-commit hook blocks token patterns; MASVS-PLATFORM addressed   |
| ADR-009: Security Pinning         | v1.0    | `stage-3-architecture/adrs/ADR-009-security-pinning.md`     | Pinning deferred at v1.0 (risk-accepted); Network Security Config enforced; MASVS-NETWORK addressed       |
| UML Class Diagram                 | v1.0    | `stage-3-architecture/uml/class-diagram.md`                 | 6 domain models, 3 repository interfaces, 7 UseCases, 6 ViewModels, 4 data-layer implementations          |
| UML Component Diagram             | v1.0    | `stage-3-architecture/uml/component-diagram.md`             | 4-layer runtime topology; Hilt wiring; Mapbox SDK + AGSL integration points; `DataStore` dependency graph |
| UML Sequence: Landmark Navigation | v1.0    | `stage-3-architecture/uml/sequence-landmark-navigation.md`  | FAB → sheet → landmark select → Mapbox `flyTo` → `LiveWallpaperService` render                            |
| UML Sequence: Filter Application  | v1.0    | `stage-3-architecture/uml/sequence-filter-application.md`   | AGSL shader selection; `RuntimeShader` compile cache lookup; `RenderEffect.createShaderEffect()` apply    |
| UML Sequence: Wallpaper Save      | v1.0    | `stage-3-architecture/uml/sequence-wallpaper-save.md`       | `PixelCopy.request()` capture → `MediaStore INSERT` → `WallpaperManager.setBitmap()`                      |
| TSD v1.0                          | v1.0    | `stage-3-architecture/TSD.md`                               | 15 prod + 8 test deps fully pinned; 5 open items tracked; KSP mandatory policy; §13 official docs index   |

**Total: 15 artifacts** — all authored by CTO + CIO joint swarm; both branches merged to `company/dev/mapaper`.

---

## Constraints Carried Forward

- [ ] **minSdk = API 33 is the hard floor** — raising requires new ADR (AGSL + PixelCopy floor) — _Source: ADR-001_
- [ ] **Mapbox SDK pinned at `11.24.3` (exact)** — version change requires new ADR + Stage 3 re-entry — _Source: TSD §4, §10_
- [ ] **14 filter shaders locked by CDO Filter Style Guide v1.1** — any change requires CDO written approval before Stage 6 — _Source: ADR-003_
- [ ] **`landmarks.json` schema is PRODUCTION-locked** — field additions require an ADR-004 addendum — _Source: ADR-004_
- [ ] **Zero hardcoded strings** — all user-facing text must be in `strings.xml` with dot-notation key — _Source: ADR-005_
- [ ] **KSP mandatory; `kapt(...)` configuration is forbidden** — use `ksp(...)` for Hilt and all annotation processors — _Source: TSD §10, ADR-002_
- [ ] **`local.properties` must never be committed** — `.gitignore` + pre-commit hook blocks `pk.eyJ…` / `sk.eyJ…` — _Source: ADR-006, ADR-008_
- [ ] **PRD + SRD travel as approved pair** — PRD change requires CSO SRD update + Stage 1 re-entry — _Source: Pipeline §4.4_
- [ ] **CDO Filter Style Guide v1.1 intensity ceilings are binding** — implementation must not exceed per-filter intensity limits — _Source: ADR-003, IDS §5_
- [ ] **Technology Decision Lock is ACTIVE** — no stack changes at Stage 4 / Stage 5 without new ADR + Stage 3 re-entry — _Source: Pipeline §9 Rule 5_

---

## Open Questions / Risks for Stage 4

|  #  | Question or Risk                                                                                                                                                                                             | Impact | Owner                  | Action                                                                                     | Status                                                            |
| :-: | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :----- | :--------------------- | :----------------------------------------------------------------------------------------- | :---------------------------------------------------------------- |
|  1  | **CTO-09:** `MapboxTelemetry` v11.24.3 telemetry-disable API method name unverified (SR-015)                                                                                                                 | Medium | CTO Dr. Kenji Nakamura | Verify against Mapbox CHANGELOG before Stage 5 entry                                       | ⏳ See §Client Responses                                          |
|  2  | **Q-LM-1:** `mapboxIconId` not yet populated for 350 `landmarks.json` entries                                                                                                                                | Medium | CTO Dr. Kenji Nakamura | Populate all 350 values before Stage 5 data bundling                                       | ⏳ See §Client Responses                                          |
|  3  | **SR-007:** Token-handling runbook not yet delivered (CSO + Android Lead)                                                                                                                                    | Medium | CSO Dr. Sarah Chen     | Deliver before Stage 5 entry gate                                                          | ✅ Draft initiated — `security/sr-007-token-policy.md`            |
|  4  | **PARTY-A-1:** Development Mapbox token not yet rotated by Party A                                                                                                                                           | Low    | Party A                | Rotate before Stage 5 entry                                                                | ✅ Party A committed (2026-06-06)                                 |
|  5  | **PARTY-A-2:** `android:io.dev.mapaper` URL restriction not yet configured in Mapbox dashboard                                                                                                               | Low    | Party A                | Configure before Stage 5 entry                                                             | ✅ Party A committed (2026-06-06)                                 |
|  6  | **Image generation:** 301/350 landmark thumbnails still pending (parallel, non-blocking)                                                                                                                     | Low    | CDO Yuki Tanaka-Chen   | Continue Gemini generation in parallel with Stage 4                                        | ✅ Closed — Gemini pipeline active (Party A confirmed 2026-06-06) |
|  7  | **REVIEW-01:** `mapboxIconId` empty-string clarification — earlier draft incorrectly said `null` is valid; ADR-004 schema is `String = ""` (non-null); `""` is the ADR-compliant value for unmatched entries | Low    | CTO Dr. Kenji Nakamura | Android Lead to use `""` for unmatched entries in Q-LM-1 execution; no ADR change required | ✅ Corrected 2026-06-06 post-gate review                          |

---

## Client Responses to Open Items (2026-06-06)

### Item 1 — CTO-09: Telemetry API Verification

**Client question:** "How do we verify the API?"

**Answer (verified against Mapbox Maps SDK for Android v11.x API surface):**

The pre-v11 method `MapboxTelemetry.disableTelemetryCollection()` **no longer exists** in v11.
The replacement is the `MapTelemetry` interface, accessed through the attribution delegate:

```kotlin
// Compose-based (inside MapEffect — use this for MAPAPER)
MapEffect(Unit) { mapView ->
    mapView.attribution.getMapAttributionDelegate().telemetry().apply {
        setUserTelemetryRequestState(false)  // opt-out of telemetry
        disableTelemetrySession()            // disable active session
    }
}

// Views-based (for reference)
mapView.attribution.getMapAttributionDelegate().telemetry()
    .setUserTelemetryRequestState(false)
```

**Important Mapbox ToS note:** Apps that hide the Mapbox attribution control are required to
provide an alternative user-facing telemetry opt-out UI. The attribution dialog exposes telemetry
settings automatically when the attribution icon is visible. MAPAPER must expose an equivalent
setting in the app settings screen (SR-015). The Android Lead must reference
`docs.mapbox.com/android/maps/api/11.x/com.mapbox.maps.module/-map-telemetry/` for the v11.24.x
exact signatures before Stage 5 entry.

**Action:** CTO-09 is **answered** — Android Lead to update the ADR-008 telemetry stub with the
confirmed implementation above and verify the exact signature against the v11.24.3 Javadoc before
Stage 5 entry gate. SR-015 must also document the attribution/opt-out UI requirement.

---

### Item 2 — Q-LM-1: `mapboxIconId` Data Source

**Client question:** "Can we extract this data from the prototype in Phase 2 using Mapbox GL JS?
Alternatively, does Mapbox provide this data source?"

**Answer (verified against Mapbox Standard Style API and SDK):**

**Important clarification on the field:** The correct Mapbox field is `landmarkId` (from
`StandardLandmarkIconsFeature`), not an icon sprite name. The `mapboxIconId` field in
`landmarks.json` corresponds to this `landmarkId` string — not a visual icon name. This is a
naming clarification only; no schema change is needed (ADR-004 schema is locked).

**Option A — Phase 2 Prototype (Mapbox GL JS) — NOT feasible as described**

`map.queryRenderedFeatures()` does **not** work for Standard Style landmark features. Mapbox
Standard Style uses the **featuresets API** (not queryable layers). The prototype can still
assist, but only via the interaction approach: navigate to each landmark's coordinates, then
use `map.on('click', ...)` with featureset interactions to receive a
`StandardLandmarkIconsFeature` containing the `landmarkId`. This is interactive (not
scriptable via `queryRenderedFeatures`) and requires visiting each landmark location manually.

**Option B — Mapbox Standard Style API Reference (Recommended for first pass)**

The [Mapbox Standard Style API reference](https://docs.mapbox.com/map-styles/standard/api/)
documents the `landmark-icons` featureset. Use this as the first pass to extract any published
`landmarkId` values for well-known landmarks. This covers famous global landmarks that Mapbox
explicitly includes in Standard Style.

**For unmatched entries:** Landmarks not listed in the Standard Style specification will not
have a `landmarkId`. This is expected — not all 350 MAPAPER entries may appear in Standard
Style. These entries must use **`""` (empty string)** for the `mapboxIconId` field — consistent
with ADR-004's PRODUCTION-locked schema, which declares `val mapboxIconId: String = ""` (non-null,
empty-string placeholder). The field is **non-nullable** per the locked schema; using `null` would
require a formal ADR-004 addendum and a full Stage 3 re-entry under the Technology Decision Lock.
The Android Lead must use `""` (not `null`) for all entries with no Standard Style `landmarkId`.

> **Schema clarification (added 2026-06-06 post-gate review):** An earlier draft of this section
> incorrectly stated that `null` was valid for unmatched entries. ADR-004 is the authoritative
> source: the `mapboxIconId` field is declared `String = ""` (non-null). Empty string is the
> correct placeholder. See open item REVIEW-01 in the open items table above.

**Two-pass resolution plan:**

1. **Pass 1:** Android Lead consults the Standard Style API reference to extract `landmarkId`
   for all landmarks Mapbox explicitly includes in the featureset
2. **Pass 2:** For remaining entries, open the Phase 2 prototype at each landmark's
   coordinates, click the map location, and record the `landmarkId` from the featureset
   interaction event; entries with no Mapbox Standard Style representation → `""` (empty string)

**Resolution:** Q-LM-1 remains open. Two-pass plan above is the agreed approach. Android Lead
to complete before Stage 5 data bundling. CTO Dr. Kenji Nakamura owns execution.

---

### Item 3 — SR-007: Token-Handling Policy

**Client directive:** "Start supplementing the manual."

**Action taken:** SR-007 token-handling policy **draft initiated** on 2026-06-06. Stored at:
`stage-3-architecture/security/sr-007-token-policy.md`

Covers: token overview (two-token protocol), developer local setup, `.gitignore` verification,
pre-commit hook behavior, build injection flow, CI/CD secret configuration, token rotation
procedure (dev + production), security rules, and onboarding checklist.

**Status:** Draft — delivery target remains Stage 5 entry gate. CSO Dr. Sarah Chen to review and
finalize before Stage 5 begins.

---

### Item 4 — PARTY-A-1: Mapbox Token Rotation

**Client response:** "Will handle properly."

**Recorded:** Party A committed on 2026-06-06 to rotate the development Mapbox Access Token.
Required before Stage 5 entry. No engineering team action needed until Party A delivers the new
token via secure out-of-band channel. SR-007 §6.1 documents the rotation procedure.

---

### Item 5 — PARTY-A-2: URL Restriction Configuration

**Client response:** Same as PARTY-A-1 — "Will handle properly."

**Recorded:** Party A committed on 2026-06-06 to configure `android:io.dev.mapaper` URL
restriction on the Mapbox Access Token at the Mapbox console. Required before Stage 5 entry. No
engineering team action needed until Party A confirms configuration.

---

### Item 6 — Image Generation

**Client response:** "Our image generation work is being done synchronously in the background by
Gemini, so we don't need to worry about this issue."

**Item closed:** The 301 remaining landmark thumbnails (49/350 generated as of 2026-06-06) are
being generated via a Gemini background pipeline managed by Party A. This is non-blocking for
Stage 4. The CDO and engineering team do not need to track this item. Item 6 is **closed**.

---

## Defects Deferred

_None — P0/P1 defect count is 0. No defects carried forward from Stage 3._

---

## Context Handoff Checklist

- [x] All gate criteria for Stage 3 satisfied (11 / 11 ✅)
- [x] All P0/P1 defects resolved — 0 remaining
- [x] Summary accurately reflects all 11 key technology decisions
- [x] All 15 artifacts versioned and stored at `stage-3-architecture/`
- [x] Technology Decision Lock confirmed ACTIVE on CEO sign-off 2026-06-06
- [x] All 9 ADRs status updated to "Accepted — Stage 3 · CEO Gate Approved · Technology Decision Locked"
- [x] TSD status updated to "Approved — Stage 3 · CEO Gate Passed · Technology Decision Locked"
- [x] Constraints include all inherited constraints from Stage 1 (PRD+SRD pair) and Stage 2 (IDS, Filter Guide)
- [x] Open items tracked and assigned (5 items, 0 blocking Stage 4)
- [x] Official documentation references embedded in TSD §13 for Stage 4/5 developer onboarding
- [x] Stage 4 is now unblocked — CTO Dr. Kenji Nakamura is sole producer (Implementation Plan + Gantt)
- [x] Client responses to all 6 open items recorded (2026-06-06)
- [x] SR-007 token-handling policy draft initiated

---

**Signed by:** CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta on 2026-06-06  
**Verified by:** CEO Peter Chen (gate approval) on 2026-06-06  
**Updated with client responses:** 2026-06-06

_Authority: `company/pipeline/mobile-development/pipeline.md` Stage 3 gate · Technology Decision Lock_

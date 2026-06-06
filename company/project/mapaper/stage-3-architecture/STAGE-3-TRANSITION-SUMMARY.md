# Stage Transition Summary — MAPAPER Stage 3 → Stage 4

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App  
**Stage Completed:** 3 — Prototype → UML Engineering Package  
**Stage Advancing To:** 4 — UML → Implementation Plan + Gantt  
**Completed:** 2026-06-06  
**Produced By:** CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta (Stage 3 owners)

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

|  #  | Question or Risk                                                                               | Impact | Owner                  | Action                                               |
| :-: | :--------------------------------------------------------------------------------------------- | :----- | :--------------------- | :--------------------------------------------------- |
|  1  | **CTO-09:** `MapboxTelemetry` v11.24.3 telemetry-disable API method name unverified (SR-015)   | Medium | CTO Dr. Kenji Nakamura | Verify against Mapbox CHANGELOG before Stage 5 entry |
|  2  | **Q-LM-1:** `mapboxIconId` not yet populated for 350 `landmarks.json` entries                  | Medium | CTO Dr. Kenji Nakamura | Populate all 350 values before Stage 5 data bundling |
|  3  | **SR-007:** Token-handling runbook not yet delivered (CSO + Android Lead)                      | Medium | CSO Dr. Sarah Chen     | Deliver before Stage 5 entry gate                    |
|  4  | **PARTY-A-1:** Development Mapbox token not yet rotated by Party A                             | Low    | Party A                | Rotate before Stage 5 entry                          |
|  5  | **PARTY-A-2:** `android:io.dev.mapaper` URL restriction not yet configured in Mapbox dashboard | Low    | Party A                | Configure before Stage 5 entry                       |
|  6  | **Image generation:** 301/350 landmark thumbnails still pending (parallel, non-blocking)       | Low    | CDO Yuki Tanaka-Chen   | Continue Gemini generation in parallel with Stage 4  |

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

---

**Signed by:** CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta on 2026-06-06  
**Verified by:** CEO Peter Chen (gate approval) on 2026-06-06

_Authority: `company/pipeline/mobile-development/pipeline.md` Stage 3 gate · Technology Decision Lock_

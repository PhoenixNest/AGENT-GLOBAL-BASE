# Product Requirements Document (PRD)

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
**Package:** `io.dev.mapaper`
**Version:** v1 (Draft)
**Author:** CPO Marcus Tran-Yoshida
**Date:** 2026-05-29
**Status:** Draft
**Platform(s):** Android (API 33+ · Android 13 minimum)
**Paired Artifact:** SRD v1 (`stage-1-requirements/SRD.md`)

> **Stage 0 Source:** All feature requirements, Q&A resolutions, and landmark data in this document are derived from the Stage 0 investigation package at `telescope/2026-05-28-mapaper-requirements-investigation/`. The CPO must review that package in full before authoring each section.

---

## 1. Product Vision

MAPAPER is an Android wallpaper app that lets map enthusiasts browse and set photorealistic 3D-landmark wallpapers from major cities worldwide. Powered by Mapbox Standard, MAPAPER renders landmark scenes with four time-of-day lighting presets and layered photography-enthusiast filters — enabling users to discover, preview, and set a studio-quality cityscape as their home or lock screen with a single tap.

---

## 2. Target Audience

| Segment                   | Description                                                         | Primary Need                                    |
| :------------------------ | :------------------------------------------------------------------ | :---------------------------------------------- |
| Map enthusiasts           | Users with an aesthetic interest in cartography and cities          | Beautiful, unique 3D city wallpapers             |
| Travel / wanderlust users | Users who aspire to or reminisce about international destinations   | Emotional connection to landmark locations       |
| Photography enthusiasts   | Users who appreciate filter aesthetics on visual content            | High-quality filtered renders of iconic subjects |
| Premium Android users     | Android 13+ device owners who expect polished, modern apps          | Fluid, high-fidelity experience with no ads      |

*Full JTBD analysis to be authored by CPO.*

---

## 3. Platform Requirements

| Platform | Minimum OS      | Target SDK | Device Families                    | Notes                                    |
| :------- | :-------------- | :--------- | :--------------------------------- | :--------------------------------------- |
| Android  | API 33 (Android 13) | API 35 (Android 15) | Phones (primary); foldables (Stage 11) | AGSL primary filter path; locked Q-MIN-1 |

*iOS: out of scope — Party A confirmed Android-only.*

---

## 4. Core Features

> **CPO authorship required for each feature's JTBD statement, user stories, acceptance criteria, and success metrics. The feature descriptions below are pre-populated from Stage 0 research (research-report.md Findings 1–6 + Q&A resolutions). CPO must expand each section to PRD standard.**

### 4.1 R1 — Photorealistic 3D Cityscape with Time-of-Day Lighting

| Aspect                  | Detail                                                                                               |
| :---------------------- | :--------------------------------------------------------------------------------------------------- |
| **Requirement Ref**     | R1 (Party A)                                                                                         |
| **Technology**          | Mapbox Standard style · `lightPreset` property · `show3dLandmarks = true` · `show3dObjects = true`   |
| **Lighting Presets**    | `dawn` (05:00–06:59) · `day` (07:00–17:59) · `dusk` (18:00–19:59) · `night` (20:00–04:59)           |
| **Time Source**         | Device-local `ZoneId.systemDefault()` only — no location permission required (Q-TIME-1 · Q-LOC-1)   |
| **Update Cadence**      | `LightPresetSelector` polled every 60 seconds                                                        |
| **Priority**            | P0 (Must)                                                                                            |
| **JTBD Statement**      | *To be authored by CPO*                                                                              |
| **Acceptance Criteria** | *To be authored by CPO*                                                                              |

### 4.2 R2 — Country-Categorised Landmark Panel (300 Country + 50 Transportation)

| Aspect                  | Detail                                                                                                          |
| :---------------------- | :-------------------------------------------------------------------------------------------------------------- |
| **Requirement Ref**     | R2 (Party A)                                                                                                    |
| **Panel Structure**     | Featured section (8 advanced-facade cities pinned) · Country Landmarks (300) · Transportation Landmarks (50)    |
| **Country Landmarks**   | 300 hand-curated entries · 44 countries · 66 Featured · DRAFT JSON at `telescope/…/landmarks/landmarks.json`   |
| **Transportation**      | 50 entries · 25 airports + 25 train stations · 13 Featured · 31 countries · same JSON                          |
| **Data Source**         | Bundled `landmarks.json` (local-only; promotes DRAFT → PRODUCTION post Spike Q-LM-1 + Q-VP-1)                  |
| **Featured Cities**     | Munich · Berlin · Stuttgart · San Francisco · New York City · Las Vegas · Helsinki · Tokyo (Q-FACADE-1)         |
| **Priority**            | P0 (Must)                                                                                                       |
| **JTBD Statement**      | *To be authored by CPO*                                                                                         |
| **Acceptance Criteria** | *To be authored by CPO — must encode two-category structure + locked counts 300 + 50 (Q-CUR-1)*                |

### 4.3 R3 — Built-In Optimal Viewing Parameters per Landmark

| Aspect                  | Detail                                                                                                                                        |
| :---------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------- |
| **Requirement Ref**     | R3 (Party A)                                                                                                                                  |
| **Schema**              | `{ id, name_en, name, type, country, city, lat, lng, zoom, pitch, bearing, cameraMode, featured, mapboxIconId }` — locked Q-VP-1 schema       |
| **Curation Strategy**   | 100% hand-curated (no uncurated tiers at v1.0) · CDO + Android Lead own Spike Q-VP-1                                                         |
| **Camera Modes**        | `outdoor` (Country Landmarks) · `indoor` (Transportation Landmarks — airports / selected stations)                                            |
| **Spike Dependency**    | Q-VP-1 (hand-curation) and Q-LM-1 (mapboxIconId population) must complete before DRAFT → PRODUCTION                                          |
| **Priority**            | P0 (Must)                                                                                                                                     |
| **JTBD Statement**      | *To be authored by CPO*                                                                                                                       |
| **Acceptance Criteria** | *To be authored by CPO — must encode that all 350 entries carry hand-curated viewing parameters (Q-VP-1) before Stage 5 bundling*             |

### 4.4 R4 — Real-Time Photography Filters (14 Filters, AGSL)

| Aspect                  | Detail                                                                                                              |
| :---------------------- | :------------------------------------------------------------------------------------------------------------------ |
| **Requirement Ref**     | R4 (Party A)                                                                                                        |
| **Technology**          | AGSL `RuntimeShader` + `RenderEffect` via `Modifier.graphicsLayer` (Android 13+ only; aligned with Q-MIN-1)         |
| **Filter List (v1.0)**  | Original · Vivid · Drama · Mono · Noir · Cinematic · Faded · Warm · Cool · Sepia · Bleach Bypass · Cross-Process · Tilt-Shift · Vignette |
| **Filter Style Guide**  | CDO to produce exhibit at Stage 1 Week 2 (Q-FILTER-1)                                                              |
| **Priority**            | P0 (Must)                                                                                                           |
| **JTBD Statement**      | *To be authored by CPO*                                                                                             |
| **Acceptance Criteria** | *To be authored by CPO — must reference 14-filter list from Q-FILTER-1 and AGSL implementation requirement*        |

### 4.5 R5 — Single-Activity Immersive UI/UX

| Aspect                  | Detail                                                                                                                            |
| :---------------------- | :-------------------------------------------------------------------------------------------------------------------------------- |
| **Requirement Ref**     | R5 (Party A)                                                                                                                      |
| **Architecture**        | Single `MainActivity` + Compose; `OnboardingActivity` (first-launch only, R5 carve-out)                                          |
| **Surfaces**            | Persistent map · Country-categorised landmark panel · Search · History · Filter strip · Random FAB · Save+Set Wallpaper flow      |
| **Compose Primitives**  | `MapboxMap { MapboxStandardStyle }` · `ModalBottomSheet` · `LazyColumn` · `LazyRow` · `FloatingActionButton`                      |
| **Onboarding**          | 3-screen `OnboardingActivity` (Welcome / Permissions / Pick hero) · skippable · shown once via DataStore (Q-ONBOARD-1)            |
| **Search Scope**        | Local-only — `name_en`, `name`, `country` fields from bundled JSON (Q-SEARCH-1)                                                   |
| **History Scope**       | Local-only via DataStore, last 200 entries (Q-HISTORY-1)                                                                          |
| **Random Pool**         | 350 curated entries (300 Country + 50 Transportation) · no-repeat sliding window N≈60 (Q-RANDOM-1 · Q-LOC-1)                      |
| **Wallpaper Targets**   | Home + Lock (default "Both"); user picker: Home only / Lock only / Both — sticky preference in DataStore (Q-WP-1)                 |
| **Save Flow**           | `PixelCopy` capture → Preview & Crop screen → `WallpaperManager.setBitmap` + `MediaStore` save to `Pictures/MAPAPER/` (Q-WP-2)   |
| **Attribution**         | Persistent `© Mapbox · © OpenStreetMap` chip at bottom edge, ~60% opacity, tap-to-expand — never hidden (Q-ATTRIB-1)             |
| **Priority**            | P0 (Must)                                                                                                                         |
| **JTBD Statement**      | *To be authored by CPO*                                                                                                           |
| **Acceptance Criteria** | *To be authored by CPO — must enumerate the seven required surfaces and capture flow per Q-WP-1/Q-WP-2*                           |

### 4.6 R6 — Project Identity

| Aspect            | Value                                  |
| :---------------- | :------------------------------------- |
| **Project Name**  | MAPAPER                                |
| **Package Name**  | `io.dev.mapaper`                       |
| **applicationId** | `io.dev.mapaper`                       |
| **namespace**     | `io.dev.mapaper`                       |
| **compileSdk**    | 35 (Android 15)                        |
| **targetSdk**     | 35                                     |
| **minSdk**        | 33 (Android 13) — locked Q-MIN-1       |

---

## 5. User Journeys

> *To be authored by CPO — must cover at minimum: First Launch (onboarding → pick hero), Landmark Browse & Set (panel → filter → save+set), Random Discovery, Search, History revisit.*

### 5.1 First Launch (Onboarding → First Wallpaper)

*To be authored by CPO.*

### 5.2 Browse & Set (Core Flow)

*To be authored by CPO.*

### 5.3 Random Discovery

*To be authored by CPO.*

---

## 5.1 Edge Case Matrix

> *To be authored by CPO — must cover at minimum: No network state, filter switch during map animation, wallpaper capture on foldable/non-standard aspect ratio, Random window exhaustion, Search with no results.*

| PRD Feature | Edge Case                              | Expected Behavior                                               | Platform | Severity |
| :---------- | :------------------------------------- | :-------------------------------------------------------------- | :------- | :------- |
| R1          | Device time changes mid-session        | `LightPresetSelector` picks up change on next 60-s poll         | Android  | P2       |
| R2          | Landmark not yet 3D-modelled by Mapbox | Spike Q-LM-1 removes such entries; should not occur at v1.0     | Android  | P0       |
| R4          | AGSL shader compile failure            | Graceful fallback to `Original` (identity pass-through)         | Android  | P1       |
| R5          | No network connection                  | Show "No connection" empty state; cached tiles continue to render | Android  | P1       |
| R5          | Wallpaper capture on foldable          | Capture at `getDesiredMinimumWidth/Height()` per Q-WP-2         | Android  | P1       |

---

## 6. Performance Requirements

| Metric                                   | Threshold        | Platform | Source          |
| :--------------------------------------- | :--------------- | :------- | :-------------- |
| Cold start to first interactive map frame| ≤ 2.5 s          | Android  | CTO pre-SRD (Stage 0 Finding 9) |
| Sustained FPS idle on landmark           | ≥ 55 FPS @ 1080p | Android  | CTO (Stage 7 testing)           |
| FPS during filter switch                 | ≥ 45 FPS         | Android  | CTO (Stage 7 testing)           |
| Save + set wallpaper round-trip          | ≤ 1.5 s          | Android  | CTO + Android Lead               |
| Battery drain at 60 s idle on landmark   | ≤ 2% / 10 min    | Android  | CTO (Stage 7 testing)           |
| Network use per landmark switch (warm)   | ≤ 500 KB         | Android  | CTO (Stage 7 testing)           |
| APK size (release, R8 minified)          | ≤ 35 MB          | Android  | CTO (Stage 7 testing)           |

*Final SLOs are CTO+CSO authority — SRD and Stage 4 Implementation Plan.*

---

## 7. Accessibility Requirements

- Minimum touch target: 48dp (Android Material guidelines)
- Color contrast ratio: 4.5:1 (normal text) / 3:1 (large text over map)
- Screen reader labels on all interactive elements (filter strip, FABs, panel rows)
- Dynamic type support at 200% font scale (filter strip uses horizontal scroll)
- Reduced motion alternatives for all map camera animations and filter transitions

---

## 8. Localisation Requirements

### 8.1 Target Languages

| Language | Locale Code | Priority | Notes                                      |
| :------- | :---------- | :------- | :----------------------------------------- |
| English  | en-US       | Primary  | v1.0 only — Q-LANG-1 (Party A resolution)  |

*Additional languages deferred to v1.1+ per Q-LANG-1. Zero hardcoded strings — `HardcodedText` lint enforced at Stage 4 (NFR-LOC-01).*

### 8.2 i18n Architecture Constraint (NFR-LOC-01)

All user-visible strings must resolve via `stringResource(R.string.<key>)`. Hardcoded strings in Kotlin / Compose / XML are a build-failing lint error from Stage 4 onward. Plurals use Android `plurals` resources. Date/number formatters use `Locale`-aware APIs.

---

## 9. Analytics Instrumentation

> *No analytics SDK at v1.0 (Q-MONETIZE-1 · Q-HISTORY-1 · Q-LOC-1). No user data leaves the device except Mapbox telemetry (opt-out toggle in Settings — Q-TEL-1). Analytics section to be authored by CPO if any first-party event tracking is in scope.*

---

## 10. Commercial Assessment

| Aspect                 | Detail                                              |
| :--------------------- | :-------------------------------------------------- |
| **Revenue Model**      | Free, no in-app purchases at v1.0 (Q-MONETIZE-1)   |
| **IAP Product IDs**    | None — not applicable at v1.0                       |
| **Mapbox Billing**     | Party A pays Mapbox directly (Q-MAU-1) — zero company exposure |
| **Engineering Cost**   | *To be authored by CTO at Stage 4 (Gantt)*          |
| **Kill Condition**     | Not applicable at v1.0 (free, no revenue target)    |

---

## 11. Out of Scope (v1.0)

- iOS variant (Party A: Android-only)
- Backend services / account system / sync (Q-HISTORY-1)
- Mapbox Geocoding API integration (Q-SEARCH-1)
- Offline tile-pack management (Q-OFFLINE-1)
- In-app purchases / advertising (Q-MONETIZE-1)
- Location permissions / "near me" feature (Q-LOC-1)
- Translation beyond English (Q-LANG-1 — v1.1+)
- Astronomical time-of-day via GPS (Q-TIME-1)
- Localization beyond English at v1.0

---

## 12. Dependencies

| Dependency                                              | Source                   | Status                               |
| :------------------------------------------------------ | :----------------------- | :----------------------------------- |
| Mapbox Maps SDK for Android `v11.22.0`                  | Mapbox (Party A account) | ✅ Available                         |
| Mapbox Compose extension `v11.22.0`                     | Mapbox (Party A account) | ✅ Available                         |
| Party A dev Mapbox Access Token                         | Party A (out-of-band)    | ✅ Provided (rotate per Q-LM-1 note) |
| `landmarks.json` DRAFT (350 entries)                    | Stage 0 deliverable      | ✅ DRAFT — promote post spikes       |
| Spike Q-LM-1 (mapboxIconId population)                  | Android Lead             | 🟢 Ready to Start                   |
| Spike Q-VP-1 (hand-curated viewing parameters)          | CDO + Android Lead       | 🟢 Ready to Start                   |
| CDO Filter Style Guide exhibit                          | CDO Yuki Tanaka-Chen     | 🆕 Not Started (Stage 1 Week 2)     |

---

## Non-Functional Requirements

| ID          | Category       | Requirement                                                              | Source       |
| :---------- | :------------- | :----------------------------------------------------------------------- | :----------- |
| NFR-LOC-01  | i18n           | Zero hardcoded user-visible strings; all via `strings.xml`               | Q-LANG-1     |
| NFR-PRIV-01 | Privacy        | Zero PII collection or transmission at v1.0                              | Q-HISTORY-1  |
| NFR-NET-01  | Connectivity   | Detect connectivity loss ≤ 5 s; show "No connection" empty state         | Q-OFFLINE-1  |
| NFR-TEL-01  | Telemetry      | Mapbox telemetry toggle in Settings; default on; links to Mapbox privacy | Q-TEL-1      |
| NFR-TOKEN-01| Security       | Mapbox Access Token never committed to source control in plaintext       | Q-TOKEN-1    |

---

_Approved by CPO (Marcus Tran-Yoshida) on — PENDING_
_Paired artifact: SRD v1 (`stage-1-requirements/SRD.md`)_
_Stage 0 package: `telescope/2026-05-28-mapaper-requirements-investigation/`_

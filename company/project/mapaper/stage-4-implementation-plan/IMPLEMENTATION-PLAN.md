# MAPAPER — Stage 4 Coding Implementation Plan

> **Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
> **Stage:** 4 — UML → Implementation Plan + Gantt
> **Produced by:** CTO Dr. Kenji Nakamura
> **Date:** 2026-06-06
> **Status:** APPROVED FOR STAGE 5 ENTRY (pending open-item gates — see §11)

> ⚠️ STAGE 3 DECISIONS ARE LOCKED. All ADRs and the TSD are immutable. Any request to change the technology stack during Stage 4 or Stage 5 is invalid and requires a new ADR plus a full Stage 3 re-entry — not an edit to existing documents.

---

## Table of Contents

1. [Platform Strategy](#1-platform-strategy)
2. [Track Activation](#2-track-activation)
3. [Technology Decision Registry](#3-technology-decision-registry)
4. [Task Decomposition](#4-task-decomposition)
5. [Cross-Track Dependencies](#5-cross-track-dependencies)
6. [Design Fidelity Checkpoint](#6-design-fidelity-checkpoint)
7. [Gantt Chart Reference](#7-gantt-chart-reference)
8. [Progress Sync Protocol](#8-progress-sync-protocol)
9. [CI/CD Readiness](#9-cicd-readiness)
10. [Requirements Traceability Matrix](#10-requirements-traceability-matrix)
11. [Risk Register](#11-risk-register)

---

## 1. Platform Strategy

MAPAPER v1.0 ships as an **Android-only product** under **Track A — FULL**. This decision is locked under ADR-001.

| Field                 | Value                                                |
| --------------------- | ---------------------------------------------------- |
| **Product ID**        | `io.dev.mapaper`                                     |
| **Platform**          | Android-only (Track A FULL)                          |
| **minSdk**            | 33 (Android 13)                                      |
| **targetSdk**         | 37 (Android 17)                                      |
| **compileSdk**        | 37                                                   |
| **Language**          | Kotlin 2.4.0 (K2 compiler)                           |
| **AGP**               | 9.2.0                                                |
| **Gradle**            | 9.4.1                                                |
| **JDK**               | 17                                                   |
| **Mapbox Maps SDK**   | 11.24.3                                              |
| **Compose Extension** | Mapbox Compose Extension 11.24.3                     |
| **Compose BOM**       | 2026.06.00                                           |
| **Design System**     | Material Design 3                                    |
| **Architecture**      | MVVM + Clean Architecture + Hilt DI                  |
| **Modules**           | `:app`, `:domain`, `:data`, `:presentation`          |
| **Authority**         | ADR-001, ADR-002 (locked under Technology Lock §3.2) |

Track B (iOS) and Track C (Cross-Platform / KMP) are **Dormant** for v1.0 and will not produce Stage 5 artifacts.

---

## 2. Track Activation

| Track   | Platform             | Status      | Headcount | Lead                | Notes                                                    |
| ------- | -------------------- | ----------- | --------- | ------------------- | -------------------------------------------------------- |
| Track A | Android              | **FULL**    | 7         | Kofi Asante-Mensah  | All Stage 5 development tasks assigned here              |
| Track B | iOS (Swift/UIKit)    | **Dormant** | —         | Seo-Yeon Park (TBD) | Seo-Yeon Park + 6 engineers reassigned to other projects |
| Track C | Cross-Platform (KMP) | **Dormant** | —         | Mei-Ling Johansson  | Reassigned; no deliverables at v1.0                      |

**Track A Team (7 engineers total):**

- Kofi Asante-Mensah — Android Chapter Lead (owns all Track A implementation, reports to VP Mobile)
- 6 Android Engineers reporting to Kofi

**Stage Coordinator:** Marcus Andersson (VP Mobile) — coordinates with CTO, CDO, and CSO at checkpoints.

---

## 3. Technology Decision Registry

All Architecture Decision Records (ADRs) and the Technology Selection Document (TSD) were produced at Stage 3 and approved by the CEO. They are **immutable** for the duration of Stage 5.

| ID      | Title                                                                                     | Locked | CTO Sign-off |
| ------- | ----------------------------------------------------------------------------------------- | ------ | ------------ |
| ADR-001 | Platform — Android-only, API 33+/37                                                       | ☑ Yes  | ☑ Yes        |
| ADR-002 | Architecture — Clean MVVM, Hilt, ModalBottomSheet, multi-module Gradle                    | ☑ Yes  | ☑ Yes        |
| ADR-003 | AGSL Filter Engine — RuntimeShader, 14 filters, compile-at-init                           | ☑ Yes  | ☑ Yes        |
| ADR-004 | Data Layer — bundled `landmarks.json` (AssetManager) + DataStore Preferences              | ☑ Yes  | ☑ Yes        |
| ADR-005 | String Key Taxonomy — `<feature>.<screen>.<element>` dot-notation, zero hardcoded strings | ☑ Yes  | ☑ Yes        |
| ADR-006 | Security Crypto — BuildConfig token injection, R8 obfuscation, no Keystore at v1.0        | ☑ Yes  | ☑ Yes        |
| ADR-007 | Security Storage — DataStore sandbox, `FLAG_SECURE` on crop screen, scoped MediaStore     | ☑ Yes  | ☑ Yes        |
| ADR-008 | Security API Key — two-token protocol, `local.properties`, pre-commit hook                | ☑ Yes  | ☑ Yes        |
| ADR-009 | Security Pinning — deferred at v1.0, SDK-managed TLS, Network Security Config             | ☑ Yes  | ☑ Yes        |
| **TSD** | Technology Selection Document v1.0 — all decisions locked as above                        | ☑ Yes  | ☑ Yes        |

> No ADR may be edited or overridden during Stage 5. Any technology change requires a new ADR filed with CTO + CIO and a full Stage 3 re-entry.

---

## 4. Task Decomposition

**Total estimated duration:** 11 weeks (parallel across Team of 7)
**Total tasks:** 47 numbered tasks across 5 phases

---

### Phase 1 — Foundation (Weeks 1–2)

> Objective: Stand up the buildable, lintable, test-green multi-module project with all security controls and CI/CD in place before any feature code is written.

| #    | Task                                                                                                                                           | Owner         | Dependencies |
| ---- | ---------------------------------------------------------------------------------------------------------------------------------------------- | ------------- | ------------ |
| 1.01 | Create Gradle multi-module project: `:app`, `:domain`, `:data`, `:presentation`                                                                | Kofi          | —            |
| 1.02 | Configure `compileSdk 37`, `minSdk 33`, `targetSdk 37`; set Kotlin 2.4.0 (K2), AGP 9.2.0, Gradle 9.4.1                                         | Kofi          | 1.01         |
| 1.03 | Add Compose BOM 2026.06.00 and Material Design 3 dependencies to `:presentation`                                                               | Android Eng 1 | 1.02         |
| 1.04 | Add Mapbox Maps SDK 11.24.3 + Mapbox Compose Extension 11.24.3 to `:presentation`                                                              | Android Eng 1 | 1.02         |
| 1.05 | Configure Hilt DI: `@HiltAndroidApp` on `MapaperApplication`, module graph wiring                                                              | Kofi          | 1.02         |
| 1.06 | Implement two-token protocol in `local.properties` (ADR-008): `MAPBOX_PUBLIC_TOKEN`, `MAPBOX_SECRET_TOKEN`; inject via `BuildConfig` (ADR-006) | Android Eng 2 | 1.02         |
| 1.07 | Write and register pre-commit hook to block `local.properties` commits; validate hook in CI (ADR-008)                                          | Android Eng 2 | 1.06         |
| 1.08 | Create `key-index.csv` enumerating all BuildConfig token fields, their injection points, and rotation owners (ADR-006)                         | Android Eng 2 | 1.07         |
| 1.09 | Configure R8 full-mode obfuscation; add initial keep-rules for Mapbox, Hilt, Compose (ADR-006)                                                 | Kofi          | 1.02         |
| 1.10 | Set up Network Security Config (`res/xml/network_security_config.xml`); reference in `AndroidManifest.xml` (ADR-009)                           | Android Eng 3 | 1.02         |
| 1.11 | Configure CI/CD pipeline (GitHub Actions or equivalent): build, lint, unit-test gates on every PR                                              | Android Eng 3 | 1.01         |
| 1.12 | Integrate Semgrep + CodeQL SAST scans into CI; set fail-on-high-severity policy                                                                | Android Eng 3 | 1.11         |
| 1.13 | Scaffold `strings.xml` with dot-notation key structure per ADR-005; add lint rule `HardcodedText` to block hardcoded strings in CI             | Android Eng 4 | 1.02         |
| 1.14 | Scaffold `SingleActivity` (`MapaperActivity`), application theme (`Cartographic Luxe`), dark-primary base theme                                | Android Eng 4 | 1.03         |

**Phase 1 Exit Gate:** All 14 tasks green, CI passes, pre-commit hook active, `key-index.csv` present, `strings.xml` scaffold committed.

---

### Phase 2 — Data + Domain Layer (Weeks 3–4)

> Objective: Implement the complete `:domain` and `:data` modules. All business logic is isolated from Android framework; unit-testable via plain JUnit.

| #    | Task                                                                                                                                                                           | Owner           | Dependencies           |
| ---- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --------------- | ---------------------- |
| 2.01 | Define `:domain` models: `Landmark`, `LandmarkCategory`, `LightPreset`, `FilterType`, `CameraParams`, `WallpaperResult`                                                        | Kofi            | Phase 1 complete       |
| 2.02 | Define `:domain` repository interfaces: `LandmarkRepository`, `FilterRepository`, `WallpaperRepository`, `SettingsRepository`                                                  | Kofi            | 2.01                   |
| 2.03 | Define `:domain` UseCases: `GetLandmarksUseCase`, `GetFeaturedLandmarksUseCase`, `SearchLandmarksUseCase`, `GetLandmarkByIdUseCase`                                            | Android Eng 1   | 2.02                   |
| 2.04 | Define `:domain` UseCases: `GetActiveLightPresetUseCase`, `SetLightPresetUseCase`, `ScheduleLightPresetPollingUseCase`                                                         | Android Eng 1   | 2.02                   |
| 2.05 | Define `:domain` UseCases: `GetActiveFilterUseCase`, `SetActiveFilterUseCase`                                                                                                  | Android Eng 2   | 2.02                   |
| 2.06 | Define `:domain` UseCases: `GetHistoryUseCase`, `AddHistoryEntryUseCase`, `ClearHistoryUseCase` (FIFO cap 200, NFR-DATA-01)                                                    | Android Eng 2   | 2.02                   |
| 2.07 | Define `:domain` UseCases: `SaveWallpaperUseCase`, `SetWallpaperUseCase`, `GetTelemetryConsentUseCase`, `SetTelemetryConsentUseCase`                                           | Android Eng 3   | 2.02                   |
| 2.08 | Implement `LightPresetSelector`: `dawn`/`day`/`dusk`/`night` presets mapped to `ZoneId.systemDefault()` + system time; 60s polling interval; foreground-only resume logic (R1) | Android Eng 3   | 2.03, 2.04             |
| 2.09 | Implement `:data` — `LandmarkJsonDataSource`: parse `landmarks.json` from `AssetManager` (ADR-004); produce `Landmark` domain models                                           | Android Eng 4   | 2.01                   |
| 2.10 | Implement `:data` — `LandmarkRepositoryImpl`: delegates to `LandmarkJsonDataSource`; exposes `Flow<List<Landmark>>`                                                            | Android Eng 4   | 2.02, 2.09             |
| 2.11 | Populate `landmarks.json` scaffold: 300 Country + 50 Transportation entries with all required fields (R2); note Q-LM-1 flag on `mapboxIconId` field (see §11)                  | Kofi            | 2.09                   |
| 2.12 | Implement `:data` — `FilterRepositoryImpl` backed by DataStore Preferences (ADR-004); persist active filter selection                                                          | Android Eng 5   | 2.02                   |
| 2.13 | Implement `:data` — `SettingsRepositoryImpl` backed by DataStore Preferences (ADR-004): telemetry toggle, onboarding seen flag                                                 | Android Eng 5   | 2.02                   |
| 2.14 | Implement `:data` — `HistoryRepositoryImpl` backed by DataStore Preferences (ADR-004): FIFO eviction at 200 entries (NFR-DATA-01)                                              | Android Eng 6   | 2.02, 2.06             |
| 2.15 | Implement AGSL Filter Engine (ADR-003): 14 `RuntimeShader` programs; compile-at-init via Hilt-provided singleton; apply via `RenderEffect` API                                 | Android Eng 6   | 2.05, Phase 1 complete |
| 2.16 | Write unit tests for all UseCases (JUnit 5, MockK); target ≥80% branch coverage on `:domain`                                                                                   | Android Eng 1–6 | 2.03–2.07              |

**Phase 2 Exit Gate:** All domain interfaces defined, all data sources implemented, AGSL engine initialised, unit tests ≥80% coverage on `:domain`.

---

### Phase 3 — Presentation Layer (Weeks 5–7)

> Objective: Implement all ViewModels, Compose screens, and UI components. Design Fidelity Checkpoint is scheduled at the end of this phase (Week 7).

| #    | Task                                                                                                                                                                                         | Owner           | Dependencies     |
| ---- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------- | ---------------- |
| 3.01 | Implement `MapViewModel`: orchestrates `MapboxMap` state, active landmark, light preset, filter selection, camera params                                                                     | Kofi            | Phase 2 complete |
| 3.02 | Implement `LandmarkPanelViewModel`: landmark list, featured section, search query, history; injects UseCases                                                                                 | Android Eng 1   | Phase 2 complete |
| 3.03 | Implement `FilterViewModel`: active filter state, tap dispatch to `SetActiveFilterUseCase`; ≤100ms tap latency (R4)                                                                          | Android Eng 2   | Phase 2 complete |
| 3.04 | Implement `SettingsViewModel`: telemetry toggle, onboarding-seen flag; delegates to `SettingsRepositoryImpl`                                                                                 | Android Eng 3   | Phase 2 complete |
| 3.05 | Implement `MapScreen`: `MapboxMap` fullscreen Compose composable with `MapEffect`; attach `MapViewModel`                                                                                     | Kofi            | 3.01             |
| 3.06 | Implement `MapboxMap` camera integration: `flyTo`/`easeTo` animations ≤2s (R3); hand-curated `CameraParams` binding; indoor/outdoor mode toggle                                              | Kofi            | 3.05             |
| 3.07 | Implement time-of-day lighting: subscribe `MapViewModel` to `LightPresetSelector`; apply Mapbox Standard `setLights()` call for each preset (R1); verify foreground resume + 60s poll        | Android Eng 1   | 3.05, 2.08       |
| 3.08 | Implement `FilterStrip`: horizontal `LazyRow` of 14 filter chips; `Cartographic Luxe` styling; connect to `FilterViewModel`; apply `RenderEffect` to map surface (R4)                        | Android Eng 2   | 3.03, 3.05       |
| 3.09 | Implement `LandmarkPanelSheet`: `ModalBottomSheet` containing landmark list `LazyColumn`; Featured section at top; search bar integration; connect to `LandmarkPanelViewModel` (R2, ADR-002) | Android Eng 3   | 3.02, 3.05       |
| 3.10 | Implement `SearchSheet`: standalone `ModalBottomSheet` with `TextField`; debounced search ≥300ms; results list connecting `SearchLandmarksUseCase`                                           | Android Eng 4   | 3.02             |
| 3.11 | Implement `HistorySheet`: `ModalBottomSheet` listing recent selections; displays up to 200 entries; FIFO cap enforced at repository (ADR-004, NFR-DATA-01)                                   | Android Eng 4   | 3.02             |
| 3.12 | Implement FAB stack: Landmark FAB, Random FAB, Save FAB, Settings FAB; `Cartographic Luxe` amber bronze `#E8A74B` accent; animated show/hide on scroll (R5)                                  | Android Eng 5   | 3.05             |
| 3.13 | Implement `SettingsSheet`: `ModalBottomSheet`; telemetry toggle row; Mapbox attribution chip; app version row; connect to `SettingsViewModel` (R5, NFR-TEL-01)                               | Android Eng 5   | 3.04             |
| 3.14 | Apply `Cartographic Luxe` IDS v2.0: `Bonheur Royale` typeface for nameplate, `Roboto Mono` for coordinates display, `Google Sans Flex` for body UI; Mapbox attribution chip styling          | Android Eng 6   | 3.05             |
| 3.15 | Implement connectivity detection: `ConnectivityManager.NetworkCallback`; surface "no connectivity" snackbar; detection latency ≤5s (NFR-NET-01)                                              | Android Eng 6   | 3.05             |
| 3.16 | Write ViewModel unit tests (MockK, Turbine for Flow); integration tests for `MapboxMap` composable (Compose Test Rule); target ≥80% coverage on `:presentation`                              | Android Eng 1–6 | 3.01–3.15        |

**Phase 3 Exit Gate:** All screens renderable end-to-end, FilterStrip functional, panels open/close correctly, ≥80% `:presentation` coverage. Design Fidelity Checkpoint held at end of Phase 3 (see §6).

---

### Phase 4 — Save+Set Flow + Onboarding (Weeks 8–9)

> Objective: Implement the wallpaper save+set flow (PixelCopy → Preview/Crop → WallpaperManager + MediaStore), apply `FLAG_SECURE` as required by ADR-007, and ship the onboarding activity.

| #    | Task                                                                                                                                                                     | Owner         | Dependencies     |
| ---- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------- | ---------------- |
| 4.01 | Implement `SaveCaptureUseCase`: `PixelCopy.request()` API; capture visible `MapboxMap` surface to `Bitmap`; handle errors and partial capture cases                      | Kofi          | Phase 3 complete |
| 4.02 | Implement `PreviewCropScreen`: Compose fullscreen screen; display captured `Bitmap`; pinch-to-zoom crop; apply `FLAG_SECURE` to this window (ADR-007)                    | Android Eng 1 | 4.01             |
| 4.03 | Implement `WallpaperManager.setBitmap()` call from `SaveWallpaperUseCase`; surface result state to `MapViewModel`                                                        | Android Eng 2 | 4.01             |
| 4.04 | Implement `MediaStore` scoped write: save wallpaper to `Pictures/Mapaper/` using `ContentResolver` + scoped storage API (ADR-007)                                        | Android Eng 2 | 4.01             |
| 4.05 | Wire Save+Set full flow: FAB → `SaveCaptureUseCase` → `PreviewCropScreen` → user confirm → `WallpaperManager` + `MediaStore`; end-to-end ≤1.5s save+set time (NFR)       | Kofi          | 4.01–4.04        |
| 4.06 | Implement `OnboardingActivity`: permission rationale screens; Mapbox terms acknowledgement; telemetry opt-in screen; mark `onboarding_seen` flag in `SettingsRepository` | Android Eng 3 | Phase 2 complete |
| 4.07 | Implement onboarding navigation guard: check `onboarding_seen` on cold start; redirect to `OnboardingActivity` if unseen                                                 | Android Eng 3 | 4.06, 3.05       |
| 4.08 | Write instrumented tests for `PreviewCropScreen` (`FLAG_SECURE` enforcement); `WallpaperManager` mock test; `MediaStore` write test                                      | Android Eng 4 | 4.02–4.04        |

**Phase 4 Exit Gate:** Full save+set flow completes ≤1.5s on reference device, `FLAG_SECURE` verified on crop screen, `MediaStore` write confirmed, onboarding guard active.

---

### Phase 5 — Integration + Polish + Pre-handoff (Weeks 10–11)

> Objective: Close all open items (CTO-09, Q-LM-1, SR-007, SIS), complete accessibility pass, string extraction audit, and conduct CTO internal review before Stage 6 handoff.

| #    | Task                                                                                                                                                                                                                                                    | Owner                          | Dependencies     |
| ---- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------ | ---------------- |
| 5.01 | Accessibility audit: `contentDescription` for all interactive Compose elements; keyboard/D-pad navigation; minimum touch target 48dp; test with TalkBack                                                                                                | Android Eng 5                  | Phase 4 complete |
| 5.02 | String Extraction Readiness Check: Tomas Dvoracek verifies zero hardcoded strings via `strings.xml` lint rule and manual audit of all screens; produce readiness sign-off (ADR-005, NFR-LOC-01)                                                         | Android Eng 4 + Tomas Dvoracek | Phase 3 complete |
| 5.03 | **CTO-09 Open Item:** Verify `MapboxTelemetry` API method name against Mapbox Maps SDK 11.24.3 javadoc; confirm `SettingsViewModel` telemetry toggle wires to the correct API method; update `key-index.csv` if method name differs from TSD assumption | Kofi + CTO                     | 3.04, 3.13       |
| 5.04 | **Q-LM-1 Spike (parallel track):** Android Lead audits `mapboxIconId` values for all 350 landmark entries in `landmarks.json`; cross-reference Mapbox POI icon catalogue; populate missing values or document gaps                                      | Kofi                           | 2.11             |
| 5.05 | **SR-007 (parallel track):** CSO Dr. Sarah Chen + Kofi complete Mapbox token-handling runbook; document token rotation procedure, incident response for token exposure, and revocation steps; file as `security/sr-007-token-runbook.md`                | CSO + Kofi                     | ADR-008, 1.08    |
| 5.06 | **SIS:** CSO Dr. Sarah Chen produces and signs Security Implementation Specification; CTO countersigns; SIS must be present and signed before Stage 5 Day 1 gate (pre-condition, tracked here as final verification task)                               | CSO + CTO                      | SR-007 complete  |
| 5.07 | Performance profiling: cold start baseline on Pixel 7 (reference device); ≤2.5s cold start, ≥55 FPS sustained @ 1080p, filter switch ≥45 FPS; battery ≤2%/10min idle; network ≤500KB/switch; APK size ≤35MB                                             | Android Eng 6                  | Phase 4 complete |
| 5.08 | APK size verification: check release APK ≤35MB; trim unused assets and Mapbox tile sources if over budget                                                                                                                                               | Android Eng 6                  | 5.07             |
| 5.09 | End-to-end smoke test pass: all R1–R6 flows executed on at least three physical API 33 devices                                                                                                                                                          | Android Eng 5–6                | 5.07             |
| 5.10 | Zero-PII verification: static analysis + log review to confirm no PII captured or transmitted (NFR-PRIV-01)                                                                                                                                             | Android Eng 3                  | Phase 4 complete |
| 5.11 | Final `strings.xml` completeness check: all string keys referenced in code have translations scaffold; no `null` values; lint clean                                                                                                                     | Android Eng 4                  | 5.02             |
| 5.12 | CTO internal review: Dr. Kenji Nakamura reviews final diff against Stage 3 UML package; confirm architectural compliance; produce review sign-off memo                                                                                                  | CTO                            | 5.03–5.11        |
| 5.13 | Stage 5 → Stage 6 handoff package preparation: update `progress.md`, `session-log.md`, `checkpoint.json`; notify VP Mobile (Marcus Andersson) and Test Lead (Priscilla Oduya)                                                                           | Kofi + CTO                     | 5.12             |

**Phase 5 Exit Gate:** CTO-09 resolved, Q-LM-1 closed or documented, SR-007 and SIS signed, performance targets met, zero hardcoded strings, zero PII, CTO review memo issued. Stage 6 gate opens.

---

## 5. Cross-Track Dependencies

With Track B and Track C dormant, there are **no cross-track dependencies** for MAPAPER v1.0. All dependency relationships are internal to Track A.

**Internal layer dependency order (mandatory):**

```
:domain  ←  :data  ←  :presentation  ←  :app
```

- `:domain` must be fully defined before `:data` implementations begin
- `:data` implementations must be complete before `:presentation` ViewModels can be unit-tested end-to-end
- `:presentation` must be feature-complete before Phase 4 (Save+Set) and Phase 5 (Polish) work begins

**External dependency checkpoints:**

| Dependency                        | External Party           | Required By             |
| --------------------------------- | ------------------------ | ----------------------- |
| SR-007 token runbook complete     | CSO Dr. Sarah Chen       | Before Stage 5 Day 1    |
| SIS signed                        | CSO Dr. Sarah Chen + CTO | Before Stage 5 Day 1    |
| Q-LM-1 spike result               | Kofi (Android Lead)      | Before Phase 5 complete |
| CTO-09 API method verification    | Kofi + CTO               | Phase 5 (5.03)          |
| String Extraction Readiness Check | Tomas Dvoracek           | Phase 5 (5.02)          |
| Design Fidelity Checkpoint        | CDO + CTO + Android Lead | End of Phase 3          |

---

## 6. Design Fidelity Checkpoint

| Field            | Value                                                                                                                                                                                                                                                                                                         |
| ---------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Scheduled**    | End of Phase 3 — Week 7                                                                                                                                                                                                                                                                                       |
| **Trigger**      | ~60% feature completion (all screens rendered, filter strip live, panels open)                                                                                                                                                                                                                                |
| **Participants** | CDO Yuki Tanaka-Chen · CTO Dr. Kenji Nakamura · Android Chapter Lead Kofi Asante-Mensah                                                                                                                                                                                                                       |
| **Agenda**       | Review all live Compose screens against IDS v2.0 (Cartographic Luxe) Figma reference; verify amber bronze accent `#E8A74B`, typeface application (`Bonheur Royale` nameplate, `Roboto Mono` coordinates, `Google Sans Flex` body), map canvas always-dark, ModalBottomSheet panel behaviour, FAB stack layout |
| **Output**       | Design Fidelity Review memo (CDO sign-off); list of P2/P3 design defects with Phase 5 remediation tasks                                                                                                                                                                                                       |
| **Blocker?**     | CDO sign-off required before Phase 5 begins. P0/P1 design defects block Stage 6 entry.                                                                                                                                                                                                                        |

---

## 7. Gantt Chart Reference

See **[GANTT.md](./GANTT.md)** in this directory for the full 11-week text-based Gantt chart.

The Gantt shows:

- 5 phase bars (Phase 1–5) with start/end weeks
- Design Fidelity Checkpoint milestone at Week 7
- Q-LM-1 and SR-007 as parallel tracks within Phase 5 (Weeks 10–11)
- CTO internal review at Weeks 10–11
- Stage 5 → Stage 6 handoff milestone at end of Week 11

---

## 8. Progress Sync Protocol

Per AGENTS.md §8.4 and workspace-conventions.md, the following three files must be maintained within this project folder from Stage 4 onward:

| File              | Location                   | Purpose                             |
| ----------------- | -------------------------- | ----------------------------------- |
| `progress.md`     | `company/project/mapaper/` | Real-time state of each phase/task  |
| `session-log.md`  | `company/project/mapaper/` | Audit trail of decisions and events |
| `checkpoint.json` | `company/project/mapaper/` | Machine-readable milestone state    |

**Sync cadence:**

| Event                            | Action                                                                       |
| -------------------------------- | ---------------------------------------------------------------------------- |
| Phase exit gate met              | Update `checkpoint.json` phase status to `complete`; log in `session-log.md` |
| Task estimate exceeded by >20%   | CTO → CPO (Marcus Tran-Yoshida) schedule risk notification                   |
| Open item resolved (CTO-09 etc.) | Log closure in `session-log.md` and update risk register in this document    |
| Stage 5 → Stage 6 handoff        | Notify VP Mobile (Marcus Andersson) + Test Lead (Priscilla Oduya)            |

---

## 9. CI/CD Readiness

| Component                          | Status                | Notes                                                                          |
| ---------------------------------- | --------------------- | ------------------------------------------------------------------------------ |
| Android CI (build + lint + test)   | **Ready**             | GitHub Actions; configured in Phase 1 (Task 1.11)                              |
| iOS CI                             | **N/A**               | Track B Dormant                                                                |
| KMP/Cross-Platform CI              | **N/A**               | Track C Dormant                                                                |
| SAST — Semgrep                     | **Ready**             | Configured in Phase 1 (Task 1.12); fail-on-high-severity                       |
| SAST — CodeQL                      | **Ready**             | Configured in Phase 1 (Task 1.12)                                              |
| DAST — OWASP ZAP                   | **Stage 7**           | Scheduled at Stage 7 (Automated Testing); not applicable during Stage 5        |
| Device Farm                        | **Firebase Test Lab** | Instrumented tests run against API 33 matrix; configured at Phase 4 entry      |
| Pre-commit hook (token guard)      | **Ready**             | Configured in Phase 1 (Task 1.07); blocks `local.properties` commits (ADR-008) |
| Hardcoded-text lint rule           | **Ready**             | Configured in Phase 1 (Task 1.13); `HardcodedText` error in CI (ADR-005)       |
| Security Implementation Spec (SIS) | **Not yet signed**    | CSO sign-off required before Stage 5 Day 1 (see §11, SR-007/SIS open item)     |
| `key-index.csv`                    | **Phase 1 task**      | Task 1.08; must be committed before Phase 2 begins                             |

---

## 10. Requirements Traceability Matrix

Full Requirements Traceability Matrix: **see `RTM.md`** in this folder (to be produced as part of Stage 4 package).

**Coverage summary:**

| Source    | Requirements Count | Notes                                                                                                       |
| --------- | ------------------ | ----------------------------------------------------------------------------------------------------------- |
| PRD       | 56                 | R1–R6 functional + NFR-LOC-01, NFR-PRIV-01, NFR-NET-01, NFR-TEL-01, NFR-TOKEN-01, NFR-DATA-01 and sub-items |
| SRD       | 15                 | Security controls from ADR-006 through ADR-009 + CSO-mandated controls                                      |
| **Total** | **71**             |                                                                                                             |

All 71 requirements must be mapped to a task in §4 before Stage 5 begins. Unmapped requirements at Stage 5 entry are a P1 defect against this plan.

---

## 11. Risk Register

| ID                   | Description                                                                                                                                                                   | Owner               | Probability        | Impact   | Mitigation                                                                                                                                                      | Status                |
| -------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------- | ------------------ | -------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------- |
| **CTO-09**           | `MapboxTelemetry` API method name in SDK 11.24.3 may differ from TSD assumption. If incorrect, `SettingsViewModel` telemetry toggle will not function (R5, NFR-TEL-01).       | Kofi + CTO          | Medium             | High     | Task 5.03: verify against Mapbox javadoc before Phase 5 complete. One-day spike allocated.                                                                      | **Open**              |
| **Q-LM-1**           | `mapboxIconId` values unpopulated for all 350 `landmarks.json` entries. Without valid icon IDs, map POI rendering (R2) will fall back to default icons or show empty markers. | Kofi (Android Lead) | High               | Medium   | Task 2.11 flags field; Task 5.04 spike to audit Mapbox POI icon catalogue and populate values or document fallback strategy. Must close before Stage 6.         | **Open**              |
| **SR-007**           | Mapbox token-handling runbook not yet complete. Without documented rotation and revocation procedure, an exposed token cannot be remediated quickly (ADR-008).                | CSO + Kofi          | Low (process risk) | Critical | Task 5.05: CSO + Android Lead produce runbook in parallel during Phase 5; runbook + SIS must be signed before Stage 5 Day 1. This is a **pre-Stage-5 gate**.    | **Open — Pre-5 gate** |
| **SIS**              | Security Implementation Specification not yet signed by CSO. Required before Stage 5 Day 1.                                                                                   | CSO + CTO           | Low                | Critical | Task 5.06: final verification that SIS is signed; if not signed, Stage 5 cannot begin.                                                                          | **Open — Pre-5 gate** |
| **MAPBOX-MIGRATION** | Mapbox Maps SDK may release v12 during Stage 5 (11 weeks). A mid-stream migration would invalidate ADR-002 API surface assumptions and require a new ADR.                     | Kofi                | Low                | High     | Monitor Mapbox changelog weekly. Do not upgrade during Stage 5 unless SDK 11.24.3 reaches a critical security CVE. Any upgrade requires CTO approval + new ADR. | **Monitoring**        |

---

_Produced by CTO Dr. Kenji Nakamura · Stage 4 — MAPAPER v1.0 · 2026-06-06_
_Next stage: Stage 5 — Software Development (pending SR-007 + SIS pre-gate closure)_

# MAPAPER — Requirements Traceability Matrix (RTM)

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App  
**Stage:** 4 — Implementation Plan  
**Document:** RTM v1  
**Authors:** CPO Marcus Tran-Yoshida · CTO Dr. Kenji Nakamura  
**Date:** 2026-06-06  
**Status:** Baseline — all requirements ☐ Not Started (Stage 5 implementation pending gate approval)

---

## 1. Purpose

This RTM provides full traceability from every PRD and SRD requirement to its corresponding IDS
section, UML element, Stage 4 implementation task, and planned test case. It is the single source
of truth for coverage accountability from Stage 4 through Stage 6 sign-off.

**Gate criterion:** 100% of REQ and SEC entries must reach ☑ Implemented + ✓ Tested before Stage 6
Architectural & Conformance Review can be opened.

---

## 2. Legend

| Symbol        | Meaning                            |
| ------------- | ---------------------------------- |
| ☐ Not Started | Not yet implemented (Stage 4 base) |
| ⚙ In Progress | Implementation under way (Stage 5) |
| ☑ Implemented | Code complete, awaiting test       |
| ✓ Tested      | Test case executed and passed      |
| P0            | Critical — blocks release          |
| P1            | High — blocks release              |
| P2            | Medium — user decides              |

---

## 3. PRD Requirements

### R1 — Time-of-Day Lighting

| ID      | Requirement                                                     | Priority | IDS Section | UML Element                               | Task(s)      | Test Case | Status        |
| ------- | --------------------------------------------------------------- | -------- | ----------- | ----------------------------------------- | ------------ | --------- | ------------- |
| REQ-001 | Light preset matches local time on launch                       | P0       | §3.1        | LightPresetSelector, MapUiState           | T-018        | TC-001    | ☐ Not Started |
| REQ-002 | Preset updates within 60 s of time-boundary crossing            | P0       | §3.1        | LightPresetSelector (polling flow)        | T-023        | TC-002    | ☐ Not Started |
| REQ-003 | 3D landmarks visible (show3dLandmarks=true, show3dObjects=true) | P0       | §3.1        | MapScreen, Mapbox config                  | T-024        | TC-003    | ☐ Not Started |
| REQ-004 | All 4 presets render without crash on Android 13+               | P0       | §3.1        | LightPresetSelector, MapScreen            | T-018, T-024 | TC-004    | ☐ Not Started |
| REQ-005 | No location permission requested                                | P0       | §3.1        | AndroidManifest (no ACCESS\_\*\_LOCATION) | T-004        | TC-005    | ☐ Not Started |
| REQ-006 | Seamless preset transition (no flash or cut)                    | P1       | §3.1        | MapScreen animation                       | T-024        | TC-006    | ☐ Not Started |
| REQ-007 | Foreground resume evaluates current time immediately            | P1       | §3.1        | MapViewModel (Lifecycle.RESUMED)          | T-023        | TC-007    | ☐ Not Started |

### R2 — Landmark Panel

| ID      | Requirement                                                                      | Priority | IDS Section | UML Element                                      | Task(s)      | Test Case | Status        |
| ------- | -------------------------------------------------------------------------------- | -------- | ----------- | ------------------------------------------------ | ------------ | --------- | ------------- |
| REQ-008 | Landmark panel opens as ModalBottomSheet                                         | P0       | §4.1        | LandmarkPanelSheet, MapUiState.showLandmarkPanel | T-026        | TC-008    | ☐ Not Started |
| REQ-009 | Panel sections: Featured (8 cities), Country (300), Transportation (50) in order | P0       | §4.2        | LandmarkPanelSheet, GetLandmarksUseCase          | T-015, T-026 | TC-009    | ☐ Not Started |
| REQ-010 | Exactly 300 Country + 50 Transportation entries at v1.0                          | P0       | §4.2        | LandmarkRepositoryImpl, landmarks.json           | T-011, T-012 | TC-010    | ☐ Not Started |
| REQ-011 | Featured city Premium Detail badge                                               | P1       | §4.3        | LandmarkPanelSheet (featured flag)               | T-026        | TC-011    | ☐ Not Started |
| REQ-012 | Panel fully scrollable, no overflow                                              | P1       | §4.1        | LandmarkPanelSheet (LazyColumn)                  | T-026        | TC-012    | ☐ Not Started |
| REQ-013 | Tap entry navigates camera to landmark                                           | P0       | §4.4        | NavigateToLandmarkUseCase, MapViewModel          | T-017, T-023 | TC-013    | ☐ Not Started |
| REQ-014 | All entries from bundled landmarks.json, no network                              | P0       | §4.5        | LandmarkDataSource (AssetManager)                | T-011        | TC-014    | ☐ Not Started |
| REQ-015 | Panel renders on 360 dp–600 dp                                                   | P1       | §2.1        | LandmarkPanelSheet (responsive layout)           | T-026        | TC-015    | ☐ Not Started |
| REQ-016 | contentDescription on landmark rows (name_en + country)                          | P1       | §9.1        | LandmarkPanelSheet (Modifier.semantics)          | T-036        | TC-016    | ☐ Not Started |

### R3 — Camera Parameters

| ID      | Requirement                                                  | Priority | IDS Section | UML Element                            | Task(s)        | Test Case | Status        |
| ------- | ------------------------------------------------------------ | -------- | ----------- | -------------------------------------- | -------------- | --------- | ------------- |
| REQ-017 | Camera animates to landmark zoom/pitch/bearing on selection  | P0       | §5.1        | NavigateToLandmarkUseCase, MapboxMap   | T-017, T-024   | TC-017    | ☐ Not Started |
| REQ-018 | Animation uses flyTo/easeTo ≤ 2 s                            | P0       | §5.2        | NavigateToLandmarkUseCase              | T-017          | TC-018    | ☐ Not Started |
| REQ-019 | Non-null/non-default zoom, pitch, bearing in PRODUCTION JSON | P0       | §5.1        | landmarks.json (Spike Q-VP-1 complete) | T-039 (Q-LM-1) | TC-019    | ☐ Not Started |
| REQ-020 | cameraMode:indoor switches to indoor style before animation  | P1       | §5.3        | NavigateToLandmarkUseCase (cameraMode) | T-017          | TC-020    | ☐ Not Started |
| REQ-021 | cameraMode:outdoor uses standard Mapbox Standard rendering   | P0       | §5.3        | MapScreen (Mapbox Standard)            | T-024          | TC-021    | ☐ Not Started |
| REQ-022 | mapboxIconId non-null for all 350 entries                    | P0       | §5.1        | landmarks.json (Spike Q-LM-1)          | T-039          | TC-022    | ☐ Not Started |
| REQ-023 | Hand-curated camera entries clipping-free                    | P1       | §5.4        | landmarks.json curation                | T-039          | TC-023    | ☐ Not Started |

### R4 — AGSL Filters

| ID      | Requirement                                               | Priority | IDS Section | UML Element                                       | Task(s)      | Test Case | Status        |
| ------- | --------------------------------------------------------- | -------- | ----------- | ------------------------------------------------- | ------------ | --------- | ------------- |
| REQ-024 | LazyRow filter strip, all 14 filters visible              | P0       | §6.1        | FilterStrip composable                            | T-025        | TC-024    | ☐ Not Started |
| REQ-025 | Filter applies within 100 ms via Modifier.graphicsLayer   | P0       | §6.2        | ApplyFilterUseCase, FilterViewModel               | T-022, T-025 | TC-025    | ☐ Not Started |
| REQ-026 | Filter applies to full MapView composite (not UI overlay) | P0       | §6.3        | FilterStrip (RenderEffect on MapboxMap container) | T-025        | TC-026    | ☐ Not Started |
| REQ-027 | Filter strip renders ≥ 45 FPS during switch               | P0       | §6.4        | FilterStrip (GPU shader)                          | T-025        | TC-027    | ☐ Not Started |
| REQ-028 | AGSL compile failure → silent fallback to Original        | P1       | §6.5        | ApplyFilterUseCase (try-catch)                    | T-022        | TC-028    | ☐ Not Started |
| REQ-029 | Selected filter persists on landmark navigation           | P1       | §6.6        | FilterViewModel (StateFlow)                       | T-025        | TC-029    | ☐ Not Started |
| REQ-030 | Filter included in PixelCopy capture                      | P0       | §7.1        | SaveWallpaperFlow (PixelCopy on filtered frame)   | T-030        | TC-030    | ☐ Not Started |
| REQ-031 | Filter intensity within CDO style guide ceilings          | P1       | §6.7        | AGSL shader implementations                       | T-021        | TC-031    | ☐ Not Started |
| REQ-032 | Original first, selected by default on first launch       | P1       | §6.1        | FilterViewModel (initial state)                   | T-025        | TC-032    | ☐ Not Started |

### R5 — Immersive UI/UX

| ID      | Requirement                                                                               | Priority | IDS Section | UML Element                                   | Task(s)             | Test Case | Status        |
| ------- | ----------------------------------------------------------------------------------------- | -------- | ----------- | --------------------------------------------- | ------------------- | --------- | ------------- |
| REQ-033 | App launches to MainActivity after onboarding                                             | P0       | §2.2        | OnboardingActivity → MainActivity             | T-004, T-033        | TC-033    | ☐ Not Started |
| REQ-034 | All 8 surfaces accessible without leaving MainActivity                                    | P0       | §2.3        | MapScreen (all sheets hosted in Compose tree) | T-023, T-024        | TC-034    | ☐ Not Started |
| REQ-035 | No new Activity during normal usage except OnboardingActivity                             | P0       | §2.3        | Single-Activity architecture (ADR-002)        | T-004               | TC-035    | ☐ Not Started |
| REQ-036 | Onboarding 3 screens, skippable, DataStore flag                                           | P0       | §8.1        | OnboardingActivity, PreferencesDataStore      | T-014, T-033        | TC-036    | ☐ Not Started |
| REQ-037 | Landmark panel ModalBottomSheet with correct sections                                     | P0       | §4.1        | LandmarkPanelSheet                            | T-026               | TC-037    | ☐ Not Started |
| REQ-038 | Search ModalBottomSheet with OutlinedTextField, instant results                           | P0       | §4.6        | SearchSheet, SearchViewModel                  | T-027               | TC-038    | ☐ Not Started |
| REQ-039 | History ModalBottomSheet, 200 entries, reverse-chronological                              | P0       | §4.7        | HistorySheet, HistoryViewModel                | T-028               | TC-039    | ☐ Not Started |
| REQ-040 | Random FAB, no-repeat sliding window N=60                                                 | P1       | §4.8        | GetRandomLandmarkUseCase                      | T-016               | TC-040    | ☐ Not Started |
| REQ-041 | Save+Set flow: chrome hide, PixelCopy, Preview+Crop, WallpaperManager+MediaStore, restore | P0       | §7.1        | SaveWallpaperFlow                             | T-030, T-031, T-032 | TC-041    | ☐ Not Started |
| REQ-042 | Attribution chip always visible (never hidden in any state)                               | P0       | §2.4        | MapScreen (always-on composable)              | T-024               | TC-042    | ☐ Not Started |
| REQ-043 | Settings with Telemetry toggle, DataStore persistence                                     | P0       | §4.9        | SettingsSheet, SettingsViewModel              | T-029               | TC-043    | ☐ Not Started |

### NFRs — Non-Functional Requirements

| ID      | Requirement                                                  | Priority | IDS Section | UML Element                                   | Task(s)      | Test Case | Status        |
| ------- | ------------------------------------------------------------ | -------- | ----------- | --------------------------------------------- | ------------ | --------- | ------------- |
| REQ-044 | Zero hardcoded user-visible strings (NFR-LOC-01)             | P0       | §10.1       | All composables (stringResource only)         | T-037        | TC-044    | ☐ Not Started |
| REQ-045 | Zero PII collection/transmission (NFR-PRIV-01)               | P0       | —           | DataStore only (device-local)                 | T-013, T-014 | TC-045    | ☐ Not Started |
| REQ-046 | Connectivity detection ≤ 5 s, empty state shown (NFR-NET-01) | P1       | §3.2        | ConnectivityObserver, MapScreen               | T-034        | TC-046    | ☐ Not Started |
| REQ-047 | Mapbox Telemetry toggle in Settings (NFR-TEL-01)             | P0       | §4.9        | SettingsViewModel (MapboxTelemetry API)       | T-029        | TC-047    | ☐ Not Started |
| REQ-048 | Token never in source control (NFR-TOKEN-01)                 | P0       | —           | local.properties, pre-commit hook, .gitignore | T-008        | TC-048    | ☐ Not Started |
| REQ-049 | History cap 200 entries FIFO (NFR-DATA-01)                   | P0       | §4.7        | HistoryRepositoryImpl (DataStore updateData)  | T-013        | TC-049    | ☐ Not Started |
| REQ-050 | Cold start ≤ 2.5 s                                           | P1       | PRD §6      | MainActivity (Hilt init, Map load)            | T-004        | TC-050    | ☐ Not Started |
| REQ-051 | Sustained FPS ≥ 55 @ 1080 p idle                             | P1       | PRD §6      | MapScreen (Mapbox 3D rendering)               | T-024        | TC-051    | ☐ Not Started |
| REQ-052 | Filter switch FPS ≥ 45                                       | P0       | PRD §6      | FilterStrip (AGSL RenderEffect)               | T-025        | TC-052    | ☐ Not Started |
| REQ-053 | Save+Set round-trip ≤ 1.5 s                                  | P1       | PRD §6      | SaveWallpaperFlow                             | T-030, T-032 | TC-053    | ☐ Not Started |
| REQ-054 | Battery drain ≤ 2%/10 min idle                               | P2       | PRD §6      | MapScreen (Mapbox rendering, light polling)   | T-023        | TC-054    | ☐ Not Started |
| REQ-055 | Network per landmark switch ≤ 500 KB                         | P1       | PRD §6      | Mapbox tile cache (warm switch)               | T-017        | TC-055    | ☐ Not Started |
| REQ-056 | APK size ≤ 35 MB (R8 minified)                               | P1       | PRD §6      | R8 config, ProGuard rules                     | T-006        | TC-056    | ☐ Not Started |

---

## 4. SRD Security Requirements

| ID      | Requirement                                                          | Priority | IDS Section | UML Element      | SIS Section | Task(s)      | Test Case | Status        |
| ------- | -------------------------------------------------------------------- | -------- | ----------- | ---------------- | ----------- | ------------ | --------- | ------------- |
| SEC-001 | Mapbox token stored in BuildConfig only (ADR-006, ADR-008)           | P0       | —           | SR-007 policy    | SIS §1      | T-006        | TC-S01    | ☐ Not Started |
| SEC-002 | local.properties excluded from VCS (.gitignore enforced)             | P0       | —           | —                | SIS §1      | T-002        | TC-S02    | ☐ Not Started |
| SEC-003 | Token sourced from BuildConfig.MAPBOX_ACCESS_TOKEN only              | P0       | —           | ADR-008          | SIS §1      | T-003        | TC-S03    | ☐ Not Started |
| SEC-004 | Token URL-restricted at Mapbox console (android:io.dev.mapaper)      | P0       | —           | ADR-008          | SIS §1      | T-008 (doc.) | TC-S04    | ☐ Not Started |
| SEC-005 | Pre-commit hook blocks token leakage to VCS                          | P0       | —           | ADR-008          | SIS §1      | T-008        | TC-S05    | ☐ Not Started |
| SEC-006 | R8 full-mode obfuscation enabled                                     | P1       | —           | ADR-006          | SIS §2      | T-006        | TC-S06    | ☐ Not Started |
| SEC-007 | R8 ProGuard keep rules for Mapbox SDK retention                      | P1       | —           | ADR-006          | SIS §2      | T-006        | TC-S07    | ☐ Not Started |
| SEC-008 | FLAG_SECURE on Preview & Crop screen                                 | P1       | —           | ADR-007          | SIS §3      | T-031        | TC-S08    | ☐ Not Started |
| SEC-009 | android:usesCleartextTraffic=false in AndroidManifest                | P0       | —           | ADR-009          | SIS §4      | T-004        | TC-S09    | ☐ Not Started |
| SEC-010 | android:exported=false on all non-launcher components                | P1       | —           | SR-013           | SIS §5      | T-004        | TC-S10    | ☐ Not Started |
| SEC-011 | Scoped MediaStore for wallpaper captures (no WRITE_EXTERNAL_STORAGE) | P0       | —           | ADR-007          | SIS §3      | T-032        | TC-S11    | ☐ Not Started |
| SEC-012 | No location permissions in AndroidManifest                           | P0       | —           | SRD §4           | SIS §5      | T-004        | TC-S12    | ☐ Not Started |
| SEC-013 | Mapbox Telemetry opt-out toggle (SR-015)                             | P0       | §4.9        | ADR-008          | SIS §1      | T-029        | TC-S13    | ☐ Not Started |
| SEC-014 | TLS 1.2+ via Network Security Config + Mapbox SDK                    | P0       | —           | ADR-009          | SIS §4      | T-004        | TC-S14    | ☐ Not Started |
| SEC-015 | DataStore for non-PII local storage (no SQLite plaintext)            | P1       | —           | ADR-004, ADR-007 | SIS §3      | T-013, T-014 | TC-S15    | ☐ Not Started |

---

## 5. Coverage Summary

| Scope            | Total | Implemented | Tested | Coverage |
| ---------------- | ----: | ----------: | -----: | -------: |
| PRD Requirements |    56 |           0 |      0 |       0% |
| SRD Requirements |    15 |           0 |      0 |       0% |
| **Total**        |    71 |           0 |      0 |       0% |

**Gate criterion:** 100% coverage (71/71 ☑ Implemented + ✓ Tested) required for Stage 6
Architectural & Conformance Review sign-off.

### Priority breakdown

| Priority | PRD Count | SRD Count | Total |
| -------- | --------: | --------: | ----: |
| P0       |        35 |        10 |    45 |
| P1       |        19 |         5 |    24 |
| P2       |         1 |         0 |     1 |
| P3       |         1 |         0 |     1 |

> P0 items (45) block Stage 6 entry if unresolved. P1 items (24) block release unless the User
> explicitly downgrades. P0/P1 classification is non-overridable by any agent per pipeline rule.

---

## 6. Traceability Summary by IDS Section

| IDS Section | Requirements Traced                                                 |
| ----------- | ------------------------------------------------------------------- |
| §2.1        | REQ-015                                                             |
| §2.2        | REQ-033                                                             |
| §2.3        | REQ-034, REQ-035                                                    |
| §2.4        | REQ-042                                                             |
| §3.1        | REQ-001–REQ-007                                                     |
| §3.2        | REQ-046                                                             |
| §4.1        | REQ-008, REQ-012, REQ-037                                           |
| §4.2        | REQ-009, REQ-010                                                    |
| §4.3        | REQ-011                                                             |
| §4.4        | REQ-013                                                             |
| §4.5        | REQ-014                                                             |
| §4.6        | REQ-038                                                             |
| §4.7        | REQ-039, REQ-049                                                    |
| §4.8        | REQ-040                                                             |
| §4.9        | REQ-043, REQ-047, SEC-013                                           |
| §5.1        | REQ-017, REQ-019, REQ-022                                           |
| §5.2        | REQ-018                                                             |
| §5.3        | REQ-020, REQ-021                                                    |
| §5.4        | REQ-023                                                             |
| §6.1        | REQ-024, REQ-032                                                    |
| §6.2        | REQ-025                                                             |
| §6.3        | REQ-026                                                             |
| §6.4        | REQ-027                                                             |
| §6.5        | REQ-028                                                             |
| §6.6        | REQ-029                                                             |
| §6.7        | REQ-031                                                             |
| §7.1        | REQ-030, REQ-041                                                    |
| §8.1        | REQ-036                                                             |
| §9.1        | REQ-016                                                             |
| §10.1       | REQ-044                                                             |
| PRD §6      | REQ-050–REQ-056                                                     |
| —           | REQ-045, REQ-048, SEC-001–SEC-005, SEC-006–SEC-012, SEC-014–SEC-015 |

---

## 7. Change Log

| Date       | Version | Description                                                            | Author(s)                                        |
| ---------- | ------- | ---------------------------------------------------------------------- | ------------------------------------------------ |
| 2026-06-06 | v1      | Initial RTM from PRD v1 + SRD v1 — Stage 4 baseline, all ☐ Not Started | CPO Marcus Tran-Yoshida · CTO Dr. Kenji Nakamura |

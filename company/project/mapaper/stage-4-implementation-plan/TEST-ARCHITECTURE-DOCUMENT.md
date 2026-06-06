# MAPAPER — Test Architecture Document (TAD)

**Project:** MAPAPER
**Stage:** 4 — Implementation Plan
**Document Type:** Test Architecture Document
**Authors:** VP Quality Aisha Patel · Test Lead Priscilla Oduya
**Date:** 2026-06-06
**Version:** 1.0

---

## 1. Test Strategy Overview

### 1.1 Test Philosophy

MAPAPER follows the **test pyramid** model:

- **Many unit tests (base)** — ≥80% coverage on all business logic in `:domain` and `:data`; security-critical paths at 100%
- **Moderate integration tests (middle)** — verify data pipelines and repository contracts with real parsing
- **Few E2E tests (apex)** — cover the highest-value user flows end-to-end on real devices

Security-critical execution paths (Mapbox token handling, AGSL shader fallback, FIFO eviction) must achieve **100% unit coverage** — no exceptions.

### 1.2 Coverage Targets

| Layer                   | Module                                       | Target Coverage                        |
| ----------------------- | -------------------------------------------- | -------------------------------------- |
| Unit                    | `:domain`                                    | ≥80% (100% on security-critical paths) |
| Unit                    | `:data`                                      | ≥80%                                   |
| Unit                    | `:presentation`                              | ≥80%                                   |
| Security-critical paths | Token handling, AGSL fallback, FIFO eviction | 100%                                   |
| Compose UI              | All screens and sheets                       | All screens covered                    |

Security-critical paths subject to 100% coverage:

- Mapbox token retrieval and injection
- AGSL `RuntimeShader` fallback when GPU capability is absent
- FIFO eviction at 200-entry history boundary

### 1.3 Automation Target

**95% automated.** The remaining 5% is manual-only:

- Design fidelity review (pixel-level rendering, amber/bronze color on dark canvas)
- Accessibility TalkBack screen-reader walkthrough
- Exploratory testing (edge-case discovery, real-device feel)

### 1.4 Quality Gates

All quality gates are **mandatory before merge**. No P0 or P1 exceptions are permitted under any circumstance.

| Gate           | Scope                                | Condition                  |
| -------------- | ------------------------------------ | -------------------------- |
| PR merge       | Unit + linting + SAST + secret scan  | All pass                   |
| Main merge     | Full unit + integration + Compose UI | All pass                   |
| Nightly        | E2E + performance baseline           | Pass or open P1 issue      |
| Pre-release RC | Full regression + DAST + pen test    | Pass or block RC promotion |

---

## 2. Test Layers

### 2.1 Unit Tests — Android Only

| Platform                  | Framework                     | Scope                                                                                                                                                                                     | Target Coverage                                     |
| ------------------------- | ----------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------- |
| Android (`:domain`)       | JUnit 5 + MockK               | `LightPresetSelector`, `GetLandmarksUseCase`, `GetRandomLandmarkUseCase` (no-repeat window), `SearchLandmarksUseCase`, `AddToHistoryUseCase` (FIFO), `ApplyFilterUseCase` (AGSL fallback) | ≥80% (100% on FIFO, random window, preset selector) |
| Android (`:data`)         | JUnit 5 + MockK + Robolectric | `LandmarkRepositoryImpl` (`AssetManager` mock), `HistoryRepositoryImpl` (DataStore fake), `PreferencesRepositoryImpl`                                                                     | ≥80%                                                |
| Android (`:presentation`) | JUnit 5 + MockK               | `MapViewModel`, `FilterViewModel`, `LandmarkPanelViewModel`, `SearchViewModel`, `HistoryViewModel`, `SettingsViewModel`                                                                   | ≥80%                                                |

**Key unit test cases for 100%-coverage paths:**

| Path                                                 | Test Cases                                                                                                         |
| ---------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------ |
| FIFO eviction (`AddToHistoryUseCase`)                | Add exactly 200 entries; add 201st entry and verify oldest entry evicted; verify size remains ≤200                 |
| Random no-repeat window (`GetRandomLandmarkUseCase`) | 60-window boundary: verify no repeats within N=60 selections; verify window resets correctly after exhaustion      |
| AGSL fallback (`ApplyFilterUseCase`)                 | GPU capable: shader applied; GPU incapable: bitmap fallback applied; runtime exception in shader: fallback invoked |
| Token handling                                       | Token never logged; token not included in non-Mapbox requests; token sourced from secure storage only              |

### 2.2 Integration Tests

| Platform | Framework             | Scope                                                                                                                                                      | Target              |
| -------- | --------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------- |
| Android  | JUnit 5 + Robolectric | `LandmarkDataSource` → `LandmarkRepository` pipeline (real JSON parsing of `landmarks.json`), `DataStore` `HistoryRepository` with 201-entry eviction test | 8 integration tests |

**Integration test scenarios:**

| Test                                                | Description                                                                                            |
| --------------------------------------------------- | ------------------------------------------------------------------------------------------------------ |
| `LandmarkDataSource` JSON parsing                   | Parse full `landmarks.json` (350 entries); assert count, required fields, no null names or coordinates |
| `LandmarkRepository` filtering                      | Filter by category; assert only matching landmarks returned                                            |
| `LandmarkRepository` search                         | Full-text search "Colosseum"; assert result contains Colosseum entry                                   |
| `HistoryRepository` persistence                     | Write 200 entries; read back; assert order preserved                                                   |
| `HistoryRepository` FIFO eviction                   | Write 201 entries; assert oldest entry absent and size = 200                                           |
| `LandmarkRepository` + `HistoryRepository` combined | Retrieve landmark, add to history, retrieve history; assert landmark appears in history                |
| `PreferencesRepository` read/write                  | Write filter preference; read back; assert roundtrip correctness                                       |
| `LandmarkDataSource` asset error                    | Simulate missing asset; assert `IOException` propagated as domain error                                |

### 2.3 UI Tests (Compose)

| Platform | Framework                           | Scope                                                                                                                                                                                                                         | Device Coverage                                                 |
| -------- | ----------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------- |
| Android  | Compose UI Test (`ComposeTestRule`) | `MapScreen` (all FABs, filter strip, sheets), `LandmarkPanelSheet` (sections, tap navigation), `SearchSheet` (query, results), `HistorySheet` (200 entries), `SettingsSheet` (toggle), `OnboardingActivity` (3 screens, skip) | Pixel 7 (API 33), Pixel 8 (API 35), Samsung Galaxy S24 (API 35) |

**Compose UI test scenarios:**

| Screen / Component   | Test Cases                                                                                                                                                      |
| -------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `MapScreen`          | FAB: Random, Search, Save all visible and clickable; filter strip renders 14 filters; active filter highlighted; tapping filter updates `FilterViewModel` state |
| `LandmarkPanelSheet` | Sheet opens on landmark tap; all sections render (name, description, facts, navigate CTA); tap navigate CTA triggers camera fly-to                              |
| `SearchSheet`        | Sheet opens on Search FAB; type "Paris" → results list populated; tap result → sheet closes and camera flies to result                                          |
| `HistorySheet`       | 200 history entries render without performance degradation; tap entry → camera flies to landmark                                                                |
| `SettingsSheet`      | Reduced motion toggle changes preference state; toggle state persists across sheet close/reopen                                                                 |
| `OnboardingActivity` | Screen 1 → 2 → 3 navigation; skip button on any screen → `MainActivity` launched; hero landmark selection on screen 3 → `MainActivity` with correct landmark    |

### 2.4 End-to-End Tests

| Flow                           | Platform | Framework          | Steps                                                                                                                                | Expected Result                                            |
| ------------------------------ | -------- | ------------------ | ------------------------------------------------------------------------------------------------------------------------------------ | ---------------------------------------------------------- |
| Browse and save wallpaper      | Android  | Maestro            | Open app → open landmark panel → tap Tokyo Skytree → apply Cinematic filter → tap Save FAB → Preview → Set Wallpaper → success toast | Wallpaper set, `MediaStore` entry created                  |
| Search and navigate            | Android  | Maestro            | Open app → tap Search FAB → type "Colosseum" → tap result → camera flies to Colosseum                                                | Map shows Colosseum at curated camera parameters           |
| Random discovery (N=60 window) | Android  | Maestro            | Tap Random FAB 5 times → verify no repeats in window                                                                                 | No landmark shown twice in 5 taps                          |
| Onboarding flow                | Android  | Espresso / Maestro | First launch → 3 onboarding screens → pick hero landmark → `MainActivity` launches                                                   | `MainActivity` shown with selected landmark visible on map |

---

## 3. Accessibility Testing

| Test Type                  | Tool                                               | Frequency   | Pass Criteria                                                           |
| -------------------------- | -------------------------------------------------- | ----------- | ----------------------------------------------------------------------- |
| Automated a11y scan        | Espresso Accessibility Checker + `ComposeTestRule` | Every PR    | Zero Critical (P0), zero Serious (P1)                                   |
| TalkBack walkthrough       | Manual (device with TalkBack enabled)              | Pre-release | All flows operable without sighted assistance                           |
| Dynamic type at 200% scale | Manual (system font size setting)                  | Pre-release | No layout breakage, no truncation (filter strip uses horizontal scroll) |
| Reduced motion             | Manual (system animation setting)                  | Pre-release | Map animation respects reduced motion preference                        |
| Contrast audit             | Manual + automated color contrast tool             | Pre-release | Amber bronze `#E8A74B` on dark canvas ≥ 3:1 (large UI text per WCAG AA) |

**Notes:**

- Filter strip is exempt from ellipsis truncation at 200% scale due to horizontal scroll; verify scroll is accessible via swipe gesture with TalkBack.
- Amber bronze `#E8A74B` on dark canvas (`#1A1A1A`) computes to approximately 3.5:1 — verify on target devices under production conditions.
- Reduced motion must suppress Mapbox camera fly-to animation or replace it with an instant jump.

---

## 4. Security Testing

| Test Type        | Tool                                    | Scope                                                                              | Frequency | Pass Criteria                                                      |
| ---------------- | --------------------------------------- | ---------------------------------------------------------------------------------- | --------- | ------------------------------------------------------------------ |
| SAST             | Semgrep + CodeQL                        | All Kotlin source in `:app`, `:data`, `:domain`, `:presentation`                   | Every PR  | Zero P0, zero P1                                                   |
| Secret scanning  | gitleaks                                | All commits + history                                                              | Every PR  | Zero secrets detected (Mapbox token must not appear in repository) |
| Dependency scan  | Snyk / Dependabot                       | All Gradle dependencies                                                            | Daily     | Zero critical CVEs; High CVEs reviewed within 24 h                 |
| DAST             | OWASP ZAP                               | All Mapbox SDK network calls reachable from app                                    | Stage 7   | Zero High risk findings                                            |
| Penetration test | Manual (Sana Khoury, Security Engineer) | OWASP Mobile Top 10 + MASVS (AUTH, STORAGE, CRYPTO, NETWORK, PLATFORM, RESILIENCE) | Stage 7   | Zero Critical (P0), zero High unresolved (P1)                      |

**Security requirements cross-reference (SR-001–SR-015):**

| SR ID         | Requirement                                             | Covered By                                                      |
| ------------- | ------------------------------------------------------- | --------------------------------------------------------------- |
| SR-001–SR-003 | Mapbox token — secure storage, no logging, no plaintext | Secret scan (gitleaks) + SAST + unit (100% token path coverage) |
| SR-004–SR-005 | R8 full-mode obfuscation                                | Release build gate + DAST                                       |
| SR-006        | `FLAG_SECURE` on wallpaper preview screen               | SAST + Compose UI test (screenshot blocked assertion)           |
| SR-007        | Scoped storage — no broad storage permission            | SAST + DAST + pen test                                          |
| SR-008        | No cleartext HTTP traffic                               | DAST (OWASP ZAP network scan)                                   |
| SR-009–SR-015 | MASVS CRYPTO, PLATFORM, RESILIENCE controls             | Pen test (MASVS scope)                                          |

---

## 5. Performance Testing

| Metric                      | Tool                                 | Platform | Target          | Test Condition                                      |
| --------------------------- | ------------------------------------ | -------- | --------------- | --------------------------------------------------- |
| Cold start                  | Android Profiler + Firebase Test Lab | Android  | ≤2.5 s          | Clean launch, cold cache, Pixel 7 (API 33)          |
| Warm start                  | Android Profiler                     | Android  | ≤1 s            | Resume from background                              |
| FPS idle on landmark        | GPU Render mode                      | Android  | ≥55 FPS @ 1080p | 60 s idle on Tokyo Skytree, Cinematic filter active |
| FPS during filter switch    | GPU Render mode                      | Android  | ≥45 FPS         | Tap all 14 filters in sequence                      |
| Save + set round-trip       | `adb shell am instrument`            | Android  | ≤1.5 s          | `PixelCopy` capture + `WallpaperManager.setBitmap`  |
| Battery drain idle          | Android Battery Historian            | Android  | ≤2% / 10 min    | 10 min idle on landmark, screen on, no interaction  |
| Network per landmark switch | Charles Proxy                        | Android  | ≤500 KB (warm)  | Switch between 5 landmarks (warm cache)             |
| APK size                    | `gradlew bundleRelease`              | Android  | ≤35 MB          | R8 full-mode, release build                         |

**Performance regression policy:** Any nightly run that exceeds a target by more than 10% opens a P1 issue assigned to the CTO. Two consecutive nightly failures on the same metric escalate to a P0 review.

---

## 6. Device Matrix

> **Note:** See `DEVICE-MATRIX.md` for the full device matrix (to be produced at Stage 5 start).

| Platform | Minimum OS          | Primary Test Device      | Low-End Device       | Notes                                                 |
| -------- | ------------------- | ------------------------ | -------------------- | ----------------------------------------------------- |
| Android  | API 33 (Android 13) | Pixel 8 Pro (Android 15) | Pixel 7 (Android 13) | All AGSL + PixelCopy behavior verified on API 33      |
| Android  | API 37 (Android 17) | Galaxy S25 (Android 17)  | —                    | targetSdk = 37 compliance, edge-to-edge, back gesture |

**No iOS testing.** MAPAPER is Android-only. iOS exclusion is confirmed by Party A (Q-MIN-1, ADR-001). No iOS test infrastructure, CI lane, or device allocation is required at any stage.

**AGSL availability note:** `RuntimeShader` requires API 33+. The unit tests for `ApplyFilterUseCase` must mock the GPU-capability check; Robolectric tests must verify the fallback branch activates correctly when the mock reports API < 33 or missing shader support.

---

## 7. CI/CD Test Pipeline

| Stage         | Trigger                        | Tests Run                                                               | Gate Behavior                |
| ------------- | ------------------------------ | ----------------------------------------------------------------------- | ---------------------------- |
| PR opened     | Push to feature branch         | Unit tests + linting (Detekt) + SAST (Semgrep) + secret scan (gitleaks) | Blocks merge on any failure  |
| Merge to main | Merge to `company/dev/mapaper` | Full unit + integration suite + Compose UI tests                        | Blocks deployment on failure |
| Nightly       | Scheduled 02:00 UTC            | Full E2E (Maestro) + performance baseline (Firebase Test Lab)           | Opens P1 issue on failure    |
| Pre-release   | Release candidate tag          | Full regression + DAST (OWASP ZAP) + pen test                           | Blocks RC promotion on P0/P1 |

**CI environment requirements:**

- Android emulators: API 33 and API 35 (for Compose UI tests and integration tests)
- Firebase Test Lab: Pixel 7 (API 33) for performance baseline; physical device required for `PixelCopy` and `WallpaperManager` E2E tests
- Maestro: installed in CI runner; E2E flows executed on connected physical device or Firebase Test Lab physical device
- gitleaks: version-pinned in CI configuration; runs on full commit history at PR stage

---

## 8. Test Data Management

| Data Type         | Source                                   | Refresh Frequency                             | Notes                                                                                                                   |
| ----------------- | ---------------------------------------- | --------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------- |
| `landmarks.json`  | Bundled asset (350 entries)              | Per Stage 5 spike completion (Q-LM-1, Q-VP-1) | Used by `LandmarkDataSource` integration tests; test must parse the real file, not a stub                               |
| Mock landmarks    | In-test fake repository                  | Per test run                                  | Deterministic set of 5 landmarks for unit tests; all fields populated, no nulls                                         |
| DataStore history | In-memory fake (`FakeHistoryRepository`) | Per test                                      | Test FIFO eviction with exactly 201 entries; entry IDs must be unique and ordered                                       |
| AGSL shaders      | Inline GLSL strings                      | Per test                                      | Test both valid shader strings (14 filter variants) and deliberately-broken shader strings (syntax error, empty string) |

**Test isolation policy:** No test may share mutable state with another test. All fakes and in-memory stores are instantiated fresh per test class. `@BeforeEach` resets state for shared fixtures.

**`landmarks.json` dependency:** Integration tests that parse the real bundled asset have a hard dependency on the finalized `landmarks.json` from Stage 5 spike Q-LM-1. Until that asset is finalized, integration tests must use a representative 20-entry subset committed to the test fixtures directory (`/testFixtures/landmarks-sample.json`).

---

## 9. Defect Triage Process

| Severity                          | Response Time  | Resolution Target           | Escalation                                          |
| --------------------------------- | -------------- | --------------------------- | --------------------------------------------------- |
| P0 (Crash / Security breach)      | Immediate      | Within 4 hours              | CTO + CSO notified; release blocked unconditionally |
| P1 (Core feature broken)          | Within 1 hour  | Within 24 hours             | CTO notified; merge to main blocked                 |
| P2 (Minor feature / non-critical) | Within 4 hours | User decision: fix or defer | CPO presents to user at next checkpoint             |
| P3 (Polish / cosmetic)            | Within 8 hours | User decision: fix or defer | CPO presents to user at next checkpoint             |

**Classification rules:**

- P0/P1 classification is **non-overridable by any agent**. Only the User may reclassify a P0 or P1 downward.
- A defect that involves a security control (token exposure, cleartext traffic, missing `FLAG_SECURE`, scoped storage violation) is automatically **P0** regardless of exploitability assessment.
- A defect that causes the app to crash on any supported device (API 33+) is automatically **P0**.
- Trim-to-Pass is forbidden: disabling, weakening, or removing a test, security control, or feature to resolve a defect is itself a P0 defect.

---

## Approval Signatures

Approved by VP Quality (Aisha Patel) on 2026-06-06

Approved by CTO (Dr. Kenji Nakamura) on 2026-06-06

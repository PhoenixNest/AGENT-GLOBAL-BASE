# Defect Report — MAPAPER Stage 6 Architecture & Conformance Review

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
**Stage:** 6 — Architecture & Conformance Review
**Version:** v1.0
**Date:** 2026-06-14
**Review Baseline:** `stage6-review-baseline` → HEAD `e48f1cd`
**Branch:** `company/dev/mapaper`
**Reviewed By:** CTO Panel (CPO, CDO, CTO, CIO, CSO) + Platform Lead Tier 1

---

## Executive Summary

| Metric              | Value                                                                                                   |
| :------------------ | :------------------------------------------------------------------------------------------------------ |
| Total defects found | **22** _(revised from 23: ARCH-P1-001 closed as false positive — see VERSION-VERIFICATION-EVIDENCE.md)_ |
| P0 (non-negotiable) | **0**                                                                                                   |
| P1 (non-negotiable) | **2** — gate blocked, remediation required                                                              |
| P2 (user decides)   | **10**                                                                                                  |
| P3 (user decides)   | **10**                                                                                                  |
| Review rounds       | 1 (Phase 6B complete)                                                                                   |
| Can advance to 6E?  | ❌ No — both P1 defects must be resolved and Phase 6B re-run                                            |
| Sign-offs received  | 0 / 5                                                                                                   |

**Gate decision:** BLOCKED. Phase 6D remediation required before Phase 6E (CDO live demo) may
proceed. Per pipeline rule §4.4, after any P1 remediation the full Phase 6B review panel must
restart from the beginning.

> **2026-06-14 version audit:** ARCH-P1-001 (KSP version mismatch) confirmed as a false positive
> after live verification against official sources. KSP `2.3.9` is the correct latest stable
> release under KSP2 independent versioning. The `{kotlin_version}-{ksp_patch}` format is obsolete
> for KSP 2.3.x. Compose BOM remains at `2026.05.00` — the `2026.06.00` version returned by WebFetch
> failed to resolve in Maven Central (client confirmed; `gradlew :app:assembleDebug` returned
> `BUILD SUCCESSFUL in 41s` only after revert to `2026.05.00`). Full evidence:
> `VERSION-VERIFICATION-EVIDENCE.md`.

---

## Pre-Tier 1 Automated Quality Gates

**These gates MUST pass before Tier 1 cross-review begins.**

| Gate        | Tool               | Result | Failure Details                                                                                                                                                              | Status  |
| :---------- | :----------------- | :----- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :------ |
| Unit tests  | Gradle test runner | WARN   | Existing tests pass; random-fallback branch in `MapViewModelTest` untested (QA-P3-002)                                                                                       | ⚠️ WARN |
| Lint        | `lintDebug`        | FAIL   | `HardcodedText` violation in `SearchSheet.kt` `@Preview` composable (QA-P2-002)                                                                                              | ❌ FAIL |
| Compile     | `assembleDebug`    | PASS   | KSP `2.3.9` confirmed correct — KSP2 uses independent versioning; ARCH-P1-001 closed as false positive (see VERSION-VERIFICATION-EVIDENCE.md)                                | ✅ PASS |
| Secret scan | Manual grep        | PASS   | No hardcoded secrets in source; `MAPBOX_PUBLIC_TOKEN` correctly sourced from `local.properties`; silent `?: ""` fallback is a build-config risk (SEC-P2-001), not hardcoding | ✅ PASS |

**Gate Result:** ❌ FAIL — lint gate blocked only (QA-P2-002 `HardcodedText`). Compile gate passes after ARCH-P1-001 closure.

---

## Defect Details

### P0 — Critical

_None identified. No crashes, data-loss paths, or security breaches were found that would cause
immediate P0 classification._

---

### P1 — Major (2 defects — all block release)

---

#### SEC-P1-001 · Telemetry opt-in default

| Field            | Detail                                                                                                                                                                                                                                                                                                                                                         |
| :--------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**           | SEC-P1-001                                                                                                                                                                                                                                                                                                                                                     |
| **Severity**     | P1 — blocks release                                                                                                                                                                                                                                                                                                                                            |
| **Worker**       | Worker-SEC (CSO Dr. Sarah Chen + Sana Khoury)                                                                                                                                                                                                                                                                                                                  |
| **File**         | `presentation/ui/state/SettingsUiState.kt` line 22                                                                                                                                                                                                                                                                                                             |
| **Current code** | `val telemetryEnabled: Boolean = true`                                                                                                                                                                                                                                                                                                                         |
| **Required**     | `val telemetryEnabled: Boolean = false`                                                                                                                                                                                                                                                                                                                        |
| **Root cause**   | The UI state default `= true` contradicts the DataStore default `?: false`. On every cold start, `SettingsUiState` initialises with `telemetryEnabled = true` before the DataStore flow emits the persisted user preference. During this race window the UI reports telemetry as enabled — even when the user has never consented or has explicitly opted out. |
| **Authority**    | SRD §15 NFR-PRIV-01 — data collection requires explicit prior consent; the default must be non-collecting.                                                                                                                                                                                                                                                     |
| **Status**       | 🔴 OPEN — Phase 6D remediation planned                                                                                                                                                                                                                                                                                                                         |

---

#### ARCH-P1-001 · KSP version mismatch — ✅ CLOSED (False Positive)

> **2026-06-14 — Closed after live version verification.**
> The original finding assumed KSP still used the `{kotlin_version}-{ksp_patch}` format (e.g.
> `2.0.20-1.0.25`). Live verification against official sources confirms KSP adopted **independent
> versioning** starting with the 2.3.x series (KSP2). The value `2.3.9` is the latest stable KSP
> release and is the correct version for this project. The proposed fix `"2.3.20-1.0.32"` does not
> exist as a real release. No code change is required. Evidence: `VERSION-VERIFICATION-EVIDENCE.md`.
>
> **Compile gate re-assessed: PASS.** The `mapaper-p1-arch` worktree has been removed and branch
> `stage6/agent/arch/ARCH-P1-001` deleted.

---

#### DESIGN-P1-001 · Filter strip canonical order violated

| Field              | Detail                                                                                                                                                                                                                                                                                                                                                                                   |
| :----------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**             | DESIGN-P1-001                                                                                                                                                                                                                                                                                                                                                                            |
| **Severity**       | P1 — blocks release                                                                                                                                                                                                                                                                                                                                                                      |
| **Worker**         | Worker-DESIGN (CDO Yuki Tanaka-Chen)                                                                                                                                                                                                                                                                                                                                                     |
| **File**           | `presentation/ui/state/FilterUiState.kt` lines 15–30                                                                                                                                                                                                                                                                                                                                     |
| **Current order**  | ORIGINAL → WARM → CINEMATIC → CROSS_PROCESS → FADED → VIVID → DRAMA → MONO → NOIR → SEPIA → BLEACH_BYPASS → COOL → TILT_SHIFT → VIGNETTE                                                                                                                                                                                                                                                 |
| **Required order** | ORIGINAL → DRAMA → MONO → NOIR → SEPIA → BLEACH_BYPASS → COOL → TILT_SHIFT → VIGNETTE → WARM → CINEMATIC → CROSS_PROCESS → FADED → VIVID                                                                                                                                                                                                                                                 |
| **Root cause**     | The 5 supplemental filters (WARM, CINEMATIC, CROSS_PROCESS, FADED, VIVID) were incorrectly placed at positions 2–6, pushing the 8 IDS-named photography styles (DRAMA through VIGNETTE) to the tail of the strip. This inverts the design intent: the 9 primary IDS styles must appear first, establishing the photographic mood palette; the supplemental styles follow after VIGNETTE. |
| **Authority**      | IDS v1.1 §S5-A07 (Cartographic Luxe filter strip order, locked at Stage 3 Technology Decision Lock).                                                                                                                                                                                                                                                                                     |
| **Status**         | 🔴 OPEN — Phase 6D remediation planned                                                                                                                                                                                                                                                                                                                                                   |

---

### P2 — Minor (10 defects — must fix pre-ship)

---

#### SEC-P2-001 · Silent Mapbox token failure at build time

| Field        | Detail                                                                                                                                                                                                                                                                                                                            |
| :----------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | SEC-P2-001                                                                                                                                                                                                                                                                                                                        |
| **Severity** | P2                                                                                                                                                                                                                                                                                                                                |
| **Worker**   | Worker-SEC (CSO Dr. Sarah Chen)                                                                                                                                                                                                                                                                                                   |
| **File**     | `app/build.gradle.kts`                                                                                                                                                                                                                                                                                                            |
| **Issue**    | The `MAPBOX_PUBLIC_TOKEN` resolution chain falls back to `?: ""` (empty string) if the token is absent from both `local.properties` and the environment. An empty string is baked into `BuildConfig.MAPBOX_ACCESS_TOKEN` with no build-time error, producing a release build that silently fails to load any map tile at runtime. |
| **Fix**      | Replace `?: ""` with `?: throw GradleException("MAPBOX_PUBLIC_TOKEN not set in local.properties or environment")`.                                                                                                                                                                                                                |
| **Status**   | 🔴 OPEN — Phase 6D remediation planned                                                                                                                                                                                                                                                                                            |

---

#### SEC-P2-002 · Unguarded `valueOf()` — DataStore corruption crash

| Field        | Detail                                                                                                                                                                                                                                                                                                      |
| :----------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | SEC-P2-002                                                                                                                                                                                                                                                                                                  |
| **Severity** | P2                                                                                                                                                                                                                                                                                                          |
| **Worker**   | Worker-SEC (CSO Dr. Sarah Chen)                                                                                                                                                                                                                                                                             |
| **File**     | `data/repository/SettingsRepositoryImpl.kt` lines 49 and 79                                                                                                                                                                                                                                                 |
| **Issue**    | `WallpaperTarget.valueOf(...)` (line 49) and `LightPreset.valueOf(...)` (line 79) throw uncaught `IllegalArgumentException` if the stored string does not match any current enum constant. This can occur after DataStore corruption or a future enum rename — crashing the app on every subsequent launch. |
| **Fix**      | Replace both `valueOf()` calls with `entries.firstOrNull { it.name == rawValue } ?: Default`.                                                                                                                                                                                                               |
| **Status**   | 🔴 OPEN — Phase 6D remediation planned                                                                                                                                                                                                                                                                      |

---

#### SEC-P2-003 · PixelCopy chrome restore condition

| Field        | Detail                                                                                                                                                                                                                                                                                                                                                                                                        |
| :----------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **ID**       | SEC-P2-003                                                                                                                                                                                                                                                                                                                                                                                                    |
| **Severity** | P2                                                                                                                                                                                                                                                                                                                                                                                                            |
| **Worker**   | Worker-SEC (CSO Dr. Sarah Chen)                                                                                                                                                                                                                                                                                                                                                                               |
| **File**     | `presentation/ui/screen/MapScreen.kt`                                                                                                                                                                                                                                                                                                                                                                         |
| **Issue**    | The `LaunchedEffect(saveUiState.saveResult)` chrome-restore guard reads: `if (saveUiState.saveResult is SaveResult.Error && saveUiState.capturedBitmap == null)`. The extra `capturedBitmap == null` condition means that if a wallpaper save fails after a bitmap was already captured, the UI chrome (navigation bar, controls) remains permanently hidden — leaving the user stuck with no way to recover. |
| **Fix**      | Remove the `&& saveUiState.capturedBitmap == null` clause; trigger chrome restore on any `SaveResult.Error`.                                                                                                                                                                                                                                                                                                  |
| **Status**   | 🔴 OPEN — Phase 6D remediation planned                                                                                                                                                                                                                                                                                                                                                                        |

---

#### SEC-P2-004 · CI MAPBOX_SECRET_TOKEN — no secret rotation policy

| Field        | Detail                                                                                                                                                                                                                 |
| :----------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | SEC-P2-004                                                                                                                                                                                                             |
| **Severity** | P2 (documentation)                                                                                                                                                                                                     |
| **Worker**   | Worker-SEC (CSO Dr. Sarah Chen)                                                                                                                                                                                        |
| **File**     | `.github/workflows/security-scan.yml`                                                                                                                                                                                  |
| **Issue**    | `MAPBOX_SECRET_TOKEN` is referenced as a CI environment variable with no documented rotation policy, expiry window, or revocation procedure. If the token is compromised it may be exploited before the team is aware. |
| **Fix**      | Document a formal secret rotation policy for `MAPBOX_SECRET_TOKEN` in the project security runbook. No code change required.                                                                                           |
| **Status**   | 🔴 OPEN — Phase 6D remediation planned                                                                                                                                                                                 |

---

#### ARCH-P2-001 · AGSL shader warm-up missing from `FilterViewModel.init{}`

| Field        | Detail                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| :----------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | ARCH-P2-001                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| **Severity** | P2                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| **Worker**   | Worker-ARCH (Dr. Elena Rostova)                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| **Files**    | `presentation/ui/viewmodel/FilterViewModel.kt` · `data/filter/FilterShaderCache.kt`                                                                                                                                                                                                                                                                                                                                                                                                    |
| **Issue**    | `FilterShaderCache` (@Singleton) compiles 14 `RuntimeShader` objects on first access. `FilterViewModel.init{}` contains only a collect launch and does not trigger eager warm-up on a background thread. The first time a user taps a filter chip, AGSL compilation occurs on the rendering thread, causing a perceptible frame-drop stutter. `FilterShaderCache.kt` also contains a stale comment claiming warm-up is performed in `ViewModel.init{}`, contradicting the actual code. |
| **Fix**      | Add `viewModelScope.launch(Dispatchers.Default) { shaderCache.shaders }` to `FilterViewModel.init{}`. Update the stale comment in `FilterShaderCache.kt` after the warm-up fix is applied (ARCH-P3-004).                                                                                                                                                                                                                                                                               |
| **Status**   | 🔴 OPEN — Phase 6D remediation planned                                                                                                                                                                                                                                                                                                                                                                                                                                                 |

---

#### ARCH-P2-002 · `wikiUrl` field in `Landmark.kt` lacks ADR ratification

| Field        | Detail                                                                                                                                                                                                                                                                                                                                                                                                      |
| :----------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | ARCH-P2-002                                                                                                                                                                                                                                                                                                                                                                                                 |
| **Severity** | P2 (governance)                                                                                                                                                                                                                                                                                                                                                                                             |
| **Worker**   | Worker-ARCH (Dr. Elena Rostova)                                                                                                                                                                                                                                                                                                                                                                             |
| **File**     | `domain/model/Landmark.kt` line 29                                                                                                                                                                                                                                                                                                                                                                          |
| **Issue**    | ADR-004-addendum-01 (ratified Phase 6A) covers 6 extended fields: `brief`, `yearBuilt`, `architect`, `height`, `visitorsPerYear`, `unescoSite`. The `wikiUrl: String?` field is a 7th addition with no corresponding ADR entry. Worker-DESIGN confirmed the field drives the Wikipedia link in `LandmarkDetailSheet` (IDS §S5-A04 PASS) — removal is not appropriate. Governance documentation is required. |
| **Fix**      | Create `ADR-004-addendum-02-wiki-url-field.md` ratifying `wikiUrl`. No code change required.                                                                                                                                                                                                                                                                                                                |
| **Status**   | 🔴 OPEN — Phase 6D remediation planned                                                                                                                                                                                                                                                                                                                                                                      |

---

#### DESIGN-P2-001 · BriefCard alignment deviates from IDS

| Field        | Detail                                                                                                                                                                                                                                                                                                                                                        |
| :----------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **ID**       | DESIGN-P2-001                                                                                                                                                                                                                                                                                                                                                 |
| **Severity** | P2                                                                                                                                                                                                                                                                                                                                                            |
| **Worker**   | Worker-DESIGN (CDO Yuki Tanaka-Chen)                                                                                                                                                                                                                                                                                                                          |
| **File**     | `presentation/ui/screen/MapScreen.kt` lines 261–290                                                                                                                                                                                                                                                                                                           |
| **Issue**    | On phone form factor, `BriefCard` uses `Alignment.BottomCenter` + `fillMaxWidth()` + `padding(horizontal = 20.dp)`. IDS v1.1 §S5-A03 specifies bottom-left pinning with `max-width: 360 dp` — the card should not span the full screen width. The full-width layout breaks the visual hierarchy of the Cartographic Luxe aesthetic, obscuring the map canvas. |
| **Fix**      | Replace with `Alignment.BottomStart` + `padding(start = 20.dp, bottom = 28.dp)` + `widthIn(max = 360.dp)`.                                                                                                                                                                                                                                                    |
| **Status**   | 🔴 OPEN — Phase 6D remediation planned                                                                                                                                                                                                                                                                                                                        |

---

#### DESIGN-P2-002 · `LandmarkPanelSheet` — 2-tab structure vs IDS 3-section model

| Field        | Detail                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| :----------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | DESIGN-P2-002                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| **Severity** | P2                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| **Worker**   | Worker-DESIGN (CDO Yuki Tanaka-Chen)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| **File**     | `presentation/ui/component/panel/LandmarkPanelSheet.kt`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| **Issue**    | The current implementation uses a `TabRow` with 2 tabs (Landmarks / Transport). IDS v1.1 §S5-A02 specifies a single scrollable `LazyColumn` with 3 discrete sections: **Featured** (pinned landmarks), **By Country** (country-grouped with filter chips), and **Transportation** (all `transportation`-type landmarks). The 2-tab approach was introduced in Stage 5 but is not recorded as a formally approved dynamic adjustment. Per CEO constraint §9, the approved Phase 2 prototype design must be reproduced. String resources for all 3 headings are already present in `strings.xml`. |
| **Fix**      | Restructure to single `LazyColumn` with 3 sections; remove `TabRow`, `LeadingIconTab`, and `selectedTabIndex` state.                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| **Status**   | 🔴 OPEN — Phase 6D remediation planned                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |

---

#### QA-P2-001 · Foreground-resume light preset re-evaluation missing

| Field        | Detail                                                                                                                                                                                                                                                                                                                                           |
| :----------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | QA-P2-001                                                                                                                                                                                                                                                                                                                                        |
| **Severity** | P2                                                                                                                                                                                                                                                                                                                                               |
| **Worker**   | Worker-QA (Kofi Asante-Mensah, Android Lead)                                                                                                                                                                                                                                                                                                     |
| **Files**    | `presentation/ui/viewmodel/MapViewModel.kt` · `presentation/ui/screen/MapScreen.kt`                                                                                                                                                                                                                                                              |
| **Issue**    | PRD R1 AC#7 requires the light preset to re-evaluate immediately when the app returns to the foreground. `MapViewModel.collectLightPreset()` only runs a polling loop; the next re-evaluation can be up to 60 seconds away after resume. `MapScreen` has no lifecycle observer triggering a prompt re-evaluation on `Lifecycle.Event.ON_RESUME`. |
| **Fix**      | Add `onResumed()` to `MapViewModel`; add a `DisposableEffect` lifecycle observer in `MapScreen` calling `mapViewModel.onResumed()` on `ON_RESUME`.                                                                                                                                                                                               |
| **Status**   | 🔴 OPEN — Phase 6D remediation planned                                                                                                                                                                                                                                                                                                           |

---

#### QA-P2-002 · Hardcoded string in `SearchSheet` Preview composable

| Field        | Detail                                                                                                                                                                                                                                                                                                                                            |
| :----------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **ID**       | QA-P2-002                                                                                                                                                                                                                                                                                                                                         |
| **Severity** | P2 (lint gate failure)                                                                                                                                                                                                                                                                                                                            |
| **Worker**   | Worker-QA (Kofi Asante-Mensah, Android Lead)                                                                                                                                                                                                                                                                                                      |
| **File**     | `presentation/ui/component/panel/SearchSheet.kt` line 138                                                                                                                                                                                                                                                                                         |
| **Issue**    | The production `SearchSheet` composable correctly uses `stringResource(R.string.panel_landmark_search_hint)` (line 71). However the `@Preview` function `PreviewSearchSheetEmpty` uses a hardcoded `Text("Search landmarks…")` (line 138). The `HardcodedText` lint rule applies to `@Preview` functions and causes the `lintDebug` gate to fail. |
| **Fix**      | Change line 138 to `Text(stringResource(R.string.panel_landmark_search_hint))`.                                                                                                                                                                                                                                                                   |
| **Status**   | 🔴 OPEN — Phase 6D remediation planned                                                                                                                                                                                                                                                                                                            |

---

### P3 — Polish (10 defects — enqueue for fix)

---

#### ARCH-P3-001 · No pre-commit lint hook

| Field        | Detail                                                                                                                         |
| :----------- | :----------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | ARCH-P3-001                                                                                                                    |
| **Severity** | P3                                                                                                                             |
| **Worker**   | Worker-ARCH (Dr. Elena Rostova)                                                                                                |
| **Issue**    | No `.git/hooks/pre-commit` hook is present. Lint violations (e.g. QA-P2-002) can be committed without developer-side feedback. |
| **Fix**      | Install pre-commit hook running `./gradlew lint` via PowerShell.                                                               |
| **Status**   | 🔵 OPEN                                                                                                                        |

---

#### ARCH-P3-002 · Unreferenced TTF font files

| Field        | Detail                                                                                                                                                                               |
| :----------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | ARCH-P3-002                                                                                                                                                                          |
| **Severity** | P3                                                                                                                                                                                   |
| **Worker**   | Worker-ARCH (Dr. Elena Rostova)                                                                                                                                                      |
| **Issue**    | `app/src/main/res/font/` contains TTF files added in commit `2776651`. Audit required to confirm all are referenced in the theme or composables; dead font assets increase APK size. |
| **Fix**      | Audit font references; remove any TTF files not referenced by the active type system.                                                                                                |
| **Status**   | 🔵 OPEN                                                                                                                                                                              |

---

#### ARCH-P3-003 · Missing `dataExtractionRules` for Android 12+

| Field        | Detail                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| :----------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | ARCH-P3-003                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| **Severity** | P3                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| **Worker**   | Worker-ARCH (Dr. Elena Rostova)                                                                                                                                                                                                                                                                                                                                                                                                               |
| **Issue**    | `allowBackup="false"` governs Android ≤ 11. Android 12+ uses `android:dataExtractionRules` to control cloud backup and device-to-device transfer. Without this attribute, Android 12+ devices fall back to a permissive default that may expose DataStore preferences during transfer. Note: SIS-OI-001 (Phase 6A) confirmed `allowBackup="false"` is present and closed the Android ≤ 11 surface; this item covers the Android 12+ gap only. |
| **Fix**      | Create `app/src/main/res/xml/data_extraction_rules.xml` and add `android:dataExtractionRules="@xml/data_extraction_rules"` to `<application>` in `AndroidManifest.xml`.                                                                                                                                                                                                                                                                       |
| **Status**   | 🔵 OPEN                                                                                                                                                                                                                                                                                                                                                                                                                                       |

---

#### ARCH-P3-004 · Stale comment in `FilterShaderCache.kt`

| Field        | Detail                                                                                                                                                                    |
| :----------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **ID**       | ARCH-P3-004                                                                                                                                                               |
| **Severity** | P3                                                                                                                                                                        |
| **Worker**   | Worker-ARCH (Dr. Elena Rostova)                                                                                                                                           |
| **File**     | `data/filter/FilterShaderCache.kt` line 11                                                                                                                                |
| **Issue**    | Comment states "Compiled on first access from a background coroutine in ViewModel.init{}". The warm-up coroutine does not exist (ARCH-P2-001); the comment is misleading. |
| **Fix**      | Update comment after ARCH-P2-001 warm-up fix is applied.                                                                                                                  |
| **Status**   | 🔵 OPEN — dependent on ARCH-P2-001                                                                                                                                        |

---

#### SEC-P3-001 · Certificate pinning deferral — formal SIS item missing

| Field        | Detail                                                                                                                                                                                                                     |
| :----------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | SEC-P3-001                                                                                                                                                                                                                 |
| **Severity** | P3                                                                                                                                                                                                                         |
| **Worker**   | Worker-SEC (CSO Dr. Sarah Chen)                                                                                                                                                                                            |
| **Issue**    | ADR-009 defers certificate pinning to a post-launch milestone (SIS-OI-003). No formal SIS entry has been created with a target milestone or owner. Without a tracked item, the deferral has no accountability or deadline. |
| **Fix**      | Create a formal SIS entry for certificate pinning with target milestone, owner (CSO), and review date.                                                                                                                     |
| **Status**   | 🔵 OPEN                                                                                                                                                                                                                    |

---

#### SEC-P3-002 · Blanket Mapbox ProGuard keep rules

| Field        | Detail                                                                                                                                                                                                                                                                                      |
| :----------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **ID**       | SEC-P3-002                                                                                                                                                                                                                                                                                  |
| **Severity** | P3                                                                                                                                                                                                                                                                                          |
| **Worker**   | Worker-SEC (CSO Dr. Sarah Chen)                                                                                                                                                                                                                                                             |
| **File**     | `app/proguard-rules.pro`                                                                                                                                                                                                                                                                    |
| **Issue**    | Blanket rules `com.mapbox.** { *; }`, `com.mapbox.maps.** { *; }`, `com.mapbox.common.** { *; }` prevent R8 from shrinking Mapbox SDK internals. The Mapbox AAR ships its own `consumer-rules.pro` for exactly this purpose. The blanket rules defeat code shrinking and increase APK size. |
| **Fix**      | Remove the blanket Mapbox keep rules; let the SDK's own `consumer-rules.pro` govern its internals. Add only targeted keeps for any MAPAPER-specific Mapbox subclass.                                                                                                                        |
| **Status**   | 🔵 OPEN                                                                                                                                                                                                                                                                                     |

---

#### SEC-P3-003 · Room history database encryption evaluation pending

| Field        | Detail                                                                                                                                                                                                                                                                                              |
| :----------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | SEC-P3-003                                                                                                                                                                                                                                                                                          |
| **Severity** | P3                                                                                                                                                                                                                                                                                                  |
| **Worker**   | Worker-SEC (CSO Dr. Sarah Chen)                                                                                                                                                                                                                                                                     |
| **Issue**    | The landmark history Room database is currently unencrypted. OWASP MASVS-L1 STORAGE-1 requires that sensitive data not be stored unencrypted. Whether landmark history qualifies as sensitive (it reveals location interests) has not been formally evaluated. No SQLCipher integration is present. |
| **Fix**      | Evaluate sensitivity classification; create a formal SIS item documenting the decision and rationale. If deemed sensitive, plan SQLCipher integration.                                                                                                                                              |
| **Status**   | 🔵 OPEN                                                                                                                                                                                                                                                                                             |

---

#### QA-P3-001 · Android Lint not enforced in CI pipeline

| Field        | Detail                                                                                                                                                                                                                                                                   |
| :----------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | QA-P3-001                                                                                                                                                                                                                                                                |
| **Severity** | P3                                                                                                                                                                                                                                                                       |
| **Worker**   | Worker-QA (Kofi Asante-Mensah, Android Lead)                                                                                                                                                                                                                             |
| **Issue**    | The CI pipeline does not include `lintDebug` as a mandatory gate. Lint violations (including QA-P2-002) can accumulate between manual runs without blocking PRs. ARCH-P3-001 addresses the developer-side pre-commit hook; this item covers the CI-side enforcement gap. |
| **Fix**      | Add `./gradlew lintDebug` as a required CI step in the build workflow; fail the build on any lint error.                                                                                                                                                                 |
| **Status**   | 🔵 OPEN                                                                                                                                                                                                                                                                  |

---

#### QA-P3-002 · `MapViewModelTest` missing random-fallback branch test

| Field        | Detail                                                                                                                                                                                                                                                                                 |
| :----------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | QA-P3-002                                                                                                                                                                                                                                                                              |
| **Severity** | P3                                                                                                                                                                                                                                                                                     |
| **Worker**   | Worker-QA (Kofi Asante-Mensah + Priscilla Oduya, Test Lead)                                                                                                                                                                                                                            |
| **File**     | `presentation/src/test/java/io/dev/mapaper/presentation/viewmodel/MapViewModelTest.kt`                                                                                                                                                                                                 |
| **Issue**    | `loadInitialLandmark()` has three branches: (1) explicit `initialId` provided, (2) stored landmark ID from DataStore, (3) random fallback when both are null. Tests exist for branches 1 and 2. Branch 3 is untested — a regression in `getRandomLandmarkUseCase` would not be caught. |
| **Fix**      | Add a `@Test` verifying that `loadInitialLandmark(null)` with `getLastLandmarkId()` returning `flowOf(null)` calls `getRandomLandmarkUseCase()` and updates `currentLandmark`.                                                                                                         |
| **Status**   | 🔵 OPEN                                                                                                                                                                                                                                                                                |

---

#### DESIGN-P3-001 · `LandmarkDetailSheet` drag handle — low affordance on dark background

| Field        | Detail                                                                                                                                                                                                                                                                                                                                              |
| :----------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **ID**       | DESIGN-P3-001                                                                                                                                                                                                                                                                                                                                       |
| **Severity** | P3                                                                                                                                                                                                                                                                                                                                                  |
| **Worker**   | Worker-DESIGN (CDO Yuki Tanaka-Chen)                                                                                                                                                                                                                                                                                                                |
| **File**     | `presentation/ui/component/panel/LandmarkDetailSheet.kt`                                                                                                                                                                                                                                                                                            |
| **Issue**    | The `ModalBottomSheet` drag handle uses the default M3 `DragHandle` without the IDS-specified opacity adjustment. On the `#0B0B0D` map background, the default handle has insufficient contrast — the sheet dismissal affordance is not clearly visible. IDS v1.1 §S5-A05 specifies the handle colour at `AmberBronze #E8A74B` with `alpha = 0.6f`. |
| **Fix**      | Apply a custom `DragHandle` composable with `color = Color(0xFFE8A74B)` and `alpha = 0.6f` per IDS §S5-A05.                                                                                                                                                                                                                                         |
| **Status**   | 🔵 OPEN                                                                                                                                                                                                                                                                                                                                             |

---

## Platform Lead Tier 1 Review Memo

**MAPAPER is Android-only.** Per `pipeline.md` Track A (Android-only), Tier 1 cross-review is
performed by the Senior Architect (Dr. Elena Rostova) as Layer 2 independent auditor in place of
the iOS Lead cross-review. The iOS Lead and Cross-Platform Lead sections are not applicable.

### Android Lead (Kofi Asante-Mensah) — Code Quality Review

| Aspect                       | Assessment         | Details                                                                                    |
| :--------------------------- | :----------------- | :----------------------------------------------------------------------------------------- |
| **Code quality**             | ✅ Good            | MVVM + Clean Architecture correctly layered; `:domain` has zero Android imports confirmed  |
| **Architecture conformance** | ⚠️ Conditional     | Hilt codegen broken by KSP version mismatch (ARCH-P1-001); structurally correct once fixed |
| **Security observations**    | ⚠️ Multiple issues | SEC-P1-001 (telemetry default), SEC-P2-001 (token fallback), SEC-P2-002 (valueOf crash)    |
| **Test quality**             | ⚠️ Good with gap   | Happy-path and stored-ID coverage present; random-fallback branch untested (QA-P3-002)     |
| **Key findings**             | Forwarded          | All findings elevated to defect register above; see SEC-P1-001, ARCH-P1-001, DESIGN-P1-001 |

**Sign-off:** ⏳ Pending Phase 6D completion and re-review

---

## Architecture Compliance Audit (Layer 2 — Dr. Elena Rostova)

**Auditor:** Senior Architect Dr. Elena Rostova
**Date:** 2026-06-14
**Scope:** All 9 ADRs + TSD v1.0 — independent audit

| ADR            | Title                   | Compliant?     | Deviations | Defect IDs  | Notes                                                                                        |
| :------------- | :---------------------- | :------------- | :--------- | :---------- | :------------------------------------------------------------------------------------------- |
| ADR-001        | Platform Strategy       | ✅ PASS        | 0          | —           | Android-only confirmed; no iOS/KMP code present                                              |
| ADR-002        | Architecture Pattern    | ✅ PASS        | 1          | ARCH-P1-001 | MVVM + Clean Arch structurally correct; KSP version blocks Hilt codegen                      |
| ADR-003        | AGSL Filter Engine      | ⚠️ CONDITIONAL | 1          | ARCH-P2-001 | 14 shaders + TEXTURE_VIEW mode correct; warm-up missing                                      |
| ADR-004        | Data Layer              | ⚠️ CONDITIONAL | 1          | ARCH-P2-002 | DataStore + Room + Serialization correct; `wikiUrl` unratified                               |
| ADR-005        | String Key Taxonomy     | ✅ PASS        | 0          | —           | All production composables use `stringResource`; Preview violation (QA-P2-002) is lint-level |
| ADR-006        | Security Crypto         | ✅ PASS        | 0          | —           | Android Keystore used; no custom crypto                                                      |
| ADR-007        | Security Storage        | ✅ PASS        | 0          | —           | `allowBackup="false"` confirmed (SIS-OI-001 CLOSED); Android 12+ gap is P3 (ARCH-P3-003)     |
| ADR-008        | Security API Key        | ⚠️ CONDITIONAL | 1          | SEC-P2-001  | `local.properties` pattern correct; silent `?: ""` fallback must be removed                  |
| ADR-009        | Security Pinning        | ⚠️ DEFERRED    | 0          | SEC-P3-001  | Pinning deferred per SIS-OI-003; formal SIS entry required                                   |
| TSD v1.0       | Technology Selection    | ✅ PASS        | 0          | —           | All versions confirmed against live official sources (2026-06-14 audit)                      |
| ADR-004-ADD-01 | Extended Schema (6 fld) | ✅ ACCEPTED    | 0          | —           | Ratified 2026-06-14 (Phase 6A.03)                                                            |
| ADR-004-ADD-02 | `wikiUrl` field         | ⏳ PENDING     | —          | ARCH-P2-002 | ADR to be created in Phase 6D                                                                |

**Audit Result:** ⚠️ CONDITIONAL — 4 conditional passes, 1 deferred. Advancement blocked by
ARCH-P1-001 (compile gate). All other ADRs will achieve FULL PASS after Phase 6D remediation.

---

## IDS Conformance Matrix

**Reviewer:** CDO Yuki Tanaka-Chen (Worker-DESIGN)
**Date:** 2026-06-14
**Authority:** IDS v1.1 — Cartographic Luxe design system

### Conformance Summary

| Category              | Total Items | Exact Match | Minor Deviation | Major Deviation | Conformance % |
| :-------------------- | :---------- | :---------- | :-------------- | :-------------- | :------------ |
| Components            | 7           | 4           | 1               | 2               | 57% exact     |
| Colour System         | 3           | 3           | 0               | 0               | 100%          |
| Typography            | 3           | 3           | 0               | 0               | 100%          |
| Gestures              | 4           | 4           | 0               | 0               | 100%          |
| State Handling        | 4           | 4           | 0               | 0               | 100%          |
| Visual Specifications | 5           | 4           | 1               | 0               | 80%           |
| **Overall**           | **26**      | **22**      | **2**           | **2**           | **85%**       |

### Component Detail

| IDS Reference | Component                | Status             | Defect ID     | Notes                                                                            |
| :------------ | :----------------------- | :----------------- | :------------ | :------------------------------------------------------------------------------- |
| §S5-A01       | MapboxMapComposable      | ✅ EXACT           | —             | Standard Style v11.24.3, TEXTURE_VIEW mode, landmark annotations correct         |
| §S5-A02       | LandmarkPanelSheet       | ❌ MAJOR DEVIATION | DESIGN-P2-002 | 2-tab `TabRow` instead of 3-section `LazyColumn`                                 |
| §S5-A03       | BriefCard                | ⚠️ MINOR DEVIATION | DESIGN-P2-001 | `BottomCenter` + `fillMaxWidth` instead of `BottomStart` + `widthIn(max=360.dp)` |
| §S5-A04       | LandmarkDetailSheet      | ✅ EXACT           | —             | Content correct; `wikiUrl` Wikipedia link confirmed PASS                         |
| §S5-A05       | Detail sheet drag handle | ⚠️ MINOR DEVIATION | DESIGN-P3-001 | Default M3 handle colour; IDS requires AmberBronze `alpha=0.6f`                  |
| §S5-A06       | SettingsSheet            | ✅ EXACT           | —             | All toggles, defaults, and layout match IDS                                      |
| §S5-A07       | Filter strip             | ❌ MAJOR DEVIATION | DESIGN-P1-001 | Filter order violates canonical IDS sequence                                     |

---

## Red Team Review Summary

Security findings are detailed in full in `RED-TEAM-REVIEW.md`. Summary:

| Attack Surface             | Status             | Highest Severity |
| :------------------------- | :----------------- | :--------------- |
| A. Security Attack Surface | ⚠️ 1 finding       | P2 (SEC-P2-001)  |
| B. Architectural Integrity | ⚠️ 1 finding       | P1 (ARCH-P1-001) |
| C. Failure Mode Analysis   | ⚠️ 3 findings      | P1 (SEC-P1-001)  |
| D. Anti-Pattern Detection  | 🔵 1 minor finding | P3               |
| E. OWASP MASVS-L1          | ⚠️ 1 conditional   | P3 (SEC-P3-003)  |

Overall red team assessment: **No P0 security vulnerabilities. 1 P1 privacy violation (SEC-P1-001).
Architecture is sound and defensible. Remediation of SEC-P1-001 and SEC-P2-001/002 is required
before release.**

---

## C-Suite Panel Sign-Off

_Sign-offs are collected after Phase 6B re-run confirms all P1 defects resolved._

| Role | Name                | Sign-off | Date |
| :--- | :------------------ | :------- | :--- |
| CPO  | Marcus Tran-Yoshida | ⏳       | —    |
| CDO  | Yuki Tanaka-Chen    | ⏳       | —    |
| CTO  | Dr. Kenji Nakamura  | ⏳       | —    |
| CIO  | Dr. Priya Mehta     | ⏳       | —    |
| CSO  | Dr. Sarah Chen      | ⏳       | —    |

---

**All P0 and P1 defects must be resolved before advancement.**
**User must make decisions on all P2/P3 defects.**

# Technology Selection Document (TSD)

| Field              | Value                                                             |
| :----------------- | :---------------------------------------------------------------- |
| **Version**        | v1.0                                                              |
| **Status**         | Approved — Stage 3 · CEO Gate Passed · Technology Decision Locked |
| **Authors**        | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta                      |
| **Date**           | 2026-06-05                                                        |
| **Project**        | MAPAPER (`io.dev.mapaper`)                                        |
| **Pipeline Stage** | Stage 3 — Prototype → UML Engineering Package                     |

> This document locks all technology choices for MAPAPER v1.0. After CEO gate approval at Stage 3,
> these selections are immutable. Any change requires a new ADR and a full Stage 3 re-entry.
> Authority: pipeline Technology Decision Lock (§9 Rule 5).

---

## 1. Platform

| Dimension                  | Selection                                            | Locked By        |
| :------------------------- | :--------------------------------------------------- | :--------------- |
| Platform                   | Android-only                                         | ADR-001, Q-MIN-1 |
| Minimum SDK                | API 33 (Android 13)                                  | ADR-001          |
| Target SDK                 | API 37 (Android 17)                                  | ADR-001          |
| Min supported width        | 360dp                                                | PRD §3           |
| Max supported width (v1.0) | 600dp (tablets deferred to Stage 11)                 | PRD §11, CTO-02  |
| Language                   | Kotlin 2.3.20 (K2 compiler, latest 2.3.x stable)     | ADR-001          |
| Compile JDK                | JDK 17 (AGP 9.2.0 baseline)                          | ADR-001          |
| Android Gradle Plugin      | 9.2.0 (April 2026 stable)                            | ADR-001          |
| Gradle Wrapper             | 9.4.1 (required by AGP 9.2.0)                        | ADR-001          |
| iOS support                | None — Android-only (Party A confirmed)              | ADR-001, Q-MIN-1 |
| Tablet support             | None at v1.0 — Stage 11 deferred                     | PRD §11          |

---

## 2. Architecture

| Dimension              | Selection                                                                                                                 | Locked By |
| :--------------------- | :------------------------------------------------------------------------------------------------------------------------ | :-------- |
| Architecture pattern   | MVVM + Clean Architecture (3 layers)                                                                                      | ADR-002   |
| Dependency injection   | Hilt (Dagger2-based, Jetpack official)                                                                                    | ADR-002   |
| Navigation             | Single `MainActivity` + Compose navigation (no NavController for modal sheets; direct Compose state for ModalBottomSheet) | ADR-002   |
| State management       | `StateFlow` + `ViewModel` (Compose `collectAsStateWithLifecycle`)                                                         | ADR-002   |
| Async / threading      | Kotlin Coroutines + `viewModelScope` / `lifecycleScope`                                                                   | ADR-002   |
| Concurrent collections | Standard Kotlin immutable lists in `StateFlow`                                                                            | ADR-002   |

### Architecture Layers

| Layer          | Responsibility                                                             |
| :------------- | :------------------------------------------------------------------------- |
| Presentation   | Jetpack Compose screens, `ViewModel`, `StateFlow` state holders            |
| Domain         | Use cases, business rules (filter application, history cap, random window) |
| Data           | `LandmarkRepository`, `HistoryRepository`, DataStore, `AssetManager`       |
| Infrastructure | Mapbox SDK interaction, `WallpaperManager`, `MediaStore`, `PixelCopy`      |

---

## 3. UI Framework

| Dimension               | Selection                                                                                                    | Locked By |
| :---------------------- | :----------------------------------------------------------------------------------------------------------- | :-------- |
| UI toolkit              | Jetpack Compose                                                                                              | ADR-002   |
| Compose BOM             | `2026.05.00` (single coordinated upgrade unit)                                                               | ADR-002   |
| Design system           | Material Design 3 (Material3)                                                                                | ADR-002   |
| Design language         | Cartographic Luxe v2.0 (CDO, Stage 2-approved)                                                               | IDS v1.1  |
| Primary accent          | Amber Bronze `#E8A74B`                                                                                       | IDS v1.1  |
| Typefaces               | Google Sans Flex (UI text) · Bonheur Royale (nameplate) · Roboto Mono (coordinates)                          | IDS v1.1  |
| Dark mode               | Dark-primary (always-dark map canvas)                                                                        | IDS v1.1  |
| Compose primitives used | `ModalBottomSheet` · `LazyColumn` · `LazyRow` · `FloatingActionButton` · `MapboxMap { MapboxStandardStyle }` | ADR-002   |

---

## 4. Map SDK

| Dependency                  | Version | Maven Coordinates                         | Source       | Locked By |
| :-------------------------- | :------ | :---------------------------------------- | :----------- | :-------- |
| Mapbox Maps SDK for Android | 11.24.3 | `com.mapbox.maps:android:11.24.3`         | Mapbox Maven | ADR-001   |
| Mapbox Compose Extension    | 11.24.3 | `com.mapbox.extension:maps-compose:11.24.3` | Mapbox Maven | ADR-001   |

### Mapbox Configuration

| Setting              | Value                                                              | Source       |
| :------------------- | :----------------------------------------------------------------- | :----------- |
| Map style            | Mapbox Standard (`MapboxStandard`)                                 | PRD R1       |
| `lightPreset`        | `dawn` · `day` · `dusk` · `night` (time-of-day)                    | PRD R1       |
| `show3dLandmarks`    | `true`                                                             | PRD R1       |
| `show3dObjects`      | `true`                                                             | PRD R1       |
| Camera animation     | `flyTo` / `easeTo`, ≤ 2 s                                          | PRD R3       |
| `cameraMode: indoor` | Switches to Mapbox indoor style before animation                   | PRD R3       |
| Attribution chip     | Persistent `© Mapbox · © OpenStreetMap`, ~60% alpha, tap-to-expand | PRD R5 / SOW |
| Maven repo URL       | `https://api.mapbox.com/downloads/v2/releases/maven`               | Mapbox docs  |
| Token restriction    | `android:io.dev.mapaper` (Party A configures)                      | SR-004       |

---

## 5. Filter Engine

| Dimension                   | Selection                                                                                                                        | Locked By                        |
| :-------------------------- | :------------------------------------------------------------------------------------------------------------------------------- | :------------------------------- |
| Filter technology           | AGSL `RuntimeShader` (Android GPU Shading Language)                                                                              | ADR-003                          |
| Apply mechanism             | `RenderEffect.createShaderEffect(shader)` via `Modifier.graphicsLayer`                                                           | ADR-003                          |
| Apply target                | `MapboxMap` composable container (full composable subtree)                                                                       | ADR-003                          |
| Compilation strategy        | Compile all 14 shaders at init on `Dispatchers.Default`; cache `RuntimeShader` instances                                         | ADR-003                          |
| Apply latency requirement   | ≤ 100 ms (satisfied by pre-compiled cache)                                                                                       | PRD R4                           |
| Fallback on compile failure | Silent fallback to `Original` (identity pass-through)                                                                            | PRD R4                           |
| PixelCopy compatibility     | Confirmed: `PixelCopy.request()` captures AGSL `RenderEffect` (Stage 2 prototype, CTO-05)                                        | ADR-003                          |
| Filter count                | 14 (Original, Vivid, Drama, Mono, Noir, Cinematic, Faded, Warm, Cool, Sepia, Bleach Bypass, Cross-Process, Tilt-Shift, Vignette) | PRD R4 / Filter Style Guide v1.1 |
| Filter ordering             | Locked by CDO Filter Style Guide v1.1 (Warm-first strategy)                                                                      | Stage 2-approved                 |
| Intensity ceilings          | CDO Filter Style Guide v1.1 — binding; implementation must not exceed                                                            | Stage 2-approved                 |
| API requirement introduced  | None — `RuntimeShader` is API 33, which equals `minSdk`                                                                          | ADR-003                          |

---

## 6. Data Layer

| Component            | Selection                                            | Version      | Locked By                |
| :------------------- | :--------------------------------------------------- | :----------- | :----------------------- |
| Landmark data source | Bundled `assets/landmarks.json` + `AssetManager`     | N/A (static) | ADR-004                  |
| JSON serialization   | `org.jetbrains.kotlinx:kotlinx-serialization-json`   | `1.11.0`     | ADR-004                  |
| Persistent storage   | Jetpack Preferences DataStore                        | `1.2.1`      | ADR-004, ADR-007         |
| Database / ORM       | None at v1.0                                         | N/A          | ADR-004                  |
| In-memory search     | Local `String.contains()` filter on `List<Landmark>` | N/A          | ADR-004, PRD §4.5        |
| History cap          | 200 combined entries (FIFO-evicted)                  | N/A          | PRD NFR-DATA-01, CIO-003 |

### DataStore Keys Summary

| Key                     | Type      | Default | Purpose                                   |
| :---------------------- | :-------- | :------ | :---------------------------------------- |
| `last_landmark_id`      | `String?` | null    | Last viewed landmark ID                   |
| `selected_filter_index` | `Int`     | 0       | Active filter (0 = Original)              |
| `wallpaper_target`      | `String`  | "BOTH"  | "HOME" \| "LOCK" \| "BOTH"                |
| `onboarding_completed`  | `Boolean` | false   | Shown-once gate                           |
| `telemetry_enabled`     | `Boolean` | true    | Mapbox telemetry opt-out (SR-015)         |
| `history_json`          | `String`  | "[]"    | JSON: `List<HistoryEntry>`, 200 max, FIFO |
| `random_window_json`    | `String`  | "[]"    | JSON: recent landmark IDs, N=60 window    |

### `landmarks.json` Schema (PRODUCTION — locked by ADR-004)

```
{ id, name_en, name, type ("country"|"transportation"), country, city,
  lat, lng, zoom, pitch, bearing, cameraMode ("outdoor"|"indoor"),
  featured, mapboxIconId }
```

---

## 7. Build and Security

| Dimension                         | Selection                                                                                        | Locked By                        |
| :-------------------------------- | :----------------------------------------------------------------------------------------------- | :------------------------------- |
| Mapbox Access Token storage (dev) | `local.properties` — never committed to git                                                      | ADR-006, ADR-008, SR-001, SR-002 |
| Mapbox Access Token injection     | Gradle `buildConfigField("String", "MAPBOX_ACCESS_TOKEN", ...)`                                  | ADR-006, ADR-008, SR-003         |
| Mapbox Downloads Token storage    | `local.properties` + CI secret; never in `BuildConfig`                                           | ADR-008                          |
| SDK initialization                | `MapboxOptions.accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN` in `MapaperApplication.onCreate()` | ADR-008                          |
| R8 obfuscation (release builds)   | `minifyEnabled = true`, `shrinkResources = true`                                                 | ADR-006, SR-008                  |
| ProGuard rules                    | Mapbox SDK keep rules (verify consumer rules at Stage 5)                                         | ADR-006                          |
| Pre-commit hook                   | Blocks `pk.eyJ…` and `sk.eyJ…` patterns in staged files                                          | ADR-006, ADR-008, SR-001         |
| HTTPS enforcement                 | `android:usesCleartextTraffic="false"` + Network Security Config                                 | ADR-009, SR-006                  |
| Certificate pinning               | Not implemented at v1.0 (risk-accepted; SRD §8; ADR-009)                                         | ADR-009                          |
| `FLAG_SECURE`                     | Preview & Crop screen only                                                                       | ADR-007, SR-011                  |
| `android:exported`                | `MainActivity` = true (launcher); all other components = false                                   | ADR-007, SR-013                  |
| Location permissions              | None — manifest clean of `ACCESS_*_LOCATION`                                                     | SR-014                           |
| Mapbox telemetry toggle           | Settings screen; default on; DataStore persistence; SDK API (CTO-09 — method name TBD)           | SR-015                           |
| OWASP MASVS target                | L1 (all categories); MASVS-RESILIENCE Accepted-L1                                                | SRD §12                          |
| Android Keystore                  | Not required at v1.0                                                                             | ADR-006                          |
| Play Integrity API                | Not required at v1.0 (risk-accepted)                                                             | SRD §7                           |

### Network Security Config (`res/xml/network_security_config.xml`)

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>
```

### ProGuard Rules (to be verified against SDK v11.24.3 at Stage 5)

```proguard
-keep class com.mapbox.** { *; }
-dontwarn com.mapbox.**
-keep interface com.mapbox.** { *; }
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class ** {
    @kotlinx.serialization.SerialName <fields>;
}
-keep @dagger.hilt.InstallIn class * { *; }
-keep class dagger.hilt.** { *; }
```

---

## 8. Testing Stack

| Layer           | Framework                                    | Notes                                      |
| :-------------- | :------------------------------------------- | :----------------------------------------- |
| Unit tests      | JUnit 5 (`junit-jupiter`)                    | Business logic, ViewModels, repositories   |
| Mocking         | MockK                                        | Kotlin-native mocking                      |
| Flow testing    | Turbine                                      | Coroutine `Flow` / `StateFlow` testing     |
| UI / Compose    | Compose Testing (`androidx.compose.ui.test`) | Compose semantics-based UI tests           |
| UI / Android    | Espresso (`androidx.test.espresso`)          | Navigation + system interactions           |
| End-to-end      | Maestro (optional) or manual                 | Critical flows: onboarding, save wallpaper |
| CI framework    | GitHub Actions (or equivalent CI runner)     | Stage 7 automation gate                    |
| Coverage target | ≥ 80% (business logic, domain layer)         | PRD §7 (quality assurance)                 |

---

## 9. Complete Dependency Table

### Production Dependencies

| Dependency                                         | Version / Constraint                                    | Notes                                                    |
| :------------------------------------------------- | :------------------------------------------------------ | :------------------------------------------------------- |
| `com.mapbox.maps:android`                          | `11.24.3` (exact pin)                                   | Mapbox Maps SDK                                          |
| `com.mapbox.maps:android-compose`                  | `11.24.3` (exact pin)                                   | Mapbox Compose Extension                                 |
| `androidx.compose:compose-bom`                     | `2026.05.00`                                            | Compose BOM — pins all Compose library versions          |
| `androidx.compose.ui:ui`                           | From BOM (1.11.2)                                       | Core Compose UI                                          |
| `androidx.compose.ui:ui-tooling-preview`           | From BOM (1.11.2)                                       | Compose Preview support                                  |
| `androidx.compose.material3:material3`             | From BOM (1.4.0)                                        | Material 3 components                                    |
| `androidx.activity:activity-compose`               | `1.13.0`                                                | `ComponentActivity` + Compose integration                |
| `androidx.lifecycle:lifecycle-viewmodel-compose`   | `2.10.0`                                                | `viewModel()` Compose integration                        |
| `androidx.lifecycle:lifecycle-runtime-compose`     | `2.10.0`                                                | `collectAsStateWithLifecycle`                            |
| `com.google.dagger:hilt-android`                   | `2.59.2`                                                | Hilt DI runtime                                          |
| `com.google.dagger:hilt-android-compiler`          | `2.59.2` (KSP — mandatory; kapt is in maintenance mode) | Hilt annotation processor (use `ksp(...)` configuration) |
| `androidx.hilt:hilt-navigation-compose`            | `1.3.0`                                                 | Hilt ViewModel injection in Compose                      |
| `androidx.datastore:datastore-preferences`         | `1.2.1`                                                 | Jetpack Preferences DataStore                            |
| `org.jetbrains.kotlinx:kotlinx-coroutines-android` | `1.11.0`                                                | Coroutines for Android                                   |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | `1.11.0`                                                | JSON serialization for landmarks + DataStore blobs       |

### Test Dependencies

| Dependency                                      | Version / Constraint  | Scope       | Notes                                          |
| :---------------------------------------------- | :-------------------- | :---------- | :--------------------------------------------- |
| `junit:junit`                                   | `4.13.2`              | test        | JUnit 4 (Android test runner compat)           |
| `org.junit.jupiter:junit-jupiter`               | `6.1.0`               | test        | JUnit 6 unit tests (latest stable, 2026-05-19) |
| `io.mockk:mockk`                                | `1.14.9`              | test        | Kotlin mocking (2026-01-26)                    |
| `app.cash.turbine:turbine`                      | `1.2.1`               | test        | Flow / StateFlow testing                       |
| `org.jetbrains.kotlinx:kotlinx-coroutines-test` | `1.11.0`              | test        | Coroutine test dispatcher                      |
| `androidx.compose.ui:ui-test-junit4`            | From BOM `2026.05.00` | androidTest | Compose UI testing (1.11.2)                    |
| `androidx.test.espresso:espresso-core`          | `3.7.0`               | androidTest | Android UI testing (2025-07-30)                |
| `androidx.test:rules` + `androidx.test:runner`  | `1.7.0`               | androidTest | Android test infrastructure (2025-07-30)       |

---

## 10. Dependency Version Policy

| Category                          | Policy                                                                                                                                                 |
| :-------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------- |
| Mapbox SDK                        | **Exact pin** (`11.24.3`). No automatic upgrades. Version changes require new ADR + Stage 3 re-entry. CIO evaluates quarterly from Stage 11 (CIO-002). |
| Compose                           | **BOM (latest stable)**. Single BOM version governs all Compose library versions as a coordinated upgrade unit.                                        |
| Hilt                              | **Latest stable** at Stage 5 build initialization. Pin after first production build.                                                                   |
| DataStore / Lifecycle             | **Latest stable** at Stage 5. Compatible with Compose BOM version. Pin after first production build.                                                   |
| kotlinx.serialization             | **Latest stable** at Stage 5. Pin after first production build.                                                                                        |
| Third-party libs (MockK, Turbine) | **Latest stable** at Stage 5. Test-only dependencies; no production impact.                                                                            |

> **KSP (Kotlin Symbol Processing) is mandatory for Hilt annotation processing.** KAPT (`kotlin-kapt` plugin) is in official maintenance mode — Google's migration guide states: _"Kapt is now in maintenance mode, and we recommend that you migrate from kapt to KSP for all processors that support it."_ Hilt has supported KSP since version 2.48. All annotation processing in this project MUST use `ksp(...)` configuration, never `kapt(...)`. Reference: [Migrate from kapt to KSP](https://developer.android.com/build/migrate-to-ksp).

**Pinning policy:** All dependency versions are pinned in the version catalog (`libs.versions.toml`)
after Stage 5 build initialization. No wildcard or `+` version constraints in production code.
Dependabot (or equivalent) is configured to raise PRs for dependency updates; each update is
reviewed by Android Lead before merge.

---

## 11. Open Items and Deferred Decisions

The following items could not be locked at Stage 3 and must be resolved before Stage 5:

| ID                    | Item                                                                                                                            | Owner              | Stage Deadline     | Status                   |
| :-------------------- | :------------------------------------------------------------------------------------------------------------------------------ | :----------------- | :----------------- | :----------------------- |
| CTO-09                | `MapboxTelemetry` v11.24.3 telemetry-disable API method name — verify against Mapbox CHANGELOG before SR-015 can be implemented | Android Lead       | Stage 5 Week 1     | ⏳ Open                  |
| Q-LM-1                | `mapboxIconId` population for all 350 `landmarks.json` entries — required before Stage 5 data bundling                          | Android Lead       | Stage 5 Week 2     | ⏳ Open                  |
| Image gen             | Landmark thumbnail images — 49/350 generated; 301 remaining. Parallel work; does not block architecture.                        | CDO / User         | Stage 5 (parallel) | 🟡 In Progress           |
| SR-004                | Party A configures `android:io.dev.mapaper` URL restriction on production Mapbox Access Token                                   | Party A            | Stage 5 Week 1     | ⏳ Open — Party A action |
| SR-004                | Party A rotates the temporary development token issued at Stage 0 (Q-LM-1 note)                                                 | Party A            | Stage 5 Week 1     | ⏳ Open — Party A action |
| Production token      | Party A supplies production Mapbox Access Token for Stage 9/10 CI injection (Q-TOKEN-1)                                         | Party A            | Stage 9            | ⏳ Future                |
| SR-007                | Token-handling runbook delivered by CSO + Android Lead                                                                          | CSO + Android Lead | Stage 5 entry gate | ⏳ Open                  |
| `android:allowBackup` | Confirm `android:allowBackup="false"` in manifest (ADR-007 action item)                                                         | Android Lead       | Stage 5 Week 1     | ⏳ Open                  |
| ProGuard rules        | Verify Mapbox SDK v11.24.3 consumer ProGuard rules — supplement or replace manual rules                                         | Android Lead       | Stage 5 Week 1     | ⏳ Open                  |

---

## 12. Technology Lock Confirmation

By signing this TSD at Stage 3 gate, the CTO and CIO jointly certify that:

1. All technology decisions recorded above are compatible with the approved PRD v1.1 and SRD v1.1.
2. No ADR contradicts any other ADR in this package.
3. The selected technology stack is sufficient to implement all PRD requirements (R1–R6) within
   the performance budgets specified in PRD §6.
4. OWASP MASVS-L1 compliance is achievable with the security architecture defined in ADR-006
   through ADR-009.
5. The open items listed in §11 are tracked and will not block Stage 3 gate approval but must
   be resolved before Stage 5 begins.

**CTO Dr. Kenji Nakamura** — Architecture, UML, Platform, Build  
**CIO Dr. Priya Mehta** — Technology Selection, Security Architecture, ADRs

_Joint review complete. Submitted for CEO gate approval — Stage 3._

---

## 13. Official Documentation & Reference Links

> Developer onboarding reference — official documentation for every MAPAPER v1.0 technology,
> organized by TSD section. Links point to release pages where version verification matters and
> to guide pages where conceptual onboarding is the priority.

### Build Toolchain

| Technology                  | Guide / Overview                                                              | Release / Changelog                                                             |
| :-------------------------- | :---------------------------------------------------------------------------- | :------------------------------------------------------------------------------ |
| Kotlin 2.3.20                | [Kotlin language docs](https://kotlinlang.org/docs/home.html)                 | [Kotlin releases](https://kotlinlang.org/docs/releases.html)                    |
| Android Gradle Plugin 9.2.0 | [Android build overview](https://developer.android.com/build)                 | [AGP release notes](https://developer.android.com/build/releases/gradle-plugin) |
| Gradle 9.4.1                | [Gradle user guide](https://docs.gradle.org/current/userguide/userguide.html) | [Gradle releases](https://gradle.org/releases/)                                 |
| JDK 17                      | [Oracle JDK 17 documentation](https://docs.oracle.com/en/java/javase/17/)     | —                                                                               |

### Architecture & Dependency Injection

| Technology                       | Guide / Overview                                                                                      | Release / Reference                                                                                                                                   |
| :------------------------------- | :---------------------------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------- |
| MVVM + Clean Architecture        | [Guide to app architecture](https://developer.android.com/topic/architecture)                         | —                                                                                                                                                     |
| Hilt (Dagger 2) `2.59.2`         | [Hilt dependency injection](https://developer.android.com/training/dependency-injection/hilt-android) | [Hilt releases (AndroidX)](https://developer.android.com/jetpack/androidx/releases/hilt) · [Dagger GitHub](https://github.com/google/dagger/releases) |
| KSP — mandatory; KAPT deprecated | [Migrate from kapt to KSP](https://developer.android.com/build/migrate-to-ksp)                        | —                                                                                                                                                     |
| ViewModel                        | [ViewModel overview](https://developer.android.com/topic/libraries/architecture/viewmodel)            | [Lifecycle releases](https://developer.android.com/jetpack/androidx/releases/lifecycle)                                                               |
| StateFlow / SharedFlow           | [StateFlow and SharedFlow](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow)        | —                                                                                                                                                     |
| Kotlin Coroutines `1.11.0`       | [Coroutines overview](https://kotlinlang.org/docs/coroutines-overview.html)                           | [kotlinx.coroutines releases](https://github.com/Kotlin/kotlinx.coroutines/releases)                                                                  |

### UI Framework

| Technology                      | Guide / Overview                                                                                      | Release / Version Map                                                                   |
| :------------------------------ | :---------------------------------------------------------------------------------------------------- | :-------------------------------------------------------------------------------------- |
| Jetpack Compose                 | [Compose overview](https://developer.android.com/jetpack/compose)                                     | —                                                                                       |
| Compose BOM `2026.05.00`        | [Compose BOM overview](https://developer.android.com/jetpack/compose/bom)                             | [BOM version mapping](https://developer.android.com/jetpack/compose/bom/bom-mapping)    |
| Material Design 3               | [Material 3 for Compose](https://developer.android.com/jetpack/compose/designsystems/material3)       | —                                                                                       |
| Activity Compose `1.13.0`       | [Activity releases](https://developer.android.com/jetpack/androidx/releases/activity)                 | [Activity releases](https://developer.android.com/jetpack/androidx/releases/activity)   |
| Lifecycle `2.10.0`              | [Lifecycle overview](https://developer.android.com/topic/libraries/architecture/lifecycle)            | [Lifecycle releases](https://developer.android.com/jetpack/androidx/releases/lifecycle) |
| Hilt Navigation Compose `1.3.0` | [Hilt dependency injection](https://developer.android.com/training/dependency-injection/hilt-android) | [Hilt releases](https://developer.android.com/jetpack/androidx/releases/hilt)           |

### Map SDK

| Technology                            | Guide / Overview                                                                          |
| :------------------------------------ | :---------------------------------------------------------------------------------------- |
| Mapbox Maps SDK for Android `11.24.3` | [Android Maps SDK guide](https://docs.mapbox.com/android/maps/guides/)                    |
| Mapbox Compose Extension `11.24.3`    | [Compose extension guide](https://docs.mapbox.com/android/maps/guides/compose-extension/) |
| Mapbox Maven / credentials setup      | [Install Maps SDK for Android](https://docs.mapbox.com/android/maps/guides/install/)      |

### Filter Engine

| Technology                          | API Reference                                                                                     |
| :---------------------------------- | :------------------------------------------------------------------------------------------------ |
| AGSL (Android GPU Shading Language) | [AGSL overview](https://developer.android.com/develop/ui/views/graphics/agsl)                     |
| `RuntimeShader` (API 33+)           | [RuntimeShader reference](https://developer.android.com/reference/android/graphics/RuntimeShader) |
| `RenderEffect` (API 31+)            | [RenderEffect reference](https://developer.android.com/reference/android/graphics/RenderEffect)   |
| `PixelCopy.request()` (API 26+)     | [PixelCopy reference](https://developer.android.com/reference/android/view/PixelCopy)             |

### Data Layer

| Technology                     | Guide / Overview                                                                                   | Release                                                                                 |
| :----------------------------- | :------------------------------------------------------------------------------------------------- | :-------------------------------------------------------------------------------------- |
| Jetpack DataStore `1.2.1`      | [DataStore overview](https://developer.android.com/topic/libraries/architecture/datastore)         | [DataStore releases](https://developer.android.com/jetpack/androidx/releases/datastore) |
| kotlinx.serialization `1.11.0` | [Kotlin serialization guide](https://kotlinlang.org/docs/serialization.html)                       | [serialization releases](https://github.com/Kotlin/kotlinx.serialization/releases)      |
| `AssetManager`                 | [AssetManager reference](https://developer.android.com/reference/android/content/res/AssetManager) | —                                                                                       |

### Build & Security

| Technology                    | Guide / Reference                                                                                         |
| :---------------------------- | :-------------------------------------------------------------------------------------------------------- |
| R8 / code shrinking           | [Shrink, obfuscate, and optimize your app](https://developer.android.com/build/shrink-code)               |
| Network Security Config       | [Network security configuration](https://developer.android.com/privacy-and-security/security-config)      |
| OWASP MASVS L1                | [OWASP Mobile Application Security Verification Standard](https://mas.owasp.org/MASVS/)                   |
| `BuildConfig` field injection | [Add build variables](https://developer.android.com/build/build-variants#add-build-variables-to-manifest) |

### Testing Stack

| Technology                           | Guide / Overview                                                                       | Release                                                                                |
| :----------------------------------- | :------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------- |
| JUnit 6 / Jupiter `6.1.0`            | [JUnit 5 user guide](https://junit.org/junit5/docs/current/user-guide/)                | [JUnit releases](https://github.com/junit-team/junit-framework/releases)               |
| MockK `1.14.9`                       | [MockK documentation](https://mockk.io/)                                               | [MockK releases](https://github.com/mockk/mockk/releases)                              |
| Turbine `1.2.1`                      | [Turbine GitHub](https://github.com/cashapp/turbine)                                   | [Turbine releases](https://github.com/cashapp/turbine/releases)                        |
| Compose Testing                      | [Compose testing overview](https://developer.android.com/jetpack/compose/testing)      | —                                                                                      |
| Espresso `3.7.0`                     | [Espresso overview](https://developer.android.com/training/testing/espresso)           | [AndroidX Test releases](https://developer.android.com/jetpack/androidx/releases/test) |
| kotlinx-coroutines-test `1.11.0`     | [Coroutines testing](https://kotlinlang.org/docs/coroutines-testing.html)              | [Coroutines releases](https://github.com/Kotlin/kotlinx.coroutines/releases)           |
| AndroidX Test runner / rules `1.7.0` | [AndroidX Test releases](https://developer.android.com/jetpack/androidx/releases/test) | [AndroidX Test releases](https://developer.android.com/jetpack/androidx/releases/test) |

---

_Authority: `company/pipeline/mobile-development/pipeline.md` Stage 3 · Technology Decision Lock_  
_Paired ADRs: ADR-001 through ADR-009_

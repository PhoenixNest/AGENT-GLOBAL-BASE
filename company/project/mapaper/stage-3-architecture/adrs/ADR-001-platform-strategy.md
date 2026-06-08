# ADR-001 — Platform Strategy

| Field       | Value                                                               |
| :---------- | :------------------------------------------------------------------ |
| **ID**      | ADR-001                                                             |
| **Status**  | Accepted — Stage 3 · CEO Gate Approved · Technology Decision Locked |
| **Authors** | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta                        |
| **Date**    | 2026-06-05                                                          |
| **Project** | MAPAPER (`io.dev.mapaper`)                                          |

## Context

MAPAPER is an Android 3D-Landmark Wallpaper App that renders photorealistic Mapbox Standard scenes
with real-time AGSL GPU shaders. At Stage 0, Party A confirmed Android-only delivery (Q-MIN-1). The
critical architectural question at this stage is: **which Android API level forms the minimum SDK
floor, and what is the complete toolchain stack that this project locks into at Stage 3?**

The answer is not trivial. MAPAPER's two defining technical capabilities — real-time AGSL
`RuntimeShader` / `RenderEffect` for 14 photography filters (R4), and `PixelCopy` wallpaper capture
of a GPU-composited `MapView` (R5) — each have hard API-level dependencies that together form the
architecturally decisive floor.

Three forces shape this decision:

1. **AGSL requirement:** Android GPU Shading Language `RuntimeShader` and its `RenderEffect`
   integration via `Modifier.graphicsLayer` are introduced in **Android 13 (API 33)**. There is no
   backport. Any `minSdk` below 33 would require R4 to be stripped or implemented via a less capable
   software path — neither option is acceptable given that the AGSL filter system is a P0 product
   requirement and a core differentiator.

2. **PixelCopy capture:** The `PixelCopy.request()` API used to capture the AGSL-filtered MapView
   composite for wallpaper saving (R5) is available from API 26, but the version that correctly
   captures hardware-accelerated `RenderEffect` compositions is stable from API 34. The Stage 2
   prototype validated `PixelCopy` + AGSL capture (PRD §4.4 CTO-05 validation gate — passed).
   Targeting API 37 gives us the latest stable `PixelCopy` behavior across the widest set of
   production devices.

3. **Market coverage:** As of 2026, Android 13 (API 33) has >68% market share among active Android
   devices globally (Android Developer Dashboard). Locking to API 33 means MAPAPER reaches the
   substantial majority of the premium Android segment that Party A is targeting while enabling
   first-class AGSL and `PixelCopy` support.

Party A's target audience is premium Android users (PRD §2) — users who actively maintain modern
Android versions. This further reduces the market cost of the API 33 floor.

---

## Decision

**MAPAPER targets Android exclusively. The minimum SDK is locked at API 33 (Android 13). The target
SDK is API 37 (Android 17).**

Full toolchain lock:

| Component                 | Locked Value                                         |
| :------------------------ | :--------------------------------------------------- |
| **Platform**              | Android only (iOS out of scope — Q-MIN-1)            |
| **`minSdk`**              | 33 (Android 13) — locked by AGSL `RuntimeShader`     |
| **`targetSdk`**           | 37 (Android 17)                                      |
| **`compileSdk`**          | 37                                                   |
| **Package / namespace**   | `io.dev.mapaper`                                     |
| **applicationId**         | `io.dev.mapaper`                                     |
| **Kotlin**                | 2.0.x (K2 compiler)                                  |
| **Android Gradle Plugin** | 8.7+                                                 |
| **Gradle Wrapper**        | 8.10+                                                |
| **JDK Toolchain**         | JDK 17 (AGP 8.7 baseline requirement)                |
| **Compose BOM**           | Latest stable at Stage 5 start (single upgrade unit) |
| **Mapbox Maps SDK**       | `com.mapbox.maps:android:11.24.3`                    |
| **Mapbox Compose**        | `com.mapbox.extension:maps-compose:11.24.3`          |
| **Hilt**                  | Latest stable at Stage 5 start                       |

**Device families:**

| Family           | Support Level                                         | Minimum Width |
| :--------------- | :---------------------------------------------------- | :------------ |
| Phones           | Full (primary target)                                 | 360dp         |
| Phones (max)     | Full                                                  | 600dp         |
| Tablets (>600dp) | Deferred to Stage 11 v1.1+                            | Out of scope  |
| Foldables        | Correct aspect-ratio `PixelCopy` capture only at v1.0 | 360dp         |

---

## Rationale

### Why Android-only

Party A confirmed during Stage 0 (Q-MIN-1) that MAPAPER is Android-only at v1.0. iOS is explicitly
out of scope. This is not a technical decision — it is a client requirement and a pipeline rule.
Any future iOS scope requires a new Stage 0 investigation and Stage 1 PRD revision.

### Why `minSdk = 33`

This is the single most architecturally decisive constraint in the entire project.

`RuntimeShader` and `RenderEffect` are the technical implementation of R4 (14 real-time photography
filters). Both were introduced in Android 13 (API 33). There is no compatibility library backport
and no software fallback that delivers equivalent performance — AGSL is a GPU-native path. Setting
`minSdk` below 33 would require either:

(a) Providing R4 via a software bitmap-manipulation fallback on older devices — this eliminates
real-time performance (PRD §6: filter switch FPS ≥ 45) and is architecturally inconsistent, or

(b) Disabling filters on devices below API 33 — which removes a P0 feature from a significant
percentage of the theoretical install base and fragments the product experience in ways Party A has
not approved.

Both options are unacceptable. API 33 is the only correct floor.

Additionally, `PixelCopy.request()` for GPU-composited surfaces and the modern Jetpack Compose
stability profile both improve significantly at API 33+. There is no meaningful benefit to a lower
floor.

### Why `targetSdk = 37`

Targeting Android 17 (API 37) — the latest stable release confirmed by the client via Android
Studio's SDK Manager — ensures MAPAPER covers the current Android platform ceiling while maintaining
`minSdk = 33` (Android 13) for broad coverage of the premium Android segment.

Targeting API 37 enables:

- **Predictive back gesture compliance** (mandatory for Play Store certification on new submissions
  as of late 2024; continued and enforced in Android 17).
- **Foreground service type declarations** — required if any background processing is introduced
  post-v1.0.
- **Edge-to-edge enforcement** — first mandated at Android 15 for `targetSdk = 35`; continued at
  API 37. MAPAPER's full-screen immersive map canvas (R5) benefits directly from this; the
  implementation must handle insets correctly via `WindowInsetsCompat`.
- **Latest `PixelCopy` behavior** for high-resolution AGSL-composited captures.
- **Full Material Design 3 and Compose compatibility** without deprecated shim requirements.
- **Guaranteed coverage of all Play Store behavioral changes** introduced between API 35 and API 37,
  including any new intent flag restrictions or security hardening for `targetSdk ≥ 36`.

### Why Kotlin 2.0.x (K2 Compiler)

The K2 compiler (Kotlin 2.0+) delivers:

- **25–50% faster compile times** in incremental build scenarios (measured across comparable
  Compose-heavy Android projects at Spotify and JetBrains benchmarks).
- **Improved type inference** for complex Compose lambda expressions and higher-order functions,
  reducing the frequency of explicit type annotations in ViewModel and UseCase code.
- **Smart cast improvements** for sealed class / when expressions — MAPAPER uses sealed
  `UiState` classes extensively (ADR-002).
- Full compatibility with AGP 8.7+ and Compose compiler plugin alignment.

K2 is production-stable as of Kotlin 2.0.0 (May 2024). The Kotlin 2.0.x series is the current
Long-Term Stable branch for Android development.

### Why AGP 8.7+ / Gradle 8.10+ / JDK 17

- **AGP 8.7+** is the minimum version that fully supports Kotlin 2.0.x K2 compilation, the current
  R8 full-mode rules for Mapbox SDK retention, and the declarative Gradle configuration syntax
  (`build.gradle.kts`).
- **Gradle 8.10+** provides the configuration cache stability needed for MAPAPER's expected
  multi-module structure (ADR-002) and is required by AGP 8.7.
- **JDK 17** is the AGP 8.7 baseline toolchain requirement and the current LTS JDK. JDK 21 is
  available but not yet required by AGP 8.7; JDK 17 provides full compatibility with all Gradle,
  AGP, and Kotlin 2.0.x version combinations in this stack.

---

## Alternatives Considered

### `minSdk = 26` (Android 8.0 — Oreo, ~97% market coverage)

**Rejected.** AGSL `RuntimeShader` is not available below API 33. At API 26, R4 (the filter system)
cannot be implemented as specified in the PRD. This alternative requires either removing R4 or
implementing a software-only bitmap filter — both contradict the product vision and the R4 P0
requirement. The market coverage gain (~28 additional percentage points) is not worth the product
compromise, particularly given Party A's premium-user target audience.

### `minSdk = 29` (Android 10 — ~92% coverage)

**Rejected.** Same reasoning as API 26. AGSL is not available before API 33. No intermediate floor
is architecturally coherent given the AGSL dependency.

### `minSdk = 34` (Android 14)

**Rejected.** `PixelCopy` and AGSL both work correctly at API 33. Raising the floor to 34 would
eliminate a meaningful segment of Android 13 devices (which are among the most common premium
Android devices from 2022–2023 — Pixel 7, Galaxy S23 series, etc.) without corresponding
technical benefit. API 33 is the correct floor.

### Cross-platform: KMP + Compose Multiplatform

**Rejected at v1.0.** Party A confirmed Android-only at Stage 0. KMP adds toolchain complexity,
longer build times, and requires iOS-specific testing infrastructure — none of which are warranted
for a confirmed single-platform delivery. If iOS is added post-v1.0, KMP re-entry at Stage 0 is the
correct path.

### Cross-platform: Flutter

**Rejected.** Flutter's integration with Mapbox Standard SDK (native Android compositing path)
requires a platform channel bridge that would add latency to the AGSL `RenderEffect` compositing
loop. The R4 filter-switch latency requirement (≤100ms, PRD §4.4) cannot be reliably guaranteed
via a Flutter PlatformView wrapper. Native Kotlin/Compose is the only correct path for R4.

---

## Consequences

### Positive

- Full native AGSL `RuntimeShader` performance — R4 filter switch ≤100ms is achievable
- `PixelCopy` + AGSL composite capture behavior is well-defined and tested at API 33+
- Modern Kotlin 2.0.x K2 compiler provides fastest incremental builds for the Compose-heavy UI
- `targetSdk = 37` ensures Play Store compliance, edge-to-edge enforcement, and coverage of all API 35–37 behavioral changes
- Clean, single-platform codebase — no cross-platform abstraction overhead
- Mapbox Maps SDK `v11.24.3` has API 33 as its recommended minimum for all 3D features

### Negative / Trade-offs

- **Market exclusion:** ~32% of active Android devices (as of 2026) run below API 33 and cannot
  install MAPAPER. Party A's premium-user target audience partially mitigates this, but it is a
  real exclusion.
- **No graceful degradation path:** If Party A wishes to expand to API 26–32 devices post-v1.0, a
  significant architecture revision is required (not an incremental delta). This should be
  communicated clearly to Party A at the CEO gate.
- **Edge-to-edge enforcement at `targetSdk = 37`:** The UI implementation (Stage 5) must correctly
  handle `WindowInsetsCompat` for the filter strip, FAB stack, and attribution chip. Failure to do
  so produces visual regression on Android 15+ devices. This is a Stage 5 implementation
  responsibility.

---

## Implementation Notes

For Stage 5 Android Lead:

1. **`build.gradle.kts` (app module):**

   ```kotlin
   android {
       namespace = "io.dev.mapaper"
       compileSdk = 37
       defaultConfig {
           applicationId = "io.dev.mapaper"
           minSdk = 33
           targetSdk = 37
           // versionCode and versionName set at Stage 9/10
       }
       kotlinOptions { jvmTarget = "17" }
       kotlin { jvmToolchain(17) }
   }
   ```

2. **AGSL runtime guard (defensive):** Although `minSdk = 33` guarantees AGSL availability, the
   Android Lead should still wrap `RuntimeShader` construction in a try-catch at the shader
   compilation site and fall back to `Original` on any `RuntimeException` — PRD §4.4 AC #5.

3. **Edge-to-edge handling:** Apply `WindowCompat.setDecorFitsSystemWindows(window, false)` in
   `MainActivity.onCreate()`. Use `Modifier.windowInsetsPadding()` on the filter strip and FAB
   stack composables to avoid overlap with system bars.

4. **Compose BOM:** Pin to the latest stable BOM available at Stage 5 start. Use
   `platform("androidx.compose:compose-bom:<version>")` for all Compose dependencies. Do not mix
   BOM-managed and manually-versioned Compose artifacts.

5. **Mapbox SDK init:** Mapbox Maps SDK initializes via `MapboxOptions.load(context, token)` in
   `Application.onCreate()` (or via Hilt `ApplicationComponent`). Token sourced exclusively from
   `BuildConfig.MAPBOX_ACCESS_TOKEN` (SR-003).

---

## Immutability Note

This ADR is locked on CEO gate approval at Stage 3. Any change to the decisions herein after CEO
approval requires a new ADR and a full Stage 3 re-entry (Technology Decision Lock — pipeline rule
§9 Rule 5).

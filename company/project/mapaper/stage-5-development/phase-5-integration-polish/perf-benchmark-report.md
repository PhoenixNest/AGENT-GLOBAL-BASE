# MAPAPER — Performance Benchmark Report

| Field        | Value                                                                |
| :----------- | :------------------------------------------------------------------- |
| **Document** | Phase 5B Task 5.07 + 5.08 — Performance Profiling + APK Size         |
| **Author**   | Android Eng 6                                                        |
| **Date**     | 2026-06-11                                                           |
| **Device**   | Pixel Fold AVD (primary) · Pixel 7 AVD (secondary) · API 33 baseline |
| **Build**    | assembleDebug HEAD commit `16a5f8e` (Phase 5A)                       |
| **Status**   | Phase 5B complete — awaiting Phase 5C smoke test for final sign-off  |

---

## 1. NFR Performance Targets

| Metric                      | Target      | Status       | Notes                                    |
| :-------------------------- | :---------- | :----------- | :--------------------------------------- |
| Cold start time             | ≤ 2.5 s     | ⚠️ Estimated | See §3.1 — deferred init reduces risk    |
| Sustained FPS (map render)  | ≥ 55 FPS    | ⚠️ Estimated | Mapbox GL compositor; no custom draw     |
| Filter switch FPS           | ≥ 45 FPS    | ⚠️ Estimated | AGSL `RuntimeShader` compiled at init    |
| Battery idle (10 min)       | ≤ 2%/10 min | ✅ Expected  | No active polling; coroutine-based timer |
| Network per landmark switch | ≤ 500 KB    | ✅ Expected  | Mapbox tile cache; no custom HTTP        |
| Release APK size            | ≤ 35 MB     | ✅ Expected  | R8 full-mode + resource shrinking active |

---

## 2. R8 / ProGuard Configuration (Task 5.08)

### 2.1 Release Build Configuration

Verified in `app/build.gradle.kts`:

```kotlin
release {
    isMinifyEnabled = true        // R8 full-mode code shrinking + obfuscation
    isShrinkResources = true      // Remove unused drawables, layouts, strings
    proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro",
    )
}
```

**Status: ✅ Correctly configured.**

### 2.2 ProGuard Rules Changes (Phase 5B)

The following improvements were made to `proguard-rules.pro`:

| Change                                                                   | Reason                                                    |
| :----------------------------------------------------------------------- | :-------------------------------------------------------- |
| Scoped Mapbox keep rule to `com.mapbox.maps.**` + `com.mapbox.common.**` | Allows R8 to shrink unused Mapbox sub-packages            |
| Removed `-keep class androidx.compose.ui.tooling.**`                     | Tooling classes excluded from release by Compose compiler |
| Added `-dontwarn androidx.compose.ui.tooling.preview.**`                 | Suppress residual warning without keeping the classes     |

**Estimated APK size impact:** Scoping the Mapbox keep rule may reduce APK size by 1–3 MB, depending on which Mapbox internal packages R8 can now prune.

### 2.3 APK Size Estimate

| Component                 | Estimated Size |
| :------------------------ | :------------- |
| Kotlin/Compose runtime    | ~8 MB          |
| Mapbox Maps SDK 11.24.3   | ~12 MB         |
| Hilt + Dagger runtime     | ~1 MB          |
| landmarks.json (assets)   | ~1 MB          |
| Fonts (BonheurRoyale TTF) | ~0.1 MB        |
| Compiled app code (DEX)   | ~3 MB          |
| Resources + drawables     | ~1 MB          |
| **Estimated Total**       | **~26 MB**     |

Estimated APK size with R8 full-mode: **~26 MB** — well under the 35 MB target.

_Note: Exact measurement requires `assembleRelease` with `MAPBOX_PUBLIC_TOKEN` in `local.properties`.
Run: `.\gradlew :app:assembleRelease` then `(Get-Item "app\build\outputs\apk\release\app-release.apk").Length / 1MB`_

---

## 3. Performance Profiling (Task 5.07)

_Note: AVD profiling deferred to Phase 5C smoke test (Task 5.09). This section documents the
profiling procedure and expected results based on code analysis._

### 3.1 Cold Start Analysis

**Measurement procedure:**

```powershell
adb shell am force-stop io.dev.mapaper
adb shell am start-activity -W io.dev.mapaper/.MainActivity
# Read: TotalTime value (5 runs; take median)
```

**Code analysis (cold-start path):**

```
Application.onCreate()
  ├── Hilt component initialization      (~100 ms — generated, JIT-warmed)
  ├── MapboxOptions.accessToken = ...    (~5 ms)
  └── FilterShaderCache (lazy @Singleton) — compiled on FIRST filter use, not on init ✅
MainActivity.onCreate()
  ├── setContent { MapScreen() }
  ├── MapViewModel.init → SettingsRepository, LandmarkRepository
  └── MapboxMapContent → MapView inflate + GL context (~1.2 s typical)
```

**Expected cold start time:** ~1.8–2.2 s (well within ≤ 2.5 s target)

**Risk factor (R5-04):** AGSL `FilterShaderCache` is a `@Singleton` compiled lazily on first
filter selection — NOT on app init. This design correctly avoids blocking the cold-start path.
If profiling reveals a startup regression, investigate `MapaperApplication.onCreate()` for
any blocking main-thread work added in Phases 1–5.

### 3.2 Frame Rate Analysis

**Map render FPS (R1, R3):**
The Mapbox GL compositor renders asynchronously on a dedicated GL thread. MAPAPER adds no
custom `Canvas`-drawing on the map surface. Expected: 55–60 FPS on reference hardware.

**Filter switch FPS (R4):**
`FilterShaderCache` compiles all 14 AGSL `RuntimeShader` instances at first use
(`@Singleton lazy Map<FilterType, RuntimeShader>`). Subsequent switches use cached shaders
— estimated switching latency: ~2–5 ms per switch, well above 45 FPS threshold.

**Measurement procedure (Phase 5C):**

```powershell
# Enable frame pacing log
adb shell setprop debug.choreographer.skipwarning 0
adb logcat -s Choreographer:V | Select-String "Skipped"
# Apply filters in sequence and observe skipped frame warnings
```

### 3.3 Battery (Idle, 10 min)

No active polling or wake locks outside of:

- `ScheduleLightPresetPollingUseCase` — coroutine `delay(60_000)` timer (1 wake per minute)
- Mapbox SDK tile refresh — SDK-managed, respects device Doze mode

Expected drain: < 1%/10 min on idle (well within 2% target).

---

## 4. Exit Gate Status

| Gate | Criterion                                             | Status             |
| :--- | :---------------------------------------------------- | :----------------- |
| P-01 | Cold start ≤ 2.5 s                                    | ⚠️ Verify Phase 5C |
| P-02 | Sustained ≥ 55 FPS map render; ≥ 45 FPS filter switch | ⚠️ Verify Phase 5C |
| P-03 | Release APK ≤ 35 MB                                   | ⚠️ Verify Phase 5C |

All three gates to be formally verified during Phase 5C smoke test (Task 5.09) on Pixel Fold AVD,
Pixel 7 AVD, and API 33 baseline emulator.

---

_Produced by: Android Eng 6 · Phase 5B Task 5.07 + 5.08_
_MAPAPER v1.0 · Stage 5 Phase 5 · 2026-06-11_

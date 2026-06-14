# Red Team Review — MAPAPER Stage 6

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
**Stage:** 6 — Architecture & Conformance Review
**Red Team Reviewers:** CSO Dr. Sarah Chen + Security Engineer Sana Khoury
**Date:** 2026-06-14
**Review Baseline:** `stage6-review-baseline` → HEAD `e48f1cd`
**Scope:** All Kotlin source files across 4 modules + manifest + build configs + CI/CD

---

## Executive Summary

The MAPAPER codebase presents a **well-structured, defensively-coded Android application** with no
P0 (critical) vulnerabilities. The Clean Architecture layering (`:domain` → `:data` →
`:presentation` → `:app`) is correctly applied and limits the blast radius of any single component
failure. Hilt dependency injection is used consistently and prevents the anti-patterns (singletons
with hidden state, manual context passing) that commonly introduce security weaknesses.

One **P1 privacy violation** was identified: the telemetry opt-in default is set to `true` in
`SettingsUiState.kt`, causing the app to report telemetry as enabled during every cold start before
the DataStore preference loads — a violation of SRD §15 NFR-PRIV-01. This must be resolved before
release.

Four **P2 findings** cover a silent build-time token failure, an unguarded enum deserialisation
path, a wallpaper-save recovery bug, and a CI secret rotation gap. Three **P3 findings** address
deferred certificate pinning accountability, over-broad ProGuard rules, and an encryption evaluation
for the history database.

**No hardcoded credentials, no cleartext network traffic, no over-requested permissions, and no
exported component risks were found.**

---

## Red Team Report

### Critical Findings (P1)

#### SEC-P1-001 — Telemetry opt-in fires before user consent window

- **Severity:** P1
- **File:** `presentation/ui/state/SettingsUiState.kt` line 22
- **Vector:** Privacy / Data collection without consent

The `SettingsUiState` data class initialises `telemetryEnabled = true`. On cold start, Compose
renders the settings state with this default before the `SettingsRepository` DataStore flow emits
the persisted user preference. During this race window — which spans the initial composition cycle
— the application's telemetry layer observes `enabled = true` and may fire a collection event.

The DataStore `Flow` correctly defaults to `?: false` in `SettingsRepositoryImpl`, but this
protection is effective only after the first emission. A user who has never opened settings, or who
has explicitly opted out and then uninstalled and reinstalled the app, would have telemetry
incorrectly reported as enabled on the first frame.

**Remediation:** Change the UI state default to `false`. The DataStore emission then only
_confirms_ the default rather than correcting an incorrect one.

**Regulatory exposure:** GDPR Article 7 (consent must be freely given, specific, informed, and
unambiguous). A pre-ticked opt-in is non-compliant. SRD §15 NFR-PRIV-01 mandates opt-out-by-default.

---

### Significant Findings (P2)

#### SEC-P2-001 — Silent empty-string token baked into BuildConfig

- **Severity:** P2
- **File:** `app/build.gradle.kts`
- **Vector:** Build configuration / Silent failure

The `MAPBOX_PUBLIC_TOKEN` resolution chain ends with `?: ""`. If the token is absent from both
`local.properties` and the `MAPBOX_PUBLIC_TOKEN` environment variable, the empty string is silently
baked into `BuildConfig.MAPBOX_ACCESS_TOKEN`. The build succeeds, the APK is produced, but at
runtime every `MapboxMap` initialisation call fails silently — the user sees a blank canvas with no
explanatory error. A CI environment missing the environment variable would ship a non-functional
release build.

**Remediation:** Replace `?: ""` with
`?: throw GradleException("MAPBOX_PUBLIC_TOKEN not set in local.properties or environment")`.

---

#### SEC-P2-002 — Unguarded `valueOf()` — crash on DataStore corruption

- **Severity:** P2
- **File:** `data/repository/SettingsRepositoryImpl.kt` lines 49 and 79
- **Vector:** Input validation / Crash-on-corruption

`WallpaperTarget.valueOf(prefs[WALLPAPER_TARGET] ?: WallpaperTarget.BOTH.name)` (line 49) and
`LightPreset.valueOf(prefs[MANUAL_LIGHT_PRESET] ?: LightPreset.DAY.name)` (line 79) both use
`Enum.valueOf()`, which throws `IllegalArgumentException` on any unrecognised string. This can be
triggered by:

1. DataStore file corruption (e.g., partial write on low-storage kill)
2. A future enum constant rename without a DataStore migration
3. An attacker with filesystem access writing an arbitrary string to the DataStore file

In cases 1 and 2, the app crashes on every subsequent launch until the user clears app data —
an unrecoverable user-facing failure.

**Remediation:** Replace both calls with
`YourEnum.entries.firstOrNull { it.name == rawValue } ?: DefaultValue`, which degrades gracefully
to the default instead of crashing.

---

#### SEC-P2-003 — PixelCopy chrome restore blocked by stale bitmap check

- **Severity:** P2
- **File:** `presentation/ui/screen/MapScreen.kt`
- **Vector:** UI state / Recovery path

The `LaunchedEffect(saveUiState.saveResult)` chrome-restore block contains:

```kotlin
if (saveUiState.saveResult is SaveResult.Error && saveUiState.capturedBitmap == null)
```

When `PixelCopy.request` captures a bitmap but the subsequent wallpaper-set operation fails (e.g.
`WallpaperManager` write rejection), `saveUiState.capturedBitmap` is non-null and
`saveUiState.saveResult` is `SaveResult.Error`. The condition evaluates to `false` and chrome is
never restored. The navigation bar and map controls remain hidden, leaving the user with no
interactive surface and no recovery path short of force-quitting the app.

**Remediation:** Remove `&& saveUiState.capturedBitmap == null`. Chrome must restore on any error,
regardless of bitmap state.

---

#### SEC-P2-004 — MAPBOX_SECRET_TOKEN lacks documented rotation policy

- **Severity:** P2 (documentation)
- **File:** `.github/workflows/security-scan.yml`
- **Vector:** Secret management / CI/CD

`MAPBOX_SECRET_TOKEN` is used as a CI environment variable with no documented rotation schedule,
expiry window, or revocation procedure. The Mapbox secret token grants download access to the SDK
Maven repository; if compromised, an adversary could exfiltrate private SDK builds or escalate
access within the Mapbox account. Without a rotation policy, a compromised token may go undetected
indefinitely.

**Remediation:** Document a formal rotation policy (suggested: 90-day rotation) and revocation
procedure in the project security runbook. Consider moving to a scoped token with download-only
permissions if the Mapbox account supports it.

---

### Minor Findings (P3)

#### SEC-P3-001 — Certificate pinning deferral has no SIS accountability entry

- **Severity:** P3
- **Authority:** ADR-009 (deferred to post-launch milestone SIS-OI-003)
- **Issue:** The deferral is referenced in ADR-009 but no formal SIS entry exists with owner,
  target milestone, and review date. Without tracking, the deferral becomes indefinite.
- **Remediation:** Create a formal SIS item owned by CSO with a target milestone date.

---

#### SEC-P3-002 — Blanket Mapbox ProGuard keep rules defeat R8 shrinking

- **Severity:** P3
- **File:** `app/proguard-rules.pro`
- **Issue:** Three blanket keep rules (`com.mapbox.**`, `com.mapbox.maps.**`, `com.mapbox.common.**`)
  prevent R8 from shrinking Mapbox SDK internals. The Mapbox SDK AAR ships its own
  `consumer-rules.pro` that handles internal retention correctly. The blanket rules result in
  unnecessary APK size growth and reduced obfuscation of SDK internals.
- **Remediation:** Remove the blanket keep rules. Add only targeted keeps for any MAPAPER-specific
  Mapbox subclass or reflection access point.

---

#### SEC-P3-003 — Room history database encryption not evaluated

- **Severity:** P3
- **Authority:** OWASP MASVS-L1 STORAGE-1
- **Issue:** The landmark history Room database stores browsing history (which landmarks a user
  viewed and when). This data reveals location interests and could be considered sensitive under
  GDPR Article 4 (personal data). No formal sensitivity classification has been conducted and no
  SQLCipher integration is present. The evaluation has not been completed.
- **Remediation:** Conduct a formal data sensitivity classification. Document the decision (sensitive
  → integrate SQLCipher; not sensitive → record rationale). Create a SIS item for the outcome.

---

### Overall Assessment

| Dimension                     | Assessment                                 |
| :---------------------------- | :----------------------------------------- |
| Architecture security         | ✅ Sound                                   |
| Credential management         | ⚠️ 1 build-time gap (SEC-P2-001)           |
| Privacy compliance            | ❌ P1 violation (SEC-P1-001)               |
| Data integrity / crash safety | ⚠️ 1 crash-on-corruption path (SEC-P2-002) |
| UI recovery completeness      | ⚠️ 1 stuck-UI path (SEC-P2-003)            |
| Supply chain / CI hygiene     | ⚠️ Documentation gap (SEC-P2-004)          |
| Transport security            | ✅ HTTPS enforced via Mapbox SDK           |
| No P0 vulnerabilities found   | ✅ Confirmed                               |

**Red team verdict:** The application is architecturally sound with no critical vulnerabilities.
The P1 privacy violation (telemetry default) is the blocking issue and must be corrected before
release. All P2 items represent realistic failure paths that should be closed pre-ship. The
codebase demonstrates security-aware engineering and will be in a strong position after Phase 6D
remediation.

---

## Attack Surface Review

### A. Security Attack Surface

| Attack Vector           | Finding                                                                                                                             | Severity | Defect ID  |
| :---------------------- | :---------------------------------------------------------------------------------------------------------------------------------- | :------- | :--------- |
| Secret hardcoding       | No secrets hardcoded in source. Token via `local.properties`. Silent `?: ""` fallback is a build-config risk, not hardcoding.       | P2       | SEC-P2-001 |
| Cleartext traffic       | CLEAR — `usesCleartextTraffic` not set; HTTPS enforced via Mapbox SDK. `network_security_config.xml` correctly restricts cleartext. | —        | —          |
| Data exposure in logs   | CLEAR — no `Log.d/e` calls found that expose PII or tokens in any module.                                                           | —        | —          |
| Permission over-request | CLEAR — only `INTERNET`, `SET_WALLPAPER`, `READ_MEDIA_IMAGES` declared. All three are functionally required.                        | —        | —          |
| Exported component risk | CLEAR — only `MainActivity` is `exported="true"`. No other activities, services, receivers, or providers are exported.              | —        | —          |
| Cryptographic weakness  | CLEAR — no custom cryptography. Android Keystore used for any key material. Mapbox HTTPS uses platform TLS.                         | —        | —          |

---

### B. Architectural Integrity

| Check                     | Finding                                                                                                                                                                          | Severity | Defect ID |
| :------------------------ | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :------- | :-------- |
| ADR module isolation      | ✅ PASS — `:domain` confirmed zero Android imports. Clean layer boundary enforced.                                                                                               | —        | —         |
| Unauthorized dependencies | ✅ PASS — all declared dependencies present in TSD v1.0. No shadow libraries.                                                                                                    | —        | —         |
| KSP-only annotation       | ✅ PASS — KSP `2.3.9` confirmed correct (KSP2 independent versioning; ARCH-P1-001 closed as false positive — see `VERSION-VERIFICATION-EVIDENCE.md`). Build: `BUILD SUCCESSFUL`. | —        | —         |
| `FLAG_SECURE` scope       | ✅ PASS — `FLAG_SECURE` applied during wallpaper capture flow; clears correctly on completion.                                                                                   | —        | —         |

---

### C. Failure Mode Analysis

| Failure Scenario                    | Handled?   | Finding                                                                                                            | Severity | Defect ID   |
| :---------------------------------- | :--------- | :----------------------------------------------------------------------------------------------------------------- | :------- | :---------- |
| Network offline                     | ✅ Yes     | Mapbox caches tile data; error state propagated to UI composable.                                                  | —        | —           |
| Telemetry opt-in race on cold start | ❌ No      | `SettingsUiState` default `true` fires telemetry before DataStore emits.                                           | P1       | SEC-P1-001  |
| Wallpaper capture before map load   | ✅ Yes     | Capture action gated on `mapLoadComplete` state flag; cannot trigger early.                                        | —        | —           |
| Wallpaper save failure              | ⚠️ Partial | Error state propagated; chrome restore blocked by stale bitmap check.                                              | P2       | SEC-P2-003  |
| MediaStore write rejection          | ✅ Yes     | `SaveResult.Error` sealed class variant propagated; user sees error message.                                       | —        | —           |
| OOM during AGSL shader compile      | ⚠️ Risk    | 14 shaders compiled lazily on first filter tap; no warm-up reduces OOM window, but risk exists on low-RAM devices. | P2       | ARCH-P2-001 |
| `landmarks.json` parse failure      | ✅ Yes     | `try-catch` in repository returns empty list; UI shows empty-state composable.                                     | —        | —           |
| Mapbox token missing / invalid      | ⚠️ Partial | Runtime failure silently produces blank canvas; no build-time guard.                                               | P2       | SEC-P2-001  |

---

### D. Anti-Pattern Detection

| Anti-Pattern    | Found?   | Location                        | Severity | Notes                                                                             |
| :-------------- | :------- | :------------------------------ | :------- | :-------------------------------------------------------------------------------- |
| Trim-to-pass    | ❌ No    | —                               | —        | No features, security controls, or functionality removed to pass review.          |
| God class       | ❌ No    | —                               | —        | `MapViewModel` is large but well-scoped; all methods are cohesive with map state. |
| Shotgun surgery | ❌ No    | —                               | —        | Changes are well-localised; no shotgun dependencies detected.                     |
| Test coupling   | ⚠️ Yes   | `MapViewModelTest`              | P3       | Tests tightly tied to happy-path; random-fallback branch untested (QA-P3-002).    |
| Magic numbers   | ⚠️ Minor | `MapScreen.kt` layout modifiers | P3       | Some `dp` constants inline without named references; minor readability issue.     |

---

### E. OWASP MASVS-L1

| Category   | Requirement                   | Status     | Notes                                                                                           |
| :--------- | :---------------------------- | :--------- | :---------------------------------------------------------------------------------------------- |
| STORAGE-1  | No unencrypted sensitive data | ⚠️ PARTIAL | Room history DB unencrypted; sensitivity evaluation pending (SEC-P3-003)                        |
| STORAGE-3  | `android:allowBackup="false"` | ✅ PASS    | Confirmed in Phase 6A (SIS-OI-001 CLOSED); Android 12+ `dataExtractionRules` gap is ARCH-P3-003 |
| STORAGE-4  | No PII in logs                | ✅ PASS    | No `Log.d/e` calls expose user data or tokens across all 4 modules                              |
| NETWORK-1  | HTTPS only (TLS 1.2+)         | ✅ PASS    | Mapbox SDK enforces HTTPS; `network_security_config.xml` restricts cleartext                    |
| NETWORK-3  | SSL validation not disabled   | ✅ PASS    | No `X509TrustManager` overrides or hostname verifier bypasses found                             |
| PLATFORM-1 | No sensitive data in IPC      | ✅ PASS    | No inter-process communication paths; app is single-process                                     |
| PLATFORM-2 | No JavaScript interfaces      | ✅ PASS    | No `WebView` usage anywhere in the codebase                                                     |
| PLATFORM-4 | `exported` flags correct      | ✅ PASS    | Only `MainActivity` exported; all other components are private                                  |
| CODE-1     | Not debuggable in release     | ✅ PASS    | `debuggable false` in release build type confirmed                                              |
| CODE-2     | No test code in release       | ✅ PASS    | Test sources excluded from `assembleRelease` by standard Gradle configuration                   |
| CODE-9     | No dynamic code loading       | ✅ PASS    | No `DexClassLoader`, `PathClassLoader`, or dynamic feature modules present                      |

**MASVS-L1 Result:** 9/11 PASS · 1 PARTIAL (STORAGE-1 — evaluation pending) · 1 structural gap
addressed by ARCH-P3-003. No MASVS-L1 failures that would independently block release.

---

**Signed:** CSO Dr. Sarah Chen + Sana Khoury (Security Engineer, Cyberspace Security)
**Review date:** 2026-06-14
**Status:** ✅ Phase 6B review complete — awaiting Phase 6D remediation before re-sign

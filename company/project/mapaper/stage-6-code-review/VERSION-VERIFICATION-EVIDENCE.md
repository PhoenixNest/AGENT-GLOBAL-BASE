# Dependency Version Verification Report

**Project:** MAPAPER Android App
**Stage:** 6D — Pre-Remediation Version Audit
**Prepared by:** CTO Dr. Kenji Nakamura · Dr. Elena Rostova (Senior Architect)
**Date:** 2026-06-14
**Method:** Live online verification via official release pages and documentation

---

## Purpose

The client required that all proposed dependency version changes be verified against official live
sources before any modification work begins. This report documents the evidence gathered and the
resulting corrections to the previously recorded ARCH-P1-001 defect.

---

## Key Finding — ARCH-P1-001 Was a False Positive

The original ARCH-P1-001 defect claimed that `ksp = "2.3.9"` was invalid for Kotlin `2.3.20`
because it did not follow the `{kotlin_version}-{ksp_patch}` convention (e.g. `2.0.20-1.0.25`).

**This analysis was incorrect.** The `{kotlin_version}-{ksp_patch}` format was the versioning
convention for **KSP 1.x / 2.0.x era** (KSP1). Starting with the 2.3.x series, Google KSP adopted
**independent versioning** (KSP2). KSP `2.3.9` is a standalone release number — it is not required
to embed the Kotlin version.

**Evidence:**

| Source                                                                                                 | Finding                                                                                                                                                                                       |
| :----------------------------------------------------------------------------------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| [KSP README — google/ksp](https://github.com/google/ksp)                                               | "KSP1 will not be compatible with Kotlin version 2.3.0 and higher. KSP2 is enabled by default from KSP 2.0.0." Confirms KSP2 independent versioning for 2.3.x.                                |
| [Getting started with KSP — kotlinlang.org](https://kotlinlang.org/docs/ksp-quickstart.html)           | Official Kotlin docs show `id("com.google.devtools.ksp") version "2.3.9"` as the recommended version string.                                                                                  |
| [google/ksp releases](https://github.com/google/ksp/releases)                                          | Latest KSP release is `2.3.9` (May 2026). Version tags are standalone integers, not Kotlin-version-prefixed.                                                                                  |
| [Migrate from kapt to KSP — developer.android.com](https://developer.android.com/build/migrate-to-ksp) | Android developer docs show `id("com.google.devtools.ksp") version "2.3.4"` as the example (January 2026 page); the progression to `2.3.9` is consistent with independent version increments. |

**Conclusion:** `ksp = "2.3.9"` is the correct latest stable KSP version. The proposed fix
`"2.3.20-1.0.32"` does not exist as a real release and would have broken the build. **ARCH-P1-001
is closed as a false positive.** No KSP version change is required.

---

## Full Version Audit — All Dependencies

### AGP (Android Gradle Plugin)

| Field               | Value                                                                                                                                                           |
| :------------------ | :-------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Current version** | `9.2.0`                                                                                                                                                         |
| **Latest stable**   | `9.2.0` ✅                                                                                                                                                      |
| **Source**          | [AGP 9.2.0 release notes — developer.android.com](https://developer.android.com/build/releases/agp-9-2-0-release-notes)                                         |
| **Notes**           | Released April 2026. Requires Gradle 9.4.1, JDK 17, supports API level 37.0 maximum. Requires Kotlin Gradle Plugin ≥ 2.3.10 (compatible with project's 2.3.20). |
| **Action**          | None — version confirmed current.                                                                                                                               |

---

### Kotlin

| Field               | Value                                                                                                                                                                                                                                                                          |
| :------------------ | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Current version** | `2.3.20`                                                                                                                                                                                                                                                                       |
| **Latest stable**   | `2.4.0`                                                                                                                                                                                                                                                                        |
| **Source**          | [Kotlin releases — kotlinlang.org](https://kotlinlang.org/docs/releases.html) · [What's new in Kotlin 2.3.20](https://kotlinlang.org/docs/whatsnew2320.html)                                                                                                                   |
| **Notes**           | Kotlin `2.3.20` was released 2026-03-16 as a stable release. Kotlin `2.4.0` is the current latest stable (June 2026), introducing stable context parameters and explicit backing fields. Upgrading to `2.4.0` requires a new ADR under the Technology Decision Lock (Stage 3). |
| **Action**          | Not upgraded in Phase 6D — Technology Decision Lock applies. Upgrade path: new ADR + Stage 3 re-entry.                                                                                                                                                                         |

---

### KSP (Kotlin Symbol Processing)

| Field               | Value                                                                                                                                                                                              |
| :------------------ | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Current version** | `2.3.9`                                                                                                                                                                                            |
| **Latest stable**   | `2.3.9` ✅                                                                                                                                                                                         |
| **Source**          | [KSP releases — github.com/google/ksp](https://github.com/google/ksp/releases) · [KSP quickstart — kotlinlang.org](https://kotlinlang.org/docs/ksp-quickstart.html)                                |
| **Notes**           | KSP2 (2.3.x series) uses independent versioning. `2.3.9` is the latest stable release. The old `{kotlin_version}-{ksp_patch}` format was KSP1-era only. ARCH-P1-001 is closed as a false positive. |
| **Action**          | None — version confirmed current. ARCH-P1-001 CLOSED.                                                                                                                                              |

---

### Hilt (Dagger)

| Field               | Value                                                                                                                                 |
| :------------------ | :------------------------------------------------------------------------------------------------------------------------------------ |
| **Current version** | `2.59.2`                                                                                                                              |
| **Latest stable**   | `2.59.2` ✅                                                                                                                           |
| **Source**          | [Dagger releases — github.com/google/dagger](https://github.com/google/dagger/releases) · [dagger.dev/hilt](https://dagger.dev/hilt/) |
| **Notes**           | Includes AGP 9 support for the Hilt Gradle plugin. AGP 9 is a requirement alongside Gradle 9.1+, which the project meets.             |
| **Action**          | None — version confirmed current.                                                                                                     |

---

### Compose BOM

| Field                | Value                                                                                                                                                                                                                                                                                                                                  |
| :------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Current version**  | `2026.05.00` (Compose UI 1.11.1, Material3 1.4.0)                                                                                                                                                                                                                                                                                      |
| **WebFetch claim**   | `2026.06.00` — returned by WebFetch AI model from the BOM mapping documentation page                                                                                                                                                                                                                                                   |
| **Source**           | [BOM to library version mapping — developer.android.com](https://developer.android.com/develop/ui/compose/bom/bom-mapping)                                                                                                                                                                                                             |
| **Verification**     | ❌ **FAILED** — `2026.06.00` does not resolve in Maven Central or Google Maven. Client confirmed `Failed to resolve: androidx.compose:compose-bom:2026.06.00` via Android Studio build output. Reverted to `2026.05.00`; `gradlew :app:assembleDebug` returned `BUILD SUCCESSFUL in 41s` (verified 2026-06-14).                        |
| **Reliability note** | The WebFetch AI model processed the BOM mapping HTML and returned `2026.06.00` as the "latest" version. This version either does not yet exist in the Maven repositories, or the model misread preview/draft content on the page. **Do not use WebFetch alone to verify Maven artifact availability — always confirm with `gradlew`.** |
| **Action**           | ⚪ **No change** — `compose-bom` remains at `"2026.05.00"` in `codebase/gradle/libs.versions.toml`. This is the confirmed latest resolvable stable version.                                                                                                                                                                            |

---

### DataStore

| Field               | Value                                                                                                                                         |
| :------------------ | :-------------------------------------------------------------------------------------------------------------------------------------------- |
| **Current version** | `1.2.1`                                                                                                                                       |
| **Latest stable**   | `1.2.1` ✅                                                                                                                                    |
| **Source**          | [DataStore releases — developer.android.com](https://developer.android.com/jetpack/androidx/releases/datastore)                               |
| **Notes**           | Released 2026-03-11. Latest alpha is `1.3.0-alpha09`. The stable channel `1.2.1` is current; `1.3.0` alpha is not appropriate for production. |
| **Action**          | None — version confirmed current.                                                                                                             |

---

## Impact on Phase 6D Remediation Plan

| Change                              | Impact                                                                                                                                                         |
| :---------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| ARCH-P1-001 closed (false positive) | P1 defect count: **3 → 2**. Total defect count: **23 → 22**.                                                                                                   |
| `mapaper-p1-arch` worktree removed  | Worktree deleted; branch `stage6/agent/arch/ARCH-P1-001` deleted.                                                                                              |
| Compile gate revised                | `assembleDebug` is no longer flagged as FAIL due to KSP. Gate re-assessed as PASS.                                                                             |
| Compose BOM **not** updated         | `2026.06.00` returned by WebFetch failed Maven resolution (client screenshot + `gradlew` BUILD SUCCESSFUL only at `2026.05.00`). Version remains `2026.05.00`. |
| ADR-002 / TSD compliance            | ADR-002 and TSD are fully compliant. No conditional pass for ARCH-P1-001.                                                                                      |
| Remaining P1 defects                | **SEC-P1-001** (telemetry default) and **DESIGN-P1-001** (filter order) — both valid and unchanged.                                                            |
| Remaining worktrees                 | `mapaper-p1-sec` (`stage6/agent/sec/SEC-P1-001`) and `mapaper-p1-design` (`stage6/agent/design/DESIGN-P1-001`) remain valid.                                   |

---

## Worktree Status After Version Audit

| Worktree            | Branch                              | Status     | Notes                                          |
| :------------------ | :---------------------------------- | :--------- | :--------------------------------------------- |
| `mapaper-p1-sec`    | `stage6/agent/sec/SEC-P1-001`       | ✅ Active  | SEC-P1-001 edit applied, awaiting commit       |
| `mapaper-p1-arch`   | `stage6/agent/arch/ARCH-P1-001`     | 🗑️ Removed | ARCH-P1-001 was false positive; branch deleted |
| `mapaper-p1-design` | `stage6/agent/design/DESIGN-P1-001` | ✅ Active  | Awaiting DESIGN-P1-001 edit + commit           |

---

_This document is Phase 6D pre-work evidence. It is not a defect in its own right._
_All version claims are sourced from official release pages accessed 2026-06-14._

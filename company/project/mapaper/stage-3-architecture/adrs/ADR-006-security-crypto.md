# ADR-006 — Security: Cryptography and Build Secrets

| Field       | Value                                                               |
| :---------- | :------------------------------------------------------------------ |
| **ID**      | ADR-006                                                             |
| **Status**  | Accepted — Stage 3 · CEO Gate Approved · Technology Decision Locked |
| **Authors** | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta                        |
| **Date**    | 2026-06-05                                                          |
| **Project** | MAPAPER (`io.dev.mapaper`)                                          |

## Context

MAPAPER's security context is intentionally minimal: no user accounts, no PII, no payment data,
no backend API calls authored by the app at v1.0. The sole security-relevant secret is the **Mapbox
Access Token** — a build-time credential that authenticates the app to the Mapbox tile service.

The SRD defines the following binding requirements that this ADR translates into Stage 3 architectural
decisions:

- **SR-001:** Mapbox token must never appear in plaintext in any git-tracked file.
- **SR-002:** Token stored in `local.properties` on developer machines only.
- **SR-003:** Token injected via `BuildConfig.MAPBOX_ACCESS_TOKEN` at build time — no runtime fetch.
- **SR-004:** Token URL-restricted to `android:io.dev.mapaper` at the Mapbox dashboard by Party A.
- **SR-007:** Token-handling runbook delivered before Stage 5.
- **SR-008:** R8 full-mode obfuscation in all release builds.

OWASP MASVS-CRYPTO assessment at Stage 0 returned green: the app generates no cryptographic key
material, implements no custom ciphers, and relies entirely on the Android platform and Mapbox SDK
for cryptographic operations (TLS). This ADR confirms and locks those assessments.

## Decision

1. **No application-generated cryptographic key material at v1.0.** Android Keystore is not used.
   There are no app-generated keys, no application-level encryption, and no custom cipher
   implementations in MAPAPER v1.0.

2. **Mapbox Access Token injection exclusively via Gradle `buildConfigField`.** The token is read
   from `local.properties` (developer machine) or a CI environment variable (pipeline). The token
   is injected into `BuildConfig.MAPBOX_ACCESS_TOKEN` at Gradle build time and used only to
   initialize the Mapbox SDK.

3. **R8 full-mode obfuscation is mandatory in release builds.** `minifyEnabled = true` and
   `shrinkResources = true` are the baseline tamper-resistance controls per SRD §11.3 (MASVS-RESILIENCE
   Accepted-L1).

4. **Pre-commit hook blocks any `pk.eyJ…` or `sk.eyJ…` token pattern in staged files** — P0
   enforcement per SR-001.

## Rationale

### Android Keystore: Not Required at v1.0

The Android Keystore system exists to protect app-generated cryptographic key material that must
survive app uninstallation, resist extraction from rooted devices, and support hardware-backed
key attestation. MAPAPER v1.0 has no use case that requires any of these properties:

- No auth tokens to protect.
- No client-signed requests to generate.
- No DRM-protected content to decrypt.
- No IAP receipts to verify.

The sole secret — the Mapbox Access Token — is a build-time constant injected via `BuildConfig`.
It does not benefit from Keystore protection because it is static, non-rotatable at runtime, and
already protected by URL restriction at the Mapbox console (Party A's control). Implementing
Keystore for this use case would be engineering complexity without commensurate risk reduction.

**Future trigger:** Android Keystore becomes mandatory before any v1.1+ release introducing auth
tokens, client-signed requests, or IAP.

### BuildConfig Injection: The Correct Pattern

The `buildConfigField` injection pattern ensures:

1. The token is never in plaintext in any source-controlled file (SR-001, SR-002).
2. The token is embedded into the compiled APK via R8 — not stored in a readable resource file.
3. The injection path is identical for development (`local.properties`) and CI
   (environment variable) — no code-path differences between build environments.
4. Token rotation requires only updating `local.properties` or the CI secret — zero source
   code changes (Q-TOKEN-1).

### R8 Obfuscation: Baseline MASVS-RESILIENCE Control

For a free wallpaper app with no payment gate, no user accounts, and no PII, R8 obfuscation
provides the appropriate level of tamper resistance. Root detection, Play Integrity, and RASP add
engineering cost and APK weight without commensurate risk reduction at this threat profile (SRD §11.3).

The decision is explicitly risk-accepted and documented — not an oversight. CSO Dr. Sarah Chen
will re-confirm this posture at Stage 6 sign-off.

## Alternatives Considered

| Alternative                              | Assessment                                                                               | Verdict     |
| :--------------------------------------- | :--------------------------------------------------------------------------------------- | :---------- |
| Android Keystore for token storage       | Token is build-time constant; Keystore adds complexity with no benefit for this use case | ❌ Rejected |
| Play Integrity API                       | No payment gate, no DRM, no user accounts — risk accepted per SRD §7                     | ❌ Rejected |
| Root detection / RASP                    | Free app, no PII, no payment — risk accepted per SRD §11.3; baseline R8 is sufficient    | ❌ Rejected |
| Network-fetched token                    | SR-003 prohibits this; requires secure backend; out of scope at v1.0                     | ❌ Rejected |
| Token hardcoded in source                | SR-001 prohibits this; pre-commit hook is enforcement                                    | ❌ Rejected |
| EncryptedSharedPreferences for DataStore | All stored data is non-PII; encryption overhead without commensurate security benefit    | ❌ Rejected |

## Consequences

### Positive

- Minimal crypto surface = minimal crypto attack surface.
- `BuildConfig` injection is the standard Android pattern; well-understood by Android engineers.
- R8 obfuscation is already required by best practice; this ADR makes it explicit and testable.
- Pre-commit hook provides automated enforcement of the most critical security control (token
  leakage prevention).

### Negative / Trade-offs

- R8 obfuscation requires Mapbox SDK ProGuard keep rules. These rules must be verified against
  the SDK v11.24.3 documentation at Stage 5 (the Mapbox SDK ships its own consumer ProGuard rules
  in most versions, but Android Lead must confirm).
- `local.properties` is excluded from git, which means onboarding new developers requires manual
  token setup. The token-handling runbook (SR-007) mitigates this.
- The Mapbox Access Token is visible in the decompiled APK (as a string constant) despite R8
  obfuscation. URL restriction at the Mapbox console (SR-004, Party A's control) is the
  mitigation — not obfuscation.

## Implementation Notes

### `local.properties` Protocol

```properties
# local.properties — NEVER commit this file
MAPBOX_ACCESS_TOKEN=pk.eyJ1IjoiPARTY_A_TOKEN...
MAPBOX_DOWNLOADS_TOKEN=sk.eyJ1IjoiPARTY_A_DOWNLOADS_TOKEN...
```

`.gitignore` must contain:

```
local.properties
```

Android Lead confirms this is already the default for new Android Studio projects.

### Gradle `build.gradle.kts` Injection

```kotlin
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    // ...
}

val localProperties = Properties().also { props ->
    val file = rootProject.file("local.properties")
    if (file.exists()) props.load(file.inputStream())
}

android {
    // ...
    buildFeatures { buildConfig = true }

    defaultConfig {
        // ...
        buildConfigField(
            "String", "MAPBOX_ACCESS_TOKEN",
            "\"${localProperties["MAPBOX_ACCESS_TOKEN"] ?: System.getenv("MAPBOX_ACCESS_TOKEN") ?: ""}\""
        )
    }
}
```

The `MAPBOX_DOWNLOADS_TOKEN` is used in the `settings.gradle.kts` Maven repository credentials
block and is never injected into `BuildConfig` (it is a download-only credential, not bundled):

```kotlin
// settings.gradle.kts
val downloadsToken = localProperties["MAPBOX_DOWNLOADS_TOKEN"]?.toString()
    ?: System.getenv("MAPBOX_DOWNLOADS_TOKEN") ?: ""

maven {
    url = uri("https://api.mapbox.com/downloads/v2/releases/maven")
    authentication { create<BasicAuthentication>("basic") }
    credentials { username = "mapbox"; password = downloadsToken }
}
```

### SDK Initialization

```kotlin
// MAPAPERApplication.kt
@HiltAndroidApp
class MAPAPERApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        MapboxOptions.accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN
    }
}
```

### Pre-Commit Hook

The hook script (`.git/hooks/pre-commit`) blocks commits containing Mapbox token patterns:

```bash
#!/bin/sh
# Check for Mapbox token patterns in staged files
if git diff --cached --name-only | xargs grep -l "pk\.eyJ\|sk\.eyJ\|MAPBOX_ACCESS_TOKEN=" 2>/dev/null; then
    echo "ERROR: Mapbox token detected in staged files. Remove before committing."
    echo "Use local.properties for token storage (see token-handling runbook)."
    exit 1
fi
exit 0
```

PowerShell equivalent for Windows development machines:

```powershell
# .git/hooks/pre-commit (PowerShell version)
$staged = git diff --cached --name-only
foreach ($file in $staged) {
    if (Select-String -Path $file -Pattern "pk\.eyJ|sk\.eyJ|MAPBOX_ACCESS_TOKEN=" -Quiet) {
        Write-Error "ERROR: Mapbox token detected in $file. Remove before committing."
        exit 1
    }
}
exit 0
```

The runbook (SR-007, delivered before Stage 5) documents installation of this hook and the CI
secret-scanning job configuration.

### R8 Configuration (`proguard-rules.pro`)

```proguard
# Mapbox SDK reflection entry points
-keep class com.mapbox.** { *; }
-dontwarn com.mapbox.**
-keep interface com.mapbox.** { *; }

# Kotlin serialization
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class ** {
    @kotlinx.serialization.SerialName <fields>;
}

# Hilt
-keep class dagger.hilt.** { *; }
-keep @dagger.hilt.InstallIn class * { *; }
```

**Note:** Mapbox SDK v11.24.3 may ship consumer ProGuard rules in the AAR. Android Lead must verify
at Stage 5 whether the above rules duplicate or supplement the SDK's bundled rules.

### MASVS-CRYPTO Compliance Mapping

| MASVS Control                                     | MAPAPER Status | Evidence                                            |
| :------------------------------------------------ | :------------- | :-------------------------------------------------- |
| No broken/deprecated cryptographic algorithms     | Compliant      | No app-generated crypto; Mapbox SDK uses TLS 1.2+   |
| No hardcoded keys in source                       | Compliant      | BuildConfig injection; pre-commit hook enforcement  |
| Secure random number generator (where applicable) | Compliant      | Random window uses `kotlin.random.Random.shuffle()` |
| Key management (Keystore)                         | N/A            | No app-generated key material at v1.0               |

## Immutability Note

This ADR is locked on CEO gate approval at Stage 3. Any change to the decisions herein after CEO
approval requires a new ADR and a full Stage 3 re-entry (Technology Decision Lock — pipeline rule
§9 Rule 5).

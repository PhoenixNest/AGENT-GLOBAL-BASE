# ADR-008 — Security: API Key Management

| Field       | Value                                                               |
| :---------- | :------------------------------------------------------------------ |
| **ID**      | ADR-008                                                             |
| **Status**  | Accepted — Stage 3 · CEO Gate Approved · Technology Decision Locked |
| **Authors** | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta                        |
| **Date**    | 2026-06-05                                                          |
| **Project** | MAPAPER (`io.dev.mapaper`)                                          |

## Context

MAPAPER requires two Mapbox credentials:

1. **Mapbox Access Token (`MAPBOX_ACCESS_TOKEN`)** — a public-scoped token (`pk.eyJ…`) that
   authenticates the running app to the Mapbox tile service. This token is bundled into the APK
   at build time and is technically extractable via decompilation. It is the primary Mapbox
   credential used at runtime.

2. **Mapbox Downloads Token (`MAPBOX_DOWNLOADS_TOKEN`)** — a secret-scoped token (`sk.eyJ…`)
   used exclusively by Gradle to authenticate the Mapbox Maven repository during dependency
   download. This token is a build-time-only credential; it is never bundled into the APK.

Both tokens are provided by Party A and are Party A's billing and security responsibility. The
contracted engineering team's obligation is to ensure neither token appears in source control
and that both are handled according to the SRD SR-001–SR-004 requirements.

Party A confirmed a temporary development token was used at Stage 0 (Q-LM-1 security note).
Token rotation by Party A is pending as of 2026-05-29. This must be completed before Stage 5.

## Decision

1. Both tokens are stored exclusively in `local.properties` on developer machines (not committed
   to git) and injected as CI/CD secrets in the pipeline environment.

2. `MAPBOX_ACCESS_TOKEN` is injected into `BuildConfig.MAPBOX_ACCESS_TOKEN` via
   `buildConfigField` in `build.gradle.kts`. The SDK is initialized with this value in
   `MAPAPERApplication.onCreate()`.

3. `MAPBOX_DOWNLOADS_TOKEN` is used only in `settings.gradle.kts` Maven repository credentials
   and is never written to `BuildConfig` or any source file.

4. The Gradle build reads tokens from environment variables first, then falls back to
   `local.properties`. This dual-source strategy supports both CI pipelines (env vars) and
   local development (file-based) with identical build scripts.

5. A pre-commit hook blocks any staged file containing `pk.eyJ…` or `sk.eyJ…` patterns —
   P0 enforcement per SR-001.

6. Party A configures `android:io.dev.mapaper` URL restriction on the Access Token at the
   Mapbox console (SR-004). This is Party A's responsibility; the engineering team verifies
   compliance before Stage 5 begins (CSO + Android Lead).

## Rationale

### Why Not Runtime Token Fetch

A runtime-fetched token from a backend service would require:

1. A secure backend API authenticated with separate credentials (which themselves require secure
   storage — the problem does not disappear, it regresses one level).
2. Network availability on every app launch to obtain the token.
3. Caching logic with expiry, which introduces token lifecycle complexity.

MAPAPER has no backend at v1.0 (Q-HISTORY-1). A token-vending service is explicitly out of scope.
The `BuildConfig` injection pattern is the standard Android approach and is consistent with
Mapbox's own published documentation for SDK initialization.

### Why URL Restriction Matters More Than Obfuscation

The `MAPBOX_ACCESS_TOKEN` is a static string in the compiled APK. Despite R8 obfuscation
(`minifyEnabled = true`), a determined attacker can extract it using `apktool` or `jadx`. URL
restriction at the Mapbox console (`android:io.dev.mapaper`) means an extracted token is only
valid when requests originate from the `io.dev.mapaper` package — an attacker cannot use it from
a different app or from a server. This is the appropriate mitigation for a public-facing access
token, and it is Party A's control.

R8 obfuscation makes extraction harder (raises the cost) but does not prevent it. The URL
restriction is the security guarantee.

### Two Tokens, Same Protocol

`MAPBOX_DOWNLOADS_TOKEN` never enters the APK, but it is a secret-scoped token that would grant
access to Mapbox private Maven repositories if leaked. The identical `local.properties` / CI
secret protocol ensures both tokens are handled consistently with no procedural ambiguity.

## Alternatives Considered

| Alternative                                            | Assessment                                                                                        | Verdict     |
| :----------------------------------------------------- | :------------------------------------------------------------------------------------------------ | :---------- |
| Hardcoded token in source                              | SR-001 P0 violation; any committed token must be immediately rotated; completely unacceptable     | ❌ Rejected |
| Runtime fetch from a token-vending service             | Requires backend (out of scope); network dependency on launch; additional auth credentials needed | ❌ Rejected |
| Android Keystore for token protection                  | Token is a build-time constant; Keystore protects runtime-generated key material, not constants   | ❌ Rejected |
| Storing token in `BuildConfig` via `gradle.properties` | `gradle.properties` may be committed; less explicit than `local.properties` separation            | ❌ Rejected |
| Token in Android `strings.xml` or `res/raw/`           | String resources are trivially extractable from the APK without any decompilation skill           | ❌ Rejected |

## Consequences

### Positive

- Standard Mapbox-recommended injection pattern — SDK documentation alignment.
- Zero source code changes required when Party A rotates the production token (Q-TOKEN-1).
- CI/CD environment parity with development environment — identical Gradle scripts.
- Pre-commit hook provides automated enforcement for the most critical security control.

### Negative / Trade-offs

- `local.properties` is excluded from git. New developer onboarding requires manual token setup
  and access to Party A's credentials. The token-handling runbook (SR-007, Stage 5 entry gate)
  documents this procedure.
- The Access Token is technically extractable from the compiled APK. URL restriction is the
  mitigation, not obfuscation. This is a known and accepted posture (SRD §10).
- The `MapboxTelemetry` opt-out toggle API method name for v11.24.3 is unconfirmed (CTO-09).
  Android Lead must verify the correct method name against the Mapbox Maps SDK for Android
  v11.24.3 CHANGELOG before Stage 5. The `SR-015` requirement and the TSD must be updated with
  the confirmed method signature at that time.

## Implementation Notes

### `settings.gradle.kts` — Downloads Token

```kotlin
// settings.gradle.kts
import java.util.Properties

val localProps = Properties().also { props ->
    val f = File(rootDir, "local.properties")
    if (f.exists()) props.load(f.inputStream())
}
val downloadsToken: String = localProps.getProperty("MAPBOX_DOWNLOADS_TOKEN")
    ?: System.getenv("MAPBOX_DOWNLOADS_TOKEN") ?: ""

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://api.mapbox.com/downloads/v2/releases/maven")
            authentication { create<BasicAuthentication>("basic") }
            credentials {
                username = "mapbox"
                password = downloadsToken
            }
        }
    }
}
```

### `app/build.gradle.kts` — Access Token

```kotlin
// app/build.gradle.kts
import java.util.Properties

val localProps = Properties().also { props ->
    val f = rootProject.file("local.properties")
    if (f.exists()) props.load(f.inputStream())
}

android {
    buildFeatures { buildConfig = true }

    defaultConfig {
        val accessToken: String = localProps.getProperty("MAPBOX_ACCESS_TOKEN")
            ?: System.getenv("MAPBOX_ACCESS_TOKEN") ?: ""
        buildConfigField("String", "MAPBOX_ACCESS_TOKEN", "\"$accessToken\"")
    }
}
```

### SDK Initialization

```kotlin
// MAPAPERApplication.kt
@HiltAndroidApp
class MAPAPERApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Mapbox SDK initialization — token from BuildConfig injection (SR-003)
        MapboxOptions.accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN
    }
}
```

### Telemetry Toggle (CTO-09 Open Item)

The telemetry opt-out toggle (SR-015) must call the Mapbox SDK v11.24.3 API to disable telemetry
collection. The pre-v11 method name was `MapboxTelemetry.disableTelemetryCollection()`. This name
may have changed in v11.x. **Android Lead must verify the exact method signature before Stage 5
and update SR-015 and the TSD accordingly.** A stub is provided below:

```kotlin
// TelemetryRepository.kt — method name TBD (CTO-09)
fun setTelemetryEnabled(enabled: Boolean) {
    if (!enabled) {
        // TODO CTO-09: Replace with verified Mapbox SDK v11.24.3 telemetry-disable API
        // MapboxTelemetry.disableTelemetryCollection() // pre-v11 API — verify before Stage 5
    }
}
```

### Token Rotation Procedure

1. Party A generates a new Access Token at the Mapbox console.
2. Party A configures `android:io.dev.mapaper` URL restriction on the new token.
3. Party A communicates the new token to the Android Lead out-of-band (not via git).
4. Android Lead updates `local.properties` on their development machine.
5. CI administrator updates the `MAPBOX_ACCESS_TOKEN` CI secret.
6. **Zero source code changes required.**

For the production token at Stage 9/10 (Q-TOKEN-1): Party A provides the production token
directly to the CI administrator. No developer ever has plaintext access to the production token.

### MASVS-PLATFORM Compliance

| MASVS Control                      | Status    | Evidence                                                            |
| :--------------------------------- | :-------- | :------------------------------------------------------------------ |
| No sensitive data in logs          | Compliant | Pre-commit hook blocks token patterns in code; Logcat not sampled   |
| No sensitive data in clipboard     | N/A       | No sensitive text-input fields at v1.0                              |
| Sensitive data not exposed via IPC | Compliant | `android:exported = false` on all non-launcher components (ADR-007) |
| No hardcoded credentials in source | Compliant | BuildConfig injection; pre-commit hook enforcement                  |

## Immutability Note

This ADR is locked on CEO gate approval at Stage 3. Any change to the decisions herein after CEO
approval requires a new ADR and a full Stage 3 re-entry (Technology Decision Lock — pipeline rule
§9 Rule 5).

# SR-007 — Mapbox Token-Handling Runbook

| Field           | Value                                                          |
| :-------------- | :------------------------------------------------------------- |
| **Document ID** | SR-007-runbook                                                 |
| **Status**      | DRAFT — pending CSO Dr. Sarah Chen signature (Phase 5C)        |
| **Authors**     | Android Eng 3 (runbook author) · CSO Dr. Sarah Chen (co-owner) |
| **Date**        | 2026-06-11                                                     |
| **Project**     | MAPAPER (`io.dev.mapaper`)                                     |
| **Supersedes**  | `sr-007-token-policy.md` (Stage 3 draft)                       |
| **ADR Source**  | ADR-008 — Security: API Key Management                         |
| **SRD Source**  | SRD SR-001, SR-002, SR-003, SR-004, SR-007, SR-015             |

> ⚠️ **DRAFT** — This document requires CSO Dr. Sarah Chen signature before Stage 5 exit.
> CTO Dr. Kenji Nakamura countersignature required for the SIS (Task 5.06, Phase 5C).

---

## 1. Purpose and Scope

This runbook defines the complete lifecycle for the two Mapbox credentials used by MAPAPER:
token inventory, developer setup, CI/CD wiring, rotation procedure, incident response, and
pre-commit enforcement verification. It is a **Stage 5 exit gate artifact** (SRD SR-007).

All MAPAPER developers, CI administrators, and the client (Party A) must acknowledge this
document before handling any Mapbox token.

> **Security principle:** No Mapbox token ever appears in source control. Any violation is a
> P0 security defect (SRD SR-001) and triggers immediate token rotation (see §5).

---

## 2. Token Inventory

| Token                  | Variable                 | Prefix    | Used In                                      | Committed? |
| :--------------------- | :----------------------- | :-------- | :------------------------------------------- | :--------- |
| Mapbox Access Token    | `MAPBOX_PUBLIC_TOKEN`    | `pk.eyJ…` | Runtime — `MapboxOptions.accessToken` in app | **NEVER**  |
| Mapbox Downloads Token | `MAPBOX_DOWNLOADS_TOKEN` | `sk.eyJ…` | Gradle build — Mapbox Maven repo auth        | **NEVER**  |

### 2.1 Token Ownership

Both tokens are owned and managed by **Party A** (the client). The engineering team does not
generate, store, or transmit tokens outside the secure channels defined in §3.

### 2.2 Token Lifecycle

| Phase            | Access Token (`pk`)                        | Downloads Token (`sk`)           |
| :--------------- | :----------------------------------------- | :------------------------------- |
| Development      | Developer `local.properties`               | Developer `local.properties`     |
| CI/CD            | `MAPBOX_PUBLIC_TOKEN` env var              | `MAPBOX_DOWNLOADS_TOKEN` env var |
| Production build | `MAPBOX_ACCESS_TOKEN_PROD` env             | Same `MAPBOX_DOWNLOADS_TOKEN`    |
| Release APK      | Embedded via `BuildConfig` (R8-obfuscated) | Not embedded — build-time only   |

---

## 3. Developer Local Setup

### 3.1 Prerequisites

- Android Studio Meerkat (or later)
- Repository cloned via secure channel provided by Android Lead
- Both token values received from Party A via secure out-of-band channel
  (direct encrypted message — never email, Slack, PR comment, or any logged medium)

### 3.2 Create local.properties

`local.properties` is git-ignored. Create it manually at the project root:

```properties
# MAPAPER/local.properties
# ⚠️ DO NOT COMMIT — listed in .gitignore
# ⚠️ DO NOT share via chat, PR, email, or any logged channel

MAPBOX_PUBLIC_TOKEN=pk.eyJ...       # replace with token from Party A
MAPBOX_DOWNLOADS_TOKEN=sk.eyJ...    # replace with token from Party A
```

**Verification:** Run `.\gradlew :app:assembleDebug` from the project root.
A successful build (`BUILD SUCCESSFUL`) confirms both tokens are wired correctly.

### 3.3 Git-ignore Verification

Before any git operation, confirm `local.properties` is ignored:

```powershell
git check-ignore -v local.properties
# Expected: .gitignore:N:local.properties  local.properties
# If no output → file is NOT ignored → STOP and fix .gitignore immediately
```

### 3.4 Pre-Commit Hook Verification

The pre-commit hook at `scripts/pre-commit` blocks any staged file containing
`pk.eyJ…` or `sk.eyJ…` patterns. Verify it is active:

```powershell
Test-Path .git/hooks/pre-commit     # Must return True
Get-Content .git/hooks/pre-commit   # Must contain pk.eyJ and sk.eyJ pattern checks
```

**Test the hook** (use a throwaway dummy token pattern):

```powershell
# Create a test file with a dummy pattern (not a real token)
"MAPBOX_PUBLIC_TOKEN=pk.eyJtest.dummy.pattern" | Out-File -FilePath test_token_check.txt
git add test_token_check.txt
git commit -m "test"
# Hook must REJECT the commit with an error message
git reset HEAD test_token_check.txt
Remove-Item test_token_check.txt
```

---

## 4. How Tokens Flow Into the Build

### 4.1 Downloads Token → Gradle Build Only

`MAPBOX_DOWNLOADS_TOKEN` is read in `settings.gradle.kts` to authenticate the Mapbox Maven
repository. It is never written to `BuildConfig` or any compiled artifact.

```kotlin
// settings.gradle.kts (simplified)
val downloadsToken = localProps.getProperty("MAPBOX_DOWNLOADS_TOKEN")
    ?: System.getenv("MAPBOX_DOWNLOADS_TOKEN") ?: ""
maven {
    url = uri("https://api.mapbox.com/downloads/v2/releases/maven")
    credentials { username = "mapbox"; password = downloadsToken }
}
```

### 4.2 Access Token → BuildConfig (R8-obfuscated)

`MAPBOX_PUBLIC_TOKEN` is injected into the compiled app via `buildConfigField` in
`app/build.gradle.kts` and read at runtime in `MapaperApplication.onCreate()`:

```kotlin
MapboxOptions.accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN
```

Protection layers on the embedded token:

1. **R8 obfuscation** (`isMinifyEnabled = true`) — raises extraction effort
2. **URL restriction** — Party A must configure `android:io.dev.mapaper` at the Mapbox
   console so the token is only valid for requests originating from that package ID

---

## 5. Token Rotation Procedure

### 5.1 Development Token Rotation

Rotation is required when any of the following occur:

- Pre-commit hook fires (assume compromised — rotate immediately)
- Token appears in any log, issue, PR, Slack message, or email
- Developer leaves the project or loses a device
- Party A requests rotation on any schedule

**Rotation procedure (development):**

1. Party A generates a new Access Token at [account.mapbox.com](https://account.mapbox.com)
2. Party A configures `android:io.dev.mapaper` URL restriction on the new token
3. Party A delivers the new token to the Android Lead via secure out-of-band channel
4. Android Lead updates `local.properties` on their machine; verifies build passes
5. CI administrator updates the `MAPBOX_PUBLIC_TOKEN` CI secret
6. All developers on the project update their `local.properties`
7. **Zero source code changes required** (ADR-008 design guarantee)
8. Old token revoked by Party A at Mapbox console after all machines are updated

### 5.2 Scheduled Rotation Cycle (SEC-P2-004)

Proactive rotation is mandatory regardless of any security event.

| Token                    | Rotation cadence              | Owner            |
| :----------------------- | :---------------------------- | :--------------- |
| `MAPBOX_PUBLIC_TOKEN`    | Every **90 days** (quarterly) | Android Lead     |
| `MAPBOX_DOWNLOADS_TOKEN` | Every **90 days** (quarterly) | CI Administrator |

The 90-day clock starts from the token's first use in any environment. The CI administrator
maintains a shared calendar entry for each token's next rotation deadline. Within 48 hours of a
new token being issued by Party A, all environments (developer `local.properties` instances and
CI secrets) must be updated following the development rotation procedure (§5.1).

Missed rotation beyond 7 days of the deadline is a **P2 defect** and must be reported to the CSO.

### 5.3 Production Token Rotation (Stage 9/10)

1. Party A generates a production Access Token — separate from the dev token
2. Party A configures `android:io.dev.mapaper` URL restriction on the production token
3. Party A delivers the token directly to the CI administrator — **not** the Android Lead
4. CI administrator stores as `MAPBOX_ACCESS_TOKEN_PROD` in the release pipeline only
5. No developer ever has plaintext access to the production token

---

## 6. Incident Response — Token Exposure

If a token is believed to have been committed to git, logged, or otherwise exposed:

### 6.1 Immediate Actions (within 15 minutes)

1. **Revoke the token immediately** at [account.mapbox.com](https://account.mapbox.com)
   — do not delay to investigate first; revoke first, investigate after
2. Notify CSO Dr. Sarah Chen and Android Lead within 15 minutes of discovery
3. Generate a new token and begin rotation procedure (§5.1) in parallel

### 6.2 If Token Entered the Git Repository

4. **Do not `git push --force` without User approval** (AGENTS.md §8.5 Rule)
5. Escalate to the User (CEO Peter Chen) for authorization to purge git history
6. If authorized: use `git filter-repo` or BFG Repo Cleaner to remove the token
   from all commits; force-push with User approval; notify all team members to
   re-clone the repository
7. Assume token is compromised regardless of whether the push reached a remote

### 6.3 Incident Report

An incident report must be filed with CSO + CTO within 4 hours of discovery, documenting:

- When and how the token was exposed
- Immediate actions taken (revocation timestamp)
- Whether git history was affected
- Rotation timeline
- Preventive measures implemented

---

## 7. Zero-PII Audit Results (Task 5.10)

_Audit performed: 2026-06-11 by Android Eng 3_
_Method: Static source analysis of all Kotlin files in `:data`, `:domain`, `:presentation`_

| Check                                       | Result   | Detail                                            |
| :------------------------------------------ | :------- | :------------------------------------------------ |
| `Log.*` calls containing user data          | ✅ CLEAN | No Log.\* calls found in production Kotlin source |
| Firebase/Analytics/Mixpanel SDK present     | ✅ CLEAN | Not in `libs.versions.toml`; not imported         |
| `ACCESS_FINE_LOCATION` in AndroidManifest   | ✅ CLEAN | Absent — location permission not requested        |
| `ACCESS_COARSE_LOCATION` in AndroidManifest | ✅ CLEAN | Absent — location permission not requested        |
| Crashlytics / remote error reporting        | ✅ CLEAN | No Firebase BOM in dependencies                   |
| DataStore preference keys contain PII       | ✅ CLEAN | Keys: FILTER, SETTINGS\_\*, ONBOARDING_SEEN only  |
| Mapbox telemetry default state              | ✅ CLEAN | `SettingsRepositoryImpl`: default = `false`       |
| `landmarks.json` — user-generated content   | ✅ CLEAN | Bundled read-only asset; user cannot modify       |

**Audit conclusion: ZERO PII captured, stored, or transmitted.**
NFR-PRIV-01 and SRD SR-015 requirements are satisfied.

---

## 8. Security Rules (Non-Negotiable)

| Rule                                        | Severity | Detail                                                            |
| :------------------------------------------ | :------- | :---------------------------------------------------------------- |
| Never commit `local.properties`             | P0       | Pre-commit hook enforced; `.gitignore` is the first defence       |
| Never log token values                      | P0       | No `Log.d(tag, token)` or any form of token logging               |
| Never hardcode token in any file            | P0       | `BuildConfig` injection is the only approved pattern (ADR-006)    |
| Never share token via Slack/email/PR        | P0       | Secure out-of-band channel only                                   |
| URL restriction mandatory before production | P0       | Party A must configure `android:io.dev.mapaper` before Stage 9/10 |
| Hook-firing token = compromised             | P0       | Rotate immediately — never assume the commit was clean            |
| Token exposure → incident report 4h         | P0       | CSO + CTO notification within 4 hours (§6.3)                      |

---

## 9. Developer Onboarding Checklist

- [ ] Repository access granted and repository cloned
- [ ] Both token values received from Party A via secure out-of-band channel
- [ ] `local.properties` created at project root with both tokens
- [ ] `git check-ignore -v local.properties` — confirmed git-ignored
- [ ] `.\gradlew :app:assembleDebug` — BUILD SUCCESSFUL
- [ ] Pre-commit hook active: `Test-Path .git/hooks/pre-commit` returns `True`
- [ ] Pre-commit hook tested with dummy pattern (see §3.4)
- [ ] No tokens in git log: `git log -p | Select-String "pk\.eyJ|sk\.eyJ"` — zero results
- [ ] Security rules in §8 read and acknowledged

---

## 10. References

| Document                            | Location                                                |
| :---------------------------------- | :------------------------------------------------------ |
| ADR-008 — API Key Management        | `stage-3-architecture/adrs/ADR-008-security-api-key.md` |
| ADR-006 — Security Cryptography     | `stage-3-architecture/adrs/ADR-006-security-crypto.md`  |
| SRD — Security Requirements         | `stage-1-requirements/SRD.md`                           |
| TSD — Dependency Versions           | `stage-3-architecture/TSD.md`                           |
| SR-007 Token Policy (Stage 3 draft) | `stage-3-architecture/security/sr-007-token-policy.md`  |

---

## 11. Sign-off

| Role                           | Name               | Signature | Date       |
| :----------------------------- | :----------------- | :-------- | :--------- |
| Author (Android Eng 3)         | Android Eng 3      | ✅        | 2026-06-11 |
| CSO (primary sign-off)         | Dr. Sarah Chen     | PENDING   | —          |
| CTO (countersignature via SIS) | Dr. Kenji Nakamura | PENDING   | —          |

_CSO signature required before Stage 5 exit. CTO countersignature via SIS document (Task 5.06, Phase 5C)._

---

_MAPAPER v1.0 · Stage 5 Phase 5B · 2026-06-11_
_Maintained under: SRD SR-007 · ADR-008_

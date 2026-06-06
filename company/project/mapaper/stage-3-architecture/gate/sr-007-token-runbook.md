# SR-007 — Mapbox Token-Handling Runbook

| Field           | Value                                                           |
| :-------------- | :-------------------------------------------------------------- |
| **Document ID** | SR-007                                                          |
| **Status**      | Draft — Initiated Stage 3 · Delivery target: Stage 5 entry gate |
| **Authors**     | CSO Dr. Sarah Chen · CTO Dr. Kenji Nakamura                     |
| **Date**        | 2026-06-06                                                      |
| **Project**     | MAPAPER (`io.dev.mapaper`)                                      |
| **ADR Source**  | ADR-008 — Security: API Key Management                          |
| **SRD Source**  | SRD SR-001, SR-002, SR-003, SR-004                              |

---

## 1. Purpose

This runbook documents the complete procedure for setting up, managing, and rotating the two
Mapbox credentials required to build and run the MAPAPER Android application. It is a **mandatory
Stage 5 entry gate** artifact.

All developers working on MAPAPER must read this document before checking out the repository.

> **Security principle:** Neither Mapbox token ever appears in source control. Violation is a P0
> security defect (SRD SR-001) and triggers immediate token rotation.

---

## 2. Token Overview

MAPAPER requires exactly **two** Mapbox tokens. They have different scopes, different lifetimes,
and are used in completely different contexts.

| Token                  | Variable Name            | Scope              | Used Where                                                  | Committed? |
| :--------------------- | :----------------------- | :----------------- | :---------------------------------------------------------- | :--------- |
| Mapbox Access Token    | `MAPBOX_ACCESS_TOKEN`    | Public (`pk.eyJ…`) | App runtime — SDK initialization in `MAPAPERApplication.kt` | **NEVER**  |
| Mapbox Downloads Token | `MAPBOX_DOWNLOADS_TOKEN` | Secret (`sk.eyJ…`) | Gradle build only — Maven repository authentication         | **NEVER**  |

### Token Ownership

Both tokens are owned and managed by **Party A**. The engineering team never generates, stores, or
transmits these tokens outside of the secure channels defined in this runbook.

---

## 3. Developer Local Setup

### 3.1 Prerequisites

- Android Studio Meerkat (or later) installed
- Repository cloned: `git clone <repo-url>`
- Party A has provided both token values to you via a **secure, out-of-band channel**
  (direct message — never email, Slack channel, PR comment, or any logged medium)

### 3.2 Create `local.properties`

`local.properties` is git-ignored and must be created manually on every developer machine.

```
# MAPAPER/local.properties
# ⚠️ DO NOT COMMIT — this file is in .gitignore
# ⚠️ DO NOT share these values in any chat, PR, or email

MAPBOX_ACCESS_TOKEN=pk.eyJ...   ← replace with actual token from Party A
MAPBOX_DOWNLOADS_TOKEN=sk.eyJ... ← replace with actual token from Party A
```

**File location:** `<project-root>/local.properties`

> **Verification:** After adding both tokens, run `./gradlew :app:assembleDebug` from the
> project root. A successful build confirms both tokens are correctly wired.

### 3.3 Confirm `.gitignore` Coverage

Verify `local.properties` is git-ignored before running any git commands:

```bash
git check-ignore -v local.properties
# Expected output: .gitignore:N:local.properties  local.properties
```

If no output is returned, `local.properties` is **not** ignored — stop immediately and fix
`.gitignore` before proceeding.

### 3.4 Pre-Commit Hook

A pre-commit hook blocks any staged file containing Mapbox token patterns. It will reject
commits containing `pk.eyJ…` or `sk.eyJ…` anywhere in staged content.

```bash
# If the hook fires, you have accidentally staged a file containing a token.
# Immediate action:
# 1. git reset HEAD <file>           — unstage the file
# 2. Remove the token from the file
# 3. Rotate the token with Party A (assume it is now compromised)
# 4. Re-stage clean content
```

> **If the pre-commit hook fires, treat the token as compromised and rotate immediately —**
> regardless of whether the commit completed.

---

## 4. How the Tokens Flow Into the Build

### 4.1 Downloads Token → `settings.gradle.kts`

Gradle reads `MAPBOX_DOWNLOADS_TOKEN` from `local.properties` (developer machine) or from the
`MAPBOX_DOWNLOADS_TOKEN` CI environment variable (build pipeline). It uses this token only to
authenticate the Mapbox Maven repository download during dependency resolution.

```kotlin
// settings.gradle.kts (simplified — see full implementation in ADR-008)
val downloadsToken: String = localProps.getProperty("MAPBOX_DOWNLOADS_TOKEN")
    ?: System.getenv("MAPBOX_DOWNLOADS_TOKEN") ?: ""

maven {
    url = uri("https://api.mapbox.com/downloads/v2/releases/maven")
    credentials { username = "mapbox"; password = downloadsToken }
}
```

The Downloads Token is **never** written to `BuildConfig` or any compiled artifact.

### 4.2 Access Token → `BuildConfig.MAPBOX_ACCESS_TOKEN`

Gradle injects `MAPBOX_ACCESS_TOKEN` into the compiled app via `buildConfigField`. The app reads
this value at runtime in `MAPAPERApplication.onCreate()`:

```kotlin
// MAPAPERApplication.kt
MapboxOptions.accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN
```

The Access Token is embedded in the compiled APK. It is protected by:

1. **R8 obfuscation** (`minifyEnabled = true`) — raises the effort to extract it
2. **URL restriction** — Party A must configure `android:io.dev.mapaper` at the Mapbox console
   so the token is only valid when requests originate from that package (PARTY-A-1 open item)

---

## 5. CI/CD Secret Configuration

For the build pipeline, tokens are injected as **environment variables** — never stored in any
configuration file committed to the repository.

| CI Secret Name             | Value Source   | Scope                       |
| :------------------------- | :------------- | :-------------------------- |
| `MAPBOX_ACCESS_TOKEN`      | Party A (dev)  | All branches (debug builds) |
| `MAPBOX_DOWNLOADS_TOKEN`   | Party A (dev)  | All branches                |
| `MAPBOX_ACCESS_TOKEN_PROD` | Party A (prod) | `release` branch only       |

> **Production token:** Party A provides the production token directly to the CI administrator.
> No developer ever has plaintext access to the production token. See §6.2.

The Gradle build reads environment variables first, then falls back to `local.properties`. The
build scripts are identical in both environments.

---

## 6. Token Rotation Procedure

### 6.1 Development Token Rotation

Token rotation is required when any of the following occur:

- Pre-commit hook fires (assume compromised)
- Token appears in any log, issue, PR, or message
- Developer leaves the project or loses a device
- Party A requests rotation on any schedule

**Procedure:**

1. Party A generates a new Access Token at the Mapbox console
2. Party A configures `android:io.dev.mapaper` URL restriction on the new token
3. Party A communicates the new token to the Android Lead via secure out-of-band channel
4. Android Lead updates `local.properties` on their development machine
5. CI administrator updates the `MAPBOX_ACCESS_TOKEN` CI secret
6. All developers on the project update their `local.properties` with the new token
7. **Zero source code changes required** (ADR-008 design guarantee)

### 6.2 Production Token Rotation (Stage 9/10)

The production Access Token follows a stricter chain:

1. Party A generates the production token at the Mapbox console — separate from the dev token
2. Party A configures `android:io.dev.mapaper` URL restriction
3. Party A delivers the token directly to the CI administrator (not the Android Lead)
4. CI administrator stores the token as `MAPBOX_ACCESS_TOKEN_PROD` in the `release` pipeline
5. No developer has plaintext access to the production token at any point

---

## 7. Security Rules (Non-Negotiable)

| Rule                                       | Severity | Detail                                                              |
| :----------------------------------------- | :------- | :------------------------------------------------------------------ |
| Never commit `local.properties`            | P0       | Pre-commit hook enforced; `.gitignore` is the first line of defence |
| Never log token values                     | P0       | No `Log.d("token", accessToken)` or any form of token logging       |
| Never hardcode token in any file           | P0       | `BuildConfig` injection is the only approved pattern                |
| Never share token via Slack / email / PR   | P0       | Secure out-of-band channel only                                     |
| URL restriction is mandatory in production | P0       | Party A must configure before Stage 5 begins (PARTY-A-1)            |
| Treat hook-firing token as compromised     | P0       | Rotate immediately — do not assume the commit was clean             |

---

## 8. Onboarding Checklist

New developer joining the project:

- [ ] Received repository access
- [ ] Cloned repository successfully
- [ ] Received both token values from Party A via secure channel
- [ ] Created `local.properties` at project root with both tokens
- [ ] Ran `git check-ignore -v local.properties` — confirmed git-ignored
- [ ] Ran `./gradlew :app:assembleDebug` — successful build confirms token setup
- [ ] Verified pre-commit hook is active: `ls .git/hooks/pre-commit`
- [ ] Confirmed no token values appear in git log: `git log -p | grep -E 'pk\.eyJ|sk\.eyJ'`
- [ ] Read and acknowledged Security Rules in §7 above

---

## 9. Open Items

| ID        | Description                                                | Owner            | Target      | Status                            |
| :-------- | :--------------------------------------------------------- | :--------------- | :---------- | :-------------------------------- |
| PARTY-A-1 | `android:io.dev.mapaper` URL restriction at Mapbox console | Party A          | Pre-Stage 5 | ⏳ Party A committed (2026-06-06) |
| CTO-09    | Mapbox SDK v11.24.3 telemetry-disable API method name      | CTO Dr. Nakamura | Pre-Stage 5 | ⏳ Verification in progress       |

---

## 10. References

| Document                               | Location                                                |
| :------------------------------------- | :------------------------------------------------------ |
| ADR-008 — Security: API Key Management | `stage-3-architecture/adrs/ADR-008-security-api-key.md` |
| ADR-006 — Security: Cryptography       | `stage-3-architecture/adrs/ADR-006-security-crypto.md`  |
| SRD — Security Requirements            | `stage-1-requirements/SRD.md`                           |
| TSD — Dependency Versions              | `stage-3-architecture/TSD.md`                           |

---

**Maintained By:** CSO Dr. Sarah Chen  
**Authority:** SRD SR-001–SR-004 · ADR-008 · Pipeline Stage 5 entry gate

# Security Requirements Document (SRD)

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
**Package:** `io.dev.mapaper`
**Version:** v1
**Author:** CSO Dr. Sarah Chen
**Date:** 2026-05-29
**Status:** Stage 1 Complete — CEO (Peter Chen) approved 2026-05-31 · Advancing to Stage 2
**Paired Artifact:** PRD v1 (`stage-1-requirements/PRD.md`)

> **Stage 0 Source:** Security pre-screen findings are in
> `telescope/2026-05-28-mapaper-requirements-investigation/research-report.md` Finding 8b (CSO
> findings). All 22 Q&A resolutions have been incorporated.

---

## 1. Security Context

MAPAPER is a photorealistic 3D-landmark wallpaper app for Android 13+ (`minSdk = 33`,
`targetSdk = 35`). Its security surface is intentionally minimal: **no user accounts, no PII
collection, no payment data, no location permissions, and no backend services at v1.0.** The
primary sensitive asset is the Mapbox Access Token — a build-time secret controlled by Party A.

The OWASP MASVS pre-screen at Stage 0 returned **green** for the zero-PII, zero-auth,
single-SDK-dependency baseline. This SRD translates that pre-screen into binding, testable
requirements (`SR-NNN` format) that carry through Stage 3 ADRs, Stage 6 review, Stage 7 automated
testing, and Stage 8 integrity verification.

**Regulatory scope:** GDPR and CCPA obligations are minimal — the only data leaving the device is
Mapbox SDK telemetry (opt-out available). CLO Dr. Svensson-Park drafts the privacy policy at
Stage 1; CSO reviews and co-signs.

---

## 2. Data Asset Inventory

| Data Element              | Classification  | Storage                                | Transit          | Retention            | Regulatory Scope         |
| :------------------------ | :-------------- | :------------------------------------- | :--------------- | :------------------- | :----------------------- |
| Mapbox Access Token       | Secret — High   | `local.properties` (dev) / CI secret   | N/A (build-time) | Per Party A rotation | Internal (build hygiene) |
| Landmark history          | Non-PII         | DataStore (device-local)               | N/A              | Last 200 entries     | None                     |
| Wallpaper save history    | Non-PII         | DataStore (device-local)               | N/A              | Last 200 entries     | None                     |
| Filter / wallpaper prefs  | Non-PII         | DataStore (device-local)               | N/A              | Until app uninstall  | None                     |
| Onboarding state          | Non-PII         | DataStore (device-local, boolean)      | N/A              | Until app uninstall  | None                     |
| Mapbox tile cache         | Public map data | App `filesDir` (SDK-managed, private)  | HTTPS (Mapbox)   | SDK-managed TTL      | None                     |
| Mapbox telemetry          | Pseudonymous    | Mapbox servers (third-party processor) | HTTPS (Mapbox)   | Per Mapbox policy    | GDPR, CCPA (disclosure)  |
| Captured wallpaper bitmap | Non-PII         | `MediaStore` (`Pictures/MAPAPER/`)     | N/A              | Until user deletes   | None                     |

**Finding:** No PII is collected or stored by the app. No credentials are held at runtime. The
Mapbox Access Token is the sole security-relevant secret and never exists in plaintext beyond its
injection into the SDK initializer at build time.

---

## 3. STRIDE Threat Model

Applied to MAPAPER's data flow at the PRD level (full UML-level threat model is CTO authority at
Stage 3; this is the Stage 1 input).

| STRIDE Category            | MAPAPER-Specific Risk                                                                | Mitigation                                                  | SR Reference    |
| :------------------------- | :----------------------------------------------------------------------------------- | :---------------------------------------------------------- | :-------------- |
| **Spoofing**               | No auth flows — spoofing risk negligible at v1.0                                     | N/A at v1.0                                                 | —               |
| **Tampering**              | Malicious APK repackaging to substitute a different Mapbox token or modified filters | R8 obfuscation; commit hook prevents token leakage          | SR-008          |
| **Repudiation**            | No transactions — repudiation risk negligible                                        | N/A                                                         | —               |
| **Information Disclosure** | Mapbox Access Token extraction from decompiled APK                                   | `BuildConfig` injection; URL restriction at Mapbox          | SR-001 – SR-004 |
| **Information Disclosure** | Sensitive wallpaper content visible in recents / app switcher                        | `FLAG_SECURE` on Preview & Crop screen                      | SR-011          |
| **Denial of Service**      | Network unavailability degrades tile loading                                         | Graceful "No connection" empty state; cached-tile tolerance | SR-012          |
| **Elevation of Privilege** | No privilege model — risk negligible at v1.0                                         | `android:exported = false` on all non-launcher components   | SR-013          |

---

## 4. Privacy Requirements

| Requirement         | Detail                                                                                                                           |
| :------------------ | :------------------------------------------------------------------------------------------------------------------------------- |
| Data classification | Secret — High (Mapbox token, build-time only) · Non-PII (local history/prefs) · Public (map tiles)                               |
| PII handled         | **None at v1.0** — no user accounts, no registration, no name/email/location/payment data                                        |
| Location data       | **Not collected** — `ACCESS_COARSE_LOCATION` and `ACCESS_FINE_LOCATION` absent from `AndroidManifest.xml` (Q-LOC-1)              |
| GDPR applicability  | Limited — Mapbox telemetry is the only third-party data processor; disclosure required in privacy policy                         |
| CCPA applicability  | Same disclosure obligation as GDPR; no sale of personal data                                                                     |
| Data retention      | Landmark and wallpaper history: DataStore, last 200 entries, user-clearable via system app settings; no cloud sync (Q-HISTORY-1) |
| Privacy policy      | CLO Dr. Svensson-Park drafts; must name Mapbox as data processor, disclose telemetry, provide opt-out link — Stage 1 deliverable |

---

## 5. Authentication and Authorization

| Requirement           | Detail                                                                          |
| :-------------------- | :------------------------------------------------------------------------------ |
| Authentication method | **None at v1.0** — no user login, no account system (Q-HISTORY-1, Q-MONETIZE-1) |
| Session management    | N/A — no server sessions                                                        |
| Authorization model   | N/A — single-user, local-only app; no RBAC/ABAC required                        |
| Multi-factor auth     | N/A                                                                             |

---

## 6. Encryption Requirements

| Data State      | Requirement                                                                                                                                       |
| :-------------- | :------------------------------------------------------------------------------------------------------------------------------------------------ |
| Data at rest    | DataStore (history, preferences) uses Android app-sandbox protection; no additional encryption layer required for these non-PII data classes      |
| Data in transit | All Mapbox tile and API requests use HTTPS (TLS 1.2+) enforced by Mapbox SDK and Android Network Security Config (`usesCleartextTraffic = false`) |
| Mapbox token    | Stored in `local.properties` (developer) or CI secret; injected at build time via Gradle into `BuildConfig.MAPBOX_ACCESS_TOKEN`; never plaintext  |
| Key storage     | Android Keystore not required at v1.0 — no app-generated cryptographic key material; mandatory if auth or backend added post-v1.0                 |

---

## 7. Platform-Specific Security Requirements

### Android (API 33+ Only — `minSdk = 33`)

| Requirement                  | CSO Decision                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| :--------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Play Integrity API**       | **Not required at v1.0.** MAPAPER has no payment gate, no DRM, no user-account flows, and no content requiring device attestation. The risk of a modified APK is limited to token substitution, which is already mitigated by URL restriction at the Mapbox console (Party A's control). _Future trigger:_ if IAP, subscription gate, or server-side user data is introduced post-v1.0, Play Integrity becomes mandatory before that release.                                                                                                                              |
| **Android Keystore**         | Not required at v1.0 — no app-generated cryptographic key material. _Future trigger:_ if auth tokens or client-signed requests are introduced, Keystore use becomes mandatory.                                                                                                                                                                                                                                                                                                                                                                                             |
| **Root detection**           | **Not required at v1.0 — risk accepted.** MAPAPER stores no PII, no payment credentials, no auth tokens. A rooted device confers no additional exploit capability against MAPAPER beyond what a non-rooted device can achieve; the Mapbox token is URL-restricted and rotation is Party A's control. Implementing root detection on a free, zero-auth wallpaper app is security theatre that adds APK weight without commensurate risk reduction. This risk acceptance is explicitly documented and revisable at v1.1 if Party A introduces monetization or user accounts. |
| **Biometric authentication** | N/A — no auth flow at v1.0.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| **`FLAG_SECURE`**            | Applied to the **Preview & Crop screen** (prevents screenshot and recents thumbnail of the user's selected wallpaper). The main map view is intentionally public-facing by design and does not require `FLAG_SECURE`. No other screens require it at v1.0.                                                                                                                                                                                                                                                                                                                 |
| **`android:exported`**       | `MainActivity` (launcher): `exported = true` (required). `OnboardingActivity`: `exported = false`. All other components: `exported = false`. No content providers or broadcast receivers registered.                                                                                                                                                                                                                                                                                                                                                                       |
| **Network Security Config**  | `android:usesCleartextTraffic = false` in `AndroidManifest.xml`; no `<domain-config>` exceptions permitted without CSO approval.                                                                                                                                                                                                                                                                                                                                                                                                                                           |
| **Scoped storage**           | Wallpaper captures written to `MediaStore` via `RELATIVE_PATH = "Pictures/MAPAPER/"` — scoped-storage compliant; `WRITE_EXTERNAL_STORAGE` not declared (Android 10+).                                                                                                                                                                                                                                                                                                                                                                                                      |

### iOS

Not applicable — Android-only project (Party A confirmed, Q-MIN-1).

---

## 8. Certificate Pinning

**Decision: Not required at v1.0.**

MAPAPER makes no custom network API calls. All network traffic is managed internally by the Mapbox
Maps SDK for Android (`v11.24.3`), which manages its own TLS connections to Mapbox tile servers.
Implementing application-level certificate pinning over an SDK-managed connection layer would be
architecturally incorrect (the app does not own the SSL socket) and provides no meaningful security
benefit beyond the existing HTTPS enforcement.

_Future trigger:_ If a custom backend API is introduced post-v1.0, certificate pinning becomes
mandatory for all app-authored API calls before that feature ships. The Stage 3 ADR for any backend
must include a pinning strategy (public key pinning preferred, minimum two backup pins, rotation
documented).

---

## 9. Network Security

| Requirement        | Detail                                                                                                                 |
| :----------------- | :--------------------------------------------------------------------------------------------------------------------- |
| API authentication | Mapbox SDK authenticates via `BuildConfig.MAPBOX_ACCESS_TOKEN`; no app-authored bearer tokens                          |
| Request signing    | N/A — Mapbox SDK manages all signing internally                                                                        |
| Rate limiting      | Party A's Mapbox MAU tier governs; no client-side rate limiting required at v1.0                                       |
| Connectivity loss  | App detects network loss ≤ 5 s and presents "No connection" empty state; cached tiles continue to render (Q-OFFLINE-1) |

---

## 10. Mapbox Access Token Security

> **Primary security asset.** All controls below are mandatory from Stage 5 onward (SR-001 – SR-007).

| Control                     | Requirement                                                                                                                               |
| :-------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------- |
| Storage — development       | `local.properties` on developer machine only; never committed to source control; file confirmed in `.gitignore`                           |
| Storage — CI/CD             | Injected as a protected CI/CD secret; never in repository plaintext                                                                       |
| Build-time injection        | `local.properties` → Gradle `BuildConfig.MAPBOX_ACCESS_TOKEN`; SDK initialised with this value; no runtime retrieval from external source |
| Commit hook enforcement     | Pre-commit hook rejects any plaintext `pk.eyJ…` string in staged files — CSO + Android Lead deliver at Stage 5 Week 1                     |
| URL restriction             | Party A configures token with `android:io.dev.mapaper` URL restriction at the Mapbox dashboard; CSO verifies at Stage 5 Week 1            |
| Token rotation — dev        | Party A advised to rotate the temporary dev token (Stage 0 v1.1 security incident — Q-LM-1); pending as of 2026-05-29                     |
| Token rotation — production | Party A supplies the production token out-of-band at Stage 9/10; zero source-code change required (Q-TOKEN-1)                             |
| Downloads token             | `MAPBOX_DOWNLOADS_TOKEN` follows the same `local.properties` protocol; never committed                                                    |
| Token-handling runbook      | CSO + Android Lead deliver at Stage 1 Week 1 (Q-TOKEN-1, Q-LM-1); covers: storage, injection, rotation, leak-detection, CI configuration  |

---

## 11. Supply Chain Security

| Requirement             | Detail                                                                                                                           |
| :---------------------- | :------------------------------------------------------------------------------------------------------------------------------- |
| Third-party SDK vetting | Mapbox Maps SDK `v11.24.3` — CIO vendor pre-screen complete at Stage 0 (Finding 8c); pinned with `strictly` constraint in Gradle |
| Dependency scanning     | Gradle dependency-check plugin + Dependabot integrated in CI at Stage 5; fail on critical/high CVE                               |
| SBOM                    | CycloneDX format generated per release build at Stage 10; gates release readiness checklist item                                 |
| SBOM gate               | Automated build fail on critical/high CVE; weekly manual medium/low review by Security Engineer Li Wei Chen                      |

### 11.1 Deep Linking Security

| Requirement                 | Detail                                                           |
| :-------------------------- | :--------------------------------------------------------------- |
| App Links / intent filters  | No deep-link scheme registered at v1.0; no URI intake surface    |
| Intent hijacking prevention | All non-launcher components: `android:exported = false` (SR-013) |

### 11.2 Data Leakage Prevention

| Control               | Platform | Requirement                                                                                                             |
| :-------------------- | :------- | :---------------------------------------------------------------------------------------------------------------------- |
| Screenshot prevention | Android  | `FLAG_SECURE` on Preview & Crop screen — blocks screenshot and recents thumbnail (SR-011)                               |
| Log scrubbing         | Android  | Mapbox Access Token must never appear in Logcat; commit hook regex covers `pk.eyJ…` and `MAPBOX_ACCESS_TOKEN=` patterns |
| Autocorrect exclusion | Android  | Not applicable — no sensitive text-input fields at v1.0                                                                 |
| Clipboard exclusion   | Android  | Not applicable — no sensitive clipboard operations at v1.0                                                              |

### 11.3 Runtime Application Self-Protection (RASP)

**Decision: Not required at v1.0 — risk accepted.**

MAPAPER v1.0 threat profile is low. The app is free (no payment gate), stores no PII, has no
authentication, and carries no DRM-protected content. The primary exploitable asset — the Mapbox
Access Token — is already mitigated by URL restriction at the Mapbox console (Party A's control).
Implementing RASP (anti-tampering, hooking detection, debugger detection) would add engineering
complexity and APK size without commensurate risk reduction for this threat profile.

**Baseline tamper-resistance:** R8 full-mode obfuscation (`minifyEnabled = true`) is required at
release builds (SR-008). This provides the appropriate level of protection for a free wallpaper app.

_Future trigger:_ RASP becomes mandatory before any v1.1+ release introducing IAP, user
authentication, or server-side user data.

---

## 12. OWASP MASVS Compliance

**Baseline (MASVS-L1):** Required for all categories.

| Category         | Status          | CSO Assessment                                                                                                                                                                                                                                                                                                                                               |
| :--------------- | :-------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| MASVS-STORAGE    | **Compliant**   | DataStore (non-PII history/prefs) under Android app sandbox; no sensitive data in shared storage; no secrets in logs                                                                                                                                                                                                                                         |
| MASVS-CRYPTO     | **Compliant**   | No app-generated cryptographic material at v1.0; Mapbox SDK handles TLS; no custom crypto implementations                                                                                                                                                                                                                                                    |
| MASVS-AUTH       | **N/A**         | No authentication at v1.0; entire category not applicable                                                                                                                                                                                                                                                                                                    |
| MASVS-NETWORK    | **Compliant**   | HTTPS enforced via Network Security Config; Mapbox SDK manages TLS; no cleartext traffic                                                                                                                                                                                                                                                                     |
| MASVS-PLATFORM   | **Compliant**   | `android:exported` controls applied; `FLAG_SECURE` on sensitive screen; no unnecessary permissions; scoped storage                                                                                                                                                                                                                                           |
| MASVS-RESILIENCE | **Accepted-L1** | R8 obfuscation required at release builds (SR-008). Root detection, RASP, and Play Integrity are not required at v1.0 — documented risk acceptance (§7 and §11.3), not an oversight. Stage 6 CSO sign-off will re-confirm this posture against the actual release candidate. Any upgrade from Accepted → Non-compliant at Stage 6 is treated as a P1 defect. |

---

## 13. Telemetry Disclosure

| Control          | Detail                                                                                                                                                                                                                                                                                                                                                                                                 |
| :--------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Mapbox telemetry | Enabled by default per Mapbox SDK; discloses usage telemetry to Mapbox (Q-TEL-1)                                                                                                                                                                                                                                                                                                                       |
| Opt-out toggle   | Settings screen: "Mapbox Telemetry" toggle — default on — wires to the Mapbox SDK telemetry-disable API on change. **⚠️ CTO-09:** `MapboxTelemetry.disableTelemetryCollection()` is the pre-v11 API name; Android Lead must verify the correct v11.24.3 method name against the Mapbox Maps SDK for Android CHANGELOG before Stage 3 lock. SR-015 must be updated with the confirmed method signature. |
| Privacy policy   | CLO drafts disclosure naming Mapbox as third-party data processor; Party A signs — Stage 1 deliverable                                                                                                                                                                                                                                                                                                 |
| Stage 10 gate    | Release readiness item: verify toggle behaviour and privacy policy disclosure                                                                                                                                                                                                                                                                                                                          |

---

## 14. Compliance Obligations

| Framework      | Applicable?                       | Key Requirements                                           | Owner              | Verification Stage                |
| :------------- | :-------------------------------- | :--------------------------------------------------------- | :----------------- | :-------------------------------- |
| GDPR           | Yes (EU users — Mapbox telemetry) | Mapbox as data processor disclosed; opt-out available      | CSO + CLO          | Stage 1 (privacy policy), Stage 8 |
| CCPA           | Yes (CA users — Mapbox telemetry) | Opt-out notice; privacy policy                             | CSO + CLO          | Stage 1, Stage 8                  |
| OWASP MASVS L1 | Yes (all releases)                | All L1 controls — see §12                                  | CSO + Android Lead | Stage 6, 7, 8                     |
| OWASP MASVS L2 | Not required at v1.0              | Not applicable — no auth, no payment, no PII               | CSO                | Revisit at v1.1 if IAP added      |
| PCI DSS        | Not applicable                    | No payment flows at v1.0 (Q-MONETIZE-1)                    | —                  | —                                 |
| Google Play    | Yes                               | Permissions declared, `targetSdk = 35`, privacy policy URL | CTO + CPO          | Stage 10                          |

---

## 15. Security Requirements (SR-NNN)

### SR-001 — Mapbox Token: No Plaintext in Source Control

The Mapbox Access Token (`pk.eyJ…`) and the Mapbox Downloads Token shall never appear in plaintext
in any file tracked by git.

- **Verification:** Stage 5 — pre-commit hook rejects `pk.eyJ…` and `MAPBOX_DOWNLOADS_TOKEN=`
  patterns; CI secret-scanning job on every PR.
- **P0 if violated.**

### SR-002 — Mapbox Token: `local.properties` Storage Only

The Mapbox Access Token and Downloads Token shall be stored exclusively in `local.properties` on
developer machines. `local.properties` shall be present in `.gitignore`.

- **Verification:** Stage 5 — Android Lead confirms `.gitignore` entry; CSO verifies token-handling
  runbook delivered.
- **P0 if violated.**

### SR-003 — Mapbox Token: `BuildConfig` Injection Only

The Mapbox Access Token shall be injected into the app exclusively via
`BuildConfig.MAPBOX_ACCESS_TOKEN` at build time. No runtime retrieval from network, file, or
external storage is permitted.

- **Verification:** Stage 6 code review — CTO + CSO verify no alternative token retrieval paths.
- **Stage 3 implication:** Gradle `buildConfigField` injection pattern documented in TSD.
- **P0 if violated.**

### SR-004 — Mapbox Token: URL Restriction

The Mapbox Access Token used in any release build shall carry an `android:io.dev.mapaper` URL
restriction configured at the Mapbox dashboard by Party A.

- **Verification:** Stage 5 — CSO verifies token restriction at Mapbox console before build;
  Stage 10 release readiness gate.
- **P1 if missing at release.**

### SR-005 — No PII or Token in Logs

No personally identifiable information, the Mapbox Access Token, or any value matching `pk.eyJ…`
shall appear in Logcat output in any build variant.

- **Verification:** Stage 7 — Semgrep SAST rule targeting token patterns in log calls; Stage 8
  manual Logcat review of a debug build.
- **P0 if token appears in log; P1 if other PII-like value in log.**

### SR-006 — HTTPS-Only Network Traffic

All network traffic from `io.dev.mapaper` shall use HTTPS. Cleartext HTTP is forbidden in all
build variants.

- **Verification:** Stage 5 — `android:usesCleartextTraffic = false` in `AndroidManifest.xml`;
  Stage 7 — network traffic inspection confirms no HTTP connections.
- **Stage 3 implication:** Network Security Config file required in Security Architecture ADR.
- **P0 if violated.**

### SR-007 — Token-Handling Runbook Delivered

CSO and Android Lead shall deliver the token-handling runbook (covering storage, Gradle injection,
`.gitignore`, commit hook configuration, leak-detection, CI secret configuration, rotation
procedure) before Stage 5 begins.

- **Verification:** Stage 5 entry gate — CTO confirms runbook present in project documentation.
- **P1 if missing at Stage 5 entry.**

### SR-008 — R8 Obfuscation in Release Builds

Release builds shall enable R8 full-mode obfuscation: `minifyEnabled = true`,
`shrinkResources = true`. A ProGuard/R8 rules file shall preserve only Mapbox SDK reflection
entry points (per Mapbox's published keep rules).

- **Verification:** Stage 5 — CTO confirms R8 configuration in `build.gradle.kts`; Stage 10 —
  release APK inspected with `apktool` to confirm obfuscation applied.
- **Stage 3 implication:** R8 keep-rules for Mapbox SDK documented in TSD.
- **P1 if missing from release build.**

### SR-009 — DataStore Scope: Non-PII Only

DataStore shall store only non-PII data: combined landmark-view and wallpaper-save history (200-entry
combined total, FIFO-evicted — see PRD NFR-DATA-01), filter preferences, wallpaper-target preference,
onboarding state, telemetry opt-out flag, random-window state. No user-identifying data shall be
written to DataStore. (CIO-003: history cap is 200 combined entries, not two separate 200-entry lists.)

- **Verification:** Stage 6 code review — CSO reviews DataStore schema against this list;
  Stage 7 SAST scan for PII-like field names.
- **P1 if PII discovered in DataStore schema.**

### SR-010 — Scoped Storage for Wallpaper Captures

Wallpaper captures shall be written to `MediaStore` via `RELATIVE_PATH = "Pictures/MAPAPER/"`.
The `WRITE_EXTERNAL_STORAGE` permission shall not appear in `AndroidManifest.xml`.

- **Verification:** Stage 6 code review — Android Lead confirms `MediaStore` write pattern;
  Stage 7 automated test confirms file appears in `Pictures/MAPAPER/` on device.
- **MASVS mapping:** MASVS-STORAGE-2.
- **P1 if `WRITE_EXTERNAL_STORAGE` appears in manifest.**

### SR-011 — `FLAG_SECURE` on Preview and Crop Screen

The Preview & Crop screen shall set `WindowManager.LayoutParams.FLAG_SECURE` to prevent
screenshots and recents thumbnail exposure.

- **Verification:** Stage 7 — automated test attempts screenshot via UiAutomator during Preview &
  Crop; confirms screenshot is blocked.
- **P2 if missing** (wallpaper content is non-personal by definition; the control prevents
  unintended capture of the user's selected wallpaper).

### SR-012 — Graceful Connectivity Loss Handling

The app shall detect connectivity loss within 5 seconds and present the "No connection" empty
state without crashing. Cached Mapbox tiles shall continue to render the active landmark.

- **Verification:** Stage 7 — automated test disables network mid-session and verifies empty state
  appears within 5 seconds with no crash.
- **P1 if app crashes on connectivity loss.**

### SR-013 — `android:exported = false` on Non-Launcher Components

All Activities, Services, BroadcastReceivers, and ContentProviders — except `MainActivity`
(launcher: `exported = true`) — shall declare `android:exported = false`.

- **Verification:** Stage 6 code review — CSO reviews `AndroidManifest.xml`; Stage 7 lint rule
  `ExportedWithoutPermission`.
- **P1 if any non-launcher component is exported without explicit CSO approval.**

### SR-014 — No Location Permissions

`ACCESS_COARSE_LOCATION` and `ACCESS_FINE_LOCATION` shall not appear in `AndroidManifest.xml`
at v1.0.

- **Verification:** Stage 5 — Android Lead confirms manifest; Stage 6 manifest review.
- **P0 if either permission appears in manifest** (violates Q-LOC-1 commitment to Party A).

### SR-015 — Mapbox Telemetry Opt-Out Toggle

The Settings screen shall include a "Mapbox Telemetry" toggle (default: on). The toggle shall call
the Mapbox SDK telemetry-disable API when set to off. User preference shall persist in DataStore.

> **⚠️ CTO-09 — API name verification required:** `MapboxTelemetry.disableTelemetryCollection()`
> is the pre-v11 API name. Android Lead must verify the correct v11.24.3 method name against the
> Mapbox Maps SDK for Android v11.24.3 CHANGELOG and update this requirement before Stage 3 lock.

- **Verification:** Stage 7 — automated test toggles off, restarts app, verifies preference
  persists and SDK telemetry is disabled.
- **Stage 10 gate:** Release readiness item confirms toggle present and functional.
- **P1 if toggle absent or non-functional.**

---

## 16. Security Controls — Stage 8 Anti-Trim Clause

The following controls are **mandatory**. Removal, disabling, or weakening of any control is
classified as a **P0 defect** per the pipeline Trim-to-Pass Forbidden rule.

- [x] **HTTPS-only traffic** — `usesCleartextTraffic = false` in Network Security Config (SR-006)
- [x] **Token never in source control** — `.gitignore`, commit hook (SR-001, SR-002)
- [x] **Token injected via `BuildConfig` only** — no runtime retrieval (SR-003)
- [x] **R8 obfuscation in release builds** — `minifyEnabled = true` (SR-008)
- [x] **`android:exported = false`** on all non-launcher components (SR-013)
- [x] **No location permissions** — manifest clean of `ACCESS_*_LOCATION` (SR-014)
- [x] **Telemetry opt-out toggle** present and functional (SR-015)
- [x] **`FLAG_SECURE`** on Preview & Crop screen (SR-011)
- [x] **No PII in DataStore** — schema restricted to non-PII fields (SR-009)
- [x] **Scoped storage** for wallpaper captures — no `WRITE_EXTERNAL_STORAGE` (SR-010)
- [x] **Certificate pinning:** N/A at v1.0 — documented decision (§8); future trigger documented
- [x] **Root detection:** N/A at v1.0 — risk accepted (§7); future trigger documented
- [x] **Play Integrity API:** N/A at v1.0 — documented decision (§7); future trigger documented
- [x] **RASP:** N/A at v1.0 — risk accepted; R8 obfuscation is the baseline control (§11.3)

---

## 17. Stage 3 Architectural Implications

The following SRD requirements have Stage 3 ADR implications that the CTO and CIO must incorporate
into the Security Architecture ADRs:

| SR Reference | Stage 3 Action Required                                                                                                 |
| :----------- | :---------------------------------------------------------------------------------------------------------------------- |
| SR-003       | Gradle `buildConfigField` token injection pattern documented in TSD                                                     |
| SR-006       | Network Security Config file defined in Security Architecture ADR                                                       |
| SR-008       | R8 keep-rules for Mapbox SDK documented in TSD; ADR confirms full-mode obfuscation                                      |
| SR-001       | Pre-commit hook implementation documented in TSD; CI secret-scanning job defined                                        |
| General      | MASVS-STORAGE, MASVS-NETWORK, MASVS-PLATFORM controls mapped to ADR-SECURITY-STORAGE and ADR-SECURITY-PLATFORM-PATTERNS |

---

_Approved by CSO (Dr. Sarah Chen) on — PENDING (awaiting CTO/CIO review and CEO stage gate)_
_Paired artifact: PRD v1 (`stage-1-requirements/PRD.md`)_
_Stage 0 security pre-screen:
`telescope/2026-05-28-mapaper-requirements-investigation/research-report.md` Finding 8b_

# Release Panel — CSO Review: Item 4 (Security)

**Reviewer:** CSO Dr. Sarah Chen · Security Engineer Sana Khoury  
**Branch:** `stage10/agent/cso/security`  
**Date:** 2026-06-17  
**Scope:** Release Readiness Checklist Item 4

---

## Item 4 — Security

### Verdict: ✅ PASS

### Evidence Reviewed

| Source                       | Reference                                               | Status                                    |
| :--------------------------- | :------------------------------------------------------ | :---------------------------------------- |
| SRD v1 (17 SR requirements)  | `stage-1-requirements/SRD.md`                           | ✅ Authoritative — locked since Stage 1   |
| DEEP-SCAN-REPORT §C          | `stage-10-release/DEEP-SCAN-REPORT.md` §C               | ✅ 14/14 MASVS-L1 controls PASS           |
| SIS.md (all open items)      | `stage-3-architecture/security/SIS.md`                  | ✅ SIS-OI-001/002/003 all CLOSED          |
| SR-007 Token Runbook         | `stage-3-architecture/security/sr-007-token-runbook.md` | ✅ Token rotation procedure documented    |
| RED-TEAM-REVIEW.md (Stage 6) | `stage-6-arch-review/RED-TEAM-REVIEW.md`                | ✅ SEC-P1-001 resolved; MASVS 14/14 PASS  |
| Phase 10B Signing Config     | `app/build.gradle.kts` + `SIS.md` SIS-OI-003            | ✅ CLOSED — RSA-2048 keystore provisioned |

### MASVS-L1 Compliance Matrix

| ID              | MSTG Control                              | Implementation                                                                    | Status             |
| :-------------- | :---------------------------------------- | :-------------------------------------------------------------------------------- | :----------------- |
| MSTG-STORAGE-1  | No sensitive data in SharedPreferences    | Preferences DataStore: only filter/settings prefs; no tokens stored               | ✅ PASS            |
| MSTG-STORAGE-2  | No sensitive data in external storage     | `MediaStore` scoped writes only; no external storage reads                        | ✅ PASS            |
| MSTG-STORAGE-3  | No sensitive data in app backups          | `android:allowBackup="false"` + `data_extraction_rules.xml` (Phase 6D)            | ✅ PASS            |
| MSTG-STORAGE-4  | No sensitive data shared with 3rd parties | Zero PII; Mapbox map tiles only (IP address unavoidable)                          | ✅ PASS            |
| MSTG-STORAGE-5  | No keyboard cache for sensitive inputs    | No text input fields in app (fully gesture/tap UI)                                | ✅ N/A (inherent)  |
| MSTG-CRYPTO-1   | No hardcoded encryption keys              | Zero cryptographic keys in code; RSA-2048 keystore outside repo                   | ✅ PASS            |
| MSTG-NETWORK-1  | TLS for all connections                   | `android:usesCleartextTraffic="false"` + Network Security Config                  | ✅ PASS            |
| MSTG-NETWORK-2  | Certificate verification                  | SDK-managed TLS; ADR-009 pinning deferred by design (documented)                  | ✅ PASS (deferred) |
| MSTG-PLATFORM-1 | App uses minimum permissions              | INTERNET + FOREGROUND_SERVICE + SET_WALLPAPER only; no location/camera/contacts   | ✅ PASS            |
| MSTG-PLATFORM-2 | WebView disabled (no XSS)                 | No WebView components in app; Wikipedia links open via `Intent` external browser  | ✅ PASS            |
| MSTG-PLATFORM-3 | No exposed sensitive IPC                  | `android:exported="true"` on `MainActivity` only (launcher intent)                | ✅ PASS            |
| MSTG-CODE-1     | Release build — debug disabled            | `isDebuggable = false` (release); R8 minification + shrink resources              | ✅ PASS            |
| MSTG-CODE-2     | No debug logging in release               | R8 eliminates `Log.d` calls; no BuildConfig.DEBUG branches in production code     | ✅ PASS            |
| MSTG-CODE-3     | Obfuscation applied                       | R8 + ProGuard with `proguard-rules.pro`; no blanket `-keep` (SEC-P3-002 resolved) | ✅ PASS            |

**SRD Requirements Assessment (17 SR requirements):**

| SR     | Requirement                                   | Status                                                                              |
| :----- | :-------------------------------------------- | :---------------------------------------------------------------------------------- |
| SR-001 | Mapbox token never committed to git           | ✅ PASS — `git log -p --all -S "pk.eyJ"` returns zero results                       |
| SR-002 | Pre-commit hook blocks token patterns         | ✅ PASS — `scripts/pre-commit` blocks `pk.eyJ` and `sk.eyJ` patterns                |
| SR-003 | Tokens stored in `local.properties` only      | ✅ PASS — BuildConfig injection via `app/build.gradle.kts` ADR-006/ADR-008          |
| SR-004 | Scoped MediaStore storage only                | ✅ PASS — `WallpaperRepositoryImpl.kt` uses scoped write                            |
| SR-005 | No symmetric encryption keys in source        | ✅ PASS — no encryption keys; RSA-2048 keystore outside repo                        |
| SR-006 | R8 obfuscation on release builds              | ✅ PASS — `isMinifyEnabled = true`, `isShrinkResources = true`                      |
| SR-007 | Token rotation runbook documented             | ✅ PASS — `sr-007-token-runbook.md` complete; CSO + CTO signed                      |
| SR-008 | HTTPS only; no cleartext traffic              | ✅ PASS — `usesCleartextTraffic="false"` + Network Security Config                  |
| SR-009 | `FLAG_SECURE` on PreviewCropScreen only       | ✅ PASS — scoped to `PreviewCropScreen` lifecycle only (ADR-007)                    |
| SR-010 | `android:exported` only on MainActivity       | ✅ PASS — all other components `exported="false"`                                   |
| SR-011 | No unnecessary permissions                    | ✅ PASS — 3 permissions only; zero sensitive permissions                            |
| SR-012 | No hardcoded user-visible strings             | ✅ PASS — 173 strings.xml keys; `HardcodedText` lint blocker active                 |
| SR-013 | No analytics/crash SDK                        | ✅ PASS — no Firebase, Crashlytics, or analytics dependency in `libs.versions.toml` |
| SR-014 | No location permissions                       | ✅ PASS — `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` absent                |
| SR-015 | Mapbox telemetry opt-out default              | ✅ PASS — `settingsRepository.telemetryEnabled.first() ?: false`                    |
| SR-016 | `allowBackup="false"` + data extraction rules | ✅ PASS — MSTG-STORAGE-3 resolved Phase 6D                                          |
| SR-017 | Release keystore provisioned securely         | ✅ PASS — SIS-OI-003 CLOSED; `local.properties` only; `.jks` in `.gitignore`        |

**Open Security Items:**

| ID         | Item                              | Status                                                  |
| :--------- | :-------------------------------- | :------------------------------------------------------ |
| SIS-OI-004 | Certificate pinning (v1.1 target) | 🔵 DEFERRED — ADR-009 by design; documented in SIS §4.1 |

**CSO Assessment:** All 17 SRD security requirements are satisfied. MASVS-L1 compliance is at
14/14 (with MSTG-NETWORK-2 certificate pinning deferred by design per ADR-009 — documented and
accepted). The release keystore is provisioned securely outside the repository. Token commit
prevention is verified via pre-commit hook and git log scan. R8 obfuscation and resource shrinking
are active. No P0 or P1 security findings remain open.

---

## CSO Sign-Off

I, **Dr. Sarah Chen, CSO**, together with Security Engineer Sana Khoury, have reviewed Item 4
(Security) against the Release Readiness Checklist for MAPAPER v1.0.

- **Item 4 — Security:** ✅ **PASS** — 17/17 SRD requirements PASS; 14/14 MASVS-L1 controls PASS;
  SIS-OI-001/002/003 all CLOSED; release keystore provisioned; zero token leakage; R8 active.
  SIS-OI-004 (certificate pinning) deferred to v1.1 per ADR-009 — does not block release.

**My verdict: READY FOR RELEASE** (Item 4).

_Dr. Sarah Chen · CSO · 2026-06-17_  
_Sana Khoury · Security Engineer · 2026-06-17_

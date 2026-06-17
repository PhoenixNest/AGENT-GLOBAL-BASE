# Stage 10 Implementation Plan — MAPAPER Release Readiness

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App  
**Stage:** 10 — Release Readiness Check  
**Version:** v1.0  
**Date:** 2026-06-17  
**Author:** CTO Dr. Kenji Nakamura (convener) · VP Mobile Marcus Andersson (coordinator)  
**Approvers:** CEO Peter Chen · Client Party A  
**Status:** ⏳ AWAITING CEO + CLIENT APPROVAL — No execution before approval received

---

## 1. Executive Summary

Stage 10 is the final holistic gate before MAPAPER ships to Google Play. Every C-suite member
reviews their domain against the 12-item Release Readiness Checklist, signs off, and the product
owner (User) issues the final release decision.

This stage has three categories of work:

| Category            | Description                                                           | New Code? |
| :------------------ | :-------------------------------------------------------------------- | :-------- |
| **New development** | Release signing config + AAB build; Live Ops Readiness documentation  | Yes       |
| **Deep scan**       | Full code + prototype-design audit across all prior stages            | No        |
| **Panel review**    | C-suite 12-item sign-off panel (FORK_JOIN) + Release Readiness Report | No        |

The mandate from CEO and Client: **reproduce the prototype design consistently approved in Phase 2
and verify all development work meets pipeline requirements.** This plan integrates that mandate
into the deep-scan phase and the CDO design panel review.

---

## 2. Stage Entry State

| Item                                 | Value                                                                  |
| :----------------------------------- | :--------------------------------------------------------------------- |
| Entry branch                         | `company/dev/mapaper`                                                  |
| Entry HEAD                           | `be900d4` (Stage 9G re-verification complete)                          |
| Stage 9 gate                         | ✅ APPROVED — GC1/GC2/GC3/GC4 PASS                                     |
| Stage 9.5 (Internal Dogfood) state   | ⚪ PENDING — authorized for Stage 10 entry by Client                   |
| Last verified build                  | `:app:assembleDebug` BUILD SUCCESSFUL (Stage 8 — 110 tasks UP-TO-DATE) |
| Last verified JVM tests              | 146 / 146 PASS (Stage 8 testDebugUnitTest)                             |
| Last verified instrumented tests     | 30 / 30 PASS (Stage 7 connectedDebugAndroidTest)                       |
| Total test count at Stage 7          | 169 total (139 JVM + 30 instrumented)                                  |
| IDS conformance (Stage 8)            | 100% (26 / 26 items)                                                   |
| PRD requirements satisfied (Stage 8) | 71 / 71 (R1–R6 all PASS)                                               |
| Security controls intact (Stage 8)   | 14 / 14 SR controls PASS                                               |
| Release signing keystore             | ⚠️ SIS-OI-003 OPEN — no signing config in build.gradle.kts yet         |

### Open Items Carrying into Stage 10

| ID              | Description                                                         | Blocking? | Stage 10 Phase |
| :-------------- | :------------------------------------------------------------------ | :-------- | :------------- |
| SIS-OI-003      | Release signing keystore not yet provisioned                        | ✅ Yes    | Phase 10B      |
| POST-8-IDS-v1.2 | CDO to author IDS v1.2 (back-port D1/D2/D4/D7 reference amendments) | ⚠️ Design | Phase 10A      |
| AUD-001         | format-arg count errata in HANDOFF §1.1 (P3, informational)         | No        | Documented     |
| AUD-002         | 17 unreferenced XML strings (P3, informational, no hardcoding)      | No        | Documented     |
| OI-9B-02/03     | Translation context screenshots + 2nd-language prep                 | No        | Deferred v1.1+ |

---

## 3. CC-00 Engineering Integration (Dr. Elias Vance)

Per CEO directive, this plan embeds Dr. Elias Vance's five-module engineering stack from
`core-component-00/` at every execution layer.

| CC-00 Layer                      | Application in Stage 10                                                                                               |
| :------------------------------- | :-------------------------------------------------------------------------------------------------------------------- |
| **L1 — Prompt Engineering**      | Each panel agent receives a domain-specific structured review prompt: context → task → evidence → decision → sign-off |
| **L2 — Context Engineering**     | Full Context Handoff Protocol (Full tier) between phases. Stage 10 context = all prior artifacts + scan findings      |
| **L3 — Harness Engineering**     | Gate criteria function as harness-enforced pass/fail barriers. Phase transitions blocked until all criteria met       |
| **L4 — RAG / Knowledge**         | Prior-stage artifact set (PRD, IDS, ADRs, TSD, INTEGRITY-SIGNOFF, TVR, test reports) is the retrieval corpus          |
| **L5 — Multi-Agent Engineering** | FORK_JOIN swarm topology for Phase 10D panel (5 parallel reviewer agents + orchestrator integration)                  |

**ASE Compliance:** All LLM-powered patterns used here conform to ADR-ASE-001 standards
(`core-component-00/agent-systems-engineering/governance/adr-ase-001.md`).

---

## 4. Git Worktree Strategy

### 4.1 Branch Policy

- Base branch for all Stage 10 work: `company/dev/mapaper` (current development branch)
- Stage 10 does **not** create a dedicated release branch; the existing branch continues
- All worktree branches follow: `stage10/agent/<role>/<task>`
- Every commit includes a multi-line body (single-line commits are a P2 defect per AGENTS.md §8.5)
- Commit subject line prefix: `agent/<name>: <verb-phrase>` for agent commits; `[MAPAPER]` prefix
  for orchestrator commits

### 4.2 Worktree Allocation by Phase

| Phase     | Worktrees | Agent Branches                                                                                                                                                            | Merge Strategy                                          |
| :-------- | :-------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | :------------------------------------------------------ |
| Phase 10A | 3         | `stage10/agent/design/scan` · `stage10/agent/arch/scan` · `stage10/agent/sec/scan`                                                                                        | `--no-ff` into `company/dev/mapaper`; delete post-merge |
| Phase 10B | 1         | `stage10/agent/cto/release-signing`                                                                                                                                       | `--no-ff`; delete post-merge                            |
| Phase 10C | 1         | `stage10/agent/cto/performance-bench`                                                                                                                                     | `--no-ff` for any fixes; delete post-merge              |
| Phase 10D | 5         | `stage10/agent/cpo/product-privacy` · `stage10/agent/cdo/design-a11y` · `stage10/agent/cto-cio/arch-test-perf` · `stage10/agent/cso/security` · `stage10/agent/ctol/i18n` | `--no-ff`; delete post-merge                            |
| Phase 10E | 0         | Orchestrator commits directly on `company/dev/mapaper`                                                                                                                    | N/A                                                     |

### 4.3 Post-Stage Cleanup

After Stage 10 completes, all Stage 10 agent branches must be deleted and `git worktree prune`
run to confirm a clean working tree. Run `git log --oneline --graph -20` to verify history.

---

## 5. Phase Structure

### Phase 10-PRE: Stage 9.5 Internal Dogfood

> **Owner:** VP Quality Aisha Patel  
> **Duration:** 1 session (emulator-based; minimum 5-day physical beta requirement waived per
> client authorization — documented as a formal waiver in DOGFOOD-REPORT.md)  
> **Artifacts Out:** DOGFOOD-REPORT.md, Dogfood sign-off section

**Tasks:**

| ID   | Task                                                                    | Tool              |
| :--- | :---------------------------------------------------------------------- | :---------------- |
| D.01 | Install latest debug APK on Pixel Fold AVD emulator via `adb install`   | android-cli       |
| D.02 | Execute all six R1–R6 user flows as an end-user: Browse → Filter → Save | android-cli       |
| D.03 | Execute onboarding flow (fresh install state, cleared DataStore)        | android-cli       |
| D.04 | Execute Settings: telemetry toggle, tutorial replay                     | android-cli       |
| D.05 | Take ADB screenshots of each critical screen for evidence               | adb + android-cli |
| D.06 | Classify all findings P0–P3; zero P0/P1 permitted to advance            | VP Quality        |
| D.07 | Produce DOGFOOD-REPORT.md with findings table + VP Quality sign-off     | VP Quality        |

**Client Waiver Note:** Stage 9.5 physical 5-day minimum is formally waived by the Client who
authorized direct Stage 10 entry. The dogfood is conducted on the Pixel Fold AVD emulator and
documented as an expedited single-session review. The waiver is recorded in DOGFOOD-REPORT.md §1.

**Exit Criteria:**

- [ ] Zero open P0/P1 defects from dogfood
- [ ] DOGFOOD-REPORT.md produced and signed by VP Quality

---

### Phase 10A: Deep Code Scan + Prototype Design Fidelity Audit

> **Mandate:** CEO + Client directive — reproduce prototype design consistently approved in Phase 2  
> **Structure:** 3-agent FORK_JOIN parallel scan  
> **Duration:** 1 session  
> **Artifacts Out:** DEEP-SCAN-REPORT.md (3 sections), IDS v1.2 (CDO)

This phase performs the forensic code analysis that feeds evidence into every subsequent panel
sign-off. Each agent scans a distinct domain and produces a structured section in the consolidated
DEEP-SCAN-REPORT.md.

#### Agent A — Design Fidelity Scan (`stage10/agent/design/scan`)

**Personnel:** CDO Yuki Tanaka-Chen  
**Scope:** Verify every IDS v1.1 specification against the running app and production source code.
This directly fulfills the CEO/Client mandate to reproduce the Phase 2 prototype design.

| Sub-task | Description                                                                                                              |
| :------- | :----------------------------------------------------------------------------------------------------------------------- |
| A.01     | Read `stage-2-prototype-ids/IDS.md` v1.1 and `filter-style-guide.md` v1.2 in full                                        |
| A.02     | Read `stage-2-prototype-ids/prototype.md` (prototype interaction notes)                                                  |
| A.03     | Audit all 44 `:presentation` Kotlin files against IDS §1–§9 (components, states, gestures)                               |
| A.04     | Verify Cartographic Luxe v2.0 colour tokens: `AmberBronze #E8A74B`, `DeepInk #0B0B0F`, surface hierarchy                 |
| A.05     | Verify typography: BonheurRoyale (display), GoogleSansFlex (body), RobotoMono (mono) — all 15 M3 slots                   |
| A.06     | Verify filter strip: 14 chips in IDS order, swatch dots, AmberBronze active tint, 8dp corners                            |
| A.07     | Verify landmark panel: TabRow (Landmarks/Transport), country chips, section headers, featured grid                       |
| A.08     | Verify FAB stack: 5-button horizontal dock, PeekPill, amber active ring                                                  |
| A.09     | Verify sheets: SheetChrome (cursive header, circular close), ResponsiveSheet (compact bottom / expanded left side-panel) |
| A.10     | Verify LandmarkDetailSheet: hero image, name/city/coords, fact grid, Wikipedia link                                      |
| A.11     | Verify BriefCard: Ambient Editorial style, bottom-left anchor, amber tag, full text                                      |
| A.12     | Verify NowPill, AttributionChip placement                                                                                |
| A.13     | Verify onboarding: WelcomeScreen, FeaturesScreen, PickLandmarkScreen (3×3 grid)                                          |
| A.14     | Verify TutorialOverlay: 3 steps, auto-show, Skip Tutorial link, replay from Settings                                     |
| A.15     | Install APK on emulator and capture 20+ screenshots covering all critical screens                                        |
| A.16     | Produce IDS v1.2 formally back-porting D1/D2/D4/D7 reference-ambiguity amendments (POST-8 action)                        |
| A.17     | Classify any design gap as P0–P3; document in DEEP-SCAN-REPORT.md §A                                                     |

#### Agent B — Architecture + Build Compliance Scan (`stage10/agent/arch/scan`)

**Personnel:** CTO Dr. Kenji Nakamura + CIO Dr. Priya Mehta  
**Scope:** Final ADR/TSD compliance audit and build health verification.

| Sub-task | Description                                                                                                                                |
| :------- | :----------------------------------------------------------------------------------------------------------------------------------------- |
| B.01     | Read all 9 ADRs (ADR-001–ADR-009) + ADR-005-addendum-01 + ADR-004-addendum-01/02                                                           |
| B.02     | Verify 4-module structure (`:app`, `:domain`, `:data`, `:presentation`) — ADR-002                                                          |
| B.03     | Verify zero `kapt(...)` usage across all `build.gradle.kts` files — ADR-002/TSD §10                                                        |
| B.04     | Verify AGSL `RuntimeShader` usage — 14 shaders in `AgslShaderSources.kt` — ADR-003                                                         |
| B.05     | Verify `landmarks.json` PRODUCTION schema (14 required + 7 extended fields) — ADR-004                                                      |
| B.06     | Verify DataStore usage, no Room DB — ADR-004                                                                                               |
| B.07     | Verify ADR-005 string key taxonomy in all 173 strings.xml keys — ADR-005 + ADD-01                                                          |
| B.08     | Verify zero hardcoded strings — scan `:presentation` Kotlin files for `"..."` literals that are user-visible                               |
| B.09     | Verify Mapbox SDK pinned at `11.24.3` (exact) — ADR-001/TSD §4                                                                             |
| B.10     | Verify Compose BOM `2026.05.00` (not `2026.06.00`) — ADR-001                                                                               |
| B.11     | Run `gradle :app:assembleDebug` — must produce BUILD SUCCESSFUL                                                                            |
| B.12     | Run `gradle :app:testDebugUnitTest` — must return ≥146 PASS, 0 FAIL                                                                        |
| B.13     | Run `gradle :app:lint` — document any lint findings by severity                                                                            |
| B.14     | Verify ARCH-P3-002 resolution: `google_product_sans.ttf` + `google_sans_display_regular.ttf` absent from `presentation/src/main/res/font/` |
| B.15     | Verify `versionCode = 1`, `versionName = "1.0.0"`, `minSdk = 33`, `targetSdk = 37` — ADR-001                                               |
| B.16     | Produce DEEP-SCAN-REPORT.md §B with all findings                                                                                           |

#### Agent C — Security Compliance Scan (`stage10/agent/sec/scan`)

**Personnel:** CSO Dr. Sarah Chen + Security Engineer Sana Khoury  
**Scope:** Final MASVS-L1 and SRD compliance scan.

| Sub-task | Description                                                                                                                                                   |
| :------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| C.01     | Read SRD v1 in full — all 17 SR requirements                                                                                                                  |
| C.02     | Verify `MAPBOX_PUBLIC_TOKEN` never committed to git — scan git log (`git log -p --all -S "pk.eyJ"`)                                                           |
| C.03     | Verify pre-commit hook active in `scripts/pre-commit` — ADR-008                                                                                               |
| C.04     | Verify `BuildConfig.MAPBOX_ACCESS_TOKEN` injection in `app/build.gradle.kts` — ADR-006/ADR-008                                                                |
| C.05     | Verify R8 `isMinifyEnabled = true`, `isShrinkResources = true` on release build — ADR-006                                                                     |
| C.06     | Verify `proguard-rules.pro` — no blanket `-keep class *` (SEC-P3-002 resolved Phase 6D)                                                                       |
| C.07     | Verify `FLAG_SECURE` scoped to PreviewCropScreen only — ADR-007                                                                                               |
| C.08     | Verify `android:allowBackup="false"` + `data_extraction_rules.xml` — ARCH-P3-003                                                                              |
| C.09     | Verify `android:exported` = `true` only on `MainActivity` (launcher) — ADR-007                                                                                |
| C.10     | Verify `android:usesCleartextTraffic="false"` in Manifest + Network Security Config — ADR-009                                                                 |
| C.11     | Verify zero location permissions (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`) — SRD SR-014                                                              |
| C.12     | Verify zero PII collection: no analytics SDK, no Crashlytics, no Firebase — SRD NFR-PRIV-01                                                                   |
| C.13     | Verify Mapbox telemetry opt-out default (`?: false` in `SettingsRepositoryImpl.kt`) — SR-015                                                                  |
| C.14     | Verify MASVS-L1 checklist: MSTG-STORAGE (SR-003, SR-004) · MSTG-CRYPTO (SR-005) · MSTG-NETWORK (SR-008) · MSTG-PLATFORM (SR-010, SR-011) · MSTG-CODE (SR-012) |
| C.15     | Verify SIS-OI-003 scope: no `signingConfigs` block currently in `app/build.gradle.kts` — flag for Phase 10B                                                   |
| C.16     | Produce DEEP-SCAN-REPORT.md §C with MASVS-L1 compliance matrix                                                                                                |

**FORK_JOIN Integration (Phase 10A):**

After all three agents complete their independent scans:

1. Orchestrator (Marcus Andersson) merges all three branches `--no-ff` into `company/dev/mapaper`
2. All findings consolidated into `stage-10-release/DEEP-SCAN-REPORT.md`
3. Any P0/P1 findings block Phase 10B until resolved
4. IDS v1.2 produced by Agent A committed to `stage-2-prototype-ids/`
5. All three worktrees removed; all three branches deleted

---

### Phase 10B: Release Build Configuration + Google Play Preparation

> **Owner:** CTO Dr. Kenji Nakamura (build engineering) · CPO Marcus Tran-Yoshida (store listing)  
> **Duration:** 1 session  
> **Artifacts Out:** Signed release AAB · GOOGLE-PLAY-PREP.md · updated `app/build.gradle.kts`

This phase addresses SIS-OI-003 (release signing) and prepares all Google Play submission assets.

#### 10B.1 — Release Signing Configuration (`stage10/agent/cto/release-signing`)

| Task  | Description                                                                                                                                                 | Tool / Command        |
| :---- | :---------------------------------------------------------------------------------------------------------------------------------------------------------- | :-------------------- |
| B1.01 | Generate release keystore: `keytool -genkeypair -v -keystore mapaper-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias mapaper`                  | android-cli / keytool |
| B1.02 | Store keystore in `local.properties` only (never commit) — add: `MAPAPER_STORE_FILE`, `MAPAPER_STORE_PASSWORD`, `MAPAPER_KEY_ALIAS`, `MAPAPER_KEY_PASSWORD` | Manual                |
| B1.03 | Add `signingConfigs.release` block to `app/build.gradle.kts` reading from `local.properties`                                                                | Edit                  |
| B1.04 | Configure `buildTypes.release { signingConfig = signingConfigs.release }`                                                                                   | Edit                  |
| B1.05 | Add `.jks` file path pattern to `.gitignore` — ensure keystore is never committed                                                                           | Edit                  |
| B1.06 | Build release AAB: `gradlew :app:bundleRelease` — must produce BUILD SUCCESSFUL                                                                             | android-cli           |
| B1.07 | Verify AAB output: `app/build/outputs/bundle/release/app-release.aab` exists, size < 150 MB                                                                 | PowerShell            |
| B1.08 | Run `bundletool build-apks --bundle=app-release.aab --output=app-release.apks --ks=mapaper-release.jks …` to verify AAB is installable                      | android-cli           |
| B1.09 | Document keystore provenance in `stage-3-architecture/security/SIS.md` §SIS-OI-003 — CLOSED                                                                 | Edit                  |

#### 10B.2 — Google Play Submission Documentation (`stage10/agent/cto/release-signing`)

The following documents are produced in `stage-10-release/google-play/`:

| Artifact                 | Contents                                                                                           |
| :----------------------- | :------------------------------------------------------------------------------------------------- |
| `STORE-LISTING.md`       | App title, short description, full description, category, content rating questionnaire answers     |
| `DATA-SAFETY-FORM.md`    | Explicit answers to Google Play's Data Safety section (data collected, shared, security practices) |
| `PRIVACY-POLICY.md`      | MAPAPER privacy policy document (zero data collection declaration, Mapbox telemetry note)          |
| `RELEASE-NOTES.md`       | v1.0 "What's new" text (max 500 characters per locale)                                             |
| `SCREENSHOT-MANIFEST.md` | Inventory of required screenshots per device type (phone, 7" tablet, 10" tablet, TV, Wear)         |

**Google Play Submission Requirements Check:**

| Requirement                              | MAPAPER Value                                        | Status    |
| :--------------------------------------- | :--------------------------------------------------- | :-------- |
| Target API level ≥ 34 (2024 requirement) | targetSdk = 37                                       | ✅ Pass   |
| App bundle (AAB) required                | bundleRelease task produces AAB                      | ✅ Pass   |
| 64-bit architecture support              | minSdk 33 = ARM64 universal                          | ✅ Pass   |
| Data safety form                         | Phase 10B output                                     | 📝 To-do  |
| Privacy policy URL                       | Phase 10B output                                     | 📝 To-do  |
| Content rating (IARC)                    | Phase 10B questionnaire                              | 📝 To-do  |
| Play Integrity API                       | Not required for v1.0 (no IAP/authentication gating) | N/A       |
| Store listing localization               | English only at v1.0 (per Q-LANG-1)                  | ✅ Scoped |

**Exit Criteria (Phase 10B):**

- [ ] Release keystore generated and stored securely in `local.properties`
- [ ] `app/build.gradle.kts` includes `signingConfigs.release` block
- [ ] `gradlew :app:bundleRelease` produces BUILD SUCCESSFUL
- [ ] `app-release.aab` produced and verified installable
- [ ] SIS-OI-003 closed — documented in SIS.md
- [ ] All Google Play prep documents produced in `stage-10-release/google-play/`

---

### Phase 10C: Performance Benchmark Re-Run

> **Owner:** CTO Dr. Kenji Nakamura · VP Mobile Marcus Andersson  
> **Duration:** 1 session (emulator-based)  
> **Artifacts Out:** Updated `stage-5-development/phase-5-integration-polish/perf-benchmark-report.md` (v2 addendum)

This phase verifies that the release build meets all PRD performance thresholds on the target
device profile. All measurements are taken on the Pixel Fold AVD (API 37) with the signed release
APK extracted from the AAB.

| Metric                        | PRD Target    | Test Method                                                                              |
| :---------------------------- | :------------ | :--------------------------------------------------------------------------------------- |
| Cold start                    | < 3 seconds   | `adb shell am start-activity -W io.dev.mapaper/.MainActivity` × 5 runs, record TotalTime |
| Warm start                    | < 1.5 seconds | Kill and restart with recent-apps memory warm                                            |
| UI frame rate (filter apply)  | ≥ 60 fps      | `adb shell dumpsys gfxinfo io.dev.mapaper` — Janky frames < 5%                           |
| Memory usage (idle)           | < 200 MB      | `adb shell dumpsys meminfo io.dev.mapaper` — PSS total                                   |
| APK / AAB install size        | < 80 MB       | `adb shell pm path io.dev.mapaper` + du check                                            |
| 14 AGSL filter shaders warmup | < 2 seconds   | LogCat timing from `FilterShaderCache` singleton init                                    |

**Performance Test Commands (PowerShell):**

```powershell
# Cold start timing (5 runs average)
1..5 | ForEach-Object {
    adb shell am force-stop io.dev.mapaper
    adb shell am start-activity -W -n io.dev.mapaper/.MainActivity
}

# Frame rate
adb shell dumpsys gfxinfo io.dev.mapaper reset
# Use app for 60 seconds (filter through all 14 filters)
adb shell dumpsys gfxinfo io.dev.mapaper

# Memory
adb shell dumpsys meminfo io.dev.mapaper

# APK size
adb shell pm path io.dev.mapaper
```

**Exit Criteria (Phase 10C):**

- [ ] All 5 PRD performance thresholds met (any failure >20% over threshold = P1)
- [ ] PERF-BENCHMARK-ADDENDUM.md produced and saved to `stage-10-release/`

---

### Phase 10D: C-Suite Release Readiness Panel (FORK_JOIN)

> **Owner:** CTO Dr. Kenji Nakamura (convener) · Marcus Andersson (orchestrator)  
> **Structure:** 5-agent FORK_JOIN swarm — parallel domain reviews  
> **Duration:** 1 session  
> **Artifacts Out:** Completed RELEASE-READINESS-REPORT.md with all 12 items signed

This is the primary Stage 10 deliverable. Five specialist agents execute simultaneously in
isolated git worktrees, each reviewing their assigned Release Readiness Checklist domain. Their
outputs are merged into the single consolidated RELEASE-READINESS-REPORT.md.

#### Agent Assignment Matrix

| Agent Branch                           | Personnel                                    | Checklist Items                                                 | Evidence Sources                                                             |
| :------------------------------------- | :------------------------------------------- | :-------------------------------------------------------------- | :--------------------------------------------------------------------------- |
| `stage10/agent/cpo/product-privacy`    | CPO Marcus Tran-Yoshida                      | 1 (Product) · 10 (Privacy)                                      | PRD, INTEGRITY-SIGNOFF §A, DOGFOOD-REPORT                                    |
| `stage10/agent/cdo/design-a11y`        | CDO Yuki Tanaka-Chen                         | 2 (Design) · 9 (Accessibility)                                  | IDS v1.2, DEEP-SCAN-REPORT §A, screenshots                                   |
| `stage10/agent/cto-cio/arch-test-perf` | CTO Dr. Kenji Nakamura + CIO Dr. Priya Mehta | 3 (Architecture) · 5 (Testing) · 7 (Platform) · 8 (Performance) | ADRs, TSD, TEST-RESULTS-REPORT, PERF-BENCHMARK-ADDENDUM, DEEP-SCAN-REPORT §B |
| `stage10/agent/cso/security`           | CSO Dr. Sarah Chen                           | 4 (Security)                                                    | SRD, SIS.md, MASVS matrix in DEEP-SCAN-REPORT §C                             |
| `stage10/agent/ctol/i18n`              | CTO-L Dr. Amara Osei-Mensah                  | 6 (Localisation)                                                | TVR, STRING-EXTRACTION-HANDOFF, stage9-gate-approved.json                    |

**Note on Item 11 (Dogfood) and Item 12 (Live Ops):**

- Item 11: Covered by VP Quality Aisha Patel (Phase 10-PRE DOGFOOD-REPORT.md)
- Item 12: Authored by VP Mobile Marcus Andersson in his capacity as platform release coordinator;
  `incident-response.md` produced as part of this phase

#### 12-Item Checklist — MAPAPER-Specific Evaluation Criteria

| #   | Domain        | MAPAPER-Specific Evidence Required                                                                       |
| :-- | :------------ | :------------------------------------------------------------------------------------------------------- |
| 1   | Product       | All 71 PRD requirements (R1–R6) confirmed via Stage 8 INTEGRITY-SIGNOFF.md + Stage 9G audit              |
| 2   | Design        | IDS v1.2 conformance matrix ≥ 95% (Stage 8: 100%), DEEP-SCAN-REPORT §A, Prototype comparison screenshots |
| 3   | Architecture  | ADR-001–ADR-009 + addenda all ENFORCED; DEEP-SCAN-REPORT §B confirms zero violations                     |
| 4   | Security      | SRD 17/17 SR requirements; MASVS-L1 10/11 PASS (ADR-009 pinning deferred by design); DEEP-SCAN-REPORT §C |
| 5   | Testing       | 169/169 tests PASS (Stage 7); Stage 8 146/146 JVM PASS; instrumented 30/30 PASS                          |
| 6   | Localisation  | English-only v1.0 (Q-LANG-1 approved scope); GC1/GC2/GC3/GC4 PASS; TVR issued; zero hardcoded strings    |
| 7   | Platform      | targetSdk=37 ≥ min requirement; release AAB signed; Data Safety form; Privacy Policy URL                 |
| 8   | Performance   | PRD thresholds met per PERF-BENCHMARK-ADDENDUM.md                                                        |
| 9   | Accessibility | WCAG 2.1 AA: 48dp touch targets, TalkBack content descriptions on all 14 filters + landmark rows         |
| 10  | Privacy       | Zero PII; no analytics/crash SDK; Mapbox telemetry opt-out default; `allowBackup=false`                  |
| 11  | Dogfood       | DOGFOOD-REPORT.md: zero P0/P1 from Phase 10-PRE (waiver documented)                                      |
| 12  | Live Ops      | `incident-response.md` produced; Sev1–Sev4 ladder defined; rollback criteria documented; QBR cadence set |

#### Live Ops Readiness Document (Item 12)

`stage-10-release/incident-response.md` covers:

| Section              | Content                                                                                                                                      |
| :------------------- | :------------------------------------------------------------------------------------------------------------------------------------------- |
| §1 Severity ladder   | Sev1 (P0): crash / blank map / wallpaper-set failure · Sev2 (P1): feature regression · Sev3 (P2): cosmetic / performance · Sev4 (P3): polish |
| §2 Rollback criteria | <1% crash-free rate degradation triggers rollback · Mapbox SDK outage triggers emergency update                                              |
| §3 Monitoring        | Mapbox crash reporting in Mapbox dashboard · Google Play ANR + crash alerts                                                                  |
| §4 On-call           | CTO Dr. Kenji Nakamura (primary) · Marcus Andersson VP Mobile (secondary)                                                                    |
| §5 QBR cadence       | Quarterly Business Reviews at 90/180/270/365 days post-launch                                                                                |
| §6 Error budget      | 99.5% crash-free rate SLO; error budget = 0.5% of sessions                                                                                   |

#### FORK_JOIN Integration (Phase 10D)

1. All 5 agents execute in parallel on isolated worktrees
2. Each agent produces their assigned section of RELEASE-READINESS-REPORT.md
3. Orchestrator (Marcus Andersson) runs `git merge --no-ff` for each branch in sequence:
   CPO → CDO → CTO-CIO → CSO → CTO-L
4. Conflict resolution: §Panel Sign-off table is the primary conflict zone — resolved by
   orchestrator preserving each agent's sign-off row
5. All 5 worktrees removed; all 5 branches deleted after successful merge
6. Orchestrator produces final `stage-10-release/RELEASE-READINESS-REPORT.md`

**Exit Criteria (Phase 10D):**

- [ ] All 12 checklist items completed (pass/fail with supporting evidence for each)
- [ ] All 5 panel agents signed off in the Panel Sign-off table
- [ ] Item 11 (Dogfood): VP Quality sign-off from Phase 10-PRE
- [ ] Item 12 (Live Ops): `incident-response.md` produced
- [ ] RELEASE-READINESS-REPORT.md is a standalone complete document

---

### Phase 10E: Gate Close + Monitoring Update

> **Owner:** CTO Dr. Kenji Nakamura  
> **Duration:** ~30 minutes  
> **Artifacts Out:** `stage10-gate-approved.json` · updated `progress.md` + `session-log.md`

| Task | Description                                                                             |
| :--- | :-------------------------------------------------------------------------------------- |
| E.01 | Submit RELEASE-READINESS-REPORT.md to user for final release decision                   |
| E.02 | Record user's release decision in RELEASE-READINESS-REPORT.md §Release Decision         |
| E.03 | Create `monitoring/checkpoints/stage10-gate-approved.json`                              |
| E.04 | Update `monitoring/progress.md` — Stage 10 row, current state header, session log table |
| E.05 | Create `monitoring/sessions/session-<timestamp>.md`                                     |
| E.06 | Run `prettier --write` on all created/modified Markdown files                           |
| E.07 | Commit all Stage 10 artifacts with full multi-line commit body                          |
| E.08 | Run `git log --oneline --graph -10` to verify clean history                             |
| E.09 | Confirm zero stale worktrees: `git worktree list`                                       |

---

## 6. Complete Personnel Assignments

| Phase       | Role                                      | Person                                | Worktree Branch                        |
| :---------- | :---------------------------------------- | :------------------------------------ | :------------------------------------- |
| 10-PRE      | VP Quality (Dogfood lead)                 | Aisha Patel                           | Direct on `company/dev/mapaper`        |
| 10A Agent A | CDO (Design audit)                        | Yuki Tanaka-Chen                      | `stage10/agent/design/scan`            |
| 10A Agent B | CTO + CIO (Arch audit)                    | Dr. Kenji Nakamura + Dr. Priya Mehta  | `stage10/agent/arch/scan`              |
| 10A Agent C | CSO + Security Eng (Sec audit)            | Dr. Sarah Chen + Sana Khoury          | `stage10/agent/sec/scan`               |
| 10B         | CTO (Release build)                       | Dr. Kenji Nakamura                    | `stage10/agent/cto/release-signing`    |
| 10C         | CTO + VP Mobile (Perf bench)              | Dr. Kenji Nakamura + Marcus Andersson | `stage10/agent/cto/performance-bench`  |
| 10D Agent 1 | CPO (Product + Privacy)                   | Marcus Tran-Yoshida                   | `stage10/agent/cpo/product-privacy`    |
| 10D Agent 2 | CDO (Design + A11y)                       | Yuki Tanaka-Chen                      | `stage10/agent/cdo/design-a11y`        |
| 10D Agent 3 | CTO + CIO (Arch + Test + Perf + Platform) | Dr. Kenji Nakamura + Dr. Priya Mehta  | `stage10/agent/cto-cio/arch-test-perf` |
| 10D Agent 4 | CSO (Security)                            | Dr. Sarah Chen                        | `stage10/agent/cso/security`           |
| 10D Agent 5 | CTO-L (Localisation)                      | Dr. Amara Osei-Mensah                 | `stage10/agent/ctol/i18n`              |
| 10E         | CTO (Gate close, orchestrator)            | Dr. Kenji Nakamura + Marcus Andersson | Direct on `company/dev/mapaper`        |

---

## 7. Artifact Inventory (Stage 10 Deliverables)

All artifacts produced in `company/project/mapaper/stage-10-release/`.

| Artifact                                            | Phase    | Owner                                |
| :-------------------------------------------------- | :------- | :----------------------------------- |
| `STAGE-10-IMPLEMENTATION-PLAN.md`                   | Planning | CTO                                  |
| `DOGFOOD-REPORT.md`                                 | 10-PRE   | VP Quality Aisha Patel               |
| `DEEP-SCAN-REPORT.md`                               | 10A      | CDO + CTO + CSO (3 sections)         |
| `stage-2-prototype-ids/IDS.md` v1.2                 | 10A      | CDO Yuki Tanaka-Chen                 |
| `screenshots/` (20+ ADB screenshots)                | 10A      | CDO                                  |
| `google-play/STORE-LISTING.md`                      | 10B      | CPO Marcus Tran-Yoshida              |
| `google-play/DATA-SAFETY-FORM.md`                   | 10B      | CSO Dr. Sarah Chen                   |
| `google-play/PRIVACY-POLICY.md`                     | 10B      | CSO + CLO Dr. Victoria Svensson-Park |
| `google-play/RELEASE-NOTES.md`                      | 10B      | CPO Marcus Tran-Yoshida              |
| `google-play/SCREENSHOT-MANIFEST.md`                | 10B      | CDO Yuki Tanaka-Chen                 |
| `PERF-BENCHMARK-ADDENDUM.md`                        | 10C      | CTO Dr. Kenji Nakamura               |
| `incident-response.md`                              | 10D      | VP Mobile Marcus Andersson           |
| `RELEASE-READINESS-REPORT.md`                       | 10D      | C-suite panel (5 agents)             |
| `monitoring/checkpoints/stage10-gate-approved.json` | 10E      | CTO                                  |

---

## 8. Exit Gate Criteria (Stage 10 Gate)

The following criteria must ALL be satisfied before the Release Readiness Report is submitted to
the user.

| ID   | Criterion                                                                                    | Authority              |
| :--- | :------------------------------------------------------------------------------------------- | :--------------------- |
| GC1  | Phase 10-PRE: DOGFOOD-REPORT.md signed; zero open P0/P1                                      | VP Quality Aisha Patel |
| GC2  | Phase 10A: DEEP-SCAN-REPORT.md produced; zero P0/P1 findings (or remediated)                 | CTO + CDO + CSO        |
| GC3  | Phase 10A: IDS v1.2 produced and committed                                                   | CDO Yuki Tanaka-Chen   |
| GC4  | Phase 10B: `gradlew :app:bundleRelease` produces signed AAB; SIS-OI-003 CLOSED               | CTO Dr. Kenji Nakamura |
| GC5  | Phase 10B: All Google Play prep documents produced                                           | CPO + CSO              |
| GC6  | Phase 10C: All PRD performance thresholds met (PERF-BENCHMARK-ADDENDUM.md)                   | CTO                    |
| GC7  | Phase 10D: All 12 Release Readiness Checklist items PASS                                     | Full C-suite panel     |
| GC8  | Phase 10D: CPO, CDO, CTO, CIO, CSO, CTO-L all signed off                                     | C-suite                |
| GC9  | Phase 10D: `incident-response.md` produced and VP Mobile signed                              | VP Mobile              |
| GC10 | Phase 10E: `stage10-gate-approved.json` created                                              | CTO                    |
| GC11 | Phase 10E: `progress.md` and session log updated and Prettier-formatted                      | CTO                    |
| GC12 | Phase 10E: All Stage 10 agent branches deleted; `git worktree list` shows only main worktree | CTO                    |

---

## 9. Risk Register

| ID    | Risk                                                                       | Severity | Likelihood | Mitigation                                                                                       |
| :---- | :------------------------------------------------------------------------- | :------- | :--------- | :----------------------------------------------------------------------------------------------- |
| R-001 | Deep scan reveals P0/P1 design deviations from prototype                   | High     | Low        | Stage 6 CDO live demo + Stage 8 IDS 100% (26/26) give high confidence; scan is confirmatory      |
| R-002 | Release keystore generation blocked (JDK keytool not available)            | High     | Low        | android-cli/ADB environment approved by client; JDK 17 required for build — keytool included     |
| R-003 | `bundleRelease` fails due to MAPBOX_PUBLIC_TOKEN missing in CI env         | Medium   | Medium     | B1.07 explicitly builds locally with `local.properties` token; CI secret needed pre-Play upload  |
| R-004 | Performance regression discovered on release build (R8 + Proguard effects) | Medium   | Low        | Release build tested in Phase 10C; any P1 performance issue remediated before panel review       |
| R-005 | Lint error count > threshold blocks release readiness                      | Low      | Low        | Lint has been clean since Stage 5; QA-P3-001 added lint to CI; warnings documented, not blocking |
| R-006 | Stage 9.5 dogfood reveals P0/P1 not caught in Stages 7/8                   | High     | Very Low   | 169 tests + full panel integrity sign-off at Stage 8 make this very unlikely                     |
| R-007 | Google Play policy change requires new permissions/metadata                | Low      | Low        | targetSdk=37 meets all current Play requirements; zero permissions beyond INTERNET/FOREGROUND    |

---

## 10. Monitoring Update Plan

At the conclusion of each phase, the following monitoring files must be updated per Stage 4+
monitoring requirements (`company/pipeline/mobile-development/monitoring.md`):

| File                                                | Updated At           | Fields Updated                                        |
| :-------------------------------------------------- | :------------------- | :---------------------------------------------------- |
| `monitoring/progress.md`                            | End of each phase    | Current state header, Stage 10 row, session log table |
| `monitoring/sessions/session-<ts>.md`               | End of each session  | Full session audit trail                              |
| `monitoring/checkpoints/stage10-gate-approved.json` | Phase 10E gate close | All 12 checklist items + sign-off table               |

### `stage10-gate-approved.json` Schema

```json
{
  "stage": 10,
  "gate": "Release Readiness Check",
  "approved_date": "YYYY-MM-DD",
  "approved_by": "User (CEO Peter Chen + Client Party A)",
  "head_commit": "<sha>",
  "branch": "company/dev/mapaper",
  "entry_head": "be900d4",
  "checklist": {
    "gc1_dogfood": "PASS",
    "gc2_deep_scan": "PASS",
    "gc3_ids_v12": "PASS",
    "gc4_release_aab": "PASS",
    "gc5_play_prep": "PASS",
    "gc6_performance": "PASS",
    "gc7_all_12_items": "PASS",
    "gc8_csuite_signoff": "PASS",
    "gc9_incident_response": "PASS",
    "gc10_checkpoint": "PASS",
    "gc11_monitoring": "PASS",
    "gc12_branch_cleanup": "PASS"
  },
  "panel_signoffs": {
    "cpo": "Marcus Tran-Yoshida",
    "cdo": "Yuki Tanaka-Chen",
    "cto": "Dr. Kenji Nakamura",
    "cio": "Dr. Priya Mehta",
    "cso": "Dr. Sarah Chen",
    "ctol": "Dr. Amara Osei-Mensah",
    "vp_mobile": "Marcus Andersson",
    "vp_quality": "Aisha Patel"
  },
  "release_decision": "APPROVED | NOT APPROVED",
  "release_decision_by": "User",
  "sis_oi_003": "CLOSED",
  "open_items_deferred": ["OI-9B-02", "OI-9B-03"],
  "aab_path": "app/build/outputs/bundle/release/app-release.aab",
  "test_count": 169,
  "p0_defects": 0,
  "p1_defects": 0
}
```

---

## 11. Commit Format Reference

All Stage 10 commits must follow the project commit convention:

**Orchestrator commits:**

```
[MAPAPER] <type>(stage-10): <short description>

- <detailed change 1>
- <detailed change 2>
- <detailed change 3>
```

**Agent commits:**

```
agent/<name>: <verb-phrase in imperative mood>

- <detailed change 1>
- <detailed change 2>
```

Types: `docs` · `feat` · `fix` · `chore` · `monitoring` · `audit`

Single-line commits with no body are a **P2 defect** per AGENTS.md §8.5.

---

## 12. Questions for CEO + Client

Before execution begins, the following questions are raised for clarification:

| ID    | Question                                                                                                                                                                                                                                                                  | Raised By  |
| :---- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | :--------- |
| Q-10A | Should ADB screenshots in Phase 10A be taken on the Pixel Fold AVD (inner screen expanded) or a phone AVD (Pixel 8 Pro)? The prototype was designed for both form factors.                                                                                                | CTO        |
| Q-10B | Who holds the release keystore after generation — Party A or the Company CTO? Confirm secure storage location outside the git repository.                                                                                                                                 | CSO        |
| Q-10C | For Google Play submission: does Party A already have a Play Console developer account configured, or does one need to be created?                                                                                                                                        | CPO        |
| Q-10D | Is the Privacy Policy to be hosted at a Party A URL, or should we include the PRIVACY-POLICY.md as an in-app document?                                                                                                                                                    | CLO + CPO  |
| Q-10E | Stage 9.5 requires a minimum 5-day physical beta per the pipeline template. Client has authorized Stage 10 entry, but should the dogfood be conducted on physical devices (Party A's hardware) or is emulator-based dogfood accepted as the formal Stage 9.5 fulfillment? | VP Quality |

---

## 13. Approvals Required Before Execution

**This plan requires explicit approval from both the CEO and the Client before any Phase 10-PRE
or Phase 10A work begins.**

Per `AGENTS.md` §3.2 and `CLAUDE.md` §1: Stage 10 is a User Approval gate. The plan is presented
here; execution waits.

| Sign-off | Person     | Status     |
| :------- | :--------- | :--------- |
| CEO      | Peter Chen | ⏳ PENDING |
| Client   | Party A    | ⏳ PENDING |

---

_Plan authored by CTO Dr. Kenji Nakamura · VP Mobile Marcus Andersson_  
_Authority: `company/pipeline/mobile-development/pipeline.md` §Stage 10 · `CLAUDE.md` §9_  
_Prettier formatting applied_

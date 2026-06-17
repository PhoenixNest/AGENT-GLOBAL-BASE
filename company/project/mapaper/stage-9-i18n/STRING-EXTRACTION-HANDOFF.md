# MAPAPER — Stage 9 String Extraction Handoff

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)  
**Stage:** 9 — Internationalization Engineering · Phase A (String Extraction Validation)  
**Document:** STRING-EXTRACTION-HANDOFF.md v1.0  
**Author:** Dario Esposito — Localization Engineer · R&D Department  
**Date:** 2026-06-16  
**Worktree Branch:** `agent/dario/stage9-string-audit`  
**Entry Commit:** `ff3c463` (STAGE-9-IMPLEMENTATION-PLAN.md)  
**Audit Commit:** `2e26075` (translatable metadata fixes applied)

> **Pipeline authority:** `company/pipeline/mobile-development/pipeline.md` §Stage 9  
> **Template:** `company/pipeline/mobile-development/templates/stage-9-i18n/STRING-EXTRACTION-HANDOFF.md`  
> **Recipient:** CTO-L Dr. Amara Osei-Mensah — for Language Translation Module Phase 1/3/4/5

---

## §1 — Extraction Summary

### 1.1 String Count Metrics

| Module          | Resource File                                  | Total Keys | Non-Translatable | Translatable | Format-Arg Strings |
| :-------------- | :--------------------------------------------- | :--------- | :--------------- | :----------- | :----------------- |
| `:app`          | `app/src/main/res/values/strings.xml`          | 1          | 1                | 0            | 0                  |
| `:presentation` | `presentation/src/main/res/values/strings.xml` | 172        | 12               | 160          | 15                 |
| **TOTAL**       |                                                | **173**    | **13**           | **160**      | **15**             |

### 1.2 Non-Translatable String Inventory (Complete)

| #   | Module          | Key                           | Value                                    | Reason                                   | Status             |
| :-- | :-------------- | :---------------------------- | :--------------------------------------- | :--------------------------------------- | :----------------- |
| 1   | `:app`          | `app_name`                    | `"Mapaper"`                              | Brand name — must not be translated      | ✅ Fixed (Stage 9) |
| 2   | `:presentation` | `map_attribution_chip`        | `"© Mapbox · © OpenStreetMap"`           | Legal attribution — Mapbox ToS           | ✅ Fixed (Stage 9) |
| 3   | `:presentation` | `settings_attribution_label`  | `"© Mapbox · © OpenStreetMap"`           | Legal attribution — Mapbox ToS           | ✅ Fixed (Stage 9) |
| 4   | `:presentation` | `settings_version_value`      | `"1.0.0"`                                | Version number — not a translatable word | ✅ Fixed (Stage 9) |
| 5   | `:presentation` | `settings_privacy_policy_url` | `"https://www.mapbox.com/legal/privacy"` | URL — pre-existing correct mark          | ✅ Pre-existing    |
| 6   | `:presentation` | `onboarding_wordmark`         | `"MAPAPER"`                              | Brand wordmark — surfaced in audit       | ✅ Fixed (Stage 9) |
| 7   | `:presentation` | `onboarding_pick_attribution` | `"© Mapbox · © OpenStreetMap"`           | Legal attribution — Mapbox ToS           | ✅ Fixed (Stage 9) |
| 8   | `:presentation` | `onboarding_features_f1_icon` | `"🗺"`                                   | Pure emoji — no linguistic content       | ✅ Fixed (Stage 9) |
| 9   | `:presentation` | `onboarding_features_f2_icon` | `"🌅"`                                   | Pure emoji — no linguistic content       | ✅ Fixed (Stage 9) |
| 10  | `:presentation` | `onboarding_features_f3_icon` | `"🎞"`                                   | Pure emoji — no linguistic content       | ✅ Fixed (Stage 9) |
| 11  | `:presentation` | `tutorial_step1_emoji`        | `"🎨"`                                   | Pure emoji — no linguistic content       | ✅ Fixed (Stage 9) |
| 12  | `:presentation` | `tutorial_step2_emoji`        | `"🗺️"`                                   | Pure emoji — no linguistic content       | ✅ Fixed (Stage 9) |
| 13  | `:presentation` | `tutorial_step3_emoji`        | `"📱"`                                   | Pure emoji — no linguistic content       | ✅ Fixed (Stage 9) |

**HC-3 gate result: PASS** — all 13 non-translatable strings are correctly marked with
`translatable="false"`. 12 fixes applied in this stage (11 planned + 1 surfaced in audit:
`onboarding_wordmark`). 1 was pre-existing and correct.

---

## §2 — Platform Resource Files

### 2.1 `:app` Module

| Field              | Value                                        |
| :----------------- | :------------------------------------------- |
| Resource file      | `app/src/main/res/values/strings.xml`        |
| Default locale     | `en` (values/)                               |
| Locale variants    | None (English-only at v1.0)                  |
| Key count          | 1                                            |
| ADR-005 compliance | ✅ (app-level identifier — taxonomy applies) |

### 2.2 `:presentation` Module

| Field              | Value                                          |
| :----------------- | :--------------------------------------------- |
| Resource file      | `presentation/src/main/res/values/strings.xml` |
| Default locale     | `en` (values/)                                 |
| Locale variants    | None (English-only at v1.0 per Q-LANG-1)       |
| Key count          | 172                                            |
| ADR-005 compliance | ⚠️ P2 variance (see §3)                        |

### 2.3 Plurals Resources

| Finding               | Detail                                                                                      |
| :-------------------- | :------------------------------------------------------------------------------------------ |
| `plurals.xml` exists  | No — not found in either module                                                             |
| Count-bearing strings | `search_results_header` = `"RESULTS (%1$d)"` — singular/plural grammar ambiguity at count=1 |
| Classification        | P3 — grammar polish; English-only v1.0 not affected in practice                             |
| Remediation           | `plurals.xml` deferred to v1.1+ when Chinese/Japanese/Korean/French require plural forms    |

### 2.4 Missing Locale Directories (Expected)

No `values-zh/`, `values-ja/`, `values-ko/`, or `values-fr/` directories exist.
This is **expected and correct** per Q-LANG-1 (Party A confirmed, PRD §8.1).
English-only at v1.0. Locale directories to be added in v1.1+ when translation production begins.

---

## §3 — Key Taxonomy Compliance Audit (ADR-005 / HC-2)

### 3.1 ADR-005 Specification

ADR-005 defines: `<feature>_<screen>_<element>` conceptual pattern (underscores in XML).

**Canonical examples from ADR-005:**

| ADR-005 Canonical Key                     | Production Implementation Key      |
| :---------------------------------------- | :--------------------------------- |
| `filter_strip_label_cinematic`            | `filter_cinematic_label`           |
| `landmark_panel_title`                    | `panel_landmark_title`             |
| `settings_sheet_toggle_auto_light_preset` | `settings_auto_light_preset_label` |

### 3.2 Variance Classification

| Item                  | Detail                                                                             |
| :-------------------- | :--------------------------------------------------------------------------------- |
| Scope of variance     | Production `:presentation` keys use a condensed pattern vs. ADR-005 canonical spec |
| Pattern in production | `<feature>_<element>` or `<screen>_<feature>_<element>` (condensed, consistent)    |
| Pattern in ADR-005    | `<feature>_<screen>_<element>` (full three-part)                                   |
| Stage detected        | Stage 5 Development (production implementation)                                    |
| Stages reviewed at    | Stage 6 (Architecture Review) — not flagged as blocking defect                     |
|                       | Stage 8 (Integrity Verification) — not flagged as blocking defect                  |
| Functional impact     | None — all keys are unique, consistent, and correctly referenced                   |
| HC-2 gate result      | **P2 — documented; not blocking**                                                  |

### 3.3 Remediation Path

**Decision:** File an `ADR-005-addendum` after Stage 9 that formally accepts the production
key set as canonical. The addendum will: (a) document the condensed pattern actually used,
(b) note that all keys are correctly referenced in Kotlin via `R.string.<key>`, and (c)
supersede the ADR-005 key inventory table. No key renames at v1.0 (regression risk with ~172
keys involved). Rename deferred to v1.1+ (breaking change — requires coordinated refactor
of all `R.string.*` references in Kotlin composables).

---

## §4 — Format Specifier Validation (9B-04)

| Check                                                  | Result                                                      |
| :----------------------------------------------------- | :---------------------------------------------------------- |
| Total strings with runtime parameters                  | 15                                                          |
| Positional notation (`%1$s`, `%2$s`, `%1$d`, `%1$.4f`) | 15 / 15 — ALL PASS                                          |
| Bare notation (`%s`, `%d`) found                       | 0                                                           |
| HC-2 format result                                     | **PASS** — all format specifiers are Android-i18n compliant |

### 4.1 Format-Argument String Inventory

| Key                                    | Pattern                               | Arg Count | Notes                                   |
| :------------------------------------- | :------------------------------------ | :-------- | :-------------------------------------- |
| `map_nameplate_coordinates_format`     | `%1$.4f, %2$.4f`                      | 2         | lat/lng — float precision               |
| `map_nameplate_est_format`             | `Est. %1$s`                           | 1         | established year                        |
| `panel_landmark_visitors_format`       | `%1$sM visitors/yr`                   | 1         | visitor count                           |
| `panel_landmark_pax_format`            | `%1$sM pax/yr`                        | 1         | transport pax count                     |
| `panel_landmark_detail_height_value`   | `%1$s m`                              | 1         | height value                            |
| `search_results_header`                | `RESULTS (%1$d)`                      | 1         | result count (see §2.3 for plural note) |
| `filter_chip_description`              | `Apply %1$s filter`                   | 1         | filter display name                     |
| `filter_chip_active_description`       | `Apply %1$s filter, currently active` | 1         | filter display name                     |
| `landmark_row_description`             | `%1$s, %2$s`                          | 2         | name, country                           |
| `onboarding_landmark_tile_description` | `%1$s, %2$s`                          | 2         | name, country                           |
| `onboarding_landmark_tile_selected`    | `%1$s, %2$s, selected`                | 2         | name, country                           |
| `save_target_chip_description`         | `%1$s`                                | 1         | target label                            |
| `save_target_chip_selected`            | `%1$s, selected`                      | 1         | target label                            |
| `tutorial_overlay_description`         | `Tutorial step %1$d of 3`             | 1         | step index                              |

---

## §5 — HC-1 Hardcoded String Scan (9B-01)

| Scan scope              | All `*.kt` files under `codebase/` (main source only; test/androidTest excluded)         |
| :---------------------- | :--------------------------------------------------------------------------------------- |
| Patterns checked        | `Text("literal")`, `contentDescription = "literal"`, `placeholder = { Text("literal") }` |
| Findings in main source | 0                                                                                        |
| Test/preview finding    | `SearchSheet.kt:136` — `@Preview` function (not production code; excluded)               |
| HC-1 gate result        | **PASS** — zero hardcoded strings in production Kotlin source                            |

The `HardcodedText` lint rule (ADR-005, CI-blocking since Stage 4) confirms this gate
has been maintained throughout Stages 5–8.

---

## §6 — Outstanding Issues

| ID       | Severity | Description                                                                                                     | Remediation                                                                                                                                                                                        |
| :------- | :------- | :-------------------------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| OI-9B-01 | P2       | ADR-005 key taxonomy variance — production condensed pattern vs. canonical spec                                 | ADR-005-addendum after Stage 9 gate closure                                                                                                                                                        |
| OI-9B-02 | P3       | No `plurals.xml` — `search_results_header` has grammar ambiguity at count=1                                     | Deferred to v1.1+ with locale addition                                                                                                                                                             |
| OI-9B-03 | P3       | `settings_light_preset_dawn/day/dusk/night` contain emoji (`🌅`, `☀️`, `🌆`, `🌙`) mixed with translatable text | Note: mixed emoji+text strings are intentionally translatable — the text portion ("Dawn", "Day", etc.) requires translation at v1.1+; the emoji are decorative and locale-agnostic. No fix needed. |

---

## §7 — Handoff Certification

### 7A — Localization Engineer Sign-Off (Dario Esposito)

I certify that:

1. A complete hardcoded string scan was performed across all production Kotlin source files (HC-1 PASS).
2. All 173 string keys were audited against ADR-005 taxonomy (HC-2 result: P2 variance documented at OI-9B-01).
3. All 13 non-translatable strings are correctly marked with `translatable="false"` (HC-3 PASS — 12 fixes applied, 1 pre-existing confirmed).
4. All 15 format-argument strings use positional notation (`%1$s`/`%1$d`/`%1$.4f`) — Android i18n compliant.
5. `assembleDebug` BUILD SUCCESSFUL and `testDebugUnitTest` PASS after all changes (worktree build 2026-06-16).
6. The English `values/strings.xml` source files are complete and ready for CTO-L LTM Phase 1/3/4/5 review.
7. No `values-zh/`, `values-ja/`, `values-ko/`, or `values-fr/` directories are required at v1.0 (Q-LANG-1).

**Signed:** Dario Esposito — Localization Engineer  
**Date:** 2026-06-16  
**Branch:** `agent/dario/stage9-string-audit`  
**Audit commit:** `2e26075`

---

### 7B — Reserved: CPO / CDO / CTO Structural Review Sign-Offs

> _To be completed by Phase 9C structural review agents (CPO/CDO/CTO worktrees)._

**CPO Marcus Tran-Yoshida:** PASS — all PRD feature screens covered by string inventory (173 keys); no translation gaps identified · 2026-06-17  
**CDO Yuki Tanaka-Chen:** ✅ PASS — All 14 filter labels match Filter Style Guide v1.1 canonical order and names exactly; all 5 brand/attribution strings correctly marked `translatable="false"`; UI copy voice consistent with Cartographic Luxe v2.0 across all 7 surfaces. OI-9B-03 P3 noted (mixed emoji+text light presets), no CDO action required at v1.0. Full review: `CDO-REVIEW-MEMO.md` — Signed: Yuki Tanaka-Chen, CDO, 2026-06-17  
**CTO Dr. Kenji Nakamura:** PASS — OI-9B-01 P2 confirmed non-blocking; all 15 format specifiers positional; infrastructure ready for CTO-L LTM Phase 1/3/4/5 · 2026-06-17

---

### 7C — Reserved: CTO-L Translation Verification

> _To be completed by CTO-L Dr. Amara Osei-Mensah in Phase 9D after Phase 9C sign-offs._

**CTO-L Dr. Amara Osei-Mensah:** ✅ PASS — LTM Phases 1/3/4/5 applied; English source (160 translatable strings, 13 non-translatable) complete and structurally correct; zero hardcoded strings; all format specifiers positional; brand names verified; Phase 2 waived per Q-LANG-1 (English-only v1.0); P2/P3 issues non-blocking. Full report: `TRANSLATION-VERIFICATION-REPORT.md` — Signed: Dr. Amara Osei-Mensah, CTO-L, 2026-06-17

---

## Appendix A — Translation Package for TMS (v1.1+ Only)

At v1.0, no Translation Management System (TMS) engagement is required (Q-LANG-1).

When v1.1+ translation production begins, the following strings constitute the **translatable
source set** for each target locale:

| Target Locale   | String Count | Resource Directory to Create           |
| :-------------- | :----------- | :------------------------------------- |
| Chinese (zh-CN) | 160          | `presentation/src/main/res/values-zh/` |
| Japanese (ja)   | 160          | `presentation/src/main/res/values-ja/` |
| Korean (ko)     | 160          | `presentation/src/main/res/values-ko/` |
| French (fr)     | 160          | `presentation/src/main/res/values-fr/` |

> Note: The 13 `translatable="false"` strings are excluded from TMS extraction automatically
> by Android's string extraction tooling (`aapt2`). The 160 remaining translatable strings
> are the source set for all future locale additions.

---

_Document authority: `company/pipeline/mobile-development/pipeline.md` §Stage 9_  
_Template: `company/pipeline/mobile-development/templates/stage-9-i18n/STRING-EXTRACTION-HANDOFF.md`_

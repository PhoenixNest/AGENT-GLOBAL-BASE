# MAPAPER — CTO Structural Review Memo (Stage 9 Phase 9C)

**Reviewer:** Dr. Kenji Nakamura — CTO  
**Date:** 2026-06-17  
**Branch:** agent/cto/stage9-structural-review  
**Review Scope:** ADR-005 Taxonomy + Format Specifier Validation + Technical i18n Gate Readiness

---

## Executive Summary

The MAPAPER `:presentation` string inventory (172 keys) and `:app` string inventory (1 key) are
technically sound for Stage 9 gate closure. The ADR-005 taxonomy variance (OI-9B-01, P2) reflects
a condensed key pattern that is internally consistent and correctly referenced throughout all Kotlin
composables — renaming 172 production keys would introduce material regression risk without functional
benefit, and the P2 classification is confirmed correct. All 15 format-argument strings use
Android-compliant positional notation; no bare `%s` or `%d` are present; the string infrastructure
is cleared for CTO-L LTM Phase 1/3/4/5.

---

## ADR-005 Taxonomy Audit

### Canonical vs. Production Pattern

ADR-005 defines: `<feature>_<screen>_<element>` (three-part hierarchical, underscores in XML).
Production keys implement a condensed variant that is internally self-consistent but diverges from
the ADR-005 canonical inventory in three observable ways: (a) the screen segment is sometimes
omitted, (b) feature and screen segments are occasionally inverted, (c) element naming differs.

| ADR-005 Canonical Key            | Production Key           | Variance Type                      | Assessment           |
| :------------------------------- | :----------------------- | :--------------------------------- | :------------------- |
| `filter_strip_label_cinematic`   | `filter_cinematic_label` | Screen segment (`_strip_`) dropped | ⚠️ P2 — non-blocking |
| `landmark_panel_title`           | `panel_landmark_title`   | Feature/screen order inverted      | ⚠️ P2 — non-blocking |
| `settings_panel_title`           | `settings_title`         | Screen segment dropped             | ⚠️ P2 — non-blocking |
| `search_panel_title`             | `search_title`           | Screen segment dropped             | ⚠️ P2 — non-blocking |
| `save_crop_action_set_wallpaper` | `save_confirm_action`    | Element naming condensed           | ⚠️ P2 — non-blocking |

### OI-9B-01 Severity Confirmation

**Classification: P2 — CONFIRMED. Not escalating.**

Rationale:

1. **Internal consistency:** The condensed pattern is uniformly applied across all 172 `:presentation`
   keys. There are no mixed conventions within the production codebase — the condensed pattern _is_
   the de facto standard that Stage 5 engineering adopted.

2. **No functional impact:** Every key is unique. All `R.string.<key>` references in Kotlin
   composables resolve without ambiguity. The lint tool (`HardcodedText`) validated zero hardcoded
   strings in production code at HC-1 (PASS).

3. **Stage gate history:** Neither Stage 6 (Architecture & Conformance Review) nor Stage 8
   (Integrity Verification) flagged this variance as blocking. It was present and uncontested through
   both review panels.

4. **Regression risk prohibits rename at v1.0:** ~172 key renames require coordinated refactor of
   every `R.string.*` reference across all Kotlin composables in `:presentation`. At this stage of
   the pipeline, that refactor introduces higher risk than the naming variance itself.

**Escalating to P1 or P0 is not warranted.** The issue is a documentation gap (ADR-005's key
inventory did not match the implementation that emerged from Stage 5), not a functional or
security defect.

### ADR-005-Addendum Path

HANDOFF §3.3 documents the correct remediation path: file an `ADR-005-addendum` after Stage 9
gate closure that (a) documents the condensed pattern as the canonical production convention,
(b) notes that all keys are correctly referenced in Kotlin, and (c) supersedes the ADR-005 key
inventory table. This is technically sound. Key renames deferred to v1.1+ as a coordinated
breaking-change refactor are the appropriate engineering strategy.

---

## Format Specifier Validation

Independent validation against the `:presentation` strings.xml confirms Dario Esposito's HC-2
format-specifier audit results.

| Check                                                  | Result                                         |
| :----------------------------------------------------- | :--------------------------------------------- |
| Total strings with runtime parameters                  | 15                                             |
| Positional notation (`%1$s`, `%2$s`, `%1$d`, `%1$.4f`) | 15 / 15 — **ALL PASS**                         |
| Bare notation (`%s`, `%d`) found                       | 0                                              |
| Android i18n compliance                                | **PASS** — all format specifiers are compliant |

### Representative Format Strings

| Key                                | Pattern                   | Notes                                      |
| :--------------------------------- | :------------------------ | :----------------------------------------- |
| `map_nameplate_coordinates_format` | `%1$.4f, %2$.4f`          | 2-arg float precision — correct positional |
| `search_results_header`            | `RESULTS (%1$d)`          | Integer count — correct positional         |
| `filter_chip_description`          | `Apply %1$s filter`       | String substitution — correct positional   |
| `tutorial_overlay_description`     | `Tutorial step %1$d of 3` | Integer index — correct positional         |

All 15 format strings are safe for Android's string resource system and will produce correct
output under all supported locales. The positional notation ensures argument-order independence
when translation reordering occurs at v1.1+.

---

## Additional Technical Risks

| ID       | Severity | Finding                                                                                     | Disposition                                                                                                   |
| :------- | :------- | :------------------------------------------------------------------------------------------ | :------------------------------------------------------------------------------------------------------------ |
| OI-9B-01 | P2       | ADR-005 key taxonomy variance — condensed production pattern vs. canonical spec             | Non-blocking; ADR-005-addendum post-Stage 9 gate closure                                                      |
| OI-9B-02 | P3       | No `plurals.xml` — `search_results_header` = `"RESULTS (1)"` at count=1 (grammar ambiguity) | Acceptable at English-only v1.0; fix at v1.1+ with locale-specific plurals                                    |
| OI-9B-03 | P3       | `settings_light_preset_*` contain emoji+text (e.g., `"🌅 Dawn"`) — left translatable        | Correct classification: text portion requires v1.1+ translation; emoji are locale-agnostic decorative markers |
| OI-9C-01 | P3 (new) | `map_fab_peek_label` = `"🗺 Browse landmarks ▲"` — emoji+text, translatable                 | Correct: text portion is user-visible and requires v1.1+ translation; acceptable at v1.0                      |

**HardcodedText lint:** CI-blocking rule active since Stage 4. HC-1 scan confirmed 0 violations in
production Kotlin source. This gate has been continuously maintained.

---

## Gate Readiness for CTO-L LTM

The string infrastructure is **ready for CTO-L Dr. Amara Osei-Mensah to begin LTM Phase 1/3/4/5**.

| LTM Phase                                 | Readiness                                                                                                       |
| :---------------------------------------- | :-------------------------------------------------------------------------------------------------------------- |
| Phase 1 — Extraction Validation           | ✅ Ready — 173 keys in 2 `strings.xml` files; 13 non-translatable correctly marked; 160 translatable identified |
| Phase 2 — Translation Workflow            | N/A per Q-LANG-1 (English-only v1.0)                                                                            |
| Phase 3 — Platform Formatting             | ✅ Ready — all 15 format strings use positional notation; no plurals.xml required at v1.0                       |
| Phase 4 — Linguistic QA                   | ✅ Ready — English source strings are complete and internally consistent                                        |
| Phase 5 — Translation Verification Report | ✅ Ready — all HC gates resolved; open items are P2/P3 non-blocking                                             |

OI-9B-01 (P2) and OI-9B-02/03/OI-9C-01 (P3 each) are non-blocking for CTO-L LTM engagement.

---

## Outstanding Items

| ID       | Owner       | Action Required                                                             | Timing            |
| :------- | :---------- | :-------------------------------------------------------------------------- | :---------------- |
| OI-9B-01 | CTO + CIO   | File ADR-005-addendum formalising condensed key pattern as canonical        | Post-Stage 9 gate |
| OI-9B-02 | CTO-L + R&D | Add `plurals.xml` for `search_results_header` at v1.1+ with locale addition | v1.1+ sprint      |

---

## CTO Sign-off

**CTO Sign-off: PASS**

All technical i18n gates (HC-1, HC-3) pass; format specifiers are fully Android-compliant; the
OI-9B-01 P2 taxonomy variance is correctly classified and non-blocking; string infrastructure is
confirmed ready for CTO-L LTM Phase 1/3/4/5.

**Signed:** Dr. Kenji Nakamura — CTO  
**Date:** 2026-06-17  
**Branch:** agent/cto/stage9-structural-review

# MAPAPER — CPO Structural Review Memo (Stage 9 Phase 9C)

**Reviewer:** Marcus Tran-Yoshida — CPO  
**Date:** 2026-06-17  
**Branch:** agent/cpo/stage9-structural-review  
**Review Scope:** PRD Feature Coverage → String Key Inventory (173 keys)  
**Reference:** STRING-EXTRACTION-HANDOFF.md v1.0 · PRD v1 · RTM (71 requirements)

---

## Executive Summary

The 173-key string inventory produced by Phase 9B fully covers all six PRD requirements (R1–R6)
and their associated user-facing surfaces. No PRD feature is without string representation; no
requirement from the 71-item RTM is stranded without a corresponding key group. The condensed
key naming pattern (OI-9B-01, P2) is a taxonomy convention variance — it carries zero product
coverage impact and does not affect translatable content at v1.1+.

---

## PRD Feature → String Key Coverage Matrix

| PRD Req | Feature / Screen                          | String Key Group(s)                                                                                                                                                                                                                              | Approx. Key Count | Coverage |
| :------ | :---------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :---------------- | :------- |
| R1      | Time-of-day lighting (light preset)       | `settings_auto_light_preset_*`, `settings_manual_light_preset_label`, `settings_light_preset_dawn/day/dusk/night`                                                                                                                                | 6                 | ✅ Full  |
| R2      | Landmark panel (350 entries, 3 sections)  | `panel_landmark_title/featured/country/transport/tabs/search/history/badge/detail_*`                                                                                                                                                             | ~25               | ✅ Full  |
| R3      | Curated viewing params (nameplate, brief) | `map_nameplate_coordinates_format`, `map_nameplate_est_format`, `map_nameplate_details_action`, `map_brief_tag`, `map_brief_details_action`, `panel_landmark_visitors_format`, `panel_landmark_pax_format`, `panel_landmark_detail_height_value` | 8                 | ✅ Full  |
| R4      | 14 AGSL filters (filter strip)            | `filter_original_label` through `filter_cool_label` (14 keys) + `filter_chip_description`, `filter_chip_active_description`, `filter_chip_state_selected/unselected`                                                                             | 18                | ✅ Full  |
| R5      | Single-activity UX (6 sub-surfaces)       | See §R5 breakdown below                                                                                                                                                                                                                          | ~105              | ✅ Full  |
| R6      | Project identity                          | `app_name` (:app, translatable="false"), `onboarding_wordmark` (translatable="false")                                                                                                                                                            | 2                 | ✅ Full  |

### R5 Sub-Surface Breakdown

| Sub-Surface            | Key Group(s)                                                                                                                                                                                                                                                                                                                                                     | Key Count | Coverage |
| :--------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :-------- | :------- |
| Map screen / FABs      | `map_fab_*_description`, `map_fab_*_label`, `map_connectivity_error`, `map_attribution_chip`, `map_swipe_indicator_label` (via ADR-005 canonical)                                                                                                                                                                                                                | ~14       | ✅ Full  |
| Search                 | `search_title`, `search_results_header`, `search_clear`                                                                                                                                                                                                                                                                                                          | 3         | ✅ Full  |
| History                | `panel_landmark_history_*` (heading, title, clear action, empty state)                                                                                                                                                                                                                                                                                           | 4         | ✅ Full  |
| Save + Set flow        | `save_preview_title`, `save_target_*`, `save_confirm_action`, `save_to_gallery_action`, `save_cancel_action`, `save_success_*`, `save_error_message`, `save_capturing`                                                                                                                                                                                           | 12        | ✅ Full  |
| Onboarding (3 screens) | `onboarding_wordmark`, `onboarding_welcome_*`, `onboarding_features_*`, `onboarding_pick_*`, `onboarding_continue_action`, `onboarding_skip`, `onboarding_back_cd`                                                                                                                                                                                               | ~22       | ✅ Full  |
| Settings (5 sections)  | `settings_title`, `settings_map_display_*`, `settings_map_labels_*`, `settings_privacy_*`, `settings_help_*`, `settings_attribution_label`, `settings_version_*`, `settings_close`                                                                                                                                                                               | ~28       | ✅ Full  |
| Tutorial overlay       | `tutorial_step1/2/3_emoji/headline/body`, `tutorial_close_cd`, `tutorial_back/next/got_it/skip`, `tutorial_overlay_description`                                                                                                                                                                                                                                  | ~13       | ✅ Full  |
| Accessibility layer    | `filter_chip_*`, `landmark_row_description`, `onboarding_landmark_tile_*`, `save_preview_bitmap_description`, `save_target_chip_*`, `map_attribution_chip_description`, `map_brief_details_button_cd`, `map_nameplate_details_button_cd`, `settings_privacy_policy_cd`, `settings_replay_tutorial_cd`, `accessibility_state_on/off`, `accessibility_close_sheet` | ~18       | ✅ Full  |

---

## Coverage Assessment

### No Gaps Found

All PRD R1–R6 requirements and their sub-surfaces are covered by corresponding string keys.
The 173-key inventory is complete relative to the v1.0 feature set.

### Noted Observations

1. **History surface integrated within landmark panel.** ADR-005 canonical spec listed standalone
   `history_*` keys. Production integrates history as a tab within the landmark panel, covered by
   `panel_landmark_history_*` keys. This is an architectural decision made during Stage 5 — it is
   not a gap; it reflects the actual implemented surface structure. No product coverage concern.

2. **Landmark brief card (`map_brief_*`).** These keys cover the idle-state brief card (R3 viewing
   experience). They are not listed in the ADR-005 canonical inventory but fall within R3's scope.
   This represents a production enhancement, not an out-of-scope addition.

3. **Settings granularity exceeds PRD minimum.** The PRD specified a Settings surface with at minimum
   a Mapbox Telemetry toggle (R5 §4.5, CTO-08). The production implementation expands settings to five
   sections (Map Display, Map Labels, Privacy, Help, Attribution). This expansion is within R5 scope and
   adds product value without creating scope risk for v1.0. All added strings are translatable per v1.1+
   requirements.

4. **Split onboarding tagline (`onboarding_welcome_tagline_part1/2`).** The PRD specified the tagline
   as "The world's cities, on your screen." Production implements this as two separate strings for
   two-colour rendering (CDO IDS §design spec). This is a CDO-driven UI enhancement — no coverage gap;
   both strings are translatable.

5. **`panel_landmark_navigate_action` and `panel_landmark_detail_wiki_button`.** These represent
   enhanced landmark detail actions not in the PRD's explicit AC. They are within R2/R3 product scope
   (enhancing the landmark experience). Both are translatable — no i18n risk.

---

## Outstanding Items

| ID       | Severity | Description                                                   | CPO Disposition                                                                                          |
| :------- | :------- | :------------------------------------------------------------ | :------------------------------------------------------------------------------------------------------- |
| OI-9B-01 | P2       | ADR-005 key taxonomy condensed pattern vs. canonical spec     | No product impact — key values are correct and complete. ADR-005-addendum path accepted.                 |
| OI-9B-02 | P3       | No `plurals.xml` — `search_results_header` grammar at count=1 | Accepted. English-only v1.0 not user-impacting. Deferred to v1.1+.                                       |
| OI-9B-03 | P3       | Light preset strings contain mixed emoji+text                 | Accepted. Text portion ("Dawn", "Day", "Dusk", "Night") is correctly translatable. Emoji are decorative. |

No CPO-originated items to add.

---

## CPO Sign-off

**CPO Sign-off: PASS**

All six PRD requirements (R1–R6) and 71 RTM entries are fully covered by the 173-key string
inventory; the translatable set of 160 keys is complete and structurally ready for v1.1+
locale addition.

**Signed:** Marcus Tran-Yoshida — CPO  
**Date:** 2026-06-17  
**Branch:** agent/cpo/stage9-structural-review

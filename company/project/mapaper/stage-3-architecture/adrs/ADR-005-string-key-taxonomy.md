# ADR-005 — String Key Taxonomy

| Field       | Value                                                               |
| :---------- | :------------------------------------------------------------------ |
| **ID**      | ADR-005                                                             |
| **Status**  | Accepted — Stage 3 · CEO Gate Approved · Technology Decision Locked |
| **Authors** | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta                        |
| **Date**    | 2026-06-05                                                          |
| **Project** | MAPAPER (`io.dev.mapaper`)                                          |

## Context

PRD NFR-LOC-01 mandates zero hardcoded user-visible strings in MAPAPER. All user-facing text must
resolve through `stringResource(R.string.<key>)` (Compose) or `context.getString(R.string.<key>)`
(non-Compose). The `HardcodedText` lint rule is a **build-failing error** from Stage 4 onward.

MAPAPER v1.0 ships in English only (Q-LANG-1, Party A confirmed). However, the key taxonomy must
be designed so that adding further locales at v1.1+ requires only adding translated `values-<locale>/strings.xml`
files — no key renames, no code changes.

This ADR defines the canonical key namespace, the naming convention, the complete key inventory,
and the governance model for string additions.

## Decision

All user-visible strings are stored in `res/values/strings.xml`. Keys follow a
**hierarchical dot-notation** format: `<feature>.<screen>.<element>`.

```
<feature>   — top-level feature domain (landmark, filter, onboarding, etc.)
<screen>    — the screen or panel where the string appears
<element>   — the specific UI element (title, label, hint, action, etc.)
```

Android `plurals` resources (`res/values/plurals.xml`) are used for count-dependent strings.

**Scope of this taxonomy:** user-visible text only. Log tags, JSON field names, `BuildConfig`
constant names, Kotlin string constants, and non-UI identifiers are explicitly out of scope and
must not appear in `strings.xml`.

## Rationale

A flat namespace (e.g., `panel_title`, `filter_vivid_name`) fails at scale: collisions become
likely as the UI grows, and the relationship between a string key and its location in the UI is
not self-evident. The hierarchical `<feature>.<screen>.<element>` convention makes keys
self-documenting, sortable, and trivially searchable in an IDE.

Android's resource system does not natively support dot-notation in resource names (XML attribute
names cannot contain dots). The convention is implemented by replacing dots with underscores in
the actual XML `name` attribute, while the dot-notation serves as the human-readable conceptual
structure documented here. Example: conceptual key `landmark.panel.title` → XML name
`landmark_panel_title`.

## Alternatives Considered

- **Flat namespace:** Rejected. Does not scale beyond ~30 strings without collisions.
- **Screen-prefixed only (`panel_title`, `search_title`):** Rejected. No feature disambiguation
  when multiple features share a screen (e.g., landmark panel inside main map screen).
- **Fully free-form (no convention):** Rejected. Leads to inconsistency and difficulty auditing for
  completeness during i18n at v1.1+.

## Consequences

### Positive

- Keys are self-documenting: `filter_strip_label_cinematic` immediately communicates what the
  string is and where it appears.
- i18n at v1.1+ requires only adding locale-specific `strings.xml` files — zero code changes.
- Lint rule `HardcodedText` can be configured to enforce zero-tolerance from Stage 4 onward.
- CDO Yuki Tanaka-Chen can audit brand voice by scanning a single, well-organized strings file.

### Negative / Trade-offs

- Dot-to-underscore translation introduces a mental context switch. Engineers must remember that
  the conceptual dot-notation maps to underscores in XML. A code-style guide addendum is required.
- Long key names (e.g., `onboarding_hero_pick_section_header_country_landmarks`) reduce readability
  in `strings.xml`. Enforce a max-length guideline of 60 characters for XML names.

## Implementation Notes

### Naming Convention

| Concept               | Convention                                    | Example                             |
| :-------------------- | :-------------------------------------------- | :---------------------------------- |
| Regular string        | `<feature>_<screen>_<element>`                | `landmark_panel_title`              |
| Plural string         | `<feature>_<screen>_<element>` in plurals.xml | `landmark_panel_count`              |
| Accessibility label   | `a11y_<feature>_<element>_description`        | `a11y_filter_cinematic_description` |
| Action / button label | `<feature>_<screen>_action_<verb>`            | `save_crop_action_set_wallpaper`    |
| Error / empty state   | `error_<feature>_<state>`                     | `error_landmark_panel_empty`        |
| Settings item         | `settings_<item>_<part>`                      | `settings_telemetry_label`          |

### Complete Key Inventory

#### `app_*`

| XML Name   | Conceptual Key | English v1.0 |
| :--------- | :------------- | :----------- |
| `app_name` | `app.name`     | MAPAPER      |

#### `onboarding_*`

| XML Name                                  | English v1.0                                                            |
| :---------------------------------------- | :---------------------------------------------------------------------- |
| `onboarding_welcome_headline`             | The world's cities, on your screen                                      |
| `onboarding_welcome_body`                 | Explore 350 hand-curated landmarks and set your perfect wallpaper.      |
| `onboarding_welcome_action_get_started`   | Get Started                                                             |
| `onboarding_welcome_action_skip`          | Skip                                                                    |
| `onboarding_permissions_headline`         | Set any wallpaper with one tap                                          |
| `onboarding_permissions_body`             | MAPAPER sets your home and lock screen directly — no extra apps needed. |
| `onboarding_permissions_action_continue`  | Continue                                                                |
| `onboarding_permissions_action_skip`      | Skip                                                                    |
| `onboarding_hero_headline`                | Pick your first landmark                                                |
| `onboarding_hero_body`                    | Choose a city to begin.                                                 |
| `onboarding_hero_action_skip`             | Skip                                                                    |
| `onboarding_developer_token_headline`     | Developer Token                                                         |
| `onboarding_developer_token_hint`         | pk.eyJ…                                                                 |
| `onboarding_developer_token_action_apply` | Apply                                                                   |

#### `map_*` (main map screen)

| XML Name                    | English v1.0                         |
| :-------------------------- | :----------------------------------- |
| `map_swipe_indicator_label` | Swipe up to explore                  |
| `map_fab_landmark_panel`    | Explore landmarks                    |
| `map_fab_random`            | Random landmark                      |
| `map_fab_save`              | Save as wallpaper                    |
| `map_fab_search`            | Search                               |
| `map_fab_history`           | History                              |
| `map_fab_settings`          | Settings                             |
| `map_attribution_label`     | © Mapbox · © OpenStreetMap           |
| `map_no_connection_title`   | No connection                        |
| `map_no_connection_body`    | Check your connection and try again. |

#### `landmark_*`

| XML Name                             | English v1.0       |
| :----------------------------------- | :----------------- |
| `landmark_panel_title`               | Explore            |
| `landmark_panel_section_featured`    | Featured Cities    |
| `landmark_panel_section_country`     | Country Landmarks  |
| `landmark_panel_section_transport`   | Transportation     |
| `landmark_panel_section_airports`    | Airports           |
| `landmark_panel_section_stations`    | Train Stations     |
| `landmark_panel_badge_premium`       | Premium Detail     |
| `landmark_panel_empty_title`         | No landmarks found |
| `landmark_panel_empty_action_reload` | Reload             |
| `landmark_detail_country_label`      | Country            |
| `landmark_detail_type_country`       | Landmark           |
| `landmark_detail_type_airport`       | Airport            |
| `landmark_detail_type_station`       | Train Station      |

#### `filter_*`

| XML Name                           | English v1.0  |
| :--------------------------------- | :------------ |
| `filter_strip_label_original`      | Original      |
| `filter_strip_label_warm`          | Warm          |
| `filter_strip_label_cinematic`     | Cinematic     |
| `filter_strip_label_cross_process` | Cross-Process |
| `filter_strip_label_faded`         | Faded         |
| `filter_strip_label_vivid`         | Vivid         |
| `filter_strip_label_drama`         | Drama         |
| `filter_strip_label_sepia`         | Sepia         |
| `filter_strip_label_bleach_bypass` | Bleach Bypass |
| `filter_strip_label_tilt_shift`    | Tilt-Shift    |
| `filter_strip_label_vignette`      | Vignette      |
| `filter_strip_label_mono`          | Mono          |
| `filter_strip_label_noir`          | Noir          |
| `filter_strip_label_cool`          | Cool          |

#### `history_*`

| XML Name                    | English v1.0                         |
| :-------------------------- | :----------------------------------- |
| `history_panel_title`       | Recently Viewed                      |
| `history_panel_empty_title` | No history yet                       |
| `history_panel_empty_body`  | Landmarks you view will appear here. |
| `history_entry_type_view`   | Viewed                               |
| `history_entry_type_save`   | Saved                                |

#### `search_*`

| XML Name                           | English v1.0           |
| :--------------------------------- | :--------------------- |
| `search_panel_title`               | Search                 |
| `search_panel_hint`                | City or landmark name… |
| `search_panel_empty_title`         | No results for "%1$s"  |
| `search_panel_empty_action_browse` | Browse all landmarks   |

#### `save_*` (save+set wallpaper flow)

| XML Name                         | English v1.0                                |
| :------------------------------- | :------------------------------------------ |
| `save_crop_title`                | Preview & Crop                              |
| `save_crop_target_both`          | Home + Lock Screen                          |
| `save_crop_target_home`          | Home Screen Only                            |
| `save_crop_target_lock`          | Lock Screen Only                            |
| `save_crop_action_set_wallpaper` | Set Wallpaper                               |
| `save_crop_action_cancel`        | Cancel                                      |
| `save_success_toast`             | Wallpaper set! Also saved to your gallery.  |
| `save_error_wallpaper_toast`     | Could not set wallpaper — please try again. |
| `save_error_gallery_toast`       | Could not save to gallery.                  |

#### `settings_*`

| XML Name                          | English v1.0                                  |
| :-------------------------------- | :-------------------------------------------- |
| `settings_panel_title`            | Settings                                      |
| `settings_telemetry_label`        | Mapbox Telemetry                              |
| `settings_telemetry_description`  | Share usage data with Mapbox to improve maps. |
| `settings_telemetry_privacy_link` | Privacy Policy                                |
| `settings_app_version_label`      | Version                                       |

#### `error_*`

| XML Name                    | English v1.0             |
| :-------------------------- | :----------------------- |
| `error_landmark_load_title` | Could not load landmarks |
| `error_landmark_load_body`  | Please restart the app.  |
| `error_generic_title`       | Something went wrong     |
| `error_generic_retry`       | Try again                |

#### `a11y_*` (accessibility content descriptions)

| XML Name                                | English v1.0                               |
| :-------------------------------------- | :----------------------------------------- |
| `a11y_landmark_row_description`         | %1$s, %2$s                                 |
| `a11y_filter_chip_description`          | %1$s filter                                |
| `a11y_filter_chip_selected_description` | %1$s filter, selected                      |
| `a11y_fab_landmark_panel_description`   | Open landmark panel                        |
| `a11y_fab_random_description`           | Go to random landmark                      |
| `a11y_fab_save_description`             | Save current view as wallpaper             |
| `a11y_fab_search_description`           | Search landmarks                           |
| `a11y_fab_history_description`          | View recently seen landmarks               |
| `a11y_fab_settings_description`         | Open settings                              |
| `a11y_map_attribution_description`      | Map attribution — Mapbox and OpenStreetMap |

### Plural Resources Example

```xml
<!-- res/values/plurals.xml -->
<plurals name="landmark_panel_country_count">
    <item quantity="one">%1$d landmark</item>
    <item quantity="other">%1$d landmarks</item>
</plurals>
```

### Governance

- **CDO Yuki Tanaka-Chen** has review authority over all display-facing strings (brand voice,
  tone, capitalization). Any new string added to `strings.xml` requires CDO review before Stage 6.
- **CTO Dr. Kenji Nakamura** has authority over the key namespace structure.
- **Android Lead** is responsible for enforcing the `HardcodedText` lint rule from Stage 4 onward.
- Keys added after Stage 3 gate approval do not require a new ADR but must conform to this taxonomy.
  New keys that introduce a new namespace prefix (new `<feature>`) require CTO written approval.

## Immutability Note

This ADR is locked on CEO gate approval at Stage 3. Any change to the decisions herein after CEO
approval requires a new ADR and a full Stage 3 re-entry (Technology Decision Lock — pipeline rule
§9 Rule 5).

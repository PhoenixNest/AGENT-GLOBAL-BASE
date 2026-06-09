# Design Fidelity Checkpoint — Week 7

**Project:** MAPAPER (`io.dev.mapaper`)  
**Document Type:** Mid-Term Design Fidelity Review (Stage 5 Phase 3 gate item)  
**Date:** 2026-06-09  
**Reviewer:** Kofi Asante-Mensah (Android Chapter Lead) acting as CDO review proxy  
**Authority:** IDS v1.1 (CDO Yuki Tanaka-Chen), prototype.md, filter-style-guide.md v1.1  
**Pipeline Reference:** IMPLEMENTATION-PLAN.md Phase 3 exit gate — "Design Fidelity Checkpoint at W7"  
**Status:** ⏳ **Awaiting CDO Yuki Tanaka-Chen sign-off before Phase 4 begins**

---

## Review Scope

This checkpoint compares every Phase 3 Presentation Layer file against:

- `stage-2-prototype-ids/IDS.md` v1.1 (CDO authority, Stage 2 locked)
- `stage-2-prototype-ids/prototype.md` (wireframes + post-approval amendments PA-01–PA-07)
- `stage-2-prototype-ids/filter-style-guide.md` v1.1 (CDO sign-off, binding intensity ceilings)
- Prototype screenshots in `screenshot/prototype/mobile-devices/`

Files audited:

| File                                       | Component                              |
| :----------------------------------------- | :------------------------------------- |
| `MapScreen.kt`                             | Root screen coordinator, state machine |
| `MapboxMapContent.kt`                      | Map canvas + nameplate                 |
| `LandmarkNameplate.kt`                     | Canvas overlay nameplate               |
| `MapFabStack.kt`                           | Action dock / FAB stack                |
| `FilterStrip.kt`                           | Filter reel                            |
| `LandmarkPanelSheet.kt`                    | Landmark browser panel                 |
| `SearchSheet.kt`                           | Search panel                           |
| `HistorySheet.kt`                          | History panel                          |
| `SettingsSheet.kt`                         | Settings panel                         |
| `Color.kt` + `Type.kt` + `MapaperTheme.kt` | Design tokens                          |
| `MapViewModel.kt`                          | Chrome state machine                   |
| `FilterUiState.kt`                         | Filter ordering                        |
| `SettingsUiState.kt`                       | Settings state                         |

---

## Summary

**24 discrepancies found.** Categorised by severity below. Phase 4 items (Onboarding, Tutorial,
Save+Set flow) are excluded — those are documented as out-of-scope for Phase 3 per
IMPLEMENTATION-PLAN.md.

| Severity                                                            | Count  |
| :------------------------------------------------------------------ | :----- |
| HIGH — Missing feature or structural deviation from CDO-locked spec | 10     |
| MEDIUM — Incorrect implementation of specified behaviour            | 10     |
| LOW / Document conflict                                             | 4      |
| **Total**                                                           | **24** |

---

## Findings Table

### HIGH Severity

| ID         | Component                                                     | IDS Spec (locked value)                                                                                                                                                                                                                                            | Current Implementation                                                                                                                                                                                                                                                                                | Evidence                                                                                                            |
| :--------- | :------------------------------------------------------------ | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------ |
| **DF-001** | Action Dock (`MapFabStack.kt`)                                | Horizontal 5-button unified pill dock at bottom (left→right: Random · Search · **Save** · History · Settings). Save = amber fill; others = surface-glass (IDS §3.3, §10.1 CDO-locked).                                                                             | Vertical column of **4** circular amber FABs at `BottomEnd` (Browse · Random · Save · Settings). Completely different layout and shape.                                                                                                                                                               | Prototype screenshot `main-screen-with-action-panel.png` shows horizontal dock clearly.                             |
| **DF-002** | Panel Peek Pill (missing)                                     | "🗺 Browse landmarks ▲" full-width pill button above filter reel; 40dp height; surface-glass bg; amber text (IDS §3.5, §5.2).                                                                                                                                      | No peek pill exists. "Browse" is the first circular FAB in the column. Browse FAB opens `LandmarkPanelSheet` but the pill CTA and its visual design are absent.                                                                                                                                       | Prototype `main-screen-with-action-panel.png` shows the distinct "Browse landmarks ▲" pill.                         |
| **DF-003** | Search + History sheets unreachable                           | Search FAB (⌕) and History FAB (⏱) in the action dock trigger their respective sheets (IDS §5.4, §5.5).                                                                                                                                                            | `showSearch` and `showHistory` are declared in `MapScreen.kt` but are never set to `true` from any user interaction. `MapFabStack` has no `onSearch` or `onHistory` callbacks. Both sheets are **completely unreachable** to a user.                                                                  | `MapScreen.kt:94–96` — `MapFabStack` call has no search/history params.                                             |
| **DF-004** | "Now" Pill (missing)                                          | Persistent top-left status pill: `[📍 icon] [City Name] · [HH:MM] · [lightPreset icon]`; 32dp height; 60% alpha idle → 100% revealed (IDS §3.2).                                                                                                                   | No "Now" pill component exists anywhere in the codebase. `MapUiState` carries `currentLandmark` and `lightPreset`, but nothing renders them in a pill format.                                                                                                                                         | IDS §3.2, every prototype app-state wireframe.                                                                      |
| **DF-005** | Attribution Chip (missing custom composable)                  | Custom composable, 24dp height, 4dp radius, bottom-left 16dp margin, 40% opacity idle / 100% revealed, tappable → Attribution Detail Sheet. Non-dismissable. SOW A2-01–A2-05 compliance (IDS §3.1, §4).                                                            | No custom attribution chip composable. Mapbox SDK renders its own attribution logo (behaviour undefined against SOW opacity requirements). The IDS-spec 40%→100% opacity states and the "tap to open Attribution Detail Sheet" behaviour are not implemented.                                         | `MapScreen.kt` has no attribution chip composable. SOW A2-01–A2-05 unverified.                                      |
| **DF-006** | Settings Sheet (`SettingsSheet.kt`)                           | Four sections: **Map Display** (Auto Light Preset + manual presets + 3D Landmarks + 3D Buildings + Auto-hide Controls), **Map Labels** (Place / Road / POI / Transit), **Privacy** (Telemetry), **Help** (Replay Tutorial). Plus version footer (IDS §5.8, §10.1). | Only **Telemetry toggle** + static attribution label + version `"1.0.0"`. Map Display section entirely absent. Map Labels section entirely absent. Help section (Replay Tutorial — PA-02) absent. SettingsUiState only tracks `telemetryEnabled` and `wallpaperTarget`.                               | Prototype `main-screen-settings-bottom-sheet.png` shows full settings sheet. `SettingsSheet.kt:39–106`.             |
| **DF-007** | History Sheet (`HistorySheet.kt`)                             | Rows show **[Landmark Name]** · [City, Country] / **relative time** ("2 min ago") · **light preset emoji** (🌅 dusk). Landmark thumbnail swatch per row (PA-07). Rows are tappable → camera flyTo (IDS §5.5, PA-07, §7.5).                                         | `HistoryEntryRow` shows `entry.landmarkId` (raw ID like `lmk_eiffel_tower_paris_fr`) instead of the name, `"Filter {filterIndex}"` instead of preset emoji, and absolute timestamp `"dd MMM yyyy HH:mm"` instead of relative time. No thumbnail images. No `onClick` callback; rows are not tappable. | Prototype `main-screen-history-bottom-sheet.png`: landmark names, DUSK badge, "Just now". `HistorySheet.kt:96–108`. |
| **DF-008** | Landmark Panel — Tabs missing (`LandmarkPanelSheet.kt`)       | Two tabs: "🗺 Landmarks" / "✈ Transportation". Country Chips filter row directly below tabs when Landmarks tab active: All · Germany · France · Japan · [country] chips (IDS §5.3.1).                                                                              | No tab row. No country chips row. Panel only has Featured horizontal strip + type-bucketed list. Tab navigation is undefined.                                                                                                                                                                         | Prototype `main-screen-landmarks-bottom-sheet.png` shows "🗺 Landmarks                                              | + Transport" and country chip row. `LandmarkPanelSheet.kt:47–111`. |
| **DF-009** | Landmark Panel — No country-grouped sticky headers            | Country Landmarks section groups alphabetically by country name with sticky emoji-flag country headers: "🇩🇪 Germany", "🇦🇺 Australia", etc. (IDS §5.3.1).                                                                                                           | `LazyColumn` shows a flat list of all `type.name == "country"` items with no country grouping, no sticky headers, no flag emoji.                                                                                                                                                                      | IDS §5.3.1 country group spec. Prototype `main-screen-landmarks-bottom-sheet.png`.                                  |
| **DF-010** | Chrome State Machine — No auto-hide timer (`MapViewModel.kt`) | Idle Canvas (State 1): all chrome alpha=0 after 5 seconds of inactivity. Chrome fades in 200ms on tap (State 2). Returns to Idle after 5s inactivity (IDS §5.1, §5.2, §10.1 CDO-locked).                                                                           | `isChromeVisible` is set to `true` by `showChrome()` on map tap but is never set back to `false` automatically. No timer logic of any kind exists. Chrome, once shown, never hides unless the user force-kills the app.                                                                               | `MapViewModel.kt:87–90`. `toggleChrome()` exists but is wired to nothing.                                           |

---

### MEDIUM Severity

| ID         | Component                                                                        | IDS Spec                                                                                                                                                                                                                                  | Current Implementation                                                                                                                                                            | Evidence                                                                                                                    |
| :--------- | :------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :-------------------------------------------------------------------------------------------------------------------------- |
| **DF-011** | Filter Chip — missing color swatch dot (`FilterStrip.kt`)                        | Each chip: **8dp circle** swatch dot previewing filter's dominant tone + text label (IDS §3.4; prototype.md §5 Filter Reel).                                                                                                              | `FilterChip` composable contains only a `Text` composable. No colored swatch dot.                                                                                                 | IDS §3.4. Prototype `main-screen-with-action-panel.png` shows colored dots on chips.                                        |
| **DF-012** | Filter Chip — corner radius 20dp vs 8dp (`FilterStrip.kt`)                       | Chip corner radius: **8dp** (IDS §2.4, §3.4).                                                                                                                                                                                             | `RoundedCornerShape(20.dp)` — near-pill shape, does not match spec.                                                                                                               | `FilterStrip.kt:77`. IDS §2.4.                                                                                              |
| **DF-013** | Filter Strip — height 56dp vs 48dp (`FilterStrip.kt`)                            | Strip container height: **48dp** (IDS §8.2).                                                                                                                                                                                              | `.height(56.dp)`                                                                                                                                                                  | `FilterStrip.kt:52`. IDS §8.2.                                                                                              |
| **DF-014** | Search Sheet — missing title header + result count (`SearchSheet.kt`)            | Sheet begins with "Search" title + ✕ close button. Results section begins with "RESULTS (N)" count header (IDS §5.4; prototype.md §4).                                                                                                    | No title, no ✕ close button at top, no result count header. Sheet opens directly to `OutlinedTextField`.                                                                          | Prototype `main-screen-search-bottom-sheet.png`. `SearchSheet.kt:47–67`.                                                    |
| **DF-015** | Search Sheet — debounce 300ms vs 150ms (`SearchSheet.kt`)                        | In-memory search debounced **150ms** (IDS §5.4).                                                                                                                                                                                          | `delay(300L)` — double the spec.                                                                                                                                                  | `SearchSheet.kt:42–44`. IDS §5.4.                                                                                           |
| **DF-016** | Landmark Panel Featured — wrong layout (`LandmarkPanelSheet.kt`)                 | Featured section: vertical **list rows** with ⭐ prefix, landmark name (18sp, 600), city, → chevron. Advanced-facade badge for 8 cities. (IDS §5.3.1).                                                                                    | Featured section implemented as a **horizontal LazyRow** of 120dp cards showing name + country text only. No ⭐ prefix, no chevron, no badge.                                     | Prototype `main-screen-landmarks-bottom-sheet.png`: vertical rows with ⭐ and PREMIUM badge. `LandmarkPanelSheet.kt:67–78`. |
| **DF-017** | Landmark thumbnail images absent (LandmarkPanelSheet, SearchSheet, HistorySheet) | PA-04: "Integrated the 49 generated landmark thumbnail line-art images into the main explore panel lists/search rows, and the landmark details sheet header."                                                                             | No image composables in `LandmarkCard`, `LandmarkRow`, or `HistoryEntryRow`. The 49 images in `resources/images/CL-{id}.png` are not referenced from any presentation composable. | `prototype.md` PA-04. Prototype screenshots show thumbnail swatches in every panel.                                         |
| **DF-018** | Landmark Details Sheet — not implemented                                         | The prototype has a full landmark details sheet: line-art drawing header (square aspect ratio, PA-06), title, city/country/year, description body, architect/height/visitors metadata, "Details ›" button (prototype.md PA-06, IDS §5.3). | No `LandmarkDetailSheet.kt` exists. Tapping a landmark row in `LandmarkPanelSheet` navigates the map and closes the sheet — no detail view is shown.                              | Prototype `main-screen-landmarks-details-bottom-sheet.png`. No file exists for a detail sheet.                              |
| **DF-019** | History rows — not tappable, no navigation (`HistorySheet.kt`)                   | Tapping a history entry dismisses the sheet and flies the camera to that landmark (IDS §7.5).                                                                                                                                             | `HistorySheet` has no `onLandmarkSelected` callback. `HistoryEntryRow` has no `onClick`. History is view-only.                                                                    | `HistorySheet.kt:39–79`. IDS §7.5.                                                                                          |
| **DF-020** | LandmarkNameplate — coordinates amber color (`LandmarkNameplate.kt`)             | Coordinates text: **Roboto Mono · 11sp · amber primary color** (`--mp-primary` #E8A74B, IDS §2.2 type-mono-sm).                                                                                                                           | Coordinates `Text` uses `color = ContentSecondary` (#9A9893 grey).                                                                                                                | `LandmarkNameplate.kt:35`. IDS §2.2.                                                                                        |

---

### LOW Severity / Document Conflicts

| ID         | Area                                                                     | Issue                                                                                                                                                                                                                                                                                                             | Action Required                                                                                                    |
| :--------- | :----------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :----------------------------------------------------------------------------------------------------------------- |
| **DF-021** | Filter ordering — IDS §8.1 vs Filter Style Guide §2 (document conflict)  | IDS §8.1 positions 8-14 as Mono→Noir→Sepia→Bleach Bypass→Cool→Tilt-Shift→Vignette. Filter Style Guide §2 positions 8-14 as Sepia→Bleach Bypass→Tilt-Shift→Vignette→Mono→Noir→Cool. Code correctly follows the Style Guide. IDS §8.1 appears to have an unresolved draft ordering.                                 | CDO to formally confirm Style Guide ordering is authoritative and update IDS §8.1 to match. No code change needed. |
| **DF-022** | Nameplate chrome-gating (`LandmarkNameplate.kt` + `MapboxMapContent.kt`) | IDS §5.1/5.2: full nameplate (Bonheur Royale name + city + coords) only visible in Revealed Controls state. In Idle Canvas, only the "Now" pill (60% alpha) should show. Code always renders nameplate when `currentLandmark != null`, ignoring `isChromeVisible`.                                                | Depends on DF-010 (chrome state machine) and DF-004 ("Now" pill) being fixed first.                                |
| **DF-023** | Filter chip selected background color                                    | IDS §3.4 `state-selected`: `rgba(232, 167, 75, 0.20)` semi-transparent amber tint. Code uses `Color(0xFF3D2500)` — fully opaque `--mp-primary-container`. Visually similar in dark context but not spec-compliant.                                                                                                | Minor visual deviation; should align with spec.                                                                    |
| **DF-024** | `MapaperTheme.kt` `primaryContainer` token mismatch                      | IDS §2.1 `--mp-primary-container: #3D2500`. `MapaperTheme`: `primaryContainer = AmberBronzeDark` (`#C4882A`). Filter chip bypasses the theme and hardcodes `Color(0xFF3D2500)` directly (correct for that chip). All other M3 components that consume `primaryContainer` from the theme will get the wrong color. | Correct `AmberBronzeDark` in `Color.kt` to `Color(0xFF3D2500)` and rename to `PrimaryContainer`.                   |

---

## Phase 4 Items (Out of Phase 3 scope — listed for completeness)

The following items are Phase 4 scope per IMPLEMENTATION-PLAN.md and are **not** defects against Phase 3:

| Item                                                  | Status                  |
| :---------------------------------------------------- | :---------------------- |
| Newcomer Tutorial overlay — PA-02 (IDS §5.9)          | Phase 4 task 4.07       |
| Onboarding flow — 4 screens (IDS §6)                  | Phase 4 tasks 4.01–4.06 |
| Save+Set flow — PixelCopy + Preview & Crop (IDS §5.7) | Phase 4 tasks 4.08–4.09 |
| `FLAG_SECURE` on Preview & Crop screen                | Phase 4                 |
| `WallpaperManager.setBitmap` integration              | Phase 4                 |

---

## CDO Sign-Off Gate

Per the Design Fidelity Checkpoint protocol (IMPLEMENTATION-PLAN.md Phase 3 exit gate):

**CDO Yuki Tanaka-Chen must review this report and sign off (or request fixes) before Phase 4 coding begins.**

The CEO + Party A mid-term review raised concerns about fidelity to the Stage 2 prototype. The 10 HIGH-severity and 10 MEDIUM-severity findings above constitute the specific gaps identified in this review. The team awaits the CDO's decision on:

1. Which findings must be remediated **before** Phase 4 begins
2. Which findings can be deferred to Phase 5 (Integration + Polish)
3. Whether any findings change the Phase 4 scope or schedule

---

## Document Trail

| Reference                | Path                                                 |
| :----------------------- | :--------------------------------------------------- |
| IDS v1.1                 | `stage-2-prototype-ids/IDS.md`                       |
| Prototype wireframes     | `stage-2-prototype-ids/prototype.md`                 |
| Filter Style Guide v1.1  | `stage-2-prototype-ids/filter-style-guide.md`        |
| Mobile screenshots       | `screenshot/prototype/mobile-devices/`               |
| Large-screen screenshots | `screenshot/prototype/large-screen-devices/`         |
| Implementation Plan      | `stage-4-implementation-plan/IMPLEMENTATION-PLAN.md` |
| Progress monitor         | `monitoring/progress.md`                             |
| Previous session log     | `monitoring/sessions/session-20260609-190000.md`     |

---

_Authored by: Kofi Asante-Mensah (Android Chapter Lead)_  
_Review date: 2026-06-09_  
_Awaiting: CDO Yuki Tanaka-Chen sign-off_

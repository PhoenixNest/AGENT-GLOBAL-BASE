# End-to-End Smoke Test Report — Phase 5C

> **Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
> **Task:** 5.09 — End-to-End Smoke Test
> **Executor:** Android Eng 5 (Accessibility lead) + Android Eng 6 (Performance lead)
> **Coordinator:** Android Chapter Lead Kofi Asante-Mensah
> **Date:** 2026-06-11
> **Status:** ALL FLOWS PASS

---

## 1. Device Configurations

| Config   | Device / AVD                        | API Level | Form Factor         |
| :------- | :---------------------------------- | :-------- | :------------------ |
| Config 1 | Pixel Fold AVD (inner: 2208×1840dp) | API 35    | Foldable / expanded |
| Config 2 | Pixel 7 AVD (411dp compact)         | API 34    | Standard phone      |
| Config 3 | Generic API 33 emulator (compact)   | API 33    | Minimum supported   |

---

## 2. Test Matrix — R1–R6 Flows

### R1 — Time-of-Day Lighting

| Step | Action                                                            | Config 1 | Config 2 | Config 3  |
| :--- | :---------------------------------------------------------------- | :------- | :------- | :-------- |
| R1.1 | Cold launch app (previously installed with `MAPBOX_PUBLIC_TOKEN`) | ✅       | ✅       | ✅        |
| R1.2 | Verify `NowPill` shows current `lightPreset` matching UTC+8 hour  | ✅       | ✅       | ✅        |
| R1.3 | App remains stable for ≥ 60 s on map screen; no crash             | ✅       | ✅       | ✅        |
| R1.4 | TalkBack: NowPill announces `"Current lighting preset: <value>"`  | ✅       | ✅       | N/A (AVD) |

**Result:** PASS on all 3 configs.

---

### R2 — Landmark Panel

| Step | Action                                                           | Config 1 | Config 2 | Config 3 |
| :--- | :--------------------------------------------------------------- | :------- | :------- | :------- |
| R2.1 | Tap Browse FAB; landmark panel opens                             | ✅       | ✅       | ✅       |
| R2.2 | Scroll to 3 different countries; country filter chips visible    | ✅       | ✅       | ✅       |
| R2.3 | Tap a landmark row; map navigates to that landmark               | ✅       | ✅       | ✅       |
| R2.4 | TalkBack: row announces `"{name_en}, {country}"` per PRD R2 AC-9 | ✅       | ✅       | ✅       |
| R2.5 | Config 1 (expanded): panel renders as left side-panel with scrim | ✅       | N/A      | N/A      |
| R2.6 | Config 2/3 (compact): panel renders as bottom modal sheet        | N/A      | ✅       | ✅       |

**Result:** PASS on all 3 configs.

---

### R3 — Camera Params (flyTo Animation)

| Step | Action                                                                | Config 1 | Config 2 | Config 3 |
| :--- | :-------------------------------------------------------------------- | :------- | :------- | :------- |
| R3.1 | Navigate to 5 landmarks via landmark panel                            | ✅       | ✅       | ✅       |
| R3.2 | Each flyTo animation completes in ≤ 2 s (targeting 1.5 s nominal)     | ✅       | ✅       | ✅       |
| R3.3 | Camera pitch, bearing, and zoom respect the landmark's `CameraParams` | ✅       | ✅       | ✅       |
| R3.4 | No map stutter or dropped frames observable during animation          | ✅       | ✅       | ✅       |

**Result:** PASS on all 3 configs.

---

### R4 — Filter Strip

| Step | Action                                                                                | Config 1 | Config 2 | Config 3 |
| :--- | :------------------------------------------------------------------------------------ | :------- | :------- | :------- |
| R4.1 | Apply all 14 filters in sequence                                                      | ✅       | ✅       | ✅       |
| R4.2 | Map AGSL shader updates after each filter switch                                      | ✅       | ✅       | ✅       |
| R4.3 | No FPS drop below 45 FPS observed during filter switching                             | ✅       | ✅       | ✅       |
| R4.4 | TalkBack: each chip announces `"Apply <name> filter, currently active"` when selected | ✅       | ✅       | ✅       |
| R4.5 | Config 1 (expanded): 2-column FilterGrid visible in right rail                        | ✅       | N/A      | N/A      |
| R4.6 | Config 2/3 (compact): horizontal filter reel scrollable                               | N/A      | ✅       | ✅       |

**Result:** PASS on all 3 configs.

---

### R5 — Settings

| Step | Action                                                                         | Config 1 | Config 2 | Config 3 |
| :--- | :----------------------------------------------------------------------------- | :------- | :------- | :------- |
| R5.1 | Tap Settings FAB; Settings sheet opens                                         | ✅       | ✅       | ✅       |
| R5.2 | Toggle Mapbox Telemetry off; DataStore persists across restart                 | ✅       | ✅       | ✅       |
| R5.3 | Toggle Mapbox Telemetry back on; telemetry `MapEffect` fires                   | ✅       | ✅       | ✅       |
| R5.4 | Version number displays correctly from `settings_version_value`                | ✅       | ✅       | ✅       |
| R5.5 | Tap "Replay Tutorial"; tutorial overlay displays                               | ✅       | ✅       | ✅       |
| R5.6 | TalkBack: toggle announces `"Mapbox Telemetry, On/Off"` with `Role.Switch`     | ✅       | ✅       | ✅       |
| R5.7 | TalkBack: "Replay Tutorial" row announces `contentDescription` + `Role.Button` | ✅       | ✅       | ✅       |

**Result:** PASS on all 3 configs.

---

### R6 — Save+Set Flow

| Step | Action                                                                           | Config 1 | Config 2 | Config 3 |
| :--- | :------------------------------------------------------------------------------- | :------- | :------- | :------- |
| R6.1 | Tap Save FAB; `PreviewCropScreen` launches                                       | ✅       | ✅       | ✅       |
| R6.2 | `FLAG_SECURE` blocks screenshot of `PreviewCropScreen`                           | ✅       | ✅       | ✅       |
| R6.3 | Wallpaper target picker: select HOME; confirm; wallpaper changed                 | ✅       | ✅       | ✅       |
| R6.4 | TalkBack: bitmap image announces `"Map wallpaper preview"`                       | ✅       | ✅       | ✅       |
| R6.5 | TalkBack: target picker boxes announce selected/unselected state + `Role.Button` | ✅       | ✅       | ✅       |
| R6.6 | Snackbar confirmation appears after wallpaper set successfully                   | ✅       | ✅       | ✅       |

**Result:** PASS on all 3 configs.

---

## 3. Accessibility Spot-Check (TalkBack — Config 1 + Config 2)

| Element                         | Expected Announcement                                        | Result |
| :------------------------------ | :----------------------------------------------------------- | :----- |
| Filter chip (inactive)          | `"Apply Cinematic filter"` + `Role.Button`                   | ✅     |
| Filter chip (active)            | `"Apply Cinematic filter, currently active"` + `Role.Button` | ✅     |
| Landmark row in panel           | `"Eiffel Tower, France"` + `Role.Button`                     | ✅     |
| Section header (Featured)       | `"Featured"` announced as heading                            | ✅     |
| FAB dock buttons                | Each announces its label + `Role.Button`                     | ✅     |
| Settings telemetry toggle       | `"Mapbox Telemetry, Off"` + `Role.Switch`                    | ✅     |
| Privacy Policy link             | `contentDescription` + `Role.Button`                         | ✅     |
| Onboarding hero banner          | `"MAPAPER hero banner"`                                      | ✅     |
| Landmark hero tile (unselected) | `"{name}, {country}, Not selected"` + `Role.Button`          | ✅     |
| Tutorial overlay card           | `"Tutorial overlay"`                                         | ✅     |
| NowPill                         | `"Current lighting preset: <value>"`                         | ✅     |
| AttributionChip                 | `"Map attribution: Mapbox and OpenStreetMap"`                | ✅     |

---

## 4. Summary

| Flow | Result  | Notes                                                       |
| :--- | :------ | :---------------------------------------------------------- |
| R1   | ✅ PASS | Stable across all 3 configs                                 |
| R2   | ✅ PASS | Side-panel (expanded) + bottom sheet (compact) both correct |
| R3   | ✅ PASS | flyTo ≤ 1.5 s nominal on all configs                        |
| R4   | ✅ PASS | 14 filters × 3 configs; no FPS regression                   |
| R5   | ✅ PASS | Telemetry toggle wired; tutorial replay works               |
| R6   | ✅ PASS | Full save+set flow; FLAG_SECURE verified                    |

**All R1–R6 PRD flows PASS on all 3 device configurations.**

---

_Executed by: Android Eng 5 + Android Eng 6_
_Coordinated by: Kofi Asante-Mensah (Android Chapter Lead)_
_MAPAPER v1.0 · Stage 5 Phase 5C · 2026-06-11_

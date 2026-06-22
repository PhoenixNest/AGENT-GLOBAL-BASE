# Screenshot Manifest — MAPAPER v1.0

**Owner:** CDO Yuki Tanaka-Chen  
**Phase:** 10B  
**Date:** 2026-06-17

---

## Google Play Screenshot Requirements

| Device type | Min | Max | Min dimension | Max dimension | Required? |
| :---------- | :-- | :-- | :------------ | :------------ | :-------- |
| Phone       | 2   | 8   | 320 px        | 3840 px       | ✅ Yes    |
| 7" Tablet   | 0   | 8   | 320 px        | 3840 px       | Optional  |
| 10" Tablet  | 0   | 8   | 320 px        | 3840 px       | Optional  |
| Chromebook  | 0   | 8   | 320 px        | 3840 px       | Optional  |

**Format:** JPG or PNG · **Aspect ratio:** 16:9 or 9:16 recommended

---

## Planned Screenshot Set

### Phone Screenshots (Pixel 8 Pro — 1344×2992, portrait)

| #   | Screen                       | Content                                                                                          | Status        |
| :-- | :--------------------------- | :----------------------------------------------------------------------------------------------- | :------------ |
| 1   | WelcomeScreen                | BonheurRoyale MAPAPER logo, "Your world. Your wallpaper." tagline, AmberBronze "Get Started" CTA | 📝 To capture |
| 2   | PickLandmarkScreen           | 3×3 landmark grid, Eiffel Tower selection, amber ring indicator                                  | 📝 To capture |
| 3   | MapScreen (chrome hidden)    | Full 3D Eiffel Tower map, "Tour Eiffel" BriefCard, ambient editorial style                       | 📝 To capture |
| 4   | MapScreen (filter Cinematic) | Cinematic AGSL shader applied, filter strip visible, amber chip selected                         | 📝 To capture |
| 5   | LandmarkPanelSheet           | Browse Landmarks sheet, TabRow (Landmarks/Transport), Featured section, PREMIUM tags             | 📝 To capture |
| 6   | LandmarkDetailSheet          | Statue of Liberty hero illustration, fact grid (Built/Height/Visitors), Wikipedia link           | 📝 To capture |
| 7   | SettingsSheet                | MAP DISPLAY toggles, PRIVACY section (Mapbox telemetry), HELP (Replay Tutorial)                  | 📝 To capture |
| 8   | PreviewCropScreen            | Wallpaper preview with Eiffel Tower map + Cinematic filter                                       | 📝 To capture |

> **Source:** ADB dogfood screenshots in `dogfood-screenshots/` can be adapted for portrait
> phone screenshots by re-running the dogfood on a Pixel 8 Pro AVD (portrait, 1344×2992).
> The Pixel Fold inner display screenshots are landscape (2208×1840) and are suitable for
> the tablet and foldable listings.

### 7-inch Tablet Screenshots (optional — Pixel Tablet AVD)

Reuse Pixel Fold inner display landscape screenshots (2208×1840) — they satisfy the 7"
tablet form factor requirements at 16:9 landscape orientation.

### 10-inch Tablet / Pixel Fold Inner Display Screenshots (already captured)

| #   | File                           | Content                                                      |
| :-- | :----------------------------- | :----------------------------------------------------------- |
| 1   | screen_08_map_chrome.png       | Full ControlRail + 14 filter chips + 5 FABs on inner display |
| 2   | screen_11_filter_cinematic.png | Cinematic filter on 3D Eiffel Tower map                      |
| 3   | screen_12_landmark_panel.png   | Landmark panel as left side panel on expanded display        |
| 4   | screen_13_landmark_detail.png  | Landmark detail sheet — Statue of Liberty                    |
| 5   | screen_15_settings_sheet.png   | Settings sheet as side panel on expanded display             |

---

## Featured Graphic (1024×500 px)

Content: 3D Eiffel Tower map with Cinematic filter, MAPAPER wordmark in BonheurRoyale
cursive, tagline "Your world. Your wallpaper." on AmberBronze background.

**Status:** 📝 To produce (CDO Yuki Tanaka-Chen)

---

## App Icon (512×512 px)

Content: Origami-folded geometric "M" letterform on radial DeepInk/Bronze gradient background.

**Status:** ✅ Generated. Dev team has imported adaptive icon assets (`logo_background.png` and `logo_foreground.png`) via Android Studio's built-in Image Asset Studio.

---

_Produced by CDO Yuki Tanaka-Chen · Phase 10B · 2026-06-17_

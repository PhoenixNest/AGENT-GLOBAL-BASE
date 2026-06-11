# Interaction Design Specification (IDS)

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
**Version:** v1.1
**Author:** CDO Yuki Tanaka-Chen
**Date:** 2026-06-02
**Status:** Stage 2 Complete — Party A and CEO Peter Chen Approved ✅
**Paired Artifacts:** PRD v1.1 · SRD v1.1 · prototype.md · filter-style-guide.md
**Pipeline Stage:** Stage 2 — PRD → Mobile Prototype + IDS
**Authority:** `AGENTS.md` §4.4 · `company/pipeline/mobile-development/pipeline.md` Stage 2

---

## 1. Document Metadata

| Field               | Value                                                                |
| :------------------ | :------------------------------------------------------------------- |
| **Project**         | MAPAPER (`io.dev.mapaper`)                                           |
| **Author**          | Yuki Tanaka-Chen, CDO                                                |
| **Date**            | 2026-06-02                                                           |
| **Stage**           | 2 — PRD → Web Prototype + IDS                                        |
| **Status**          | Stage 2 Complete — Party A and CEO Approved ✅                       |
| **Platform**        | Android 13+ (API 33 · `minSdk = 33`)                                 |
| **Architecture**    | Single `MainActivity` + Jetpack Compose · `OnboardingActivity`       |
| **Design Language** | Cartographic Luxe v2.0 — Amber Bronze palette · tap-to-reveal chrome |
| **Filter Priority** | Warm-toned + cinematic (Party A confirmed)                           |
| **PRD Source**      | `stage-1-requirements/PRD.md` v1.1                                   |
| **SRD Source**      | `stage-1-requirements/SRD.md` v1.1                                   |
| **SOW Source**      | `stage-1-requirements/SOW-attribution.md` v1.1                       |
| **Stage 0 Source**  | `telescope/2026-05-28-mapaper-requirements-investigation/`           |

### 1.1 Scope of This Document

This IDS covers every interactive surface in MAPAPER after onboarding ends: the Mapbox 3D canvas
background, all overlay states, the FAB stack, filter strip, all ModalBottomSheet panels, the
Save+Set wallpaper flow, and the Settings panel. It also covers the full 5-screen onboarding flow
including the prototype-phase developer token input screen.

This IDS does **not** make technology architecture decisions — those are Stage 3 ADR territory.
Where this document makes implementation-adjacent recommendations, they are advisory to the CTO and
the Android Lead.

### 1.2 Design Philosophy

MAPAPER is a **window onto a world**, not an app. The core design contract with the user is: "your
phone screen becomes a 3D window into a city you love." Every chrome element exists either because
compliance demands it (Mapbox attribution), because discovery requires it (the swipe indicator), or
because the user chose to reveal it (the tap-to-reveal control set). The design defaults to getting
out of the way.

This philosophy directly justifies the Hybrid D+A approach: idle state is almost entirely canvas,
revealed state provides full control access without navigating away from the map.

---

## 2. Design System Foundations

### 2.1 Color Tokens

MAPAPER uses the **Cartographic Luxe v2.0** dark palette. The primary accent is Amber Bronze
(inspired by map pins, warmth, and premium cartographic printing). All overlay surfaces use
dark glass-morphism that complements all four Mapbox lightPresets without clashing.

```
PRIMARY — Amber Bronze (map pin · warmth · premium)
  --mp-primary:            #E8A74B   // amber bronze — active states, accents
  --mp-on-primary:         #1A0900   // text on primary surfaces
  --mp-primary-container:  #3D2500   // filled chip selected bg, Save dock btn bg
  --mp-primary-dim:        rgba(232, 167, 75, 0.18)  // subtle amber tint
  --mp-primary-border:     rgba(232, 167, 75, 0.35)  // selected chip border

SURFACES — deep warm charcoal (ordered by elevation)
  --mp-bg:    #0B0B0D   // canvas background
  --mp-s1:    #131316   // ModalBottomSheet backgrounds
  --mp-s2:    #1B1B1F   // chip / card backgrounds
  --mp-s3:    #222227   // settings row backgrounds
  --mp-s4:    #2C2C32   // hover states
  --mp-glass: rgba(11, 11, 13, 0.88)  // action dock, filter reel, pills

CONTENT — warm off-white (aged paper feel)
  --mp-c1:    #EAE8E3   // primary text
  --mp-c2:    #9A9893   // secondary text, timestamps, city labels
  --mp-c3:    #5C5A58   // disabled, placeholder, tertiary

SECONDARY — Cartographic blue (water, distance)
  --mp-blue:      #7EB8D4
  --mp-blue-dim:  rgba(126, 184, 212, 0.15)

BORDERS
  --mp-border:    rgba(234, 232, 227, 0.10)  // dividers on dark surface
  --mp-border-2:  rgba(234, 232, 227, 0.20)  // selected state borders

ATTRIBUTION TOKENS
  attribution-idle:     rgba(255, 255, 255, 0.40)   // 40% — ToS-compliant minimum
  attribution-revealed: rgba(255, 255, 255, 1.00)   // 100% — full revealed state

STATE OVERLAY TOKENS
  state-hover:     rgba(234, 232, 227, 0.08)
  state-pressed:   rgba(234, 232, 227, 0.16)
  state-selected:  rgba(232, 167, 75, 0.20)   // amber tint on selected filter chip
  state-disabled:  rgba(234, 232, 227, 0.04)
```

**Dynamic landmark theming:** When the user navigates to a new landmark, the app transitions
`--mp-primary` and `--mp-primary-container` toward that landmark's signature color over 400ms.
This is a prototype behavior — Android implementation is at Stage 3 ADR discretion.

### 2.2 Typography Scale

MAPAPER uses two typeface roles: a **display serif** for the landmark nameplate (elegance,
atlas-quality identity) and the **system sans-serif** (Roboto) for all functional UI chrome.
A monospace face is used for coordinate and data readouts.

| Role                   | Typeface           | Size           | Weight     | Token Name        | Usage                                              |
| :--------------------- | :----------------- | :------------- | :--------- | :---------------- | :------------------------------------------------- |
| **Landmark Nameplate** | **Bonheur Royale** | clamp(36–52sp) | **Normal** | `type-nameplate`  | Canvas overlay name — primary brand moment         |
| Nameplate City         | Google Sans Flex   | 13sp           | 500        | `type-city`       | City + country below nameplate                     |
| Nameplate Coords       | Roboto Mono        | 11sp           | 400        | `type-mono-sm`    | Decimal degree coordinates — amber primary color   |
| Panel Landmark Name    | Google Sans Flex   | 18sp           | 600        | `type-landmark`   | Panel rows, "Now" pill landmark display            |
| Panel City / Country   | Google Sans Flex   | 14sp           | 400        | `type-city`       | Panel subtitle, "Now" pill city name               |
| Panel Section Header   | Google Sans Flex   | 12sp           | 500        | `type-header`     | Section headers (all-caps + tracking)              |
| Filter Chip Label      | Google Sans Flex   | 11sp           | 500        | `type-chip`       | Filter reel chips                                  |
| Dock Button Label      | Google Sans Flex   | 11sp           | 500        | `type-dock-label` | Action dock icon labels                            |
| Body                   | Google Sans Flex   | 15sp           | 400        | `type-body`       | ModalBottomSheet content, settings                 |
| Caption / Mono         | Roboto Mono        | 11–12sp        | 400        | `type-mono`       | Attribution chip, timestamps, coordinates, version |
| Onboarding Title       | Google Sans Flex   | 28sp           | 700        | `type-hero`       | Onboarding headline                                |
| Onboarding Body        | Google Sans Flex   | 16sp           | 400        | `type-onboard`    | Onboarding body paragraphs                         |

**Nameplate typeface (CDO authority):** The landmark nameplate uses Bonheur Royale Normal — a
high-contrast display serif whose thick-thin stroke ratio reads as atlas-quality and premium
against the dark cartographic canvas. This is a Stage 2 CDO design lock. Android implementation
at Stage 3/5 may use Bonheur Royale bundled as a font resource, or an equivalent high-contrast
display serif approved by CDO. APK weight impact should be evaluated — Bonheur Royale (subset
to Latin) adds approximately 40–60 KB.

**Dynamic type:** All Google Sans Flex sizes scale with the Android system font scale. Bonheur Royale
is exempt from system font scaling (display-only role; scaling it would break the layout). At 200%
font scale, the filter reel uses horizontal scroll rather than wrapping. All sizes at 100% scale.

### 2.3 Spacing System (8dp grid)

```
space-2:   2dp   // internal component micro-gap (badge positioning)
space-4:   4dp   // tight internal spacing (icon-to-label gaps in FABs)
space-8:   8dp   // base unit: gap between FABs, chip padding vertical
space-12:  12dp  // chip padding horizontal, panel row vertical padding
space-16:  16dp  // standard margin: FAB right margin, panel header padding
space-20:  20dp  // filter strip height padding
space-24:  24dp  // BottomSheet internal section padding
space-32:  32dp  // BottomSheet top handle area
space-48:  48dp  // minimum touch target (WCAG 2.1 AA)
space-56:  56dp  // panel peek height
space-64:  64dp  // safe area buffer (navigation bar avoidance)
```

### 2.4 Corner Radius System

| Element                | Radius | Rationale                                   |
| :--------------------- | :----- | :------------------------------------------ |
| FAB                    | 12dp   | Squircle-adjacent — premium, not pill       |
| ModalBottomSheet       | 16dp   | Top two corners only (Compose default)      |
| Filter chip (selected) | 8dp    | Compact chip — not pill to save strip width |
| Filter chip (rest)     | 8dp    | Consistent radius across states             |
| "Now" pill             | 999dp  | True pill — organic / status indicator      |
| Attribution chip       | 4dp    | Subtle rounding on a text-only element      |
| Onboarding hero tiles  | 16dp   | Generous radius for card feel               |

### 2.5 Elevation and Shadow System

MAPAPER uses elevation to express layer depth over the Mapbox canvas. Shadows use dark tones
(not Material light-source shadows) because the canvas background is often dark.

| Layer             | Elevation | Shadow Spec                  | Elements                      |
| :---------------- | :-------- | :--------------------------- | :---------------------------- |
| Canvas (floor)    | 0dp       | None                         | MapboxMap background          |
| Persistent chrome | 2dp       | 0 2px 8px rgba(0,0,0,0.40)   | Attribution chip, "Now" pill  |
| FABs              | 6dp       | 0 4px 16px rgba(0,0,0,0.56)  | All 4 FABs                    |
| Filter strip      | 4dp       | 0 -2px 12px rgba(0,0,0,0.48) | Strip container (bottom-edge) |
| ModalBottomSheet  | 16dp      | 0 -4px 24px rgba(0,0,0,0.64) | Panel, Search, History sheets |
| Onboarding cards  | 8dp       | 0 4px 20px rgba(0,0,0,0.48)  | Hero tile cards               |

---

## 3. Component Specifications

### 3.1 Attribution Chip

> **Compliance note:** This component satisfies SOW A2-01 through A2-05. See §4 for the full
> compliance mapping.

| Property          | Idle State                             | Revealed State                         |
| :---------------- | :------------------------------------- | :------------------------------------- |
| **Width**         | Wrap content (min 120dp)               | Wrap content (min 120dp)               |
| **Height**        | 24dp                                   | 24dp                                   |
| **Position**      | Bottom edge, left-aligned, 16dp margin | Same                                   |
| **Bottom offset** | 8dp above navigation bar inset         | Same                                   |
| **Corner radius** | 4dp                                    | 4dp                                    |
| **Background**    | surface-glass at 40% total opacity     | surface-glass at 72% total opacity     |
| **Text opacity**  | 40% (attribution-idle token)           | 100% (attribution-revealed token)      |
| **Text content**  | "© Mapbox · © OpenStreetMap"           | "© Mapbox · © OpenStreetMap"           |
| **Text style**    | `type-caption`                         | `type-caption`                         |
| **Text color**    | content-primary @ attribution-idle     | content-primary @ attribution-revealed |
| **Padding**       | 6dp H · 4dp V                          | 6dp H · 4dp V                          |
| **Elevation**     | 2dp                                    | 2dp                                    |
| **Tap target**    | 48dp min height (extended touch area)  | Same                                   |
| **Tap action**    | Open Attribution Detail Sheet          | Open Attribution Detail Sheet          |
| **Animation**     | 200ms ease-in-out opacity transition   | Same                                   |
| **Dismissable**   | ❌ Never                               | ❌ Never                               |

**Attribution Detail Sheet:** A `ModalBottomSheet` with title "Map Attribution" listing:

- "© Mapbox" with link to mapbox.com/legal
- "© OpenStreetMap contributors" with link to openstreetmap.org/copyright
- Any additional attributions required by Mapbox ToS at time of Stage 10 release (CLO verifies)

### 3.2 "Now" Pill

Persistent top-left status indicator showing the user's current context.

| Property             | Value                                                |
| :------------------- | :--------------------------------------------------- |
| **Height**           | 32dp                                                 |
| **Width**            | Wrap content (dynamic text)                          |
| **Position**         | Top-left, 16dp from left edge, 16dp below status bar |
| **Corner radius**    | 999dp (true pill)                                    |
| **Background**       | surface-glass-light (48% opacity)                    |
| **Elevation**        | 2dp                                                  |
| **Content**          | [📍icon] [City Name] · [HH:MM] · [lightPreset icon]  |
| **Icon size**        | 14dp                                                 |
| **Text style**       | `type-city` (14sp Medium)                            |
| **Padding**          | 10dp H · 6dp V                                       |
| **Idle opacity**     | 60%                                                  |
| **Revealed opacity** | 100%                                                 |
| **Animation**        | 200ms opacity transition with controls               |

**Light preset icons:** 🌅 dawn · ☀️ day · 🌆 dusk · 🌙 night (system emoji — no custom asset
required; correct rendering confirmed on Android 13+).

### 3.3 Action Dock

Five action buttons arranged horizontally in a unified pill-shaped dock at the bottom of the
bottom-chrome stack. Order left-to-right: Random → Search → Save → History → Settings.
Save is the primary CTA and uses the amber primary fill.

| Property            | Value                                                         |
| :------------------ | :------------------------------------------------------------ |
| **Dock shape**      | Rounded pill · 6dp top corners · full-width                   |
| **Dock background** | `--mp-glass` rgba(11, 11, 13, 0.88)                           |
| **Dock elevation**  | 6dp                                                           |
| **Button layout**   | Icon (20dp) stacked above label (11sp) · equal flex columns   |
| **Button height**   | ~56dp effective touch area                                    |
| **Save button**     | Amber primary fill (`--mp-primary-container`) · enlarged icon |
| **Other buttons**   | Transparent bg · `--mp-c1` icon + label color                 |
| **Animation in**    | `alpha = 0` idle → `alpha = 1.0` over 200ms ease-in revealed  |
| **Capture state**   | `alpha = 0.0` during PixelCopy wallpaper capture              |

**Button states:**

| State   | Background                | Scale |
| :------ | :------------------------ | :---- |
| Default | Transparent (non-primary) | 1.0   |
| Pressed | `state-pressed` overlay   | 0.90  |
| Primary | Amber container fill      | 1.0   |

**Button reference:**

| Button     | Icon | Label    | Content Description      |
| :--------- | :--- | :------- | :----------------------- |
| Random     | ⟳    | Random   | "Random landmark"        |
| Search     | ⌕    | Search   | "Search landmarks"       |
| Save & Set | ↑    | Save     | "Save and set wallpaper" |
| History    | ⏱    | History  | "View history"           |
| Settings   | ⚙    | Settings | "Settings"               |

**Wide screen (≥840dp):** The entire bottom-chrome stack (peek pill + filter reel + action
dock) transforms to a right-side vertical panel (360–400dp width), keeping the Mapbox canvas
fully unobstructed at large breakpoints.

### 3.4 Filter Reel Chip

Each chip consists of a color swatch dot (8dp circle) and a text label. The swatch dot
previews the filter's dominant tone (amber for warm, gradient for cinematic, etc.).

| Property          | Unselected                             | Selected                                     |
| :---------------- | :------------------------------------- | :------------------------------------------- |
| **Height**        | 32dp                                   | 32dp                                         |
| **Width**         | Wrap content                           | Wrap content                                 |
| **Padding**       | 12dp H · 8dp V                         | 12dp H · 8dp V                               |
| **Corner radius** | 8dp                                    | 8dp                                          |
| **Background**    | Transparent                            | `state-selected` (amber tint)                |
| **Border**        | `--mp-border` (1dp)                    | `--mp-primary-border` (1dp) + amber color    |
| **Swatch dot**    | 8dp circle · filter color (scaled 1.0) | Same · scaled 1.2 (slight emphasis)          |
| **Label style**   | `type-chip` · `--mp-c2` (secondary)    | `type-chip` · `--mp-primary` (amber)         |
| **Animation**     | —                                      | 150ms ease-in background + border transition |
| **Touch target**  | 48dp min height (strip container)      | Same                                         |

**Cool filter group (Mono, Noir, Cool):** The chip `cool: true` flag allows the Android Lead
to apply a blue accent variant in the selected state instead of amber — consistent with the
original IDS specification.

**Wide screen (≥840dp):** Filter reel switches to 2-column grid layout within the side panel.
`max-height: 260px` with `overflow-y: auto`. Chips expand to full column width with left-aligned
layout.

### 3.5 Panel Handle / Peek Row

| Property            | Value                                                                   |
| :------------------ | :---------------------------------------------------------------------- |
| **Height**          | 56dp                                                                    |
| **Background**      | surface-base (fully opaque — landmark name must be readable)            |
| **Drag indicator**  | 32×3dp pill · border-subtle · centered horizontally · 8dp from top      |
| **Landmark name**   | `type-landmark` · content-primary · left-aligned · 16dp left margin     |
| **City/country**    | `type-city` · content-secondary · below landmark name                   |
| **Swipe hint text** | "swipe up ▲" · `type-caption` · content-tertiary · right-aligned        |
| **Tap action**      | Expand `ModalBottomSheet` to half-screen (same as swipe-up gesture)     |
| **Idle state**      | Peek row always visible in revealed state (hidden in idle canvas state) |

### 3.6 ModalBottomSheet Container

Applies to Landmark Panel, Search, History, and Attribution Detail Sheet.

| Property           | Value                                                                                           |
| :----------------- | :---------------------------------------------------------------------------------------------- |
| **Corner radius**  | 16dp (top-left + top-right only)                                                                |
| **Background**     | surface-base                                                                                    |
| **Elevation**      | 16dp                                                                                            |
| **Scrim opacity**  | 40% (canvas dims behind the sheet)                                                              |
| **Default height** | 60% of screen height (Search and History panels are 65% by default; expandable to 95% via drag) |
| **Dismiss**        | Drag-down gesture · back button · tap outside scrim area                                        |
| **Animation in**   | Slide up from bottom · 300ms ease-out                                                           |
| **Animation out**  | Slide down · 250ms ease-in                                                                      |
| **Handle**         | 32×3dp pill · border-subtle · centered · 8dp from top (all sheets)                              |
| **Window insets**  | Bottom padding = navigation bar height + 8dp                                                    |

---

## 4. Attribution Chip Specification (SOW A2-01 → A2-05)

This section is the formal CDO response to the SOW Attribution Compliance Checklist Stage 2 items.
Each item is specified and marked ✅.

### A2-01 — Chip Dimensions, Opacity, Position, Text Layout ✅

**Specification:**

- **Dimensions:** Width: wrap content (minimum 120dp). Height: 24dp visible surface; 48dp extended
  touch target via `Modifier.minimumInteractiveComponentSize()`.
- **Position:** Bottom edge of the `MainActivity` canvas. Left-aligned with 16dp left margin.
  Positioned 8dp above the bottom edge of the Android system navigation bar inset using
  `WindowInsets.navigationBars` padding. Never overlaps the navigation bar.
- **Opacity (idle):** 40% total opacity — `attribution-idle` token. This is the CDO-confirmed
  minimum that satisfies Mapbox ToS Section 6 requirement for persistent visibility while maintaining
  the immersive idle aesthetic.
- **Opacity (revealed):** 100% — `attribution-revealed` token.
- **Text content (verbatim):** `© Mapbox · © OpenStreetMap` — displayed as a single-line caption.
- **Text style:** `type-caption` (12sp Regular) · `content-primary` color.
- **Background:** `surface-glass` at 40% idle / 72% revealed opacity — rounded 4dp.
- **Padding:** 6dp horizontal · 4dp vertical.

**Implementation note for Android Lead:** Implement as a `Box` composable anchored to the bottom of
the full-screen `MapboxMap` composable, placed in the same `Box` stack as the FABs and filter strip
but with lower Z-order. Use `Modifier.align(Alignment.BottomStart)` + `WindowInsets` padding. ✅

### A2-02 — Non-Dismissable ✅

The attribution chip has no close button, no dismiss gesture, no auto-hide timer, and no opacity
transition to 0%. In idle state it remains at 40% opacity — visible but unobtrusive. In revealed
state it is at 100%. Under no app state does it reach 0% opacity or become invisible.

**The one exception per Q-WP-2:** During `PixelCopy` wallpaper capture, the chip's `alpha` is
temporarily set to 0.0 for the duration of the capture only (typically <500ms) and immediately
restored. This is the Q-WP-2-approved carve-out documented in SOW §6.1 ("Attribution chip is visible
in all in-app views but is not baked into the captured/exported wallpaper bitmap"). ✅

### A2-03 — Attribution Detail Sheet ✅

Tapping the attribution chip opens a `ModalBottomSheet` titled **"Map Attribution"** containing:

```
Map Attribution
───────────────
© Mapbox
[mapbox.com/legal]

© OpenStreetMap contributors
[openstreetmap.org/copyright]

Map data is provided by Mapbox and its data providers.
Landmark models © Mapbox.
```

The CLO (Dr. Victoria Svensson-Park) will verify the exact credit text against the current Mapbox
ToS at Stage 10 (SOW A10-01). The IDS commits to the design pattern; the legal text is CLO
authority. ✅

### A2-04 — Present on Every Map-Bearing Screen ✅

The attribution chip is present and visible on every screen that displays the Mapbox canvas:

| Screen                        | Attribution Chip Present?                                              | Opacity |
| :---------------------------- | :--------------------------------------------------------------------- | :------ |
| Main map (idle)               | ✅                                                                     | 40%     |
| Main map (revealed)           | ✅                                                                     | 100%    |
| Landmark panel open           | ✅                                                                     | 100%    |
| Search open                   | ✅                                                                     | 100%    |
| History open                  | ✅                                                                     | 100%    |
| Filter active                 | ✅                                                                     | 100%    |
| Preview & Crop screen         | ✅                                                                     | 100%    |
| Onboarding — Pick a Hero      | ✅                                                                     | 100%    |
| Save flow capture (transient) | ⚠️ alpha=0 during PixelCopy only (≤500ms) — restored immediately after |

**Onboarding note:** The Pick a Hero screen (Screen 4) in `OnboardingActivity` displays a 3×3 grid
of static pre-rendered reference images. Because the Mapbox SDK is not initialized during
`OnboardingActivity` (per PRD CTO-06), the attribution chip in onboarding is a static text element
("© Mapbox · © OpenStreetMap") rendered at 100% opacity beneath the hero tile grid — not driven by
the live Mapbox SDK. This satisfies the ToS requirement for the pre-rendered map imagery shown. ✅

### A2-05 — Absent from Exported Wallpaper Bitmap ✅

The attribution chip composable is excluded from the wallpaper capture via the following mechanism:

1. User taps Save FAB → all chrome composables set `alpha = 0.0` including the attribution chip
2. `PixelCopy.request()` captures the frame buffer at this moment (chip not rendered in the capture)
3. Capture completes → all chrome composables restore `alpha = 1.0` (or idle-state opacity)

The captured bitmap therefore does not contain the "© Mapbox · © OpenStreetMap" text. Per SOW §6.1
("Attribution chip is visible in all in-app views but is not baked into the captured/exported
wallpaper bitmap") and Q-WP-2 resolution, this is explicitly permitted.

**Test gate:** The Test Lead (Priscilla Oduya) will add an automated test at Stage 7 that captures a
wallpaper bitmap and asserts the "© Mapbox" string is not present in the image pixel content or EXIF
(SOW A6-03). ✅

---

## 5. Screen State Specifications

### 5.1 State 1 — Idle Canvas (Default)

**Description:** The app's resting state after onboarding completes or after 5 seconds of user
inactivity in any other state (when Auto-hide Controls enabled — PA-03). Maximum canvas immersion.

| Element               | Visible? | Value                                                                                               |
| :-------------------- | :------- | :-------------------------------------------------------------------------------------------------- |
| Mapbox 3D canvas      | ✅       | Full-screen, 100% alpha                                                                             |
| "Now" pill            | ✅       | 60% alpha                                                                                           |
| Attribution chip      | ✅       | 40% alpha                                                                                           |
| Bottom edge indicator | ✅       | 4dp line · border-subtle · 8dp from bottom of strip area                                            |
| FAB stack             | ❌       | alpha = 0 (touch events pass through to canvas)                                                     |
| Filter strip          | ❌       | alpha = 0 (a 4dp colored line at bottom edge may remain visible — CDO discretion at implementation) |
| Panel peek row        | ❌       | alpha = 0                                                                                           |

**Trigger:** App launch after onboarding · 5-second auto-hide timer fires (when Auto-hide Controls
enabled, PA-03) · back-gesture dismisses any overlay.

**Auto-hide timer:** Starts on any state transition to Revealed. Resets on any user interaction.
Fires after 5 seconds of inactivity → Idle Canvas transition (200ms fade-out for all chrome).
When Auto-hide Controls disabled (PA-03), the timer does not run — controls remain visible.

**Back gesture:** No effect in Idle state (system back not intercepted — exits app per Android
convention).

### 5.2 State 2 — Revealed Controls

**Description:** Full control set visible over the canvas. Tap anywhere on canvas (not on a FAB or
filter chip) to enter. Auto-hides after 5 seconds of inactivity when Auto-hide Controls enabled (PA-03).

| Element              | Visible? | Value                                                    |
| :------------------- | :------- | :------------------------------------------------------- |
| Mapbox 3D canvas     | ✅       | Full-screen, 100% alpha · gestures pass through directly |
| Full nameplate       | ✅       | Bonheur Royale landmark name + city + coords + preset    |
| "Now" pill           | ✅       | 100% alpha (transitions to nameplate in revealed state)  |
| Attribution chip     | ✅       | 100% alpha                                               |
| Panel peek pill      | ✅       | "🗺 Browse landmarks ▲" · 200ms ease-in                  |
| Filter reel          | ✅       | 100% alpha · 200ms ease-in                               |
| Action dock (5 btns) | ✅       | 100% alpha · 200ms ease-in · Save btn amber-filled       |
| Scrim over canvas    | ❌       | None — canvas fully visible                              |

**Trigger:** Single tap anywhere on canvas (not on an interactive element).

**Auto-hide:** 5-second inactivity timer → fade all chrome to Idle Canvas (200ms ease-out). Timer only active when Auto-hide Controls enabled (PA-03 Settings toggle, default ON).

**Back gesture:** If no overlay is open, back gesture exits app per Android convention (Idle Canvas
does not intercept back).

### 5.3 State 3 — Landmark Panel Open

**Description:** The country-categorised landmark browser overlaid on the canvas.

| Element          | Visible? | Value                                            |
| :--------------- | :------- | :----------------------------------------------- |
| Mapbox 3D canvas | ✅       | 60% brightness (scrim over canvas)               |
| ModalBottomSheet | ✅       | Panel content (see §5.3.1)                       |
| "Now" pill       | ✅       | 100% alpha (above sheet)                         |
| Attribution chip | ✅       | 100% alpha                                       |
| Filter strip     | ✅       | 100% alpha (below sheet, above attribution chip) |
| FAB stack        | ❌       | alpha = 0 while panel open                       |

**Trigger:** Tap landmark panel FAB (browse icon) OR swipe up from Panel Peek Row.

**Dismiss:** Drag-down · back gesture · tap outside sheet (on scrim).

**On landmark selection:** Sheet dismisses (slide-down 250ms) → camera flies to landmark viewing
parameters.

#### 5.3.1 Panel Content Structure

```
SECTION 1 — Featured (8 cities, pinned at top)
  ⭐ Munich, Germany      (advanced-facade badge)
  ⭐ Berlin, Germany      (advanced-facade badge)
  ⭐ Stuttgart, Germany   (advanced-facade badge)
  ⭐ San Francisco, USA   (advanced-facade badge)
  ⭐ New York City, USA   (advanced-facade badge)
  ⭐ Las Vegas, USA       (advanced-facade badge)
  ⭐ Helsinki, Finland    (advanced-facade badge)
  ⭐ Tokyo, Japan         (advanced-facade badge)

SECTION HEADER: "COUNTRY LANDMARKS" (type-header · all-caps)

SECTION 2 — Country Landmarks (300 entries, grouped by country)
  Grouped alphabetically by ISO country name.
  Each group has a sticky country header: "🇩🇪 Germany"
  Each entry row: [Landmark Name] [City] [→ chevron]

SECTION HEADER: "TRANSPORTATION" (type-header · all-caps)

SECTION 3 — Transportation (50 entries)
  AIRPORTS (25 entries)
  TRAIN STATIONS (25 entries)
```

**Panel tabs:** Two tabs above the list — "🗺 Landmarks" (Country + Featured) and "✈ Transportation" — matching the Stage 0 line art IA reference. Default tab: Landmarks.

**Country Chips Filter Row (CDO authority):** Directly below the panel tabs, a horizontally scrollable country chips row allows quick switching between countries:

- **"All" Chip:** Renders the default landmarks tab structure (Featured cities section, followed by the alphabetical "All Countries" headers).
- **Country-Specific Chips:** Renders only the landmarks belonging to the selected country (e.g., Germany, France, Japan, etc.), hiding the full Featured list and other countries.
- **Tab Context:** The country chips row is only visible when the "🗺 Landmarks" tab is active. It is automatically hidden when the "✈ Transportation" tab is selected.

### 5.4 State 4 — Search Open

**Description:** Inline search over the landmark dataset.

| Element          | Visible? | Value                       |
| :--------------- | :------- | :-------------------------- |
| Mapbox 3D canvas | ✅       | 60% brightness (scrim)      |
| ModalBottomSheet | ✅       | Search field + results list |
| Keyboard         | ✅       | Auto-raised on sheet open   |
| "Now" pill       | ✅       | 100% alpha                  |
| Attribution chip | ✅       | 100% alpha                  |
| FAB stack        | ❌       | alpha = 0                   |
| Filter strip     | ✅       | Below sheet                 |

**Trigger:** Tap Search FAB.

**Search behavior:** In-memory. Queries `name_en`, `name`, `country` fields from `landmarks.json`
as user types. Results update after each keystroke (debounced 150ms). Zero results → empty state
"No results for '[query]'" with "Browse all landmarks" CTA.

**On result tap:** Sheet dismisses → camera flies to landmark.

**Dismiss:** Back gesture · drag-down · keyboard dismiss.

### 5.5 State 5 — History Open

**Description:** Reverse-chronological list of the last 200 landmark views.

| Element          | Visible? | Value                  |
| :--------------- | :------- | :--------------------- |
| Mapbox 3D canvas | ✅       | 60% brightness (scrim) |
| ModalBottomSheet | ✅       | History list           |
| "Now" pill       | ✅       | 100% alpha             |
| Attribution chip | ✅       | 100% alpha             |
| FAB stack        | ❌       | alpha = 0              |
| Filter strip     | ✅       | Below sheet            |

**Trigger:** Tap History FAB.

**History row format:** [Landmark Name] · [City, Country] / [Relative time, e.g. "2 min ago"] ·
[Light preset at time of view]. Filter state is not stored per history entry at v1.0 (deferred
decision per PRD §5.5 — CDO to resolve at Stage 3 IDS review if needed).

**Empty state:** "No landmarks viewed yet. Tap Random or browse the panel to discover landmarks."

**Dismiss:** Back gesture · drag-down · tap scrim.

### 5.6 State 6 — Filter Active

**Description:** User interacts with the filter strip. No new overlay is opened; the AGSL shader
applies live to the canvas.

| Element          | Visible? | Notes                                          |
| :--------------- | :------- | :--------------------------------------------- |
| Mapbox 3D canvas | ✅       | Full-screen with active filter applied         |
| Filter strip     | ✅       | Active chip highlighted with warm/cool accent  |
| Action dock      | ✅       | Remains visible (user stays in Revealed state) |
| "Now" pill       | ✅       | 100% alpha                                     |
| Attribution chip | ✅       | 100% alpha                                     |

**Trigger:** Tap any filter chip in the filter strip.

**Transition:** Selected chip highlights (150ms ease-in); AGSL shader applies within 100ms of tap
(PRD AC §4.4, criterion 2).

**Auto-hide:** Filter interaction resets the 5-second auto-hide timer (when enabled, PA-03). User can browse filters and
the controls remain visible throughout.

**Canvas dimming:** None. The canvas is at full brightness while filters are being evaluated — the
user is composing their wallpaper.

### 5.7 State 7 — Save+Set Flow

**Description:** The two-step wallpaper export flow: PixelCopy capture → Preview & Crop overlay.

#### Step 7a — Capture (≤500ms, user-invisible)

1. All chrome: `alpha = 0.0` (FABs, filter strip, panel peek, "Now" pill)
2. Attribution chip: `alpha = 0.0` (Q-WP-2 — excluded from wallpaper)
3. `PixelCopy.request()` captures the composite frame at `getDesiredMinimumWidth() ×
getDesiredMinimumHeight()`
4. On capture complete → all chrome restores opacity → Step 7b begins

#### Step 7b — Preview & Crop Overlay

A full-screen composable overlays `MainActivity` (not a new Activity).

| Element             | Visible? | Value                                         |
| :------------------ | :------- | :-------------------------------------------- |
| Captured bitmap     | ✅       | Displayed full-screen behind controls         |
| Preview chrome      | ✅       | "SAVE AS WALLPAPER" title bar                 |
| Pan/zoom affordance | ✅       | Pinch-to-zoom, drag to reposition             |
| Where picker        | ✅       | Radio: ◉ Home + Lock · ○ Home · ○ Lock        |
| "Set Wallpaper" CTA | ✅       | Primary filled button · content-accent color  |
| "Save to Gallery"   | ✅       | Secondary outlined button                     |
| Attribution chip    | ✅       | 100% alpha — visible in Preview & Crop        |
| `FLAG_SECURE`       | ✅       | Applied — blocks screenshot of captured image |
| Back button         | ✅       | Dismisses preview, restores live map          |
| Mapbox live canvas  | ❌       | Hidden — replaced by captured bitmap          |

**Success flow:** "Set Wallpaper" → `WallpaperManager.setBitmap` + `MediaStore` save → success
toast "Wallpaper set! Also saved to your gallery." → Preview & Crop dismisses → live map restores.

### 5.8 State 8 — Settings

**Description:** Lightweight settings panel for the Mapbox Telemetry toggle (primary v1.0
requirement). Accessible via the Settings FAB (gear icon).

| Element          | Visible? | Value                        |
| :--------------- | :------- | :--------------------------- |
| Mapbox 3D canvas | ✅       | 60% brightness (scrim)       |
| ModalBottomSheet | ✅       | Settings content (see below) |
| "Now" pill       | ✅       | 100% alpha                   |
| Attribution chip | ✅       | 100% alpha                   |
| FAB stack        | ❌       | alpha = 0                    |
| Filter strip     | ✅       | Below sheet                  |

**Settings content (v1.2 — expanded):**

```
Settings
════════════════════════════

MAP DISPLAY
────────────────────────────
Auto Light Preset          [◉ ON]
  Match map lighting to time of day (dawn/day/dusk/night, updates every 60s).
  When OFF → manual preset row appears:
  [🌅 Dawn]  [☀ Day]  [🌆 Dusk]  [🌙 Night]  (tap to select)

3D Landmarks               [◉ ON]
  Show photorealistic 3D landmark geometry.

3D Buildings               [◉ ON]
  Show 3D building geometry in the surrounding city.

Auto-hide Controls         [◉ ON]
  Hide control panel after 5 s of inactivity. When OFF, panel stays visible.

MAP LABELS
────────────────────────────
Place Labels               [○ OFF]
Road Labels                [○ OFF]
POI Labels                 [○ OFF]
Transit Labels             [○ OFF]
  (All OFF by default — clean wallpaper aesthetic)

PRIVACY
────────────────────────────
Mapbox Telemetry           [◉ ON]
  Allow Mapbox to collect usage data to improve map services.
  [Mapbox Privacy Policy ↗]

HELP
────────────────────────────
Replay Tutorial
  Show the newcomer tutorial again.

MAPAPER v1.0.0
════════════════════════════
```

**Map Display config properties** (via `map.setConfigProperty("basemap", key, value)`):

- Auto Light Preset: controls `lightPreset` scheduler — value `"dawn"|"day"|"dusk"|"night"`
- Manual preset buttons: sets `lightPreset` immediately when Auto is OFF
- 3D Landmarks: `show3dLandmarks: boolean`
- 3D Buildings: `show3dObjects: boolean`
- Auto-hide Controls: `state.autoHideEnabled: boolean` — runtime only, resets to `true` each session (not persisted)

**Map Labels** (via `setConfigProperty("basemap", …)`):

- `showPlaceLabels`, `showRoadLabels`, `showPointOfInterestLabels`, `showTransitLabels`
- All default `false` — labels clutter the wallpaper aesthetic; user opt-in

Map Display (except Auto-hide Controls), Map Labels, and Privacy toggle states persist in DataStore
across restarts (SRD SR-015, NFR-TEL-01). Auto-hide Controls is runtime-only.

### 5.9 State 9 — Newcomer Tutorial Overlay (PA-02)

**Description:** A 3-step modal overlay introducing core app features. Auto-shows 600 ms after
`launchMainApp()` on first launch (`mp_tutorial_seen` not set). Accessible at any time via
Settings → Help → Replay Tutorial (closes settings sheet → 300 ms delay → `openTutorial()`).

| Element         | Visible? | Value                                                                                                                 |
| :-------------- | :------- | :-------------------------------------------------------------------------------------------------------------------- |
| Tutorial dialog | ✅       | Centered modal · surface-glass card (28dp radius, glassmorphism blur)                                                 |
| Backdrop scrim  | ✅       | 65% opacity overlay over 3D canvas and all chrome                                                                     |
| 3D canvas       | ✅       | Visible beneath scrim (map continues rendering)                                                                       |
| Dot pager       | ✅       | 3 dots — active dot: amber · inactive: `--mp-border`                                                                  |
| Step icon       | ✅       | 48px emoji icon per step                                                                                              |
| Step title      | ✅       | Google Sans Flex 700                                                                                                  |
| Step body       | ✅       | Google Sans Flex 400 · `--mp-c2` color                                                                                |
| Back button     | ✅       | Glassmorphic outlined · 48dp height · 12dp radius · `hidden` on step 1                                                |
| Next button     | ✅       | Amber gradient filled · 48dp height · 12dp radius · glow shadow · label "Next →" on steps 1–2 · "Got it! ✓" on step 3 |
| Skip Tutorial   | ✅       | Text link with hover background tint · `visibility: hidden` on step 3                                                 |
| ✕ close button  | ✅       | Top-right of dialog · circular glass button (32dp, 12px close icon) · always visible                                  |

**3 Tutorial Steps:**

| Step | Icon | Title             | Body                                                                       |
| :--- | :--- | :---------------- | :------------------------------------------------------------------------- |
| 1    | 🎨   | Cinematic Filters | Swipe through 14 studio-grade color filters in the reel at the bottom      |
| 2    | 🗺️   | Explore Landmarks | Tap "Browse landmarks" or hit Random for 350+ iconic locations             |
| 3    | 📱   | Set as Wallpaper  | Tap the amber Save button to capture and set as home/lock screen wallpaper |

**Dismiss logic:**

- ✕ · Skip Tutorial · scrim tap: dismiss + write `mp_tutorial_seen = true`
- "Got it! ✓" (step 3): dismiss + write `mp_tutorial_seen = true`
- On dismiss: auto-hide timer resumes if controls are revealed and Auto-hide Controls enabled

**Storage:** `mp_tutorial_seen` key in localStorage (prototype) / DataStore (production). Once set,
the tutorial no longer auto-shows on launch. Replay resets in-session but does not clear the key.

---

## 6. Onboarding Flow (4 Screens)

### Overview

The onboarding flow runs in `OnboardingActivity` before `MainActivity` launches. It is shown once
(DataStore `mapaper_onboarding_completed = false`). Screens 1–3 each have a "Skip" affordance
in the top-right corner. Screen 0 (token entry) requires either a token or an explicit demo-mode
skip — no unconditional skip is provided.

The Mapbox SDK is **not initialized** during `OnboardingActivity` (PRD CTO-06). Screen 3 (Pick a
Landmark) shows static pre-rendered reference images (gradient swatches + landmark names),
not live Mapbox renders.

The onboarding was redesigned from 5 screens to 4 in the Cartographic Luxe v2.0 rebuild. The
separate Permissions screen was removed (no permissions required per PRD CTO-06); its content
was consolidated into the Features screen.

### Screen 0 — Developer Token Entry (Prototype Phase Only)

> **Prototype-phase screen.** Removed at Stage 5. Production app uses `BuildConfig.MAPBOX_ACCESS_TOKEN` injection per SRD SR-003.

| Element              | Spec                                                                            |
| :------------------- | :------------------------------------------------------------------------------ |
| **Background**       | `--mp-bg` (#0B0B0D) — full-screen dark                                          |
| **MAPAPER wordmark** | Google Sans Flex 900 · amber primary · 12px letter-spacing · centered top-third |
| **Sub-label**        | Roboto Mono · "48.8566° N, 2.3522° E" · `--mp-c3` color                         |
| **Headline**         | "Connect your map." · Google Sans Flex 700 · `type-hero` (28sp)                 |
| **TextField label**  | "Mapbox Access Token"                                                           |
| **Helper text**      | "Prototype-phase only — not stored in production."                              |
| **TextField type**   | Outlined field · single-line · password-style masking (toggle show/hide)        |
| **Continue button**  | Filled amber primary · enabled only when field non-empty · "Continue" label     |
| **Skip button**      | Ghost/text button · "Skip — use demo mode" · `--mp-c3` color · below CTA        |
| **Back gesture**     | Exits app (no previous screen)                                                  |
| **On Continue**      | Writes `mapaper_token` to localStorage · advances to Screen 1                   |
| **On Skip**          | Writes `mapaper_token = "demo"` · advances to Screen 1                          |

### Screen 1 — Welcome Splash

| Element            | Spec                                                                          |
| :----------------- | :---------------------------------------------------------------------------- |
| **Background**     | Full-bleed CSS gradient hero (amber → deep charcoal) with SVG city silhouette |
| **Gradient scrim** | Bottom gradient: transparent → `--mp-s1` (surface base)                       |
| **Wordmark**       | MAPAPER · Google Sans Flex 900 · amber primary · top-center overlaying hero   |
| **Sub-label**      | "350 · Landmarks · Worldwide" · Roboto Mono · `--mp-c2` color                 |
| **Tagline**        | "The world's cities, _on your screen._" · `type-hero` · bottom third          |
| **Sub-copy**       | Feature summary · `type-onboard` · `--mp-c2` · 2 lines                        |
| **CTA**            | "Get Started" · filled amber primary button                                   |
| **Skip**           | Top-right · `type-caption` · `--mp-c2`                                        |
| **Back gesture**   | Returns to Screen 0                                                           |
| **On Get Started** | Advances to Screen 2                                                          |

### Screen 2 — Features Overview

| Element          | Spec                                                                                  |
| :--------------- | :------------------------------------------------------------------------------------ |
| **Background**   | `--mp-bg`                                                                             |
| **Eyebrow**      | "What you'll get" · `type-caption` · `--mp-c2`                                        |
| **Title**        | "A new kind of wallpaper experience." · Google Sans Flex 700                          |
| **Feature list** | Three items: 🗺 350 iconic landmarks · 🌅 Live time-of-day lighting · 🎞 14 filters   |
| **Each item**    | Large icon + title (Google Sans Flex 600) + 2-line description (Google Sans Flex 400) |
| **CTA**          | "Choose Your First Landmark" · filled amber primary button                            |
| **Skip**         | Top-right · advances to Screen 3                                                      |
| **Back gesture** | Returns to Screen 1                                                                   |
| **On CTA**       | Advances to Screen 3                                                                  |

### Screen 3 — Pick a Landmark

| Element                | Spec                                                                                                   |
| :--------------------- | :----------------------------------------------------------------------------------------------------- |
| **Background**         | `--mp-bg`                                                                                              |
| **Title**              | "Your first landmark." · Google Sans Flex 700 · `type-hero`                                            |
| **Subtitle**           | "Tap one to begin." · `type-onboard` · `--mp-c2`                                                       |
| **Grid**               | Responsive grid of 9 landmark tiles (3×3 mobile · 4-col+ at ≥840dp) · gradient swatch cards            |
| **Tile design**        | 3:4 aspect ratio card · landmark gradient bg · name overlay (Google Sans Flex 600 white)               |
| **Grid width**         | `min(960px, 100%)` centered — prevents flex-child collapse at wide breakpoints                         |
| **Attribution**        | Static "© Mapbox · © OpenStreetMap" · `type-caption` · `--mp-c3`                                       |
| **Skip**               | No skip button — selection is **mandatory**; "Start Exploring" stays disabled until a tile is selected |
| **Back gesture**       | Returns to Screen 2                                                                                    |
| **On tile tap**        | Highlights tile (amber ring + scale 1.04) · writes `mapaper_last_landmark` · enables CTA               |
| **On Start Exploring** | Writes `mapaper_onboarding_completed = true` · initializes Mapbox · launches main app                  |

> **Amendment (2026-06-11 · CDO Yuki Tanaka-Chen):** The original **Skip** entry read "enabled
> without selection (uses default)", which contradicted both `prototype.md` and the runnable
> `prototype.html` (the CTA is `disabled` until a tile is tapped, and the proceed handler guards on
> `selectedOnboardLandmark`). Per the Phase 5 closing-verification decision, **selecting a landmark
> is mandatory** and this row now matches the prototype, which is the source of truth.

**The 9 hero landmark tiles (CDO selection for maximum global recognition and visual diversity):**

| #   | Landmark           | City          | Country   | Facade? |
| :-- | :----------------- | :------------ | :-------- | :------ |
| 1   | Eiffel Tower       | Paris         | France    |         |
| 2   | Frauenkirche       | Munich        | Germany   | ⭐ Yes  |
| 3   | Tokyo Tower        | Tokyo         | Japan     | ⭐ Yes  |
| 4   | Statue of Liberty  | New York City | USA       | ⭐ Yes  |
| 5   | Sydney Opera House | Sydney        | Australia |         |
| 6   | Sagrada Família    | Barcelona     | Spain     |         |
| 7   | Big Ben            | London        | UK        |         |
| 8   | Colosseum          | Rome          | Italy     |         |
| 9   | Burj Khalifa       | Dubai         | UAE       |         |

Tiles 2, 3, and 4 represent three of the eight advanced-facade cities (Munich, Tokyo, NYC) —
satisfying the directive to include at least 2 from the advanced-facade set.

### Main App Launch

Not a designed screen. The `OnboardingActivity` finishes, clears the back stack, and
`MainActivity` starts. Mapbox GL map initializes with the stored access token. The camera
flies to the landmark selected on Screen 3. The first view is Revealed Controls state
(controls immediately visible for discoverability; auto-hide timer begins).

---

## 7. Interaction Flows

### 7.1 First Launch → First Wallpaper Set

```
App Launch
  └─> DataStore: onboarding_completed = false
       └─> OnboardingActivity starts
            Screen 0: Enter Mapbox token [token input]
              ├─ Continue → writes mapaper_token → Screen 1
              └─ Skip → writes mapaper_token="demo" → Screen 1
            Screen 1: Welcome Splash [Get Started]
              └─> Screen 2
            Screen 2: Features Overview [Choose Your First Landmark]
              └─> Screen 3
            Screen 3: Pick a Landmark [tap tile]
              └─> writes mapaper_last_landmark
                  writes mapaper_onboarding_completed = true
                  [Start Exploring]
                    └─> MainActivity launches (Mapbox GL initializes)
                         └─> Revealed Controls (5s auto-hide timer starts when enabled)
                              └─> Camera flies to selected landmark
                                   └─> User taps Save (action dock)
                                        └─> PixelCopy capture (chrome alpha=0)
                                             └─> Preview & Crop screen
                                                  └─> User taps "Set Wallpaper"
                                                       └─> WallpaperManager.setBitmap
                                                            └─> Success toast
                                                                 └─> Live map restored
```

### 7.2 Browse & Set (Core Daily Flow)

```
App opens → MainActivity
  └─> Last landmark shown at current lightPreset
       └─> Revealed Controls → auto-hide after 5s (when enabled) → Idle Canvas
            └─> User taps canvas → Revealed Controls
                 └─> User taps Landmark Panel FAB
                      └─> State 3: Landmark Panel Open
                           └─> User scrolls to Japan → taps "Tokyo Tower"
                                └─> Panel dismisses (250ms) + camera flyTo
                                     └─> User taps filter strip "Cinematic"
                                          └─> AGSL shader applies (≤100ms)
                                               └─> User taps Save FAB
                                                    └─> [Save+Set flow — see §7.1 tail]
```

### 7.3 Random Discovery

```
Revealed Controls state
  └─> User taps Random FAB
       └─> Pick landmark from 350-pool (no-repeat window N=60)
            └─> Camera flyTo (easeTo 2s max)
                 └─> mapaper_history updated + mapaper_random_window updated
                      └─> Revealed Controls auto-hide timer resets
                           └─> User taps Random again (repeats)
                                └─> After 60 taps: window resets silently
```

### 7.4 Search

```
Revealed Controls state
  └─> User taps Search FAB
       └─> State 4: Search ModalBottomSheet opens
            └─> Keyboard auto-raises
                 └─> User types "Colosseum"
                      └─> In-memory search (debounce 150ms)
                           └─> Results list: [Colosseum, Rome, Italy]
                                └─> User taps result
                                     └─> Sheet dismisses + camera flyTo
                                          └─> mapaper_history updated
```

### 7.5 History Revisit

```
Revealed Controls state
  └─> User taps History FAB
       └─> State 5: History ModalBottomSheet opens
            └─> Shows last 200 entries (reverse-chrono)
                 └─> User taps "Eiffel Tower · Paris · dusk · 2 min ago"
                      └─> Sheet dismisses + camera flyTo Eiffel Tower
                           └─> Light preset resets to current device time
                                (history entries do not store filter state at v1.0)
```

---

## 8. Filter Strip Design

### 8.1 Canonical Filter Ordering

Party A has confirmed warm-toned and cinematic filters as the strategic priority. The ordering places
the warm/cinematic group immediately after Original for discoverability.

| Position | Filter Name   | Aesthetic Group | AGSL Effect Summary                           |
| :------- | :------------ | :-------------- | :-------------------------------------------- |
| 1        | Original      | Identity        | Pass-through (no effect)                      |
| 2        | Warm          | Warm            | +tint toward 4000K · lifted shadows           |
| 3        | Cinematic     | Cinematic       | Orange-and-teal split-tone · contrast +20%    |
| 4        | Cross-Process | Cinematic       | Blue shadows / yellow highlights curves       |
| 5        | Faded         | Warm            | Lifted blacks · -15% saturation · dreamy feel |
| 6        | Vivid         | Contrast        | Saturation +25% · contrast +15%               |
| 7        | Drama         | Contrast        | Local-contrast clarity · slight desaturation  |
| 8        | Mono          | Monochrome      | Luminance only (BT.709 weights)               |
| 9        | Noir          | Monochrome      | Mono + heavy contrast + film grain            |
| 10       | Sepia         | Warm            | Classic sepia matrix                          |
| 11       | Bleach Bypass | Contrast        | Desaturated luminance overlay                 |
| 12       | Cool          | Cool            | +tint toward 7500K                            |
| 13       | Tilt-Shift    | Creative        | Vertical-band gaussian blur                   |
| 14       | Vignette      | Creative        | Radial darkening                              |

### 8.2 Strip Container Spec

| Property          | Value                                                                          |
| :---------------- | :----------------------------------------------------------------------------- |
| **Height**        | 48dp                                                                           |
| **Background**    | surface-glass (72% opacity) — full-width strip                                 |
| **Top border**    | 1dp border-subtle                                                              |
| **Padding**       | 8dp vertical · 8dp leading · 8dp trailing (scrollable)                         |
| **Scroll**        | Horizontal `LazyRow` · momentum scroll · no page snapping                      |
| **Fade edges**    | 16dp gradient fade at left and right edges indicating scrollability            |
| **Elevation**     | 4dp (shadow drawn upward onto canvas)                                          |
| **Bottom offset** | Positioned immediately above attribution chip (attribution chip remains below) |

### 8.3 Chip Interaction Spec

- Tap → applies AGSL `RuntimeShader` via `Modifier.graphicsLayer { renderEffect = ... }` within
  100ms (PRD acceptance criterion 4.4.AC.2)
- Chip `selected` state animation: 150ms ease-in background + border color transition
- Rapid tap (multiple switches): previous shader cancelled immediately, new shader applied without
  queuing (no render queue overflow)
- Filter selection persists across landmark navigation (`mapaper_filter_selection` localStorage key)
- `Original` is always selected by default on first launch

### 8.4 AGSL Application Layer

The AGSL `RenderEffect` is applied at the composable layer via `Modifier.graphicsLayer` on the
`MapboxMap` composable wrapper. The shader operates on the full composite of the MapView render —
including 3D landmarks, buildings, and terrain. The filter applies to the entire scene, not just a
UI overlay (PRD AC §4.4, criterion 3).

Reference the parallel agent's Filter Style Guide (`stage-2-prototype-ids/filter-style-guide.md`)
for per-filter AGSL shader intensity parameters, color matrix values, and CDO sign-off confirmation.

---

## 9. Accessibility Notes

### 9.1 Touch Targets

All interactive elements meet the Android Material 3 minimum touch target of **48dp**:

| Element               | Visible Size | Touch Target | Method                                       |
| :-------------------- | :----------- | :----------- | :------------------------------------------- |
| FAB                   | 44×44dp      | 48×48dp      | `Modifier.minimumInteractiveComponentSize()` |
| Filter chip           | 32dp H       | 48dp H       | Strip container provides 48dp height         |
| Attribution chip      | 24dp H       | 48dp H       | `Modifier.minimumInteractiveComponentSize()` |
| Panel peek row        | 56dp H       | 56dp H       | Already meets minimum                        |
| ModalBottomSheet rows | 48dp H min   | 48dp H       | PRD AC §4.2, criterion 9                     |
| Onboarding hero tiles | 80dp H min   | Native       | Grid cell size ensures compliance            |
| Tutorial dialog btns  | 48dp H       | 48dp H       | Native sizing meets M3 minimum               |
| Tutorial close button | 32×32dp      | 48×48dp      | Extended touch target in Compose layer       |

### 9.2 Content Descriptions

All interactive elements expose non-empty `contentDescription` attributes for TalkBack:

| Element              | Content Description Pattern                       |
| :------------------- | :------------------------------------------------ |
| Save & Set FAB       | "Save and set wallpaper"                          |
| Random FAB           | "Random landmark"                                 |
| Search FAB           | "Search landmarks"                                |
| History FAB          | "View history"                                    |
| Settings FAB         | "Settings"                                        |
| Filter chip          | "[Filter name] filter, [selected/not selected]"   |
| Attribution chip     | "Map attribution. Tap for details."               |
| Panel landmark row   | "[name_en], [country]" (PRD AC §4.2, criterion 9) |
| Onboarding hero tile | "[Landmark name], [City], [Country]"              |

### 9.3 Reduced Motion

Users with "Remove animations" enabled in Android accessibility settings receive:

- No AGSL filter transition animation (shader applies immediately, 0ms)
- No camera `flyTo` animation (camera jumps to target immediately)
- No 200ms fade transitions for chrome reveal/hide (opacity changes instantly)
- ModalBottomSheet appears immediately (no slide animation)

Implementation: Check `LocalInspectionMode` + `LocalContext.current.resources.getBoolean(android.R.bool.config_animatorDurationScale) == 0` to detect reduced motion preference.

### 9.4 Color Contrast

| Element                      | Foreground          | Background          | Ratio  | WCAG 2.1 Level |
| :--------------------------- | :------------------ | :------------------ | :----- | :------------- |
| Landmark name (panel)        | #F2F2F7 on #0A0A0C  | surface-base        | 19.5:1 | AAA ✅         |
| Filter chip label (selected) | #FF6B35 on #0A0A0C  | surface-base        | 4.6:1  | AA ✅          |
| Attribution chip text        | #F2F2F7 @ 40% alpha | Map canvas (varies) | ≥3:1   | AA Large ✅    |
| "Now" pill text              | #F2F2F7 @ 60% alpha | surface-glass-light | ≥4.5:1 | AA ✅          |

Note: Attribution chip at 40% idle opacity may approach the AA Large threshold against light-preset
"day" canvas. The CDO accepts this as the minimum compliant opacity that satisfies both Mapbox ToS
and WCAG 2.1 AA Large contrast simultaneously.

---

## 10. Stage 2 → Stage 3 Handoff Notes

### 10.1 Decisions Locked by This IDS

The following design decisions are CDO authority and are locked at Stage 2. The CTO and CIO must not
alter them in Stage 3 ADRs without CDO sign-off and a formal design change request.

| Decision                            | Locked Value                                                                                                                                                                          |
| :---------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Idle state chrome level             | Attribution chip at 40% + "Now" pill at 60% + 4dp edge indicator only                                                                                                                 |
| Revealed state trigger              | Single tap anywhere on canvas                                                                                                                                                         |
| Auto-hide timeout                   | 5 seconds of inactivity (default ON; user-configurable via Auto-hide Controls toggle — PA-03)                                                                                         |
| Action dock order (left→right)      | Random · Search · Save · History · Settings (Save = amber primary center)                                                                                                             |
| Filter reel ordering                | Original first · Warm group (2–5) · contrast/mono/cool/creative (6–14)                                                                                                                |
| Attribution chip opacity (idle)     | 40% (minimum ToS-compliant value)                                                                                                                                                     |
| ModalBottomSheet corner radius      | 16dp top corners                                                                                                                                                                      |
| Onboarding hero tiles (9 landmarks) | Per §6 Screen 3 table                                                                                                                                                                 |
| Filter count (v1.0)                 | 14 filters — no additions without CDO + CPO sign-off                                                                                                                                  |
| Primary color system                | Cartographic Luxe v2.0 — Amber Bronze `#E8A74B` primary                                                                                                                               |
| Nameplate typeface                  | Bonheur Royale Normal display serif — CDO authority, see §2.2 for APK weight note                                                                                                     |
| Settings sections                   | Map Display (lightPreset + 3D + Auto-hide Controls) + Map Labels + Privacy (telemetry) + Help (Replay Tutorial)                                                                       |
| Newcomer Tutorial overlay           | 3-step modal (Cinematic Filters · Explore Landmarks · Set as Wallpaper); auto-shows on first launch (600 ms); replayable from Settings → Help; tracked via `mp_tutorial_seen` — PA-02 |

### 10.2 Open Decisions for Stage 3 (CTO / CIO Authority)

| Open Item                     | Stage 3 Action Required                                                           |
| :---------------------------- | :-------------------------------------------------------------------------------- |
| AGSL shader implementation    | ADR for filter engine abstraction (AGSL primary, GPUImage fallback)               |
| `PixelCopy` API compatibility | Stage 2 prototype must validate PixelCopy captures AGSL RenderEffect (PRD CTO-05) |
| Indoor camera mode            | ADR for `cameraMode: indoor` Mapbox API — verify v11.24.3 support                 |
| Mapbox telemetry disable API  | Android Lead must confirm correct v11.24.3 method name (PRD CTO-09)               |
| WindowInsets handling         | TSD must specify edge-to-edge display handling + navigation bar insets            |
| Landmark JSON schema          | Spike Q-VP-1 output (parallel agent) — finalize before Stage 3 TSD                |
| Token-handling runbook        | CSO + Android Lead deliver at Stage 1 Week 1 entry (SRD SR-007)                   |

### 10.3 Stage 6 Design Review Pre-Commitment

At Stage 6 (Architecture & Conformance Review), the CDO will review:

1. Attribution chip implementation against SOW A6-01 / A6-02 / A6-03
2. Filter strip rendering against this IDS §8 specification
3. Idle vs. Revealed state behavior fidelity
4. Onboarding flow completeness and back-stack clearing

Any deviation from this IDS is a P2 design defect at Stage 6 (CDO authority to escalate to P1 if
the deviation affects user discoverability or Mapbox ToS compliance).

---

_Authored by Yuki Tanaka-Chen, CDO — Stage 2 deliverable_
_Stage 2 Complete — Party A and CEO Peter Chen approved 2026-06-02 ✅_
_Stage 0 research package: `telescope/2026-05-28-mapaper-requirements-investigation/`_
_PRD source: `stage-1-requirements/PRD.md` v1.1_
_Paired prototype: `stage-2-prototype-ids/prototype.md`_
_Filter guide: `stage-2-prototype-ids/filter-style-guide.md`_

---

**Version History:**

| Version | Date       | Author               | Changes                                                                                                                                                                                                                                                                                                                                                                                             |
| :------ | :--------- | :------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1.0     | 2026-05-31 | CDO Yuki Tanaka-Chen | Initial Stage 2 IDS                                                                                                                                                                                                                                                                                                                                                                                 |
| 1.1     | 2026-06-02 | CDO Yuki Tanaka-Chen | Cartographic Luxe v2.0 palette; FAB stack → action dock; filter reel spec; expanded settings (v1.1); onboarding 5→4 screens; Bonheur Royale nameplate; status approved                                                                                                                                                                                                                              |
| 1.2     | 2026-06-05 | CDO Yuki Tanaka-Chen | PA-01: onboarding grid fixed to ONBOARDING_IDS 9-landmark editorial list; PA-02: Newcomer Tutorial overlay (§5.9); PA-03: Auto-hide Controls Settings toggle; auto-hide timer corrected 4 s → 5 s throughout; PA-04: Apply landmark thumbnail images to onboarding grid, details UI, and list swatches where available (49/350); PA-05: Expand history panel by default on mobile (min-height 65vh) |

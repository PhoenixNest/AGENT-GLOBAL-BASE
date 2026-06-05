# MAPAPER — Stage 2 Prototype Wireframes

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
**Document Type:** Prototype Wireframes (Stage 2 Final)
**Author:** CDO Yuki Tanaka-Chen
**Date:** 2026-06-02
**Status:** Stage 2 Complete — Party A and CEO Approved ✅ · Post-approval amendments active
**Paired Artifacts:** IDS.md · filter-style-guide.md · PRD v1.1
**Pipeline Stage:** Stage 2 — PRD → Web Prototype + IDS
**Design Language:** Cartographic Luxe v2.0 (replaces Hybrid D+A v1.0)
**Redesign Directive:** Party A 2026-06-01 — remove prior prototype · Cartographic Luxe · unique MAPAPER identity

### Post-Approval Amendments (2026-06-05)

| #     | Change                                                                                                                                                                                                                                                                                                                                                                                                | Feedback Source  |
| :---- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------------- |
| PA-01 | **Onboarding grid fix** — Screen 3 now uses a fixed CDO/CPO editorial list (`ONBOARDING_IDS`) of 9 globally iconic landmarks (Eiffel Tower, Big Ben, Colosseum, Burj Khalifa, Tokyo Tower, Sagrada Família, Statue of Liberty, Sydney Opera House, Frauenkirche) instead of `slice(0,9)` on array order, which was returning 9 consecutive NYC landmarks.                                             | Party A feedback |
| PA-02 | **Newcomer Tutorial** — New 3-step modal overlay (`#tutorial-overlay`) auto-shows on first main app launch (tracked via `mp_tutorial_seen` in localStorage). Steps: ① Cinematic Filters ② Explore Landmarks ③ Set as Wallpaper. Navigated via Next/Back with dot-pager step indicator. Dismissible via ✕, Skip, scrim tap, or "Got it!" on step 3. Replayable from Settings → Help → Replay Tutorial. | Party A feedback |
| PA-03 | **Auto-hide Controls toggle** — New toggle in Settings → Map Display: "Auto-hide Controls" (default ON). When ON: control panel hides after 5 s of inactivity (existing behaviour). When OFF: panel stays visible; pending timer is cancelled and controls are restored if hidden.                                                                                                                    | Party A feedback |
| PA-04 | **Landmark Image Application** — Integrated the 49 generated landmark thumbnail line-art images (where available) into the onboarding pick screen cards, the main explore panel lists/search rows, and the landmark details sheet header.                                                                                                                                                             | Client feedback  |
| PA-05 | **History Panel Expansion** — Reconfigured the history panel bottom-sheet to open expanded by default on mobile devices (`min-height: 65vh`) to match the search panel behavior and improve browsing.                                                                                                                                                                                                 | Client feedback  |
| PA-06 | **Details UI Square Scaling** — Redesigned the details panel image header (`.detail-hero`) as an auto-stretching perfect square (`aspect-ratio: 1 / 1`) matching the aspect ratio of the generated landmark line-art drawings on all device widths, avoiding horizontal pillarbox gaps.                                                                                                               | Client feedback  |
| PA-07 | **History List Swatches** — Replaced the generic time-of-day emojis in the history panel list rows with the actual landmark thumbnail swatches (image thumbnails or dynamic gradients).                                                                                                                                                                                                               | Client feedback  |

---

## 1. Prototype Metadata

| Field             | Value                                                                   |
| :---------------- | :---------------------------------------------------------------------- |
| **Project**       | MAPAPER (`io.dev.mapaper`)                                              |
| **Author**        | Yuki Tanaka-Chen, CDO                                                   |
| **Date**          | 2026-06-02                                                              |
| **Status**        | Stage 2 Complete — Party A and CEO Approved ✅                          |
| **Design System** | Cartographic Luxe v2.0: Amber Bronze palette · Bonheur Royale nameplate |
| **Platform**      | Android 13+ (API 33)                                                    |
| **Screen Width**  | 393dp reference (≈ Pixel 7 / Galaxy S23 portrait)                       |
| **Status Bar**    | Transparent edge-to-edge                                                |
| **Nav Bar**       | Gesture navigation (no button row in reference frames)                  |
| **Scale**         | All wireframes at ~60-char width for terminal legibility                |
| **Notation**      | `·` = Mapbox 3D canvas rendering · `░` = scrim overlay                  |

---

## 2. Onboarding Screens (4 Screens)

The onboarding flow has been redesigned from the original 5-screen structure to 4 screens
(0–3). The Permissions screen was removed; the Features screen was consolidated. The
Mapbox SDK is **not initialized** during onboarding — Screen 3 uses static pre-rendered
reference images for the landmark grid.

---

### SCREEN 0 — Developer Token Entry (Prototype Phase Only)

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║  ← status bar (transparent)
╠══════════════════════════════════════════════════╣
║                                                  ║
║                 Mapaper                          ║  ← wordmark · Bonheur Royale Normal
║              48.8566° N, 2.3522° E               ║    amber primary
║                                                  ║    monospace coords below
║                                                  ║
║              Connect your map.                   ║  ← headline · bold
║                                                  ║
║  ┌────────────────────────────────────────────┐  ║
║  │ Mapbox Access Token               [label]  │  ║  ← outlined field
║  │  pk.eyJ1IjoiZXhhbXBsZSIsI…       [👁]      │  ║    password-masked
║  │  Prototype-phase only — not stored in       │  ║  ← helper text
║  │  production.                                │  ║
║  └────────────────────────────────────────────┘  ║
║                                                  ║
║  ┌────────────────────────────────────────────┐  ║
║  │                Continue                    │  ║  ← filled primary CTA
║  └────────────────────────────────────────────┘  ║    disabled when field empty
║                                                  ║
║              Skip — use demo mode                ║  ← ghost button
║                                                  ║
╚══════════════════════════════════════════════════╝

  Key interactions:
  ┌──────────────────────────────────────────────────────┐
  │  Token field empty → Continue button disabled        │
  │  Token field non-empty → Continue button enabled     │
  │  [👁] icon toggles plaintext / masked display        │
  │  Continue → writes mapaper_token → Screen 1          │
  │  Skip → writes mapaper_token="demo" → Screen 1       │
  │  Back gesture → exits app                            │
  └──────────────────────────────────────────────────────┘
```

> **Prototype-phase screen.** Removed at Stage 5. Production uses
> `BuildConfig.MAPBOX_ACCESS_TOKEN` injection per SRD SR-003.

---

### SCREEN 1 — Welcome Splash

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║                                           [Skip] ║  ← top-right
║  ▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓  ║
║  ▓▓▓  [ Full-bleed 3D landmark hero CSS bg  ]▓▓▓  ║  ← CSS gradient + SVG
║  ▓▓▓  [ warm amber sky · silhouette cityscape]▓▓▓ ║    no Mapbox SDK active
║  ▓▓▓                                        ▓▓▓  ║
║  ▓▓▓            Mapaper                     ▓▓▓  ║  ← wordmark top-center
║  ▓▓▓         350 · Landmarks · Worldwide    ▓▓▓  ║    monospace sub-label
║  ▓▓▓                                        ▓▓▓  ║
║  ▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓  ║
║                                                  ║
║  The world's cities,                             ║  ← tagline · bottom third
║  on your screen.                                 ║    italic em on second line
║                                                  ║
║  Photorealistic 3D landmarks. Four time-of-day   ║  ← sub-copy · secondary
║  moods. Fourteen cinematic filters. One tap.     ║
║                                                  ║
║  ┌────────────────────────────────────────────┐  ║
║  │                Get Started                 │  ║  ← filled primary CTA
║  └────────────────────────────────────────────┘  ║
╚══════════════════════════════════════════════════╝
```

---

### SCREEN 2 — Features Overview

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║                                           [Skip] ║
║                                                  ║
║  What you'll get                                 ║  ← eyebrow · caption
║  A new kind of wallpaper experience.             ║  ← title · bold
║                                                  ║
║  🗺  350 iconic landmarks                        ║  ← feature item
║       Hand-curated views of the world's          ║
║       greatest cities, each framed at its        ║
║       most cinematic angle.                      ║
║                                                  ║
║  🌅  Live time-of-day lighting                   ║  ← feature item
║       Dawn, day, dusk, or night — the scene      ║
║       adapts to your local time, every 60s.      ║
║                                                  ║
║  🎞  14 cinematic filters                        ║  ← feature item
║       Studio-grade color filters rendered        ║
║       in real-time via AGSL shaders.             ║
║                                                  ║
║  ┌────────────────────────────────────────────┐  ║
║  │         Choose Your First Landmark         │  ║  ← filled primary CTA
║  └────────────────────────────────────────────┘  ║
╚══════════════════════════════════════════════════╝
```

---

### SCREEN 3 — Pick a Landmark

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║                                                  ║
║  Your first landmark.                            ║  ← title · bold
║  Tap one to begin.                               ║  ← subtitle · secondary
║                                                  ║
║  ┌──────┐┌──────┐┌──────┐┌──────┐┌──────┐      ║  ← 5-col on mobile
║  │      ││      ││      ││      ││      │      ║    (4-col on ≥840dp)
║  │Eiffel││Frauen││Tokyo ││Statue││Sydney│      ║    gradient-swatch cards
║  │Tower ││kirche││Tower ││Libert││Opera │      ║    3:4 aspect ratio
║  └──────┘└──────┘└──────┘└──────┘└──────┘      ║
║  ┌──────┐┌──────┐┌──────┐┌──────┐              ║
║  │      ││      ││      ││      │              ║
║  │Sagrada│BigBen│Coloss.│Burj  │              ║
║  │Família│London│ Rome  │Khalif│              ║
║  └──────┘└──────┘└──────┘└──────┘              ║
║                                                  ║
║  © Mapbox · © OpenStreetMap                      ║  ← static attribution
║  ┌────────────────────────────────────────────┐  ║
║  │         Start Exploring →                  │  ║  ← enabled after tile tap
║  └────────────────────────────────────────────┘  ║
╚══════════════════════════════════════════════════╝

  After tile tap:
  ┌──────────────────────────────────────────────────────┐
  │  Selected tile: amber ring + scale(1.04) transform   │
  │  Start Exploring button: enabled                     │
  │  writes mapaper_last_landmark                        │
  │  writes mapaper_onboarding_completed = true          │
  │  launches Main App → camera flies to landmark        │
  └──────────────────────────────────────────────────────┘

  Wide screen (≥ 840dp): landmark grid uses 4-column layout
  constrained to min(960px, 100%) centered width.
```

---

### Main App Launch

```
  [Onboarding screens unmount — Main App div activates]
  [Mapbox GL map initializes with stored token]
  [Camera flies to selected landmark]
  [Initial state: Revealed Controls (5s auto-hide timer begins)]
  [600ms delay → Newcomer Tutorial auto-shows if tutorial_seen = false]
  → See APP STATE 2 (Revealed Controls) wireframe below
  → See NEWCOMER TUTORIAL wireframe below
```

---

## 2b. Newcomer Tutorial (PA-02)

_Auto-shows on first main app launch (600 ms after controls are revealed). Accessible
at any time via Settings → Help → Replay Tutorial. Tracked via `mp_tutorial_seen`
(localStorage). Three steps — dot pager, Next / Back navigation._

---

### TUTORIAL STEP 1 — Cinematic Filters

```
╔══════════════════════════════════════════════════╗
║  ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   ║
║  ░░░  3D Canvas (65% scrim — tutorial active) ░░ ║
║  ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   ║
║  ░  ╔══════════════════════════════════════╗  ░   ║
║  ░  ║                               [✕]   ║  ░   ║  ← close · top-right
║  ░  ║                                      ║  ░   ║
║  ░  ║          ● ◦ ◦                       ║  ░   ║  ← step 1 of 3
║  ░  ║                                      ║  ░   ║    active dot: amber
║  ░  ║            🎨                        ║  ░   ║  ← 48px icon
║  ░  ║                                      ║  ░   ║
║  ░  ║      Cinematic Filters               ║  ░   ║  ← title · Google Sans Flex 700
║  ░  ║                                      ║  ░   ║
║  ░  ║  Swipe through 14 studio-grade       ║  ░   ║  ← body · secondary
║  ░  ║  color filters in the reel at the    ║  ░   ║
║  ░  ║  bottom of the screen to transform   ║  ░   ║
║  ░  ║  your view.                          ║  ░   ║
║  ░  ║                                      ║  ░   ║
║  ░  ║  ┌──────────┐  ┌──────────────────┐  ║  ░   ║
║  ░  ║  │ [hidden] │  │    Next  →       │  ║  ░   ║  ← Back hidden on step 1
║  ░  ║  └──────────┘  └──────────────────┘  ║  ░   ║    Next: amber filled
║  ░  ║                                      ║  ░   ║
║  ░  ║         Skip Tutorial                ║  ░   ║  ← underlined text link
║  ░  ╚══════════════════════════════════════╝  ░   ║
║  ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   ║
╚══════════════════════════════════════════════════╝
```

---

### TUTORIAL STEP 2 — Explore Landmarks

```
╔══════════════════════════════════════════════════╗
║  ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   ║
║  ░░░  3D Canvas (65% scrim — tutorial active) ░░ ║
║  ░  ╔══════════════════════════════════════╗  ░   ║
║  ░  ║                               [✕]   ║  ░   ║
║  ░  ║                                      ║  ░   ║
║  ░  ║          ◦ ● ◦                       ║  ░   ║  ← step 2 of 3
║  ░  ║                                      ║  ░   ║
║  ░  ║            🗺️                        ║  ░   ║
║  ░  ║                                      ║  ░   ║
║  ░  ║      Explore Landmarks               ║  ░   ║
║  ░  ║                                      ║  ░   ║
║  ░  ║  Tap "Browse landmarks" to open the  ║  ░   ║
║  ░  ║  full panel, or hit Random for a     ║  ░   ║
║  ░  ║  surprise destination across         ║  ░   ║
║  ░  ║  350+ iconic locations.              ║  ░   ║
║  ░  ║                                      ║  ░   ║
║  ░  ║  ┌──────────┐  ┌──────────────────┐  ║  ░   ║
║  ░  ║  │ ← Back   │  │    Next  →       │  ║  ░   ║  ← Back: outlined
║  ░  ║  └──────────┘  └──────────────────┘  ║  ░   ║    Next: amber filled
║  ░  ║                                      ║  ░   ║
║  ░  ║         Skip Tutorial                ║  ░   ║
║  ░  ╚══════════════════════════════════════╝  ░   ║
╚══════════════════════════════════════════════════╝
```

---

### TUTORIAL STEP 3 — Set as Wallpaper

```
╔══════════════════════════════════════════════════╗
║  ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   ║
║  ░░░  3D Canvas (65% scrim — tutorial active) ░░ ║
║  ░  ╔══════════════════════════════════════╗  ░   ║
║  ░  ║                               [✕]   ║  ░   ║
║  ░  ║                                      ║  ░   ║
║  ░  ║          ◦ ◦ ●                       ║  ░   ║  ← step 3 of 3
║  ░  ║                                      ║  ░   ║
║  ░  ║            📱                        ║  ░   ║
║  ░  ║                                      ║  ░   ║
║  ░  ║      Set as Wallpaper                ║  ░   ║
║  ░  ║                                      ║  ░   ║
║  ░  ║  Tap the amber Save button to        ║  ░   ║
║  ░  ║  capture the current view and set    ║  ░   ║
║  ░  ║  it as your home screen or lock      ║  ░   ║
║  ░  ║  screen wallpaper.                   ║  ░   ║
║  ░  ║                                      ║  ░   ║
║  ░  ║  ┌──────────┐  ┌──────────────────┐  ║  ░   ║
║  ░  ║  │ ← Back   │  │   Got it!  ✓     │  ║  ░   ║  ← Back: outlined
║  ░  ║  └──────────┘  └──────────────────┘  ║  ░   ║    Got it!: amber filled
║  ░  ║         [Skip Tutorial hidden]        ║  ░   ║  ← hidden on final step
║  ░  ╚══════════════════════════════════════╝  ░   ║
╚══════════════════════════════════════════════════╝

  Interactions:
  ┌──────────────────────────────────────────────────────┐
  │  Next → (step 1–2): advance step, update dot pager   │
  │  Back (step 2–3): retreat step, update dot pager     │
  │  Got it! ✓ (step 3): dismiss + write tutorial_seen   │
  │  ✕ / Skip / scrim tap: dismiss + write tutorial_seen │
  │  Replay: Settings → Help → Replay Tutorial           │
  │    → closes settings sheet → 300ms → openTutorial()  │
  └──────────────────────────────────────────────────────┘
```

---

## 3. Main App States (7 States)

---

### APP STATE 1 — Idle Canvas (Default)

_After 5 seconds of inactivity when Auto-hide enabled (PA-03). Maximum immersion._

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║  ← transparent status bar
╠══════════════════════════════════════════════════╣
║ ╭──────────────────────────╮                     ║
║ │📍Frauenkirche·19:47·🌅   │                     ║  ← "Now" pill
║ ╰──────────────────────────╯                     ║    60% opacity · 32dp H
║                                                  ║
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·   ║
║  ·                                           ·   ║
║  ·      3D Mapbox Standard Canvas            ·   ║  ← MapboxMap full-screen
║  ·      Frauenkirche, Munich                 ·   ║    show3dLandmarks=true
║  ·      lightPreset: dusk                    ·   ║    show3dObjects=true
║  ·      pitch: 65°  bearing: 210°  zoom:17   ·   ║
║  ·                                           ·   ║
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·   ║
║  ·                                           ·   ║
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·   ║
║  ·                                           ·   ║
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·   ║
║                                                  ║
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·   ║
║                                    ──────────    ║  ← 4dp edge indicator
║ © Mapbox · © OpenStreetMap         (@ 40% α)    ║  ← attribution chip 40%α
╚══════════════════════════════════════════════════╝

  Component dims:   "Now" pill: 32dp H · 60% alpha
                    Attribution chip: 24dp H · 40% alpha
                    Bottom indicator: 4dp line · border-subtle
                    FABs: alpha=0 (touch passes through)
                    Filter strip: alpha=0

  Trigger to next:  Single tap anywhere → State 2 (Revealed)
```

---

### APP STATE 2 — Revealed Controls

_Full control set visible. Chrome fades in over 200ms. 5s auto-hide timer running when enabled (PA-03)._

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║ ╭──────────────────────────────────────────────╮ ║
║ │  Frauenkirche                                │ ║  ← full nameplate revealed
║ │  Munich, Germany  48.1372°N  11.5730°E  🌅   │ ║    Bonheur Royale Normal
║ ╰──────────────────────────────────────────────╯ ║    Roboto Mono coords
║                                                  ║    fade-up 500ms animation
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·   ║
║  ·                                           ·   ║
║  ·      3D Mapbox Standard Canvas            ·   ║  ← MapboxMap full-screen
║  ·      Frauenkirche, Munich                 ·   ║    gestures pass through
║  ·      lightPreset: dusk                    ·   ║    when controls revealed
║  ·                                           ·   ║
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·   ║
║                                                  ║
╠══════════════════════════════════════════════════╣
║   🗺 Browse landmarks ▲                          ║  ← Panel Peek Pill
╠══════════════════════════════════════════════════╣
║  [○Orig] [●Warm] [○Cine] [○X-Proc] [○Faded] ▶   ║  ← Filter Reel (scroll)
║                                                  ║    dot swatch per chip
╠══════════════════════════════════════════════════╣
║  ╭──────────────────────────────────────────╮    ║
║  │  ⟳ Random  ⌕ Search  [↑ Save]  ⏱  ⚙  │    ║  ← Action Dock
║  ╰──────────────────────────────────────────╯    ║    Save = amber primary btn
╠══════════════════════════════════════════════════╣
║ © Mapbox · © OpenStreetMap           (@ 100% α)  ║  ← attribution chip 100%α
╚══════════════════════════════════════════════════╝

  Bottom Chrome (top → bottom):
    1. Panel Peek Pill: "🗺 Browse landmarks ▲" — taps open Landmark Panel
    2. Filter Reel: horizontal scroll · dot swatch + label per chip
    3. Action Dock: unified bar · 5 buttons (Random · Search · Save · History · Settings)
       Save = amber-filled primary · others = surface-glass secondary

  Nameplate:  Full-nameplate animates in when revealed (opacity+translateY 500ms)
              Bonheur Royale Normal for landmark name · Roboto Mono for coords
  Auto-hide:  Inactivity timer: 5s when enabled (PA-03) → fade to State 1 (200ms ease-out)
  Fade-in:    200ms ease-in from State 1 (all chrome simultaneously)
  Gestures:   canvas-tap pointer-events: none when revealed → Mapbox receives
              all pinch/rotate/drag events directly
```

---

### APP STATE 3 — Landmark Panel Open

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║ ╭──────────────────────────╮                     ║
║ │📍Frauenkirche·19:47·🌅   │                     ║
║ ╰──────────────────────────╯                     ║
║  ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   ║
║  ░░░░░░░░░  3D Canvas (40% dim scrim)  ░░░░░░   ║  ← canvas 60% brightness
║  ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   ║
║  ░  ╔════════════════════════════════════════╗   ║
║  ░  ║   ─────────────────                   ║   ║  ← drag handle 32×3dp
║  ░  ║  [🗺 Landmarks]  [✈ Transportation]    ║   ║  ← tab row
║  ░  ║  [All] [Germany] [France] [USA] [Japan]▶ ║   ║  ← country chips row
║  ░  ╠════════════════════════════════════════╣   ║
║  ░  ║  ⭐ FEATURED                           ║   ║  ← section header
║  ░  ╠════════════════════════════════════════╣   ║    type-header · all-caps
║  ░  ║  ⭐ Frauenkirche   Munich, DE       →  ║   ║  ← featured row
║  ░  ║  ⭐ Fernsehturm    Berlin, DE       →  ║   ║    48dp height
║  ░  ║  ⭐ Stuttgarter TV Stuttgart, DE    →  ║   ║    content-primary name
║  ░  ╠════════════════════════════════════════╣   ║    content-secondary city
║  ░  ║  COUNTRY LANDMARKS                    ║   ║  ← section header
║  ░  ╠════════════════════════════════════════╣   ║
║  ░  ║  🇦🇺 Australia                        ║   ║  ← country sticky header
║  ░  ║    Sydney Opera House  Sydney     →  ║   ║
║  ░  ║    Harbour Bridge      Sydney     →  ║   ║
║  ░  ║  🇧🇷 Brazil                           ║   ║
║  ░  ║    Christ Redeemer     Rio        →  ║   ║
╠══════════════════════════════════════════════════╣
║ ◀ [Original] [Warm] [Cinematic] [X-Process]  ▶   ║  ← filter strip (below)
╠══════════════════════════════════════════════════╣
║ © Mapbox · © OpenStreetMap           (@ 100% α)  ║
╚══════════════════════════════════════════════════╝

  Sheet height:  60% of screen (expandable to 95% via drag-up)
  Slide-in:      300ms ease-out from bottom
  On row tap:    Sheet slides down (250ms) → camera flyTo landmark
  Dismiss:       Drag-down · back · tap scrim area
```

---

### APP STATE 4 — Search Open

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║ ╭──────────────────────────╮                     ║
║ │📍Frauenkirche·19:47·🌅   │                     ║
║ ╰──────────────────────────╯                     ║
║  ░░░░░░░░░░░░  3D Canvas dim  ░░░░░░░░░░░░░░░░   ║
║  ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   ║
║  ░  ╔════════════════════════════════════════╗   ║
║  ░  ║   ─────────────────                   ║   ║  ← drag handle
║  ░  ║  ┌──────────────────────────────────┐ ║   ║
║  ░  ║  │ 🔍  Colosseum                    │ ║   ║  ← OutlinedTextField
║  ░  ║  └──────────────────────────────────┘ ║   ║    auto-focused + keyboard
║  ░  ╠════════════════════════════════════════╣   ║
║  ░  ║  RESULTS (1)                          ║   ║  ← results count header
║  ░  ╠════════════════════════════════════════╣   ║
║  ░  ║  Colosseum                         →  ║   ║  ← 48dp result row
║  ░  ║  Rome, Italy                          ║   ║    name + city/country
║  ░  ╠════════════════════════════════════════╣   ║
║  ░  ║                                       ║   ║
║  ░  ╚════════════════════════════════════════╝   ║
║  ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░   ║
║  ╔══════════════════════════════════════════╗     ║
║  ║  [q][w][e][r][t][y][u][i][o][p]         ║     ║  ← system keyboard
║  ║  [a][s][d][f][g][h][j][k][l]            ║     ║    (auto-raised)
║  ║  [z][x][c][v][b][n][m][⌫]               ║     ║
║  ║  [123][  space  ][⏎]                    ║     ║
║  ╚══════════════════════════════════════════╝     ║
╚══════════════════════════════════════════════════╝

  Search:  In-memory · debounce 150ms · queries name_en, name, country
  Empty:   "No results for 'query'" + "Browse all landmarks" CTA
  Tap row: Sheet dismisses → camera flyTo landmark
```

---

### APP STATE 5 — History Open

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║ ╭──────────────────────────╮                     ║
║ │📍Frauenkirche·19:47·🌅   │                     ║
║ ╰──────────────────────────╯                     ║
║  ░░░░░░░░░  3D Canvas dim  ░░░░░░░░░░░░░░░░░░   ║
║  ░  ╔════════════════════════════════════════╗   ║
║  ░  ║   ─────────────────                   ║   ║
║  ░  ║  🕐  HISTORY                          ║   ║  ← section title
║  ░  ╠════════════════════════════════════════╣   ║
║  ░  ║  Frauenkirche          2 min ago       ║   ║  ← history row
║  ░  ║  Munich, Germany       🌅 dusk         ║   ║    48dp height
║  ░  ╠════════════════════════════════════════╣   ║    name + city/country
║  ░  ║  Eiffel Tower          15 min ago      ║   ║    + relative time
║  ░  ║  Paris, France         ☀️ day           ║   ║    + light preset at view
║  ░  ╠════════════════════════════════════════╣   ║
║  ░  ║  Tokyo Tower           1 hr ago        ║   ║
║  ░  ║  Tokyo, Japan          🌙 night         ║   ║
║  ░  ╠════════════════════════════════════════╣   ║
║  ░  ║  Statue of Liberty     Yesterday       ║   ║
║  ░  ║  New York City, USA    🌅 dusk          ║   ║
║  ░  ╠════════════════════════════════════════╣   ║
║  ░  ║  (scrollable · last 200 entries)       ║   ║
║  ░  ╚════════════════════════════════════════╝   ║
╠══════════════════════════════════════════════════╣
║ ◀ [Original] [Warm] [Cinematic] [X-Process]  ▶   ║
╠══════════════════════════════════════════════════╣
║ © Mapbox · © OpenStreetMap                       ║
╚══════════════════════════════════════════════════╝

  FIFO cap: 200 entries (oldest removed when cap exceeded — PRD NFR-DATA-01)
  Empty state: "No landmarks viewed yet."
```

---

### APP STATE 6 — Filter Active (Filter Reel)

_Placed adjacent to APP STATE 2 for reading continuity. Filter selection is a visual sub-state of
Revealed Controls — `applyFilter()` does not change `state.isRevealed` or `state.openSheet`._

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║ ╭──────────────────────────╮                     ║
║ │📍Frauenkirche·19:47·🌅   │                     ║
║ ╰──────────────────────────╯                     ║
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·   ║
║  ·                                           ·   ║
║  ·   ◉ CINEMATIC FILTER ACTIVE               ·   ║  ← canvas annotation only
║  ·   Orange-and-teal split-tone              ·   ║    (not an actual UI element)
║  ·   applied via AGSL RenderEffect           ·   ║
║  ·                                           ·   ║
║  ·   (No layout change — remains in          ·   ║
║  ·    APP STATE 2; auto-hide timer resets    ·   ║
║  ·    on each filter tap)                    ·   ║
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·   ║
╠══════════════════════════════════════════════════╣
║  🗺 Browse landmarks ▲                           ║  ← Panel Peek (unchanged)
╠══════════════════════════════════════════════════╣
║ ◀ [○Orig] [○Warm] [◉CINE] [○X-Pro] [○Fade] ▶   ║  ← ◉ amber border+tint
╠══════════════════════════════════════════════════╣
║  ╭────────────────────────────────────────╮      ║
║  │  ⟲ Rndm  🔍 Srch  [↑ Save]  🕐  ⚙  │      ║  ← Action Dock (5 buttons)
║  ╰────────────────────────────────────────╯      ║
╠══════════════════════════════════════════════════╣
║ © Mapbox · © OpenStreetMap                       ║
╚══════════════════════════════════════════════════╝

  Selected chip style:  content-accent (amber) · border-prominent
                        state-selected bg tint · 150ms ease-in transition
  Canvas effect:        AGSL shader within 100ms of tap (PRD AC §4.4.2)
  Auto-hide timer:      Resets on each filter tap — controls stay visible
  Layout note:          No structural change from APP STATE 2; applyFilter()
                        only sets state.activeFilter and swaps CSS class.
```

---

### APP STATE 7 — Save+Set Flow

#### Step 7a — Capture (user-invisible, ≤500ms)

```
[All chrome alpha = 0.0 for PixelCopy frame]
[PixelCopy.request() captures composite at getDesiredMinimumWidth/Height]
[Chrome alpha restores immediately after capture]
→ Advances to Step 7b
```

#### Step 7b — Preview & Crop

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║  SAVE AS WALLPAPER                        [✕]   ║  ← title bar · back = ✕
╠══════════════════════════════════════════════════╣
║                                                  ║
║  ┌────────────────────────────────────────────┐  ║
║  │                                            │  ║
║  │   ████████████████████████████████████    │  ║  ← captured bitmap
║  │   █  Frauenkirche, Munich render w/  █    │  ║    pan+zoom gestures
║  │   █  Cinematic filter applied        █    │  ║    to adjust crop
║  │   █  (static frame — no live map)    █    │  ║
║  │   ████████████████████████████████████    │  ║
║  │                                            │  ║
║  └────────────────────────────────────────────┘  ║
║                                                  ║
║  WHERE TO SET?                                   ║  ← wallpaper target
║  ◉ Home + Lock screen (recommended)              ║    radio group
║  ○ Home screen only                              ║    sticky pref
║  ○ Lock screen only                              ║    mapaper_wallpaper_target
║                                                  ║
║  ┌────────────────────────────────────────────┐  ║
║  │          S E T  W A L L P A P E R         │  ║  ← primary filled CTA
║  └────────────────────────────────────────────┘  ║    content-accent color
║  ┌────────────────────────────────────────────┐  ║
║  │          S A V E  T O  G A L L E R Y      │  ║  ← secondary outlined CTA
║  └────────────────────────────────────────────┘  ║
║                                                  ║
║ © Mapbox · © OpenStreetMap           (@ 100% α)  ║  ← attribution VISIBLE
╚══════════════════════════════════════════════════╝

  FLAG_SECURE:  Applied to this screen (blocks screenshot of wallpaper)
  Success:      "Wallpaper set! Also saved to your gallery." toast
                → Screen dismissed → live Mapbox map restores
  Error (WP):   "Could not set wallpaper — please try again." toast
  Error (MS):   "Could not save to gallery." toast (wallpaper still set)
```

---

### APP STATE 8 — Settings

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║  ╭──────────────────────────────────────────────╮║
║  │  ⚙  Settings                           [✕]  │║  ← bottom sheet · handle
║  ╠════════════════════════════════════════════╣  ║
║  ║  MAP DISPLAY                               ║  ║  ← section header
║  ╠════════════════════════════════════════════╣  ║
║  ║  Auto Light Preset                 [◉ ON] ║  ║  ← toggle · default ON
║  ║  Match map lighting to time of day.        ║  ║    auto dawn/day/dusk/night
║  ║                                            ║  ║
║  ║  [🌅 Dawn] [☀ Day] [🌆 Dusk] [🌙 Night]   ║  ║  ← manual presets (hidden
║  ║   (shown only when Auto disabled)          ║  ║     when Auto is ON)
║  ║                                            ║  ║
║  ║  3D Landmarks                       [◉ ON]║  ║  ← toggle
║  ║  3D Buildings                       [◉ ON]║  ║  ← toggle
║  ║  Auto-hide Controls                 [◉ ON]║  ║  ← toggle · default ON (PA-03)
║  ║  Hide control panel after 5 s of          ║  ║    OFF = panel always visible
║  ║  inactivity.                              ║  ║
║  ╠════════════════════════════════════════════╣  ║
║  ║  MAP LABELS                                ║  ║  ← section header
║  ╠════════════════════════════════════════════╣  ║
║  ║  Place Labels                       [○ off]║  ║  ← toggle · default OFF
║  ║  Road Labels                        [○ off]║  ║  ← toggle · default OFF
║  ║  POI Labels                         [○ off]║  ║  ← toggle · default OFF
║  ║  Transit Labels                     [○ off]║  ║  ← toggle · default OFF
║  ╠════════════════════════════════════════════╣  ║
║  ║  PRIVACY                                   ║  ║  ← section header
║  ╠════════════════════════════════════════════╣  ║
║  ║  Mapbox Telemetry                   [◉ ON]║  ║  ← toggle · default ON
║  ║  [Mapbox Privacy Policy ↗]                ║  ║  ← external link
║  ╠════════════════════════════════════════════╣  ║
║  ║  HELP                                      ║  ║  ← section header (PA-02)
║  ╠════════════════════════════════════════════╣  ║
║  ║  Replay Tutorial                        ›  ║  ║  ← tappable row
║  ║  Show the newcomer tutorial again.         ║  ║    closes sheet → 300ms delay
║  ╠════════════════════════════════════════════╣  ║
║  ║  MAPAPER v1.0.0-prototype                  ║  ║  ← version footer
║  ╚════════════════════════════════════════════╝  ║
╠══════════════════════════════════════════════════╣
║  [○Orig] [●Warm] [○Cine] [○X-Proc]  ▶            ║
╠══════════════════════════════════════════════════╣
║ © Mapbox · © OpenStreetMap                       ║
╚══════════════════════════════════════════════════╝

  Map Display:  All 4 config properties via Mapbox setConfigProperty("basemap", …)
                lightPreset: "dawn"|"day"|"dusk"|"night" (auto from time or manual)
                show3dLandmarks: boolean · show3dObjects: boolean
                Manual preset row only visible when Auto Light Preset = OFF
                Auto-hide Controls: default ON — hides panel after 5 s inactivity (PA-03)
  Map Labels:   showPlaceLabels, showRoadLabels, showPointOfInterestLabels,
                showTransitLabels — all default OFF for clean wallpaper aesthetic
  Privacy:      Mapbox Telemetry toggle wires to SDK telemetry-disable API (SRD SR-015)
                All states persist in localStorage (prototype) / DataStore (production)
  Help:         Replay Tutorial row → closes settings → 300 ms → openTutorial() (PA-02)
```

---

## 4. Cartographic Luxe — Idle vs Revealed Comparison

_Side-by-side: the same moment, two states. Tap anywhere on the Idle canvas → Revealed._

```
════════════════════════════════════════════════════════════════════════
  IDLE CANVAS                     REVEALED CONTROLS
  (Default · ~98% canvas)         (After tap · 5s auto-hide when enabled)
════════════════════════════════════════════════════════════════════════
╔═══════════════════════╗         ╔═══════════════════════╗
║ 9:41     WiFi ████░  ║         ║ 9:41     WiFi ████░  ║
╠═══════════════════════╣         ╠═══════════════════════╣
║╭─────────────────────╮║ 60%α   ║  Frauenkirche          ║ full nameplate
║│📍Munich·19:47·🌅    │║ pill   ║  Munich, Germany       ║ Bonheur Royale Normal
║╰─────────────────────╯║         ║  48.1372°N·11.5730°E 🌅║ Roboto Mono coords
║                       ║         ║                       ║
║  · · · · · · · · · ·  ║         ║  · · · · · · · · · ·  ║
║  ·                 ·  ║         ║  ·                 ·  ║
║  ·  3D CANVAS      ·  ║         ║  ·  3D CANVAS      ·  ║
║  ·  Frauenkirche   ·  ║         ║  ·  Frauenkirche   ·  ║
║  ·  Munich         ·  ║         ║  ·  Munich         ·  ║
║  ·  dusk preset    ·  ║         ║  ·  dusk preset    ·  ║
║  ·  ·  ·  ·  ·  ·  ·  ║         ║  ·  ·  ·  ·  ·  ·  ·  ║
║              ──────── ║ 4dp    ╠═══════════════════════╣
║© Mapbox·© OSM    40%α ║         ║ 🗺 Browse landmarks ▲ ║ ← peek pill
╚═══════════════════════╝         ╠═══════════════════════╣
                                  ║[Orig][Warm][Cine]  ▶  ║ ← filter reel
                                  ╠═══════════════════════╣
                                  ║⟳Random ⌕Srch [↑Save] ║ ← action dock
                                  ║         ⏱Hist  ⚙Sett  ║   Save=amber
                                  ╠═══════════════════════╣
                                  ║© Mapbox·© OSM  100%α  ║
                                  ╚═══════════════════════╝

  ┌────────────────────────────────────────────────────────────────────┐
  │ IDLE:     Attribution 40% · "Now" pill 60% · 4dp edge indicator  │
  │ REVEALED: Full nameplate · all chrome 100% · bottom chrome shown  │
  │ TRANSITION: 200ms ease-in-out opacity · no layout shift           │
  │ AUTO-HIDE: 5s inactivity when enabled (PA-03) → IDLE (200ms)      │
  │ GESTURES:  canvas-tap passes through to Mapbox when revealed      │
  └────────────────────────────────────────────────────────────────────┘
```

---

## 5. Key Interaction Annotations

### Action Dock

```
  ┌──────────────────────────────────────────────────────────────────┐
  │  Dock container: full-width pill · surface-glass 88% · 6dp top r │
  │  5 buttons: Random · Search · [Save] · History · Settings        │
  │  Save button: amber primary (--mp-primary #E8A74B) · filled      │
  │  Other buttons: surface-glass secondary · icon + label layout    │
  │  Button height: ~56dp · icon 20dp · label 11px caption           │
  │  Animation: fadeIn 200ms ease-in from idle state                 │
  │  Dock: alpha=0 during wallpaper PixelCopy capture                │
  │                                                                  │
  │  Wide screen (≥840dp): dock transforms to right-side vertical    │
  │  panel containing all controls                                   │
  │                                                                  │
  │  PRD AC satisfied:                                               │
  │  § 4.5 AC-2: All surfaces accessible from MainActivity           │
  │  § 4.5 AC-8: Random uses no-repeat N=60 sliding window           │
  └──────────────────────────────────────────────────────────────────┘
```

### Filter Reel

```
  ┌──────────────────────────────────────────────────────────────────┐
  │  Reel container: full-width · 48dp height                        │
  │  Background: surface-glass 72% · top border: border-subtle 1dp   │
  │  Chip: dot swatch (8dp circle) + label text                      │
  │  Chip corner radius: 8dp · 12dp H padding · 8dp V padding        │
  │  Chip gap: 4dp between chips in horizontal scroll                │
  │  Scroll: horizontal momentum · no snapping · 16dp fade edges     │
  │  Selected chip: amber border + amber text + swatch scale 1.2     │
  │                                                                  │
  │  Wide screen (≥840dp): reel switches to 2-column grid layout     │
  │  within the side panel (max-height 260px, overflow-y scroll)     │
  │                                                                  │
  │  PRD AC satisfied:                                               │
  │  § 4.4 AC-1: 14 filters in prescribed order (Original first)     │
  │  § 4.4 AC-2: AGSL applies within 100ms                           │
  │  § 4.4 AC-4: Strip renders ≥45 FPS during switch                 │
  │  § 4.4 AC-5: Silent fallback to Original on shader failure       │
  │  § 4.4 AC-9: Original is default · always first                  │
  └──────────────────────────────────────────────────────────────────┘
```

### Panel Peek Pill

```
  ┌──────────────────────────────────────────────────────────────────┐
  │  Peek pill: "🗺 Browse landmarks ▲" · full-width pill button     │
  │  Height: 40dp · surface-glass bg · amber icon + text             │
  │  Sits above filter reel in the bottom-chrome stack               │
  │  Tap: opens Landmark Panel ModalBottomSheet                      │
  │                                                                  │
  │  PRD AC satisfied:                                               │
  │  § 4.2 AC-1: Panel opens as ModalBottomSheet                     │
  │  § 4.5 AC-5: Panel tap → landmark panel expands                  │
  └──────────────────────────────────────────────────────────────────┘
```

### Nameplate (Full Revealed State)

```
  ┌──────────────────────────────────────────────────────────────────┐
  │  Nameplate container: absolute top-left, inset 20px              │
  │  Landmark name: Bonheur Royale Normal · clamp(36px, 10vw, 52px)  │
  │  City + country: Google Sans Flex 500 · 13px                     │
  │  Coordinates: Roboto Mono · 11px · amber primary color           │
  │  Light preset badge: Roboto Mono · icon + label                  │
  │  Animation: fade-up from translateY(8px) → 0 · 500ms ease-decel  │
  │  Idle: compact "Now" pill (landmark · time · preset icon)        │
  └──────────────────────────────────────────────────────────────────┘
```

---

## 6. Developer Token Input Mockup (Detailed)

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║                                                  ║
║                                                  ║
║              ╔══════════════════╗                ║
║              ║     Mapaper      ║                ║  ← wordmark
║              ╚══════════════════╝                ║    centered
║                                                  ║
║         Connect your map                         ║  ← 28sp Bold
║                                                  ║
║  ┌────────────────────────────────────────────┐  ║
║  │ Mapbox Developer Token                     │  ║  ← label (floating)
║  │                                            │  ║
║  │  pk.eyJ1IjoiZXhhbXBsZSIsI•••••••  [👁]    │  ║  ← value (masked)
║  │                                            │  ║    toggle icon
║  │──────────────────────────────────────────  │  ║  ← outlined border
║  │  This is temporary for the prototype       │  ║  ← helper text
║  │  phase. Production uses BuildConfig.        │  ║    type-caption
║  └────────────────────────────────────────────┘  ║    content-tertiary
║                                                  ║
║  ┌────────────────────────────────────────────┐  ║
║  │              C O N T I N U E              │  ║  ← primary button
║  └────────────────────────────────────────────┘  ║    filled · 48dp H
║          [disabled if field empty]               ║    disabled state:
║                                                  ║    content-tertiary bg
║          Skip — use demo mode                    ║  ← text link
║                                                  ║    type-caption
║                                                  ║    content-tertiary
╚══════════════════════════════════════════════════╝

  Validation states:
  ┌──────────────────────────────────────────────────────────────┐
  │  EMPTY field   → border: border-subtle  · Continue: disabled │
  │  NON-EMPTY     → border: border-prominent · Continue: enabled│
  │  INVALID token → (no validation at prototype stage)          │
  │  "pk.eyJ" hint → placeholder text suggests correct format    │
  └──────────────────────────────────────────────────────────────┘

  Production note:
  ┌──────────────────────────────────────────────────────────────┐
  │  This screen is REMOVED at Stage 5.                          │
  │  Production: token injected via BuildConfig.MAPBOX_ACCESS_   │
  │  TOKEN at build time (SRD SR-003). Never stored in source    │
  │  control (SRD SR-001, SR-002). This screen exists solely     │
  │  to allow Party A to review the prototype with their own     │
  │  Mapbox account token without modifying build config.        │
  └──────────────────────────────────────────────────────────────┘
```

---

## 7. localStorage State Map

The following localStorage keys mock Android DataStore behavior during the prototype review phase.
Each key maps to the production DataStore field it represents.

| localStorage Key               | Type         | Default Value                 | Production DataStore Field  | PRD Source                 |
| :----------------------------- | :----------- | :---------------------------- | :-------------------------- | :------------------------- |
| `mapaper_token`                | `string`     | `""` (empty)                  | N/A — BuildConfig injection | SRD SR-001–003             |
| `mapaper_onboarding_completed` | `boolean`    | `false`                       | `onboarding_completed`      | PRD §5 AC-4                |
| `mapaper_last_landmark`        | `string`     | `"lmk_eiffel_tower_paris_fr"` | `last_landmark_id`          | PRD §5.2 step 1            |
| `mapaper_filter_selection`     | `string`     | `"Original"`                  | `filter_selection`          | PRD AC §4.4 criterion 6    |
| `mapaper_wallpaper_target`     | `string`     | `"both"`                      | `wallpaper_target`          | PRD §4.5 Wallpaper Targets |
| `mapaper_history`              | `JSON array` | `[]`                          | DataStore history store     | PRD NFR-DATA-01            |
| `mapaper_random_window`        | `JSON array` | `[]`                          | Random window state (N=60)  | PRD §4.5 Random Pool       |
| `mp_tutorial_seen`             | `boolean`    | `false`                       | N/A — prototype-only key    | PA-02                      |

### localStorage Behavior Notes

**`mapaper_history`** — JSON array of objects, max 200 entries, FIFO eviction:

```json
[
  {
    "landmark_id": "lmk_eiffel_tower_paris_fr",
    "name_en": "Eiffel Tower",
    "city": "Paris",
    "country": "FR",
    "timestamp": "2026-05-31T19:45:00Z",
    "light_preset": "dusk"
  }
]
```

**`mapaper_random_window`** — JSON array of landmark IDs seen in the last 60 random taps:

```json
["lmk_eiffel_tower_paris_fr", "lmk_tokyo_tower_jp", "lmk_colosseum_rome_it"]
```

**`mapaper_token`** — Stored as plaintext in localStorage for prototype-phase convenience only.
This is explicitly **not** a pattern used in production (production: BuildConfig injection, SRD
SR-001 through SR-003).

---

_Authored by Yuki Tanaka-Chen, CDO — Stage 2 deliverable_
_Stage 2 Complete — Party A and CEO Peter Chen approved 2026-06-02 ✅_
_Paired IDS: `stage-2-prototype-ids/IDS.md`_
_Filter guide: `stage-2-prototype-ids/filter-style-guide.md`_

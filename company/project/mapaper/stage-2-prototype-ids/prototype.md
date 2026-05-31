# MAPAPER — Stage 2 Prototype Wireframes

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
**Document Type:** Prototype Wireframes (Party A Review Candidate)
**Author:** CDO Yuki Tanaka-Chen
**Date:** 2026-05-31
**Status:** Stage 2 Complete — Awaiting CEO Peter Chen Gate Approval ✅
**Paired Artifacts:** IDS.md · filter-style-guide.md · PRD v1.1
**Pipeline Stage:** Stage 2 — PRD → Mobile Prototype + IDS

---

## 1. Prototype Metadata

| Field             | Value                                                    |
| :---------------- | :------------------------------------------------------- |
| **Project**       | MAPAPER (`io.dev.mapaper`)                               |
| **Author**        | Yuki Tanaka-Chen, CDO                                    |
| **Date**          | 2026-05-31                                               |
| **Status**        | Party A Review Candidate                                 |
| **Design System** | Hybrid D+A: Minimal-chrome idle · Tap-to-reveal controls |
| **Platform**      | Android 13+ (API 33)                                     |
| **Screen Width**  | 393dp reference (≈ Pixel 7 / Galaxy S23 portrait)        |
| **Status Bar**    | Transparent edge-to-edge                                 |
| **Nav Bar**       | Gesture navigation (no button row in reference frames)   |
| **Scale**         | All wireframes at ~60-char width for terminal legibility |
| **Notation**      | `·` = Mapbox 3D canvas rendering · `░` = scrim overlay   |

---

## 2. Onboarding Screens (5 Screens)

---

### SCREEN 1 — Developer Token Input (Prototype Phase Only)

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║  ← status bar (transparent)
╠══════════════════════════════════════════════════╣
║                                                  ║
║                                                  ║
║              ┌──────────────────┐                ║
║              │   M A P A P E R  │                ║  ← MAPAPER wordmark
║              │    ─────────     │                ║    centered · type-hero
║              └──────────────────┘                ║
║                                                  ║
║         Connect your map                         ║  ← 28sp Bold
║                                                  ║
║  Enter your Mapbox developer access token to     ║  ← 16sp Regular
║  load 3D landmark maps.                          ║    type-onboard
║                                                  ║
║  ┌────────────────────────────────────────────┐  ║
║  │ Mapbox Developer Token                     │  ║  ← OutlinedTextField
║  │ ┌──────────────────────────────────────┐   │  ║    surface-elevated bg
║  │ │ pk.eyJ1IjoiZXh•••••••••••           │[👁]│  ║    password-masked
║  │ └──────────────────────────────────────┘   │  ║    toggle show/hide
║  │ This is temporary for the prototype phase  │  ║  ← helper text
║  │ and will not appear in the final app.      │  ║    type-caption
║  └────────────────────────────────────────────┘  ║
║                                                  ║
║  ┌────────────────────────────────────────────┐  ║
║  │              C O N T I N U E              │  ║  ← filled primary CTA
║  └────────────────────────────────────────────┘  ║    enabled when non-empty
║                                                  ║
║          Skip — use demo mode                    ║  ← type-caption · link
║                                                  ║    content-tertiary color
║                                                  ║
╚══════════════════════════════════════════════════╝

  Key interactions:
  ┌──────────────────────────────────────────────────────┐
  │  Token field empty → Continue button disabled        │
  │  Token field non-empty → Continue button enabled     │
  │  [👁] icon toggles plaintext / masked display        │
  │  Continue → writes mapaper_token → Screen 2          │
  │  Skip → writes mapaper_token="demo" → Screen 2       │
  │  Back gesture → exits app                            │
  └──────────────────────────────────────────────────────┘
```

---

### SCREEN 2 — Welcome

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║                                           [Skip] ║  ← top-right · type-caption
║                                                  ║
║  ▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓  ║
║  ▓▓▓                                        ▓▓▓  ║
║  ▓▓▓   [ Full-bleed static hero image       ]▓▓▓  ║  ← pre-rendered still
║  ▓▓▓   [ Eiffel Tower at dusk              ]▓▓▓  ║    no Mapbox SDK active
║  ▓▓▓   [ warm amber lighting               ]▓▓▓  ║
║  ▓▓▓   [ photorealistic 3D render          ]▓▓▓  ║
║  ▓▓▓                                        ▓▓▓  ║
║  ▓▓▓         M A P A P E R                  ▓▓▓  ║  ← wordmark top-center
║  ▓▓▓                                        ▓▓▓  ║    on image
║  ▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓  ║
║  ▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓  ║
║  ▓▓▓                                        ▓▓▓  ║
║  ▓▓▓   The world's cities,                  ▓▓▓  ║  ← 28sp Bold tagline
║  ▓▓▓   on your screen.                      ▓▓▓  ║    bottom-third overlay
║  ▓▓▓                                        ▓▓▓  ║
║  ▓▓▓  ┌──────────────────────────────────┐  ▓▓▓  ║
║  ▓▓▓  │          G E T  S T A R T E D   │  ▓▓▓  ║  ← filled CTA
║  ▓▓▓  └──────────────────────────────────┘  ▓▓▓  ║    48dp height
║  ▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓  ║
╚══════════════════════════════════════════════════╝
```

---

### SCREEN 3 — Permissions

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║                                           [Skip] ║
║                                                  ║
║                                                  ║
║              ┌──────────────────┐                ║
║              │                  │                ║
║              │    📱            │                ║  ← large phone+wallpaper
║              │   ┌──────┐       │                ║    icon · centered
║              │   │ map  │       │                ║    top half of screen
║              │   │ 🗺   │       │                ║
║              │   └──────┘       │                ║
║              └──────────────────┘                ║
║                                                  ║
║       Set beautiful wallpapers                   ║  ← 28sp Bold
║                                                  ║
║  MAPAPER can set your home and lock screen       ║  ← 15sp Regular
║  wallpaper directly — no extra apps needed.      ║    type-body
║  No location permissions are required.           ║
║                                                  ║
║  ─────────────────────────────────────────────   ║
║  🗺  Browse 350 iconic landmarks worldwide       ║  ← feature bullets
║  🎨  Apply 14 photography-style filters          ║    16sp
║  📱  Set as wallpaper in one tap                 ║
║  ─────────────────────────────────────────────   ║
║                                                  ║
║  ┌────────────────────────────────────────────┐  ║
║  │              C O N T I N U E              │  ║
║  └────────────────────────────────────────────┘  ║
║                                                  ║
╚══════════════════════════════════════════════════╝
```

---

### SCREEN 4 — Pick a Hero Landmark

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║                                           [Skip] ║
║                                                  ║
║  Choose your first landmark                      ║  ← 24sp Bold
║  Pick a city to start your journey.              ║  ← 15sp Regular
║                                                  ║
║  ┌──────────────┐┌──────────────┐┌──────────┐   ║
║  │              ││              ││          │   ║
║  │  Eiffel      ││  Frauenkirche││  Tokyo   │   ║  ← row 1
║  │  Tower       ││  ⭐Munich    ││  Tower⭐  │   ║    80dp height each
║  │  Paris, FR   ││  Germany     ││  Japan   │   ║    16dp corner radius
║  └──────────────┘└──────────────┘└──────────┘   ║
║                                                  ║
║  ┌──────────────┐┌──────────────┐┌──────────┐   ║
║  │              ││              ││          │   ║
║  │  Statue of   ││  Sydney      ││  Sagrada │   ║  ← row 2
║  │  Liberty ⭐  ││  Opera House ││  Família │   ║
║  │  NYC, USA    ││  Australia   ││  Spain   │   ║
║  └──────────────┘└──────────────┘└──────────┘   ║
║                                                  ║
║  ┌──────────────┐┌──────────────┐┌──────────┐   ║
║  │              ││              ││          │   ║
║  │  Big Ben     ││  Colosseum   ││  Burj    │   ║  ← row 3
║  │  London, UK  ││  Rome, Italy ││  Khalifa │   ║
║  │              ││              ││  Dubai   │   ║
║  └──────────────┘└──────────────┘└──────────┘   ║
║                                                  ║
║  © Mapbox · © OpenStreetMap                      ║  ← static attribution
║                                                  ║    type-caption · 100%
║                                                  ║
╚══════════════════════════════════════════════════╝

  After tile tap:
  ┌──────────────────────────────────────────────────────┐
  │  Selected tile: highlight ring (content-accent)      │
  │  ┌────────────────────────────────────────────────┐  │
  │  │          S T A R T  E X P L O R I N G        │  │  ← appears below grid
  │  └────────────────────────────────────────────────┘  │
  │  writes mapaper_last_landmark                        │
  │  writes mapaper_onboarding_completed = true          │
  │  launches MainActivity → camera flies to landmark    │
  └──────────────────────────────────────────────────────┘

  Key: ⭐ = advanced-facade city (premium 3D detail)
```

---

### SCREEN 5 — MainActivity Launch

```
  [No designed screen — OnboardingActivity.finish()]
  [MainActivity starts · camera flies to selected landmark]
  [Initial state: Revealed Controls (4s auto-hide timer begins)]
  → See APP STATE 2 (Revealed Controls) wireframe below
```

---

## 3. Main App States (8 States)

---

### APP STATE 1 — Idle Canvas (Default)

_After 4 seconds of inactivity. Maximum immersion._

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

_Full control set visible. Chrome fades in over 200ms. 4s auto-hide timer running._

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║ ╭──────────────────────────╮                     ║
║ │📍Frauenkirche·19:47·🌅   │                     ║  ← "Now" pill · 100% α
║ ╰──────────────────────────╯                     ║
║                                                  ║
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ┌──────┐  ║
║  ·                                    │  ↑   │  ║  ← Save & Set FAB
║  ·      3D Mapbox Standard Canvas     │ Save │  ║    44×44dp · 12dp r
║  ·      Frauenkirche, Munich          └──────┘  ║    surface-glass 72%
║  ·      lightPreset: dusk                        ║    elevation 6dp
║  ·                              8dp gap          ║
║  ·                                    ┌──────┐  ║  ← Random FAB
║  ·                                    │  ⟲   │  ║
║  ·                                    │Rndm  │  ║
║  ·                                    └──────┘  ║
║  ·                              8dp gap          ║
║  ·                                    ┌──────┐  ║  ← Search FAB
║  ·                                    │  🔍  │  ║
║  ·                                    │ Srch │  ║
║  ·                                    └──────┘  ║
║  ·                              8dp gap          ║
║  ·                                    ┌──────┐  ║  ← History FAB
║  ·                                    │  🕐  │  ║
║  ·                                    │ Hist │  ║
╠══════════════════════════════════════╧══════╧══╣
║  ── handle ──                                    ║  ← Panel Peek Row
║  Frauenkirche, Munich          swipe up ▲        ║    56dp height · surface-base
╠══════════════════════════════════════════════════╣
║ ◀ [Original] [Warm] [Cinematic] [X-Process]  ▶   ║  ← Filter strip (LazyRow)
║   [Faded] [Vivid] [Drama] [Mono] [Noir]          ║    48dp height
╠══════════════════════════════════════════════════╣
║ © Mapbox · © OpenStreetMap           (@ 100% α)  ║  ← attribution chip 100%α
╚══════════════════════════════════════════════════╝

  Component dims:   FAB: 44×44dp · 12dp corner · 16dp right margin
                    FAB gap: 8dp between each
                    FABs anchored above filter strip top edge
                    Panel Peek: 56dp · always above filter strip
                    Filter strip: 48dp height
                    Attribution: 24dp · left-aligned · above nav inset

  Settings FAB:     Below History FAB with 16dp separator gap (not shown — ⚙)
  Auto-hide:        Inactivity timer: 4s → fade to State 1 (200ms ease-out)
  Fade-in:          200ms ease-in from State 1 (all chrome simultaneously)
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

### APP STATE 6 — Filter Active (Cinematic Selected)

```
╔══════════════════════════════════════════════════╗
║  9:41                           WiFi  ████░  ║
╠══════════════════════════════════════════════════╣
║ ╭──────────────────────────╮                     ║
║ │📍Frauenkirche·19:47·🌅   │                     ║
║ ╰──────────────────────────╯                     ║
║                                                  ║
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ┌──────┐  ║
║  ·                                    │  ↑   │  ║
║  ·  ◉ CINEMATIC FILTER ACTIVE         │ Save │  ║  ← "◉" active filter badge
║  ·  Orange-and-teal split-tone        └──────┘  ║    on canvas annotation
║  ·  applied via AGSL RenderEffect                ║    (not actual UI element)
║  ·                                    ┌──────┐  ║
║  ·                                    │  ⟲   │  ║
║  ·                                    │Rndm  │  ║
║  ·                                    └──────┘  ║
║  ·                                    ┌──────┐  ║
║  ·                                    │  🔍  │  ║
║  ·                                    │ Srch │  ║
║  ·                                    └──────┘  ║
║  ·                                    ┌──────┐  ║
║  ·                                    │  🕐  │  ║
║  ·                                    │ Hist │  ║
╠══════════════════════════════════════╧══════╧══╣
║  ── handle ──                                    ║
║  Frauenkirche, Munich          swipe up ▲        ║
╠══════════════════════════════════════════════════╣
║ ◀ [Original] [Warm] [◉CINEMATIC] [X-Process] ▶  ║  ← ◉ selected chip
║                                                  ║    warm orange border+bg
╠══════════════════════════════════════════════════╣
║ © Mapbox · © OpenStreetMap                       ║
╚══════════════════════════════════════════════════╝

  Selected chip style:  content-accent (orange) · border-prominent
                        state-selected bg tint · 150ms ease-in transition
  Canvas effect:        AGSL shader within 100ms of tap (PRD AC §4.4.2)
  Auto-hide timer:      Resets on each filter tap — controls stay visible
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
║ ╭──────────────────────────╮                     ║
║ │📍Frauenkirche·19:47·🌅   │                     ║
║ ╰──────────────────────────╯                     ║
║  ░░░░░░░░░  3D Canvas dim  ░░░░░░░░░░░░░░░░░░   ║
║  ░  ╔════════════════════════════════════════╗   ║
║  ░  ║   ─────────────────                   ║   ║
║  ░  ║  ⚙  Settings                          ║   ║  ← title
║  ░  ╠════════════════════════════════════════╣   ║
║  ░  ║                                       ║   ║
║  ░  ║  Mapbox Telemetry                  [◉]║   ║  ← toggle ON (default)
║  ░  ║  Allow Mapbox to collect usage data   ║   ║    type-body
║  ░  ║  to improve map services.             ║   ║
║  ░  ║                                       ║   ║
║  ░  ║  [Mapbox Privacy Policy ↗]            ║   ║  ← external link
║  ░  ║                                       ║   ║
║  ░  ╠════════════════════════════════════════╣   ║
║  ░  ║  MAPAPER v1.0.0                       ║   ║  ← version footer
║  ░  ╚════════════════════════════════════════╝   ║
╠══════════════════════════════════════════════════╣
║ ◀ [Original] [Warm] [Cinematic] [X-Process]  ▶   ║
╠══════════════════════════════════════════════════╣
║ © Mapbox · © OpenStreetMap                       ║
╚══════════════════════════════════════════════════╝

  Toggle:  Default ON · state persists in mapaper_telemetry_enabled (localStorage)
           Wires to Mapbox SDK telemetry-disable API (SRD SR-015)
           Android Lead must verify correct v11.24.3 API method name (PRD CTO-09)
```

---

## 4. Hybrid D+A Design — Idle vs Revealed Comparison

_Side-by-side: the same moment, two states. Tap anywhere on the Idle canvas → Revealed._

```
════════════════════════════════════════════════════════════════════════
  IDLE CANVAS                     REVEALED CONTROLS
  (Default · ~98% canvas)         (After tap · 4s auto-hide)
════════════════════════════════════════════════════════════════════════
╔═══════════════════════╗         ╔═══════════════════════╗
║ 9:41     WiFi ████░  ║         ║ 9:41     WiFi ████░  ║
╠═══════════════════════╣         ╠═══════════════════════╣
║╭─────────────────────╮║         ║╭─────────────────────╮║
║│📍Munich·19:47·🌅    │║ 60%α   ║│📍Munich·19:47·🌅    │║ 100%α
║╰─────────────────────╯║         ║╰─────────────────────╯║
║                       ║         ║                       ║
║  · · · · · · · · · ·  ║         ║  · · · · · · ┌──────┐║
║  ·                 ·  ║         ║  ·            │  ↑   │║ ← Save
║  ·  3D CANVAS      ·  ║         ║  ·  3D CANVAS │ Save │║   44×44dp
║  ·  Frauenkirche   ·  ║         ║  ·            └──────┘║
║  ·  Munich         ·  ║         ║  ·                    ║   8dp gap
║  ·  dusk preset    ·  ║         ║  ·            ┌──────┐║ ← Random
║  ·                 ·  ║         ║  ·            │  ⟲   │║
║  ·  ·  ·  ·  ·  ·  ·  ║         ║  ·            └──────┘║
║  ·                 ·  ║         ║  ·                    ║   8dp gap
║  ·  ·  ·  ·  ·  ·  ·  ║         ║  ·            ┌──────┐║ ← Search
║  ·                 ·  ║         ║  ·            │  🔍  │║
║  ·  ·  ·  ·  ·  ·  ·  ║         ║  ·            └──────┘║
║  ·                 ·  ║         ║  ·                    ║   8dp gap
║  ·  ·  ·  ·  ·  ·  ·  ║         ║  ·            ┌──────┐║ ← History
║                       ║         ║               │  🕐  │║
║              ──────── ║ ← 4dp   ╠═══════════════╧══════╧╣
║© Mapbox·© OSM    40%α ║         ║ ── Frauenkirche ▲     ║ ← Peek row
╚═══════════════════════╝         ╠═══════════════════════╣
                                  ║[Orig][Warm][Cine]  ▶  ║ ← Filter strip
                                  ╠═══════════════════════╣
                                  ║© Mapbox·© OSM  100%α  ║
                                  ╚═══════════════════════╝

  ┌────────────────────────────────────────────────────────────────┐
  │ IDLE: Attribution 40% · "Now" pill 60% · swipe indicator only │
  │ REVEALED: All chrome 100% · FABs visible · filter strip shown │
  │ TRANSITION: 200ms ease-in-out opacity · no layout shift       │
  │ AUTO-HIDE: 4s inactivity → fade back to IDLE (200ms ease-out) │
  └────────────────────────────────────────────────────────────────┘
```

---

## 5. Key Interaction Annotations

### FAB Stack

```
  ┌──────────────────────────────────────────────────────────────────┐
  │  FAB: 44×44dp visible · 48×48dp touch target (4dp outset)       │
  │  Corner radius: 12dp (premium squircle, not pill)                │
  │  Background: surface-glass (#0A0A0C at 72% opacity)              │
  │  Elevation: 6dp → shadow: 0 4px 16px rgba(0,0,0,0.56)           │
  │  Right margin: 16dp from screen edge                             │
  │  Icon size: 20dp · color: content-primary (#F2F2F7)              │
  │  Gap between FABs: 8dp                                           │
  │  All FABs: alpha=0 during wallpaper PixelCopy capture            │
  │                                                                  │
  │  PRD AC satisfied:                                               │
  │  § 4.5 AC-2: All surfaces accessible from MainActivity           │
  │  § 4.5 AC-8: Random FAB uses no-repeat N=60 sliding window       │
  └──────────────────────────────────────────────────────────────────┘
```

### Filter Strip

```
  ┌──────────────────────────────────────────────────────────────────┐
  │  Strip container: full-width · 48dp height                       │
  │  Background: surface-glass 72% · top border: border-subtle 1dp   │
  │  Chip: 32dp height · 12dp H padding · 8dp V padding              │
  │  Chip corner radius: 8dp                                         │
  │  Chip gap: 4dp between chips in LazyRow                          │
  │  Scroll: horizontal momentum · no snapping · 16dp fade edges     │
  │                                                                  │
  │  PRD AC satisfied:                                               │
  │  § 4.4 AC-1: 14 filters in prescribed order                      │
  │  § 4.4 AC-2: AGSL applies within 100ms                           │
  │  § 4.4 AC-4: Strip renders ≥45 FPS during switch                 │
  │  § 4.4 AC-5: Silent fallback to Original on shader failure       │
  │  § 4.4 AC-9: Original is default · always first                  │
  └──────────────────────────────────────────────────────────────────┘
```

### Panel Peek Row

```
  ┌──────────────────────────────────────────────────────────────────┐
  │  Peek row height: 56dp · background: surface-base (fully opaque) │
  │  Drag indicator: 32×3dp pill · border-subtle · centered · 8dp top│
  │  Landmark name: type-landmark (18sp SemiBold) · left 16dp        │
  │  City/country: type-city (14sp Regular) · content-secondary      │
  │  Swipe hint: "swipe up ▲" · type-caption · right-aligned        │
  │                                                                  │
  │  PRD AC satisfied:                                               │
  │  § 4.2 AC-1: Panel opens as ModalBottomSheet                     │
  │  § 4.5 AC-5: Panel tap → landmark panel expands                  │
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
║              ║   M A P A P E R ║                ║  ← wordmark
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
_Party A review candidate · Awaiting CEO Peter Chen gate sign-off ✅_
_Paired IDS: `stage-2-prototype-ids/IDS.md`_
_Filter guide: `stage-2-prototype-ids/filter-style-guide.md`_

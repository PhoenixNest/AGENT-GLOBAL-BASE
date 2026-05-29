# UI Line Art — MAPAPER: Single-Activity IA Design Samples (R5)

---

## Metadata

| Field                | Value                                                                                          |
| -------------------- | ---------------------------------------------------------------------------------------------- |
| **Investigation ID** | `2026-05-28-mapaper-requirements-investigation`                                                |
| **Project Name**     | MAPAPER (Party A — Client #2)                                                                  |
| **Requirement**      | R5 — Single-Activity, immersive flat-minimalist UI/UX                                          |
| **Date Authored**    | 2026-05-29                                                                                     |
| **Author**           | CDO (Yuki Tanaka-Chen) · multi-agent design panel                                              |
| **Pipeline Stage**   | Stage 0 reference → Stage 2 IDS input                                                          |
| **Primary Consumer** | CDO (Yuki Tanaka-Chen) — selects, combines, or supersedes these samples at Stage 2 IDS         |
| **Parent Document**  | [`research-report.md`](./research-report.md) § Finding 5                                      |

---

## Purpose

This document contains the Stage 0 UI line art reference samples for MAPAPER's R5 single-Activity IA. It is provided to the CDO as input for the Stage 2 Interactive Design Specification (IDS) and prototype. **None of the samples in this document constitute a design decision** — the authoritative design is the Stage 2 IDS deliverable.

---

## Context

**Seven required UI surfaces (R5):**

1. Country-categorised landmark panel (swipe-up `ModalBottomSheet`)
2. Random landmark switcher (FAB)
3. Search (`ModalBottomSheet` with search field + result list)
4. History (`ModalBottomSheet` — reverse-chronological)
5. Filter switcher (horizontal strip — 14 filters: Original, Vivid, Drama, Mono, Noir, Cinematic, Faded, Warm, Cool, Sepia, Bleach Bypass, Cross-Process, Tilt-Shift, Vignette)
6. Save and Set as Wallpaper (preview + crop + destination picker)
7. Always-visible Mapbox 3D canvas background

**Persistent elements across all main screens:**

- Top-left "now" pill — city · local time · light-preset icon (🌅/☀️/🌆/🌙)
- Mapbox attribution chip — "© Mapbox · © OpenStreetMap" (always visible — required by ToS)
- Panel handle at bottom edge with landmark name (before swipe-up)
- 8 cities carry the "⭐ Premium Detail" badge (Q-FACADE-1): Munich, Berlin, Stuttgart, San Francisco, NYC, Las Vegas, Helsinki, Tokyo

---

## Overall Reference — Full IA State Map (all six screen states)

```
MAPAPER · Stage 0 IA State Map · CDO: Yuki Tanaka-Chen · 2026-05-29
═══════════════════════════════════════════════════════════════════════════════════════

  ① DEFAULT CANVAS         ② LANDMARK PANEL          ③ SEARCH OPEN
╔═══════════════════════╗  ╔═══════════════════════╗  ╔═══════════════════════╗
║ 9:41      ▲▼ [Bat]   ║  ║ 9:41      ▲▼ [Bat]   ║  ║ 9:41      ▲▼ [Bat]   ║
║[P]Munich·19:47·[Dsk]  ║  ║[P]Munich·19:47·[Dsk]  ║  ║[P]Munich·19:47·[Dsk]  ║
║                       ║  ║  · 3D CANVAS (dim) ·  ║  ║  · 3D CANVAS (dim) ·  ║
║  · 3D LANDMARK VIEW · ║  ║  ·  ·  ·  ·  ·  ·  · ║  ║  ·  ·  ·  ·  ·  ·  · ║
║  · (Mapbox Standard) ·║  ║  · ╔═════════════════╗ ║  ║  · ╔═════════════════╗ ║
║  ·  ·  ·  ·  ·  ·  · ║  ║  · ║  ── ── ── ──    ║ ║  ║  · ║ ── ── ── ──   ║ ║
║  ·  ·  ·  ·  ·  ·  · ║  ║  · ║    LANDMARKS     ║ ║  ║  · ║[S]│ Search…   ║ ║
║  ·  ·  ·  ·    [↑S] ·║  ║  · ╠═════════════════╣ ║  ║  · ╠═════════════════╣ ║
║  ·  ·  ·  ·    [⟲R] ·║  ║  · ║ [M]Ctry|[T]Tra  ║ ║  ║  · ║ Eiffel Tw, FR ║ ║
║  ·  ·  ·  ·    [🔍Q] ·║  ║  · ╠═════════════════╣ ║  ║  · ║ Tokyo Twr, JP ║ ║
║  ·  ·  ·  ·    [🕐H] ·║  ║  · ║ ⭐ Munich  (8)  ║ ║  ║  · ║ Big Ben, UK   ║ ║
║  ·  ·  ·  ·  ·  ·  · ║  ║  · ║ ⭐ Berlin  (9)  ║ ║  ║  · ╚═════════════════╝ ║
║  ·  ·  ·  ·  ·  ·  · ║  ║  · ║   NYC     (12)  ║ ║  ║               [↑S] ·║
║  ·  ·  ·  ·  ·  ·  · ║  ║  · ║   Tokyo   (10)  ║ ║  ║               [⟲R] ·║
║  ·  ·  ·  ·  ·  ·  · ║  ║  · ╚═════════════════╝ ║  ║               [🔍Q] ·║
║┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄║  ║[Orig] Vivid Drama  ▶  ║  ║               [🕐H] ·║
║[Orig] Vivid Drama  ▶  ║  ║── Frauenkirche ──── ║  ║                       ║
║──── Frauenkirche ── ▲ ║  ║© Mapbox · © OSM      ║  ║© Mapbox · © OSM       ║
║© Mapbox · © OSM       ║  ║ ○   ─────   ◁        ║  ║ ○   ─────   ◁         ║
╚═══════════════════════╝  ╚═══════════════════════╝  ╚═══════════════════════╝

───────────────────────────────────────────────────────────────────────────────────────

  ④ HISTORY OPEN           ⑤ FILTER ACTIVE           ⑥ SAVE FLOW
╔═══════════════════════╗  ╔═══════════════════════╗  ╔═══════════════════════╗
║ 9:41      ▲▼ [Bat]   ║  ║ 9:41      ▲▼ [Bat]   ║  ║ 9:41      ▲▼ [Bat]   ║
║[P]Munich·19:47·[Dsk]  ║  ║[P]Munich·19:47·[Dsk]  ║  ║   SAVE AS WALLPAPER   ║
║  · 3D CANVAS (dim) ·  ║  ║  · 3D CANVAS (dim) ·  ║  ║  ╔═════════════════╗  ║
║  ·  ·  ·  ·  ·  ·  · ║  ║  · ◉ VIVID active  · ║  ║  ║                 ║  ║
║  · ╔═════════════════╗ ║  ║  ·  ·  ·  ·  ·  ·  · ║  ║  ║  Preview &      ║  ║
║  · ║  ── ── ── ──   ║ ║  ║  ·  ·  ·  ·  [↑S] ·  ║  ║  ║  Crop Area      ║  ║
║  · ║  🕐 HISTORY     ║ ║  ║  ·  ·  ·  ·  [⟲R] ·  ║  ║  ║  (pan / zoom)   ║  ║
║  · ╠═════════════════╣ ║  ║  ·  ·  ·  ·  [🔍Q] ·  ║  ║  ║  Frauenkirche   ║  ║
║  · ║ Eiffel · Paris  ║ ║  ║  ·  ·  ·  ·  [🕐H] ·  ║  ║  ╚═════════════════╝  ║
║  · ║ 2 min ago · day ║ ║  ║┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄║  ║                       ║
║  · ╠═════════════════╣ ║  ║[Org] ◉Vivid Drama   ▶ ║  ║  WHERE TO SET?        ║
║  · ║ Tokyo Tw · Tokyo║ ║  ║──── Frauenkirche ─── ║  ║  ◉ Home + Lock         ║
║  · ║ 15 min · night  ║ ║  ║© Mapbox · © OSM       ║  ║  ○ Home screen only    ║
║  · ╠═════════════════╣ ║  ║ ○   ─────   ◁         ║  ║  ○ Lock screen only    ║
║  · ║ St.Liberty · NYC║ ║  ╚═══════════════════════╝  ║                       ║
║  · ║ 1 hr ago · dusk ║ ║                            ║  ┌─────────────────┐   ║
║  · ╚═════════════════╝ ║                            ║  │  SET WALLPAPER  │   ║
║[Orig] Vivid Drama  ▶  ║                            ║  └─────────────────┘   ║
║──── Frauenkirche ── ▲ ║                            ║  ┌─────────────────┐   ║
║© Mapbox · © OSM       ║                            ║  │ SAVE TO GALLERY │   ║
║ ○   ─────   ◁         ║                            ║  └─────────────────┘   ║
╚═══════════════════════╝                            ║  © Mapbox · © OSM      ║
                                                     ║  ○   ─────   ◁         ║
                                                     ╚═══════════════════════╝

───────────────────────────────────────────────────────────────────────────────────────
Key:  [P]=📍  [Dsk]=🌅Dusk / ☀️Day / 🌆Dawn / 🌙Night  [Bat]=🔋
      [↑S] Save & Set FAB  [⟲R] Random FAB  [🔍Q] Search FAB  [🕐H] History FAB
      [M]=🗺 Country  [T]=✈ Transportation  ◉=selected filter  ⭐=Premium Detail city
───────────────────────────────────────────────────────────────────────────────────────
```

---

## Sample A — Vertical FAB Stack *(primary proposal, refined)*

```
╔══════════════════════════════════════════════════════════╗
║  9:41                              ▲▼  WiFi  [████░]    ║  ← Status bar (transparent)
╠══════════════════════════════════════════════════════════╣
║  ╭──────────────────────────────╮                        ║
║  │📍 Munich · 19:47 · 🌅 Dusk   │                        ║  ← "now" pill · top-left
║  ╰──────────────────────────────╯                        ║    8dp radius · 60% opacity
║                                                          ║
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ┌──────────┐   · ║
║  ·  3D Mapbox Standard Landmark Canvas ·  │  ↑  S   │ · ·║  ← ┐ Save & Set FAB
║  ·  ·  Frauenkirche, Munich            · │ Save &  │ · ·║    │ 44dp sq · r=12dp
║  ·  ·  ⭐ Premium Detail City           · │   Set   │ · ·║    │ elevation 6dp
║  ·  ·  pitch: 65°  zoom: 17.0  🌅       · └──────────┘ · ║    ┘
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·             ·  ║      8dp gap
║  ·  · Dusk light · warm amber palette  ·  ┌──────────┐   ║  ← ┐ Random FAB
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  │  ⟲  R   │ · ║    │ draws from 350-pool
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  │ Random  │ · ║    │ no-repeat N=60 window
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  └──────────┘ · ║    ┘
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·             ·  ║      8dp gap
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ┌──────────┐   ║  ← ┐ Search FAB
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  │  🔍  Q  │ · ║    │ local JSON index
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  │  Search  │ · ║    │ name + name_en
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  └──────────┘ · ║    ┘ + country fields
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·             ·  ║      8dp gap
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ┌──────────┐   ║  ← ┐ History FAB
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  │  🕐  H  │ · ║    │ last 200 entries
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  │ History  │ · ║    │ DataStore local
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  └──────────┘ · ║    ┘
║  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  ·  · ║
╠══════════════════════════════════════════════════════════╣
║ ◀  [Original]  Vivid  Drama  Mono  Noir  Cinematic  ▶    ║  ← Filter strip (LazyRow)
║    Faded  Warm  Cool  Sepia  B.Bypass  X-Process         ║    14 AGSL shaders
║    T-Shift  Vignette                                      ║    scroll ▶ to see all
╠══════════════════════════════════════════════════════════╣
║                  ─────────────────────                    ║  ← drag indicator (3dp)
║  Frauenkirche, Munich  · · · · ·  swipe up ▲             ║  ← panel peek text
╠══════════════════════════════════════════════════════════╣
║  © Mapbox · © OpenStreetMap contributors                  ║  ← attribution chip
║  (tap for full attribution detail sheet)       60% opac. ║    always visible · ToS req.
╠══════════════════════════════════════════════════════════╣
║       ○               ─────               ◁               ║  ← Android nav bar
╚══════════════════════════════════════════════════════════╝

  FAB Stack Spec (Sample A):
  ┌──────────────────────────────────────────────────────────────┐
  │  Size: 44×44dp  ·  Corner radius: 12dp  ·  Elevation: 6dp   │
  │  Icon size: 20dp  ·  Gap between FABs: 8dp                   │
  │  Right margin: 16dp  ·  colorSurface @ 90% opacity           │
  │  Order top→bottom: Save & Set  ·  Random  ·  Search  ·  Hist │
  │  All FABs hidden during wallpaper capture (alpha → 0)        │
  └──────────────────────────────────────────────────────────────┘

  Panel Peek Spec:
  ┌──────────────────────────────────────────────────────────────┐
  │  Peek height: 56dp  ·  drag indicator: 32×3dp centred        │
  │  Peek text: landmark name + city  ·  "swipe up" hint label   │
  │  Tap or swipe-up → ModalBottomSheet expands to half-screen   │
  └──────────────────────────────────────────────────────────────┘

  Filter Strip Spec:
  ┌──────────────────────────────────────────────────────────────┐
  │  14 items: Original · Vivid · Drama · Mono · Noir            │
  │  Cinematic · Faded · Warm · Cool · Sepia · Bleach Bypass     │
  │  Cross-Process · Tilt-Shift · Vignette                       │
  │  Strip height: 48dp  ·  chip padding: 12dp H / 8dp V         │
  │  Selected chip: filled tonal · unselected: outline           │
  │  Implementation: AGSL RuntimeShader via Modifier.graphicsLayer│
  └──────────────────────────────────────────────────────────────┘
```

---

## Sample B — Speed-Dial FAB

```
┌────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐
│                                    SAMPLE B — SPEED-DIAL FAB                                                       │
│          Design Direction: Single-FAB idle · speed-dial expansion on tap · scrim over canvas                      │
├────────────────────────────────────────────────────┬───────────────────────────────────────────────────────────────┤
│  B1 · FAB COLLAPSED — max-immersion idle           │  B2 · SPEED DIAL OPEN — 4 actions fan upward on tap          │
│  One ☰ FAB is the only control on the canvas      │  Label chip + mini-FAB pairs · scrim · × to close            │
│                                                    │                                                               │
│  ╔══════════════════════════════════════════╗      │      ╔══════════════════════════════════════════╗             │
│  ║ 9:41                ▌▌  WiFi  Battery   ║      │      ║ 9:41                ▌▌  WiFi  Battery   ║             │
│  ╠══════════════════════════════════════════╣      │      ╠══════════════════════════════════════════╣             │
│  ║ ┌──────────────────────────────────┐    ║      │      ║ ┌──────────────────────────────────┐    ║             │
│  ║ │ Munich · 19:47 · Dusk            │    ║      │      ║ │ Munich · 19:47 · Dusk            │    ║             │
│  ║ └──────────────────────────────────┘    ║      │      ║ └──────────────────────────────────┘    ║             │
│  ║                                         ║      │      ║                                         ║             │
│  ║                                         ║      │      ║ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░  ║             │
│  ║  FULL-SCREEN MAPBOX 3D CANVAS           ║      │      ║ ░░░░░░░░░░ dim canvas scrim ░░░░░░░░░░  ║             │
│  ║  (Frauenkirche · Munich)                ║      │      ║ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░  ║             │
│  ║  lightPreset: dusk (auto by clock)      ║      │      ║ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░  ║             │
│  ║                                         ║      │      ║ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░  ║             │
│  ║                                         ║      │      ║ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░  ║             │
│  ║                                         ║      │      ║ ┌──────────────────────┐   ╭───────╮   ║             │
│  ║                                         ║      │      ║ │ Save & Set           │   │   ↑   │   ║             │
│  ║                                         ║      │      ║ └──────────────────────┘   ╰───────╯   ║             │
│  ║                                         ║      │      ║ ┌──────────────────────┐   ╭───────╮   ║             │
│  ║                                         ║      │      ║ │ Random               │   │   ⟲   │   ║             │
│  ║                                         ║      │      ║ └──────────────────────┘   ╰───────╯   ║             │
│  ║                                         ║      │      ║ ┌──────────────────────┐   ╭───────╮   ║             │
│  ║                                         ║      │      ║ │ Search               │   │   Q   │   ║             │
│  ║                                  ╭────╮ ║      │      ║ └──────────────────────┘   ╰───────╯   ║             │
│  ║                                  │ ☰  │ ║      │      ║ ┌──────────────────────┐   ╭───────╮   ║             │
│  ║                                  ╰────╯ ║      │      ║ │ History              │   │   H   │   ║             │
│  ║                                         ║      │      ║ └──────────────────────┘   ╰───────╯   ║             │
│  ║ ┌───────────────────────────────────┐   ║      │      ║                            ╭───────╮   ║             │
│  ║ │ Orig · Vivid · Drama · Mono · … ▶ │   ║      │      ║                            │   ×   │   ║             │
│  ║ └───────────────────────────────────┘   ║      │      ║                            ╰───────╯   ║             │
│  ║ ╌ ╌ Frauenkirche · Munich ╌ ╌          ║      │      ║ ┌───────────────────────────────────┐   ║             │
│  ║ © Mapbox · © OpenStreetMap              ║      │      ║ │ Orig · Vivid · Drama · Mono · … ▶ │   ║             │
│  ╚══════════════════════════════════════════╝      │      ║ └───────────────────────────────────┘   ║             │
│                                                    │      ║ ╌ ╌ Frauenkirche · Munich ╌ ╌          ║             │
│                                                    │      ║ © Mapbox · © OpenStreetMap              ║             │
│                                                    │      ╚══════════════════════════════════════════╝             │
└────────────────────────────────────────────────────┴───────────────────────────────────────────────────────────────┘
```

---

## Sample C — Bottom Control Bar

```
┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐
│                                    SAMPLE C — BOTTOM CONTROL BAR                                                     │
│     Design Direction: Persistent glass-morphism bottom bar houses all navigation · no FABs on canvas                 │
├───────────────────────────────────────────────────────────┬──────────────────────────────────────────────────────────┤
│  DEFAULT STATE (Browse active · panel closed)             │  INSET: Browse tapped → panel rises from bar            │
│                                                           │                                                          │
│  ╔═════════════════════════════════════════════════════╗  │  ╔══════════════════════════════════════════════════╗    │
│  ║ 9:41                           ▌▌  WiFi  Battery   ║  │  ║ (canvas dims 25% behind panel)                   ║    │
│  ╠═════════════════════════════════════════════════════╣  │  ╠══════════════════════════════════════════════════╣    │
│  ║ ┌─────────────────────────────────────────────────┐ ║  │  ║ ≡ LANDMARKS                              ×      ║    │
│  ║ │ Munich · 19:47 · Dusk                           │ ║  │  ╠══════════════════════════════════════════════════╣    │
│  ║ └─────────────────────────────────────────────────┘ ║  │  ║ ⭐ Featured                                       ║    │
│  ║                                                     ║  │  ║   [ Munich ]  [ Berlin ]  [ Tokyo ]  [ NYC ] …   ║    │
│  ║                                                     ║  │  ╠══════════════════════════════════════════════════╣    │
│  ║   FULL-SCREEN MAPBOX 3D CANVAS                      ║  │  ║ 🗺 Country Landmarks                              ║    │
│  ║   (Frauenkirche · Munich)                           ║  │  ║   France   Germany   Japan   Italy   USA …        ║    │
│  ║   lightPreset: dusk (auto by device clock)          ║  │  ╠══════════════════════════════════════════════════╣    │
│  ║                                                     ║  │  ║ ✈ Transportation                                  ║    │
│  ║                                                     ║  │  ║   Airports  ·  Train Stations                     ║    │
│  ║                                                     ║  │  ╠══════════════════════════════════════════════════╣    │
│  ║                                                     ║  │  ║ [ Browse ] │ [ Random ] │ [ Search ] │ [ History ]║    │
│  ║                                                     ║  │  ╚══════════════════════════════════════════════════╝    │
│  ║                                                     ║  │                                                          │
│  ║                                                     ║  │  Panel slides upward from Browse tab. Save & Set         │
│  ║                                                     ║  │  appears as a primary CTA inside each landmark's         │
│  ║                                                     ║  │  detail row within the panel.                           │
│  ║ © Mapbox · © OpenStreetMap contributors             ║  │                                                          │
│  ╠═════════════════════════════════════════════════════╣  │  Filter strip and attribution chip remain pinned         │
│  ║ ┌─────────────────────────────────────────────────┐ ║  │  below the panel at all times.                         │
│  ║ │  Browse  │  Random  │  Search  │  History        │ ║  │                                                          │
│  ║ └─────────────────────────────────────────────────┘ ║  │                                                          │
│  ║ ┌─────────────────────────────────────────────────┐ ║  │                                                          │
│  ║ │ [Original]  Vivid  Drama  Mono  Cinematic  … ▶  │ ║  │                                                          │
│  ║ └─────────────────────────────────────────────────┘ ║  │                                                          │
│  ╚═════════════════════════════════════════════════════╝  │                                                          │
└───────────────────────────────────────────────────────────┴──────────────────────────────────────────────────────────┘
```

---

## Sample D — Minimal Chrome / Gesture-First

```
┌────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐
│                              SAMPLE D — MINIMAL CHROME / GESTURE-FIRST                                             │
│      Design Direction: Near-zero idle chrome · single tap reveals full control set · auto-hides in 3 s            │
├──────────────────────────────────────────────────────┬─────────────────────────────────────────────────────────────┤
│  D1 · IDLE / MINIMAL (~98% canvas)                   │  D2 · CONTROLS REVEALED (single tap · auto-hides in 3 s)   │
│  Minimum chrome · ToS attribution at min opacity     │  Full control overlay fades in; canvas visible behind      │
│                                                      │                                                             │
│  ╔════════════════════════════════════════════════╗  │  ╔════════════════════════════════════════════════╗         │
│  ║ 9:41                   ▌▌  WiFi  Battery      ║  │  ║ 9:41                   ▌▌  WiFi  Battery      ║         │
│  ╠════════════════════════════════════════════════╣  │  ╠════════════════════════════════════════════════╣         │
│  ║                                               ║  │  ║ ┌────────────────────────────────────────┐   ║         │
│  ║  · Munich  19:47  Dusk ·  (70% opacity)       ║  │  ║ │ Munich · 19:47 · Dusk                  │   ║         │
│  ║                                               ║  │  ║ └────────────────────────────────────────┘   ║         │
│  ║                                               ║  │  ║                                               ║         │
│  ║                                               ║  │  ║ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░ ║         │
│  ║   FULL-SCREEN MAPBOX 3D CANVAS                ║  │  ║ ░░░░░░░░░░░░ translucent scrim ░░░░░░░░░░░░░ ║         │
│  ║   (Frauenkirche · Munich)                     ║  │  ║ ░░░░░░ (canvas visible behind scrim) ░░░░░░░ ║         │
│  ║   lightPreset: dusk                           ║  │  ║ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░ ║         │
│  ║                                               ║  │  ║ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░ ║         │
│  ║                                               ║  │  ║ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░ ║         │
│  ║                                               ║  │  ║ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░ ║         │
│  ║                                               ║  │  ║                                ┌───────┐     ║         │
│  ║                                               ║  │  ║                                │  ↑  S │     ║         │
│  ║                                               ║  │  ║                                ├───────┤     ║         │
│  ║                                               ║  │  ║                                │  ⟲  R │     ║         │
│  ║                                               ║  │  ║                                ├───────┤     ║         │
│  ║                                               ║  │  ║                                │  🔍 Q │     ║         │
│  ║                                               ║  │  ║                                ├───────┤     ║         │
│  ║  · © Mapbox · © OSM ·  (~15% opacity)         ║  │  ║                                │  🕐 H │     ║         │
│  ║                                               ║  │  ║                                └───────┘     ║         │
│  ║                                               ║  │  ║ ┌──────────────────────────────────────┐    ║         │
│  ║  ╌ ╌ ╌ ╌ ╌ ╌ ╌ (swipe hint) ╌ ╌ ╌ ╌ ╌ ╌    ║  │  ║ │ [Original]  Vivid  Drama  Mono  … ▶  │    ║         │
│  ╚════════════════════════════════════════════════╝  │  ║ └──────────────────────────────────────┘    ║         │
│                                                      │  ║ ╌ ╌ ╌ Frauenkirche · Munich ╌ ╌ ╌          ║         │
│                                                      │  ║       · auto-hides in 3 s ·                  ║         │
│                                                      │  ║ © Mapbox · © OpenStreetMap                   ║         │
│                                                      │  ╚════════════════════════════════════════════════╝         │
└──────────────────────────────────────────────────────┴─────────────────────────────────────────────────────────────┘
```

---

## Design Direction Summary

| Sample | Direction               | Chrome Level | FAB Pattern          | Navigation Home   | Best For                              |
| ------ | ----------------------- | ------------ | -------------------- | ----------------- | ------------------------------------- |
| A      | Vertical FAB Stack      | Medium       | 4 persistent FABs    | Right rail        | Discoverability; familiar Android UX  |
| B      | Speed-Dial FAB          | Low → Medium | 1 FAB → 4 on tap     | Bottom-right      | Immersion-first; power-user discovery |
| C      | Bottom Control Bar      | Medium-High  | None (bar replaces)  | Bottom bar tabs   | Traditional navigation clarity        |
| D      | Minimal Chrome          | Minimal      | 4 FABs (hidden idle) | Tap-to-reveal     | Maximum wallpaper immersion           |

> All four samples satisfy the single-Activity constraint and the "immersive flat-minimalist" brief. The CDO selects, combines, or supersedes these directions at Stage 2 IDS.

---

**Maintained By:** Core Component 00 Laboratory · **Authority:** `AGENTS.md` § 6. Core Component 00

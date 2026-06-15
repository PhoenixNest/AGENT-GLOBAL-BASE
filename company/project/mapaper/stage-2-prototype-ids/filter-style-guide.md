# MAPAPER — Filter Style Guide

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
**Document Type:** Filter Style Guide Exhibit
**Version:** v1.1 (Stage 2 Final)
**Author:** CDO Yuki Tanaka-Chen
**Date:** 2026-06-02
**Status:** Stage 2 Complete — CDO sign-off confirmed · Party A + CEO Approved ✅
**Paired Artifact:** `stage-2-prototype-ids/IDS.md`
**Authority:** CDO pipeline ownership — Stage 2 (PRD → Prototype + IDS)

> This guide is the **binding aesthetic reference** for the Android Lead's AGSL
> `RuntimeShader` implementation at Stage 5. Intensity ceilings specified in §4 are
> hard constraints — the implementation must not exceed them. Any deviation requires
> CDO written approval before Stage 6 review.

---

## 1. Design Philosophy

MAPAPER's filter system exists at the intersection of two traditions that rarely meet:
cartographic precision and photographic expression. Our users are not applying filters to
selfies or food photographs. They are composing a 3D architectural render — a Mapbox scene
with real geometry, real lighting, and real material behaviour — and asking it to evoke the
emotional register of a place. This distinction shapes every decision in this guide.

Filters for cityscape wallpapers must work with geometry, not against it. A filter that
overwhelms a portrait subject can destroy a landmark render: crush the shadows of the
Frauenkirche's Gothic towers into pure black and you lose the architecture. Push saturation
past the point of restraint on Tokyo's advanced-facade geometry and you get a cartoon, not
a city. Every intensity ceiling in this guide was calibrated against Mapbox Standard's
specific rendering characteristics — the warm amber of the dusk preset, the cool blue cast
of the night preset, the specular highlights on 3D facades in the day preset. The ceilings
are where the filter becomes art. Beyond them, it becomes noise.

The strategic register for MAPAPER is **warm and cinematic**. Party A has confirmed this
priority, and it is correct. Photography enthusiasts respond to warmth: the golden hour, the
amber of a dusk-lit European cathedral, the orange-and-teal grade of a prestige film stock.
These are the moods that turn a wallpaper into something a user stops to look at. Our filter
strip should feel like the colour-grading panel of a professional camera app — not the sticker
pack of a social media platform. The four filters in the Warm & Cinematic group (Warm,
Cinematic, Faded, Cross-Process) are the identity of MAPAPER's aesthetic. They occupy positions
10–13 in the canonical strip — following the primary photography-style group (Drama through
Vignette at positions 2–9) — which positions the architectural and B&W styles at immediate
reach before the signature warm grades for users who explore photography modes first.

---

## 2. Filter Strip Ordering

The canonical left-to-right order of the 14 filters in the `LazyRow` filter strip. This
order is locked for v1.0 and constitutes a design decision — it is not a suggestion to
engineering.

| Position | Filter Name   | Group         | Rationale                                                                                         |
| :------- | :------------ | :------------ | :------------------------------------------------------------------------------------------------ |
| 1        | Original      | Neutral       | Always first — the identity pass-through and the user's safe return state                         |
| 2        | Drama         | Dramatic      | Primary photography style — clarity and local contrast; makes 3D architectural geometry pop       |
| 3        | Mono          | Cool/Neutral  | Primary photography style — pure luminance black and white; the serious photographer's choice     |
| 4        | Noir          | Cool/Dramatic | Primary photography style — high-contrast monochrome with film grain; drama maximum               |
| 5        | Sepia         | Warm          | Primary photography style — warm-brown historical register; European landmark pairing             |
| 6        | Bleach Bypass | Dramatic      | Primary photography style — desaturated high-contrast silver-retention look                       |
| 7        | Cool          | Cool          | Primary photography style — blue-shifted colour temperature; northern-light register              |
| 8        | Tilt-Shift    | Special       | Primary photography style — vertical-band miniature effect; aerial and high-pitch compositions    |
| 9        | Vignette      | Special       | Primary photography style — radial darkening frame; pairs with any filter as finishing layer      |
| 10       | Warm          | Warm          | Signature aesthetic filter — golden-hour amber; the MAPAPER identity grade                        |
| 11       | Cinematic     | Warm/Dramatic | Signature aesthetic filter — orange-teal prestige split-toning; instantly "professionally graded" |
| 12       | Cross-Process | Warm/Special  | Signature aesthetic filter — blue shadows, yellow highlights; expired-film cross-processing       |
| 13       | Faded         | Warm          | Signature aesthetic filter — lifted blacks, analogue film emulsion; the sophisticated choice      |
| 14       | Vivid         | Neutral/Warm  | Signature aesthetic filter — punchy saturated colours; high-energy close of the strip             |

**Implementation note:** The filter reel must honour this exact left-to-right order. The
`Original` chip occupies a fixed position at index 0 and is always visible without
scrolling on any supported screen width (≥ 360dp). The remaining 13 filters scroll
horizontally on mobile. On wide screens (≥ 840dp) the filter reel switches to a 2-column
grid layout for improved usability within the expanded side panel. The primary photography-style
group (Drama through Vignette, positions 2–9) is visible during natural scrolling; the signature
Warm & Cinematic group (positions 10–13) is a deliberate reach toward the end of the strip.

---

## 3. Per-Filter Specification

All 14 filters are specified below. Intensity ceilings are **binding constraints** for the
Android Lead's AGSL implementation. "Max" values must not be exceeded. "Min" values
represent the floor for desat/reduction parameters.

### 3.1 Original

| Field                     | Value                                            |
| :------------------------ | :----------------------------------------------- |
| **Category**              | Neutral                                          |
| **Visual Effect**         | Pure pass-through — the unmodified Mapbox render |
| **AGSL Shader Approach**  | Identity: `return image.eval(fragCoord);`        |
| **Intensity Ceiling**     | No parameters                                    |
| **Cityscape Suitability** | 5 / 5                                            |
| **Signature Use Case**    | Default state; always-available reference point  |

### 3.2 Warm

| Field                     | Value                                                                           |
| :------------------------ | :------------------------------------------------------------------------------ |
| **Category**              | Warm                                                                            |
| **Visual Effect**         | The scene shifts toward golden-hour amber — shadows stay rich, highlights glow  |
| **AGSL Shader Approach**  | Colour-temperature matrix shift toward ~4200K; separate saturation lift on mids |
| **Intensity Ceiling**     | `warmth` (colour-temp shift): **max 0.22**; `saturation` boost: **max 1.14**    |
| **Cityscape Suitability** | 5 / 5                                                                           |
| **Signature Use Case**    | All landmarks at dawn or dusk preset; Munich and Berlin featured cities         |

### 3.3 Cinematic

| Field                     | Value                                                                                                                 |
| :------------------------ | :-------------------------------------------------------------------------------------------------------------------- |
| **Category**              | Warm / Dramatic                                                                                                       |
| **Visual Effect**         | Orange-teal split-toning: shadows shift cool-teal, highlights shift warm-orange                                       |
| **AGSL Shader Approach**  | Shadow teal lift via shadow colour matrix; highlight orange push via curves                                           |
| **Intensity Ceiling**     | `shadowTeal`: **max 0.18**; `highlightOrange`: **max 0.22**; midtone `saturation`: **min 0.82** (slight desat anchor) |
| **Cityscape Suitability** | 5 / 5                                                                                                                 |
| **Signature Use Case**    | San Francisco and NYC at dusk or night; Las Vegas at night preset                                                     |

### 3.4 Faded

| Field                     | Value                                                                           |
| :------------------------ | :------------------------------------------------------------------------------ |
| **Category**              | Warm                                                                            |
| **Visual Effect**         | Lifted black point with softly reduced saturation — analogue film emulsion      |
| **AGSL Shader Approach**  | Black point lift (raise minimum luminance); saturation reduction on mids/lows   |
| **Intensity Ceiling**     | `blackLift`: **max 0.11** (raises black to ~28/255); `saturation`: **min 0.75** |
| **Cityscape Suitability** | 4 / 5                                                                           |
| **Signature Use Case**    | Helsinki and Stuttgart at day preset; European train stations                   |

### 3.5 Cross-Process

| Field                     | Value                                                                                               |
| :------------------------ | :-------------------------------------------------------------------------------------------------- |
| **Category**              | Warm / Special Effect                                                                               |
| **Visual Effect**         | Blue-shifted shadows with yellow-warm highlights — expired-film cross-processing                    |
| **AGSL Shader Approach**  | Per-channel curve adjustment: raise blue floor in shadows, push yellow in highlights; contrast lift |
| **Intensity Ceiling**     | `shadowBlue`: **max 0.18**; `highlightYellow`: **max 0.22**; `contrast`: **max 1.14**               |
| **Cityscape Suitability** | 4 / 5                                                                                               |
| **Signature Use Case**    | Tokyo at dusk; Seoul; Southeast Asian landmarks; colourful facades                                  |

### 3.6 Vivid

| Field                     | Value                                                                      |
| :------------------------ | :------------------------------------------------------------------------- |
| **Category**              | Neutral / Warm                                                             |
| **Visual Effect**         | Saturated, punchy — colours intensify without hue distortion               |
| **AGSL Shader Approach**  | Saturation matrix boost; contrast lift; no hue rotation                    |
| **Intensity Ceiling**     | `saturation`: **max 1.30**; `contrast`: **max 1.18**                       |
| **Cityscape Suitability** | 4 / 5                                                                      |
| **Signature Use Case**    | All landmarks at day preset; works best on landmarks with colour diversity |

### 3.7 Drama

| Field                     | Value                                                                               |
| :------------------------ | :---------------------------------------------------------------------------------- |
| **Category**              | Dramatic                                                                            |
| **Visual Effect**         | Local-contrast clarity enhancement — architectural geometry reads with sharp relief |
| **AGSL Shader Approach**  | Unsharp-mask-style local contrast (high-pass blend); midtone saturation reduction   |
| **Intensity Ceiling**     | `clarity` (local contrast strength): **max 0.22**; `saturation`: **min 0.84**       |
| **Cityscape Suitability** | 5 / 5                                                                               |
| **Signature Use Case**    | All 8 featured cities with advanced facades (especially Munich, Berlin, NYC)        |

### 3.8 Sepia

| Field                     | Value                                                                                       |
| :------------------------ | :------------------------------------------------------------------------------------------ |
| **Category**              | Warm                                                                                        |
| **Visual Effect**         | Classic warm-brown monochrome — the historical photograph register                          |
| **AGSL Shader Approach**  | BT.709 luminance conversion; sepia colour matrix overlay; slight warm tint                  |
| **Intensity Ceiling**     | `sepiaMix`: **max 0.90** (preserve 10% colour to avoid flat render); `warmth`: **max 0.10** |
| **Cityscape Suitability** | 3 / 5                                                                                       |
| **Signature Use Case**    | European landmarks (Rome, Paris, London) at day preset; historical icons                    |

### 3.9 Bleach Bypass

| Field                     | Value                                                                               |
| :------------------------ | :---------------------------------------------------------------------------------- |
| **Category**              | Dramatic                                                                            |
| **Visual Effect**         | Desaturated high-contrast — silver-retention look, gritty and cinematic             |
| **AGSL Shader Approach**  | Luminance overlay blend (mix luminance-only layer with colour layer); contrast lift |
| **Intensity Ceiling**     | `luminanceMix`: **max 0.55**; `contrast`: **max 1.28**; `saturation`: **min 0.45**  |
| **Cityscape Suitability** | 3 / 5                                                                               |
| **Signature Use Case**    | Industrial landmarks, airports, train stations; night preset on all landmarks       |

### 3.10 Tilt-Shift

| Field                     | Value                                                                                              |
| :------------------------ | :------------------------------------------------------------------------------------------------- |
| **Category**              | Special Effect                                                                                     |
| **Visual Effect**         | Vertical-band Gaussian blur — the centre band stays sharp, edges blur into miniature               |
| **AGSL Shader Approach**  | Radial-band blur: `sigma` increases linearly outside the focus band; applied as separable Gaussian |
| **Intensity Ceiling**     | `blurRadius` (max sigma at edges): **max 10dp**; `focusBandWidth`: **min 0.32** of screen height   |
| **Cityscape Suitability** | 3 / 5                                                                                              |
| **Signature Use Case**    | High-pitch (60°+) camera compositions; airports and train stations; city skylines                  |

### 3.11 Vignette

| Field                     | Value                                                                                         |
| :------------------------ | :-------------------------------------------------------------------------------------------- |
| **Category**              | Special Effect                                                                                |
| **Visual Effect**         | Radial darkening from edges — draws the eye to the central landmark                           |
| **AGSL Shader Approach**  | Radial gradient darkening: multiply alpha against distance function from centre               |
| **Intensity Ceiling**     | `strength` (max edge darkening): **max 0.50**; `innerRadius`: **min 0.55** of screen diagonal |
| **Cityscape Suitability** | 4 / 5                                                                                         |
| **Signature Use Case**    | Any landmark as a finishing layer; pairs with Cinematic or Warm for wallpaper                 |

### 3.12 Mono

| Field                     | Value                                                                                 |
| :------------------------ | :------------------------------------------------------------------------------------ |
| **Category**              | Neutral / Cool                                                                        |
| **Visual Effect**         | Clean luminance-only black and white using BT.709 weights                             |
| **AGSL Shader Approach**  | `luma = dot(rgb, half3(0.2126, 0.7152, 0.0722)); return half4(luma, luma, luma, 1.0)` |
| **Intensity Ceiling**     | No tuneable parameters — pure luminance conversion                                    |
| **Cityscape Suitability** | 4 / 5                                                                                 |
| **Signature Use Case**    | Dawn or night preset on any landmark; minimalist photography aesthetic                |

### 3.13 Noir

| Field                     | Value                                                                                                   |
| :------------------------ | :------------------------------------------------------------------------------------------------------ |
| **Category**              | Cool / Dramatic                                                                                         |
| **Visual Effect**         | High-contrast monochrome with analogue film grain — dramatic and intense                                |
| **AGSL Shader Approach**  | BT.709 luminance conversion; S-curve contrast boost; grain via hash noise function                      |
| **Intensity Ceiling**     | `contrast` (S-curve strength): **max 1.38**; `grainStrength`: **max 0.07**; `grainScale`: **max 1.8px** |
| **Cityscape Suitability** | 3 / 5                                                                                                   |
| **Signature Use Case**    | Night preset exclusively; NYC, Berlin, London; industrial and brutalist landmarks                       |

### 3.14 Cool

| Field                     | Value                                                                        |
| :------------------------ | :--------------------------------------------------------------------------- |
| **Category**              | Cool                                                                         |
| **Visual Effect**         | Blue-shifted colour temperature — crisp, clean, northern-light register      |
| **AGSL Shader Approach**  | Colour-temperature matrix shift toward ~7000K; minimal saturation adjustment |
| **Intensity Ceiling**     | `coolness` (colour-temp shift): **max 0.22**; `saturation`: **max 1.05**     |
| **Cityscape Suitability** | 3 / 5                                                                        |
| **Signature Use Case**    | Helsinki and Stockholm at dawn or day preset; glass-and-steel architecture   |

---

## 4. Warm & Cinematic Group — Creative Brief

This section provides the expanded creative direction for positions 10–13: the four filters
that define MAPAPER's aesthetic identity. The Android Lead must treat the technical ceilings
in §3 as the floor of implementation; this section provides the ceiling of creative intent.

### 4.1 Warm

**Target mood:** Golden hour. The moment just before dusk when every surface catches low,
amber light and even a concrete building looks warm. This is the universal "beautiful city"
feeling — the register that makes a photograph worth framing.

**Reference aesthetic:** Travel photography by Steve McCurry. The warmth of 35mm Kodak
Portra 400 pushed one stop. The colour palette of the dusk preset on Mapbox Standard at its
most luminous.

**Landmark pairings:**

| Featured City | Landmark Pairing          | Light Preset | Why it Works                                          |
| :------------ | :------------------------ | :----------- | :---------------------------------------------------- |
| Munich        | Frauenkirche, Marienplatz | Dusk         | Gothic sandstone turns orange-amber; perfect geometry |
| Berlin        | Brandenburg Gate          | Dawn         | White stone reads gold at low light; dramatic         |
| Stuttgart     | Mercedes-Benz Museum      | Day          | Warm amplifies the spiral form's metallic warmth      |
| San Francisco | Transamerica Pyramid      | Dusk         | Warm fog-city — amber haze is the SF signature        |
| Helsinki      | Helsinki Cathedral        | Dawn         | White neoclassical turns golden — surprising warmth   |

**Implementation direction:** The warm shift must feel like colour temperature, not yellow
paint. The blue channel must decrease in shadows while the red and green channels lift gently
in highlights. The total shift should be invisible as a "filter" and feel like the scene was
shot at a better time of day.

### 4.2 Cinematic

**Target mood:** Prestige television. The orange-and-teal grade that cinematographers use for
contrast-rich drama — warm skin tones against cool environmental tones. On a cityscape, this
translates to warm architectural highlights against cool sky and shadow tones.

**Reference aesthetic:** The colour grade of "Blade Runner 2049" — orange neon against
teal-blue atmospheric haze. The DCI-P3 colour treatment of modern IMAX cinematography.
Any A24 film's city sequences (Moonlight, Ex Machina interiors).

**Landmark pairings:**

| Featured City | Landmark Pairing                         | Light Preset | Why it Works                                              |
| :------------ | :--------------------------------------- | :----------- | :-------------------------------------------------------- |
| NYC           | Statue of Liberty, Empire State Building | Dusk         | Orange highlight on architecture; teal East River shadows |
| Las Vegas     | Any casino landmark                      | Night        | Neon orange signs against teal night sky — native match   |
| Tokyo         | Tokyo Tower, Shibuya Crossing            | Dusk         | Orange Japan sunset against teal urban haze               |
| San Francisco | Golden Gate Bridge                       | Dusk         | The bridge is already orange — cinematic makes it glow    |
| Berlin        | TV Tower (Fernsehturm)                   | Night        | Orange tower light against the blue-teal Berlin night     |

**Implementation direction:** The split must be perceptible but not garish. At max ceiling
(`shadowTeal` 0.18, `highlightOrange` 0.22), the grade should be "professionally graded,"
not "Instagram-filtered." The midtone desat anchor (min 0.82) prevents the middle register
from going muddy. Test on night-preset renders specifically — the teal push can become
excessive without the anchor.

### 4.3 Faded

**Target mood:** Discovered film. A photograph found in a shoebox — slightly faded, warmly
desaturated, but with a quiet beauty that digital perfection can't reproduce. This filter
targets users who find Cinematic "too obvious" and Warm "too saturated." It is the
sophisticated choice.

**Reference aesthetic:** Vsco Film 01 pack on 35mm film scans. Lomography analogue prints.
The colour profile of Fujifilm Provia 100F aged ten years. William Eggleston's printing style.

**Landmark pairings:**

| Featured City | Landmark Pairing              | Light Preset | Why it Works                                               |
| :------------ | :---------------------------- | :----------- | :--------------------------------------------------------- |
| Helsinki      | Suomenlinna Sea Fortress      | Dawn         | Dawn mist + lifted blacks = soft, atmospheric, melancholic |
| Stuttgart     | Staatsgalerie                 | Day          | Postmodern facade reads as retro-film with lifted blacks   |
| Munich        | English Garden Pagoda         | Day          | Nature landmark — faded green registers as vintage print   |
| Berlin        | East Side Gallery (mural art) | Day          | Graffiti art + faded = found-photo aesthetic               |

**Implementation direction:** The black point lift must be perceptible but not milky. At
ceiling (0.11 lift, raising black to ~28/255), the deepest shadow should still read as dark,
not grey. The saturation floor (0.75) preserves enough colour to distinguish from Mono while
reading as film-faded. Do not add any warmth shift — the fade effect provides the warmth
implicitly through the lifted-black tone.

### 4.4 Cross-Process

**Target mood:** Intentional weirdness. Cross-processing (developing E6 slide film in C-41
chemistry) was the defining photographic accident of the 1990s — it produced unexpected
colour shifts that photographers learned to control and love. MAPAPER's version is a curated,
controlled version of that aesthetic: blue shadows, yellow highlights, elevated contrast.

**Reference aesthetic:** Corinne Day's 1990s fashion photography. The colour treatment of
Wong Kar-wai's "In the Mood for Love" — warm amber highlights, cool-blue shadows. Willy
Vanderperre editorial work.

**Landmark pairings:**

| Featured City | Landmark Pairing                | Light Preset | Why it Works                                             |
| :------------ | :------------------------------ | :----------- | :------------------------------------------------------- |
| Tokyo         | Senso-ji Temple, Tokyo Skytree  | Dusk         | Japanese red-orange against blue shadows — natural match |
| NYC           | Brooklyn Bridge, High Line      | Dawn         | Blue dawn shadows with warm steel-orange highlights      |
| San Francisco | Painted Ladies Victorian houses | Day          | Coloured facades benefit from the cross-process push     |

**Implementation direction:** This is the most technically complex of the four. The per-channel
curve adjustments must remain smooth — hard discontinuities in the curve produce banding on
Mapbox Standard's gradient skies. Test specifically on night-preset renders where the blue
shadow push can clip to pure blue if the shadow floor is not preserved. The contrast ceiling
(1.14) is conservative precisely to prevent clipping.

---

## 5. Attribution & Opacity Compliance

AGSL filters are applied via `Modifier.graphicsLayer { renderEffect = ... }` over the full
`MapboxMap` composable. The Mapbox attribution chip (© Mapbox · © OpenStreetMap) is a
composable layer rendered on top of — and therefore **after** — the `graphicsLayer` effect.

**The attribution chip is architecturally exempt from all filter effects.** It sits above the
`graphicsLayer` in the Compose composition tree and is not captured by the `RenderEffect`.
No additional implementation work is required to preserve attribution legibility under any
filter.

However, the following constraints apply to ensure the attribution chip remains visible at
the minimum 40% effective opacity required by Mapbox ToS Section 6:

| Constraint              | Requirement                                                                                                                                                                     | Owner              |
| :---------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | :----------------- |
| Chip composable z-order | Attribution chip must always be composed **above** the `graphicsLayer` modifier in the Compose tree                                                                             | Android Lead       |
| Chip alpha floor        | The attribution chip composable's own `alpha` must not drop below **0.40** in any UI state                                                                                      | Android Lead       |
| Vignette interaction    | The Vignette filter's radial darkening must not extend to cover the bottom-edge attribution chip position; `innerRadius` floor (0.55 of diagonal) is calibrated to prevent this | CDO + Android Lead |
| Wallpaper capture       | During `PixelCopy` capture, attribution chip alpha is set to 0 (bitmap export) per SOW §6.1 and Q-WP-2 — this is the only state where alpha 0 is permitted                      | Android Lead       |

---

## 6. CDO Sign-Off

This Filter Style Guide constitutes the binding aesthetic reference for MAPAPER's AGSL
filter implementation at Stage 5. The intensity ceilings in §3 have been calibrated against
Mapbox Standard's rendering characteristics and the target audience's photography-enthusiast
sensibility. They represent the point at which each filter is maximally expressive without
degrading the architectural subject.

The Android Lead (Kofi Asante-Mensah) is authorised to implement within these constraints.
Any parameter that would exceed the specified ceilings requires written CDO approval before
Stage 6 Architectural Review. Any filter not listed here — including additional filters
proposed during development — requires a Stage 3 ADR amendment and CDO sign-off before
inclusion in the v1.0 release build.

The Filter Style Guide will be reviewed and potentially updated at Stage 6 to reflect any
implementation discoveries from the Stage 2 prototype validation (CTO-05: `PixelCopy`
capture test against AGSL `RenderEffect` composite).

_Yuki Tanaka-Chen — Chief Design Officer_
_2026-06-02_

---

**Maintained By:** CDO Yuki Tanaka-Chen
**Authority:** `AGENTS.md` § 4.4 — Stage 2 · `company/pipeline/mobile-development/pipeline.md`
**Version History:**

| Version | Date       | Author               | Changes                                                                                                                                                                                       |
| :------ | :--------- | :------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1.0     | 2026-05-31 | CDO Yuki Tanaka-Chen | Initial draft                                                                                                                                                                                 |
| 1.1     | 2026-06-02 | CDO Yuki Tanaka-Chen | Swap positions 4/5 (Cross-Process→4, Faded→5) to match live prototype; update filter reel note for wide-screen 2-col grid; status: Stage 2 approved                                           |
| 1.2     | 2026-06-15 | CDO Yuki Tanaka-Chen | CDO-DEMO-001 Phase 6F fix: align §2 canonical order to IDS §S5-A07 (Drama second, Warm & Cinematic group at positions 10–13); update §1 narrative, implementation note, §4 position reference |

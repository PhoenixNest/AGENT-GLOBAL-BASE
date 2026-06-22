# Interaction Design Specification (IDS) — Amendment Sheet v1.2

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App
**Version:** v1.2 (Amendment sheet — extends IDS v1.1)
**Author:** CDO Yuki Tanaka-Chen
**Date:** 2026-06-17
**Status:** Stage 10 Production Audit — Phase 10A Amendment Resolution ✅
**Base Document:** `stage-2-prototype-ids/IDS.md` v1.1 (2026-06-02)
**Amendment Source:** Phase 10A Design Fidelity Scan — `stage-10-release/agent-a-design-scan.md`
**Pipeline Stage:** Stage 10 — Release Readiness Check

---

## Overview

This document is an amendment sheet against IDS v1.1. It does not supersede IDS v1.1 in full — the
base document remains the authoritative design specification. This amendment sheet documents five
production-audit deviations where the Stage 5 implementation differs from the v1.1 specification by
design intent or with CDO approval. Each amendment is a permanent resolution; these differences
shall **not** be treated as defects for Stage 10 gate evaluation.

All amendments were identified during the Phase 10A CDO Design Fidelity Scan conducted 2026-06-17.

---

## Amendment Table

| ID        | Severity | IDS v1.1 Section     | Topic                           | Resolution                                                         |
| :-------- | :------- | :------------------- | :------------------------------ | :----------------------------------------------------------------- |
| **D1**    | P3       | §8.2 Filter strip    | Strip container height          | **Accepted — production spec updated to 56dp**                     |
| **D2**    | P3       | §2.2 Typography      | Monospace font for coordinates  | **Accepted — GoogleSans confirmed as production variant**          |
| **D4**    | P3       | §3.5 Sheet handle    | Handle dimensions and color     | **Accepted — 36×4dp AmberBronze@60% confirmed as premium variant** |
| **D7**    | P3       | §8.1 Filter order    | Canonical filter strip ordering | **IDS §8.1 table updated to match FSG v1.2 canonical order**       |
| **D8**    | P3       | §6.1 & §6.2 Sheets   | English names by default        | **Accepted — English name primary title; native name subtitle**    |
| **D-TUT** | P3       | §5.9 TutorialOverlay | Dialog corner radius            | **Accepted — 24dp confirmed as production spec**                   |

---

## D1 — Filter Strip Container Height

### IDS v1.1 §8.2 (original)

> Filter reel container height: **48dp**

### Amendment D1

**Production implementation:** 56dp (`FilterStrip` `LazyRow` `.height(56.dp)`)

**Rationale:** The 8dp increase improves touch target clearance on the filter chips within the strip
and reduces mis-taps on adjacent map canvas regions. The additional height is visually balanced by
the 16dp horizontal content padding and 8dp chip spacing. No IDS prototype screen is adversely
affected — the filter strip sits at the map canvas bottom edge and the additional 8dp is absorbed
into the safe-area inset.

**CDO Decision:** Accepted. IDS v1.2 production spec for filter strip container height is **56dp**.

---

## D2 — Monospace Font for Coordinates and Attribution

### IDS v1.1 §2.2 (original)

```
type-mono-sm  Roboto Mono   11sp  400 Normal   Coordinates · attribution metadata
type-mono     Roboto Mono   12sp  400 Normal   Precision labels
```

### Amendment D2

**Production implementation:** Both `type-mono-sm` and `type-mono` slots use `GoogleSans Normal` at
the corresponding sizes (11sp and 12sp respectively). The `BonheurRoyale` and `GoogleSans`
font families are bundled as static TTF assets in the `:presentation` module. `Roboto Mono` is
**not** bundled.

**Rationale:** During Stage 5 implementation, CTO Dr. Kenji Nakamura confirmed that adding
Roboto Mono as a third bundled font family would increase APK size by approximately 280 KB for
functionality that is indistinguishable to the majority of users (coordinate display in a small
amber label). The functional role of `labelSmall` (coordinates in `LandmarkNameplate`, attribution
text in `AttributionChip`) is preserved with GoogleSans. The amber tint (`AmberBronze`) applied to
coordinate text provides the visual differentiation that monospace was intended to supply.

**CDO Decision:** Accepted. `type-mono-sm` and `type-mono` use GoogleSans Normal in production.
A future v2.0 feature pass may revisit variable-font loading if Roboto Mono is introduced
on-demand via `downloadable fonts`. No action required for Stage 10 release gate.

**Affected components:**

| Component           | Slot Used             | Production Font        |
| :------------------ | :-------------------- | :--------------------- |
| `LandmarkNameplate` | `labelSmall` (coords) | GoogleSans Normal 11sp |
| `AttributionChip`   | `labelSmall`          | GoogleSans Normal 11sp |

---

## D4 — Sheet Drag Handle Dimensions and Color

### IDS v1.1 §3.5 (original)

> Drag indicator: **32×3dp** pill · color: `border-subtle` (`rgba(255,255,255,0.12)`)

### Amendment D4

**Production implementation:** Handle is **36×4dp**, color `AmberBronze.copy(alpha = 0.6f)`.
Source: `MapaperSheetHandle` in `SheetChrome.kt` (code comment: `// IDS v1.1 §S5-A05: AmberBronze
at 60% opacity — CDO premium refinement`).

**Rationale:** The amber-tinted handle acts as a micro-moment brand cue: the very first element
a user's eye lands on when a sheet begins to emerge from the bottom is amber. This is consistent
with the design principle that **amber bronze should greet the eye at every moment of discovery**.
The additional 4dp width and 1dp height increase visibility of the affordance. `border-subtle` at
12% white opacity is nearly invisible on the dark glass surface; AmberBronze@60% is a deliberate
premium detail.

**CDO Decision:** Accepted. IDS v1.2 production spec for `MapaperSheetHandle`:

- Width: **36dp**
- Height: **4dp**
- Color: **AmberBronze @ 60% opacity**

---

## D7 — Canonical Filter Strip Ordering

### IDS v1.1 §8.1 (original — stale)

> Original · Warm · Cinematic · Cross-Process · Faded · Vivid · Drama · Mono · Noir · Sepia ·
> Bleach Bypass · Cool · Tilt-Shift · Vignette

### Amendment D7

**Authoritative ordering:** Filter Style Guide v1.2 (`filter-style-guide.md` v1.2, 2026-06-15),
Amendment CDO-DEMO-001. This ordering was applied to correct a UX regression discovered during the
Stage 6 demonstration where the warm-heavy front-loading of the reel obscured the cooler dramatic
filters from casual users who do not scroll.

**IDS v1.2 canonical filter strip order** (positions 1–14):

| Position | Filter        | Rationale                               |
| :------- | :------------ | :-------------------------------------- |
| 1        | Original      | Always first — user's untouched default |
| 2        | Drama         | High-impact opener — draws exploration  |
| 3        | Mono          | Cool cluster start                      |
| 4        | Noir          | Cool cluster                            |
| 5        | Sepia         | Transition bridge — warm-cool crossover |
| 6        | Bleach Bypass | Neutral-cool                            |
| 7        | Cool          | Cool cluster close                      |
| 8        | Tilt-Shift    | Specialty / novelty                     |
| 9        | Vignette      | Framing filter                          |
| 10       | Warm          | Warm cluster start                      |
| 11       | Cinematic     | Premium warm                            |
| 12       | Cross-Process | Premium colour treatment                |
| 13       | Faded         | Soft finish                             |
| 14       | Vivid         | High-saturation close                   |

**Code implementation:** `FilterUiState.canonicalFilterOrder()` returns this exact sequence.
IDS §8.1 is updated in this amendment. `filter-style-guide.md` v1.2 remains the authoritative
source; this IDS amendment aligns §8.1 to it.

---

## D-TUT — Tutorial Dialog Corner Radius

### IDS v1.1 §5.9 (original)

> Overlay card: `border-radius: 28dp`

### Amendment D-TUT

**Production implementation:** `TutorialOverlay` card uses `RoundedCornerShape(24dp)`.

**Rationale:** 24dp is the Material Design 3 standard for large dialog containers
(`ShapeDefaults.ExtraLarge`). The 4dp reduction aligns the tutorial card with the M3 shape
system for consistency with other elevated dialog surfaces in the app. The 28dp value in IDS v1.1
was a prototype-era estimate predating the M3 shape scale alignment.

**CDO Decision:** Accepted. IDS v1.2 production spec for tutorial dialog corner radius: **24dp**.

---

## D8 — English Primary Titles & Local Subtitles

### IDS v1.1 §6.1 & §6.2 (original)

Landmarks panel and detail sheets utilized localized/native titles as primary headers and English names as subtitles/metadata.

### Amendment D8

**Production implementation:**

- Primary display titles across all UI screens (Landmark card, row list, map nameplate, history, and search results) use the English name (`landmark.nameEn`).
- The landmark detail sheet uses `landmark.nameEn` as the primary title. The native language name (`landmark.name`) is displayed as an uppercase subtitle (e.g. **TOUR EIFFEL**, **COLOSSEO**) only when it differs from the English name.

**Rationale:** Based on client and CEO feedback during the Stage 10 Release Readiness Check, displaying English names as the primary identifier across all lists and maps ensures consistent usability for English-language targets, while displaying native names as subtitles preserves cultural context and visual cartographic immersion.

**CDO Decision:** Accepted. Primary display title spec updated to English (`nameEn`) with native name (`name`) as detail subtitle.

---

## Non-Amended Items

The following items were flagged during the audit review but were confirmed correct against the
FSG v1.2 or prototype.md v1.1 and are **not amendments**:

| Item                                     | Conclusion                                                                                                              |
| :--------------------------------------- | :---------------------------------------------------------------------------------------------------------------------- |
| Filter ordinal ≠ strip order             | Expected — `FilterType` enum ordinal is not the strip order; `canonicalFilterOrder()` controls strip order correctly ✅ |
| Save button CircleShape                  | Correct — prototype §5.1 shows circular Save; IDS §2.4 FAB entry is advisory not prescriptive for the dock ✅           |
| FilterRepositoryImpl ordinal persistence | Audited separately by Agent B (arch scan); not a design document concern ✅                                             |

---

## CDO Sign-Off

**Yuki Tanaka-Chen, CDO:** This amendment sheet is approved and effective immediately.

All six amendments (D1, D2, D4, D7, D8, D-TUT) are **permanent production specifications** for
MAPAPER v1.0. They shall not be treated as regressions or defects in any Stage 10 gate evaluation.
IDS v1.1 continues to govern all non-amended sections.

**Date:** 2026-06-22
**Amendment Source:** Phase 10A Design Fidelity Scan

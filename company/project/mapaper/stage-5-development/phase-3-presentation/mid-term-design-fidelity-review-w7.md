# MAPAPER — Mid-Term Design-Fidelity Review (Stage 5 · Phase 3 · Week 7)

| Field                | Value                                                                                                            |
| :------------------- | :--------------------------------------------------------------------------------------------------------------- |
| **Project**          | MAPAPER (`io.dev.mapaper`) — Android 3D-Landmark Wallpaper App                                                   |
| **Document type**    | Independent mid-term design-fidelity audit (client-requested)                                                    |
| **Date**             | 2026-06-10                                                                                                       |
| **Requested by**     | CEO Peter Chen + Party A (Client #1)                                                                             |
| **Reviewer**         | Type B executor agent — independent QA pass (not a CDO sign-off)                                                 |
| **Authority (spec)** | `stage-2-prototype-ids/prototype.html` (approved render) · `prototype.md` · `IDS.md` v1.1 (CDO Yuki Tanaka-Chen) |
| **Code under test**  | `company/project/mapaper/codebase/presentation/**` (Phase 3 presentation layer)                                  |
| **Status**           | ⛔ **Does NOT meet 1:1 fidelity** — 17 confirmed deviations (3 High · 10 Medium · 4 Low) + 2 process flags       |
| **Gate**             | Awaiting Party A + CDO decision on whether remediation may begin                                                 |

---

## 1. Why this review exists

Party A and the CEO report that the running Android app does **not** faithfully reproduce the
Phase 2 prototype that was approved on 2026-06-05. This was in direct tension with the prior
checkpoint report (`design-fidelity-report-w7.md`), which had declared **"24 / 24 discrepancies
remediated — 100 % fidelity reached"** and that "the Android project now **perfectly replicates**
the Phase 2 Web Prototype." _(That report was subsequently **removed on 2026-06-10 at the client's
direction**; this independent review supersedes it. Its disputed claims are preserved below as the
basis for finding P-01 in §6.)_

This review was conducted **independently** of that document. It compares the **actual** Android
Kotlin/Compose source and the supplied device screenshots against the **approved prototype**
(`prototype.html` source + the approved mobile screenshots in `screenshot/prototype/mobile-devices/`).

**Headline conclusion:** the app is substantially built and many earlier items are genuinely fixed,
but it is **not** a 1:1 match. There are **17 concrete, reproducible deviations** from the approved
Phase 2 design — several of them plainly visible on the first screen. The prior "100 %" claim is
therefore inaccurate.

---

## 2. Method & evidence sources

1. **Approved design (source of truth):**
   - `stage-2-prototype-ids/prototype.html` (the artifact Party A actually approved) — quoted by line.
   - `stage-2-prototype-ids/prototype.md`, `IDS.md` v1.1 — written CDO specification.
   - `screenshot/prototype/mobile-devices/*.png` — the rendered prototype Party A reviewed.
2. **Implementation under test:** every Phase 3 file under
   `codebase/presentation/src/main/java/io/dev/mapaper/presentation/**`, plus `res/values/strings.xml`.
3. **Runtime evidence:** the 8 emulator screenshots supplied by the client (Pixel-Fold-class device).
4. Each finding below cites **both** the approved design (with `prototype.html` line refs or IDS §) **and**
   the Android source (`file:line`), so every row is independently verifiable.

> Note: verification was done against the prototype **source + approved screenshots** rather than a
> live browser session, because the source is the authoritative approved artifact and needs no Mapbox
> token. A live side-by-side in the in-app browser can be run on request if the client wants it.

---

## 3. Verdict

| Question                                                                 | Answer                                                                                                      |
| :----------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------- |
| Does the Android app perfectly replicate the approved Phase 2 prototype? | **No.**                                                                                                     |
| Is the app broken / non-functional?                                      | No — it runs and most flows are wired. This is a **fidelity** gap, not a crash.                             |
| Was the prior "24/24 · 100 %" W7 report accurate?                        | **No** — it overstated completion and was self-signed; **removed 2026-06-10** at client direction (see §6). |
| How many confirmed deviations remain?                                    | **17** (3 High, 10 Medium, 4 Low) + 2 process/governance flags.                                             |
| Can these be fixed within Phase 3?                                       | Yes — all are presentation-layer changes; none require a stack change.                                      |

---

## 4. Summary by severity

| Severity    | Count  | Meaning                                                                                                   |
| :---------- | :----- | :-------------------------------------------------------------------------------------------------------- |
| **High**    | 3      | Whole approved surface/element missing, or a false completion claim. Would block CDO sign-off.            |
| **Medium**  | 10     | Clearly visible deviation in layout, content, colour, or a self-imposed compliance rule (hardcoded text). |
| **Low**     | 4      | Cosmetic / wording-level deviations.                                                                      |
| **Process** | 2      | Governance & architecture-lock observations (reported, not counted in the 17).                            |
| **Total**   | 17 + 2 |                                                                                                           |

Per IDS §10.3, any deviation from the IDS is a **P2 design defect** at the Stage 6 review, escalatable
to **P1** by CDO authority where it affects discoverability or brand identity. The "High" rows below
are the P1 candidates.

---

## 5. Detailed findings

### 5.1 Home screen — map overlay & nameplate

| ID         | Component                  | Approved Phase 2 design (evidence)                                                                                                                                                             | Current Android behaviour (evidence)                                                                                                                                                                                                             | Severity   |
| :--------- | :------------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------- |
| **MTR-01** | Idle "Landmark Brief" card | Idle (controls-hidden) state shows a glass **"Landmark Brief"** card: tag + description paragraph + **"Details ›"** button (`prototype.html` 951-973, 3100-3109; `main-screen-immersive.png`). | **Absent.** No such composable exists. `MapScreen` idle renders only `NowPill` + `AttributionChip` (`MapScreen.kt:132-150`). The entire editorial brief surface is missing.                                                                      | **High**   |
| **MTR-02** | Nameplate fact line        | Revealed nameplate carries a fact row with **"Est. {yearBuilt}"** and an **"ⓘ Details"** button (`prototype.html` 3018-3027, 4568).                                                            | Nameplate renders name + city/country + coords + preset badge only — **no "Est." line, no "ⓘ Details" button** (`LandmarkNameplate.kt:56-105`).                                                                                                  | **High**   |
| **MTR-03** | Country display            | Full country names: "Munich, **Germany**", "New York City, **United States**" (`prototype.html` 3008, 5145).                                                                                   | Raw ISO-3 codes shown: "Rio de Janeiro, **BRA**", "New York City, **USA**" — uses raw `landmark.country` (`LandmarkNameplate.kt:73-77`, `LandmarkPanelSheet.kt:303-307`). The name mapper even maps `USA → "USA"` (`LandmarkPanelSheet.kt:355`). | **Medium** |
| **MTR-04** | Panel peek pill            | Centred, content-width pill: `.peek-pill { margin: 0 auto; width: fit-content }` (`prototype.html` 2437-2450).                                                                                 | Rendered **full-width** via `.fillMaxWidth()` (`PeekPill.kt:35-39`, `MapScreen.kt:109-114`). (The earlier report's "full-width" claim contradicts the approved render.)                                                                          | **Low**    |

### 5.2 Typography / brand identity

| ID         | Component           | Approved Phase 2 design (evidence)                                                                                                                                                                            | Current Android behaviour (evidence)                                                                                                                                                                                                                                                                           | Severity   |
| :--------- | :------------------ | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------- |
| **MTR-05** | Bottom-sheet titles | All sheet titles ("Landmarks", "Search", "History", "Settings", detail name) use the cursive **Bonheur Royale** script: `.sheet-title { font-family:"Bonheur Royale",cursive }` (`prototype.html` 1456-1457). | Titles render in **sans-serif** Google Sans Flex: Settings `headlineMedium` (`SettingsSheet.kt:64-68`), History `headlineMedium` (`HistorySheet.kt:74-77`), Detail `headlineLarge` (`LandmarkDetailSheet.kt:96-100`). Only `displayLarge` maps to Bonheur Royale (`Type.kt:63-68`), so no sheet title uses it. | **Medium** |

### 5.3 Landmark browser panel

| ID         | Component              | Approved Phase 2 design (evidence)                                                                                                                                     | Current Android behaviour (evidence)                                                                                                                                                                                                                                            | Severity   |
| :--------- | :--------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | :--------- |
| **MTR-06** | List/featured row meta | Each row shows a metadata subtitle e.g. **"1886 · 3.5M visitors/yr"** (`prototype.html` 5052-5054; `main-screen-landmarks-bottom-sheet.png`).                          | `LandmarkRow` shows only name + "city, country" — **no year/visitors line** (`LandmarkPanelSheet.kt:288-308`).                                                                                                                                                                  | **Medium** |
| **MTR-07** | "Premium" badge        | Badge text is uppercase **"PREMIUM"**.                                                                                                                                 | Hardcoded literal `"Premium"` (mixed case) rendered directly (`LandmarkPanelSheet.kt:316-318`) — **not** from `strings.xml`, violating the project's own zero-hardcoded-strings CI rule (ADR-005 / NFR-LOC-01).                                                                 | **Medium** |
| **MTR-08** | Selected chips colour  | Selected country/preset chips use the amber accent.                                                                                                                    | M3 `secondaryContainer` is not defined in `darkColorScheme` (`MapaperTheme.kt:8-17`), so `FilterChip` selected state falls back to the **default lavender** (country chips `LandmarkPanelSheet.kt:129-138`; preset chips `SettingsSheet.kt:96-100`). Visible on the "All" chip. | **Medium** |
| **MTR-09** | Section headers        | `.section-header` / `.settings-section-header` are **amber**, bold, UPPERCASE, 2px tracking, with a trailing **divider rule** (`prototype.html` 1551-1567, 2042-2048). | Headers are **grey** (`ContentSecondary`), no divider; settings strings are sentence-case ("Map Display") (`LandmarkPanelSheet.kt:146-155`, `SettingsSheet.kt:206-216`, `strings.xml:68,82,89,94`).                                                                             | **Medium** |

### 5.4 Landmark detail sheet

| ID         | Component      | Approved Phase 2 design (evidence)                                                                                                                                                                   | Current Android behaviour (evidence)                                                                                                                                                                        | Severity   |
| :--------- | :------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------- |
| **MTR-10** | Detail layout  | Cursive title + **✕ close** at top → square hero → **"City · Country · Est. {year}"** mono caption → brief → 2-column **BUILT / ARCHITECT** grid (`main-screen-landmarks-details-bottom-sheet.png`). | Drag handle only (no title bar / ✕); hero first, then **sans-serif** title below the image; metadata as stacked label/value rows; **no "City · Country · Est." caption** (`LandmarkDetailSheet.kt:69-176`). | **Medium** |
| **MTR-11** | Visitors value | Formatted with unit: **"3.5M visitors/yr"** (`prototype.html` 4761-4765).                                                                                                                            | Bare number with no unit/scale: `"%,.0f".format(visitors)` → screenshot shows **"Visitors / year 4"** (`LandmarkDetailSheet.kt:142-147`). Reads as a data bug to the client.                                | **Medium** |

### 5.5 History sheet

| ID         | Component              | Approved Phase 2 design (evidence)                                                                                                                                            | Current Android behaviour (evidence)                                                                                                                                          | Severity   |
| :--------- | :--------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------- |
| **MTR-12** | Secondary metadata     | Row shows city, country + the **light preset** at view time, e.g. **"DUSK"** (`prototype.html` 5144-5147). IDS §5.5 explicitly says filter state is **not** stored per entry. | Row shows preset emoji + **FILTER name**, e.g. **"🌆 Noir"** (`HistorySheet.kt:164-169`). This both deviates from the prototype and contradicts IDS §5.5.                     | **Medium** |
| **MTR-13** | Header & extras        | Cursive title **"History"** + ✕; no "Clear History" control in the header.                                                                                                    | Sans-serif **"Recently Viewed"** (`strings.xml:34`) + an added **"Clear History"** button (`HistorySheet.kt:74-82`). Wording, font, and controls all diverge.                 | **Low**    |
| **MTR-14** | Missing-image fallback | Rows without a generated image fall back to a **colour gradient swatch** (`background:${lm.grad}`) (`prototype.html` 5133-5135).                                              | Fallback is a flat grey box (`SurfaceS3`) (`HistorySheet.kt:142-149`; also `LandmarkPanelSheet.kt:222-229,280-287`). Visible as blank squares for ~301 ungenerated landmarks. | **Low**    |

### 5.6 Settings sheet

| ID         | Component                 | Approved Phase 2 design (evidence)                                                                                                         | Current Android behaviour (evidence)                                                                                                                                                                                                                                           | Severity   |
| :--------- | :------------------------ | :----------------------------------------------------------------------------------------------------------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------- |
| **MTR-15** | Toggle appearance         | Checked toggles render as a filled amber **pill switch** (`main-screen-settings-bottom-sheet.png`).                                        | `Switch` sets `checkedTrackColor = SurfaceS2` — identical to the row background — so a checked toggle shows only the amber thumb and looks like a **floating amber dot** with no track (`SettingsSheet.kt:246-253`; visible on "3D Landmarks/Buildings"). Reads as unfinished. | **Medium** |
| **MTR-16** | Labels / wording / extras | "Mapbox Telemetry", "Place Labels", "POI Labels", "Transit Labels", "3D Landmarks", plus a **"Mapbox Privacy Policy ↗"** link and ✕ close. | Wording differs ("Share Anonymous Usage Data", "Place Names", "Points of Interest", "Transit", "Show 3D Landmarks") (`strings.xml:76-91`); no privacy-policy link; no ✕ close (drag handle only).                                                                              | **Low**    |

### 5.7 Action dock

| ID         | Component          | Approved Phase 2 design (evidence)                                              | Current Android behaviour (evidence)                                                                                                                                                                                                                                                                                       | Severity   |
| :--------- | :----------------- | :------------------------------------------------------------------------------ | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------- |
| **MTR-17** | Dock button labels | Labels are localizable resources (RANDOM / SEARCH / SAVE / HISTORY / SETTINGS). | Visible labels are **hardcoded literals** (`"Random"`, `"Search"`, `"Save"`, `"History"`, `"Settings"`) passed to `DockButton` and rendered via `Text(label.uppercase())` (`MapFabStack.kt:67-94,127-136`). Violates the zero-hardcoded-strings CI rule (ADR-005). The dock shape/order/amber Save are otherwise faithful. | **Medium** |

---

## 6. Process & architecture observations (reported, not counted in the 17)

| Flag              | Observation                                                                                                                                                                                                                                                                                                                                                                                                                                                            | Why it matters                                                                                                                                                                                                       |
| :---------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **P-01 (High)**   | The prior `design-fidelity-report-w7.md` stated **"24/24 remediated · 100 % fidelity · perfectly replicates"** and recorded `[X] APPROVED` for **CDO Yuki Tanaka-Chen**, while actually being authored by the **Android Chapter Lead "acting as CDO review proxy."** The 17 findings above show that "100 %" claim was not supported. _(The report was **removed on 2026-06-10 at client direction**; the quoted claims are retained here as the evidentiary record.)_ | A self-signed "100 %" sign-off that the client immediately disputes is a governance problem. CDO sign-off is the CDO's authority; it should not be proxied. This is the likely root of the trust gap the CEO raised. |
| **P-02 (Medium)** | The domain `Landmark` model carries `brief`, `yearBuilt`, `architect`, `height`, `visitorsPerYear`, `unescoSite` (`Landmark.kt:22-28`) and the bundled `app/src/main/assets/landmarks.json` populates them. These fields are **not** in the ADR-004 PRODUCTION-locked 14-field schema.                                                                                                                                                                                 | The detail/brief features depend on data that exceeds the locked schema. Under the Technology Decision Lock this needs an **ADR-004 addendum** (not a silent schema change). Worth resolving before Stage 6.         |

---

## 7. What is genuinely working (for fairness)

The presentation layer is far from a write-off — several previously reported items are correctly
implemented and should be credited:

- Horizontal 5-button glass action dock with amber Save, correct order (`MapFabStack.kt`).
- Filter reel with 8dp swatch dots, 8dp radius, 14 filters in canonical order (`FilterStrip.kt`).
- Landmark panel tabs (Landmarks/Transport), country filter chips, country-grouped sticky headers
  with flag emoji, and line-art thumbnails (`LandmarkPanelSheet.kt`).
- Search, History, Settings, and Detail sheets all reachable and wired (`MapScreen.kt:157-210`).
- Default Mapbox scale bar / compass / logo / attribution ornaments disabled for a clean canvas
  (`MapboxMapContent.kt:63-66`).
- Nameplate landmark name correctly uses the Bonheur Royale display face (`Type.kt:63-68`).

The issue is **fidelity polish and accuracy of the sign-off**, not a fundamentally wrong build.

---

## 8. Decision requested (client gate)

This document is a **findings report only** — no code has been changed, per the instruction that the
client decides whether remediation may begin.

**Requested decision from Party A (+ CDO / CEO):**

1. **Approve remediation** of the 17 deviations (suggested order: 3 High → 10 Medium → 4 Low), and
   resolve **P-02** with an ADR-004 addendum; **or**
2. **Re-scope** — tell us which findings are in/out of scope (some, e.g. MTR-04, MTR-13, are arguably
   acceptable as-is if the client prefers); **or**
3. **Request a live side-by-side** walkthrough in the in-app browser before deciding.

A corrected fidelity checkpoint should be **re-verified and signed by CDO Yuki Tanaka-Chen** (not a
proxy) once remediation is complete, before the Phase 3 exit gate.

```text
======================================================================
Party A decision:
[ ] Approve remediation of all 17 findings + ADR-004 addendum
[ ] Approve a re-scoped subset (specify)
[ ] Request live side-by-side review first
[ ] Hold — further discussion needed
======================================================================
```

---

_Prepared as an independent Stage 5 · Phase 3 mid-term design-fidelity audit, 2026-06-10._
_Spec authority: CDO Yuki Tanaka-Chen (IDS v1.1, prototype). Evidence: prototype.html + approved screenshots + presentation-layer source._

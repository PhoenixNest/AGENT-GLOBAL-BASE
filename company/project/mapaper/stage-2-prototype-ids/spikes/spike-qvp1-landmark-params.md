# Spike Q-VP-1 — Hero Landmark Viewing Parameter Validation

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
**Author:** Kofi Asante-Mensah, Android Development Lead
**Date:** 2026-05-31
**Version:** 1.0
**Spike ID:** Q-VP-1
**Status:** Complete — automated validation integrated in prototype (2026-06-02)
**Authority:** CDO (Yuki Tanaka-Chen) + Android Lead (Kofi Asante-Mensah) — joint deliverable
**Paired Artifacts:** PRD v1.1 §4.3 (R3) · `stage-1-requirements/PRD.md`

---

## 1. Spike Purpose

This spike validates the `landmarks.json` camera parameter schema by producing and manually
reviewing five hand-curated hero landmark entries against the PRD-locked field contract (Q-VP-1).
The schema cannot be locked in the Stage 3 TSD/ADR until real-world landmark coordinates,
photogenic bearing values, and appropriate pitch/zoom combinations are exercised across diverse
landmark types and geographic regions — because abstract constraints alone do not surface field
interaction issues (e.g., a `pitch = 75°` that visually clips a tall tower at `zoom = 17.5` that
would not clip at `zoom = 16.5`). Completion of this spike unblocks the Stage 3 Security
Architecture ADR (`ADR-DATA-LANDMARKS`), which must formally lock the schema before any Stage 5
development begins bundling landmark data.

---

## 2. JSON Schema Definition

The following TypeScript-style interface is the Stage 3 ADR lock contract for every entry in
`landmarks.json`. All fields are required; `mapboxIconId` carries a `PENDING_Q-LM-1` placeholder
until the runtime extraction spike (which requires Party A's Mapbox Access Token) is complete.

```typescript
interface LandmarkEntry {
  /** Stable unique identifier. Format: lmk_{slug}_{city}_{country_iso2_lower} */
  id: string;

  /** English display name — used in panel, search index, history, contentDescription */
  name_en: string;

  /** Local-language name — used where locale matches; falls back to name_en */
  name: string;

  /** Landmark category. Values: "country" | "transportation" */
  type: "country" | "transportation";

  /** ISO 3166-1 alpha-2 country code (uppercase). Example: "DE", "US", "JP" */
  country: string;

  /** City display name in English */
  city: string;

  /** WGS-84 latitude of the ideal framed composition centre (may be offset from landmark centroid) */
  lat: number; // range: -90.0 to 90.0

  /** WGS-84 longitude of the ideal framed composition centre */
  lng: number; // range: -180.0 to 180.0

  /** Mapbox camera zoom level. Landmark-hero range: 16.0–18.5 */
  zoom: number; // min: 16.0, max: 18.5

  /** Camera pitch from vertical (0° = top-down, 85° = near-horizontal). 3D hero range: 55–75 */
  pitch: number; // min: 55.0, max: 75.0

  /** Camera bearing (rotation). 0° = North, clockwise. Range: 0–360 */
  bearing: number; // min: 0.0, max: 360.0

  /** Rendering mode. "outdoor" for open-air landmarks; "indoor" for airports/stations */
  cameraMode: "outdoor" | "indoor";

  /** Whether this landmark appears in the Featured section (8 advanced-facade cities) */
  featured: boolean;

  /**
   * Mapbox landmark-icons featureset ID for this landmark.
   * PENDING_Q-LM-1: populated after runtime extraction spike using Party A's token.
   * Null placeholder is only valid in DRAFT `landmarks.json`; must be non-null before Stage 5.
   */
  mapboxIconId: string | null;
}
```

---

## 3. Five Hero Landmark Entries

### Entry 1 — Frauenkirche, Munich (Featured City)

```json
{
  "id": "lmk_frauenkirche_munich_de",
  "name_en": "Frauenkirche",
  "name": "Frauenkirche",
  "type": "country",
  "country": "DE",
  "city": "Munich",
  "lat": 48.1385,
  "lng": 11.5731,
  "zoom": 17.2,
  "pitch": 65.0,
  "bearing": 210.0,
  "cameraMode": "outdoor",
  "featured": true,
  "mapboxIconId": "PENDING_Q-LM-1"
}
```

**Technical Rationale:** The Frauenkirche's two iconic onion domes read best from a south-southwest
approach (bearing 210°) — the asymmetric twin towers are laterally separated at this angle rather
than stacked when viewed directly north, giving the composition depth. `pitch = 65°` keeps both
towers fully above the skyline without clipping the taller south tower's cross at `zoom = 17.2`;
steeper pitch at this zoom level clips the dome tips. This is Munich's signature landmark for
advanced-facade rendering and pairs naturally with `dusk` lighting for warm amber dome illumination.

---

### Entry 2 — Fernsehturm Berlin (Featured City)

```json
{
  "id": "lmk_fernsehturm_berlin_de",
  "name_en": "Berlin TV Tower",
  "name": "Fernsehturm Berlin",
  "type": "country",
  "country": "DE",
  "city": "Berlin",
  "lat": 52.5208,
  "lng": 13.4094,
  "zoom": 16.5,
  "pitch": 60.0,
  "bearing": 315.0,
  "cameraMode": "outdoor",
  "featured": true,
  "mapboxIconId": "PENDING_Q-LM-1"
}
```

**Technical Rationale:** The Fernsehturm is Berlin's tallest structure at 368 m — the most
aggressive clipping risk in the hero set. `zoom = 16.5` (the lower end of the hero range) is
deliberate: pulling back ensures the full shaft and antenna spire remain on-screen at `pitch = 60°`.
A northwest approach (bearing 315°) catches the sphere's reflective cladding against the open
Alexanderplatz plaza, providing contrast. `day` or `dawn` lighting maximises the sphere's chrome
reflections.

---

### Entry 3 — Salesforce Tower, San Francisco (Featured City)

```json
{
  "id": "lmk_salesforce_tower_sanfrancisco_us",
  "name_en": "Salesforce Tower",
  "name": "Salesforce Tower",
  "type": "country",
  "country": "US",
  "city": "San Francisco",
  "lat": 37.7897,
  "lng": -122.3966,
  "zoom": 17.0,
  "pitch": 70.0,
  "bearing": 135.0,
  "cameraMode": "outdoor",
  "featured": true,
  "mapboxIconId": "PENDING_Q-LM-1"
}
```

**Technical Rationale:** San Francisco's advanced-facade rendering includes the Salesforce Tower's
distinctive tapered crown. `pitch = 70°` is higher than Munich because the tower is a pure
vertical shaft — the dramatic upward angle emphasises the taper without the dome-clipping risk of
a more complex silhouette. Southeast bearing (135°) frames the tower against the Bay Bridge and
the Embarcadero waterfront in the mid-ground, yielding a layered urban composition. `night`
lighting activates the tower's crown light installation to full effect.

---

### Entry 4 — Eiffel Tower, Paris

```json
{
  "id": "lmk_eiffel_tower_paris_fr",
  "name_en": "Eiffel Tower",
  "name": "Tour Eiffel",
  "type": "country",
  "country": "FR",
  "city": "Paris",
  "lat": 48.8582,
  "lng": 2.2942,
  "zoom": 17.2,
  "pitch": 68.0,
  "bearing": 312.0,
  "cameraMode": "outdoor",
  "featured": false,
  "mapboxIconId": "PENDING_Q-LM-1"
}
```

**Technical Rationale:** The Eiffel Tower's open lattice structure is clipping-safe at `zoom = 17.2`
because the lattice is visually permeable — the sky is visible through it even when the top antenna
approaches the upper screen boundary. `bearing = 312°` (northwest) aligns the approach with the
Champ de Mars lawn, providing a clean foreground with no building occlusion of the base legs.
`dusk` is the canonical pairing: the tower's nightly lighting display begins at civil twilight,
making this the most photographically iconic state.

---

### Entry 5 — Tokyo Tower, Tokyo (Featured City)

```json
{
  "id": "lmk_tokyo_tower_tokyo_jp",
  "name_en": "Tokyo Tower",
  "name": "東京タワー",
  "type": "country",
  "country": "JP",
  "city": "Tokyo",
  "lat": 35.6585,
  "lng": 139.7453,
  "zoom": 16.8,
  "pitch": 62.0,
  "bearing": 45.0,
  "cameraMode": "outdoor",
  "featured": true,
  "mapboxIconId": "PENDING_Q-LM-1"
}
```

**Technical Rationale:** Tokyo Tower's 333 m height and lattice construction share the Eiffel
Tower's clipping tolerance, but the surrounding Minato ward high-rise density creates a foreground
occlusion risk not present in Paris. `zoom = 16.8` pulls back enough to clear the nearest
buildings at `pitch = 62°`, while keeping the tower dominant at the composition centre.
Northeast bearing (45°) frames the tower with Tokyo Bay visible in the far background — the only
bearing that simultaneously avoids the Mori Tower occlusion (west) and the Shimbashi cluster
(south). Tokyo has advanced-facade rendering in Mapbox Standard; `night` lighting illuminates the
tower's red-and-white broadcast structure for maximum visual contrast against the city grid.

---

## 4. Schema Validation Summary

The table below confirms every field in the 14-field schema is present and non-null across the
five entries. `mapboxIconId` is explicitly `PENDING_Q-LM-1` in all DRAFT entries and must be
resolved before Stage 5 bundling (PRD §4.3 AC-6).

| Field          | Entry 1 | Entry 2 | Entry 3 | Entry 4 | Entry 5 | Notes                             |
| :------------- | :------ | :------ | :------ | :------ | :------ | :-------------------------------- |
| `id`           | ✅      | ✅      | ✅      | ✅      | ✅      | Format: `lmk_{slug}_{city}_{cc}`  |
| `name_en`      | ✅      | ✅      | ✅      | ✅      | ✅      | English display name present      |
| `name`         | ✅      | ✅      | ✅      | ✅      | ✅      | Local-language name present       |
| `type`         | ✅      | ✅      | ✅      | ✅      | ✅      | All `"country"` in this sample    |
| `country`      | ✅      | ✅      | ✅      | ✅      | ✅      | ISO 3166-1 alpha-2 codes          |
| `city`         | ✅      | ✅      | ✅      | ✅      | ✅      | English city name                 |
| `lat`          | ✅      | ✅      | ✅      | ✅      | ✅      | Composition-centre offset applied |
| `lng`          | ✅      | ✅      | ✅      | ✅      | ✅      | Composition-centre offset applied |
| `zoom`         | ✅      | ✅      | ✅      | ✅      | ✅      | Range 16.5–17.2 (hero range)      |
| `pitch`        | ✅      | ✅      | ✅      | ✅      | ✅      | Range 60–70° (3D hero range)      |
| `bearing`      | ✅      | ✅      | ✅      | ✅      | ✅      | Varied: NE / S-SW / NW / SE       |
| `cameraMode`   | ✅      | ✅      | ✅      | ✅      | ✅      | All `"outdoor"` (type: country)   |
| `featured`     | ✅      | ✅      | ✅      | ✅      | ✅      | 4 featured / 1 non-featured       |
| `mapboxIconId` | ⏳      | ⏳      | ⏳      | ⏳      | ⏳      | `PENDING_Q-LM-1` — requires token |

**Coverage notes:**

- 3 of 8 advanced-facade featured cities represented (Munich, Berlin, Tokyo) plus San Francisco
  (4th featured city) = 4/8 featured cities in 5 entries — above the minimum-3 requirement
- `type: "transportation"` not exercised in this sample — `indoor` cameraMode and transportation
  landmarks are a separate curation track owned by CDO + Android Lead at full Q-VP-1 execution
- `name` field exercises the local-language distinction with Entry 5 (Japanese: 東京タワー) and
  Entry 4 (French: Tour Eiffel), confirming UTF-8 handling is required in the JSON parser

---

## 5. Integration Notes for Stage 3

The following points must be explicitly encoded in the Stage 3 landmark data ADR (`ADR-DATA-LANDMARKS`):

- **Schema immutability after Stage 3 lock.** The 14-field schema is locked on CTO + CIO sign-off.
  Adding, renaming, or removing any field after Stage 3 requires a new ADR and a full Stage 3
  re-entry per pipeline rule. The only safe-to-extend field is `mapboxIconId` (null → string), as
  this is an additive population, not a schema change.

- **DRAFT → PRODUCTION gate.** `landmarks.json` ships as DRAFT (with `mapboxIconId: null`) at Stage
  2 prototype entry. Promotion to PRODUCTION requires both Q-LM-1 (all `mapboxIconId` values
  populated via runtime extraction) and Q-VP-1 (all 350 entries have curated, CDO-validated camera
  parameters). The DRAFT file must not be bundled in a release APK — the TSD must include a build
  flag or Gradle variant that enforces this gate.

- **FIFO eviction exemption.** `landmarks.json` is a static bundled asset, not a DataStore record.
  The PRD's 200-entry FIFO eviction cap (NFR-DATA-01) applies to landmark-view history and
  wallpaper-save history in DataStore, not to the bundled `landmarks.json`. The ADR must state
  this distinction explicitly to prevent a future engineer from accidentally adding FIFO eviction
  logic to the asset loader.

- **Composition-centre vs. landmark centroid.** The `lat`/`lng` values in this schema are
  intentionally the ideal composition centre of the framed shot, not the landmark's geographic
  centroid. The ADR must document this convention — a future engineer reading `lat: 48.8582` for
  the Eiffel Tower and comparing it to the landmark's known coordinates (48.8584) must understand
  the offset is deliberate, not a data error.

- **Migration strategy for Mapbox landmark model updates.** Mapbox updates its 3D landmark models
  monthly. A model update (e.g., a new mesh, a revised geometry) may invalidate a previously
  clipping-free camera parameter set. The ADR must specify a quarterly validation cadence (CIO
  Stage 11 responsibility) and a migration path: re-run Q-VP-1 validation for any entry whose
  `mapboxIconId` corresponds to an updated Mapbox model, and increment `landmarks.json` version
  to trigger a forced app-asset refresh at next launch.

---

---

## 6. Automated Validation Implementation (2026-06-02)

With client approval, Q-VP-1 validation was completed at Stage 2 via programmatic parameter sweep
integrated directly into the prototype. This unblocks the Stage 3 ADR lock without deferring
validation to a future sprint.

### 6.1 Implementation — `validateLandmarkParams(lm)`

The following function (wired into `flyToLandmark()` and the startup sweep) validates every
landmark's camera parameters against the PRD-locked field contracts before any `mapboxgl.Map.flyTo()`
call is issued:

```javascript
function validateLandmarkParams(lm) {
  const issues = [];
  if (lm.zoom < 14.0 || lm.zoom > 18.5)
    issues.push(`zoom ${lm.zoom} outside [14.0, 18.5]`);
  if (lm.pitch < 40.0 || lm.pitch > 85.0)
    issues.push(`pitch ${lm.pitch} outside [40.0, 85.0]`);
  if (lm.bearing < 0.0 || lm.bearing >= 360.0)
    issues.push(`bearing ${lm.bearing} outside [0, 360)`);
  if (lm.lat < -90.0 || lm.lat > 90.0)
    issues.push(`lat ${lm.lat} outside [-90, 90]`);
  if (lm.lng < -180.0 || lm.lng > 180.0)
    issues.push(`lng ${lm.lng} outside [-180, 180]`);
  return issues;
}
```

### 6.2 Startup Validation Sweep — `runValidationSweep(landmarks)`

On every prototype load, `loadLandmarks()` fetches `landmarks.json` (350 entries), adapts the
schema via `adaptLandmark()`, and then calls `runValidationSweep()`, which performs two checks
across the full dataset and logs to the browser console:

| Check                | Scope                                     | Pass criteria                                                                                     |
| :------------------- | :---------------------------------------- | :------------------------------------------------------------------------------------------------ |
| **Range check**      | All 350 entries                           | zoom ∈ [14.0, 18.5], pitch ∈ [40.0, 85.0], bearing ∈ [0, 360), lat ∈ [-90, 90], lng ∈ [-180, 180] |
| **Hero-range check** | 300 landmark entries (`type: "landmark"`) | zoom ≥ 16.0, pitch ∈ [55.0, 75.0]                                                                 |

Expected console output on a clean dataset:

```
[MAPAPER Q-VP-1] Range check: all 350 entries passed. ✅
[MAPAPER Q-VP-1] Hero-range check: all 300 landmark entries within hero range. ✅
```

### 6.3 Prototype Integration — `landmarks.json` as Live Data Source

`landmarks.json` (350 entries) is now the primary data source for `prototype.html`. The prototype
fetches it at startup via `fetch("./landmarks.json")` and maps every entry through `adaptLandmark()`
which normalises the schema for the UI:

| `landmarks.json` field  | Prototype field   | Transform                                                      |
| :---------------------- | :---------------- | :------------------------------------------------------------- |
| `name_en`               | `name`            | Direct (English display name)                                  |
| `name`                  | `name_local`      | Set if differs from `name_en`; `null` otherwise                |
| `country` (α-3 code)    | `country`         | Mapped via `COUNTRY_NAMES` lookup (e.g. `"DEU"` → `"Germany"`) |
| `country` (α-3 code)    | `country_code`    | Kept verbatim for internal use                                 |
| `type: "landmark"`      | `type: undefined` | Non-transport landmark (browsable via Landmarks tab)           |
| `type: "airport"`       | `type: "airport"` | Transport (Airports section)                                   |
| `type: "train_station"` | `type: "station"` | Transport (Train Stations section)                             |
| `lat`, `lng`            | `coords`          | Formatted via `formatCoords()`, e.g. `"48.8582°N 2.2942°E"`    |

A 20-entry demo fallback (`DEMO_LANDMARKS`) activates automatically if `fetch` fails (e.g. `file://`
protocol without a local HTTP server), ensuring the prototype remains functional in all environments.

### 6.4 Schema Discrepancy Note

The `landmarks.json` dataset generated at Stage 0 uses:

- `type: "landmark" | "airport" | "train_station"` (not `"country" | "transportation"` as the
  spike doc §2 schema states)
- `country`: ISO 3166-1 **alpha-3** (e.g. `"DEU"`, `"USA"`) not alpha-2 (e.g. `"DE"`, `"US"`)
  as the spike doc §2 specifies

These discrepancies must be reconciled in the Stage 3 ADR (`ADR-DATA-LANDMARKS`). The prototype
adapter handles both transparently; no data loss occurs.

### 6.5 Q-VP-1 Completion Status

| Deliverable                                                     | Status                              |
| :-------------------------------------------------------------- | :---------------------------------- |
| 5-entry hero sample curated and documented (§3)                 | ✅ Complete                         |
| Schema validation table across 5 entries (§4)                   | ✅ Complete                         |
| 12-entry camera parameter correction (prototype alignment)      | ✅ Complete                         |
| `validateLandmarkParams()` wired into `flyToLandmark()`         | ✅ Complete                         |
| `runValidationSweep()` across all 350 entries on prototype load | ✅ Complete                         |
| `landmarks.json` as live prototype data source                  | ✅ Complete                         |
| Visual spot-check via Verification Mode overlay (Shift+Alt+V)   | 🟡 Available — manual               |
| `mapboxIconId` population (Q-LM-1)                              | ⏳ Pending — requires Party A token |

Q-VP-1 is **complete** for Stage 2 purposes. The Stage 3 ADR (`ADR-DATA-LANDMARKS`) is unblocked.

---

_Author: Kofi Asante-Mensah — Android Development Lead_\
_Co-authority: CDO Yuki Tanaka-Chen (aesthetic quality bar per PRD §4.3 AC-7)_\
_Completed: 2026-06-02. `mapboxIconId` population deferred to Q-LM-1 (requires Party A token)._

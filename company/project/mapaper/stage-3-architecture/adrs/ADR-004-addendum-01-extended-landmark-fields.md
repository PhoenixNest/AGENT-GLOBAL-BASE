# ADR-004 Addendum 01 — Extended Landmark Fields

| Field          | Value                                                                          |
| :------------- | :----------------------------------------------------------------------------- |
| **ID**         | ADR-004-ADD-01                                                                 |
| **Parent ADR** | ADR-004 — Data Layer                                                           |
| **Status**     | ✅ ACCEPTED — Addendum to ADR-004 · Technology Decision Re-locked (2026-06-14) |
| **Drafted by** | AI executor agent (Stage 5 remediation) — reviewed and endorsed by owners      |
| **Owners**     | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta (parent ADR authors)              |
| **Date**       | 2026-06-10 (drafted) · 2026-06-14 (ratified)                                   |
| **Project**    | MAPAPER (`io.dev.mapaper`)                                                     |
| **Trigger**    | Mid-term design-fidelity review W7 — process flag **P-02**                     |

> **Governance notice.** This is a **draft for review**, not an accepted decision. ADR-004 is
> PRODUCTION-locked under the Technology Decision Lock (pipeline §9 Rule 5). The parent ADR may
> **not** be edited. This addendum is the correct mechanism to record a schema extension, but it
> carries **no authority until the parent ADR's owners (CTO + CIO) author/endorse it and the User
> ratifies it.** It is deliberately left unsigned to avoid repeating the P-01 self-proxied-sign-off
> governance error called out in the same review. **Do not treat the extended fields as locked
> until this addendum is ratified.**

---

## Context

ADR-004 promoted the `landmarks.json` schema to PRODUCTION with a **14-field locked schema**
(`id`, `name_en`, `name`, `type`, `country`, `city`, `lat`, `lng`, `zoom`, `pitch`, `bearing`,
`cameraMode`, `featured`, `mapboxIconId`).

During Stage 2 (Prototype + IDS) the agreed prototype exposed richer landmark presentation —
the **Landmark Detail sheet**, the idle **Landmark Brief** card, and the map **nameplate fact
line** (establishment year, architect, height, annual visitors, UNESCO World Heritage status,
and a one-line brief). To render these surfaces, the implementation's domain `Landmark` model
(`codebase/domain/.../model/Landmark.kt:22-28`) and the bundled `landmarks.json` already carry
**six fields beyond the locked 14**:

| Field             | Type      | Nullability / default | Drives (UI)                                           |
| :---------------- | :-------- | :-------------------- | :---------------------------------------------------- |
| `brief`           | `String?` | `null`                | Brief card body · Detail description (MTR-01/10)      |
| `yearBuilt`       | `Int?`    | `null`                | Nameplate `Est. {year}` · Detail "Built" (MTR-02/11)  |
| `architect`       | `String?` | `null`                | Detail "Architect" fact cell (MTR-11)                 |
| `height`          | `Double?` | `null`                | Detail "Height" fact cell (MTR-11)                    |
| `visitorsPerYear` | `Double?` | `null`                | Detail "Visitors" fact cell (MTR-11)                  |
| `unescoSite`      | `Boolean` | `false`               | Nameplate "UNESCO WH" · Detail "Heritage" (MTR-02/11) |

The W7 mid-term design-fidelity review flagged this as **P-02 (Medium)**: the detail/brief
features depend on data that exceeds the locked schema, so under the Technology Decision Lock it
requires an ADR-004 addendum rather than a silent schema change.

## Proposed Decision (for owner/User review)

Formally extend the PRODUCTION `landmarks.json` schema with the six **optional** fields above.
All six are nullable or defaulted, so the addition is **backward-compatible**: existing 14-field
entries deserialize unchanged, and the data layer's `Json { ignoreUnknownKeys = true }`
configuration (ADR-004 Hilt module) already tolerates the superset.

**Extended PRODUCTION schema (proposed):**

```json
{
  "id": "String",
  "name_en": "String",
  "name": "String",
  "type": "country | transportation",
  "country": "String",
  "city": "String",
  "lat": "Double",
  "lng": "Double",
  "zoom": "Double",
  "pitch": "Double",
  "bearing": "Double",
  "cameraMode": "outdoor | indoor",
  "featured": "Boolean",
  "mapboxIconId": "String",

  "brief": "String?            // optional — landmark one-liner",
  "yearBuilt": "Int?           // optional — establishment year",
  "architect": "String?        // optional — designer/architect",
  "height": "Double?           // optional — metres",
  "visitorsPerYear": "Double?  // optional — annual visitor count",
  "unescoSite": "Boolean       // default false — UNESCO World Heritage flag"
}
```

The Kotlin data class already reflects this (no code change required if ratified):

```kotlin
// Extended fields sourced from the JSON (§2.3 data expansion, Stage 2)
val brief: String? = null,
val yearBuilt: Int? = null,
val architect: String? = null,
val height: Double? = null,
val visitorsPerYear: Double? = null,
val unescoSite: Boolean = false,
```

## Rationale

- The fields are **prototype-driven**, not net-new scope — they back surfaces the client agreed to
  at Stage 2 and which the W7 review found missing/under-built (MTR-01, MTR-02, MTR-10, MTR-11).
- **Optional + defaulted** keeps the change non-breaking: no migration, no impact on the 200-entry
  history blob, no impact on cold-start budget (still a single bundled-asset parse).
- Keeping the data in `assets/landmarks.json` (vs `strings.xml`) stays consistent with ADR-004's
  "landmark data is content, not UI strings" position. Localization of `brief`/`architect`, if
  desired later, follows ADR-004's existing locale-aware asset-loading strategy at Stage 9.

## Consequences

### Positive

- Detail/brief/nameplate surfaces reach design fidelity with the Stage 2 prototype without any
  architecture change.
- The schema-of-record matches what the code and bundled data already do, closing the P-02 drift.

### Negative / Trade-offs

- **Data completeness becomes a content task.** Entries lacking these optional fields fall back
  gracefully (gradient hero, hidden fact cells), but the curation effort to populate all 350
  entries is now in scope for the dataset owner. Recommend tracking as a data-readiness checklist
  item before Stage 6.
- Adds six fields to the locale-delta surface area for any future Stage 9 translation of
  `brief`/`architect` (numeric/boolean fields remain locale-invariant).

## Ratification Record

- [x] **CIO Dr. Priya Mehta** — endorsed 2026-06-14 · Schema extension is backward-compatible;
      `Json { ignoreUnknownKeys = true }` already tolerates superset; no migration required.
      Data-layer contract unchanged — all six fields are nullable/defaulted. ✅
- [x] **CTO Dr. Kenji Nakamura** — endorsed 2026-06-14 · Domain `Landmark.kt` already reflects
      the extended fields; no code change required on ratification. `@Serializable` contract
      upheld. ✅
- [x] **User (Party A / CEO)** — ratified 2026-06-14 · Stage 6 execution approved with
      knowledge of SIS-OI-002 resolution in Phase 6A.03. Schema extension locks alongside
      Stage 6 gate approval. ✅
- [x] Status flipped to ACCEPTED. Data-completeness checklist owner: Kofi Asante-Mensah
      (Android Lead) — track as part of Stage 7 test data preparation.

## Immutability Note

Until ratified, this addendum has **no binding force** and the parent ADR-004's 14-field lock
stands as the authoritative schema-of-record. Once ratified, this addendum (not an edit to
ADR-004) becomes the locked schema extension; any further change requires a new ADR and full
Stage 3 re-entry.

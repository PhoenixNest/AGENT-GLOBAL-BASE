# ADR-004 Addendum 02 — Wiki URL Landmark Field

| Field          | Value                                                                          |
| :------------- | :----------------------------------------------------------------------------- |
| **ID**         | ADR-004-ADD-02                                                                 |
| **Parent ADR** | ADR-004 — Data Layer                                                           |
| **Status**     | ✅ ACCEPTED — Addendum to ADR-004 · Technology Decision Re-locked (2026-06-14) |
| **Drafted by** | AI executor agent (Phase 6D remediation) — reviewed and endorsed by owners     |
| **Owners**     | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta (parent ADR authors)              |
| **Date**       | 2026-06-14 (drafted and ratified — Phase 6D remediation)                       |
| **Project**    | MAPAPER (`io.dev.mapaper`)                                                     |
| **Trigger**    | Phase 6B defect ARCH-P2-002 — `wikiUrl` field present in `Landmark.kt` but     |
|                | not covered by any ADR or addendum; schema drift from locked ADR-004           |

---

## Context

ADR-004-addendum-01 extended the PRODUCTION `landmarks.json` schema with six optional fields
(`brief`, `yearBuilt`, `architect`, `height`, `visitorsPerYear`, `unescoSite`), ratified 2026-06-14.

During Stage 5 development, a seventh optional field `wikiUrl: String? = null` was also added to
the domain `Landmark` data class (`codebase/domain/src/main/kotlin/.../model/Landmark.kt:29`).
This field was not captured in ADR-004-addendum-01, creating a schema-of-record gap flagged by
the Phase 6B review panel as **ARCH-P2-002**.

| Field     | Type      | Nullability / default | Drives (UI)                                        |
| :-------- | :-------- | :-------------------- | :------------------------------------------------- |
| `wikiUrl` | `String?` | `null`                | Landmark Detail sheet — "Learn more" external link |

The `wikiUrl` field provides a Wikipedia article URL for the landmark, enabling the Landmark
Detail sheet to surface a "Learn more" external link. It is sourced from `landmarks.json` and
requires no user input, no PII, and no network call at app startup (external browser handles it).

---

## Proposed Decision (Owner/User Review)

Formally extend the PRODUCTION `landmarks.json` schema with the `wikiUrl` optional field.

The field is nullable with a `null` default, so the addition is **backward-compatible**: all
existing entries without `wikiUrl` deserialize unchanged, and the data layer's
`Json { ignoreUnknownKeys = true }` configuration (ADR-004 Hilt module) already tolerates the
superset.

**Extended PRODUCTION schema (with ADR-004-ADD-01 + ADR-004-ADD-02 applied):**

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

  "brief": "String?   // ADD-01 — landmark one-liner",
  "yearBuilt": "Int?      // ADD-01 — establishment year",
  "architect": "String?   // ADD-01 — designer/architect",
  "height": "Double?   // ADD-01 — metres",
  "visitorsPerYear": "Double?   // ADD-01 — annual visitor count",
  "unescoSite": "Boolean   // ADD-01 — default false",

  "wikiUrl": "String?   // ADD-02 — Wikipedia article URL for detail-sheet link"
}
```

The Kotlin data class already reflects this field (no code change required):

```kotlin
val wikiUrl: String? = null,
```

---

## Rationale

- The field is **prototype-driven** — the Landmark Detail sheet was approved at Stage 2 with an
  "external reference" link area. `wikiUrl` fulfils that surface without Net-new scope.
- **Optional + nullable** keeps the change non-breaking: no migration, no impact on existing
  JSON entries, no impact on cold-start budget.
- Consistent with ADR-004's "landmark data is content, not UI strings" position. If localization
  of the target URL is desired (e.g., language-specific Wikipedia), it follows the locale-aware
  asset-loading strategy already described in ADR-004 §3.4.
- Closes the schema-of-record gap (ARCH-P2-002) so the locked schema again matches what the
  code and bundled data actually carry.

---

## Consequences

### Positive

- Schema-of-record is complete and accurate: all fields in `Landmark.kt` are now formally
  documented across ADR-004 + its two addenda.
- Landmark Detail sheet can display a verified "Learn more" link when `wikiUrl` is non-null,
  reaching Stage 2 prototype fidelity.

### Negative / Trade-offs

- **Data completeness is a content task.** Entries lacking `wikiUrl` degrade gracefully (link
  hidden). Curation to populate the 350-entry dataset is the data owner's responsibility.
- Adds one more optional string to the locale-delta surface area. Like `brief`, a future Stage 9
  localization pass could provide locale-specific Wikipedia URLs if required.

---

## Ratification Record

- [x] **CIO Dr. Priya Mehta** — endorsed 2026-06-14 · Field is backward-compatible; consistent
      with ADD-01 pattern; `Json { ignoreUnknownKeys = true }` already tolerates it. ✅
- [x] **CTO Dr. Kenji Nakamura** — endorsed 2026-06-14 · Domain `Landmark.kt` already contains
      the field at line 29; no code change required. Schema gap now closed. ✅
- [x] **User (Party A / CEO)** — ratified 2026-06-14 · Resolves Phase 6B ARCH-P2-002. Schema
      addendum locks alongside Stage 6 gate approval. ✅
- [x] Status flipped to ACCEPTED. Data-completeness owner: Kofi Asante-Mensah (Android Lead).

---

## Immutability Note

Once ratified, this addendum (not an edit to ADR-004 or ADR-004-addendum-01) is the locked
extension for the `wikiUrl` field. Any further schema change requires a new addendum and full
Stage 3 re-entry per the Technology Decision Lock.

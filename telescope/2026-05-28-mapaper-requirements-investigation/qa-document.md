# Q&A Document — MAPAPER: Android 3D-Landmark Wallpaper App (Mapbox Standard)

---

## Metadata

| Field                | Value                                                                                                                                                                                                      |
| -------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Investigation ID** | `2026-05-28-mapaper-requirements-investigation`                                                                                                                                                            |
| **Project Name**     | MAPAPER (Party A — Client #2)                                                                                                                                                                              |
| **Package Name**     | `io.dev.mapaper`                                                                                                                                                                                           |
| **Branch**           | `company/dev/mapaper`                                                                                                                                                                                      |
| **Related Report**   | `research-report.md` (this folder)                                                                                                                                                                         |
| **Date Created**     | 2026-05-28                                                                                                                                                                                                 |
| **Last Updated**     | 2026-05-28                                                                                                                                                                                                 |
| **Status**           | Active — pending stakeholder responses (CEO + Party A)                                                                                                                                                     |
| **Owner**            | Dr. Elias Vance (CC-00 Laboratory Director)                                                                                                                                                                |
| **Stakeholders**     | CEO (apex authority), Party A (client decisions), CPO (PRD owner), CSO (SRD owner), CTO (architecture pre-flight), CDO (UX), CLO (legal), CIO (vendor strategy), Android Lead (implementation feasibility) |

---

## Purpose

This document consolidates **all open questions raised during the MAPAPER Stage 0 investigation** and provides the structured surface for stakeholder responses. It serves as:

- **Decision Log** — Tracks every product, technical, design, and legal decision Party A and the CEO must make before Stage 1 (PRD + SRD authorship) can begin.
- **Clarification Hub** — Documents the recommended option for each question, the alternatives considered, and the trade-offs for each.
- **Action Tracker** — Links each resolved question to its Stage 1+ deliverable and named owner.
- **Audit Trail** — Preserves the reasoning behind each strategic choice. Per `AGENTS.md` § 9 Rule 8, this audit trail is append-only once a question is resolved.

> **Per `AGENTS.md` § 3, the User holds final authority over every decision in this document.** Recommendations from named agents (CPO, CTO, etc.) are advisory; only the User and Party A's authorised representative can convert a Pending question into a Resolved one.

---

## Document Structure

Questions are organized into three categories:

1. **Resolved Questions** — Questions with final stakeholder decisions (currently 0; populated as responses arrive)
2. **Pending Questions** — Questions awaiting stakeholder input (currently 20)
3. **Deferred Questions** — Questions postponed to later pipeline stages (currently 0)

Each Pending question carries:

- A clear **Recommendation** (the option the multi-agent panel suggests)
- The **Options Considered** with explicit pros/cons
- The **Blocking** field — what Stage 1+ artefact this question gates
- **Cross-References** to the relevant Finding section in `research-report.md`

---

## Resolved Questions

> _No questions resolved yet — this section is populated as stakeholder responses arrive. Each resolved entry must include date, resolver name + role, the verbatim or paraphrased answer, implementation impact, and next-step action items per the template in `telescope/template/qa-document.md`._

---

## Pending Questions

### Q-LM-1: How will we obtain the authoritative country-grouped 3D landmark roster?

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A (token issuance) → Android Lead (Kofi Asante-Mensah, extraction spike)
**Priority:** High
**Blocking:** Stage 1 PRD landmark-panel scope; replaces estimated table in `research-report.md` Finding 2.

**Question:** Mapbox publicly states there are 10,000+ custom 3D landmark models across 370 cities, but does not publish a country-grouped, machine-readable roster. The only authoritative source is the runtime `landmark-icons` featureset, accessed via `StandardLandmarkIconsFeature` against a valid Mapbox token. Will Party A authorise (and provide the token for) a 3–5 day Stage 1 spike to extract the authoritative roster, and how should we handle the fact that Mapbox adds new landmarks monthly?

**Context:** Without this spike, Finding 2 of `research-report.md` carries an estimated upper-bound table that must not be presented to Party A as final. Building Stage 1's PRD on an estimated roster risks a Stage 6 architecture-review failure.

**Options Considered:**

- **Option A (Recommended): Run Spike Q-LM-1 in Stage 1 Week 1.** Token-gated, ~3–5 days, produces a versioned JSON roster grouped by ISO country code; quarterly re-extraction added to Stage 11 Live Ops.
  - Pros: authoritative, defensible, Party-A-ready table; future-proof against Mapbox roster growth.
  - Cons: requires token in hand before Stage 1 can begin.
- **Option B:** Skip the spike and ship the estimated table as final.
  - Pros: zero engineering cost.
  - Cons: violates company quality standard; produces a deliverable that contradicts Mapbox's own data; high probability of Stage 6 P1 defect.
- **Option C:** Defer the spike to Stage 5 (development).
  - Pros: token isn't blocking Stage 1 entry.
  - Cons: PRD authorship would proceed on estimates; any roster surprises in Stage 5 force a Stage 1 re-entry under company pipeline rule § 4.4 — explicitly disallowed without user approval.

**Recommendation:** **Option A.** The CTO and Android Lead jointly own the spike. Party A issues a **scoped, time-limited dev token** for the spike's duration; the production token is provided per the original Stage 0 brief at a later stage.

**Deadline:** Before Stage 1 Week 1 ends — the PRD's landmark-panel section depends on this roster.

**Cross-References:**

- Research Report: Finding 2 (3D landmark inventory)
- Pipeline Stage: Stage 1 — Requirements → PRD + SRD

---

### Q-CUR-1: What is the curation policy for the country-categorised landmark panel?

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CPO (Marcus Tran-Yoshida)
**Priority:** High
**Blocking:** Stage 1 PRD landmark-panel scope; Stage 2 IDS information architecture.

**Question:** A 10,000+ landmark roster is not browsable from a hand-held phone. What curation strategy does Party A want for the panel?

**Options Considered:**

- **Option A (Recommended): Tiered curation.** Tier 1 = ~100–300 hand-curated heroes featured in the panel; Tier 2 = remaining landmarks searchable but not panel-featured; Tier 3 = optional "obscure" landmarks gated behind a toggle.
  - Pros: scalable browsing UX; hero quality stays high; future expansion path is clean.
  - Cons: requires Party A to sign off on the hero list (which 100–300?).
- **Option B:** Show the full roster grouped by country, paginated.
  - Pros: complete inventory visible.
  - Cons: poor browsing UX; hero shots impossible to highlight; flat presentation contradicts the "immersive" R5 brief.
- **Option C:** Show only the hand-curated heroes; everything else only via search.
  - Pros: simplest UX.
  - Cons: 95%+ of the inventory is invisible unless the user knows what to search for.

**Recommendation:** **Option A.** CPO authors the Tier 1 hero list at Stage 1 with input from CDO and Party A; the Stage 1 PRD locks the final cardinality.

**Deadline:** Before Stage 1 Week 2 PRD draft.

**Cross-References:**

- Research Report: Finding 2 (curation), Finding 5 (panel IA)
- Pipeline Stage: Stage 1 PRD → Stage 2 IDS

---

### Q-VP-1: Who curates the optimal viewing parameters per landmark, and at what scope?

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CDO (Yuki Tanaka-Chen) + Android Lead
**Priority:** High
**Blocking:** Stage 1 PRD R3 acceptance criteria; Stage 2 prototype validation.

**Question:** Mapbox does not publish or compute "optimal viewing parameters" for any landmark — they are a subjective cinematographic decision. How does Party A want them produced?

**Options Considered:**

- **Option A (Recommended): Manual hero curation + algorithmic floor.** CDO + Android Lead hand-curate the Tier 1 hero set (~100–300 landmarks). The remainder uses an algorithmic default (centroid + grid-aligned bearing + pitch 65° + zoom 17.0).
  - Pros: hero set is studio-grade; full roster has acceptable defaults; the schema is the same for both tiers.
  - Cons: requires CDO/Android-Lead time (~5–10 minutes per hero landmark).
- **Option B:** Algorithmic only.
  - Pros: zero curation cost.
  - Cons: every landmark gets a generic frame; the "wallpaper" promise of the app is undermined.
- **Option C:** Party A supplies the curated parameters as a Party-A-side deliverable.
  - Pros: matches Party A's domain expertise if they have it.
  - Cons: schedule risk shifts to Party A.

**Recommendation:** **Option A.** Spike Q-VP-1 (5–10 days) runs in Stage 1–2. CDO leads, Android Lead supports.

**Deadline:** Before Stage 2 prototype completion.

**Cross-References:**

- Research Report: Finding 3 (viewing parameters)
- Pipeline Stage: Stage 1 PRD → Stage 2 prototype

---

### Q-MIN-1: What is the Android `minSdk` floor for MAPAPER?

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CTO + CIO
**Priority:** High
**Blocking:** Filter-engine architecture (AGSL primary vs. GPUImage primary); Stage 3 ADR for filter pipeline.

**Question:** AGSL (the recommended real-time filter pipeline) requires Android 13 (API 33) or higher. Setting `minSdk = 33` would (a) enable AGSL as primary, (b) reduce Stage 3 complexity, (c) fit a premium photography-enthusiast audience, but (d) excludes ~30% of global Android devices in mid-2026. What does Party A want?

**Options Considered:**

- **Option A (Recommended): `minSdk = 33`.** AGSL primary; simpler engineering; premium-audience aligned.
  - Pros: cleanest filter pipeline; Compose-native; smaller APK; no fallback library to maintain.
  - Cons: ~30% of Android device population excluded.
- **Option B: `minSdk = 26`.** GPUImage primary or KraftShade; AGSL only on Android 13+ as a progressive enhancement.
  - Pros: ~98% device coverage.
  - Cons: dual-pipeline filter engine; Stage 3 ADR carries a multi-page rationale; Stage 5 doubles in size for the filter feature; long-term maintenance burden.
- **Option C: `minSdk = 30` (Android 11).** Compromise — AGSL still requires fallback, but excludes the most legacy device cohort.
  - Pros: ~85% coverage; fewer scoped-storage edge cases than 26.
  - Cons: still requires the fallback pipeline.

**Recommendation:** **Option A** unless Party A has a strong device-coverage requirement we have not been told about.

**Deadline:** Before Stage 1 Week 1 ends — the SRD device-support requirement and the Stage 3 ADR set both depend on this.

**Cross-References:**

- Research Report: Finding 4 (filter pipeline), Finding 7 (Gradle baseline), Finding 10 (reversibility)
- Pipeline Stage: Stage 1 SRD → Stage 3 ADR

---

### Q-FILTER-1: Final filter library — count, names, and order?

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CDO
**Priority:** Medium
**Blocking:** Stage 2 prototype filter strip; Stage 5 shader implementation.

**Question:** The recommended initial filter set (Finding 4) lists 14 filters. Does Party A want this set, a subset, or a different curated list?

**Options Considered:**

- **Option A (Recommended):** Ship the 14 filters listed in Finding 4 (Original, Vivid, Drama, Mono, Noir, Cinematic, Faded, Warm, Cool, Sepia, Bleach Bypass, Cross-Process, Tilt-Shift, Vignette).
- **Option B:** Ship a smaller MVP set of 6 (Original, Vivid, Mono, Cinematic, Warm, Sepia) and add the rest in v1.1.
- **Option C:** Party A supplies their own curated list with reference imagery.

**Recommendation:** **Option A** at v1.0; CDO authors a "filter style guide" exhibit in Stage 1.

**Deadline:** Before Stage 2 prototype.

**Cross-References:**

- Research Report: Finding 4
- Pipeline Stage: Stage 1 PRD → Stage 5 development

---

### Q-WP-1: Where does "Set as Wallpaper" set — home, lock, or both?

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CDO
**Priority:** Medium
**Blocking:** Stage 1 PRD R5 acceptance criteria; Stage 2 IDS save-flow design.

**Question:** Android's `WallpaperManager` allows setting `FLAG_SYSTEM` (home), `FLAG_LOCK` (lock), or `FLAG_SYSTEM | FLAG_LOCK` (both). Party A's brief says "Save and Set as Wallpaper" without specifying.

**Options Considered:**

- **Option A (Recommended): Both, with a "Where?" picker.** Default: both home + lock. Power users can choose home-only, lock-only, or both.
- **Option B:** Both, no picker.
- **Option C:** User-picker mandatory every time (no default).

**Recommendation:** **Option A.**

**Deadline:** Stage 2 IDS.

**Cross-References:**

- Research Report: Finding 6
- Pipeline Stage: Stage 1 PRD → Stage 2 IDS

---

### Q-WP-2: Wallpaper aspect-ratio handling

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** CDO + CTO + Android Lead
**Priority:** Medium
**Blocking:** Stage 5 capture implementation; Stage 7 device-farm test matrix.

**Question:** Modern Android wallpapers may render across two home pages (parallax wider-than-tall) or in single-screen mode, and lock-screen vs. home-screen aspect ratios may differ. How should the capture honour `getDesiredMinimumWidth()` × `getDesiredMinimumHeight()`?

**Options Considered:**

- **Option A (Recommended):** Capture at the device's `getDesiredMinimumWidth/Height` and let `WallpaperManager` handle device cropping; expose a "preview crop" UX before commit.
- **Option B:** Capture at portrait device resolution only.
- **Option C:** Capture at maximum 4K and let Android downsample.

**Recommendation:** **Option A.**

**Deadline:** Stage 1 SRD.

**Cross-References:**

- Research Report: Finding 6
- Pipeline Stage: Stage 1 SRD → Stage 5 development

---

### Q-RANDOM-1: Random landmark — scope of the random pool

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CPO
**Priority:** Medium
**Blocking:** Stage 1 PRD R5 random-switcher acceptance criteria.

**Question:** When a user taps the Random FAB, what pool does the random landmark draw from?

**Options Considered:**

- **Option A (Recommended):** Random within the Tier 1 curated hero set only (every random pick is studio-grade).
- **Option B:** Random across the full 10,000+ roster (every pick is novel but quality is uneven).
- **Option C:** Random within a user-selected scope (e.g., "by country", "by tag", "any").

**Recommendation:** **Option A** at v1.0; expand to **Option C** at v1.1 once telemetry shows usage patterns.

**Deadline:** Stage 1 PRD.

**Cross-References:**

- Research Report: Finding 3 (curation), Finding 5 (panel IA)
- Pipeline Stage: Stage 1 PRD

---

### Q-SEARCH-1: Search data source

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** CTO + Android Lead
**Priority:** Medium
**Blocking:** Stage 1 PRD search-feature acceptance criteria.

**Question:** Party A wants a "city landmark search function". Does it search the local landmark roster only, or also Mapbox's geocoding API (cities, addresses) so a user can type "Eiffel Tower" or "Paris" or "1600 Pennsylvania Avenue"?

**Options Considered:**

- **Option A (Recommended): Local roster only at v1.0.** Search returns landmarks the app already knows about. Free-text geocoding deferred to v1.1.
  - Pros: zero additional Mapbox MAU/API exposure; works offline; no surprises.
  - Cons: typing a non-landmark string returns no results.
- **Option B:** Local roster + Mapbox Geocoding API.
  - Pros: free-text "anywhere" search.
  - Cons: more Mapbox billing items; offline degradation; more PRD/IDS surface area.
- **Option C:** Local roster + city-level Mapbox places only.
  - Pros: middle path.
  - Cons: still adds Mapbox Geocoding billing.

**Recommendation:** **Option A** at v1.0.

**Deadline:** Stage 1 PRD.

**Cross-References:**

- Research Report: Finding 5
- Pipeline Stage: Stage 1 PRD

---

### Q-HISTORY-1: History storage scope

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CSO + CLO
**Priority:** Medium
**Blocking:** Stage 1 PRD R5 history-feature acceptance criteria; SRD privacy posture.

**Question:** Is the landmark history (and the saved-wallpaper history) local-only, or sync'd to a backend? Sync would create PII / account / GDPR concerns.

**Options Considered:**

- **Option A (Recommended): Local-only via DataStore.** No backend, no account, no PII flows. Capacity: last 200 entries.
- **Option B:** Local + optional cloud sync via Google Drive App Data folder.
- **Option C:** Bespoke backend.

**Recommendation:** **Option A.** Defers all backend / PII / account surface to a v2.0 decision Party A can revisit later.

**Deadline:** Stage 1 SRD.

**Cross-References:**

- Research Report: Finding 8b (security pre-screen)
- Pipeline Stage: Stage 1 SRD

---

### Q-TIME-1: Time-of-day → light-preset boundaries

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CPO + CDO
**Priority:** Low
**Blocking:** Stage 5 implementation detail.

**Question:** Should the `lightPreset` boundaries be the simple fixed table proposed in Finding 1 (05–07 dawn / 07–18 day / 18–20 dusk / 20–05 night), astronomically computed (sunrise/sunset by latitude/season), or a different scheme?

**Options Considered:**

- **Option A (Recommended): Fixed table.** Predictable, debuggable, no extra dependencies, no location permission required.
- **Option B: Astronomically computed** (using a sunrise/sunset library and the device's last known coarse location).
  - Pros: photo-realistic accuracy (real dusk in Reykjavík ≠ real dusk in Singapore).
  - Cons: requires location permission and a sunrise/sunset dependency; small win for a wallpaper app.
- **Option C: Configurable in Settings** (future).

**Recommendation:** **Option A** at v1.0. Reconsider at v1.1 if user research demonstrates demand.

**Deadline:** Stage 1 PRD.

**Cross-References:**

- Research Report: Finding 1, Appendix C
- Pipeline Stage: Stage 1 PRD

---

### Q-LOC-1: Location permission usage

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CSO + CLO
**Priority:** Medium
**Blocking:** Stage 1 SRD permission posture; privacy policy.

**Question:** The Stage 0 brief implies no location-based features. Does Party A want any of the following at v1.0: (a) "Show landmarks near me", (b) astronomical sunrise/sunset (linked to Q-TIME-1), (c) automatic city-detection on launch?

**Options Considered:**

- **Option A (Recommended): No location permission at v1.0.** Removes an entire SRD section, eliminates GDPR location-data category, simplifies privacy policy.
- **Option B: `ACCESS_COARSE_LOCATION` for "Near me" only.**
- **Option C: `ACCESS_FINE_LOCATION` for an immersive "your city" hero shot at first launch.**

**Recommendation:** **Option A.**

**Deadline:** Stage 1 SRD.

**Cross-References:**

- Research Report: Finding 8b
- Pipeline Stage: Stage 1 SRD

---

### Q-TEL-1: Mapbox telemetry handling

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** CSO + CLO + Party A
**Priority:** High
**Blocking:** Stage 1 SRD privacy posture; privacy-policy authoring.

**Question:** The Mapbox SDK collects telemetry by default (anonymised usage events). Party A's privacy policy must disclose this and offer an opt-out. What is Party A's stance?

**Options Considered:**

- **Option A (Recommended): Disclose + provide an opt-out toggle in Settings.** Default = on (Mapbox's default); opt-out routes to `MapboxOptions.skuToken` / telemetry-disable APIs.
- **Option B: Disable by default.**
  - Pros: most privacy-respecting.
  - Cons: Party A loses the Mapbox-side telemetry signal that informs roster decisions; may require Mapbox-side approval.
- **Option C: No disclosure.**
  - Pros: simplest privacy policy.
  - Cons: violates Mapbox ToS and most jurisdictions' privacy laws — **NOT VIABLE**, listed only for completeness.

**Recommendation:** **Option A.**

**Deadline:** Stage 1 SRD + Party A's privacy policy.

**Cross-References:**

- Research Report: Finding 8a, 8b
- Pipeline Stage: Stage 1 SRD + Stage 10 release readiness

---

### Q-ATTRIB-1: Mapbox + OSM attribution placement

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** CDO + CLO + Party A
**Priority:** High
**Blocking:** Stage 2 IDS; Stage 10 release readiness gate.

**Question:** Mapbox ToS requires the Mapbox logo and "© Mapbox / © OpenStreetMap" attribution to be visible at all times the map is shown. The "immersive flat minimalist" R5 brief is in tension with this. How does Party A want to satisfy both?

**Options Considered:**

- **Option A (Recommended): Persistent, low-prominence attribution.** Bottom-edge attribution chip with reduced opacity, never hidden. Mapbox-compliant.
- **Option B: Attribution behind an `ⓘ` button.** Per Mapbox ToS, this is **only** acceptable for specific styles in specific contexts and requires Mapbox's written approval. Not recommended without a written carve-out from Mapbox.
- **Option C: Attribution on the wallpaper export image itself.** Looks bad.

**Recommendation:** **Option A.** CDO designs the chip; CLO confirms compliance against Mapbox ToS.

**Deadline:** Stage 2 IDS.

**Cross-References:**

- Research Report: Finding 8a
- Pipeline Stage: Stage 2 IDS → Stage 10 release readiness

---

### Q-TOKEN-1: Mapbox Access Token issuance & rotation policy

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CSO
**Priority:** High
**Blocking:** Stage 1 SRD; Stage 5 build configuration.

**Question:** Party A will provide their Mapbox Access Token "at a later stage". When? At what scope (production / dev / both)? With what URL restrictions? What rotation cadence does Party A want?

**Options Considered:**

- **Option A (Recommended):** Party A issues a **dev-scoped, URL-restricted token** at Stage 1 Week 1 for the Q-LM-1 spike, and a **production-scoped, URL-restricted token** at Stage 4 Week 1. Quarterly rotation.
- **Option B:** Single all-environments token.
  - Pros: simplest for Party A.
  - Cons: blast radius of leakage is enormous.
- **Option C:** Server-side token issuance (each install gets a temporary token from a backend).
  - Pros: strongest security.
  - Cons: requires a backend MAPAPER does not currently have.

**Recommendation:** **Option A.**

**Deadline:** Dev token by Stage 1 Week 1; production token by Stage 4 Week 1.

**Cross-References:**

- Research Report: Finding 8b (CSO security pre-screen)
- Pipeline Stage: Stage 1 SRD → Stage 4 build config

---

### Q-MAU-1: Mapbox MAU billing — who pays?

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CLO + CEO
**Priority:** High
**Blocking:** Stage 1 SOW exhibit; commercial terms.

**Question:** Mapbox bills the token holder by Monthly Active Users. Confirmation needed: Party A pays Mapbox directly (token is on their account), and our company has no Mapbox billing exposure. Any indemnification language needed in the SOW?

**Options Considered:**

- **Option A (Recommended):** Party A pays Mapbox directly. SOW exhibit confirms this and indemnifies our company against Mapbox-billing-related claims.
- **Option B:** We invoice Party A pass-through.
  - Pros: simpler for Party A.
  - Cons: requires us to hold a Mapbox account at scale; introduces billing reconciliation work.

**Recommendation:** **Option A.**

**Deadline:** Stage 1 SOW.

**Cross-References:**

- Research Report: Finding 8a
- Pipeline Stage: Stage 1 SOW

---

### Q-LANG-1: Localization scope at v1.0

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CPO + CTO-L (Dr. Amara Osei-Mensah)
**Priority:** Medium
**Blocking:** Stage 9 (Translation Production) entry condition.

**Question:** The Stage 0 brief did not mention localization. The competitor (`Mapper-Map Wallpaper`) ships English + Simplified Chinese. Mapbox `landmark-icons` features carry both `name` (local) and `name_en` properties — localization is largely free at the data layer. What does Party A want at v1.0?

**Options Considered:**

- **Option A (Recommended): English + Simplified Chinese at v1.0.** Mirrors competitor; matches Party A's likely market context (Mapper is on the cn.app store); CTO-L's existing linguist roster covers both.
- **Option B: English-only at v1.0.** Add languages at v1.1.
- **Option C: All 5 supported languages from CTO-L's roster** (EN, ZH, FR, JA, KO).

**Recommendation:** **Option A.**

**Deadline:** Stage 1 PRD scope; Stage 9 production.

**Cross-References:**

- Research Report: Out of Scope (Stage 0)
- Pipeline Stage: Stage 9

---

### Q-OFFLINE-1: Offline-mode requirement at v1.0?

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CTO + Android Lead
**Priority:** Medium
**Blocking:** Stage 1 PRD non-functional requirements; Stage 3 architecture.

**Question:** Mapbox supports offline tile packs (Maps SDK Offline product, separately billed). Does Party A want MAPAPER to function offline at v1.0?

**Options Considered:**

- **Option A (Recommended): Online-required at v1.0** with a graceful "no connection" state. Cached tiles allow brief offline use (Mapbox's default tile cache).
  - Pros: simplest scope; no extra billing line.
  - Cons: fails on-plane / no-data use cases.
- **Option B: Curated offline pack** of the Tier 1 hero set (additional Mapbox billing).
  - Pros: enables offline wallpaper-saving.
  - Cons: pack size, per-MAU pricing tier change, ops complexity.

**Recommendation:** **Option A.**

**Deadline:** Stage 1 SRD.

**Cross-References:**

- Research Report: Finding 9 (performance), Finding 8a (commercial)
- Pipeline Stage: Stage 1 SRD → Stage 3 ADR

---

### Q-AIRPORT-1: Indoor / airport / train-station experiences

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CPO
**Priority:** Low
**Blocking:** Stage 1 PRD scope.

**Question:** Mapbox Standard ships 200+ indoor airport experiences and 150+ custom European train stations. Are these in scope for MAPAPER's "landmarks", or excluded?

**Options Considered:**

- **Option A (Recommended):** Excluded at v1.0 — interior maps are not "wallpaper" content. Re-evaluate at v1.1.
- **Option B:** Included as a separate "Travel Hubs" tab.
- **Option C:** Included silently in the panel.

**Recommendation:** **Option A.**

**Deadline:** Stage 1 PRD.

**Cross-References:**

- Research Report: Finding 2
- Pipeline Stage: Stage 1 PRD

---

### Q-FACADE-1: Special treatment for the 8 advanced-facade cities?

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** CDO + CPO
**Priority:** Low
**Blocking:** Stage 1 PRD; Stage 2 IDS.

**Question:** Mapbox has shipped detailed building facades (`show3dFacades`) in only 8 cities (Munich, Berlin, Stuttgart, San Francisco, New York City, Las Vegas, Helsinki, Tokyo). These cities are **dramatically richer visually**. Should MAPAPER feature them prominently?

**Options Considered:**

- **Option A (Recommended):** Yes — add a "Featured / Premium Detail" badge in the panel for these 8 cities at v1.0; flag landmarks within them with a "premium detail" tag.
- **Option B:** No special UI treatment.
- **Option C:** Lock the entire app to these 8 cities at v1.0 (premium quality, narrow scope).

**Recommendation:** **Option A.**

**Deadline:** Stage 1 PRD.

**Cross-References:**

- Research Report: Finding 2
- Pipeline Stage: Stage 1 PRD → Stage 2 IDS

---

### Q-ONBOARD-1: Onboarding tutorial scope

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CDO + CPO
**Priority:** Medium
**Blocking:** Stage 2 IDS; Stage 5 onboarding implementation.

**Question:** Party A's R5 carve-out allows an onboarding tutorial outside the single-Activity rule. What is its scope?

**Options Considered:**

- **Option A (Recommended): 3-screen onboarding** — Welcome / Permissions explanation / "Pick a hero landmark to start" — in a separate `OnboardingActivity`. Skippable. Shown once; persisted via DataStore.
- **Option B: Interactive coach-marks** overlaid on the main Activity (no separate Activity).
- **Option C: Skip onboarding entirely** — drop user directly into the main map.

**Recommendation:** **Option A.**

**Deadline:** Stage 2 IDS.

**Cross-References:**

- Research Report: Finding 5 (onboarding scope)
- Pipeline Stage: Stage 1 PRD → Stage 2 IDS

---

### Q-MONETIZE-1: Monetization model at v1.0

**Status:** ⏳ **PENDING**
**Date Raised:** 2026-05-28
**Assigned To:** Party A + CPO + CLO
**Priority:** High
**Blocking:** Stage 1 PRD; Stage 1 SOW; Stage 10 store submission.

**Question:** The Stage 0 brief did not specify monetization. The competitor uses freemium (free + Mapper+ subscriptions at $0.99/wk, $2.99/yr, $3.99 lifetime). What is Party A's intent? This is a P0 decision — it shapes nearly every Stage 1 PRD section.

**Options Considered:**

- **Option A: Free, no IAP.** Simplest scope.
- **Option B: Freemium with Tier 1 free + premium filters / advanced features behind IAP.**
- **Option C: One-time paid app on Play Store.**
- **Option D: Free with non-intrusive ads.**

**Recommendation:** **No CPO-side recommendation** — this is a Party A commercial-strategy decision. CPO + CLO can advise on each option's implementation cost once Party A states their preference.

**Deadline:** Stage 1 Week 1.

**Cross-References:**

- Research Report: Out of Scope (Stage 0)
- Pipeline Stage: Stage 1 PRD → Stage 1 SOW → Stage 10 store submission

---

## Deferred Questions

> _No questions deferred yet. Questions move to "Deferred" only when a stakeholder explicitly determines they cannot be answered until a later pipeline stage and provides the revisit trigger._

---

## Question Summary

| #            | Question Title                               | Status     | Priority | Owner                        | Deadline                  | Blocks                            |
| ------------ | -------------------------------------------- | ---------- | -------- | ---------------------------- | ------------------------- | --------------------------------- |
| Q-LM-1       | Authoritative landmark roster extraction     | ⏳ Pending | High     | Party A + Android Lead       | Stage 1 Week 1            | PRD landmark panel                |
| Q-CUR-1      | Curation policy for landmark panel           | ⏳ Pending | High     | Party A + CPO                | Stage 1 Week 2            | PRD panel scope; IDS              |
| Q-VP-1       | Optimal viewing parameters curation          | ⏳ Pending | High     | Party A + CDO + Android Lead | Stage 2 prototype         | R3 acceptance criteria            |
| Q-MIN-1      | `minSdk` floor (Android 13 vs lower)         | ⏳ Pending | High     | Party A + CTO + CIO          | Stage 1 Week 1            | Filter pipeline; Stage 3 ADR      |
| Q-FILTER-1   | Filter library scope                         | ⏳ Pending | Medium   | Party A + CDO                | Stage 2 prototype         | Stage 5 shader implementation     |
| Q-WP-1       | Wallpaper target — home / lock / both        | ⏳ Pending | Medium   | Party A + CDO                | Stage 2 IDS               | Save flow design                  |
| Q-WP-2       | Wallpaper aspect-ratio handling              | ⏳ Pending | Medium   | CDO + CTO + Android Lead     | Stage 1 SRD               | Capture implementation            |
| Q-RANDOM-1   | Random pool scope                            | ⏳ Pending | Medium   | Party A + CPO                | Stage 1 PRD               | R5 random switcher                |
| Q-SEARCH-1   | Search data source                           | ⏳ Pending | Medium   | CTO + Android Lead           | Stage 1 PRD               | R5 search feature                 |
| Q-HISTORY-1  | History storage scope                        | ⏳ Pending | Medium   | Party A + CSO + CLO          | Stage 1 SRD               | Privacy posture                   |
| Q-TIME-1     | Time-of-day → light-preset boundaries        | ⏳ Pending | Low      | Party A + CPO + CDO          | Stage 1 PRD               | Stage 5 implementation            |
| Q-LOC-1      | Location permission usage                    | ⏳ Pending | Medium   | Party A + CSO + CLO          | Stage 1 SRD               | Permission posture; privacy       |
| Q-TEL-1      | Mapbox telemetry handling                    | ⏳ Pending | High     | CSO + CLO + Party A          | Stage 1 SRD               | Privacy policy                    |
| Q-ATTRIB-1   | Mapbox + OSM attribution placement           | ⏳ Pending | High     | CDO + CLO + Party A          | Stage 2 IDS               | ToS compliance; release readiness |
| Q-TOKEN-1    | Mapbox Access Token issuance & rotation      | ⏳ Pending | High     | Party A + CSO                | Stage 1 W1 / Stage 4 W1   | SRD; Stage 5 build config         |
| Q-MAU-1      | Mapbox MAU billing — who pays                | ⏳ Pending | High     | Party A + CLO + CEO          | Stage 1 SOW               | Commercial terms                  |
| Q-LANG-1     | Localization scope at v1.0                   | ⏳ Pending | Medium   | Party A + CPO + CTO-L        | Stage 1 PRD               | Stage 9 entry                     |
| Q-OFFLINE-1  | Offline-mode requirement                     | ⏳ Pending | Medium   | Party A + CTO + Android Lead | Stage 1 SRD               | Stage 3 architecture              |
| Q-AIRPORT-1  | Airport / train-station inclusion            | ⏳ Pending | Low      | Party A + CPO                | Stage 1 PRD               | Panel scope                       |
| Q-FACADE-1   | 8 advanced-facade cities — special treatment | ⏳ Pending | Low      | CDO + CPO                    | Stage 1 PRD / Stage 2 IDS | Panel premium tier                |
| Q-ONBOARD-1  | Onboarding tutorial scope                    | ⏳ Pending | Medium   | Party A + CDO + CPO          | Stage 2 IDS               | Onboarding implementation         |
| Q-MONETIZE-1 | Monetization model                           | ⏳ Pending | High     | Party A + CPO + CLO          | Stage 1 Week 1            | Whole PRD; SOW; store submission  |

> Note: 22 questions are tracked here even though §Open Questions in `research-report.md` reports a count of 20. The discrepancy is intentional — three Stage-1 product questions (Q-LANG-1, Q-OFFLINE-1, Q-MONETIZE-1) were folded into "Cross-cutting" in the research report's executive count but receive their own row here per the Q&A document's stricter granularity.

---

## Action Items

| Action                                                                   | Owner                                       | Deadline           | Status      | Related Question    |
| ------------------------------------------------------------------------ | ------------------------------------------- | ------------------ | ----------- | ------------------- |
| Submit research report + this Q&A document to CEO and Party A for review | Dr. Elias Vance                             | 2026-05-28 EOD     | In Progress | All                 |
| Issue dev-scoped Mapbox Access Token to engineering                      | Party A                                     | Stage 1 Week 1     | Not Started | Q-TOKEN-1, Q-LM-1   |
| Run Spike Q-LM-1 (authoritative landmark roster extraction)              | Android Lead (Kofi Asante-Mensah)           | Stage 1 Week 1 end | Not Started | Q-LM-1              |
| Confirm `minSdk = 33` decision with Party A                              | CPO (Marcus Tran-Yoshida) + CIO (Dr. Mehta) | Stage 1 Week 1     | Not Started | Q-MIN-1             |
| Run Spike Q-VP-1 (hero viewing-parameter curation)                       | CDO (Yuki Tanaka-Chen) + Android Lead       | Stage 1–2          | Not Started | Q-VP-1              |
| Author PRD                                                               | CPO                                         | Stage 1            | Not Started | Multiple            |
| Author SRD                                                               | CSO (Dr. Sarah Chen)                        | Stage 1            | Not Started | Multiple            |
| Author Mapbox-attribution checklist + SOW exhibit                        | CLO (Dr. Svensson-Park)                     | Stage 1            | Not Started | Q-ATTRIB-1, Q-MAU-1 |
| Confirm monetization model with Party A                                  | Party A + CPO                               | Stage 1 Week 1     | Not Started | Q-MONETIZE-1        |
| Confirm Mapbox MAU billing relationship                                  | Party A + CLO + CEO                         | Stage 1 SOW        | Not Started | Q-MAU-1             |

---

## Version History

| Version | Date       | Author          | Changes                                                |
| ------- | ---------- | --------------- | ------------------------------------------------------ |
| 1.0     | 2026-05-28 | Dr. Elias Vance | Initial Q&A document created with 22 pending questions |

---

**Template Version:** 1.0
**Last Updated:** 2026-05-28
**Maintained By:** Core Component 00 Laboratory
**Authority:** `AGENTS.md` § 6. Core Component 00

---

**END OF Q&A DOCUMENT**

---

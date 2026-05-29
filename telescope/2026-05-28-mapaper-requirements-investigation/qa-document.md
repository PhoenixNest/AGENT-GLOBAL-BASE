# Q&A Document — MAPAPER: Android 3D-Landmark Wallpaper App (Mapbox Standard)

---

## Metadata

| Field                | Value                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| -------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Investigation ID** | `2026-05-28-mapaper-requirements-investigation`                                                                                                                                                                                                                                                                                                                                                                                                                             |
| **Project Name**     | MAPAPER (Party A — Client #1)                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| **Package Name**     | `io.dev.mapaper`                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| **Branch**           | `company/dev/mapaper`                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| **Related Report**   | `research-report.md` (this folder)                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| **Date Created**     | 2026-05-28                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| **Last Updated**     | 2026-05-29 (v1.9 — Party A request fulfilled: the **300-entry Country Landmarks** data file authored as a strict **data-only** resource at `country-landmarks/country-landmarks.json`, with companion `country-landmarks/shortlist.md` and updated folder `README.md` index. Both landmark categories (300 + 50) now staged as DRAFT data files; awaiting Spike Q-LM-1 + Spike Q-VP-1 to promote DRAFT → PRODUCTION. See v1.8 for the prior Transportation reorganisation.) |
| **Status**           | Active — **all 22 stakeholder questions resolved**; Stage 1 PRD/SRD/SOW authorship unblocked. **Transportation Landmarks shortlist complete** (50/50 entries; pending Party A's final review + Spike Q-LM-1 reconciliation). Outstanding implementation follow-ups tracked in Action Items (notably: Spike Q-LM-1 spike-and-reconcile, token rotation, token-handling runbook).                                                                                             |
| **Owner**            | Dr. Elias Vance (CC-00 Laboratory Director)                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| **Stakeholders**     | CEO (apex authority), Party A (client decisions), CPO (PRD owner), CSO (SRD owner), CTO (architecture pre-flight), CDO (UX), CLO (legal), CIO (vendor strategy), Android Lead (implementation feasibility)                                                                                                                                                                                                                                                                  |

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

1. **Resolved Questions** — Questions with final stakeholder decisions (currently **22** — all 22 resolved on 2026-05-28: 21 via Party A's v1.1 response, plus Q-CUR-1 via Party A's v1.2 follow-up).
2. **Pending Questions** — Questions awaiting stakeholder input (currently **0**).
3. **Deferred Questions** — Questions postponed to later pipeline stages (currently **0**).

Each Pending question carries:

- A clear **Recommendation** (the option the multi-agent panel suggests)
- The **Options Considered** with explicit pros/cons
- The **Blocking** field — what Stage 1+ artefact this question gates
- **Cross-References** to the relevant Finding section in `research-report.md`

---

## Resolved Questions

### Q-LM-1: How will we obtain the authoritative country-grouped 3D landmark roster?

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether to run Spike Q-LM-1 in Stage 1 Week 1 to extract the authoritative landmark roster via the `landmark-icons` featureset, and whether Party A will provide a Mapbox Access Token to enable the spike.

**Answer:** Party A agrees with **Option A**. A formal JSON landmark directory will enhance authenticity and will prevent the app from attempting to navigate to landmarks that have not yet been modelled (an experience-breaking failure mode).

Party A has issued a temporary Mapbox Access Token to enable the spike and ongoing project development. **Per Party A's explicit security instruction (2026-05-28 v1.2 feedback), the token value is NOT recorded in this document, in any other workspace artifact, in any ticket, commit, screenshot, or transmission medium that could be disclosed.** The token is delivered to engineering through Party A's secret-handling channel and held only in the developer's `local.properties` per the CSO-owned token-handling runbook (Stage 1 Week 1 deliverable).

Per Q-TOKEN-1, the production "Release Access Token" will be issued by Party A's technical personnel at the end of project development as a one-for-one substitution and will likewise be transmitted out-of-band.

> **🚨 Security incident note — v1.2 token redaction.** v1.1 of this document briefly contained the temporary token verbatim inside a fenced code block in this answer. The token was scrubbed in v1.2 (this version) and **was never committed to git** — the v1.1 edit sat only in the working tree. However, because the token was transmitted via the agent chat channel, **Party A is strongly advised to rotate the temporary token at the Mapbox console as a defence-in-depth measure**. Token rotation is a one-click operation on the Mapbox dashboard and does not delay the spike — the replacement token can be supplied through Party A's secret-handling channel and substituted in `local.properties` with no source-code change.

**Implementation Impact:**

- Spike Q-LM-1 is unblocked. Android Lead Kofi Asante-Mensah owns the extraction and produces a versioned JSON roster grouped by ISO country code.
- The JSON roster replaces the estimated table in `research-report.md` Finding 2 — the estimated table must not appear in any Stage 1+ deliverable.
- Quarterly re-extraction is scheduled into Stage 11 Live Ops to track Mapbox roster growth.
- **Token-handling protocol (CSO):** the token is **never committed to source control in plaintext**. It is injected at build time via `local.properties` → `BuildConfig`, with `local.properties` already in `.gitignore`. Token-handling is documented in the Stage 5 build README and verified in the Stage 10 release-readiness gate.

**Related Decisions:**

- Q-VP-1 (the 300 country landmarks are the curated subset of the roster produced here; Transportation Landmarks are also drawn from this roster).
- Q-CUR-1 (the JSON roster is split into two categorised files — `country-landmarks.json` and `transportation-landmarks.json`).
- Q-SEARCH-1 (the local-only search index is built from these JSON files).
- Q-TOKEN-1 (token sourcing, scope, rotation, and substitution policy).

**Next Steps:**

- Android Lead — execute Spike Q-LM-1 — Stage 1 Week 1 end — Owner: Kofi Asante-Mensah.
- CSO — verify token-handling controls (no source-control leakage, URL allowlist, plaintext-leak commit hooks) — Stage 1 Week 1 — Owner: Dr. Sarah Chen.
- Party A — rotate the temporary token at the Mapbox console as a defence-in-depth measure following the v1.1 → v1.2 redaction (see security incident note above) — Stage 1 Week 1 — Owner: Party A's technical personnel.

**Cross-References:**

- Research Report: Finding 2
- Pipeline Stage: Stage 1 — Requirements → PRD + SRD

---

### Q-CUR-1: What is the curation policy for the country-categorised landmark panel?

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28 (v1.2 — Party A's distinct-category clarification; v1.3 — count locked at 50)
**Resolved By:** Party A

**Question:** Original — a 10,000+ landmark roster is not browsable from a hand-held phone; what curation strategy does Party A want? v1.1-narrowed — does the 300-landmark cap include Transportation Hubs, or are they additional? v1.3-narrowed — what is the v1.0 count for the distinct Transportation Landmarks category?

**Answer:** Party A confirms a **two-category v1.0 panel structure** with each category curated independently to the studio quality bar:

1. **Country Landmarks** — the 300 hand-curated landmarks from Q-VP-1, grouped by ISO country code.
2. **Transportation Landmarks** — a **distinct, new category** of transportation entities (airports, railway stations) per Q-AIRPORT-1, **additional to and separate from the 300 country landmarks**. **Count locked at 50** per Party A's v1.3 confirmation (2026-05-28).

This corresponds to **Option B** from the v1.1-updated Q-CUR-1 framing (additional category beyond the 300). The original three-tier framing (Tier 1 heroes / Tier 2 searchable / Tier 3 toggle-gated) is resolved as **single-tier per category** — every served landmark in either category is hand-curated; no uncurated tiers ship at v1.0.

**Implementation Impact:**

- **Panel information architecture (Stage 2 IDS):**
  - Top of panel: a Featured section (Q-FACADE-1's 8 advanced-facade cities pinned).
  - Below Featured: two parallel category browsers — **Country Landmarks** (300 entries, grouped by country) and **Transportation Landmarks** (sub-grouped as Airports / Train Stations / future modes per Q-AIRPORT-1).
- **Curation budget (Q-VP-1) expands.** Each Transportation Landmark also requires a hand-curated `{ centerLng, centerLat, zoom, pitch, bearing, cameraMode }` row. Mapbox publishes ~200 airports + ~150 train stations as candidate inventory.
- **v1.0 Transportation Landmarks count locked at 50** per Party A's v1.3 confirmation. The 50 are a curated subset of Mapbox's ~350 candidate transportation entities. Per Party A's v1.3 guidance, the 50 are **compiled incrementally** across four batches (15 + 15 + 15 + 5) with Party A review between batches — see the dedicated living document `transportation-landmarks/shortlist.md` in this investigation folder.
- **Categorical independence (Party A v1.4 clarification, 2026-05-28).** The Transportation Landmarks shortlist's selection rubric and per-country ceilings (e.g., 8-per-country) apply **only within this 50-entry category**. A country's representation in the parallel 300-entry Country Landmarks set is **fully independent** — a country reaching the Transportation ceiling does not constrain its presence in Country Landmarks (e.g., Germany's 5 Batch 1 transportation entries do not constrain Brandenburg Gate / Cologne Cathedral / Reichstag / Neuschwanstein / etc. in the 300-entry country curation).
- **JSON file structure.** Two distinct files: `country-landmarks.json` (300 rows) and `transportation-landmarks.json` (50 rows). Both share the Q-VP-1 schema.
- **Random pool (Q-RANDOM-1).** The random FAB pool grows to **350 total** (300 Country + 50 Transportation). The no-repeat sliding window (default `N = 50`, per Q-LOC-1) should scale proportionally — Android Lead to revise `N` if needed (CPO's working assumption is to raise `N` to ~60 for the 350-pool).
- **Featured cities (Q-FACADE-1) cross-application.** Transportation Landmarks in the 8 advanced-facade cities (e.g. Tokyo Station, Berlin Hauptbahnhof, Helsinki Central, JFK / SFO interiors) also carry the "Premium Detail" badge.
- **Search (Q-SEARCH-1).** The local-only search index spans both categories — typing "JFK" or "Munich" returns matches across Country Landmarks and Transportation Landmarks alike.
- **Onboarding (Q-ONBOARD-1).** The 6–9 starter hero tiles in the onboarding picker may be drawn from Country Landmarks only, or from both categories — CDO decides at IDS time based on visual diversity.

**Related Decisions:**

- Q-LM-1 (the JSON roster splits into two categorised files).
- Q-VP-1 (curation budget expands by the Transportation Landmarks count).
- Q-AIRPORT-1 (defines the Transportation Landmarks category content and indoor camera mode requirement).
- Q-RANDOM-1 (random pool composition spans both categories).
- Q-FACADE-1 (Premium Detail badge cross-application).
- Q-SEARCH-1 (search index spans both categories).
- Q-ONBOARD-1 (starter hero-tile picker scope decision).

**Next Steps:**

- CDO + CPO — compile the 50-entry Transportation Landmarks shortlist incrementally per Party A's v1.3 guidance (4 batches: 15 + 15 + 15 + 5; Batch 1 delivered 2026-05-28) — tracked in `transportation-landmarks/shortlist.md` — Stage 1 Weeks 1–4 — Owners: Yuki Tanaka-Chen + Marcus Tran-Yoshida.
- CDO + Android Lead — extend Q-VP-1 curation to the 50 approved Transportation Landmarks (executed as each batch is approved) — Stage 1 Weeks 2–4 — Owners: Yuki Tanaka-Chen + Kofi Asante-Mensah.
- Android Lead — Spike Q-LM-1 reconciliation pass against the shortlist's `Candidate` entries — Stage 1 Week 1 end — Owner: Kofi Asante-Mensah.
- CPO — encode the two-category panel structure and locked counts (300 Country + 50 Transportation) into PRD R5.panel acceptance criteria — Stage 1 Week 2 — Owner: Marcus Tran-Yoshida.
- CDO — design the two-category panel IA (Featured + Country Landmarks + Transportation Landmarks) — Stage 2 IDS — Owner: Yuki Tanaka-Chen.
- Android Lead — split the bundled landmark JSON into `country-landmarks.json` (300) + `transportation-landmarks.json` (50) — Stage 5 — Owner: Kofi Asante-Mensah.

**Cross-References:**

- Research Report: Finding 2, Finding 5
- Pipeline Stage: Stage 1 PRD → Stage 2 IDS
- Related resolved: Q-VP-1, Q-AIRPORT-1, Q-FACADE-1, Q-SEARCH-1, Q-LM-1, Q-RANDOM-1, Q-ONBOARD-1
- Working artefact: `transportation-landmarks/shortlist.md` (this investigation folder)

---

### Q-VP-1: Who curates the optimal viewing parameters per landmark, and at what scope?

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether the optimal viewing parameters (pitch / bearing / zoom / center) should be hand-curated, algorithmically generated, or Party-A-supplied; and what the curation scope should be.

**Answer:** Party A agrees with **Option A** (manual hero curation + algorithmic floor). Party A specifies that the initial release will ship with **300 built-in landmarks**, all hand-curated to the studio's high quality standard and aligning with the "Core Landmark Set" concept. Party A is confident the curated set will resonate with the core map-enthusiast user base.

**Implementation Impact:**

- The **Country Landmarks** category is locked at **300 hand-curated landmarks** at v1.0 (top of the original 100–300 recommendation range).
- The **Transportation Landmarks** category is locked at **50 hand-curated entries** at v1.0 per Party A's v1.3 confirmation (separate, distinct category — see Q-CUR-1). Compiled incrementally per Party A's v1.3 guidance — see `transportation-landmarks/shortlist.md`.
- CDO + Android Lead jointly own Spike Q-VP-1 — hand-curate `{ centerLng, centerLat, zoom, pitch, bearing, cameraMode }` for all **350** entries across Stage 1 → Stage 2.
- The Q-VP-1 viewing-parameter schema is the universal schema for v1.0. The algorithmic floor formula remains documented for future use but is **not exercised at v1.0** because no Tier 2 / Tier 3 (uncurated) landmarks ship — every served landmark in either category is hand-curated.
- Curation effort estimate (locked counts):
  - Country Landmarks: 300 × ~5–10 min ≈ 25–50 hours.
  - Transportation Landmarks: 50 × ~5–10 min ≈ 4–9 hours.
  - **Combined budget: ~30–60 hours**, schedulable into Stage 1 Weeks 2–4 in lockstep with the shortlist batch approvals.
- A `cameraMode: outdoor | indoor` discriminator is added to the schema to support indoor airport experiences (Q-AIRPORT-1).
- Each row must carry both `name_en` and `name` (local) fields so future translations (Q-LANG-1) drop in without code or curation changes.

**Related Decisions:**

- Q-LM-1 (both categories are drawn from the authoritative roster).
- Q-CUR-1 (two-category panel structure; sets the Transportation Landmarks cap).
- Q-AIRPORT-1 (Transportation Landmarks category content; indoor camera mode requirement).
- Q-RANDOM-1 (random FAB draws from the union of both categories).
- Q-LANG-1 (`name_en` + `name` fields required by the i18n contract).
- Q-FACADE-1 (the 8 advanced-facade cities — Country Landmarks and Transportation Landmarks within them — receive the Premium Detail badge).

**Next Steps:**

- CDO + CPO — produce the 50-entry Transportation Landmarks shortlist in 4 incremental batches per Party A's v1.3 guidance — `transportation-landmarks/shortlist.md` (Batch 1 ✅ delivered; Batches 2–4 pending) — Stage 1 Weeks 1–4 — Owners: Yuki Tanaka-Chen + Marcus Tran-Yoshida.
- CDO + Android Lead — produce `country-landmarks.json` (300 rows) and `transportation-landmarks.json` (50 rows) across Stage 1 Weeks 2–4, executing each batch's curation as Party A approves it — Owners: Yuki Tanaka-Chen + Kofi Asante-Mensah.
- CPO — encode the two-category commitment and the locked 300 + 50 counts into PRD R3 acceptance criteria — Stage 1 Week 2 — Owner: Marcus Tran-Yoshida.

**Cross-References:**

- Research Report: Finding 3
- Pipeline Stage: Stage 1 PRD → Stage 2 prototype

---

### Q-MIN-1: What is the Android `minSdk` floor for MAPAPER?

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether to set `minSdk = 33` (AGSL primary, narrower device coverage) or a lower SDK floor (with a dual-pipeline filter engine).

**Answer:** Party A agrees with **Option A** — `minSdk = 33`. Party A's reasoning: Android device-version distribution cannot be 100%-latest, but `minSdk = 33` lets the app exploit modern official APIs while still capturing a reasonably up-to-date device cohort.

**Implementation Impact:**

- Stage 1 SRD device-support clause: `minSdk = 33` (Android 13), `targetSdk = 35` (Android 15) at v1.0.
- Stage 3 filter-pipeline ADR adopts **AGSL as the single shader rail** — no `GPUImage` / `KraftShade` fallback, no dual-pipeline architecture, no multi-page ADR rationale.
- Compose-native pipeline; smaller APK; cleaner Stage 5 implementation.
- Google Play Console listing must advertise the Android 13+ floor; Party A accepts the device-coverage trade-off.

**Related Decisions:**

- Q-FILTER-1 (14 filters implemented entirely on AGSL).
- Q-OFFLINE-1 (no fallback considerations from older-SDK tile-cache differences).

**Next Steps:**

- CTO — encode `minSdk = 33` into Stage 1 SRD device-support requirement — Stage 1 Week 1 — Owner: Dr. Kenji Nakamura.
- CIO — record decision in the Stage 3 ADR pre-flight log so the filter-pipeline ADR advances without ambiguity — Stage 1 — Owner: Dr. Priya Mehta.

**Cross-References:**

- Research Report: Finding 4, Finding 7, Finding 10
- Pipeline Stage: Stage 1 SRD → Stage 3 ADR

---

### Q-FILTER-1: Final filter library — count, names, and order

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether to ship the 14 filters listed in `research-report.md` Finding 4, a smaller MVP subset, or a Party-A-supplied custom list.

**Answer:** Party A agrees with **Option A** — ship the full 14-filter library at v1.0. Party A views the high-quality filter set as material to the app's appeal as a wallpaper application.

**Implementation Impact:**

- v1.0 filter strip ships 14 filters in the documented order:
  Original · Vivid · Drama · Mono · Noir · Cinematic · Faded · Warm · Cool · Sepia · Bleach Bypass · Cross-Process · Tilt-Shift · Vignette.
- CDO authors a "Filter Style Guide" exhibit in Stage 1 — reference imagery, intent, intensity ceiling per filter — locked at Stage 1 close.
- All 14 implemented via AGSL (per Q-MIN-1).

**Related Decisions:**

- Q-MIN-1 (AGSL as the single shader rail).
- Q-WP-2 (each filter must respect the capture aspect ratio).

**Next Steps:**

- CDO — produce the "Filter Style Guide" exhibit — Stage 1 Week 2 — Owner: Yuki Tanaka-Chen.
- Android Lead — scope per-filter AGSL implementation effort — Stage 1 Week 3 — Owner: Kofi Asante-Mensah.

**Cross-References:**

- Research Report: Finding 4
- Pipeline Stage: Stage 1 PRD → Stage 5 development

---

### Q-WP-1: Where does "Set as Wallpaper" set — home, lock, or both?

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether the save flow targets home, lock, both, or offers user choice.

**Answer:** Party A agrees with **Option A** — default to both with a "Where?" picker. Party A explicitly states the choice belongs to the user; the app should not make the decision unilaterally.

**Implementation Impact:**

- Save flow exposes a picker — choices: Home only · Lock only · Both — default: Both.
- "Both" maps to `WallpaperManager.setBitmap(bitmap, null, true, FLAG_SYSTEM | FLAG_LOCK)`.
- IDS adds a save sheet with the picker. User's last choice persists in DataStore as the default for the next save (sticky preference; user can change again).
- PRD acceptance criterion R5.save mandates the picker.

**Related Decisions:**

- Q-WP-2 (the cropping/preview UX must show the picker selection's effect — e.g. lock-vs-home preview toggle).

**Next Steps:**

- CDO — design the save sheet picker in Stage 2 IDS — Stage 2 — Owner: Yuki Tanaka-Chen.
- CPO — update PRD acceptance criteria R5 to mandate the picker — Stage 1 Week 2 — Owner: Marcus Tran-Yoshida.

**Cross-References:**

- Research Report: Finding 6
- Pipeline Stage: Stage 1 PRD → Stage 2 IDS

---

### Q-WP-2: Wallpaper aspect-ratio handling

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether to capture at `getDesiredMinimumWidth/Height` with a preview/crop UX, capture at portrait-only, or capture at 4K and downsample.

**Answer:** Party A agrees with **Option A** — capture at the device's `getDesiredMinimumWidth/Height` with a dedicated preview & cropping interface before commit. Party A specifies: users should be able to verify that the chosen wallpaper meets their expectations.

**Implementation Impact:**

- Capture path: query `WallpaperManager.getDesiredMinimumWidth()` / `getDesiredMinimumHeight()` on the active display; capture the MapView snapshot at exactly that resolution.
- New IDS screen — "Preview & Crop" — with pan/zoom gestures, parallax-aware bounding-box hints, and a lock-vs-home preview toggle (tied to Q-WP-1's picker).
- Commit path passes the cropped bitmap to `WallpaperManager.setBitmap` per Q-WP-1's flag.
- Stage 7 device-farm test matrix must include parallax wallpaper presentation across at least 3 form factors (Pixel-class phone, foldable, tablet).
- Attribution chip (Q-ATTRIB-1) is visible in the in-app preview but **not** baked into the captured wallpaper.

**Related Decisions:**

- Q-WP-1 (the picker selection drives which preview face is shown).
- Q-MIN-1 (Android 13+ standardises `WallpaperManager` behaviour for the capture path).
- Q-ATTRIB-1 (attribution rules differ between in-app preview and exported bitmap).

**Next Steps:**

- CDO + Android Lead — design the Preview & Crop screen — Stage 2 IDS — Owners: Yuki Tanaka-Chen + Kofi Asante-Mensah.
- CTO — encode aspect-ratio capture rules into the SRD — Stage 1 SRD — Owner: Dr. Kenji Nakamura.

**Cross-References:**

- Research Report: Finding 6
- Pipeline Stage: Stage 1 SRD → Stage 5 development

---

### Q-RANDOM-1: Random landmark — scope of the random pool

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether the Random FAB draws from the Tier 1 hero set, the full Mapbox 10,000+ roster, or a user-selectable scope.

**Answer:** Party A agrees with **Option A** — random draws exclusively from the curated hero set, preserving the studio's quality standard for every randomly-served landmark.

**Implementation Impact:**

- Random pool = the 300-landmark Core Landmark Set from Q-VP-1.
- Combined with Q-LOC-1's novelty preference, the random algorithm must include a **no-repeat sliding window** — see Q-LOC-1 for the algorithm specification.
- PRD acceptance criterion R5.random: the random FAB must surface only landmarks in the 300-row roster.

**Related Decisions:**

- Q-VP-1 (defines the 300-landmark pool).
- Q-LOC-1 (governs the novelty / no-repeat algorithm).
- Q-FACADE-1 (the 8 advanced-facade cities may receive a small selection weight to surface premium-detail content more often).

**Next Steps:**

- CPO — update PRD R5 acceptance criteria to scope the random pool to the 300 — Stage 1 Week 2 — Owner: Marcus Tran-Yoshida.
- Android Lead — implement the no-repeat sliding window per Q-LOC-1 — Stage 5 — Owner: Kofi Asante-Mensah.

**Cross-References:**

- Research Report: Finding 3, Finding 5
- Pipeline Stage: Stage 1 PRD

---

### Q-SEARCH-1: Search data source

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether search queries the local landmark roster only, or also Mapbox's geocoding API.

**Answer:** Party A agrees with **Option A** — local roster only at v1.0. Party A explicitly cites budget constraints as the reason additional Mapbox geocoding cannot be funded at this time.

**Implementation Impact:**

- Search backend = the 300-row landmark JSON only. **No Mapbox Geocoding API integration at v1.0.**
- Zero additional Mapbox billing line beyond Standard map tiles.
- Search works fully offline once the JSON is bundled with the APK.
- IDS: the search input returns matches only against landmark `name` / `name_en` / `country` fields.
- v1.1 may revisit Geocoding integration if Party A funds it later.

**Related Decisions:**

- Q-LM-1 (the JSON roster from Spike Q-LM-1 is the canonical search index).
- Q-LANG-1 (search must match both English `name_en` today and any localised `name` once additional languages are added).
- Q-CUR-1 (residual: does the search index include Transportation Hubs?).

**Next Steps:**

- CPO — encode "local-only search" into PRD R5 acceptance criteria — Stage 1 Week 2 — Owner: Marcus Tran-Yoshida.
- Android Lead — build a simple in-memory index (substring match + diacritic folding) — Stage 5 — Owner: Kofi Asante-Mensah.

**Cross-References:**

- Research Report: Finding 5
- Pipeline Stage: Stage 1 PRD

---

### Q-HISTORY-1: History storage scope

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether landmark and wallpaper history is stored locally only, or syncs to a backend.

**Answer:** Party A agrees with **Option A** — local-only via DataStore. Party A explicitly cites budget constraints precluding any backend buildout at this time.

**Implementation Impact:**

- **No backend, no account system, no PII flows at v1.0.**
- DataStore (or Room) holds the last 200 history entries — combined landmark history + saved-wallpaper history.
- SRD privacy posture is dramatically simplified — no GDPR data-subject-access pipeline required at v1.0.
- Stage 10 release readiness gains a clean privacy-policy section: "no user data leaves your device, with the exception of Mapbox telemetry (opt-out available — see Q-TEL-1)."
- v2.0 may revisit if Party A funds a backend later.

**Related Decisions:**

- Q-LOC-1 (no location data → no location-history concern).
- Q-TEL-1 (the only data leaving the device is Mapbox telemetry, disclosed and opt-out-able).
- Q-MONETIZE-1 (no purchase data → no PII).

**Next Steps:**

- CSO — encode "local-only history" into Stage 1 SRD privacy posture — Stage 1 — Owner: Dr. Sarah Chen.
- CLO — draft a privacy-policy stub reflecting the zero-PII baseline — Stage 1 — Owner: Dr. Svensson-Park.

**Cross-References:**

- Research Report: Finding 8b
- Pipeline Stage: Stage 1 SRD

---

### Q-TIME-1: Time-of-day → light-preset boundaries

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether `lightPreset` boundaries use a fixed table, astronomically-computed sunrise/sunset, or a configurable setting.

**Answer:** Party A agrees with **Option A** — fixed-table boundaries (05–07 dawn / 07–18 day / 18–20 dusk / 20–05 night).

**Implementation Impact:**

- No additional dependencies (no sunrise/sunset library).
- **No location permission required** for time-of-day logic — fully consistent with Q-LOC-1.
- Implementation: a single `Clock`-driven `LightPresetSelector` reading device-local time only.
- Predictable, debuggable behaviour at every latitude.

**Related Decisions:**

- Q-LOC-1 (Option A here removes the only reason to ever request coarse location for sun-position).

**Next Steps:**

- CPO — encode the fixed boundary table into PRD R1 — Stage 1 Week 2 — Owner: Marcus Tran-Yoshida.
- Android Lead — implement `LightPresetSelector` — Stage 5 — Owner: Kofi Asante-Mensah.

**Cross-References:**

- Research Report: Finding 1, Appendix C
- Pipeline Stage: Stage 1 PRD

---

### Q-LOC-1: Location permission usage

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether v1.0 requests any location permission ("Near me", astronomical sun-time, automatic city detection).

**Answer:** Party A agrees with **Option A** — **no location permission at v1.0.** Party A additionally states a preference: random landmark selection should, as far as possible, present **novel** landmarks to the user, in service of retention.

**Implementation Impact:**

- Zero location permissions in `AndroidManifest.xml` — no `ACCESS_COARSE_LOCATION`, no `ACCESS_FINE_LOCATION`.
- GDPR / privacy-policy "location data" category eliminated entirely — privacy policy is materially simpler.
- **Novelty algorithm requirement (new):** the Q-RANDOM-1 random FAB implements a **no-repeat sliding window** — a rolling history of the last N served landmarks (recommended default `N = 50` out of 300) so the same landmark is not surfaced twice within a 50-tap window. Once the window is exhausted (or after ~50 distinct random taps), the window resets.
- No "your city" hero shot on first launch — onboarding (Q-ONBOARD-1) asks the user to pick a hero landmark from a curated starter selection instead.

**Related Decisions:**

- Q-RANDOM-1 (the novelty algorithm specification attaches here).
- Q-TIME-1 (no astronomical time-of-day, so no location dependency).
- Q-HISTORY-1 (the no-repeat window is an ephemeral structure separate from the user-facing 200-entry history, but lives in the same DataStore namespace).
- Q-ONBOARD-1 (onboarding hero-tile picker replaces any "auto-detect city" flow).

**Next Steps:**

- CPO — incorporate "no-repeat sliding window, default `N = 50`" into PRD R5.random acceptance criteria — Stage 1 Week 2 — Owner: Marcus Tran-Yoshida.
- CSO — confirm no location-permission line items appear in Stage 1 SRD — Stage 1 — Owner: Dr. Sarah Chen.
- Android Lead — implement the sliding-window randomiser — Stage 5 — Owner: Kofi Asante-Mensah.

**Cross-References:**

- Research Report: Finding 8b
- Pipeline Stage: Stage 1 SRD

---

### Q-TEL-1: Mapbox telemetry handling

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** How to handle Mapbox SDK default telemetry collection and the corresponding disclosure / opt-out obligations.

**Answer:** Party A agrees with **Option A** — disclose Mapbox telemetry in the privacy policy and provide an opt-out toggle in Settings (default: on, matching Mapbox's default). Party A and the CEO both confirm full respect for local laws and Mapbox's official requirements.

**Implementation Impact:**

- Settings screen ships with a "Mapbox Telemetry" toggle — default: on — with a one-line explanation and a link to Mapbox's privacy policy.
- Toggle wires to Mapbox's documented telemetry-disable API on change.
- Privacy policy must name Mapbox as a third-party data processor (CLO drafts; Party A signs the policy).
- Stage 10 release-readiness gate verifies both the toggle behaviour and the policy disclosure.

**Related Decisions:**

- Q-ATTRIB-1 (paired Mapbox-ToS compliance item).
- Q-HISTORY-1 (Mapbox telemetry is the only data leaving the device).

**Next Steps:**

- CSO — encode telemetry-toggle behaviour into Stage 1 SRD — Stage 1 — Owner: Dr. Sarah Chen.
- CLO — draft the Mapbox-telemetry disclosure paragraph for Party A's privacy policy — Stage 1 — Owner: Dr. Svensson-Park.
- CDO — design the Settings toggle row — Stage 2 IDS — Owner: Yuki Tanaka-Chen.

**Cross-References:**

- Research Report: Finding 8a, 8b
- Pipeline Stage: Stage 1 SRD → Stage 10 release readiness

---

### Q-ATTRIB-1: Mapbox + OSM attribution placement

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** How to satisfy Mapbox's persistent-attribution ToS requirement against the R5 "flat minimalist immersive" brief.

**Answer:** Party A agrees with **Option A** — persistent, low-prominence attribution chip at the bottom edge, never hidden. Party A and the CEO both confirm full respect for Mapbox's official requirements.

**Implementation Impact:**

- IDS adds a permanent attribution chip — Mapbox logo + "© Mapbox · © OpenStreetMap" text — bottom edge, reduced opacity (target ~60% over the map). Tap opens the attribution detail sheet.
- Attribution remains visible in **every** screen that shows map content (including the capture preview and the wallpaper-set preview) and is **not** baked into the wallpaper export image itself.
- CLO confirms chip wording and behaviour against Mapbox's current ToS as part of Stage 10 release readiness.

**Related Decisions:**

- Q-TEL-1 (paired Mapbox-ToS compliance gate).
- Q-WP-2 (attribution is hidden only in the captured wallpaper, not in the in-app preview).

**Next Steps:**

- CDO — design the attribution chip (size, opacity, font, tap behaviour) — Stage 2 IDS — Owner: Yuki Tanaka-Chen.
- CLO — verify chip against current Mapbox ToS wording — Stage 10 — Owner: Dr. Svensson-Park.
- Android Lead — implement chip + detail sheet — Stage 5 — Owner: Kofi Asante-Mensah.

**Cross-References:**

- Research Report: Finding 8a
- Pipeline Stage: Stage 2 IDS → Stage 10 release readiness

---

### Q-TOKEN-1: Mapbox Access Token issuance & rotation policy

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Token issuance scope, URL restrictions, and rotation cadence.

**Answer:** Party A confirms the temporary token issued in Q-LM-1 (token value not recorded in this document — see Q-LM-1's redaction note and security incident) is sufficient for all exploratory research and project development. Party A's technical personnel will issue and substitute the production "Release Access Token" once project development is complete; both tokens are transmitted exclusively through Party A's out-of-band secret-handling channel and are never embedded in any document, ticket, commit, or workspace artifact.

**Implementation Impact:**

- All Stage 1 → Stage 9 development uses Party A's supplied temporary dev token.
- **Token storage protocol (CSO):**
  - The token is **never** committed to source control in plaintext.
  - Stored in `local.properties` (developer machine) and injected through Gradle into `BuildConfig.MAPBOX_ACCESS_TOKEN`.
  - `local.properties` is in `.gitignore`. Commit hooks must reject any plaintext `pk.…` string.
  - Same protocol applies to the Mapbox SDK Downloads token (`MAPBOX_DOWNLOADS_TOKEN`).
- **Token-rotation procedure:** at the project-development-to-release boundary, the dev token is replaced one-for-one with Party A's production token (build-config-only change; zero source-code change).
- Token-rotation runbook authored at Stage 5 and verified at Stage 10 release readiness.
- Post-release quarterly rotation remains the recommendation for Party A to follow at Stage 11 Live Ops (subject to Party A's own security policy).

**Related Decisions:**

- Q-LM-1 (token provision unblocks the landmark-roster spike).
- Q-MAU-1 (token sits on Party A's Mapbox account; billing flows to Party A).

**Next Steps:**

- CSO — author the token-handling runbook (storage, injection, rotation, leak-detection) — Stage 1 — Owner: Dr. Sarah Chen.
- Android Lead — wire `local.properties` → `BuildConfig` → SDK init at Stage 5 build configuration — Stage 5 — Owner: Kofi Asante-Mensah.
- Party A — provide the production-scoped Release Access Token immediately before Stage 10 release readiness — Stage 9 or Stage 10 — Owner: Party A's technical personnel.

**Cross-References:**

- Research Report: Finding 8b
- Pipeline Stage: Stage 1 SRD → Stage 5 build config → Stage 10 release readiness

---

### Q-MAU-1: Mapbox MAU billing — who pays?

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether Party A pays Mapbox directly, or whether the contracted developer (our company) holds the Mapbox account and invoices Party A.

**Answer:** Party A will assume full responsibility for all Mapbox-related costs.

**Implementation Impact:**

- The Mapbox account, all tokens, and the entire billing relationship sit with Party A (matches Q-TOKEN-1).
- **Our company carries zero Mapbox-billing exposure** — no Mapbox accounts to provision, no reconciliation work, no scaling-cost surprise.
- SOW exhibit must contain:
  - A clear "Party A pays Mapbox directly; no pass-through" clause.
  - An indemnification line covering Mapbox-billing-related claims against our company.
- Stage 10 release-readiness checklist will include a "Party A has confirmed token quota suits projected launch MAU" sign-off line.

**Related Decisions:**

- Q-TOKEN-1 (the token is on Party A's account).
- Q-SEARCH-1 (local-only search → zero Geocoding-API billing exposure).
- Q-OFFLINE-1 (online-required → no offline tile-pack billing exposure).

**Next Steps:**

- CLO — draft SOW exhibit's "Party A pays Mapbox directly" + indemnification clause — Stage 1 SOW — Owner: Dr. Svensson-Park.
- CEO — sign the SOW on our company's behalf — Stage 1 — Owner: CEO.

**Cross-References:**

- Research Report: Finding 8a
- Pipeline Stage: Stage 1 SOW

---

### Q-LANG-1: Localization scope at v1.0

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** What languages to support at v1.0.

**Answer:** **Hybrid — English-only at v1.0 with a binding i18n-architecture constraint.** Party A permits English-only support at v1.0 **but** requires that the delivered app provides full i18n architectural support. **Hardcoded user-facing strings in the codebase are strictly prohibited.** Party A expects future updates to extend the `strings.xml` translation set to additional languages without code changes.

**Implementation Impact:**

- v1.0 ships with `values/strings.xml` (English) only.
- **Zero tolerance for hardcoded user-facing strings** in Kotlin / Compose / XML. All user-visible text must resolve through `stringResource(R.string.<key>)` or its equivalents.
- **Build-failing lint enforcement:**
  - `lint.xml` enables `HardcodedText` at `severity = error`.
  - CI fails the build on any new hardcoded-string introduction.
  - The `@Preview` annotation may use literal strings only inside preview-scope code paths clearly marked as such.
- Plurals use Android `plurals` resources. Date / number / currency formats use Android's `Locale`-aware formatters (`NumberFormat`, `DateTimeFormatter` with the active `Locale`).
- Resource file structure assumes future translations drop into `values-zh-rCN/`, `values-fr/`, `values-ja/`, `values-ko/`, … without touching code.
- Stage 1 PRD documents the i18n constraint as non-functional requirement **NFR-LOC-01**.
- Stage 6 architecture review verifies the constraint; Stage 8 integrity verification fails the gate on any `HardcodedText` lint regression.
- CTO-L (Dr. Amara Osei-Mensah) does **not** run a Stage 9 translation cycle for v1.0; the Stage 9 process activates at v1.1 once Party A funds translation work.

**Related Decisions:**

- Q-SEARCH-1 (search must handle both `name_en` today and `name` (local) tomorrow without code changes).
- Q-VP-1 (the 300-landmark JSON carries both `name_en` and `name` fields so future translations swap without re-curating).
- Q-ONBOARD-1 (all onboarding strings i18n-extracted from day one).

**Next Steps:**

- CPO — write NFR-LOC-01 ("full i18n architecture; no hardcoded strings") into Stage 1 PRD — Stage 1 Week 2 — Owner: Marcus Tran-Yoshida.
- CTO — enable `HardcodedText` as a build-failing lint in the Stage 4 Gradle baseline — Stage 4 — Owner: Dr. Kenji Nakamura.
- CTO-L — author the Stage 9 future-translation entry runbook (no v1.0 translation work) — Stage 1 — Owner: Dr. Amara Osei-Mensah.
- Stage 6 review panel — add "i18n architecture conformance" as a fixed agenda item — Stage 6 — Owner: Software Architect (Rafael Okonkwo).

**Cross-References:**

- Research Report: Out of Scope (Stage 0)
- Pipeline Stage: Stage 1 PRD (NFR) → Stage 4 Gradle (lint) → Stage 6 review → Stage 9 (v1.1+)

---

### Q-OFFLINE-1: Offline-mode requirement at v1.0

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether v1.0 must function offline.

**Answer:** Party A agrees with **Option A** — online-required at v1.0 with a graceful "no connection" state. Mapbox's default tile cache provides brief offline tolerance.

**Implementation Impact:**

- **No Mapbox Offline Maps SDK billing line at v1.0.**
- IDS adds a "No connection" state — empty-state illustration + retry CTA. Existing cached tiles continue to render the active landmark.
- SRD non-functional requirement: the app must detect connectivity loss within **5 seconds** and present the empty-state UI; resumption is automatic on connectivity restore.
- No offline tile-pack management UI required at v1.0.

**Related Decisions:**

- Q-MAU-1 (no extra Mapbox billing line).
- Q-SEARCH-1 (local JSON roster already supports browsing/search even when the map cannot fetch tiles).

**Next Steps:**

- CDO — design the "No connection" state — Stage 2 IDS — Owner: Yuki Tanaka-Chen.
- CSO + CTO — encode the 5-second detection requirement into Stage 1 SRD — Stage 1 — Owners: Dr. Sarah Chen + Dr. Kenji Nakamura.
- Android Lead — implement connectivity observer + cached-tile presentation — Stage 5 — Owner: Kofi Asante-Mensah.

**Cross-References:**

- Research Report: Finding 9, Finding 8a
- Pipeline Stage: Stage 1 SRD → Stage 3 ADR

---

### Q-AIRPORT-1: Indoor / airport / train-station experiences

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether Mapbox's 200+ indoor airport experiences and 150+ custom European train stations are in scope for the landmark panel.

**Answer:** **In scope, as a distinct top-level category.** Party A confirms (v1.1) these elements can enhance the user experience and wishes them included under a dedicated "Transportation Hubs" category. Party A further confirms (v1.2) that this category is **distinct from and additional to** the 300 country landmarks — see Q-CUR-1 for the full two-category panel structure.

**Implementation Impact:**

- The landmark panel exposes a top-level category — **"Transportation Landmarks"** (final naming reconciled with Q-CUR-1) — alongside the Country Landmarks category.
- Sub-grouping within Transportation Landmarks:
  - **Airports** — Mapbox's indoor airport experiences (~200 candidates).
  - **Train Stations** — Mapbox's custom European stations (~150 candidates).
  - Additional transport modes (ports, bus terminals, etc.) may be added in future as Mapbox publishes them.
- Each Transportation Landmark entry requires a Q-VP-1-quality hand-curated viewing-parameter set — preserving the studio quality bar across both categories.
- The Q-VP-1 schema is extended with a `cameraMode: outdoor | indoor` discriminator — indoor scenes need a different camera setup (style-toggled via `showRoadLabels=false` + indoor mode).
- **v1.0 Transportation Landmarks count is pending CDO + CPO + Party A confirmation in Stage 1 Week 1** — see Q-CUR-1 follow-up action item. CPO's working assumption for scoping purposes is ~50, but Party A holds final authority.

**Related Decisions:**

- Q-CUR-1 (two-category panel structure; Transportation Landmarks count).
- Q-VP-1 (schema extension for indoor camera mode; expanded curation budget).
- Q-FACADE-1 (Premium Detail badge applies to Transportation Landmarks in the 8 advanced-facade cities — e.g. Tokyo Station, Berlin Hauptbahnhof, JFK / SFO interiors).
- Q-RANDOM-1 (random pool composition draws from both categories).

**Next Steps:**

- CPO — confirm the v1.0 Transportation Landmarks count with Party A — **Stage 1 Week 1** — Owner: Marcus Tran-Yoshida (joint action with Q-CUR-1 follow-up).
- CDO — design the Transportation Landmarks category tile and sub-grouping — Stage 2 IDS — Owner: Yuki Tanaka-Chen.
- Android Lead — extend the Q-VP-1 schema with `cameraMode` discriminator — Stage 5 — Owner: Kofi Asante-Mensah.

**Cross-References:**

- Research Report: Finding 2
- Pipeline Stage: Stage 1 PRD → Stage 2 IDS

---

### Q-FACADE-1: Special treatment for the 8 advanced-facade cities

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** Whether to flag the 8 cities with detailed `show3dFacades` (Munich, Berlin, Stuttgart, San Francisco, NYC, Las Vegas, Helsinki, Tokyo) with special UI treatment.

**Answer:** Party A agrees with **Option A** — these 8 cities will be the app's **featured destinations**, prioritized for display to users. Landmarks within them carry a "Premium Detail" tag.

**Implementation Impact:**

- The landmark panel pins these 8 cities at the top of the country-grouped browser — a **"Featured" section** sits above the country list.
- Each landmark in these cities carries a small **"Premium Detail" badge** in tile and detail views.
- The Random FAB may apply a small selection weight (~2×) to landmarks from these 8 cities when picking from the 300 hero set — CDO confirms the exact weight at IDS time.
- `show3dFacades = true` is set automatically when the active landmark resolves to one of these 8 cities; otherwise default Mapbox Standard rendering applies.
- The Stage 1 PRD enumerates the 8 cities by name and ties them to the "Featured" panel section.

**Related Decisions:**

- Q-VP-1 (the 300 hero set is expected to over-represent these 8 cities — Party A's stated quality preference aligns).
- Q-RANDOM-1 + Q-LOC-1 (novelty algorithm and Featured weighting must compose cleanly — Android Lead implements the joint policy).
- Q-AIRPORT-1 (Transportation Hubs in these cities — e.g. Tokyo Station — may double-qualify for the Premium Detail badge).

**Next Steps:**

- CPO — enumerate the 8 cities in PRD R5.panel.featured — Stage 1 Week 2 — Owner: Marcus Tran-Yoshida.
- CDO — design the Premium Detail badge + Featured section — Stage 2 IDS — Owner: Yuki Tanaka-Chen.
- Android Lead — wire `show3dFacades` toggle to active-landmark city — Stage 5 — Owner: Kofi Asante-Mensah.

**Cross-References:**

- Research Report: Finding 2
- Pipeline Stage: Stage 1 PRD → Stage 2 IDS

---

### Q-ONBOARD-1: Onboarding tutorial scope

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** What the onboarding tutorial covers and how it is structured.

**Answer:** Party A agrees with **Option A** — 3-screen onboarding (Welcome / Permissions explanation / Pick a hero landmark to start) in a separate `OnboardingActivity`. Skippable. Shown once; persisted via DataStore.

**Implementation Impact:**

- Separate `OnboardingActivity` (this is the R5 carve-out from the single-Activity rule).
- Three screens:
  1. **Welcome** — value proposition + sample hero shot + "Next" CTA.
  2. **Permissions explanation** — given Q-LOC-1 (no location) and Q-HISTORY-1 (no PII), this screen is short — it explains only the wallpaper-write capability (no system permission is required for the wallpaper API itself on Android 13+, so this slide may be merged with Welcome or repurposed; CDO decides at IDS time).
  3. **Pick a hero landmark** — surfaces 6–9 hero tiles from the 300 set so the user immediately has a primary landmark.
- DataStore key `onboarding_completed = true` is set on completion; subsequent launches skip directly to the main Activity.
- A "Skip" affordance is present on every screen; skipping still sets `onboarding_completed = true`.

**Related Decisions:**

- Q-LOC-1 (no location-permission slide needed).
- Q-VP-1 (the 6–9 starter hero tiles must be the most recognisable of the 300 set — CDO and CPO co-curate).
- Q-LANG-1 (all onboarding strings are i18n-extracted from day one).

**Next Steps:**

- CPO — write onboarding scope and acceptance criteria into the PRD — Stage 1 Week 2 — Owner: Marcus Tran-Yoshida.
- CDO — design the 3 screens and resolve the "Permissions slide" repurposing — Stage 2 IDS — Owner: Yuki Tanaka-Chen.
- Android Lead — implement `OnboardingActivity` with skip + persistence — Stage 5 — Owner: Kofi Asante-Mensah.

**Cross-References:**

- Research Report: Finding 5
- Pipeline Stage: Stage 1 PRD → Stage 2 IDS

---

### Q-MONETIZE-1: Monetization model at v1.0

**Status:** ✅ **RESOLVED**
**Date Resolved:** 2026-05-28
**Resolved By:** Party A

**Question:** What monetization model applies at v1.0.

**Answer:** Party A approves **Option A** — **Free, no IAP at v1.0.** Party A states monetization strategy is not within scope at this stage. Party A's business team will evaluate the delivered app and determine subsequent commercial steps separately.

**Implementation Impact:**

- No Play Billing integration at v1.0.
- No paywall surfaces in the PRD; no subscription / one-time-purchase product configuration in the Play Console.
- No advertising SDK integration.
- Store listing reads "Free, no in-app purchases."
- Privacy policy gains a clean baseline — no purchase data, no ad attribution, no SDK data-sharing related to monetization.
- Stage 10 release-readiness checklist drops all IAP and ads verification items.
- Future monetization (post-v1.0) is treated as a Party-A-business-team-led product decision. Any new pipeline iteration following v1.0 will re-enter at Stage 0 / Stage 1 for monetization-scope authorship.

**Related Decisions:**

- Q-LANG-1 (no in-app purchase strings to translate).
- Q-HISTORY-1 (no purchase history → no PII).

**Next Steps:**

- CPO — encode "free, no IAP, no ads at v1.0" into PRD scope — Stage 1 Week 1 — Owner: Marcus Tran-Yoshida.
- CLO — encode the absence of monetization into the SOW exhibit — Stage 1 SOW — Owner: Dr. Svensson-Park.
- Stage 10 release-readiness checklist owner — drop IAP/ads items for v1.0 — Stage 10 — Owner: Test Lead (Priscilla Oduya).

**Cross-References:**

- Research Report: Out of Scope (Stage 0)
- Pipeline Stage: Stage 1 PRD → Stage 1 SOW → Stage 10 release readiness

---

## Pending Questions

> _No questions pending stakeholder input — all 22 questions resolved by Party A across the v1.1 (initial 21) and v1.2 (Q-CUR-1 follow-up) responses on 2026-05-28. Outstanding implementation follow-ups are tracked in the Action Items table below._

---

## Deferred Questions

> _No questions deferred yet. Questions move to "Deferred" only when a stakeholder explicitly determines they cannot be answered until a later pipeline stage and provides the revisit trigger._

---

## Question Summary

| #            | Question Title                               | Status      | Priority | Owner                        | Deadline                  | Blocks                            |
| ------------ | -------------------------------------------- | ----------- | -------- | ---------------------------- | ------------------------- | --------------------------------- |
| Q-LM-1       | Authoritative landmark roster extraction     | ✅ Resolved | High     | Party A + Android Lead       | Stage 1 Week 1            | PRD landmark panel                |
| Q-CUR-1      | Curation policy for landmark panel           | ✅ Resolved | High     | Party A + CPO                | Stage 1 Week 1            | PRD panel scope; IDS              |
| Q-VP-1       | Optimal viewing parameters curation          | ✅ Resolved | High     | Party A + CDO + Android Lead | Stage 2 prototype         | R3 acceptance criteria            |
| Q-MIN-1      | `minSdk` floor (Android 13 vs lower)         | ✅ Resolved | High     | Party A + CTO + CIO          | Stage 1 Week 1            | Filter pipeline; Stage 3 ADR      |
| Q-FILTER-1   | Filter library scope                         | ✅ Resolved | Medium   | Party A + CDO                | Stage 2 prototype         | Stage 5 shader implementation     |
| Q-WP-1       | Wallpaper target — home / lock / both        | ✅ Resolved | Medium   | Party A + CDO                | Stage 2 IDS               | Save flow design                  |
| Q-WP-2       | Wallpaper aspect-ratio handling              | ✅ Resolved | Medium   | CDO + CTO + Android Lead     | Stage 1 SRD               | Capture implementation            |
| Q-RANDOM-1   | Random pool scope                            | ✅ Resolved | Medium   | Party A + CPO                | Stage 1 PRD               | R5 random switcher                |
| Q-SEARCH-1   | Search data source                           | ✅ Resolved | Medium   | CTO + Android Lead           | Stage 1 PRD               | R5 search feature                 |
| Q-HISTORY-1  | History storage scope                        | ✅ Resolved | Medium   | Party A + CSO + CLO          | Stage 1 SRD               | Privacy posture                   |
| Q-TIME-1     | Time-of-day → light-preset boundaries        | ✅ Resolved | Low      | Party A + CPO + CDO          | Stage 1 PRD               | Stage 5 implementation            |
| Q-LOC-1      | Location permission usage                    | ✅ Resolved | Medium   | Party A + CSO + CLO          | Stage 1 SRD               | Permission posture; privacy       |
| Q-TEL-1      | Mapbox telemetry handling                    | ✅ Resolved | High     | CSO + CLO + Party A          | Stage 1 SRD               | Privacy policy                    |
| Q-ATTRIB-1   | Mapbox + OSM attribution placement           | ✅ Resolved | High     | CDO + CLO + Party A          | Stage 2 IDS               | ToS compliance; release readiness |
| Q-TOKEN-1    | Mapbox Access Token issuance & rotation      | ✅ Resolved | High     | Party A + CSO                | Stage 1 W1 / Stage 9–10   | SRD; Stage 5 build config         |
| Q-MAU-1      | Mapbox MAU billing — who pays                | ✅ Resolved | High     | Party A + CLO + CEO          | Stage 1 SOW               | Commercial terms                  |
| Q-LANG-1     | Localization scope at v1.0                   | ✅ Resolved | Medium   | Party A + CPO + CTO-L        | Stage 1 PRD               | Stage 9 entry                     |
| Q-OFFLINE-1  | Offline-mode requirement                     | ✅ Resolved | Medium   | Party A + CTO + Android Lead | Stage 1 SRD               | Stage 3 architecture              |
| Q-AIRPORT-1  | Airport / train-station inclusion            | ✅ Resolved | Low      | Party A + CPO                | Stage 1 PRD               | Panel scope                       |
| Q-FACADE-1   | 8 advanced-facade cities — special treatment | ✅ Resolved | Low      | CDO + CPO                    | Stage 1 PRD / Stage 2 IDS | Panel premium tier                |
| Q-ONBOARD-1  | Onboarding tutorial scope                    | ✅ Resolved | Medium   | Party A + CDO + CPO          | Stage 2 IDS               | Onboarding implementation         |
| Q-MONETIZE-1 | Monetization model                           | ✅ Resolved | High     | Party A + CPO + CLO          | Stage 1 Week 1            | Whole PRD; SOW; store submission  |

> **Resolution summary:** **All 22 questions resolved** by Party A on 2026-05-28 (21 in the v1.1 response, Q-CUR-1 in the v1.2 follow-up). Stage 1 PRD, SRD, and SOW authorship are unblocked. Outstanding implementation follow-ups — most notably the v1.0 Transportation Landmarks count (Q-CUR-1) and the temporary token rotation (Q-LM-1 security incident) — are tracked in the Action Items table below.

---

## Action Items

| Action                                                                                                                                                                                                                                                                                                                                                                                                    | Owner                                              | Deadline           | Status                                                                                                                                                                                                                                                                                                                                      | Related Question                  |
| --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------- | ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------- |
| Submit research report + this Q&A document to CEO and Party A for review                                                                                                                                                                                                                                                                                                                                  | Dr. Elias Vance                                    | 2026-05-28 EOD     | ✅ Completed (2026-05-28; Party A v1.1 + v1.2 received)                                                                                                                                                                                                                                                                                     | All                               |
| Issue dev-scoped Mapbox Access Token to engineering                                                                                                                                                                                                                                                                                                                                                       | Party A                                            | Stage 1 Week 1     | ✅ Completed (2026-05-28; supplied out-of-band)                                                                                                                                                                                                                                                                                             | Q-TOKEN-1, Q-LM-1                 |
| **🚨 Rotate temporary Mapbox token at Mapbox console** (defence-in-depth following v1.1 in-document embed → v1.2 redaction) and re-supply new token through Party A's secret-handling channel                                                                                                                                                                                                             | Party A's technical personnel                      | Stage 1 Week 1     | 🆕 Not Started                                                                                                                                                                                                                                                                                                                              | Q-LM-1 (security note), Q-TOKEN-1 |
| Author token-handling runbook (storage in `local.properties`, Gradle injection, `.gitignore`, plaintext-leak commit hooks, never-in-documents rule)                                                                                                                                                                                                                                                       | CSO + Android Lead                                 | Stage 1 Week 1     | 🆕 Not Started                                                                                                                                                                                                                                                                                                                              | Q-LM-1, Q-TOKEN-1                 |
| Confirm v1.0 Transportation Landmarks count with Party A (CPO working assumption: ~50; Party A holds final authority)                                                                                                                                                                                                                                                                                     | CPO (Marcus Tran-Yoshida) + Party A                | Stage 1 Week 1     | ✅ Completed (2026-05-28 v1.3; locked at 50)                                                                                                                                                                                                                                                                                                | Q-CUR-1, Q-AIRPORT-1, Q-VP-1      |
| Compile 50-entry Transportation Landmarks shortlist incrementally (4 batches: 15 + 15 + 15 + 5; Party A reviews between batches) — `transportation-landmarks/shortlist.md`                                                                                                                                                                                                                                | CDO (Yuki Tanaka-Chen) + CPO (Marcus Tran-Yoshida) | Stage 1 Weeks 1–4  | ✅ Completed (2026-05-28; Party A v1.7 approved final shortlist; all 4 batches consolidated and audit trail preserved at shortlist v1.4)                                                                                                                                                                                                    | Q-CUR-1, Q-AIRPORT-1, Q-VP-1      |
| Graduate approved 50-entry shortlist into `transportation-landmarks.json` DRAFT build asset per Party A's v1.7 instruction; strict Q-VP-1 schema; `mapboxIconId: null` pending Spike Q-LM-1                                                                                                                                                                                                               | CDO (Yuki Tanaka-Chen) + CPO (Marcus Tran-Yoshida) | 2026-05-28         | ✅ Completed (2026-05-28; JSON staged at `telescope/2026-05-28-mapaper-requirements-investigation/transportation-landmarks/transportation-landmarks.json`; 50 entries · 25 airports · 25 stations · 13 Featured · 31 countries; subsequently refined to a strict data-only resource per Party A's reorganisation instruction — see v1.8)    | Q-CUR-1, Q-VP-1, Q-AIRPORT-1      |
| Spike Q-LM-1 populates `mapboxIconId` in-place in `transportation-landmarks/transportation-landmarks.json`; `Candidate`/`Confirmed`/`Disproven` status tracking and the deferred candidate pool live in `transportation-landmarks/shortlist.md` (one-for-one replacement of any `Disproven` entry)                                                                                                        | Android Lead (Kofi Asante-Mensah)                  | Stage 1 Week 1 end | 🟢 Ready to Start (DRAFT JSON in place; token rotation parallel)                                                                                                                                                                                                                                                                            | Q-LM-1, Q-CUR-1                   |
| Spike Q-VP-1 replaces the provisional per-entry `zoom`/`pitch`/`bearing` values in `transportation-landmarks/transportation-landmarks.json` with hand-curated per-landmark triples                                                                                                                                                                                                                        | CDO (Yuki Tanaka-Chen) + Android Lead              | Stage 1 Weeks 2–4  | 🟢 Ready to Start (DRAFT JSON in place; runs in lockstep with 300 Country Landmarks viewing-parameter curation)                                                                                                                                                                                                                             | Q-VP-1, Q-CUR-1                   |
| Party A's **post-spike final approval** to promote `transportation-landmarks/transportation-landmarks.json` from DRAFT → PRODUCTION (lifecycle tracked in `transportation-landmarks/shortlist.md`; the data-only JSON carries no status field)                                                                                                                                                            | Party A + CPO + CDO                                | Stage 1 Week 4 end | 🆕 Not Started                                                                                                                                                                                                                                                                                                                              | Q-LM-1, Q-VP-1, Q-CUR-1           |
| Graduate the **300-entry Country Landmarks** roster into `country-landmarks/country-landmarks.json` DRAFT build asset at Party A's request; strict Q-VP-1 schema; provisional `zoom 17.0 / pitch 65.0 / bearing 0.0`; `mapboxIconId: null` pending Spike Q-LM-1                                                                                                                                           | CDO (Yuki Tanaka-Chen) + CPO (Marcus Tran-Yoshida) | 2026-05-29         | ✅ Completed (2026-05-29; JSON staged at `telescope/2026-05-28-mapaper-requirements-investigation/country-landmarks/country-landmarks.json`; 300 entries · 44 countries · 66 Featured across the 8 Q-FACADE-1 cities; strict data-only resource; companion `country-landmarks/shortlist.md` holds methodology + distribution + spike state) | Q-CUR-1, Q-VP-1, Q-FACADE-1       |
| Run Spike Q-LM-1 against the **300 Country Landmarks** roster — reconcile each candidate against Mapbox's runtime `landmark-icons` featureset and populate `mapboxIconId` in-place in `country-landmarks/country-landmarks.json`; `Candidate`/`Confirmed`/`Disproven` status tracking lives in `country-landmarks/shortlist.md` (the Transportation reconciliation is tracked as the dedicated row above) | Android Lead (Kofi Asante-Mensah)                  | Stage 1 Week 1 end | 🟢 Ready to Start (DRAFT JSON in place; token in hand; rotation parallel)                                                                                                                                                                                                                                                                   | Q-LM-1, Q-CUR-1                   |
| Confirm `minSdk = 33` decision with Party A                                                                                                                                                                                                                                                                                                                                                               | CPO (Marcus Tran-Yoshida) + CIO (Dr. Mehta)        | Stage 1 Week 1     | ✅ Completed (2026-05-28; Q-MIN-1 resolved)                                                                                                                                                                                                                                                                                                 | Q-MIN-1                           |
| Run Spike Q-VP-1 for the **300 Country Landmarks** — replace the provisional `zoom 17.0 / pitch 65.0 / bearing 0.0` defaults in `country-landmarks/country-landmarks.json` with hand-curated per-landmark triples (the Transportation-shortlist viewing-parameter curation is tracked as the dedicated row above; both run in lockstep)                                                                   | CDO (Yuki Tanaka-Chen) + Android Lead              | Stage 1 Weeks 2–4  | 🟢 Ready to Start (DRAFT JSON in place)                                                                                                                                                                                                                                                                                                     | Q-VP-1, Q-CUR-1                   |
| Party A's **post-spike final approval** to promote `country-landmarks/country-landmarks.json` from DRAFT → PRODUCTION (lifecycle tracked in `country-landmarks/shortlist.md`; the data-only JSON carries no status field)                                                                                                                                                                                 | Party A + CPO + CDO                                | Stage 1 Week 4 end | 🆕 Not Started                                                                                                                                                                                                                                                                                                                              | Q-LM-1, Q-VP-1, Q-CUR-1           |
| Enforce `HardcodedText = error` Android lint and CI fail-on-regression                                                                                                                                                                                                                                                                                                                                    | CTO (Dr. Kenji Nakamura)                           | Stage 4            | 🆕 Not Started                                                                                                                                                                                                                                                                                                                              | Q-LANG-1                          |
| Author PRD (incorporates all Party A decisions; two-category panel structure)                                                                                                                                                                                                                                                                                                                             | CPO (Marcus Tran-Yoshida)                          | Stage 1            | 🟢 Ready to Start                                                                                                                                                                                                                                                                                                                           | Multiple                          |
| Author SRD (`minSdk=33`, zero-location, local-only history, telemetry toggle, attribution chip, offline detection)                                                                                                                                                                                                                                                                                        | CSO (Dr. Sarah Chen)                               | Stage 1            | 🟢 Ready to Start                                                                                                                                                                                                                                                                                                                           | Multiple                          |
| Author Mapbox-attribution checklist + SOW exhibit (Party-A-pays + indemnification + no monetization)                                                                                                                                                                                                                                                                                                      | CLO (Dr. Svensson-Park)                            | Stage 1 SOW        | 🟢 Ready to Start                                                                                                                                                                                                                                                                                                                           | Q-ATTRIB-1, Q-MAU-1, Q-MONETIZE-1 |
| Author CTO-L runbook for future v1.1+ translation entry (no v1.0 translation work)                                                                                                                                                                                                                                                                                                                        | CTO-L (Dr. Amara Osei-Mensah)                      | Stage 1            | 🆕 Not Started                                                                                                                                                                                                                                                                                                                              | Q-LANG-1                          |
| Confirm monetization model with Party A                                                                                                                                                                                                                                                                                                                                                                   | Party A + CPO                                      | Stage 1 Week 1     | ✅ Completed (2026-05-28; Q-MONETIZE-1 resolved)                                                                                                                                                                                                                                                                                            | Q-MONETIZE-1                      |
| Confirm Mapbox MAU billing relationship                                                                                                                                                                                                                                                                                                                                                                   | Party A + CLO + CEO                                | Stage 1 SOW        | ✅ Completed (2026-05-28; Q-MAU-1 resolved)                                                                                                                                                                                                                                                                                                 | Q-MAU-1                           |
| Party A to provide production "Release Access Token" before Stage 10 (out-of-band; never embedded in documents)                                                                                                                                                                                                                                                                                           | Party A's technical personnel                      | Stage 9 / Stage 10 | 🆕 Not Started                                                                                                                                                                                                                                                                                                                              | Q-TOKEN-1                         |

---

## Version History

| Version | Date       | Author          | Changes                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| ------- | ---------- | --------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1.0     | 2026-05-28 | Dr. Elias Vance | Initial Q&A document created with 22 pending questions                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| 1.1     | 2026-05-28 | Dr. Elias Vance | Party A responses incorporated. Resolved 21 questions (Q-LM-1, Q-VP-1, Q-MIN-1, Q-FILTER-1, Q-WP-1, Q-WP-2, Q-RANDOM-1, Q-SEARCH-1, Q-HISTORY-1, Q-TIME-1, Q-LOC-1, Q-TEL-1, Q-ATTRIB-1, Q-TOKEN-1, Q-MAU-1, Q-LANG-1, Q-OFFLINE-1, Q-AIRPORT-1, Q-FACADE-1, Q-ONBOARD-1, Q-MONETIZE-1). Updated Q-CUR-1 with implication note from the Q-VP-1 / Q-SEARCH-1 / Q-AIRPORT-1 resolutions; one residual sub-question (300-cap inclusive vs. additional for Transportation Hubs) routed to CPO. Recorded temporary Mapbox Access Token verbatim under Q-LM-1 (subsequently redacted in v1.2; see security incident note below). Updated Action Items with completion status and new follow-ups.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| 1.2     | 2026-05-28 | Dr. Elias Vance | Two corrective changes per Party A's v1.2 feedback. **(1) Token redaction (security):** the temporary Mapbox Access Token embedded in Q-LM-1's answer in v1.1 was removed and replaced with an out-of-band reference; a security incident note was added recommending Party A rotate the token at the Mapbox console. Scope-confirmed: token was never committed to git (v1.1 edit was uncommitted) and the workspace is now clean of the secret. Disclosed: token text still resides in local Cursor agent-transcript JSONL files outside this document's modification scope. **(2) Q-CUR-1 resolved:** Party A confirms Transportation Landmarks are a distinct, new category additional to (not included in) the 300 country landmarks. Q-CUR-1 moved from Pending to Resolved; cascade updates to Q-VP-1 (expanded curation budget), Q-AIRPORT-1 (residual-question note removed), Question Summary table, Action Items (added Transportation Landmarks count action and token rotation action), and Document Structure counts (22 resolved / 0 pending).                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| 1.3     | 2026-05-28 | Dr. Elias Vance | Party A v1.3 follow-up incorporated. **Transportation Landmarks count locked at 50** (was TBD; CPO's working assumption confirmed). Q-CUR-1 and Q-VP-1 answers updated to reflect the locked count; combined curation budget now firm at ~30–60 hours across 300 + 50 = 350 hand-curated entries. **Incremental shortlist delivery initiated** per Party A's process recommendation — new living document `transportation-landmarks-shortlist.md` created in this investigation folder, holding the 4-batch plan (15 + 15 + 15 + 5), the selection criteria, the source-of-truth caveat, and Batch 1 (15 entries: 8 airports + 7 train stations). Action Items updated: count-confirmation row marked complete; new shortlist-compilation row added; Q-VP-1 spike row promoted from `🟡 Ready (pending count)` to `🟢 Ready to Start`. Random-pool sizing (Q-RANDOM-1 / Q-LOC-1) noted as 350 with sliding-window `N` recommended to rise from 50 to ~60.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| 1.4     | 2026-05-28 | Dr. Elias Vance | Party A v1.4 feedback incorporated. **Batch 1 approved** (all 15 entries). **Scope-conflation error in shortlist v1.0 rectified:** Party A correctly flagged that the per-country ceiling (8) applies only within the 50-entry Transportation shortlist and does NOT constrain a country's representation in the parallel 300-entry Country Landmarks set; the offending "Batches 2–3 will add 0 new German entries" framing has been retracted in shortlist v1.1. Q-CUR-1 Implementation Impact gained an explicit **Categorical Independence** note recording this clarification. **Batch 2 delivered** in shortlist v1.1: 15 new entries (8 airports NRT · ICN · HKG · SYD · DXB · CPT · GRU · FRA; 7 train stations Tokyo Station · Milano Centrale · Roma Termini · Madrid Atocha · Zürich HB · Amsterdam Centraal · Köln Hbf). Africa and Middle East now represented; Germany at 7/8 Transportation slots (FRA + Köln Hbf added on merit). Action Items updated: shortlist-compilation row now reads `Batch 1/4 approved; Batch 2/4 delivered; Batches 3–4 pending`.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| 1.5     | 2026-05-28 | Dr. Elias Vance | Party A v1.5 instruction incorporated. **Batch 2 approved** (all 15 entries, no substitutions). **Batch 3 delivered** in shortlist v1.2: 15 new entries with explicit architectural-diversity + continental-re-balance emphasis. Airports (7): YYZ Toronto · MEX Mexico City · PVG Shanghai Pudong (`coverage-uncertain — CN`) · DEL Delhi · DOH Doha · TLV Tel Aviv · JNB Johannesburg — no new European airports (re-balance executed). Train stations (8): Gare de Lyon (Beaux-Arts) · Wien Hbf · Budapest Keleti · Liège-Guillemins (Calatrava modernist) · Kyoto Station (Hiroshi Hara post-modern) · Shanghai Hongqiao (`coverage-uncertain — CN`) · Lisbon Rossio (Neo-Manueline) · Prague hlavní (Art Nouveau). Continental shares now: Europe 51.1% (was 57%) · Asia-Pacific 24.4% · Middle East 6.7% · LatAm 4.4% · Africa 4.4% · North America 8.9%. Distinct-country count 18 → 28. First Canadian, Mexican, Indian, Israeli, Austrian, Hungarian, Portuguese, Czech, Chinese, and Qatari entries. Action Items updated: shortlist-compilation row now reads `Batches 1+2/4 approved; Batch 3/4 delivered (45/50 staged); Batch 4 pending Batch 3 review + Spike Q-LM-1 reconciliation`.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| 1.6     | 2026-05-28 | Dr. Elias Vance | Party A v1.6 instruction incorporated. **Batch 3 approved** (all 15 entries, no substitutions). **Batch 4 (final tranche) delivered** in shortlist v1.3 — **Transportation Landmarks shortlist now complete at 50/50 entries.** Airports (2): SCL Santiago de Chile (Andes backdrop; 3rd LatAm) · IST Istanbul Airport (2018 flagship; Eurasian hinge; first Turkish entry). Train stations (3): Frankfurt Hauptbahnhof (Germany's final 8/8 slot on merit; pairs with FRA airport) · Grand Central Terminal NYC (first US station; addresses USA-station gap; flagged `coverage-uncertain — US`) · Stockholm Centralen (first Swedish entry; closes Scandinavia gap). **25/25 airport/station split achieved.** **All 8 Q-FACADE-1 Featured cities covered.** Final continental shares: Europe 52% · Asia-Pacific 22% · North America 10% · LatAm 6% · Middle East 6% · Africa 4%. Distinct-country count 28 → 31 (added Chile, Turkey, Sweden). Germany 8/8 ceiling reached. 3 entries hold `Mapbox-coverage-uncertain` flag (PVG · Hongqiao · Grand Central) awaiting Spike Q-LM-1 binary verification — deferred candidate pool pre-staged for one-for-one replacement of any disproven entries. Action Items updated: shortlist-compilation row now reads `🟢 Working-document phase complete — all 50/50 entries staged; pending Party A's final review + Spike Q-LM-1 reconciliation`. Shortlist document graduates from "active compilation" to **"complete pending spike reconciliation"** status.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| 1.7     | 2026-05-28 | Dr. Elias Vance | Party A v1.7 instruction incorporated. **Final 50-entry Transportation shortlist approved** by Party A (verbatim: "Having reviewed the current transportation list, Party A has approved your final batch of transportation entries"). **Build asset graduated:** new file `transportation-landmarks.json` (DRAFT) authored at `telescope/2026-05-28-mapaper-requirements-investigation/transportation-landmarks.json` per Party A's explicit instruction to "consolidate these list items and compile them into a single, complete file" that will serve as the data source for transportation landmarks. JSON contains 50 entries (25 airports + 25 train stations, 13 Featured, 31 distinct countries) in strict Q-VP-1 schema (14 named fields per entry: `id`, `name_en`, `name`, `type`, `country`, `city`, `lat`, `lng`, `zoom`, `pitch`, `bearing`, `cameraMode`, `featured`, `mapboxIconId`). Provisional `viewingParameterDefaults` set per type (airport: zoom=15.5/pitch=60/bearing=0; train_station: zoom=17.5/pitch=55/bearing=0); `mapboxIconId: null` for all entries pending Spike Q-LM-1; top-level `pendingSpike` metadata block lists the 3 `coverage-uncertain` entries (TA-019 PVG · TS-020 Hongqiao · TS-024 Grand Central), the 2 `form-uncertain` entries (TS-002 München Hbf · TS-004 Stuttgart Hbf), and the deferred candidate pool. Action Items restructured: shortlist-compilation row marked ✅ Completed; new dedicated JSON-graduation row added (✅ Completed today); generic Spike Q-LM-1 / Q-VP-1 rows narrowed to cover the 300 Country Landmarks only (the Transportation 50 are now tracked as separate, dedicated rows describing the in-place updates each spike makes to the JSON file); new Party-A post-spike sign-off row added to flip JSON `status` field from `DRAFT` → `PRODUCTION`. Sibling shortlist document updated to v1.4 with matching trailer + Milestone B reframing. Featured-count metric in the shortlist's Shortlist Complete summary table corrected from `11/50` to `13/50` (per-entry table ✓ marks were always the canonical source). |
| 1.8     | 2026-05-28 | Dr. Elias Vance | Party A reorganisation instruction incorporated. **(1) `transportation-landmarks.json` refined to a strict data-only resource** — all non-data content (generation provenance, status narrative, authority block, derived statistics, `viewingParameterDefaults`, the `spikeDependencies` / `pendingSpike` block, and per-entry `_iata` / `_uic` / `_batch` / `_status` / `_spikeFlags` annotations) removed; the file is now a bare JSON array of 50 objects carrying only the 14 locked Q-VP-1 fields (`id`, `name_en`, `name`, `type`, `country`, `city`, `lat`, `lng`, `zoom`, `pitch`, `bearing`, `cameraMode`, `featured`, `mapboxIconId`). All removed process/audit content remains preserved in `transportation-landmarks/shortlist.md` and in this Q&A document. **(2) Folder reorganised** for readability — the shortlist and the data file moved into a new `transportation-landmarks/` subfolder (shortlist renamed `transportation-landmarks-shortlist.md` → `shortlist.md`); a folder-level `README.md` index added; live cross-references and Action-Item paths updated. No question resolutions, decisions, owners, or deadlines changed.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| 1.9     | 2026-05-29 | Dr. Elias Vance | Party A's request for the **remaining landmark category** fulfilled. The **300-entry Country Landmarks** roster — the other half of the two-category panel locked by Q-CUR-1 / Q-VP-1 — was authored as a strict **data-only** build asset at `country-landmarks/country-landmarks.json`, mirroring the Transportation treatment: a bare JSON array of 300 objects carrying only the 14 locked Q-VP-1 fields, `mapboxIconId: null`, provisional `zoom 17.0 / pitch 65.0 / bearing 0.0` (the Finding 3 algorithmic floor). The roster was curated in a single pass drawing on `research-report.md` Finding 2 (country-coverage table + named examples) and Appendix B; distribution is 44 countries with **66 / 300 Featured** entries across the 8 Q-FACADE-1 cities (NYC 12 · Tokyo 10 · Berlin 9 · San Francisco 8 · Munich 8 · Helsinki 8 · Las Vegas 6 · Stuttgart 5). Companion working document `country-landmarks/shortlist.md` (v1.0) created holding the selection methodology, per-country & continental distribution, featured-city breakdown, the source-of-truth caveat (every entry a `Candidate` pending Spike Q-LM-1), and the spike-dependency plan. Top-level `README.md` index updated to register the new `country-landmarks/` deliverable. Action Items updated: new Country-Landmarks graduation row added (✅ Completed); the generic 300-Country-Landmarks Spike Q-LM-1 / Q-VP-1 rows narrowed to describe the in-place updates each spike makes to the new JSON; new Party-A post-spike DRAFT → PRODUCTION sign-off row added for Country Landmarks. No question resolutions, decisions, owners, or deadlines changed.                                                                                                                                                                                                                                                                                                                                                                                                                                                          |

---

**Template Version:** 1.0
**Last Updated:** 2026-05-29
**Maintained By:** Core Component 00 Laboratory
**Authority:** `AGENTS.md` § 6. Core Component 00

---

**END OF Q&A DOCUMENT**

---

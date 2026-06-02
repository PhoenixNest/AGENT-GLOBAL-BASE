# Landmarks Shortlist — MAPAPER v1.0

> **Document level:** Living deliverable for `../qa-document.md` Q-CUR-1 / Q-VP-1 / Q-LM-1 / Q-FACADE-1 / Q-AIRPORT-1 / Q-LANG-1 / Q-SEARCH-1
> **Investigation:** `2026-05-28-mapaper-requirements-investigation`
> **Last Updated:** 2026-05-29 (v1.0-merged — Country Landmarks shortlist and Transportation Landmarks shortlist consolidated into this single `landmarks/shortlist.md`; sibling `landmarks.json` (350 entries) co-located in the `landmarks/` folder. All curation-process state, spike dependencies, and audit trails preserved from both predecessor documents.)

---

## Purpose

This document is the **combined living shortlist of all 350 hand-curated landmarks** that will ship in MAPAPER v1.0 across two top-level panel categories:

- **Part I — Country Landmarks:** 300 entries (`CL-001` … `CL-300`) curated in a single pass from the Stage 0 research documentation, forming the first panel category.
- **Part II — Transportation Landmarks:** 50 entries — 25 airports (`TA-001` … `TA-025`) + 25 train stations (`TS-001` … `TS-025`) — compiled incrementally across four Party A-reviewed batches, forming the second panel category.

Both categories are consolidated into the unified `./landmarks.json` build asset (350 records, same 14-field Q-VP-1 schema throughout, Stage 5). All curation-process state, spike dependencies, deferred candidate pool, and audit trail for both categories live **here in this document** (and in `../qa-document.md`), never in the data file.

---

## Metadata

| Field                               | Value                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| ----------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Document ID**                     | `landmarks-shortlist`                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| **Investigation**                   | `2026-05-28-mapaper-requirements-investigation`                                                                                                                                                                                                                                                                                                                                                                                                                     |
| **Owners**                          | CDO (Yuki Tanaka-Chen) — selection lead (both categories) + Q-VP-1 viewing-parameter curation. CPO (Marcus Tran-Yoshida) — Party A liaison. Android Lead (Kofi Asante-Mensah) — Mapbox-roster verification (Spike Q-LM-1).                                                                                                                                                                                                                                          |
| **Country Landmarks Status**        | ⏳ **DRAFT** — full 300-entry candidate roster authored on 2026-05-29; awaiting Party A review. Consolidated into `./landmarks.json` (entries `CL-001`–`CL-300`). Two spikes remain to flip DRAFT → PRODUCTION: **Spike Q-LM-1** (Android Lead, Stage 1 Week 1 end) + **Spike Q-VP-1** (CDO + Android Lead, Stage 1 Weeks 2–4). **Party A approved CHN exclusion 2026-06-02; 8 CHN entries (CL-233–CL-240) replaced with HKG (3), MAC (2), TWN +3 (total TWN: 5).** |
| **Transportation Landmarks Status** | ✅ **Shortlist complete** — all 4 batches delivered and approved by Party A (2026-05-28). Consolidated into `./landmarks.json` (entries `TA-001`–`TA-025`, `TS-001`–`TS-025`). Two spikes remain to flip DRAFT → PRODUCTION: **Spike Q-LM-1** + **Spike Q-VP-1**.                                                                                                                                                                                                   |
| **Combined entry count**            | **350 / 350** (`CL-001`–`CL-300` + `TA-001`–`TA-025` + `TS-001`–`TS-025`)                                                                                                                                                                                                                                                                                                                                                                                           |
| **Country Landmarks target**        | **300 entries** — Party A approved the count (Q-CUR-1 / Q-VP-1, v1.2)                                                                                                                                                                                                                                                                                                                                                                                               |
| **Transportation Landmarks target** | **50 entries** — Party A approved 2026-05-28 v1.3                                                                                                                                                                                                                                                                                                                                                                                                                   |
| **Source-of-truth caveat**          | Every entry is a **`Candidate`** until verified against Mapbox's runtime `landmark-icons` featureset by Spike Q-LM-1. Mapbox does not publish a machine-readable public roster of which specific landmarks carry 3D/custom content.                                                                                                                                                                                                                                 |
| **Authority cross-refs**            | `../qa-document.md` Q-CUR-1, Q-VP-1, Q-LM-1, Q-FACADE-1, Q-AIRPORT-1, Q-LANG-1, Q-SEARCH-1                                                                                                                                                                                                                                                                                                                                                                          |
| **Graduation path**                 | Once Party A approves each roster and Spike Q-LM-1 confirms each entry exists in Mapbox's roster, `./landmarks.json` flips DRAFT → PRODUCTION (Q-VP-1 schema: `{ id, name_en, name, type, country, city, lat, lng, zoom, pitch, bearing, cameraMode, featured, mapboxIconId }`).                                                                                                                                                                                    |

---

## Authority Chain

- **Q-CUR-1 (resolved v1.2):** Two-category panel structure — Country Landmarks (Part I, 300 entries) + Transportation Landmarks (Part II, 50 entries).
- **Q-VP-1 (resolved v1.1):** Country Landmarks locked at 300 hand-curated landmarks at v1.0; Transportation Landmarks locked at 50. Every entry receives a hand-curated `{ lng, lat, zoom, pitch, bearing, cameraMode }` viewing-parameter row at studio quality.
- **Q-FACADE-1 (resolved v1.1):** Entries in the 8 advanced-facade cities (Munich, Berlin, Stuttgart, San Francisco, New York City, Las Vegas, Helsinki, Tokyo) receive the **Premium Detail** badge (`featured: true`) and are expected to be over-represented in the hero set.
- **Q-LM-1 (resolved v1.1):** Spike Q-LM-1 produces the authoritative Mapbox roster against which both shortlists must reconcile and from which `mapboxIconId` is populated.
- **Q-AIRPORT-1 (resolved v1.1):** Transportation Landmarks = Mapbox indoor airport experiences + Mapbox custom train stations + future transport modes.
- **Q-LANG-1 (resolved v1.1):** Each entry carries both `name_en` (English) and `name` (endonym / local-language label) for the bilingual panel.
- **Research report Finding 2:** Estimated country-grouped coverage + named worked examples — the primary source basis for the Country Landmarks roster.
- **Research report Finding 3 / Appendix B:** Viewing-parameter algorithmic floor used as the provisional default for every entry pending Q-VP-1. Country Landmarks: `zoom 17.0 / pitch 65° / bearing 0°`. Transportation airports: `zoom 15.5 / pitch 60° / bearing 0°`. Transportation train stations: `zoom 17.5 / pitch 55° / bearing 0°`.

---

## Scope Note — Categorical Independence

The two categories in this shortlist are **fully independent**:

- The Country Landmarks (Part I) per-country distribution governs only the 300-entry Country panel. It has **no effect on** and **is not constrained by** a country's representation in the 50-entry Transportation panel.
- The Transportation Landmarks (Part II) applies a **max-8-per-country ceiling** scoped exclusively to the 50-entry Transportation panel. A country reaching that ceiling has **no effect on** its Country Landmarks representation in Part I.

**Worked example (Germany).** Germany holds 30 Country Landmarks entries (Part I) while also reaching the Transportation 8/8 ceiling (Part II). The two sets are fully independent per Q-CUR-1.

---

# Part I — Country Landmarks (300 Entries)

## Selection Methodology

Applied jointly by CDO + CPO, drawing on the Stage 0 research documentation rather than a multi-batch incremental review:

1. **Research-grounded coverage.** Country weighting follows `../research-report.md` Finding 2 — the Mapbox `landmark-icons` coverage skews heavily toward North America, Western Europe, and developed East-Asian / Oceanian metros. The per-country counts below reproduce that skew.
2. **Named-example priority.** Landmarks explicitly named in Finding 2 and the Appendix B sample records (Eiffel Tower, Statue of Liberty, Buckingham Palace, Arc de Triomphe, Colosseum, Sagrada Família, Brandenburg Gate, …) are included first.
3. **Featured-city over-representation (Q-FACADE-1).** The 8 advanced-facade cities receive deep coverage and the Premium Detail badge — **66 of 300 entries (22%)** sit in these 8 cities.
4. **User recognition.** Globally famous or architecturally iconic landmarks recognisable to MAPAPER's map-enthusiast base.
5. **Distinct visual character.** Avoid near-duplicate framings within a city; spread across towers, religious architecture, civic monuments, bridges, palaces, and natural icons.
6. **Mapbox-coverage plausibility.** Prefer entries highly likely to be present in Mapbox's `landmark-icons` featureset; entries in regions Finding 2 flagged as sparser coverage (parts of Asia, South America, Africa) are kept deliberately conservative and are first in line for Spike Q-LM-1 scrutiny.
7. **Provisional viewing parameters.** Every entry uses the Finding 3 algorithmic floor (`zoom 17.0`, `pitch 65.0`, `bearing 0.0`, `cameraMode "outdoor"`) as a placeholder; Spike Q-VP-1 replaces these with hand-curated values.

---

## Distribution

### Continental Distribution

| Region             | Entries | Countries |
| ------------------ | ------- | --------- |
| North America      | 54      | 3         |
| Europe             | 160     | 19        |
| Asia & Middle East | 58      | 13        |
| Oceania            | 8       | 2         |
| South America      | 10      | 4         |
| Africa             | 10      | 4         |
| **Total**          | **300** | **45**    |

### Per-Country Distribution

| ISO-A3 | Country              | Region             | Entries |
| ------ | -------------------- | ------------------ | ------- |
| USA    | United States        | North America      | 40      |
| DEU    | Germany              | Europe             | 30      |
| ITA    | Italy                | Europe             | 20      |
| FRA    | France               | Europe             | 20      |
| JPN    | Japan                | Asia               | 18      |
| GBR    | United Kingdom       | Europe             | 18      |
| ESP    | Spain                | Europe             | 14      |
| CAN    | Canada               | North America      | 8       |
| FIN    | Finland              | Europe             | 8       |
| IND    | India                | Asia               | 7       |
| MEX    | Mexico               | North America      | 6       |
| AUT    | Austria              | Europe             | 6       |
| AUS    | Australia            | Oceania            | 6       |
| NLD    | Netherlands          | Europe             | 6       |
| CHE    | Switzerland          | Europe             | 5       |
| PRT    | Portugal             | Europe             | 5       |
| GRC    | Greece               | Europe             | 4       |
| EGY    | Egypt                | Africa             | 4       |
| CZE    | Czechia              | Europe             | 4       |
| BRA    | Brazil               | South America      | 4       |
| BEL    | Belgium              | Europe             | 4       |
| TUR    | Türkiye              | Asia / Middle East | 4       |
| SWE    | Sweden               | Europe             | 4       |
| KOR    | South Korea          | Asia               | 4       |
| SGP    | Singapore            | Asia               | 3       |
| THA    | Thailand             | Asia               | 3       |
| ARE    | United Arab Emirates | Middle East        | 3       |
| IRL    | Ireland              | Europe             | 3       |
| DNK    | Denmark              | Europe             | 3       |
| ARG    | Argentina            | South America      | 3       |
| ZAF    | South Africa         | Africa             | 3       |
| MAR    | Morocco              | Africa             | 2       |
| ISR    | Israel               | Middle East        | 2       |
| MYS    | Malaysia             | Asia               | 2       |
| NOR    | Norway               | Europe             | 2       |
| NZL    | New Zealand          | Oceania            | 2       |
| PER    | Peru                 | South America      | 2       |
| POL    | Poland               | Europe             | 2       |
| IDN    | Indonesia            | Asia               | 2       |
| HUN    | Hungary              | Europe             | 2       |
| HKG    | Hong Kong            | Asia               | 3       |
| MAC    | Macau                | Asia               | 2       |
| TWN    | Taiwan               | Asia               | 5       |
| CHL    | Chile                | South America      | 1       |
| KEN    | Kenya                | Africa             | 1       |

### Featured Cities (Q-FACADE-1 — Premium Detail badge, `featured: true`)

| City          | Country | Entries |
| ------------- | ------- | ------- |
| New York City | USA     | 12      |
| Tokyo         | JPN     | 10      |
| Berlin        | DEU     | 9       |
| San Francisco | USA     | 8       |
| Munich        | DEU     | 8       |
| Helsinki      | FIN     | 8       |
| Las Vegas     | USA     | 6       |
| Stuttgart     | DEU     | 5       |
| **Total**     | —       | **66**  |

---

## Spike Dependencies (DRAFT → PRODUCTION)

| Spike      | Owner              | Window              | Action on this roster                                                                                                                                                                                                                       |
| ---------- | ------------------ | ------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Q-LM-1** | Android Lead       | Stage 1, Week 1 end | Reconcile all 300 candidates against Mapbox's runtime `landmark-icons` featureset; flag any not present; populate `mapboxIconId`. Entries Mapbox cannot confirm are replaced from the same research-derived pool, keeping the count at 300. |
| **Q-VP-1** | CDO + Android Lead | Stage 1, Weeks 2–4  | Replace the provisional `zoom 17.0 / pitch 65.0 / bearing 0.0` defaults with hand-curated per-landmark viewing parameters.                                                                                                                  |

Both spikes update `./landmarks.json` **in-place** (entries `CL-001`–`CL-300`); the schema does not change.

---

# Part II — Transportation Landmarks (50 Entries)

## Selection Criteria

Applied jointly by CDO + CPO. Every entry below is selected against this rubric:

1. **Studio quality bar.** The landmark, when framed at its curated viewing parameters, must work as a compelling wallpaper.
2. **User recognition.** Globally famous or architecturally iconic — recognisable to MAPAPER's map-enthusiast user base.
3. **Featured-city alignment.** Entries in the 8 Q-FACADE-1 cities receive priority and the Premium Detail badge.
4. **Category split (CPO proposal — subject to Party A confirmation): 25 airports + 25 train stations.** Mapbox's coverage skews ~200 airports : ~150 train stations (≈ 57:43), but airports skew globally distributed while train stations skew European. A 25:25 split gives the panel two equally substantial sub-categories for Party A's stated category-browsing UX.
5. **Geographic diversity within this Transportation Landmarks shortlist.** Target ceiling: **max 8 entries per country** across this 50-entry shortlist — avoids any single country dominating the Transportation panel sub-category. **This ceiling applies only to this 50-entry shortlist and does NOT constrain a country's representation in the parallel 300-entry Country Landmarks set (Part I).**
6. **Distinct visual character.** Avoid 5 visually similar glass-and-steel airports or 5 19th-century train-shed exteriors.
7. **Mapbox-coverage plausibility.** Prefer entries that are highly likely to be present in Mapbox's `landmark-icons` featureset; flag uncertain entries for Spike Q-LM-1 reconciliation.

---

## Batch Plan (Incremental Delivery)

| Batch       | Target                              | Composition                                                                                                                                                                                               | Status                                                        | Trigger for Next                                       |
| ----------- | ----------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------- | ------------------------------------------------------ |
| **Batch 1** | 15 marquee entries                  | 8 airports + 7 train stations · 9 of 15 in Featured cities · DEU-heavy due to Featured-city overlap                                                                                                       | ✅ **Delivered 2026-05-28; Party A approved 2026-05-28 v1.4** | (delivered; see Batch 2)                               |
| **Batch 2** | 15 entries                          | 8 airports + 7 train stations · Asia-Pacific / Middle East / Africa / Latin America diversification · German Transportation candidates considered on merit (2 added; Germany now at 7/8 ceiling)          | ✅ **Delivered 2026-05-28; Party A approved 2026-05-28 v1.5** | (delivered; see Batch 3)                               |
| **Batch 3** | 15 entries                          | 7 airports + 8 train stations · architectural-diversity emphasis · continental re-balance (Europe 57% → 51%)                                                                                              | ✅ **Delivered 2026-05-28; Party A approved 2026-05-28 v1.6** | (delivered; see Batch 4)                               |
| **Batch 4** | 5 entries + reconciliation hand-off | 2 airports (SCL · IST) + 3 train stations (Frankfurt Hbf · Grand Central NYC · Stockholm Centralen); Spike Q-LM-1 reconciliation deferred (all 50 entries staged in `Candidate` status pending the spike) | ✅ **Delivered 2026-05-28 (v1.3)**                            | Spike Q-LM-1 (Android Lead) + Party A's final approval |
| **Total**   | **50**                              | —                                                                                                                                                                                                         | —                                                             | —                                                      |

> **Adjustment protocol.** At any batch checkpoint Party A may (a) request specific cities / countries / landmarks be added or removed, (b) approve or revise the 25/25 split, (c) raise or lower per-country ceilings. Earlier batches are **never re-opened** without an explicit revisit decision from Party A.

---

## Source-of-Truth Caveat (CSO + Android Lead)

> Mapbox does **not** publish a public, machine-readable list of which specific airports carry "indoor airport experiences" or which specific train stations carry "custom 3D content." The only authoritative source is Mapbox's runtime `landmark-icons` featureset, accessed via `StandardLandmarkIconsFeature` against a valid Mapbox token (per `../qa-document.md` Q-LM-1 / Spike Q-LM-1).
>
> Every entry in this shortlist is therefore a **Candidate** based on Mapbox's public coverage statements, blog and documentation references to specific named hubs, and CPO + CDO selection judgment against the rubric above.
>
> **Spike Q-LM-1 (Android Lead, Stage 1 Week 1 end) will run the extraction and reconcile this shortlist against the authoritative Mapbox roster.** Any Candidate Spike Q-LM-1 disproves will be replaced from the deferred candidate pool. Until then, status `Candidate` applies universally.

---

## Batch 1 — Marquee Entries (Delivered 2026-05-28)

### Batch 1 Composition

- **8 airports** — 5 in Featured cities (JFK · SFO · BER · MUC · LAS) + 1 Featured city (HEL) + 1 Featured city (HND) + 1 globally iconic non-Featured (SIN).
- **7 train stations** — 4 in Featured cities (Berlin Hbf · München Hbf · Helsinki Central · Stuttgart Hbf) + 3 architecturally iconic non-Featured (St Pancras · Antwerp Central · Gare du Nord).
- **9 of 15 entries (60%)** fall within the 8 Q-FACADE-1 Featured cities — Premium Detail badge applies.
- **Status:** every entry is `Candidate` pending Spike Q-LM-1 verification.

### Airports — Batch 1 (8 entries)

| #          | Name                                  | IATA | City          | Country (ISO-A3) | Featured? | Default `cameraMode` | Approx. Centroid (lat, lng) | Selection Rationale                                                                                                       | Status    |
| ---------- | ------------------------------------- | ---- | ------------- | ---------------- | --------- | -------------------- | --------------------------- | ------------------------------------------------------------------------------------------------------------------------- | --------- |
| **TA-001** | John F. Kennedy International Airport | JFK  | New York City | USA              | ✓         | outdoor              | 40.6413, -73.7781           | NYC Featured city; iconic TWA Flight Center landmark; primary US east-coast gateway. High recognition.                    | Candidate |
| **TA-002** | San Francisco International Airport   | SFO  | San Francisco | USA              | ✓         | outdoor              | 37.6213, -122.3790          | SF Featured city; award-recognised International Terminal architecture; visible from many SF cityscape framings.          | Candidate |
| **TA-003** | Tokyo Haneda Airport                  | HND  | Tokyo         | JPN              | ✓         | outdoor              | 35.5494, 139.7798           | Tokyo Featured city; primary Tokyo gateway; modern Terminal 3 (international) is wallpaper-worthy.                        | Candidate |
| **TA-004** | Berlin Brandenburg Airport            | BER  | Berlin        | DEU              | ✓         | outdoor              | 52.3667, 13.5033            | Berlin Featured city; modern (2020) facility with distinctive terminal architecture.                                      | Candidate |
| **TA-005** | Munich Airport                        | MUC  | Munich        | DEU              | ✓         | outdoor              | 48.3538, 11.7861            | Munich Featured city; consistently top-ranked European hub; Munich Airport Center is the visual centrepiece.              | Candidate |
| **TA-006** | Singapore Changi Airport              | SIN  | Singapore     | SGP              | —         | outdoor              | 1.3644, 103.9915            | Globally iconic for Jewel atrium / biophilic design — exceptional wallpaper appeal that justifies inclusion non-Featured. | Candidate |
| **TA-007** | Harry Reid International Airport      | LAS  | Las Vegas     | USA              | ✓         | outdoor              | 36.0840, -115.1537          | Las Vegas Featured city; Strip-adjacent context for parallax shots.                                                       | Candidate |
| **TA-008** | Helsinki-Vantaa Airport               | HEL  | Helsinki      | FIN              | ✓         | outdoor              | 60.3172, 24.9633            | Helsinki Featured city; Nordic flagship; modern Terminal 2.                                                               | Candidate |

### Train Stations — Batch 1 (7 entries)

| #          | Name                             | UIC (where available) | City      | Country (ISO-A3) | Featured? | Default `cameraMode` | Approx. Centroid (lat, lng) | Selection Rationale                                                                                                                                                                                         | Status                            |
| ---------- | -------------------------------- | --------------------- | --------- | ---------------- | --------- | -------------------- | --------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------- |
| **TS-001** | Berlin Hauptbahnhof              | 8011160               | Berlin    | DEU              | ✓         | outdoor              | 52.5251, 13.3694            | Berlin Featured city; world's largest fully-crossed station; modernist glass-and-steel architecture — strong wallpaper subject.                                                                             | Candidate                         |
| **TS-002** | München Hauptbahnhof             | 8000261               | Munich    | DEU              | ✓         | outdoor              | 48.1402, 11.5598            | Munich Featured city; major Bavarian hub. **Flag:** ongoing redevelopment may evolve the visual asset — Spike Q-LM-1 will confirm Mapbox's current form.                                                    | Candidate (Mapbox-form-uncertain) |
| **TS-003** | Helsinki Central Railway Station | (FI)                  | Helsinki  | FIN              | ✓         | outdoor              | 60.1718, 24.9415            | Helsinki Featured city; Eliel Saarinen National Romantic masterpiece — one of Mapbox's publicly cited custom 3D station examples (highest confidence in this batch).                                        | Candidate (highest confidence)    |
| **TS-004** | Stuttgart Hauptbahnhof           | 8000096               | Stuttgart | DEU              | ✓         | outdoor              | 48.7833, 9.1828             | Stuttgart Featured city; Bonatz-designed historic station + the famous Stuttgart 21 reconstruction. **Flag:** Mapbox 3D asset may reflect either the historic or post-S21 form — Spike Q-LM-1 must confirm. | Candidate (Mapbox-form-uncertain) |
| **TS-005** | London St Pancras International  | (GB 7000)             | London    | GBR              | —         | outdoor              | 51.5320, -0.1262            | Victorian Gothic Barlow trainshed + Eurostar terminus — one of Europe's most recognisable stations; high wallpaper appeal justifies non-Featured inclusion.                                                 | Candidate                         |
| **TS-006** | Antwerp Central Railway Station  | 8821121               | Antwerp   | BEL              | —         | outdoor              | 51.2173, 4.4211             | Frequently cited "world's most beautiful station"; remarkable Beaux-Arts dome.                                                                                                                              | Candidate                         |
| **TS-007** | Paris Gare du Nord               | 8727100               | Paris     | FRA              | —         | outdoor              | 48.8809, 2.3553             | Europe's busiest railway station; Beaux-Arts façade; gateway to Eurostar / Thalys.                                                                                                                          | Candidate                         |

---

## Batch 1 — Country Distribution

| Country                  | Airports          | Train Stations                             | Total  | Note                                                                                                                                                                                                                                                                                                   |
| ------------------------ | ----------------- | ------------------------------------------ | ------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Germany (DEU)**        | 2 (BER, MUC)      | 3 (Berlin Hbf, München Hbf, Stuttgart Hbf) | **5**  | Heaviest country weighting in Batch 1 — reflects 3 Featured cities overlapping with Mapbox's strongest custom-station coverage. **3 Transportation slots remain for Germany** across Batches 2–4. The 8-ceiling is scoped **only** to this Transportation shortlist; see Part I for Country Landmarks. |
| **USA (USA)**            | 3 (JFK, SFO, LAS) | 0                                          | **3**  | US train-station coverage in Mapbox's roster is expected to be sparse. Batches 2–4 may add 1–2 US entries (e.g. Grand Central) if Spike Q-LM-1 confirms coverage.                                                                                                                                      |
| **Finland (FIN)**        | 1 (HEL)           | 1 (Helsinki Central)                       | **2**  | Both in Featured city; Helsinki Central is highest-confidence entry in this batch.                                                                                                                                                                                                                     |
| **Japan (JPN)**          | 1 (HND)           | 0                                          | **1**  | Tokyo Station is a Batch 2 candidate.                                                                                                                                                                                                                                                                  |
| **Singapore (SGP)**      | 1 (SIN)           | 0                                          | **1**  | Non-Featured but globally iconic.                                                                                                                                                                                                                                                                      |
| **United Kingdom (GBR)** | 0                 | 1 (St Pancras)                             | **1**  | Non-Featured but high architectural-quality.                                                                                                                                                                                                                                                           |
| **Belgium (BEL)**        | 0                 | 1 (Antwerp Central)                        | **1**  | Non-Featured but high architectural-quality.                                                                                                                                                                                                                                                           |
| **France (FRA)**         | 0                 | 1 (Gare du Nord)                           | **1**  | Paris Gare de Lyon is a Batch 3 candidate.                                                                                                                                                                                                                                                             |
| **Total**                | **8**             | **7**                                      | **15** | No country exceeds the proposed 8-entry ceiling at this batch.                                                                                                                                                                                                                                         |

---

## Batch 1 Review Outcome

✅ **Party A approved all 15 Batch 1 entries on 2026-05-28 (v1.4 feedback).**

Party A simultaneously flagged the scope-conflation error in the Batch 1 country-distribution note ("Batches 2–3 will add 0 new German entries"). The fix is recorded in § Scope Note — Categorical Independence above; the Batch 1 Country Distribution table has been amended; the Batch 2 candidate set was re-opened to German entries on merit.

---

## Batch 2 — Diversification Tranche (Delivered 2026-05-28)

### Batch 2 Composition

- **8 airports** — 4 Asia-Pacific (NRT · ICN · HKG · SYD) + 1 Middle East (DXB) + 1 Africa (CPT) + 1 Latin America (GRU) + **1 Germany (FRA — added on merit per Party A's v1.4 correction)**.
- **7 train stations** — 1 Asia (Tokyo Station) + 5 continental European architectural icons (Milano Centrale · Roma Termini · Madrid Atocha · Zürich HB · Amsterdam Centraal) + **1 Germany (Köln Hbf — added on merit; pairs visually with Cologne Cathedral in Part I)**.
- **Africa now represented** for the first time (CPT). **Middle East now represented** (DXB).
- **Status:** every entry is `Candidate` pending Spike Q-LM-1 verification.

### Airports — Batch 2 (8 entries)

| #          | Name                                           | IATA | City           | Country (ISO-A3) | Featured? | Default `cameraMode` | Approx. Centroid (lat, lng) | Selection Rationale                                                                                                                             | Status    |
| ---------- | ---------------------------------------------- | ---- | -------------- | ---------------- | --------- | -------------------- | --------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------- | --------- |
| **TA-009** | Tokyo Narita International Airport             | NRT  | Tokyo (Narita) | JPN              | —         | outdoor              | 35.7720, 140.3929           | Tokyo's secondary major hub; ~60 km from Featured-city core so no Premium Detail expected, but high recognition and modern Terminal 2 design.   | Candidate |
| **TA-010** | Incheon International Airport                  | ICN  | Seoul          | KOR              | —         | outdoor              | 37.4602, 126.4407           | Top-ranked global airport; modern Norman Foster-influenced terminal architecture; primary Korean gateway.                                       | Candidate |
| **TA-011** | Hong Kong International Airport (Chek Lap Kok) | HKG  | Hong Kong      | HKG              | —         | outdoor              | 22.3080, 113.9185           | Norman Foster Y-shaped Terminal 1; among the most architecturally distinguished airports globally; built on reclaimed island.                   | Candidate |
| **TA-012** | Sydney Kingsford Smith International Airport   | SYD  | Sydney         | AUS              | —         | outdoor              | -33.9399, 151.1753          | Primary Pacific gateway; Sydney Harbour visible at certain framings; only Oceania entry across all Batches 1–2.                                 | Candidate |
| **TA-013** | Dubai International Airport                    | DXB  | Dubai          | ARE              | —         | outdoor              | 25.2532, 55.3657            | World's busiest international airport; Concourse A is the world's largest by floor area; Emirates A380 hub.                                     | Candidate |
| **TA-014** | Cape Town International Airport                | CPT  | Cape Town      | ZAF              | —         | outdoor              | -33.9647, 18.6019           | Only African Transportation entry in Batches 1–2; Table Mountain visible at certain framings — strong visual character.                         | Candidate |
| **TA-015** | São Paulo–Guarulhos International Airport      | GRU  | São Paulo      | BRA              | —         | outdoor              | -23.4356, -46.4731          | Primary Latin American gateway; largest airport in Brazil; balances the panel's Western-hemisphere presence.                                    | Candidate |
| **TA-016** | Frankfurt Airport                              | FRA  | Frankfurt      | DEU              | —         | outdoor              | 50.0379, 8.5622             | Major European hub (Lufthansa flagship); high recognition. **Added on merit per Party A's v1.4 correction** — Germany was at 5/8, not capacity. | Candidate |

### Train Stations — Batch 2 (7 entries)

| #          | Name                    | UIC (where available) | City      | Country (ISO-A3) | Featured? | Default `cameraMode` | Approx. Centroid (lat, lng) | Selection Rationale                                                                                                                                                      | Status    |
| ---------- | ----------------------- | --------------------- | --------- | ---------------- | --------- | -------------------- | --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --------- |
| **TS-008** | Tokyo Station           | (JP)                  | Tokyo     | JPN              | ✓         | outdoor              | 35.6812, 139.7671           | Tokyo Featured city; iconic red-brick Marunouchi façade restored to 1914 form; central to the Tokyo skyline framings.                                                    | Candidate |
| **TS-009** | Milano Centrale         | 8300206               | Milan     | ITA              | —         | outdoor              | 45.4866, 9.2057             | Monumental fascist-era station (Stacchini, 1931); one of Europe's largest by floor area; distinctive eclectic-Liberty architecture.                                      | Candidate |
| **TS-010** | Roma Termini            | 8308409               | Rome      | ITA              | —         | outdoor              | 41.9011, 12.5018            | Major Roman hub; modernist concrete cantilevered canopy (Mazzoni / Calini-Montuori, 1950); visual contrast with Italy's Liberty-era Milano Centrale.                     | Candidate |
| **TS-011** | Madrid Puerta de Atocha | (ES)                  | Madrid    | ESP              | —         | outdoor              | 40.4070, -3.6905            | Historic 19th-century shed houses a famous tropical garden interior; high architectural distinctiveness — strong wallpaper subject.                                      | Candidate |
| **TS-012** | Zürich Hauptbahnhof     | 8503000               | Zürich    | CHE              | —         | outdoor              | 47.3784, 8.5402             | Major central European hub; recent ShopVille expansion + modern annex juxtaposed with the 1871 historic head building.                                                   | Candidate |
| **TS-013** | Amsterdam Centraal      | 8400058               | Amsterdam | NLD              | —         | outdoor              | 52.3791, 4.9003             | Pierre Cuypers neo-Renaissance / neo-Gothic (1889); sits on the primary visual axis of central Amsterdam; one of Europe's most recognisable stations.                    | Candidate |
| **TS-014** | Köln Hauptbahnhof       | 8000207               | Cologne   | DEU              | —         | outdoor              | 50.9430, 6.9588             | Adjacent to Cologne Cathedral — one of Europe's most iconic station/landmark pairings. **Added on merit per Party A's v1.4 correction**; pairs with Cathedral in Part I. | Candidate |

---

## Batch 2 Review Outcome

✅ **Party A approved all 15 Batch 2 entries on 2026-05-28 (v1.5 instruction).** No additions, removals, or substitutions requested.

---

## Batch 3 — Architectural Diversity & Continental Re-Balance (Delivered 2026-05-28)

### Batch 3 Composition

- **7 airports** — explicit continental re-balance: 1 North America (YYZ) + 1 Latin America (MEX) + 1 East Asia (PVG — `Mapbox-coverage-uncertain`) + 1 South Asia (DEL) + 2 Middle East (DOH + TLV) + 1 Africa (JNB). **No new European airports.**
- **8 train stations** — explicit architectural-diversity emphasis: Beaux-Arts (Gare de Lyon · Budapest Keleti) · Contemporary/High-Modernist (Wien Hbf · Liège-Guillemins/Calatrava) · Post-Modern (Kyoto/Hiroshi Hara) · Art Nouveau (Prague/Josef Fanta) · Neo-Manueline (Lisbon Rossio) · Taiwan-HSR-Modern (Taipei Main Station — replacing original Shanghai Hongqiao CHN entry per Party A 2026-06-02).
- **0 of 15 entries** in Featured cities — by design; Batch 3 executes the continental re-balance.
- **TWN entries added (Party A 2026-06-02)**: TA-019 PVG (CHN) → TPE Taipei Taoyuan (TWN); TS-020 Shanghai Hongqiao (CHN) → Taipei Main Station (TWN). Both confirmed by Party A.
- **Status:** every entry is `Candidate` pending Spike Q-LM-1 verification (TA-019 and TS-020 are `Confirmed` per Party A directive).

### Airports — Batch 3 (7 entries)

| #          | Name                                              | IATA | City         | Country (ISO-A3) | Featured? | Default `cameraMode` | Approx. Centroid (lat, lng) | Selection Rationale                                                                                                                                                                                  | Status                                  |
| ---------- | ------------------------------------------------- | ---- | ------------ | ---------------- | --------- | -------------------- | --------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------- |
| **TA-017** | Toronto Pearson International Airport             | YYZ  | Toronto      | CAN              | —         | outdoor              | 43.6777, -79.6248           | **First Canadian entry**; busiest Canadian airport; Terminal 1 modern architecture; balances North-American presence beyond USA-only.                                                                | Candidate                               |
| **TA-018** | Mexico City International Airport (Benito Juárez) | MEX  | Mexico City  | MEX              | —         | outdoor              | 19.4361, -99.0719           | **First Mexican entry**; primary Mexican gateway; the world's busiest single-runway airport — balances Latin-American presence beyond Brazil-only.                                                   | Candidate                               |
| **TA-019** | Taipei Taoyuan International Airport              | TPE  | Taoyuan      | TWN              | —         | outdoor              | 25.0797, 121.2342           | **TWN replacement for PVG (CHN excluded per Party A 2026-06-02).** Top-ranked Asia-Pacific hub; Taiwan's primary international gateway; Terminal 2 (2000) features bold wave-form roof architecture. | Confirmed (Party A approved 2026-06-02) |
| **TA-020** | Indira Gandhi International Airport               | DEL  | Delhi        | IND              | —         | outdoor              | 28.5562, 77.1000            | **First Indian entry**; Terminal 3 is one of the world's largest passenger terminals; iconic interior Mudra hand sculptures.                                                                         | Candidate                               |
| **TA-021** | Hamad International Airport                       | DOH  | Doha         | QAT              | —         | outdoor              | 25.2731, 51.6086            | **First Qatari entry**; consistently top-rated Skytrax airport; iconic Lamp Bear sculpture.                                                                                                          | Candidate                               |
| **TA-022** | Ben Gurion International Airport                  | TLV  | Tel Aviv     | ISR              | —         | outdoor              | 32.0114, 34.8866            | **First Israeli entry**; Moshe Safdie Terminal 3 (2004); architectural-quality terminal; diversifies Middle East presence beyond UAE/Qatar.                                                          | Candidate                               |
| **TA-023** | O. R. Tambo International Airport                 | JNB  | Johannesburg | ZAF              | —         | outdoor              | -26.1392, 28.2460           | **Second African entry**; busiest airport in Africa; complements Cape Town's tourism-oriented profile with Africa's primary business hub.                                                            | Candidate                               |

### Train Stations — Batch 3 (8 entries)

| #          | Name                       | UIC (where available) | City     | Country (ISO-A3) | Featured? | Default `cameraMode` | Approx. Centroid (lat, lng) | Selection Rationale                                                                                                                                                                                            | Status                                  |
| ---------- | -------------------------- | --------------------- | -------- | ---------------- | --------- | -------------------- | --------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------- |
| **TS-015** | Paris Gare de Lyon         | 8768603               | Paris    | FRA              | —         | outdoor              | 48.8443, 2.3737             | **Beaux-Arts (1900)** with the iconic clock tower and the historic Le Train Bleu restaurant; complements Paris Gare du Nord (Batch 1) with a contrasting visual character.                                     | Candidate                               |
| **TS-016** | Wien Hauptbahnhof          | 8101003               | Vienna   | AUT              | —         | outdoor              | 48.1851, 16.3760            | **First Austrian entry**; modern (2014) with distinctive X-shaped rhombus roof — strong contemporary-architecture wallpaper subject.                                                                           | Candidate                               |
| **TS-017** | Budapest Keleti pályaudvar | 5500300               | Budapest | HUN              | —         | outdoor              | 47.5005, 19.0837            | **First Hungarian entry**; Beaux-Arts + eclectic 1884 façade (Rochlitz–Feketeházy); complements the Western-European Beaux-Arts entries with a Central-European exemplar.                                      | Candidate                               |
| **TS-018** | Liège-Guillemins           | 8841004               | Liège    | BEL              | —         | outdoor              | 50.6240, 5.5663             | **Santiago Calatrava high-modernist masterpiece (2009)**; white steel-and-glass parabolic vault — one of Europe's most distinctive contemporary stations; modernist counterpoint to Antwerp Central (Batch 1). | Candidate                               |
| **TS-019** | Kyoto Station              | (JP)                  | Kyoto    | JPN              | —         | outdoor              | 34.9858, 135.7588           | **Hiroshi Hara post-modern (1997)**; 15-storey steel-and-glass atrium framed against historic Kyoto; first non-Tokyo Japanese entry.                                                                           | Candidate                               |
| **TS-020** | Taipei Main Station        | (TW)                  | Taipei   | TWN              | —         | outdoor              | 25.0478, 121.5170           | **TWN replacement for Shanghai Hongqiao (CHN excluded per Party A 2026-06-02).** One of Asia's busiest underground rail interchanges; distinctive fortress-style exterior with vaulted modern concourse.       | Confirmed (Party A approved 2026-06-02) |
| **TS-021** | Lisbon Rossio Station      | (PT)                  | Lisbon   | PRT              | —         | outdoor              | 38.7142, -9.1396            | **First Portuguese entry**; Neo-Manueline horseshoe arches (José Luís Monteiro, 1890) — visually unique Iberian-Romantic-Revival architecture not represented elsewhere in the panel.                          | Candidate                               |
| **TS-022** | Prague hlavní nádraží      | 5454102               | Prague   | CZE              | —         | outdoor              | 50.0832, 14.4351            | **First Czech entry**; Josef Fanta Art Nouveau (1909) station hall — distinctive façade and dome; fills the Art-Nouveau architectural-style gap in the panel.                                                  | Candidate                               |

---

## Batch 3 Review Outcome

✅ **Party A approved all 15 Batch 3 entries on 2026-05-28 (v1.6 instruction).** No additions, removals, or substitutions requested.

---

## Batch 4 — Final Tranche (Delivered 2026-05-28)

### Batch 4 Composition

- **2 airports** — LatAm depth (SCL Santiago de Chile — Andes backdrop; 3rd LatAm entry) + Eurasian hinge (IST Istanbul Airport — 2018 Grimshaw + Nordic Office flagship; first Turkish entry).
- **3 train stations** — Germany's final 8th slot (Frankfurt Hauptbahnhof — pairs visually with FRA airport) + first US station entry (Grand Central Terminal NYC — closes the USA-station gap; `coverage-uncertain — US`) + Scandinavia gap (Stockholm Centralen — complements Helsinki Central).
- **1 of 5 entries in a Featured city** (Grand Central in NYC). Cumulative milestone: **all 8 Q-FACADE-1 cities now have at least one Transportation entry**.
- **3 new countries** — Chile (CHL), Turkey (TUR), Sweden (SWE). Distinct-country count rises **28 → 31**.
- **Germany reaches 8/8 Transportation ceiling.**
- **Status:** every entry is `Candidate` pending Spike Q-LM-1 verification.

### Airports — Batch 4 (2 entries)

| #          | Name                                                          | IATA | City              | Country (ISO-A3) | Featured? | Default `cameraMode` | Approx. Centroid (lat, lng) | Selection Rationale                                                                                                                                                                                                                                                         | Status    |
| ---------- | ------------------------------------------------------------- | ---- | ----------------- | ---------------- | --------- | -------------------- | --------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------- |
| **TA-024** | Santiago Comodoro Arturo Merino Benítez International Airport | SCL  | Santiago de Chile | CHL              | —         | outdoor              | -33.3930, -70.7858          | **First Chilean entry**; Andes mountain backdrop visible on approach makes this uniquely wallpaper-suited; recently expanded T2 international terminal (2022); brings LatAm to 3 entries (GRU + MEX + SCL).                                                                 | Candidate |
| **TA-025** | Istanbul Airport                                              | IST  | Istanbul          | TUR              | —         | outdoor              | 41.2753, 28.7519            | **First Turkish entry**; 2018 Grimshaw + Nordic Office flagship at the Eurasian hinge (airport sits on Istanbul's European side); Turkish Airlines super-hub; one of the largest single-terminal airports built in the past decade — distinctive contemporary architecture. | Candidate |

### Train Stations — Batch 4 (3 entries)

| #          | Name                      | UIC (where available) | City          | Country (ISO-A3) | Featured? | Default `cameraMode` | Approx. Centroid (lat, lng) | Selection Rationale                                                                                                                                                                                                                                                                                                                                        | Status    |
| ---------- | ------------------------- | --------------------- | ------------- | ---------------- | --------- | -------------------- | --------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------- |
| **TS-023** | Frankfurt Hauptbahnhof    | 8000105               | Frankfurt     | DEU              | —         | outdoor              | 50.1075, 8.6635             | **Uses Germany's final 8th Transportation slot.** Germany's busiest station by passenger volume (~450k/day); iconic 19th-century iron-and-glass triple-shed train hall; pairs visually with FRA airport (Batch 2) for a coherent Frankfurt transportation duology. Germany now at 8/8 ceiling.                                                             | Candidate |
| **TS-024** | Grand Central Terminal    | (US)                  | New York City | USA              | ✓         | outdoor              | 40.7527, -73.9772           | **First US station entry**; closes the USA-station gap (USA had 3 airports but 0 stations in Batches 1–3); iconic Beaux-Arts (Reed & Stem / Warren & Wetmore, 1913) with the famous celestial-ceiling main concourse; NYC is a Featured city. **Party A confirmed 2026-06-02**: Mapbox US landmark coverage is excellent; coverage-uncertain flag cleared. | Candidate |
| **TS-025** | Stockholms centralstation | 7400001               | Stockholm     | SWE              | —         | outdoor              | 59.3308, 18.0577            | **First Swedish entry**; closes the Scandinavia gap (Helsinki Central was the only Nordic station in Batches 1–3); Adolf Edelsvärd 1871 station head + Folke Zettervall 1925 modernist waiting hall; complements Helsinki Central's National Romantic style with a contrasting Nordic exemplar.                                                            | Candidate |

---

## Shortlist Complete — 50/50 Entries Staged

| Metric                                                   | Value                                                                                                                                                 |
| -------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Total entries**                                        | **50**                                                                                                                                                |
| Airports                                                 | 25 (TA-001 through TA-025) — confirms the 25/25 split target                                                                                          |
| Train stations                                           | 25 (TS-001 through TS-025) — confirms the 25/25 split target                                                                                          |
| Distinct countries                                       | **31** (across all 6 populated continents)                                                                                                            |
| Featured-city coverage                                   | **All 8 Q-FACADE-1 cities** have at least one Transportation entry (Munich · Berlin · Stuttgart · Helsinki · Tokyo · Las Vegas · NYC · San Francisco) |
| Entries in Featured cities                               | **13/50** (26%) — Premium Detail badge applies                                                                                                        |
| Entries with `Mapbox-coverage-uncertain` flag            | **0** (TA-019 and TS-020 replaced with TWN entries 2026-06-02; TS-024 Grand Central confirmed by Party A 2026-06-02)                                  |
| Entries with `Mapbox-form-uncertain` flag (from Batch 1) | **2** (TS-002 München Hbf · TS-004 Stuttgart Hbf) — both expected to exist; only the specific 3D form needs disambiguation                            |
| Total `Candidate` entries pending Spike Q-LM-1           | **50** (all entries hold `Candidate` status until the spike runs)                                                                                     |

**Status:** ✅ All 50 entries staged · ✅ 25/25 split achieved · ✅ All 6 populated continents represented · ✅ All 8 Featured cities covered · ✅ **Consolidated into `./landmarks.json` build asset** (DRAFT) · ⏳ Spike Q-LM-1 reconciliation pending (Android Lead, Stage 1 Week 1 end).

---

## Cumulative Country Distribution — Transportation Landmarks (Batches 1 + 2 + 3 + 4)

**31 distinct countries** across the final 50 entries. Sorted by cumulative count, then alphabetically.

| Country                  | Batch 1                    | Batch 2                 | Batch 3               | Batch 4            | Cumulative  | of Transportation 8-Ceiling                                  |
| ------------------------ | -------------------------- | ----------------------- | --------------------- | ------------------ | ----------- | ------------------------------------------------------------ |
| **Germany (DEU)**        | 5                          | 2 (FRA + Köln Hbf)      | 0                     | 1 (Frankfurt Hbf)  | **8 / 8**   | **ceiling reached** (8th slot used)                          |
| **Japan (JPN)**          | 1 (HND)                    | 2 (NRT + Tokyo Station) | 1 (Kyoto Station)     | 0                  | **4 / 8**   | 4 slots remaining                                            |
| **USA (USA)**            | 3 (JFK · SFO · LAS)        | 0                       | 0                     | 1 (Grand Central)  | **4 / 8**   | 4 slots remaining                                            |
| **Italy (ITA)**          | 0                          | 2 (Milano + Roma)       | 0                     | 0                  | **2 / 8**   | 6 slots remaining                                            |
| **Finland (FIN)**        | 2 (HEL · Helsinki Central) | 0                       | 0                     | 0                  | **2 / 8**   | 6 slots remaining                                            |
| **Belgium (BEL)**        | 1 (Antwerp)                | 0                       | 1 (Liège-Guillemins)  | 0                  | **2 / 8**   | 6 slots remaining                                            |
| **France (FRA)**         | 1 (Gare du Nord)           | 0                       | 1 (Gare de Lyon)      | 0                  | **2 / 8**   | 6 slots remaining                                            |
| **Taiwan (TWN)**         | 0                          | 0                       | 2 (TPE · Taipei Main) | 0                  | **2 / 8**   | 6 slots remaining (both replaced CHN per Party A 2026-06-02) |
| **South Africa (ZAF)**   | 0                          | 1 (CPT)                 | 1 (JNB)               | 0                  | **2 / 8**   | 6 slots remaining                                            |
| **Singapore (SGP)**      | 1 (SIN)                    | 0                       | 0                     | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **United Kingdom (GBR)** | 1 (St Pancras)             | 0                       | 0                     | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Spain (ESP)**          | 0                          | 1 (Madrid Atocha)       | 0                     | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Switzerland (CHE)**    | 0                          | 1 (Zürich HB)           | 0                     | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Netherlands (NLD)**    | 0                          | 1 (Amsterdam Centraal)  | 0                     | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **South Korea (KOR)**    | 0                          | 1 (ICN)                 | 0                     | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Hong Kong (HKG)**      | 0                          | 1 (HKG)                 | 0                     | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Australia (AUS)**      | 0                          | 1 (SYD)                 | 0                     | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **UAE (ARE)**            | 0                          | 1 (DXB)                 | 0                     | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Brazil (BRA)**         | 0                          | 1 (GRU)                 | 0                     | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Canada (CAN)**         | 0                          | 0                       | 1 (YYZ)               | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Mexico (MEX)**         | 0                          | 0                       | 1 (MEX)               | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **India (IND)**          | 0                          | 0                       | 1 (DEL)               | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Qatar (QAT)**          | 0                          | 0                       | 1 (DOH)               | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Israel (ISR)**         | 0                          | 0                       | 1 (TLV)               | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Austria (AUT)**        | 0                          | 0                       | 1 (Wien Hbf)          | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Hungary (HUN)**        | 0                          | 0                       | 1 (Budapest Keleti)   | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Portugal (PRT)**       | 0                          | 0                       | 1 (Lisbon Rossio)     | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Czech Republic (CZE)** | 0                          | 0                       | 1 (Prague hlavní)     | 0                  | **1 / 8**   | 7 slots remaining                                            |
| **Chile (CHL)**          | 0                          | 0                       | 0                     | 1 (SCL)            | **1 / 8**   | 7 slots remaining                                            |
| **Turkey (TUR)**         | 0                          | 0                       | 0                     | 1 (IST)            | **1 / 8**   | 7 slots remaining                                            |
| **Sweden (SWE)**         | 0                          | 0                       | 0                     | 1 (Stockholm Cen.) | **1 / 8**   | 7 slots remaining                                            |
| **Cumulative Total**     | **15**                     | **15**                  | **15**                | **5**              | **50 / 50** | **shortlist complete**                                       |

### Continental Distribution After Batches 1 + 2 + 3 + 4 (Final)

| Continent     | After B3 | Batch 4 Adds                                                | Final  | Share | Note                                                                                                                                                          |
| ------------- | -------- | ----------------------------------------------------------- | ------ | ----- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Europe        | 23       | 3 (Frankfurt Hbf · Stockholm Centralen · IST-European-side) | **26** | 52.0% | Slight uptick from 51.1% — Germany 8/8 finalised; Scandinavia gap closed; Istanbul classified as Europe by airport's geographic location (European Istanbul). |
| Asia-Pacific  | 11       | 0                                                           | **11** | 22.0% | Unchanged entry count. CHN entries (PVG + Hongqiao) replaced with TWN entries (TPE + Taipei Main Station) per Party A 2026-06-02 — count stays 11.            |
| North America | 4        | 1 (Grand Central NYC)                                       | **5**  | 10.0% | First US station entry; USA now has airport-AND-station presence (subject to coverage verification).                                                          |
| Latin America | 2        | 1 (SCL Santiago de Chile)                                   | **3**  | 6.0%  | Closed; 3 entries (GRU + MEX + SCL) cover Brazil, Mexico, Chile.                                                                                              |
| Middle East   | 3        | 0                                                           | **3**  | 6.0%  | Unchanged. IST airport sits on European side, so Turkey is classified under Europe.                                                                           |
| Africa        | 2        | 0                                                           | **2**  | 4.0%  | Unchanged. CAI / NBO / LOS remain deferred-pool candidates if Spike Q-LM-1 disproves CPT or JNB.                                                              |
| **Total**     | **45**   | **5**                                                       | **50** | 100%  | Shortlist complete — all 6 populated continents represented.                                                                                                  |

---

## Outstanding Questions for Party A — Final Shortlist Review (Batch 4)

Carried-forward methodology questions (may be answered at any future checkpoint):

1. **Confirm the 25/25 airports/train-stations split** — ✅ achieved with Batch 4.
2. **Confirm the 8-entry-per-country Transportation ceiling** — Germany is the only country to reach 8/8; this ceiling does not constrain Country Landmarks (Part I).
3. **Are there specific cities, countries, or regions Party A wants substituted** before Spike Q-LM-1 runs?
4. **Are there specific airports or train stations Party A wants explicitly excluded** for brand, partnership, or political-sensitivity reasons?

Batch-4-specific questions:

1. **Frankfurt Hauptbahnhof (TS-023) using Germany's 8th slot** — confirm acceptance, or signal "remove Frankfurt Hbf and leave Germany at 7/8."
2. **Grand Central Terminal (TS-024) `coverage-uncertain — US` inclusion** — pre-staged US alternates if Spike Q-LM-1 disproves: **NYC Penn Station · Chicago Union Station · Washington Union Station**. Confirm fallback preference, or signal "drop US station entirely."
3. **Istanbul Airport (TA-025) as Eurasian-hinge entry** — alternates: **CAI** (second Africa), **EZE** (LatAm depth), **TPE** / **BKK** (Asia fallback for `coverage-uncertain — CN` entries).
4. **Stockholm Centralen (TS-025)** — alternates: **Oslo Sentralstasjon** (Norway), **København H** (Denmark).
5. **Santiago de Chile (TA-024)** — alternates: **EZE** Buenos Aires, **LIM** Lima, **BOG** Bogotá.

Recurring spike-dependency questions:

1. **`Mapbox-coverage-uncertain — CN` entries (TA-019 PVG · TS-020 Shanghai Hongqiao):** ✅ **Resolved 2026-06-02** — CHN excluded per Party A; TA-019 → TPE Taipei Taoyuan (TWN); TS-020 → Taipei Main Station (TWN). Both confirmed by Party A.
2. **`Mapbox-coverage-uncertain — US` entry (TS-024 Grand Central):** ✅ **Resolved 2026-06-02** — Party A confirmed Mapbox US landmark coverage is excellent; coverage-uncertain flag cleared. TS-024 remains on roster unchanged.

---

## Post-Shortlist Reconciliation Plan (Spike Q-LM-1 Hand-Off)

### Milestone A — Spike Q-LM-1 Reconciliation (Android Lead, Stage 1 Week 1 end)

For each of the 50 `Candidate` entries in Part II:

| Spike Outcome                | Action                                                                                                                                                                                   |
| ---------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Confirmed**                | Entry status flips `Candidate` → `Confirmed`. Normalise the Mapbox identifier into the `mapboxIconId` field of `./landmarks.json`.                                                       |
| **Confirmed — form variant** | For the 2 Batch-1 `Mapbox-form-uncertain` entries (TS-002 · TS-004): record whichever Mapbox actually ships; CDO proceeds with that form — no replacement needed.                        |
| **Disproven**                | Entry status flips `Candidate` → `Disproven`. Pull replacement from the deferred candidate pool. Q-VP-1 curation for the disproven entry is cancelled and reassigned to the replacement. |

### Deferred Candidate Pool (replacement-ready)

| Replaces                                                     | Deferred Alternates (in CPO + CDO preference order)                                                                  |
| ------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------- |
| TA-019 PVG (Shanghai Pudong) — if `Disproven`                | TPE (Taipei Taoyuan) · BKK (Bangkok Suvarnabhumi) · KIX (Kansai International, Osaka) · KUL (Kuala Lumpur)           |
| TS-020 Shanghai Hongqiao Railway Station — if `Disproven`    | Taipei Main Station · KL Sentral · Seoul Station                                                                     |
| TS-024 Grand Central Terminal — if `Disproven`               | NYC Penn Station · Chicago Union Station · Washington Union Station · LA Union Station                               |
| Any Batch-1 entry `Disproven` (low likelihood)               | Same-region high-confidence alternate (e.g. for HEL: Tampere; for SIN: KUL; for HND: GMP Seoul Gimpo)                |
| Any Africa entry `Disproven`                                 | CAI (Cairo Intl) · NBO (Nairobi Jomo Kenyatta) · LOS (Lagos Murtala Muhammed) — all `Mapbox-coverage-uncertain — AF` |
| Any Middle East entry `Disproven`                            | AUH (Abu Dhabi) · RUH (Riyadh) · MCT (Muscat)                                                                        |
| Optional non-replacement promotions (if Germany 8/8 reduced) | Hamburg Hbf · Leipzig Hbf                                                                                            |

### Milestone B — Graduation to Build Asset

The approved 50-entry Transportation shortlist has been graduated into `./landmarks.json` (entries `TA-001`–`TA-025`, `TS-001`–`TS-025`) as a DRAFT build asset alongside the 300 Country Landmarks entries. Spike Q-LM-1 populates `mapboxIconId` in-place; Spike Q-VP-1 replaces the provisional `zoom`/`pitch`/`bearing` values in-place.

Remaining work after JSON graduation:

1. **Spike Q-LM-1** (Android Lead, Stage 1 Week 1 end) — populate `mapboxIconId` (Confirmed) or replace from the deferred pool (Disproven). Applies to all 350 entries.
2. **Spike Q-VP-1** (CDO + Android Lead, Stage 1 Weeks 2–4) — replace provisional viewing parameters with hand-curated `{ zoom, pitch, bearing }` triples across all 350 entries.
3. **Party A post-spike final approval** — recorded here; promotes `./landmarks.json` from DRAFT → PRODUCTION.

**Open exit criteria:** (a) ✅ Party A approval of all 50 Transportation entries (Batches 1–4, granted 2026-05-28); (b) ⏳ Party A approval of the 300 Country Landmarks roster (DRAFT); (c) ✅ `./landmarks.json` data-only build asset authored (350 entries); (d) ⏳ Spike Q-LM-1 returns + all `Disproven` entries replaced; (e) ⏳ Spike Q-VP-1 returns + provisional viewing parameters replaced; (f) ⏳ Party A's post-spike final approval recorded.

---

## Note on the Combined Build Asset

`./landmarks.json` (this folder) is a **strict data-only resource**: a bare JSON array of 350 records. Each record carries exactly the locked Q-VP-1 schema —

`id` · `name_en` · `name` · `type` · `country` · `city` · `lat` · `lng` · `zoom` · `pitch` · `bearing` · `cameraMode` · `featured` · `mapboxIconId`

The array is ordered: Country Landmarks first (`CL-001`–`CL-300`), then Transportation airports (`TA-001`–`TA-025`), then Transportation train stations (`TS-001`–`TS-025`).

All project-management and process content — `Candidate` status, coverage-uncertainty flags, spike ownership and deadlines, deferred candidate pools, and distribution statistics — lives here in this shortlist (and the decision history in `../qa-document.md`), never in the data file.

---

## Version History

### Country Landmarks Shortlist History

| Version | Date       | Author    | Change                                                                                                                                                                                                                                                                                 |
| ------- | ---------- | --------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| v1.0    | 2026-05-29 | CC-00 Lab | Initial 300-entry Country Landmarks roster authored at Party A's request, drawing on `../research-report.md` Finding 2 (coverage + named examples) and Appendix B. Sibling `country-landmarks.json` written as a strict data-only 14-field array. DRAFT pending Spike Q-LM-1 + Q-VP-1. |

### Transportation Landmarks Shortlist History

| Version | Date       | Author          | Changes                                                                                                                                                                                                                                                                                                                                           |
| ------- | ---------- | --------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| v1.0    | 2026-05-28 | Dr. Elias Vance | Initial shortlist document. Selection criteria + 4-batch plan + Batch 1 (15 entries: 8 airports + 7 train stations) delivered.                                                                                                                                                                                                                    |
| v1.1    | 2026-05-28 | Dr. Elias Vance | Party A v1.4 feedback incorporated. Scope-conflation error rectified (Scope Note — Categorical Independence section added). Batch 2 delivered: NRT · ICN · HKG · SYD · DXB · CPT · GRU · FRA + Tokyo Station · Milano Centrale · Roma Termini · Madrid Atocha · Zürich HB · Amsterdam Centraal · Köln Hbf. Germany at 7/8 Transportation ceiling. |
| v1.2    | 2026-05-28 | Dr. Elias Vance | Party A v1.5 instruction incorporated. Batch 2 approved. Batch 3 delivered: YYZ · MEX · PVG · DEL · DOH · TLV · JNB + Gare de Lyon · Wien Hbf · Budapest Keleti · Liège-Guillemins · Kyoto Station · Shanghai Hongqiao · Lisbon Rossio · Prague hlavní. Europe 57% → 51%. Distinct-country count 18 → 28.                                         |
| v1.3    | 2026-05-28 | Dr. Elias Vance | Party A v1.6 instruction incorporated. Batch 3 approved. Batch 4 (final) delivered: SCL · IST + Frankfurt Hbf · Grand Central · Stockholm Centralen. 25/25 split achieved. All 8 Q-FACADE-1 cities covered. Distinct-country count 28 → 31. Germany 8/8. Status flipped to shortlist complete.                                                    |
| v1.4    | 2026-05-28 | Dr. Elias Vance | Party A v1.7 instruction incorporated. Final shortlist approved. Graduated to `transportation-landmarks.json` build asset (DRAFT), 14-field Q-VP-1 schema. Featured-cities count corrected to 13/50.                                                                                                                                              |
| v1.5    | 2026-05-28 | Dr. Elias Vance | Party A reorganisation instruction incorporated. `transportation-landmarks.json` refined to strict data-only resource (all non-data content removed). Relocated into `transportation-landmarks/` subfolder.                                                                                                                                       |

### Combined Landmarks Shortlist History

| Version     | Date       | Author               | Change                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| ----------- | ---------- | -------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| v1.0-merged | 2026-05-29 | CC-00 Lab            | Country Landmarks shortlist (`country-landmarks/shortlist.md` v1.0) and Transportation Landmarks shortlist (`transportation-landmarks/shortlist.md` v1.5) consolidated into this single `landmarks/shortlist.md`. Both predecessor JSON files merged into `./landmarks.json` (350 entries, ordered CL-001–CL-300 · TA-001–TA-025 · TS-001–TS-025). `country-landmarks/` and `transportation-landmarks/` subfolders retired. All entry counts, selection decisions, audit trails, and spike state preserved unchanged.        |
| v1.1-china  | 2026-06-02 | CDO Yuki Tanaka-Chen | Party A approved CHN exclusion. 8 CHN Country Landmarks (CL-233–CL-240) replaced with HKG (3: Victoria Peak · Tian Tan Buddha · Bank of China Tower), MAC (2: Ruins of St. Paul's · Macau Tower), TWN +3 (Taipei 101 · Chiang Kai-shek Memorial Hall · Sun Moon Lake). Transportation: TA-019 PVG → TPE Taipei Taoyuan; TS-020 Shanghai Hongqiao → Taipei Main Station. TS-024 Grand Central coverage-uncertain flag cleared per Party A. Per-country table: CHN removed, HKG (3) + MAC (2) added, TWN 2→5; countries 44→45. |

---

**Maintained By:** Core Component 00 Laboratory · **Authority:** `AGENTS.md` § 6. Core Component 00 · `../qa-document.md`
**Sibling Build Asset:** [`landmarks.json`](./landmarks.json)

---

**END OF LANDMARKS SHORTLIST**

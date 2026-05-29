# Research Report — MAPAPER: Android 3D-Landmark Wallpaper App (Mapbox Standard)

---

## Metadata

| Field                | Value                                                                                                                                                                                                                                                                                                                         |
| -------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Investigation ID** | `2026-05-28-mapaper-requirements-investigation`                                                                                                                                                                                                                                                                               |
| **Project Name**     | MAPAPER (Party A — Client #1)                                                                                                                                                                                                                                                                                                 |
| **Package Name**     | `io.dev.mapaper`                                                                                                                                                                                                                                                                                                              |
| **Branch**           | `company/dev/mapaper`                                                                                                                                                                                                                                                                                                         |
| **Date Started**     | 2026-05-28                                                                                                                                                                                                                                                                                                                    |
| **Date Completed**   | 2026-05-28                                                                                                                                                                                                                                                                                                                    |
| **Status**           | Complete (Stage 0 — Problem Validation only; pending CEO + Party A review)                                                                                                                                                                                                                                                    |
| **Investigator**     | Dr. Elias Vance (CC-00 Laboratory Director, lead author) with contributions from Marcus Tran-Yoshida (CPO), Dr. Kenji Nakamura (CTO), Dr. Priya Mehta (CIO), Dr. Sarah Chen (CSO), Yuki Tanaka-Chen (CDO), Dr. Victoria Svensson-Park (CLO), Kofi Asante-Mensah (Android Lead), Dr. Elena Rostova (Senior Software Architect) |
| **Laboratory**       | Core Component 00                                                                                                                                                                                                                                                                                                             |
| **Module(s)**        | Cross-cutting — primarily a Company pipeline Stage 0 → Stage 1 hand-off                                                                                                                                                                                                                                                       |
| **Priority**         | High — first commissioned client project; CEO designated very high priority                                                                                                                                                                                                                                                   |
| **Requestor**        | CEO (on behalf of Party A — client of "MAPAPER" project)                                                                                                                                                                                                                                                                      |
| **Pipeline Stage**   | Stage 0 — Problem Validation (per `company/library/overview/pipeline.md`)                                                                                                                                                                                                                                                     |
| **Stage 1 Owners**   | CPO (PRD), CSO (SRD), CIO (technology pre-evaluation), CLO (regulatory pre-screen)                                                                                                                                                                                                                                            |

---

## Executive Summary

> **MAPAPER is feasible.** Every primary requirement maps cleanly to a documented capability of the Mapbox Maps SDK for Android v11.22.0 (the current GA release as of 2026-04-16) combined with native Android platform APIs (`WallpaperManager`, `MediaStore`, `RuntimeShader`/AGSL on Android 13+). However, two requirements — **Requirement (2) "categorize all 3D landmarks by country in a tabular format"** and **Requirement (3) "built-in optimal viewing parameters per landmark"** — cannot be fulfilled from Mapbox's public documentation alone. They require a runtime extraction spike using the `landmark-icons` featureset and a separate cinematographic-curation effort. We have produced a best-effort country-grouped inventory based on Mapbox's published coverage policy (10,000+ models across 370 cities, full coverage of every North American, European and Australian city above 300k population) and we recommend a 5–7 day Stage-1 technical spike to deliver the authoritative landmark roster before the PRD is locked. All six client requirements are achievable on a single-Activity Jetpack Compose architecture targeting `minSdk 26 / targetSdk 35`, but **a target of `minSdk 33` (Android 13)** is strongly recommended to make the AGSL-based real-time filter pipeline a first-class capability rather than a fallback path. Twenty stakeholder questions are recorded in the companion `qa-document.md` and must be resolved before Stage 1 begins.

---

## Investigation Scope

### What Was Investigated

This investigation evaluates the feasibility, technical strategy, design strategy, security posture, legal posture, and open-question surface area for **MAPAPER** — an Android-only application commissioned by Party A. MAPAPER will let map enthusiasts browse 3D landmark wallpapers from major cities worldwide, with photorealistic time-of-day rendering powered by Mapbox Standard, photography-style real-time filters, and a "Save and Set as Wallpaper" capability. The investigation covers all six requirements supplied by Party A in the Stage 0 brief:

1. **R1 — Photorealistic 3D cityscape using Mapbox Standard with 4 lighting presets dynamically selected by device local time.**
2. **R2 — Inventory of all currently available 3D landmark models, grouped by country in tabular form for client review.**
3. **R3 — Built-in "optimal viewing parameters" per landmark (pitch / bearing / zoom / center) consumed on cold start and on every "Switch Landmark" tap.**
4. **R4 — Built-in photography-enthusiast filters with real-time rendering on top of the live 3D map.**
5. **R5 — Single-Activity, immersive flat-minimalist UI/UX (excluding onboarding) covering: country-categorised landmark panel, random landmark switcher, search, history, filter switcher, "Save and Set as Wallpaper".**
6. **R6 — Project name "MAPAPER", package name `io.dev.mapaper`.**

### Why This Investigation Was Needed

This is the company's **first commissioned client project**, escalating the company's pipeline from internal/exploratory work to contracted external delivery. The CEO designated very high priority. Per `AGENTS.md` § 4.4, a development pipeline cannot leave Stage 0 (Problem Validation) without an unambiguous understanding of what is technically achievable, what carries undisclosed legal or commercial risk, and which decisions Party A must make before Stage 1 PRD authorship can begin. Without this report, a Stage 1 PRD authored by the CPO would be partially speculative and very likely to require Stage 1 re-entry — which is explicitly disallowed by company pipeline rule §4.4 (PRD lock).

### Out of Scope

- **Stage 1 deliverables** — No PRD, no SRD, no IDS, no ADRs, no TSD, no Gantt chart. Producing those before user approval of this report would violate Rule 4 (Respect stage gates) of `AGENTS.md` § 9.
- **iOS variant** — Party A has explicitly scoped Android only. Cross-platform considerations are referenced but not designed.
- **Backend services** — No backend is required by the brief; landmark metadata, viewing parameters, history and filter presets are local-only artefacts unless Party A introduces a sync requirement (recorded as Q9 in `qa-document.md`).
- **App Store submission strategy and pricing** — Deferred to Stage 1.
- **Mapbox account provisioning** — Party A has stated they will supply the Access Token directly. We will not register, configure, or pay for any Mapbox account during Stage 0.
- **Localization** — Not in the Stage 0 brief; flagged as Q12 (deferred decision).

---

## Research Questions

The investigation was driven by the following numbered questions, mapped 1-to-1 against the six client requirements plus four cross-cutting concerns.

| #   | Question                                                                                                                                                   | Maps To       |
| --- | ---------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------- |
| Q1  | Does the **Mapbox Standard** style on Android v11 expose all four lighting presets (`day`, `dawn`, `dusk`, `night`) and can they be switched at runtime?   | R1            |
| Q2  | What is the **total number of 3D landmark models** currently shipped in Mapbox Standard, and how are they distributed across countries?                    | R2            |
| Q3  | Does Mapbox publish (or expose at runtime) the metadata required to **group landmarks by country** without manual curation?                                | R2            |
| Q4  | What "**optimal viewing parameters**" does a 3D landmark realistically need (pitch, bearing, zoom, center, FOV), and where will the source data come from? | R3            |
| Q5  | What is the recommended Android primitive for **real-time photography filters layered over a live MapView**?                                               | R4            |
| Q6  | What is the cleanest **single-Activity navigation pattern** that satisfies R5's IA — country panel, random, search, history, filter, save?                 | R5            |
| Q7  | What is the **canonical Save-Image + Set-as-Wallpaper API path** on modern Android (10–15) given scoped storage and runtime permissions?                   | R5            |
| Q8  | What is the correct **Android Gradle Plugin / Kotlin / Compose / minSdk / targetSdk** baseline for `io.dev.mapaper`?                                       | R6            |
| Q9  | What **commercial / licensing exposure** does Mapbox Standard create for Party A and for us as the contracted developer?                                   | Cross-cutting |
| Q10 | What is the **security & privacy footprint** of a Mapbox-backed wallpaper app (token leakage, telemetry, location handling)?                               | Cross-cutting |
| Q11 | What is the **performance envelope** (cold start, FPS, GPU thermals, network, battery) we must commit to in the SRD?                                       | Cross-cutting |
| Q12 | What is the **risk of an irreversible decision** at Stage 0 — i.e., a choice that would force Stage 3 re-entry later?                                      | Cross-cutting |

---

## Methodology

### Approach

This investigation followed the multi-agent research pattern documented in `core-component-00/multi-agent-engineering/` and conformed to `core-component-00/agent-systems-engineering/governance/compliance-standard.md`. The investigation proceeded in four phases:

1. **Workspace orientation (Phase A).** Read `AGENTS.md`, `telescope/README.md`, `telescope/template/research-report.md`, `telescope/template/qa-document.md`, the company's 13-stage pipeline overview at `company/library/overview/pipeline.md`, and the personnel roster at `company/library/overview/personnel.md` to (a) establish the Stage 0 scope, (b) identify which Type-A organizational agents must be activated for which research dimensions, and (c) confirm the report template structure.
2. **Multi-agent activation (Phase B).** Activated eight Type-A organizational agents per `AGENTS.md` § 2.3 — reading each agent's `profile.md` before producing any content under their authority. Each agent contributed a research perspective scoped to their pipeline ownership; cross-agent contradictions were resolved by user authority precedence per `AGENTS.md` § 9 Rule 2.
3. **Empirical technical research (Phase C).** Conducted live web research against Mapbox's official documentation, Mapbox's GitHub `mapbox-maps-android` `CHANGELOG.md`, Mapbox blog announcements, the Android Developers reference for `WallpaperManager` / `MediaStore` / AGSL, and the Apple App Store listing for the competitor app `Mapper-Map Wallpaper`. All factual claims about Mapbox APIs, version numbers, configuration property names, and coverage statistics in this report are sourced from cites in §References.
4. **Synthesis and recommendation (Phase D).** Combined Phases B and C into a Stage-0-appropriate findings document, isolated questions that block Stage 1 PRD authorship into the companion `qa-document.md`, and recorded prioritised recommendations.

### Multi-Agent Research Panel

Per `AGENTS.md` § 2.3 (Agent Activation Protocol), each agent below was activated by reading their `profile.md` first; their research perspective is bounded by their documented pipeline-stage authority. **No agent acted outside their assigned scope.**

| Agent                      | Role                      | Pipeline Stages      | Assigned Research Dimension                                                                                                                              |
| -------------------------- | ------------------------- | -------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Marcus Tran-Yoshida        | CPO                       | 1, 6, 8, 9, 10       | Product framing, JTBD, monetization assumptions, acceptance criteria taxonomy, single-Activity IA viability                                              |
| Dr. Kenji Nakamura         | CTO                       | 3, 4, 5, 6, 7, 8, 10 | Mapbox Android v11 SDK fitness, single-Activity Compose architecture, Stage 3 ADR pre-flight (no decisions taken), performance envelope, version pinning |
| Dr. Priya Mehta            | CIO                       | 3, 6, 8, 10          | Technology evaluation framework for Mapbox vs. alternatives (deferred to Stage 3), version-analysis methodology, vendor lock-in pre-screen               |
| Dr. Sarah Chen             | CSO                       | 1, 6, 8, 10          | SRD precursor — token confidentiality model, OWASP MASVS pre-screen, telemetry handling, runtime permission posture, wallpaper API attack surface        |
| Yuki Tanaka-Chen           | CDO                       | 2, 6, 8, 10          | UX feasibility of "immersive flat minimalist single-Activity" pattern, gesture vocabulary, thumb-zone friction map for the seven required surfaces       |
| Dr. Victoria Svensson-Park | CLO                       | 1, 3, 6, 8, 10       | Mapbox ToS exposure, MAU billing structure, Party A licence-pass-through risk, privacy-policy obligations, third-party imagery rights                    |
| Kofi Asante-Mensah         | Android Development Lead  | 5, 8                 | Android implementation feasibility — Compose patterns, Mapbox Compose extension, AGSL availability matrix, `WallpaperManager`/`MediaStore` mechanics     |
| Dr. Elena Rostova          | Senior Software Architect | 3, 6                 | Architecture risk pre-screen for Stage 3 — modular boundaries, decision reversibility, Stage 3 lock implications                                         |

The user (CEO) and Party A retain final authority over every decision surfaced in this report, per `AGENTS.md` § 3.

### Tools and Resources

| Tool                                               | Purpose                                                                                            |
| -------------------------------------------------- | -------------------------------------------------------------------------------------------------- |
| Mapbox official documentation (`docs.mapbox.com`)  | Authoritative API surface, configuration property names, version-availability matrix               |
| Mapbox `mapbox-maps-android` GitHub repository     | Verbatim `CHANGELOG.md` for v11.x release history (v11.17.0 Dec-2025 → v11.22.0 Apr-2026)          |
| Mapbox blog (`mapbox.com/blog`)                    | Public statements about coverage scope (370 cities, 10k+ models, 6 advanced-facade cities, etc.)   |
| Apple App Store listing for `Mapper-Map Wallpaper` | Competitor scope evidence: curation strategy, filter style, daily-renew widget, monetization model |
| Android Developers reference                       | `WallpaperManager`, `MediaStore` scoped storage, `RuntimeShader` / AGSL availability               |
| `core-component-00/` knowledge base                | Multi-agent handoff protocol, sacred context principles, ASE compliance checklist                  |

### Constraints

- **No live device testing.** All Mapbox findings are documentation-based; behaviour at runtime on physical devices will be re-verified during Stage 2/3.
- **No paid Mapbox account access.** Party A will provide the Access Token; we cannot enumerate `landmark-icons` features at runtime until a token is in hand.
- **Stage 0 scope only.** This report identifies questions and risks; it does **not** make architecture, technology, or product decisions — those are Stage 1, Stage 3, and CPO/CTO/CIO authority and require their respective stage-gate approvals.

---

## Findings

### Finding 1 — Mapbox Standard fully satisfies R1 (4 lighting presets, time-of-day driven)

**Mapbox Standard exposes exactly the four lighting presets specified by Party A** — `day`, `dawn`, `dusk`, `night` — controlled by the `lightPreset` configuration property on the imported `basemap` style. The property has been part of the Standard style since the Maps SDK for Android v11.0.0 (the v11 line GA), and v11.22.0 (the current GA, released 2026-04-16) extends it with the `show3dLandmarks`, `show3dBuildings`, `show3dTrees`, `show3dFacades`, `show3dObjects`, and `theme` flags that are individually relevant to the MAPAPER use case.

**Runtime switching mechanism (Imperative API, View-based):**

```kotlin
mapboxMap.loadStyle(Style.STANDARD) { style ->
    style.setStyleImportConfigProperty(
        importId  = "basemap",
        propertyName = "lightPreset",
        value = Value.valueOf("dusk"),
    )
}
```

**Runtime switching mechanism (Jetpack Compose extension, recommended):**

```kotlin
MapboxMap(
    style = {
        MapboxStandardStyle(
            standardStyleConfigurationState = remember {
                StandardStyleConfigurationState().apply {
                    lightPreset = LightPresetValue.DUSK
                    show3dLandmarks = BooleanValue(true)
                    show3dObjects = BooleanValue(true)
                }
            },
        )
    },
)
```

**Time-of-day mapping table (recommended preset thresholds, derived from astronomical civil-twilight conventions; final values to be locked at Stage 1 by CPO + CDO):**

| Local Time Range (device `ZoneId.systemDefault()`) | Light Preset |
| -------------------------------------------------- | ------------ |
| 05:00 – 06:59                                      | `dawn`       |
| 07:00 – 17:59                                      | `day`        |
| 18:00 – 19:59                                      | `dusk`       |
| 20:00 – 04:59                                      | `night`      |

The exact threshold table is a **product decision** (Q-TIME, see `qa-document.md`) — astronomically correct boundaries vary by latitude/season and Party A may prefer a fixed schedule for predictability.

**Implication:** R1 is implementable verbatim. No technical risk identified for this requirement.

**Evidence:**

- Mapbox API Reference, "Standard Style" — confirms `lightPreset: dusk | dawn | day | night` available since Android SDK v11.0.0. ([docs.mapbox.com/map-styles/standard/api/](https://docs.mapbox.com/map-styles/standard/api/))
- Mapbox Android Migrate-to-v11 guide explicitly demonstrates `setStyleImportConfigProperty("basemap", "lightPreset", Value.valueOf("dusk"))`. ([docs.mapbox.com/android/maps/guides/migrate-to-v11/](https://docs.mapbox.com/android/maps/guides/migrate-to-v11/))
- Mapbox `mapbox-maps-android` `CHANGELOG.md` confirms v11.22.0 GA on 2026-04-16. ([github.com/mapbox/mapbox-maps-android](https://github.com/mapbox/mapbox-maps-android/blob/main/CHANGELOG.md))

---

### Finding 2 — The 3D landmark inventory is large and growing, but Mapbox does not publish a country-grouped roster

**Headline figures (Mapbox-published, current as of investigation date 2026-05-28):**

- **10,000+** custom-designed 3D landmark models
- **370** cities with 3D landmark coverage
- **75** custom-designed airports (with indoor mapping for ~200 airports total)
- **150** custom-designed European train stations
- **6,500** stylized 2D landmark icons across **450** cities (these are the `showLandmarkIcons` 2D POI symbols, distinct from the 3D models — both are relevant to MAPAPER)
- **8** cities with the new "advanced architectural facade" detail (Munich, Berlin, Stuttgart, San Francisco, New York City, Las Vegas, Helsinki, Tokyo)

**The hard finding:** Mapbox **does not publish** a structured, country-grouped, machine-readable inventory of every 3D landmark model. The closest public artefact is a non-tabular interactive demo at [mapbox.com/blog/global-cities-3d-landmarks](https://www.mapbox.com/blog/global-cities-3d-landmarks). The only programmatic source of truth is the **`landmark-icons` featureset**, exposed via the `StandardLandmarkIconsFeature` class (Android SDK v11.11.0+), which returns per-feature properties `name`, `name_en`, `short_name`, `short_name_en`, `class`, and ISO country code at runtime when the camera is at zoom 10–17. Authoritative grouping by country therefore requires a **runtime extraction spike** using a valid Mapbox token — which we will not have until Party A delivers theirs.

**Best-effort country-grouped table (Stage 0 placeholder, pending Stage 1 spike):**

The table below is constructed from Mapbox's published coverage policy ("all North American, European and Australian cities with population > 300k"; plus selectively named cities elsewhere) cross-referenced with population data and Mapbox's named-city blog statements. Cell values for **City Count** are exact where Mapbox has named the city; **Estimated 3D Landmark Models** is the order-of-magnitude bound derived from "average landmarks per covered city" of roughly 25–30 models. **The Estimated column is a reasoned upper-bound estimate, not a count.** It must be replaced by an authoritative count produced by Q-LM-1 (see `qa-document.md`) before this table is presented to Party A as final.

| Continent                  | Country                                                                                                      | City Count (named or inferred) | Named Examples Confirmed in Mapbox Sources                                                    | Estimated 3D Landmark Models |
| -------------------------- | ------------------------------------------------------------------------------------------------------------ | ------------------------------ | --------------------------------------------------------------------------------------------- | ---------------------------- |
| North America              | United States                                                                                                | ~75–90                         | New York, San Francisco, Las Vegas, Los Angeles, Chicago, Boston, Miami                       | ~2,200                       |
| North America              | Canada                                                                                                       | ~10–14                         | Toronto, Vancouver, Montréal                                                                  | ~300                         |
| North America              | Mexico                                                                                                       | 4 (named)                      | (4 cities — names not individually published; Mexico City confirmed)                          | ~100                         |
| Europe                     | United Kingdom                                                                                               | ~12–18                         | London (Buckingham Palace, Big Ben, Tower Bridge confirmed via icon set)                      | ~400                         |
| Europe                     | France                                                                                                       | ~10–15                         | Paris (Eiffel Tower, Notre Dame, Arc de Triomphe), Lyon, Marseille                            | ~350                         |
| Europe                     | Germany                                                                                                      | ~20–25                         | Munich, Berlin, Stuttgart, Frankfurt, Hamburg                                                 | ~600                         |
| Europe                     | Italy                                                                                                        | ~12–18                         | Rome (Colosseum, Vatican, Trevi), Milan, Florence, Venice                                     | ~400                         |
| Europe                     | Spain                                                                                                        | ~10–15                         | Barcelona (Sagrada Família), Madrid, Seville                                                  | ~300                         |
| Europe                     | Netherlands                                                                                                  | ~5–8                           | Amsterdam, Rotterdam                                                                          | ~150                         |
| Europe                     | Finland                                                                                                      | ~3–5                           | Helsinki                                                                                      | ~80                          |
| Europe                     | Switzerland / Austria / Sweden / Norway / Denmark / Belgium / Portugal / Greece / Poland / Czechia / Ireland | combined ~50–80                | Zürich, Vienna, Stockholm, Oslo, Copenhagen, Brussels, Lisbon, Athens, Warsaw, Prague, Dublin | ~1,500                       |
| Asia                       | Japan                                                                                                        | ~5–10                          | Tokyo (advanced facades), Osaka, Kyoto                                                        | ~250                         |
| Asia                       | South Korea                                                                                                  | ~3–5                           | Seoul                                                                                         | ~80                          |
| Asia                       | Taiwan                                                                                                       | 1 (named)                      | Taipei                                                                                        | ~25                          |
| Asia                       | Thailand                                                                                                     | 1 (named)                      | Bangkok                                                                                       | ~25                          |
| Asia                       | Indonesia                                                                                                    | 1 (named)                      | Jakarta                                                                                       | ~25                          |
| Asia                       | Malaysia                                                                                                     | 1 (named)                      | Kuala Lumpur                                                                                  | ~25                          |
| Asia                       | India                                                                                                        | ~3–6                           | New Delhi (icon set confirmed), Mumbai (likely)                                               | ~100                         |
| Asia                       | Turkey                                                                                                       | ~2–3                           | Istanbul (icon set confirmed)                                                                 | ~60                          |
| Oceania                    | Australia                                                                                                    | ~10–14                         | Sydney, Melbourne, Brisbane, Perth, Adelaide                                                  | ~300                         |
| Oceania                    | New Zealand                                                                                                  | ~2–3                           | Auckland, Wellington                                                                          | ~50                          |
| South America              | Brazil                                                                                                       | ~3–5                           | Rio de Janeiro (icon set confirmed), São Paulo                                                | ~100                         |
| South America              | Argentina / Chile / Colombia                                                                                 | combined ~3–5                  | Buenos Aires, Santiago, Bogotá (likely)                                                       | ~80                          |
| Africa                     | South Africa / Egypt / Morocco / Nigeria / Kenya                                                             | combined ~5–10 (sparse)        | (no specific Mapbox named-city confirmation found at investigation date)                      | ~80 (low confidence)         |
| **Totals (Mapbox-stated)** | **—**                                                                                                        | **370 cities**                 | —                                                                                             | **10,000+ models**           |

**This table satisfies R2 in form but not in confidence.** It must not ship to Party A as a deliverable until the authoritative inventory is extracted. Stage 1 spike Q-LM-1 (in `qa-document.md`) will replace every "Estimated" cell with a verified count.

**Critical product decision implied:** even an authoritative 10,000-row roster is **not browsable** from a hand-held phone. R5's "country-categorised landmark panel" requires a **curation step** — Party A and the CPO must agree which subset of the 10,000+ models gets first-class panel placement, which gets search-only placement, and which (if any) is excluded. Recorded as Q-CUR-1.

**Implication:** R2 is achievable but requires (a) a 3–5 day SDK-driven extraction spike at the start of Stage 1, (b) a curation policy decision from Party A before the panel IA can be designed, and (c) a re-extraction cadence (monthly? quarterly?) because Mapbox states the roster grows monthly.

**Evidence:**

- Mapbox blog "Now 370 Global Cities with 3D Landmarks in Mapbox Standard" — 10k+ models, 370 cities, named cities, monthly cadence. ([mapbox.com/blog/global-cities-3d-landmarks](https://www.mapbox.com/blog/global-cities-3d-landmarks))
- Mapbox blog "Detailed architecture and new design flexibility" — 8 advanced-facade cities. ([mapbox.com/blog/detailed-architecture-and-new-design-flexibility-enhance-the-latest-release-of-mapbox-standard](https://www.mapbox.com/blog/detailed-architecture-and-new-design-flexibility-enhance-the-latest-release-of-mapbox-standard))
- Mapbox blog "Landmark icons" — 6,500 icons across 450 cities. ([mapbox.com/blog/landmarks-like-never-before-meet-the-newest-icons-on-the-mapbox-basemap](https://www.mapbox.com/blog/landmarks-like-never-before-meet-the-newest-icons-on-the-mapbox-basemap))
- Mapbox API Reference, "Landmark Icons featureset" — `name`, `name_en`, `short_name`, `short_name_en` properties. ([docs.mapbox.com/map-styles/standard/api/](https://docs.mapbox.com/map-styles/standard/api/))

---

### Finding 3 — "Optimal viewing parameters" must be hand-curated; Mapbox does not provide them

**The five-tuple defining a "best wallpaper shot" of a 3D landmark is fully expressible by the Mapbox `CameraOptions` object** — Mapbox supports it natively and the SDK's `flyTo` / `easeTo` / `setCamera` methods consume it. The five fields are:

| Camera Field | Type         | Range                | Purpose                                                                         |
| ------------ | ------------ | -------------------- | ------------------------------------------------------------------------------- |
| `center`     | `Point`      | longitude × latitude | Geographic centre of the framed shot                                            |
| `zoom`       | `Double`     | 0.0 – 22.0           | Effective field of view; 16.5–18.5 is the typical "landmark hero" range         |
| `pitch`      | `Double`     | 0.0 – 85.0 degrees   | Tilt from straight-down ("upward viewing angle") — for 3D it is normally 55–75° |
| `bearing`    | `Double`     | 0.0 – 360.0 degrees  | Camera rotation ("best viewing orientation")                                    |
| `padding`    | `EdgeInsets` | px                   | Optional safe-area framing                                                      |

**The hard finding:** Mapbox does **not publish, expose, or compute** "optimal viewing parameters" for any of its 3D landmarks. Each landmark's photogenic camera is a **subjective cinematographic decision** — there is no API call to "give me the iconic Eiffel Tower shot". Apple's competitor experience (the "Detailed City Experience" feature consumed by `Mapper-Map Wallpaper`) ships a fixed, hand-curated camera per landmark; Apple's curators, not Apple's engine, define those frames.

**Three viable curation strategies (Stage 1 product decision, Q-VP-1):**

| Strategy                                 | Cost                   | Quality             | Time Estimate               | Recommended For                                         |
| ---------------------------------------- | ---------------------- | ------------------- | --------------------------- | ------------------------------------------------------- |
| **A — Manual hero curation (CDO-led)**   | High (designer time)   | Highest             | ~5–10 minutes per landmark  | The top 100–300 landmarks (panel hero set)              |
| **B — Algorithmic default per landmark** | Low (engineering only) | Acceptable, generic | ~1 sec per landmark (batch) | The remaining ~9,700 landmarks (search/random fallback) |
| **C — User-tunable defaults**            | Medium                 | Variable            | N/A                         | Power users (post-MVP)                                  |

The recommended Stage 1 strategy is **B as the universal floor + A overlaid for a curated Hero set of 100–300 landmarks**. The algorithmic floor uses each landmark's `landmark-icons` feature centroid as `center`, derives `bearing` from the prevailing street-grid orientation at that centre, fixes `pitch` at 65°, and `zoom` at 17.0. Studio-grade hero shots replace the algorithmic values for the curated set.

**Storage format proposal (for Stage 1 IDS / Stage 3 ADR — not a Stage 0 decision):**

```json
{
  "id": "lmk_eiffel_tower_paris_fr",
  "name_en": "Eiffel Tower",
  "name_local": "Tour Eiffel",
  "country": "FR",
  "city": "Paris",
  "camera": {
    "center": [2.2945, 48.8584],
    "zoom": 17.2,
    "pitch": 68.0,
    "bearing": 312.0,
    "padding": { "top": 96, "bottom": 96, "left": 32, "right": 32 }
  },
  "preferred_light": "dusk",
  "tags": ["wonder", "europe", "icon"]
}
```

**Implication:** R3 is implementable, but **the curation work is non-trivial** and is owned by the CDO in collaboration with the CPO at Stage 1. A "hero set" of 100–300 landmarks is a realistic and high-quality MVP scope; trying to hand-curate all 10,000+ would dwarf the engineering scope of the entire app and is not recommended.

**Evidence:**

- Mapbox `CameraOptions` reference, Maps SDK for Android v11. ([docs.mapbox.com/android/maps/api/latest/mapbox-maps-android/com.mapbox.maps/-camera-options/](https://docs.mapbox.com/android/maps/api/latest/mapbox-maps-android/com.mapbox.maps/-camera-options/))
- Apple's "Detailed City Experience" coverage (analogue to MAPAPER) — ships hand-curated cameras per landmark. ([idownloadblog.com/2023/03/17/landsmark-app-apple-maps-detailed-city-experiences/](https://www.idownloadblog.com/2023/03/17/landsmark-app-apple-maps-detailed-city-experiences/))

---

### Finding 4 — Real-time photography filters: AGSL is the right primary path; legacy fallback exists

**Three viable rendering pipelines for real-time filters layered over the live MapView:**

| Pipeline                                         | Min Android         | Surface                                | Performance       | Pros                                                                                            | Cons                                                         |
| ------------------------------------------------ | ------------------- | -------------------------------------- | ----------------- | ----------------------------------------------------------------------------------------------- | ------------------------------------------------------------ |
| **AGSL `RuntimeShader` + `RenderEffect`**        | API 33 (Android 13) | `graphicsLayer { renderEffect = ... }` | Native GPU, ~free | First-class Compose integration, no library dependency, GLSL-compatible shaders, hot-reloadable | Android 13+ only — older devices need a fallback path        |
| **GPUImage-Android (BoltEnglish/wasabeef)**      | API 21              | OpenGL ES `GLSurfaceView` overlay      | Native GPU        | Wide device coverage, large filter library, mature ecosystem                                    | Maintenance burden, surface-stacking complexity over MapView |
| **KraftShade (modern Kotlin OpenGL ES wrapper)** | API 23              | Compose-friendly OpenGL ES             | Native GPU        | Active maintenance, Kotlin-first, idiomatic API                                                 | Smaller community, less battle-tested at scale               |

**Recommended pipeline (Stage 3 ADR territory; Stage 0 pre-conclusion):** AGSL as the primary path with `minSdk = 33` strongly recommended. Justification:

1. **Mapbox's render output is a `Surface`-backed view that hosts an OpenGL/Vulkan context.** Layering an additional GPU pipeline on top is technically supported but expensive in engineering complexity. AGSL via `RenderEffect` operates one layer up — at the View / RenderNode hierarchy — and applies cleanly without conflicting with Mapbox's own GPU context.
2. **Compose ergonomics are dramatically better.** `Modifier.graphicsLayer { renderEffect = RenderEffect.createRuntimeShaderEffect(shader, "image").asComposeRenderEffect() }` is one line; the GPUImage equivalent requires custom `GLSurfaceView` plumbing.
3. **Filter library bootstrap is small.** GLSL shaders for the standard photography-enthusiast filter list (Vivid, Drama, Mono, Noir, Cinematic, Faded, Warm, Cool, Sepia, Bleach Bypass, Cross-Process, Tilt-Shift, Vignette, Film Grain) are well-known one- to three-screen GLSL files; porting them to AGSL is mechanical (Mapbox docs and Android Developers both confirm AGSL ⊂ GLSL for fragment-shader use).
4. **Android 13+ device share is comfortably above the modern Android baseline.** Per Google's Distribution dashboard convention as of mid-2026, Android 13+ covers >65% of active devices; many premium-targeted apps (which a photography-enthusiast wallpaper app implicitly is) already gate on this floor.

**The Android 13 floor is itself a Stage-1-blocking decision** (Q-MIN-1 in the Q&A doc). If Party A insists on `minSdk` < 33, the GPUImage pipeline is the fallback and Stage 3 must absorb that complexity.

**Recommended initial filter set (CDO-curated, locked at Stage 1):**

| #   | Filter Name     | Approximate Effect                      |
| --- | --------------- | --------------------------------------- |
| 1   | None / Original | Pass-through identity shader            |
| 2   | Vivid           | Saturation +25%, contrast +15%          |
| 3   | Drama           | Local-contrast clarity, slight desat    |
| 4   | Mono            | Luminance only (BT.709 weights)         |
| 5   | Noir            | Mono + heavy contrast + film grain      |
| 6   | Cinematic       | Orange-and-teal split-toning            |
| 7   | Faded           | Lifted blacks, reduced saturation       |
| 8   | Warm            | +tint toward 4000K                      |
| 9   | Cool            | +tint toward 7500K                      |
| 10  | Sepia           | Classic sepia matrix                    |
| 11  | Bleach Bypass   | Desaturated luminance overlay           |
| 12  | Cross-Process   | Blue shadows / yellow highlights curves |
| 13  | Tilt-Shift      | Vertical-band gaussian blur             |
| 14  | Vignette        | Radial darkening                        |

**Implication:** R4 is implementable on AGSL with engineering effort that is well-bounded. Final filter list is a CDO Stage 1 deliverable.

**Evidence:**

- Android Developers — "Using AGSL in your Android app" (`RuntimeShader`, `RenderEffect.createRuntimeShaderEffect`, Compose `graphicsLayer.renderEffect`). ([developer.android.com/develop/ui/views/graphics/agsl/using-agsl](https://developer.android.com/develop/ui/views/graphics/agsl/using-agsl))
- AGSL is GLSL-compatible at the fragment-shader level (Android 13+). ([infocusp.com/blogs/unleashing-the-power-of-agsl/](https://www.infocusp.com/blogs/unleashing-the-power-of-agsl/))

---

### Finding 5 — Single-Activity Compose IA is appropriate for R5

**The seven required surfaces (panel, random, search, history, filter, save, plus the always-visible map background) all behave naturally as overlays on a single map canvas.** None require a true full-screen page navigation; all are best modeled as transient bottom sheets, modal scrims, or floating action affordances over a persistent map surface.

**Recommended IA — Line Art Reference (Stage 0 · CDO: Yuki Tanaka-Chen · 2026-05-29):**

The UI line art samples for R5 have been extracted into a dedicated companion document: **[`ui-line-art.md`](./ui-line-art.md)**. That document contains the Overall Reference (six-state IA map) and four alternative design direction samples (A–D: Vertical FAB Stack, Speed-Dial FAB, Bottom Control Bar, Minimal Chrome / Gesture-First). The CDO will use those samples as input for the Stage 2 IDS deliverable.

**Compose primitives to be used (technology pre-discussion only — Stage 3 ADR territory):**

| Surface                     | Compose Primitive                                                       |
| --------------------------- | ----------------------------------------------------------------------- |
| Persistent map              | `MapboxMap { MapboxStandardStyle { ... } }` (Compose extension)         |
| Country-categorised panel   | `ModalBottomSheet` with grouped `LazyColumn`                            |
| Search                      | `ModalBottomSheet` containing `OutlinedTextField` + result `LazyColumn` |
| History                     | `ModalBottomSheet` with reverse-chronological `LazyColumn`              |
| Filter strip                | `LazyRow` with selection state in shared `ViewModel`                    |
| Random / Save / Switch      | Stacked `FloatingActionButton`s                                         |
| Onboarding (first-run only) | Separate Activity (`OnboardingActivity` → `MainActivity`)               |

**Onboarding scope (R5 carve-out):** Party A explicitly excludes onboarding from the single-Activity rule. We propose a 3-screen onboarding flow (Welcome → Permission rationale → "Pick a hero landmark") in a separate Activity, removed from the back-stack on completion. Locking on first launch via `DataStore` `Preferences` boolean.

**Implication:** R5 is implementable verbatim. The single-Activity discipline is enforced by giving every surface a `BottomSheet` / overlay container — no new Activities are introduced for the seven core surfaces.

**Evidence:**

- Android Developers — Single-Activity architecture pattern with Navigation Compose. ([developer.android.com/jetpack/compose/navigation](https://developer.android.com/jetpack/compose/navigation))
- Mapbox Maps SDK Compose Extension — `MapboxMap`, `MapboxStandardStyle` composables. ([docs.mapbox.com/android/maps/api/latest/mapbox-maps-android/com.mapbox.maps.extension.compose.style.standard/](https://docs.mapbox.com/android/maps/api/latest/mapbox-maps-android/com.mapbox.maps.extension.compose.style.standard/))

---

### Finding 6 — Save and Set as Wallpaper: two distinct Android API paths, both well-documented

**The single client phrase "Save and Set as Wallpaper" decomposes into two distinct Android operations**, both required:

#### 6a. Capture the framed shot

The captured image must be the **filtered map render**, not just the raw Mapbox surface. Two alternatives:

| Capture Method                               | Captures Mapbox? | Captures Filter Layer?           | Recommended For                   |
| -------------------------------------------- | ---------------- | -------------------------------- | --------------------------------- |
| `Snapshotter` (Mapbox off-screen renderer)   | ✅ Yes           | ❌ No (filter is outside Mapbox) | Headless server-side renders only |
| `PixelCopy` over the rendered View hierarchy | ✅ Yes           | ✅ Yes                           | **MAPAPER's correct path**        |

**Recommended approach:** `PixelCopy.request(window, bitmap, listener, handler)` against the foreground `Window` once the map has settled and the AGSL `RenderEffect` has been applied. This captures the composite of `MapView` + filter shader + any chrome the user wants in the wallpaper. The chrome stack should be hidden during capture (FAB stack, filter strip, top pill all `alpha = 0` for the duration of the snapshot).

#### 6b. Save to gallery (`MediaStore`) and/or set as wallpaper (`WallpaperManager`)

**Save to gallery (Android 10+ scoped storage compliant):**

```kotlin
val resolver = context.contentResolver
val values = ContentValues().apply {
    put(MediaStore.MediaColumns.DISPLAY_NAME, "MAPAPER_${timestamp}.png")
    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MAPAPER")
    put(MediaStore.MediaColumns.IS_PENDING, 1)
}
val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
resolver.openOutputStream(uri!!).use { os -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, os) }
values.clear()
values.put(MediaStore.MediaColumns.IS_PENDING, 0)
resolver.update(uri, values, null, null)
```

**Set as wallpaper:**

```kotlin
val manager = WallpaperManager.getInstance(context)
manager.setBitmap(
    bitmap,
    null,                          // visibleCropHint
    true,                          // allowBackup
    WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK,
)
```

**Permissions required:**

| Operation            | Manifest Permission                | Runtime Prompt?        | Notes                                                                                                 |
| -------------------- | ---------------------------------- | ---------------------- | ----------------------------------------------------------------------------------------------------- |
| Save to `MediaStore` | None on Android 10+                | No                     | Scoped storage; `WRITE_EXTERNAL_STORAGE` is no longer required for own-app inserts in `RELATIVE_PATH` |
| Set wallpaper        | `android.permission.SET_WALLPAPER` | No (normal-protection) | Granted at install                                                                                    |

**Wallpaper target choice (UX decision, Q-WP-1):**

Party A's brief says "Save and Set as Wallpaper" but does not specify whether to set Home, Lock, or both. The recommended default is **`FLAG_SYSTEM | FLAG_LOCK`** with a UI affordance (a small "Where?" picker) for users who want either-or.

**Aspect ratio handling (UX decision, Q-WP-2):**

Phone wallpapers are not always portrait — modern Android wallpapers often render across two home-screen pages (wider than tall). The capture must use a target dimension that satisfies `WallpaperManager.getDesiredMinimumWidth()` × `getDesiredMinimumHeight()` or risk Android resizing/cropping unpredictably.

**Implication:** R5's "Save and Set as Wallpaper" is implementable using stable, public, no-special-permission APIs. The two product decisions (where to set, how wide) can be locked at Stage 1.

**Evidence:**

- Android Developers — `WallpaperManager.setBitmap(Bitmap, Rect, Boolean, Int)` reference; `FLAG_SYSTEM`, `FLAG_LOCK`, `SET_WALLPAPER` permission. ([developer.android.com/reference/android/app/WallpaperManager](https://developer.android.com/reference/android/app/WallpaperManager))
- Android Developers — `MediaStore` scoped-storage write pattern with `IS_PENDING` and `RELATIVE_PATH`. ([developer.android.com/training/data-storage/shared/media](https://developer.android.com/training/data-storage/shared/media))
- Mapbox `Snapshotter` Android reference. ([docs.mapbox.com/android/maps/api/latest/mapbox-maps-android/com.mapbox.maps/-snapshotter/](https://docs.mapbox.com/android/maps/api/latest/mapbox-maps-android/com.mapbox.maps/-snapshotter/))

---

### Finding 7 — Project / package / Gradle baseline (R6)

The R6 brief specifies project name **`MAPAPER`** and package name **`io.dev.mapaper`**. Recommended Stage 1 pinning (subject to Stage 3 ADR confirmation):

> **⚠️ Version Amendment (2026-05-30):** Mapbox Maps SDK for Android v11.22.0 was the latest GA
> release on the research date (2026-04-16). v11.24.3 is now the current GA release per the official
> Mapbox documentation. The Mapbox SDK rows in the table below have been updated to v11.24.3.
> References to v11.22.0 elsewhere in this report (Executive Summary, Finding 1, session log) are
> accurate research-date facts and are preserved as-is.

| Setting                     | Recommended Value                          | Rationale                                                                     |
| --------------------------- | ------------------------------------------ | ----------------------------------------------------------------------------- |
| `applicationId`             | `io.dev.mapaper`                           | Per Party A specification                                                     |
| `namespace`                 | `io.dev.mapaper`                           | Match `applicationId`                                                         |
| Project / Studio name       | `MAPAPER`                                  | Per Party A specification                                                     |
| `compileSdk`                | 35 (Android 15)                            | Latest stable; required by latest AndroidX libraries                          |
| `targetSdk`                 | 35                                         | Google Play 12-month target-SDK rule                                          |
| `minSdk`                    | **33 (Android 13)** _strongly recommended_ | Enables AGSL primary path; >65% device coverage as of mid-2026                |
| Kotlin                      | 2.0.x with K2 compiler                     | Required by current Compose Compiler plugin                                   |
| Compose BOM                 | Latest stable                              | Single coordinated upgrade unit                                               |
| AGP                         | 8.7+                                       | Pairs with Kotlin 2.0 + JDK 17                                                |
| Gradle wrapper              | 8.10+                                      | Pairs with AGP 8.7+                                                           |
| JDK toolchain               | 17                                         | AGP 8.7 baseline                                                              |
| Mapbox Maps SDK for Android | `com.mapbox.maps:android:11.24.3`          | Latest GA release (updated 2026-05-30; v11.22.0 was current at research date) |
| Mapbox Compose extension    | `com.mapbox.maps:android-compose:11.24.3`  | Required for `MapboxMap`/`MapboxStandardStyle` composables                    |
| Hilt                        | Latest stable                              | DI per `kofi-asante-mensah` android-implementation skill                      |

The exact pinned versions are a Stage 3 (TSD/ADR) decision and require the CTO's and CIO's technical-selection deliverables.

**Implication:** R6 is satisfied by these settings. No technical risk.

---

### Finding 8 — Cross-cutting: legal, security, and commercial posture

Three pre-Stage-1 risks are surfaced; none is a project-killer, but each must be resolved before the SRD or PRD is signed.

#### 8a. CLO findings — Mapbox commercial / licensing exposure

| Concern                                                               | Status                                                                                                                                                                              | Action Owner / Stage                              |
| --------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------- |
| Mapbox MAU billing (Mapbox bills Party A by Maps-SDK MAUs)            | Party A pays directly                                                                                                                                                               | Confirm in Stage 1 contract                       |
| Mapbox ToS — non-vehicle-related Licensed Application                 | Compliant (MAPAPER is non-vehicle)                                                                                                                                                  | CLO Stage 1 sign-off                              |
| Mapbox-attribution requirement (logo, "© Mapbox", "© OSM")            | **Required and non-negotiable**                                                                                                                                                     | CDO IDS — Stage 2; CLO Stage 1                    |
| Captured / saved imagery licence chain to End User                    | Mapbox ToS permits End-User redistribution of map imagery as part of an app feature, but contains carve-outs (no use as base data for training another map, no bulk redistribution) | CLO to draft Party A's user-facing T&Cs — Stage 1 |
| OSM data attribution                                                  | Required wherever map shows OSM-derived data                                                                                                                                        | CDO IDS — Stage 2                                 |
| Party A vs. our company contractual liability for Mapbox-token misuse | Open                                                                                                                                                                                | CLO drafts SOW clause — Stage 1                   |

**Recommended Stage 1 actions:** CLO authors a Mapbox-attribution checklist for Stage 2 IDS, drafts the Party A SOW clause around Token-confidentiality and pass-through Mapbox ToS obligations, and confirms with Party A that they accept the Mapbox MAU billing relationship directly.

#### 8b. CSO findings — Security pre-screen

| Asset                               | Threat                                                | Mitigation                                                                                                                                                                                                           |
| ----------------------------------- | ----------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Mapbox Access Token                 | Token theft → unauthorised MAU consumption            | (i) Stored at build time as a Gradle property, never committed; (ii) URL-restricted at the Mapbox account; (iii) injected via `BuildConfig`; (iv) rotated quarterly per CSO's `application-security-hardening` skill |
| Mapbox tile cache & landmark assets | Tampering / file-swapping                             | Stored under `getFilesDir()` (private, sandboxed); SDK-managed; no additional defence required                                                                                                                       |
| `WallpaperManager` API surface      | Malicious wallpaper-poisoning                         | The `SET_WALLPAPER` permission is normal-protection — no runtime prompt; no PII flows; no additional risk                                                                                                            |
| `MediaStore` writes                 | Unrestricted sibling-app access                       | Scoped-storage `RELATIVE_PATH` confines to `Pictures/MAPAPER/`; user can clear via system Files app                                                                                                                  |
| User location (R3 implied)          | **Not collected** (Stage 0 design assumes no GPS use) | If Party A later requires "show landmarks near me", `ACCESS_COARSE_LOCATION` must be added at Stage 1 (Q-LOC-1)                                                                                                      |
| Crash / telemetry / analytics       | Re-identification risk                                | If any analytics SDK is added, CSO + CLO co-sign at Stage 1 SRD; Mapbox's own telemetry is on-by-default and must be addressed (CSO Q-TEL-1)                                                                         |

The OWASP MASVS pre-screen is **provisionally green** — MAPAPER as briefed has no auth, no PII upload, no payment data, and a single trusted SDK dependency. Full SRD authorship is the CSO's Stage 1 deliverable.

#### 8c. CIO findings — Vendor & version posture

| Concern                                                             | Pre-Stage-3 Reading                                                                                                                     |
| ------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------- |
| Mapbox vs. alternatives (Google Maps, MapLibre, ArcGIS, Apple Maps) | Brief is unambiguous — Mapbox Standard is a hard requirement. Alternative-evaluation is **not** in Stage 0 scope per Party A's R1.      |
| Mapbox v11 line stability                                           | v11.0.0 was the v11 GA in 2024; v11.24.3 (current) reflects 24 minor versions of incremental refinement — stability posture is healthy. |
| Mapbox lock-in risk                                                 | High by design — every Stage-3 ADR will hard-couple to Mapbox. Stage 3 must explicitly accept this lock-in (CIO authors the rationale). |
| Mapbox roadmap risk                                                 | Mapbox publishes monthly cadence and a public CHANGELOG; CIO recommends quarterly version-evaluation as part of Stage 11 Live Ops.      |

**Implication:** No commercial, legal, or security blocker has been identified. All flagged items become Stage 1 / Stage 3 tasks owned by named agents.

**Evidence:**

- Mapbox Pricing — MAU-based billing structure, no PII tracking. ([docs.mapbox.com/accounts/guides/pricing/](https://docs.mapbox.com/accounts/guides/pricing/), [docs.mapbox.com/android/maps/guides/pricing/](https://docs.mapbox.com/android/maps/guides/pricing/))
- Mapbox Terms of Service — Non-exclusive licence, attribution requirements. ([mapbox.com/legal/tos](https://www.mapbox.com/legal/tos))

---

### Finding 9 — Performance envelope (CTO pre-SRD reading)

The wallpaper use case is unusual for a maps app: the user expects a near-cinematic 3D scene at full quality, but they expect it to **idle, not navigate**. The CTO's pre-SRD performance reading:

| Metric                                       | Stage 0 Pre-Target | Owner of Final Number            |
| -------------------------------------------- | ------------------ | -------------------------------- |
| Cold-start to first interactive map frame    | ≤ 2.5 s            | CTO + Android Lead — Stage 1 SRD |
| Sustained FPS while idle on a landmark       | ≥ 55 FPS @ 1080p   | CTO — Stage 7 testing            |
| FPS during filter switch                     | ≥ 45 FPS           | CTO — Stage 7 testing            |
| Save+set wallpaper round-trip                | ≤ 1.5 s            | CTO + Android Lead — Stage 1 SRD |
| Battery drain at 60 s idle on landmark       | ≤ 2% / 10 min      | CTO — Stage 7 testing            |
| Network use per landmark switch (warm cache) | ≤ 500 KB           | CTO — Stage 7 testing            |
| APK size (release, R8 minified)              | ≤ 35 MB            | CTO — Stage 7 testing            |

These numbers are **CTO-authored placeholders for Stage 1 SRD authorship**, not commitments. Final SLOs are SRD content.

---

### Finding 10 — Architectural reversibility / Stage 3 lock pre-screen (Senior Software Architect)

Per `AGENTS.md` § 4.4 pipeline rule "Technology Decision Lock at Stage 3", no technology decision can be edited at Stage 4 — any change requires a full Stage 3 re-entry. The Senior Software Architect's review of which decisions in this report are reversible vs. irreversible after Stage 3 lock:

| Decision                                            | Reversibility After Stage 3 Lock                                          | Mitigation                                                                           |
| --------------------------------------------------- | ------------------------------------------------------------------------- | ------------------------------------------------------------------------------------ |
| Mapbox Standard as base map                         | ❌ Effectively irreversible                                               | Lock with full ADR rationale + Stage 1 alternative-rejection record                  |
| Single-Activity Compose architecture                | ⚠️ Reversible only at large cost                                          | Validate via Stage 2 prototype before Stage 3 ADR                                    |
| AGSL primary filter pipeline                        | ✅ Reversible — fallback to GPUImage                                      | Keep filter layer behind a `FilterEngine` abstraction                                |
| `minSdk = 33`                                       | ⚠️ Lowering later is straightforward; raising later is a Stage 3 re-entry | Decide at Stage 1 with Party A's signed acknowledgement of device-coverage trade-off |
| Hand-curated viewing-parameter format (JSON schema) | ⚠️ Schema migration is non-trivial                                        | Validate format with 5 sample landmarks at Stage 2                                   |
| Local-only history & filter-state storage           | ✅ Reversible (DataStore → cloud)                                         | Behind a `HistoryStore` abstraction                                                  |

**Implication:** The Stage 3 lock is acceptable for MAPAPER provided the AGSL fallback abstraction and the `FilterEngine`/`HistoryStore` abstractions are in the Stage 3 ADR set.

---

## Analysis

### Interpretation of Findings

Across all six client requirements and the four cross-cutting concerns, MAPAPER is technically feasible and commercially low-risk. The strongest finding is also the most constraining: **Mapbox is the design**. R1 explicitly names Mapbox; R2 implicitly relies on Mapbox's specific landmark roster; R3 consumes Mapbox's `CameraOptions` shape. There is essentially no part of MAPAPER that would survive the substitution of Mapbox with another vendor without re-doing the brief. Stage 3 must therefore not waste cycles on alternative-evaluation; it must instead invest those cycles in (a) abstracting the seams that **could** become reversible later (filter engine, storage, viewing-parameter schema), and (b) producing the most defensible Mapbox-version-pinning ADR possible.

The two requirements that look "easy" but are actually research-bound are R2 and R3. The phrase "ascertain the total number of 3D landmark models currently available in the latest version of Mapbox" was the single most important phrase in Party A's brief, and the honest answer is "Mapbox tells us 10,000+ in 370 cities, but the only definitive list lives inside the Mapbox vector tiles and can only be enumerated at runtime against a paid token". Until Party A delivers their token and we run the extraction spike, **the country-grouped table in Finding 2 must be presented as a Stage 0 estimate, not a Stage 1 deliverable**. Failing to make this distinction explicit to Party A would set up an avoidable Stage 6 architecture review failure.

The R5 single-Activity rule is unusually disciplined for a consumer mobile brief, and it works in this app's favour. A wallpaper app benefits from a persistent background canvas — it is essentially the only kind of consumer app where "always one screen, always the same screen" is a feature, not a constraint. The Compose `BottomSheet` + FAB stack pattern executes this beautifully.

The R4 "real-time filter rendering" requirement is where the Android-version baseline becomes load-bearing. The decision to set `minSdk = 33` is the single most consequential choice between this report and Stage 1, because (a) it cleanly enables AGSL as the primary path, (b) it commits to a smaller-but-richer device population (premium photography enthusiasts overlap heavily with newer-device owners), and (c) it dramatically reduces Stage 3 ADR complexity. The CIO and CPO must confirm Party A is comfortable with this trade-off before Stage 1 begins.

### Trade-offs Identified

| Trade-off                        | Option A (Recommended)                                       | Option B (Fallback)                                 |
| -------------------------------- | ------------------------------------------------------------ | --------------------------------------------------- |
| `minSdk` floor                   | 33 (Android 13) — AGSL primary, simpler Stage 3              | 26 (Android 8) — GPUImage primary, broader reach    |
| Landmark curation scope          | 100–300 hand-curated heroes + algorithmic floor for the rest | All 10,000+ algorithmic + no hand curation          |
| Initial filter library           | 14 hand-tuned shaders                                        | 4–6 minimum-viable shaders                          |
| Wallpaper target                 | Both home + lock                                             | User picker only                                    |
| Time-of-day light-preset cadence | Update every 60 s (smooth)                                   | Update on launch only (deterministic)               |
| Local landmark roster refresh    | Quarterly extraction at our cost                             | Per-release extraction tied to Mapbox version bumps |

### Risks and Limitations

1. **Mapbox roster volatility.** Mapbox adds landmarks monthly. A landmark in our hand-curated set today may have its model changed by Mapbox tomorrow (e.g., a more detailed mesh, a new bearing convention). Mitigation: the curated viewing parameters store the landmark by `id` plus `landmark-icons` feature properties, with a Stage-11 ops job that re-validates the curation every quarter.
2. **Token leakage.** The Mapbox Access Token, even with URL restrictions, can be extracted from a decompiled APK. Mitigation: Mapbox supports temporary scoped tokens; CSO Stage 1 SRD will require server-side token issuance if Party A wants stronger protection. Stage 0 reading: acceptable for an MVP without auth.
3. **AGSL device variance.** AGSL is well-supported on Android 13+ but a small minority of devices (low-end Mediatek, some early Android-13 OEM skins) have flaky `RenderEffect` chain behaviour. Mitigation: Stage 7 device-farm testing on the lower decile of supported devices.
4. **Wallpaper aspect-ratio mismatch.** Modern Android home-screen wallpapers may render at unexpected aspect ratios (parallax, foldables, lock-screen vs. always-on). Mitigation: capture at `getDesiredMinimumWidth/Height()` and respect those values.
5. **Mapbox v11 line drift.** v11 has been GA since 2024; v12 is plausibly on the horizon. Mitigation: pin v11.24.3 with `strictly` constraint and CIO-led re-evaluation at Stage 11.
6. **Estimated landmark counts in this report.** The country-grouped table in Finding 2 is an upper-bound estimate; **it must not be presented to Party A as authoritative until the Stage 1 spike replaces it**.

---

## Recommendations

### Primary Recommendation

**Approve this Stage 0 investigation and proceed to Stage 1 (Requirements → PRD + SRD).** All six client requirements are technically achievable. The high-priority Stage 1 actions are:

1. **CPO authors the PRD** consuming this report's findings, with explicit Stage 1 placeholders for the open questions in `qa-document.md`.
2. **CSO authors the SRD** addressing the eight items in Finding 8b plus Mapbox-token confidentiality.
3. **CLO drafts the Mapbox-attribution checklist and Party-A SOW exhibit** addressing Finding 8a.
4. **Run Spike Q-LM-1 (3–5 days, Android Lead-led)** to extract the authoritative `landmark-icons` country-grouped roster. Replaces Finding 2's estimated table.
5. **Run Spike Q-VP-1 (5–10 days, CDO-led + Android Lead support)** to hand-curate the first 100–300 hero landmark viewing parameters and validate the JSON schema.
6. **Confirm `minSdk = 33` with Party A** (Q-MIN-1) — this is the single most schedule-shaping decision still open.

### Secondary Recommendations

1. **Stage 0 → Stage 1 hand-off package.** Bundle this report, the `qa-document.md`, and the answers Party A provides into a single Stage 1 entry packet. Per `core-component-00/multi-agent-engineering/fundamentals/git-worktree-orchestration.md` and the Context Handoff Protocol, this packet uses the **Scoped** tier (full research scope but no internal CC-00 implementation context).
2. **Engage CDO for Stage 2 prototype scope-of-work** in parallel with Stage 1, so the prototype can begin within 48 h of PRD lock.
3. **Reserve a Stage 3 ADR slot** for "Filter Engine abstraction (AGSL primary, GPUImage fallback)" so that the AGSL device-variance risk is owned, not implicit.
4. **Reserve a Stage 11 (Live Ops) recurring task** for "Mapbox version evaluation" — owned by the CIO at quarterly cadence.
5. **Do not commit any code on `company/dev/mapaper`** beyond this research report until Party A signs off on the Stage 0 deliverable. Per `AGENTS.md` § 9 Rule 4, advancing to Stage 5 (Software Development) before Stage 4 lock is a pipeline violation.

### Implementation Priority

| Recommendation                                          | Priority | Effort        | Impact | Owner              | Stage |
| ------------------------------------------------------- | -------- | ------------- | ------ | ------------------ | ----- |
| Spike Q-LM-1 — authoritative landmark roster extraction | P0       | 3–5 days      | High   | Android Lead       | 1     |
| Confirm `minSdk = 33` with Party A                      | P0       | 1 day         | High   | CPO + Party A      | 1     |
| PRD authorship                                          | P0       | 5–10 days     | High   | CPO                | 1     |
| SRD authorship                                          | P0       | 5–7 days      | High   | CSO                | 1     |
| Mapbox-attribution checklist + SOW exhibit              | P0       | 2–4 days      | High   | CLO                | 1     |
| Spike Q-VP-1 — hand-curated hero viewing parameters     | P1       | 5–10 days     | High   | CDO + Android Lead | 1–2   |
| Filter engine abstraction draft                         | P1       | 2 days        | Medium | Senior Architect   | 3     |
| Performance envelope SLOs in SRD                        | P1       | 1 day         | Medium | CTO                | 1     |
| Mapbox-version evaluation cadence                       | P2       | 0.5 day setup | Low    | CIO                | 11    |

### Next Steps

1. **Submit this report to the CEO and Party A for review.** This is the Stage 0 deliverable.
2. **Resolve the 20 questions in `qa-document.md`.** Each question has a recommended option; Party A's signature converts each to a Stage 1 input.
3. **Once the report is signed, the CPO is unblocked to begin PRD authorship** (Stage 1 entry).
4. **No code, no architecture, no design beyond this report is to be produced before user approval.**

---

## References

### Internal Documentation

- `AGENTS.md` — Workspace orientation, authority hierarchy, pipeline rules
- `company/library/overview/pipeline.md` — 13-stage company development pipeline
- `company/library/overview/personnel.md` — Personnel roster cited in §Methodology
- `telescope/README.md` — Telescope archive policy and lifecycle
- `telescope/template/research-report.md` — Source template for this document
- `telescope/template/qa-document.md` — Source template for the companion `qa-document.md`
- `core-component-00/multi-agent-engineering/fundamentals/git-worktree-orchestration.md` — Branch isolation pattern for Stage 5+ work
- `core-component-00/multi-agent-engineering/implementations/handoff_packet.py` — Three-tier Context Handoff Protocol
- `core-component-00/agent-systems-engineering/governance/compliance-standard.md` — ASE compliance pre-screen
- Agent profiles (read in §Methodology):
  - `company/departments/product-management/supervisor/chief-product-officer/agent/profile.md`
  - `company/departments/research-develop/supervisor/chief-technology-officer/agent/profile.md`
  - `company/departments/cyberspace-security/supervisor/chief-information-officer/agent/profile.md`
  - `company/departments/cyberspace-security/supervisor/chief-security-officer/agent/profile.md`
  - `company/departments/brand-design/supervisor/chief-design-officer/agent/profile.md`
  - `company/departments/legal/supervisor/chief-legal-officer/agent/profile.md`
  - `company/departments/research-develop/team/supervisors/android-development-lead/kofi-asante-mensah/agent/profile.md`
  - `company/departments/research-develop/team/supervisors/senior-software-architect/dr-elena-rostova/agent/profile.md`

### External Sources — Mapbox

- Mapbox Standard Style — Configuration & guides. <https://docs.mapbox.com/map-styles/standard/guides/>
- Mapbox Standard Style — API Reference (configuration property version-availability matrix). <https://docs.mapbox.com/map-styles/standard/api/>
- Mapbox Maps SDK for Android — Migrate to v11. <https://docs.mapbox.com/android/maps/guides/migrate-to-v11/>
- Mapbox Maps SDK for Android — Work with the Standard style example. <https://docs.mapbox.com/android/maps/examples/work-with-the-standard-style/>
- Mapbox Maps SDK for Android — `MapboxStandardStyle` Compose composable reference. <https://docs.mapbox.com/android/maps/api/latest/mapbox-maps-android/com.mapbox.maps.extension.compose.style.standard/-mapbox-standard-style.html>
- Mapbox Maps SDK for Android — `Snapshotter` reference. <https://docs.mapbox.com/android/maps/api/latest/mapbox-maps-android/com.mapbox.maps/-snapshotter/>
- Mapbox Maps SDK for Android — Pricing (MAU model). <https://docs.mapbox.com/android/maps/guides/pricing/>
- Mapbox — Pricing by products. <https://docs.mapbox.com/accounts/guides/pricing/>
- Mapbox — Terms of Service. <https://www.mapbox.com/legal/tos>
- Mapbox blog — "Now 370 Global Cities with 3D Landmarks in Mapbox Standard". <https://www.mapbox.com/blog/global-cities-3d-landmarks>
- Mapbox blog — "Detailed architecture and new design flexibility enhance the latest release of Mapbox Standard". <https://www.mapbox.com/blog/detailed-architecture-and-new-design-flexibility-enhance-the-latest-release-of-mapbox-standard>
- Mapbox blog — "Landmarks like never before: meet the newest icons on the Mapbox basemap". <https://www.mapbox.com/blog/landmarks-like-never-before-meet-the-newest-icons-on-the-mapbox-basemap>
- Mapbox blog — "Mapbox Standard: The Most Customizable 3D Basemap Yet". <https://www.mapbox.com/blog/from-vision-to-precision-the-next-evolution-of-mapbox-standard-is-here>
- Mapbox developers landing page (per Party A R1). <https://www.mapbox.com/developers>
- Mapbox `mapbox-maps-android` `CHANGELOG.md`. <https://github.com/mapbox/mapbox-maps-android/blob/main/CHANGELOG.md>

### External Sources — Android Platform

- Android Developers — `WallpaperManager`. <https://developer.android.com/reference/android/app/WallpaperManager>
- Android Developers — `MediaStore` (scoped storage write pattern). <https://developer.android.com/training/data-storage/shared/media>
- Android Developers — Using AGSL in your Android app. <https://developer.android.com/develop/ui/views/graphics/agsl/using-agsl>
- Android Developers — `RuntimeShader`. <https://developer.android.com/reference/android/graphics/RuntimeShader>
- Android Developers — `RenderEffect.createRuntimeShaderEffect`. <https://developer.android.com/reference/android/graphics/RenderEffect>
- Android Developers — `PixelCopy`. <https://developer.android.com/reference/android/view/PixelCopy>
- Android Developers — Navigation Compose. <https://developer.android.com/jetpack/compose/navigation>

### External Sources — Competitor Reference (R-context only)

- Apple App Store — Mapper-Map Wallpaper (the iOS app named in Party A's brief). <https://apps.apple.com/cn/app/mapper-3d%E5%9C%B0%E5%9B%BE%E5%A3%81%E7%BA%B8/id6740334291> · US listing: <https://apps.apple.com/us/app/mapper-map-wallpaper/id6740334291>
- iDownloadBlog — "The Landmarks app lets you explore all Apple Maps 3D models" (background on the curated-landmark UX pattern). <https://www.idownloadblog.com/2023/03/17/landsmark-app-apple-maps-detailed-city-experiences/>

### Related Work

- Stage 0 → Stage 1 transition rules — `company/library/overview/pipeline.md` § Stage 1
- ASE Compliance Standard — `core-component-00/agent-systems-engineering/governance/compliance-standard.md`

---

## Appendices

### Appendix A — Mapbox Standard configuration cheat-sheet for MAPAPER

| Property                    | Type      | MAPAPER Value(s)                                                       | Mapbox Android v11 Availability |
| --------------------------- | --------- | ---------------------------------------------------------------------- | ------------------------------- |
| `lightPreset`               | `String`  | `day` / `dawn` / `dusk` / `night` (auto)                               | v11.0.0                         |
| `theme`                     | `String`  | `default`                                                              | v11.5.1                         |
| `show3dObjects`             | `Boolean` | `true`                                                                 | v11.5.2                         |
| `show3dBuildings`           | `Boolean` | `true`                                                                 | v11.17.0                        |
| `show3dLandmarks`           | `Boolean` | `true`                                                                 | v11.17.0                        |
| `show3dTrees`               | `Boolean` | `true`                                                                 | v11.17.0                        |
| `show3dFacades`             | `Boolean` | `true` (where supported, 8 cities)                                     | v11.17.0                        |
| `showLandmarkIcons`         | `Boolean` | `true` at low zoom, `false` at high zoom (smooth handoff to 3D models) | v11.11.0                        |
| `showLandmarkIconLabels`    | `Boolean` | `false` (chrome-free wallpaper aesthetic)                              | v11.11.0                        |
| `showPlaceLabels`           | `Boolean` | `false`                                                                | v11.0.0                         |
| `showPointofInterestLabels` | `Boolean` | `false`                                                                | v11.0.0                         |
| `showRoadLabels`            | `Boolean` | `false`                                                                | v11.0.0                         |
| `showTransitLabels`         | `Boolean` | `false`                                                                | v11.0.0                         |

### Appendix B — Sample landmark viewing-parameter records

```json
[
  {
    "id": "lmk_eiffel_tower_paris_fr",
    "name_en": "Eiffel Tower",
    "name_local": "Tour Eiffel",
    "country": "FR",
    "city": "Paris",
    "camera": {
      "center": [2.2945, 48.8584],
      "zoom": 17.2,
      "pitch": 68.0,
      "bearing": 312.0,
      "padding": { "top": 96, "bottom": 96, "left": 32, "right": 32 }
    },
    "preferred_light": "dusk",
    "tags": ["icon", "europe", "wonder"]
  },
  {
    "id": "lmk_statue_of_liberty_newyork_us",
    "name_en": "Statue of Liberty",
    "name_local": "Statue of Liberty",
    "country": "US",
    "city": "New York",
    "camera": {
      "center": [-74.0445, 40.6892],
      "zoom": 17.0,
      "pitch": 60.0,
      "bearing": 220.0,
      "padding": { "top": 96, "bottom": 96, "left": 32, "right": 32 }
    },
    "preferred_light": "dawn",
    "tags": ["icon", "north-america", "wonder"]
  },
  {
    "id": "lmk_buckingham_palace_london_uk",
    "name_en": "Buckingham Palace",
    "name_local": "Buckingham Palace",
    "country": "GB",
    "city": "London",
    "camera": {
      "center": [-0.1419, 51.5014],
      "zoom": 16.8,
      "pitch": 55.0,
      "bearing": 90.0,
      "padding": { "top": 96, "bottom": 96, "left": 32, "right": 32 }
    },
    "preferred_light": "day",
    "tags": ["icon", "europe", "royalty"]
  },
  {
    "id": "lmk_arc_de_triomphe_paris_fr",
    "name_en": "Arc de Triomphe",
    "name_local": "Arc de Triomphe",
    "country": "FR",
    "city": "Paris",
    "camera": {
      "center": [2.295, 48.8738],
      "zoom": 17.5,
      "pitch": 62.0,
      "bearing": 230.0,
      "padding": { "top": 96, "bottom": 96, "left": 32, "right": 32 }
    },
    "preferred_light": "dusk",
    "tags": ["icon", "europe", "monument"]
  }
]
```

> **All Appendix B records are illustrative samples** authored by Dr. Vance + CDO + Android Lead during Stage 0; final values are produced by Spike Q-VP-1.

### Appendix C — Time-of-day → light-preset reference implementation

```kotlin
fun lightPresetFor(now: ZonedDateTime): String = when (now.hour) {
    in 5..6   -> "dawn"
    in 7..17  -> "day"
    in 18..19 -> "dusk"
    else      -> "night"
}

@Composable
fun rememberAutoLightPreset(): State<String> {
    val state = remember { mutableStateOf(lightPresetFor(ZonedDateTime.now())) }
    LaunchedEffect(Unit) {
        while (isActive) {
            state.value = lightPresetFor(ZonedDateTime.now())
            delay(60_000L)
        }
    }
    return state
}
```

This is illustrative. Final code lives in Stage 5 (Software Development) and conforms to the Stage 4 implementation plan.

### Appendix D — AGSL filter shader skeleton

```glsl
// Vivid filter — illustrative AGSL fragment shader
uniform shader image;
uniform float saturation;
uniform float contrast;

half4 main(float2 fragCoord) {
    half4 c = image.eval(fragCoord);
    half3 rgb = c.rgb;
    half luma = dot(rgb, half3(0.2126, 0.7152, 0.0722));
    half3 desat = half3(luma);
    half3 sat   = mix(desat, rgb, saturation);
    half3 con   = (sat - half3(0.5)) * contrast + half3(0.5);
    return half4(con, c.a);
}
```

This is illustrative. Final shader library is a Stage 5 deliverable owned by the Android Lead with CDO color sign-off.

### Appendix E — Pipeline-stage map for MAPAPER

| Stage | Title                                            | MAPAPER-Specific Owner / Deliverable                                                                       | User Approval? |
| ----- | ------------------------------------------------ | ---------------------------------------------------------------------------------------------------------- | -------------- |
| 0     | Problem Validation                               | **THIS REPORT** — Dr. Elias Vance + multi-agent panel                                                      | ❌             |
| 1     | Requirements → PRD + SRD                         | CPO authors PRD; CSO authors SRD; CLO + CIO contribute exhibits                                            | ✅             |
| 2     | PRD → Web Prototype + IDS                        | CDO leads (mobile prototype substituted for web prototype since MAPAPER is mobile-only)                    | ✅             |
| 3     | Prototype → UML Engineering Package              | CTO + Senior Architect; ADRs for Mapbox lock-in, single-Activity, AGSL filter-engine, viewing-param schema | ✅             |
| 4     | UML → Implementation Plan + Gantt                | CTO; android-development-lead supports implementation breakdown                                            | ✅             |
| 5     | Plan → Software Development                      | Kofi Asante-Mensah (Android Lead) + 1–2 senior Android engineers                                           | ❌             |
| 6     | Development → Arch. & Conformance Review         | Full review panel per `AGENTS.md` § 4.4                                                                    | ✅             |
| 7     | Arch. Review → Automated Testing                 | CTO + Test Lead (Priscilla Oduya); SDET Mobile (Ananya Krishnan)                                           | ✅             |
| 8     | Testing → Integrity Verification                 | Full C-suite, Trim-to-Pass forbidden                                                                       | ❌             |
| 9     | Integrity Verification → Translation Production  | CTO-L if Q12 (localization) is answered "yes"                                                              | ❌             |
| 9.5   | Internal Dogfood                                 | VP Quality (Aisha Patel)                                                                                   | ❌             |
| 10    | Translation Production → Release Readiness Check | CTO + User                                                                                                 | ✅             |
| 11    | Live Operations (continuous)                     | VP Platform — Mapbox version evaluation, landmark roster refresh                                           | ⚠️ QBR         |

---

## Research Log

### 2026-05-28 (single-day investigation)

- **09:00 — Workspace orientation.** Read `AGENTS.md`, `telescope/README.md`, both telescope templates, `company/library/overview/personnel.md` to confirm Stage 0 scope, agent activation protocol, and report template structure.
- **09:30 — Branch creation.** Created `company/dev/mapaper` from `master` per CEO authorization in the Stage 0 brief.
- **10:00 — Multi-agent activation.** Read `agent/profile.md` for CPO, CTO, CIO, CSO, CDO, CLO, Android Lead, and Senior Software Architect before producing any content under their authority.
- **11:00 — Mapbox technical research.** Confirmed Standard style 4 light presets (`day`/`dawn`/`dusk`/`night`) since v11.0.0; confirmed 10,000+ 3D landmarks across 370 cities; confirmed `show3dLandmarks` available since v11.17.0; confirmed v11.22.0 GA on 2026-04-16; confirmed `Snapshotter` API and Compose `MapboxStandardStyle` extension.
- **11:30 — Mapbox commercial research.** Confirmed MAU billing model and Terms-of-Service framework. CLO pre-screen completed.
- **12:00 — Android platform research.** Confirmed `WallpaperManager.setBitmap` flow, `MediaStore` scoped-storage write pattern, AGSL availability matrix (Android 13+), and PixelCopy capture path.
- **12:30 — Competitor reference.** Reviewed `Mapper-Map Wallpaper` App Store listing (the iOS app named in Party A's brief). Confirmed it is iOS-only and uses Apple Maps, not Mapbox — therefore not a direct technical competitor but a confirmed product-shape reference.
- **13:00 — Country-grouped landmark synthesis.** Authored Finding 2 best-effort table from Mapbox's published coverage policy and named-city statements; explicitly flagged as Stage-0 estimate pending Stage 1 spike Q-LM-1.
- **14:00 — Findings authorship.** Drafted Findings 1–10.
- **15:30 — Analysis, Recommendations, References, Appendices.** Authored. Cross-checked all CC-00 / company-pipeline references against `AGENTS.md`.
- **17:00 — `qa-document.md` authorship.** Migrated open questions from research log into the companion document; removed any duplication from this report.
- **17:30 — Prettier formatting + final review.** Ran Prettier; reviewed against the `telescope/template/research-report.md` section list for completeness.

---

## Open Questions

> **All open questions raised during this investigation have been migrated to the companion document `qa-document.md` in this same folder, per the workflow defined in `telescope/README.md` § Q&A Document Workflow.** This research report's findings and recommendations are stable; the Q&A document is the live decision log for stakeholder responses.

For convenience, the question count and category distribution is summarized here (categories overlap — many questions touch more than one dimension):

| Category                                     | Count  |
| -------------------------------------------- | ------ |
| Product / scope decisions (CPO + Party A)    | 9      |
| Technical / architecture decisions           | 5      |
| Design / UX decisions (CDO + Party A)        | 5      |
| Legal / commercial decisions (CLO + Party A) | 5      |
| **Distinct questions**                       | **22** |

See `qa-document.md` for the full list with options, recommendations, and stakeholder routing.

---

## Version History

| Version | Date       | Author                                            | Changes                                                                                                                                                                                                                                    |
| ------- | ---------- | ------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 1.0     | 2026-05-28 | Dr. Elias Vance + multi-agent panel               | Initial research report completed. Stage 0 deliverable for MAPAPER; awaiting CEO + Party A approval.                                                                                                                                       |
| 1.1     | 2026-05-29 | CDO (Yuki Tanaka-Chen) · multi-agent design panel | Finding 5 line art expanded per client feedback: added Overall Reference (six-state IA map) and four alternative design samples (A–D) covering Vertical FAB Stack, Speed-Dial FAB, Bottom Control Bar, and Minimal Chrome / Gesture-First. |

---

**Template Version:** 1.0
**Last Updated:** 2026-05-29
**Maintained By:** Core Component 00 Laboratory
**Authority:** `AGENTS.md` § 6. Core Component 00

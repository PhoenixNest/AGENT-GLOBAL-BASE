# MAPAPER — Requirements Investigation (Index)

> **Investigation ID:** `2026-05-28-mapaper-requirements-investigation`
> **Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard) · Party A (Client #2) · package `io.dev.mapaper`
> **Owner:** Dr. Elias Vance (CC-00 Laboratory Director)
> **Pipeline stage:** Stage 0 (Problem Validation) → Stage 1 hand-off
> **Authority:** `AGENTS.md` § 6 (CC-00 Lab) · `telescope/README.md`

This folder is the permanent research record for the MAPAPER Stage 0 investigation. Start here, then open files in the reading order below.

---

## Status at a Glance

| Item                                | State                                                                                                       |
| ----------------------------------- | ----------------------------------------------------------------------------------------------------------- |
| Stage 0 research report             | ✅ Complete (feasibility confirmed)                                                                         |
| Stakeholder questions               | ✅ 22 / 22 resolved by Party A                                                                              |
| Transportation Landmarks shortlist  | ✅ Complete — 50 / 50 entries approved by Party A (4 batches)                                               |
| Country Landmarks shortlist         | ✅ Authored — 300 / 300 candidate entries (44 countries) drawn from the research docs                       |
| Combined `landmarks/shortlist.md`   | ✅ Both shortlists consolidated into a single document (2026-05-29)                                         |
| Combined `landmarks/landmarks.json` | ✅ Authored as a strict **data-only** resource (350 entries) · ⏳ DRAFT pending Spike Q-LM-1 + Spike Q-VP-1 |

---

## Contents

| #   | File                                         | Type               | Purpose                                                                                                                                                 |
| --- | -------------------------------------------- | ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1   | [`research-report.md`](./research-report.md) | Research report    | Stage 0 feasibility findings (R1–R6 + cross-cutting), analysis, recommendations. The standard telescope artefact.                                       |
| 2   | [`qa-document.md`](./qa-document.md)         | Decision log       | All 22 stakeholder questions, their resolutions, the action-item tracker, and the version history (audit trail).                                        |
| 3   | [`ui-line-art.md`](./ui-line-art.md)         | Design reference   | Stage 0 UI line art samples for R5: Overall Reference (six-state IA map) + Samples A–D (four design directions). CDO input for Stage 2 IDS.            |
| 4   | [`landmarks/`](./landmarks/)                 | Deliverable folder | The unified Landmarks build-asset deliverable (350 entries — 300 country + 50 transportation) spawned from Q-CUR-1 / Q-VP-1 / Q-FACADE-1 / Q-AIRPORT-1. |

### Inside `landmarks/`

| File                                           | Type          | Purpose                                                                                                                                                                                                                                                                                                                                                                                    |
| ---------------------------------------------- | ------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| [`shortlist.md`](./landmarks/shortlist.md)     | Working doc   | The combined curation working document and **complete audit trail** for both categories: Part I — Country Landmarks (300 entries, selection methodology, per-country & continental distribution, featured-city breakdown) and Part II — Transportation Landmarks (50 entries, 4-batch incremental compilation, per-batch composition, spike-reconciliation plan, deferred candidate pool). |
| [`landmarks.json`](./landmarks/landmarks.json) | Data resource | The unified build asset — a **strict data-only** JSON array of 350 landmark records (the locked 14-field Q-VP-1 schema, ordered CL-001–CL-300 · TA-001–TA-025 · TS-001–TS-025). Bundled with the app at Stage 5.                                                                                                                                                                           |

---

## Reading Order

1. **`research-report.md`** — what MAPAPER is and why it is feasible (Stage 0).
2. **`qa-document.md`** — the decisions Party A made and the open follow-ups.
3. **`landmarks/shortlist.md`** — how all 350 entries were curated across both categories (Part I: 300 country entries; Part II: 50 transportation entries) and what remains (the two spikes).
4. **`landmarks/landmarks.json`** — the unified build-asset data, ready to bundle.

---

## Note on the Landmark Data File

Per Party A's instruction, the unified build-asset `landmarks/landmarks.json` (350 records — 300 country + 50 transportation) is kept **strictly as a data-only resource**. It contains only landmark records carrying the locked Q-VP-1 schema fields:

`id` · `name_en` · `name` · `type` · `country` · `city` · `lat` · `lng` · `zoom` · `pitch` · `bearing` · `cameraMode` · `featured` · `mapboxIconId`

The array is ordered: Country Landmarks first (`CL-001`–`CL-300`), then Transportation airports (`TA-001`–`TA-025`), then Transportation train stations (`TS-001`–`TS-025`).

All project-management and process content — generation provenance, curation status (`Candidate` / `Confirmed` / `Disproven`), Mapbox `coverage-uncertain` / `form-uncertain` flags, deferred candidate pools, spike ownership and deadlines, and derived statistics — lives in **`landmarks/shortlist.md`** (and the decision history in **`qa-document.md`**), not in the data file.

Two spikes will update the data file in-place before it is promoted from DRAFT to PRODUCTION:

- **Spike Q-LM-1** (Android Lead) — reconciles every entry against Mapbox's runtime `landmark-icons` roster and populates `mapboxIconId` (currently `null` for all 350 entries).
- **Spike Q-VP-1** (CDO + Android Lead) — replaces the provisional per-entry `zoom` / `pitch` / `bearing` defaults with hand-curated values.

---

**Maintained By:** Core Component 00 Laboratory · **Authority:** `AGENTS.md` § 6. Core Component 00

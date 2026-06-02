# Landmark Brief Info — Phase 2 Implementation Plan

| Field        | Value                                                    |
| :----------- | :------------------------------------------------------- |
| **Spike ID** | SPIKE-BRIEF-001                                          |
| **Status**   | Stage 2 Prototype Integrated · Phase 2 Plan Pending      |
| **Owner**    | CTO Dr. Kenji Nakamura (Stage 3+) · CDO Yuki Tanaka-Chen |
| **Date**     | 2026-06-02                                               |
| **Relates**  | PRD §4 (landmark experience), landmarks.json (DRAFT)     |

---

## 1. What Was Done in Stage 2

The Stage 2 prototype implements a working brief-info overlay:

| Component           | Location                                | What it does                                          |
| :------------------ | :-------------------------------------- | :---------------------------------------------------- |
| `brief` field       | `data/landmarks.json` (all 350 entries) | One-sentence historical/construction description      |
| `adaptLandmark()`   | `prototype.html`                        | Passes `brief` through to the UI data model           |
| `updateNameplate()` | `prototype.html`                        | Writes `lm.brief` to `#landmark-brief` on each switch |
| `.landmark-brief`   | CSS — `prototype.html`                  | Fades in at bottom-left when controls are hidden      |

**Stage 2 prototype behavior:**

- Mobile: brief text appears at `bottom: 28px; left: 20px; right: 20px` — full-width strip above the safe area
- Large screen (≥840px): constrained to `max-width: 340px` bottom-left, clear of the right landmark panel
- Visibility: `opacity: 1` when `#main-app:not(.revealed)` (controls hidden), fades to 0 when revealed
- Text: capped at 2 lines (`-webkit-line-clamp: 2`), subtle off-white with text-shadow for legibility

---

## 2. Phase 2 Work Required

### 2.1 Data Quality — Full Brief Review

The 350 briefs added in Stage 2 were authored from general knowledge and are suitable for prototype
demonstration. Before production, each brief must be:

| Step | Action                                   | Owner                          | Stage   |
| :--- | :--------------------------------------- | :----------------------------- | :------ |
| 1    | Fact-check all 300 landmark briefs       | Research & Development         | Stage 5 |
| 2    | Fact-check 25 airport briefs             | Research & Development         | Stage 5 |
| 3    | Fact-check 25 train station briefs       | Research & Development         | Stage 5 |
| 4    | Legal review — any trademark/IP concerns | CLO Dr. Victoria Svensson-Park | Stage 6 |
| 5    | Localization readiness — brief text i18n | CTO-L Dr. Amara Osei-Mensah    | Stage 9 |

### 2.2 Schema Formalization (Stage 3 ADR)

The `brief` field must be formalized in `ADR-DATA-LANDMARKS`:

```typescript
interface LandmarkBrief {
  brief: string | null; // 1–2 sentence historical/construction note (max 220 chars)
}
```

**Constraints to document:**

- Maximum length: 220 characters (2 lines at 14px on a 390px viewport)
- Language: English (source); all translations in Stage 9
- Mandatory for `featured: true` landmarks; optional for airports and train stations
- Must not contain HTML, markdown, or line breaks

### 2.3 Extended Brief Data (Phase 2 Enhancement)

The client may request richer landmark info cards in a future release. The recommended schema
extension is documented here for Stage 3 ADR consideration:

```typescript
interface LandmarkDetail {
  brief: string | null; // current: 1-sentence overlay text
  yearBuilt?: number | null; // construction/founding year
  architect?: string | null; // primary architect/builder name
  height?: number | null; // meters above ground (structures)
  area?: number | null; // hectares (parks, sites)
  visitorsPerYear?: number | null; // millions, latest available figure
  unescoSite?: boolean; // UNESCO World Heritage designation
  wikiUrl?: string | null; // canonical Wikipedia URL for deep-link
}
```

This schema requires a `Q-LM-2` spike in Stage 3/4 and would feed an expanded Detail Sheet in the
main app's UI (separate from the current brief overlay).

### 2.4 Android Implementation (Stage 5)

The Android prototype will need:

| Component              | Technology             | Notes                                                    |
| :--------------------- | :--------------------- | :------------------------------------------------------- |
| `LandmarkBrief` entity | Kotlin data class      | Deserialized from the bundled `assets/landmarks.json`    |
| Brief overlay View     | `TextView` (Compose)   | Positioned via `ConstraintLayout` — bottom-left anchored |
| Mobile layout          | Full-width at bottom   | Matches prototype `right: 20px` layout                   |
| Large-screen layout    | `max-width: 340dp`     | Matches prototype ≥840px breakpoint behavior             |
| Visibility control     | `ViewPropertyAnimator` | Fade in/out tied to control panel `revealed` state       |
| Accessibility          | `contentDescription`   | Brief text read by TalkBack when visible                 |

### 2.5 Localization Considerations (Stage 9)

- Brief text is English-only at launch (same as landmark names at Stage 2)
- CTO-L must add `brief` keys to the string extraction pipeline in Stage 9
- Suggested key pattern: `landmark.{id}.brief` e.g. `landmark.CL-001.brief`
- Brief translations should not exceed 220 characters in any target language

---

## 3. Open Questions for Stage 3

| #   | Question                                                        | Decision Owner          |
| --- | :-------------------------------------------------------------- | :---------------------- |
| 1   | Should brief text be bundled in APK assets or fetched remotely? | CTO Dr. Kenji Nakamura  |
| 2   | Is a Wikipedia deep-link icon in the brief overlay desired?     | CPO Marcus Tran-Yoshida |
| 3   | Should airports and train stations have briefs at all?          | Party A (Client)        |
| 4   | Is an expanded Detail Sheet (§2.3 schema) in scope for v1.0?    | CPO Marcus Tran-Yoshida |

---

## 4. Dependencies

| Dependency                     | Blocks                     | Status     |
| :----------------------------- | :------------------------- | :--------- |
| `ADR-DATA-LANDMARKS` (Stage 3) | Brief schema lock          | ⚪ Pending |
| Q-LM-1 (mapboxIconId spike)    | Full landmark data package | ⚪ Pending |
| landmarks.json formal approval | Data pipeline start        | ⚪ Pending |
| Stage 9 i18n pipeline          | Translated briefs          | ⚪ Pending |

---

_Authored by: CTO Dr. Kenji Nakamura — Stage 2 Gate Review_
_Authority: `company/pipeline/mobile-development/pipeline.md` · `ADR-DATA-LANDMARKS` (pending)_

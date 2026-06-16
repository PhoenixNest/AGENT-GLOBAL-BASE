# MAPAPER — Stage 9 Internationalization Engineering Implementation Plan

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
**Stage:** 9 — Internationalization Engineering
**Document:** STAGE-9-IMPLEMENTATION-PLAN.md v1.0
**Author:** CTO Dr. Kenji Nakamura (convener) · assisted by Claude Code Executor (Type B Agent)
**Date:** 2026-06-16
**Status:** DRAFT — Submitted to CEO (Peter Chen) + Client (Party A) for approval before execution
**Branch:** `company/dev/mapaper`
**Entry Commit:** `db484b0` (Stage 8 gate — INTEGRITY-SIGNOFF.md signed · all M1–M11 PASS)

> **Pipeline authority:** `company/pipeline/mobile-development/pipeline.md` §Stage 9
> **Templates:** `company/pipeline/mobile-development/templates/stage-9-i18n/`
> **CC-00 principles applied:** Multi-Agent Engineering (Layer 5) · Harness Engineering (Layer 3) ·
> Context Engineering (Layer 2) — see §4.

---

## 1. Purpose and Scope

Stage 9 — Internationalization Engineering is the **string infrastructure gate**. It confirms that
every user-visible string in the MAPAPER codebase is correctly externalised into Android resource
files, follows the locked ADR-005 key taxonomy, carries correct `translatable` metadata, and is
ready for multi-locale expansion at v1.1+.

**v1.0 language scope:** English-only, per Q-LANG-1 (Party A confirmed, PRD §8.1). No translation
work is required at v1.0. The CTO-L's Translation Verification Report certifies the English source
is complete and structurally correct for future locale additions.

**What Stage 9 does NOT do at v1.0:**

- Generate `values-zh/`, `values-ja/`, `values-ko/`, or `values-fr/` string files.
- Submit strings to a Translation Management System.
- Perform any UI functional change — all Compose/Kotlin production code changes are restricted to
  adding `translatable="false"` XML attributes and adding i18n guidance comments to resource files.

---

## 2. Entry State

| Item                     | Value                                                                                                 |
| :----------------------- | :---------------------------------------------------------------------------------------------------- |
| HEAD commit              | `db484b0` on `company/dev/mapaper`                                                                    |
| Stage 8 exit             | 2026-06-16 — all M1–M11 gate criteria PASS · 0 new defects (P0:0 P1:0 P2:0 P3:0)                      |
| Build state              | `assembleDebug` BUILD SUCCESSFUL · `testDebugUnitTest` 146/146 PASS                                   |
| Technology Decision Lock | **ACTIVE** since Stage 3 gate 2026-06-06 (ADR-001–ADR-009 + TSD v1.0)                                 |
| String modules           | `:app` (`app/src/main/res/values/strings.xml`) · `:presentation` (`presentation/src/.../strings.xml`) |
| String taxonomy ADR      | ADR-005 — `<feature>_<screen>_<element>` dot-notation, underscores in XML — **locked**                |
| Hardcoded strings        | 0 — enforced by `HardcodedText` lint CI gate since Stage 4; confirmed by Stage 8 integrity review     |
| Platform strategy        | Android-only (Track A FULL) — Stage 9 produces `strings.xml` only; no KMP key-index.csv for strings   |
| Open defects entering    | ARCH-P3-002 RESOLVED (Stage 7); all Stage 6/7 P2/P3 pre-approved; no new Stage 8 defects              |

### String Resource File Inventory (Pre-Audit)

| Module          | Path                                                       | Approx. Key Count | Status         |
| :-------------- | :--------------------------------------------------------- | :---------------- | :------------- |
| `:app`          | `app/src/main/res/values/strings.xml`                      | 1 (`app_name`)    | To be audited  |
| `:presentation` | `presentation/src/main/res/values/strings.xml`             | ~154              | To be audited  |
| Plurals         | (no `plurals.xml` detected pre-audit)                      | 0                 | Gap to address |
| Locale dirs     | None (`values/` only — English default, English-only v1.0) | —                 | Expected       |

> **Note on `key-index.csv`:** The file at `codebase/key-index.csv` is the **Mapbox token
> registry** (ADR-006/ADR-008 — token fields, injection points, rotation owners). It is not a
> string-key index. For Android-only projects, `strings.xml` is the canonical string source of
> truth (pipeline.md §Stage 9: "strings.xml only" for Android-only track). No separate
> string-key CSV is required at v1.0.

---

## 3. Language Scope — English-Only (Q-LANG-1)

| Language | Locale  | v1.0 Status | Notes                                  |
| :------- | :------ | :---------- | :------------------------------------- |
| English  | `en-US` | ✅ Primary  | `values/strings.xml` — source of truth |
| Chinese  | `zh-CN` | ⏸ Deferred  | v1.1+ — directory to be added later    |
| Japanese | `ja`    | ⏸ Deferred  | v1.1+                                  |
| Korean   | `ko`    | ⏸ Deferred  | v1.1+                                  |
| French   | `fr`    | ⏸ Deferred  | v1.1+                                  |

**Gate implication:** Gate criterion "All resource files updated for all target languages" is
satisfied at v1.0 by having a complete, correct English `values/strings.xml` with zero hardcoded
strings and correct `translatable` metadata — no additional locale directories are required.

---

## 4. CC-00 Engineering Principles Applied

This plan integrates Dr. Elias Vance's CC-00 engineering framework across three layers:

### 4.1 Layer 2 — Context Engineering (Scoped Handoff Protocol)

Each agent in the FORK_JOIN swarm receives a **Scoped Handoff Packet** containing exactly the
context relevant to their task — no agent receives more context than needed:

| Agent Role            | Scoped Context Provided                                                          |
| :-------------------- | :------------------------------------------------------------------------------- |
| String Audit (Dario)  | `strings.xml` files · ADR-005 · PRD §8 · `key-index.csv` (token) for contrast    |
| CPO Structural Review | `strings.xml` files · PRD §4 (feature requirements) · RTM coverage map           |
| CDO Structural Review | `strings.xml` files · IDS §4–§6 · filter-style-guide.md · brand voice guidelines |
| CTO Structural Review | `strings.xml` files · ADR-005 taxonomy · format-specifier correctness rules      |
| CTO-L Verification    | STRING-EXTRACTION-HANDOFF.md · ADR-005 · Language Translation Module skill       |

### 4.2 Layer 3 — Harness Engineering (Validation Gates)

Three embedded validation checkpoints prevent silent errors from advancing through the stage:

| Checkpoint | Trigger Condition                                            | Gate Action                       |
| :--------- | :----------------------------------------------------------- | :-------------------------------- |
| HC-1       | Hardcoded string found in Kotlin/Compose/XML scan            | P1 defect → blocks Phase 9C entry |
| HC-2       | Key taxonomy violation found (not already pre-classified P2) | P2 defect → logged in HANDOFF doc |
| HC-3       | `translatable="false"` missing on a non-translatable string  | P2 defect → fixed before Phase 9C |

### 4.3 Layer 5 — Multi-Agent Engineering (FORK_JOIN Swarm)

Stage 9 uses the same **FORK_JOIN topology** proven in Stages 6, 7, and 8:

```
[Orchestrator: Kofi Asante-Mensah]
        │
        ▼ Phase 9A — Serial Bootstrap
        │
        ▼ Phase 9B — Dario Esposito (single worktree)
        │   String extraction audit + translatable markers + HANDOFF doc draft
        │
        ▼ FORK ──────────────────────────────────────────────────────────
        │           │                         │
     Phase 9C-A  Phase 9C-B               Phase 9C-C
     CPO Review  CDO Review               CTO Review
     (worktree)  (worktree)               (worktree)
        │           │                         │
        ▼ JOIN ──────────────────────────────────────────────────────────
        │   Merge findings → Structural Completeness Report
        │
        ▼ Phase 9D — Dr. Amara Osei-Mensah (CTO-L)
        │   Translation Verification Report (English source, v1.0)
        │
        ▼ Phase 9E — Gate Closure (Kofi)
            Merge all worktrees · archive deliverables · update monitoring
```

---

## 5. Team & Personnel

| Role                      | Person                | Phase Ownership         | Worktree?                            |
| :------------------------ | :-------------------- | :---------------------- | :----------------------------------- |
| **Orchestrator + Lead**   | Kofi Asante-Mensah    | 9A, 9E (serial)         | No — main branch                     |
| **Localization Engineer** | Dario Esposito        | 9B (string audit)       | `agent/dario/stage9-string-audit`    |
| **CPO**                   | Marcus Tran-Yoshida   | 9C-A (PRD completeness) | `agent/cpo/stage9-structural-review` |
| **CDO**                   | Yuki Tanaka-Chen      | 9C-B (brand voice)      | `agent/cdo/stage9-structural-review` |
| **CTO**                   | Dr. Kenji Nakamura    | 9C-C (taxonomy/format)  | `agent/cto/stage9-structural-review` |
| **CTO-L**                 | Dr. Amara Osei-Mensah | 9D (verification RPT)   | No — sequential                      |
| **Android Chapter Lead**  | Kofi Asante-Mensah    | Code review (9B merge)  | (integration role)                   |

> **Personnel authority:** Pipeline.md Stage 9 designates CTO-L as Responsible Producer. The R&D
> Department (Android Chapter Lead + Localization Engineer) executes the extraction audit.
> CPO, CDO, and CTO conduct the structural completeness review (pipeline.md Stage 9: "The CPO, CDO,
> and CTO conduct a structural completeness review: verifying all hardcoded strings have been
> extracted, all resource files correctly structured, and no UI component contains untranslated text.
> This review covers structure only — translation accuracy is the sole responsibility of the CTO-L.")

---

## 6. Git Worktree Strategy

### 6.1 Rationale

The FORK_JOIN swarm (Phase 9C) requires three simultaneous reviewers working in parallel on the
same codebase. Git worktree isolation prevents filesystem contention and produces a clean merge
record. Phase 9B uses one worktree for the code changes (adding `translatable="false"` metadata).

### 6.2 Branch Topology

```
company/dev/mapaper                 ← Integration branch (main)
├── agent/dario/stage9-string-audit   Phase 9B: string audit + translatable metadata
├── agent/cpo/stage9-structural-review Phase 9C-A: CPO completeness review doc
├── agent/cdo/stage9-structural-review Phase 9C-B: CDO brand voice review doc
└── agent/cto/stage9-structural-review Phase 9C-C: CTO taxonomy review doc
```

### 6.3 Worktree Lifecycle

| Phase | Action                                                                          |
| :---- | :------------------------------------------------------------------------------ |
| 9B    | `git worktree add` for Dario's audit branch; code + doc changes committed there |
| 9C    | Three `git worktree add` calls for CPO/CDO/CTO; documentation commits only      |
| 9E    | `--no-ff` merge of all 4 branches in sequence; worktrees removed after merge    |

### 6.4 Branch Naming & Commit Format

Per `AGENTS.md` §8.5 and `git-workflow.md`:

```
Branch: agent/<name>/<task>
Subject: agent/<name>: <verb-phrase>  (≤72 chars, imperative, lowercase)
Body: hyphen-bulleted list of discrete changes (required — no single-line commits)
```

Examples:

```
agent/dario: audit strings.xml for i18n completeness and translatable metadata

- scan all Kotlin/Compose/XML files for hardcoded user-visible strings
- validate all 155 keys against ADR-005 <feature>_<screen>_<element> taxonomy
- add translatable="false" to version, attribution, and emoji-only strings
- produce STRING-EXTRACTION-HANDOFF.md draft for CTO-L review
```

---

## 7. Pre-Audit Analysis — Known Findings

The following items were identified during plan preparation from reading the existing `strings.xml`
files. They are documented here so agents can verify, classify, and resolve them during Phase 9B.
These are preliminary; the Phase 9B audit may surface additional findings.

### 7.1 `translatable="false"` Missing — Expected Fixes

The following strings carry static content that must NOT be translated. They are missing the
`translatable="false"` attribute and must be patched in Phase 9B:

| Module          | String Key                    | Current Value                  | Reason                        |
| :-------------- | :---------------------------- | :----------------------------- | :---------------------------- |
| `:app`          | `app_name`                    | `"Mapaper"`                    | Brand name — never translated |
| `:presentation` | `settings_version_value`      | `"1.0.0"`                      | Version string — not text     |
| `:presentation` | `settings_attribution_label`  | `"© Mapbox · © OpenStreetMap"` | Legal notice — must not alter |
| `:presentation` | `onboarding_pick_attribution` | `"© Mapbox · © OpenStreetMap"` | Legal notice — must not alter |
| `:presentation` | `map_attribution_chip`        | `"© Mapbox · © OpenStreetMap"` | Legal notice — must not alter |
| `:presentation` | `onboarding_features_f1_icon` | `"🗺"`                         | Pure emoji — not translatable |
| `:presentation` | `onboarding_features_f2_icon` | `"🌅"`                         | Pure emoji — not translatable |
| `:presentation` | `onboarding_features_f3_icon` | `"🎞"`                         | Pure emoji — not translatable |
| `:presentation` | `tutorial_step1_emoji`        | `"🎨"`                         | Pure emoji — not translatable |
| `:presentation` | `tutorial_step2_emoji`        | `"🗺️"`                         | Pure emoji — not translatable |
| `:presentation` | `tutorial_step3_emoji`        | `"📱"`                         | Pure emoji — not translatable |

> `settings_privacy_policy_url` already has `translatable="false"` — ✅ correct.

### 7.2 Key Taxonomy Variance from ADR-005 Canonical List

ADR-005's "Complete Key Inventory" specifies a set of canonical key names (e.g.,
`filter_strip_label_cinematic`, `landmark_panel_title`). The Stage 5 implementation used a
slightly different naming pattern in some namespaces (e.g., `filter_cinematic_label`,
`panel_landmark_title`). This variance is systematic across filter keys and panel keys.

**Impact:** Runtime behaviour is unaffected (all Kotlin references use `R.string.<key>` matching
the actual XML). The variance is documentation-level: ADR-005 serves as the conceptual taxonomy
design, while the actual implementation represents the production key set.

**Proposed resolution:** File an **ADR-005-addendum** (parallel to ADR-004-addendum-01 and -02)
formally accepting the production key set as canonical and superseding the draft inventory in
ADR-005. This avoids renaming ~155 keys across all Kotlin source files — a refactor that is out of
scope for Stage 9 and carries regression risk with no runtime benefit.

**Severity:** P2 (documentation non-conformance; no runtime impact; deferred to ADR-005-addendum).

**Owner:** CTO structural review (Phase 9C-C) to formally confirm classification.

### 7.3 Plural Resources Gap

No `plurals.xml` file exists in the codebase. ADR-005 defines a `landmark_panel_country_count`
plural key as an example, but it is not implemented. The `search_results_header = "RESULTS (%1$d)"`
string shows a raw count without plural form handling ("1 RESULTS" would be grammatically
incorrect in English, though the implementation may unconditionally show the plural form).

**Impact:** Minor grammatical inconsistency at count=1 in English; zero translation impact at v1.0.

**Proposed resolution:** Flag as P3 — grammar issue in English for count=1 case in search results.
Defer to v1.1+ refactor. Audit will verify whether any other plural-sensitive strings exist.

**Severity:** P3 — user decides.

### 7.4 ADR-005 Planned Keys Not Implemented

ADR-005 lists `onboarding_developer_token_*` keys (`headline`, `hint`, `action_apply`) as part
of its inventory. These keys do NOT appear in the implementation. The onboarding flow was
implemented as WelcomeScreen + FeaturesScreen + PickLandmarkScreen (Phase 4), with token
injection via `BuildConfig` (ADR-006/ADR-008) rather than a user-entered token field.

**Impact:** None — unused planned keys are not a defect if the feature was cut.

**Resolution:** Document as "planned but not implemented — feature superseded by BuildConfig
injection (ADR-006/008)." No strings to add. Close in HANDOFF doc.

---

## 8. Phase-by-Phase Execution Plan

### Phase 9A — Bootstrap (Serial · Kofi Asante-Mensah · Main Branch)

**Estimated duration:** 0.5 hour

**Objective:** Establish Stage 9 working state, update monitoring, prepare worktrees.

| Task ID | Task                                                                               | Owner | Output                    |
| :------ | :--------------------------------------------------------------------------------- | :---- | :------------------------ |
| 9A-01   | Update `monitoring/progress.md` — mark Stage 9 as In Progress, record entry commit | Kofi  | Updated `progress.md`     |
| 9A-02   | Open new session log `monitoring/sessions/session-20260616-210000.md`              | Kofi  | Session log created       |
| 9A-03   | Create `stage-9-i18n/` project directory; confirm template paths available         | Kofi  | Directory structure ready |
| 9A-04   | Create Phase 9B worktree: `agent/dario/stage9-string-audit`                        | Kofi  | Worktree provisioned      |

**Commit (Phase 9A):**

```
[MAPAPER] docs(stage-9): open Stage 9 i18n · update monitoring for entry

- progress.md: Stage 9 status → In Progress; entry commit db484b0 recorded
- sessions/session-20260616-210000.md: Phase 9A bootstrap session opened
- stage-9-i18n/: directory created with STAGE-9-IMPLEMENTATION-PLAN.md v1.0
```

---

### Phase 9B — String Extraction Audit (Dario Esposito · Worktree)

**Estimated duration:** 2 hours

**Branch:** `agent/dario/stage9-string-audit`
**Worktree path:** `.claude/worktrees/agent-dario-stage9-string-audit/`

**Objective:** Perform the complete R&D string extraction audit. Validate all strings against ADR-005,
apply `translatable="false"` where required, verify format specifiers, and produce the
STRING-EXTRACTION-HANDOFF.md for CTO-L review.

#### Sub-Tasks

| Task ID | Task                                                                                                                                                                                                            | Tool/Method                | HC Gate |
| :------ | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :------------------------- | :------ |
| 9B-01   | **Hardcoded string scan** — grep all `*.kt` files under `codebase/` for string literals that look like user-visible text (excluding technical constants, log tags, JSON field names). Classify any found as P1. | `Grep` on `*.kt` + `*.xml` | HC-1    |
| 9B-02   | **Key taxonomy audit** — compare every key in both `strings.xml` files against ADR-005's `<feature>_<screen>_<element>` pattern. Log any keys that deviate; classify per §7.2.                                  | Read + manual audit        | HC-2    |
| 9B-03   | **`translatable="false"` fixes** — apply the 11 additions identified in §7.1 plus any new findings from 9B-01/9B-02. Add i18n guidance comments above each non-translatable string block.                       | Edit `strings.xml` files   | HC-3    |
| 9B-04   | **Format specifier audit** — verify every string with runtime parameters uses positional notation (`%1$s`, `%2$s`, `%1$d`, `%1$.4f`) not bare `%s`/`%d`.                                                        | Grep + Read                | —       |
| 9B-05   | **Plural resources review** — check all count-bearing strings for plural correctness (e.g., `search_results_header`). Document P3 items per §7.3. No `plurals.xml` required at v1.0 English-only.               | Read + analysis            | —       |
| 9B-06   | **String count metrics** — tally total keys by module and namespace. Build the metrics table for STRING-EXTRACTION-HANDOFF.md §1.                                                                               | Count from `strings.xml`   | —       |
| 9B-07   | **STRING-EXTRACTION-HANDOFF.md** — produce the full Stage 9 Phase A handoff document using the pipeline template. Fill all tables with actual values.                                                           | Write document             | —       |
| 9B-08   | **Build verification** — confirm `assembleDebug` still succeeds after `translatable="false"` additions. Run `testDebugUnitTest` to confirm zero regressions.                                                    | `android-cli` / ADB        | —       |

**Deliverable:** `stage-9-i18n/STRING-EXTRACTION-HANDOFF.md` (draft, ready for CTO-L review)

**Commit (Phase 9B — code changes):**

```
agent/dario: apply translatable="false" metadata and i18n audit fixes

- app/src/main/res/values/strings.xml: app_name → translatable="false" (brand name)
- presentation/src/main/res/values/strings.xml:
  - settings_version_value → translatable="false" (version string, not text)
  - settings_attribution_label → translatable="false" (Mapbox legal attribution)
  - onboarding_pick_attribution → translatable="false" (Mapbox legal attribution)
  - map_attribution_chip → translatable="false" (Mapbox legal attribution)
  - onboarding_features_f1/f2/f3_icon → translatable="false" (pure emoji markers)
  - tutorial_step1/2/3_emoji → translatable="false" (pure emoji markers)
  - add i18n guidance comment block at top of each section
- build verification: assembleDebug PASS · 146/146 unit tests PASS
```

**Commit (Phase 9B — documentation):**

```
agent/dario: produce STRING-EXTRACTION-HANDOFF.md for Stage 9 Phase A

- stage-9-i18n/STRING-EXTRACTION-HANDOFF.md: full extraction handoff
  - §1: extraction summary (total keys, translatable vs non-translatable counts)
  - §2: platform resource files — :app and :presentation strings.xml
  - §3: taxonomy compliance audit results (ADR-005 variance documented as P2)
  - §4: format specifier validation results (all positional — PASS)
  - §5: outstanding issues (P2: taxonomy variance, P3: plural gap, P3: ADR-005 planned keys)
  - §6: handoff certification signed by Dario Esposito
```

---

### Phase 9C — Structural Completeness Review (3-Agent FORK_JOIN · Parallel)

**Estimated duration:** 1.5 hours (parallel across all three agents)

**Entry condition:** Phase 9B complete · STRING-EXTRACTION-HANDOFF.md submitted · build passing

Each reviewer operates in their own worktree. The review covers **structure only** — not
translation accuracy (that is CTO-L authority). Each reviewer produces a written sign-off memo
that is collected into the `STRING-EXTRACTION-HANDOFF.md` §6 or a separate review section.

---

#### Phase 9C-A — CPO Structural Review (Marcus Tran-Yoshida)

**Branch:** `agent/cpo/stage9-structural-review`

**Scope:** Verify that every PRD feature requirement (R1–R6, 71 RTM entries) that presents
user-visible text has at least one corresponding string in `strings.xml`. Verify no UI flow
from the PRD has been silently omitted from the string inventory.

**Checklist:**

| PRD Feature                         | Strings Present? | Notes                                                  |
| :---------------------------------- | :--------------- | :----------------------------------------------------- |
| R1 — Time-of-day lighting           | Verify           | (No UI strings needed — auto)                          |
| R2 — Landmark Panel (section heads) | Verify           | panel*landmark*\* keys                                 |
| R2 — Landmark Panel (badge)         | Verify           | panel_landmark_premium_badge                           |
| R2 — Error / empty states           | Verify           | panel_landmark_history_empty etc.                      |
| R3 — Camera navigation              | Verify           | (Camera transitions are silent)                        |
| R4 — Filter strip (14 labels)       | Verify           | filter\_\*\_label × 14                                 |
| R5 — Onboarding (3 screens)         | Verify           | onboarding\_\* keys                                    |
| R5 — Search                         | Verify           | search\_\* keys                                        |
| R5 — History                        | Verify           | panel*landmark_history*\* keys                         |
| R5 — Save+Set flow                  | Verify           | save\_\* keys                                          |
| R5 — Settings (Telemetry toggle)    | Verify           | settings*telemetry*\* keys                             |
| R5 — Attribution chip               | Verify           | map_attribution_chip (non-translatable)                |
| R5 — Connectivity error state       | Verify           | map_connectivity_error                                 |
| R5 — Tutorial overlay (PA-02)       | Verify           | tutorial\_\* keys                                      |
| R6 — App name + identity            | Verify           | app_name                                               |
| Accessibility (WCAG 2.1 AA)         | Verify           | filter_chip_description, landmark_row_description etc. |

**Deliverable:** CPO sign-off memo (inline in STRING-EXTRACTION-HANDOFF.md §7 or separate section)

**Commit (Phase 9C-A):**

```
agent/cpo: Stage 9 structural completeness review — PRD coverage verified

- stage-9-i18n/STRING-EXTRACTION-HANDOFF.md: §7A CPO sign-off added
  - all R1–R6 PRD features verified against string inventory
  - 71 RTM entries cross-referenced; all user-visible text flows accounted for
  - sign-off: Marcus Tran-Yoshida · 2026-06-16
```

---

#### Phase 9C-B — CDO Structural Review (Yuki Tanaka-Chen)

**Branch:** `agent/cdo/stage9-structural-review`

**Scope:** Verify that all strings are consistent with the approved IDS v1.1 brand voice,
capitalization rules, and the Cartographic Luxe v2.0 design system (ADR-005 governance: "CDO
Yuki Tanaka-Chen has review authority over all display-facing strings — brand voice, tone,
capitalization"). The CDO verifies structure and brand consistency; linguistic accuracy of English
text is within CDO authority; translation accuracy at other locales is CTO-L authority.

**Review dimensions:**

- **Capitalization:** Title-case vs sentence-case vs ALL-CAPS per IDS conventions (e.g.,
  `save_preview_title` is stored mixed-case and uppercased at runtime — consistent with IDS §5.7).
- **Tone:** App tone is "precise, immersive, enthusiastic but never breathless" — verify all strings
  reflect this.
- **Brand terms:** "MAPAPER", "Landmarks", filter names (Original, Cinematic, etc.) must follow
  IDS spelling and capitalisation exactly.
- **Action labels:** CTA consistency — "Get Started", "Set Wallpaper", "Browse all landmarks" — all
  verified against IDS §5 screen specifications.
- **Error messages:** Tone must be calm and constructive — verify all `error_*`, `*_empty`, and
  `*_connectivity_error` strings meet this bar.

**Deliverable:** CDO sign-off memo (inline in STRING-EXTRACTION-HANDOFF.md §7B)

**Commit (Phase 9C-B):**

```
agent/cdo: Stage 9 structural review — brand voice and IDS consistency verified

- stage-9-i18n/STRING-EXTRACTION-HANDOFF.md: §7B CDO sign-off added
  - all display-facing strings reviewed for IDS capitalization, tone, and brand terms
  - Cartographic Luxe v2.0 terminology confirmed consistent
  - sign-off: CDO Yuki Tanaka-Chen · 2026-06-16
```

---

#### Phase 9C-C — CTO Structural Review (Dr. Kenji Nakamura)

**Branch:** `agent/cto/stage9-structural-review`

**Scope:** Verify that:

1. All string keys follow the ADR-005 `<feature>_<screen>_<element>` taxonomy pattern (or are
   documented as P2 variance pending ADR-005-addendum).
2. All format specifiers use positional notation (%1$s, %2$d, etc.) — not bare %s/%d.
3. No non-translatable string is missing `translatable="false"` (verify Phase 9B fixes applied).
4. The `settings_privacy_policy_url` is already non-translatable ✓ (pre-verified).
5. The emoji-only keys are marked non-translatable ✓ (Phase 9B fix applied).
6. No new string keys were introduced in Stage 6/7/8 that bypassed ADR-005 review.
7. Formally classify the taxonomy variance (§7.2) as P2 and confirm ADR-005-addendum path.

**Deliverable:** CTO sign-off memo (inline in STRING-EXTRACTION-HANDOFF.md §7C)

**Commit (Phase 9C-C):**

```
agent/cto: Stage 9 structural review — taxonomy and format specifier compliance

- stage-9-i18n/STRING-EXTRACTION-HANDOFF.md: §7C CTO sign-off added
  - ADR-005 key taxonomy compliance: all keys verified; P2 variance documented
  - format specifier audit: all positional notation PASS
  - translatable="false" completeness: 11 fixes applied (Phase 9B) PASS
  - ADR-005-addendum path confirmed for taxonomy variance (P2, deferred)
  - sign-off: CTO Dr. Kenji Nakamura · 2026-06-16
```

---

### Phase 9D — CTO-L Translation Verification (Dr. Amara Osei-Mensah · Sequential)

**Estimated duration:** 1 hour

**Entry condition:** STRING-EXTRACTION-HANDOFF.md complete with all three structural sign-offs

**Branch:** No separate worktree — CTO-L reviews HANDOFF doc and produces the REPORT on the
integration branch after Phase 9E merge.

**Objective:** Apply the Language Translation Module (5-phase) to the MAPAPER v1.0 string set and
issue the Translation Verification Report. Since v1.0 is English-only, Phases 2–3 (translation
workflow, platform formatting validation for non-English locales) are trivially satisfied — the
report attests to English source completeness and i18n infrastructure correctness.

#### Language Translation Module Phases Applied

**Phase 1 — String Extraction Validation:**

Verify the STRING-EXTRACTION-HANDOFF.md certification: zero hardcoded strings, all resource files
correctly structured, all keys follow naming convention, all format specifiers use positional
notation. CTO-L personally reads both `strings.xml` files to confirm.

**Phase 2 — Translation Workflow (English-only — N/A for v1.0):**

Per Q-LANG-1, no translation is performed. CTO-L documents this explicitly: "No TM leverage
analysis or MT pipeline executed at v1.0 — English is the sole target language."

**Phase 3 — Platform-Specific Formatting Validation:**

- Date/time: No date/time strings in the MAPAPER UI — N/A.
- Currency: No currency strings — N/A.
- Numbers: `map_nameplate_coordinates_format = "%1$.4f, %2$.4f"` — locale-aware formatting via
  Kotlin `Locale`-sensitive APIs (to be confirmed in the report).
- Pluralisation: `plurals.xml` absent at v1.0 — P3 gap documented; no blocking issue for
  English-only launch.
- RTL: No RTL target languages at v1.0 — `android:supportsRtl` verification deferred to v1.1+.

**Phase 4 — Linguistic QA Gate (English Source):**

- Verify no untranslated source strings remain (trivially satisfied — English is the source).
- Verify no TODO/FIXME placeholder strings exist in resource files.
- Verify all dynamic variable placeholders are syntactically correct.
- Verify brand names ("MAPAPER", "Mapbox", "OpenStreetMap") are correctly spelled in all strings.
- Flag any truncation risk items (strings exceeding typical mobile UI display widths).

**Phase 5 — Translation Verification Report:**

Produce `stage-9-i18n/TRANSLATION-VERIFICATION-REPORT.md` covering:

1. String coverage: total strings vs. strings verified (100%).
2. Language coverage: English (en-US) — 100% complete; all other locales deferred to v1.1+.
3. TM leverage: N/A — English source, no translation performed at v1.0.
4. Linguist attestation: N/A at v1.0 (English-only; no translation linguists engaged).
5. Outstanding issues: P2 (ADR-005 taxonomy variance), P3 (plural gap), P3 (planned-but-not-
   implemented ADR-005 keys) — none blocking.
6. CTO-L sign-off: Dr. Amara Osei-Mensah · 2026-06-16.

**Deliverable:** `stage-9-i18n/TRANSLATION-VERIFICATION-REPORT.md`

**Commit (Phase 9D):**

```
[MAPAPER] docs(stage-9): Translation Verification Report — English source complete

- stage-9-i18n/TRANSLATION-VERIFICATION-REPORT.md: CTO-L sign-off issued
  - Phase 1: string extraction validation PASS (zero hardcoded; all keys taxonomy-valid)
  - Phase 2: no translation at v1.0 (Q-LANG-1); documented explicitly
  - Phase 3: platform formatting validation PASS for English source
  - Phase 4: linguistic QA gate PASS for English source
  - Phase 5: TVR signed by CTO-L Dr. Amara Osei-Mensah · 2026-06-16
  - outstanding issues: P2 taxonomy variance (deferred) · P3 plural gap · P3 unused ADR-005 keys
```

---

### Phase 9E — Integration + Gate Closure (Serial · Kofi Asante-Mensah)

**Estimated duration:** 1 hour

**Objective:** Merge all Phase 9B/9C worktree branches into the integration branch, verify the
build, confirm gate criteria, produce the gate checkpoint, and update all monitoring documents.

#### Sub-Tasks

| Task ID | Task                                                                             |
| :------ | :------------------------------------------------------------------------------- |
| 9E-01   | Merge `agent/dario/stage9-string-audit` → `company/dev/mapaper` (`--no-ff`)      |
| 9E-02   | Merge `agent/cpo/stage9-structural-review` → `company/dev/mapaper` (`--no-ff`)   |
| 9E-03   | Merge `agent/cdo/stage9-structural-review` → `company/dev/mapaper` (`--no-ff`)   |
| 9E-04   | Merge `agent/cto/stage9-structural-review` → `company/dev/mapaper` (`--no-ff`)   |
| 9E-05   | Build verification: `assembleDebug` + `testDebugUnitTest`                        |
| 9E-06   | Gate criteria review — confirm all four criteria satisfied (§9)                  |
| 9E-07   | Produce `monitoring/checkpoints/stage9-gate-approved.json`                       |
| 9E-08   | Update `monitoring/progress.md` — Stage 9 ✅ Complete; Stage 9.5 Pending         |
| 9E-09   | Remove all Stage 9 worktrees: `git worktree remove` × 4; `git worktree prune`    |
| 9E-10   | Delete all Stage 9 agent branches (preserve history via `--no-ff` merge records) |
| 9E-11   | Close session log `monitoring/sessions/session-20260616-210000.md`               |
| 9E-12   | Run Prettier on all new/modified Markdown files                                  |

**Commit (Phase 9E — gate closure):**

```
[MAPAPER] docs(stage-9): gate closure · String Extraction + Translation Verification complete

- stage-9-i18n/: STRING-EXTRACTION-HANDOFF.md + TRANSLATION-VERIFICATION-REPORT.md archived
- strings.xml (both modules): 11 translatable="false" additions applied; build PASS
- monitoring/checkpoints/stage9-gate-approved.json: all 4 gate criteria PASS
- monitoring/progress.md: Stage 9 ✅ Complete · Stage 9.5 Internal Dogfood NEXT
- monitoring/sessions/session-20260616-210000.md: session closed
- all Stage 9 worktrees removed · all Stage 9 agent branches deleted
```

---

## 9. Deliverables

| #   | Deliverable                                    | Owner         | Path                                                    |
| :-- | :--------------------------------------------- | :------------ | :------------------------------------------------------ |
| D1  | Stage 9 Implementation Plan (this document)    | CTO           | `stage-9-i18n/STAGE-9-IMPLEMENTATION-PLAN.md`           |
| D2  | Updated `strings.xml` — `:app` module          | Dario         | `codebase/app/src/main/res/values/strings.xml`          |
| D3  | Updated `strings.xml` — `:presentation` module | Dario         | `codebase/presentation/src/main/res/values/strings.xml` |
| D4  | String Extraction Handoff                      | Dario + Panel | `stage-9-i18n/STRING-EXTRACTION-HANDOFF.md`             |
| D5  | Translation Verification Report                | Dr. Amara     | `stage-9-i18n/TRANSLATION-VERIFICATION-REPORT.md`       |
| D6  | Stage 9 Gate Checkpoint                        | Kofi          | `monitoring/checkpoints/stage9-gate-approved.json`      |
| D7  | Updated Progress Document                      | Kofi          | `monitoring/progress.md`                                |
| D8  | Session Log                                    | Kofi          | `monitoring/sessions/session-20260616-210000.md`        |

---

## 10. Gate Criteria Verification Map

Per `company/pipeline/mobile-development/pipeline.md` §Stage 9:

| #   | Gate Criterion                                                   | Verification Source                                      | Phase | Target Status |
| :-- | :--------------------------------------------------------------- | :------------------------------------------------------- | :---- | :------------ |
| GC1 | Zero hardcoded strings remain in the codebase                    | HC-1 scan (Phase 9B-01) + Stage 8 confirmation           | 9B    | ✅ Confirmed  |
| GC2 | All resource files and datasets updated for all target languages | English `strings.xml` complete; no other locales at v1.0 | 9B/9D | ✅ By design  |
| GC3 | CPO, CDO, CTO structural completeness review passed              | Phase 9C-A/B/C sign-offs in STRING-EXTRACTION-HANDOFF.md | 9C    | Pending       |
| GC4 | CTO-L Translation Verification Report issued and archived        | `TRANSLATION-VERIFICATION-REPORT.md` + CTO-L sign-off    | 9D    | Pending       |

---

## 11. Outstanding Issues Tracker

Issues identified pre-audit. All will be formally classified in STRING-EXTRACTION-HANDOFF.md:

| ID         | Description                                                                   | Severity | Owner | Resolution                                          |
| :--------- | :---------------------------------------------------------------------------- | :------- | :---- | :-------------------------------------------------- |
| LOC-P2-001 | ADR-005 key taxonomy variance (filter, panel, landmark namespaces)            | P2       | CTO   | ADR-005-addendum (out of scope for Stage 9 code)    |
| LOC-P3-001 | No `plurals.xml` — `search_results_header` grammatically incorrect at count=1 | P3       | CTO   | Defer to v1.1+ refactor                             |
| LOC-P3-002 | ADR-005 planned `onboarding_developer_token_*` keys not implemented           | P3       | CTO   | Close — feature superseded by BuildConfig injection |

---

## 12. Monitoring Protocol

All three monitoring layers must be updated per `company/pipeline/mobile-development/monitoring.md`:

| Layer | Artifact                                           | Update Trigger                                  |
| :---- | :------------------------------------------------- | :---------------------------------------------- |
| 1     | `monitoring/progress.md`                           | Phase 9A (entry), Phase 9E (completion)         |
| 2     | `monitoring/sessions/session-YYYYMMDD-HHMMSS.md`   | Start and close of the execution session        |
| 3     | `monitoring/checkpoints/stage9-gate-approved.json` | Phase 9E-07 — after all gate criteria confirmed |

---

## 13. Design Fidelity Constraint

Per CEO directive and pipeline Stage 9 scope: **no UI changes are permitted in Stage 9**. All
Kotlin/Compose/XML production code modifications are restricted to:

1. Adding `translatable="false"` XML attributes to `<string>` elements in resource files.
2. Adding i18n guidance XML comments within resource files (comments are not compiled into APK).

The IDS v1.1 (Cartographic Luxe v2.0) prototype design approved in Stage 2 is fully preserved.
Stage 9 does not redesign, reorder, or remove any UI element. This is a string metadata and
documentation phase only.

---

## 14. Assumptions and Constraints

| Assumption / Constraint                                        | Source                  |
| :------------------------------------------------------------- | :---------------------- |
| English is the sole target language at v1.0                    | Q-LANG-1 · PRD §8.1     |
| HardcodedText lint gate is active and CI-blocking              | ADR-005 · Stage 4+      |
| Technology Decision Lock is active — no ADR changes in Stage 9 | Stage 3 gate 2026-06-06 |
| Stage 9 code changes restricted to `translatable="false"` only | CEO directive §13       |
| ADR-005-addendum for taxonomy variance deferred to v1.1+       | §7.2 classification     |
| No Translation Management System (TMS) engagement at v1.0      | Q-LANG-1                |
| No RTL validation at v1.0 (no RTL target languages)            | Q-LANG-1 scope          |

---

## 15. Estimated Timeline

| Phase     | Owner                      | Duration   | Dependency        |
| :-------- | :------------------------- | :--------- | :---------------- |
| 9A        | Kofi (serial)              | 0.5 hr     | Stage 8 gate PASS |
| 9B        | Dario (single worktree)    | 2.0 hrs    | Phase 9A complete |
| 9C        | CPO + CDO + CTO (parallel) | 1.5 hrs    | Phase 9B complete |
| 9D        | Dr. Amara (sequential)     | 1.0 hr     | Phase 9C complete |
| 9E        | Kofi (serial)              | 1.0 hr     | Phase 9D complete |
| **Total** |                            | **~6 hrs** | —                 |

---

_Document produced by CTO Dr. Kenji Nakamura · assisted by Claude Code Executor (Type B Agent)_
_Pipeline authority: `company/pipeline/mobile-development/pipeline.md` §Stage 9_
_Status: DRAFT — awaiting CEO (Peter Chen) + Client (Party A) approval before execution begins_

# ADR-005 Addendum 01 — Production Key Taxonomy Acceptance

| Field          | Value                                                                             |
| :------------- | :-------------------------------------------------------------------------------- |
| **ID**         | ADR-005-ADD-01                                                                    |
| **Parent ADR** | ADR-005 — String Key Taxonomy                                                     |
| **Status**     | ✅ ACCEPTED — Addendum to ADR-005 · CTO namespace authority (ADR-005 §Governance) |
| **Authors**    | CTO Dr. Kenji Nakamura                                                            |
| **Date**       | 2026-06-17                                                                        |
| **Project**    | MAPAPER (`io.dev.mapaper`)                                                        |
| **Trigger**    | Stage 9 i18n audit — Outstanding Issue OI-9B-01 (P2, non-blocking)                |

> **Governance notice.** ADR-005 is PRODUCTION-locked under the Technology Decision Lock
> (pipeline §9 Rule 5). This addendum does **not** alter the locked key inventory or the
> `<feature>_<screen>_<element>` convention — it extends the naming convention table to
> canonicalize the five production patterns confirmed in the Stage 9 audit. Per ADR-005
> §Governance, "CTO Dr. Kenji Nakamura has authority over the key namespace structure."
> No new ADR and no Stage 3 re-entry are required: no locked decision is changed; only
> the conceptual description is made precise to match production reality.

---

## Context

ADR-005 (Stage 3, 2026-06-05) defines the canonical string key taxonomy for MAPAPER. Its
"Decision" section declares that all keys follow a **hierarchical dot-notation** format:
`<feature>.<screen>.<element>` — implemented in XML by replacing dots with underscores.

ADR-005's own §Implementation Notes — Naming Convention table already documents variant
patterns beyond the strict three-segment form:

| Variant per ADR-005 §Implementation Notes | Example from that table             |
| :---------------------------------------- | :---------------------------------- |
| Action / button label                     | `save_crop_action_set_wallpaper`    |
| Accessibility label                       | `a11y_filter_cinematic_description` |
| Error / empty state                       | `error_landmark_panel_empty`        |
| Settings item                             | `settings_telemetry_label`          |

These examples — authored as part of the same locked ADR — already produce keys with four
segments, cross-cutting `a11y_` prefixes, and `error_` namespaces that do not map neatly to
the strict `<feature>.<screen>.<element>` three-part reading.

During **Stage 9 — Internationalization Engineering** (2026-06-17), the CTO architectural
review (OI-9B-01, P2) audited all 173 strings in the production `strings.xml`. Findings:

1. **173 production keys match the ADR-005 key inventory table exactly.** There is no
   inventory discrepancy — the Stage 9 audit confirms zero unrecognized or undocumented keys.

2. **The "three-segment" reading of the Decision section does not describe all 173 keys.**
   Production keys use the following five distinct structural patterns, all of which are
   consistent with the examples already present in ADR-005:

   | Pattern Observed                                 | Representative Example                      |
   | :----------------------------------------------- | :------------------------------------------ |
   | Three-segment standard                           | `landmark_panel_title`                      |
   | Four-segment element-qualified                   | `filter_strip_label_cinematic`              |
   | Three-segment state-variant (no named screen)    | `save_success_toast`                        |
   | Four-to-five-segment empty/action nested         | `landmark_panel_empty_action_reload`        |
   | Cross-cutting prefix (`a11y_`, `error_`, `app_`) | `a11y_landmark_row_description`, `app_name` |

3. **OI-9B-01 classification: P2 documentation gap.** The production keys are of high quality —
   self-documenting, collision-free, and consistent with the intent of ADR-005. The variance is
   a gap between the strict three-part conceptual template in the Decision section and the richer
   production reality already exemplified by ADR-005's own naming convention table. No key
   renames are required; no code changes are required.

---

## Decision

The production key taxonomy for MAPAPER v1.0 is formally canonicalized as the **five-pattern
expanded convention** below. This replaces the strict `<feature>.<screen>.<element>` conceptual
description in the ADR-005 Decision section with the following authoritative model.

### Canonical Naming Convention (supersedes ADR-005 §Implementation Notes — Naming Convention)

| Pattern                  | XML Structure                                   | Example                                     |
| :----------------------- | :---------------------------------------------- | :------------------------------------------ |
| **Standard**             | `<feature>_<screen>_<element>`                  | `landmark_panel_title`                      |
| **Element-qualified**    | `<feature>_<screen>_<element>_<qualifier>`      | `filter_strip_label_cinematic`              |
| **State-variant**        | `<feature>_<state>_<element>`                   | `save_success_toast`, `error_generic_retry` |
| **Nested compound**      | `<feature>_<screen>_<state>_<element>[_<verb>]` | `landmark_panel_empty_action_reload`        |
| **Cross-cutting prefix** | `<prefix>_[<feature>_]<element>[_<type>]`       | `a11y_landmark_row_description`, `app_name` |

**Governing principles (unchanged from ADR-005):**

- Every key must be self-documenting at a glance. The structural pattern chosen for a given
  string is the one that reads most clearly for its UI context.
- Maximum XML name length: 60 characters (unchanged).
- No dots in XML `name` attributes. Dot-notation is conceptual documentation only.
- No purely flat single-segment keys (at minimum one qualifier is required after the namespace
  prefix).
- A new top-level namespace prefix (`<feature>`, or a new cross-cutting prefix) requires CTO
  written approval before any key using it enters `strings.xml` (unchanged from ADR-005).

### Canonical Key Inventory

The **173-key production inventory** audited at Stage 9 — documented in
`stage-9-i18n/STRING-EXTRACTION-HANDOFF.md` (rev `b8ec990`) — is accepted as the canonical
key set for MAPAPER v1.0. The ADR-005 §Implementation Notes — Complete Key Inventory table
remains accurate and is not superseded; it is now understood to enumerate keys using the
five-pattern expanded convention above, not the strict three-segment form.

Summary of the accepted inventory:

| Category     | Total strings | Translatable | Non-translatable (`translatable="false"`) |
| :----------- | :-----------: | :----------: | :---------------------------------------: |
| **v1.0 set** |      173      |     160      |                    13                     |

Format-argument strings (positional `%1$s`, `%1$d`, `%2$s`): 15 keys, all positional —
confirmed conformant for ICU-compatible localization at v1.1+.

---

## Rationale

The R&D team (Android Chapter Lead: Kofi Asante-Mensah) authored the production keys during
Stage 5 following the ADR-005 intent and the naming convention examples — not the strict
three-part template from the Decision section. The resulting inventory is excellent: every
key is self-documenting, no collisions exist, and the key set is directly auditable against
the PRD feature surface. The quality of engineering execution is not in question.

This addendum exists to make the written specification match what the codebase already does,
so that:

1. Engineers onboarding at Stage 10+ find the taxonomy documentation in sync with the code.
2. v1.1+ locale engineers adding `values-zh/strings.xml`, `values-ja/strings.xml`, etc. have
   a precise and complete naming convention to follow — preventing key divergence in translated
   files.
3. The Stage 9 audit finding (OI-9B-01) is formally closed with a documented resolution.

---

## Consequences

### Positive

- Naming convention documentation matches the 173 production keys exactly.
- v1.1+ locale engineering proceeds without ambiguity about the five key patterns.
- OI-9B-01 is closed. No further action required.
- ADR-005's CDO governance clause (display-facing string review authority) is unaffected.

### Negative / Trade-offs

- None. No code changes, no key renames, no tooling updates, and no build impact are required.

---

## Ratification Record

- [x] **CTO Dr. Kenji Nakamura** — authored and endorsed 2026-06-17 · Namespace authority per
      ADR-005 §Governance. All 173 production keys confirmed self-documenting and collision-free.
      Five-pattern expanded convention accurately describes the full inventory. No code changes
      required on ratification. OI-9B-01 closed. ✅
- [x] **CDO Yuki Tanaka-Chen** — concurrence on record via Stage 9 HANDOFF §7B sign-off
      (2026-06-17): "All 14 filter labels match Filter Style Guide v1.1 canonical order and names
      exactly; all 5 brand/attribution strings correctly marked `translatable='false'`." CDO
      display-string review authority (ADR-005 §Governance) is unaffected by this addendum. ✅
- [ ] **User (Party A / CEO)** — awareness via `stage9-gate-approved.json` OI-9B-01 entry.
      This addendum operates under CTO namespace authority. No locked decision is altered.
      User ratification is not required; User may ratify at their discretion. ⬜

---

## Immutability Note

This addendum supplements — and does not replace — ADR-005. ADR-005 remains immutable under
the Technology Decision Lock. Any future change to the five canonical key patterns requires a
new addendum (ADR-005-ADD-02). Any change that introduces a new top-level namespace prefix
requires CTO written approval per ADR-005 §Governance, unchanged.

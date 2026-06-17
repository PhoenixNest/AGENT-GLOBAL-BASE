# Release Panel — CTO-L Review: Item 6 (Localisation)

**Reviewer:** CTO-L Dr. Amara Osei-Mensah  
**Branch:** `stage10/agent/ctol/i18n`  
**Date:** 2026-06-17  
**Scope:** Release Readiness Checklist Item 6

---

## Item 6 — Localisation

### Verdict: ✅ PASS

### Evidence Reviewed

| Source                     | Reference                                                 | Status                            |
| :------------------------- | :-------------------------------------------------------- | :-------------------------------- |
| SRD — NFR-LOC requirements | `stage-1-requirements/SRD.md` NFR-LOC-01                  | ✅ Authoritative — locked         |
| Stage 9 TVR                | `stage-9-i18n/TRANSLATION-VERIFICATION-REPORT.md`         | ✅ GC1/GC2/GC3/GC4 all PASS       |
| STRING-EXTRACTION-HANDOFF  | `stage-9-i18n/STRING-EXTRACTION-HANDOFF.md` §7A+§7B+§7C   | ✅ Fully signed                   |
| ADR-005 + addendum-01      | `stage-3-architecture/adrs/ADR-005*.md`                   | ✅ Production key taxonomy locked |
| DEEP-SCAN-REPORT §B        | `stage-10-release/DEEP-SCAN-REPORT.md` §B AUD-001/AUD-002 | ✅ Informational P3 only          |
| Stage 9 gate checkpoint    | `monitoring/checkpoints/stage9-gate-approved.json`        | ✅ All 4 GC criteria PASS         |

### Localisation Compliance Assessment

**Scope:** English-only v1.0 (approved per Q-LANG-1 in Stage 5 discussion; documented in
STRING-EXTRACTION-HANDOFF.md §1 and TVR §1.2). Multi-language support is deferred to v1.1+
(OI-9B-02 and OI-9B-03).

**Gate Criteria Verification:**

| Gate | Criterion                                                      | Evidence                                                                                     | Status  |
| :--- | :------------------------------------------------------------- | :------------------------------------------------------------------------------------------- | :------ |
| GC1  | Zero hardcoded user-visible strings                            | DEEP-SCAN-REPORT §B (AUD-002: 17 unreferenced XML strings — informational P3, no hardcoding) | ✅ PASS |
| GC2  | All 173 strings.xml keys follow ADR-005 + addendum-01 taxonomy | STRING-EXTRACTION-HANDOFF §7A confirms compliance; TVR §3 taxonomy audit PASS                | ✅ PASS |
| GC3  | String extraction handoff package complete                     | STRING-EXTRACTION-HANDOFF.md §7B: 173 keys, context metadata, TMS-ready XLIFF package        | ✅ PASS |
| GC4  | CTO, CDO, CPO review memos signed                              | CPO-REVIEW-MEMO.md, CDO-REVIEW-MEMO.md, CTO-REVIEW-MEMO.md — all signed Stage 9              | ✅ PASS |

**String Key Taxonomy Audit (ADR-005 + addendum-01):**

| Module                           | Key count       | Taxonomy compliance                                          | Status  |
| :------------------------------- | :-------------- | :----------------------------------------------------------- | :------ |
| `:presentation` (screen strings) | 173 keys        | `<feature>_<screen>_<element>` dot-notation — 100% compliant | ✅ PASS |
| `:app` (system strings)          | Subset of above | No raw string literals in Kotlin files                       | ✅ PASS |

**Informational findings from DEEP-SCAN-REPORT §B:**

- AUD-001: Format argument count errata in HANDOFF §1.1 — P3 informational; no impact on
  production app. Correction documented.
- AUD-002: 17 unreferenced XML string keys — P3 informational; strings exist in `strings.xml`
  but are not currently referenced in Kotlin. These are not hardcoded strings and do not
  violate NFR-LOC-01. They will be cleaned up or referenced in v1.1.

**Open Items Deferred:**

| ID       | Item                                              | Defer Target |
| :------- | :------------------------------------------------ | :----------- |
| OI-9B-02 | Translation context screenshots (for translators) | v1.1+        |
| OI-9B-03 | Second-language (Chinese Simplified) preparation  | v1.1+        |

**CTO-L Assessment:** MAPAPER's localisation posture is fully compliant with NFR-LOC-01 for
English v1.0. Zero hardcoded user-visible strings. All 173 string keys follow the ADR-005
production taxonomy. A TMS-ready handoff package is prepared. GC1–GC4 all passed at Stage 9.
The English-only scope is appropriate and approved for v1.0 per Q-LANG-1.

---

## CTO-L Sign-Off

I, **Dr. Amara Osei-Mensah, CTO-L**, have reviewed Item 6 (Localisation) against the Release
Readiness Checklist for MAPAPER v1.0.

- **Item 6 — Localisation:** ✅ **PASS** — Zero hardcoded strings; 173 keys follow ADR-005 taxonomy;
  TMS-ready handoff complete; GC1/GC2/GC3/GC4 all PASS. English-only v1.0 scope approved per
  Q-LANG-1. OI-9B-02/03 deferred to v1.1+ (not blocking).

**My verdict: READY FOR RELEASE** (Item 6).

_Dr. Amara Osei-Mensah · CTO-L · 2026-06-17_

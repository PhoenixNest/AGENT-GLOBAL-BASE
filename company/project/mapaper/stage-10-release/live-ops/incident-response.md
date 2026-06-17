# MAPAPER — Incident Response Plan

**Owner:** VP Mobile Marcus Andersson  
**Co-owner:** CTO Dr. Kenji Nakamura  
**Version:** 1.0  
**Date:** 2026-06-17  
**Scope:** Live Ops (Stage 11) — post-launch incident management

---

## §1 — Severity Ladder

| Severity  | Definition                                                                                                                   | SLA — First Response | SLA — Resolution         |
| :-------- | :--------------------------------------------------------------------------------------------------------------------------- | :------------------- | :----------------------- |
| **Sev 1** | App crashes on launch; critical flow unavailable for >1% of users; security breach confirmed or suspected; data loss         | 15 minutes           | 4 hours (hotfix release) |
| **Sev 2** | Core feature broken for a significant user segment; P0/P1 defect discovered post-launch; Play Store rating drop >0.5 in 24 h | 1 hour               | 24 hours                 |
| **Sev 3** | Non-critical feature degraded; performance regression measurable via Play Vitals; cosmetic defect affecting >10% of sessions | 4 hours              | 1 week                   |
| **Sev 4** | Minor UX issues; informational; P3 known defects                                                                             | 1 business day       | Next sprint              |

**Escalation path:**

```
Sev 1/2:  VP Mobile (primary)  →  CTO (15 min)  →  CPO + CSO (30 min)  →  CEO (1 h)
Sev 3/4:  VP Mobile            →  CTO (1 h if unresolved)
```

---

## §2 — Rollback Criteria

A Play Store rollback is triggered when any of the following occur:

| Trigger                                 | Threshold                                 | Authority                  |
| :-------------------------------------- | :---------------------------------------- | :------------------------- |
| Crash-free session rate drops below SLO | < 99.5% (7-day rolling)                   | CTO + VP Mobile            |
| ANR rate on Play Console                | > 0.47% (Play Store warning threshold)    | CTO + VP Mobile            |
| Security breach or token leak confirmed | Immediate — no threshold                  | CSO + CTO                  |
| Core flow unavailable (any R1–R6)       | Confirmed in two independent user reports | VP Mobile                  |
| P0 defect discovered post-launch        | Any severity P0                           | CTO — unilateral authority |

**Rollback procedure:**

1. CTO + VP Mobile confirm trigger condition.
2. VP Mobile initiates staged rollout halt via Google Play Console (set rollout to 0%).
3. If a prior stable versionCode exists: initiate rollback to that version on Play Console.
4. CSO notified within 30 minutes of any security-related rollback.
5. CPO and CEO notified within 1 hour.
6. Post-mortem scheduled within 48 hours (see §5 QBR cadence).

---

## §3 — Monitoring Stack

**Primary signals (checked daily by VP Mobile):**

| Signal                  | Source                               | Alert Threshold                              |
| :---------------------- | :----------------------------------- | :------------------------------------------- |
| Crash rate              | Google Play Console → Android Vitals | > 1.16% (Play Store bad behaviour threshold) |
| ANR rate                | Google Play Console → Android Vitals | > 0.47%                                      |
| Crash-free session rate | Derived from ANR+crash data          | < 99.5% (SLO)                                |
| User rating             | Google Play Console → Ratings        | Drop > 0.5 stars in 7 days                   |
| Map tile load errors    | Mapbox Dashboard → Map Loads         | > 5% tile fetch failure rate                 |
| Mapbox API quota        | Mapbox Dashboard → Usage             | > 80% of monthly token budget                |

**No in-app analytics are deployed.** MAPAPER has zero crash reporting SDK (no Firebase
Crashlytics, no Sentry). All crash data is sourced from Google Play Android Vitals only.

**Mapbox telemetry:** Disabled by default (`SR-015`). Opt-in data is user-controlled via
Settings → Privacy. Mapbox dashboard is the only available backend signal for map performance.

---

## §4 — On-Call Assignment

| Role               | Person                     | Responsibility                                               |
| :----------------- | :------------------------- | :----------------------------------------------------------- |
| Primary on-call    | CTO Dr. Kenji Nakamura     | Architecture decisions; hotfix approval; Sev 1/2 authority   |
| Secondary on-call  | VP Mobile Marcus Andersson | Play Console ops; rollout control; user-facing communication |
| Security on-call   | CSO Dr. Sarah Chen         | Token rotation; Mapbox key revocation; MASVS breach response |
| Product escalation | CPO Marcus Tran-Yoshida    | User communication; PRD alignment for hotfix scope           |

**Hotfix branch convention:** `hotfix/mapaper/v1.0.<patch>` branching from the production tag.
Commit format: `fix(<module>): <verb-phrase>` with hyphen-bulleted body (AGENTS.md §8.5).
Hotfix must pass the same Stage 7 test suite (169 tests) before Play Store submission.

---

## §5 — QBR Cadence

| Review          | Date (from launch) | Scope                                                                                                                                |
| :-------------- | :----------------- | :----------------------------------------------------------------------------------------------------------------------------------- |
| **90-day QBR**  | Launch + 90 days   | Play Vitals trends; PERF-OI-001 hardware benchmarks (BM-02/BM-03 on real Pixel Fold); P2-DOG-001 resolution plan; v1.1 feature scope |
| **180-day QBR** | Launch + 180 days  | Crash-free rate vs SLO; Mapbox quota usage; user rating trajectory; v1.1 release readiness                                           |
| **270-day QBR** | Launch + 270 days  | Full live ops audit; localisation expansion (OI-9B-02/03); v1.2 scope                                                                |
| **365-day QBR** | Launch + 365 days  | Annual operations review; certificate pinning (SIS-OI-004) go/no-go; v2.0 roadmap                                                    |

**PERF-OI-001 (mandatory at 90-day QBR):** Real Pixel Fold hardware benchmarks for BM-02
(janky frame %) and BM-03 (memory PSS). Results reported to CTO + CPO. If BM-02 or BM-03
breaches NFR targets on real hardware, a performance hotfix is initiated before the 180-day QBR.

---

## §6 — Error Budget

**SLO:** 99.5% crash-free session rate (7-day rolling average)  
**Error budget:** 0.5% crash/ANR sessions per 7-day window  
**Measurement:** Google Play Console — Android Vitals — "Crash rate" metric

| Condition                          | Action                                           |
| :--------------------------------- | :----------------------------------------------- |
| Rate > 99.5% (below SLO threshold) | Normal operations; monitor weekly                |
| Rate between 99.0%–99.5%           | CTO + VP Mobile review; prepare hotfix candidate |
| Rate < 99.0%                       | Sev 2 incident; hotfix required within 24 hours  |
| Rate < 98.5%                       | Sev 1 incident; rollback + immediate hotfix      |

**Budget burn alert:** If the error budget is consumed > 50% within a 30-day window, the VP
Mobile escalates to CTO + CPO with a root-cause analysis and mitigation plan before the budget
is fully consumed.

---

_Approved by: Marcus Andersson (VP Mobile) · Dr. Kenji Nakamura (CTO) · 2026-06-17_  
_Distribution: CTO · CPO · CSO · CIO · VP Mobile_

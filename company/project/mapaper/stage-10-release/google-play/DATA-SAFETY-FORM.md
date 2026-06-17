# Google Play Data Safety Form — MAPAPER v1.0

**Owner:** CSO Dr. Sarah Chen  
**Phase:** 10B  
**Date:** 2026-06-17  
**Evidence:** SRD v1 (SR-012, SR-014, SR-015, NFR-PRIV-01) · DEEP-SCAN-REPORT.md §C · SIS.md

---

## Section 1 — Data Collection and Sharing

### 1.1 Does your app collect or share any of the required user data types?

**Answer: No** — MAPAPER collects zero user data. No analytics SDK, no crash reporting
service, no Firebase, no Crashlytics, no advertising ID, no device fingerprint is accessed
or transmitted.

| Data type                   | Collected? | Shared? | Evidence                                   |
| :-------------------------- | :--------- | :------ | :----------------------------------------- |
| Location (precise)          | No         | No      | No `ACCESS_FINE_LOCATION` permission       |
| Location (approximate)      | No         | No      | No `ACCESS_COARSE_LOCATION` permission     |
| Personal info (name, email) | No         | No      | No account system                          |
| Financial info              | No         | No      | No payments                                |
| Health and fitness          | No         | No      | N/A                                        |
| Messages                    | No         | No      | No messaging                               |
| Photos/videos               | No         | No      | App writes wallpaper only (scoped storage) |
| Audio                       | No         | No      | N/A                                        |
| Files and docs              | No         | No      | N/A                                        |
| Calendar                    | No         | No      | N/A                                        |
| Contacts                    | No         | No      | N/A                                        |
| App activity                | No         | No      | No analytics                               |
| Web browsing                | No         | No      | N/A                                        |
| App info and performance    | No         | No      | No crash SDK                               |
| Device or other IDs         | No         | No      | Advertising ID not accessed                |

---

## Section 2 — Security Practices

| Question                                                   | Answer                                                         |
| :--------------------------------------------------------- | :------------------------------------------------------------- |
| Is data encrypted in transit?                              | Yes — HTTPS only; `cleartext TrafficPermitted=false` (ADR-009) |
| Does the app follow the Families Policy?                   | No — not targeted at children                                  |
| Does the app provide a way to request data deletion?       | N/A — no data collected                                        |
| Is your app committed to not selling personal information? | Yes (no personal information collected)                        |

---

## Section 3 — Mapbox SDK Data Notice

MAPAPER embeds Mapbox Maps SDK 11.24.3. Mapbox may collect anonymised diagnostic
telemetry from the SDK to improve map services. MAPAPER sets this to **opt-out by default**
(Mapbox telemetry is disabled unless the user explicitly opts in via Settings → Mapbox Telemetry).

| Mapbox telemetry | Default state | User control          |
| :--------------- | :------------ | :-------------------- |
| Off by default   | ✅ Yes        | Toggle in Settings    |
| Privacy Policy   | Mapbox, Inc.  | mapbox.com/legal/tos/ |

Per Google Play policy, if Mapbox telemetry is enabled by the user, anonymised usage data
is sent to Mapbox servers. This is controlled entirely by the user and is not collected by
MAPAPER itself.

**Recommendation:** In the Data Safety form, select "No user data collected by this app."
Add a note in the app description about Mapbox's separate privacy policy.

---

## Section 4 — Permissions Declared

| Permission         | Reason                                    |
| :----------------- | :---------------------------------------- |
| INTERNET           | Required to load Mapbox map tiles         |
| FOREGROUND_SERVICE | Required for wallpaper rendering process  |
| SET_WALLPAPER      | Required to apply map as device wallpaper |

No sensitive permissions (location, camera, microphone, contacts, storage read) are declared.

---

_Produced by CSO Dr. Sarah Chen · Phase 10B · 2026-06-17_

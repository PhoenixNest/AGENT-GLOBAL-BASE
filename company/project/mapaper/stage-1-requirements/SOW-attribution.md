# MAPAPER — Statement of Work Exhibit & Mapbox Attribution Compliance Checklist

**Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
**Document Type:** SOW Exhibit + Attribution Compliance Checklist
**Author:** CLO Dr. Victoria Svensson-Park
**Date:** 2026-05-29
**Status:** Stage 1 Complete — CEO (Peter Chen) + Party A signed 2026-05-31 · Advancing to Stage 2
**Paired Artifacts:** PRD v1 · SRD v1 (`stage-1-requirements/`)
**Authority:** `AGENTS.md` § 4 · `company/pipeline/mobile-development/pipeline.md` Stage 1

---

## Part I — Statement of Work (SOW) Exhibit

---

### 1. Project Overview

| Field                       | Value                                                                     |
| :-------------------------- | :------------------------------------------------------------------------ |
| **Project Name**            | MAPAPER                                                                   |
| **Application Package**     | `io.dev.mapaper`                                                          |
| **Client**                  | Party A (Client #1) — identity held in Party A's secure channel           |
| **Contracted Developer**    | PhoenixNest (the Company) — owner of this workspace                       |
| **Platform**                | Android only (`minSdk = 33` · `targetSdk = 35`) — iOS excluded by Party A |
| **App Category**            | Personalization / Wallpaper                                               |
| **Monetization at v1.0**    | Free — no in-app purchases, no advertising, no subscriptions              |
| **Primary Third-Party SDK** | Mapbox Maps SDK for Android v11.24.3 (Party A's account and token)        |
| **Effective Date**          | 2026-05-29                                                                |

This SOW governs the engagement between Party A and the Company for the design, development, testing, and delivery of the MAPAPER Android application through the Company's thirteen-stage mobile development pipeline (Stages 0–11). Stage 0 (Problem Validation) is complete as of 2026-05-28. This SOW covers Stages 1–10 (Requirements through Release Readiness).

---

### 2. Scope of Work

#### 2.1 What the Company Delivers

The Company will deliver the following across pipeline Stages 1–10:

| Stage | Deliverable                                                                | Owner                   |
| :---- | :------------------------------------------------------------------------- | :---------------------- |
| 1     | Product Requirements Document (PRD) + Security Requirements Document (SRD) | CPO + CSO               |
| 1     | This SOW Exhibit + Mapbox Attribution Checklist                            | CLO                     |
| 2     | Interaction Design Specification (IDS) + prototype                         | CDO + Brand Design      |
| 3     | UML Engineering Package + Architecture Decision Records (ADRs) + TSD       | CTO + CIO               |
| 4     | Implementation Plan + Gantt Chart                                          | CTO                     |
| 5     | Development codebase — Android-only Track A FULL, package `io.dev.mapaper` | Android Lead + R&D team |
| 6     | Architecture & Conformance Review sign-off                                 | Full review panel       |
| 7     | Automated Test Suite + Test Results Report                                 | CTO + Test Lead         |
| 8     | Integrity Verification Sign-off                                            | Full C-suite panel      |
| 9     | Translation structure (English only at v1.0 per Q-LANG-1)                  | CTO-L                   |
| 10    | Release Readiness Report + Google Play submission package                  | CTO + full panel        |

All stage-gate approvals requiring user (CEO) sign-off proceed per `company/pipeline/mobile-development/pipeline.md`.

#### 2.2 Explicitly Out of Scope

The following are **not** deliverables under this SOW and are excluded unless a written amendment is executed:

- iOS development (Party A confirmed Android-only)
- Backend services, cloud infrastructure, or user account system
- Mapbox Geocoding API integration (local-only search at v1.0 per Q-SEARCH-1)
- Offline tile-pack management
- In-app purchases, subscriptions, or advertising integration
- Location-based features requiring `ACCESS_COARSE_LOCATION` or `ACCESS_FINE_LOCATION`
- Localisation beyond English at v1.0 (v1.1+ amendment required)
- Post-release live operations (Stage 11) — separate engagement
- Mapbox account provisioning or management — Party A's responsibility
- Content moderation, user-reporting, or trust-and-safety infrastructure
- Any platform other than Google Play

#### 2.3 Post-Delivery Warranty (CIO-004)

Following the completion of Stage 10 (Release Readiness) and delivery of the Google Play submission
package, the Company warrants that the delivered software will function materially in accordance with
the agreed PRD and SRD for a period of **30 calendar days** from the date of the Stage 10 sign-off
("Warranty Period").

During the Warranty Period:

- The Company will investigate and remediate any defect that constitutes a **P0 or P1** issue (per
  the pipeline defect severity system) at no additional charge.
- Remediation of P2 and P3 defects during the Warranty Period is subject to mutual agreement and
  may be scoped as a separate engagement.
- Defects arising from Party A's changes to the Mapbox account configuration, token rotation
  errors, or modifications to the delivered codebase by Party A or its agents are excluded from
  warranty coverage.

This warranty does not cover: (a) Mapbox platform changes (landmark model updates, style changes,
or API deprecations by Mapbox); (b) Android OS updates that alter app behaviour; (c) Google Play
policy changes; or (d) features or functionality outside the PRD scope.

---

### 3. Mapbox Commercial Terms

#### 3.1 Billing Responsibility

Party A assumes **full and direct** financial responsibility for all costs arising from the use of the Mapbox platform under this engagement. This includes, without limitation:

- Mapbox Maps SDK for Android Monthly Active Users (MAU) billing under Party A's Mapbox account
- Any Mapbox usage overages, tier upgrades, or add-on services Party A elects to enable
- All Mapbox account maintenance and renewal fees

**The Company carries zero Mapbox billing exposure.** The Company does not hold, manage, or co-sign any Mapbox account for this project. Party A is solely responsible for configuring the appropriate billing tier before the app's public launch and for monitoring MAU consumption throughout Stage 11 Live Operations.

#### 3.2 Indemnification — Mapbox Billing

Party A shall indemnify, defend, and hold harmless the Company and its officers, employees, and agents from and against any claims, damages, costs, and expenses (including reasonable legal fees) arising from:

(a) Mapbox billing disputes, overages, or account suspensions attributable to the MAPAPER application;
(b) Party A's failure to maintain a valid, appropriately-scoped Mapbox account with sufficient capacity for the application's user base;
(c) Any third-party claims arising from Mapbox's enforcement of its Terms of Service against Party A's account.

This indemnification obligation survives termination of this SOW.

#### 3.3 MAU Capacity Confirmation Gate (Stage 10)

Prior to the Stage 10 Release Readiness sign-off, Party A must provide written confirmation that its Mapbox account billing tier is sized for the projected launch Monthly Active User count. The Stage 10 Release Readiness Checklist will include this confirmation as a mandatory sign-off item.

---

### 4. Mapbox Access Token — Confidentiality and Handling Obligations

#### 4.1 Company Obligations

The Company commits to the following access-token handling controls, effective from Stage 1 through Stage 10 and binding on all Company personnel with repository access:

| Control                        | Requirement                                                                                            |
| :----------------------------- | :----------------------------------------------------------------------------------------------------- |
| Storage location (development) | Developer machine `local.properties` only — never committed to source control in any form              |
| Storage location (CI/CD)       | CI/CD secret vault only — never stored in repository files, environment variable exports, or logs      |
| Build-time injection           | `local.properties` → Gradle `BuildConfig.MAPBOX_ACCESS_TOKEN`; `local.properties` in `.gitignore`      |
| Plaintext leak prevention      | Pre-commit hook must reject any file staging containing `pk.eyJ` (Mapbox public-key prefix)            |
| Log scrubbing                  | Token value must never appear in `Logcat`, crash reports, analytics payloads, or issue tracker tickets |
| Document exclusion             | Token value must never appear in PRD, SRD, IDS, ADRs, commit messages, or any project document         |
| Downloads token                | `MAPBOX_DOWNLOADS_TOKEN` (SDK dependency token) follows the same `local.properties` protocol           |

The token-handling runbook formalising these controls is a Stage 1 Week 1 deliverable owned jointly by the CSO (Dr. Sarah Chen) and Android Lead (Kofi Asante-Mensah).

#### 4.2 Security Incident Disclosure

The Company disclosed to Party A on 2026-05-28 that the temporary dev token was briefly embedded in a working-tree document (Q&A Document v1.1) before being redacted in v1.2. The document was never committed to git. The Company strongly recommended, and continues to recommend, that Party A rotate the temporary token at the Mapbox dashboard as a defence-in-depth measure. Rotation is a one-click operation and does not require any source-code change.

#### 4.3 Production Token Substitution

Party A will supply the production "Release Access Token" exclusively through Party A's out-of-band secret-handling channel at the Stage 9/Stage 10 boundary. The substitution is a build-configuration-only change: the new token value is placed in `local.properties`; no source-code modifications are required. This process is documented in the token-handling runbook (§4.1 above) and verified at the Stage 10 Release Readiness gate.

---

### 5. Party A Pass-Through Obligations

By executing this SOW, Party A represents, warrants, and agrees that it:

(a) **Has read and accepts Mapbox's Terms of Service** in full, including the non-vehicle-use licence terms, attribution requirements, MAU billing obligations, and the prohibition on bulk redistribution of map imagery and use of Mapbox imagery as training data for any competing map product.

(b) **Will maintain a valid Mapbox account** with a billing tier sufficient to support the application's Monthly Active User count at all times the application is available for download.

(c) **Will not configure the application, or instruct the Company to configure the application, to suppress or hide the mandatory Mapbox and OpenStreetMap attribution** in any version of the application submitted to Google Play.

(d) **Will rotate access tokens** at the Mapbox console when advised to do so by the Company's CSO for security reasons, and on a periodic basis consistent with good security practice at Stage 11 Live Operations.

(e) **Will draft and maintain a user-facing Privacy Policy** covering Mapbox telemetry as a third-party data processor, consistent with the CLO's privacy-policy disclosure requirements set out in §7 below.

(f) **Will ensure its end-user Terms of Service** address the limitations on wallpaper-image redistribution (no bulk redistribution; no use as training data for another map) in accordance with Mapbox's ToS.

---

### 6. Attribution Obligations

#### 6.1 Mandatory Mapbox Attribution — Company's Implementation Commitment

Per Mapbox's Terms of Service and the resolution of Q-ATTRIB-1, the Company will implement the following attribution in every version of the MAPAPER application:

| Element                    | Requirement                                                                                                               |
| :------------------------- | :------------------------------------------------------------------------------------------------------------------------ |
| **Mapbox wordmark / logo** | Must be present and visible on all map views                                                                              |
| **"© Mapbox" text**        | Must be present alongside the wordmark                                                                                    |
| **"© OpenStreetMap" text** | Must be present on all map views displaying OSM-derived data                                                              |
| **Placement**              | Persistent chip at the bottom edge of the map view — never hidden, never toggled off                                      |
| **Opacity**                | Target ≈ 60% opacity over the map surface — readable but non-intrusive per CDO design brief                               |
| **Interactivity**          | Tap on attribution chip opens an attribution detail sheet listing Mapbox + OSM + any other required credits               |
| **Export exclusion**       | Attribution chip is visible in all in-app views but is **not** baked into the captured/exported wallpaper bitmap (Q-WP-2) |
| **Onboarding**             | Attribution chip must be visible during the onboarding "Pick a hero landmark" step (map is displayed)                     |

The full design specification for the attribution chip is a Stage 2 IDS deliverable owned by CDO Yuki Tanaka-Chen.

#### 6.2 Party A's Attribution Non-Circumvention Obligation

Party A must not, at any stage of the project or post-launch, request, instruct, or direct the Company or any third party to configure, modify, or fork the application in any way that suppresses, obscures, or removes the Mapbox or OpenStreetMap attribution required under Mapbox's Terms of Service. Any such instruction is a material breach of this SOW and the Company reserves the right to halt development and seek remediation.

---

### 7. Wallpaper Imagery Rights

The Mapbox Terms of Service permits end users to export and set map imagery as a personal device wallpaper as part of an app feature. The following limitations apply and must be reflected in Party A's user-facing Terms of Service:

| Use                                                                | Permitted |
| :----------------------------------------------------------------- | :-------- |
| End user saves and sets wallpaper on their own device              | ✅ Yes    |
| End user shares a single saved wallpaper with a friend             | ✅ Yes    |
| End user bulk-exports or programmatically downloads imagery        | ❌ No     |
| Third party uses saved wallpaper images to train an AI map product | ❌ No     |
| Commercial redistribution of Mapbox imagery at scale               | ❌ No     |

**CLO Recommendation:** Party A's user-facing Terms of Service for the MAPAPER application must include a clause substantially as follows:

> _"Map imagery displayed in MAPAPER is provided by Mapbox and OpenStreetMap contributors. Images saved or set as wallpapers through this application are licensed for personal use on your own device only. Bulk export, commercial redistribution, or use of saved map imagery to train artificial intelligence models is prohibited by Mapbox's Terms of Service and is not permitted."_

The CLO will review Party A's draft ToS prior to Stage 10 submission as part of the Legal sign-off at that gate.

---

### 8. Monetization Scope

At v1.0, MAPAPER is delivered as a **free application with no in-app purchases, no subscriptions, and no advertising**. This is a deliberate, Party A-confirmed scope decision (Q-MONETIZE-1, resolved 2026-05-28).

Any future monetization — including but not limited to subscription tiers, one-time purchase unlocks, advertising SDK integration, or premium landmark packs — requires:

1. A written SOW amendment signed by both Party A and the Company;
2. A new Stage 0–1 pipeline iteration covering the monetization scope;
3. Legal review of any new data-handling obligations introduced by advertising or payment SDKs.

No monetization feature may be incorporated into the v1.0 codebase under this SOW without the above amendments in place.

---

### 9. Limitation of Liability

#### 9.1 Mutual Cap

Each party's total aggregate liability to the other for any and all claims arising under or in connection with this SOW — whether in contract, tort (including negligence), breach of statutory duty, or otherwise — shall not exceed the total fees paid by Party A to the Company under this SOW in the twelve months immediately preceding the event giving rise to the claim.

#### 9.2 Exclusions from Cap

The liability cap in §9.1 does not apply to:

- Either party's indemnification obligations under §3.2 (Mapbox billing) to the extent they arise from that party's own acts or omissions;
- Liability arising from fraud or fraudulent misrepresentation;
- Liability arising from death or personal injury caused by negligence;
- Party A's obligation to pay fees properly due under this SOW.

#### 9.3 Consequential Loss Exclusion

Neither party shall be liable to the other for any indirect, special, incidental, or consequential loss or damage, including loss of revenue, loss of profit, loss of data, or loss of business, even if advised of the possibility of such loss, **except** that this exclusion shall not apply to claims arising from either party's gross negligence, wilful misconduct, or breach of confidentiality obligations.

#### 9.4 Governing Law

This SOW is governed by the laws of the jurisdiction in which the Company is incorporated. The parties submit to the exclusive jurisdiction of the courts of that jurisdiction for the resolution of any disputes arising under or in connection with this SOW.

---

### 10. Signature Block

By signing below, each party confirms it has read, understood, and agrees to be bound by the terms of this Statement of Work Exhibit.

**Party A Representative**

Signature: \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_
Name: \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_
Title: \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_
Date: \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_

**The Company — PhoenixNest**

Signature: \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_
Name: PhoenixNest (CEO)
Title: Chief Executive Officer
Date: \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_

---

## Part II — Mapbox Attribution Compliance Checklist

> **Purpose:** This checklist is the CLO's tool for verifying that Mapbox ToS attribution requirements are satisfied at every relevant pipeline gate. It is jointly owned by the CLO and CDO and is a mandatory input to the Stage 10 Release Readiness Report. Each gate owner must sign off the items assigned to their stage before the stage can close.

---

### Stage 2 — IDS Attribution Design (Owner: CDO Yuki Tanaka-Chen)

| #     | Requirement                                                                                                                                                                                                                    | Verification Method                                                                                              | Mapbox ToS Basis                          | Status |
| :---- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------- | :---------------------------------------- | :----- |
| A2-01 | IDS includes a dedicated "Attribution Chip" component specification covering: dimensions, opacity (≈ 60%), position (bottom edge, always above safe-area insets), Mapbox wordmark + "© Mapbox" + "© OpenStreetMap" text layout | CDO reviews IDS component spec against this checklist before Stage 2 gate sign-off                               | Mapbox ToS §6 — Attribution               | ⬜     |
| A2-02 | IDS specifies the chip as **non-dismissable** — no close button, no auto-hide after a timeout, no opacity transition to 0%                                                                                                     | CDO confirms no dismiss affordance in IDS chip component spec                                                    | Mapbox ToS §6 — Persistent Attribution    | ⬜     |
| A2-03 | IDS specifies an attribution detail sheet (accessible via tap on the chip) listing: "© Mapbox", "© OpenStreetMap contributors", and any other Mapbox-required credits in the current ToS                                       | CDO confirms detail sheet design in IDS                                                                          | Mapbox ToS §6 — Complete Attribution      | ⬜     |
| A2-04 | IDS confirms the chip is present on every map-bearing screen: main map, Preview & Crop screen, and onboarding landmark-picker step                                                                                             | CDO marks each screen in the IDS screen inventory as "Attribution chip: present"                                 | Mapbox ToS §6 — All Map Views             | ⬜     |
| A2-05 | IDS explicitly notes the chip is **absent from the exported wallpaper bitmap** (not baked in), consistent with Q-WP-2 resolution                                                                                               | CDO annotates the wallpaper export screen spec with "Attribution excluded from bitmap export — in-app view only" | Q-WP-2 decision · Mapbox ToS §6 carve-out | ⬜     |

---

### Stage 5 — Development Implementation (Owner: Android Lead Kofi Asante-Mensah)

| #     | Requirement                                                                                                                                                                      | Verification Method                                                                                        | Mapbox ToS Basis                 | Status |
| :---- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------- | :------------------------------- | :----- |
| A5-01 | Attribution chip composable implemented using `MapboxMap`'s built-in attribution overlay OR a custom composable exactly matching the IDS spec from Stage 2 (A2-01 through A2-05) | Android Lead confirms implementation in Stage 5 development log entry                                      | Mapbox ToS §6                    | ⬜     |
| A5-02 | Chip is positioned using `WindowInsets` padding to remain above navigation bar and safe-area insets on all supported devices (Pixel, Samsung, foldable)                          | Android Lead tests on ≥ 3 form factors; documents in DEVELOPMENT-LOG.md                                    | Mapbox ToS §6                    | ⬜     |
| A5-03 | Attribution detail sheet implemented: tap gesture on chip opens a `ModalBottomSheet` with "© Mapbox" + "© OpenStreetMap contributors" + any required Mapbox links                | Android Lead confirms in DEVELOPMENT-LOG.md; CDO visually verifies at Stage 6 demo                         | Mapbox ToS §6                    | ⬜     |
| A5-04 | `PixelCopy` wallpaper capture explicitly excludes the attribution chip layer: chip composable `alpha = 0` (or equivalent) is applied before capture and restored after           | Android Lead code review confirms chip exclusion from bitmap; captured bitmap inspected to confirm absence | Q-WP-2 · Mapbox ToS §6 carve-out | ⬜     |
| A5-05 | Attribution chip is present in the in-app Preview & Crop screen (the user sees it before committing the wallpaper)                                                               | Android Lead confirms in DEVELOPMENT-LOG.md; CDO verifies at Stage 6 demo                                  | Mapbox ToS §6                    | ⬜     |

---

### Stage 6 — Architecture & Conformance Review (Owner: CTO Dr. Kenji Nakamura · CDO sign-off)

| #     | Requirement                                                                                                                       | Verification Method                                                                                                                                               | Mapbox ToS Basis       | Status |
| :---- | :-------------------------------------------------------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------------------- | :----- |
| A6-01 | Live demo conducted by CDO confirms attribution chip is visible on all map-bearing screens (main map, Preview & Crop, onboarding) | CDO performs live walkthrough; all review-panel members observe chip presence                                                                                     | Mapbox ToS §6          | ⬜     |
| A6-02 | Defect report confirms no P0/P1 defect attributable to attribution chip absence, obscuring, or incorrect opacity                  | CTO signs off defect report; zero attribution-related P0/P1 items outstanding                                                                                     | Pipeline P0/P1 rules   | ⬜     |
| A6-03 | Attribution chip is absent from the captured wallpaper bitmap (automated test or screenshot comparison confirms)                  | Test Lead (Priscilla Oduya) adds a test case that captures a wallpaper bitmap and asserts the "© Mapbox" string is not present in the image EXIF or pixel content | Q-WP-2 · Mapbox ToS §6 | ⬜     |

---

### Stage 10 — Release Readiness (Owner: CLO Dr. Victoria Svensson-Park)

| #      | Requirement                                                                                                                                                                  | Verification Method                                                                          | Mapbox ToS Basis                         | Status |
| :----- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------- | :--------------------------------------- | :----- |
| A10-01 | CLO verifies attribution chip text against **current Mapbox ToS wording** (Mapbox may update required credit text between Stage 2 and Stage 10)                              | CLO reads Mapbox ToS §6 as at Stage 10 date; confirms chip text matches current requirements | Mapbox ToS §6 (current at release)       | ⬜     |
| A10-02 | Google Play store listing does not contain any claim that the app provides offline or Mapbox-independent functionality that is inconsistent with Mapbox's service dependency | CLO reviews final store listing copy before submission                                       | Mapbox ToS — Accurate Representation     | ⬜     |
| A10-03 | Party A's user-facing Privacy Policy includes the Mapbox telemetry disclosure (see §III below) and has been signed by Party A                                                | CLO reviews and confirms Party A's signed Privacy Policy is on file                          | Q-TEL-1 · GDPR / PDPA minimum disclosure | ⬜     |
| A10-04 | Party A's user-facing Terms of Service includes the wallpaper imagery use restrictions (§7 above)                                                                            | CLO reviews and confirms Party A's signed ToS is on file                                     | Mapbox ToS §4 — Downstream Obligations   | ⬜     |
| A10-05 | CLO provides written legal sign-off for Release Readiness Report (Item #4 — Security; combined with CSO sign-off on OWASP MASVS compliance)                                  | CLO signature on Stage 10 RELEASE-CHECKLIST.md                                               | Pipeline Stage 10 gate                   | ⬜     |

---

## Part III — Privacy Policy Disclosure Checklist (Mapbox Telemetry · Q-TEL-1)

> **Purpose:** Verifies that the privacy policy drafted by the CLO, reviewed by Party A, and published with the MAPAPER application accurately discloses Mapbox telemetry as required by applicable data-protection law. The CLO drafts; Party A reviews, approves, and signs. The signed privacy policy must be on file before Stage 10 closes.

| #    | Disclosure Requirement                                                                                                                                                                                        | Responsible Party                                                             | Deadline                                   | Status |
| :--- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | :---------------------------------------------------------------------------- | :----------------------------------------- | :----- |
| P-01 | Privacy policy identifies **Mapbox Inc.** as a third-party data processor whose SDK is embedded in the application                                                                                            | CLO drafts; Party A approves                                                  | Stage 1 (this deliverable is the template) | ⬜     |
| P-02 | Privacy policy describes the nature of data collected by Mapbox telemetry: usage events, device identifiers, approximate location (from IP address, not GPS), map interaction events                          | CLO drafts; references Mapbox's current Privacy Policy for authoritative list | Stage 1 draft · Stage 10 final             | ⬜     |
| P-03 | Privacy policy explains that Mapbox telemetry is **on by default** and provides clear instructions for opting out via the in-app Settings toggle                                                              | CLO drafts; CDO confirms toggle UI description matches IDS at Stage 2         | Stage 2 IDS alignment                      | ⬜     |
| P-04 | Privacy policy includes a link to Mapbox's own Privacy Policy (`https://www.mapbox.com/legal/privacy`)                                                                                                        | CLO includes in draft; confirmed active at Stage 10                           | Stage 10                                   | ⬜     |
| P-05 | Privacy policy states that the MAPAPER application itself collects **no Personally Identifiable Information** — no account system, no location data beyond Mapbox's IP-derived approximation, no payment data | CLO drafts; CSO confirms against SRD privacy posture                          | Stage 1 draft                              | ⬜     |
| P-06 | Privacy policy is published at a publicly accessible URL included in the Google Play store listing before app submission                                                                                      | Party A hosts and publishes; Company confirms URL is live at Stage 10         | Stage 10                                   | ⬜     |
| P-07 | Party A signs and returns an executed copy of the privacy policy to the CLO for retention in the project legal file                                                                                           | Party A                                                                       | Stage 10 (before submission)               | ⬜     |

---

## Document Version History

| Version | Date       | Author                         | Changes                                                                                                                                  |
| :------ | :--------- | :----------------------------- | :--------------------------------------------------------------------------------------------------------------------------------------- |
| 1.0     | 2026-05-29 | CLO Dr. Victoria Svensson-Park | Initial draft — SOW Exhibit (§§1–10) + Attribution Compliance Checklist (Stage 2, 5, 6, 10) + Privacy Policy Disclosure Checklist (§III) |

---

**Maintained By:** CLO Dr. Victoria Svensson-Park
**Authority:** `AGENTS.md` § 4 · `company/pipeline/mobile-development/pipeline.md` Stage 1

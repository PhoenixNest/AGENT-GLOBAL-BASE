# Phase 6E Screenshot Evidence

**Project:** MAPAPER · **Stage:** 6 — Architecture & Conformance Review  
**Captured:** 2026-06-15 · **Device:** Pixel_Fold AVD (emulator-5554) · **Total:** 36 PNG files

All screenshots were captured by CDO Yuki Tanaka-Chen during the Phase 6E live demo (D1–D13
checkpoints). They constitute the visual evidence record for the Stage 6 gate.

---

## D1 — Onboarding Flow (IDS §7)

| File                     | What It Shows                                                     |
| :----------------------- | :---------------------------------------------------------------- |
| `01-app-launch.png`      | WelcomeScreen — two-color tagline, amber CTA                      |
| `d1-features-screen.png` | FeaturesScreen — "WHAT YOU'LL GET" with 3 feature rows, amber CTA |
| `d1-pick-landmark.png`   | PickLandmarkScreen — 6-tile grid, no tile selected, CTA disabled  |
| `d1-tile-selected.png`   | PickLandmarkScreen — Eiffel Tower selected, CTA active (amber)    |

**Verdict:** D1 ✅ PASS

---

## D3 — MapScreen Chrome (IDS §3)

| File                                | What It Shows                                      |
| :---------------------------------- | :------------------------------------------------- |
| `05-map-home-screen.png`            | MapScreen chrome — filter strip + FAB dock visible |
| `10-map-home-chrome-persistent.png` | MapScreen chrome persistent after interaction      |

**Verdict:** D3 ✅ PASS

---

## D4 — Filter Strip Order & AGSL Effects (IDS §4 / ADR-003)

| File                             | Filter Active | Notes                                               |
| :------------------------------- | :------------ | :-------------------------------------------------- |
| `d4-original-filter.png`         | Original      | Full-colour pass-through                            |
| `d4-noir-filter.png`             | Noir          | B&W desaturated with grain                          |
| `d4-sepia-filter.png`            | Sepia         | Warm-brown historical register                      |
| `d4-tilt-shift-filter.png`       | Tilt-Shift    | Vertical-band miniature effect                      |
| `d4-faded-filter.png`            | Faded         | Lifted blacks, analogue film                        |
| `d4-cool-filter.png`             | Cool          | Blue-shifted colour temperature                     |
| `d4-vignette-filter.png`         | Vignette      | Radial darkening frame                              |
| `d4-cinematic-filter.png`        | Cinematic     | Orange-teal prestige grade                          |
| `06-landmark-panel-all-view.png` | — (context)   | 2-col FilterGrid confirming IDS §S5-A07 strip order |

8 of 14 filters captured. Strip order confirmed: ORIGINAL → DRAMA → MONO → NOIR → SEPIA →
BLEACH_BYPASS → COOL → TILT_SHIFT → VIGNETTE → WARM → CINEMATIC → CROSS_PROCESS → FADED →
VIVID. DESIGN-P1-001 confirmed RESOLVED.

**Verdict:** D4 ✅ PASS

---

## D5 — Browse Panel: Featured + Country Landmarks (IDS §5)

| File                                          | What It Shows                                      |
| :-------------------------------------------- | :------------------------------------------------- |
| `07-landmark-panel-country-header.png`        | COUNTRY LANDMARKS amber section header             |
| `d5-country-landmarks-header.png`             | COUNTRY LANDMARKS header + UAE group visible       |
| `08-landmark-panel-chip-scroll-australia.png` | Australia chip selected → scroll-to-section active |

Note: `06-landmark-panel-all-view.png` also confirms Featured section and CDO-DEMO-002 finding
(PREMIUM badge on individual Featured rows — IDS §5.1 header-only spec violated).

**Verdict:** D5 ✅ PASS (CDO-DEMO-002 P2 defect logged — deferred to v1.1)

---

## D6 — Landmark flyTo + Detail Card (IDS §6)

| File                            | What It Shows                                        |
| :------------------------------ | :--------------------------------------------------- |
| `d6-flyto-preview-obelisco.png` | Obelisco Detail Card + Buenos Aires 3D city geometry |
| `d6-random-flyto-madrid.png`    | RANDOM flyTo — Madrid Puerta de Atocha station       |

**Verdict:** D6 ✅ PASS

---

## D7 — Search Sheet (IDS §8)

| File                        | What It Shows                         |
| :-------------------------- | :------------------------------------ |
| `d7-search-sheet-open.png`  | Search sheet open, keyboard visible   |
| `d7-search-results-eif.png` | Query "eif" → Tour Eiffel result card |

**Verdict:** D7 ✅ PASS

---

## D8 — History Sheet (IDS §9)

| File                   | What It Shows                                      |
| :--------------------- | :------------------------------------------------- |
| `d8-history-sheet.png` | History — Madrid + Tour Eiffel entries, timestamps |

**Verdict:** D8 ✅ PASS

---

## D9 — Settings Sheet (IDS §10 / SRD §15)

| File                                      | What It Shows                                         |
| :---------------------------------------- | :---------------------------------------------------- |
| `09-settings-sheet-open.png`              | Settings sheet open, initial state                    |
| `09-settings-sheet-autohide-disabled.png` | Auto-hide Controls toggle OFF (client approval)       |
| `d9-settings-map-display.png`             | MAP DISPLAY section — 4 toggles (incl. telemetry OFF) |
| `d9-settings-privacy-help.png`            | PRIVACY + HELP sections                               |

SEC-P1-001 evidence: `d9-settings-map-display.png` confirms Mapbox Telemetry toggle defaults
to OFF, consistent with `SettingsUiState.telemetryEnabled = false`.

**Verdict:** D9 ✅ PASS

---

## D10 — Tutorial Replay (IDS §7.2)

| File                                | What It Shows                                   |
| :---------------------------------- | :---------------------------------------------- |
| `02-tutorial-step0-next-button.png` | Tutorial Step 0 — "Next →" full-width (initial) |
| `03-tutorial-step1-back-next.png`   | Tutorial Step 1 — Back + "Next →" side-by-side  |
| `04-tutorial-step2-got-it.png`      | Tutorial Step 2 — Back + "Got it! ✓"            |
| `d10-tut-step0-next-fullwidth.png`  | Tutorial Step 0 replay — "Next →" full-width    |
| `d10-tut-step1-back-next.png`       | Tutorial Step 1 replay — Back + "Next →"        |
| `d10-tut-step2-got-it.png`          | Tutorial Step 2 replay — "Got it! ✓"            |
| `d10-tutorial-step0-replay.png`     | Tutorial Step 0 (alternate capture)             |

**Verdict:** D10 ✅ PASS

---

## D12 — Expanded Layout ControlRail (IDS §S5)

| File                                   | What It Shows                                                 |
| :------------------------------------- | :------------------------------------------------------------ |
| `d12-expanded-layout-control-rail.png` | Full MapScreen expanded layout — 2-col FilterGrid ControlRail |

**Verdict:** D12 ✅ PASS

---

## Miscellaneous / Supporting Captures

| File                                     | What It Shows                          |
| :--------------------------------------- | :------------------------------------- |
| `09-panel-close-animation-dismissed.png` | Browse panel close animation mid-frame |

---

## Evidence Coverage Summary

| Checkpoint | Files | Verdict | IDS Section |
| :--------- | :---- | :------ | :---------- |
| D1         | 4     | ✅ PASS | §7          |
| D3         | 2     | ✅ PASS | §3          |
| D4         | 9     | ✅ PASS | §4          |
| D5         | 3     | ✅ PASS | §5          |
| D6         | 2     | ✅ PASS | §6          |
| D7         | 2     | ✅ PASS | §8          |
| D8         | 1     | ✅ PASS | §9          |
| D9         | 4     | ✅ PASS | §10         |
| D10        | 7     | ✅ PASS | §7.2        |
| D12        | 1     | ✅ PASS | §S5         |

D2 (WelcomeScreen animation), D11 (Save+Set flow), D13 (inspection summary) are non-visual
checkpoints documented in `DEFECT-REPORT.md` §Phase 6E CDO Live Demo Inspection Report.

---

_Evidence captured by: CDO Yuki Tanaka-Chen (Phase 6E live demo, 2026-06-15)_  
_Device: Pixel_Fold AVD · Package: `io.dev.mapaper`_

# MAPAPER — Stage 5 Gantt Chart

> **Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
> **Stage:** 4 deliverable — Stage 5 work schedule
> **Produced by:** CTO Dr. Kenji Nakamura
> **Date:** 2026-06-06
> **Total Duration:** 11 weeks (Track A, 7 engineers)

> ⚠️ STAGE 3 DECISIONS ARE LOCKED. Technology lock is active per ADR-001 through ADR-009 + TSD v1.0.

---

## Gantt Chart

> **Note:** W1 start date (`2026-07-07`) is a **notional placeholder** — Stage 5 cannot begin
> until the CEO Stage 4 gate is approved and all pre-Stage-5 entry gates are cleared (see §
> Pre-Stage-5 Entry Gates below). Dates will be confirmed and updated upon gate approval.

```mermaid
gantt
    title MAPAPER Stage 5 — Implementation Schedule (11 Weeks)
    dateFormat  YYYY-MM-DD
    axisFormat  %m/%d

    section Phase 1 — Foundation (W1–W2, 14 tasks)
    Gradle multi-module setup · build config · Hilt · security controls   :p1a, 2026-07-07, 7d
    strings.xml scaffold · SingleActivity · CI/CD · SAST integration      :p1b, after p1a, 7d

    section Phase 2 — Data + Domain (W3–W4, 16 tasks)
    Domain models · repository interfaces · UseCases                      :p2a, after p1b, 7d
    LightPresetSelector · DataSources · AGSL engine · unit tests ≥80%     :p2b, after p2a, 7d

    section Phase 3 — Presentation Layer (W5–W7, 16 tasks)
    ViewModels · MapScreen · camera integration (flyTo/easeTo ≤2s)        :p3a, after p2b, 7d
    FilterStrip · ModalBottomSheets · FAB stack · connectivity detection   :p3b, after p3a, 7d
    SettingsSheet · IDS typefaces · ViewModel tests ≥80%                  :p3c, after p3b, 7d

    section Phase 4 — Save+Set + Onboarding (W8–W9, 8 tasks)
    SaveCaptureUseCase · PreviewCropScreen · WallpaperManager · MediaStore :p4a, after p3c, 7d
    Full save+set flow (≤1.5s) · OnboardingActivity · instrumented tests  :p4b, after p4a, 7d

    section Phase 5 — Integration + Polish (W10–W11, 13 tasks)
    Accessibility · zero-PII check · CTO-09 · performance profiling       :p5a, after p4b, 7d
    String audit · smoke tests (3× devices) · APK size · handoff package  :p5b, after p5a, 7d

    section Parallel Tracks — Phase 5 (W10–W11)
    Q-LM-1 spike — mapboxIconId audit and population                      :crit, qlm1, after p4b, 14d
    SR-007 runbook + Security Implementation Specification signing         :crit, sr007, after p4b, 14d
    CTO internal review — diff vs Stage 3 UML package                     :crit, ctoreview, after p4b, 14d

    section Milestones
    M1 — Phase 1 Complete (CI green · pre-commit hook active)             :milestone, m1, after p1b, 0d
    M2 — Phase 2 Complete (domain + AGSL engine · ≥80% unit tests)        :milestone, m2, after p2b, 0d
    M3 — Phase 3 Complete + Design Fidelity Checkpoint (CDO sign-off)     :milestone, m3, after p3c, 0d
    M4 — Phase 4 Complete (save+set ≤1.5s · FLAG_SECURE verified)         :milestone, m4, after p4b, 0d
    M5 — Phase 5 Complete + Stage 5 → Stage 6 Handoff                    :milestone, m5, after p5b, 0d
```

---

## Phase Detail

```
Week  Phase                     Activity Summary
────  ─────────────────────     ─────────────────────────────────────────────────────────
W1    Phase 1 — Foundation      Gradle multi-module setup; Kotlin K2 + AGP 9.2.0 config;
                                Hilt wiring; two-token protocol + pre-commit hook; R8 rules;
                                Network Security Config; CI/CD + SAST setup (Semgrep + CodeQL)

W2    Phase 1 — Foundation      strings.xml scaffold + HardcodedText lint rule; SingleActivity
      (continued)               + Cartographic Luxe base theme; key-index.csv committed
                                ✦ MILESTONE: Phase 1 Complete — CI green, pre-commit hook active

W3    Phase 2 — Data + Domain   Domain models + repository interfaces; UseCases (landmarks,
                                light preset, filters, history, settings, wallpaper)

W4    Phase 2 — Data + Domain   LightPresetSelector (dawn/day/dusk/night, ZoneId, 60s poll);
      (continued)               LandmarkJsonDataSource; all RepositoryImpl classes (DataStore);
                                AGSL Filter Engine (14 RuntimeShaders, compile-at-init);
                                unit tests ≥80% coverage on :domain
                                ✦ MILESTONE: Phase 2 Complete — all domain interfaces + data sources ready

W5    Phase 3 — Presentation    MapViewModel + LandmarkPanelViewModel + FilterViewModel +
                                SettingsViewModel implemented; MapScreen + MapboxMap composable;
                                camera integration (flyTo/easeTo ≤2s); CameraParams binding

W6    Phase 3 — Presentation    FilterStrip LazyRow (14 chips, RenderEffect integration);
      (continued)               Time-of-day lighting wired to Mapbox Standard setLights();
                                LandmarkPanelSheet + SearchSheet + HistorySheet ModalBottomSheets;
                                FAB stack (amber bronze #E8A74B); connectivity detection (≤5s)

W7    Phase 3 — Presentation    SettingsSheet (telemetry toggle, attribution chip);
      (continued)               IDS v2.0 typefaces applied (Bonheur Royale, Roboto Mono, Google Sans Flex);
                                ViewModel unit tests + Compose integration tests ≥80%;
                                ✦ MILESTONE: Phase 3 Complete — all screens live end-to-end
                                ★ MILESTONE: Design Fidelity Checkpoint (CDO + CTO + Android Lead)
                                             CDO reviews all screens vs IDS Cartographic Luxe v2.0
                                             Sign-off memo produced; P2/P3 defects logged

W8    Phase 4 — Save+Set        SaveCaptureUseCase (PixelCopy API); PreviewCropScreen
                                (FLAG_SECURE applied, ADR-007); WallpaperManager.setBitmap();
                                MediaStore scoped write to Pictures/Mapaper/

W9    Phase 4 — Save+Set        Full save+set flow wired (≤1.5s end-to-end);
      (continued)               OnboardingActivity + navigation guard;
                                instrumented tests (FLAG_SECURE, WallpaperManager, MediaStore)
                                ✦ MILESTONE: Phase 4 Complete — save+set ≤1.5s verified

W10   Phase 5 — Integration     Accessibility audit (TalkBack, 48dp touch targets, contentDescription);
      ↳ Q-LM-1 spike            [PARALLEL] Kofi audits mapboxIconId for all 350 landmarks
      ↳ SR-007 runbook          [PARALLEL] CSO + Kofi produce token-handling runbook
                                Zero-PII verification; performance profiling (cold start ≤2.5s,
                                FPS ≥55, APK ≤35MB); String Extraction Readiness Check (Tomas Dvoracek)
                                CTO-09 open item resolved (Mapbox telemetry API method verification)
                                ★ CTO INTERNAL REVIEW begins (W10)

W11   Phase 5 — Integration     Final strings.xml completeness check; APK size verification;
      (continued)               End-to-end smoke test (3× physical API 33 devices, all R1–R6 flows);
      ↳ Q-LM-1 closed           Q-LM-1 spike results filed; gaps documented
      ↳ SR-007 signed           SR-007 runbook + SIS signed by CSO + CTO
                                ★ CTO INTERNAL REVIEW complete — architectural compliance sign-off memo
                                progress.md + session-log.md + checkpoint.json updated
                                ✦ MILESTONE: Phase 5 Complete
                                ★ MILESTONE: Stage 5 → Stage 6 Handoff
                                             VP Mobile + Test Lead notified
```

---

## Milestone Table

| #   | Milestone                      | Week | Owner                             | Gate?                                                                |
| --- | ------------------------------ | ---- | --------------------------------- | -------------------------------------------------------------------- |
| M1  | Phase 1 Complete               | W2   | Kofi Asante-Mensah (Android Lead) | CI green, pre-commit hook, key-index.csv present                     |
| M2  | Phase 2 Complete               | W4   | Kofi Asante-Mensah                | Domain interfaces + data sources + AGSL engine + ≥80% unit tests     |
| M3  | Phase 3 Complete               | W7   | Kofi Asante-Mensah                | All screens live end-to-end, ≥80% :presentation tests                |
| M4  | Design Fidelity Checkpoint     | W7   | CDO Yuki Tanaka-Chen (chair)      | CDO sign-off memo required; P0/P1 design defects block Stage 6       |
| M5  | Phase 4 Complete               | W9   | Kofi Asante-Mensah                | Save+set ≤1.5s, FLAG_SECURE verified, onboarding guard active        |
| M6  | CTO Internal Review (start)    | W10  | CTO Dr. Kenji Nakamura            | Review begins after W9 exit gate                                     |
| M7  | Phase 5 Complete               | W11  | CTO Dr. Kenji Nakamura            | All open items closed, performance targets met, SIS signed           |
| M8  | CTO Internal Review (complete) | W11  | CTO Dr. Kenji Nakamura            | Architectural compliance sign-off memo issued                        |
| M9  | Stage 5 → Stage 6 Handoff      | W11  | VP Mobile Marcus Andersson        | Handoff package delivered to Test Lead Priscilla Oduya + Aisha Patel |

---

## Parallel Track Summary (Phase 5)

```
Phase 5 (W10–W11) — Parallel Workstreams
──────────────────────────────────────────

Main track    W10: accessibility + connectivity + CTO-09 + performance profiling
              W11: string audit + smoke tests + APK size check

Q-LM-1 spike  W10: audit mapboxIconId vs Mapbox POI icon catalogue
              W11: populate values or document fallback; close Q-LM-1

SR-007        W10: CSO + Kofi draft token runbook (rotation, incident, revocation)
              W11: finalize + sign SR-007; CSO signs SIS; CTO countersigns SIS

CTO Review    W10: review begins (diff vs Stage 3 UML package)
              W11: sign-off memo issued; handoff package assembled
```

---

## Pre-Stage-5 Entry Gates (Must be complete before W1)

| Gate   | Item                                         | Owner      | Status               |
| ------ | -------------------------------------------- | ---------- | -------------------- |
| GATE-1 | SR-007 token runbook signed                  | CSO + Kofi | **Open**             |
| GATE-2 | Security Implementation Specification signed | CSO + CTO  | **Open**             |
| GATE-3 | Stage 4 (this plan) approved by CTO + User   | CTO + User | **Pending approval** |

> Stage 5 Week 1 cannot begin until GATE-1, GATE-2, and GATE-3 are all closed.

---

_Produced by CTO Dr. Kenji Nakamura · MAPAPER Stage 4 · 2026-06-06_

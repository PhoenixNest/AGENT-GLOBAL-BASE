# Phase 5 Closing Verification — Remediation Execution Tracker

> **Companion to:** `remediation-orchestration-plan.md`
> **Parent branch:** `company/dev/mapaper` · **Started:** 2026-06-11
> **Legend:** ⬜ pending · 🟦 in progress · ✅ merged · 🧪 gate-checked

---

## Workstream status

| WS  | Findings                                 | Owner                                | Branch                                     | Status | Worker commit | Integration merge |
| :-- | :--------------------------------------- | :----------------------------------- | :----------------------------------------- | :----- | :------------ | :---------------- |
| A   | F5 (P1), F1a (P2)                        | Priya Narayanan / Nina Bergström     | `agent/eng-persistence/restore-and-labels` | ✅     | `002e796`     | `808e5c9`         |
| B   | F6 (P1)                                  | Tariq Al-Hassan                      | `agent/eng-graphics/save-pixelcopy`        | ✅     | `3840bd1`     | `7f28787`         |
| C   | F3 (P2), F1b (P2), F1d (P3), F1c (P3)    | Sofia Rezende / CDO Yuki Tanaka-Chen | `agent/eng-onboarding/gating-and-visuals`  | ✅     | `01c8807`     | `2a45738`         |
| D   | F4a (P2), F4b (P2), F1c/F1e/F1f/F1g (P3) | Jan Kowalski / Amira Voss            | `agent/eng-ui/map-chrome`                  | ✅     | `35869a2`     | `3fafa24`         |
| E   | F2 (P3)                                  | Android squad (parallel)             | `agent/eng-hygiene/comment-cleanup`        | ✅     | `563dd84`     | `db82210`         |

---

## Finding-level checklist

| Finding  | Fix                                                                               | Status                        |
| :------- | :-------------------------------------------------------------------------------- | :---------------------------- |
| F5 (P1)  | Persist `last_landmark_id` on navigate; restore on cold start (featured fallback) | ✅                            |
| F6 (P1)  | PixelCopy window capture; hide chrome during capture; restore chrome on failure   | ✅                            |
| F3 (P2)  | Mandatory landmark selection (`enabled` gate); remove default-on-skip             | ✅                            |
| F1a (P2) | Map-label defaults → `false`                                                      | ✅                            |
| F1b (P2) | Curated global `ONBOARDING_IDS` (9 landmarks)                                     | ✅                            |
| F4a (P2) | Status-bar inset handling for overlays/chrome                                     | ✅                            |
| F4b (P2) | Rail scrim fully fades before the rail edge (no seam)                             | ✅                            |
| F1c (P3) | Onboarding tile thumbnails                                                        | ✅ (assets found — see notes) |
| F1d (P3) | Onboarding heading in Bonheur Royale                                              | ✅                            |
| F1e (P3) | Canonical filter grid order                                                       | ✅                            |
| F1f (P3) | Remove flag emojis from country chips                                             | ✅                            |
| F1g (P3) | Remove per-row star icons                                                         | ✅                            |
| F2 (P3)  | Strip requirement-ID tokens from code comments                                    | ✅                            |

---

## Quality-gate log

| Gate | Description                                                      | Result                             |
| :--- | :--------------------------------------------------------------- | :--------------------------------- |
| G0   | Gradle toolchain validation (`gradlew help`)                     | ✅ BUILD SUCCESSFUL (Gradle 9.4.1) |
| G1   | `:app:compileDebugKotlin` (post WS-A…WS-E, final)                | ✅ BUILD SUCCESSFUL                |
| G2   | Unit-test sources (`:presentation` + `:domain` test) compile     | ✅ BUILD SUCCESSFUL                |
| G3   | Comment hygiene (F2) — no requirement-ID tokens in code comments | ✅                                 |
| G4   | Prototype fidelity sign-off (Party A / CEO)                      | ⬜ pending review                  |

---

## Notes

- 2026-06-11 — Branch `agent/eng-persistence/restore-and-labels` provisioned off `company/dev/mapaper@f32fc47`. WS-A started.
- 2026-06-11 — WS-A merged (`808e5c9`, `--no-ff`): wired existing `LAST_LANDMARK_ID` key; persist on `navigateToLandmark`; restore on `loadInitialLandmark` with random fallback; map-label defaults flipped to `false`; 3 new `MapViewModelTest` cases. Compile + tests green.
- 2026-06-11 — WS-B merged (`7f28787`, `--no-ff`): window capture via `PixelCopy` (fixes blank/black wallpaper from `SurfaceView`); `NowPill`/Brief/`AttributionChip` hidden during capture; chrome restored on pre-preview capture failure. `:app:compileDebugKotlin` green.
- 2026-06-11 — WS-C merged (`2a45738`, `--no-ff`): new `GetOnboardingLandmarksUseCase` (9 curated global landmarks + featured fallback); `Start Exploring` gated on selection; onboarding heading in Bonheur Royale; CDO amended IDS §6 Screen 3. `:app:compileDebugKotlin` green.
- 2026-06-11 — **F1c initially deferred (asset-blocked):** first pass searched only `presentation` and found no bundled landmark art, so F1c was scoped out pending an Art drop.
- 2026-06-11 — **F1c reopened and resolved (WS-D):** a wider scan found bundled PNG thumbnails under `app/src/main/assets/images/` covering 6 of the 9 curated onboarding landmarks. `PickLandmarkScreen` tiles now decode the bundled asset when present and fall back to the deterministic `landmarkGradient(id)` swatch otherwise — matching the existing `LandmarkRow` behaviour, with no new dependency. The 3 ids without art degrade gracefully to the gradient.
- 2026-06-11 — WS-D merged (`3fafa24`, `--no-ff`): F4a status/navigation-bar insets on all chrome under edge-to-edge; F4b control-rail scrim re-rendered as a corner-anchored ellipse (no hard seam); F1e canonical filter order; F1f flag emojis removed from country chips/headers; F1g per-row star removed (header star kept); F1c onboarding tile thumbnails. `:app:compileDebugKotlin` + `:presentation:testDebugUnitTest` green.
- 2026-06-11 — WS-E merged (`db82210`, `--no-ff`): F2 comment hygiene. Stripped requirement-ID / project-management traceability tokens (ADR, DF, MTR, NFR, PA, P3-RISK, SR, CTO, CDO), IDS section refs, prototype CSS-selector references, and Phase/Stage metadata from KDoc and inline comments across 53 files; logic-relevant intent preserved. Only the external `Mapbox ToS §2.4` reference retained as a binding legal constraint. Comment-only — no behavioural or signature change.
- 2026-06-11 — **Final compile gate (post WS-E):** `:app:compileDebugKotlin :presentation:compileDebugUnitTestKotlin :domain:compileTestKotlin` → **BUILD SUCCESSFUL** (only pre-existing Mapbox/Compose deprecation warnings remain). The `:app:processDebugAndroidTestManifest` path is blocked offline by an unresolved `androidx.test.ext:junit:1.7.0` artifact (environmental; instrumented tests were never part of the local verification path) — does not affect main or unit-test compilation.
- 2026-06-11 — All five workstreams integrated onto `company/dev/mapaper`. Per the AGENTS.md §8.5 Phase-5 lifecycle, the five merged worker branches were pruned post-integration (`git branch -d`); full history is preserved via the `--no-ff` merge commits and the worker SHAs recorded above. `git worktree prune` confirmed no dangling worktrees. Branch state clean: `company/dev/mapaper` + `master` only.

# Phase 5 Closing Verification — Remediation Orchestration Plan

> **Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
> **Document Type:** Multi-agent remediation orchestration plan (swarm + git-tree)
> **Stage:** 5 — Software Development · Closing Verification · **Remediation**
> **Prepared for:** Party A (Client #1) · CEO Peter Chen
> **Orchestrator / Integration Authority:** CTO Dr. Kenji Nakamura · Android Lead Kofi Asante-Mensah
> **Date:** 2026-06-11
> **Status:** 🟩 AUTHORIZED — client approved the fix plan; CEO issued 9 execution directives
> **Parent branch:** `company/dev/mapaper` (tip `f32fc47`)

---

## 1. Authorization & Scope

The client **approved** the closing-verification fix plan (`closing-verification-findings.md` §9). The CEO
issued nine execution directives covering: multi-agent/swarm + git-tree development, branch-strategy
determination and cleanup, CC-00 (Dr. Elias Vance) engineering integration, PowerShell-correct tooling,
commit-rule compliance with accurate line endings, monitoring-doc upkeep, a **compilable** end state,
highly-readable code comments (no "task content" comments), and faithful reproduction of the **Phase 2
prototype**.

Scope = the six confirmed findings and their sub-items (F1a–F1g, F2, F3, F4a, F4b, F5, F6).

---

## 2. CC-00 / ASE Engineering Grounding (Directive 3)

This remediation is executed as an **Agent Systems Engineering (ASE)** workload, grounded in the
five CC-00 layers and Dr. Vance's engineering doctrine:

| CC-00 layer                    | Applied here                                                                                                                                                                                                                                 |
| :----------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **L2 Context Engineering**     | Each workstream receives a **Scoped handoff** (only its files + the interface contracts in §6). Shared-API changes use explicit contracts so no agent needs the whole codebase in context.                                                   |
| **L3 Harness Engineering**     | The build is treated as an **automated quality gate**: `compileDebugKotlin` + affected unit tests must pass before a workstream is integrated. Capture/IO failure paths (F6) follow the error-boundary pattern (timeout + graceful restore). |
| **L5 Multi-Agent Engineering** | Work is partitioned into role-owned workstreams using the repo's established `agent/<role>` branch swarm (cf. Phase 5C `agent/eng3..6`), integrated with `--no-ff` merge bubbles for a clean audit trail.                                    |
| **ASE governance**             | The prototype is the **single source of truth** (Directive 9); P1 items block the gate and cannot be trimmed-to-pass (`AGENTS.md` §9 Rules 6–7).                                                                                             |

**Vance doctrine in force:** _isolation enables safe parallelism · handoffs are contracts, not hints ·
gates over heroics (let the compiler/tests prove correctness) · context is the scarce resource (scope each
agent tightly) · the spec (prototype) is law._

---

## 3. Git-Tree Strategy Determination (Directive 2)

**Decision:** Use **branch-per-workstream off the `company/dev/mapaper` tip**, integrated sequentially
into `company/dev/mapaper` with `--no-ff` merges — the repo's established swarm pattern. Physical
`git worktree` directories are **intentionally not** spun up for the four functional workstreams.

**Rationale (situation-appropriate per the git-worktree-orchestration guidance):**

1. The findings share **hub files** (`MapScreen.kt`, `SettingsRepositoryImpl.kt`) and **interface
   contracts** (e.g. `SaveUiState` shape, label-flag fields). Physical worktrees optimize for
   _concurrent, disjoint_ agents; this work is _coordinated and coupled_, so concurrency would create
   merge conflicts in compile-critical Compose code.
2. A **single Gradle compile gate** (Directive 7) must validate the **integrated** tree. One working tree
   avoids redundant per-worktree Gradle syncs on an 8 GB-VRAM / single-SSD machine (`AGENTS.md` §10).
3. **Sequencing each branch from the latest `dev` tip** means shared files are edited safely in
   succession (each branch already contains the prior workstream's merge) — the benefit a worktree would
   provide (isolation) is achieved by branch ordering, without the cost.

**Where the swarm runs truly parallel:** the **comment-hygiene sweep (WS-E)** is mechanical and
file-disjoint by module, so it is dispatched as a genuine parallel sub-agent swarm.

**Five-phase lifecycle mapping:** Provision = `git checkout -b agent/<role>/<task>` · Execute = atomic
worker commits · Integrate = `git merge --no-ff` into `company/dev/mapaper` · Resolve = N/A (sequenced,
conflict-free by construction) · Clean up = delete merged branches (§9).

---

## 4. Personnel Assignments (Directive 1)

| Workstream                                                                               | Branch                                     | Assigned personnel                                                                                          | Why                                                       |
| :--------------------------------------------------------------------------------------- | :----------------------------------------- | :---------------------------------------------------------------------------------------------------------- | :-------------------------------------------------------- |
| **Orchestration / Integration / Review**                                                 | —                                          | **CTO Dr. Kenji Nakamura** (#25) · **Kofi Asante-Mensah** — Android Lead (#28)                              | Stage 5 owner; architectural compliance + merge authority |
| **WS-A** Persistence/restore + label defaults (F5, F1a)                                  | `agent/eng-persistence/restore-and-labels` | **Priya Narayanan** — Sr Android, offline-first (#63) · **Nina Bergström** — android-data-layer (#37)       | DataStore persistence + restore-on-launch                 |
| **WS-B** Save subsystem PixelCopy + teardown (F6)                                        | `agent/eng-graphics/save-pixelcopy`        | **Tariq Al-Hassan** — Sr Android, kotlin-advanced/architecture (#65)                                        | Surface capture + save flow                               |
| **WS-C** Onboarding gating + global list + Bonheur Royale + tile art (F3, F1b, F1d, F1c) | `agent/eng-onboarding/gating-and-visuals`  | **Sofia Rezende** — Sr Android, a11y/testing (#64) · **CDO Yuki Tanaka-Chen** (#1)                          | Flow gating + IDS §6 amendment + typography               |
| **WS-D** Map chrome: insets, rail scrim, filter order, chips/stars (F4a, F4b, F1e–g)     | `agent/eng-ui/map-chrome`                  | **Jan Kowalski** — Android, Jetpack Compose (#35) · **Amira Voss** — Frontend Chapter Lead, immersion (#49) | Edge-to-edge insets + scrim + Compose UI fidelity         |
| **WS-E** Comment hygiene sweep (F2)                                                      | `agent/eng-hygiene/comment-cleanup`        | Android squad (parallel by module)                                                                          | Strip ID tokens, keep logic comments                      |
| **Verification gate**                                                                    | —                                          | **Priscilla Oduya** — Test Lead (#27) · **Ananya Krishnan** — SDET (#60)                                    | Compile + unit-test + fidelity sign-off                   |

CDO Yuki Tanaka-Chen also owns the **IDS v1.1 §6 / §2.2 amendment** (onboarding gating + onboarding
heading typography), tracked as a documentation follow-up.

---

## 5. Workstream Execution Order (dependency-sequenced)

1. **WS-A** (data foundation: repo API + state defaults) →
2. **WS-B** (save; independent of A but sequenced for a clean gate) →
3. **WS-C** (onboarding; new use case/constant + typography) →
4. **WS-D** (map chrome; consumes A's label defaults + B's `SaveUiState`) →
5. **WS-E** (comment hygiene across the now-final code) →
6. **Compile + test gate** → **monitoring update** → **branch cleanup**.

---

## 6. Interface Contracts (Scoped Handoffs)

| Contract                                                                          | Producer | Consumer                              | Stability guarantee                                                                |
| :-------------------------------------------------------------------------------- | :------- | :------------------------------------ | :--------------------------------------------------------------------------------- |
| `SettingsRepository.getLastLandmarkId(): Flow<String?>` / `setLastLandmarkId(id)` | WS-A     | WS-A (MapViewModel)                   | New methods on the domain interface; backed by the existing `LAST_LANDMARK_ID` key |
| Map-label default = `false` (`showPlace/Road/Poi/TransitLabels`)                  | WS-A     | WS-D (`MapboxMapContent` reads state) | Field names unchanged; only defaults flip                                          |
| `SaveUiState` shape (`capturedBitmap`, `saveResult`, capture-failure signal)      | WS-B     | WS-D (`MapScreen` save orchestration) | WS-B keeps existing field names; any failure flag is additive                      |
| `loadInitialLandmark(initialId: String?)` on `MapViewModel`                       | WS-A     | WS-A (`MapScreen` `LaunchedEffect`)   | Replaces the prior `initialLandmarkId`-only effect                                 |
| `ONBOARDING_IDS` editorial landmark list                                          | WS-C     | WS-C (`OnboardingViewModel`)          | New domain use case/constant; no cross-WS surface                                  |

---

## 7. Commit & Line-Ending Conventions (Directive 5)

- **Worker commit subject:** `agent/<role>: <verb-phrase> (Finding <n>)` — imperative, lowercase, ≤72 chars.
- **Integration merge subject:** `[MAPAPER] <type>(closing-verify): merge agent/<role> — <summary>`.
- **Body:** hyphen-bulleted discrete changes (file → what/why). A bodyless commit is a P2 defect.
- **Author:** `PhoenixNest <xenomega@163.com>` (repo default; no co-author/attribution trailers).
- **Line endings:** `core.autocrlf=true`; `.kt` normalizes to LF in-repo / CRLF in working tree; `.md`/`.json`
  are CRLF per `.gitattributes`. Working-tree consistency is verified before each commit.

---

## 8. Quality Gates (Directive 7)

- **G1 Compile:** `./gradlew :app:compileDebugKotlin` (and dependent modules) — **must pass**.
- **G2 Unit tests:** affected `:presentation` / `:domain` suites — **must pass**.
- **G3 Hygiene:** Prettier on changed Markdown; no remaining requirement-ID tokens in code comments.
- **G4 Fidelity (Directive 9):** each fix checked against `prototype.html` / prototype screenshots.

---

## 9. Branch Cleanup Plan (Directive 2)

After all merges land on `company/dev/mapaper` and G1–G4 pass, delete the merged worker branches
(`git branch -d agent/eng-*/*`) and run `git worktree prune` (no-op if none created). The `--no-ff`
merge bubbles remain as the audit trail.

---

## 10. Monitoring Updates (Directive 6)

`monitoring/progress.md` (closing-verification remediation status), a new
`monitoring/sessions/session-20260611-closing-verify.md` session log, and a
`monitoring/checkpoints/closing-verification-complete.json` checkpoint are updated on completion.
The execution tracker (`execution-tracker.md`) is updated per workstream.

---

_Prepared under CTO Dr. Kenji Nakamura · Stage 5 closing-verification remediation · 2026-06-11_

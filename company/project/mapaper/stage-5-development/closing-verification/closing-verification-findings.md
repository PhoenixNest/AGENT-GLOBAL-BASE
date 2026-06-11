# Phase 5 Closing Verification — Conformance Findings Report

> **Project:** MAPAPER — Android 3D-Landmark Wallpaper App (Mapbox Standard)
> **Document Type:** Phase 5 Closing (Final) Verification — Conformance Findings
> **Stage:** 5 — Software Development · Phase 5 (Integration & Polish) · **Closing Verification**
> **Prepared for:** Party A (Client #1) · CEO Peter Chen
> **Prepared by:** AI Executor Agent (Stage 5 closing-verification scan)
> **Date:** 2026-06-11
> **Status:** 🟥 FINDINGS SUBMITTED FOR REVIEW — remediation **not started**
> **Authority gate:** No source code has been changed. Per CEO/Party A direction, this report is
> submitted for review **first**; remediation will begin **only after explicit CEO + client
> permission** (`AGENTS.md` §3.2, §9 Rule 4).

---

## 1. Purpose & Scope

This is the **closing (final) verification of Phase 5** — the conformance gate before Phase 5 is
declared complete. During final verification of the running Android build against the approved Stage
2 prototype, Party A and the CEO raised **six** feedback items. As instructed, this report:

1. Re-reviews the Stage 2 deliverables (`prototype.md`, `IDS.md`, **and the runnable**
   `prototype.html`) a second time.
2. Compares the **current Android build** (`screenshot/android-emulator/`) against the **approved
   prototype** (`screenshot/prototype/` + `prototype.html`).
3. Traces every deviation to its **root cause in the Android source** (file + line).
4. Records findings in tables with a recommended severity and the **client-approved** remediation
   direction (§8).

> **The prototype is the source of truth.** Where `IDS.md` text and the runnable `prototype.html`
> disagree (Finding 3, §5), the client and CEO have directed that the **prototype behaviour wins**.

---

## 2. Executive Summary

All six items are **confirmed**. The build is functionally rich but has **two core-feature breaks**
(Save-Wallpaper capture, cold-start landmark restore), several **visual/workflow conformance gaps**,
and a **code-hygiene cleanup** request. These defects were **not caught** by the Phase 5 internal
sign-offs — the CTO Review Memo asserts `D-01 IDS fidelity ✅ "All screens match IDS v1.1"` and the
Smoke Test Report marks `R6 Save+Set ✅ PASS` and cold-launch `R1 ✅ PASS`, all contradicted by the
screenshots. This is itself a closing-verification finding (§6).

| #   | Party A Item                          | Verdict      | Recommended Severity\* | Primary Root Cause (file)                                |
| :-- | :------------------------------------ | :----------- | :--------------------- | :------------------------------------------------------- |
| 1   | UI not fully faithful to prototype    | ✅ Confirmed | P2 (+ P3 sub-items)    | Label defaults `true`; onboarding uses featured, not IDs |
| 2   | Traceability comments in code         | ✅ Confirmed | P3                     | ~139 ID-tagged lines across ~47 source files             |
| 3   | Onboarding lets user skip selection   | ✅ Confirmed | P2                     | `PickLandmarkScreen.kt` button has no `enabled` guard    |
| 4a  | Overlay does not cover the status bar | ✅ Confirmed | P2                     | Overlay scrim / system-bar inset handling                |
| 4b  | Strange right-side shadow (large)     | ✅ Confirmed | P2                     | `MapScreen.kt` `ControlRail` radial gradient clip        |
| 5   | Last landmark not restored on restart | ✅ Confirmed | **P1**                 | No `last_landmark` persistence/restore in `MapViewModel` |
| 6   | Display broken after "Save Wallpaper" | ✅ Confirmed | **P1**                 | `SaveViewModel` captures via `View.draw()` (blank map)   |

\* _Severity is a recommendation per `AGENTS.md` §4.4. Final P2/P3 classification is the
User's/panel's call; P0/P1 are non-overridable. See §7._

---

## 3. Methodology & Evidence Base

| Source                | Artifact                                                                            |
| :-------------------- | :---------------------------------------------------------------------------------- |
| Prototype (visual)    | `screenshot/prototype/{mobile-devices,large-screen-devices}/*.png`                  |
| Android (visual)      | `screenshot/android-emulator/{mobile-devices,large-screen-devices}/*.png`           |
| Prototype (behaviour) | `stage-2-prototype-ids/prototype.html` (authoritative runnable)                     |
| Spec (design)         | `stage-2-prototype-ids/prototype.md` · `IDS.md` · `filter-style-guide.md`           |
| Code                  | `codebase/{app,presentation,domain,data}/src/**` (generated `build/` dirs excluded) |
| Phase 5 sign-offs     | `CTO-REVIEW-MEMO.md` · `smoke-test-report.md` (claims contradicted by screenshots)  |

---

## 4. Detailed Findings

### Finding 1 — UI not fully faithful to the prototype

| #   | Element                  | Prototype (expected)                                                                                                                                                                                    | Android (observed)                                                                                                             | Root cause (file:line)                                                                                                                                                                 | Sev. |
| :-- | :----------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | :----------------------------------------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--- |
| 1a  | **Map labels**           | All 4 label layers **OFF** ("clean wallpaper aesthetic"); `prototype.html:4153-4156` all `false`; IDS §5.8                                                                                              | Place/POI/road/transit labels **ON** ("Melbourne Museum", "Qutub Minar Complex", pink POI pins)                                | `SettingsUiState.kt:16-19` all `= true`; `SettingsRepositoryImpl.kt:100,107,114,121` default `?: true`                                                                                 | P2   |
| 1b  | **Onboarding tiles**     | 9 curated **global** landmarks via `ONBOARDING_IDS` (Eiffel, Big Ben, Colosseum, Burj Khalifa, Tokyo Tower, Sagrada, Statue of Liberty, Sydney Opera, Frauenkirche) — `prototype.html:4309-4328`, PA-01 | 9 consecutive **NYC** landmarks (Statue of Liberty, Empire State, Brooklyn Bridge, …) — the exact `slice(0,9)` bug PA-01 fixed | `OnboardingViewModel.kt:27,39` uses `getFeaturedLandmarksUseCase().first()`; `PickLandmarkScreen.kt:141` `take(9)` — `ONBOARDING_IDS` never implemented (docstring 63-64 claims PA-01) | P2   |
| 1c  | **Onboarding tile art**  | Tiles show line-art thumbnails where available (PA-04) + gradient                                                                                                                                       | Tiles show **plain maroon gradients only** (no thumbnails)                                                                     | `PickLandmarkScreen.kt:214` background = `landmarkGradient(id)` only; no image layer                                                                                                   | P3   |
| 1d  | **Onboarding heading**   | "Your first landmark." in **Bonheur Royale** display script                                                                                                                                             | Plain bold sans-serif                                                                                                          | `PickLandmarkScreen.kt:105-111` uses `titleLarge`/`FontWeight.Bold` (IDS §2.2 conflict — see §5)                                                                                       | P3   |
| 1e  | **Filter order (large)** | 2-col grid in canonical IDS §8.1 order (Original→Warm→Cinematic→X-Proc→Faded→Vivid→Drama→Mono→Noir→Sepia→Bleach→Cool→Tilt-Shift→Vignette)                                                               | Grid order scrambled after "Drama" (Sepia/Bleach/Tilt-Shift/Vignette/Mono/Noir/Cool)                                           | `FilterGrid` column/row fill order vs `FilterType` enum — confirm in `component/filter/FilterGrid.kt`                                                                                  | P3   |
| 1f  | **Country chips**        | Plain text chips ("All", "Argentina", …) — no flags                                                                                                                                                     | Chips carry **flag emojis** (🇦🇷, 🇦🇺, …)                                                                                        | Landmark panel chip composable (additive — confirm with CDO)                                                                                                                           | P3   |
| 1g  | **Featured rows**        | No per-row star icon (star only in section header)                                                                                                                                                      | Each featured row prefixed with a ⭐ star                                                                                      | Landmark panel row composable (additive — confirm with CDO)                                                                                                                            | P3   |

**Visual evidence:** `…/main-screen-immersive.png` (labels, both form factors); `…/onboarding-screen-3.png`
(tiles); `…/large-screen-devices/main-screen-with-action-panel.png` (filter order); `…/mobile-devices/main-screen-landmarks-list-bottom-sheet.png`
(chips/stars).

---

### Finding 2 — Requirement/decision IDs in code comments

A full-codebase scan of source (`**/src/**/*.kt`, generated `build/` excluded) found **~139 ID-tagged
lines across ~47 files** (counting `ADR-`, `NFR-`, `SR-`, `IDS §`, `MTR-`, `DF-`, `PA-`, `P3-RISK`,
`CTO-`, `PRD`, `SRD`, `CDO-`). Highest-density files: `MapScreen.kt` (16), `PickLandmarkScreen.kt`
(14), `LandmarkPanelSheet.kt` (13). Exclude false positives — the AGSL `resolution` uniform
(`MapScreen.kt:489`, `AgslShaderSources.kt`) is a shader variable, not a requirement tag. The exact
cited comment exists verbatim:

```104:104:company/project/mapaper/codebase/presentation/src/main/java/io/dev/mapaper/presentation/ui/component/map/MapboxMapContent.kt
            // Apply user's telemetry consent to the Mapbox SDK (CTO-09 resolution, SRD SR-015).
```

| Pattern observed                              | Representative locations                                                                                   |
| :-------------------------------------------- | :--------------------------------------------------------------------------------------------------------- |
| `(CTO-09 resolution, SRD SR-015)`             | `MapboxMapContent.kt:104`                                                                                  |
| `(ADR-00x)` / `(ADR-002 §2)`                  | `MapScreen.kt:68,92,142,…`, `MapaperApplication.kt:9,19,20`, `FilterShaderCache.kt:12,18`, many others     |
| `(NFR-DATA-01, ADR-004)` / `(NFR-NET-01)`     | `HistoryRepositoryImpl.kt:28`, `ConnectivityOverlay.kt:30`                                                 |
| `(IDS §5.x, PA-0x)` / `(PRD CTO-06)`          | `TutorialOverlay.kt:44`, `OnboardingViewModel.kt:21`, `PickLandmarkScreen.kt:64,153`, `HistoryEntry.kt:11` |
| `Q-LM-1`, `DF-0xx`, `Task 4.07`, `(R1)`, `§…` | `Landmark.kt:21`, `MapboxMapContent.kt:24,25`, `MapScreen.kt:95`                                           |

**Severity:** P3 (code hygiene; client-requested). The RTM remains the out-of-code traceability
record, so removing in-code IDs does not lose project-level traceability.

---

### Finding 3 — Onboarding allows entering the app with no landmark selected

| Aspect         | Prototype (source of truth)                                                         | Android (observed)                                     |
| :------------- | :---------------------------------------------------------------------------------- | :----------------------------------------------------- |
| Button initial | `<button id="btn-start-exploring" disabled>` — **disabled** (`prototype.html:2971`) | "Start Exploring" **always enabled** with no selection |
| Enable trigger | Enabled only after a tile tap (`prototype.html:4348-4353`)                          | No enable/disable logic                                |
| Proceed guard  | `if (!state.selectedOnboardLandmark) return;` (`prototype.html:4358-4364`)          | Proceeds with `selectedLandmarkId = null`              |

**Root cause (code):** `PickLandmarkScreen.kt:164` — the `Button` has no `enabled` parameter (comment
line 163: _"always enabled … default landmark used if none selected"_); `OnboardingViewModel.kt:64-69`
forwards a **nullable** `selectedLandmarkId`.

> **Document conflict (see §5):** the code follows `IDS.md` §6 ("enabled without selection"), but
> `prototype.md` + `prototype.html` **require** selection. **Resolved:** selection is mandatory
> (prototype wins); CDO to amend IDS §6. **Severity: P2.**

---

### Finding 4 — Overlay/status-bar coverage & large-screen right-side shadow

**4a — Overlay does not cover the immersive status bar.** Both activities are edge-to-edge
(`MainActivity.kt:36`, `OnboardingActivity.kt:15` `enableEdgeToEdge()`), but a full-codebase scan finds
**no system-bar inset handling anywhere** — no `WindowInsets`, `statusBarsPadding()`,
`systemBarsPadding()`, or `navigationBarsPadding()`. Chrome/overlays instead use **fixed** paddings
(NowPill `top = 24dp` `MapScreen.kt:214-216`; PreviewCrop top spacer `48dp` `PreviewCropScreen.kt:128`;
SideSheet `Spacer(40dp)` `ResponsiveSheet.kt:149`), so the status-bar band is not accounted for. The
prototype dims the **entire** screen (~65%) including the status-bar band
(`…/mobile-devices/new-user-intro-dialog-1.png`); the Android backdrop reads far lighter and leaves an
abrupt top seam. The tutorial scrim is declared `fillMaxSize()` + `Color.Black.copy(alpha = 0.65f)`
(`TutorialOverlay.kt:62-65`); remediation should add inset-aware padding and confirm scrim coverage
on-device. **P2.**

**4b — Strange right-side shadow (large screen).** Confirmed: a hard **vertical shadow band cuts
across the map** (`…/large-screen-devices/main-screen-with-action-panel.png`). Root cause:

```432:446:company/project/mapaper/codebase/presentation/src/main/java/io/dev/mapaper/presentation/ui/screen/MapScreen.kt
            .drawBehind {
                // radial-gradient(ellipse at 100% 100%) — anchored at the rail's bottom-right corner
                drawRect(
                    Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to BgDeep.copy(alpha = 0.72f),
                            0.28f to BgDeep.copy(alpha = 0.44f),
                            0.56f to BgDeep.copy(alpha = 0.18f),
                            0.80f to Color.Transparent,
                        ),
                        center = Offset(size.width, size.height),
                        radius = maxOf(size.width, size.height) * 1.1f,
                    ),
                )
            }
```

The gradient is painted **inside the 360dp rail** with a radius of ≈ screen-height, so its alpha is
still high at the rail's left edge → the painted rect ends abruptly = a visible vertical seam over
the map. The prototype's side panel fades smoothly to transparent with no seam.

**Second shadow candidate (panel-open states).** The large-screen **side sheet** itself casts a drop
shadow via `.shadow(elevation = 24.dp, shape = SidePanelShape, clip = false)` + a 1dp `BorderSubtle`
edge over a 55% scrim (`ResponsiveSheet.kt:137-145`). Remediation should check **both** mechanisms —
the `ControlRail` radial gradient (action-panel state) **and** this `SideSheet` shadow/border
(landmarks/history/settings panel states) — to confirm which the client's screenshot flags. **P2.**

---

### Finding 5 — Last viewed landmark not restored on cold start (P1)

| Aspect            | Prototype (source of truth)                                                                            | Android (observed)                |
| :---------------- | :----------------------------------------------------------------------------------------------------- | :-------------------------------- |
| Persist on view   | `store("last_landmark", id)` on selection and every navigation/random (`prototype.html:4361,4864`)     | Not persisted anywhere            |
| Restore on launch | `restoreSession()` loads `last_landmark`, flies there (featured fallback) (`prototype.html:5402-5432`) | Shows the **global/world camera** |
| Spec              | IDS §7.2 — "App opens → Last landmark shown at current lightPreset"                                    | —                                 |

**Root cause (code):** `MapViewModel.init` (`MapViewModel.kt:52-56`) never reads a persisted landmark;
`navigateToLandmark` (`:84-97`) never persists one; `MapScreen.kt:97-99` sets a landmark only from
`initialLandmarkId`, which `MainActivity.kt:39,51` fills **only** from the onboarding intent extra; on
a normal cold start it is `null`, so `MapboxMapContent.kt:41-45` leaves the global camera
(`lngLat(0,20)`, `zoom 1.5`). Note: a `LAST_LANDMARK_ID` (`last_landmark_id`) key **is already
defined** in `DataModule.kt:49` but is **never read or written** — the scan finds the definition only
(no `SettingsRepository` API, no `MapViewModel` usage). Remediation can wire the existing key rather
than add a new one. **P1.**

---

### Finding 6 — Display logic broken after "Save Wallpaper" (P1)

**Observed:** Save does **not** present the prototype's "Save as Wallpaper" modal (preview + "SET ON"
radios + "SET WALLPAPER"/"SAVE TO GALLERY"). Instead: **mobile** shows the **Landmark Brief** over
the bare map (`…/mobile-devices/main-screen-save-bottom-sheet.png`); **large screen** shows a mostly
**black screen** with the rail bleeding through (`…/large-screen-devices/main-screen-save-side-sheet.png`).

**Root cause (code):**

```58:79:company/project/mapaper/codebase/presentation/src/main/java/io/dev/mapaper/presentation/ui/viewmodel/SaveViewModel.kt
    // Captures the root view hierarchy via View.draw() on a hardware-canvas-backed Bitmap.
    // PixelCopy.request(Window,...) was removed in API 36; this path uses the HWUI draw-to-bitmap
    // pipeline instead ...
    private suspend fun captureViewToBitmap(rootView: View): Bitmap = withTimeout(3_000) {
        suspendCancellableCoroutine { continuation ->
            rootView.post {
                try {
                    val bitmap = Bitmap.createBitmap( ... Bitmap.Config.ARGB_8888 )
                    rootView.draw(Canvas(bitmap))
                    continuation.resume(bitmap)
                ...
```

`View.draw(Canvas)` on a software bitmap does **not** capture the Mapbox `SurfaceView`/`TextureView`
→ a **blank/black** frame (large screen) or a thrown draw that cancels the flow leaving the bare map

- Landmark Brief (mobile). Because `PreviewCropScreen` is gated on `capturedBitmap != null`
  (`MapScreen.kt:267-296`), a null/blank capture yields exactly the broken states observed. IDS §5.7
  specifies a **`PixelCopy`** capture (`PixelCopy` is not removed — only certain `Window` overloads are
  deprecated; surface/window+`Handler` overloads remain). **P1.**

**Secondary defect — post-save teardown.** Even when a capture exists, the success path tears the
overlay down too early: on `WallpaperSet`/`SavedToGallery`, `PreviewCropScreen.kt:97-115` calls
`showSnackbar(...)` then immediately `onResultConsumed()` + `onCancel()`, and `onCancel`
(`MapScreen.kt:289-293`) resets `SaveUiState()` and `isSaving = false` — removing the overlay **and its
`SnackbarHost`** before the confirmation can render; on error the overlay instead stays up. There is no
success dialog. This post-save flow needs correcting alongside the capture fix. **P1.**

---

## 5. Phase 2 Document Re-Review — Conflicts Found

| Topic                 | `IDS.md`                                                    | `prototype.md` / `prototype.html`                 | Resolution (client-directed)                                   |
| :-------------------- | :---------------------------------------------------------- | :------------------------------------------------ | :------------------------------------------------------------- |
| Onboarding gating     | §6 Screen 3: "enabled **without** selection (uses default)" | "enabled **after** tile tap" / `disabled` + guard | **Mandatory selection** (match prototype); CDO to amend IDS §6 |
| Onboarding title font | §2.2: Onboarding Title = Google Sans Flex 700               | Renders in Bonheur Royale display script          | **Use Bonheur Royale** (match prototype)                       |

---

## 6. Closing-Verification Process Finding — Internal Sign-offs Contradicted

| Sign-off claim                                                       | Reality (this report)                       |
| :------------------------------------------------------------------- | :------------------------------------------ |
| `CTO-REVIEW-MEMO.md` D-01: "IDS fidelity ✅ — All screens match IDS" | Findings 1, 3, 4 are visible IDS deviations |
| `smoke-test-report.md` R6 Save+Set ✅ PASS                           | Finding 6 — save UI does not render         |
| `smoke-test-report.md` R1 cold-launch ✅ PASS                        | Finding 5 — cold start shows global view    |

**Recommendation:** re-run the Design Fidelity check and the smoke test with per-state screenshot
evidence, and re-open the `D-01 / R1 / R6` gates. Per `AGENTS.md` §9 Rule 7, "trim-to-pass" is
forbidden — gates must reflect reality.

---

## 7. Recommended Severity Roll-up

| Severity | Items                                                        | Notes                                                           |
| :------- | :----------------------------------------------------------- | :-------------------------------------------------------------- |
| **P1**   | Finding 5 (cold-start restore), Finding 6 (save capture)     | Core features broken — **non-overridable**; block Phase 5 close |
| **P2**   | 1a, 1b (labels, onboarding set), Finding 3, 4a, 4b           | Conformance/workflow defects                                    |
| **P3**   | 1c–1g (art, font, order, chips, stars), Finding 2 (comments) | Polish + client-requested hygiene                               |

---

## 8. Client Direction (Received 2026-06-11)

The CEO/Party A reviewed the open decisions and directed the following. These shape the remediation
plan but **do not authorize starting it** — remediation begins only on explicit CEO + client
permission after they review this report.

| #   | Decision                 | Direction given                                                                                                   |
| :-- | :----------------------- | :---------------------------------------------------------------------------------------------------------------- |
| D1  | Comment cleanup (F2)     | **Strip only the ID tokens; keep the logic text; remove pure-traceability comments; clean KDoc + test files.**    |
| D2  | Onboarding gating (F3)   | **Make selection mandatory to match the prototype; request CDO to amend the stale `IDS.md` §6 line.**             |
| D3  | Onboarding heading (F1d) | **Use Bonheur Royale display script** to match the prototype.                                                     |
| D4  | Tracking location        | **New folder approved** for the closing-verification phase under Stage 5 — this folder (`closing-verification/`). |
| D5  | Start gate               | **Wait** — CEO + client review this findings report first; do not start remediation until permission is granted.  |

---

## 9. Proposed Remediation Outline (NOT YET AUTHORIZED)

_Drafted for review only. No code will be touched until §8 D5 permission is granted._

| Finding       | Proposed fix                                                                                                                                                                                        | Touch points                                                                       |
| :------------ | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------- |
| 6 (P1)        | Replace `View.draw()` capture with a `PixelCopy` surface/window capture per IDS §5.7; fix the post-save teardown so the confirmation renders; restore chrome on failure; verify large-screen layout | `SaveViewModel.kt`, `MapScreen.kt`, `PreviewCropScreen.kt`                         |
| 5 (P1)        | Wire the **existing-but-unused** `LAST_LANDMARK_ID` key (`DataModule.kt:49`); persist on navigate/onboarding-finish; restore on init with featured fallback                                         | `DataModule.kt`, `SettingsRepositoryImpl.kt`, `MapViewModel.kt`, `MainActivity.kt` |
| 3 (P2)        | `enabled = selectedLandmarkId != null` on Start Exploring; remove default-on-skip path; update docstrings; flag IDS §6 to CDO                                                                       | `PickLandmarkScreen.kt`, `OnboardingViewModel.kt`                                  |
| 1a (P2)       | Default all 4 map-label flags to `false` (UiState + DataStore)                                                                                                                                      | `SettingsUiState.kt`, `SettingsRepositoryImpl.kt`                                  |
| 1b (P2)       | Implement the `ONBOARDING_IDS` editorial list (9 global landmarks) for the pick screen                                                                                                              | `OnboardingViewModel.kt` (+ a use case / constant)                                 |
| 4b (P2)       | Paint the rail scrim full-width / fully fade to transparent before the rail edge                                                                                                                    | `MapScreen.kt` (`ControlRail.drawBehind`)                                          |
| 4a (P2)       | Ensure overlay scrims span system-bar insets edge-to-edge                                                                                                                                           | `TutorialOverlay.kt`, sheet scrims, `MapScreen.kt`                                 |
| 1d (P3)       | Apply Bonheur Royale to the onboarding heading                                                                                                                                                      | `PickLandmarkScreen.kt`, theme typography                                          |
| 1c/1e–1g (P3) | Onboarding tile thumbnails; canonical filter order; reconcile chip flags / row stars with CDO                                                                                                       | onboarding + filter + panel composables                                            |
| 2 (P3)        | Strip ID tokens per D1 across the ~25 files                                                                                                                                                         | all flagged `.kt` files                                                            |

---

## 10. Status & Next Step

- ✅ Closing-verification scan complete; all six items confirmed with root causes.
- ✅ Client direction (§8) recorded; remediation outline (§9) drafted.
- 🟥 **No source changes made.** Awaiting **CEO + client permission** to begin remediation. On
  permission, an execution tracker will be added to this folder and the fixes carried out.

---

_Prepared by the Stage 5 AI Executor Agent · 2026-06-11_
_Sources: `stage-2-prototype-ids/{prototype.html,prototype.md,IDS.md}` · `screenshot/{prototype,android-emulator}/**` · `codebase/**`_

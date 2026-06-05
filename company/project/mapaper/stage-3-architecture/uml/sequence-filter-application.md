# MAPAPER — UML Sequence Diagram: Filter Application

**Project:** MAPAPER (`io.dev.mapaper`)
**Stage:** 3 — Architecture
**Author:** CTO Dr. Kenji Nakamura
**Date:** 2026-06-05
**Scope:** User selects a filter from the strip → AGSL RenderEffect applied to MapView within 100ms

---

## Overview

This sequence covers the filter application flow (PRD §4.4 R4 — Real-Time Photography Filters,
AGSL). It begins when the user taps a filter chip in the `FilterStrip` and ends when the selected
filter's AGSL `RenderEffect` is active on the MapView composite, the preference is persisted, and
the UI state is updated.

**Key requirements traced:**

- PRD R4 AC#2: Tapping a filter applies the AGSL shader within 100ms
- PRD R4 AC#3: Filter applies to the full composite of the MapView (not a UI overlay)
- PRD R4 AC#4: Filter strip renders at ≥45 FPS during switch animation
- PRD R4 AC#5: AGSL compile failure → silent fallback to `Original` (no crash, no dialog)
- PRD R4 AC#6: Selected filter persists when navigating to a different landmark
- PRD R4 AC#8: CDO intensity ceilings are implementation constraints (not ADR scope)

---

## Sequence Diagram

```mermaid
sequenceDiagram
    autonumber

    actor User
    participant FilterStrip as FilterStrip\n(Compose LazyRow)
    participant FilterViewModel as FilterViewModel\n(@HiltViewModel)
    participant ApplyFilterUseCase as ApplyFilterUseCase
    participant PreferencesRepository as PreferencesRepository\n(interface → impl)
    participant MapScreen as MapScreen\n(Compose)
    participant MapViewModel as MapViewModel\n(@HiltViewModel)
    participant AGSLEngine as AGSL RuntimeShader\n(Android 13+ API)

    %% ── Step 1: User taps filter chip ──────────────────────────────
    User->>FilterStrip: tap filter chip (e.g. "Cinematic")
    Note over FilterStrip: LazyRow chip tap — immediate UI feedback\n(chip selected state updates without waiting for shader)
    FilterStrip->>FilterViewModel: selectFilter(Filter.CINEMATIC)

    %% ── Step 2: FilterViewModel updates UI state ───────────────────
    FilterViewModel-->>FilterStrip: FilterUiState(selectedFilter=CINEMATIC)
    Note over FilterStrip: Chip highlight updates instantly\n(decoupled from shader compilation)

    %% ── Step 3: ApplyFilterUseCase compiles shader ─────────────────
    FilterViewModel->>ApplyFilterUseCase: invoke(Filter.CINEMATIC)

    ApplyFilterUseCase->>AGSLEngine: RuntimeShader(Filter.CINEMATIC.glsl)

    alt AGSL shader compiles successfully
        AGSLEngine-->>ApplyFilterUseCase: RuntimeShader instance
        ApplyFilterUseCase->>AGSLEngine: RenderEffect.createShaderEffect(shader)
        AGSLEngine-->>ApplyFilterUseCase: RenderEffect (non-null)
        ApplyFilterUseCase-->>FilterViewModel: RenderEffect (non-null)

        Note over ApplyFilterUseCase, FilterViewModel: Total: shader compile + RenderEffect create\nmust complete within ~80ms to leave\n20ms budget for Compose recompose

    else AGSL shader compile fails (any RuntimeException)
        AGSLEngine-->>ApplyFilterUseCase: throws RuntimeException
        ApplyFilterUseCase-->>FilterViewModel: null (fallback to ORIGINAL)
        Note over FilterViewModel: Silent fallback — no error dialog, no crash\nPRD R4 AC#5
        FilterViewModel-->>FilterStrip: FilterUiState(selectedFilter=ORIGINAL)
    end

    %% ── Step 4: MapScreen applies RenderEffect to MapView ──────────
    FilterViewModel->>MapViewModel: onFilterChanged(filter, renderEffect)
    MapViewModel-->>MapScreen: MapUiState(selectedFilter=CINEMATIC, activeRenderEffect=RenderEffect)

    MapScreen->>MapScreen: Modifier.graphicsLayer { renderEffect = activeRenderEffect }
    Note over MapScreen: RenderEffect applied to MapboxMap composable\nvia graphicsLayer modifier on the composable wrapper\n— applies to full GPU composite including 3D scene\nPRD R4 AC#3

    Note over MapScreen: Total elapsed from User tap to RenderEffect active: ≤100ms\nPRD R4 AC#2

    %% ── Step 5: Persist filter preference ─────────────────────────
    FilterViewModel->>ApplyFilterUseCase: persistFilter(Filter.CINEMATIC)
    ApplyFilterUseCase->>PreferencesRepository: setSelectedFilter(Filter.CINEMATIC)
    PreferencesRepository-->>ApplyFilterUseCase: Unit (DataStore write scheduled)
    Note over PreferencesRepository: DataStore write is async on IO dispatcher\nDoes not block the 100ms UI path

    Note over FilterStrip, PreferencesRepository: Filter preference persisted —\nwill be restored on next app launch\nPRD R4 AC#6
```

---

## Filter Rapid-Tap Sequence

When the user taps multiple filters in rapid succession (PRD §5.1 edge case: "Filter strip tapped
rapidly"):

```mermaid
sequenceDiagram
    autonumber

    actor User
    participant FilterStrip as FilterStrip
    participant FilterViewModel as FilterViewModel
    participant ApplyFilterUseCase as ApplyFilterUseCase
    participant MapScreen as MapScreen

    User->>FilterStrip: tap "Vivid"
    FilterStrip->>FilterViewModel: selectFilter(VIVID)
    FilterViewModel->>ApplyFilterUseCase: invoke(VIVID) [Job A launched in viewModelScope]

    User->>FilterStrip: tap "Noir" (before Job A completes)
    FilterStrip->>FilterViewModel: selectFilter(NOIR)
    FilterViewModel->>FilterViewModel: cancel Job A (previous compilation)
    FilterViewModel->>ApplyFilterUseCase: invoke(NOIR) [Job B launched]

    ApplyFilterUseCase-->>FilterViewModel: RenderEffect(NOIR)
    FilterViewModel->>MapScreen: MapUiState(activeRenderEffect=Noir)
    Note over MapScreen: Only NOIR is applied — VIVID was cancelled\nNo render queue overflow, no ANR\nPRD R4 edge case
```

---

## Error Paths

| Condition                                            | Behavior                                                                                  |
| :--------------------------------------------------- | :---------------------------------------------------------------------------------------- |
| AGSL `RuntimeShader(glsl)` throws `RuntimeException` | `ApplyFilterUseCase` returns `null`; `FilterViewModel` falls back to `Filter.ORIGINAL`    |
| `RenderEffect.createShaderEffect()` throws           | Same fallback path — `null` means identity pass-through on `graphicsLayer`                |
| DataStore write for preference fails                 | Preference not persisted for this session; filter still applied visually; no crash        |
| Device temperature throttling reduces GPU throughput | AGSL is GPU-native; shader executes within hardware limits; no application-level handling |

---

## Notes

- The `Modifier.graphicsLayer { renderEffect = ... }` call is made on a `Box` wrapper composable
  that contains the `MapboxMap { }` composable. This ensures the `RenderEffect` applies to the full
  GPU-composited MapView output — including 3D landmarks, tiles, and Mapbox SDK-rendered overlays
  — not just a UI overlay. This architecture was validated in the Stage 2 prototype (PRD §4.4 CTO-05).
- `Filter.ORIGINAL` maps to `renderEffect = null` in `Modifier.graphicsLayer` — no shader is
  applied, which is the identity pass-through.
- The 100ms budget breakdown (PRD R4 AC#2): ~60ms AGSL shader compile, ~20ms `RenderEffect` create
  - Compose recompose, ~20ms GPU frame submission. All on the main thread (shader compile is fast
    for AGSL's restricted shader language); no background dispatch needed.
- `Filter.glsl` strings are constants in the `Filter` enum — they are never loaded from disk at
  runtime. This avoids I/O on the hot path.
- The CDO's intensity ceilings from the Filter Style Guide are encoded as constants within each
  filter's GLSL source. The AGSL engine does not enforce them at the ADR level — enforcement is the
  Android Lead's Stage 5 implementation responsibility per the Filter Style Guide binding authority.

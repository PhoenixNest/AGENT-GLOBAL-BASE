# MAPAPER — UML Sequence Diagram: Landmark Navigation

**Project:** MAPAPER (`io.dev.mapaper`)
**Stage:** 3 — Architecture
**Author:** CTO Dr. Kenji Nakamura
**Date:** 2026-06-05
**Scope:** User selects a landmark from the panel → map flies to landmark → light preset applied

---

## Overview

This sequence covers the primary user flow for landmark navigation (PRD §5.2 Browse & Set — Core
Daily Flow, steps 2–7). It begins when the user taps the Landmark Panel FAB and ends when the map
settles on the selected landmark with the correct time-of-day light preset applied and the
`HistoryEntry` recorded.

**Key requirements traced:**

- PRD R2 AC#1: Panel opens as `ModalBottomSheet`
- PRD R2 AC#6: Tapping any entry immediately navigates the map camera
- PRD R3 AC#1: Camera animates to `{ lat, lng, zoom, pitch, bearing }` from `landmarks.json`
- PRD R3 AC#2: Camera animation (`flyTo`/`easeTo`) completes within 2 seconds
- PRD R1 AC#1: Active `lightPreset` matches current local time

---

## Sequence Diagram

```mermaid
sequenceDiagram
    autonumber

    actor User
    participant MapScreen as MapScreen\n(Compose)
    participant MapViewModel as MapViewModel\n(@HiltViewModel)
    participant LandmarkPanelSheet as LandmarkPanelSheet\n(Compose ModalBottomSheet)
    participant LandmarkPanelViewModel as LandmarkPanelViewModel\n(@HiltViewModel)
    participant GetLandmarksUseCase as GetLandmarksUseCase
    participant LandmarkRepository as LandmarkRepository\n(interface → impl)
    participant NavigateToLandmarkUseCase as NavigateToLandmarkUseCase
    participant RecordHistoryEntryUseCase as RecordHistoryEntryUseCase
    participant HistoryRepository as HistoryRepository\n(interface → impl)
    participant LightPresetSelector as LightPresetSelector
    participant MapboxMap as MapboxMap\n(Mapbox SDK)

    %% ── Step 1: User opens landmark panel ──────────────────────────
    User->>MapScreen: tap Landmark Panel FAB
    MapScreen->>MapViewModel: onOpenPanel()
    MapViewModel-->>MapScreen: MapUiState(isChromeVisible=true, showPanel=true)
    MapScreen->>LandmarkPanelSheet: show ModalBottomSheet

    %% ── Step 2: Panel loads landmarks ──────────────────────────────
    LandmarkPanelSheet->>LandmarkPanelViewModel: collectAsStateWithLifecycle()
    LandmarkPanelViewModel->>GetLandmarksUseCase: invoke()
    GetLandmarksUseCase->>LandmarkRepository: getLandmarks()
    LandmarkRepository-->>GetLandmarksUseCase: Flow<List<Landmark>> (350 entries from bundled JSON)
    GetLandmarksUseCase-->>LandmarkPanelViewModel: Flow<List<Landmark>>
    LandmarkPanelViewModel-->>LandmarkPanelSheet: PanelUiState(featured=8, byCountry=44, transportation=50, isLoading=false)
    Note over LandmarkPanelSheet: Panel renders:<br/>Featured (8 pinned) → Country Landmarks → Transportation

    %% ── Step 3: User selects a landmark ────────────────────────────
    User->>LandmarkPanelSheet: tap landmark row (e.g. "Tokyo Skytree")
    LandmarkPanelSheet->>LandmarkPanelViewModel: onLandmarkSelected(landmark)
    LandmarkPanelViewModel->>MapViewModel: navigateToLandmark(landmark)
    MapViewModel-->>MapScreen: MapUiState(showPanel=false) [dismiss sheet]
    LandmarkPanelSheet-->>MapScreen: ModalBottomSheet dismissed

    %% ── Step 4: Navigate to landmark ───────────────────────────────
    MapViewModel->>NavigateToLandmarkUseCase: invoke(landmark)
    NavigateToLandmarkUseCase-->>MapViewModel: landmark (validated, camera params confirmed)

    Note over MapViewModel: Determine cameraMode:<br/>OUTDOOR → standard rendering<br/>INDOOR → indoor style mode

    alt cameraMode == INDOOR
        MapViewModel->>MapboxMap: setMapStyle(indoorStyle)
    end

    MapViewModel->>MapboxMap: flyTo(CameraOptions(lat, lng, zoom, pitch, bearing), duration=2000ms)
    Note over MapboxMap: Animates camera over 2 seconds<br/>PRD R3 AC#2

    %% ── Step 5: Apply time-of-day light preset ─────────────────────
    MapViewModel->>LightPresetSelector: selectPreset(LocalTime.now(ZoneId.systemDefault()))
    LightPresetSelector-->>MapViewModel: LightPreset (e.g. NIGHT)
    MapViewModel->>MapboxMap: setMapStyle { lightPreset = "night" }
    Note over MapboxMap: 3D landmark renders with correct lighting<br/>PRD R1 AC#1

    %% ── Step 6: Update UI state ────────────────────────────────────
    MapboxMap-->>MapViewModel: onCameraAnimationComplete()
    MapViewModel-->>MapScreen: MapUiState(currentLandmark=TokyoSkytree, lightPreset=NIGHT, isChromeVisible=true)
    MapScreen-->>User: Map settled on Tokyo Skytree, night lighting, chrome visible

    %% ── Step 7: Record history entry ───────────────────────────────
    MapViewModel->>RecordHistoryEntryUseCase: invoke(landmark, selectedFilter)
    RecordHistoryEntryUseCase->>HistoryRepository: addEntry(HistoryEntry(landmark, filter, timestamp))
    Note over HistoryRepository: Prepend entry, truncate to 200 combined cap (FIFO)<br/>PRD NFR-DATA-01
    HistoryRepository-->>RecordHistoryEntryUseCase: Unit (success)
```

---

## Error Paths

| Condition                                    | Behavior                                                                                               |
| :------------------------------------------- | :----------------------------------------------------------------------------------------------------- |
| `landmarks.json` fails to parse              | `LandmarkRepository` emits error; `PanelUiState(error=true)`; panel shows "Reload" empty state         |
| Camera animation interrupted by user gesture | User pan/pinch overrides animation; map settles at user position; `onCameraAnimationComplete` fires    |
| `cameraMode: INDOOR` unsupported on device   | `MapViewModel` catches SDK exception; falls back to `cameraMode: OUTDOOR` rendering (PRD R3 edge case) |
| Network unavailable (tile loading)           | Cached Mapbox tiles continue to render; "No connection" badge shown; flyTo still executes (PRD R5)     |

---

## Notes

- The `LandmarkPanelSheet` collects state from its own `LandmarkPanelViewModel`, but delegates
  navigation to `MapViewModel` — the two ViewModels are siblings under `MainActivity`'s Hilt scope.
- `LightPresetSelector.selectPreset()` is called on every landmark navigation to ensure the preset
  is always current (not only on the 60-second poll). The 60-second `Flow` collector in
  `MapViewModel` also fires preset updates independently.
- `RecordHistoryEntryUseCase` is called after camera animation completes — not on tap — so partial
  navigations (interrupted by another landmark tap) do not generate spurious history entries.

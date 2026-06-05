# MAPAPER — UML Sequence Diagram: Wallpaper Save Flow

**Project:** MAPAPER (`io.dev.mapaper`)
**Stage:** 3 — Architecture
**Author:** CTO Dr. Kenji Nakamura
**Date:** 2026-06-05
**Scope:** User taps Save FAB → PixelCopy capture → Preview/Crop → WallpaperManager + MediaStore

---

## Overview

This sequence covers the complete Save+Set Wallpaper flow (PRD §4.5 R5 — Save Flow, AC#9 steps
a–f, and PRD §5.2 Browse & Set steps 8–13). It begins when the user taps the Save FAB and ends
when the wallpaper is set on device, saved to the gallery, a success toast is shown, UI chrome is
restored, and the history entry is recorded.

**Key requirements traced:**

- PRD R5 AC#9a: UI chrome hides on Save FAB tap
- PRD R5 AC#9b: `PixelCopy.request()` captures composite at `getDesiredMinimumWidth() × getDesiredMinimumHeight()`
- PRD R5 AC#9c: Preview & Crop screen with pan/zoom gestures and home/lock face toggle
- PRD R5 AC#9d: `WallpaperManager.setBitmap` per user's sticky wallpaper target preference
- PRD R5 AC#9e: Success toast shown
- PRD R5 AC#9f: UI chrome restored
- PRD R5: Save + set round-trip ≤ 1.5s (PRD §6 performance)
- SR-010: `MediaStore` write to `Pictures/MAPAPER/` (scoped storage — no `WRITE_EXTERNAL_STORAGE`)
- SR-011: `FLAG_SECURE` on Preview & Crop screen

---

## Sequence Diagram

```mermaid
sequenceDiagram
    autonumber

    actor User
    participant MapScreen as MapScreen\n(Compose)
    participant MapViewModel as MapViewModel\n(@HiltViewModel)
    participant SaveWallpaperFlow as SaveWallpaperFlow\n(Compose composable)
    participant PixelCopyCapture as PixelCopy API\n(Android SDK)
    participant PreviewCropScreen as PreviewCropScreen\n(Compose · FLAG_SECURE)
    participant SaveWallpaperUseCase as SaveWallpaperUseCase
    participant WallpaperManager as WallpaperManager\n(Android SDK)
    participant MediaStore as MediaStore\n(Pictures/MAPAPER/)
    participant HistoryRepository as HistoryRepository\n(DataStore impl)

    %% ── Step 1: User taps Save FAB ─────────────────────────────────
    User->>MapScreen: tap Save FAB
    MapScreen->>MapViewModel: onSaveRequested()
    MapViewModel-->>MapScreen: MapUiState(isChromeVisible=false, isSaving=true)
    Note over MapScreen: All UI chrome hides:<br/>FABs, FilterStrip, panel affordances, attribution chip fade<br/>PRD R5 AC#9a

    %% ── Step 2: Initiate PixelCopy capture ─────────────────────────
    MapScreen->>SaveWallpaperFlow: show(mapViewRef, currentFilter)
    SaveWallpaperFlow->>SaveWallpaperFlow: getDesiredMinimumWidth() × getDesiredMinimumHeight()
    Note over SaveWallpaperFlow: WallpaperManager provides the exact pixel\ndimensions required for this device's wallpaper<br/>PRD R5 AC#9b

    SaveWallpaperFlow->>PixelCopyCapture: PixelCopy.request(mapViewSurface, outputBitmap, callback)
    Note over PixelCopyCapture: Captures the GPU-composited frame buffer:<br/>MapboxMap 3D scene + AGSL RenderEffect overlay<br/>No network request needed — uses rendered frame<br/>PRD R5 edge case: Network lost during capture → succeeds

    PixelCopyCapture-->>SaveWallpaperFlow: onPixelCopyFinished(SUCCESS, bitmap)

    %% ── Step 3: Preview & Crop screen ─────────────────────────────
    SaveWallpaperFlow->>PreviewCropScreen: navigate(bitmap, wallpaperTarget)
    Note over PreviewCropScreen: Window.addFlags(FLAG_SECURE)<br/>Blocks screenshot + recents thumbnail<br/>SR-011

    PreviewCropScreen-->>User: show cropped preview with home/lock face toggle
    Note over PreviewCropScreen: Pan/zoom gestures for crop adjustment<br/>WallpaperTarget toggle: Home / Lock / Both<br/>(default from sticky DataStore preference)

    User->>PreviewCropScreen: confirm (tap "Set Wallpaper")
    PreviewCropScreen->>PreviewCropScreen: cropBitmap(userCropRect)
    PreviewCropScreen->>SaveWallpaperUseCase: invoke(croppedBitmap, wallpaperTarget)

    %% ── Step 4: Set wallpaper ──────────────────────────────────────
    alt wallpaperTarget == BOTH or HOME
        SaveWallpaperUseCase->>WallpaperManager: setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
        WallpaperManager-->>SaveWallpaperUseCase: success
    end

    alt wallpaperTarget == BOTH or LOCK
        SaveWallpaperUseCase->>WallpaperManager: setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
        WallpaperManager-->>SaveWallpaperUseCase: success
    end

    %% ── Step 5: Save to MediaStore ─────────────────────────────────
    SaveWallpaperUseCase->>MediaStore: insert(RELATIVE_PATH="Pictures/MAPAPER/", bitmap)
    Note over MediaStore: Scoped storage write — no WRITE_EXTERNAL_STORAGE permission<br/>SR-010
    MediaStore-->>SaveWallpaperUseCase: Uri (saved file URI)

    SaveWallpaperUseCase-->>PreviewCropScreen: SaveResult.Success(uri)

    %% ── Step 6: Success feedback + chrome restore ──────────────────
    PreviewCropScreen-->>SaveWallpaperFlow: success
    SaveWallpaperFlow-->>MapViewModel: onSaveComplete()
    MapViewModel-->>MapScreen: MapUiState(isChromeVisible=true, isSaving=false)
    Note over MapScreen: All UI chrome restored — FABs, FilterStrip, attribution<br/>PRD R5 AC#9f

    MapScreen-->>User: Toast("Wallpaper set! Also saved to your gallery.")
    Note over User, MapScreen: PRD R5 AC#9e — success toast shown

    %% ── Step 7: Record history entry ───────────────────────────────
    MapViewModel->>HistoryRepository: addEntry(HistoryEntry(currentLandmark, selectedFilter, timestamp))
    Note over HistoryRepository: FIFO cap 200 combined entries enforced<br/>PRD NFR-DATA-01
    HistoryRepository-->>MapViewModel: Unit
```

---

## Error Paths

```mermaid
sequenceDiagram
    autonumber

    actor User
    participant SaveWallpaperFlow as SaveWallpaperFlow
    participant PixelCopyCapture as PixelCopy API
    participant SaveWallpaperUseCase as SaveWallpaperUseCase
    participant WallpaperManager as WallpaperManager
    participant MediaStore as MediaStore
    participant MapScreen as MapScreen

    %% Error A: PixelCopy fails
    PixelCopyCapture-->>SaveWallpaperFlow: onPixelCopyFinished(ERROR, null)
    SaveWallpaperFlow->>MapScreen: onSaveError(PIXELCOPY_FAILED)
    MapScreen-->>User: Toast("Capture failed — please try again")
    MapScreen->>MapScreen: restore chrome (isSaving=false, isChromeVisible=true)

    %% Error B: WallpaperManager.setBitmap fails
    SaveWallpaperUseCase->>WallpaperManager: setBitmap(...)
    WallpaperManager-->>SaveWallpaperUseCase: throws SecurityException / IOException
    SaveWallpaperUseCase->>MediaStore: insert(...) [still attempt MediaStore save]
    MediaStore-->>SaveWallpaperUseCase: Uri (saved to gallery)
    SaveWallpaperUseCase-->>SaveWallpaperFlow: SaveResult.WallpaperFailed(galleryUri)
    SaveWallpaperFlow-->>User: Toast("Could not set wallpaper — please try again")
    Note over SaveWallpaperFlow: MediaStore save succeeded; wallpaper set failed<br/>PRD R5 edge case

    %% Error C: MediaStore insert fails
    SaveWallpaperUseCase->>MediaStore: insert(...)
    MediaStore-->>SaveWallpaperUseCase: throws IOException
    SaveWallpaperUseCase-->>SaveWallpaperFlow: SaveResult.GalleryFailed
    SaveWallpaperFlow-->>User: Toast("Could not save to gallery")
    Note over SaveWallpaperFlow: Wallpaper was set; gallery save failed<br/>PRD R5 edge case
```

---

## Error Path Summary

| Error Condition                               | Wallpaper Set? | Gallery Saved? | User Feedback                                     | Severity |
| :-------------------------------------------- | :------------- | :------------- | :------------------------------------------------ | :------- |
| `PixelCopy.request()` returns ERROR           | No             | No             | "Capture failed — please try again"               | P1       |
| `WallpaperManager.setBitmap()` throws         | No             | Yes            | "Could not set wallpaper — please try again"      | P1       |
| `MediaStore.insert()` throws                  | Yes            | No             | "Could not save to gallery"                       | P1       |
| Both `WallpaperManager` and `MediaStore` fail | No             | No             | "Wallpaper could not be set or saved — try again" | P1       |

---

## Performance Budget

Total Save + Set wallpaper round-trip target: **≤ 1.5 seconds** (PRD §6)

| Step                                   | Budget      | Notes                                          |
| :------------------------------------- | :---------- | :--------------------------------------------- |
| UI chrome hide + `PixelCopy.request()` | ~200ms      | GPU frame capture from already-rendered buffer |
| Preview & Crop screen render           | ~100ms      | Compose initial composition of preview bitmap  |
| User confirmation (excluded from SLO)  | User-driven | Not counted against the 1.5s SLO               |
| `WallpaperManager.setBitmap()`         | ~500ms      | System wallpaper service IPC call              |
| `MediaStore.insert()`                  | ~200ms      | Scoped storage write                           |
| Chrome restore + toast                 | ~100ms      | Compose recompose + toast creation             |
| **Total (excl. user input)**           | **~1.1s**   | Within ≤1.5s target with ~400ms headroom       |

---

## Notes

- `PixelCopy.request()` receives a reference to the `MapboxMap` composable's underlying `View`
  surface. The `SaveWallpaperFlow` composable uses `LocalView.current` in Compose to obtain this
  reference and passes it to `PixelCopy`. The AGSL `RenderEffect` is part of the GPU-composited
  output captured by `PixelCopy` — this was validated at Stage 2 (PRD §4.4 CTO-05 gate passed).
- `FLAG_SECURE` is applied to the `PreviewCropScreen` window only — the main `MapScreen` is
  intentionally public-facing and does not require it (SRD §7 CSO decision).
- `SaveWallpaperUseCase.invoke()` is executed on `Dispatchers.IO` within the UseCase — `WallpaperManager`
  and `MediaStore` operations are blocking I/O calls that must not run on the main thread.
- The `wallpaperTarget` preference (HOME / LOCK / BOTH) is a sticky DataStore preference set by
  the user in `SettingsViewModel`. `PreviewCropScreen` reads and allows overriding it per-save;
  the override is persisted back to `PreferencesRepository` for future saves (PRD §4.5 R5).

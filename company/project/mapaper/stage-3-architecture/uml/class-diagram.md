# MAPAPER — UML Class Diagram

**Project:** MAPAPER (`io.dev.mapaper`)
**Stage:** 3 — Architecture
**Author:** CTO Dr. Kenji Nakamura
**Date:** 2026-06-05
**Scope:** Domain models, repository interfaces, UseCases, ViewModels, and data-layer implementations

---

## Overview

This class diagram covers the four logical layers defined in ADR-002 (Clean Architecture + MVVM):

1. **Domain Layer** — pure Kotlin models, repository interfaces, and UseCases
2. **Presentation Layer** — ViewModels and UI state data classes
3. **Data Layer** — repository implementations and data sources
4. **Infrastructure** — Android SDK integration points (referenced, not detailed)

The dependency rule: Presentation → Domain ← Data. Domain has zero Android imports.

---

## Class Diagram

```mermaid
classDiagram
    %% ─────────────────────────────────────────────────────────────
    %% DOMAIN LAYER — MODELS
    %% ─────────────────────────────────────────────────────────────
    class Landmark {
        +String id
        +String nameEn
        +String name
        +LandmarkType type
        +String country
        +String city
        +Double lat
        +Double lng
        +Double zoom
        +Double pitch
        +Double bearing
        +CameraMode cameraMode
        +Boolean featured
        +String mapboxIconId
    }

    class LandmarkType {
        <<enumeration>>
        COUNTRY
        TRANSPORTATION
    }

    class CameraMode {
        <<enumeration>>
        OUTDOOR
        INDOOR
    }

    class Filter {
        <<enumeration>>
        ORIGINAL
        WARM
        CINEMATIC
        CROSS_PROCESS
        FADED
        VIVID
        DRAMA
        SEPIA
        BLEACH_BYPASS
        TILT_SHIFT
        VIGNETTE
        MONO
        NOIR
        COOL
        +String displayName
        +String glsl
    }

    class LightPreset {
        <<enumeration>>
        DAWN
        DAY
        DUSK
        NIGHT
        +String mapboxPresetKey
    }

    class WallpaperTarget {
        <<enumeration>>
        HOME
        LOCK
        BOTH
    }

    class HistoryEntry {
        +String id
        +Landmark landmark
        +Filter filter
        +Long timestamp
    }

    %% ─────────────────────────────────────────────────────────────
    %% DOMAIN LAYER — REPOSITORY INTERFACES
    %% ─────────────────────────────────────────────────────────────
    class LandmarkRepository {
        <<interface>>
        +getLandmarks() Flow~List~Landmark~~
        +getLandmarkById(id: String) Landmark?
        +getFeaturedLandmarks() Flow~List~Landmark~~
    }

    class HistoryRepository {
        <<interface>>
        +getHistory() Flow~List~HistoryEntry~~
        +addEntry(entry: HistoryEntry)
        +clearHistory()
    }

    class PreferencesRepository {
        <<interface>>
        +getLastLandmark() Flow~Landmark?~
        +setLastLandmark(landmark: Landmark)
        +getSelectedFilter() Flow~Filter~
        +setSelectedFilter(filter: Filter)
        +getWallpaperTarget() Flow~WallpaperTarget~
        +setWallpaperTarget(target: WallpaperTarget)
        +getTelemetryEnabled() Flow~Boolean~
        +setTelemetryEnabled(enabled: Boolean)
        +getOnboardingCompleted() Flow~Boolean~
        +setOnboardingCompleted()
        +getRandomWindowState() Flow~List~String~~
        +setRandomWindowState(ids: List~String~)
    }

    %% ─────────────────────────────────────────────────────────────
    %% DOMAIN LAYER — USE CASES
    %% ─────────────────────────────────────────────────────────────
    class GetLandmarksUseCase {
        -LandmarkRepository repository
        +invoke() Flow~List~Landmark~~
    }

    class NavigateToLandmarkUseCase {
        -LandmarkRepository repository
        -PreferencesRepository prefs
        +invoke(landmark: Landmark) Landmark
    }

    class ApplyFilterUseCase {
        -PreferencesRepository prefs
        +invoke(filter: Filter) RenderEffect?
    }

    class GetRandomLandmarkUseCase {
        -LandmarkRepository repository
        -PreferencesRepository prefs
        -List~String~ recentWindow
        +invoke() Landmark
        -resetWindowIfExhausted()
    }

    class SaveWallpaperUseCase {
        -HistoryRepository history
        -PreferencesRepository prefs
        +invoke(bitmap: Bitmap, target: WallpaperTarget) SaveResult
    }

    class SearchLandmarksUseCase {
        -LandmarkRepository repository
        +invoke(query: String) List~Landmark~
    }

    class RecordHistoryEntryUseCase {
        -HistoryRepository history
        +invoke(landmark: Landmark, filter: Filter)
    }

    class LightPresetSelector {
        +selectPreset(localTime: LocalTime) LightPreset
    }

    %% ─────────────────────────────────────────────────────────────
    %% PRESENTATION LAYER — UI STATES
    %% ─────────────────────────────────────────────────────────────
    class MapUiState {
        +Landmark? currentLandmark
        +LightPreset lightPreset
        +Filter selectedFilter
        +Boolean isChromeVisible
        +Boolean isSaving
        +MapUiState copy(...)
    }

    class PanelUiState {
        +List~Landmark~ featured
        +Map~String,List~Landmark~~ byCountry
        +List~Landmark~ transportation
        +Boolean isLoading
    }

    class FilterUiState {
        +List~Filter~ availableFilters
        +Filter selectedFilter
    }

    class HistoryUiState {
        +List~HistoryEntry~ entries
        +Boolean isLoading
    }

    class SearchUiState {
        +String query
        +List~Landmark~ results
        +Boolean isSearching
    }

    class SettingsUiState {
        +Boolean telemetryEnabled
        +WallpaperTarget wallpaperTarget
    }

    %% ─────────────────────────────────────────────────────────────
    %% PRESENTATION LAYER — VIEW MODELS
    %% ─────────────────────────────────────────────────────────────
    class MapViewModel {
        -NavigateToLandmarkUseCase navigateUseCase
        -ApplyFilterUseCase applyFilterUseCase
        -GetRandomLandmarkUseCase randomUseCase
        -LightPresetSelector lightPresetSelector
        -RecordHistoryEntryUseCase recordHistoryUseCase
        +StateFlow~MapUiState~ uiState
        +navigateToLandmark(landmark: Landmark)
        +selectFilter(filter: Filter)
        +randomLandmark()
        +toggleChrome()
        +startSave()
        +cancelSave()
    }

    class LandmarkPanelViewModel {
        -GetLandmarksUseCase getLandmarksUseCase
        +StateFlow~PanelUiState~ uiState
        +loadLandmarks()
    }

    class FilterViewModel {
        -ApplyFilterUseCase applyFilterUseCase
        -PreferencesRepository prefs
        +StateFlow~FilterUiState~ uiState
        +selectFilter(filter: Filter)
    }

    class HistoryViewModel {
        -HistoryRepository historyRepository
        +StateFlow~HistoryUiState~ uiState
        +clearHistory()
    }

    class SearchViewModel {
        -SearchLandmarksUseCase searchUseCase
        +StateFlow~SearchUiState~ uiState
        +onQueryChanged(query: String)
        +clearSearch()
    }

    class SettingsViewModel {
        -PreferencesRepository prefs
        +StateFlow~SettingsUiState~ uiState
        +setTelemetryEnabled(enabled: Boolean)
        +setWallpaperTarget(target: WallpaperTarget)
    }

    %% ─────────────────────────────────────────────────────────────
    %% DATA LAYER — SOURCES AND IMPLEMENTATIONS
    %% ─────────────────────────────────────────────────────────────
    class LandmarkDataSource {
        -AssetManager assetManager
        +loadLandmarks() List~Landmark~
    }

    class LandmarkRepositoryImpl {
        -LandmarkDataSource dataSource
        +getLandmarks() Flow~List~Landmark~~
        +getLandmarkById(id: String) Landmark?
        +getFeaturedLandmarks() Flow~List~Landmark~~
    }

    class HistoryRepositoryImpl {
        -DataStore~Preferences~ dataStore
        +getHistory() Flow~List~HistoryEntry~~
        +addEntry(entry: HistoryEntry)
        +clearHistory()
    }

    class PreferencesRepositoryImpl {
        -DataStore~Preferences~ dataStore
        +getLastLandmark() Flow~Landmark?~
        +setLastLandmark(landmark: Landmark)
        +getSelectedFilter() Flow~Filter~
        +setSelectedFilter(filter: Filter)
        +getWallpaperTarget() Flow~WallpaperTarget~
        +setWallpaperTarget(target: WallpaperTarget)
        +getTelemetryEnabled() Flow~Boolean~
        +setTelemetryEnabled(enabled: Boolean)
        +getOnboardingCompleted() Flow~Boolean~
        +setOnboardingCompleted()
        +getRandomWindowState() Flow~List~String~~
        +setRandomWindowState(ids: List~String~)
    }

    %% ─────────────────────────────────────────────────────────────
    %% RELATIONSHIPS
    %% ─────────────────────────────────────────────────────────────

    %% Domain model associations
    Landmark --> LandmarkType : type
    Landmark --> CameraMode : cameraMode
    HistoryEntry --> Landmark : landmark
    HistoryEntry --> Filter : filter

    %% UseCase dependencies on repositories
    GetLandmarksUseCase --> LandmarkRepository : uses
    NavigateToLandmarkUseCase --> LandmarkRepository : uses
    NavigateToLandmarkUseCase --> PreferencesRepository : uses
    ApplyFilterUseCase --> PreferencesRepository : uses
    GetRandomLandmarkUseCase --> LandmarkRepository : uses
    GetRandomLandmarkUseCase --> PreferencesRepository : uses
    SaveWallpaperUseCase --> HistoryRepository : uses
    SaveWallpaperUseCase --> PreferencesRepository : uses
    SearchLandmarksUseCase --> LandmarkRepository : uses
    RecordHistoryEntryUseCase --> HistoryRepository : uses

    %% ViewModel dependencies on UseCases
    MapViewModel --> NavigateToLandmarkUseCase : uses
    MapViewModel --> ApplyFilterUseCase : uses
    MapViewModel --> GetRandomLandmarkUseCase : uses
    MapViewModel --> LightPresetSelector : uses
    MapViewModel --> RecordHistoryEntryUseCase : uses
    LandmarkPanelViewModel --> GetLandmarksUseCase : uses
    FilterViewModel --> ApplyFilterUseCase : uses
    FilterViewModel --> PreferencesRepository : uses
    HistoryViewModel --> HistoryRepository : uses
    SearchViewModel --> SearchLandmarksUseCase : uses
    SettingsViewModel --> PreferencesRepository : uses

    %% ViewModel to UiState composition
    MapViewModel --> MapUiState : emits
    LandmarkPanelViewModel --> PanelUiState : emits
    FilterViewModel --> FilterUiState : emits
    HistoryViewModel --> HistoryUiState : emits
    SearchViewModel --> SearchUiState : emits
    SettingsViewModel --> SettingsUiState : emits

    %% Data layer implements domain interfaces
    LandmarkRepositoryImpl ..|> LandmarkRepository : implements
    HistoryRepositoryImpl ..|> HistoryRepository : implements
    PreferencesRepositoryImpl ..|> PreferencesRepository : implements
    LandmarkRepositoryImpl --> LandmarkDataSource : uses
```

---

## Notes

- All domain models (`Landmark`, `HistoryEntry`, `Filter`, etc.) are Kotlin `data class` or `enum
class` with zero Android imports.
- `Filter.glsl` holds the AGSL shader source string for each filter. `ORIGINAL` returns `null` glsl
  (identity — no `RenderEffect` applied).
- `LightPreset.mapboxPresetKey` maps to Mapbox Standard `lightPreset` property values (`"dawn"`,
  `"day"`, `"dusk"`, `"night"`).
- `GetRandomLandmarkUseCase` maintains `recentWindow: List<String>` as an in-memory sliding window;
  it is `@ViewModelScoped` in Hilt so the window persists for the `MapViewModel` lifecycle.
- `SaveWallpaperUseCase` receives a `Bitmap` (output of `PixelCopy`) — it does not own the capture
  process. The `MapViewModel`/`SaveWallpaperFlow` composable handles `PixelCopy.request()` before
  invoking the UseCase.
- `HistoryRepositoryImpl.addEntry()` enforces the 200-entry combined FIFO cap (PRD NFR-DATA-01).

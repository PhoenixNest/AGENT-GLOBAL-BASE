# MAPAPER — UML Component Diagram

**Project:** MAPAPER (`io.dev.mapaper`)
**Stage:** 3 — Architecture
**Author:** CTO Dr. Kenji Nakamura
**Date:** 2026-06-05
**Scope:** 4-layer Clean Architecture component map with SDK/infrastructure integration points

---

## Overview

This component diagram shows the four architectural layers defined in ADR-002 and their
inter-component dependencies. The diagram enforces the Clean Architecture dependency rule:

- **Presentation** depends on **Domain** (via ViewModel → UseCase → Repository interface)
- **Data** depends on **Domain** (implements repository interfaces)
- **Domain** has no dependencies on Presentation, Data, or Infrastructure
- **Infrastructure** (Android SDK, Mapbox, Hilt) is injected into Data and Presentation by Hilt;
  Domain never references it

---

## Component Diagram

```mermaid
graph TD
    subgraph PRESENTATION["Presentation Layer — Jetpack Compose + ViewModels"]
        MainActivity["MainActivity\n@AndroidEntryPoint\nsetContent { MapScreen }"]
        OnboardingActivity["OnboardingActivity\n@AndroidEntryPoint\n(first-launch only)"]
        MapScreen["MapScreen\n@Composable\ncollects MapUiState"]
        LandmarkPanelSheet["LandmarkPanelSheet\n@Composable\nModalBottomSheet"]
        FilterStrip["FilterStrip\n@Composable\nLazyRow — 14 chips"]
        SearchSheet["SearchSheet\n@Composable\nModalBottomSheet"]
        HistorySheet["HistorySheet\n@Composable\nModalBottomSheet"]
        SaveWallpaperFlow["SaveWallpaperFlow\n@Composable\nPixelCopy capture → preview"]
        SettingsSheet["SettingsSheet\n@Composable\nModalBottomSheet"]

        MapViewModel["MapViewModel\n@HiltViewModel\nStateFlow MapUiState"]
        LandmarkPanelViewModel["LandmarkPanelViewModel\n@HiltViewModel\nStateFlow PanelUiState"]
        FilterViewModel["FilterViewModel\n@HiltViewModel\nStateFlow FilterUiState"]
        HistoryViewModel["HistoryViewModel\n@HiltViewModel\nStateFlow HistoryUiState"]
        SearchViewModel["SearchViewModel\n@HiltViewModel\nStateFlow SearchUiState"]
        SettingsViewModel["SettingsViewModel\n@HiltViewModel\nStateFlow SettingsUiState"]

        MainActivity --> MapScreen
        MapScreen --> FilterStrip
        MapScreen --> LandmarkPanelSheet
        MapScreen --> SearchSheet
        MapScreen --> HistorySheet
        MapScreen --> SaveWallpaperFlow
        MapScreen --> SettingsSheet
        MapScreen -->|collectAsStateWithLifecycle| MapViewModel
        LandmarkPanelSheet -->|collectAsStateWithLifecycle| LandmarkPanelViewModel
        FilterStrip -->|collectAsStateWithLifecycle| FilterViewModel
        HistorySheet -->|collectAsStateWithLifecycle| HistoryViewModel
        SearchSheet -->|collectAsStateWithLifecycle| SearchViewModel
        SettingsSheet -->|collectAsStateWithLifecycle| SettingsViewModel
    end

    subgraph DOMAIN["Domain Layer — Pure Kotlin, zero Android imports"]
        GetLandmarksUC["GetLandmarksUseCase"]
        NavigateToLandmarkUC["NavigateToLandmarkUseCase"]
        ApplyFilterUC["ApplyFilterUseCase"]
        GetRandomUC["GetRandomLandmarkUseCase\n(sliding window N=60)"]
        SaveWallpaperUC["SaveWallpaperUseCase"]
        SearchUC["SearchLandmarksUseCase"]
        RecordHistoryUC["RecordHistoryEntryUseCase"]
        LightPresetSel["LightPresetSelector\n(time → preset mapping)"]

        LandmarkRepoIF["«interface»\nLandmarkRepository"]
        HistoryRepoIF["«interface»\nHistoryRepository"]
        PrefsRepoIF["«interface»\nPreferencesRepository"]

        DomainModels["Domain Models\nLandmark · Filter · LightPreset\nHistoryEntry · WallpaperTarget\nCameraMode · LandmarkType"]

        GetLandmarksUC --> LandmarkRepoIF
        NavigateToLandmarkUC --> LandmarkRepoIF
        NavigateToLandmarkUC --> PrefsRepoIF
        ApplyFilterUC --> PrefsRepoIF
        GetRandomUC --> LandmarkRepoIF
        GetRandomUC --> PrefsRepoIF
        SaveWallpaperUC --> HistoryRepoIF
        SaveWallpaperUC --> PrefsRepoIF
        SearchUC --> LandmarkRepoIF
        RecordHistoryUC --> HistoryRepoIF
    end

    subgraph DATA["Data Layer — Repository implementations + DataSources"]
        LandmarkRepoImpl["LandmarkRepositoryImpl\n@Singleton"]
        HistoryRepoImpl["HistoryRepositoryImpl\n@Singleton\nDataStore FIFO 200-cap"]
        PrefsRepoImpl["PreferencesRepositoryImpl\n@Singleton\nDataStore typed prefs"]
        LandmarkDS["LandmarkDataSource\nAssetManager → landmarks.json\nJSON deserialization"]
        RandomWindowState["RandomWindowState\n@ViewModelScoped\nsliding window List String"]

        LandmarkRepoImpl --> LandmarkDS
        LandmarkRepoImpl -->|implements| LandmarkRepoIF
        HistoryRepoImpl -->|implements| HistoryRepoIF
        PrefsRepoImpl -->|implements| PrefsRepoIF
    end

    subgraph INFRA["Infrastructure / SDK Layer — Android + Mapbox"]
        MapboxSDK["Mapbox Maps SDK\nandroid:11.24.3\nMapboxMap · MapboxStandardStyle\nlightPreset · show3dLandmarks"]
        MapboxCompose["Mapbox Compose Extension\nandroid-compose:11.24.3\nMapboxMap { } composable"]
        AGSLEngine["AGSL RuntimeShader\nRenderEffect\nModifier.graphicsLayer\n(Android 13+ / API 33+)"]
        PixelCopyAPI["PixelCopy API\nPixelCopy.request()\nGPU composite capture"]
        WallpaperMgr["WallpaperManager\nsetBitmap(bitmap, target)\nHOME · LOCK · BOTH"]
        MediaStoreAPI["MediaStore\nPictures/MAPAPER/\nscoped storage write"]
        DataStoreAPI["DataStore Preferences\n(Jetpack DataStore)"]
        AssetMgrAPI["AssetManager\nlandmarks.json bundled asset"]
        HiltDI["Hilt DI\n@HiltAndroidApp\n@AndroidEntryPoint\n@HiltViewModel"]
        NetworkSecCfg["Network Security Config\nusesCleartextTraffic=false\nHTTPS-only (SR-006)"]
    end

    %% Presentation → Domain (UseCase injection via Hilt)
    MapViewModel -->|@Inject| NavigateToLandmarkUC
    MapViewModel -->|@Inject| ApplyFilterUC
    MapViewModel -->|@Inject| GetRandomUC
    MapViewModel -->|@Inject| LightPresetSel
    MapViewModel -->|@Inject| RecordHistoryUC
    LandmarkPanelViewModel -->|@Inject| GetLandmarksUC
    FilterViewModel -->|@Inject| ApplyFilterUC
    FilterViewModel -->|@Inject| PrefsRepoIF
    HistoryViewModel -->|@Inject| HistoryRepoIF
    SearchViewModel -->|@Inject| SearchUC
    SettingsViewModel -->|@Inject| PrefsRepoIF

    %% Data → Infrastructure
    LandmarkDS -->|reads| AssetMgrAPI
    HistoryRepoImpl -->|reads/writes| DataStoreAPI
    PrefsRepoImpl -->|reads/writes| DataStoreAPI

    %% Presentation → Infrastructure (direct SDK use, not through domain)
    MapScreen -->|renders| MapboxCompose
    MapboxCompose -->|uses| MapboxSDK
    FilterStrip -->|applies| AGSLEngine
    SaveWallpaperFlow -->|captures| PixelCopyAPI
    SaveWallpaperFlow -->|sets| WallpaperMgr
    SaveWallpaperFlow -->|saves| MediaStoreAPI

    %% Hilt wires everything
    HiltDI -.->|injects into| MapViewModel
    HiltDI -.->|injects into| LandmarkRepoImpl
    HiltDI -.->|injects into| HistoryRepoImpl
    HiltDI -.->|injects into| PrefsRepoImpl
    HiltDI -.->|binds interfaces| LandmarkRepoIF
    HiltDI -.->|binds interfaces| HistoryRepoIF
    HiltDI -.->|binds interfaces| PrefsRepoIF

    %% Network security
    MapboxSDK -->|HTTPS via| NetworkSecCfg

    %% Styling
    style PRESENTATION fill:#1a3a2a,stroke:#4CAF50,color:#e0e0e0
    style DOMAIN fill:#1a2a3a,stroke:#42A5F5,color:#e0e0e0
    style DATA fill:#2a1a3a,stroke:#AB47BC,color:#e0e0e0
    style INFRA fill:#3a2a1a,stroke:#FF9800,color:#e0e0e0
```

---

## Layer Dependency Summary

| From → To             | Mechanism                         | Notes                                                              |
| :-------------------- | :-------------------------------- | :----------------------------------------------------------------- |
| Presentation → Domain | Constructor-injected UseCases     | Hilt `@HiltViewModel` + `@Inject` constructor                      |
| Presentation → Infra  | Direct Compose composable calls   | `MapboxMap {}`, `AGSLEngine`, `PixelCopy`, `WallpaperManager`      |
| Data → Domain         | Interface implementation          | `LandmarkRepositoryImpl implements LandmarkRepository`             |
| Data → Infra          | Constructor-injected data sources | `AssetManager`, `DataStore<Preferences>`                           |
| Infra → all           | Hilt module binding               | `@Module @InstallIn(SingletonComponent)` binds interfaces to impls |
| Domain → anywhere     | **NONE**                          | Domain is pure Kotlin — zero Android imports                       |

---

## Notes

- The `FilterStrip` composable calls the AGSL engine directly via `Modifier.graphicsLayer { renderEffect
= ... }` on the `MapboxMap` composable wrapper — this is a presentation-to-infrastructure direct
  path because Compose's `graphicsLayer` modifier is a UI-framework concept, not a domain concept.
  The `ApplyFilterUseCase` provides the compiled `RenderEffect?` (null = Original).
- `PixelCopy.request()` is called inside the `SaveWallpaperFlow` composable, which holds a reference
  to the `MapboxMap`'s underlying `View` node. The `SaveWallpaperUseCase` receives the captured
  `Bitmap` after `PixelCopy` completes.
- The `NetworkSecCfg` (Network Security Config) does not route through any application code — it is
  an XML manifest declaration that Android enforces at the OS networking layer.
- `RandomWindowState` is `@ViewModelScoped` so its in-memory window survives configuration changes
  via the `ViewModel`'s saved state but resets on process death (acceptable per PRD).

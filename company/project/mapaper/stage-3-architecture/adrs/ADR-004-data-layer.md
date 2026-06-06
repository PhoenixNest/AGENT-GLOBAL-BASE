# ADR-004 — Data Layer

| Field       | Value                                                               |
| :---------- | :------------------------------------------------------------------ |
| **ID**      | ADR-004                                                             |
| **Status**  | Accepted — Stage 3 · CEO Gate Approved · Technology Decision Locked |
| **Authors** | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta                        |
| **Date**    | 2026-06-05                                                          |
| **Project** | MAPAPER (`io.dev.mapaper`)                                          |

## Context

MAPAPER requires two categories of data management:

1. **Static landmark data** — 350 hand-curated entries (300 Country + 50 Transportation) with
   camera parameters, geographic coordinates, and metadata. This dataset is read-only at runtime.
   It was a DRAFT at Stage 0; Spike Q-VP-1 has now validated all viewing angles. This ADR formally
   promotes the `landmarks.json` schema from DRAFT to PRODUCTION status.

2. **Mutable user state** — filter selection, wallpaper target preference, onboarding completion
   flag, landmark view history (up to 200 entries combined, FIFO), random-window state,
   telemetry toggle, and last-viewed landmark ID. All of this is non-PII, device-local, and must
   survive app restarts.

There is no backend service and no user account system at v1.0 (Q-HISTORY-1). All data lives on
the device.

## Decision

**Static data:** Bundle `landmarks.json` in the Android `assets/` directory. Load once via
`AssetManager` in `Application.onCreate()` through a Hilt `@Singleton` `LandmarkRepository`,
parsed with `kotlinx.serialization`. The in-memory `List<Landmark>` is the single source of truth
for all landmark queries during the app session.

**Mutable state:** Use **Jetpack Preferences DataStore** for all mutable user state. All fields
are stored as typed key-value pairs. Complex fields (history list, random-window set) are
serialized as JSON strings using `kotlinx.serialization` before storage.

No Room database, no SQLite, no Gson, no Moshi. One serialization library (`kotlinx.serialization`)
for all JSON operations.

## Rationale

### Static Landmark Data: Bundled JSON vs Alternatives

| Option                     | Assessment                                                                                                                       | Verdict     |
| :------------------------- | :------------------------------------------------------------------------------------------------------------------------------- | :---------- |
| **Bundled `assets/` JSON** | Zero network requirement; fully offline; simple `AssetManager` read; no schema migration; small footprint                        | ✅ Chosen   |
| Room + pre-populated DB    | Requires SQLite schema migration tooling (Flyway/Room migrations); significantly more boilerplate for read-only data; larger APK | ❌ Rejected |
| Hardcoded Kotlin objects   | APK size bloat; harder to update; not tooling-friendly                                                                           | ❌ Rejected |
| Remote API                 | Requires network on first launch; breaks offline requirement (PRD R2 AC7: "no network request required to populate the panel")   | ❌ Rejected |

The landmark dataset is curated, static, and fits comfortably in the APK assets (350 entries × ~200
bytes avg ≈ 70 KB JSON). The `AssetManager` approach is the standard Android pattern for bundled
reference data.

### Mutable State: DataStore vs Alternatives

| Option                     | Assessment                                                                                                                                                                  | Verdict     |
| :------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :---------- |
| **Preferences DataStore**  | Type-safe; coroutine-native `Flow`; no ANR risk; Google-recommended replacement for SharedPreferences                                                                       | ✅ Chosen   |
| SharedPreferences          | Deprecated (by Jetpack guidance); synchronous reads can cause ANR; not coroutine-native; migrating away recommended                                                         | ❌ Rejected |
| Proto DataStore            | Strongly-typed schema via protobuf; more appropriate when schema is complex and versioned. Overkill for MAPAPER's simple key-value state; adds protobuf compile dependency. | ❌ Rejected |
| Room (for history)         | Full relational database for a 200-entry FIFO list is over-engineering; requires schema migrations; adds compile time                                                       | ❌ Rejected |
| EncryptedSharedPreferences | All data is non-PII (SRD §2); encryption overhead without commensurate security benefit                                                                                     | ❌ Rejected |

### Serialization: `kotlinx.serialization` vs Alternatives

| Option                    | Assessment                                                                                                 | Verdict     |
| :------------------------ | :--------------------------------------------------------------------------------------------------------- | :---------- |
| **kotlinx.serialization** | Kotlin-official; compile-time code generation (no reflection); integrates cleanly with Kotlin data classes | ✅ Chosen   |
| Gson                      | Reflection-based; known issues with Kotlin data classes and null safety; R8 rules are complex              | ❌ Rejected |
| Moshi                     | Good option, but redundant with kotlinx.serialization already present; two libraries for same job          | ❌ Rejected |

## Alternatives Considered

See the Rationale tables above. The driving constraint is the PRD requirement that the landmark
panel loads entirely from local data with no network request (R2 AC7). A remote API is
architecturally excluded. Given the static, read-only nature of the landmark dataset, Room
introduces migration complexity with no benefit.

## Consequences

### Positive

- Landmark panel works fully offline from first launch.
- Single serialization library (`kotlinx.serialization`) means no Gson/Moshi dependency conflicts
  during R8 keep-rules configuration.
- Preferences DataStore is coroutine-native, integrating cleanly with the MVVM + StateFlow
  architecture (ADR-002).
- No schema migration tooling required. Adding new landmark entries or updating data requires only
  replacing the bundled JSON file — no database migration scripts.
- `landmarks.json` schema is now locked at PRODUCTION status (see §Implementation Notes).

### Negative / Trade-offs

- Updating landmark data requires an app update (new APK). There is no over-the-air data update
  mechanism. This is a known and accepted trade-off per Party A's spec (Q-HISTORY-1: local-only).
- DataStore history is stored as a JSON-serialized blob. If the `HistoryEntry` schema changes
  (e.g., a new field added), old stored JSON will need migration logic. Android Lead must
  implement forward-compatible deserialization (e.g., `@SerialName` + default values in the data
  class) from Stage 5 onward.
- `AssetManager` load on `Application.onCreate()` adds ~5–15 ms to cold start (70 KB JSON parse).
  This is within the ≤ 2.5 s cold-start budget.

## Implementation Notes

### `landmarks.json` Schema — PRODUCTION Lock

This ADR formally promotes the `landmarks.json` schema from DRAFT to PRODUCTION. The locked
schema is:

```json
{
  "id": "String",
  "name_en": "String",
  "name": "String",
  "type": "country | transportation",
  "country": "String",
  "city": "String",
  "lat": "Double",
  "lng": "Double",
  "zoom": "Double",
  "pitch": "Double",
  "bearing": "Double",
  "cameraMode": "outdoor | indoor",
  "featured": "Boolean",
  "mapboxIconId": "String"
}
```

**Note:** `mapboxIconId` is locked as a non-null `String` field in the PRODUCTION schema. Spike
Q-LM-1 (populating all 350 entries) must be complete before Stage 5 bundling. Until Q-LM-1
completes, entries may carry an empty string as a placeholder — this is acceptable during
development but is a **Stage 5 blocker** before data finalization.

### Kotlin Data Class

```kotlin
@Serializable
data class Landmark(
    val id: String,
    @SerialName("name_en") val nameEn: String,
    val name: String,
    val type: LandmarkType,
    val country: String,
    val city: String,
    val lat: Double,
    val lng: Double,
    val zoom: Double,
    val pitch: Double,
    val bearing: Double,
    val cameraMode: CameraMode,
    val featured: Boolean,
    val mapboxIconId: String = "" // Q-LM-1: populate before Stage 5
)

@Serializable
enum class LandmarkType { country, transportation }

@Serializable
enum class CameraMode { outdoor, indoor }
```

### LandmarkRepository (Hilt Singleton)

```kotlin
@Singleton
class LandmarkRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    private val _landmarks: List<Landmark> by lazy {
        context.assets.open("landmarks.json").use { stream ->
            json.decodeFromString<List<Landmark>>(stream.readBytes().decodeToString())
        }
    }

    val landmarks: List<Landmark> get() = _landmarks
    val featured: List<Landmark> get() = _landmarks.filter { it.featured }
    val countryLandmarks: List<Landmark> get() = _landmarks.filter { it.type == LandmarkType.country }
    val transportationLandmarks: List<Landmark> get() = _landmarks.filter { it.type == LandmarkType.transportation }

    fun findById(id: String): Landmark? = _landmarks.find { it.id == id }
    fun search(query: String): List<Landmark> {
        val q = query.lowercase()
        return _landmarks.filter {
            it.nameEn.lowercase().contains(q) ||
            it.name.lowercase().contains(q) ||
            it.country.lowercase().contains(q)
        }
    }
}
```

### DataStore Keys and Schema

```kotlin
object PreferenceKeys {
    val LAST_LANDMARK_ID     = stringPreferencesKey("last_landmark_id")
    val SELECTED_FILTER_INDEX = intPreferencesKey("selected_filter_index")
    val WALLPAPER_TARGET     = stringPreferencesKey("wallpaper_target")   // "HOME"|"LOCK"|"BOTH"
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val TELEMETRY_ENABLED    = booleanPreferencesKey("telemetry_enabled")
    val HISTORY_JSON         = stringPreferencesKey("history_json")        // JSON: List<HistoryEntry>
    val RANDOM_WINDOW_JSON   = stringPreferencesKey("random_window_json")  // JSON: List<String> (landmark IDs)
}
```

### HistoryEntry Data Class

```kotlin
@Serializable
data class HistoryEntry(
    val landmarkId: String,
    val filterIndex: Int,
    val timestamp: Long,
    val entryType: HistoryEntryType = HistoryEntryType.VIEW
)

@Serializable
enum class HistoryEntryType { VIEW, SAVE }
```

### History Cap Enforcement (NFR-DATA-01 / CIO-003)

The combined landmark-view + wallpaper-save history is capped at **200 entries** (FIFO-evicted).
The HistoryRepository must enforce this invariant on every write:

```kotlin
suspend fun addHistoryEntry(entry: HistoryEntry) {
    dataStore.edit { prefs ->
        val current = prefs[HISTORY_JSON]?.let { json.decodeFromString<List<HistoryEntry>>(it) } ?: emptyList()
        val updated = (listOf(entry) + current).take(200) // FIFO: newest first, cap at 200
        prefs[HISTORY_JSON] = json.encodeToString(updated)
    }
}
```

Testable criterion (PRD NFR-DATA-01): after 201 sequential writes, exactly 200 entries remain and
the oldest is gone.

### Hilt Module

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Provides @Singleton
    fun provideDataStore(@ApplicationContext ctx: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { ctx.preferencesDataStoreFile("mapaper_prefs") }
}
```

### Landmark Data Internationalization Strategy

The landmark dataset is content data — it must not be converted to `strings.xml`. Android's
`strings.xml` system is designed for UI strings (labels, buttons, system messages) governed by
ADR-005 (String Key Taxonomy). Landmark names, city names, and geographic data are content assets
that belong in the `assets/` directory.

The `landmarks.json` schema already supports bilingual display through two name fields:

- `name_en` — English name (always present)
- `name` — Native/local name (e.g., Chinese characters for Beijing landmarks)

For future Stage 9 internationalization of landmark data, the `LandmarkDataSource` adopts a
**locale-aware asset loading** strategy:

1. Attempt to load `assets/landmarks_<language-tag>.json` (e.g., `landmarks_zh.json`,
   `landmarks_fr.json`)
2. Fall back to `assets/landmarks.json` (English default) if locale-specific file is absent
3. The `Landmark` data class schema remains identical across all locale files — only string fields
   (`name_en`, `name`, `country`, `city`) are translated

This strategy requires no architecture change at Stage 5. The `LandmarkRepository` interface
(`:domain` module) exposes `List<Landmark>` — the locale selection is an implementation detail in
the `:data` module's `LandmarkDataSource`. Stage 9 (Translation Production) is the correct stage
to produce locale-specific `landmarks_*.json` files.

**Note:** Party A must provide translated landmark name data at Stage 9. The `mapboxIconId`,
`lat`, `lng`, `zoom`, `pitch`, `bearing`, `cameraMode`, `type`, and `featured` fields are
locale-invariant and need not be repeated in locale files if a delta-merge strategy is adopted.

---

## Immutability Note

This ADR is locked on CEO gate approval at Stage 3. Any change to the decisions herein after CEO
approval requires a new ADR and a full Stage 3 re-entry (Technology Decision Lock — pipeline rule
§9 Rule 5).

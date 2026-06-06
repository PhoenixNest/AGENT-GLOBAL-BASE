# ADR-007 — Security: Storage Architecture

| Field       | Value                                                               |
| :---------- | :------------------------------------------------------------------ |
| **ID**      | ADR-007                                                             |
| **Status**  | Accepted — Stage 3 · CEO Gate Approved · Technology Decision Locked |
| **Authors** | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta                        |
| **Date**    | 2026-06-05                                                          |
| **Project** | MAPAPER (`io.dev.mapaper`)                                          |

## Context

MAPAPER stores two categories of data on the device:

1. **User preferences and history** — filter selection, wallpaper target, onboarding state,
   landmark view/save history (200-entry FIFO), random-window state, telemetry toggle. All of
   this is **non-PII** per the SRD §2 data asset inventory.

2. **Wallpaper captures** — JPEG/PNG bitmaps produced by `PixelCopy.request()` when the user
   saves a wallpaper. Written to `MediaStore` for gallery access.

The SRD defines binding storage security requirements:

- **SR-009:** DataStore stores non-PII only — no user-identifying data.
- **SR-010:** Wallpaper captures via scoped storage (`MediaStore`, `Pictures/MAPAPER/`); no
  `WRITE_EXTERNAL_STORAGE` permission.
- **SR-011:** `FLAG_SECURE` on the Preview & Crop screen.
- **SR-013:** All non-launcher Android components must have `android:exported = false`.

This ADR locks the storage architecture and the platform component configuration.

## Decision

1. **Jetpack Preferences DataStore** for all mutable user state (defined in ADR-004). The DataStore
   file resides in `Context.dataDir/files/datastore/` — protected by the Android app sandbox.
   No additional encryption layer is applied to DataStore at v1.0 (non-PII data, sandbox sufficient).

2. **MediaStore scoped storage** (`RELATIVE_PATH = "Pictures/MAPAPER/"`) for wallpaper captures.
   No `WRITE_EXTERNAL_STORAGE` permission declared in the manifest.

3. **`WindowManager.LayoutParams.FLAG_SECURE`** applied to the Preview & Crop screen to block
   screenshots and recents thumbnails (SR-011).

4. **`android:exported = false`** on all Android components except `MainActivity` (launcher,
   `exported = true`). No content providers, broadcast receivers, or services registered at v1.0.

5. **SharedPreferences is not used** anywhere in the codebase. DataStore is the sole preference
   storage mechanism.

## Rationale

### DataStore vs EncryptedSharedPreferences

The SRD §2 data asset inventory classifies all DataStore-stored data as non-PII (landmark IDs,
anonymous preferences, filter index). Encryption of non-PII data using `EncryptedSharedPreferences`
or `EncryptedFile` would add:

- Android Keystore key generation and management complexity.
- A dependency on the Jetpack Security library.
- First-access latency while the Keystore key is loaded.

None of this complexity yields a meaningful security benefit when the data being protected is
publicly known (landmark names, filter preferences). The Android app sandbox already ensures that
no other app can read the DataStore files. Additional encryption would be security theatre.

**Future trigger:** If a future version introduces user account tokens, payment data, or any PII
in local storage, EncryptedDataStore (via Jetpack Security's `MasterKey`) becomes mandatory before
that release.

### MediaStore Scoped Storage

Android 10+ (API 29+) deprecated `WRITE_EXTERNAL_STORAGE` in favour of scoped storage via
`MediaStore`. Since `minSdk = 33`, the app targets a world where scoped storage has been the
standard for four major Android versions. Declaring `WRITE_EXTERNAL_STORAGE` would be an
unnecessary permission that:

1. Is rejected by Google Play review for `targetSdk = 35`.
2. Signals broader file system access to users and privacy reviewers.
3. Is unnecessary — `MediaStore.Images.Media.EXTERNAL_CONTENT_URI` with `RELATIVE_PATH` provides
   gallery access with zero additional permissions.

### FLAG_SECURE on Preview & Crop

The Preview & Crop screen shows the user's selected wallpaper composition before it is set. While
the underlying map is public content, the user's specific crop framing and composition represent
their personal creative choice. `FLAG_SECURE` is the appropriate control (SR-011) to prevent:

- Unauthorized screenshots via `UiAutomator` (testable at Stage 7).
- Recents/app-switcher thumbnail exposure of the wallpaper preview.

The main `MapboxMap` screen does not require `FLAG_SECURE` — it is intentionally a public-facing
window onto a curated map view.

### `android:exported = false`

Android 12+ (API 31+) made `android:exported` mandatory for all components with intent filters.
Since `minSdk = 33`, every component must declare its export status. The security principle is
least-privilege: only `MainActivity` needs to be reachable from outside the app (via the launcher
intent). All other components (`OnboardingActivity`, any future Fragment hosts) are internal and
must be `exported = false` to prevent intent hijacking (SR-013).

## Alternatives Considered

| Alternative                           | Assessment                                                                                           | Verdict     |
| :------------------------------------ | :--------------------------------------------------------------------------------------------------- | :---------- |
| EncryptedDataStore for preferences    | Non-PII data; encryption overhead without security benefit; Keystore complexity                      | ❌ Rejected |
| SharedPreferences (legacy)            | Deprecated; synchronous reads cause ANR risk; not coroutine-native                                   | ❌ Rejected |
| `WRITE_EXTERNAL_STORAGE` for captures | Rejected by Google Play on targetSdk=35; unnecessary permission; MediaStore is the correct API       | ❌ Rejected |
| FLAG_SECURE on all screens            | Main map screen is intentionally public; over-restricting blocks legitimate screen capture use cases | ❌ Rejected |
| Room encrypted database for history   | 200-entry FIFO is non-PII; Room + encryption is over-engineering for this use case                   | ❌ Rejected |

## Consequences

### Positive

- DataStore is coroutine-native, integrating with the MVVM + StateFlow architecture (ADR-002).
- Zero additional permissions declared beyond the wallpaper-write capability.
- `FLAG_SECURE` on Preview & Crop satisfies SR-011 and is testable via Stage 7 automation.
- `android:exported = false` on all non-launcher components satisfies SR-013 and MASVS-PLATFORM.

### Negative / Trade-offs

- DataStore JSON blob for history (described in ADR-004) means the full 200-entry history is
  deserialized on every read. For 200 entries this is negligible, but a schema change to
  `HistoryEntry` requires forward-compatible deserialization logic.
- `FLAG_SECURE` blocks legitimate screen capture tools used for QA testing. Stage 7 testers
  must use `UiAutomator` at the ADB level or temporarily disable the flag in debug builds.
  Android Lead must implement a `BuildConfig.DEBUG`-gated `FLAG_SECURE` flag that is off in
  debug builds to enable UI testing.

## Implementation Notes

### DataStore File Path

At runtime, the DataStore file is located at:

```
/data/data/io.dev.mapaper/files/datastore/mapaper_prefs.preferences_pb
```

This path is accessible only to the `io.dev.mapaper` process (Android app sandbox). It is not
readable by other apps, the shell, or ADB without root.

### FLAG_SECURE Implementation (Compose)

```kotlin
// PreviewAndCropScreen.kt — applied via SideEffect in the composable
@Composable
fun PreviewAndCropScreen(/* ... */) {
    val window = (LocalContext.current as? Activity)?.window
    SideEffect {
        if (BuildConfig.DEBUG.not()) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
    // screen content...
}
```

`FLAG_SECURE` is cleared when the composable leaves the composition so it does not persist to other
screens. The `BuildConfig.DEBUG` guard enables UI testing in debug builds without compromising
release builds.

### Scoped Storage Write Pattern

```kotlin
suspend fun saveWallpaperToGallery(
    context: Context,
    bitmap: Bitmap,
    landmarkName: String
): Uri? = withContext(Dispatchers.IO) {
    val filename = "MAPAPER_${landmarkName}_${System.currentTimeMillis()}.jpg"
    val contentValues = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MAPAPER")
        put(MediaStore.Images.Media.IS_PENDING, 1)
    }
    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        ?: return@withContext null
    resolver.openOutputStream(uri)?.use { stream ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)
    }
    contentValues.clear()
    contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
    resolver.update(uri, contentValues, null, null)
    uri
}
```

No permissions required — `MediaStore` write to `Pictures/MAPAPER/` is permitted for the app's
own package without any declared permission on API 33+.

### AndroidManifest.xml Component Export Configuration

```xml
<manifest package="io.dev.mapaper">
    <!-- No WRITE_EXTERNAL_STORAGE permission declared -->
    <!-- No ACCESS_COARSE/FINE_LOCATION permissions declared (SR-014) -->

    <application
        android:networkSecurityConfig="@xml/network_security_config"
        android:usesCleartextTraffic="false">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".OnboardingActivity"
            android:exported="false" />

        <!-- No content providers, broadcast receivers, or services at v1.0 -->
    </application>
</manifest>
```

### MASVS-STORAGE Compliance Mapping

| MASVS Control                                         | Status    | Evidence                                                                      |
| :---------------------------------------------------- | :-------- | :---------------------------------------------------------------------------- |
| No sensitive data in shared storage (writable by all) | Compliant | Wallpaper captures in MediaStore scoped path (Pictures/MAPAPER/)              |
| No sensitive data in `SharedPreferences`              | Compliant | SharedPreferences not used; DataStore only                                    |
| No PII or sensitive data logged                       | Compliant | No PII fields in DataStore; pre-commit hook on token patterns                 |
| No sensitive data in app-accessible backup            | Compliant | `android:allowBackup` to be set `false` in manifest (Android Lead to confirm) |
| Private storage used for app-internal files           | Compliant | DataStore in `filesDir` (private app directory)                               |

**Action item for Android Lead:** Confirm `android:allowBackup="false"` in `AndroidManifest.xml`
to prevent DataStore backup to Google Drive (non-PII data, but adds APK clarity per MASVS-STORAGE).

## Immutability Note

This ADR is locked on CEO gate approval at Stage 3. Any change to the decisions herein after CEO
approval requires a new ADR and a full Stage 3 re-entry (Technology Decision Lock — pipeline rule
§9 Rule 5).

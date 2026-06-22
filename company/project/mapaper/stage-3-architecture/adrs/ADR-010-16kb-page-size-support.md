# ADR-010 — 16KB Page Size Support

| Field       | Value                                        |
| :---------- | :------------------------------------------- |
| **ID**      | ADR-010                                      |
| **Status**  | Accepted — Stage 6 Conformance Review        |
| **Authors** | CTO Dr. Kenji Nakamura · CIO Dr. Priya Mehta |
| **Date**    | 2026-06-22                                   |
| **Project** | MAPAPER (`io.dev.mapaper`)                   |

## Context

Android 15 introduces support for devices configured with a 16 KB memory page size. Devices running with 16 KB page sizes experience substantial system-wide performance improvements, but require all native shared libraries (`.so` files) packaged in APKs to be built and aligned to 16 KB boundaries.

MAPAPER is built with a target SDK of API 37 and compile SDK of API 37, representing a modern platform ceiling. While the application codebase contains zero custom JNI/NDK code or local native shared libraries, it relies on the Mapbox Maps SDK for Android for rendering 3D maps (ADR-001).

By default, the standard Mapbox Maps SDK for Android artifacts (`com.mapbox.maps:android` and `com.mapbox.extension:maps-compose`) are built against Android NDK r23, which does not align native binaries to 16 KB page sizes. Running the MAPAPER application on a 16 KB page size device (such as an Android 15/16 emulator with a 16 KB system image) results in immediate runtime crashes (e.g. `UnsatisfiedLinkError`) due to alignment mismatch.

Mapbox provides dedicated NDK 27-aligned artifacts with the suffix `-ndk27` starting with versions `11.7.0` (Maps SDK) and `10.19.0` (Maps SDK). Since MAPAPER pins Mapbox to version `11.24.3` (ADR-001, TSD §4), NDK 27-aligned artifacts are fully compatible and available.

---

## Decision

We will transition the Mapbox Maps SDK for Android dependencies to their NDK 27-aligned variants to enable full 16 KB page size support.

We will update [libs.versions.toml](file:///c:/Users/ASUS/Documents/Code/Local/AGENT-GLOBAL-BASE/company/project/mapaper/codebase/gradle/libs.versions.toml) as follows:

- Change `com.mapbox.maps:android` to `com.mapbox.maps:android-ndk27`
- Change `com.mapbox.extension:maps-compose` to `com.mapbox.extension:maps-compose-ndk27`

Version alignment remains pinned at version `11.24.3`.

---

## Rationale

### Why switch to `-ndk27` artifacts

To prevent crashes on newer Android hardware and emulators utilizing 16 KB page sizes, all packaged native binaries must be compiled with 16 KB alignment. Mapbox does not package 16 KB-aligned ELF binaries in its default artifacts to maintain compatibility with older NDK 23 toolchains. The `-ndk27` artifacts are specifically built to be 16 KB-aligned, satisfying Google Play's compatibility guidelines for 16 KB page sizes.

### Why not use `extractNativeLibs="true"` workaround

While setting `android:extractNativeLibs="true"` in `AndroidManifest.xml` can allow the OS to extract and align native libraries on the device file system during installation, this increases disk space usage and violates the modern performance standards target of the MAPAPER project (RTM, TSD). Aligning native libraries inside the APK is the industry standard and the clean architectural path.

---

## Alternatives Considered

### Retaining default NDK 23 Mapbox artifacts

**Rejected.** Retaining the default artifacts leaves the app incompatible with the upcoming wave of 16 KB page size hardware, leading to a critical regression (P0 crash/data loss class defect on unsupported page sizes) for premium Android users.

---

## Consequences

### Positive

- Full compatibility with 16 KB page size Android devices and emulators.
- Clean execution on modern Android 15/16/17 runtimes.
- Zero local code modification required; all integration layers remain identical.

### Negative / Trade-offs

- The application now requires NDK 27 runtime compatibility for any native operations, which is natively supported and has no impact on our minimum SDK floor (API 33).

---

## Implementation Notes

1. **Version Catalog Updates:**
   Update `gradle/libs.versions.toml` to:

   ```toml
   mapbox-maps         = { group = "com.mapbox.maps", name = "android-ndk27", version.ref = "mapbox" }
   mapbox-maps-compose = { group = "com.mapbox.extension", name = "maps-compose-ndk27", version.ref = "mapbox" }
   ```

2. **Validation:**
   Run `./gradlew assembleRelease` or inspect the output APK/AAB to verify that Mapbox native shared libraries (.so files) are present and compiled with 16 KB ELF segment alignment.

# ─────────────────────────────────────────────────────────────────────────────
# MAPAPER Release ProGuard/R8 Rules
# ADR-006: R8 full-mode obfuscation enabled in release (isMinifyEnabled = true)
# ADR-001: Mapbox Maps SDK 11.24.3 (exact pin)
# ADR-002: Hilt DI with KSP only
# ADR-004: Kotlinx Serialization for landmarks.json
# ─────────────────────────────────────────────────────────────────────────────

# Mapbox Maps SDK — the SDK AARs ship their own consumer-rules.pro that governs internal
# class retention.  SEC-P3-002 removed the former blanket -keep rules so R8 can shrink
# Mapbox SDK internals.  Add targeted keeps here only for MAPAPER-specific Mapbox subclasses
# or reflection-accessed types (none identified at v1.0).
-dontwarn com.mapbox.**

# Hilt — preserve generated DI component classes (ADR-002)
-keep @dagger.hilt.InstallIn class * { *; }
-keep class dagger.hilt.** { *; }
-dontwarn dagger.hilt.**

# Kotlin serialization — preserve @SerialName annotated fields for landmarks.json (ADR-004)
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class ** {
    @kotlinx.serialization.SerialName <fields>;
}
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**

# Kotlin coroutines — preserve volatile fields used by the coroutine state machine
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**

# Jetpack Compose tooling — suppress warnings only; do NOT keep in release
# (preview composables are excluded from release builds by the Compose compiler)
-dontwarn androidx.compose.ui.tooling.**
-dontwarn androidx.compose.ui.tooling.preview.**

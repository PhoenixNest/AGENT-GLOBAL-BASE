# Mapbox Maps SDK — preserve full public API surface (ADR-001, TSD §4)
-keep class com.mapbox.** { *; }
-dontwarn com.mapbox.**
-keep interface com.mapbox.** { *; }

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

# Kotlin coroutines — preserve volatile fields used by coroutine machinery
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**

# Jetpack Compose tooling — exclude preview renderer from release (kept for debugging only)
-dontwarn androidx.compose.ui.tooling.**
-keep class androidx.compose.ui.tooling.** { *; }

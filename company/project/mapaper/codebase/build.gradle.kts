// Root build file — plugin declarations only. Module-level build files own dependencies.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    // kotlin-android removed: built into AGP 9.0+; no longer declared here
    // kotlin-jvm required by :domain (pure JVM module, zero Android deps — ADR-002)
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}

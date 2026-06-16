// :data — Android library implementing repository interfaces from :domain (ADR-002, ADR-004).
// Owns: AssetManager landmark loader, Preferences DataStore, repository implementations.
plugins {
    alias(libs.plugins.android.library)
    // kotlin-android removed: built into AGP 9.0+ (applied automatically)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.serialization)
    jacoco
}

android {
    namespace = "io.dev.mapaper.data"
    compileSdk = 37

    defaultConfig {
        minSdk = 33
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":domain"))

    // DataStore Preferences — persistent user state (ADR-004)
    implementation(libs.datastore.prefs)

    // Serialization — landmarks.json parsing (ADR-004)
    implementation(libs.serialization.json)

    // Coroutines for repository Flow (ADR-002)
    implementation(libs.coroutines.android)

    // Hilt — KSP only, kapt FORBIDDEN (ADR-002, TSD §10)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.compiler.androidx)

    // Test
    testImplementation(libs.test.junit5.api)
    testRuntimeOnly(libs.test.junit5.engine)
    testRuntimeOnly(libs.test.junit5.launcher)
    testImplementation(libs.test.mockk)
    testImplementation(libs.test.coroutines)
    // AndroidJUnitRunner must be in the DEX for AGP to run connectedAndroidTest even with
    // no androidTest source files — without this the test APK crashes on instrumentation init.
    androidTestImplementation(libs.test.runner)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

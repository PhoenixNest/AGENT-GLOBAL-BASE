// :presentation — Android library owning all Compose UI, ViewModels, and Mapbox MapView (ADR-002).
// Depends on :domain for models and use-cases. :data is added here to give FilterViewModel direct
// access to FilterShaderCache — a pragmatic compromise approved by CTO (P3-RISK-07, ADR-002 §Note).
plugins {
    alias(libs.plugins.android.library)
    // kotlin-android removed: built into AGP 9.0+ (applied automatically)
    alias(libs.plugins.kotlin.compose)
    // KSP for Hilt ViewModel injection — kapt FORBIDDEN (ADR-002, TSD §10)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "io.dev.mapaper.presentation"
    compileSdk = 37

    defaultConfig {
        minSdk = 33
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }

    buildTypes {
        debug {
            // Enable JaCoCo branch-coverage collection for ViewModel unit tests (Phase 3 exit gate)
            enableUnitTestCoverage = true
        }
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":domain"))
    // FilterShaderCache lives in :data — needed by FilterViewModel (P3-RISK-07, CTO-approved)
    implementation(project(":data"))
    // Compose BOM — all Compose versions pinned by BOM (ADR-002, TSD §3)
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.preview)
    implementation(libs.compose.material3)
    // Material Icons Extended — Icons.Default.Close, Icons.AutoMirrored.Filled.ArrowBack (BOM-managed)
    implementation(libs.compose.material.icons.extended)
    debugImplementation(platform(libs.compose.bom))
    debugImplementation(libs.compose.ui.tooling)

    // Activity Compose — provides LocalActivity CompositionLocal (ADR-002, PreviewCropScreen FLAG_SECURE)
    implementation(libs.activity.compose)

    // Lifecycle + ViewModel Compose integration (ADR-002)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)

    // Mapbox Maps SDK + Compose Extension — exact pin 11.24.3 (ADR-001, TSD §4)
    implementation(libs.mapbox.maps)
    implementation(libs.mapbox.maps.compose)

    // Hilt ViewModel injection — KSP only (ADR-002, TSD §10)
    implementation(libs.hilt.android)
    implementation(libs.hilt.nav.compose)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.compiler.androidx)

    // Test
    testImplementation(libs.test.junit5.api)
    testRuntimeOnly(libs.test.junit5.engine)
    testRuntimeOnly(libs.test.junit5.launcher)
    testImplementation(libs.test.mockk)
    testImplementation(libs.test.turbine)
    testImplementation(libs.test.coroutines)
    androidTestImplementation(composeBom)
    androidTestImplementation(libs.test.compose.ui)
    androidTestImplementation(libs.test.espresso)
    androidTestImplementation(libs.test.runner)
    androidTestImplementation(libs.test.rules)
    // MDC provides the attr/colorOnPrimary XML attribute declaration that AAPT needs when linking
    // vector drawables in the test APK — compose.material3 alone does not expose XML attrs.
    androidTestImplementation(libs.material)
}

// JUnit 5 platform activation — AGP 9.x handles JaCoCo via enableUnitTestCoverage (above)
tasks.withType<Test> {
    useJUnitPlatform()
}

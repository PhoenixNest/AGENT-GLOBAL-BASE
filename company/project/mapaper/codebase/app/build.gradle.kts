import java.util.Properties

// :app — Application module. Entry point, DI root, Activity. Depends on :presentation, :domain, :data.
// Assembled from Agents A, B, C per §8 Phase 1C integration (PHASE-1-IMPLEMENTATION-PLAN.md).
plugins {
    alias(libs.plugins.android.application)
    // kotlin-android removed: built into AGP 9.0+ (applied automatically)
    alias(libs.plugins.kotlin.compose)
    // KSP mandatory for Hilt — kapt(...) is FORBIDDEN (ADR-002, TSD §10)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.serialization)
}

// Read local.properties explicitly — providers.gradleProperty() does not read local.properties
// in Kotlin DSL builds with AGP 9.x. java.util.Properties is the canonical approach.
val localProps = Properties()
val localPropsFile = rootProject.file("local.properties")
if (localPropsFile.exists()) localPropsFile.inputStream().use { localProps.load(it) }

android {
    namespace = "io.dev.mapaper"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.dev.mapaper"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"

        // Inject Mapbox public token from local.properties or CI secret → BuildConfig (ADR-006, ADR-008).
        // The token is obfuscated by R8 in release builds. Never hardcode here.
        buildConfigField(
            "String",
            "MAPBOX_ACCESS_TOKEN",
            "\"${
                localProps.getProperty("MAPBOX_PUBLIC_TOKEN")
                    ?: System.getenv("MAPBOX_PUBLIC_TOKEN")
                    // SEC-P2-001: fail the build explicitly so no release APK ships with
                    // a silent empty-string token that would produce a blank map at runtime.
                    ?: throw GradleException("MAPBOX_PUBLIC_TOKEN not set in local.properties or environment")
            }\"",
        )
    }

    signingConfigs {
        create("release") {
            // Credentials injected from local.properties (B1.02). Never hardcode. Never commit.
            storeFile = file(localProps.getProperty("MAPAPER_STORE_FILE") ?: "")
            storePassword = localProps.getProperty("MAPAPER_STORE_PASSWORD")
            keyAlias = localProps.getProperty("MAPAPER_KEY_ALIAS")
            keyPassword = localProps.getProperty("MAPAPER_KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            // R8 full-mode obfuscation and resource shrinking (ADR-006)
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":presentation"))
    implementation(project(":domain"))
    implementation(project(":data"))

    // MDC — provides Theme.Material3.Dark.NoActionBar for the Activity XML theme (ADR-002, TSD §3)
    implementation(libs.material)

    // Activity Compose entry point
    implementation(libs.activity.compose)

    // Compose BOM + APIs used directly in MainActivity (Surface, Modifier.fillMaxSize)
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)

    // Mapbox SDK — MapboxOptions.accessToken initialised in MapaperApplication (ADR-001, TSD §4)
    implementation(libs.mapbox.maps)

    // Hilt DI — KSP only, kapt FORBIDDEN (ADR-002, TSD §10)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.compiler.androidx)

    // Coroutines runtime
    implementation(libs.coroutines.android)

    // Test
    testImplementation(libs.test.junit4)
    androidTestImplementation(libs.test.espresso)
    androidTestImplementation(libs.test.runner)
    androidTestImplementation(libs.test.rules)
    androidTestImplementation(libs.test.core)
    androidTestImplementation(libs.test.ext.junit)
    // DataStore in androidTest — needed by TutorialSeenFlagTest isolated store
    androidTestImplementation(libs.datastore.prefs)
    // LandmarkDataSourceIntegrationTest uses Json{} directly — serialization-json is
    // implementation in :data (not api), so it does not reach :app's androidTest classpath.
    androidTestImplementation(libs.serialization.json)
}

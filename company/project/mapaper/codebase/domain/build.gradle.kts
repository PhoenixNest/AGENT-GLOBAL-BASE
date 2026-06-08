// :domain — pure Kotlin module, zero Android dependencies (ADR-002, CC-00 Context Engineering L2).
// This module defines all domain contracts: models, repository interfaces, and use cases.
// Nothing in :domain may import an Android class — enforced by the absence of android.library plugin.
plugins {
    alias(libs.plugins.kotlin.android) apply false
    id("java-library")
    alias(libs.plugins.kotlin.serialization)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    // Serialization for domain model annotations (ADR-004)
    implementation(libs.serialization.json)
    implementation(libs.coroutines.android)

    // JUnit 5 for domain unit tests (TAD §3)
    testImplementation(libs.test.junit5.api)
    testRuntimeOnly(libs.test.junit5.engine)
    testImplementation(libs.test.mockk)
    testImplementation(libs.test.turbine)
    testImplementation(libs.test.coroutines)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

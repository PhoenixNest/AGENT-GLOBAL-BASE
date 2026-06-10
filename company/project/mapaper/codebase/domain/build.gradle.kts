// :domain — pure Kotlin/JVM module, zero Android dependencies (ADR-002, CC-00 Context Engineering L2).
// This module defines all domain contracts: models, repository interfaces, and use cases.
// Nothing in :domain may import an Android class — enforced by kotlin.jvm (not android.library).
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    jacoco
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    // Serialization for domain model annotations (ADR-004)
    implementation(libs.serialization.json)
    // coroutines-core only — coroutines-android pulls in Android framework classes (ADR-002)
    implementation(libs.coroutines.core)
    // JSR-330 DI annotations — @Inject, @Singleton used by use cases and services.
    // javax.inject is framework-agnostic (not Hilt). Required because :domain is a pure JVM module
    // with no Hilt or Android dependency (ADR-002). Hilt provides this transitively in Android modules.
    implementation(libs.javax.inject)

    // JUnit 5 for domain unit tests (TAD §3)
    testImplementation(libs.test.junit5.api)
    testRuntimeOnly(libs.test.junit5.engine)
    // Gradle 9.x no longer provides the JUnit Platform launcher implicitly for JVM `test` tasks
    testRuntimeOnly(libs.test.junit5.launcher)
    testImplementation(libs.test.mockk)
    testImplementation(libs.test.turbine)
    testImplementation(libs.test.coroutines)
}

tasks.withType<Test> {
    useJUnitPlatform()
    finalizedBy(tasks.named("jacocoTestReport"))
}

tasks.named<JacocoReport>("jacocoTestReport") {
    dependsOn(tasks.withType<Test>())
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

plugins {
    alias(libs.plugins.kover)
}

// Kover attaches a bytecode-instrumenting agent to every test run of the covered modules, whether or
// not a report was asked for. Only pay for it when one was (`./gradlew koverXmlReport`).
val coverageRequested = gradle.startParameter.taskNames.any { it.contains("kover", ignoreCase = true) }
subprojects {
    plugins.withId("org.jetbrains.kotlinx.kover") {
        extensions.configure<kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension> {
            currentProject { instrumentation { disabledForAll.set(!coverageRequested) } }
        }
    }
}

dependencies {
    kover(project(":mtg-sdk"))
    kover(project(":mtg-sdk-tooling"))
    kover(project(":rules-engine"))
    kover(project(":game-server"))
}

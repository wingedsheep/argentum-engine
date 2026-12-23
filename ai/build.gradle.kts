plugins {
    id("buildsrc.convention.kotlin-jvm")
    alias(libs.plugins.kotlinPluginSerialization)
}

// Every caller is Kotlin, so the compiler already checks nulls; the generated entry checks cost CPU on each call.
kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xno-param-assertions", "-Xno-call-assertions", "-Xno-receiver-assertions")
    }
}

dependencies {
    implementation(project(":rules-engine"))
    implementation(project(":mtg-sdk"))

    implementation(libs.bundles.kotlinxEcosystem)
    compileOnly(libs.slf4jApi)

    // slf4j is compileOnly above (the consuming runtime — game-server — supplies a binding); the
    // module's own tests exercise code paths that initialize loggers, so they need the API present.
    testImplementation(libs.slf4jApi)
    testImplementation(testFixtures(project(":rules-engine")))
    testImplementation(project(":mtg-sets"))
    testImplementation(libs.kotestRunner)
    testImplementation(libs.kotestAssertions)
    testImplementation(libs.kotestProperty)
    testImplementation(kotlin("reflect"))
}

// AI decision tests must be reproducible: `GameState.rng` seeds the rollouts and the hidden-
// information determinizations, so a scenario seeded from the clock (ScenarioTestBase's default)
// lets the same position pass on one run and fail on the next. Pin it here; a test that wants a
// particular seed still calls `withRngSeed`. Pass `-Dargentum.scenario.rngSeed=<n>` to rerun the
// suite under another seed and find assertions that only hold by luck.
tasks.withType<Test>().configureEach {
    systemProperty(
        "argentum.scenario.rngSeed",
        System.getProperty("argentum.scenario.rngSeed") ?: "1",
    )
    // The whole AI suite runs in one test JVM; at the shared 2g default it sat at the heap's edge,
    // so one more scenario-backed test class tipped it into GC thrash (property-test timeouts,
    // then OutOfMemoryError in PuzzleSuiteTest). Give it headroom.
    if (System.getProperty("eclCollect") != "true") maxHeapSize = "3g"
}

// The test classes that play whole games or read every card: a dozen of ~850, but over half the
// suite's time. CI runs them on their own runner with `-PaiTests=simulation` and everything else with
// `-PaiTests=fast`, which is defined as "not in this list", so a new or renamed class always runs in
// one of the two. Without the property, `:ai:test` runs everything.
val simulationTests = listOf(
    "arena.*",
    "assist.DraftsimAdvisorTest",
    "audit.AiCardRatingTest",
    "audit.AiReadingAuditSnapshotTest",
    "engine.HiddenIdentityRandomGamesTest",
    "engine.SealedDeckGeneratorTest",
    "engine.StaticPriorPlayoutsTest",
    "puzzles.BlockSurvivalPropertyTest",
    "puzzles.CombatTradePropertyTest",
).map { "com.wingedsheep.ai.$it" }

tasks.named<Test>("test") {
    when (val part = project.findProperty("aiTests")) {
        null -> {}
        "simulation" -> filter { simulationTests.forEach(::includeTestsMatching) }
        "fast" -> filter { simulationTests.forEach(::excludeTestsMatching) }
        else -> throw GradleException("aiTests must be 'fast' or 'simulation', not '$part'")
    }
}

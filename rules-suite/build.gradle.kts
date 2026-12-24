// The rules suite: one organised, duplication-free behavioural test suite for the engine, structured
// after the Comprehensive Rules. It stands next to `:rules-engine`'s own tests and the per-era card
// scenarios, and shares no test code with either. See README.md for how it is organised.
plugins {
    id("buildsrc.convention.kotlin-jvm")
}

dependencies {
    testImplementation(project(":mtg-sdk"))
    // Holds the suite's own cards to the same validation as real ones.
    testImplementation(project(":mtg-sdk-tooling"))
    testImplementation(project(":rules-engine"))
    // GameTestDriver and TestHangGuard only: every card in this suite is declared by the test using it.
    testImplementation(testFixtures(project(":rules-engine")))
    // The predefined tokens (Treasure, Food, Clue, ...) that effects create by name.
    testImplementation(project(":mtg-sets"))

    // Moves are rewritten as a client would send them, to check that the engine refuses forged ones.
    testImplementation(libs.kotlinxSerialization)

    testImplementation(libs.kotestRunner)
    testImplementation(libs.kotestAssertions)
}

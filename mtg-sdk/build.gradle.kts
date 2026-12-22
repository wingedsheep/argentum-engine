plugins {
    id("buildsrc.convention.kotlin-jvm")
    alias(libs.plugins.kotlinPluginSerialization)
    alias(libs.plugins.kover)
}

// Every caller is Kotlin, so the compiler already checks nulls; the generated entry checks cost CPU on each call.
kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xno-param-assertions", "-Xno-call-assertions", "-Xno-receiver-assertions")
    }
}

dependencies {
    implementation(libs.bundles.kotlinxEcosystem)

    testImplementation(libs.kotestRunner)
    testImplementation(libs.kotestAssertions)
    testImplementation(libs.kotestProperty)
    // CostAtomSerializationTest enumerates sealed subclasses via kotlin-reflect (sealedSubclasses).
    testImplementation(kotlin("reflect"))
}

// `just sdk-tail` runs SdkTailReport, which is skipped unless `sdkTail` reaches the test JVM;
// `just sdk-index` rewrites docs/sdk-index.md through SdkIndexTest with `updateSdkIndex`.
tasks.withType<Test>().configureEach {
    for (prop in listOf("sdkTail", "updateSdkIndex")) {
        System.getProperty(prop)?.let { systemProperty(prop, it) }
    }
    // SdkIndexTest compares the KDoc in the source against the checked-in index; neither reaches the
    // compiled classes, so declare both or a KDoc-only edit leaves the test up to date and green.
    inputs.dir("src/main/kotlin").withPropertyName("sdkSource").withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.file("../docs/sdk-index.md").withPropertyName("sdkIndex").withPathSensitivity(PathSensitivity.RELATIVE)
}

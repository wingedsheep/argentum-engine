plugins {
    id("buildsrc.convention.kotlin-jvm")
    application
    alias(libs.plugins.kotlinPluginSerialization)
}

dependencies {
    // The grammar parses straight into `mtg-sdk` types — there is no Assay IR — so the SDK (and its
    // tooling module) are the ONLY production dependencies. Deliberately NOT :rules-engine, NOT :mtg-sets, NOT :mtgish-tooling:
    // Assay must never become a runtime card loader, and it must never inherit the incumbent
    // pipeline's vocabulary. kotlinx-serialization is here to read the Scryfall bulk, not to
    // (de)serialize SDK models.
    implementation(project(":mtg-sdk"))
    // Card-JSON load/export and the validator — tooling over SDK data, not a card loader.
    implementation(project(":mtg-sdk-tooling"))
    implementation(libs.kotlinxSerialization)

    testImplementation(libs.kotestRunner)
    testImplementation(libs.kotestAssertions)
}

application {
    // Single dispatch entrypoint: `parse` / `explain` / `gate` / `report` / `corpus` subcommands.
    // The justfile assay* recipes call these.
    mainClass.set("com.wingedsheep.assay.cli.MainKt")
}

// The corpus cache lives under the user's home, but `assay parse --file` and friends take repo-
// relative paths, so anchor the `run` task at the repo root like :mtgish-tooling does.
tasks.named<JavaExec>("run") {
    workingDir = rootProject.projectDir
}

// The launcher `installDist` writes runs whatever `java` the shell has, and the classes are built for
// the toolchain JDK (25) — so on a machine whose default is older every `just assay` died with
// UnsupportedClassVersionError until someone exported JAVA_HOME by hand. Point the script at the JDK
// the classes were compiled for; it is a declared input, so the build cache keys on it.
val assayJavaHome = javaToolchains.launcherFor(java.toolchain)
    .map { it.metadata.installationPath.asFile.absolutePath }

tasks.named<CreateStartScripts>("startScripts") {
    inputs.property("assayJavaHome", assayJavaHome)
    val javaHome = assayJavaHome
    val scriptDir = outputDir
    doLast {
        val script = scriptDir!!.resolve("oracle-assay")
        val pin = "\n# Pinned by oracle-assay/build.gradle.kts: the JDK these classes were compiled for.\n" +
            "if [ -x '${javaHome.get()}/bin/java' ]; then JAVA_HOME='${javaHome.get()}'; fi\n"
        val text = script.readText()
        val firstLineEnd = text.indexOf('\n')
        script.writeText(text.substring(0, firstLineEnd) + pin + text.substring(firstLineEnd))
    }
}

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    id("site.siredvin.vanilla")
    id("site.siredvin.publishing")
}

val modVersion: String by extra
val minecraftVersion: String by extra
val modBaseName: String by extra

baseShaking {
    projectPart.set("common")
    shake()
}

val is121 = sc.current.parsed >= "1.21"

vanillaShaking {
    accessWideners.add(file("src/main/resources/turtlematic-common.accesswidener").absolutePath)
    accessWideners.add(file("src/main/resources/turtlematic.accesswidener").absolutePath)
    shake()
}

val testMod = sourceSets.create("testMod") {
    compileClasspath += sourceSets.main.get().compileClasspath
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().runtimeClasspath
    runtimeClasspath += sourceSets.main.get().output
}

val testiariumTestModArtifacts = configurations.detachedConfiguration(
    dependencies.create("site.siredvin:testiarium-core-$minecraftVersion:${libs.versions.testiarium.get()}:test-mod@jar"),
    dependencies.create("site.siredvin:testiarium-core-$minecraftVersion:${libs.versions.testiarium.get()}:cct-test-mod@jar"),
).apply {
    isTransitive = false
}
dependencies {
    if (is121) implementation(libs121.bundles.kotlin)
    implementation(if (is121) libs121.bundles.cccommon else libs.bundles.cccommon)
    api(if (is121) libs121.bundles.apicommon else libs.bundles.apicommon)
    compileOnly(libs.mixin)
    add(testMod.implementationConfigurationName, if (is121) libs121.testiarium.core else libs.testiarium.core)
    add(testMod.implementationConfigurationName, files(testiariumTestModArtifacts))
}

tasks.named<ProcessResources>(testMod.processResourcesTaskName) {
    from(provider { zipTree(testiariumTestModArtifacts.files.single { !it.name.contains("cct-test-mod") }) }) {
        include("gameteststructures/empty.snbt")
    }
}

if (is121) {
    publishingShaking {
        shake()
    }
}

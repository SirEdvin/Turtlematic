import site.siredvin.peripheralium.gradle.mavenDependencies

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    id("site.siredvin.fabric")
    id("site.siredvin.publishing")
    id("site.siredvin.mod-publishing")
}

val modVersion: String by extra
val minecraftVersion: String by extra
val modBaseName: String by extra

val is121 = sc.current.parsed >= "1.21"
val commonProject = project(":core:$minecraftVersion")

baseShaking {
    projectPart.set("fabric")
    integrationRepositories.set(true)
    shake()
}

fabricShaking {
    commonProjectName.set("core:$minecraftVersion")
    accessWidener.set(commonProject.file("src/main/resources/turtlematic.accesswidener"))
    createRefmap.set(true)
    extraVersionMappings.set(
        mapOf(
            "computercraft" to "cc-tweaked",
            "peripheralium" to "peripheralium",
            "broccolium" to "broccolium",
            "tweakium" to "tweakium",
        ),
    )
    shake()
}

if (!is121) {
    // The 1.20 common code is bundled, not a separately published Maven module.
    val core = configurations.implementation.get().dependencies.withType<ProjectDependency>().single { it.path == commonProject.path }
    configurations.implementation.get().dependencies.remove(core)
    dependencies.add("compileOnly", core)
    dependencies.add("localRuntime", core)
}

val testMod = sourceSets.create("testMod") {
    compileClasspath += sourceSets.main.get().compileClasspath
    compileClasspath += sourceSets.main.get().output
    compileClasspath += commonProject.sourceSets["testMod"].output
    runtimeClasspath += sourceSets.main.get().runtimeClasspath
    runtimeClasspath += sourceSets.main.get().output
    runtimeClasspath += commonProject.sourceSets["testMod"].output
}

net.fabricmc.loom.configuration.RemapConfigurations.setupForSourceSet(project, testMod)

val testiariumMainArtifacts = configurations.detachedConfiguration(
    project.dependencies.create("site.siredvin:testiarium-core-$minecraftVersion:${libs.versions.testiarium.get()}"),
    project.dependencies.create("site.siredvin:testiarium-fabric-$minecraftVersion:${libs.versions.testiarium.get()}"),
).apply {
    isTransitive = false
}

val testiariumTestModArtifacts = configurations.detachedConfiguration(
    project.dependencies.create("site.siredvin:testiarium-core-$minecraftVersion:${libs.versions.testiarium.get()}:test-mod@jar"),
    project.dependencies.create("site.siredvin:testiarium-fabric-$minecraftVersion:${libs.versions.testiarium.get()}:test-mod@jar"),
    project.dependencies.create("site.siredvin:testiarium-core-$minecraftVersion:${libs.versions.testiarium.get()}:cct-test-mod@jar"),
).apply {
    isTransitive = false
}

val gameTestXmlReport = layout.buildDirectory.file("test-results/turtlematic-gametest.xml")
val gameTestHtmlReport = layout.buildDirectory.file("test-results/turtlematic-gametest.html")
val clientGameTestXmlReport = layout.buildDirectory.file("test-results/turtlematic-client-gametest.xml")
val clientGameTestHtmlReport = layout.buildDirectory.file("test-results/turtlematic-client-gametest.html")
val clientScreenshots = layout.buildDirectory.dir("screenshots/turtlematic-client")

loom {
    mods {
        register("turtlematic-testmod") {
            sourceSet(testMod)
        }
    }
    runs {
        named("data") {
            // Staging prevents generated models from shadowing the shared assets.
            jvmArguments.set(jvmArguments.get().filterNot { it.startsWith("-Dfabric-api.datagen.output-dir=") })
            systemProperties.put("fabric-api.datagen.output-dir", layout.buildDirectory.dir("datagen").get().asFile.absolutePath)
        }
        create("turtlematicGameTest") {
            server()
            source(testMod)
            property("fabric-api.gametest", "true")
            property("fabric.debug.loadLate", "testiarium_testmod,testiarium_cct_testmod")
            property("testiarium.tags", if (providers.environmentVariable("CI").isPresent) "turtlematic" else "turtlematic,local")
            property("testiarium.structures", commonProject.layout.buildDirectory.dir("resources/testMod/gameteststructures").get().asFile.absolutePath)
            property("testiarium.cct-fixtures", commonProject.layout.buildDirectory.dir("resources/testMod/computer").get().asFile.absolutePath)
            property("testiarium.gametest-report", gameTestXmlReport.get().asFile.absolutePath)
            vmArg("-ea")
            programArg("--nogui")
            runDir("run/turtlematic-gametest")
        }
        create("turtlematicClientGameTest") {
            client()
            source(testMod)
            property("fabric-api.gametest", "true")
            property("fabric.debug.loadLate", "testiarium_testmod,testiarium_cct_testmod")
            property("testiarium.client", "true")
            property("testiarium.tags", "turtlematic-client")
            property("testiarium.structures", commonProject.layout.buildDirectory.dir("resources/testMod/gameteststructures").get().asFile.absolutePath)
            property("testiarium.cct-fixtures", commonProject.layout.buildDirectory.dir("resources/testMod/computer").get().asFile.absolutePath)
            property("testiarium.gametest-report", clientGameTestXmlReport.get().asFile.absolutePath)
            property("testiarium.screenshots", clientScreenshots.get().asFile.absolutePath)
            vmArg("-ea")
            runDir("run/turtlematic-client-gametest")
        }
    }
}

tasks.named<JavaExec>("runTurtlematicGameTest") {
    doFirst {
        delete(gameTestXmlReport, gameTestHtmlReport)
    }
    doLast {
        listOf(gameTestXmlReport.get().asFile, gameTestHtmlReport.get().asFile).forEach { report ->
            check(report.isFile && report.length() > 0) {
                "GameTest server did not produce report ${report.absolutePath}"
            }
        }
    }
}

tasks.named<JavaExec>("runTurtlematicClientGameTest") {
    doFirst {
        delete(clientGameTestXmlReport, clientGameTestHtmlReport, clientScreenshots)
        // Minecraft creates only the final screenshots/ directory.
        clientScreenshots.get().asFile.mkdirs()
    }
    doLast {
        val screenshots = clientScreenshots.get().dir("screenshots")
        listOf(
            clientGameTestXmlReport.get().asFile,
            clientGameTestHtmlReport.get().asFile,
            screenshots.file("chatter-turtle.png").asFile,
            screenshots.file("mimic-turtle.png").asFile,
        ).forEach { report ->
            check(report.isFile && report.length() > 0) {
                "Client GameTest did not produce report ${report.absolutePath}"
            }
        }
    }
}

repositories {
    // location of the maven that hosts JEI files since January 2023
    maven {
        name = "Jared's maven"
        url = uri("https://maven.blamejared.com/")
        content {
            includeGroup("mezz.jei")
        }
    }
    maven {
        name = "ModMenu maven"
        url = uri("https://maven.terraformersmc.com/releases")
        content {
            includeGroup("com.terraformersmc")
        }
    }
}

dependencies {
    if (is121) implementation(libs121.bundles.kotlin)

    modApi(if (is121) libs121.bundles.externalMods.fabric.integrations.api else libs.bundles.externalMods.fabric.integrations.api) {
        exclude("net.fabricmc.fabric-api")
    }

    modImplementation(if (is121) libs121.bundles.fabric.core else libs.bundles.fabric.core)
    if (!is121) modImplementation(libs.bundles.fabric)
    modImplementation(if (is121) libs121.bundles.fabric.cc else libs.bundles.fabric.cc) {
        exclude("net.fabricmc.fabric-api")
        exclude("net.fabricmc", "fabric-loader")
        exclude("mezz.jei")
    }
    modImplementation(if (is121) libs121.bundles.fabric.include else libs.bundles.fabric.include) {
        if (is121) {
            isTransitive = false
        } else {
            exclude("net.fabricmc.fabric-api")
            exclude("net.fabricmc", "fabric-loader")
            exclude("mezz.jei")
        }
    }
    include(if (is121) libs121.bundles.fabric.include else libs.bundles.fabric.include)

    modRuntimeOnly(if (is121) libs121.bundles.externalMods.fabric.runtime else libs.bundles.externalMods.fabric.runtime) {
        exclude("net.fabricmc.fabric-api")
        exclude("net.fabricmc", "fabric-loader")
    }

    (if (is121) libs121.bundles.externalMods.fabric.integrations.full else libs.bundles.externalMods.fabric.integrations.full).get().map { modCompileOnly(it) }
    (if (is121) libs121.bundles.externalMods.fabric.integrations.active else libs.bundles.externalMods.fabric.integrations.active).get().map { modRuntimeOnly(it) }
    (if (is121) libs121.bundles.externalMods.fabric.integrations.activedep else libs.bundles.externalMods.fabric.integrations.activedep).get().map { modRuntimeOnly(it) }

    if (is121) add("modTestModImplementation", libs121.bundles.kotlin)
    add("modTestModImplementation", if (is121) libs121.bundles.fabric.core else libs.bundles.fabric.core)
    add("modTestModImplementation", files(testiariumMainArtifacts))
    add("modTestModImplementation", files(testiariumTestModArtifacts))
}

publishingShaking {
    shake()
    if (is121) {
        project.publishing {
            publications {
                named<MavenPublication>("maven") {
                    mavenDependencies {
                        exclude(project.dependencies.create("site.siredvin:"))
                    }
                }
            }
        }
    }
}

modPublishing {
    output.set(tasks.remapJar)
    requiredDependencies.set(
        listOf(
            "cc-tweaked",
            "fabric-language-kotlin",
        ),
    )
    requiredDependenciesCurseforge.add("forge-config-api-port")
    requiredDependenciesModrinth.add("forge-config-api-port")
    shake()
}

modrinth { loaders.set(listOf("fabric")) }

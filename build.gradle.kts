import com.diffplug.gradle.spotless.SpotlessExtension

plugins {
    java
    alias(libs.plugins.loom) apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.142" apply false
    id("site.siredvin.root") version "0.9.4"
    id("site.siredvin.release") version "0.9.4"
    id("site.siredvin.linting") version "0.9.4"
}

val minecraftVersions = providers.gradleProperty("maintainedMinecraftVersions").get().split(',')
tasks.register("gameTest") {
    group = "verification"
    description = "Runs server GameTests on Fabric, Forge and NeoForge for both Minecraft versions."
    dependsOn(minecraftVersions.flatMap { listOf(":forge:$it:runGameTestServer", ":fabric:$it:runTurtlematicGameTest") })
}

tasks.named("build") {
    dependsOn(":typed-peripheral-turtlematic:build")
    dependsOn(minecraftVersions.flatMap { v -> listOf("core", "fabric", "forge").map { ":$it:$v:build" } })
}

subprojectShaking {
    withKotlin.set(true)
    kotlinVersion.set("2.0.0")
}
val config = subprojectShaking
val setupSubproject = subprojectShaking::setupSubproject
val projectGroup: String by project
subprojects {
    if (projectDir.parentFile.name == "versions") {
        val minecraftVersion = name
        extra["minecraftVersion"] = minecraftVersion
        if (name == "1.20.1") extra["modVersion"] = property("modVersion120")
        config.javaVersion.set(if (name == "1.20.1") JavaVersion.VERSION_17 else JavaVersion.VERSION_21)
        setupSubproject(this)
        if (path.startsWith(":core:")) pluginManager.apply("net.fabricmc.fabric-loom-companion")
        // Every leaf has the same name; Gradle module identities must still be unique.
        group = "$projectGroup.${path.split(':')[1]}"
        // Spotless cannot format files outside the node, or rewrite generated sources.
        extensions.configure<SpotlessExtension> {
            java { target("src/**/*.java") }
            kotlin { target("src/**/*.kt") }
        }
        pluginManager.withPlugin("java") {
            tasks.withType<Jar>().configureEach {
                exclude("**/.cache/**")
                dependsOn("stonecutterGenerate")
            }
            tasks.withType<ProcessResources>().configureEach { dependsOn("stonecutterGenerate") }
            val resources = extensions.getByType<SourceSetContainer>().named("main").get().resources
            gradle.projectsEvaluated {
                // Keep generated assets shared, but select only this node's data pack.
                resources.setSrcDirs(
                    resources.srcDirs.filterNot { it.parentFile.name == "generated" } +
                        listOf(file("src/generated/resources"), project.parent!!.file("src/generated/resources")),
                )
            }
        }
        if (path.startsWith(":fabric:") || path.startsWith(":forge:")) {
            evaluationDependsOn(":core:$minecraftVersion")
            afterEvaluate {
                tasks.named("processResources") { dependsOn(":core:$minecraftVersion:stonecutterGenerate") }
                tasks.withType<Jar>().configureEach { dependsOn(":core:$minecraftVersion:stonecutterGenerate") }
                tasks.named<Jar>("sourcesJar") {
                    from(project(":core:$minecraftVersion").extensions.getByType<SourceSetContainer>().named("main").map { it.allSource })
                    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
                }
            }
        }
        pluginManager.withPlugin("maven-publish") {
            extensions.configure<PublishingExtension> {
                publications.withType<MavenPublication>().configureEach { groupId = projectGroup }
            }
        }
    }
}

githubShaking {
    modBranch.set("multiversion")
    useFabric.set(false)
    useForge.set(false)
    shake()
}

extensions.configure<com.github.breadmoirai.githubreleaseplugin.GithubReleaseExtension> {
    val modVersion = providers.gradleProperty("modVersion")
    tagName.set(modVersion.map { "v$it" })
    releaseName.set(modVersion.map { "Turtlematic $it (1.20.1 / 1.21.1)" })
    overwrite.set(false)
    allowUploadToExisting.set(false)
    gradle.projectsEvaluated {
        for (version in minecraftVersions) {
            releaseAssets.from(project(":fabric:$version").tasks.named("remapJar"))
            releaseAssets.from(project(":forge:$version").tasks.named(if (version == "1.20.1") "reobfJar" else "jar"))
        }
    }
}

repositories { mavenCentral() }

spotless {
    java { target("projects/*/src/**/*.java") }
    kotlin {
        target("projects/*/src/**/*.kt")
        // ktlint inserts a space that turns Stonecutter conditions into ordinary comments.
        replace("Stonecutter directives", "// ?", "//?")
        // A standalone closing delimiter becomes a blank line on every switch.
        replaceRegex("Close inactive branches inline", "\\n[ \\t]*\\*/(?=\\n[ \\t]*//\\?})", "*/")
    }
    kotlinGradle {
        target("*.gradle.kts", "gradle/*.gradle.kts", "projects/core/*.gradle.kts", "projects/fabric/*.gradle.kts", "projects/forge/*.gradle.kts")
    }
}

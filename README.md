# Turtlematic
[![Download Turtlematic on CurseForge](https://img.shields.io/static/v1?label=Download&message=Curseforge&color=E04E14&logoColor=E04E14&logo=CurseForge)][CurseForge]
[![Download Turtlematic on Modrinth](https://img.shields.io/static/v1?label=Download&color=00AF5C&logoColor=00AF5C&logo=Modrinth&message=Modrinth)][Modrinth]

This mod provide a lot of integrations and extension for minecraft and other mods! You can find list of available integrations and another features in [documentation](https://docs.siredvin.site/Turtlematic/)

[curseforge]: https://www.curseforge.com/minecraft/mc-mods/turtlematic "Download Turtlematic from CurseForge"
[modrinth]: https://modrinth.com/mod/turtlematic "Download Turtlematic from Modrinth"

## Building and testing

Use Java 25 to launch the Gradle wrapper, with Java 17 and 21 installed as game toolchains.
Minecraft 1.20.1 uses Fabric and Forge; 1.21.1 uses Fabric and NeoForge. `forge` is the Gradle project name for both native loaders.

```sh
./gradlew build --no-daemon
xvfb-run -a ./gradlew gameTest runTurtlematicClientGameTest --no-daemon
```

`build` includes the shared TypeScript package once. `gameTest` runs all four server suites (including the local chunk-vial detach fixture outside CI); the two client suites run on Fabric. Start with fresh test worlds. Reports are in `projects/<loader>/versions/<mc>/build/test-results/`. Select a single run with e.g. `:forge:1.21.1:runGameTestServer` or `:fabric:1.20.1:runTurtlematicGameTest`.

Edit shared code in `projects/{core,fabric,forge}/src` and keep incompatible adapters, data packs and loader descriptors in each project's `versions/<mc>/src`. Switch all three Stonecutter trees together, then build in a **separate** invocation. Reset to 1.20.1 before committing:

```sh
./gradlew 'Set active project to 1.21.1' --no-daemon
./gradlew :spotlessApply --no-daemon  # normalize switched comment delimiters
./gradlew build --no-daemon
./gradlew 'Reset active project' --no-daemon
./gradlew :spotlessApply --no-daemon
./gradlew build --no-daemon
```

`runData` stages each node's output under `build/datagen`. Review `assets/` against the loader's shared `src/generated/resources` and `data/` against the node's `src/generated/resources` before copying changes. Keep `.cache` out of Git.

Production archives come from `remapJar` on Fabric, `reobfJar` on Forge and `jar` on NeoForge, under the respective node's `build/libs`. Do not distribute `devlibs` or test outputs.

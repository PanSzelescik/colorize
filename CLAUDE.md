# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
# Build all active modules
./gradlew build

# Build specific module
./gradlew :common:build
./gradlew :fabric:build
./gradlew :neoforged:build
./gradlew :forge:build

# Run Minecraft client with mod
./gradlew :fabric:runClient
./gradlew :neoforged:runClient
./gradlew :forge:runClient

# Clean build
./gradlew clean build
```

No tests exist in this project.

## Architecture

**Colorize** is a Minecraft mod that lets players right-click blocks with dyes to recolor them. It targets Minecraft 26.1 (first unobfuscated MC version) with Java 25 and Gradle 9.4.

### Module Structure

- **`common/`** — Platform-agnostic mod logic. Compiles against vanilla MC + Fabric Loader (for mixin support only). Must never import loader-specific APIs.
- **`fabric/`** — Fabric entrypoint. Registers `UseBlockCallback` and wires up the handler. Working.
- **`neoforged/`** — NeoForge entrypoint. Uses `net.neoforged.moddev` 2.0.141. Working.
- **`forge/`** — Forge entrypoint. Uses `net.minecraftforge.gradle` 7.x. Working.

### Key Abstractions

**`ColorizeEventHandler`** (`common/api/`) — Abstract base class instantiated per loader (e.g., `ColorizeFabricHandler`). Builds a `Reference2ObjectOpenHashMap<Block, BaseBlockHandler>` index at startup, so a right-click does one lookup by clicked block. Resolves the held item's dye color (`DataComponents.DYE`, then `c:dyes/<color>` tags). Rejects spectators/adventure (`player.mayBuild()`).

**`ColorizeHandlers`** (`common/handler/`) — Declarative list of all block/entity handlers. Add new colorable blocks here; config keys must match `ColorizeConfig.formatPath()` of the names in `ColorizeConfig`.

**`BaseBlockHandler`** (`common/api/`) — Handles one category of colorable blocks. Holds a `BlockMappings` (all member blocks + `DyeColor → Block` and `Item → Block` fastutil reference maps). Subclasses only for special replacement logic: `BlockEntityHandler` (copies block entity components — banners, shulker boxes) and `BedBlockHandler` (both halves).

**`ColorizeConfig`** (`common/api/`) — JSON config loaded from the platform config dir. Controls per-handler enable/disable, sneaking requirement, and item consumption.

### Important Notes

- **MC 26.1 is unobfuscated** — no Yarn mappings, all class/method names are official Mojang names. `DyeItem.getDyeColor()` (Yarn) → `stack.get(DataComponents.DYE)` (Mojang).
- Fabric uses `net.fabricmc.fabric-loom` 1.15.5. NeoForge uses `net.neoforged.moddev` 2.0.141. Forge uses `net.minecraftforge.gradle` `[7.0.17,8)`. Common module classes are bundled into each platform jar via `jar { from project(":common").sourceSets.main.output }` — no shadow plugin needed.
- **ForgeGradle 7 quirk** — ForgeGradle 7 runs `minecraft-mavenizer` during configuration to generate a local repo at `.gradle/mavenizer/repo`. This repo must be declared manually in `forge/build.gradle` repositories — ForgeGradle does NOT add it automatically. Also requires `https://libraries.minecraft.net/` and `mavenCentral()` for Mojang/Forge transitive deps.
- **JEI integration is disabled** — no JEI release for 26.1 yet. Source files excluded via `sourceSets.main.java.exclude "**/jei/**"` in `common/build.gradle`. Re-enable when JEI publishes for 26.1.
- `loom.platform` properties (Forge/NeoForge submodule gradle.properties) are gone — that was an architectury-loom concept, not used with native per-loader plugins.

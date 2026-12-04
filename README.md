# Applied Automata (NeoForge 1.21.1)

An Applied Energistics 2 addon: a Drone Station that builds Litematica schematics with flying drones, taking the materials from your ME network.

This is the **Minecraft 1.21.1 / NeoForge** version, on the `1.21.1` branch. The Forge 1.20.1 version is on the [`1.20.1` branch](../../tree/1.20.1).

## Features

- **Drone Station:** connect it to an ME network, load a `.litematic` schematic from your `schematics` folder, preview it as a hologram and press Build. Drones fly out and place every block.
- **Materials from ME storage:** blocks are pulled from the network as they are needed. Missing items are auto-crafted when the network has patterns, and the build waits for anything it can't get.
- **Materials tab:** shows what the build needs, what's in stock, being crafted or missing, with a Skip button to build without a material.
- **Blocks in the way:** don't build, build around them, or clear them. Cleared blocks (and container contents) go into ME storage.
- **Architect's Wand:** sneak-click a station to link it, click two blocks to move the schematic, click the air to rotate it.
- **Pause and resume:** builds survive chunk unloads and server restarts and continue where they stopped.
- **Security:** stations belong to whoever placed them. Private or Shared access; drones act as their owner, so claim mods apply. Operators can use OP override to build from nothing.

## Requirements

- Minecraft 1.21.1 with NeoForge 21.1
- Requires: [Applied Energistics 2](https://modrinth.com/mod/ae2) 19.2+ (and its GuideME dependency), [Patchouli](https://modrinth.com/mod/patchouli) (for the in-game guide book)

## Building

You need Java 21 or newer. Gradle downloads a matching JDK automatically if none is installed.

```sh
./gradlew build
```

The mod jar is written to `build/libs/`. `./gradlew runClient` starts a development client with the mod.

`./gradlew runGameTestServer` runs the automated tests (ME builds, auto-crafting, obstacle modes, access rules and more).

## License

[MIT](LICENSE) © 2026 Travelboy22

## Guide book

Craft a Book together with any item from this mod to get the *Drone Station Manual*, a Patchouli guide. The mod item stays in the crafting grid. Change the recipe with the item tag `appliedautomata:guide_catalysts`.

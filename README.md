# Applied Automata (NeoForge 1.21.1)

An Applied Energistics 2 add-on. The **Drone Station** builds Litematica schematics for you: connect it to an ME network, pick a `.litematic` file, line it up with a hologram, and a swarm of drones flies out and places every block, taking the materials straight from ME storage and auto-crafting what is missing.

This is the **NeoForge 1.21.1** version, on the `1.21.1` branch. The Forge 1.20.1 version is on the [`1.20.1` branch](../../tree/1.20.1).

## Contents

- [Features](#features)
- [Blocks and items](#blocks-and-items)
- [How to use it](#how-to-use-it)
- [For modpack makers](#for-modpack-makers)
- [Requirements and compatibility](#requirements-and-compatibility)
- [Building from source](#building-from-source)
- [Branches](#branches)
- [License and credit](#license-and-credit)

## Features

- **Builds any Litematica schematic** up to 256 blocks per side and 8 million blocks in volume (servers can set lower limits). Litematica itself is not needed to build, only to make schematics.
- **Materials from ME storage.** Blocks are pulled from the network as the drones need them. Liquids (source blocks) and waterlogging take fluid from the network. Slabs, candles, sea pickles and the like cost the right number of items.
- **Auto-crafting.** Missing materials are ordered from the network's patterns ahead of time, soonest-needed first. The build waits for anything it can't get.
- **Materials tab** with what the build needs, what is in stock, being crafted or missing, and a **Skip** button to build without a material.
- **Blocks in the way:** *Don't build*, *Build around them*, or *Clear them* (drones break them first; drops and container contents go into ME storage).
- **Hologram preview** of every block in its real shape and rotation, seen by everyone nearby. Large builds get a simpler outline.
- **Architect's Wand** to move and rotate the build from out in the world.
- **Pause and resume.** Builds survive chunk unloads and server restarts and carry on where they stopped. While building, the station keeps the build area loaded.
- **Multiplayer safe.** Stations belong to whoever placed them (Private or Shared access). Drones act as the player who started the build, so claim mods and spawn protection apply. Every request from a client is checked on the server.
- **OP override** for operators and creative players: build from nothing, no network or items.
- **Guide book:** the *Drone Station Manual* (Patchouli).

## Blocks and items

| Thing | What it does | How to get it |
|---|---|---|
| Drone Station | The machine. Holds the schematic, sends the drones, talks to the ME network (one channel). | Crafting: deepslate around an ME Energy Cell (top), Formation Core, ME Controller and Annihilation Core (middle row). |
| Architect's Wand | Moves and rotates a station's schematic. | Crafting: two diamonds, a Fluix Block and two sticks, diagonal like a staff. |
| Drone Station Manual | The in-game guide. | Shapeless: a Book plus any item in `#appliedautomata:guide_catalysts` (Drone Station or Architect's Wand). The catalyst stays in the grid. |

The recipes are normal JSON recipes in `data/appliedautomata/recipe/` (`dronestationrecip`, `archwandrecip`, `guide_book`), so they can be changed or replaced with a datapack, CraftTweaker or KubeJS.

Advancements (`appliedautomata:guide/*`): *Applied Automata* (get a Drone Station), *Ground Control* (place one, unlocks most of the manual), *Measure Twice* (get a wand).

## How to use it

1. **Place a Drone Station** and connect it to your ME network with a cable. It needs a channel and power (1 AE/t idle plus 1 AE/t per drone in the air, by default).
2. **Put `.litematic` files** in your game's `schematics` folder. Right-click the station, open the *Schematics* tab and click one. The file is sent to the server in pieces, so up to 2 MB works on any server.
3. **Preview** it. Everyone nearby sees the hologram. Line it up with the **Architect's Wand**: sneak + right-click the station to link the wand, right-click a block (anchor) and then another block to move the build by that distance, right-click the air to rotate it 90 degrees, sneak + right-click a block to clear the anchor.
4. Choose what happens to **blocks in the way**, then press **Build with Drones**. The station surveys the area first, then clears (if asked) top-down and builds bottom-up. The floating text shows progress, time left and anything holding it up.
5. **Stop Build** returns everything in flight to the network. If the build is interrupted it pauses; **Resume Build** carries on, **Cancel Build** drops it.

Drones never break or build over bedrock (and other unbreakable blocks), ME network blocks or anything tagged `appliedautomata:drone_proof`. Schematics never place command blocks, structure blocks, barriers, unbreakable blocks or anything tagged `appliedautomata:not_buildable`.

## For modpack makers

Everything below can be changed without touching the code.

### Server config

`config/appliedautomata-server.toml` in the game or server folder (NeoForge 1.21.1 keeps server configs there; a copy in `<world>/serverconfig/` overrides it for that one world). It is synced to clients, so the screen and hologram always agree with the server. Most values apply as soon as the file is saved.

| Section | Option | Default | Range | What it does |
|---|---|---|---|---|
| `drones` | `launchInterval` | 2 | 1 to 1200 | Ticks between drone launches. Lower is faster. |
| `drones` | `dronesPerLaunch` | 1 | 1 to 64 | Drones sent out at each launch. |
| `drones` | `maxDronesInFlight` | 0 | 0 to 100000 | Most drones one station has in the air at once. 0 means no limit. |
| `drones` | `droneSpeed` | 0.8 | 0.05 to 16.0 | Blocks per tick. A drone needs distance / speed ticks to land. |
| `drones` | `droneSyncRadius` | 160 | 16 to 512 | Players this close see the drones fly (visual only). |
| `power` | `idlePower` | 1.0 | 0 to 1000 | AE/t a connected station always uses (applies to stations loaded after a change). |
| `power` | `powerPerDrone` | 1.0 | 0 to 100000 | AE/t per drone in the air. If the network can't pay, the station waits. |
| `crafting` | `autoCraft` | true | | Request crafting jobs for missing materials. Off: only wait for items. |
| `crafting` | `maxCraftJobs` | 4 | 1 to 64 | Crafting jobs (running and being planned) per station at once. |
| `crafting` | `maxNewCalculationsPerPass` | 2 | 1 to 64 | New jobs planned per pass (once a second). |
| `crafting` | `maxCraftBatch` | 1024 | 1 to 1000000 | Largest amount of one item in a single job. |
| `crafting` | `craftRetryTicks` | 200 | 20 to 12000 | Wait after a job couldn't be planned or started. |
| `building` | `allowClearMode` | true | | Allow "Blocks in the way: Clear them". |
| `building` | `clearedBlocksDrop` | true | | Cleared blocks drop their items into ME storage (also needs `doTileDrops`). Off: they are deleted. Container contents always go to storage. |
| `building` | `allowOpOverride` | true | | Allow the OP override button. |
| `building` | `physicsUpdatesPerTick` | 500 | 1 to 100000 | Placed blocks given their neighbour update per tick at the end of a build. |
| `building` | `surveyCellsPerTick` | 65536 | 256 to 8388608 | Schematic cells checked per tick while surveying. |
| `building` | `surveyLookupsPerTick` | 32768 | 256 to 8388608 | World blocks read per tick while surveying. Lower it if big builds cause a lag spike. |
| `schematics` | `maxFileSizeKB` | 2048 | 1 to 2048 | Largest `.litematic` file a player may load. |
| `schematics` | `maxSize` | 256 | 1 to 256 | Largest size along any axis. |
| `schematics` | `maxVolume` | 8388608 | 1 to 8388608 | Largest volume (x * y * z, air included). |
| `schematics` | `uploadCooldownTicks` | 20 | 0 to 1200 | Shortest wait between two loads on one station (big files wait longer). |
| `range` | `maxOffsetHorizontal` | 64 | 0 to 256 | How far a schematic may be moved sideways from its station, per axis. |
| `range` | `maxOffsetVertical` | 64 | 0 to 256 | How far it may be moved up or down. |
| `range` | `maxInteractDistance` | 64 | 8 to 512 | Most blocks between a player and a station for using its screen. |
| `range` | `maxWandDistance` | 128 | 8 to 1024 | Most blocks between a wand user and its station. |
| `chunk_loading` | `keepBuildAreaLoaded` | true | | Keep the station's chunk and the build area loaded while building. Off: walking away pauses the build. |
| `chunk_loading` | `chunkLoadsPerTick` | 4 | 1 to 256 | Unloaded chunks loaded per tick when a build starts. |
| `chunk_loading` | `chunkWaitTicks` | 200 | 20 to 12000 | How long to wait for a kept-loaded chunk before pausing. |

The schematic limits can only be lowered: the defaults are the most the network code is built for. Lowering them also affects schematics already loaded in stations (they show as unreadable until a smaller one is loaded).

### Client config

`config/appliedautomata-client.toml`, per player, visuals only.

| Option | Default | Range | What it does |
|---|---|---|---|
| `visuals.showDrones` | true | | Draw the flying drones and their cargo. |
| `visuals.maxVisibleDrones` | 1024 | 16 to 16384 | Most drones drawn per station; the oldest are dropped first. |
| `visuals.showStatusText` | true | | Show the floating status text in front of a station. |
| `visuals.statusTextRange` | 32 | 4 to 256 | Distance within which the status text is drawn. |
| `visuals.hologramMaxLines` | 250000 | 10000 to 2000000 | Line budget for the hologram; bigger builds get a simpler outline. |

### Tags

| Tag | Type | Default | What it does |
|---|---|---|---|
| `appliedautomata:not_buildable` | block | `minecraft:spawner`, `minecraft:trial_spawner`, `appliedautomata:drone_station` | Blocks a schematic may never place; they are left out of the build. Command blocks, structure blocks, barriers and unbreakable blocks are always left out as well. |
| `appliedautomata:drone_proof` | block | empty | Blocks drones never break or build over, treated like bedrock. Their spots are skipped. |
| `appliedautomata:guide_catalysts` | item | Drone Station, Architect's Wand | Items that craft the manual together with a Book (and stay in the grid). |

Files: `data/appliedautomata/tags/block/not_buildable.json`, `data/appliedautomata/tags/block/drone_proof.json`, `data/appliedautomata/tags/item/guide_catalysts.json`. Add to them from a datapack with `"replace": false`.

### Data files

- Recipes: `data/appliedautomata/recipe/dronestationrecip.json`, `archwandrecip.json` (shaped crafting) and `guide_book.json` (type `appliedautomata:guide_book`, a special recipe with no fields: a Book plus one catalyst). Remove or override them like any recipe.
- Loot table: the station drops itself (`loot_table` for `appliedautomata:drone_station`).
- Advancements: `appliedautomata:guide/root`, `guide/place_station`, `guide/wand`. The manual unlocks most entries with `guide/place_station`.
- Guide book: `assets/appliedautomata/patchouli_books/drone_station_manual/` (resource pack) and `data/appliedautomata/patchouli_books/drone_station_manual/book.json`.

### KubeJS

Optional: install KubeJS 2101.x and these work. Without KubeJS nothing of this is loaded and the mod works the same.

**Events** (server scripts, group `AppliedAutomataEvents`). Every event has `event.level`, `event.station` (the block entity), `event.stationPos`, `event.player` (the builder if online, else null), `event.playerId` (UUID string) and `event.schematicName`.

| Event | Cancellable | Extra fields | When |
|---|---|---|---|
| `buildStarted` | yes: refuses the build | `resuming`, `opOverride`, `obstacleMode` (`STOP`, `BUILD_AROUND`, `CLEAR`), `setCancelMessage(text)` | A player pressed Build or Resume Build, before the survey. |
| `buildFinished` | no | `outcome` (`COMPLETED`, `HALTED`, `CANCELLED`, `ERROR`), `completed`, `message`, `blocksTotal`, `skippedMaterials`, `skippedObstructed`, `skippedProtected`, `skippedByEvents` | A build ended, once per build. |
| `buildBlocked` | no | `reason` (`PAUSED`, `HALTED`, `OBSTRUCTED`), `message` | A build paused, stopped at a refused block, or refused to start because of blocks in the way. |
| `blockPlaced` | yes: leaves that block out | `pos`, `state`, `blockId` | A drone is about to place a block. |
| `blockCleared` | yes: keeps that block | `pos`, `state`, `blockId` | A drone is about to break a block. |

A cancelled block refunds its materials and is counted in `skippedByEvents`; the player is told how many blocks "the server's rules" skipped.

**Binding** `AppliedAutomata`: `getStation(level, pos)` (the station or null), `isBuilding(station)`, `isPaused(station)`, `getSchematicName(station)`, `getProgress(station)` (0 to 1), `getOwnerName(station)`, `getStatus(station)` (`OK`, `NO_NETWORK`, `NO_POWER`, `NO_CHANNEL`, `LOW_POWER`, `WAITING_ITEMS`, `CRAFTING`, `NO_CRAFTING_CPU`, `CANT_CRAFT`), `stopBuild(station)` (like the Stop Build button).

**Recipe schema** `appliedautomata:guide_book`: `event.recipes.appliedautomata.guide_book()` makes the special guide book recipe (it has no fields; what it accepts is the `guide_catalysts` tag). The schema is a data file, `data/appliedautomata/kubejs/recipe_schema/guide_book.json` (parent `minecraft:special`).

Example (`kubejs/server_scripts/applied_automata.js`):

```js
// No building in the Nether, and no OP override at all.
AppliedAutomataEvents.buildStarted(event => {
  if (String(event.level.dimension) == 'minecraft:the_nether') {
    event.setCancelMessage('Drones refuse to fly in the Nether.')
    event.cancel()
  }
  if (event.opOverride) event.cancel()
})

// Drones may not place TNT, and may not clear diamond ore.
AppliedAutomataEvents.blockPlaced(event => {
  if (event.blockId == 'minecraft:tnt') event.cancel()
})
AppliedAutomataEvents.blockCleared(event => {
  if (event.blockId == 'minecraft:diamond_ore') event.cancel()
})

// Reward finished builds.
AppliedAutomataEvents.buildFinished(event => {
  if (event.completed && event.player && event.blocksTotal >= 1000) {
    event.player.give('minecraft:diamond')
    event.player.tell(`Finished ${event.schematicName}: ${event.blocksTotal} blocks.`)
  }
})

// Tell the builder why a build paused.
AppliedAutomataEvents.buildBlocked(event => {
  if (event.reason == 'PAUSED' && event.player) event.player.tell(`Build paused: ${event.message}`)
})

// Recipes: replace the station recipe, and add a second way to get the manual.
ServerEvents.recipes(event => {
  event.remove({ id: 'appliedautomata:dronestationrecip' })
  event.shaped('appliedautomata:drone_station', ['DCD', 'FMA', 'DDD'], {
    D: 'minecraft:deepslate', C: 'ae2:energy_cell', F: 'ae2:formation_core',
    M: 'ae2:controller', A: 'ae2:annihilation_core'
  })
  event.recipes.appliedautomata.guide_book().id('kubejs:drone_manual')
})
```

### Java API

Other mods can listen to the same events on `NeoForge.EVENT_BUS`: `DroneStationEvent.BuildStarted`, `BuildFinished`, `BuildBlocked`, `BlockPlaced` and `BlockCleared` in `net.mcreator.appliedautomata.api.event`. The cancellable ones implement `ICancellableEvent`.

```java
NeoForge.EVENT_BUS.addListener(DroneStationEvent.BlockPlaced.class, event -> {
    if (event.getState().is(Blocks.TNT)) event.setCanceled(true);
});
```

## Requirements and compatibility

- Minecraft 1.21.1 with NeoForge 21.1
- [Applied Energistics 2](https://modrinth.com/mod/ae2) 19.2+ (with its GuideME dependency)
- [Patchouli](https://modrinth.com/mod/patchouli) 1.21.1-90+ for the guide book (required)
- Optional: [KubeJS](https://modrinth.com/mod/kubejs) 2101.x for the script events and recipe schema
- Works on dedicated servers. Players need the mod on their client too.
- Claim and protection mods (FTB Chunks, Open Parties and Claims and others) are respected: drones place and break as the player who started the build, firing the same events.
- Blocks from other mods are built like vanilla ones as long as they have an item form.

## Building from source

You need Java 21 or newer; Gradle downloads a matching JDK if none is installed.

```sh
./gradlew build                          # the mod jar ends up in build/libs/
./gradlew runClient                      # a development client with the mod
./gradlew runGameTestServer              # the automated tests (ME builds, crafting, obstacles, access, events)
./gradlew runGameTestServer -PwithKubeJS # the same with KubeJS loaded, plus the KubeJS script tests
```

The KubeJS test script lives in `src/gametest/kubejs/` and is copied into `run/kubejs/` for that run. Without `-PwithKubeJS` the runs have no KubeJS at all, which checks that the mod works without it.

Source layout: `block/entity/DroneStationBlockEntity` runs builds, `ae2/StationLogistics` talks to the ME network, `security/` holds every limit and permission check, `network/` the packets and schematic transfers, `client/` the screen and renderer, `config/` the configs, `api/event/` the events and `compat/kubejs/` the optional KubeJS plugin.

## Branches

- `1.21.1`: NeoForge 1.21.1 (KubeJS 2101)
- `1.20.1`: Forge 1.20.1 (KubeJS 2001)

Both branches have the same features and are released with the same version number.

## License and credit

[MIT](LICENSE). Made by Travelboy22.

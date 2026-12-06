# Applied Automata 1.1.0

This is a near-complete rewrite of 1.0.1. Most systems were rebuilt for multiplayer safety, performance and reliability. If you are updating an existing world, finish or cancel any build in progress before you update.

## New: Drone Station Manual

- Added the *Drone Station Manual*, an in-game guide book made with Patchouli. Craft a Book with a Drone Station or an Architect's Wand to get it; that item stays in the crafting grid, like the milk bucket when making a cake.
- The recipe is a custom shapeless recipe (`appliedautomata:guide_book`) that accepts any item in the tag `appliedautomata:guide_catalysts`. Edit the tag or remove `data/appliedautomata/recipe/guide_book.json` (`recipes` on 1.20.1) to change it.
- A small advancement tab tracks the first steps with the mod, and the book's later chapters unlock from those advancements.
- **Patchouli is now a required dependency.** It is not bundled; the CurseForge app installs it automatically.

## New: modpack configuration

Almost every number in the mod is now a setting. Gameplay settings are in the server config `<world>/serverconfig/appliedautomata-server.toml` (put a copy in `defaultconfigs/` for new worlds). It is synced to clients, so the screen, wand and hologram always agree with the server, and most values apply as soon as the file is saved. Every option has a comment with its default and range.

- `drones`: `launchInterval` (ticks between launches, default 2), `dronesPerLaunch` (drones sent per launch, default 1), `maxDronesInFlight` (per station, 0 = no limit), `droneSpeed` (blocks per tick, default 0.8), `droneSyncRadius` (how far away players see drones, default 160).
- `power`: `idlePower` (AE/t while connected, default 1.0), `powerPerDrone` (AE/t per drone in the air, default 1.0).
- `crafting`: `autoCraft` (on/off; off means the station only waits for items), `maxCraftJobs` (default 4), `maxNewCalculationsPerPass` (default 2), `maxCraftBatch` (default 1024), `craftRetryTicks` (default 200).
- `building`: `allowClearMode` (allow "Clear them"), `clearedBlocksDrop` (cleared blocks drop into ME storage, or are deleted), `allowOpOverride` (allow the OP override button), `physicsUpdatesPerTick` (default 500), `surveyCellsPerTick` (default 65536), `surveyLookupsPerTick` (default 32768).
- `schematics`: `maxFileSizeKB` (default and maximum 2048), `maxSize` (blocks per side, default and maximum 256), `maxVolume` (default and maximum 8388608), `uploadCooldownTicks` (default 20). These can only be lowered.
- `range`: `maxOffsetHorizontal` and `maxOffsetVertical` (how far a build may sit from its station, default 64 each, up to 256), `maxInteractDistance` (default 64), `maxWandDistance` (default 128).
- `chunk_loading`: `keepBuildAreaLoaded` (moved here from the old `drone_station` section; the old entry resets to its default, which is the same), `chunkLoadsPerTick` (default 4), `chunkWaitTicks` (default 200).

A new client config, `config/appliedautomata-client.toml`, holds visuals only: `showDrones`, `maxVisibleDrones` (default 1024), `showStatusText`, `statusTextRange` (default 32) and `hologramMaxLines` (default 250000).

The screen hides options the server turned off ("Clear them", OP override) and shows the server's file size limit; the server refuses them either way.

New block tags:
- `appliedautomata:not_buildable`: blocks a schematic may never place. Ships with spawners (and trial spawners on 1.21.1) and the Drone Station; command blocks, barriers and unbreakable blocks are always excluded as well.
- `appliedautomata:drone_proof`: blocks drones never break or build over, treated like bedrock. Empty by default.

The recipes (`dronestationrecip`, `archwandrecip`, `guide_book`) and the `appliedautomata:guide_catalysts` item tag were already plain data files.

## New: KubeJS support and Java events

Optional support for KubeJS 2101.x (1.21.1) and 2001.x (1.20.1). KubeJS is not required: without it none of this is loaded and the mod works exactly the same.

Server script events in the `AppliedAutomataEvents` group. Every event has `level`, `station`, `stationPos`, `player` (the builder if online), `playerId` and `schematicName`.
- `buildStarted` (cancellable): a player pressed Build or Resume Build. Has `resuming`, `opOverride`, `obstacleMode` and `setCancelMessage(text)`. Cancelling refuses the build and tells the player why.
- `buildFinished`: a build ended. Has `outcome` (`COMPLETED`, `HALTED`, `CANCELLED`, `ERROR`), `completed`, `message`, `blocksTotal` and the skip counts `skippedMaterials`, `skippedObstructed`, `skippedProtected`, `skippedByEvents`.
- `buildBlocked`: a build paused, stopped at a refused block, or did not start because of blocks in the way. Has `reason` (`PAUSED`, `HALTED`, `OBSTRUCTED`) and `message`.
- `blockPlaced` (cancellable): a drone is about to place a block. Has `pos`, `state`, `blockId`. Cancelling leaves that block out and refunds its materials.
- `blockCleared` (cancellable): a drone is about to break a block. Has `pos`, `state`, `blockId`. Cancelling keeps the block.

Blocks left out by scripts are counted and the builder is told "N block(s) were skipped by the server's rules."

Binding `AppliedAutomata`: `getStation(level, pos)`, `isBuilding`, `isPaused`, `getSchematicName`, `getProgress`, `getOwnerName`, `getStatus` and `stopBuild` (same as the Stop Build button).

Recipe schema `appliedautomata:guide_book`: `event.recipes.appliedautomata.guide_book()` creates the special guide book recipe. On 1.21.1 the schema is a data file (`data/appliedautomata/kubejs/recipe_schema/guide_book.json`); on 1.20.1 the plugin registers it.

For Java mods the same five events are posted on the NeoForge (1.21.1) or Forge (1.20.1) event bus as `net.mcreator.appliedautomata.api.event.DroneStationEvent.BuildStarted`, `BuildFinished`, `BuildBlocked`, `BlockPlaced` and `BlockCleared`; the three cancellable ones can be cancelled the usual way.

The README on GitHub lists every option, tag and event with an example script. The KubeJS events, binding and recipe schema were tested on both versions with KubeJS loaded (GameTests plus the README example script).

## New: Forge 1.20.1

- First release for Minecraft 1.20.1 on Forge, built against AE2 15.4.12 (which needs GuideME). The 1.21.1 NeoForge version is built against AE2 19.2.20.
- Both versions have the same features.

## Drones

- Drones are no longer entities. In 1.0.1 the construction and destruction drones were real mobs, with spawn eggs and biome modifiers that let them spawn naturally in the world. They are now purely visual: the server sends one small packet when a drone launches (start tick and travel time), and each client animates the whole flight locally. Nothing else is sent for that drone.
- This removes the spawn eggs and the natural spawning, and makes large builds much cheaper for the server and the network.
- Clients draw at most 1024 drones per station at once (client config `maxVisibleDrones`).
- Construction drones carry a small spinning copy of the block they are about to place.

## Building

- Builds work through the schematic one slice at a time instead of holding the whole job in memory.
- Blueprint limits: up to 256 blocks on each side, up to 8 million cells in total, up to 16,384 distinct block states, and files up to 2 MB.
- New Blocks in the Way setting with three modes: build around obstacles (default), clear them first, or do not start.
- Items that drop while a drone breaks a block (chest contents, machine inventories, loot that blocks spawn themselves) are caught and sent into the ME network instead of landing on the ground.
- Multi-block placements are handled as one piece: doors, beds and tall plants are placed and paid for once. Double slabs cost two slabs, candle and sea pickle clusters cost their full count, and waterlogged blocks also draw water from the network.
- Liquid source blocks cost one bucket's worth of fluid from the network. Flowing liquid is never placed.
- Command blocks, barriers, bedrock, spawners and anything with no survival item form are never placed, and the player is told when a schematic contains them. Spawners and Drone Stations come from the new block tag `appliedautomata:not_buildable`, so packs can add more.
- After placing, every block gets a neighbour update. Anything that cannot stay (for example a torch whose wall was skipped) goes back into the network.

## ME network and crafting

- The station draws 1 AE/t while connected, plus 1 AE/t for every drone in the air.
- Crafting is planned ahead. A few times a second the station compares what the rest of the build needs with what the network holds and what is already being crafted, then starts jobs for the shortfall, in the order the build will need them. At most 4 crafting jobs run or plan at once, and at most 2 new jobs are planned per pass.
- The materials list shows each item as in stock, being crafted, craftable or missing, with placed/total counts during a build.
- New Skip button per material. Skipped materials are never crafted; blocks that need them are left out whenever the network cannot supply them right away. Skips are saved with the build. Running the build again fills in only the gaps.
- The station reports why it is stuck: no network, no power, no free channel, waiting for an item, crafting, no free crafting CPU, or a craft with missing ingredients.
- On startup the mod logs which AE2 version it was tested with and warns if the installed one differs. It never stops the game.

## Schematic transfer

- Schematics are uploaded from the player's own `schematics` folder to the server in pieces of about 30 KB, under vanilla's 32 KB limit for client messages, so it works on any server.
- Other players' clients receive the schematic in 256 KB pieces when they come near the station. The server first sends only a SHA-256 fingerprint; a client that already has that file uses its cached copy and downloads nothing.
- Clients keep recently seen schematics in a memory cache, so walking back to a station or reloading its chunk costs no download.
- Uploads that stall for 30 seconds are dropped. After an upload the station waits at least one second, or one tick per 8 KB if longer, because every accepted upload is sent to every nearby player.

## Pausing, chunk loading and saving

- A build pauses instead of being lost when its chunk unloads, part of the build area unloads, or the server stops. Resume Build continues from where it stopped and skips everything already placed. Cancel Build discards a paused build.
- New server config option `chunk_loading.keepBuildAreaLoaded` (default `true`) in `<world>/serverconfig/appliedautomata-server.toml`. While building, the station keeps its own chunk and the chunks it is building in loaded. Chunk tickets left in a save are dropped when the world loads, so an old build always comes back paused rather than loading chunks on its own.
- Stop Build returns everything the drones were carrying to the network.

## Multiplayer, permissions and claims

- Every block a drone places or breaks is done as the player who started the build, so FTB Chunks, Open Parties and Claims, spawn protection and similar mods apply exactly as if that player did it by hand. If a drone is refused, the build stops and reports where and why.
- Stations now have an owner (whoever places them). Access is Private (owner and operators) or Shared (anyone the server's claim mod lets interact with the station). Only the owner or an operator can change it.
- Station controls only work after a real right-click on the station (or a wand link), which every claim mod gets to cancel first. Network packets cannot bypass this. No claim mod is a dependency.
- Every limit is checked on the server; nothing the client sends is trusted. By default the interaction range is 64 blocks, the wand works from up to 128 blocks, and a blueprint can be offset up to 64 blocks from its station (all in the server config).
- The OP override (build from nothing) is checked on the server: creative mode or operator level 2 only.
- Tested with two players on a dedicated server: access rules, shared use, build sync and the materials tab all behave correctly, with no errors on either client or the server.

## Interface

- Fixed: right after a world loads, the Materials tab could briefly say "Nothing to place" before the real list appeared. The station now waits until it has finished reading its schematic before answering, so the tab shows "Loading..." until the list is ready.
- The station menu was rebuilt with a Schematics tab (scrollable list with file sizes) and a Materials tab.
- New floating status display in front of the station: Ready, Previewing, Building with a progress bar, percentage, time estimate and next block, Paused with the reason, and Build Complete.
- The preview hologram outlines every block in its real shape and rotation, is shared with nearby players, and disappears piece by piece as blocks are placed.

## Recipes and other changes

- Drone Station recipe changed to deepslate, an Energy Cell, a Formation Core, an ME Controller and an Annihilation Core. The Architect's Wand recipe is unchanged.
- The Drone Station now needs an iron pickaxe or better to mine.
- Fixed the creative tab name (it read "Applied Automatica"), the wand's name (now "Architect's Wand"), and the Drone Station item, which showed a raw translation key instead of its name.
- License set to MIT. Author credited as Travelboy22.
- Includes a GameTest suite (17 tests) covering building from ME storage, waiting for and auto-crafting missing items, skipping materials, the three obstacle modes, refunds on stop or when the station is broken, access rules, the OP override, data file loading, the Java events, and (with `-PwithKubeJS`) the KubeJS events and recipe schema.
- Cleanup: removed three unused textures (`textures/screens/drone_station_screen.png`, `textures/item/construction_drone.png`, `textures/item/destruction_drone.png`) and an unused lang key. Every class has a header comment for maintainers.

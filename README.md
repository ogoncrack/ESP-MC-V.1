# Base Locator (Fabric, Minecraft Java 1.21.11, client only)

A resource pack can only swap textures, models, sounds, text and shaders. It cannot search for blocks or draw lines to them, so this is a mod. No resource pack is needed.

**Status: not yet compiled or run in game.** Treat the first build as the first test.

## Build
Without installing tools: upload this folder's contents (including `.github`) to a new GitHub repository, open Actions, run `build`, download the `base-locator` artifact and unzip it.
Locally: install JDK 21 and Gradle 9.2+, run `gradle build`; the jar is `build/libs/base-locator-1.0.0.jar`.

## Install
1. Install Fabric Loader for 1.21.11 (fabricmc.net/use).
2. Put Fabric API for 1.21.11 and the Base Locator jar in `.minecraft/mods`.
3. Start the Fabric profile. A Paper server needs nothing installed.

## Use
- J: on/off. K: tracers GROUPED (one per cluster) / ALL / OFF. Rebind under Controls.
- `config/baselocator.properties`: range (8-128), and each category's color and on/off. Restart after editing.

| Color | Category |
|---|---|
| Green | villagers, wandering traders |
| Gold | chests, barrels, chest minecarts/boats, hopper minecarts |
| Pink | shulker boxes |
| Teal | ender chests |
| Orange | furnace, blast furnace, smoker |
| Violet | enchanting table, brewing stand |
| White | anvils and crafting workstations |
| Red | hopper, dropper, dispenser, crafter |
| Blue | beds, beacon, bell, lectern, spawner and other utility blocks |

Only loaded chunks and entities the server sends you can be shown. Blocks refresh once a second.

## Test checklist
Place one of each behind a stone wall, then check: box and line visible; J and K work; breaking a block removes its box within a second; villager box follows smoothly; lines still meet the crosshair while turning.

Most servers ban see-through highlighting. Use it in single player or where the owner allows it.

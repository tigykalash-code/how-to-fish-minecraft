# Castaway Fishing — Minecraft Fabric 26.3

Cooperative fishing-and-island adventure mod for Minecraft Java 26.3 + Fabric, inspired by the broad gameplay loop of *How to Fish*.

## Project principles

- The logical server owns catches, bite timers, line tension, rewards and player progress.
- Singleplayer, LAN and dedicated multiplayer are supported by the same server-authoritative loop.
- Hybrid adventure map: separate world archive plus planned in-mod world creation.
- All original 3D models and textures are shown as previews first. Nothing visual is integrated until the project owner approves it.
- No extracted source-game assets are included.

## Current features

### Fishing
- Right-click a fishing rod while aiming at a water surface to cast.
- The vanilla bobber and line remain visible as temporary placeholders.
- Hold **R** to reel; hold **F** to ease the line.
- The server simulates the fish's resistance, line tension and stamina.
- The previous species is avoided when other fish are available in the current habitat.

### Fish catalog
- 14 original fish profiles.
- River, ocean and deep-ocean habitats.
- Night-only fish.
- Measured catch weights and weight-based sale prices.
- Different temporary vanilla fish item appearances.
- /castaway fish pool lists species available in the current location and time.
- Aim at a water surface and use /castaway fish spot to identify the hotspot. River shallows, river pools, coral shelves, open ocean, deep trenches, lake edges and quiet pools favor different fish species. Hotspots shift selection odds and bite timing, but do not completely block other fish in the valid biome pool.
- Weather and time affect fishing conditions at the targeted water block: rain speeds up bites and favors a few active species, thunderstorms favor strong-water fish, and nighttime/twilight change the odds of selected species. These are probability and timing modifiers, not hard restrictions beyond the existing night-only fish rules. Check /castaway fish spot for the current conditions.
- Optional bait is held in the offhand and consumed on cast: wheat seeds attract river/general fish, glow berries attract night-only fish, and kelp attracts ocean/deep-ocean fish. Bait shortens bite wait and stacks with the rod upgrade.
- /castaway shop opens the command-based fishing supply catalog. Buy bait in bundles with /castaway shop buy river_seeds, /castaway shop buy night_berries 2, or /castaway shop buy ocean_kelp. Purchases are checked and charged by the logical server.

### Persistent player progression
Player journal and equipment levels are stored on the player via Fabric's persistent data attachments and are copied on death.

Commands:
- /castaway journal — lifetime catch count, discovered species, biggest fish, most caught species and lifetime earnings.
- /castaway upgrades — show equipment levels and next prices.
- /castaway upgrade rod — buy a rod upgrade (faster bite timer).
- /castaway upgrade reel — buy a reel upgrade (stronger fish fatigue per pull).
- /castaway upgrade line — buy a line upgrade (less tension gained from fish surges).

Each upgrade has three levels. Purchases cost emeralds, and the effects are applied to the server-side fishing simulation.

### Rod collection and tackle
Four rod profiles are available. The vanilla fishing rod remains the temporary visual placeholder:
- starter — balanced starting rod.
- river — faster bites and a gentler line profile.
- ocean — slower bites, but better suited to strong pulls.
- precision — stronger reeling with a more demanding line-tension trade-off.

Use /castaway rods to compare rods, /castaway rod buy <id> to unlock one with emeralds, and /castaway rod equip <id> to switch your active rod. Owned rods and the equipped choice persist across reconnects.

### Reel and line collections
Each player starts with a standard reel and line. Additional options can be unlocked with emeralds:
- Reels: quick improves reeling speed but raises line load; control is slower but gentler; power is strong and puts the greatest strain on the line.
- Lines: mono reduces line load with a small reeling penalty; fluoro is a balanced upgrade; braided offers the strongest tension reduction and a slight reeling bonus.

Use /castaway reels and /castaway lines to inspect gear, /castaway reel buy <id> / /castaway line buy <id> to unlock it, and /castaway reel equip <id> / /castaway line equip <id> to equip it. Ownership and selected gear persist. Reels and lines stack with the selected rod and the three permanent upgrade tracks. The existing vanilla item remains a placeholder until custom gear visuals are previewed and approved.

### Expanded archipelago map
The map generator now creates seven destinations:
- Harbour Island — starting cabin, physical supply stall, stationary Fisherman Trader with vanilla trading screen, contract-board landmark and main pier.
- Riverwood — birch grove in a river biome.
- Coral Shelf — warm-ocean reef and shallow coral shelf.
- Deepwatch — deep-ocean watchtower and outpost.
- Lighthouse Isle — tall lighthouse with an accessible scaffolding core and landing.
- Shipwreck Cove — broken ship, salvage chest and deep-water fishing zone.
- Mangrove Delta — mangrove trees, muddy banks, river pools and boardwalk.

In a new Creative world with cheats enabled, run /execute positioned 0 100 0 run function castaway_map:generate. The generator replaces a 173 × 173 block ocean footprint and defines local river, warm-ocean and deep-ocean zones, so use a fresh world. GitHub Actions exports the map pack as a separate ZIP and includes its functions in the mod JAR.

The harbour trader sells 8 wheat seeds for 3 emeralds, 4 glow berries for 5 emeralds, and 8 kelp for 3 emeralds. /castaway shop remains available as an alternative. Custom gear trades, additional NPCs, boat handling and a custom merchant screen are not implemented yet. The map is an expanding playable layout, not a finished saved-world archive.

### Fisherman contracts
Three permanent contracts use the saved fishing journal:
- first_catches: catch 5 fish — reward 8 emeralds.
- species_collector: discover 5 different species — reward 14 emeralds.
- heavy_trophy: catch a fish weighing at least 5 kg — reward 20 emeralds.

Use /castaway quests to view progress and /castaway quest claim <id> to collect a completed reward. Each reward can be claimed once; claim records persist across reconnects and world restarts.

## Build
Requires JDK 25 and Gradle 9.9.4:

    gradle clean test build

GitHub Actions builds and tests each push to main, then uploads the remapped JAR as a workflow artifact.

## Roadmap
1. Connect trader interactions to custom rod, reel, line and upgrade purchases.
2. Add functional boat travel and marked sea routes between islands.
3. Build quest progression into in-world board/NPC interactions.
4. Create preview sheets for fish, equipment, boats, NPCs and island environment assets.
5. Integrate only models/textures approved by the project owner.
6. Expand the island campaign and produce a downloadable saved-world package.

## Assets and rights
All code and planned assets are original to this project. Do not add extracted game assets or files without distribution permission.

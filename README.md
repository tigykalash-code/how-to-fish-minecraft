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
- Aim at a water surface and use /castaway fish spot to identify the hotspot. River shallows, river pools, coral shelves, open ocean, deep trenches, lake edges and quiet pools favor different fish species.
- Weather and time affect fishing conditions at the targeted water block.
- Optional bait is held in the offhand and consumed on cast: wheat seeds attract river/general fish, glow berries attract night-only fish, and kelp attracts ocean/deep-ocean fish.
- /castaway shop opens the command-based fishing supply catalog.

### Persistent player progression
Player journal and equipment levels are stored on the player via Fabric's persistent data attachments and are copied on death.

Commands:
- /castaway journal — lifetime fishing statistics.
- /castaway upgrades — equipment levels and next prices.
- /castaway upgrade rod, /castaway upgrade reel and /castaway upgrade line — permanent upgrade tracks.

Each upgrade has three levels and costs emeralds.

### Rod collection and tackle
Four rod profiles are available: starter, river, ocean and precision. Use /castaway rods, /castaway rod buy <id> and /castaway rod equip <id>.

Reel profiles: quick, control and power. Line profiles: mono, fluoro and braided. Use /castaway reels, /castaway lines, /castaway reel buy <id>, /castaway line buy <id>, /castaway reel equip <id> and /castaway line equip <id>. Ownership and selected gear persist.

### Expanded archipelago and boat routes
The map generator creates seven destinations:
- Harbour Island — starting cabin, supply stall, Fisherman Trader and main pier.
- Riverwood — birch grove in a river biome.
- Coral Shelf — warm-ocean reef and shallow coral shelf.
- Deepwatch — deep-ocean watchtower and outpost.
- Lighthouse Isle — tall lighthouse and landing.
- Shipwreck Cove — broken ship, salvage chest and deep-water fishing zone.
- Mangrove Delta — mangrove trees, muddy banks, river pools and boardwalk.

The generator creates marked routes from the harbour to all six other islands. Every dock receives a usable vanilla boat with a visible name. Color-coded buoys mark each route; follow the color from the harbour to the destination. Boats are ordinary steerable Minecraft boats and work in multiplayer.

In a new Creative world with cheats enabled, run:

    /execute positioned 0 100 0 run function castaway_map:generate

The generator replaces a 181 × 181 block ocean footprint and defines local river, warm-ocean and deep-ocean zones, so use a fresh world. GitHub Actions exports the map pack as a separate ZIP and includes its functions in the mod JAR.

Use /castaway map or /castaway routes to see island coordinates and route colors. The harbour trader sells 8 wheat seeds for 3 emeralds, 4 glow berries for 5 emeralds, and 8 kelp for 3 emeralds. /castaway shop remains available as an alternative. The map is an expanding playable layout, not a finished saved-world archive.

### Fisherman contracts
Three permanent contracts use the saved fishing journal:
- first_catches: catch 5 fish — reward 8 emeralds.
- species_collector: discover 5 different species — reward 14 emeralds.
- heavy_trophy: catch a fish weighing at least 5 kg — reward 20 emeralds.

Use /castaway quests and /castaway quest claim <id>. Rewards can be claimed once and persist.

## Build

Requires JDK 25 and Gradle 9.9.4:

    gradle clean test build

GitHub Actions builds and tests each push to main, then uploads the remapped JAR and standalone map pack.

## Roadmap
1. Add island-specific NPCs and location-based exploration quests.
2. Expand the contract board into an in-world quest interface.
3. Add boat upgrades and unlockable fishing routes.
4. Create preview sheets for fish, equipment, boats, NPCs and island environment assets.
5. Integrate only models/textures approved by the project owner.
6. Expand the island campaign and produce a downloadable saved-world package.

## Assets and rights
All code and planned assets are original to this project. Do not add extracted game assets or files without distribution permission.

# Castaway Archipelago — Minecraft Java 26.3

Expanded island-map generator for the Castaway Fishing Fabric mod. The same functions are packaged into the mod JAR and exported separately as a data-pack ZIP.

## Generate the map

1. Create a **new Creative world** with cheats enabled. The generator replaces a 173 × 173 block ocean footprint and edits seven biome zones. Do not run it over a world with builds you want to keep.
2. Install Castaway Fishing 26.3, or install this data pack in a compatible world.
3. Run this command from chat:

    /execute positioned 0 100 0 run function castaway_map:generate

The origin is X=0, Y=100, Z=0, with the sea surface at Y=99. Change the coordinates in the command to move the map.

## Seven destinations

| Location | Offset from map origin | Purpose |
|---|---:|---|
| Harbour Island | 0, 0 | Starting cabin, supply stall, Fisherman Trader, contract-board landmark and main pier |
| Riverwood | -38, +8 | Birch grove and river fishing |
| Coral Shelf | +38, +8 | Warm-ocean reef and shallow coral shelf |
| Deepwatch | 0, +42 | Deep-ocean outpost and observation tower |
| Lighthouse Isle | 0, -70 | Tall lighthouse, climbable interior and eastern landing |
| Shipwreck Cove | -66, -45 | Broken ship, salvage chest and deep-water fishing |
| Mangrove Delta | +66, -45 | Muddy river island, mangrove trees, pools and boardwalk |

Coordinates are X/Z offsets from the command origin. The islands are surrounded by open water; the piers are launch points, not a finished boat-travel system.

## Fishing and trading

River, warm-ocean and deep-ocean biome zones are assigned around the relevant islands. Use /castaway fish spot while aiming at water to inspect the active hotspot and conditions.

The harbour now has a stationary Fisherman Trader with a vanilla trading screen. It sells 8 wheat seeds for 3 emeralds, 4 glow berries for 5 emeralds, and 8 kelp for 3 emeralds. The command catalog /castaway shop remains available as an alternative. Custom gear trading, a custom merchant interface and additional island NPCs are still planned.

## Package format

This pack targets Java Edition 26.3 data pack format 121.0 and uses the singular function directory.

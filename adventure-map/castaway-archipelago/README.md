# Castaway Archipelago — Minecraft Java 26.3

Expanded island-map generator for the Castaway Fishing Fabric mod. The same functions are packaged into the mod JAR and exported separately as a data-pack ZIP.

## Generate the map

1. Create a **new Creative world** with cheats enabled. The generator replaces a 181 × 181 block ocean footprint and edits seven biome zones. Do not run it over a world with builds you want to keep.
2. Install Castaway Fishing 26.3, or install this data pack in a compatible world.
3. Run:

    /execute positioned 0 100 0 run function castaway_map:generate

The origin is X=0, Y=100, Z=0, with sea level at Y=99.

## Seven destinations and routes

| Location | X/Z offset | Route marker |
|---|---:|---|
| Harbour Island | 0, 0 | Gold harbour skiff |
| Riverwood | -38, +8 | Green buoys, birch island |
| Coral Shelf | +38, +8 | Light-blue buoys, coral island |
| Deepwatch | 0, +42 | Blue buoys, deep-water outpost |
| Lighthouse Isle | 0, -70 | Red buoys, lighthouse |
| Shipwreck Cove | -66, -45 | Purple buoys, wreck |
| Mangrove Delta | +66, -45 | Lime buoys, mangrove island |

The offsets are relative to the map origin. Each island has a vanilla boat placed just beyond its pier. Boats are steerable and can be used by multiple players as normal Minecraft vehicles. Follow the colored buoy posts from the harbour to navigate the open water.

Use /castaway map or /castaway routes in game to view the coordinate chart.

## Fishing and trading

River, warm-ocean and deep-ocean biome zones are assigned around relevant islands. Use /castaway fish spot while aiming at water to inspect the active hotspot and conditions.

The harbour has a stationary Fisherman Trader with a vanilla trading screen. It sells 8 wheat seeds for 3 emeralds, 4 glow berries for 5 emeralds, and 8 kelp for 3 emeralds. The command catalog /castaway shop remains available as an alternative.

## Package format

This pack targets Java Edition 26.3 data pack format 121.0 and uses the singular function directory.

# Castaway Archipelago — Minecraft Java 26.3

Starter island-map generator for the Castaway Fishing Fabric mod. The same functions are packaged into the mod JAR and exported separately as a data-pack ZIP.

## Generate the map

1. Create a **new Creative world** with cheats enabled. The generator overwrites a 145 × 145 block ocean area and changes biomes in four local zones, so do not run it in a world containing builds you want to keep.
2. Install Castaway Fishing 26.3, or install this data pack in a compatible world.
3. Use this command from chat:

```mcfunction
/execute positioned 0 100 0 run function castaway_map:generate
```

The map is centred around X=0, Z=0 with sea level Y=99. Change the coordinates to choose another origin.

## Included locations

- **Harbour Island** — safe starting area, cabin, storage and main pier.
- **Riverwood** — birch island inside a river biome, with a small landing.
- **Coral Shelf** — warm-ocean biome and shallow underwater coral shelf.
- **Deepwatch** — deep-ocean outpost with a stone watchtower and observation pier.

The islands are separated by open water for future boat routes. The fishing system reads the water biome and depth, so the map's river, warm-ocean and deep-ocean zones are intended to work with the fish pool and hotspot commands.

## Trading and future expansion

The current shop is available with /castaway shop. Equipment collections remain available through /castaway rods, /castaway reels and /castaway lines. Physical trader NPCs, quest boards, additional islands, boat routes and a graphical shop interface are planned next.

## Package format

This pack targets Java Edition 26.3 data pack format 121.0. It uses the singular function directory required by this version.

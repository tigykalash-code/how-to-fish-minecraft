# Adventure Map — Castaway Archipelago

The expanded island generator lives in castaway-archipelago/. Its functions are packaged into the Fabric mod JAR and exported separately as a data-pack ZIP.

Current layout:
1. Harbour Island — starting cabin, supply stall, Fisherman Trader, contract-board landmark and main pier.
2. Riverwood — river-biome island and birch landing.
3. Coral Shelf — warm-ocean reef and shallow-water fishing zone.
4. Deepwatch — deep-ocean outpost and observation pier.
5. Lighthouse Isle — climbable lighthouse and landing.
6. Shipwreck Cove — salvage wreck and deep-water fishing area.
7. Mangrove Delta — mangrove island, river pools and boardwalk.

Generate in a fresh Creative world with cheats enabled:

    /execute positioned 0 100 0 run function castaway_map:generate

The generator replaces a 173 × 173 block ocean footprint and edits seven local biome regions around the chosen origin. Do not run it over existing builds.

The harbour merchant uses the vanilla trading screen to sell bait. Custom gear trading, real boat travel, story routes, cooperative challenges, further islands and a downloadable saved-world package remain in development.

# Adventure Map — Castaway Archipelago

The expanded island generator lives in castaway-archipelago/. Its functions are packaged into the Fabric mod JAR and exported separately as a data-pack ZIP.

Seven destinations: Harbour Island, Riverwood, Coral Shelf, Deepwatch, Lighthouse Isle, Shipwreck Cove and Mangrove Delta. Each non-harbour island has a dock and a usable vanilla boat. Colored buoy posts mark routes from the harbour.

Generate in a fresh Creative world with cheats enabled:

    /execute positioned 0 100 0 run function castaway_map:generate

The generator replaces a 181 × 181 block ocean footprint and edits local biome regions around the chosen origin. Do not run it over existing builds.

Use /castaway map for the route chart. The harbour trader sells basic bait through the vanilla trading interface. Island-specific NPCs, exploration quests, custom boat mechanics and a downloadable saved-world package remain in development.

# Adventure Map — Castaway Archipelago

The initial playable map generator lives in castaway-archipelago/. It is packaged into the Fabric mod JAR as data resources and exported separately as a data-pack ZIP by GitHub Actions.

Current layout:
1. Harbour Island — starting point, cabin, storage and main pier.
2. Riverwood — river-biome island and landing.
3. Coral Shelf — warm-ocean reef and shallow-water fishing zone.
4. Deepwatch — deep-ocean outpost and observation pier.

Generate in a fresh Creative world with cheats enabled using:

```mcfunction
/execute positioned 0 100 0 run function castaway_map:generate
```

The generator overwrites the 145 × 145 block ocean footprint and edits four local biome regions around the chosen origin. Do not run it over existing builds.

The map is an expandable first playable layout, not the final island campaign. Planned next additions include physical trader NPCs, quest boards, boat routes, additional fishing locations, cooperative challenges and a separate downloadable world save.

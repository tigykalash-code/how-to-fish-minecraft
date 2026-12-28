# Castaway Fishing — Minecraft Fabric 26.3

A cooperative fishing-and-island adventure mod for Minecraft Java 26.3 + Fabric, inspired by the broad gameplay loop of *How to Fish*.

## Project principles

- Keep the fishing, collection, trading, co-op and exploration loop central.
- Use original project code and newly created assets; no extracted original-game files.
- The logical server owns catch rolls, bite timers, line tension, rewards and player progress.
- Support singleplayer, LAN and dedicated multiplayer servers.
- Deliver a hybrid world: a separate adventure-map archive plus a future in-mod world-start option.
- **Visual approval rule:** every custom model and texture is presented as a preview first. Nothing visual is added to the mod until the project owner approves it.

## Current technical setup

- Minecraft Java: 26.3
- Fabric Loader: 0.20.1
- Fabric API: 0.170.0+26.3
- Java: 25
- Loom: 1.20-SNAPSHOT
- Gradle: 9.9.4

## Current gameplay prototype

The mod registers five original fish profiles and a server-authoritative fishing loop.

Commands:
- `/castaway` — show the command help.
- `/castaway fish cast` — cast a line and wait for a bite.
- `/castaway fish status` — inspect the current fishing state.
- `/castaway fish reel` — advance the reeling simulation.
- `/castaway fish slack` — reduce line tension.
- `/castaway fish cancel` — end the current attempt.
- `/castaway fish sell` — sell fish caught by this prototype for emeralds.

A successful catch is placed in the player's inventory as a named vanilla cod item. This is temporary placeholder presentation only; no custom rod, fish model, texture, or custom item model has been added.

## Build

Requires JDK 25 and Gradle 9.9.4:

```bash
gradle clean test build
```

The GitHub Actions workflow builds and tests on every push to `main`, then uploads the remapped JAR as a workflow artifact.

## Roadmap

1. Replace the command-driven prototype with the custom fishing input and HUD after visual approval.
2. Add multiplayer-safe bait, rods, reel upgrades and fish habitat rules.
3. Add a persistent player wallet, fish journal and quest board.
4. Add traders, boat handling, island routes and cooperative challenges.
5. Build the curated adventure map and exportable world ZIP.

## Assets and rights

All code and planned assets are original to this project. Do not add extracted assets from the source game or files without distribution permission.

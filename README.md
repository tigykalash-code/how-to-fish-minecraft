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

## Playable fishing prototype

The mod registers five original fish profiles and a server-authoritative fishing loop.

### Controls

1. Hold a vanilla fishing rod and right-click to cast.
2. Wait for the bite message.
3. Hold **R** to reel in.
4. Hold **F** to ease the line when tension rises.
5. The server simulates fish resistance, line tension and stamina and awards the catch when the fish is exhausted.

The HUD action bar displays bite countdown, line tension and fish stamina. Each player has a separate server-owned session, so players can fish at the same time on a multiplayer server.

The vanilla fishing rod is used as a temporary visual stand-in. Caught fish are named vanilla cod items and can be sold with `/castaway fish sell`. No custom model, texture or custom item model has been added yet.

### Commands

- `/castaway` — show help.
- `/castaway fish cast` — start a fishing session without using the rod.
- `/castaway fish status` — inspect the session.
- `/castaway fish reel` — advance the command-based fallback simulation.
- `/castaway fish slack` — ease the line via command.
- `/castaway fish cancel` — end the current attempt.
- `/castaway fish sell` — sell caught fish for emeralds.

## Build

Requires JDK 25 and Gradle 9.9.4:

```bash
gradle clean test build
```

GitHub Actions builds and tests on every push to `main`, then uploads the remapped JAR as a workflow artifact.

## Roadmap

1. Add proper fish items, weight variants, habitats, bait and rod upgrades.
2. Add a persistent player wallet, fish journal and quest board.
3. Add traders, boat handling, island routes and cooperative challenges.
4. Build the curated adventure map and exportable world ZIP.
5. Replace placeholder visuals only after the owner approves the model and texture previews.

## Assets and rights

All code and planned assets are original to this project. Do not add extracted assets from the source game or files without distribution permission.

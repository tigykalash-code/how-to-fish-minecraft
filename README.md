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

The mod currently registers five original fish profiles and a server-authoritative fishing loop.

### Controls

1. Hold a vanilla fishing rod and right-click to cast.
2. Fish selection depends on the biome and time of day:
   - Sunny Darter prefers rivers.
   - Coral Glider appears in oceans.
   - Glassfin is reserved for deep oceans at night.
   - Moonfin is a night catch.
   - Blue Ribbon can be found in most waters.
3. Wait for the bite message.
4. Hold **R** to reel in.
5. Hold **F** to ease the line when tension rises.
6. Fish have individual pull strengths and randomly generated weights.
7. Catch weight contributes to sale value; the displayed catch name includes its measured weight.

The action bar displays bite countdown, line tension and fish stamina. Each player has a separate server-owned session, so multiple players can fish at the same time.

The vanilla fishing rod and named vanilla cod are temporary visual stand-ins. No custom 3D model or texture has been added pending owner approval.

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

1. Add bait, rod upgrades, fish habitats and visual catch feedback.
2. Add a persistent player wallet, fish journal and quest board.
3. Add traders, boat handling, island routes and cooperative challenges.
4. Build the curated adventure map and exportable world ZIP.
5. Replace placeholder visuals only after the owner approves model and texture previews.

## Assets and rights

All code and planned assets are original to this project. Do not add extracted assets from the source game or files without distribution permission.

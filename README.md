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

## Fishing prototype

### Controls
1. Hold a fishing rod and aim directly at a water surface.
2. Right-click to cast. The vanilla bobber and line are now allowed to render.
3. Wait for the bite message.
4. Hold **R** to reel in and **F** to ease the line.
5. The action bar displays readable progress bars for line tension and fish fatigue.
6. Catching or losing the fish removes the bobber cleanly.

A second right-click pulls the line back and cancels the current attempt. The vanilla fishing bobber is a temporary visual stand-in until custom models are approved.

### Fish diversity
The catalog now contains 13 species. River, ocean and deep-ocean pools differ, night-only species are restricted to night, and the previous catch is avoided when alternatives exist. Catches use three temporary vanilla item appearances (cod, salmon and tropical fish), with species name and measured weight on each item.

Use `/castaway fish pool` to list the species available in the current biome and time of day.

### Commands
- `/castaway` — show help.
- `/castaway fish cast` — command-based test cast.
- `/castaway fish status` — inspect the session.
- `/castaway fish pool` — list fish available here and now.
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

1. Add bait, rod upgrades, fish-specific behavior and catch feedback.
2. Add a persistent player wallet, fish journal and quest board.
3. Add traders, boat handling, island routes and cooperative challenges.
4. Build the curated adventure map and exportable world ZIP.
5. Replace placeholders only after the owner approves model and texture previews.

## Assets and rights

All code and planned assets are original to this project. Do not add extracted assets from the source game or files without distribution permission.

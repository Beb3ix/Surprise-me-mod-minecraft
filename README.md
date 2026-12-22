# Surprise Me!

A Fabric mod for **Minecraft Java Edition 26.2**. Every 60 seconds, the server selects a random event from a weighted event wheel and applies it to a player.

## Current event pool

| Event | Weight |
|---|---:|
| Random item | 25 |
| Random mob | 25 |
| Random effect | 25 |
| Change time of day | 12 |
| Random teleport | 8 |
| Unexpected death | 1 |
| **Total** | **96** |

Weights are normalised during selection. This means the actual probability is each weight divided by 96 (for example, random item is 25/96 ≈ 26.04%). The configured weights are preserved and can be changed independently.

## Technical design

- Fabric, server-side event scheduling.
- Runs in singleplayer (integrated server) and is structured for dedicated-server multiplayer.
- One event is rolled every 1,200 server ticks (60 seconds at 20 TPS).
- Event implementations use the `SurpriseEvent` interface and can be registered in `EventManager`.
- Random teleport performs bounded attempts to find a position with headroom.

## Build

Requirements: Java 21 and Gradle 9.2 or newer.

```bash
./gradlew build
```

The mod JAR is generated in `build/libs/`.

## Development

Mod ID: `surprise_me`  
Author: **Beb3ix**  
Minecraft: **26.2**  
Mod loader: **Fabric**

## Roadmap

- [ ] In-game configuration for event interval and event weights.
- [ ] Configurable event pools and per-event toggles.
- [ ] Player targeting modes (random player / all players / event initiator).
- [ ] Optional visual spinning wheel and sound effects.
- [ ] More event types.
- [ ] Automated build and compatibility checks.

## License

MIT

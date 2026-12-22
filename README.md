# Surprise Me!

A Fabric mod for **Minecraft Java Edition 26.2**. Every 60 seconds, the server selects a random event from a weighted event wheel and applies it to a player.

## Current event pool

| Event | Configured weight | Normalised probability |
|---|---:|---:|
| Random item | 25 | 26.04% |
| Random mob | 25 | 26.04% |
| Random effect | 25 | 26.04% |
| Change time of day | 12 | 12.50% |
| Random teleport | 8 | 8.33% |
| Unexpected death | 1 | 1.04% |
| **Total** | **96** | **100%** |

Weights are normalised during selection because the supplied values add up to 96 rather than 100.

## Technical design

- Fabric, logical-server event scheduling.
- Runs in singleplayer (integrated server) and is structured for dedicated-server multiplayer.
- One event every 1,200 server ticks (60 seconds at 20 TPS).
- Event implementations use the `SurpriseEvent` interface and can be registered in `EventManager`.
- Random teleport performs bounded attempts to find a position with headroom.
- Uses Mojang's unobfuscated names required by Minecraft 26.2.

## Build

Requirements: **Java 25** and Gradle 9.7.1 (wrapper included).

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

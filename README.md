# Surprise Me!

A Fabric mod for **Minecraft Java Edition 26.2**. Every 60 seconds, the server selects a random event from a weighted event wheel and applies it to a randomly selected online player.

## Event pool and probabilities

| Event | Weight | Chance |
|---|---:|---:|
| Random item (one item from the complete registered item registry) | 25 | 26.04% |
| Random mob | 25 | 26.04% |
| Random effect | 25 | 26.04% |
| Change time of day | 12 | 12.50% |
| Safe random teleport | 8 | 8.33% |
| Unexpected death | 1 | 1.04% |
| **Total** | **96** | **100%** |

The percentages are normalised from the configured weights.

## Personal event wheel

- Only the player selected for an event sees the animated wheel.
- The compact upper-right HUD remains visible after the spin and keeps the last result on screen until the next event starts.
- The wheel displays all event probabilities and highlights the selected event when the animation stops.
- The server selects the result first, then starts the client animation. The event executes after the four-second spin.
- Other players receive chat announcements, not the HUD animation.

## Random item rewards

- The reward is selected from every non-air item in the live Minecraft item registry.
- This includes decorative blocks, stairs, unusual building pieces, and items registered by other installed mods.
- Exactly one item is awarded per event.

## Gameplay behaviour

- One event every 1,200 server ticks (60 seconds at 20 TPS).
- Random teleport searches for a safe landing spot in the player's current dimension. It requires a solid support block, clear player space, and no fluid in the landing volume.
- If no safe teleport position is found, the player is not moved.
- The mod runs on integrated and dedicated servers. The HUD is client-side and requires the mod on the player's client.
- On joining the server, players see the developer credit: **@Beb3ix**.

## Build

Requirements: **Java 25** and Gradle wrapper included.

```bash
./gradlew build
```

The mod JAR is generated in `build/libs/`.

## Development

Mod ID: `surprise_me`  
Developer: **@Beb3ix**  
Minecraft: **26.2**  
Mod loader: **Fabric**

## License

MIT

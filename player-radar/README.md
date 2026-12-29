# PLAYER RADAR 1.0

Client-only Fabric mod for Minecraft Java 26.3.

## What it does
- Registers the client command: `/playercoords <player>`
- Records coordinates for other player entities that the Minecraft client is currently tracking.
- Saves the last observed position locally in `.minecraft/config/player-radar-history.properties`.
- Reports the observation timestamp and dimension for historical results.
- Does not send commands or custom packets to the server.

## Important limitation
Vanilla servers do not normally send every player's coordinates to every client. The mod can only record positions that this client actually receives (normally players in the server's entity-tracking range). It cannot locate arbitrary players across the world border, recover positions from before installation, or infer coordinates that were never transmitted. If a player is not currently tracked but was observed earlier, the command returns the saved last-known position and its timestamp.

## Usage
1. Install Fabric Loader for Minecraft 26.3.
2. Install Fabric API for Minecraft 26.3.
3. Put `PLAYER-RADAR-1.0.0.jar` in `.minecraft/mods`.
4. Join a server and run `/playercoords PlayerName`.

## Build
Requires Java 25, Gradle 9.6+, Fabric Loom 1.17 and Fabric API 0.170.0+26.3.
Run `gradle build` from this directory. The JAR is in `build/libs/`.

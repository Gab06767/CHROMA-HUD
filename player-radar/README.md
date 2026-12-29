# PLAYER RADAR 1.1.0

Client-only Fabric mod for Minecraft Java 26.3.

## Commands
- `/playercoords <player>`: shows integer block coordinates for a currently observed player, or their last saved observation.
- `/playerwaypoint <player>`: creates a JourneyMap-compatible waypoint suggestion in chat and copies the integer coordinates to the clipboard for use with other minimaps.

## Waypoint support
- JourneyMap: the command prints the documented clickable waypoint-suggestion text format. JourneyMap's chat integration can turn it into a waypoint action.
- Xaero's Minimap: coordinates are copied to the clipboard; press B and paste/type them into a new waypoint. This is a manual fallback, not a direct API integration.
- Other minimaps/clients: use the copied block coordinates if they support manual waypoint creation or coordinate import. There is no universal waypoint API shared by all clients.

## What it records
- Records other player entities that the Minecraft client is currently tracking.
- Saves the last observed position locally in `.minecraft/config/player-radar-history.properties`.
- Uses integer block coordinates (floor, including correct handling of negative coordinates).
- Reports the observation timestamp and dimension for historical results.
- Does not send commands or custom packets to the server.

## Important limitation
Vanilla servers do not normally send every player's coordinates to every client. The mod can only record positions that this client actually receives (normally players in the server's entity-tracking range). It cannot locate arbitrary players across the world border, recover positions from before installation, or infer coordinates that were never transmitted. A waypoint made from history marks the last observed position, not a live location.

## Build
Requires Java 25, Gradle 9.7.1, Fabric Loom 1.18-SNAPSHOT and Fabric API 0.170.0+26.3. Run `gradle build` from this directory. The JAR is in `build/libs/`.

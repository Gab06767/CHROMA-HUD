# PLAYER RADAR — Meteor Edition 1.0.0

Client-side Meteor addon for Minecraft Java 26.3 / Fabric.

## Included in 1.0.0
- Meteor module category: Player Radar.
- Player Scanner records player entities currently tracked by the client, within a configurable display radius.
- First-observation notifications.
- Persistent last-observed positions in .minecraft/config/player-radar-meteor.properties.
- Compact HUD element listing the six most recently observed players and block coordinates.
- HUD placement and scale are controlled through Meteor's HUD editor.

## Important limits
This build does not locate arbitrary remote players. The radius setting only filters already-received player entities; it cannot increase the server's entity-tracking range. Historical coordinates are last-observed positions, not live positions.

No indirect chunk-palette detector or waypoint triangulation is claimed in this initial build. Those require separate, version-specific implementation and validation. The next research step is a clearly-labelled activity-signal detector; activity in a chunk must never be presented as a named player's position without evidence.

## Install
1. Install Meteor Client for Minecraft 26.3.
2. Put PLAYER-RADAR-METEOR-1.0.0.jar in .minecraft/mods.
3. Start the game and open Meteor's ClickGUI with Right Shift.
4. Enable Player Radar > Player Scanner.
5. Add Player Radar > Player Radar to the HUD editor.

## Build
Run gradle build with Java 25. The JAR is created in build/libs.

# Player Radar — Meteor Edition 1.0.0

Client-side Meteor addon for Minecraft Java 26.3 / Fabric.

## Current module

### Player Radar -> Activity Scanner

The scanner inspects chunk data that the server sends to this client and highlights chunks whose block-state palette contains entries not represented in the decoded section. On Minecraft 26.3, the palette is read through a guarded reflective compatibility helper because the container's internal data accessor is no longer public.

This is an **indirect activity signal**, not a player position:
- It does not identify a player or associate a signal with a username.
- It does not reveal coordinates for chunks the server never sends.
- It can produce false positives (for example, unusual chunk data, world generation, or server implementation differences).
- The current implementation is experimental and may not produce signals on every server. The highlighted box is the affected 16x16 chunk section, not a guaranteed 50–100 block radius around a player.
- The module is not a substitute for server-side player data.

The heuristic is inspired by the public research and implementation of OnlinePlayerActivityDetector in Trouser-Streak. It is intentionally labelled as a signal, not as proof of a player's presence.

## Settings

- chunks-per-tick: limits analysis work to reduce client stutter.
- filter-common-blocks: filters common terrain entries.
- render-distance-chunks: controls how far from your own position signals are drawn.
- side-color / line-color: box appearance.

## Meteor GUI scale

Meteor already exposes its own GUI scale setting. Open the ClickGUI (Right Shift), open GUI settings, and reduce the Scale setting (Meteor's current theme setting supports values down to 0.1). This addon does not patch or replace Meteor's global GUI.

## Build

Requires JDK 25 and Gradle 9.8+. Minecraft 26.3 uses Loom's non-remapping dependency configurations.

From this directory run gradle build. The JAR is produced in build/libs.

## Compatibility

- Minecraft: 26.3
- Loader: Fabric
- Client: Meteor Client 26.3 snapshot

The build workflow publishes a test artifact. The current source branch is meteor-player-radar. A successful compile does not prove that the heuristic works on a particular server.

# CHROMA HUD

A lightweight client-side PvP visual customization mod for Minecraft Java 26.3 + Fabric.

## Current development build

- 12 selectable color palettes: Amethyst, Blood Moon, Cyberpunk, Ocean, Sakura, Emerald, Ruby, Ice, Sunset, Gold, Void and Mono.
- Persistent configuration in `.minecraft/config/chroma-hud.properties`.
- Press **O** (default) to cycle through themes.
- Press **I** (default) to toggle the HUD visibility flag.
- Keybinds can be changed in Minecraft's Controls menu.
- English and Spanish keybind names.

This is an early functional foundation. The full in-game settings screen, live preview, and replacement GUI/item textures are still in development.

## Build

Run `gradle build` with Java 25 and Gradle 9.6. The distributable JAR is created in `build/libs/`.

GitHub Actions builds the project on pushes to `main` and uploads the JAR as a workflow artifact.

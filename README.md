# Schematic Lens

Schematic Lens is a client-side Fabric addon for Litematica for Minecraft Java releases from 1.21.4 through 26.4. It shows materials, inventory counts, and chunk progress for a selected schematic placement.

## Install

Download the JAR for your exact Minecraft version. Add it to your Fabric profile with Fabric API and the dependency versions listed below.

| Minecraft | Download | Litematica | MaLiLib |
| --- | --- | --- | --- |
| 1.21.4 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc1.21.4) | 0.21.7 | 0.23.5 |
| 1.21.5 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc1.21.5) | 0.22.5 | 0.24.3 |
| 1.21.6 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc1.21.6) | 0.23.7 | 0.25.7 |
| 1.21.7 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc1.21.7) | 0.23.7 | 0.25.7 |
| 1.21.8 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc1.21.8) | 0.23.7 | 0.25.7 |
| 1.21.9 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc1.21.9) | 0.24.9 | 0.26.8 |
| 1.21.10 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc1.21.10) | 0.24.9 | 0.26.8 |
| 1.21.11 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.2.1) | 0.26.16 | 0.27.20 |
| 26.1 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc26.1) | 0.27.15 | 0.28.13 |
| 26.1.1 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc26.1.1) | 0.27.15 | 0.28.13 |
| 26.1.2 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc26.1.2) | 0.27.15 | 0.28.13 |
| 26.2 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc26.2) | 0.28.9 | 0.29.7 |
| 26.3 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc26.3) | 0.29.2 | 0.30.3 |
| 26.4 | [Release](https://github.com/Peliy11/Schematic-Lens/releases/tag/v1.3.0-mc26.4) | 0.30.0 | 0.31.0 |

## Controls

- **K** opens the MaLiLib Schematic Lens panel. Select a placement in Litematica to scan it.
- **Choose Material** opens a searchable list of registered blocks. Click a block to apply the filter. The Materials scan is kept when you close the panel. Use **Rescan** to refresh it.
- **Materials** shows missing blocks, mismatched block states, loose inventory, and contents of carried shulker boxes. Click a material to isolate it in the preview.
- **Inventory** highlights schematic blocks whose types are in your main inventory, hotbar, offhand, or carried shulkers. It updates automatically as your inventory changes.
- **Sections** shows progress by 16×16 chunk column. Click a row to isolate that chunk in the preview.
- **J** selects the schematic block you are looking at, up to 24 blocks away. Press it while a filter is active to restore the full view. Both keys can be remapped in Minecraft's Controls menu.
- **Rescan** refreshes the snapshot. Counts cover loaded nearby chunks in the selected placement. Move around large placements and rescan for other areas.
- The original `/schematicfilter toggle`, `held`, `chosen`, and `set` commands remain available.

## Build

The main branch contains the Minecraft 1.21.11 source. For another version, download its tagged source from the matching release. Run `gradlew.bat build` on Windows or `./gradlew build` on Linux or macOS with a Java 21 JDK. The JAR is created in `build/libs`.

The source project downloads its dependencies from Fabric Maven and Modrinth Maven. It contains the standalone viewer.

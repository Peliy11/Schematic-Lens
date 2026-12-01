# Schematic Lens

Schematic Lens is a client-side Fabric addon for Litematica on Minecraft 1.21.11. It shows materials, inventory counts, and chunk progress for a selected schematic placement.

## Install

Download [Schematic Lens 1.2.0](downloads/schematic-lens-1.2.0.jar?raw=true). Place the JAR in your Fabric profile with Fabric API 0.141.6+1.21.11, Litematica 0.26.16, and MaLiLib 0.27.20. Replace older JARs named Schematic Block Filter. The addon uses Java 21.

## Controls

- **K** opens the MaLiLib Schematic Lens panel. Select a placement in Litematica to scan it.
- **Materials** shows missing blocks, mismatched block states, loose inventory, and contents of carried shulker boxes. Click a material to isolate it in the preview.
- **Inventory** highlights schematic blocks whose types are in your main inventory, hotbar, offhand, or carried shulkers. It updates automatically as your inventory changes.
- **Sections** shows progress by 16×16 chunk column. Click a row to isolate that chunk in the preview.
- **J** selects the schematic block you are looking at, up to 24 blocks away. Press it while a filter is active to restore the full view. Both keys can be remapped in Minecraft's Controls menu.
- **Rescan** refreshes the snapshot. Counts cover loaded nearby chunks in the selected placement. Move around large placements and rescan for other areas.
- The original `/schematicfilter toggle`, `held`, `chosen`, and `set` commands remain available.

## Build

Run `gradlew.bat build` on Windows or `./gradlew build` on Linux or macOS with a Java 21 JDK. The JAR is created in `build/libs`.

The source project downloads its dependencies from Fabric Maven and Modrinth Maven. It contains the standalone viewer.

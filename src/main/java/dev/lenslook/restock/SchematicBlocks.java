package dev.lenslook.restock;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.schematic.container.ILitematicaBlockStatePalette;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Set;

/** The kinds of block used by the loaded schematics. Gear like obsidian isn't one, unless the schematic has it. */
final class SchematicBlocks {

    private SchematicBlocks() {}

    static Set<Block> all() {
        Set<Block> blocks = new HashSet<>();
        for (SchematicPlacement placement : DataManager.getSchematicPlacementManager().getAllSchematicsPlacements()) {
            if (placement.isEnabled()) addAll(placement.getSchematic(), blocks);
        }
        if (blocks.isEmpty()) throw new RestockFailed("no_schematic");
        return blocks;
    }

    /** Reads the short list of block kinds each region keeps, not the blocks themselves, so it is cheap. */
    private static void addAll(LitematicaSchematic schematic, Set<Block> blocks) {
        for (String region : schematic.getAreas().keySet()) {
            ILitematicaBlockStatePalette palette = schematic.getSubRegionContainer(region).getPalette();
            for (int i = 0; i < palette.getPaletteSize(); i++) {
                BlockState state = palette.getBlockState(i);
                if (state != null && !state.isAir()) blocks.add(state.getBlock());
            }
        }
    }
}

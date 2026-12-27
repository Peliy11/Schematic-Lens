package dev.lenslook.gametest;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.selection.AreaSelection;
import fi.dy.masa.litematica.selection.Box;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;

/** Loads a one-row schematic made in code. */
final class TestSchematic {

    private TestSchematic() {}

    static void place(BlockPos at, Block... row) {
        AreaSelection area = new AreaSelection();
        area.addSubRegionBox(new Box(at, at.east(row.length - 1), "row"), true);
        LitematicaSchematic schematic = LitematicaSchematic.createEmptySchematic(area, "test");
        for (int x = 0; x < row.length; x++) {
            schematic.getSubRegionContainer("row").set(x, 0, 0, row[x].defaultBlockState());
        }
        SchematicPlacement placement = SchematicPlacement.createFor(schematic, at, "test", true, true);
        DataManager.getSchematicPlacementManager().addSchematicPlacement(placement, false);
    }
}

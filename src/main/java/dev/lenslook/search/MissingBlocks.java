package dev.lenslook.search;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.world.ChunkSchematic;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.litematica.world.WorldSchematic;
import fi.dy.masa.malilib.util.LayerRange;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.LevelChunkSection;

import java.util.function.BiPredicate;
import java.util.function.Consumer;

/** Schematic blocks that are not placed yet, inside the shown layers, and that pass a filter. */
public final class MissingBlocks implements BlockSource {
    private final ClientLevel world;
    private final BiPredicate<BlockPos, Block> filter;
    private final WorldSchematic schematic = SchematicWorldHandler.getSchematicWorld();
    private final LayerRange layers = DataManager.getRenderLayerRange();

    public MissingBlocks(ClientLevel world, BiPredicate<BlockPos, Block> filter) {
        this.world = world;
        this.filter = filter;
    }

    @Override
    public void forEachInChunk(int chunkX, int chunkZ, Consumer<BlockPos> out) {
        if (schematic == null || !world.getChunkSource().hasChunk(chunkX, chunkZ)) return;
        ChunkSchematic chunk = schematic.getChunkSource().getChunkIfExists(chunkX, chunkZ);
        if (chunk == null) return;
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            if (sections[i].hasOnlyAir()) continue;
            forEachInSection(sections[i], SectionPos.of(chunkX, chunk.getSectionYFromSectionIndex(i), chunkZ), out);
        }
    }

    /** Whether one position is still missing and passes the filter. */
    public boolean contains(BlockPos pos) {
        if (schematic == null || !world.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) return false;
        return isFound(pos, schematic.getBlockState(pos));
    }

    /** The block the schematic wants at a position found by this source. */
    public Block wantedAt(BlockPos pos) {
        return schematic.getBlockState(pos).getBlock();
    }

    private void forEachInSection(LevelChunkSection section, SectionPos at, Consumer<BlockPos> out) {
        for (BlockPos pos : BlockPos.betweenClosed(at.minBlockX(), at.minBlockY(), at.minBlockZ(), at.maxBlockX(), at.maxBlockY(), at.maxBlockZ())) {
            BlockState wanted = section.getBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
            if (isFound(pos, wanted)) out.accept(pos);
        }
    }

    private boolean isFound(BlockPos pos, BlockState wanted) {
        return !wanted.isAir() && isWanted(pos, wanted) && isMissing(pos, wanted);
    }

    private boolean isWanted(BlockPos pos, BlockState wanted) {
        return filter.test(pos, wanted.getBlock()) && layers.isPositionWithinRange(pos);
    }

    private boolean isMissing(BlockPos pos, BlockState wanted) {
        BlockState placed = world.getBlockState(pos);
        return placed.canBeReplaced() && placed.getBlock() != wanted.getBlock();
    }
}

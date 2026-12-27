package dev.lenslook.look;

import dev.lenslook.search.MissingBlocks;
import dev.lenslook.search.NearestBlock;
import dev.schematicfilter.SchematicBlockFilter;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.util.Optional;

/** The block being looked at: the nearest highlighted one, kept until it is placed so the view doesn't jump around. */
final class LookTarget {
    private static final int RETRY_TICKS = 20;
    private BlockPos block;
    private int ticksToRetry;

    Optional<BlockPos> block() {
        return Optional.ofNullable(block);
    }

    /** Moves on when the block is done. Returns false if a search just found nothing. */
    boolean update(Minecraft client) {
        MissingBlocks highlighted = new MissingBlocks(client.level, SchematicBlockFilter::visible);
        if (block != null && highlighted.contains(block)) return true;
        if (block == null && ticksToRetry-- > 0) return true;
        block = NearestBlock.find(client.player.getEyePosition(), client.options.getEffectiveRenderDistance(), highlighted).orElse(null);
        ticksToRetry = RETRY_TICKS;
        return block != null;
    }
}

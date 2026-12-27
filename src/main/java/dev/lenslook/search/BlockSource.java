package dev.lenslook.search;

import net.minecraft.core.BlockPos;

import java.util.function.Consumer;

/** Gives the blocks worth looking at, one chunk at a time. */
public interface BlockSource {

    /** Passes every wanted block of the chunk to {@code out}. The position may be reused: copy it to keep it. */
    void forEachInChunk(int chunkX, int chunkZ, Consumer<BlockPos> out);
}

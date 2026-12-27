package dev.lenslook.restock;

import dev.lenslook.search.MissingBlocks;
import dev.lenslook.search.NearestBlock;
import dev.schematicfilter.SchematicBlockFilter;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;

/** The shulker to open: one holding the nearest block that still has to be placed. */
record BoxChoice(int slot, Block block) {

    static BoxChoice choose(Minecraft client, Set<Block> useful) {
        List<Integer> boxes = Backpack.requireShulkers(client.player);
        Set<Block> carried = new HashSet<>();
        for (int slot : boxes) carried.addAll(contents(client, slot));
        carried.retainAll(useful);

        // Lens views that follow the held or carried blocks show nothing once those ran out: then any block counts
        Block block = nearest(client, (pos, b) -> carried.contains(b) && SchematicBlockFilter.visible(pos, b))
                .or(() -> nearest(client, (pos, b) -> carried.contains(b)))
                .orElseThrow(() -> new RestockFailed("not_needed"));
        for (int slot : boxes) {
            if (contents(client, slot).contains(block)) return new BoxChoice(slot, block);
        }
        throw new IllegalStateException("the chosen block came from one of these shulkers");
    }

    private static Set<Block> contents(Minecraft client, int slot) {
        return Backpack.blocksInShulker(client.player.getInventory().getItem(slot));
    }

    private static Optional<Block> nearest(Minecraft client, BiPredicate<BlockPos, Block> filter) {
        MissingBlocks missing = new MissingBlocks(client.level, filter);
        return NearestBlock.find(client.player.getEyePosition(), client.options.getEffectiveRenderDistance(), missing)
                .map(missing::wantedAt);
    }
}

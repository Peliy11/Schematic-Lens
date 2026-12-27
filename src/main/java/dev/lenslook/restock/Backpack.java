package dev.lenslook.restock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/** Read-only questions about what the player carries. */
final class Backpack {

    private Backpack() {}

    /** The block a stack places, or null. */
    static Block blockOf(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item ? item.getBlock() : null;
    }

    /** Whether any of the blocks is carried loose, offhand included. */
    static boolean hasAny(Player player, Set<Block> blocks) {
        Inventory inventory = player.getInventory();
        return blocks.contains(blockOf(inventory.getItem(Inventory.SLOT_OFFHAND)))
                || mainSlots().anyMatch(i -> blocks.contains(blockOf(inventory.getItem(i))));
    }

    static int freeSlots(Player player) {
        return (int) mainSlots().filter(i -> player.getInventory().getItem(i).isEmpty()).count();
    }

    static List<Integer> shulkerSlots(Player player) {
        return mainSlots().filter(i -> blockOf(player.getInventory().getItem(i)) instanceof ShulkerBoxBlock).boxed().toList();
    }

    static List<Integer> requireShulkers(Player player) {
        List<Integer> slots = shulkerSlots(player);
        if (slots.isEmpty()) throw new RestockFailed("no_shulkers");
        return slots;
    }

    static Set<Block> blocksInShulker(ItemStack shulker) {
        Set<Block> blocks = new HashSet<>();
        ItemContainerContents contents = shulker.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        for (ItemStack stack : contents.nonEmptyItems()) {
            if (blockOf(stack) != null) blocks.add(blockOf(stack));
        }
        return blocks;
    }

    private static IntStream mainSlots() {
        return IntStream.range(0, Inventory.INVENTORY_SIZE);
    }
}

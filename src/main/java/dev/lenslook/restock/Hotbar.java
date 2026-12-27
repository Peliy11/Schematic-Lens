package dev.lenslook.restock;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;

/** Puts things in the player's hand. */
final class Hotbar {

    private Hotbar() {}

    /** Holds the stack of an inventory slot, moving it to the hotbar if needed but never onto {@code keepSlot}. */
    static void hold(Minecraft client, int slot, int keepSlot) {
        Inventory inventory = client.player.getInventory();
        if (!Inventory.isHotbarSlot(slot)) {
            int target = slotToUse(inventory, keepSlot);
            // in the player's own screen, slots 9 to 35 have the same number as in the inventory
            client.gameMode.handleInventoryMouseClick(
                    client.player.inventoryMenu.containerId, slot, target, ClickType.SWAP, client.player);
            slot = target;
        }
        inventory.setSelectedSlot(slot);
    }

    private static int slotToUse(Inventory inventory, int keepSlot) {
        for (int i = 0; i < Inventory.SELECTION_SIZE; i++) {
            if (i != keepSlot && inventory.getItem(i).isEmpty()) return i;
        }
        int selected = inventory.getSelectedSlot();
        return selected != keepSlot ? selected : (selected + 1) % Inventory.SELECTION_SIZE;
    }

    static int fastestShulkerTool(Player player) {
        BlockState shulker = Blocks.SHULKER_BOX.defaultBlockState();
        int best = player.getInventory().getSelectedSlot();
        for (int i = 0; i < Inventory.SELECTION_SIZE; i++) {
            if (speed(player, i, shulker) > speed(player, best, shulker)) best = i;
        }
        return best;
    }

    private static float speed(Player player, int slot, BlockState state) {
        return player.getInventory().getItem(slot).getDestroySpeed(state);
    }
}

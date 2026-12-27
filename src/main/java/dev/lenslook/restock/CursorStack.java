package dev.lenslook.restock;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.network.chat.Component;

/**
 * Puts back a stack that is stuck on the cursor with no menu open. Other inventory helpers (auto replenish, for
 * example) can leave one there, and every later click then goes wrong.
 */
final class CursorStack {
    /** Long enough for another helper to finish its own move first. */
    private static final int STUCK_TICKS = 10;
    private int ticks;

    void tick(Minecraft client) {
        ItemStack held = client.player.containerMenu.getCarried();
        if (held.isEmpty() || client.screen != null) {
            ticks = 0;
        } else if (++ticks >= STUCK_TICKS) {
            ticks = 0;
            putBack(client, held.copy());
        }
    }

    private static void putBack(Minecraft client, ItemStack held) {
        LocalPlayer player = client.player;
        for (Slot slot : player.containerMenu.slots) {
            if (player.containerMenu.getCarried().isEmpty()) break;
            if (hasRoom(slot, held, player)) {
                client.gameMode.handleInventoryMouseClick(
                        player.containerMenu.containerId, slot.index, 0, ClickType.PICKUP, player);
            }
        }
        boolean freed = player.containerMenu.getCarried().isEmpty();
        player.displayClientMessage(Component.translatable("message.lens_look.restock.cursor_" + (freed ? "freed" : "stuck"),
                held.getCount(), held.getHoverName()), true);
    }

    private static boolean hasRoom(Slot slot, ItemStack held, LocalPlayer player) {
        if (slot.container != player.getInventory() || slot.getContainerSlot() >= Inventory.INVENTORY_SIZE) return false;
        ItemStack there = slot.getItem();
        return there.isEmpty() || ItemStack.isSameItemSameComponents(there, held) && there.getCount() < there.getMaxStackSize();
    }
}

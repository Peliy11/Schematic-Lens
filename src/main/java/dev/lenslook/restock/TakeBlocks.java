package dev.lenslook.restock;

import net.minecraft.world.level.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.ClickType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Takes the useful blocks out, all in the tick the contents arrive, and closes the shulker. */
record TakeBlocks(RestockJob job) implements Step {
    private static final int BOX_SLOTS = 27;

    @Override
    public Step tick(Minecraft client) {
        if (!(client.player.containerMenu instanceof ShulkerBoxMenu box)) return this;
        List<Block> contents = contents(box);
        if (contents.stream().allMatch(Objects::isNull)) return this; // not received yet

        int room = Backpack.freeSlots(client.player) - 1; // one slot stays free for the shulker itself
        for (int slot : TakeOrder.of(contents, job.useful(), job.block(), room)) {
            client.gameMode.handleInventoryMouseClick(box.containerId, slot, 0, ClickType.QUICK_MOVE, client.player);
        }
        client.player.closeContainer();
        return new BreakShulker(job);
    }

    private static List<Block> contents(AbstractContainerMenu box) {
        List<Block> contents = new ArrayList<>();
        for (int slot = 0; slot < BOX_SLOTS; slot++) contents.add(Backpack.blockOf(box.getSlot(slot).getItem()));
        return contents;
    }

    @Override
    public int maxTicks() {
        return 60;
    }

    @Override
    public String timeoutReason() {
        return "did_not_open";
    }
}

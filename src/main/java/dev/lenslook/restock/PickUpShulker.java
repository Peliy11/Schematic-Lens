package dev.lenslook.restock;

import net.minecraft.client.Minecraft;

/** Waits until the broken shulker is back in the inventory. */
record PickUpShulker(RestockJob job) implements Step {

    @Override
    public Step tick(Minecraft client) {
        return Backpack.shulkerSlots(client.player).size() >= job.boxesBefore() ? null : this;
    }

    @Override
    public int maxTicks() {
        return 60;
    }

    @Override
    public String timeoutReason() {
        return "not_picked_up";
    }
}

package dev.lenslook.restock;

import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/** Places the shulker in the air and opens it, in one tick. */
record PlaceAndOpen(RestockJob job) implements Step {

    @Override
    public Step tick(Minecraft client) {
        Hotbar.hold(client, job.boxSlot(), job.toolSlot());
        click(client);
        if (!(client.level.getBlockState(job.spot()).getBlock() instanceof ShulkerBoxBlock)) {
            throw new RestockFailed("cannot_place");
        }
        click(client);
        client.player.getInventory().setSelectedSlot(job.toolSlot());
        return new TakeBlocks(job);
    }

    /** On air this places the held shulker there; on the shulker it opens it. */
    private void click(Minecraft client) {
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(job.spot()), Direction.UP, job.spot(), false);
        client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit);
    }

    @Override
    public int maxTicks() {
        return 0;
    }

    @Override
    public String timeoutReason() {
        return "cannot_place";
    }
}

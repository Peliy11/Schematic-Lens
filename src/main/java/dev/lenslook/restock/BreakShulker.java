package dev.lenslook.restock;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.core.Direction;

/** Breaks the shulker. Sends the mining packets itself, since the game cancels mining while attack isn't held. */
final class BreakShulker implements Step {
    /** The server accepts a block as broken from 70 % on. */
    private static final float ENOUGH = 0.7f;
    private static final int RETRY_TICKS = 20;

    private final RestockJob job;
    private float progress;
    private int ticksSinceStop = -1;

    BreakShulker(RestockJob job) {
        this.job = job;
    }

    @Override
    public Step tick(Minecraft client) {
        BlockState state = client.level.getBlockState(job.spot());
        if (!(state.getBlock() instanceof ShulkerBoxBlock)) return new PickUpShulker(job);

        client.player.getInventory().setSelectedSlot(job.toolSlot());
        if (ticksSinceStop >= 0) {
            if (++ticksSinceStop > RETRY_TICKS) restart();
            return this;
        }
        if (progress == 0) send(client, Action.START_DESTROY_BLOCK);
        progress += state.getDestroyProgress(client.player, client.level, job.spot());
        if (progress >= ENOUGH) {
            send(client, Action.STOP_DESTROY_BLOCK);
            ticksSinceStop = 0;
        }
        return this;
    }

    private void restart() {
        progress = 0;
        ticksSinceStop = -1;
    }

    private void send(Minecraft client, Action action) {
        client.player.connection.send(new ServerboundPlayerActionPacket(action, job.spot(), Direction.DOWN));
    }

    @Override
    public int maxTicks() {
        return 400; // bare hands in mid-air take over 10 seconds
    }

    @Override
    public String timeoutReason() {
        return "did_not_break";
    }
}

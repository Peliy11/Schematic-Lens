package dev.lenslook.restock;

import net.minecraft.world.level.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

import java.util.Set;

/**
 * What one restock will do.
 *
 * @param boxSlot     inventory slot of the shulker to empty
 * @param block       the block needed first
 * @param useful      every block worth taking out
 * @param spot        where the shulker is placed
 * @param toolSlot    hotbar slot that breaks shulkers fastest
 * @param boxesBefore shulkers carried at the start, to know when this one is back
 */
record RestockJob(int boxSlot, Block block, Set<Block> useful, BlockPos spot, int toolSlot, int boxesBefore) {

    static RestockJob plan(Minecraft client) {
        LocalPlayer player = client.player;
        Set<Block> useful = SchematicBlocks.all();
        BoxChoice choice = BoxChoice.choose(client, useful);
        if (Backpack.freeSlots(player) == 0) throw new RestockFailed("inventory_full");
        return new RestockJob(choice.slot(), choice.block(), useful, spotAbove(client),
                Hotbar.fastestShulkerTool(player), Backpack.shulkerSlots(player).size());
    }

    /** Right above the head: the broken shulker then falls through the player, who picks it up even in mid-air. */
    private static BlockPos spotAbove(Minecraft client) {
        LocalPlayer player = client.player;
        BlockPos spot = BlockPos.containing(player.getX(), Mth.ceil(player.getBoundingBox().maxY), player.getZ());
        boolean lidCanOpen = client.level.isEmptyBlock(spot.above());
        if (!client.level.isEmptyBlock(spot) || !lidCanOpen) throw new RestockFailed("no_room");
        return spot;
    }
}

package dev.lenslook.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/** Runs every feature against a real (singleplayer) server. */
public final class LensLookGameTest implements FabricClientGameTest {
    private static final String BLACK = "black_concrete";
    private static final int STACK = 64;

    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(client -> {
            for (SoundSource c : SoundSource.values()) client.options.getSoundSourceOptionInstance(c).set(0.0);
        });
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            TestPlayer player = new TestPlayer(context, world.getServer());
            world.getServer().runCommand("gamemode survival @a");
            BlockPos row = context.computeOnClient(client -> client.player.blockPosition().offset(4, 0, 2));
            context.runOnClient(client -> TestSchematic.place(row, Blocks.BLACK_CONCRETE, Blocks.WHITE_CONCRETE));
            context.waitTicks(40);

            followsTheHighlightedBlocks(context, player, row);
            refusesWithoutShulkers(context, player);
            restocks(context, player, "on the ground");
            waitsWhileBlocksAreLeft(context, player);
            leavesWhatDoesNotFit(context, player);
            putsBackAStuckStack(context, player, world);
            hover(context, world);
            restocks(context, player, "hovering");
        }
        System.out.println("[schematic-lens] all in-game checks passed");
    }

    private static void followsTheHighlightedBlocks(ClientGameTestContext context, TestPlayer player, BlockPos row) {
        context.runOnClient(client -> client.player.setYRot(90));
        player.press("key.lens_look.look", GLFW.GLFW_KEY_U);
        int ticks = context.waitFor(client -> isLookingAt(client, row), 200);
        player.setBlock(row, BLACK);
        int more = context.waitFor(client -> isLookingAt(client, row.east()), 200);
        System.out.println("[schematic-lens] auto look: first block after " + ticks + " ticks, next one after " + more);

        player.press("key.lens_look.look", GLFW.GLFW_KEY_U);
        player.setBlock(row, "air");
        context.waitTicks(20);
        check(context.computeOnClient(client -> isLookingAt(client, row.east())), "kept turning after switching off");
    }

    private static boolean isLookingAt(Minecraft client, BlockPos block) {
        Vec3 wanted = Vec3.atCenterOf(block).subtract(client.player.getEyePosition()).normalize();
        return client.player.getLookAngle().dot(wanted) > 0.99999;
    }

    private static void refusesWithoutShulkers(ClientGameTestContext context, TestPlayer player) {
        player.empty();
        toggle(player);
        player.put(9, TestPlayer.shulkerOf(1, BLACK));
        context.waitTicks(40);
        check(player.shulkers() == 1 && player.count(Items.BLACK_CONCRETE) == 0, "switched on without shulkers");
    }

    private static void restocks(ClientGameTestContext context, TestPlayer player, String where) {
        player.empty();
        player.put(0, "netherite_pickaxe[enchantments={efficiency:5}]");
        player.put(1, "obsidian 64");
        player.put(20, TestPlayer.shulkerOf(27, BLACK));
        player.put(21, TestPlayer.shulkerOf(27, "obsidian"));
        context.waitTicks(5);
        toggle(player);
        int taken = player.waitForItem(Items.BLACK_CONCRETE, 200);
        int back = player.waitForShulkers(2, 400);
        context.waitTicks(20);
        System.out.println("[schematic-lens] restock " + where + ": blocks after " + taken + " ticks, shulker back " + back + " ticks later");
        check(player.count(Items.BLACK_CONCRETE) == 27 * STACK, where + ": took " + player.count(Items.BLACK_CONCRETE));
        check(player.count(Items.OBSIDIAN) == STACK, where + ": touched the gear");
        check(player.shulkers() == 2, where + ": opened a second shulker");
        toggle(player);
    }

    private static void waitsWhileBlocksAreLeft(ClientGameTestContext context, TestPlayer player) {
        player.empty();
        player.put(5, BLACK + " 1");
        player.put(20, TestPlayer.shulkerOf(27, BLACK));
        context.waitTicks(5);
        toggle(player);
        context.waitTicks(40);
        check(player.count(Items.BLACK_CONCRETE) == 1, "restocked while blocks were left");
        toggle(player);
    }

    private static void leavesWhatDoesNotFit(ClientGameTestContext context, TestPlayer player) {
        player.empty();
        for (int slot = 0; slot < 30; slot++) player.put(slot, "ender_pearl 16");
        player.put(0, "netherite_pickaxe");
        player.put(30, TestPlayer.shulkerOf(27, BLACK));
        context.waitTicks(5);
        toggle(player);
        player.waitForItem(Items.BLACK_CONCRETE, 200);
        player.waitForShulkers(1, 400);
        context.waitTicks(20);
        check(player.count(Items.BLACK_CONCRETE) == 5 * STACK, "full inventory: took " + player.count(Items.BLACK_CONCRETE));
        toggle(player);
    }

    private static void putsBackAStuckStack(ClientGameTestContext context, TestPlayer player, TestSingleplayerContext world) {
        player.empty();
        player.put(5, BLACK + " 1");
        player.put(20, TestPlayer.shulkerOf(1, BLACK));
        world.getServer().runOnServer(server -> server.getPlayerList().getPlayers().getFirst()
                .containerMenu.setCarried(new ItemStack(Items.DIRT, 7)));
        context.waitTicks(5);
        check(cursorCount(context) == 7, "test setup: no stack on the cursor");
        toggle(player);
        context.waitTicks(30);
        check(cursorCount(context) == 0 && player.count(Items.DIRT) == 7, "the stuck stack was not put back");
        toggle(player);
    }

    private static int cursorCount(ClientGameTestContext context) {
        return context.computeOnClient(client -> client.player.containerMenu.getCarried().getCount());
    }

    private static void hover(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runOnServer(server -> server.getPlayerList().getPlayers().getFirst().setNoGravity(true));
        world.getServer().runCommand("tp @p ~ ~20 ~");
        context.waitTicks(10);
        BlockPos below = context.computeOnClient(client -> {
            client.player.setNoGravity(true);
            client.player.setDeltaMovement(Vec3.ZERO);
            return client.player.blockPosition().below();
        });
        context.waitTicks(10);
        check(context.computeOnClient(client -> client.level.isEmptyBlock(below) && !client.player.onGround()), "not hovering");
    }

    private static void toggle(TestPlayer player) {
        player.press("key.lens_look.restock", GLFW.GLFW_KEY_R);
    }

    private static void check(boolean ok, String problem) {
        if (!ok) throw new AssertionError(problem);
    }
}

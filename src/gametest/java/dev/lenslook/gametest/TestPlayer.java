package dev.lenslook.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.BlockPos;

import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** The player of the test world: sets up the inventory on the server, counts it on the client, presses keys. */
record TestPlayer(ClientGameTestContext context, TestServerContext server) {

    void empty() {
        server.runCommand("clear @a");
        context.waitTicks(3);
    }

    void put(int slot, String item) {
        server.runCommand("item replace entity @p container." + slot + " with " + item);
    }

    void setBlock(BlockPos at, String block) {
        server.runCommand("setblock " + at.getX() + " " + at.getY() + " " + at.getZ() + " " + block);
    }

    /** A shulker filled with stacks of 64, one block name per slot. */
    static String shulkerOf(int stacks, String block) {
        String items = IntStream.range(0, stacks)
                .mapToObj(i -> "{slot:" + i + ",item:{id:\"" + block + "\",count:64}}").collect(Collectors.joining(","));
        return "black_shulker_box[container=[" + items + "]]";
    }

    int count(Item item) {
        return context.computeOnClient(client -> count(client, stack -> stack.is(item)));
    }

    int shulkers() {
        return context.computeOnClient(client -> count(client, TestPlayer::isShulker));
    }

    /** Waits for any of an item and returns how many ticks that took. */
    int waitForItem(Item item, int maxTicks) {
        return context.waitFor(client -> count(client, stack -> stack.is(item)) > 0, maxTicks);
    }

    int waitForShulkers(int amount, int maxTicks) {
        return context.waitFor(client -> count(client, TestPlayer::isShulker) == amount, maxTicks);
    }

    private static boolean isShulker(ItemStack stack) {
        return stack.is(ItemTags.SHULKER_BOXES);
    }

    private static int count(Minecraft client, Predicate<ItemStack> wanted) {
        return IntStream.range(0, Inventory.INVENTORY_SIZE).mapToObj(client.player.getInventory()::getItem)
                .filter(wanted).mapToInt(ItemStack::getCount).sum();
    }

    void press(String keyId, int glfwKey) {
        KeyMapping key = KeyMapping.get(keyId);
        context.runOnClient(client -> {
            key.setKey(InputConstants.Type.KEYSYM.getOrCreate(glfwKey));
            KeyMapping.resetMapping();
        });
        context.getInput().pressKey(key);
        context.waitTick();
    }
}

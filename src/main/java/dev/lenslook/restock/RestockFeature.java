package dev.lenslook.restock;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;

/** The auto restock toggle: starts a {@link RestockRun} when the blocks run out, and switches off when one fails. */
public final class RestockFeature {
    private final KeyMapping key;
    private final CursorStack cursor = new CursorStack();
    private boolean enabled;
    private RestockRun run;

    private RestockFeature(KeyMapping key) {
        this.key = key;
    }

    public static void register(KeyMapping.Category category) {
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.lens_look.restock", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), category));
        RestockFeature feature = new RestockFeature(key);
        ClientTickEvents.END_CLIENT_TICK.register(feature::tick);
    }

    private void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            enabled = false;
            run = null;
            return;
        }
        try {
            while (key.consumeClick()) toggle(client);
            if (run != null) continueRun(client);
            else if (enabled) startIfOutOfBlocks(client);
        } catch (RestockFailed e) {
            run = null;
            enabled = false;
            client.player.displayClientMessage(e.text(), false);
        }
    }

    private void toggle(Minecraft client) {
        if (!enabled) Backpack.requireShulkers(client.player);
        enabled = !enabled;
        client.player.displayClientMessage(Component.translatable("message.lens_look.restock." + (enabled ? "on" : "off")), true);
    }

    private void startIfOutOfBlocks(Minecraft client) {
        cursor.tick(client);
        if (!isReady(client) || Backpack.hasAny(client.player, SchematicBlocks.all())) return;
        run = RestockRun.start(client);
        continueRun(client);
    }

    /** A run that has begun always finishes, even when switched off, so no shulker is left behind. */
    private void continueRun(Minecraft client) {
        if (!run.tick(client)) return;
        run = null;
        if (!Backpack.hasAny(client.player, SchematicBlocks.all())) throw new RestockFailed("nothing_taken");
    }

    /** Hovering still (a falling shulker is easy to miss), no menu open, hands free. */
    private static boolean isReady(Minecraft client) {
        double dx = client.player.getX() - client.player.xo;
        double dz = client.player.getZ() - client.player.zo;
        return client.screen == null && !client.player.isShiftKeyDown() && dx * dx + dz * dz < 0.01
                && client.player.containerMenu.getCarried().isEmpty();
    }
}

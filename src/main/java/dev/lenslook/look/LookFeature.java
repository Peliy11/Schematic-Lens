package dev.lenslook.look;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** The auto look toggle: while on, the view turns smoothly from one highlighted block to the next. */
public final class LookFeature {
    private final KeyMapping key;
    private final ViewTurner turner = new ViewTurner();
    private LookTarget target;

    private LookFeature(KeyMapping key) {
        this.key = key;
    }

    public static void register(KeyMapping.Category category) {
        LookFeature feature = new LookFeature(KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.lens_look.look", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_U, category)));
        ClientTickEvents.END_CLIENT_TICK.register(feature::tick);
        WorldRenderEvents.START_MAIN.register(context -> feature.frame(Minecraft.getInstance()));
    }

    private void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            target = null;
            return;
        }
        while (key.consumeClick()) toggle(client);
        if (target != null && !target.update(client)) {
            client.player.displayClientMessage(Component.translatable("message.lens_look.none"), true);
        }
    }

    private void toggle(Minecraft client) {
        target = target == null ? new LookTarget() : null;
        client.player.displayClientMessage(Component.translatable("message.lens_look." + (target != null ? "on" : "off")), true);
    }

    private void frame(Minecraft client) {
        if (target == null || client.player == null || client.screen != null) return;
        target.block().ifPresent(block -> turner.turnTowards(client, block));
    }
}

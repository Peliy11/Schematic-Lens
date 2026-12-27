package dev.lenslook.restock;

import net.minecraft.network.chat.Component;

/** Why a restock can't go on, as a message for the player. */
final class RestockFailed extends RuntimeException {
    private final Component text;

    RestockFailed(String reason, Object... args) {
        super(reason, null, false, false);
        this.text = Component.translatable("message.lens_look.restock." + reason, args);
    }

    Component text() {
        return text;
    }
}

package dev.lenslook.restock;

import net.minecraft.client.Minecraft;

/** One stage of a restock. */
interface Step {

    /** Does this tick's work. Returns itself to wait, the next step when done, or null when all is finished. */
    Step tick(Minecraft client);

    /** How long this step may wait before the restock is given up. */
    int maxTicks();

    /** The message shown when it is given up. */
    String timeoutReason();
}

package dev.lenslook.restock;

import net.minecraft.client.Minecraft;

/** One restock, from placing the shulker to picking it up again. Steps that need no waiting share a tick. */
final class RestockRun {
    private final RestockJob job;
    private Step step;
    private int ticksInStep;

    private RestockRun(RestockJob job) {
        this.job = job;
        this.step = new PlaceAndOpen(job);
    }

    static RestockRun start(Minecraft client) {
        return new RestockRun(RestockJob.plan(client));
    }

    /** Returns true once the shulker is back in the inventory. */
    boolean tick(Minecraft client) {
        Step before;
        do {
            before = step;
            step = before.tick(client);
            if (step != before) ticksInStep = 0;
        } while (step != before && step != null);
        if (step != null && ++ticksInStep > step.maxTicks()) {
            throw new RestockFailed(step.timeoutReason(), job.spot().toShortString());
        }
        return step == null;
    }
}

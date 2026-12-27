package dev.lenslook.search;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/** Finds the block nearest to a point, searching chunk rings outwards and stopping as soon as no ring can beat it. */
public final class NearestBlock {
    private final Vec3 from;
    private BlockPos best;
    private double bestSquared = Double.MAX_VALUE;

    private NearestBlock(Vec3 from) {
        this.from = from;
    }

    public static Optional<BlockPos> find(Vec3 from, int chunkRadius, BlockSource blocks) {
        NearestBlock search = new NearestBlock(from);
        for (int ring = 0; ring <= chunkRadius && search.canImproveIn(ring); ring++) search.searchRing(ring, blocks);
        return Optional.ofNullable(search.best);
    }

    /** Every block of a ring is at least (ring - 1) whole chunks away. */
    private boolean canImproveIn(int ring) {
        double closest = Math.max(0, ring - 1) * 16.0;
        return closest * closest < bestSquared;
    }

    private void searchRing(int ring, BlockSource blocks) {
        int centreX = SectionPos.posToSectionCoord(from.x);
        int centreZ = SectionPos.posToSectionCoord(from.z);
        for (int dx = -ring; dx <= ring; dx++) {
            // the first and last columns are full; the ones between only have their two ends on the ring
            int step = Math.abs(dx) == ring ? 1 : 2 * ring;
            for (int dz = -ring; dz <= ring; dz += step) blocks.forEachInChunk(centreX + dx, centreZ + dz, this::consider);
        }
    }

    private void consider(BlockPos pos) {
        double squared = pos.distToCenterSqr(from.x, from.y, from.z);
        if (squared >= bestSquared) return;
        bestSquared = squared;
        best = pos.immutable();
    }
}

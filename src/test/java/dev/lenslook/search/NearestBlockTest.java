package dev.lenslook.search;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NearestBlockTest {

    private static BlockSource of(List<BlockPos> blocks) {
        return (cx, cz, out) -> blocks.stream().filter(b -> b.getX() >> 4 == cx && b.getZ() >> 4 == cz).forEach(out);
    }

    private static double distance(BlockPos b, Vec3 from) {
        return b.distToCenterSqr(from.x, from.y, from.z);
    }

    @Test
    void matchesCheckingEveryBlock() {
        Random random = new Random(1);
        for (int round = 0; round < 2000; round++) {
            Vec3 from = new Vec3(random.nextDouble(-100, 100), random.nextDouble(60, 120), random.nextDouble(-100, 100));
            List<BlockPos> blocks = new ArrayList<>();
            for (int i = random.nextInt(1, 30); i > 0; i--) {
                blocks.add(new BlockPos(random.nextInt(-160, 160), random.nextInt(60, 70), random.nextInt(-160, 160)));
            }
            double expected = blocks.stream().mapToDouble(b -> distance(b, from)).min().orElseThrow();
            assertEquals(expected, distance(NearestBlock.find(from, 20, of(blocks)).orElseThrow(), from));
        }
    }

    @Test
    void visitsEachChunkOnceAndGivesUpAtTheRadius() {
        List<Long> visited = new ArrayList<>();
        Optional<BlockPos> none = NearestBlock.find(Vec3.ZERO, 5, (cx, cz, out) -> visited.add(cx * 1000L + cz));
        assertTrue(none.isEmpty());
        assertEquals(11 * 11, visited.size());
        assertEquals(11 * 11, visited.stream().distinct().count());
    }
}

package dev.schematicfilter;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement.RequiredEnabled;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

final class PlacementScan {
    record Section(int x, int z) {
        boolean contains(BlockPos pos) { return (pos.getX() >> 4) == x && (pos.getZ() >> 4) == z; }
    }

    static final class Counts {
        int total;
        int missing;
        int mismatched;
    }

    private record Task(Section section, List<BoundingBox> boxes, BoundingBox bounds) {}

    final Map<Block, Counts> materials = new HashMap<>();
    final Map<Section, Counts> sections = new HashMap<>();
    final Map<Block, Integer> loose = new HashMap<>();
    final Map<Block, Integer> boxed = new HashMap<>();
    final int sectionsToScan;
    final int unavailable;
    final String placementName;
    private final ArrayDeque<Task> tasks = new ArrayDeque<>();
    private final Minecraft client;
    private final net.minecraft.client.multiplayer.ClientLevel level;
    private final SchematicPlacement placement;
    private Task task;
    private Iterator<BlockPos> positions;

    PlacementScan(Minecraft client) {
        this.client = client;
        level = client.level;
        placement = DataManager.getSchematicPlacementManager().getSelectedSchematicPlacement();
        placementName = placement == null ? null : placement.getName();
        if (client.player == null || level == null || placement == null) {
            sectionsToScan = unavailable = 0;
            return;
        }
        readInventory(client, loose, boxed);
        var boxes = placement.getSubRegionBoxes(RequiredEnabled.PLACEMENT_ENABLED).values().stream()
            .map(box -> BoundingBox.fromCorners(box.getPos1(), box.getPos2())).toList();
        var camera = client.player.chunkPosition();
        int radius = client.options.getEffectiveRenderDistance() + 2;
        var preview = SchematicWorldHandler.getSchematicWorld();
        int unknown = 0;
        for (int x = camera.x - radius; x <= camera.x + radius; x++) {
            for (int z = camera.z - radius; z <= camera.z + radius; z++) {
                List<BoundingBox> overlap = new ArrayList<>();
                int x0 = x << 4, z0 = z << 4;
                for (BoundingBox box : boxes) {
                    if (box.minX() <= x0 + 15 && box.maxX() >= x0 && box.minZ() <= z0 + 15 && box.maxZ() >= z0) {
                        overlap.add(box);
                    }
                }
                if (overlap.isEmpty()) continue;
                if (preview == null || !preview.getChunkSource().hasChunk(x, z) || !level.getChunkSource().hasChunk(x, z)) {
                    unknown++;
                    continue;
                }
                int minY = overlap.stream().mapToInt(BoundingBox::minY).min().orElseThrow();
                int maxY = overlap.stream().mapToInt(BoundingBox::maxY).max().orElseThrow();
                tasks.add(new Task(new Section(x, z), overlap, new BoundingBox(x0, minY, z0, x0 + 15, maxY, z0 + 15)));
            }
        }
        unavailable = unknown;
        sectionsToScan = tasks.size();
    }

    boolean matches(Minecraft client) {
        return client.level == level
            && placement == DataManager.getSchematicPlacementManager().getSelectedSchematicPlacement();
    }

    boolean done() { return tasks.isEmpty() && task == null; }

    void tick() {
        var preview = SchematicWorldHandler.getSchematicWorld();
        if (client.level != level || preview == null || placement != DataManager.getSchematicPlacementManager().getSelectedSchematicPlacement()) {
            tasks.clear();
            task = null;
            return;
        }
        for (int budget = 0; budget < 8192 && !done(); budget++) {
            if (task == null) {
                task = tasks.removeFirst();
                var b = task.bounds();
                positions = BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()).iterator();
            }
            BlockPos pos = positions.next();
            boolean included = false;
            for (BoundingBox box : task.boxes()) {
                if (box.isInside(pos)) { included = true; break; }
            }
            if (included) {
                var expected = preview.getBlockState(pos);
                if (!expected.isAir()) {
                    var actual = level.getBlockState(pos);
                    update(materials.computeIfAbsent(expected.getBlock(), key -> new Counts()), actual.isAir(), !actual.equals(expected));
                    update(sections.computeIfAbsent(task.section(), key -> new Counts()), actual.isAir(), !actual.equals(expected));
                }
            }
            if (!positions.hasNext()) {
                sections.putIfAbsent(task.section(), new Counts());
                task = null;
            }
        }
    }

    private static void update(Counts counts, boolean air, boolean different) {
        counts.total++;
        if (air) counts.missing++;
        else if (different) counts.mismatched++;
    }

    static void readInventory(Minecraft client, Map<Block, Integer> loose, Map<Block, Integer> boxed) {
        if (client.player == null) return;
        var inventory = client.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            count(loose, stack);
            if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof ShulkerBoxBlock) {
                var contents = stack.get(DataComponents.CONTAINER);
                if (contents != null) for (ItemStack itemStack : contents.nonEmptyItems()) count(boxed, itemStack);
            }
        }
    }

    private static void count(Map<Block, Integer> counts, ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof BlockItem item) {
            counts.merge(item.getBlock(), stack.getCount(), Integer::sum);
        }
    }
}

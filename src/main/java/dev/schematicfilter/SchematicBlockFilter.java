package dev.schematicfilter;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.lenslook.look.LookFeature;
import dev.lenslook.restock.RestockFeature;
import fi.dy.masa.litematica.render.LitematicaRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class SchematicBlockFilter implements ClientModInitializer {
    private enum Mode { HELD, CHOSEN, INVENTORY }

    private boolean enabled;
    private Mode mode = Mode.HELD;
    private Set<Block> chosen = Set.of();
    private Block lastHeldBlock;
    private Set<Block> heldBlocks = Set.of();

    // Null means disabled. An empty set means enabled with no matches.
    // Mesh compilation can read this from a worker thread.
    private record View(Set<Block> blocks, PlacementScan.Section section) {}
    private static volatile View view = new View(null, null);
    private PlacementScan.Section section;
    private KeyMapping openPanel, quickFilter;
    private PlacementScan cachedScan;

    public static boolean visible(BlockPos pos, Block block) {
        View current = view;
        return (current.section() == null || current.section().contains(pos))
            && (current.blocks() == null || current.blocks().contains(block));
    }

    public static boolean isFiltering() {
        View current = view;
        return current.blocks() != null || current.section() != null;
    }

    @Override
    public void onInitializeClient() {
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("schematic_block_filter", "lens"));
        openPanel = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.schematic_block_filter.panel",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
        quickFilter = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.schematic_block_filter.quick",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPanel.consumeClick()) if (client.player != null) client.setScreen(new LensScreen(this, client));
            while (quickFilter.consumeClick()) if (client.player != null && client.screen == null) quickPick(client);
            refresh(client);
        });
        // Registered after the filter tick, so both see the filter as it is this tick.
        LookFeature.register(category);
        RestockFeature.register(category);
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            dispatcher.register(literal("schematicfilter")
                .executes(ctx -> status(ctx.getSource()))
                .then(literal("toggle").executes(ctx -> {
                    section = null;
                    enabled = !enabled;
                    return status(ctx.getSource());
                }))
                .then(literal("inventory").executes(ctx -> {
                    inventoryMode(ctx.getSource().getClient());
                    return status(ctx.getSource());
                }))
                .then(literal("held").executes(ctx -> {
                    mode = Mode.HELD;
                    return status(ctx.getSource());
                }))
                .then(literal("chosen").executes(ctx -> {
                    mode = Mode.CHOSEN;
                    return status(ctx.getSource());
                }))
                .then(literal("set")
                    .then(argument("blocks", StringArgumentType.greedyString())
                        .executes(ctx -> setChosen(ctx.getSource(),
                            StringArgumentType.getString(ctx, "blocks"))))));
        });
    }

    boolean isInventoryMode() { return enabled && mode == Mode.INVENTORY && section == null; }

    void inventoryMode(Minecraft client) {
        if (isInventoryMode()) {
            clear(client);
            return;
        }
        section = null;
        mode = Mode.INVENTORY;
        enabled = true;
        refresh(client);
    }

    PlacementScan scan(Minecraft client, boolean rescan) {
        if (rescan || cachedScan == null || !cachedScan.matches(client)) cachedScan = new PlacementScan(client);
        return cachedScan;
    }

    String selectedMaterialLabel() {
        if (!enabled || mode != Mode.CHOSEN || chosen.size() != 1) return "Choose Material";
        return "Choose Material: " + chosen.iterator().next().getName().getString();
    }

    void focusBlock(Minecraft client, Block block) {
        mode = Mode.CHOSEN;
        chosen = Set.of(block);
        section = null;
        enabled = true;
        refresh(client);
    }

    void focusSection(Minecraft client, PlacementScan.Section selected) {
        section = selected;
        enabled = false;
        refresh(client);
    }

    void clear(Minecraft client) {
        enabled = false;
        section = null;
        refresh(client);
    }

    private void quickPick(Minecraft client) {
        if (isFiltering()) {
            clear(client);
            client.player.displayClientMessage(Component.literal("Schematic Lens: full view"), true);
            return;
        }
        var preview = SchematicWorldHandler.getSchematicWorld();
        var player = client.player;
        if (preview == null || player == null) return;
        var eye = player.getEyePosition();
        var hit = preview.clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(24)),
            ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            player.displayClientMessage(Component.literal("Look at a schematic block first."), true);
            return;
        }
        var block = preview.getBlockState(hit.getBlockPos()).getBlock();
        focusBlock(client, block);
        player.displayClientMessage(Component.literal("Schematic Lens: ").append(block.getName()), true);
    }

    private int setChosen(FabricClientCommandSource source, String input) {
        Set<Block> parsed = new LinkedHashSet<>();
        for (String token : input.strip().split("[,\\s]+", -1)) {
            Identifier id = Identifier.tryParse(token);
            if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) {
                source.sendError(Component.literal("Unknown block: " + token));
                return 0;
            }
            parsed.add(BuiltInRegistries.BLOCK.getValue(id));
        }
        chosen = Set.copyOf(parsed);
        return status(source);
    }

    private int status(FabricClientCommandSource source) {
        refresh(source.getClient());
        String ids = chosen.stream()
            .map(block -> BuiltInRegistries.BLOCK.getKey(block).toString())
            .sorted()
            .collect(Collectors.joining(", "));
        source.sendFeedback(Component.literal("Schematic filter "
            + (enabled ? "on" : "off")
            + " | mode: " + (switch (mode) { case HELD -> "Held Block"; case CHOSEN -> "Chosen Block"; case INVENTORY -> "Inventory"; })
            + " | chosen: " + (ids.isEmpty() ? "(empty)" : ids)));
        return 1;
    }

    private void refresh(Minecraft client) {
        if (client.level == null || client.player == null) {
            view = new View(null, null);
            section = null;
            cachedScan = null;
            lastHeldBlock = null;
            heldBlocks = Set.of();
            return;
        }

        Set<Block> next = null;
        if (enabled && mode == Mode.CHOSEN) {
            next = chosen;
        } else if (enabled && mode == Mode.INVENTORY) {
            var loose = new HashMap<Block, Integer>();
            var boxed = new HashMap<Block, Integer>();
            PlacementScan.readInventory(client, loose, boxed);
            loose.putAll(boxed);
            next = Set.copyOf(loose.keySet());
        } else if (enabled) {
            Block held = client.player.getMainHandItem().getItem() instanceof BlockItem item
                ? item.getBlock() : null;
            if (held != lastHeldBlock) {
                lastHeldBlock = held;
                heldBlocks = held == null ? Set.of() : Set.of(held);
            }
            next = heldBlocks;
        }

        View updated = new View(next, section);
        if (Objects.equals(view, updated)) {
            return;
        }
        view = updated;
        LitematicaRenderer.getInstance().loadRenderers(null);
    }
}

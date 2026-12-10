package dev.schematicfilter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;

import net.minecraft.core.registries.BuiltInRegistries;


import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class LensScreen extends GuiBase {
    private final SchematicBlockFilter filter;
    private PlacementScan scan;
    private boolean sections;
    private int page;

    LensScreen(SchematicBlockFilter filter, Minecraft client) {
        setTitle("Schematic Lens");
        this.filter = filter;
        scan = filter.scan(client, false);
    }

    @Override
    public void initGui() {
        super.initGui();
        int w = Math.min(width - 18, 450);
        int x = (width - w) / 2;
        int tab = (w - 12) / 4;
        button(x, 44, tab, "Materials", () -> { sections = false; page = 0; initGui(); });
        button(x + tab + 4, 44, tab, "Sections", () -> { sections = true; page = 0; initGui(); });
        button(x + (tab + 4) * 2, 44, tab, "Rescan", () -> { scan = filter.scan(mc, true); page = 0; initGui(); });
        button(x + (tab + 4) * 3, 44, tab, filter.isInventoryMode() ? "Inventory: On" : "Inventory: Off", () -> {
            filter.inventoryMode(mc);
            initGui();
        });
        button(x, 68, w, filter.selectedMaterialLabel(), () -> GuiBase.openGui(new MaterialPicker(filter, scan, this)));
        int rows = Math.max(1, (height - 142) / 22);
        var choices = scan.done() ? choices() : List.<Row>of();
        page = Math.clamp(page, 0, Math.max(0, (choices.size() - 1) / rows));
        for (int i = 0; i < rows && i + page * rows < choices.size(); i++) {
            var row = choices.get(i + page * rows);
            button(x, 104 + i * 22, w, row.label(), row.action());
        }
        int bottom = height - 28;
        int nav = (w - 12) / 4;
        button(x, bottom, nav, "Previous", () -> { page--; initGui(); });
        button(x + nav + 4, bottom, nav, "Next", () -> { page++; initGui(); });
        button(x + (nav + 4) * 2, bottom, nav, "Clear filter", () -> { filter.clear(mc); initGui(); });
        button(x + (nav + 4) * 3, bottom, nav, "Done", this::onClose);
    }

    private record Row(String label, Runnable action) {}

    private List<Row> choices() {
        List<Row> rows = new ArrayList<>();
        if (sections) {
            scan.sections.entrySet().stream().sorted(
                Comparator.comparingInt((java.util.Map.Entry<PlacementScan.Section, PlacementScan.Counts> e) -> e.getKey().z())
                    .thenComparingInt(e -> e.getKey().x()))
                .forEach(e -> {
                    var section = e.getKey();
                    var counts = e.getValue();
                    String state = counts.total == 0 ? "Empty" : counts.missing + counts.mismatched == 0
                        ? "Complete" : counts.missing + " missing, " + counts.mismatched + " mismatched";
                    rows.add(new Row("Chunk " + section.x() + ", " + section.z() + "  |  " + state,
                        () -> { filter.focusSection(mc, section); initGui(); }));
                });
        } else {
            scan.materials.entrySet().stream().sorted(Comparator.comparing(e -> BuiltInRegistries.BLOCK.getKey(e.getKey()).toString()))
                .forEach(e -> {
                    var block = e.getKey();
                    var c = e.getValue();
                    rows.add(new Row(BuiltInRegistries.BLOCK.getKey(block) + "  |  " + c.missing + " missing, "
                        + c.mismatched + " wrong  |  " + scan.loose.getOrDefault(block, 0) + " loose, "
                        + scan.boxed.getOrDefault(block, 0) + " boxed", () -> { filter.focusBlock(mc, block); initGui(); }));
                });
        }
        return rows;
    }

    private void button(int x, int y, int width, String label, Runnable action) {
        addButton(new ButtonGeneric(x, y, width, 20, label), (button, mouseButton) -> action.run());
    }

    @Override
    public void tick() {
        if (!scan.done()) {
            scan.tick();
            if (scan.done()) initGui();
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);

        String subtitle = scan.placementName == null ? "Select a Litematica placement first."
            : scan.placementName + "  |  " + (scan.done()
                ? scan.sections.size() + " loaded chunks checked, " + scan.unavailable + " unavailable nearby"
                : "Scanning " + scan.sectionsToScan + " loaded chunks...");
        graphics.drawCenteredString(font, subtitle, width / 2, 29, 0xffb9c8dc);
        graphics.drawCenteredString(font, sections ? "Click a chunk to show just that section." :
            "Click a material to filter the schematic.", width / 2, 92, 0xffb9c8dc);
    }
}

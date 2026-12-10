package dev.schematicfilter;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

final class MaterialPicker extends GuiBase {
    private record Choice(Block block, String name, String id, boolean inSchematic) {}

    private final SchematicBlockFilter filter;
    private final List<Choice> choices;
    private GuiTextFieldGeneric searchField;
    private String query = "";
    private int page;
    private int left;
    private int panelWidth;
    private String pageLabel = "";
    private boolean noMatches;

    MaterialPicker(SchematicBlockFilter filter, PlacementScan scan, LensScreen parent) {
        this.filter = filter;
        setTitle("Choose Material");
        setParent(parent);
        choices = BuiltInRegistries.BLOCK.stream()
            .filter(block -> !block.defaultBlockState().isAir())
            .map(block -> new Choice(block, block.getName().getString(),
                BuiltInRegistries.BLOCK.getKey(block).toString(), scan.materials.containsKey(block)))
            .sorted(Comparator.comparing(Choice::inSchematic).reversed()
                .thenComparing(Choice::name, String.CASE_INSENSITIVE_ORDER).thenComparing(Choice::id))
            .toList();
    }

    @Override
    public void initGui() {
        super.initGui();
        panelWidth = Math.min(width - 18, 450);
        left = (width - panelWidth) / 2;
        addLabel(left, 33, panelWidth, 12, COLOR_WHITE, "Search by block name or ID");
        searchField = new GuiTextFieldGeneric(left, 48, panelWidth, 20, font);
        searchField.setMaxLengthWrapper(100);
        searchField.setValueWrapper(query);
        addTextField(searchField, field -> true);
        searchField.setFocusedWrapper(true);
        refreshRows();
    }

    @Override
    public void tick() {
        if (searchField == null) return;
        String entered = searchField.getValueWrapper();
        if (!entered.equals(query)) {
            query = entered;
            page = 0;
            refreshRows();
        }
    }

    private void refreshRows() {
        clearButtons();
        String needle = query.strip().toLowerCase(Locale.ROOT);
        List<Choice> results = choices.stream().filter(choice ->
            (choice.name() + " " + choice.id()).toLowerCase(Locale.ROOT).contains(needle)).toList();
        int rows = Math.max(1, (height - 116) / 22);
        int lastPage = Math.max(0, (results.size() - 1) / rows);
        page = Math.clamp(page, 0, lastPage);
        noMatches = results.isEmpty();
        for (int row = 0; row < rows && page * rows + row < results.size(); row++) {
            Choice choice = results.get(page * rows + row);
            String label = choice.name() + "  |  " + choice.id() + (choice.inSchematic() ? "  |  In schematic" : "");
            button(left, 76 + row * 22, panelWidth, label, () -> {
                filter.focusBlock(mc, choice.block());
                closeGui(true);
            });
        }
        int nav = (panelWidth - 8) / 3;
        int bottom = height - 28;
        button(left, bottom, nav, "Previous", () -> { page--; refreshRows(); });
        pageLabel = "Page " + (page + 1) + " / " + (lastPage + 1);
        button(left + nav + 4, bottom, nav, "Back", () -> closeGui(true));
        button(left + 2 * (nav + 4), bottom, nav, "Next", () -> { page++; refreshRows(); });
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, pageLabel, width / 2, 22, COLOR_WHITE);
        if (noMatches) graphics.drawCenteredString(font, "No matching blocks", width / 2, 82, COLOR_WHITE);
    }

    private void button(int x, int y, int width, String label, Runnable action) {
        addButton(new ButtonGeneric(x, y, width, 20, label), (button, mouseButton) -> action.run());
    }
}

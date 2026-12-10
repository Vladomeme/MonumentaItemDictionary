package dev.eliux.monumentaitemdictionary.gui.builder;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.eliux.monumentaitemdictionary.gui.DictionaryController;
import dev.eliux.monumentaitemdictionary.gui.LazyScreen;
import dev.eliux.monumentaitemdictionary.gui.charm.DictionaryCharm;
import dev.eliux.monumentaitemdictionary.gui.item.DictionaryItem;
import dev.eliux.monumentaitemdictionary.gui.widgets.BuildButtonWidget;
import dev.eliux.monumentaitemdictionary.gui.widgets.ItemIconButtonWidget;
import dev.eliux.monumentaitemdictionary.util.*;
import dev.eliux.monumentaitemdictionary.util.enums.ItemRegion;
import dev.eliux.monumentaitemdictionary.util.enums.ItemType;
import dev.eliux.monumentaitemdictionary.util.enums.PlayerClass;
import dev.eliux.monumentaitemdictionary.util.enums.Specialization;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.*;

public class BuildDictionaryGui extends Screen implements LazyScreen {

    private ItemIconButtonWidget addBuildButton;
    private ItemIconButtonWidget showItemsButton;
    private ItemIconButtonWidget showCharmsButton;
    private ItemIconButtonWidget showCardsButton;
    public final int sideMenuWidth = 40;
    public final int labelMenuHeight = 30;
    public final int itemPadding = 10;
    public final int itemSize = 50;
    private long lastAltPressed = 0;

    public final DictionaryController controller;
    public List<DictionaryBuild> buildsList;
    public final Map<DictionaryBuild, BuildButtonWidget> buildsButtons = new HashMap<>();
    public TextFieldWidget searchBar;
    private ItemIconButtonWidget filterButton;

    private boolean initialized = false;

    public BuildDictionaryGui(Text title, DictionaryController controller) {
        super(title);
        this.controller = controller;
    }

    public void postInit() {
        if (initialized) {
            updateGuiPositions();
            return;
        }
        initialized = true;

        searchBar = new TextFieldWidget(textRenderer, width / 2 + 90, 7, width / 2 - 100, 15, Text.literal("Search"));
        searchBar.setChangedListener(t -> buildBuildsList());
        searchBar.setFocused(true);

        buildsList = new ArrayList<>();

        addBuildButton = new ItemIconButtonWidget(5, 5,
                (button) -> {
                    controller.open(controller.builderGui);
                    controller.builderGui.resetBuild();
                }, Text.literal("Add Build"), Items.PAPER, "");

        showItemsButton = new ItemIconButtonWidget(width - sideMenuWidth + 10, labelMenuHeight + 10,
                (button) -> controller.open(controller.itemGui),
                Text.literal("Item Data").setStyle(Styles.BLUE), Items.IRON_CHESTPLATE, "");

        showCharmsButton = new ItemIconButtonWidget(width - sideMenuWidth + 10, labelMenuHeight + 40,
                (button) -> controller.open(controller.charmGui),
                Text.literal("Charm Data").setStyle(Styles.YELLOW), Items.GLOWSTONE_DUST, "");

        showCardsButton = new ItemIconButtonWidget(width - sideMenuWidth + 10, labelMenuHeight + 70,
                (button) -> controller.open(controller.cardGui),
                Text.literal("Card Data").setStyle(Styles.PURPLE), Items.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE, "");

        filterButton = new ItemIconButtonWidget(width - sideMenuWidth + 10, height - 30,
                button -> controller.open(controller.buildFilterGui),
                Text.literal("Filter"), Items.CHEST, "");

        buildBuildsList();
    }

    public void buildBuildsList() {
        controller.loadBuilds();
        controller.refreshBuilds();
        buildsList = controller.validBuilds;

        buildsButtons.clear();
        for (int i = 0; i != buildsList.size(); i++) {
            DictionaryBuild build = buildsList.get(i);
            buildsButtons.put(build, getBuildButtonWidget(build, i));
        }
    }

    private BuildButtonWidget getBuildButtonWidget(DictionaryBuild build, int index) {
        int columns = (width - sideMenuWidth - 5) / (itemSize + itemPadding);
        int row = index / columns;
        int col = index % columns;

        int x = (col + 1) * itemPadding + col * itemSize;
        int y = labelMenuHeight + (row + 1) * itemPadding + row * itemSize;

        return new BuildButtonWidget(x, y, Text.literal(build.name), b -> buildButtonClicked(build), build, this);
    }

    private void buildButtonClicked(DictionaryBuild build) {
        if (hasShiftDown() && hasControlDown()) {
            controller.deleteBuildFromJson(build.id);
            buildsList.remove(build);
        }
        else if (hasShiftDown()) {
            toggleFavorite(build);
            buildsButtons.get(build).updateFavorite();
            controller.refreshBuilds();
        }
        else {
            controller.open(controller.builderGui);
            controller.builderGui.loadItems(build);
        }
    }

    private void toggleFavorite(DictionaryBuild build) {
        build.favorite = !build.favorite;
        controller.toggleJsonBuildFavorite(build.id);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 110);
        context.fill(0, 0, width, labelMenuHeight, Colors.GRAY);
        context.drawHorizontalLine(0, width, labelMenuHeight, Colors.WHITE);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Build Dictionary").setStyle(Styles.BOLD),
                width / 2, (labelMenuHeight - textRenderer.fontHeight) / 2, Colors.TITLE);
        context.getMatrices().pop();

        context.fill(width - sideMenuWidth - 2, labelMenuHeight, width - sideMenuWidth, height, Colors.SCROLLBAR_BG);

        buildsButtons.forEach((build, button) -> button.renderWidget(context, mouseX, mouseY, delta));

        if (buildsButtons.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer, "Found No Builds", width / 2, labelMenuHeight + 10, Colors.BRIGHT_RED);
        }

        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 110);
        addBuildButton.render(context, mouseX, mouseY, delta);
        showCharmsButton.render(context, mouseX, mouseY, delta);
        showItemsButton.render(context, mouseX, mouseY, delta);
        showCardsButton.render(context, mouseX, mouseY, delta);
        filterButton.render(context, mouseX, mouseY, delta);
        searchBar.render(context, mouseX, mouseY, delta);
        context.getMatrices().pop();

        children().forEach(element -> ((Drawable) element).render(context, mouseX, mouseY, delta));
    }

    @Override
    public void resize(MinecraftClient client, int width, int height) {
        super.resize(client, width, height);
        updateGuiPositions();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);

        buildsButtons.forEach((build, b) -> b.mouseClicked(mouseX, mouseY, button));
        buildBuildsList();

        addBuildButton.mouseClicked(mouseX, mouseY, button);
        showCharmsButton.mouseClicked(mouseX, mouseY, button);
        showItemsButton.mouseClicked(mouseX, mouseY, button);
        showCardsButton.mouseClicked(mouseX, mouseY, button);
        filterButton.mouseClicked(mouseX, mouseY, button);
        searchBar.mouseClicked(mouseX, mouseY, button);

        return true;
    }

    public void updateGuiPositions() {
        buildBuildsList();
        showItemsButton.setX(width - sideMenuWidth + 10);
        showItemsButton.setY(labelMenuHeight + 10);

        showCharmsButton.setX(width - sideMenuWidth + 10);
        showCharmsButton.setY(labelMenuHeight + 40);

        showCardsButton.setX(width - sideMenuWidth + 10);
        showCardsButton.setY(labelMenuHeight + 70);

        filterButton.setX(width - sideMenuWidth + 10);
        filterButton.setY(height - 30);
    }

    public void addBuild(String name, List<DictionaryItem> items, List<DictionaryCharm> charms, DictionaryItem itemOnBuildButton,
                         ItemRegion region, PlayerClass className, Specialization specialization) {
        if (name.isEmpty()) name = "No Name";
        int id = controller.generateNewId();

        DictionaryBuild build = new DictionaryBuild(name, items, charms, itemOnBuildButton, region, className, specialization, false, id);
        JsonObject jsonBuild = getBuildAsJSON(build);

        controller.writeJsonBuild(jsonBuild, build.id);

        controller.builds.add(build);
    }

    private JsonObject getBuildAsJSON(DictionaryBuild build) {
        JsonObject jsonBuild = new JsonObject();

        JsonObject itemsJson = new JsonObject();
        int i = 0;
        for (DictionaryItem item : build.allItems) {
            if (item != null) {
                JsonObject itemJson = new JsonObject();
                itemJson.addProperty("name", item.name());
                itemJson.addProperty("exalted", item.region() == ItemRegion.RING);

                itemsJson.add(item.type().name, itemJson);
            }
            else itemsJson.add(ItemType.equipmentList.get(i).name, new JsonObject());

            i++;
        }

        List<DictionaryCharm> charmsWithoutDuplicates = new ArrayList<>(new HashSet<>(build.charms));
        JsonArray charmsArray = new JsonArray();

        for (DictionaryCharm charm : charmsWithoutDuplicates) charmsArray.add(charm.name());

        jsonBuild.addProperty("name", build.name);
        jsonBuild.add("items", itemsJson);
        jsonBuild.add("charms", charmsArray);
        jsonBuild.addProperty("region", build.region.apiName);
        jsonBuild.addProperty("class", build.className.name);
        jsonBuild.addProperty("specialization", build.specialization.name);

        JsonObject itemToShowJson = new JsonObject();
        itemToShowJson.addProperty("name", build.itemOnButton.name());
        itemToShowJson.addProperty("exalted", build.itemOnButton.region() == ItemRegion.RING);
        jsonBuild.add("item_to_show", itemToShowJson);
        jsonBuild.addProperty("favorite", build.favorite);

        return jsonBuild;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        super.keyPressed(keyCode, scanCode, modifiers);

        searchBar.keyPressed(keyCode, scanCode, modifiers);
        if (keyCode == 258) { // tab key pressed
            searchBar.setFocused(!searchBar.isFocused());
        }

        // reset filters shortcut
        if (keyCode == 342 || keyCode == 346) { // left or right alt pressed
            if (System.currentTimeMillis() - lastAltPressed < 1000) {
                controller.buildFilterGui.clearFilters();
                searchBar.setText("");
                buildBuildsList();
            }
        }
        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        super.keyReleased(keyCode, scanCode, modifiers);

        if (keyCode == 342 || keyCode == 346) { // left or right alt pressed
            lastAltPressed = System.currentTimeMillis();
        }

        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        super.charTyped(chr, modifiers);
        searchBar.charTyped(chr, modifiers);
        return true;
    }
}


package dev.eliux.monumentaitemdictionary.gui.generator;

import dev.eliux.monumentaitemdictionary.gui.DictionaryController;
import dev.eliux.monumentaitemdictionary.gui.LazyScreen;
import dev.eliux.monumentaitemdictionary.gui.charm.CharmDictionaryGui;
import dev.eliux.monumentaitemdictionary.gui.charm.DictionaryCharm;
import dev.eliux.monumentaitemdictionary.gui.item.DictionaryItem;
import dev.eliux.monumentaitemdictionary.gui.item.ItemDictionaryGui;
import dev.eliux.monumentaitemdictionary.gui.widgets.ColorPickerWidget;
import dev.eliux.monumentaitemdictionary.gui.widgets.DropdownWidget;
import dev.eliux.monumentaitemdictionary.gui.widgets.ItemIconButtonWidget;
import dev.eliux.monumentaitemdictionary.util.Colors;
import dev.eliux.monumentaitemdictionary.util.ItemFactory;
import dev.eliux.monumentaitemdictionary.util.Styles;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;

import java.util.ArrayList;
import java.util.Arrays;

public class GeneratorGui extends Screen implements LazyScreen {

    public final int labelMenuHeight = 30;

    public final DictionaryController controller;

    private ItemIconButtonWidget backButton;
    private ButtonWidget giveButton;
    private ButtonWidget increaseMasterworkButton;
    private ButtonWidget decreaseMasterworkButton;
    private DropdownWidget colorSelectDropdown;
    private TextFieldWidget customColorTextField;
    private ColorPickerWidget colorPicker;

    private Class<?> lastFocused = null;
    private DictionaryItem focusedItem = null;
    private DictionaryCharm focusedCharm = null;

    private ItemStack generatedItem;
    private int dyeColor = -1;

    private int masterworkLevel = 0;

    private boolean initialized = false;

    public GeneratorGui(Text title, DictionaryController controller) {
        super(title);
        this.controller = controller;
    }

    public void postInit() {
        if (initialized) return;
        initialized = true;
        backButton = new ItemIconButtonWidget(5, 5,
                (button) -> {
                    if (controller.lastOpenedScreen instanceof ItemDictionaryGui)
                        controller.open(controller.itemGui);
                    else if (controller.lastOpenedScreen instanceof CharmDictionaryGui)
                        controller.open(controller.charmGui);
                }, Text.literal("Go Back"), Items.ARROW, "");

        giveButton = ButtonWidget.builder(Text.literal("Generate Item"), (button) -> {
            boolean generateFullStack = hasShiftDown();
            ItemFactory.giveItemToClientPlayer(generatedItem, generateFullStack ? generatedItem.getItem().getMaxCount() : 1);
        }).dimensions(10, labelMenuHeight + 10, 90, 20).tooltip(Tooltip.of(Text.empty())).build();

        decreaseMasterworkButton = ButtonWidget.builder(Text.literal("<"), (button) -> {
            masterworkLevel--;
            if (masterworkLevel < focusedItem.getMinMasterwork()) masterworkLevel = focusedItem.getMinMasterwork();
            updateMasterworkDisabled();

            updateGeneratedItem();
        }).dimensions(10, labelMenuHeight + 60, 20, 20).tooltip(Tooltip.of(Text.empty())).build();

        increaseMasterworkButton = ButtonWidget.builder(Text.literal(">"), (button) -> {
            masterworkLevel++;
            if (masterworkLevel > focusedItem.getMaxMasterwork() - 1) masterworkLevel = focusedItem.getMaxMasterwork() - 1;
            updateMasterworkDisabled();

            updateGeneratedItem();
        }).dimensions(40, labelMenuHeight + 60, 20, 20).tooltip(Tooltip.of(Text.empty())).build();

        customColorTextField = new TextFieldWidget(textRenderer, 10, 154, 70, 14, Text.empty());
        customColorTextField.setText("FF0000");
        customColorTextField.setChangedListener((t) -> {
            long parsed;
            try {
                parsed = Long.parseLong(t.replace("#", ""), 16);
            }
            catch (NumberFormatException e) {
                parsed = 0;
            }
            dyeColor = Math.min((int) parsed, 0xFFFFFF);

            updateGeneratedItem();
        });

        customColorTextField.visible = false;

        colorPicker = new ColorPickerWidget(86, 154, 14, 14, 120, 80, (i) -> {
            dyeColor = i & 0xFFFFFF;
            customColorTextField.setText(Integer.toHexString(dyeColor));

            updateGeneratedItem();
        });
        colorPicker.visible = false;

        ArrayList<String> possibleColors = new ArrayList<>(Arrays.asList("Default", "Undyed", "Custom"));
        for (DyeColor color : DyeColor.values()) possibleColors.add(color.asString());

        colorSelectDropdown = new DropdownWidget(textRenderer, 10, 134, 90, Text.empty(), "Default", possibleColors, (value) -> {
            customColorTextField.visible = value.equals("Custom");
            colorPicker.visible = value.equals("Custom");

            if (value.equals("Default")) dyeColor = -1;
            else if (value.equals("Undyed")) dyeColor = DyedColorComponent.DEFAULT_COLOR;
            else if (!value.equals("Custom"))
                dyeColor = DyeColor.byName(value, DyeColor.WHITE).getSignColor();

            updateGeneratedItem();
        });
    }

    private void updateMasterworkDisabled() {
        if (lastFocused == DictionaryItem.class && focusedItem.hasMasterwork()) {
            decreaseMasterworkButton.active = masterworkLevel != focusedItem.getMinMasterwork();
            increaseMasterworkButton.active = masterworkLevel != focusedItem.getMaxMasterwork() - 1;
        }
    }

    public void setItem(DictionaryItem focusedItem) {
        this.focusedItem = focusedItem;
        lastFocused = DictionaryItem.class;
        masterworkLevel = focusedItem.getMinMasterwork();
        dyeColor = -1;

        updateGeneratedItem();
        updateMasterworkDisabled();
    }

    public void setCharm(DictionaryCharm focusedCharm) {
        this.focusedCharm = focusedCharm;
        lastFocused = DictionaryCharm.class;
        dyeColor = -1;

        updateGeneratedItem();
    }

    private void updateGeneratedItem() {
        if (lastFocused == null) return;

        if (lastFocused == DictionaryItem.class) {
            NbtCompound nbt = focusedItem.hasMasterwork() ? focusedItem.getNbtFromMasterwork(masterworkLevel) : focusedItem.getNbtNoMasterwork();
            generatedItem = ItemFactory.fromBaseWithNbt(focusedItem.baseItem(), nbt);
        }
        else generatedItem = ItemFactory.fromBaseWithNbt(focusedCharm.baseItem(), focusedCharm.getNbt());

        if (generatedItem.contains(DataComponentTypes.DYED_COLOR) && dyeColor != -1)
            generatedItem.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(dyeColor, true));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        children().forEach(element -> ((Drawable) element).render(context, mouseX, mouseY, delta));

        context.drawTextWrapped(textRenderer, StringVisitable.plain("Preview:"), 130, labelMenuHeight + 23, 60, Colors.WHITE);
        if (lastFocused != null && MinecraftClient.getInstance().currentScreen != null) {

            int minX = 175;
            int minY = labelMenuHeight + 14;
            int maxX = 199;
            int maxY = labelMenuHeight + 38;

            context.fill(minX, minY, maxX, maxY, Colors.GENERATOR_BG);
            context.drawBorder(minX, minY, 24, 24, Colors.GENERATOR_BORDER);

            context.drawItem(generatedItem, 180, labelMenuHeight + 18);

            context.drawTooltip(textRenderer, generatedItem.getTooltip(Item.TooltipContext.DEFAULT, MinecraftClient.getInstance().player,
                    MinecraftClient.getInstance().options.advancedItemTooltips ? TooltipType.ADVANCED : TooltipType.BASIC), 118, labelMenuHeight + 61);
        }

        // draw vertical line
        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 100);
        context.drawVerticalLine(113, labelMenuHeight, height, Colors.WHITE);
        context.getMatrices().pop();

        giveButton.render(context, mouseX, mouseY, delta);
        if (giveButton.isMouseOver(mouseX, mouseY))
            context.drawTooltip(textRenderer, Text.of("Shift-click to generate a full stack"), mouseX, mouseY);

        if (lastFocused == DictionaryItem.class && focusedItem.hasMasterwork()) {
            context.getMatrices().push();
            context.getMatrices().translate(0, 0, 500);
            context.drawTextWrapped(textRenderer, StringVisitable.plain("Change Masterwork Level"), 10, labelMenuHeight + 40, 100, Colors.WHITE);
            decreaseMasterworkButton.render(context, mouseX, mouseY, delta);
            increaseMasterworkButton.render(context, mouseX, mouseY, delta);
            context.getMatrices().pop();
        }

        if (generatedItem.contains(DataComponentTypes.DYED_COLOR)) {
            context.getMatrices().push();
            context.getMatrices().translate(0, 0, 500);
            context.drawTextWrapped(textRenderer, StringVisitable.plain("Set Dye Color"), 10, labelMenuHeight + 92, 100, Colors.WHITE);
            colorSelectDropdown.renderMain(context, mouseX, mouseY, delta);
            customColorTextField.render(context, mouseX, mouseY, delta);
            colorPicker.renderMain(context);
            colorSelectDropdown.renderDropdown(context, mouseX, mouseY);
            colorPicker.renderPopup(context);
            context.getMatrices().pop();
        }

        // draw the label at the tops
        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 100);
        context.fill(0, 0, width, labelMenuHeight, Colors.GRAY);
        context.drawHorizontalLine(0, width, labelMenuHeight, Colors.WHITE);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Monumenta Item Generator").setStyle(Styles.BOLD),
                width / 2, (labelMenuHeight - textRenderer.fontHeight) / 2, Colors.GENERATOR_TITLE);
        context.getMatrices().pop();

        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 110);
        backButton.render(context, mouseX, mouseY, delta);
        context.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);

        backButton.mouseClicked(mouseX, mouseY, button);
        giveButton.mouseClicked(mouseX, mouseY, button);

        if (lastFocused == DictionaryItem.class && focusedItem.hasMasterwork()) {
            decreaseMasterworkButton.mouseClicked(mouseX, mouseY, button);
            increaseMasterworkButton.mouseClicked(mouseX, mouseY, button);
        }

        if (colorSelectDropdown.willClick(mouseX, mouseY)) {
            colorSelectDropdown.mouseClicked(mouseX, mouseY, button);
            return true;
        }
        if (colorPicker.willClick(mouseX, mouseY)) {
            colorPicker.mouseClicked(mouseX, mouseY, button);
            return true;
        }

        colorSelectDropdown.mouseClicked(mouseX, mouseY, button);
        customColorTextField.setFocused(customColorTextField.mouseClicked(mouseX, mouseY, button));
        colorPicker.mouseClicked(mouseX, mouseY, button);

        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        super.charTyped(chr, modifiers);
        colorSelectDropdown.charTyped(chr, modifiers);
        customColorTextField.charTyped(chr, modifiers);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        super.keyPressed(keyCode, scanCode, modifiers);
        colorSelectDropdown.keyPressed(keyCode, scanCode, modifiers);
        customColorTextField.keyPressed(keyCode, scanCode, modifiers);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double hAmount, double vAmount) {
        super.mouseScrolled(mouseX, mouseY, hAmount, vAmount);
        colorSelectDropdown.mouseScrolled(mouseX, mouseY, hAmount, vAmount);
        return true;
    }
}

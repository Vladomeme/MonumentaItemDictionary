package dev.eliux.monumentaitemdictionary.gui.card;

import dev.eliux.monumentaitemdictionary.gui.DictionaryController;
import dev.eliux.monumentaitemdictionary.gui.LazyScreen;
import dev.eliux.monumentaitemdictionary.gui.widgets.CardButtonWidget;
import dev.eliux.monumentaitemdictionary.gui.widgets.ItemIconButtonWidget;
import dev.eliux.monumentaitemdictionary.util.CardFormatter;
import dev.eliux.monumentaitemdictionary.util.Colors;
import dev.eliux.monumentaitemdictionary.util.Styles;
import dev.eliux.monumentaitemdictionary.util.enums.card.CardType;
import dev.eliux.monumentaitemdictionary.util.enums.card.ManaType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Items;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.List;

public class CardDictionaryGui extends Screen implements LazyScreen {

    public final int sideMenuWidth = 40;
    public final int labelMenuHeight = 30;
    public final int itemPadding = 7;
    public final int itemSize = 25;
    private int scrollPixels = 0;

    private long lastAltPressed = 0;

    private final MinecraftClient client = MinecraftClient.getInstance();
    private final TextRenderer textRenderer = client.textRenderer;

    private final List<CardButtonWidget> cardButtons = new ArrayList<>();

    public TextFieldWidget searchBar;
    private ItemIconButtonWidget reloadButton;
    private ItemIconButtonWidget showItemsButton;
    private ItemIconButtonWidget showCharmsButton;
    private ItemIconButtonWidget filterButton;
    private ItemIconButtonWidget resetFilterButton;
    private ItemIconButtonWidget tipsButton;

    public final DictionaryController controller;
    private ItemIconButtonWidget buildDictionaryButton;

    private boolean initialized = false;

    public CardDictionaryGui(Text title, DictionaryController controller) {
        super(title);
        this.controller = controller;
    }

    public void postInit() {
        if (initialized) {
            updateGuiPositions();
            return;
        }
        initialized = true;

        buildCardList();

        searchBar = new TextFieldWidget(textRenderer, width / 2 + 90, 7, width / 2 - 100, 15, Text.literal("Search"));
        searchBar.setChangedListener(t -> {
            scrollPixels = 0;
            buildCardList();
            updateScrollLimits();
        });
        searchBar.setPlaceholder(Text.of("Search..."));
        searchBar.setFocused(true);

        reloadButton = new ItemIconButtonWidget(5, 5,
                (button) -> controller.requestAndUpdate(),
                Text.literal("Reload All Data"), Items.GLOBE_BANNER_PATTERN, "");

        showItemsButton = new ItemIconButtonWidget(width - sideMenuWidth + 10, labelMenuHeight + 10,
                (button) -> controller.open(controller.itemGui),
                Text.literal("Item Data").setStyle(Styles.BLUE), Items.IRON_CHESTPLATE, "");

        showCharmsButton = new ItemIconButtonWidget(width - sideMenuWidth + 10, labelMenuHeight + 40,
                (button) -> controller.open(controller.charmGui),
                Text.literal("Charm Data").setStyle(Styles.YELLOW), Items.GLOWSTONE_DUST, "");

        buildDictionaryButton = new ItemIconButtonWidget(55, 5,
                (button) -> controller.open(controller.buildDictionaryGui),
                Text.literal("Open Builder GUI"), Items.IRON_CHESTPLATE, "");
        
        filterButton = new ItemIconButtonWidget(width - sideMenuWidth + 10, height - 30,
                (button) -> controller.open(controller.cardFilterGui),
                Text.literal("Filter"), Items.CHEST, "");

        resetFilterButton = new ItemIconButtonWidget(width - sideMenuWidth + 10, height - 60,
                (button) -> {
                    controller.charmFilterGui.clearFilters();
                    searchBar.setText("");
                    buildCardList();
                }, Text.literal("Reset Filters").setStyle(Styles.RED), Items.BARRIER, "");

        tipsButton = new ItemIconButtonWidget(30, 5,
                (button) -> Util.getOperatingSystem().open("https://github.com/Vladomeme/MonumentaItemDictionary"),
                List.of(
                        Text.literal("Tips").setStyle(Styles.WHITE),
                        Text.empty(),
                        Text.literal("Double Tap Alt").setStyle(Styles.BOLD_TEXT)
                                .append(Text.literal(" to quickly reset search and filters").setStyle(Styles.RESET_BOLD_TEXT)),
                        Text.empty(),
                        Text.literal("Click to go to the MID Github page!").setStyle(Styles.GITHUB_LINK)
                ), Items.OAK_SIGN, "");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        // draw the scroll bar
        int totalRows = (int) Math.ceil((double) cardButtons.size() / (double) ((width - sideMenuWidth - 5) / (itemSize + itemPadding)));
        int totalPixelHeight = totalRows * itemSize + (totalRows + 1) * itemPadding;
        double bottomPercent = (double) scrollPixels / totalPixelHeight;
        double screenPercent = (double) (height - labelMenuHeight) / totalPixelHeight;

        context.fill(width - sideMenuWidth - 2, labelMenuHeight, width - sideMenuWidth, height, Colors.SCROLLBAR_BG);
        context.fill(width - sideMenuWidth - 2, (int) (labelMenuHeight + (height - labelMenuHeight) * bottomPercent),
                width - sideMenuWidth, (int) (labelMenuHeight + (height - labelMenuHeight) * (bottomPercent + screenPercent)), Colors.SCROLLBAR);

        // draw the sort menu
        context.drawVerticalLine(width - sideMenuWidth, labelMenuHeight, height, Colors.WHITE);

        // draw item buttons
        if (!controller.isRequesting) {
            if (!cardButtons.isEmpty()) {
                cardButtons.forEach(b -> {
                    if (b.getY() - scrollPixels + itemSize >= labelMenuHeight && b.getY() - scrollPixels <= height) {
                        b.renderWidget(context, mouseX, mouseY, delta);
                    }
                });
            }
            else {
                context.drawCenteredTextWithShadow(textRenderer, "Found No Cards", width / 2, labelMenuHeight + 10, Colors.BRIGHT_RED);

                if (controller.charms.isEmpty()) {
                    context.drawCenteredTextWithShadow(textRenderer, "It seems like there were no cards to begin with...",
                            width / 2, labelMenuHeight + 30, Colors.BRIGHT_RED);
                    context.drawCenteredTextWithShadow(textRenderer, "Try clicking the Reload All Data button in the top left",
                            width / 2, labelMenuHeight + 45, Colors.BRIGHT_RED);
                }
            }
        }

        if (controller.isRequesting) {
            context.drawCenteredTextWithShadow(textRenderer, "Requesting item data...", width / 2, labelMenuHeight + 10, Colors.BRIGHT_RED);
        }

        // draw the label at the top
        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 110);
        context.fill(0, 0, width, labelMenuHeight, Colors.GRAY);
        context.drawHorizontalLine(0, width, labelMenuHeight, Colors.WHITE);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Monumenta Card Dictionary").setStyle(Styles.BOLD),
                width / 2, (labelMenuHeight - textRenderer.fontHeight) / 2, Colors.CHARM_TITLE);
        context.getMatrices().pop();

        // draw gui elements
        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 110);
        searchBar.render(context, mouseX, mouseY, delta);
        reloadButton.render(context, mouseX, mouseY, delta);
        filterButton.render(context, mouseX, mouseY, delta);
        resetFilterButton.render(context, mouseX, mouseY, delta);
        tipsButton.render(context, mouseX, mouseY, delta);

        showItemsButton.render(context, mouseX, mouseY, delta);
        showCharmsButton.render(context, mouseX, mouseY, delta);
        buildDictionaryButton.render(context, mouseX, mouseY, delta);
        context.getMatrices().pop();

        children().forEach(element -> ((Drawable) element).render(context, mouseX, mouseY, delta));
    }

    public void buildCardList() {
        controller.refreshCards();

        cardButtons.clear();
        int columns = (width - sideMenuWidth - 5) / (itemSize + itemPadding);
        for (int i = 0; i != controller.validCards.size(); i++) {
            DictionaryCard card = controller.validCards.get(i);
            int row = i / columns;
            int col = i % columns;

            int x = (col + 1) * itemPadding + col * itemSize;
            int y = labelMenuHeight + (row + 1) * itemPadding + row * itemSize;

            cardButtons.add(new CardButtonWidget(x, y, Text.literal(card.name()), card, this));
        }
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
                controller.cardFilterGui.clearFilters();
                searchBar.setText("");
                buildCardList();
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

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);

        if (searchBar.mouseClicked(mouseX, mouseY, button)) searchBar.setFocused(true);
        reloadButton.mouseClicked(mouseX, mouseY, button);
        filterButton.mouseClicked(mouseX, mouseY, button);
        resetFilterButton.mouseClicked(mouseX, mouseY, button);
        tipsButton.mouseClicked(mouseX, mouseY, button);

        showItemsButton.mouseClicked(mouseX, mouseY, button);
        showCharmsButton.mouseClicked(mouseX, mouseY, button);
        buildDictionaryButton.mouseClicked(mouseX, mouseY, button);

        if (mouseY > labelMenuHeight)
            cardButtons.forEach((b) -> b.mouseClicked(mouseX, mouseY + scrollPixels, button));

        return true;
    }

    public List<OrderedText> generateCardLoreText(DictionaryCard card) {
        List<OrderedText> lines = new ArrayList<>();

        MutableText topLine = CardFormatter.iconText(card)
                .append(Text.literal("·–·–·–·–·–·–·–·–·").setStyle(CardFormatter.lineStyle(card)))
                .append(card.rarity().text())
                .append(Text.literal("·–·–·–·–·–·–·–·–·").setStyle(CardFormatter.lineStyle(card)))
                .append(CardFormatter.iconText(card));
        int width = MinecraftClient.getInstance().textRenderer.getWidth(topLine);

        MutableText name = Text.literal(card.name()).setStyle(
                Style.EMPTY.withBold(true).withUnderline(card.tier().underlined).withColor(CardFormatter.nameColor(card)));
        lines.add(centeredText(name, width).asOrderedText());
        lines.add(topLine.asOrderedText());

        MutableText rarity = Text.literal(card.tier().display + " " + card.type().display).setStyle(Style.EMPTY.withColor(CardFormatter.nameColor(card)))
                .append(Text.literal(" | ").setStyle(Styles.TEXT));
        if (card.manaCost().isEmpty()) {
            rarity.append(Text.literal("Ⓞ").setStyle(ManaType.NIHILO.style));
        }
        else {
            for (Pair<ManaType, Integer> pair : card.manaCost()) {
                rarity.append(pair.getA().cost(pair.getB()));
            }
        }
        lines.add(centeredText(rarity, width).asOrderedText());

        if (!card.species().isEmpty()) {
            String line = card.species().toString();
            lines.add(centeredText(Text.literal(line.substring(1, line.length() - 1)).setStyle(Styles.TEXT.withItalic(true)), width).asOrderedText());
        }
        lines.add(OrderedText.EMPTY);

        if (card.description().length != 0 && !(card.description().length == 1 && card.description()[0].isEmpty())) {
            lines.addAll(CardFormatter.formatDescription(card.description(), width));
            lines.add(OrderedText.EMPTY);
        }

        if (card.type() == CardType.MOB) {
            MutableText stats = Text.literal(card.power() + " 🗡").setStyle(Style.EMPTY.withColor(0xF7CC3D))
                    .append(Text.literal(" | ").setStyle(Styles.TEXT))
                    .append(Text.literal(card.health() + "/" + card.health() + " ❤").setStyle(Style.EMPTY.withColor(0xE22727)));
            lines.add(centeredText(stats, width).asOrderedText());
        }
        if (!card.obtainable()) {
            lines.add(centeredText(Text.literal("Unobtainable").setStyle(Styles.TEXT), width).asOrderedText());
        }

        MutableText bottomLine = CardFormatter.iconText(card)
                .append(Text.literal("·–·–·–·–·–·–·–·–·").setStyle(CardFormatter.lineStyle(card)))
                .append(Text.literal("-".repeat(Math.max(1, card.rarity().ordinal()))).setStyle(CardFormatter.lineStyle(card).withBold(false)))
                .append(Text.literal("·–·–·–·–·–·–·–·–·").setStyle(CardFormatter.lineStyle(card)))
                .append(CardFormatter.iconText(card));
        lines.add(bottomLine.asOrderedText());

        return lines;
    }

    private MutableText centeredText(MutableText text, int width) {
        int textWidth = MinecraftClient.getInstance().textRenderer.getWidth(text);
        int spaceWidth = MinecraftClient.getInstance().textRenderer.getWidth(Text.of(" "));

        int count = ((width - textWidth) / 2) / spaceWidth;
        if (count < 0) return text;
        String space = " ".repeat(count);
        return Text.literal(space).setStyle(Style.EMPTY.withBold(false))
                .append(text)
                .append(space).setStyle(Style.EMPTY.withBold(false));
    }

    @Override
    public void resize(MinecraftClient client, int width, int height) {
        super.resize(client, width, height);

        updateGuiPositions();
    }

    public void updateGuiPositions() {
        buildCardList();
        updateScrollLimits();

        searchBar.setX(width / 2 + 90);
        searchBar.setWidth(width / 2 - 100);

        showItemsButton.setX(width - sideMenuWidth + 10);
        showItemsButton.setY(labelMenuHeight + 10);

        showCharmsButton.setX(width - sideMenuWidth + 10);
        showCharmsButton.setY(labelMenuHeight + 40);

        filterButton.setX(width - sideMenuWidth + 10);
        filterButton.setY(height - 30);
        resetFilterButton.setX(width - sideMenuWidth + 10);
        resetFilterButton.setY(height - 60);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double hAmount, double vAmount) {
        super.mouseScrolled(mouseX, mouseY, hAmount, vAmount);

        if (!Screen.hasControlDown()) {
            if (mouseX >= 0 && mouseX < width - sideMenuWidth && mouseY >= labelMenuHeight && mouseY < height) {
                scrollPixels += (int) (-vAmount * 22); // scaled

                updateScrollLimits();
            }
        }

        return true;
    }

    private void updateScrollLimits() {
        int rows = (int) Math.ceil((double) cardButtons.size() / (double) ((width - sideMenuWidth - 5) / (itemSize + itemPadding)));
        int maxScroll = rows * itemSize + (rows + 1) * itemPadding - height + labelMenuHeight;
        if (scrollPixels > maxScroll) scrollPixels = maxScroll;

        if (scrollPixels < 0) scrollPixels = 0;
    }

    public int getScrollPixels() {
        return scrollPixels;
    }
}

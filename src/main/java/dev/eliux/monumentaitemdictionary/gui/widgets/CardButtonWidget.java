package dev.eliux.monumentaitemdictionary.gui.widgets;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.eliux.monumentaitemdictionary.gui.card.CardDictionaryGui;
import dev.eliux.monumentaitemdictionary.gui.card.DictionaryCard;
import dev.eliux.monumentaitemdictionary.util.Colors;
import dev.eliux.monumentaitemdictionary.util.ItemFactory;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.tooltip.HoveredTooltipPositioner;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class CardButtonWidget extends ClickableWidget {

    private final DictionaryCard card;
    private final ItemStack builtItem;

    private final CardDictionaryGui gui;

    public CardButtonWidget(int x, int y, Text message, DictionaryCard card, CardDictionaryGui gui) {
        super(x, y, gui.itemSize, gui.itemSize, message);
        this.card = card;

        this.gui = gui;

        builtItem = ItemFactory.fromCard(card);
    }

    @Override
    public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        int yPixelOffset = -gui.getScrollPixels();

        int minX = getX();
        int minY = getY() + yPixelOffset;
        int maxX = minX + width;
        int maxY = minY + height;

        RenderSystem.enableDepthTest();

        boolean hovered = (mouseX >= minX) && (mouseX <= maxX) && (mouseY >= minY) && (mouseY <= maxY) && (mouseY > gui.labelMenuHeight);

        int outlineColor;
        int fillOpacity;
        if (hovered) {
            outlineColor = Colors.OUTLINE_HOVERED;
            fillOpacity = Colors.OPACITY_HOVERED;
        }
        else {
            outlineColor = Colors.WHITE;
            fillOpacity = Colors.OPACITY_DEFAULT;
        }

        context.fill(minX, minY, maxX, maxY, fillOpacity | card.tier().color);
        context.drawBorder(minX, minY, width, height, outlineColor);

        context.enableScissor(0, gui.labelMenuHeight + 1, gui.width, gui.height);
        context.getMatrices().push();
        context.getMatrices().scale(2, 2, 1);
        context.drawItem(builtItem, (minX + 4) / 2, (minY + 4) / 2);
        context.getMatrices().pop();
        context.disableScissor();

        if (hovered) {
            context.drawTooltip(MinecraftClient.getInstance().textRenderer, gui.generateCardLoreText(card), HoveredTooltipPositioner.INSTANCE, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!clicked(mouseX, mouseY)) return false;

        playDownSound(MinecraftClient.getInstance().getSoundManager());
        return true;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {

    }
}

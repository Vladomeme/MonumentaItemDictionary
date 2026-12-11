package dev.eliux.monumentaitemdictionary.util.enums.card;

import dev.eliux.monumentaitemdictionary.Mid;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public enum CardRarity {

    TOKEN       ("Token",       0xDBD8AF),
    COMMON      ("Common",      0xDBD8AF),
    RARE        ("Rare",        0x4E9CE8),
    ULTRA_RARE  ("Ultra Rare",  0xE6A845),
    SECRET_RARE ("Secret Rare", 0xD9576C);

    public final String display;
    public final Style style;

    CardRarity(String display, int color) {
        this.display = display;
        this.style = Style.EMPTY.withBold(false).withColor(color);
    }

    public static CardRarity of(String rarity) {
        return switch (rarity) {
            case "Token" -> TOKEN;
            case "Common" -> COMMON;
            case "Rare" -> RARE;
            case "Ultra Rare" -> ULTRA_RARE;
            case "Secret Rare" -> SECRET_RARE;
            default -> {
                Mid.LOGGER.info("Unknown card rarity: {}", rarity);
                yield COMMON;
            }
        };
    }

    public MutableText text() {
        return Text.literal("♦".repeat(Math.max(1, ordinal()))).setStyle(style);
    }
}

package dev.eliux.monumentaitemdictionary.util.enums.card;

import dev.eliux.monumentaitemdictionary.Mid;

public enum CardTier {

    TOKEN  ("Token",  0xC0C0C0, false),
    NORMAL ("Normal", 0x555555, false),
    ELITE  ("Elite",  0xDCAE32, false),
    BOSS   ("Boss",   0xD02E28, true);

    public final String display;
    public final int color;
    public final boolean underlined;

    CardTier(String display, int color, boolean underlined) {
        this.display = display;
        this.color = color;
        this.underlined = underlined;
    }

    public static CardTier of(String tier) {
        return switch (tier) {
            case "Token" -> TOKEN;
            case "Normal" -> NORMAL;
            case "Elite" -> ELITE;
            case "Boss" -> BOSS;
            default -> {
                Mid.LOGGER.info("Unknown card tier: {}", tier);
                yield NORMAL;
            }
        };
    }
}

package dev.eliux.monumentaitemdictionary.util.enums.card;

import dev.eliux.monumentaitemdictionary.Mid;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public enum ManaType {

    NIHILO (0xBBC4C4),
    FIRE   (0xF04B3C),
    EARTH  (0x29A611),
    WATER  (0x24DFF0),
    AIR    (0xEBE5B0),
    LIGHT  (0xFFAF1A),
    DARK   (0x820F99);

    public final Style style;

    ManaType(int color) {
        this.style = Style.EMPTY.withColor(color);
    }

    public static ManaType of(String type) {
        return switch (type) {
            case "nihilo" -> NIHILO;
            case "fire" -> FIRE;
            case "earth" -> EARTH;
            case "water" -> WATER;
            case "air" -> AIR;
            case "light" -> LIGHT;
            case "dark" -> DARK;
            default -> {
                Mid.LOGGER.info("Unknown card mana type: {}", type);
                yield NIHILO;
            }
        };
    }

    public MutableText cost(int count) {
        return Text.literal(switch (this) {
            case NIHILO -> "①②③④⑤⑥⑦⑧⑨⑩".charAt(count - 1) + "";
            case FIRE ->  "Ⓕ".repeat(count);
            case EARTH -> "Ⓔ".repeat(count);
            case WATER -> "Ⓦ".repeat(count);
            case AIR ->   "Ⓐ".repeat(count);
            case LIGHT -> "Ⓛ".repeat(count);
            case DARK ->  "Ⓓ".repeat(count);
        }).setStyle(style);
    }
}

package dev.eliux.monumentaitemdictionary.util.enums.card;

import dev.eliux.monumentaitemdictionary.Mid;

public enum CardType {

    MOB      ("Mob"),
    SPELL    ("Spell"),
    ARTIFACT ("Artifact");

    public final String display;

    CardType(String display) {
        this.display = display;
    }

    public static CardType of(String type) {
        return switch (type) {
            case "Mob" -> MOB;
            case "Spell" -> SPELL;
            case "Artifact" -> ARTIFACT;
            default -> {
                Mid.LOGGER.info("Unknown card type: {}", type);
                yield MOB;
            }
        };
    }
}

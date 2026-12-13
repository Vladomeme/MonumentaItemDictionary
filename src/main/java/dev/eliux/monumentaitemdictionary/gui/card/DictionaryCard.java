package dev.eliux.monumentaitemdictionary.gui.card;

import dev.eliux.monumentaitemdictionary.util.enums.card.CardRarity;
import dev.eliux.monumentaitemdictionary.util.enums.card.CardTier;
import dev.eliux.monumentaitemdictionary.util.enums.card.CardType;
import dev.eliux.monumentaitemdictionary.util.enums.card.ManaType;
import org.jetbrains.annotations.NotNull;
import oshi.util.tuples.Pair;

import java.util.List;

public record DictionaryCard(String name, String[] description, int id, List<Pair<ManaType, Integer>> manaCost, int power, int health,
                             CardType type, CardTier tier, CardRarity rarity, List<String> species, boolean obtainable) implements Comparable<DictionaryCard> {

    public boolean hasMana(ManaType type) {
        for (Pair<ManaType, Integer> pair : manaCost) {
            if (pair.getA().equals(type)) return true;
        }
        return false;
    }

    public int totalCost() {
        int sum = 0;
        for (Pair<ManaType, Integer> pair : manaCost) sum += pair.getB();
        return sum;
    }

    @Override
    public int compareTo(@NotNull DictionaryCard o) {
        int value = type.ordinal() - o.type.ordinal();
        if (value != 0) return value;

        value = o.tier.ordinal() - tier.ordinal();
        if (value != 0) return value;

        value = o.rarity.ordinal() - rarity.ordinal();
        if (value != 0) return value;

        return name.compareTo(o.name);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof DictionaryCard otherCard)) return false;
        return id == otherCard.id;
    }

    @Override
    public int hashCode() {
        return id;
    }
}

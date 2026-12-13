package dev.eliux.monumentaitemdictionary.util;

import dev.eliux.monumentaitemdictionary.Mid;
import dev.eliux.monumentaitemdictionary.gui.builder.DictionaryBuild;
import dev.eliux.monumentaitemdictionary.gui.card.DictionaryCard;
import dev.eliux.monumentaitemdictionary.gui.charm.DictionaryCharm;
import dev.eliux.monumentaitemdictionary.gui.item.DictionaryItem;
import dev.eliux.monumentaitemdictionary.gui.item.ItemDictionaryGui;
import dev.eliux.monumentaitemdictionary.gui.widgets.DropdownWidget;
import dev.eliux.monumentaitemdictionary.util.enums.*;
import dev.eliux.monumentaitemdictionary.util.enums.card.CardRarity;
import dev.eliux.monumentaitemdictionary.util.enums.card.CardTier;
import dev.eliux.monumentaitemdictionary.util.enums.card.CardType;
import dev.eliux.monumentaitemdictionary.util.enums.card.ManaType;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static dev.eliux.monumentaitemdictionary.util.FilterComparator.Range.*;

public enum FilterType {

    UNSET ("", PRESENCE, false) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(List.of());
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            return true;
        }
    },
    REGION ("Region", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(ItemRegion.names());
        }

        Object parseValue(String value) {
            return ItemRegion.of(value);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryItem item) return comparator.test(item.region().equals(fValue));
            else if (object instanceof DictionaryBuild build) return comparator.test(build.region.equals(fValue));
            return unexpectedType(this, object);
        }
    },

    ITEM_TIER ("Tier", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Mid.controller.allItemTiers);
        }

        Object parseValue(String value) {
            return ItemTier.of(value);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryItem item) return comparator.test(item.hasTier((ItemTier) fValue));
            return unexpectedType(this, object);
        }
    },
    ITEM_LOCATION ("Location", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Mid.controller.allItemLocations);
        }

        Object parseValue(String value) {
            for (Location location : Mid.controller.locationData.values()) {
                if (location.displayName().equals(value)) return location;
            }
            return Location.EMPTY;
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryItem item) return comparator.test(item.location().equals(fValue));
            return unexpectedType(this, object);
        }
    },
    ITEM_TYPE ("Type", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            ItemDictionaryGui itemGui = Mid.controller.itemGui;

            if (itemGui.isGettingBuildItem) {
                if (itemGui.itemTypeLookingFor == ItemType.MAINHAND) widget.setChoices(ItemType.mainhandTypes());
                else if (itemGui.itemTypeLookingFor == ItemType.OFFHAND) widget.setChoices(ItemType.offhandTypes());
                else widget.setChoices(List.of(itemGui.itemTypeLookingFor));
            }
            widget.setChoices(Mid.controller.allItemTypes);
        }

        Object parseValue(String value) {
            return ItemType.of(value);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryItem item) return comparator.test(item.type().equals(fValue));
            return unexpectedType(this, object);
        }
    },
    ITEM_STAT ("Stat", FULL, true) {
        void setChoices(DropdownWidget widget) {
            List<String> list = new ArrayList<>(Mid.controller.allItemStats.size());
            for (String s : Mid.controller.allItemStats) list.add(ItemFormatter.fromSnakeCase(s));
            widget.setChoices(Mid.controller.allItemStats, list);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryItem item) {
                String value = (String) fValue;
                if (comparator.isPresence()) return comparator.test(item.hasStat(value));
                return comparator.test(item.hasStat(value), item.getStat(value), fConstant);
            }
            return unexpectedType(this, object);
        }
    },
    ITEM_BASE_ITEM ("Base Item", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Mid.controller.allItemBaseItems);
        }

        Object parseValue(String value) {
            return Registries.ITEM.get(Identifier.of("minecraft", value.toLowerCase().replace(" ", "_")));
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryItem item) return comparator.test(item.baseItem().equals(fValue));
            return unexpectedType(this, object);
        }
    },
    ITEM_EFFECT ("Effect", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Mid.controller.allItemEffects);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryItem item) return comparator.test(item.hasEffect((String) fValue));
            return unexpectedType(this, object);
        }
    },

    CHARM_TIER ("Charm Tier", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Mid.controller.allCharmTiers);
        }

        Object parseValue(String value) {
            return ItemTier.of(value);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCharm charm) return comparator.test(charm.tier().equals(fValue));
            return unexpectedType(this, object);
        }
    },
    CHARM_LOCATION ("Charm Location", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Mid.controller.allCharmLocations);
        }

        Object parseValue(String value) {
            for (Location location : Mid.controller.locationData.values()) {
                if (location.displayName().equals(value)) return location;
            }
            return Location.EMPTY;
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCharm charm) return comparator.test(charm.location().equals(fValue));
            return unexpectedType(this, object);
        }
    },
    SKILL_MODIFIER ("Skill Modifier", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            List<String> list = new ArrayList<>(Mid.controller.allCharmSkillMods.size());
            for (String s : Mid.controller.allCharmSkillMods) list.add(ItemFormatter.fromSnakeCase(s));
            widget.setChoices(Mid.controller.allCharmSkillMods, list);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCharm charm) return comparator.test(charm.hasStatModifier((String) fValue));
            return unexpectedType(this, object);
        }
    },
    CHARM_CLASS ("Class", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Mid.controller.allCharmClasses);
        }

        Object parseValue(String value) {
            return PlayerClass.of(value);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCharm charm) return comparator.test(charm.itemClass().equals(fValue));
            return unexpectedType(this, object);
        }
    },
    CHARM_POWER ("Charm Power", NUMERIC, false) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(List.of());
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCharm charm) return comparator.test(charm.power(), fConstant);
            return unexpectedType(this, object);
        }
    },
    CHARM_STAT ("Charm Stat", FULL, true) {
        void setChoices(DropdownWidget widget) {
            List<String> list = new ArrayList<>(Mid.controller.allCharmStats.size());
            for (String s : Mid.controller.allCharmStats) list.add(ItemFormatter.fromSnakeCase(s));
            widget.setChoices(Mid.controller.allCharmStats, list);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCharm charm) {
                String value = (String) fValue;
                if (comparator.isPresence()) return comparator.test(charm.hasStat(value));
                return comparator.test(charm.hasStat(value), charm.getStat(value), fConstant);
            }
            return unexpectedType(this, object);
        }
    },
    CHARM_BASE_ITEM ("Charm Base Item", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Mid.controller.allCharmBaseItems);
        }

        Object parseValue(String value) {
            return Registries.ITEM.get(Identifier.of("minecraft", value.toLowerCase().replace(" ", "_")));
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCharm charm) return comparator.test(charm.baseItem().equals(fValue));
            return unexpectedType(this, object);
        }
    },

    CARD_TYPE ("Card Type", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Arrays.stream(CardType.values()).map(card -> card.display).toList());
        }

        Object parseValue(String value) {
            return CardType.of(value);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCard card) return comparator.test(card.type().equals(fValue));
            return unexpectedType(this, object);
        }
    },
    CARD_TIER ("Card Tier", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Arrays.stream(CardTier.values()).map(card -> card.display).toList());
        }

        Object parseValue(String value) {
            return CardTier.of(value);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCard card) return comparator.test(card.tier().equals(fValue));
            return unexpectedType(this, object);
        }
    },
    CARD_RARITY ("Rarity", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Arrays.stream(CardRarity.values()).map(card -> card.display).toList());
        }

        Object parseValue(String value) {
            return CardRarity.of(value);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCard card) return comparator.test(card.rarity().equals(fValue));
            return unexpectedType(this, object);
        }
    },
    CARD_SPECIES ("Species", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Mid.controller.allCardSpecies);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCard card) return comparator.test(card.species().contains((String) fValue));
            return unexpectedType(this, object);
        }
    },
    CARD_MANA_COST ("Mana Cost", NUMERIC, false) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(List.of());
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCard card) return comparator.test(card.manaCost().stream().mapToInt(Pair::getB).sum(), fConstant);
            return unexpectedType(this, object);
        }
    },
    CARD_MANA_TYPE ("Mana Type", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Arrays.stream(ManaType.values()).map(card -> card.display).toList());
        }

        Object parseValue(String value) {
            return ManaType.of(value.toLowerCase());
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCard card) return comparator.test(card.hasMana((ManaType) fValue));
            return unexpectedType(this, object);
        }
    },
    CARD_POWER ("Damage", NUMERIC, false) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(List.of());
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCard card) return comparator.test(card.health(), fConstant);
            return unexpectedType(this, object);
        }
    },
    CARD_HEALTH ("Health", NUMERIC, false) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(List.of());
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCard card) return comparator.test(card.power(), fConstant);
            return unexpectedType(this, object);
        }
    },
    CARD_OBTAINABLE ("Obtainable", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(List.of("True", "False"));
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryCard card) return comparator.test(fValue.equals("True") == card.obtainable());
            return unexpectedType(this, object);
        }
    },

    BUILD_CLASS ("Build Class", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Mid.controller.allCharmClasses);
        }

        Object parseValue(String value) {
            return PlayerClass.of(value);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryBuild build) return comparator.test(build.className.equals(fValue));
            return unexpectedType(this, object);
        }
    },
    SPECIALIZATION ("Specialization", PRESENCE, true) {
        void setChoices(DropdownWidget widget) {
            widget.setChoices(Specialization.classSpecializations);
        }

        Object parseValue(String value) {
            return Specialization.of(value);
        }

        boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant) {
            if (object instanceof DictionaryBuild build) return comparator.test(build.specialization.equals(fValue));
            return unexpectedType(this, object);
        }
    };

    public final String name;
    public final FilterComparator.Range range;
    public final boolean hasOptions;

    FilterType(String name, FilterComparator.Range range, boolean hasOptions) {
        this.name = name;
        this.range = range;
        this.hasOptions = hasOptions;
    }

    public static FilterType of(String name) {
        return switch (name) {
            case "" -> UNSET;
            case "Region" -> REGION;

            case "Tier" -> ITEM_TIER;
            case "Location" -> ITEM_LOCATION;
            case "Type" -> ITEM_TYPE;
            case "Stat" -> ITEM_STAT;
            case "Base Item" -> ITEM_BASE_ITEM;
            case "Effect" -> ITEM_EFFECT;

            case "Charm Tier" -> CHARM_TIER;
            case "Charm Location" -> CHARM_LOCATION;
            case "Skill Modifier" -> SKILL_MODIFIER;
            case "Class" -> CHARM_CLASS;
            case "Charm Power" -> CHARM_POWER;
            case "Charm Stat" -> CHARM_STAT;
            case "Charm Base Item" -> CHARM_BASE_ITEM;

            case "Card Type" -> CARD_TYPE;
            case "Card Tier" -> CARD_TIER;
            case "Rarity" -> CARD_RARITY;
            case "Species" -> CARD_SPECIES;
            case "Mana Cost" -> CARD_MANA_COST;
            case "Mana Type" -> CARD_MANA_TYPE;
            case "Damage" -> CARD_POWER;
            case "Health" -> CARD_HEALTH;
            case "Obtainable" -> CARD_OBTAINABLE;

            case "Build Class" -> BUILD_CLASS;
            case "Specialization" -> SPECIALIZATION;
            default -> {
                Mid.LOGGER.info("Unknown filter: {}", name);
                yield UNSET;
            }
        };
    }

    abstract void setChoices(DropdownWidget widget);

    Object parseValue(String value) {
        return value;
    }

    abstract boolean test(Object object, FilterComparator comparator, Object fValue, double fConstant);

    @SuppressWarnings("SameReturnValue")
    private static boolean unexpectedType(FilterType type, Object object) {
        Mid.LOGGER.warn("Unexpected object type {} passed to {} filter", object.getClass(), type.name);
        return true;
    }

    public static List<String> namesOf(List<FilterType> types) {
        List<String> list = new ArrayList<>(types.size());
        for (FilterType type : types) list.add(type.name);
        return list;
    }
}
